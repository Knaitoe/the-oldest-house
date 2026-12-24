"""Paint the cast at two pixels per Minecraft model unit, directly on its UV faces.

No source pictures, resampled portraits, noise, filters or imported fabric tiles.
All marks below describe a face, garment panel, seam, hair cluster or accessory.
The final integer nearest-neighbour export is only storage scaling. Borrasca's
five new human sheets now use this painter too. Run with --check to verify the committed paintings.
"""
from dataclasses import dataclass, replace
from pathlib import Path
import argparse
import hashlib
import json
from PIL import Image, ImageDraw, ImageColor
import random
import re

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / 'src/main/resources/assets/the_oldest_house/textures/entity'
S = 2


def rgb(c):
    return ImageColor.getrgb(c) if isinstance(c, str) else tuple(c[:3])


def shade(c, n):
    return tuple(max(0, min(255, v+n)) for v in rgb(c))


# 0.4.533: June's towelling robe (the Pell house's chair has the same one lying on it, tools/draw_pell_things.py).
PELL_ROBE = '#e6dfd2'
# 0.4.591: the ink on the Truant's hands: blue-black, as ink is once it has dried into skin.
TRUANT_INK = '#2e3550'
# 0.4.535: the tea towel round June's hand, cream linen.
PELL_TOWEL = '#e9e7df'


def june_paint(d,look,h):
    # 0.4.602 (owner, of June's hand: "white flecks on a portion of june's hand? unsure why that is"): the line's paint at the quick
    # of two nails (0.4.524) was two lone near-white pixels and read as flecks. It is worked into the tips of two fingers now: the
    # paint gone chalky and sunk into the skin at the nail, fading up the finger.
    for x in (1,2):
        d.point((x,h-1),fill=mix(look.skin,'#eceae2',.42));d.point((x,h-2),fill=mix(look.skin,'#eceae2',.16))

def towelling(d, box, color):
    """0.4.533: towelling's loops over a box: a lighter and a darker pixel to every other cell of every other row, offset row to row."""
    x0, y0, x1, y1 = box
    for y in range(y0, y1 + 1, 2):
        for x in range(x0 + (y // 2) % 2, x1 + 1, 3):
            d.point((x, y), fill=shade(color, 9))
            if x + 1 <= x1:
                d.point((x + 1, y), fill=shade(color, -11))


@dataclass(frozen=True)
class Look:
    skin: str = '#ca9979'
    hair: str = '#493026'
    cut: str = 'short'
    cloth: str = '#4a5865'
    pants: str = '#303941'
    style: str = 'shirt'
    accent: str = '#c9bc9f'
    eyes: str = '#52605b'
    age: int = 0
    beard: str = ''
    glasses: bool = False
    mark: str = ''
    sleeve: int = 9
    logical: int = 128
    costume: str = ''
    number: int = 0
    scarf: str = ''
    face_style: str = ''
    # 0.4.202 (owner: "eyes are just a smidge off"): the House body's irises sit in the middle of both eyes, looking ahead.
    level_eyes: bool = False
    # 0.4.480 (owner: "give the bullies more contemporary clothing please. skull with fire eyes on a t-shirt, hoodie, etc."):
    # what is printed on the chest; a jersey's number; the long sleeve worn under a short one; a stripe down the outside of the
    # leg; torn knees; and what the shoes are, where they are not the plain dark ones.
    print: str = ''
    jersey: int = 0
    under: str = ''
    stripe: str = ''
    rips: bool = False
    shoes: str = ''
    # 0.4.606 (docs/ONES_INSIDE_INJURY_0_4_606.md): a wound on the back of the right hand: 'cut' (the hall stand's glass) or 'prick'
    # (Vera's pin).
    wound: str = ''
    # 0.4.679 (owner: "can you do a pass over each vignette and work to vary the npcs? Their faces, hairstyles, and even body
    # compositions?"). The face's own make, '' for the common one: the brows ('arched', 'heavy', 'thin', 'sloped'), where the eyes
    # sit and how open they are ('wide', 'close', 'narrow'), the nose ('long', 'broad', 'button', 'hooked'), the mouth ('wide',
    # 'small', 'full', 'thin') and the jaw ('round', 'square', 'narrow', 'hollow'). And the body's build (BUILDS), which every cast
    # renderer reads from the cast_builds.json this tool writes.
    brow: str = ''
    eyeset: str = ''
    nose: str = ''
    mouth: str = ''
    jaw: str = ''
    build: str = ''
    # Drawn as before the variety pass: the people whose looks were settled one by one with the owner (KEPT_FACES).
    classic: bool = False
    # Repainted by the variety pass (everyone it reaches that KEPT_FACES does not keep): their eyes look straight ahead, a moustache
    # droops at its ends, and hair is drawn with the pass's own textures and knots. Anyone else is drawn exactly as before.
    varied: bool = False


# Each row is a character design, rather than an index into a repeated picture.
LOOKS = {
    'borrasca_kyle': Look('#d7ac8b','#846444','part','#d8d4bc','#aa9673','tee','#52677e',eyes='#5d7183',mark='borrasca_kyle',sleeve=4,logical=64),
    'borrasca_kimber': Look('#ddb397','#975739','long','#477d79','#4d6271','jacket','#d8d3b8',eyes='#52745b',mark='borrasca_kimber',sleeve=10,logical=64),
    'borrasca_sheriff': Look('#caa17e','#8d897e','receding','#b09c71','#5f5543','shirt','#bdad70',eyes='#675a46',age=2,beard='moustache',mark='borrasca_sheriff',sleeve=10,logical=64),
    'borrasca_prescott': Look('#d5a38a','#aaa69c','receding','#88433b','#8a7d5c','flannel','#786049',eyes='#62717c',age=2,mark='borrasca_prescott',sleeve=10,logical=64),
    'borrasca_worker': Look('#bc9479','#4a3c31','close','#627174','#4a595d','crew','#be8748',eyes='#514e43',glasses=True,mark='borrasca_worker',sleeve=10,logical=64),
    # 0.4.262 (owner: "the construction workers shouldn't have identical textures"): the second man, older and heavier, in a canvas chore coat and a white hard hat.
    'borrasca_worker_two': Look('#a7765a','#2d2621','close','#6a5a3a','#3b4450','crew','#d7d2c2',eyes='#3f3a33',age=1,beard='chinstrap',mark='borrasca_worker_two',sleeve=10,logical=64),
    'borrasca_eli': Look('#bb8c69','#514031','close','#a76145','#80745c','tee','#aa8e6a',eyes='#635342',sleeve=4,logical=64),
    'borrasca_wren': Look('#dbb78e','#65513f','long','#526986','#514a44','cardigan','#8b9c9d',eyes='#6e7765',mark='freckles',sleeve=10,logical=64),
    # 0.4.438: Kelly grown, found in room 6 on the last night. Her auburn hair and green eyes, freckles, a washed-out shirt and trousers.
    'borrasca_kelly_grown': Look('#d6ab8f','#8a4f35','long','#8a8478','#5e5a52','shirt','#a39d90',eyes='#52745b',mark='freckles',sleeve=10,logical=64),
    # 0.4.439: Dana, from room 2, on the belt on the last night. A woman in her forties, sallow, her long hair going grey; what is
    # left of a smock in rags across her chest and hips, the midriff bare with the navel shaded as the crop top's is, bare arms with
    # strap marks at the wrists and the band on her left, bare shins, felt slippers. Dull eyes straight ahead; on the second sheet
    # they have gone to one side, as they now and then do on the belt.
    'borrasca_dana': Look('#c7a78e','#5f5045','long','#9b968b','#c7a78e','shirt','#77736a',eyes='#5f5d52',age=1,mark='borrasca_dana',sleeve=0,logical=64),
    'borrasca_dana_aside': Look('#c7a78e','#5f5045','long','#9b968b','#c7a78e','shirt','#77736a',eyes='#5f5d52',age=1,mark='borrasca_dana_aside',sleeve=0,logical=64),
    'borrasca_dana_scream': Look('#c7a78e','#5f5045','long','#9b968b','#c7a78e','shirt','#77736a',eyes='#5f5d52',age=1,mark='borrasca_dana_scream',sleeve=0,logical=64),
    'uncanny_waitress': Look('#cba083','#795039','bun','#496d80','#496d80','dress','#e0d4b8',eyes='#596456',age=1,mark='diner_apron',sleeve=4,logical=64),
    'uncanny_second_waitress': Look('#c4ad97','#42312c','bun','#526c79','#526c79','dress','#d5c8ab',eyes='#657068',mark='diner_second',sleeve=4,logical=64),
    'uncanny_second_waitress_split': Look('#c4ad97','#42312c','bun','#526c79','#526c79','dress','#d5c8ab',eyes='#657068',mark='diner_split',sleeve=4,logical=64),
    'uncanny_peeler': Look('#c7a087','#8d8879','receding','#737766','#4f5145','shirt','#a99e7b',eyes='#665d4d',age=2,beard='stubble',sleeve=10,logical=64),
    'uncanny_peeler_exhausted': Look('#c79c82','#8d8879','receding','#5b6254','#484b40','shirt','#a99e7b',eyes='#665d4d',age=2,beard='stubble',mark='cellar_exhausted',sleeve=10,logical=64),
    'uncanny_visitor': Look('#cbb194','#473f37','part','#45494a','#343a3d','coat','#afa78e',eyes='#62685d',age=1,sleeve=11,logical=64),
    'literary_paw_walter': Look('#d6a88a','#cecbc4','receding','#47513c','#5a4c3e','coat','#9e8350',eyes='#5c6c78',age=2,beard='chops',glasses=True,mark='cottage_walter'),
    'literary_paw_ruth': Look('#deb496','#76665a','bun','#523240','#5f4b4e','dress','#d8cebb',eyes='#544a3e',age=2,mark='cottage_apron'),
    'literary_paw_will': Look('#daac8a','#3e2c20','messy','#d6ceba','#585046','braces','#962e28',eyes='#465c42',mark='cottage_braces',sleeve=6),
    'literary_paw_sergeant': Look('#c48868','#968c80','close','#282c3a','#5c5a58','coat','#b09250',eyes='#382c24',age=2,beard='handlebar',mark='cottage_uniform'),
    'literary_paw_messenger': Look('#dcbaa2','#2c241e','part','#201e20','#5b5a59','coat','#242226',eyes='#48423c',beard='pencil',mark='cottage_bowler'),
    # Movie Night (0.4.102): the projectionist, the ticket seller, the Pruitts on the beach and the two in the canoe.
    'literary_movie_ray': Look('#c9a184','#8f887c','receding','#58664d','#3d3a33','cardigan','#c7b98e',eyes='#5d5e52',age=2,glasses=True,beard='walrus',mark='movie_cap'),
    'literary_movie_dot': Look('#d9b096','#a4532f','bun','#a8404a','#423a3c','cardigan','#ecdcb4',eyes='#4e5a48',age=1,mark='movie_badge'),
    'literary_movie_frank': Look('#cf9f7d','#5b4130','part','#3a7c8a','#a08e6a','shirt','#f0d27a',eyes='#4f5f6e',age=1,mark='movie_hawaiian',sleeve=4),
    'literary_movie_june': Look('#e0b89a','#6c4a2e','long','#d6a248','#d6a248','dress','#f2ead2',eyes='#566a50',sleeve=0),
    'literary_movie_jamie': Look('#dcb090','#8c5a2e','messy','#c4463a','#3e5a78','tee','#efe4cc',eyes='#4f6a7a',mark='movie_stripes',sleeve=4),
    'literary_movie_bobby': Look('#c99a78','#2c2219','part','#2d4878','#3a4d68','jacket','#e6d8b0',eyes='#4a3c30',mark='movie_letter'),
    'literary_movie_lynn': Look('#e2bea6','#d6b06a','long','#e8c6cf','#394c66','knit','#f6eef0',eyes='#5b7090',mark='freckles'),
    # Costume Night (0.4.103): Hank, who judges, and the twelve entrants, every one of them dressed as the Lake Witch.
    'literary_costume_hank': Look('#cfa688','#bdb8ae','receding','#6a5a46','#3f3a34','cardigan','#d7c79e',eyes='#5a6066',age=2,glasses=True,beard='horseshoe',mark='movie_badge'),
    'literary_costume_tina': Look('#e0b89c','#18181a','long','#1d1e22','#26272b','dress','#4a4d55',eyes='#4e5a48',sleeve=6,costume='yarn bags',number=1),
    'literary_costume_danny': Look('#ddb294','#6a4a2c','messy','#d9d6ca','#4a5560','ragged','#5d7a3a',eyes='#5a6a7a',costume='sheet',number=2),
    'literary_costume_ron': Look('#c99a7a','#1e1d1c','long','#8f7a96','#3e4652','coat','#c9b9cc',costume='mask',number=3),
    'literary_costume_kaylee': Look('#e6c2a6','#5e9a3a','long','#2b2d33','#2b2d33','dress','#4c7a33',sleeve=6,costume='paint',number=4),
    'literary_costume_marcus': Look('#b98a66','#2a211b','short','#3c4130','#4a4f32','shirt','#5c6e34',costume='weed',number=5),
    'literary_costume_shelly': Look('#e8cdb8','#141416','long','#6d6f73','#6d6f73','dress','#9a9da2',eyes='#3e3e44',sleeve=0,costume='pale',number=6),
    'literary_costume_owen': Look('#d8ae8e','#4a3324','short','#7a5a3a','#4d5a66','tee','#c8a070',sleeve=4,costume='cardboard',number=7),
    'literary_costume_brooke': Look('#d9b090','#6e8f3c','long','#2f6a8a','#33434f','tee','#7aa04a',sleeve=4,costume='mop',number=8),
    'literary_costume_wes': Look('#c69878','#151515','short','#5e6266','#3a3f45','jacket','#8a8e92',costume='hood',number=9),
    'literary_costume_rosa': Look('#c99b7d','#101012','long','#c3c9c8','#c3c9c8','dress','#9aa6a8',sleeve=0,costume='yarn gown',number=10),
    'literary_costume_pip': Look('#dcb092','#7a5634','messy','#c05a8a','#4a5866','tee','#e0d0d8',sleeve=4,costume='pillow',number=11),
    'literary_costume_lyle': Look('#c4977a','#121212','long','#b6566c','#3d5170','dress','#e6c6a0',beard='full',sleeve=6,costume='flowers',number=12),
    # Winter Lake (0.4.104): Bud, Hank, Clay and Lonnie from the shallows, that winter: coats, knit caps, scarves and mittens.
    'literary_winter_bud': Look('#c39a77','#55402d','messy','#8f2b26','#3b3e45','flannel','#2b4f86',mark='winter',sleeve=11,scarf='#d8c9a6'),
    'literary_winter_hank': Look('#d8ae8e','#a4562e','short','#2a3550','#4a4339','jacket','#b8392e',eyes='#5a6a4a',mark='winter',sleeve=11,scarf='#e6dcc4'),
    'literary_winter_clay': Look('#d2a684','#c9a35a','messy','#7a5a38','#34383f','jacket','#d4a640',eyes='#506a80',mark='winter',sleeve=11,scarf='#5a7a4a'),
    'literary_winter_lonnie': Look('#bf9171','#2f241d','close','#4a5a3c','#3d4148','jacket','#6a6a72',eyes='#4a3c30',mark='winter',sleeve=11,scarf='#9a3a30'),
    # Usher (0.4.182): Roderick, cadaverous, the hair floating rather than falling, a frock coat and a pale stock at the throat.
    # 0.4.209, the closing hall: Chad and Daisy Navidson, at the end of the long dark hall (stranger phases 39 and 40, child scale).
    'literary_closing_chad': Look('#d6ac8c','#5a3a24','messy','#3f5f86','#3b4656','tee','#c9d2dc',eyes='#56677a',sleeve=4),
    'literary_closing_daisy': Look('#e0bc9f','#8a5c36','long','#c97f95','#7b8fa8','dress','#f0e2e6',eyes='#5f7064',sleeve=4),
    # Polybius (0.4.217): the two men in suits by the black cabinet, on stranger phases forty-one and forty-two.
    'literary_polybius_a': Look('#c9a283','#2a2622','close','#16171b','#141519','suit','#e6e6e8',eyes='#3a3a3a',age=1,glasses=True),
    'literary_polybius_b': Look('#94684c','#1c1a18','receding','#1a1b20','#16171b','suit','#dcdcde',eyes='#2c2a28',age=2),
    # 0.4.221 (owner: "add npcs playing unused games"): the arcade's three regulars, each at their own cabinet (stranger phases
    # forty-seven to forty-nine): a denim jacket, a red tee, a knit sweater and glasses.
    'literary_polybius_teen': Look('#d2a283','#3a2a20','messy','#b0302a','#2a2a30','shirt','#f0e8d8',eyes='#5a5040',mark='pizza_visor',sleeve=4),
    # Vacant Possession (0.4.228): the tenant, in a cardigan, on moving day.
    'literary_vacant_tenant': Look('#c8a08a','#cfcac2','bun','#7a5a62','#4a4440','cardigan','#d8ccb0',eyes='#5a5c5a',age=2,glasses=True),
    # The last swimmer (0.4.227): the pool's attendant, and the one still in the water.
    'literary_swimmer_attendant': Look('#c39a7c','#b8b4ac','receding','#e8e4d8','#2e3a4a','tee','#2a3a5a',eyes='#5a5e58',age=2,mark='whistle',sleeve=4),
    'literary_swimmer_swimmer': Look('#e4ddd6','#1e1c1e','short','#1c2230','#1c2230','swim','#d8dcd8',eyes='#2a2e32',mark='swim_cap',sleeve=0),
    # The window cleaner (0.4.251): a navy boiler suit, a cloth cap, the harness's yellow straps over it.
    'literary_window_cleaner': Look('#b68a6c','#3a2c22','short','#2e4a66','#24384e','crew','#d8b83a',eyes='#4a5650',age=1,beard='shadow',mark='movie_cap',sleeve=10),
    # The Night Operator (0.4.252): a cardigan over a blouse, reading glasses, hair pinned back; in a switchboard headset, and with it hung up.
    'literary_night_operator': Look('#c69c7e','#6a5a4c','bun','#5a4e5e','#33303a','cardigan','#d8ccb6',eyes='#4e5a58',age=2,glasses=True,mark='headset'),
    'literary_night_operator_bare': Look('#c69c7e','#6a5a4c','bun','#5a4e5e','#33303a','cardigan','#d8ccb6',eyes='#4e5a58',age=2,glasses=True),
    # After the People Lights (0.4.253): Kelly in her sweater and jeans, Mark in his work flannel, her father Stan in his jacket.
    'literary_people_kelly': Look('#d4ae94','#5a3a26','long','#7a6a88','#38404e','knit','#d8d0c4',eyes='#4a5a62'),
    'literary_people_kelly_m': Look('#d4ae94','#5a3a26','short','#7a6a88','#38404e','knit','#d8d0c4',eyes='#4a5a62',beard='stubble'),
    'literary_people_mark': Look('#c09878','#2e241c','short','#5a4a3a','#2e3640','flannel','#8a3a30',eyes='#4a4a40',beard='patchy'),
    'literary_people_stan': Look('#c8a088','#c2bcb2','receding','#5a5e48','#3a3a36','jacket','#a89a7a',eyes='#5a5c58',age=2),
    # A Place for You (0.4.257): Mara in her cardigan over a work dress, her hair pinned up; Kit in a jacket for going.
    'literary_place_mara': Look('#cfa088','#5c4030','bun','#6a7a5c','#3c3632','cardigan','#d8cbb0',eyes='#4e5a4c',age=1),
    'literary_place_kit': Look('#d8b098','#2e2620','messy','#3a4c6a','#2e3238','jacket','#c89a44',eyes='#4a5a6a'),
    # 0.4.688: Theo, let in: Mara's brother, her eyes; the work shirt of his photograph, its collar showing; tired, a day's shadow.
    'literary_place_theo': Look('#c99a7c','#4a3a2a','short','#5a6a7a','#3a3632','flannel','#d8d0c0',eyes='#4e5a4c',age=1,beard='shadow'),
    # 0.4.264, Johnny Truant: tired skin, a worn face a little uneven, stubble, a worn jacket, ink on his hands. The leer is the same face
    # with the eye on its showing side narrowed and that corner of the mouth pulled up, tight.
    'literary_truant': Look('#c49a80','#3b2f28','messy','#4f4840','#33343a','jacket','#7d6f5c',eyes='#4f5650',age=1,beard='stubble',mark='truant'),
    'literary_truant_leer': Look('#c49a80','#3b2f28','messy','#4f4840','#33343a','jacket','#7d6f5c',eyes='#4f5650',age=1,beard='stubble',mark='truant_leer'),
    # Second Person (0.4.274): Iris Dunne across the landing, in her cardigan and glasses, her grey hair pinned; Sam from the resident's work, in a jacket for an evening out.
    'literary_flat_iris': Look('#d9b39e','#bab4ac','bun','#7a5468','#4a4440','cardigan','#d3c8b2',eyes='#5a6070',age=2,glasses=True),
    'literary_flat_sam': Look('#8e5f45','#221a16','close','#4d6a78','#2c3038','jacket','#d8d0c0',eyes='#3a3029'),
    # 0.4.640: the other guests by the House's read of who the reader is drawn to. Dev and Hannah from work, dressed for supper;
    # Marcus in what he has been living in on a friend's settee.
    'literary_flat_dev': Look('#b07a56','#1e1814','part','#5a4a6a','#2c2e36','shirt','#e2dcd0',eyes='#3a3029',beard='stubble'),
    'literary_flat_hannah': Look('#e0b294','#6a4430','ponytail','#7a5a48','#33343c','knit','#d8ccb4',eyes='#4a5a62'),
    'literary_flat_marcus': Look('#c99a78','#3a2c22','messy','#5c6650','#3a3e44','hoodie','#a8ad9e',eyes='#4e4636'),
    # 0.4.641 (docs/SLEEPING_KING_0_4_641.md): the King of the ruled country, asleep under his tree: an old man in a long robe with
    # a worn gilt hem, slippers, a full beard gone white, and a tall night-cap pulled down to his brows (its tip and tassel are the
    # renderer's; the hat layer carries the cap's band and crown).
    'literary_king': Look('#e2b89c','#d8d4cc','receding','#9a2a26','#7e221f','coat','#c9a84a',eyes='#5a5246',age=2,beard='full',mark='king_nightcap',sleeve=11),
    # 0.4.643 (docs/SLEEPING_KING_0_4_643.md): the two brothers in the wood, grown men alike as two buttons: round, red-cheeked, in
    # old-fashioned skeleton suits buttoned to the trousers, with wide white collars, one embroidered DUM and the other DEE.
    'literary_king_dum': Look('#e8c0a2','#7a5636','close','#c99a3a','#5a4632','coat','#f2ece0',eyes='#4a3e30',age=1,mark='king_brother_dum',sleeve=11),
    'literary_king_dee': Look('#e8c0a2','#7a5636','close','#c99a3a','#5a4632','coat','#f2ece0',eyes='#4a3e30',age=1,mark='king_brother_dee',sleeve=11),
    # 0.4.644: the Queen on the hill, a chess queen in a long gown with a crown; and the Guard on the train, in uniform under a paper cap.
    'literary_king_queen': Look('#e6bea4','#3a2a24','long','#a8302b','#7e221f','dress','#d8b04a',eyes='#3e3630',age=1,mark='king_queen',sleeve=11),
    'literary_king_guard': Look('#d8a888','#6a6058','close','#3a3e4a','#2e323c','uniform','#c9a84a',eyes='#4a4a44',age=2,beard='moustache',mark='king_guard',sleeve=11),
    # 0.4.645: the Caterpillar on the mushroom, an old man in a long coat ringed round in segments like its namesake, a full beard.
    'literary_king_caterpillar': Look('#d2b896','#3e4630','close','#5f8a3c','#47692c','coat','#9cc064',eyes='#2c2c24',age=3,beard='full',mark='king_caterpillar',sleeve=11),
    # 0.4.646: the court of cards on the sixth square: the King and Queen of Hearts in their cards, the herald, and the Cat (a head).
    'literary_king_hearts_king': Look('#e0b090','#d8d4c8','short','#b8323a','#7a1e22','coat','#d8b04a',eyes='#3e3630',age=3,beard='full',mark='hearts_king',sleeve=11),
    'literary_king_hearts_queen': Look('#e8c0a2','#2a201c','long','#b8323a','#7a1e22','dress','#d8b04a',eyes='#3e3630',age=2,mark='hearts_queen',sleeve=11),
    'literary_king_herald': Look('#d8a888','#4e3a2c','close','#ece6d8','#3a2e2a','uniform','#b8323a',eyes='#4a4a44',age=1,mark='hearts_herald',sleeve=11),
    'literary_king_cat': Look('#c8843e','#c8843e','close','#c8843e','#c8843e','shirt','#e8d0a0',eyes='#d8c040',mark='king_cat'),
    # 0.4.647: the Knight in the forest on the seventh square: an old soldier in plate that has seen a good many falls, its steel
    # dented and dull, under a short pale surcoat checked at the hem like a board; a helmet with its visor up, a long grey moustache.
    'literary_king_knight': Look('#dcb49a','#b8b4ac','close','#b4b8be','#8e9298','uniform','#ece6d6',eyes='#4e5a62',age=2,beard='moustache',mark='king_knight',sleeve=11),
    # 0.4.633, spring: the letting agent with the clipboard, in a suit off the peg, collar open, hair cut short for work.
    'literary_flat_agent': Look('#c4906e','#5a3a24','short','#2e3a52','#262c38','suit','#e8e4dc',eyes='#4a5a62'),
    # Speak Up (0.4.327): the four at the table. Joan, grey and sure, answers for the guest; Pat in a knit and glasses contradicts her;
    # Dell, stubbled, in flannel, sits in the chair across the way on; Ruth, opposite the guest, is the one who looks at them.
    'literary_supper_joan': Look('#d6b098','#9a948c','short','#6a3a42','#3a3638','cardigan','#d8ccb6',eyes='#5a5a52',age=2),
    'literary_supper_pat': Look('#c4987c','#4a3a2c','receding','#3e5a4a','#33363c','knit','#c9bc9f',eyes='#4e5a50',age=1,glasses=True),
    'literary_supper_dell': Look('#9a6a4c','#241c18','short','#7a3a2a','#2e3238','flannel','#d0c4a8',eyes='#3a3028',age=1,beard='short'),
    'literary_supper_ruth': Look('#e0bea2','#2a2220','long','#4a5a7a','#2e3440','shirt','#d8d0c0',eyes='#4a5a6a'),
    # The familiar kitchen's visitors (0.4.331): Holloway at the table, his own look on the cast's layout.
    'literary_kitchen_holloway': Look('#b98b69','#5a4230','part','#5b6148','#51483a','field','#b49355',age=1,beard='chinstrap'),
    # The Supper (0.4.348): the Marsh household and their guest. Ida in her apron, Royce in his work flannel, Del, Nana in her cardigan, and Corinne in the jacket she walked up through the corn in.
    'literary_marsh_ida': Look('#d9b49a','#6e5a48','bun','#7a4a3a','#3a3430','apron','#d8ccb0',eyes='#5a6050',age=1),
    'literary_marsh_royce': Look('#c99a78','#8a8478','receding','#4a5a3e','#3a3e44','flannel','#c8bca0',eyes='#4a4a40',age=2,beard='walrus'),
    'literary_marsh_del': Look('#d0a284','#7a5232','messy','#8a3a2e','#2e3a4a','flannel','#d0c4a8',eyes='#4e5a50',beard='stubble'),
    'literary_marsh_nana': Look('#e2c2aa','#d8d4cc','bun','#5a4a6a','#3a3640','cardigan','#cfc4b0',eyes='#5a5a52',age=2,glasses=True),
    'literary_marsh_corinne': Look('#8a5a40','#1e1814','ponytail','#3e6a6e','#2a2e38','jacket','#d8d0c0',eyes='#3a2a20'),
    # The Last Crossing (0.4.351): Vera, the keeper of the flood station, in her work coat over a cardigan, her hair cut short and gone grey.
    'literary_crossing_vera': Look('#d6ae90','#a8a296','short','#4e5a44','#3a3834','coat','#cfc3a2',eyes='#566660',age=2),
    # 0.4.349, In the Tall Grass: the driver of the car that pulls over, in a work jacket, on stranger phase 115.
    'literary_grass_driver': Look('#c49a7a','#4a3a2e','short','#6a5a3e','#3a3c42','jacket','#cfc4a8',eyes='#4a4a42',age=1,beard='stubble'),
    # Last Weekend at Pinehook (0.4.364), on stranger phases 117 to 122: Casey in a loud short-sleeved shirt; Jude in his jacket, and in the
    # costume, a boiler suit and a pale full-head rubber mask with crooked eyeholes, and the costume with the mask pulled off; Nina in a knit;
    # Len, the owner, in a work flannel. Whoever wears the costume looks the same in it.
    'literary_pinehook_casey': Look('#d2a283','#5a3a22','messy','#3a6a8a','#3a3f48','shirt','#e8d8b0',eyes='#4e5a62',sleeve=4),
    'literary_pinehook_jude': Look('#8e5f45','#1e1814','close','#4a4a52','#2e3238','jacket','#c8c0b0',eyes='#3a3029',beard='shadow'),
    'literary_pinehook_masked': Look('#d8d2c0','#d8d2c0','close','#3a3c34','#3a3c34','crew','#5a5c52',eyes='#141414',costume='slasher',sleeve=10),
    'literary_pinehook_coverall': Look('#8e5f45','#1e1814','close','#3a3c34','#3a3c34','crew','#5a5c52',eyes='#3a3029',beard='shadow',sleeve=10),
    'literary_pinehook_nina': Look('#dcb49a','#2a2220','long','#5a4a5e','#2e3440','knit','#d8d0c0',eyes='#4a5a52'),
    'literary_pinehook_len': Look('#c8a088','#a8a49a','receding','#6a5a3a','#3a3c40','flannel','#a89a7a',eyes='#5a5c58',age=2,beard='shadow'),
    # The Drawing (0.4.407): the village in the square. Mr. Albright in his shirtsleeves with the list, Mr. Rudd the postmaster in his
    # cardigan and glasses, Nell Garrow in her apron, Dale Garrow in his work flannel, Bess their daughter, Old Mr. Pike in his good
    # coat, Mrs. Dunn in her cardigan, and Ricky with his pockets full.
    'literary_drawing_albright': Look('#d6ae90','#5a4a3a','part','#e2ddd0','#3a3c44','shirt','#6a6e7a',eyes='#4a5a5a',age=1),
    'literary_drawing_rudd': Look('#c99a78','#8a8478','receding','#5a6a7a','#3a3e44','cardigan','#cfc4b0',eyes='#4a4a40',age=2,glasses=True),
    'literary_drawing_nell': Look('#e0b896','#8a4a2a','bun','#b8645a','#4a4038','apron','#f0e6d0',eyes='#4a6050'),
    'literary_drawing_dale': Look('#c99878','#5a3a22','short','#5a6a4a','#3a3e48','flannel','#c8bca0',eyes='#4e5a50',beard='stubble'),
    'literary_drawing_bess': Look('#e2c2a6','#a86a3a','ponytail','#6a8aaa','#3a4a5a','tee','#f0e6d0',eyes='#4a6a5a',sleeve=4,face_style='child'),
    'literary_drawing_pike': Look('#d8b49a','#e0ddd4','receding','#4a4038','#3a3630','coat','#bfb39a',eyes='#5a5a52',age=2,beard='walrus'),
    'literary_drawing_dunn': Look('#d2a283','#7a7a74','bun','#6a5a7a','#3a3640','cardigan','#cfc4b0',eyes='#5a5a52',age=2),
    'literary_drawing_ricky': Look('#c48a68','#3a2a1e','messy','#8a3a2e','#2e3a4a','tee','#d8d0c0',eyes='#3a3029',sleeve=4,face_style='child'),
    # 0.4.408, The House on the Corner: the girl with one arm (her left is not drawn; her sleeve is pinned), her brother, their friend, and her brother older.
    'literary_corner_romina': Look('#c9967a','#2a1e18','braids','#d8b84a','#3a3a44','dress','#f0e6d0',eyes='#3a2e26',sleeve=4,face_style='child'),
    'literary_corner_nacho': Look('#c48e6c','#2a1e18','messy','#3a5a7a','#2e3440','tee','#d8d0c0',eyes='#3a2e26',sleeve=4,face_style='child'),
    'literary_corner_luli': Look('#e0b896','#6a3a22','ponytail','#c8607a','#3a4a5a','tee','#f0e6d0',eyes='#4a5a4a',sleeve=4,face_style='child'),
    'literary_corner_nacho_grown': Look('#c48e6c','#2a1e18','short','#4a4a52','#2e3440','jacket','#8a8478',eyes='#3a2e26',beard='stubble'),
    # Bike night (0.4.476): Gus, in his windbreaker, his glasses and his ball cap; and without the cap, once it has been taken.
    'literary_bike_gus': Look('#dcb090','#8a5a2e','messy','#2f7f86','#3a4f6e','jacket','#b23a30',eyes='#4f6a7a',glasses=True,mark='bike_cap',sleeve=10,face_style='child'),
    'literary_bike_gus_bare': Look('#dcb090','#8a5a2e','messy','#2f7f86','#3a4f6e','jacket','#b23a30',eyes='#4f6a7a',glasses=True,sleeve=10,face_style='child'),
    # 0.4.479, Bike night: the three who come to the park. Children, a little bigger than the readers (the owner: "i'd probably assume
    # him/the rest of the cast of playground kids and bullies as such"). Tully in a denim jacket with its sleeves cut off, and again in
    # Gus's cap once he has taken it (the cap's own colour is the accent, so his is Gus's); Ray-Ray in plaid; Duff in a sweatshirt.
    # 0.4.480: Tully in a black T-shirt with a skull on it whose eyes are fire, and jeans out at the knees; Ray-Ray in a hooded
    # sweatshirt and track pants; Duff in a football jersey over a long-sleeved shirt.
    'literary_bike_tully': Look('#d2a07c','#2a2320','messy','#1d1d22','#33405a','tee','#b23a30',eyes='#4a5a3a',sleeve=4,face_style='child',print='skull_fire',rips=True,shoes='#e4e0d4'),
    'literary_bike_tully_cap': Look('#d2a07c','#2a2320','messy','#1d1d22','#33405a','tee','#b23a30',eyes='#4a5a3a',mark='bike_cap',sleeve=4,face_style='child',print='skull_fire',rips=True,shoes='#e4e0d4'),
    'literary_bike_ray': Look('#e3b896','#c9a24a','short','#7c2f3c','#26282e','hoodie','#e8e2d2',eyes='#5a6a7a',sleeve=11,face_style='child',stripe='#e8e2d2',shoes='#d6d2c6'),
    'literary_bike_duff': Look('#c99272','#5a3a22','close','#285a3e','#6a6250','jersey','#ecdfae',eyes='#3d4a3a',sleeve=5,face_style='child',jersey=66,under='#d4d0c2',shoes='#26262a'),
    # 0.4.485, Bike night's people on the pavements. Costume Night's skins are entrants in a contest, each with a number pinned on, and
    # every one of them is dressed as the same drowned girl; these are a town's Halloween. Four children out for sweets: a bedsheet
    # ghost, a skeleton, a pumpkin on a shirt, a vampire. Six teenagers in the theater's line: a rubber monster mask, a painted
    # skull, a cardboard robot, a mummy, a cat, a scarecrow. And four who are not dressed up, on the hoods of two cars.
    'literary_calder_ghost': Look('#dcb090','#6a4a2c','short','#eceae2','#e2e0d8','tee','#cfcdc4',eyes='#4a5a6a',sleeve=11,face_style='child',costume='ghost',shoes='#34343a'),
    'literary_calder_skeleton': Look('#e2ba9c','#2a2320','short','#17171a','#17171a','hoodie','#e9e7dd',eyes='#4a5a3a',sleeve=11,face_style='child',costume='skull',print='bones',stripe='#e9e7dd',shoes='#17171a'),
    'literary_calder_pumpkin': Look('#d8a888','#8a5a2e','messy','#e07a1c','#3e5a34','tee','#2a2a2a',eyes='#4f6a7a',mark='freckles',sleeve=4,face_style='child',print='jack',shoes='#d6d2c6'),
    'literary_calder_vampire': Look('#ece2da','#141416','short','#1a1a1e','#1a1a1e','coat','#a8242c',eyes='#5a3a3a',sleeve=11,face_style='child',costume='vampire',shoes='#17171a'),
    'literary_calder_monster': Look('#c99a7a','#1e1d1c','short','#8a3a2e','#3e4652','flannel','#d8c8a8',costume='mask',sleeve=10),
    'literary_calder_skull': Look('#d9b090','#3a2a1e','long','#17171a','#22242a','tee','#e9e7dd',eyes='#4a5a4a',sleeve=4,costume='skull',print='bones'),
    'literary_calder_robot': Look('#d8ae8e','#4a3324','short','#9a9ea4','#5a5e66','crew','#d23a30',sleeve=10,costume='cardboard',print='dials'),
    'literary_calder_mummy': Look('#d2a888','#2a211b','close','#ddd6c2','#ddd6c2','tee','#b9b09a',eyes='#4a5a3a',sleeve=11,costume='wraps'),
    'literary_calder_cat': Look('#e0bc9f','#1a1818','ponytail','#1c1c20','#1c1c20','knit','#3a3a40',eyes='#5a7a4a',sleeve=11,costume='cat'),
    'literary_calder_scarecrow': Look('#d6ac8c','#c9a24a','messy','#7a5a3a','#3e5a78','flannel','#c8a23a',eyes='#56677a',sleeve=10,costume='scarecrow patches'),
    # 0.4.675 (owner: "maybe render them without costumes too? After the scene has shifted to day"): the ten in costume, the morning
    # after, in what they wore under it: each the same face, hair and build, the costume and its print gone. The client wears these
    # for a reader whose night has turned to dawn (client.LiteraryRenderers, BikeNightMistClient.morning).
    'literary_calder_ghost_day': Look('#dcb090','#6a4a2c','short','#5a7a9a','#3e4652','tee','#cfcdc4',eyes='#4a5a6a',sleeve=4,face_style='child',shoes='#34343a'),
    'literary_calder_skeleton_day': Look('#e2ba9c','#2a2320','short','#3e4a3a','#2e3440','hoodie','#9a9e8a',eyes='#4a5a3a',sleeve=11,face_style='child',shoes='#17171a'),
    'literary_calder_pumpkin_day': Look('#d8a888','#8a5a2e','messy','#a8463a','#3e5a34','tee','#2a2a2a',eyes='#4f6a7a',mark='freckles',sleeve=4,face_style='child',shoes='#d6d2c6'),
    'literary_calder_vampire_day': Look('#ece2da','#141416','short','#4a4f58','#2e3440','jacket','#9aa0a8',eyes='#5a3a3a',sleeve=11,face_style='child',shoes='#17171a'),
    'literary_calder_monster_day': Look('#c99a7a','#1e1d1c','short','#8a3a2e','#3e4652','flannel','#d8c8a8',sleeve=10),
    'literary_calder_skull_day': Look('#d9b090','#3a2a1e','long','#3a3d44','#22242a','tee','#9a9ea4',eyes='#4a5a4a',sleeve=4),
    'literary_calder_robot_day': Look('#d8ae8e','#4a3324','short','#6a7a5a','#5a5e66','crew','#d8d0b8',sleeve=10),
    'literary_calder_mummy_day': Look('#d2a888','#2a211b','close','#8a6a4a','#3b4656','tee','#b9b09a',eyes='#4a5a3a',sleeve=11),
    'literary_calder_cat_day': Look('#e0bc9f','#1a1818','ponytail','#6a5a7a','#26282e','knit','#d8d0c8',eyes='#5a7a4a',sleeve=11),
    'literary_calder_scarecrow_day': Look('#d6ac8c','#c9a24a','messy','#7a5a3a','#3e5a78','flannel','#c8a23a',eyes='#56677a',sleeve=10),
    'literary_calder_letterman': Look('#d8ae8e','#5a3a24','short','#2f4a8a','#3b4656','jacket','#e8e2d2',eyes='#56677a',mark='movie_letter',sleeve=10),
    'literary_calder_denim': Look('#c48e6c','#2a1e18','long','#5a7a9a','#26282e','jacket','#e8e0c8',eyes='#3a2e26',sleeve=10),
    # And two on the other car's hood: a striped sweater, and a hood with a ball cap.
    'literary_calder_sweater': Look('#e2bc9e','#8a4a2a','ponytail','#7a2f3c','#3a4a66','knit','#e8dcc0',eyes='#4a6a5a',mark='movie_stripes',sleeve=11),
    # 0.4.488: the grocery's stock boy, in the store's apron.
    'literary_calder_stock': Look('#d8ae8e','#3a2a1e','short','#e8e4d8','#2e3440','apron','#2f6a4a',eyes='#4a5a4a',sleeve=4,shoes='#d6d2c6'),
    'literary_calder_cap': Look('#b8845e','#1e1a16','close','#4a4f58','#2e3440','hoodie','#2f6a4a',eyes='#3a2c22',mark='bike_cap',sleeve=11,shoes='#d6d2c6'),
    # 0.4.499, the Hollow's witch: a long face the colour of old leaves, hair down her back, all in black. Her hat and her broom
    # are their own model and sheet (tools/draw_calder_specters_art.py).
    'literary_hollow_witch': Look('#8fa67c','#1b1a20','long','#18171d','#18171d','knit','#2c2834',eyes='#d9c64a',age=2,sleeve=11,shoes='#121114'),
    # 0.4.500, the Hollow's ghosts: three of the hill's dead in what they were buried in, every part of them the colour of
    # the mist. They are drawn half there (LiteraryActor.fade).
    'literary_hollow_ghost_a': Look('#d3dadd','#c2c9cd','long','#ccd3d7','#bec6ca','dress','#a9b1b6',eyes='#2b3338',age=1,sleeve=11,face_style='frail',shoes='#b8c0c4'),
    'literary_hollow_ghost_b': Look('#cfd6d9','#9aa3a8','short','#b6bec3','#a8b0b5','coat','#8e979c',eyes='#2b3338',age=2,sleeve=11,face_style='frail',shoes='#97a0a5'),
    'literary_hollow_ghost_c': Look('#d7dee1','#b9c1c5','close','#c3cbcf','#b2babf','shirt','#9da6ab',eyes='#2b3338',age=2,beard='full',sleeve=9,face_style='frail',shoes='#a2abb0'),
    # 0.4.501, the Hollow's werewolf: fur where skin would be, and on his face; what is left of a shirt and a pair of jeans.
    # His muzzle, ears and tail are their own model and sheet (tools/draw_calder_specters_art.py).
    'literary_hollow_wolf': Look('#6a5240','#4a382a','messy','#7c2e2a','#39465a','flannel','#2a2422',eyes='#e0b63a',age=1,beard='full',sleeve=5,rips=True,shoes='#5a4636'),
    # 0.4.502, the Hollow's headless rider: all in one dark cloth to the wrists, gloves, boots; nothing at his collar. His head
    # is not drawn. His horse is its own model and sheet (tools/draw_calder_specters_art.py).
    'literary_hollow_rider': Look('#24242c','#1a1a1c','short','#2c2c36','#24242c','knit','#3f414d',eyes='#2a2a2e',age=1,sleeve=11,shoes='#15151a'),
    # 0.4.503, what jumps out in the Hollow: a ghoul, grey and thin in what is left of a shirt, and a goblin, small, the colour
    # of new leaves, in a sack of a shirt. Both barefoot.
    'literary_hollow_ghoul': Look('#8d9884','#565b4e','close','#6e6959','#58544a','shirt','#48443a',eyes='#d6d09c',age=2,sleeve=5,face_style='frail',rips=True,shoes='#8d9884'),
    'literary_hollow_goblin': Look('#6c9848','#1e2416','messy','#5c4832','#40362a','tee','#2a2418',eyes='#e6d048',sleeve=4,face_style='child',shoes='#6c9848'),
    # 0.4.524, the Pell house (docs/PELL_HOUSE_PEOPLE_0_4_524.md). June: a cardigan with its sleeves pushed up, her reading glasses
    # on their chain hanging on her front, and paint at the quick of two nails of her right hand that never quite comes off.
    'literary_pell_june': Look('#dcae90','#8e7258','bun','#a99a74','#55534d','cardigan','#ece4d0',eyes='#5d6a58',age=1,mark='pell_june',sleeve=7,shoes='#4a4440'),
    # 0.4.533 (docs/PELL_HOUSE_WEEK_0_4_533.md): June at first light a week in, going down to swim her lengths. A rubber swimming cap
    # over her hair and an old one-piece, faded at the front, her arms and legs bare and her feet too, the paint still at her nails.
    # Robe: walking to the water and back, her towelling robe over it, its sleeves to the elbow, worn open (the cast's coat). Swim:
    # in the water, the robe left on the chair.
    # 0.4.535 (docs/PELL_HOUSE_HAND_0_4_535.md): June a week in, after the laundry: as by day, her right hand wrapped in a tea towel
    # from the wrist over the knuckles.
    'literary_pell_june_hand': Look('#dcae90','#8e7258','bun','#a99a74','#55534d','cardigan','#ece4d0',eyes='#5d6a58',age=1,mark='pell_june_hand',sleeve=7,shoes='#4a4440'),
    'literary_pell_june_robe': Look('#dcae90','#8e7258','bun','#3f5f6c','#3f5f6c','swim','#7d9aa2',eyes='#5d6a58',age=1,mark='pell_june_robe',sleeve=6),
    'literary_pell_june_swim': Look('#dcae90','#8e7258','bun','#3f5f6c','#3f5f6c','swim','#7d9aa2',eyes='#5d6a58',age=1,mark='pell_june_swim',sleeve=0),
    # Tilly: a sunhat she keeps on outside, a backpack with a keyring on its pocket. Her cane is in her hand (PellPeople).
    'literary_pell_tilly': Look('#e2b998','#b5895a','long','#e4c86a','#4e6684','tee','#f2ecd8',eyes='#5a6a7a',mark='pell_tilly',sleeve=4,face_style='child',shoes='#d8d4c8'),
    # Callum: barefoot, in a jumper and trousers that were somebody else's first; his hair wet, and the jumper wet where it drips.
    'literary_pell_callum': Look('#d6ae8e','#241f1c','messy','#7c8a76','#5f5a4e','knit','#a4ad9c',eyes='#4a5244',mark='pell_callum',sleeve=11,face_style='child'),
    # 0.4.541 (docs/PELL_HOUSE_DAWN_0_4_541.md): Callum at first light on the front step, as he is, with his shoes on: scuffed canvas,
    # laced.
    'literary_pell_callum_shoes': Look('#d6ae8e','#241f1c','messy','#7c8a76','#5f5a4e','knit','#a4ad9c',eyes='#4a5244',mark='pell_callum',sleeve=11,face_style='child',shoes='#6a5c4c'),
    # Gail: a lanyard and the card on it. Her folder is in her hands (PellPeople).
    'literary_pell_gail': Look('#b98966','#2e241e','part','#5f7088','#3a3c44','shirt','#e8e2d4',eyes='#3e3226',mark='pell_gail',sleeve=10,shoes='#2a2624'),
    # 0.4.540 (docs/PELL_HOUSE_FREEZER_0_4_540.md): Nessa, as she is in the freezer: the face of every photograph in the house (dark hair
    # to her shoulders), the skin gone pale with cold, her party dress from the birthday tapes, her feet bare, and frost in her hair.
    'literary_pell_nessa': Look('#e6d6cc','#2a1e18','long','#cfa6bc','#cfa6bc','dress','#efe2e8',eyes='#4a3a2e',mark='pell_nessa',sleeve=4,face_style='child',shoes='#e6d6cc'),
    # 0.4.602, The Ones Already Inside (docs/THE_ONES_ALREADY_INSIDE_PLAN.md): the four, and the failed bodies.
    # Rae, Dan's friend from outside, in the coat she came in.
    'literary_lodging_rae': Look('#a8785a','#2c221e','ponytail','#7a5c46','#3a3c44','coat','#c8b48a',eyes='#3e3228',age=1,shoes='#3a3230'),
    # Dan, on the hall bench in his coat: shaved, his hair cut and parted. He has had a life outside.
    'literary_lodging_dan': Look('#d2a686','#5e4a38','part','#4e5864','#3c3a36','coat','#b9ad92',eyes='#56626c',age=1,level_eyes=True),
    # Vera, who keeps the house: her hair pinned up, a dark dress to the ankle under an apron.
    'literary_lodging_vera': Look('#dcbda6','#9a958c','bun','#3e444c','#3e444c','dress','#e8e3d6',eyes='#4e5a64',age=2,mark='cottage_apron',sleeve=10,shoes='#2a2826'),
    # Daniel: the same man, kept in one room for years. The same hair gone long and the same eyes; a beard; the skin of somebody
    # who has not been out; a shirt washed grey.
    'literary_lodging_daniel': Look('#d9c4b2','#5e4a38','long','#a39f94','#55524b','ragged','#8a867a',eyes='#56626c',age=1,beard='full',mark='lodging_daniel',sleeve=6,level_eyes=True),
    # 0.4.622, A Little Longer (docs/A_LITTLE_LONGER_PLAN.md): Rowan, who repairs radios, in the two casts the House may choose
    # between. The same work: a shirt with its sleeves turned back, a canvas bib apron with a pencil and a screwdriver in its pocket.
    'literary_longer_rowan_woman': Look('#c8936e','#3e2c22','ponytail','#6b786a','#3a3c40','shirt','#7a5a3e',eyes='#4a3e30',mark='longer_rowan',sleeve=6,shoes='#3a3028'),
    'literary_longer_rowan_man': Look('#b48868','#2e241e','short','#5d6b7a','#3a3c40','shirt','#7a5a3e',eyes='#3e3a30',beard='shadow',mark='longer_rowan',sleeve=6,shoes='#3a3028'),
    # 0.4.628: the same two with the apron hung up and the coat from the hook on, its dark wool the hook's own coat, the shirt at the collar
    'literary_longer_rowan_woman_coat': Look('#c8936e','#3e2c22','ponytail','#4a4640','#3a3c40','coat','#6b786a',eyes='#4a3e30',sleeve=11,shoes='#3a3028'),
    'literary_longer_rowan_man_coat': Look('#b48868','#2e241e','short','#4a4640','#3a3c40','coat','#5d6b7a',eyes='#3e3a30',beard='shadow',sleeve=11,shoes='#3a3028'),
    # The failed bodies, in what they were wearing when their arrangements went wrong: what is left of a suit, a faded dress,
    # a nightshirt. Their faces are no longer kept up.
    'literary_lodging_failed_post': Look('#cfc5b2','#6b635a','receding','#5d5b54','#4b4943','suit','#8f8a7a',eyes='#77756a',age=1,mark='lodging_failed_tied'),
    'literary_lodging_failed_dress': Look('#d3c9b8','#857868','bun','#8a7f78','#8a7f78','dress','#b3aa9a',eyes='#7b7a70',mark='lodging_failed',sleeve=10),
    'literary_lodging_failed_shirt': Look('#c8bfae','#3f3933','close','#9a9588','#63615a','ragged','#aaa594',eyes='#737268',mark='lodging_failed',sleeve=6),
    # 0.4.606: Dan and Daniel after the glass, and after the pin: the same, with the wound on the back of the right hand.
    'literary_lodging_dan_cut': Look('#d2a686','#5e4a38','part','#4e5864','#3c3a36','coat','#b9ad92',eyes='#56626c',age=1,level_eyes=True,wound='cut'),
    'literary_lodging_dan_prick': Look('#d2a686','#5e4a38','part','#4e5864','#3c3a36','coat','#b9ad92',eyes='#56626c',age=1,level_eyes=True,wound='prick'),
    'literary_lodging_daniel_cut': Look('#d9c4b2','#5e4a38','long','#a39f94','#55524b','ragged','#8a867a',eyes='#56626c',age=1,beard='full',mark='lodging_daniel',sleeve=6,level_eyes=True,wound='cut'),
    'literary_lodging_daniel_prick': Look('#d9c4b2','#5e4a38','long','#a39f94','#55524b','ragged','#8a867a',eyes='#56626c',age=1,beard='full',mark='lodging_daniel',sleeve=6,level_eyes=True,wound='prick'),
    # The Kept (0.4.410): the four the machine keeps, thin and worn through, in what is left of their clothes.
    'literary_kept_silas': Look('#bfa894','#9a968c','receding','#5a5a52','#3a3a36','ragged','#7a7868',eyes='#5a5c58',age=2,beard='full',mark='despair'),
    'literary_kept_petra': Look('#c8a088','#2a2420','long','#4a4e52','#34363a','ragged','#6a6e70',eyes='#4a3c30',age=1,mark='despair'),
    'literary_kept_wendell': Look('#c49a7c','#6a5a4a','receding','#6a5a44','#3e3a34','ragged','#8a7a5a',eyes='#5a4a3a',age=1,glasses=True,beard='stubble',mark='despair'),
    'literary_kept_tamsin': Look('#d8b49a','#4a3426','close','#5a6a6a','#3a4044','ragged','#7a8a88',eyes='#4a5a4a',mark='despair'),
    # 0.4.663, Not Yet (docs/NOT_YET_0_4_663.md): the three the machine has mended too often, in the long room past its ward. They
    # lie in their cots with their eyes open and can no longer move. Ward pyjamas washed thin, bare feet, and on each the seams of its
    # mending: a ridge of healed skin with the thread's stitches still across it, on the face, round the wrists and up the arms.
    # 0.4.749, the waxworks (docs/WAXWORKS_0_4_749.md): Merriman's figures, in wax. Their skin is a shade too even, their eyes too
    # clear; their clothes are real. The twenty-fourth is dressed as plainly as a visitor.
    'literary_wax_founder': Look('#d8bfa4','#d8d4cc','receding','#2a2a30','#24242a','suit','#e8e4da',eyes='#4a5a62',age=2,mark='museum',beard='full'),
    'literary_wax_doorman': Look('#ccb094','#3a2c24','short','#3a2a4a','#2a2236','uniform','#c8a858',eyes='#4a4036',age=1,mark='museum',beard='moustache'),
    'literary_wax_tickets': Look('#e0c4aa','#6a4428','bun','#5a2a30','#2a2a30','cardigan','#e8e2d4',eyes='#4a5a4a',mark='museum'),
    'literary_wax_statesman_lapel': Look('#d6b89c','#8a8278','part','#22242a','#1e2026','suit','#e8e4da',eyes='#3e4a52',age=1,mark='museum',beard='chops'),
    'literary_wax_statesman_scroll': Look('#dabca0','#2a221e','short','#1e1e24','#1a1a20','coat','#d8d2c4',eyes='#4a4036',age=1,mark='museum',beard='full'),
    'literary_wax_statesman_mirror': Look('#d2b498','#4a3a2e','part','#26282e','#202228','suit','#e4e0d6',eyes='#5a5040',mark='museum'),
    'literary_wax_statesman_general': Look('#cfae92','#cfcac0','receding','#3a4a3a','#2a3428','uniform','#c8a858',eyes='#4a5a62',age=2,mark='museum',beard='handlebar'),
    'literary_wax_statesman_judge': Look('#d8bea4','#e0dcd4','long','#141418','#141418','cleric','#e8e4da',eyes='#3a3a3a',age=2,mark='museum'),
    'literary_wax_statesman_lady': Look('#e4ccb4','#5a3a26','bun','#3a3a5a','#2a2a40','dress','#e8e2d4',eyes='#4a5a6a',age=1,mark='museum'),
    'literary_wax_statesman_orator': Look('#c49c7e','#1e1a18','close','#2a2622','#22201c','waistcoat','#e0dccf',eyes='#3a2e26',age=1,mark='museum',beard='goatee'),
    'literary_wax_father': Look('#d4b294','#5a4430','part','#6a5a44','#3a3228','waistcoat','#d8d0bc',eyes='#4a4036',age=1,mark='museum',beard='moustache'),
    'literary_wax_mother': Look('#dcbea2','#7a5232','tied','#7a6a5a','#4a4038','apron','#e4dccb',eyes='#4a5a4a',age=1,mark='museum'),
    'literary_wax_daughter': Look('#e0c6ac','#8a6a3a','braids','#7a8aa0','#4a5468','dress','#ece6d8',eyes='#4a5a6a',face_style='child',mark='museum'),
    'literary_wax_son': Look('#d8baa0','#4a3426','short','#5a6a5a','#3a3a40','shirt','#e0dacc',eyes='#4a4036',face_style='child',mark='museum'),
    'literary_wax_risen': Look('#c8c0b4','#1a1818','long','#e4e0d6','#d8d4ca','dress','#e4e0d6',eyes='#3a3a3a',mark='museum'),
    'literary_wax_gravedigger': Look('#c09a7a','#4a3e34','messy','#4a4438','#3a3428','coat','#5a5444',eyes='#3e3a30',age=2,mark='museum',beard='stubble'),
    'literary_wax_sleepwalker': Look('#e2d2c2','#2a201a','long','#dcd6c8','#d0cabc','dress','#e6e0d2',eyes='#4a5a62',mark='museum'),
    'literary_wax_hooded': Look('#b49a84','#141210','close','#2a2622','#221e1a','cleric','#3a3430',eyes='#2a2622',mark='museum'),
    'literary_wax_count': Look('#d8ccc0','#121214','part','#141418','#141418','suit','#6a1c22',eyes='#5a2a2a',age=1,mark='museum'),
    'literary_wax_apprentice': Look('#d0ae90','#6a4a2a','messy','#d8d2c0','#3a3a40','apron','#c8b48a',eyes='#4a5040',mark='museum'),
    'literary_wax_modeller': Look('#ccaa8c','#9a948a','receding','#d8d2c0','#3a3630','apron','#c8b48a',eyes='#4a4036',age=2,glasses=True,mark='museum',beard='full'),
    'literary_wax_unfinished': Look('#d8b49a','#d8b49a','close','#d8b49a','#d8b49a','shirt','#d8b49a',eyes='#e8e8e0',mark='museum'),
    'literary_wax_covered': Look('#cac4b4','#cac4b4','close','#cac4b4','#cac4b4','smock','#cac4b4',eyes='#cac4b4',mark='museum'),
    'literary_wax_stranger': Look('#d2b49a','#3a2e26','short','#4a4e54','#2e3238','jacket','#d8d2c4',eyes='#4a4a46',mark='museum'),
    # 0.4.754, the cold room (docs/COLD_ROOM_0_4_754.md): the mother in a cardigan over her housedress; her daughter in a nightdress,
    # barefoot, with the sunken eyes and the slack mouth of the possessed mark; the priest in his black suit and collar, glasses on.
    # 0.4.807, the Repair Visit: the tenant, in a cardigan, tired and grey.
    # 0.4.809 (The Night Collection): the two collectors on the night round, in hi-vis jackets over dark work trousers, gloved.
    'literary_collection_first': Look('#c89a7a','#3a2c22','short','#d8d43a','#2a2d30','jacket','#3a3d40',eyes='#4a4a3a',mark='hivis',age=1,beard='stubble'),
    'literary_collection_second': Look('#a8785a','#1c1814','close','#d8d43a','#2a2d30','jacket','#3a3d40',eyes='#3a3028',mark='hivis'),
    # 0.4.810 (A Good Night Out): Ruth in the green dress the note asks for, her hair up and going grey; the bartender in his waistcoat
    # with his sleeves rolled, closing up; and the last three guests, in the coats they collect from the alcove.
    'literary_goodnight_ruth': Look('#dcb49a','#7a6650','bun','#3e7a4c','#3e7a4c','dress','#2e5a38',eyes='#4a5a4a',age=1,brow='arched',mouth='full',shoes='#2a2622'),
    'literary_goodnight_barman': Look('#c89c80','#b8b2a8','receding','#e8e4da','#2a2a2e','vest','#2a2a2e',eyes='#4a4a40',age=2,beard='moustache',sleeve=5),
    'literary_goodnight_guest_a': Look('#b07a5a','#2a1e18','short','#6a4a3a','#2e2e34','jacket','#8a7a6a',eyes='#3a2e26',age=1,jaw='square'),
    'literary_goodnight_guest_b': Look('#e0c0a8','#c8a060','long','#8a3a4a','#2a2a30','cardigan','#d8c8b0',eyes='#4a5a62',age=1,nose='button'),
    'literary_goodnight_guest_c': Look('#8a5a3e','#1a1614','close','#3a4a5a','#26282e','shirt','#c9bc9f',eyes='#2a2018',age=2,glasses=True),
    # December 8: the couple who dance, the regular at the bar, the man alone at a table.
    'literary_goodnight_guest_d': Look('#d8b090','#5a3a22','long','#2e4a7a','#2e4a7a','dress','#c8b070',eyes='#4a3a2a',age=1,mouth='full',shoes='#3a2a22'),
    'literary_goodnight_guest_e': Look('#c08a68','#3a2a1e','short','#e2ddd0','#2a2c34','shirt','#7a2a2a',eyes='#3a3026',age=1),
    'literary_goodnight_guest_f': Look('#c49a82','#8a8478','receding','#5a4a36','#34302a','cardigan','#8a7a5a',eyes='#4a4a3a',age=2,beard='shadow'),
    'literary_goodnight_guest_g': Look('#9a6a4c','#22201c','close','#4a4e44','#2a2a2a','jacket','#9a9a8a',eyes='#2e2a22',age=1,jaw='square'),
    # 0.4.814, Off Season: Mrs. Penrose, who keeps Gull House, in her gray cardigan with her hair pinned up.
    'literary_offseason_landlady': Look('#e4c4aa','#a8a49c','bun','#7a7a78','#3e3c3a','cardigan','#d8d2c4',eyes='#5a6a72',age=2,mouth='thin'),
    # He Did It (docs/design/specs/2026-12-13-he-did-it-design.md): Bea, about six, the child the readers are minding: short brown
    # hair with a red clip, a yellow cardigan over a blue dress to the knee, white socks and brown shoes. Her face plain, scowling (brows
    # down, mouth turned down) and smiling wide; the three are one girl, and her mark picks the sheet.
    'literary_hedidit_bea': Look('#e6c0a2','#6a4428','short','#e2b83a','#3e5a9a','cardigan','#3e5a9a',eyes='#4a5a6a',sleeve=10,face_style='child',mark='hedidit_bea',shoes='#6a4226'),
    'literary_hedidit_bea_scowl': Look('#e6c0a2','#6a4428','short','#e2b83a','#3e5a9a','cardigan','#3e5a9a',eyes='#4a5a6a',sleeve=10,face_style='child',mark='hedidit_bea_scowl',shoes='#6a4226'),
    'literary_hedidit_bea_smile': Look('#e6c0a2','#6a4428','short','#e2b83a','#3e5a9a','cardigan','#3e5a9a',eyes='#4a5a6a',sleeve=10,face_style='child',mark='hedidit_bea_smile',shoes='#6a4226'),
    'literary_repair_resident': Look('#e0bfa4','#8e8a84','tied','#7a4e3a','#4a4440','cardigan','#e6e0cf',eyes='#5a5040',age=2),
    'literary_cold_mother': Look('#d8b89c','#5a3a26','tied','#6a625a','#3a3836','cardigan','#d8d0bc',eyes='#4a5a4a',age=1),
    'literary_cold_girl': Look('#d8ccc0','#6a4a2a','long','#d8d4c8','#c8c4b8','dress','#d8d4c8',eyes='#3a3a3a',face_style='child',mark='possessed'),
    'literary_cold_priest': Look('#c8a88c','#c8c4bc','receding','#1e1e22','#1a1a1e','cleric','#e8e4da',eyes='#4a5040',age=2,glasses=True),
    'literary_notyet_ines': Look('#c9a48a','#3a2c24','long','#a8b2ac','#a8b2ac','tee','#8d9892',eyes='#4a4036',mark='notyet_ines',sleeve=4,level_eyes=True,shoes='#c09a80'),
    'literary_notyet_bram': Look('#b4876a','#5a4a3c','close','#a8b2ac','#a8b2ac','tee','#8d9892',eyes='#4e4a3e',age=1,beard='stubble',mark='notyet_bram',sleeve=4,level_eyes=True,shoes='#a87e62'),
    # 0.4.667, Last Seen (docs/LAST_SEEN_0_4_667.md): the ten who come back to the park, each in what they were last seen in, the
    # earth still on them; and the three who keep the archive across the road.
    'literary_lastseen_rocio': Look('#d2a07e','#2a1e18','ponytail','#ece8de','#2e3a52','smock','#ece8de',eyes='#3a2e26',sleeve=10,face_style='child',level_eyes=True,mark='lastseen_rocio',shoes='#2a2626'),
    'literary_lastseen_tomas': Look('#c8946e','#3a2a1e','messy','#7ab0d8','#26282e','jersey','#f0f0ea',eyes='#3a2e26',sleeve=4,face_style='child',level_eyes=True,mark='lastseen_tomas',jersey=10,shoes='#e4e2dc'),
    'literary_lastseen_micaela': Look('#e0b896','#5a3a26','long','#d88aa0','#3a4a66','tee','#f0e6d0',eyes='#4a5a4a',sleeve=4,face_style='child',level_eyes=True,mark='lastseen_micaela',shoes='#c8c4be'),
    'literary_lastseen_brian': Look('#b98464','#1e1a18','close','#6a6e74','#2a2e36','hoodie','#8a8e94',eyes='#2e2620',sleeve=10,face_style='child',level_eyes=True,mark='lastseen_brian',shoes='#3a3a3e'),
    'literary_lastseen_daiana': Look('#c99472','#2a1e18','bun','#ece8de','#4a3a3a','smock','#ece8de',eyes='#3a2e26',sleeve=10,face_style='child',level_eyes=True,mark='lastseen_daiana',shoes='#2a2626'),
    'literary_lastseen_lautaro': Look('#deb08c','#4a3220','short','#ece8de','#2e3a52','smock','#ece8de',eyes='#4a5a62',sleeve=10,face_style='child',glasses=True,level_eyes=True,mark='lastseen_lautaro',shoes='#2a2626'),
    'literary_lastseen_abril': Look('#d6a888','#6a4228','braids','#d8c060','#3a3a44','dress','#f0e6d0',eyes='#4a3e30',sleeve=4,face_style='child',level_eyes=True,mark='lastseen_abril',shoes='#8a2e2a'),
    'literary_lastseen_joel': Look('#8a5a3e','#1a1614','coils','#c84a3a','#3a4a6a','tee','#f0e6d0',eyes='#2a2018',sleeve=4,face_style='child',level_eyes=True,mark='lastseen_joel',rips=True,shoes='#d8d6d0'),
    'literary_lastseen_yanina': Look('#c48e6c','#2a1e18','ponytail','#6a7a5a','#3a3a44','cardigan','#d8d0b8',eyes='#3a2e26',sleeve=10,face_style='child',level_eyes=True,mark='lastseen_yanina',shoes='#4a3a30'),
    'literary_lastseen_santino': Look('#d8aa86','#5a3a22','part','#1e1e22','#26282e','jersey','#c83a3a',eyes='#4a4036',sleeve=4,face_style='child',level_eyes=True,mark='lastseen_santino',jersey=9,stripe='#c83a3a',shoes='#1e1e22'),
    'literary_lastseen_nora': Look('#d2b098','#b8b4ac','bun','#6a5a4a','#3a3a40','cardigan','#c8b89a',eyes='#5a6066',age=2,glasses=True,sleeve=10,shoes='#3a302a'),
    'literary_lastseen_patricia': Look('#cfa286','#6a2e1e','short','#c8bcae','#3a3a44','shirt','#e8e0d4',eyes='#4a3e30',age=1,sleeve=10,shoes='#2a2626'),
    'literary_lastseen_luz': Look('#c9967a','#1e1a18','long','#5a6a5a','#2e3440','knit','#8a9a8a',eyes='#3a2e26',sleeve=10,shoes='#3a3434'),
    # 0.4.669, Last Seen part 3: the four who come to the park on the second day. Mr. Ocampo from the city, in a grey suit with the
    # city's card on a lanyard over his tie; Tomás's grandmother, white hair in a bun, a heather cardigan buttoned to the neck; Daiana's
    # father in a work jacket, a day's stubble; Joel's mother in a long wool coat with a pale scarf, her hair the way his is.
    'literary_lastseen_ocampo': Look('#d0a88c','#3a3230','part','#5c6066','#4c5056','suit','#2e3442',eyes='#4a4036',age=1,beard='moustache',sleeve=10,mark='city_lanyard'),
    'literary_lastseen_gran': Look('#c99474','#d0cac0','bun','#6e5e66','#3e3a3c','cardigan','#cdbcae',eyes='#4a3e32',age=2,sleeve=10),
    'literary_lastseen_father': Look('#c08e6e','#262020','close','#4a5248','#2e3036','jacket','#8a8a7c',eyes='#3a2e26',age=1,beard='stubble',sleeve=10),
    'literary_lastseen_mother': Look('#8e5e42','#1a1614','coils','#6e4a3a','#2e3038','coat','#ddd0ba',eyes='#2a2018',age=1,sleeve=10),
    # Tomás with the coat his grandmother brings put round his shoulders: his own sheet, the coat over it (lastseen_coat).
    'literary_lastseen_tomas_coat': Look('#c8946e','#3a2a1e','messy','#7ab0d8','#26282e','jersey','#f0f0ea',eyes='#3a2e26',sleeve=4,face_style='child',level_eyes=True,mark='lastseen_tomas_coat',jersey=10,shoes='#e4e2dc'),
    # 0.4.670, the night: the three men on the avenue with their flashlights. Work clothes for a cold night, nothing to mark them out.
    'literary_lastseen_man_a': Look('#c49274','#24201c','close','#3a3e44','#2a2c30','hoodie','#5a5e64',eyes='#3a3026',age=1,beard='stubble',sleeve=10),
    'literary_lastseen_man_b': Look('#b68464','#4a3a2c','receding','#5a3e34','#34363a','flannel','#2e2a26',eyes='#3a2e24',age=1,beard='full',sleeve=10),
    'literary_lastseen_man_c': Look('#d2a486','#3a3430','part','#48503a','#3a3a36','jacket','#7a7a6a',eyes='#46403a',age=1,beard='moustache',sleeve=10),
    # 0.4.672, Fallow (docs/FALLOW_0_4_672.md): the five at the station and the stranger, who comes in part 2. Harlan, who keeps it, in
    # a work shirt with his name on a patch over the pocket, grey at the temples, a day's stubble, a cloth cap; Faye, travelling, in a
    # summer blouse and slacks, her hair tied back for the heat; Opal, her daughter, in a cotton dress, her fair hair long; Boyd, Faye's
    # man, in an undershirt and jeans, impatient, his hair combed back with something in it; Otis, the long-haul driver, a big man in
    # a flannel shirt with the sleeves rolled, a ball cap, a short beard; and the stranger, in a pale short-sleeved shirt buttoned to the
    # neck and dark trousers, nothing about him to remember.
    'literary_fallow_harlan': Look('#c4946e','#9a958a','receding','#6a7a88','#3a3e44','crew','#e8e2cf',eyes='#5a6066',age=2,beard='stubble',mark='movie_cap',sleeve=10),
    'literary_fallow_faye': Look('#dcb496','#7a4a2a','ponytail','#c8a86a','#5a6a7a','shirt','#efe6cf',eyes='#4a6050',sleeve=4),
    'literary_fallow_opal': Look('#e0b896','#c9a060','long','#d88a9a','#d88a9a','dress','#f0e6d0',eyes='#4a6a7a',mark='fallow_opal',sleeve=4,face_style='child',level_eyes=True,shoes='#e4e0d4'),
    'literary_fallow_boyd': Look('#c8966e','#2e241c','part','#e8e4d8','#3a4a66','tee','#d8d2c4',eyes='#3a3026',sleeve=4),
    'literary_fallow_otis': Look('#8a5a3c','#2a201c','close','#5a3e34','#34363a','flannel','#b23a30',eyes='#2e2620',age=1,beard='short',mark='bike_cap',sleeve=10),
    'literary_fallow_stranger': Look('#d0b098','#3a3430','part','#d8d4c4','#2e3038','shirt','#c8c4b4',eyes='#4a4a46',sleeve=4),
    # 0.4.702, The list (docs/THE_LIST_0_4_702.md): the town's people at their places by night. Amber, up late at her desk in a
    # sweatshirt too big for her, her hair long and loose; Jenna in the drive-in's shirt and apron, a visor, her hair tied back; Janice
    # in the video store's polo and glasses; Deek in his letter jacket, his hair cut close; Wes in a flannel over a tee and a cap;
    # Mel in a knit sweater, curls; Lesley in a jean jacket, her hair long; Shannon in a hoodie, braids; Stace in an old field jacket,
    # short hair; the deputy in his uniform, a moustache; and the reader's parents asleep, in the tee and the undershirt they sleep in.
    'literary_list_amber': Look('#b07a58','#1a1614','long','#6a2e34','#2e3440','hoodie','#d8d0c0',eyes='#2a2018',sleeve=10,shoes='#e4e0d4'),
    'literary_list_jenna': Look('#c08a64','#2a1e18','ponytail','#b8302c','#2e3038','apron','#ece6d8',eyes='#3a2e26',mark='movie_badge',sleeve=4,shoes='#2a2626'),
    'literary_list_janice': Look('#dcb496','#6a4228','bob','#2e4a7a','#3a3a44','crew','#e8e2d2',eyes='#4a5a4a',glasses=True,sleeve=4,shoes='#3a302a'),
    'literary_list_deek': Look('#d2a07e','#5a3a22','buzz','#7a1e26','#3a4a66','jacket','#e8e2d2',eyes='#4a5a62',sleeve=10,build='broad',shoes='#e4e2dc'),
    'literary_list_wes': Look('#c8946e','#8a5a2e','mullet','#4a5a3a','#3a4a66','flannel','#d8d2c4',eyes='#3a3026',mark='bike_cap',sleeve=10,shoes='#3a3a3e'),
    'literary_list_mel': Look('#d8a888','#3a2418','curls','#8a7a5a','#2e3038','knit','#c8b89a',eyes='#3a2e26',sleeve=10,shoes='#4a3a30'),
    'literary_list_lesley': Look('#e0b896','#c9a060','long','#4a6a8a','#3a3a44','jacket','#e8e2d2',eyes='#4a6a7a',sleeve=10,shoes='#c8c4be'),
    'literary_list_shannon': Look('#8a5a3e','#1e1a18','braids','#5a5e64','#2a2c30','hoodie','#8a8e94',eyes='#2a2018',sleeve=10,shoes='#d8d6d0'),
    'literary_list_stace': Look('#d2a07e','#2a1e18','short','#5a5e44','#2e3038','jacket','#7a7e64',eyes='#4a4036',sleeve=10,shoes='#2a2626'),
    'literary_list_deputy': Look('#c49274','#3a3230','close','#8a7a5a','#3a3428','uniform','#5a4e3a',eyes='#4a4036',age=1,beard='moustache',sleeve=4,shoes='#1e1e22'),
    'literary_list_mother': Look('#c99474','#4a3226','tied','#c8bcae','#5a5e6a','tee','#d8d0c0',eyes='#4a3e32',age=1,sleeve=4,shoes='#c99474'),
    # 0.4.737: the town out with flashlights on nights three and four: a man from the feed store, a younger one in a cap, a woman in a barn coat.
    'literary_list_searcher_a': Look('#c89a78','#4a3a2a','receding','#6a5a3e','#3a3e46','jacket','#c8bca4',eyes='#4a4036',age=1,beard='moustache',sleeve=10,shoes='#3a2e26'),
    'literary_list_searcher_b': Look('#b8865e','#2a2220','buzz','#3a4a3a','#2e3038','flannel','#8a7a5a',eyes='#3a3026',mark='bike_cap',sleeve=10,shoes='#2a2626'),
    'literary_list_searcher_c': Look('#d8ae8c','#7a5a3a','tied','#7a6a4a','#3a3a44','jacket','#d8d0c0',eyes='#4a5a62',age=1,sleeve=10,shoes='#4a3a30'),
    'literary_list_father': Look('#c08e6e','#3a3230','receding','#e4e0d4','#3a3e4a','tee','#d8d2c4',eyes='#3a3026',age=1,beard='stubble',sleeve=4,shoes='#c08e6e'),
    'literary_notyet_odile': Look('#d6bda8','#a8a49c','short','#a8b2ac','#a8b2ac','tee','#8d9892',eyes='#5a6066',age=2,mark='notyet_odile',sleeve=4,level_eyes=True,shoes='#ccb39e'),
    # Last orders (0.4.416): the man in booth four, pale as cut stone in a good dark coat; the two in booth three; the three at the board
    # in old coats; and Benny on the far stool.
    'literary_orders_stranger': Look('#cfcac0','#2e2c2a','receding','#232326','#1c1c1f','coat','#bdb8ae',eyes='#5c605e',age=2),
    'literary_orders_ferris': Look('#c49a7c','#6a5a4a','receding','#4e4034','#2e2a26','jacket','#8a7a5a',eyes='#4a3a2a',age=2,beard='walrus'),
    'literary_orders_mags': Look('#d6aa8c','#8a7a6a','bun','#5a3e4a','#2e2a2e','cardigan','#c8b8a0',eyes='#4a4a3a',age=2),
    'literary_orders_hob': Look('#b88a68','#3a3028','short','#3a4a3a','#2a2e2a','coat','#6a6a4a',eyes='#3a3a2a',age=2,beard='full'),
    'literary_orders_ott': Look('#caa080','#8a8478','receding','#4a3e30','#2a2620','waistcoat','#a89878',eyes='#5a5040',age=2,beard='chops'),
    'literary_orders_cass': Look('#a8785a','#2a2220','close','#3e3a4a','#26242c','coat','#8a8698',eyes='#3a2e26',age=1),
    'literary_orders_benny': Look('#d0a284','#4a3a2e','short','#7a4a32','#2a2a2e','flannel','#c8a878',eyes='#3a3a3a',age=1,beard='moustache'),
    # Borrasca's town (0.4.425): the shops' keepers and the drunk in the Sheriff's cell.
    'literary_drisking_lorna': Look('#d8ae90','#9e5a36','bun','#5d8c86','#3b3b40','apron','#efe6d2',eyes='#5a6a50',age=1),
    'literary_drisking_ames': Look('#c9a07e','#7a7066','receding','#3e5a7a','#3a3530','apron','#b8a07a',eyes='#4a4a3a',age=2,glasses=True),
    'literary_drisking_rowe': Look('#d4ae94','#cfcac0','receding','#5a4632','#2e2a26','waistcoat','#c8b890',eyes='#5a5a50',age=2,glasses=True,beard='chops'),
    'literary_drisking_kurt': Look('#c79a78','#3a2c22','messy','#4a5a6a','#2e3540','uniform','#c84a32',eyes='#3a3a2e',beard='moustache'),
    'literary_drisking_odell': Look('#e0bca0','#6a4a3a','bun','#8aa0b8','#4a4a55','cardigan','#e8e0d0',eyes='#4e5a6a',age=1,glasses=True),
    'literary_drisking_fenn': Look('#d2aa8c','#5a4a3e','short','#e4e4dc','#3a3a40','coat','#d8d8d0',eyes='#4a5058',age=1,glasses=True),
    'literary_drisking_gus': Look('#b88a6a','#2a2420','close','#2e2e32','#2a2a2e','vest','#d8d0c0',eyes='#3a2e26',age=1,beard='full'),
    'literary_drisking_earl': Look('#c49478','#8a8072','messy','#6a5a3e','#3a3a34','flannel','#8a3a2e',eyes='#6a5a4a',age=2,beard='full'),
    # The town's day (0.4.426): the Webbs at the diner counter, the Tates at the doctor's, two retired deputies at the bar.
    'literary_drisking_webb': Look('#d0a688','#6a4a32','short','#5a6e8a','#3a3e48','shirt','#c8c0a8',eyes='#4a5a4a',age=1),
    'literary_drisking_sherry': Look('#e2bea2','#b08a52','long','#c87a6a','#4a4a5a','cardigan','#f0e4d0',eyes='#5a6a7a',age=1),
    'literary_drisking_roy': Look('#b88866','#2e241c','short','#7a5a3a','#2e3640','flannel','#c8b088',eyes='#3a2e24',beard='moustache'),
    'literary_drisking_jolene': Look('#dcb092','#4a2e22','ponytail','#8aa86a','#5a5a6a','dress','#e8e0c8',eyes='#4a5a3a',sleeve=4),
    'literary_drisking_dutch': Look('#c89a7a','#bdb8ae','close','#5a5a4a','#3a3a34','jacket','#a89a7a',eyes='#5a5a50',age=2,beard='walrus'),
    'literary_drisking_merle': Look('#d2a888','#9a948a','receding','#4a5a6a','#2e3238','cardigan','#c8c0b0',eyes='#4a5058',age=2,glasses=True),
    # The town's routines (0.4.428): Mr. Dorsey, the mail carrier, in the summer uniform.
    'literary_drisking_dorsey': Look('#c49a7c','#4a3a2e','short','#8aa4c0','#2e3a52','uniform','#d8d0b8',eyes='#4a4a42',age=1,beard='moustache'),
    # The church supper (0.4.461): Prescott's driver in the company's work shirt, three of the street's mothers and the pastor.
    'literary_drisking_vern': Look('#c49478','#6a5a48','short','#566b4c','#3e4038','crew','#e2c25a',eyes='#4a4a42',age=1,beard='stubble'),
    'literary_drisking_hollis': Look('#dcb69a','#7a6a5a','bun','#e8e0d0','#4a4a55','dress','#8a9ab0',eyes='#4e5a5a',age=1,sleeve=4),
    'literary_drisking_pruitt': Look('#d6aa8e','#8a8278','bun','#5a5a66','#3a3a44','cardigan','#c8c0b8',eyes='#5a5a60',age=2),
    'literary_drisking_corley': Look('#e0bca0','#5a3a2a','ponytail','#7a8a5a','#4a4a3e','dress','#e8e0c0',eyes='#4a5a3a',age=1,sleeve=4),
    'literary_drisking_neal': Look('#c9a07e','#3a3430','receding','#2e2e32','#26262a','coat','#f0f0e8',eyes='#4a4a3a',age=2,glasses=True),
    'literary_polybius_kid_a': Look('#d9b08e','#8a5a32','long','#3a5a8a','#2f3a52','jacket','#d8cfb8',eyes='#4e6a7a',sleeve=10),
    'literary_polybius_kid_b': Look('#a8714f','#1e1a16','close','#c0442e','#3a3f48','tee','#f0e6d0',eyes='#3a2c22',sleeve=4),
    'literary_polybius_kid_c': Look('#e2c2a6','#c89a5a','messy','#d8d4c8','#4a5560','knit','#2e5a8a',eyes='#56677a',glasses=True,sleeve=10),
    # 0.4.220 (owner: Brad's textures were "not in line with the mod"): Brad in the God of the Pitt, painted like the rest of the
    # cast instead of built from blocks: a mud-stained orange oversuit, the harness over it, a short beard, his caving helmet
    # with the lamp on its front (stranger phases forty-four to forty-six: lamp dark, flashing white, strobing amber).
    'literary_pitt_brad': Look('#c79a7a','#5a3e2a','close','#a8502c','#93462a','crew','#2e2e2c',eyes='#4a5866',age=1,beard='short',mark='caver',sleeve=10),
    # The replacement (0.4.218): the one who keeps house in the open house on the street, on stranger phase forty-three.
    'literary_replacement': Look('#cdb29a','#7a7068','messy','#7c6c52','#4a443c','cardigan','#9a8c72',eyes='#4e4c44',age=2),
    'literary_usher_roderick': Look('#ddd4ca','#3a312b','messy','#252229','#29262a','coat','#d6cfc0',eyes='#2c323e',age=1),
    'harrigan': Look('#c7ab91','#b9b7ac','receding','#343941','#2c3037','suit','#7d3940',age=2,glasses=True,logical=64),
    'harrigan_dead': Look('#b9b2a4','#b9b7ac','receding','#343941','#2c3037','suit','#7d3940',age=2,mark='dead',logical=64),
    'harrigan_mourner_0': Look('#ae7b59','#262320','close','#292e33','#26292f','suit','#343338',mark='mourner_flower',logical=64),
    'harrigan_mourner_1': Look('#d0ab8b','#7c7164','part','#454342','#343338','suit','#65544b',age=1,mark='mourner_pocket',logical=64),
    'harrigan_mourner_2': Look('#cfaa8b','#a7a295','receding','#34485d','#303e4e','suit','#603c46',age=2,glasses=True,mark='mourner_watch',logical=64),
    'holloway': Look('#b98b69','#5a4230','part','#5b6148','#51483a','field','#b49355',age=1,beard='chinstrap',logical=64),
    'finale_witness': Look('#c0a184','#ada794','receding','#615746','#484438','coat','#98846a',age=2,beard='walrus',logical=64),
    # 0.4.585: the boy in the cell is painted by tools/draw_caged_boy.py (main, below); this row keeps his place in the catalogue.
    'caged_child': Look('#c9a283','#4b342a','messy','#79766b','#494a46','ragged','#b4aa8c',eyes='#6c6252',logical=64),
    'lake_boy': Look('#c39a77','#55402d','messy','#706248','#4b4e46','shirt','#b7a478',logical=64),
    # 0.4.101: the Shallows' other boys. Lonnie holds her feet; Hank and Clay stand on the bank with Bud.
    'lake_boy_1': Look('#bf9171','#2f241d','close','#7a3a2e','#3d4148','flannel','#b59a6a',eyes='#4a3c30',logical=64),
    'lake_boy_2': Look('#d8ae8e','#a4562e','short','#56664c','#55503f','knit','#c9b98f',eyes='#5a6a4a',logical=64),
    'lake_boy_3': Look('#d2a684','#c9a35a','messy','#4f6f8f','#3b3f4c','tee','#e0d6bc',eyes='#506a80',logical=64),
    'lake_congregant': Look('#c6aa8c','#c4c1af','receding','#615349','#46443f','suit','#82755e',age=2,logical=64),
    'lake_congregant_1': Look('#ba9271','#5c4935','part','#667051','#464a3d','suit','#7d654d',age=1,logical=64),
    'lake_congregant_2': Look('#cea487','#584035','bun','#743f49','#4d383c','dress','#bd9c7a',logical=64),
    'lake_congregant_3': Look('#c2a38a','#a7a397','receding','#344452','#323c45','suit','#766e5c',age=2,logical=64),
    'lake_preacher': Look('#c2a185','#9a9584','receding','#333837','#303533','cleric','#ded5ba',age=2,logical=64),
    'lake_witch_memory': Look('#c49a80','#48332a','long','#50687a','#3b4b58','dress','#8b9da1',logical=64),
    'lake_witch': Look('#969d82','#2c2c25','long','#425358','#343f42','ragged','#7d8a7c',mark='witch',logical=64),
    'ghosts_marjorie': Look('#dfb79f','#573a2d','long','#887091','#3b4b5a','tee','#ae99ae',eyes='#6c765a',sleeve=11,face_style='young_teen',level_eyes=True),
    'ghosts_merry': Look('#ddba9b','#805a38','ponytail','#ac5847','#47657a','tee','#d5b890',eyes='#72837d',mark='freckles',sleeve=4,face_style='child',level_eyes=True),
    'ghosts_john': Look('#c29b7d','#68482e','part','#727c50','#554d40','flannel','#b1b38b',age=1),
    'ghosts_sarah': Look('#d4ad91','#644a36','bun','#56738a','#454f59','cardigan','#c4ba9e'),
    'ghosts_barry': Look('#b89578','#3e3229','close','#394e65','#3a434d','crew','#c7c5ad',age=1),
    'ghosts_father_wanderly': Look('#d3b294','#b9b4a4','receding','#323a37','#303631','cleric','#e5ddc7',age=2),
    'literary_mother': Look('#be9173','#4f3027','bun','#643c49','#46323a','dress','#a98480',age=1),
    'literary_dancer': Look('#d1ad8d','#674530','part','#333b4a','#2d3340','suit','#a47d4c',mark='mask'),
    'literary_red_figure': Look('#c4a58d','#6b4030','short','#772f39','#4b2730','coat','#aa6254',mark='red_mask'),
    'literary_coffin_woman': Look('#d2b49b','#72523d','long','#d7c9a8','#aa9d85','dress','#9c8c6d',mark='dead'),
    'literary_lady': Look('#b7b2ac','#373735','long','#454849','#383c3f','dress','#8c8d87',mark='dead'),
    'literary_brother': Look('#c5a183','#62462e','messy','#5d778c','#444b50','shirt','#a7b5ae'),
    'literary_father': Look('#b98f70','#4b3628','short','#695a42','#4b463a','field','#9b8460',age=1,beard='full'),
    'literary_visitor': Look('#c8a381','#7b5c40','part','#75644d','#4e493c','coat','#b6a588',age=1),
    'literary_killer': Look('#b9ad8f','#282722','close','#484a38','#34362d','killer','#797354',mark='killer'),
    'literary_family_father': Look('#b8ad92','#514a3a','part','#505846','#3d4235','suit','#a49a7d',eyes='#797d67',age=1,mark='family_father'),
    'literary_family_mother': Look('#c3b4a1','#594035','bun','#8b625d','#5d4843','dress','#b5a48c',eyes='#858679',mark='family_mother'),
    'literary_family_child': Look('#c7bfa5','#63513b','messy','#596c78','#3e4c56','tee','#a2aea9',eyes='#7c8676',mark='family_child',sleeve=4),
    'literary_old_man': Look('#bda188','#b7af99','receding','#6c5b42','#4c473a','coat','#a28a64',age=2,beard='full'),
    'literary_stranger_0': Look('#c6a586','#6a533c','part','#62664a','#4b4e3a','coat','#b4aa86',age=1),
    'literary_stranger_1': Look('#c8aa8c','#674a39','part','#795944','#4c4035','shirt','#a98a6b',age=1,glasses=True),
    'literary_stranger_2': Look('#a77a5a','#30231d','bun','#733b4f','#49333d','dress','#b69b76'),
    'literary_stranger_3': Look('#cbb29b','#b4ab98','receding','#3b4753','#343b44','suit','#a78e69',age=2,beard='horseshoe'),
    'literary_bar_marla': Look('#a87554','#38251e','bun','#753e4c','#3c3932','apron','#a89e80',age=1),
    'literary_bar_russ': Look('#ba9875','#7f6b4b','part','#536e83','#444e54','flannel','#a3b0a9',age=1,beard='short'),
    'literary_bar_denny': Look('#bd9270','#343030','close','#4c6170','#425f73','vest','#8ca1ad',beard='goatee',sleeve=0),
    'literary_bar_wade': Look('#c7a18a','#75604c','receding','#854a45','#4f443e','flannel','#b58b76',age=1,beard='horseshoe'),
    'literary_bar_hollis': Look('#c3a58b','#b0a793','receding','#655544','#4c4436','coat','#baa98a',age=2,beard='chops'),
    'literary_lake_tess': Look('#e0bda4','#28242a','long','#33445d','#33445d','swim','#d4d8d1',eyes='#415878',mark='lake_tess',sleeve=0),
    # 0.4.152: the young man in Tess's place for a reader the House reads as drawn to men. A navy swim shirt and trunks, barefoot.
    'literary_lake_theo': Look('#d6ae8f','#3b2b22','messy','#2f4058','#2f4058','tee','#d4d8d1',eyes='#5a4636',mark='trunks',sleeve=4),
    'literary_lake_wax': Look('#caba91','#746448','long','#575443','#514b38','dress','#d3c79f',mark='wax'),
    'seance_medium': Look('#c9a68a','#6a5040','bun','#533b50','#392f3c','dress','#d1bea0',age=1),
    'seance_mother': Look('#d2ae8e','#61442d','bun','#824954','#56393f','dress','#d0b999'),
    'seance_father': Look('#c39a7a','#584535','part','#514a3f','#3d3b34','suit','#baa48a',age=1,beard='shadow'),
    'seance_daughter': Look('#d9b69c','#6d4f38','long','#68869d','#4d6477','dress','#d7ceba'),
    # Miniatures (0.4.121): the mother in the upper corner, in a slept-in nightgown, the eyes turned up white.
    'literary_miniature_mother': Look('#d6c6b6','#231a16','long','#d3cbbb','#c9c1b0','dress','#a99f8f',eyes='#2a2624',mark='possessed'),
    # Until Evening (0.4.771): Lowry Transfer's people, all in winter coats. The Ashby coach: Walt Mercer, a retired millwright, old
    # and sick, in a canvas work coat; Odile, a student nurse, in a navy parka; Benny Aldana in a corduroy coat; Ro in a black
    # leather jacket; Mrs. Tran in a long plum coat and her boy Daniel in a red snowsuit. The Corliss coach: Hollis Rudd in his team
    # sweatshirt under an open coat; Dena; Cope, the big man. The Sumner Falls coach: Gil Pruett, his grown daughter Marnie and his son
    # Lyle, fifteen, in a thin jacket. The Gannett coach: Ada Voss, older, in gray. The driver in the line's uniform coat, the kiosk's
    # clerk, and the rest of the room.
    'literary_lowry_walt': Look('#d4ae94','#c8c2b8','receding','#8a6a42','#3a3a3e','coat','#d8c8a0',eyes='#5a6a6a',age=2,beard='shadow',sleeve=11),
    'literary_lowry_odile': Look('#c8946a','#2a1e18','ponytail','#2a3550','#2e3038','coat','#c83a3a',eyes='#3a2e26',sleeve=11,scarf='#c83a3a'),
    'literary_lowry_benny': Look('#b8845e','#1e1a18','messy','#6a4a2a','#3a3a44','coat','#c8b48a',eyes='#3a2a1e',sleeve=11),
    'literary_lowry_ro': Look('#d8b090','#3a2418','short','#1e1c1c','#2a2c30','jacket','#3a3a3a',eyes='#4a5a4a',sleeve=11),
    'literary_lowry_tran': Look('#d8b894','#141210','bob','#5a2e4a','#2a2a2e','coat','#d8c8b8',eyes='#2a2018',age=1,sleeve=11,scarf='#d8c8b8'),
    'literary_lowry_daniel': Look('#dcbc98','#141210','messy','#b8302c','#b8302c','coat','#e8e0d0',eyes='#2a2018',face_style='child',mark='winter',sleeve=11,scarf='#3a5a8a'),
    'literary_lowry_rudd': Look('#d0a080','#6a4a2a','short','#1e3a6a','#3a3a44','jersey','#d8d0c0',eyes='#4a5a62',jersey=12,sleeve=11,build='broad'),
    'literary_lowry_dena': Look('#e0b896','#a87a3a','long','#7a5a3a','#2e3038','coat','#e8e2d2',eyes='#4a6a7a',sleeve=11),
    'literary_lowry_cope': Look('#a8744e','#1e1a18','buzz','#3a3e2e','#2e3038','coat','#6a6a5a',eyes='#3a2a1e',beard='full',sleeve=11,build='heavy'),
    'literary_lowry_gil': Look('#c8946e','#5a4a3a','receding','#5a4a32','#3a4a66','flannel','#8a3a2e',eyes='#4a4036',age=1,beard='stubble',sleeve=11),
    'literary_lowry_marnie': Look('#d2a07e','#5a3a22','tied','#4a6a5a','#3a3a44','coat','#c8bca4',eyes='#4a4036',sleeve=11),
    'literary_lowry_lyle': Look('#d2a07e','#5a3a22','messy','#5a5e64','#3a4a66','jacket','#8a8e94',eyes='#4a4036',face_style='young_teen',sleeve=11,shoes='#d8d4c8'),
    'literary_lowry_ada': Look('#dcbca4','#b8b4ac','bun','#5a5e64','#3a3a40','coat','#a8a49c',eyes='#4a5a62',age=2,sleeve=11,scarf='#6a2e34'),
    'literary_lowry_driver': Look('#c49274','#3a3230','close','#1e2a3e','#1e2430','uniform','#c8a040',eyes='#4a4036',age=1,sleeve=11),
    'literary_lowry_clerk': Look('#d8ae8c','#7a5a3a','part','#3a5a4a','#3a3a44','jacket','#d8d0c0',eyes='#4a5a62',sleeve=11),
    'literary_lowry_corliss_a': Look('#c08a64','#2a1e18','short','#4a3a2e','#2e3038','coat','#c8b89a',eyes='#3a2e26',sleeve=11),
    'literary_lowry_corliss_b': Look('#e0c0a8','#c9a060','long','#6a2e34','#2e3440','coat','#e8e2d2',eyes='#4a6a7a',mark='winter',sleeve=11,scarf='#e8e2d2'),
    'literary_lowry_corliss_c': Look('#8a5a3e','#1e1a18','close','#2e3a2e','#2a2c30','coat','#8a8e94',eyes='#2a2018',age=1,sleeve=11),
    'literary_lowry_sumner_a': Look('#d8a888','#8a5a2e','curls','#7a6a4a','#3a3a44','coat','#d8d0c0',eyes='#4a5a4a',age=1,mark='winter',sleeve=11,scarf='#4a5a3a'),
    'literary_lowry_sumner_b': Look('#b07a58','#2a2220','side','#3a3e46','#2e3038','coat','#8a7a5a',eyes='#3a3026',sleeve=11),
    'literary_lowry_walker': Look('#cfb498','#4a3a2a','part','#5a5446','#34383e','coat','#a89c84',eyes='#4a5a62',age=1,sleeve=11),
    'literary_lowry_gannett_a': Look('#d6aa8c','#8a7a6a','bun','#5a3e4a','#2e2a2e','coat','#c8b8a0',eyes='#4a4a3a',age=2,mark='winter',sleeve=11,scarf='#c8b8a0'),
    'literary_lowry_gannett_b': Look('#c49a7c','#3a3028','short','#3a4a5a','#2a2e34','coat','#a8a49c',eyes='#4a3a2a',sleeve=11),
    'literary_lowry_gannett_c': Look('#9a6a4a','#141210','coils','#6a5a3e','#3a3428','coat','#d8c8a0',eyes='#2a2018',sleeve=11,mark='winter',scarf='#8a3a2e'),
    'literary_lowry_gannett_d': Look('#dcb496','#6a4228','fringe','#2e4a7a','#3a3a44','coat','#e8e2d2',eyes='#4a5a4a',sleeve=11),
    # 0.4.792: Lonnie, the man put off the coach at the kiosk: ruddy, unshaven, a worn work jacket.
    'literary_lowry_lonnie': Look('#d89a7e','#7a5a3a','mullet','#4e5634','#2e3038','jacket','#b8a888',eyes='#5a5a4a',age=1,beard='stubble',sleeve=11),
}

for group in ('crew', 'guest'):
    for i, (skin, hair, cloth) in enumerate([
        ('#c69b7b','#5e4632','#65724c'),('#ae825f','#453023','#57788e'),
        ('#c2a289','#b1a68c','#726653'),('#a67c5a','#2d241e','#52646c')]):
        LOOKS[f'literary_{group}_{i}'] = Look(skin,hair,'receding' if i==2 else 'part',cloth,'#454941','field' if group=='crew' else 'shirt','#a99d7c',age=1 if i==2 else 0,beard={0:'stubble',2:'shadow'}.get(i,'') if group=='crew' else ('shadow' if i==2 else ''),mark='hardhat' if group=='crew' else '')

# The passengers are distinct people, not the four road workers in different props.
LOOKS.update({
    'literary_guest_0':Look('#d3ad92','#824e35','long','#7c4350','#4c393f','dress','#ba9a7d'),
    'literary_guest_1':Look('#b88d6a','#4c3425','part','#56738b','#424c53','shirt','#b8ad90',beard='goatee'),
    'literary_guest_2':Look('#c2a48b','#a79f8d','receding','#667052','#474a3c','suit','#b0a180',age=2),
    'literary_guest_3':Look('#c19b7e','#69503a','part','#75604c','#4b4439','coat','#beaa8a',age=1),
})

for i, (skin, hair, cut, cloth, style) in enumerate([
    ('#d6ae8b','#65462d','messy','#647244','tee'),
    ('#d5ad91','#8c5b3c','long','#a66570','tee'),
    ('#b88e69','#493226','short','#526c89','tee'),
    ('#dbad8b','#a06937','messy','#926544','flannel'),
    ('#d1a487','#4c332b','part','#823c49','tee'),
    ('#b58c67','#302a24','close','#5d8393','shirt'),
    ('#d8ac8c','#8b592f','short','#82704b','tee'),
    ('#9f7452','#30231e','braids','#7b5671','tee'),
    ('#d4ad8d','#57402e','messy','#70899d','shirt')]):
    LOOKS[f'trailer_child_{i}'] = Look(skin,hair,cut,cloth,'#4e5b63',style,'#c4bb9d',eyes=('#596b62','#5a6377','#765e3d')[i%3],sleeve=4 if style=='tee' else 9,logical=64)

HOTEL = [
    Look('#b58c68','#35271f','part','#7d303c','#373a36','uniform','#c29c56',beard='pencil'),
    Look('#c99c78','#3e2c22','part','#323a39','#303632','waistcoat','#d8c9a9',beard='handlebar'),
    Look('#c4a084','#6e5741','part','#5c5644','#454237','suit','#ac926c',mark='scar'),
    Look('#caa98d','#b1a18c','receding','#343d4a','#303746','suit','#ad9568',age=2,beard='moustache'),
    Look('#c5a083','#503225','part','#514034','#39372f','suit','#c0a47b'),
    Look('#d0a58b','#673e2c','long','#865069','#5c3e4c','dress','#c3a16c',sleeve=0),
]
for prefix in ('hotel','stanley'):
    for role, look in zip(('porter','bartender','scarred_guest','pianist','dancer','dancer_dress'),HOTEL):
        LOOKS[f'{prefix}_{role}']=look
LOOKS['stanley_bath_ghost']=Look('#a3ab99','#aab1a5','long','#b8baa7','#9a9f90','dress','#76816e',eyes='#d4d6bb',age=3,sleeve=0)

CLUB = [
    ('male',Look('#c7a17c','#51392c','short','#434b50','#2f353a','tee','#8a9799',beard='patchy',sleeve=4)),
    ('female',Look('#b58463','#482b24','long','#8a405a','#36323b','club_dress','#c09093',sleeve=0)),
    ('vest',Look('#9a7052','#29221d','close','#d8ccb6','#3a3935','tank','#9e927b',sleeve=0)),
    ('copper',Look('#d1a38a','#9a5635','short','#3c6b67','#353e3d','tank','#8ea79c',sleeve=0)),
    ('mustard',Look('#c79c79','#3d2d25','messy','#a38543','#3b3e3e','jacket','#c4ad70',sleeve=9)),
    ('silver',Look('#d1b39c','#4b3731','long','#b5b5b7','#4d4f58','tank','#d6d1cc',sleeve=0)),
    ('brick',Look('#aa7959','#35271e','short','#9a5148','#3c3938','tee','#ba8c75',beard='moustache',sleeve=4)),
    ('braids',Look('#986e51','#27221f','braids','#3b526c','#343e50','club_dress','#ac9671',sleeve=0)),
    ('dj',Look('#bd9474','#31251f','messy','#586b4f','#303a3d','jacket','#c6ae74',sleeve=9)),
]
for role, look in CLUB:
    name='nightclub_'+('dj' if role=='dj' else 'dancer_'+role)
    LOOKS[name]=look
    LOOKS[name+'_despair']=replace(look,mark='despair')
    # 0.4.240 (owner: "the dancers should gradually become dismayed ... their faces should reflect these changes too"): the face
    # between dancing and dismay, when the music has stopped and they have not yet understood it.
    LOOKS[name+'_unsure']=replace(look,mark='unsure')

LOOKS['ghosts_marjorie_dinner']=replace(LOOKS['ghosts_marjorie'],mark='sauce')
LOOKS['ghosts_john_hand']=replace(LOOKS['ghosts_john'],mark='hand')
LOOKS['literary_father_bandaged']=replace(LOOKS['literary_father'],mark='bandaged')
LOOKS['literary_father_mangled']=replace(LOOKS['literary_father'],mark='wound')
for role,skin in [('father','#a6a28c'),('mother','#b5ada1'),('child','#b8baa2')]:
    LOOKS[f'literary_family_{role}_changed']=replace(LOOKS[f'literary_family_{role}'],skin=skin,mark=f'family_{role}_changed')

# The peripheral family's production mesh uses the standard 64x64 human UV,
# not the older literary family's wider costume atlas. Preserve those originals.
for index,role in enumerate(('father','mother','child')):
    LOOKS[f'uncanny_family_{index}']=replace(LOOKS[f'literary_family_{role}_changed'],logical=64,face_style='hollow_'+str(index))
LOOKS['uncanny_family_3']=replace(LOOKS['uncanny_family_2'],hair='#332e2b',cut='long',cloth='#777365',pants='#565247',style='dress',sleeve=9,face_style='hollow_3')
LOOKS['uncanny_bent_neck']=Look('#b19e90','#252625','long','#484c48','#3a3d3b','dress','#95877b',eyes='#666c61',age=1,mark='bent_injury',sleeve=10,logical=64,face_style='injured_neck')


def coil_panel(size,color):
    """Tight coils: small offset clusters, each with its lit and shaded side."""
    w,h=size;im=Image.new('RGBA',size,rgb(color)+(255,));d=ImageDraw.Draw(im);lo=shade(color,-17);hi=shade(color,13)
    for y in range(0,h,3):
        for x in range((y//3)%2*2,w,4):
            d.point((x,y),fill=hi)
            if x+1<w and y+1<h:d.point((x+1,y+1),fill=lo)
    return im


def net(u,v,w,h,d):
    return {'top':(u+d,v,u+d+w,v+d),'bottom':(u+d+w,v,u+d+2*w,v+d),
            'right':(u,v+d,u+d,v+d+h),'front':(u+d,v+d,u+d+w,v+d+h),
            'left':(u+d+w,v+d,u+2*d+w,v+d+h),'back':(u+2*d+w,v+d,u+2*d+2*w,v+d+h)}


def panel(size, color, kind='cloth', side='front'):
    """Few deliberate flat tone clusters. No random grain and no drawn-on lighting."""
    w,h=size; im=Image.new('RGBA',size,rgb(color)+(255,)); d=ImageDraw.Draw(im)
    lo=shade(color,-12);hi=shade(color,9)
    if side in ('left','right'): d.rectangle((0,0,w-1,h-1),fill=shade(color,-5))
    if kind in ('cloth','pants'):
        d.line((0,1,0,h-2),fill=lo);d.line((w-1,1,w-1,h-2),fill=lo)
        if w>=6:d.line((1,2,1,max(2,h//3)),fill=hi)
        if h>=16:
            d.line((1,h-3,w-2,h-3),fill=lo)
            d.line((w-3,h//2,w-2,h//2+1),fill=lo)
    elif kind=='hair':
        for x,y,length in ((1,1,4),(5,4,5),(9,1,6),(13,5,4),(3,10,4),(11,11,3)):
            if x<w-1 and y<h-1:
                d.line((x,y,x,min(h-2,y+length)),fill=hi)
                if x+1<w:d.line((x+1,y+2,x+1,min(h-1,y+length+1)),fill=lo)
    elif kind=='skin':
        d.line((0,1,0,h-1),fill=lo)
        if w>3:d.line((1,1,min(w-2,3),1),fill=hi)
    return im


DIGITS={'0':['111','101','101','101','111'],'1':['010','110','010','010','111'],'2':['111','001','111','100','111'],'3':['111','001','011','001','111'],
        '4':['101','101','111','001','001'],'5':['111','100','111','001','111'],'6':['111','100','111','101','111'],'7':['111','001','010','010','010'],
        '8':['111','101','111','101','111'],'9':['111','101','111','001','111']}


def costume_face(look):
    """A Lake Witch costume's face, if it covers or changes the wearer's own: a rubber mask, a cardboard one, face paint."""
    c=set(look.costume.split())
    if 'slasher' in c:
        # 0.4.364, Pinehook: a pale rubber slasher mask over the whole head, its eyeholes cut crooked, a slit for a mouth, a seam at the jaw.
        im=panel((16,16),'#d8d2c0','skin');d=ImageDraw.Draw(im)
        d.rectangle((3,6,5,8),fill='#141414');d.rectangle((10,7,12,9),fill='#141414')
        d.line((7,9,8,9),fill='#bcb6a4');d.line((7,10,7,10),fill='#a8a290')
        d.line((5,12,10,12),fill='#3a3830');d.line((1,14,14,14),fill='#bab4a2')
        for y in (2,4):d.line((4,y,11,y),fill='#cac4b2')
        return im
    if 'mask' in c:
        im=panel((16,16),'#7f8b6d','skin');d=ImageDraw.Draw(im)
        for x in (2,9):d.rectangle((x,5,x+4,9),fill='#22261e');d.point((x+2,7),fill='#c8c070')
        for y in (2,4):d.line((4,y,11,y),fill='#6c7860')
        d.line((7,9,7,11),fill='#5c6652');d.line((3,12,12,12),fill='#262a20');d.line((3,13,12,13),fill='#3a4030')
        for x in (4,6,8,10):d.point((x,12),fill='#e4e0c8')
        return im
    if 'cardboard' in c:
        im=panel((16,16),'#b8905e','skin');d=ImageDraw.Draw(im)
        for y in (3,8):d.line((0,y,15,y),fill='#a47e50')
        d.rectangle((0,0,15,15),outline='#8c6a40')
        for x in (3,10):d.rectangle((x,6,x+2,8),fill='#1c1a18')
        d.line((3,11,5,13,7,11,9,13,11,11,12,12),fill='#1c1a18')
        return im
    if 'paint' in c:
        im=panel((16,16),'#e9e7dd','skin');d=ImageDraw.Draw(im)
        for x in (2,9):d.rectangle((x,5,x+4,9),fill='#2b2b30');d.rectangle((x+1,7,x+3,7),fill='#e9e2ce');d.point((x+2,7),fill=rgb(look.eyes))
        d.line((6,13,9,13),fill='#2b2b30');d.point((5,12),fill='#2b2b30');d.point((10,12),fill='#2b2b30')
        return im
    if 'skull' in c:
        # 0.4.485: a skull in face paint: white to the hairline, the sockets and the nose blacked in, teeth drawn across the mouth.
        im=panel((16,16),'#e9e7dd','skin');d=ImageDraw.Draw(im)
        for x in (2,9):d.rectangle((x,5,x+4,9),fill='#1c1c20');d.point((x,5),fill='#e9e7dd');d.point((x+4,5),fill='#e9e7dd');d.point((x+2,7),fill=rgb(look.eyes))
        d.rectangle((7,10,8,11),fill='#1c1c20');d.line((3,13,12,13),fill='#1c1c20')
        for x in (4,6,8,10):d.line((x,12,x,14),fill='#1c1c20')
        d.line((1,10,1,12),fill='#b9b6aa');d.line((14,10,14,12),fill='#b9b6aa')
        return im
    return None


def family_face(look):
    """Three drawn, bloodless faces; the later forms distort the same people, not a mirrored mask."""
    im=panel((16,16),look.skin,'skin');d=ImageDraw.Draw(im)
    changed=look.mark.endswith('_changed');role=look.mark.split('_')[1]
    skin=rgb(look.skin);hollow=shade(skin,-30);crease=shade(skin,-49)
    socket='#44453c';inside='#302f2b';rim='#807367';bone='#d0cbb6'
    hair=rgb(look.hair);hlo=shade(hair,-12);hhi=shade(hair,13)
    # Hair clusters and face placement stay on the common sixteen-pixel front plane.
    if role=='father':
        d.polygon([(0,0),(15,0),(15,4),(13,3),(10,2),(7,3),(5,5),(2,4),(0,5)],fill=hair)
        d.line((2,1,7,1),fill=hhi);d.line((10,0,10,2),fill=hlo)
        d.line((2,9,2,12,4,14),fill=hollow);d.line((12,10,11,12),fill=hollow)
        d.line((5,4,9,4),fill=shade(skin,-16))
        if changed:
            d.polygon([(2,6),(6,6),(6,8),(5,10),(3,10),(2,8)],fill=socket)
            d.line((3,7,4,7),fill='#acae99');d.point((4,7),fill=inside)
            d.rectangle((10,7,12,9),fill=socket);d.line((10,8,11,8),fill=bone)
            d.line((7,9,7,11,6,12),fill=crease)
            d.polygon([(5,12),(8,12),(10,11),(12,12),(11,15),(7,15),(4,14)],fill=inside)
            d.line((5,12,7,12),fill=bone);d.point((10,12),fill='#b7b39b')
            d.line((4,11,3,13,3,14),fill=rim);d.line((11,15,12,14),fill=crease)
            d.line((12,4,12,5,13,6),fill=shade(skin,-22))
        else:
            d.line((2,6,6,6),fill=socket);d.rectangle((3,7,5,8),fill=hollow)
            d.line((3,7,5,7),fill=bone);d.point((4,7),fill=inside)
            d.line((10,7,13,7),fill=socket);d.line((10,8,12,8),fill=bone);d.point((11,8),fill=inside)
            d.line((3,9,5,9),fill=crease);d.line((11,9,12,9),fill=hollow)
            d.line((8,9,8,11),fill=crease);d.point((7,10),fill=shade(skin,6))
            d.line((5,13,8,13,10,12),fill='#665d50');d.line((6,14,9,14),fill=hollow)
    elif role=='mother':
        d.rectangle((0,0,15,2),fill=hair)
        d.polygon([(0,2),(7,2),(5,4),(3,5),(2,11),(0,14)],fill=hair)
        d.polygon([(11,2),(15,2),(15,15),(13,13),(13,5)],fill=hair)
        d.line((1,2,1,9),fill=hhi);d.line((14,4,14,12),fill=hlo)
        d.line((4,10,3,12,4,14),fill=hollow);d.line((11,10,11,12),fill=hollow)
        if changed:
            d.polygon([(3,6),(6,6),(6,9),(4,10),(3,9)],fill=socket)
            d.line((4,7,5,7),fill=bone);d.point((5,7),fill=inside)
            d.rectangle((10,8,12,10),fill=socket);d.line((11,9,12,9),fill='#b7b7a7')
            d.line((8,9,8,11,9,12),fill=crease)
            d.polygon([(4,12),(6,13),(8,13),(11,11),(12,12),(10,15),(6,15),(4,14)],fill=inside)
            d.point((5,13),fill=bone);d.line((9,13,10,12),fill='#bbb6a0')
            d.line((3,11,3,13),fill=rim);d.line((11,14,12,13),fill=crease)
        else:
            d.line((3,6,6,6),fill=socket);d.line((3,7,5,7),fill=bone);d.point((5,7),fill=inside)
            d.line((10,7,12,7),fill=socket);d.line((10,8,12,8),fill=bone);d.point((11,8),fill=inside)
            d.line((4,8,5,8),fill=hollow);d.line((10,9,12,9),fill=crease)
            d.line((8,9,8,11),fill=crease);d.point((7,10),fill=shade(skin,5))
            d.line((5,12,6,13,9,13,11,12),fill='#756558');d.line((7,14,9,14),fill=hollow)
    else:
        d.polygon([(0,0),(15,0),(15,4),(13,3),(12,5),(10,3),(8,4),(6,2),(4,5),(2,3),(0,5)],fill=hair)
        d.line((2,1,5,1),fill=hhi);d.line((9,1,11,1),fill=hhi);d.line((14,1,14,3),fill=hlo)
        d.line((2,10,3,12),fill=hollow);d.line((13,9,12,12),fill=hollow)
        if changed:
            d.rectangle((3,6,6,9),fill=socket);d.rectangle((10,7,12,10),fill=socket)
            d.point((5,7),fill=bone);d.line((10,8,11,8),fill='#babcaa')
            d.line((7,9,7,11),fill=crease)
            d.polygon([(6,12),(9,11),(10,12),(10,15),(7,15),(6,14)],fill=inside)
            d.point((8,12),fill=bone);d.line((5,12,5,14),fill=crease)
            d.line((11,11,11,13),fill=hollow)
        else:
            d.line((3,6,6,6),fill=socket);d.line((3,7,6,7),fill=bone);d.point((5,7),fill=inside)
            d.line((10,7,12,7),fill=socket);d.line((10,8,12,8),fill=bone);d.point((10,8),fill=inside)
            d.line((4,8,6,8),fill=hollow);d.line((11,9,12,9),fill=hollow)
            d.line((8,9,8,10),fill=crease);d.line((6,12,8,12,9,13),fill='#776e5a')
            d.line((6,13,7,13),fill=hollow)
    return im


def hollow_face(look):
    # Eight native pixels. The propped family retains its original simple, gaping faces.
    skin=rgb(look.skin);hair=rgb(look.hair)
    im=Image.new('RGB',(8,8),skin);d=ImageDraw.Draw(im)
    d.rectangle((0,0,7,1),fill=hair);d.line((0,2,0,6),fill=hair)
    d.line((7,1,7,5),fill=shade(hair,-9));d.point((1,1),fill=shade(hair,10))
    d.line((1,4,1,6),fill=shade(skin,-27));d.line((6,4,6,7),fill=shade(skin,-34))
    dark='#272b29';crease=shade(skin,-52)
    if look.face_style in ('frail','injured_neck'):
        d.line((1,3,2,3),fill=crease);d.line((5,4,6,4),fill=crease)
        d.line((4,4,4,6),fill=shade(skin,-24));d.point((3,7),fill=dark)
        d.line((6,1,6,3),fill=hair)
        if look.face_style=='injured_neck':
            d.rectangle((1,2,2,5),fill='#705e65');d.point((2,4),fill='#574e55');d.line((5,3,6,3),fill='#3b3836');d.point((5,4),fill='#c7bbb0');d.rectangle((3,6,4,7),fill='#473a3b');d.point((4,5),fill='#927569')
    else:
        d.rectangle((1,2,6,7),fill=skin)
        d.point((2,3),fill='#32352f');d.point((5,3),fill='#32352f')
        d.rectangle((2,4,5,7),fill='#bdb499')
        d.rectangle((2,5,5,6),fill='#302d27')
    return im.resize((16,16),Image.Resampling.NEAREST)


# 0.4.328 (owner: "many of them share that little chin strip"): the beards were all one thin line round the jaw. Each style
# now has its own shape, drawn on the native face grid: eyes at rows 7-8, the nose down to row 10, the mouth on row 13.
BEARDS=('stubble','shadow','patchy','goatee','short','full','chops','walrus','pencil','handlebar','horseshoe','chinstrap','moustache','jawline')
# The jaw and upper lip that stubble and shadow darken: (row, first column, last column) spans.
JAW=((11,1,4),(11,11,14),(12,1,15),(13,1,5),(13,10,14),(14,1,14),(15,1,14))


def mix(a,b,t):
    a=rgb(a) if isinstance(a,str) else a[:3];b=rgb(b) if isinstance(b,str) else b[:3]
    return tuple(round(x+(y-x)*t) for x,y in zip(a,b))


def beard(im,look):
    """The beard on the front of the head, over the face's own lines; the mouth is drawn again where a beard covers it."""
    d=ImageDraw.Draw(im);skin=rgb(look.skin);hair=rgb(look.hair);lo=shade(hair,-14);hi=shade(hair,15)
    style=look.beard;assert style in BEARDS,style
    def tint(x,y,t):im.putpixel((x,y),mix(im.getpixel((x,y)),hair,t)+(255,))
    def spans(rows,c=hair):
        for y,x0,x1 in rows:d.line((x0,y,x1,y),fill=c)
    def dots(points,c):
        for x,y in points:d.point((x,y),fill=c)
    mouth=shade(skin,-58)
    if style in ('stubble','shadow'):
        # Stubble is a stipple over an even shadow; a shaved shadow is the even part alone, a little darker at the chin.
        for y,x0,x1 in JAW:
            for x in range(x0,x1+1):
                if style=='stubble' and fresh_face(look):tint(x,y,0.24 if _noise(x,y,21)<30 else 0.11)
                elif style=='stubble':tint(x,y,0.36 if (x*73+y*151+x*y*31)%7<3 else 0.14)
                else:tint(x,y,{11:0.12,12:0.18}.get(y,0.3 if y==15 else 0.24))
    elif style=='patchy':
        # A young man's beard that has not come in: the chin and the corners of the jaw, a few hairs on the lip.
        spans(((15,6,9),));dots(((5,15),(10,15),(7,14)),mix(skin,hair,0.55))
        for x,y in ((2,13),(2,14),(3,14),(3,15),(13,13),(13,14),(12,14),(12,15),(6,12),(9,12)):tint(x,y,0.5)
    elif style=='goatee':
        spans(((12,6,9),(15,5,10)));dots(((5,13),(10,13),(5,14),(10,14),(7,14),(8,14)),hair)
        dots(((7,12),(7,15)),hi);dots(((5,15),(10,15)),lo)
    elif style=='short':
        # Close-trimmed and boxed: sideburns, a jaw that fills to the chin, a moustache with clean cheek between.
        d.line((0,6,0,11),fill=hair);d.line((15,6,15,11),fill=hair)
        spans(((11,0,1),(11,14,15),(12,0,2),(12,5,10),(12,13,15),(13,0,5),(13,10,15),(14,0,15),(15,0,15)))
        d.line((6,13,9,13),fill=mouth);d.line((6,14,9,14),fill=lo)
        dots(((2,14),(13,14),(7,15)),hi);dots(((0,15),(15,15),(4,14),(11,14)),lo)
    elif style=='full':
        # Up the cheeks to the sideburns and over the lip, the mouth a dark gap in it; strands in two tones.
        d.line((0,5,0,15),fill=hair);d.line((15,5,15,15),fill=hair)
        spans(((9,0,1),(9,14,15),(10,0,2),(10,13,15),(11,0,3),(11,5,10),(11,12,15),(12,0,15),(13,0,5),(13,10,15),(14,0,15),(15,0,15)))
        d.line((6,13,9,13),fill=mouth)
        dots(((3,12),(12,12),(6,11),(9,11),(5,14),(10,14),(2,10),(13,10)),hi)
        dots(((1,11),(2,13),(13,13),(4,15),(11,15),(7,14),(8,15),(14,12)),lo)
    elif style=='chops':
        # Side whiskers widening down to the jaw and joined across the lip; the chin is shaved.
        spans(((10,0,2),(10,13,15),(11,0,3),(11,12,15),(12,0,15),(13,0,5),(13,10,15),(14,0,3),(14,12,15),(15,0,1),(15,14,15)))
        d.line((0,5,0,9),fill=hair);d.line((1,6,1,9),fill=hair);d.line((15,5,15,9),fill=hair);d.line((14,6,14,9),fill=hair)
        d.line((6,13,9,13),fill=mouth);dots(((2,11),(13,11),(7,12)),hi);dots(((1,14),(14,14),(4,13),(11,13)),lo)
    elif style=='walrus':
        # Heavy and drooping, down over the mouth: only a shadow of the lower lip shows under it.
        spans(((11,5,10),(12,4,11),(13,4,11)));d.line((6,14,9,14),fill=shade(skin,-30))
        dots(((6,11),(9,11),(5,12),(10,12)),hi);dots(((4,13),(11,13),(6,13),(9,13)),lo)
    elif style=='pencil':
        # A thin trimmed line just under the nose, lighter where it parts, with clean skin between it and the mouth.
        spans(((11,5,6),(11,9,10)));dots(((7,11),(8,11)),mix(skin,hair,0.45))
    elif style=='handlebar':
        # Full under the nose, swept out and up at both ends.
        spans(((11,6,9),(12,4,11)));dots(((3,11),(12,11)),hair);dots(((3,10),(12,10)),hi);dots(((5,12),(10,12)),lo)
    elif style=='horseshoe':
        # Over the lip and straight down past the corners of the mouth to the jaw.
        spans(((11,6,9),(12,5,10),(13,4,5),(13,10,11),(14,4,5),(14,10,11),(15,4,5),(15,10,11)))
        dots(((7,11),(4,14),(11,14)),hi);dots(((5,15),(10,15)),lo)
    elif style=='chinstrap':
        # The one thin line round the jaw, kept for the men who would wear it (and the Drisking sheet painted with it).
        d.line((2,11,3,14,5,15,10,15,12,14,13,11),fill=hair)
    elif style=='jawline':
        # The old stubble, a lighter jaw line with no moustache: only the manor portraits, which keep the faces they were approved with.
        d.line((2,11,3,14,5,15,10,15,12,14,13,11),fill=shade(hair,13))
    if style in ('chinstrap','moustache') and fresh_face(look):
        # Across the lip under the nose and down a pixel at each end: the old line dipped in the middle and its ends rose, which
        # read as a grin.
        d.line((6,11,9,11),fill=hair);d.point((5,12),fill=hair);d.point((10,12),fill=hair);d.point((7,11),fill=hi)
    elif style in ('chinstrap','moustache'):
        d.line((5,11,6,11,6,12,9,12,9,11,10,11),fill=hair)


def beard_side(d,look,side):
    """The jaw of a fuller beard carries round onto the sides of the head, under the ear."""
    if look.beard not in ('full','short','chops') or look.cut in ('long','braids'):return
    hair=rgb(look.hair);front=0 if side=='left' else 10
    top={'full':12,'short':13,'chops':12}[look.beard];bottom=14 if look.beard=='chops' else 15
    d.rectangle((front,top,front+5,bottom),fill=hair)
    d.line((front+1,bottom,front+4,bottom),fill=shade(hair,-14));d.point((front+2,top),fill=shade(hair,15))


def notyet_seam(d,look,runs,step=3):
    """0.4.663: a seam of the machine's mending: a ridge of healed skin along each run, a paler lip beside it, and across it the
    thread's stitches, one every third pixel, a pixel either side. Sunk into the skin's own tone, so it reads as a scar sewn shut,
    not as a row of dots."""
    ridge=shade(look.skin,-32);lip=shade(look.skin,10);thread=shade(look.skin,-62)
    for (x0,y0),(x1,y1) in runs:
        n=max(abs(x1-x0),abs(y1-y0));flat=abs(x1-x0)>=abs(y1-y0)
        for i in range(n+1):
            x=round(x0+(x1-x0)*i/max(1,n));y=round(y0+(y1-y0)*i/max(1,n))
            d.point((x,y),fill=ridge)
            if i%step==1:
                for k in (-1,1):d.point((x,y+k) if flat else (x+k,y),fill=thread)
            else:d.point((x,y-1) if flat else (x-1,y),fill=lip)


# 0.4.679: the marks that draw the face's own features themselves; a face with one keeps the common make under it.
FACE_MARKS=('dead','wax','possessed','witch','unsure','despair','truant','truant_leer','lodging_daniel','diner_second','diner_split',
            'changed','bent_injury')
FACE_MARK_PREFIXES=('notyet_','lodging_failed','borrasca_dana','lastseen_','family_','borrasca_')
EYESET={'':(3,10),'wide':(2,11),'close':(4,9),'narrow':(3,10)}
BROWS=('','arched','heavy','thin','sloped');EYESETS=tuple(EYESET);NOSES=('','long','broad','button','hooked')
MOUTHS=('','wide','small','full','thin');JAWS=('','round','square','narrow','hollow')


def plain_face(look):
    """A face drawn with the common make, whose features the variety pass may change."""
    return (look.face_style in ('','child','young_teen') and look.mark not in FACE_MARKS and not look.mark.startswith(FACE_MARK_PREFIXES)
            and costume_face(look) is None)


def fresh_face(look):
    """A face the variety pass draws anew: one of its people, with the common make. A face made for a moment of the story (the
    dead, the possessed, the Truant's leer, the waitress's split) keeps the stubble, moustache and eyes it was drawn with."""
    return look.varied and plain_face(look)


def features(d,look):
    """0.4.679: the face's own make over the common one: brows, eyes, nose, mouth and jaw. A child's nose and jaw stay a child's."""
    skin=rgb(look.skin);hair=rgb(look.hair);dark=shade(look.skin,-36);cheek=shade(look.skin,-12)
    child=look.face_style in ('child','young_teen')
    brow=shade(hair,7) if child else shade(hair,-4)
    if look.eyeset or look.brow or fresh_face(look):
        d.rectangle((2,5,13,8),fill=skin)
        for left,x in zip((True,False),EYESET[look.eyeset]):
            b=look.brow
            if b=='arched':
                # Raised in the middle and falling to the outer end (a gentle arch, not a peak).
                outer,inner=(x,x+2) if left else (x+2,x)
                d.point((outer,6),fill=brow);d.point((x+1,5),fill=brow);d.point((inner,5),fill=brow)
            elif b=='heavy':
                c=shade(hair,-24);d.line((x,6,x+2,6),fill=c);d.point((x+2 if left else x,5),fill=c)
            elif b=='thin':d.line((x+1,6,x+2,6) if left else (x,6,x+1,6),fill=mix(brow,skin,.35))
            elif b=='sloped':
                # Raised at the inside end: a worried look, or a kind one.
                inner,outer=(x+2,x) if left else (x,x+2)
                d.point((inner,5),fill=brow);d.point((x+1,6),fill=brow);d.point((outer,6),fill=brow)
            else:d.line((x,6,x+2,6),fill=brow)
            # Both irises in the middle of their eyes: the pass's people look straight ahead (the common face's one iris set to the
            # inside of its eye read as eyes turned in).
            iris=x+1 if child or look.level_eyes or left or fresh_face(look) else x
            if look.eyeset=='narrow':
                d.line((x,7,x+2,7),fill=shade(look.skin,-22));d.line((x,8,x+2,8),fill='#e9e2ce');d.point((iris,8),fill=rgb(look.eyes))
            else:
                d.rectangle((x,7,x+2,8),fill='#e9e2ce');d.line((iris,7,iris,8),fill=rgb(look.eyes));d.point((iris,8),fill='#343331')
    if look.nose and not child:
        d.rectangle((6,8,9,11),fill=skin);n=look.nose
        if n=='long':d.rectangle((7,7,8,11),fill=shade(skin,8));d.line((8,9,8,11),fill=dark);d.point((7,11),fill=shade(skin,-20))
        elif n=='broad':
            d.rectangle((6,9,9,10),fill=shade(skin,8));d.line((8,9,8,10),fill=dark);d.point((6,10),fill=shade(skin,-24));d.point((9,10),fill=shade(skin,-24))
        elif n=='button':d.point((7,9),fill=shade(skin,8));d.point((7,10),fill=shade(skin,-14));d.point((8,10),fill=dark)
        elif n=='hooked':
            d.rectangle((7,7,8,10),fill=shade(skin,8));d.line((8,8,8,10),fill=dark);d.point((9,9),fill=shade(skin,-12));d.point((7,10),fill=shade(skin,-18))
    if look.mouth:
        d.rectangle((4,12,11,14),fill=skin);m=look.mouth
        if m=='wide':d.line((5,13,10,13),fill=shade(skin,-42));d.line((6,14,9,14),fill=shade(skin,-9))
        elif m=='small':d.line((7,13,8,13),fill=shade(skin,-42));d.line((7,14,8,14),fill=shade(skin,-9))
        elif m=='full':d.line((6,12,9,12),fill=shade(skin,-12));d.line((6,13,9,13),fill=shade(skin,-46));d.line((6,14,9,14),fill=shade(skin,-22))
        elif m=='thin':d.line((6,13,9,13),fill=shade(skin,-32))
    if look.jaw and not child:
        d.line((1,10,1,13),fill=skin);d.line((14,10,14,13),fill=skin);j=look.jaw
        if j=='round':d.point((3,11),fill=shade(skin,-6));d.point((12,11),fill=shade(skin,-6))
        elif j=='square':
            d.line((1,10,1,14),fill=cheek);d.line((14,10,14,14),fill=cheek)
            for x in (1,2,13,14):d.point((x,15),fill=shade(skin,-18))
        elif j=='narrow':
            for x,y in ((0,14),(0,15),(1,15),(15,14),(15,15),(14,15)):d.point((x,y),fill=shade(skin,-22))
            d.line((2,11,2,13),fill=cheek);d.line((13,11,13,13),fill=cheek)
        elif j=='hollow':d.line((2,11,2,12),fill=shade(skin,-9));d.line((13,11,13,12),fill=shade(skin,-9))


# 0.4.679: the cuts the variety pass adds, drawn on the front (cut_front), the sides, back and top (cut_side, cut_back, cut_top) and the
# head's second layer, which stands half a pixel proud and carries their volume (cut_hat).
CUTS_0679=('bob','fringe','side','buzz','bald','curls','quiff','mullet','pigtails','tied')


def buzz_colour(look):
    return mix(look.hair,look.skin,.45)


def bald_band(d,x,top,bottom,look,salt):
    """One column of a bald man's remaining hair, cut close: from top to bottom in the near-solid colour, a little nap over it,
    and above its top a pixel that is half scalp, so the edge thins out instead of stopping like a band."""
    hair=mix(look.hair,look.skin,.22);skin=rgb(look.skin)
    for y in range(top,bottom+1):
        n=_noise(x,y,salt);d.point((x,y),fill=shade(hair,-8) if n<16 else shade(hair,6) if n>90 else hair)
    if top>0 and _noise(x,top-1,salt+1)%3:d.point((x,top-1),fill=mix(hair,skin,.55))


def rim(hair):
    """The edge round a knot or a bunch of hair: darker than the hair, or on very dark hair a little lighter, so it still shows."""
    r,g,b=hair[:3];return shade(hair,22) if r*.3+g*.59+b*.11<52 else shade(hair,-26)


def stubble(d,box,hair):
    """Hair cut to the scalp: a few darker points over the scalp's tone, uneven, as the stubble on a jaw is drawn."""
    x0,y0,x1,y1=box
    for y in range(y0,y1+1):
        for x in range(x0,x1+1):
            if (x*73+y*151+x*y*31)%7<2:d.point((x,y),fill=hair)


def _noise(x,y,salt=0):
    """An even, unpatterned 0-99 for one pixel: the pass's textures never fall into rows or a grid."""
    n=(x*374761393+y*668265263+salt*2147483647)&0xffffffff
    n=((n^(n>>13))*1274126177)&0xffffffff
    return (n^(n>>16))%100


def fuzz(d,box,base,salt=0):
    """Hair clipped close to the scalp: its own even tone, a little darker and lighter here and there, as a short nap catches light.
    (The pass's buzz cut; the stipple it was drawn with read as a pattern.)"""
    x0,y0,x1,y1=box
    for y in range(y0,y1+1):
        for x in range(x0,x1+1):
            n=_noise(x,y,salt)
            if n<18:d.point((x,y),fill=shade(base,-9))
            elif n>93:d.point((x,y),fill=shade(base,7))


def curl_clumps(size,color,cell,salt):
    """0.4.679: curly hair as clumps: each a small round lock lit on its upper left and shaded on its lower right, set in staggered
    rows a little out of line, so the head reads as curls and not as noise. Light hair is drawn softer, dark hair a little harder."""
    w,h=size;c=rgb(color);im=Image.new('RGBA',size,c+(255,));d=ImageDraw.Draw(im)
    L=c[0]*.3+c[1]*.59+c[2]*.11;k=.6 if L>150 else 1.0 if L>60 else 1.3
    hi=shade(c,round(14*k));hi2=shade(c,round(24*k));lo=shade(c,-round(14*k));gap=shade(c,-round(24*k))
    if cell==3:shape=((0,0,hi2),(1,0,hi),(0,1,hi),(2,1,lo),(1,2,lo),(2,2,gap))
    else:shape=((1,0,hi),(2,0,hi),(0,1,hi),(1,1,hi2),(3,1,lo),(0,2,hi),(3,2,lo),(1,3,lo),(2,3,lo),(3,3,gap))
    for row,gy in enumerate(range(-cell,h+cell,cell)):
        off=(cell//2)*(row%2)
        for gx in range(-cell,w+cell,cell):
            jx=_noise(gx,gy,salt)%(2 if cell==3 else 3);jy=_noise(gy,gx,salt+3)%2
            for dx,dy,col in shape:
                x=gx+off+dx+jx;y=gy+dy+jy
                if 0<=x<w and 0<=y<h:d.point((x,y),fill=col)
    return im


def tight_coils(size,color,salt=1):
    """0.4.679: tight coils, small clumps set close."""
    return curl_clumps(size,color,3,salt)


def loose_curls(size,color,salt=2):
    """0.4.679: looser curls, larger turned locks."""
    return curl_clumps(size,color,4,salt)


def hair_patch(look,side,box,ragged=(0,1),salt=3):
    """A piece of hair for the head's second layer: the same strands as the hair beneath it (so no edge shows where one meets the
    other), its lower edge uneven by a pixel or two as hair ends. ragged is how far the lower edge may climb, in pixels."""
    src=panel((16,16),look.hair,'hair',side);art=Image.new('RGBA',(16,16));x0,y0,x1,y1=box
    for x in range(x0,x1+1):
        bottom=y1-(ragged[0]+_noise(x,y1,salt)%(ragged[1]-ragged[0]+1))
        for y in range(y0,bottom+1):art.putpixel((x,y),src.getpixel((x,y)))
    return art


# A bun seen from behind and from above: H and h its lit upper edge, m its body (a little lighter than the hair round it, as wound hair
# stands proud), T the crease of its turn, L its shaded underside and S the shadow it casts on the hair beneath.
BUN_BACK=('..hhhh..',
          '.hHHhhm.',
          'hHmmmhmL',
          'hmTTmmmL',
          'hmmmTTmL',
          '.mmmmmL.',
          '..LLLL..',
          '...SS...')
BUN_TOP=('..mmmm..',
         '.hmTTmm.',
         'hHmmmTmL',
         '.hhmmmL.',
         '...SS...')


def knot(d,x0,y0,rows,hair):
    """Draws a bun's knot from one of the masks above, its shading scaled to the hair: softer on pale hair, firmer on dark."""
    # On dark hair the light carries the shape and the shadows stay soft, or they go black and read as a mark on the head.
    L=hair[0]*.3+hair[1]*.59+hair[2]*.11;up,dn=(.7,1.0) if L>150 else (1.0,.9) if L>60 else (1.5,.5)
    tone={'H':shade(hair,round(26*up)),'h':shade(hair,round(16*up)),'m':shade(hair,round(7*up)),'T':shade(hair,-round(9*dn)),
          'L':shade(hair,-round(12*dn)),'S':shade(hair,-round(14*dn))}
    for j,row in enumerate(rows):
        for i,ch in enumerate(row):
            if ch in tone:d.point((x0+i,y0+j),fill=tone[ch])


def tail(d,x0,y0,width,length,hair,band):
    """Hair gathered and tied: the tie across the top, the hair hanging under it, lit down its middle and shaded down its far side,
    narrowing a little at the end. Solid throughout: no drawn outline round it."""
    hi=shade(hair,15);lo=shade(hair,-16)
    d.line((x0,y0,x0+width-1,y0),fill=band)
    for i in range(1,length+1):
        y=y0+i;narrow=1 if i>=length-1 and width>2 else 0
        xa,xb=x0+(narrow if i==length else 0),x0+width-1-narrow
        d.line((xa,y,xb,y),fill=hair)
        if xb-xa>=2:d.point((xa+1,y),fill=hi if i%3 else hair);d.point((xb,y),fill=lo)
        elif xb>xa:d.point((xb,y),fill=lo)


def plait(d,x0,y0,length,hair,band):
    """A braid hanging from (x0, y0), three pixels wide: each crossing a lit pair at the edges over a lit middle and its shadow,
    so it reads as a row of chevrons down the plait, as a braid does; tied at the end."""
    hi=shade(hair,18);lo=shade(hair,-20);mid=shade(hair,4)
    for i in range(length):
        y=y0+i;r=i%3
        row=(hi,mid,hi) if r==0 else (lo,hi,lo) if r==1 else (lo,lo,lo)
        for k,c in enumerate(row):d.point((x0+k,y),fill=c)
    d.line((x0,y0+length,x0+2,y0+length),fill=band)


def lit_in_strands(look):
    """Whose fringe the variety pass lights in strands: every one of its people, a face kept from a moment of the story among them
    (the owner, of a missing boy at Last Seen: "The line is present in Santino messy short too"), but not the Truant, whose sheets
    are held to their approved painting."""
    return look.varied and look.mark not in ('truant','truant_leer')
def strands(d,points):
    """0.4.679: a fringe's light picked out a pixel at a time along its locks, never as a straight bar across the forehead: each
    cut's strokes follow the way it is combed, so two pale dashes on one row never read as a line."""
    for x,y,c in points:d.point((x,y),fill=c)
def cut_front(d,look,skin,hair,hlo,hhi):
    """The hairline of the variety pass's cuts, and the bun's pulled-back front. False for the older cuts."""
    c=look.cut
    if c=='bob':
        # Chin length with a straight fringe: the fringe's edge a little ragged, the sides falling past the cheeks and turning in.
        # The fringe ends in tips, the shadow under every other one: no line drawn along its edge.
        d.rectangle((0,0,15,3),fill=hair)
        for x in (1,2,5,6,9,10,13,14):d.point((x,4),fill=hlo if x in (2,6,10,14) else hair)
        d.rectangle((0,4,1,12),fill=hair);d.rectangle((14,4,15,12),fill=hair)
        d.point((2,12),fill=hair);d.point((13,12),fill=hair);d.point((2,11),fill=hlo);d.point((13,11),fill=hlo)
        strands(d,((3,1,hhi),(4,2,hhi),(8,1,hhi),(9,2,hlo),(12,2,hhi),(13,1,hhi)));d.line((0,6,0,10),fill=hhi)
    elif c=='fringe':
        # Long, with a fringe cut straight across.
        d.rectangle((0,0,15,3),fill=hair)
        for x in (2,3,6,7,10,11):d.point((x,4),fill=hlo if x in (3,7,11) else hair)
        d.polygon([(0,4),(2,4),(2,13),(0,15)],fill=hair);d.polygon([(13,4),(15,4),(15,15),(13,13)],fill=hair)
        strands(d,((2,1,hhi),(3,2,hhi),(6,1,hlo),(7,2,hhi),(10,1,hhi),(11,2,hhi)));d.line((1,5,1,12),fill=hhi);d.line((14,6,14,12),fill=hlo)
    elif c=='side':
        # Swept across from a low part, over the one brow.
        d.polygon([(0,0),(15,0),(15,2),(12,2),(9,3),(6,4),(4,5),(2,6),(0,6)],fill=hair)
        strands(d,((3,2,hhi),(4,1,hhi),(8,2,hhi),(9,1,hhi),(12,1,hhi)));d.line((3,4,8,2),fill=hlo);d.point((14,1),fill=hlo)
    elif c=='buzz':
        # A close nap at the hairline, the temples a pixel lower; no hair-coloured points over it.
        b=buzz_colour(look);d.rectangle((0,0,15,1),fill=b);d.line((0,2,1,2),fill=b);d.line((14,2,15,2),fill=b);fuzz(d,(0,0,15,2),b,11)
        d.rectangle((2,2,13,2),fill=skin)
    elif c=='bald':
        d.line((5,0,10,0),fill=shade(skin,10))
    elif c=='curls':
        d.rectangle((0,0,15,2),fill=hair)
        for x in (0,1,4,5,9,10,13,14):d.point((x,3),fill=hair)
        d.line((0,3,0,6),fill=hair);d.line((15,3,15,6),fill=hair)
        for x,y in ((1,1),(4,0),(7,1),(10,0),(13,1)):d.point((x,y),fill=hhi)
        for x,y in ((2,2),(5,2),(8,2),(11,2),(14,2)):d.point((x,y),fill=hlo)
    elif c=='quiff':
        # Short at the sides and combed up off the forehead; the second layer carries the height.
        d.rectangle((0,0,15,1),fill=hair);d.polygon([(5,2),(13,2),(12,3),(7,3)],fill=hair)
        strands(d,((2,0,hhi),(3,1,hhi),(8,2,hhi),(9,1,hhi),(11,1,hhi),(8,3,hlo),(11,3,hlo)))
        d.point((0,2),fill=hlo);d.point((15,2),fill=hlo)
    elif c=='mullet':
        d.polygon([(0,0),(15,0),(15,3),(13,2),(11,3),(9,2),(7,3),(5,2),(3,3),(1,2),(0,3)],fill=hair);strands(d,((2,1,hhi),(3,2,hhi),(8,1,hhi),(9,2,hhi),(12,1,hhi)))
    elif c=='pigtails':
        # Parted down the middle: the part a faint line in the hair, not a notch of skin.
        d.rectangle((0,0,15,2),fill=hair);d.point((7,0),fill=mix(hair,skin,.25));d.point((7,1),fill=hlo)
        d.rectangle((0,3,1,6),fill=hair);d.rectangle((14,3,15,6),fill=hair)
        # Combed away from the part on each side.
        strands(d,((5,0,hhi),(4,1,hhi),(2,2,hhi),(9,0,hhi),(10,1,hhi),(13,2,hhi)))
    elif c in ('bun','tied') and look.varied:
        # Pulled back off the face, the comb's lines running back; a tied cut parted at the side.
        d.rectangle((0,0,15,1),fill=hair);d.rectangle((0,2,1,5),fill=hair);d.rectangle((14,2,15,5),fill=hair)
        strands(d,((2,1,hhi),(4,0,hhi),(11,0,hhi),(13,1,hhi)))
        if c=='tied':d.point((5,0),fill=mix(hair,skin,.25));d.point((5,1),fill=hlo)
    elif c=='part' and look.varied:
        # 0.4.679: a part that shows, on the face's left, the hair combed over from it (it was drawn as 'short' was).
        d.polygon([(0,0),(15,0),(15,3),(12,2),(6,2),(5,1),(4,2),(2,3),(0,4)],fill=hair)
        d.point((5,0),fill=mix(hair,skin,.25));strands(d,((6,0,hhi),(7,1,hhi),(9,1,hhi),(10,2,hhi),(12,1,hhi),(3,1,hlo),(2,2,hlo)))
    else:return False
    return True


def cut_side(look,side):
    """A side of the head for the variety pass's cuts; None leaves the older drawing."""
    c=look.cut;skin=rgb(look.skin);hair=rgb(look.hair)
    if c not in CUTS_0679:return None
    front=0 if side=='left' else 10
    back=(6,15) if side=='left' else (0,9)
    def ear(d,top=7):
        d.rectangle((front+3,top,front+5,top+4),fill=shade(look.skin,-16));d.line((front+4,top+1,front+4,top+3),fill=shade(look.skin,-34))
    if c in ('bob','fringe'):
        art=panel((16,16),look.hair,'hair',side)
        if c=='bob':ImageDraw.Draw(art).rectangle((0,13,15,15),fill=skin)
        return art
    if c in ('buzz','bald'):
        art=panel((16,16),look.skin,'skin',side);d=ImageDraw.Draw(art)
        if c=='buzz':
            # Clipped close: the nap stops above and behind the ear, its edge a little uneven.
            b=buzz_colour(look);d.rectangle((0,0,15,9),fill=b);fuzz(d,(0,0,15,9),b,12 if side=='left' else 14)
            d.rectangle((front,6,front+5,15),fill=skin)
            for x in range(16):
                if not front<=x<=front+5 and _noise(x,10,13)%3==0:d.point((x,10),fill=b)
        else:
            # A horseshoe of close hair: a sideburn by the face, a narrow band over the ear, broad behind it.
            burn=front if side=='left' else front+5
            for x in range(16):
                behind=back[0]<=x<=back[1]
                bottom=12 if behind else 9 if x==burn else 6
                bald_band(d,x,4+_noise(x,4,22)%2,bottom-(_noise(x,bottom,23)%2 if behind else 0),look,24 if side=='left' else 26)
        ear(d);return art
    if c=='curls':
        art=loose_curls((16,16),look.hair);d=ImageDraw.Draw(art);d.rectangle((front,8,front+5,15),fill=skin);ear(d,9);return art
    art=panel((16,16),look.hair,'hair',side);d=ImageDraw.Draw(art)
    top={'side':5,'quiff':4,'mullet':4,'pigtails':5,'tied':5}[c]
    d.rectangle((front,top,front+5,15),fill=skin)
    if c in ('quiff','side'):
        # Short at the back of the neck too.
        d.rectangle((back[0],13,back[1],15),fill=skin)
    ear(d);return art


def cut_back(look):
    """The back of the head for the variety pass's cuts (and the knots and tails it draws for the older ones), or None."""
    c=look.cut;skin=rgb(look.skin);hair=rgb(look.hair);hi=shade(hair,8);lo=shade(hair,-8)
    if c=='bob':
        art=panel((16,16),look.hair,'hair','back');ImageDraw.Draw(art).rectangle((0,13,15,15),fill=skin);return art
    if c=='buzz':
        art=panel((16,16),look.skin,'skin','back');d=ImageDraw.Draw(art);b=buzz_colour(look);d.rectangle((0,0,15,10),fill=b);fuzz(d,(0,0,15,10),b,15)
        for x in range(16):
            if _noise(x,11,16)%3==0:d.point((x,11),fill=b)
        return art
    if c=='bald':
        # The horseshoe's back: broad from ear to ear, the crown bare above it, the nape cut short under it.
        art=panel((16,16),look.skin,'skin','back');d=ImageDraw.Draw(art)
        for x in range(16):bald_band(d,x,4+_noise(x,4,27)%2,12-_noise(x,12,28)%2,look,29)
        return art
    if c in ('quiff','side'):
        art=panel((16,16),look.hair,'hair','back');ImageDraw.Draw(art).rectangle((0,13,15,15),fill=skin);return art
    if c=='curls':return loose_curls((16,16),look.hair)
    if c=='pigtails':
        # Parted down the back into its two bunches: the part a faint line toward the crown.
        art=panel((16,16),look.hair,'hair','back');d=ImageDraw.Draw(art);d.line((7,0,7,5),fill=mix(hair,skin,.22));d.line((8,0,8,5),fill=lo);return art
    if c in ('bun','tied','ponytail') and look.varied:
        # Combed back to the knot or the tie: two faint strands leaning in toward it, and the nape under it.
        art=panel((16,16),look.hair,'hair','back');d=ImageDraw.Draw(art)
        if c=='bun':d.line((3,12,5,9),fill=shade(hair,5));d.line((12,12,10,9),fill=shade(hair,-5))
        elif c=='tied':d.line((2,2,6,8),fill=hi);d.line((13,2,9,8),fill=lo)
        else:d.line((2,1,6,5),fill=hi);d.line((13,1,9,5),fill=lo)
        if c=='ponytail':d.polygon([(0,12),(4,13),(11,13),(15,12),(15,15),(0,15)],fill=skin)
        else:d.rectangle((0,14,15,15),fill=skin)
        return art
    return None


def cut_top(look):
    c=look.cut
    if c=='buzz':
        art=panel((16,16),look.skin,'skin','top');d=ImageDraw.Draw(art);b=buzz_colour(look);d.rectangle((0,0,15,15),fill=b);fuzz(d,(0,0,15,15),b,17)
        return art
    if c=='bald':
        art=panel((16,16),look.skin,'skin','top');d=ImageDraw.Draw(art);d.line((5,9,9,8),fill=shade(look.skin,12));return art
    if c=='curls':return loose_curls((16,16),look.hair)
    return None


def cut_hat(look,side):
    """What the variety pass puts on the head's second layer: the fullness of a bob, a fringe, curls or a mullet's back (in the
    strands of the hair beneath, never a flat box), a quiff's height, a bun's knot, and the tails and braids that hang from a tie.
    None where the cut has nothing there."""
    c=look.cut;hair=rgb(look.hair);hi=shade(hair,14);lo=shade(hair,-14);band=shade(look.accent,-10)
    # A tie is an elastic: a pale accent (a white collar, a cream shirt) is blended into the hair so it never shows as a white dash.
    if sum(rgb(look.accent))>480:band=mix(shade(look.accent,-60),hair,.5)
    if side=='bottom':return None
    art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
    back=(6,15) if side=='left' else (0,9)
    behind=6 if side=='left' else 7
    if c=='bob':
        # The outer layer stands half a model unit off the head. Join the crown on all four
        # sides so that a nod never shows daylight between the hair and the scalp.
        if side=='back':return hair_patch(look,'back',(0,0,15,12),(0,1),31)
        if side in ('left','right'):return hair_patch(look,side,(0,0,15,12),(0,1),32)
        if side=='top':return hair_patch(look,'top',(0,0,15,15),(0,0),33)
        if side=='front':return hair_patch(look,'front',(0,0,15,2),(0,1),33)
        return None
    elif c=='fringe':
        if side=='back':return hair_patch(look,'back',(0,2,15,14),(0,2),34)
        if side in ('left','right'):return hair_patch(look,side,(back[0],3,back[1],14),(0,2),35)
        return None
    elif c=='curls':
        art=loose_curls((16,16),look.hair,5);d=ImageDraw.Draw(art)
        if side!='top':
            depth={'front':2,'back':10,'left':7,'right':7}[side]
            for x in range(16):
                edge=depth+_noise(x,depth,6)%3-1 if side!='front' else (depth if 3<=x<=12 else depth+2)
                d.line((x,max(0,edge),x,15),fill=(0,0,0,0))
    elif c=='quiff':
        if side=='front':
            art=hair_patch(look,'front',(3,0,12,2),(0,0),36);d=ImageDraw.Draw(art)
            for x,y in ((3,0),(12,0),(12,1)):art.putpixel((x,y),(0,0,0,0))
            d.point((5,1),fill=hi);d.point((6,0),fill=hi);d.point((11,2),fill=lo)
        elif side=='top':
            art=hair_patch(look,'top',(2,7,13,15),(0,0),37);d=ImageDraw.Draw(art);d.line((4,10,8,9),fill=hi)
        else:return None
    elif c=='mullet':
        if side=='back':return hair_patch(look,'back',(0,5,15,15),(0,2),38)
        if side in ('left','right'):
            x0,x1=(back[0]+3,back[1]) if side=='left' else (back[0],back[1]-3)
            return hair_patch(look,side,(x0,8,x1,15),(0,2),39)
        return None
    elif c=='pigtails':
        # A bunch tied behind each ear and hanging to the jaw, solid, with no line drawn round it.
        if side in ('left','right'):tail(d,behind,6,3,9,hair,band)
        elif side=='back':tail(d,0,6,3,9,hair,band);tail(d,13,6,3,9,hair,band)
        else:return None
    elif c=='bun' and look.varied:
        # The knot: wound hair, lit along its upper edge and shaded under, with the crease of the turn across it. No outline.
        if side=='back':knot(d,4,1,BUN_BACK,hair)
        elif side=='top':knot(d,4,0,BUN_TOP,hair)
        else:return None
    elif c=='tied' and look.varied:
        # Gathered low and tied at the nape, the tail down the neck.
        if side=='back':tail(d,6,8,4,7,hair,band)
        else:return None
    elif c=='ponytail' and look.varied:
        # Tied high at the back of the head, the tail falling to the collar.
        if side=='back':tail(d,6,4,4,11,hair,band)
        else:return None
    elif c=='braids' and look.varied:
        # Two braids down the back, one over each shoulder, tied at their ends.
        if side=='back':plait(d,2,4,10,hair,band);plait(d,11,4,10,hair,band)
        elif side in ('left','right'):plait(d,behind,5,9,hair,band)
        else:return None
    else:return None
    return art


# 0.4.679: the earth on a Last Seen child's cheek, drawn for the picture's right cheek (x, y, how much earth).
EARTH_SMEAR=((11,10,.22),(12,10,.34),(11,11,.28),(12,11,.5),(13,11,.46),(12,12,.38),(13,12,.62),(14,12,.42),(13,13,.52),(14,13,.64),
             (15,13,.38),(14,14,.46),(15,14,.52),(13,14,.24))


def earth_side(art,look,side):
    """The same earth carried on round the jaw onto the side of the head that lay on the ground."""
    if not (look.varied and look.mark.startswith('lastseen_') and look.face_style=='child'):return
    right=look.mark in ('lastseen_rocio','lastseen_brian','lastseen_abril','lastseen_santino')
    if side!=('left' if right else 'right'):return
    for x,y,t in ((0,12,.42),(0,13,.58),(1,13,.36),(0,14,.5),(1,14,.4),(2,14,.2)):
        x=x if side=='left' else 15-x;art.putpixel((x,y),mix(art.getpixel((x,y)),'#6e5840',t)+(255,))


def museum_face(im,look):
    """0.4.749, the waxworks: a face cast in wax. The whites of the eyes too clean and a glint set into each, the same on every
    figure; a gloss along the brow, the bridge of the nose and the top of each cheek, where a modeller's wax catches a light."""
    if look.mark!='museum':return im
    px=im.load()
    for y in range(16):
        for x in range(16):
            if px[x,y][:3]==(233,226,206):px[x,y]=(247,245,238,255)
    for x in (4,11):
        if px[x,7][:3]!=(247,245,238):px[x,7]=(252,252,250,255)
    def lift(x,y,k):
        r,g,b,a=px[x,y];px[x,y]=(min(255,r+k),min(255,g+k),min(255,b+k),a)
    for x in range(5,11):lift(x,3,14)
    for y in (8,9):lift(7,y,12)
    for x in (2,3,12,13):lift(x,10,12)
    return im


def face(look):
    if look.face_style and look.face_style not in ('young_teen','child'):return hollow_face(look)
    if look.mark.startswith('family_'):return family_face(look)
    im=panel((16,16),look.skin,'skin');d=ImageDraw.Draw(im)
    skin=rgb(look.skin);dark=shade(look.skin,-36);cheek=shade(look.skin,-12)
    hair=rgb(look.hair);hlo=shade(hair,-13);hhi=shade(hair,16)
    # A small cheek plane, nose and lip; no portrait image or airbrushed gradients.
    d.line((1,10,1,13),fill=cheek);d.line((14,10,14,13),fill=cheek)
    d.rectangle((7,8,8,10),fill=shade(skin,8));d.line((8,9,8,10),fill=dark)
    d.line((6,13,9,13),fill=shade(skin,-42));d.line((6,14,9,14),fill=shade(skin,-9))
    if look.mark in ('dead','wax'):
        for x in (3,10):d.line((x,8,x+2,8),fill=dark)
    elif look.mark=='possessed':
        # Sunken sockets with the whites showing and no iris; a bloodless mouth held a little open.
        for x in (3,10):
            d.rectangle((x-1,6,x+3,9),fill=shade(skin,-58));d.rectangle((x,7,x+2,8),fill='#e2ded2');d.line((x,6,x+2,6),fill=shade(skin,-80));d.point((x+1,8),fill='#b9b2a4')
        d.rectangle((6,12,9,13),fill='#3a2a2c');d.line((6,12,9,12),fill='#8f7b7a');d.line((4,10,4,11),fill=shade(skin,-30));d.line((11,10,11,11),fill=shade(skin,-30))
    elif look.mark=='witch':
        for x in (2,10):
            d.rectangle((x,6,x+3,9),fill='#333e34');d.rectangle((x+1,7,x+2,7),fill='#c2c197')
        d.rectangle((6,12,9,13),fill='#303a30');d.point((6,12),fill='#c3bfa4');d.point((9,12),fill='#c3bfa4')
    else:
        for x in (3,10):
            d.line((x,6,x+2,6),fill=shade(hair,-4))
            d.rectangle((x,7,x+2,8),fill='#e9e2ce')
            iris=x+(1 if x==3 or look.level_eyes else 0)
            d.line((iris,7,iris,8),fill=rgb(look.eyes));d.point((iris,8),fill='#343331')
        if look.mark=='unsure':
            # Brows lifted a pixel, eyes gone to one side (toward the booth), the mouth drawn in small.
            for x in (3,10):
                d.line((x,6,x+2,6),fill=skin);d.line((x,5,x+2,5),fill=shade(hair,-4))
                d.rectangle((x,7,x+2,8),fill='#e9e2ce');d.line((x,7,x,8),fill=rgb(look.eyes));d.point((x,8),fill='#343331')
            d.line((6,13,9,13),fill=skin);d.line((7,13,8,13),fill=shade(skin,-50))
        if look.mark=='despair':
            d.line((3,5,5,6),fill=hair);d.line((10,6,12,5),fill=hair)
            d.line((4,9,4,11),fill=shade(skin,-25));d.line((11,9,11,12),fill=shade(skin,-25))
            d.line((6,13,7,12,8,12,9,13),fill=shade(skin,-44))
        if look.mark.startswith('notyet_'):
            # 0.4.663: open, and looking at nothing: the irises level, a shadow under each eye, the mouth a slack line. The face's
            # seams follow (notyet_seam), each where the machine last opened it.
            for x in (3,10):d.line((x,9,x+2,9),fill=shade(skin,-22))
            d.line((6,13,9,13),fill=shade(skin,-30))
            notyet_seam(d,look,{'notyet_ines':[((5,4),(11,4)),((12,10),(14,14))],'notyet_bram':[((8,0),(8,4)),((1,9),(3,14))],
                'notyet_odile':[((1,3),(14,3)),((13,6),(13,13))]}[look.mark])
    if look.mark in ('truant','truant_leer'):
        # Tired: shadow under both eyes, one lid (the picture's left) heavier than the other, the mouth a pixel off true.
        for x in (3,10):d.line((x,9,x+2,9),fill=shade(skin,-24))
        d.line((3,7,5,7),fill=shade(skin,-14));d.point((3,8),fill=shade(skin,-30))
        d.line((6,13,9,13),fill=shade(skin,-9));d.line((5,13,8,13),fill=shade(skin,-42))
        if look.mark=='truant_leer':
            # The leer, on the side that shows round a corner (his left, the picture's right): that eye narrowed to a slit under a
            # lowered brow, and that corner of the mouth pulled up, tight.
            d.rectangle((10,5,12,9),fill=skin);d.line((10,6,12,7),fill=shade(hair,-4));d.line((10,8,12,8),fill='#e9e2ce');d.point((11,8),fill=rgb(look.eyes))
            d.line((10,9,12,9),fill=shade(skin,-24))
            d.line((5,13,8,13),fill=shade(skin,-9));d.line((6,13,8,13),fill=shade(skin,-44));d.line((9,12,10,11),fill=shade(skin,-44));d.point((11,11),fill=shade(skin,-20))
    if look.mark=='lodging_daniel':
        # 0.4.602: years in one room. Shadow under both eyes, the brows drawn down toward the nose, the cheeks gone in.
        for x in (3,10):d.line((x,9,x+2,9),fill=shade(skin,-26))
        d.point((5,7),fill=shade(hair,-4));d.point((10,7),fill=shade(hair,-4))
        d.line((2,10,2,12),fill=shade(skin,-22));d.line((13,10,13,12),fill=shade(skin,-22))
    if look.mark.startswith('lodging_failed'):
        # 0.4.602: a face nobody keeps up any more. No brows; the lids come half down over dull eyes that do not agree (the
        # picture's right one sits a pixel low); the mouth a thin line a pixel off the middle; and a seam along the jaw.
        for x in (3,10):d.rectangle((x,6,x+2,9),fill=skin)
        d.line((3,7,5,7),fill=shade(skin,-30));d.line((3,8,5,8),fill='#cfc8b6');d.point((4,8),fill=rgb(look.eyes))
        d.line((10,8,12,8),fill=shade(skin,-30));d.line((10,9,12,9),fill='#cfc8b6');d.point((11,9),fill=rgb(look.eyes))
        d.rectangle((6,13,9,14),fill=skin);d.line((7,13,10,13),fill=shade(skin,-46))
        d.line((1,15,14,15),fill=shade(skin,-34));d.point((0,14),fill=shade(skin,-34));d.point((15,14),fill=shade(skin,-34))
    if look.mark.startswith('borrasca_dana'):
        # Dull eyes under heavy lids, shadow under them, the cheeks hollow and the mouth a little open. Straight ahead, or (aside)
        # both gone to her right.
        aside=look.mark.endswith('_aside')
        if look.mark.endswith('_scream'):
            # 0.4.439, at the blade: the eyes wide open, whites all round and the irises rolled up, the brows pulled up and in, the
            # mouth stretched open as far as it goes, dark inside, a row of teeth showing at the top.
            for x in (3,10):
                inner=x+2 if x==3 else x
                d.line((x,5,x+2,5),fill=shade(skin,-40));d.point((inner,4),fill=shade(skin,-40))
                d.rectangle((x,6,x+2,9),fill='#e2dccb');d.point((x+1,6),fill=rgb(look.eyes));d.point((x+1,7),fill='#2a2826')
                d.line((x,10,x+2,10),fill=shade(skin,-36))
            d.line((4,11,4,13),fill=shade(skin,-30));d.line((11,11,11,13),fill=shade(skin,-30))
            d.rectangle((5,11,10,15),fill='#2b1312');d.line((6,11,9,11),fill='#d3ccb8');d.rectangle((6,14,9,15),fill='#5a1f1d')
            d.line((5,11,5,15),fill=shade(skin,-52));d.line((10,11,10,15),fill=shade(skin,-52))
        else:
            for x in (3,10):
                d.line((x,6,x+2,6),fill=shade(skin,-34));d.rectangle((x,7,x+2,8),fill='#d4cdbd')
                iris=x if aside else x+1
                d.line((iris,7,iris,8),fill=rgb(look.eyes));d.point((iris,8),fill='#2a2826')
                d.line((x,9,x+2,9),fill=shade(skin,-30))
            d.line((4,10,4,12),fill=shade(skin,-22));d.line((11,10,11,12),fill=shade(skin,-22))
            d.line((6,13,9,13),fill=shade(skin,-58));d.line((7,14,8,14),fill=shade(skin,-32))
    if look.face_style in ('young_teen','child'):
        # A child's plain, fuller face; no adult cheek hollows, heavy brow or painted lip.
        d.rectangle((1,9,2,14),fill=skin);d.rectangle((13,9,14,14),fill=skin)
        d.rectangle((7,8,8,11),fill=skin);d.point((7,9),fill=shade(skin,7));d.point((8,10),fill=shade(skin,-13))
        for x in (3,10):
            d.line((x,6,x+2,6),fill=shade(hair,7));d.rectangle((x,7,x+2,8),fill='#ded8c5')
            d.line((x+1,7,x+1,8),fill=rgb(look.eyes));d.point((x+1,8),fill='#343331')
        d.rectangle((5,12,10,15),fill=skin);d.line((6,13,9,13),fill=shade(skin,-24))
        d.point((4,10),fill=shade(skin,-7));d.point((11,10),fill=shade(skin,-7))
    if look.mark.startswith('lastseen_') and look.face_style=='child':
        # 0.4.667, Last Seen: the ones who come back. The face they went in, a little grey under the eyes, the irises level and
        # looking at nothing, the mouth closed; earth dried on one cheek, as if they had lain with that side down.
        for x in (3,10):d.line((x,9,x+2,9),fill=shade(skin,-15))
        d.line((6,13,9,13),fill=shade(skin,-30))
        side=12 if look.mark in ('lastseen_rocio','lastseen_brian','lastseen_abril','lastseen_santino') else 2
        if look.varied:
            # 0.4.679: dried earth smeared from the cheekbone down to the jaw's edge, heaviest where the face lay on the ground and
            # thinning toward the nose, worked into the skin rather than sitting on it (three hard pixels read as a blotch). It runs
            # on round the side of the head (earth_side).
            for x,y,t in EARTH_SMEAR:
                x=x if side==12 else 15-x;im.putpixel((x,y),mix(im.getpixel((x,y)),'#6e5840',t)+(255,))
        else:
            d.point((side,11),fill='#7a6246');d.point((side+1,12),fill='#86704f');d.point((side,12),fill='#6c5640')
    if plain_face(look):features(d,look)
    if look.mark in ('hedidit_bea_scowl','hedidit_bea_smile'):
        if look.mark.endswith('_scowl'):
            # Cross: both brows drawn down hard toward the nose, and the mouth turned down at its corners.
            d.rectangle((2,4,13,6),fill=skin);brow=shade(hair,-22)
            d.point((3,5),fill=brow);d.line((4,6,5,6),fill=brow);d.point((5,7),fill=brow)
            d.point((12,5),fill=brow);d.line((10,6,11,6),fill=brow);d.point((10,7),fill=brow)
            d.rectangle((4,12,11,14),fill=skin);d.line((6,12,9,12),fill=shade(skin,-60));d.point((5,13),fill=shade(skin,-60));d.point((10,13),fill=shade(skin,-60))
            d.point((5,14),fill=shade(skin,-30));d.point((10,14),fill=shade(skin,-30));d.line((6,13,9,13),fill=shade(skin,-14))
        else:
            # A wide smile, open: its corners up into the cheeks, a dark line of mouth and the lip under it; the cheeks a little pink.
            d.rectangle((3,11,12,14),fill=skin)
            d.point((4,12),fill=shade(skin,-40));d.point((11,12),fill=shade(skin,-40))
            d.line((5,13,10,13),fill='#7a3832');d.line((6,14,9,14),fill='#c0706a');d.line((6,13,9,13),fill='#5a2622')
            d.point((3,11),fill=mix(look.skin,'#e08a80',.35));d.point((12,11),fill=mix(look.skin,'#e08a80',.35))
    if look.age:
        d.line((5,3,10,3),fill=cheek)
        for x in (2,13):d.point((x,9),fill=dark)
        if look.age==2:
            d.line((5,11,5,12),fill=cheek);d.line((10,11,10,12),fill=cheek)
            d.line((6,1,10,1),fill=cheek)
    if look.beard:beard(im,look)
    if look.glasses:
        c='#666250';d.rectangle((2,6,6,9),outline=c);d.rectangle((9,6,13,9),outline=c)
        d.line((6,7,9,7),fill=c);d.line((0,7,2,7),fill=c);d.line((13,7,15,7),fill=c)
    covered=costume_face(look)
    if covered is not None:im.paste(covered,(0,0));d=ImageDraw.Draw(im)
    if 'pale' in look.costume.split():
        for x in (3,10):d.line((x-1,5,x+3,5),fill='#4a4248')
        d.line((6,13,9,13),fill='#5a2a34');d.line((6,14,9,14),fill='#7a3a44')
    if 'vampire' in look.costume.split():
        # 0.4.485: shadow under the brows, a red mouth, and the two teeth of a set from the dime store.
        for x in (3,10):d.line((x-1,5,x+3,5),fill='#4a3a44')
        d.line((6,13,9,13),fill='#8a1c24');d.point((6,14),fill='#f6f2e8');d.point((9,14),fill='#f6f2e8')
    if 'cat' in look.costume.split():
        # A black nose and three whiskers a side, in eyebrow pencil.
        d.rectangle((7,10,8,10),fill='#1c1a1c')
        for y0,y1 in ((10,10),(12,12)):d.line((1,y0,4,y1),fill='#1c1a1c');d.line((11,y1,14,y0),fill='#1c1a1c')
        d.line((2,14,4,13),fill='#1c1a1c');d.line((11,13,13,14),fill='#1c1a1c')
    if 'scarecrow' in look.costume.split():
        # A patch for a nose, round red cheeks, and a mouth stitched from ear to ear.
        d.rectangle((7,9,8,10),fill='#e07a1c');d.line((3,13,12,13),fill='#3a2a1e')
        for x in (3,5,7,9,11):d.point((x,12),fill='#3a2a1e');d.point((x+1,14),fill='#3a2a1e')
        for x in (2,12):d.rectangle((x,10,x+1,11),fill='#d86a5a')
    if cut_front(d,look,skin,hair,hlo,hhi):pass
    elif look.cut=='receding':
        d.rectangle((0,0,1,5),fill=hair);d.rectangle((14,0,15,5),fill=hair)
        if lit_in_strands(look):strands(d,((1,1,hhi),(0,3,hhi),(14,1,hhi),(15,3,hhi),(2,0,hlo),(13,0,hlo)))
        else:d.line((1,0,3,0),fill=hhi);d.line((12,0,14,0),fill=hhi)
    elif look.cut=='close':
        d.rectangle((0,0,15,1),fill=hair);d.line((0,2,2,2),fill=hlo);d.line((13,2,15,2),fill=hlo)
    elif look.cut=='ponytail':
        # Hair swept off her face, with a short side fringe and the ears left clear.
        d.rectangle((0,0,15,2),fill=hair);d.polygon([(0,2),(7,2),(4,4),(2,5),(2,9),(1,12),(0,12)],fill=hair)
        d.polygon([(11,2),(15,2),(15,12),(14,10),(13,4)],fill=hair)
        if lit_in_strands(look):strands(d,((1,2,hhi),(2,1,hhi),(4,2,hlo),(14,2,hhi),(14,4,hhi),(15,7,hlo)))
        else:d.line((1,2,4,2),fill=hhi);d.line((14,2,14,5),fill=hhi)
    elif look.cut in ('long','bun','braids'):
        d.rectangle((0,0,15,2),fill=hair);d.polygon([(0,2),(6,2),(4,4),(2,5),(2,13),(0,14)],fill=hair)
        d.polygon([(9,2),(15,2),(15,14),(13,12),(13,4)],fill=hair)
        if lit_in_strands(look):strands(d,((1,2,hhi),(1,3,hhi),(0,6,hhi),(1,9,hlo),(14,3,hhi),(14,4,hhi),(15,8,hhi),(14,11,hlo)))
        else:d.line((1,2,1,7),fill=hhi);d.line((14,3,14,10),fill=hhi)
        if look.cut=='braids':
            for y in (5,8,11):d.rectangle((0,y,1,y+1),fill=hhi);d.rectangle((14,y,15,y+1),fill=hhi)
    elif look.cut=='coils':
        # Tight coils standing up from a rounded hairline; the hat layer carries their height.
        d.polygon([(0,0),(15,0),(15,5),(14,4),(13,3),(11,2),(4,2),(2,3),(1,4),(0,5)],fill=hair)
        for x,y in ((1,1),(4,0),(7,1),(10,0),(13,1),(2,3),(14,3)):d.point((x,y),fill=hhi);d.point((min(15,x+1),min(5,y+1)),fill=hlo)
    elif look.cut=='messy':
        d.polygon([(0,0),(15,0),(15,4),(13,3),(12,4),(10,2),(8,4),(6,2),(4,5),(2,3),(0,5)],fill=hair)
        # 0.4.679 (the owner: "The line is present in Santino messy short too"): the highlight is broken into short strands, a lock
        # at a time, not one bar across the forehead.
        if lit_in_strands(look):strands(d,((2,1,hhi),(3,2,hhi),(5,1,hlo),(7,0,hhi),(8,1,hhi),(9,3,hlo),(11,1,hhi),(12,2,hhi)))
        else:d.line((2,1,5,1),fill=hhi);d.line((9,1,12,1),fill=hhi)
    else:
        d.polygon([(0,0),(15,0),(15,3),(12,2),(8,2),(5,4),(2,3),(0,4)],fill=hair)
        if lit_in_strands(look):strands(d,((2,1,hhi),(3,2,hhi),(6,1,hhi),(7,0,hhi),(10,1,hlo),(12,0,hhi)))
        else:d.line((2,1,7,1),fill=hhi);d.line((10,0,10,2),fill=hlo)
    if look.mark=='pell_callum':
        # A drop run down from his wet hair to his temple.
        d.point((13,5),fill=shade(skin,24));d.point((13,6),fill=shade(skin,12))
    if look.mark=='possessed':
        for x,y0,y1 in ((2,4,15),(13,4,15)):d.line((x,y0,x,y1),fill=hair)
        d.line((6,3,6,5),fill=hlo);d.line((11,3,11,5),fill=hlo)
    if look.mark=='diner_split':
        # A slack, off-axis opening in the same face; no decorative rows of teeth.
        d.rectangle((5,11,8,15),fill='#382d2b');d.rectangle((7,13,9,15),fill='#382d2b')
        d.line((4,11,4,14),fill=shade(skin,-28));d.line((10,12,10,15),fill=shade(skin,-36))
        d.line((5,10,7,10),fill='#967967');d.line((10,14,12,13),fill=shade(skin,-16))
    if look.mark in ('diner_second','diner_split'):
        for x in (3,10):
            d.rectangle((x,7,x+2,8),fill='#718b60')
            d.line((x+1,7,x+1,8),fill='#e6ead8')
    if look.mark in ('freckles','borrasca_kimber'):
        for x,y in ((3,10),(5,10),(11,10),(12,11)):d.point((x,y),fill=shade(skin,-28))
    if look.mark=='lake_tess':
        # 0.4.830, the owner on Tess: "her freckles might look better even". Two to a cheek, level, the one side the other's mirror.
        for x in (3,5):d.point((x,10),fill=shade(skin,-28));d.point((15-x,10),fill=shade(skin,-28))
    if look.mark=='scar':
        d.line((11,5,10,7,12,9,11,11),fill='#9d705e');d.point((12,8),fill=shade(skin,14))
    if look.mark=='sauce':
        d.line((5,12,5,14),fill='#a85c36');d.point((10,13),fill='#a85c36');d.point((7,14),fill='#c07847')
    if look.mark=='changed':
        d.line((3,7,5,7),fill='#625846');d.line((10,7,12,7),fill='#625846');d.line((6,13,9,13),fill='#70594a')
    c=set(look.costume.split())
    if 'yarn' in c or 'mop' in c:
        # A wig worn down over the face: strands of different lengths, with gaps the eyes look out through.
        for x in range(16):
            if x%3==0 and 2<x<14:continue
            length=15 if x<2 or x>13 else 9+(x*7)%6
            d.line((x,0,x,length),fill=hhi if (x*5)%4==0 else hair)
    if 'hood' in c:
        cloth=rgb(look.cloth)
        d.rectangle((0,0,15,2),fill=cloth);d.rectangle((0,0,1,15),fill=cloth);d.rectangle((14,0,15,15),fill=cloth)
        for x in (3,5,8,10,12):d.line((x,3,x,6+x%3),fill=hair)
        for x in (4,9,12):d.point((x,3),fill='#a8acae')
    return im


def borrasca_cloth(im,look,side):
    """The five Drisking outfits, using the same clustered marks as the rest of the cast."""
    d=ImageDraw.Draw(im);w,h=im.size;mid=w//2
    if side in ('top','bottom'):return im
    if look.mark=='borrasca_kyle':
        for y in range(5,h,6):d.rectangle((0,y,w-1,min(h-1,y+1)),fill=rgb(look.accent))
    elif look.mark=='borrasca_kimber':
        if side=='front':
            d.line((mid,3,mid,h-1),fill=rgb(look.accent));d.point((mid+1,9),fill='#eee5c8')
            for x in (2,w-5):d.line((x,h-8,x+2,h-10),fill=shade(look.cloth,-24))
        if side=='back':
            d.line((1,5,w-2,5),fill=shade(look.cloth,-14))
            d.rectangle((mid-2,0,mid+1,7),fill=rgb(look.hair));d.line((mid-2,3,mid+1,3),fill='#52615c')
    elif look.mark=='borrasca_sheriff':
        d.rectangle((0,h-4,w-1,h-1),fill='#393a32')
        if side=='front':
            d.line((1,1,4,1),fill=shade(look.cloth,-25));d.line((w-5,1,w-2,1),fill=shade(look.cloth,-25))
            d.line((4,7,4,11),fill='#c9b879');d.line((2,9,6,9),fill='#c9b879');d.point((4,9),fill='#8c7b4c')
            d.rectangle((w-6,8,w-3,9),fill='#625c47');d.line((w-5,8,w-3,8),fill='#c1bc9b')
            d.rectangle((mid-2,h-3,mid+1,h-2),fill='#b9a16c')
    elif look.mark=='borrasca_prescott':
        vest='#786149'
        if side=='front':
            d.rectangle((0,0,mid-3,h-1),fill=vest);d.rectangle((mid+2,0,w-1,h-1),fill=vest)
            for y in (5,11,17):d.line((0,y,mid-3,y),fill='#66513d');d.line((mid+2,y,w-1,y),fill='#66513d')
            d.rectangle((1,6,4,9),fill='#c2b699');d.rectangle((2,7,3,8),fill='#56664c')
        else:
            d.rectangle((0,0,w-1,h-1),fill=vest)
            for y in (5,11,17):d.line((0,y,w-1,y),fill='#66513d')
    elif look.mark=='borrasca_worker':
        d.rectangle((0,0,w-1,h-4),fill='#b97d42')
        if side=='front':d.rectangle((mid-1,1,mid,h-4),fill=rgb(look.cloth))
        d.line((0,13,w-1,13),fill='#d2cfb7');d.line((0,14,w-1,14),fill='#a9b2a5')
        if side in ('front','back'):
            for x in (2,w-4):d.line((x,2,x,12),fill='#c6c6ae')
            if side=='front':d.rectangle((w-6,7,w-3,10),outline='#85663e')
    elif look.mark=='borrasca_worker_two':
        # A canvas chore coat, buttoned, with two patch pockets and a reflective band low on the back; no vest.
        coat=rgb(look.cloth);d.rectangle((0,h-3,w-1,h-1),fill=shade(coat,-18))
        if side=='front':
            d.line((mid,0,mid,h-1),fill=shade(coat,-26))
            for y in (3,8,13):d.point((mid+1,y),fill='#2f2a22')
            for x0 in (1,w-6):d.rectangle((x0,8,x0+4,12),outline=shade(coat,-22));d.line((x0,8,x0+4,8),fill=shade(coat,14))
            d.line((1,1,mid-2,3),fill=shade(coat,16));d.line((w-2,1,mid+2,3),fill=shade(coat,16))
        elif side=='back':
            d.line((0,h-6,w-1,h-6),fill='#d8d8c6');d.line((0,h-5,w-1,h-5),fill='#a8aea2')
            d.line((2,1,w-3,1),fill=shade(coat,-14))
    return im


def dana_torso(size,look,side):
    """0.4.439 (owner: "She doesn't need to be in the nude, but her clothing should be in scraps"; "bare torso too, using the navel
    shadowing"): what is left of a smock. A ragged band across the chest hung from two torn straps, rags at the hips, and between them
    the bare midriff: the ribs showing, the navel a dark pixel with a softer one beside it a little right of the middle (the crop top's
    shading, 0.4.201), a bruise on one side. The shoulders and the small of the back are bare too."""
    w,h=size;skin=rgb(look.skin);c=rgb(look.cloth);lo=shade(c,-22);stain='#7a6c58'
    if side=='bottom':return panel(size,look.cloth,'cloth',side)
    im=panel(size,look.skin,'skin',side);d=ImageDraw.Draw(im)
    if side=='top':return im
    # Rows in the 24-row face: the chest band from 3 to about 10, the hip rags from about 18 down.
    chest=[10,11,9,10,12,10,9,11,10,12,11,9,10,11,10,9]
    hips=[18,17,19,18,20,18,17,18,19,17,18,20,19,18,17,19]
    for x in range(w):
        cb,hb=chest[x%16],hips[(x*3+1)%16]
        if side in ('left','right'):cb,hb=cb-1,hb+1
        d.line((x,3,x,cb),fill=c);d.point((x,cb),fill=lo)
        d.line((x,hb,x,h-1),fill=c);d.point((x,hb),fill=lo)
    if side in ('front','back'):
        for x0 in (3,w-5):d.rectangle((x0,0,x0+1,3),fill=c)
        for x,y in ((5,5),(11,7),(2,20),(12,21)):d.point((x,y),fill=skin)
        for x,y in ((7,6),(8,6),(9,21),(4,22)):d.point((x,y),fill=stain)
    if side=='front':
        for y in (12,14):d.line((2,y,4,y),fill=shade(skin,-16));d.line((w-5,y,w-3,y),fill=shade(skin,-16))
        d.point((8,15),fill=shade(skin,-62));d.point((7,15),fill=shade(skin,-26))
        for x,y in ((12,13),(13,13),(12,14)):d.point((x,y),fill='#8a7686')
    if side=='back':
        d.line((w//2,11,w//2,16),fill=shade(skin,-14))
    return im


# June's one-piece is drawn round her by itself; the other swimsuits are two pieces.
ONE_PIECE=('pell_june_robe','pell_june_swim')


def two_pieces(d,size,cloth,trim):
    """The two bands of a swimsuit, on any side of the body: the top's under the arms, and the bottoms' from their pale waist down."""
    w,h=size
    d.rectangle((0,8,w-1,10),fill=cloth);d.rectangle((0,h-6,w-1,h-1),fill=cloth);d.line((0,h-6,w-1,h-6),fill=trim)


def cloth_face(size,look,side='front'):
    if look.mark.startswith('borrasca_dana'):return dana_torso(size,look,side)
    im=panel(size,look.cloth,'cloth',side);d=ImageDraw.Draw(im);w,h=size
    c=rgb(look.cloth);a=rgb(look.accent);lo=shade(c,-19);hi=shade(c,16)
    if 'wraps' in look.costume.split():
        # 0.4.485: wound round in strips, each a little off the level, every side alike.
        for y in range(2,h,4):d.line((0,y,w-1,y+1),fill=shade(c,-26))
        if side=='front':d.line((w-5,h-9,w-4,h-3),fill=shade(c,-34))
        return im
    if 'ghost' in look.costume.split():
        # A bedsheet: nothing at the neck, and the folds it hangs in.
        for x in range(2,w-1,5):d.line((x,2+x%3,x,h-2-x%2),fill=shade(c,-12))
        return im
    if look.style=='flannel':
        for x in range(3,w,7):d.line((x,0,x,h-1),fill=lo);d.line((x+1,0,x+1,h-1),fill=hi)
        for y in range(4,h,7):d.line((0,y,w-1,y),fill=lo);d.line((0,y+1,w-1,y+1),fill=shade(c,7))
    if look.style=='knit':
        for x in range(2,w-2,4):d.line((x,3,x,min(h-3,13)),fill=shade(c,7))
        if h>7:d.line((1,h-3,w-2,h-3),fill=lo)
    if look.mark in ('pell_june_robe','pell_june_swim') and side!='front':
        # 0.4.533: June's one-piece round the back and sides: low at the back, the straps crossing to it, the suit faded where the
        # sun has had it; its legs cut high at the sides.
        if side=='top':
            # Across the shoulders: bare, the two straps over them.
            im=panel(size,look.skin,'skin',side);d=ImageDraw.Draw(im)
            for x in (2,3,w-4,w-3):d.line((x,0,x,h-1),fill=c)
            return im
        if side=='bottom':return im
        if side=='back':
            d.rectangle((0,0,w-1,6),fill=rgb(look.skin));d.line((0,6,w-1,6),fill=shade(look.skin,-14))
            for k in range(7):d.point((2+k//2,k),fill=c);d.point((w-3-k//2,k),fill=c)
            d.line((1,7,w-2,7),fill=a)
            d.rectangle((0,h-2,1,h-1),fill=rgb(look.skin));d.rectangle((w-2,h-2,w-1,h-1),fill=rgb(look.skin))
        else:
            d.line((0,1,w-1,1),fill=lo)
            d.rectangle((0,h-3,w-1,h-1),fill=rgb(look.skin));d.line((0,h-4,w-1,h-4),fill=a)
        for x,y in ((3,12),(w-5,15),(5,18)):d.point((min(w-1,x),y),fill=hi)
        return im
    if look.style=='swim' and side not in ('front','bottom'):
        # 0.4.830: the two pieces go on round the sides and the back. They had been painted on the front alone, over a dark shirt.
        im=panel(size,look.skin,'skin',side);d=ImageDraw.Draw(im)
        if side!='top':two_pieces(d,size,c,a)
        if side in ('top','back'):
            for x in (2,3,w-4,w-3):d.line((x,0,x,h-1 if side=='top' else 7),fill=c)
        if side=='back':d.line((4,7,w-5,7),fill=a)
        return im
    if side=='back':
        d.line((1,2,w-2,2),fill=lo)
        if look.style in ('suit','coat','uniform','waistcoat'):d.line((w//2,3,w//2,h-3),fill=shade(c,-7))
        if look.mark=='cottage_braces':
            for x in range(2,w-1,4):d.line((x,1,x,h-3),fill=shade(c,-17))
            d.line((2,0,w//2,h-4,w-3,0),fill='#58402f',width=2)
        if look.mark=='cottage_apron':
            d.line((1,h-7,w-2,h-7),fill=a);d.line((w//2,h-7,w//2-2,h-2),fill=a)
        if look.mark=='longer_rowan':
            # 0.4.622: the apron's straps crossed between the shoulder blades, and its strings tied in a bow at the small of the back
            st=shade(a,-12);d.line((2,0,w-3,h-9),fill=st,width=2);d.line((w-3,0,2,h-9),fill=st,width=2)
            d.line((0,h-9,w-1,h-9),fill=st);m=w//2;d.line((m,h-9,m-3,h-6),fill=st);d.line((m,h-9,m+3,h-6),fill=st)
        if look.mark.startswith('diner_'):
            d.line((0,h-7,w-1,h-7),fill=a,width=2)
            d.line((w//2,h-7,w//2-3,h-4,w//2-1,h-3),fill=shade(a,-18))
            d.line((w//2,h-7,w//2+3,h-5,w//2+1,h-3),fill=a)
        if look.mark=='movie_stripes':
            for y in range(3,h-1,4):d.line((0,y,w-1,y),fill=a);d.line((0,y+1,w-1,y+1),fill=shade(a,-14))
        if look.style=='smock':
            d.line((2,h-8,w-3,h-8),fill=lo);d.line((2,h-7,w-3,h-7),fill=shade(c,8));d.point((2,h-7),fill=shade(c,-34));d.point((w-3,h-7),fill=shade(c,-34))
        if look.style=='hoodie':
            # The hood, down: it lies on the shoulders, a seam along its middle; and the ribbed hem.
            mid=w//2
            d.polygon([(2,0),(w-3,0),(w-4,7),(mid,9),(mid-1,9),(3,7)],fill=shade(c,-12))
            d.line((2,0,3,7,mid-1,9),fill=lo);d.line((w-3,0,w-4,7,mid,9),fill=lo);d.line((mid-1,1,mid-1,8),fill=shade(c,-24))
            d.line((0,h-2,w-1,h-2),fill=lo)
        if look.style=='jersey':
            d.rectangle((0,0,2,1),fill=a);d.rectangle((w-3,0,w-1,1),fill=a);numerals(d,str(look.jersey),w//2,6,a)
        if look.mark=='pell_tilly':
            # 0.4.524: her backpack, worn: its body, the flap over its top, a pocket on its front with the zip along it; and on the
            # zip's pull a keyring, two keys and a plastic fob.
            pack='#5d7f9e';d.rectangle((2,3,w-3,h-3),fill=pack);d.rectangle((2,3,w-3,8),fill=shade(pack,-14));d.line((2,8,w-3,8),fill=shade(pack,-32))
            d.rectangle((4,12,w-5,h-5),fill=shade(pack,10),outline=shade(pack,-24));d.line((5,12,w-6,12),fill='#c8ccd0')
            d.point((w-6,13),fill='#d8d0b0');d.point((w-6,14),fill='#d8d0b0');d.point((w-7,15),fill='#d8d0b0');d.point((w-5,15),fill='#e0c23a')
        return borrasca_cloth(im,look,side) if look.mark.startswith('borrasca_') else im
    if side!='front':return borrasca_cloth(im,look,side) if look.mark.startswith('borrasca_') else im
    mid=w//2
    d.rectangle((mid-2,0,mid+1,1),fill=rgb(look.skin))
    if look.style in ('suit','coat','uniform','waistcoat','apron'):
        shirt='#d8cdb8'
        d.polygon([(mid-4,1),(mid+3,1),(mid+2,11),(mid-3,11)],fill=shirt)
        d.polygon([(mid-4,1),(mid-1,4),(mid-3,5)],fill='#f0e6cc')
        d.polygon([(mid+3,1),(mid,4),(mid+2,5)],fill='#eee0c6')
        d.polygon([(mid-1,3),(mid,3),(mid+1,5),(mid,12),(mid-2,10),(mid-1,5)],fill=a)
        d.polygon([(1,1),(mid-4,1),(mid-1,9),(mid-3,14)],fill=hi)
        d.line((mid-4,1,mid-1,9,mid-3,14),fill=lo)
        d.polygon([(w-2,1),(mid+3,1),(mid,9),(mid+2,14)],fill=hi)
        d.line((mid+3,1,mid,9,mid+2,14),fill=lo)
        for y in (15,19):d.point((mid,y),fill=shade(a,-16))
        d.line((2,16,5,16),fill=lo);d.line((w-6,16,w-3,16),fill=lo)
        d.line((w-6,7,w-3,7),fill=lo)
        if look.style=='uniform':
            for y in (10,15,20):d.rectangle((mid-3,y,mid-2,y+1),fill=a);d.rectangle((mid+2,y,mid+3,y+1),fill=a)
        if look.style=='apron':d.rectangle((2,h-10,w-3,h-1),fill=a);d.line((4,h-7,w-5,h-7),fill=shade(a,-25))
        if look.mark=='city_lanyard':
            # 0.4.669: the city's card on its lanyard, over the tie: the cord from either side of the collar, the card's white face, the
            # band of its printed heading and his photograph in its corner.
            cord='#2e4a7a';d.line((mid-4,1,mid-2,12),fill=cord);d.line((mid+3,1,mid+1,12),fill=cord)
            d.rectangle((mid-3,12,mid+2,17),fill='#eceae2');d.line((mid-3,12,mid+2,12),fill=cord)
            d.rectangle((mid-2,14,mid-1,16),fill='#b89a80');d.line((mid,14,mid+1,14),fill='#8a8a86');d.line((mid,16,mid+1,16),fill='#a8a8a2')
    elif look.style=='cleric':
        d.rectangle((mid-3,1,mid+2,2),fill='#262d2b');d.rectangle((mid-1,1,mid,2),fill='#e6debf')
        d.line((mid,4,mid,h-3),fill=lo)
        for y in (7,12,17):d.point((mid+1,y),fill='#93917a')
    elif look.style in ('shirt','flannel','field','crew','jacket','cardigan'):
        d.polygon([(mid-4,0),(mid-1,4),(mid-3,5)],fill=hi)
        d.polygon([(mid+3,0),(mid,4),(mid+2,5)],fill=hi)
        d.line((mid,4,mid,h-2),fill=lo)
        for y in (6,11,16,21):
            if y<h:d.point((mid+1,y),fill=a)
        if look.style in ('field','crew','shirt'):
            for x in (2,w-6):d.rectangle((x,7,x+3,12),outline=lo);d.line((x,7,x+3,7),fill=hi)
        if look.style=='crew':d.rectangle((2,5,5,9),fill=a);d.line((3,6,4,6),fill=lo)
        if look.style=='jacket':
            d.rectangle((mid-2,2,mid+1,h-1),fill=shade(look.pants,12));d.line((mid-3,2,mid-3,h-1),fill=a)
        if look.style=='cardigan':
            d.polygon([(mid-3,0),(mid,7),(mid+2,0)],fill=a)
    elif look.style=='smock':
        # 0.4.667: a school smock, the kind worn over the day's clothes: a rounded collar laid flat, buttons down the middle, a
        # patch pocket on the left breast, and the hem below the waist where the legs take it on (see the legs).
        d.polygon([(mid-5,0),(mid-1,0),(mid-1,3),(mid-3,4),(mid-5,2)],fill=shade(c,10));d.line((mid-5,2,mid-3,4,mid-1,3),fill=lo)
        d.polygon([(mid+4,0),(mid,0),(mid,3),(mid+2,4),(mid+4,2)],fill=shade(c,10));d.line((mid+4,2,mid+2,4,mid,3),fill=lo)
        d.line((mid,4,mid,h-1),fill=lo)
        for y in range(6,h,5):d.point((mid-1,y),fill=shade(c,-34))
        d.rectangle((2,7,5,11),outline=lo);d.line((2,7,5,7),fill=shade(c,-22))
        if look.mark.startswith('lastseen_'):
            for x,y in ((2,h-3),(3,h-2),(w-5,h-4),(w-4,h-3),(4,h-2)):d.point((x,y),fill='#8a7454')
    elif look.style in ('dress','club_dress','tank','tee','knit'):
        d.line((mid-4,0,mid-3,2,mid-1,3,mid+1,3,mid+3,1),fill=lo)
        if look.style in ('dress','club_dress'):d.line((1,h-6,w-2,h-6),fill=a);d.rectangle((mid-1,h-7,mid,h-5),fill=shade(a,20))
        if look.style=='tank':
            d.rectangle((0,0,1,5),fill=rgb(look.skin));d.rectangle((w-2,0,w-1,5),fill=rgb(look.skin))
    elif look.style=='hoodie':
        # The hood's opening at the neck, its two cords, the pouch across the front, and the ribbed hem.
        d.polygon([(mid-4,0),(mid+3,0),(mid,4),(mid-1,4)],fill=shade(c,-30))
        d.line((mid-4,0,mid-1,4),fill=lo);d.line((mid+3,0,mid,4),fill=lo)
        d.line((mid-2,4,mid-2,9),fill=a);d.line((mid+1,4,mid+1,8),fill=a);d.point((mid-2,10),fill=shade(a,-34));d.point((mid+1,9),fill=shade(a,-34))
        d.polygon([(3,h-10),(w-4,h-10),(w-3,h-4),(2,h-4)],outline=lo);d.line((4,h-10,w-5,h-10),fill=hi)
        d.line((0,h-2,w-1,h-2),fill=lo)
    elif look.style=='jersey':
        # A football jersey: a band round the collar, stripes over the shoulders, and its number, large.
        d.line((mid-4,0,mid-3,2,mid-1,3,mid+1,3,mid+3,1),fill=a)
        d.rectangle((0,0,2,1),fill=a);d.rectangle((w-3,0,w-1,1),fill=a)
        numerals(d,str(look.jersey),mid,7,a)
    elif look.style=='vest':
        d.rectangle((mid-3,1,mid+2,h-1),fill='#393c3c');d.line((mid-4,2,mid-4,h-1),fill=hi);d.line((mid+3,2,mid+3,h-1),fill=hi)
        for x in (1,w-5):d.rectangle((x,7,x+3,12),outline=lo)
    elif look.style=='swim':
        im=panel(size,look.skin,'skin');d=ImageDraw.Draw(im)
        # Straps, and a round neckline with one unbroken pale edge, the same on either side of the middle.
        d.rectangle((2,0,3,7),fill=c);d.rectangle((w-4,0,w-3,7),fill=c);d.rectangle((2,8,w-3,10),fill=c)
        d.point((4,6),fill=c);d.line((4,7,5,7),fill=c);d.point((w-5,6),fill=c);d.line((w-6,7,w-5,7),fill=c)
        for x,y in ((4,5),(5,6)):d.point((x,y),fill=a);d.point((w-1-x,y),fill=a)
        d.line((6,7,w-7,7),fill=a)
        if look.mark not in ONE_PIECE:d.line((1,7,2,7),fill=c);d.line((w-3,7,w-2,7),fill=c);two_pieces(d,size,c,a)
    if look.mark=='lake_tess':
        # 0.4.830, at the owner's request: her navel, a dark point with a softer one beside it (nothing dark under it: that reads as
        # hair), and her collarbones, faint, with the hollow between them.
        d.point((mid,15),fill=shade(look.skin,-62));d.point((mid-1,15),fill=shade(look.skin,-26))
        for x,y in ((4,1),(5,1),(6,2)):d.point((x,y),fill=shade(look.skin,-15));d.point((w-1-x,y),fill=shade(look.skin,-15))
    if look.mark.startswith('diner_'):
        # A work dress, small collar/name pin, bib and tied waist apron, in the shared cast's pixel language.
        d.polygon([(mid-4,1),(mid-1,4),(mid-3,5)],fill=a)
        d.polygon([(mid+3,1),(mid,4),(mid+2,5)],fill=shade(a,9))
        for y in (5,8,11):d.point((mid,y),fill=shade(a,-12))
        d.rectangle((w-6,5,w-3,6),fill='#d1bb8a');d.line((w-5,6,w-3,6),fill='#716046')
        d.rectangle((3,10,w-4,h-1),fill=a)
        d.line((3,10,3,h-1),fill=shade(a,-17));d.line((w-4,10,w-4,h-1),fill=shade(a,-10))
        d.line((0,h-7,w-1,h-7),fill=shade(a,9),width=2)
        d.rectangle((5,h-6,w-6,h-3),outline=shade(a,-22))
    # Cottage garments use deliberate pixel marks, with their original period details.
    if look.mark=='mourner_flower':
        d.line((w-5,5,w-5,9),fill='#69745e');d.point((w-6,8),fill='#899477')
        d.rectangle((w-6,4,w-4,5),fill='#e5dfcc');d.point((w-5,3),fill='#f2ebd8')
    if look.mark=='mourner_pocket':
        d.line((w-7,10,w-3,10),fill=lo);d.line((w-7,9,w-3,9),fill='#e6decc')
        d.point((w-6,8),fill='#f0e9d9');d.point((w-4,8),fill='#f0e9d9')
    if look.mark=='mourner_watch':
        d.polygon([(mid-2,8),(mid+1,8),(mid+2,h-3),(mid-3,h-3)],fill='#49303a')
        d.line((mid+1,14,mid+4,16,mid+6,14),fill='#b09a65');d.point((mid+5,15),fill='#d4bf86')
    if look.mark=='cottage_walter':
        d.rectangle((mid-3,7,mid+2,h-2),fill='#796047')
        for y in range(9,h-2,5):d.point((mid,y),fill='#3c332b')
        d.line((mid+1,h-10,mid+3,h-8,mid+5,h-9),fill='#b69b60')
    if look.mark=='cottage_apron':
        d.rectangle((mid-4,4,mid+3,h-1),fill=a)
        d.line((mid-4,3,mid+3,3),fill='#ede2ca')
        d.line((mid-3,8,mid+2,8),fill=shade(a,-17))
        d.point((mid,2),fill='#a98c58')
    if look.mark=='longer_rowan':
        # 0.4.622 (A Little Longer): a repairer's canvas bib apron over the work shirt, its straps up over the shoulders; a pocket
        # across the chest with a pencil and a small screwdriver standing in it; the strings round the waist; a scorch from the iron.
        ap=a;x0,x1=max(1,w//5),w-1-max(1,w//5);top=max(4,h//4)
        # the bib, and the body of it below the strings, nearly the shirt's width
        d.rectangle((x0,top,x1,h-1),fill=ap)
        d.line((x0,top,x1,top),fill=shade(ap,14));d.line((x0,top,x0,h-1),fill=shade(ap,-10));d.line((x1,top,x1,h-1),fill=shade(ap,-10))
        # the straps up over the shoulders from the bib's top corners
        d.line((x0,top,x0-1,0),fill=shade(ap,-12),width=2);d.line((x1,top,x1+1,0),fill=shade(ap,-12),width=2)
        # the chest pocket, a pencil and a screwdriver standing in it
        px0,px1,py=x0+2,x1-2,top+3
        d.rectangle((px0,py,px1,py+4),fill=shade(ap,-6),outline=shade(ap,-26))
        d.line((px0+2,py-3,px0+2,py),fill='#c9a24a');d.point((px0+2,py-4),fill='#3a3430')
        d.line((px1-2,py-2,px1-2,py),fill='#8a3e32');d.point((px1-2,py-3),fill='#9aa0a4')
        # the strings round the waist, and a scorch from the iron low on one side
        d.line((0,h-9,x0,h-9),fill=shade(ap,-12));d.line((x1,h-9,w-1,h-9),fill=shade(ap,-12))
        d.line((x0+1,h-9,x1-1,h-9),fill=shade(ap,-18))
        d.point((x1-3,h-5),fill=shade(ap,-40));d.point((x1-2,h-5),fill=shade(ap,-24));d.point((x1-3,h-4),fill=shade(ap,-24))
    if look.mark=='cottage_braces':
        for x in range(2,w-1,4):d.line((x,1,x,h-3),fill=shade(c,-17))
        for x in (2,w-4):d.rectangle((x,0,x+1,h-3),fill='#58402f')
        d.polygon([(mid-4,0),(mid+3,0),(mid+1,3),(mid,6),(mid-2,4)],fill=a)
        d.rectangle((0,h-2,w-1,h-1),fill=rgb(look.pants))
    if look.mark=='cottage_uniform':
        d.rectangle((1,5,w-2,h-1),fill=c);d.line((mid,5,mid,h-2),fill=lo)
        for y in range(6,h-3,5):
            for x in (mid-3,mid+2):d.rectangle((x,y,x,y+1),fill=a)
        for x,color in ((2,'#843e3c'),(3,'#d1c49b'),(4,'#51667a')):d.line((x,3,x,4),fill=color)
    # Movie Night garments: the father's loud shirt, the boy's stripes, the letterman's letter, the ticket seller's badge.
    if look.mark=='movie_hawaiian':
        for i,(x,y) in enumerate(((2,5),(w-5,4),(4,11),(w-6,12),(2,18),(w-4,19),(mid+3,16),(mid-5,21))):
            if y<h-1:
                d.point((x,y),fill=a);d.point((x+1,y),fill='#f6efe0');d.point((x,y+1),fill='#f6efe0');d.point((x+1,y+1),fill=shade(a,-30))
    if look.mark=='movie_stripes':
        for y in range(3,h-1,4):d.line((0,y,w-1,y),fill=a);d.line((0,y+1,w-1,y+1),fill=shade(a,-14))
    if look.mark=='movie_letter':
        d.rectangle((2,5,6,12),fill=a);d.rectangle((3,6,5,11),fill=c);d.rectangle((3,6,4,8),fill=a);d.point((5,9),fill=a)
    if look.mark=='movie_badge':
        d.rectangle((w-7,6,w-3,8),fill='#efe8d4');d.line((w-6,7,w-4,7),fill='#7a3036')
    if look.mark=='pizza_visor':
        # 0.4.224: the pizza counter's uniform: a name tag nobody reads, a slice embroidered on the other side, an apron's bib below.
        d.rectangle((2,6,6,8),fill='#efe8d4');d.line((3,7,5,7),fill='#3a3a40')
        d.polygon([(w-6,5),(w-3,5),(w-4,8)],fill='#f0b040');d.point((w-5,6),fill='#b02818')
        d.rectangle((mid-4,12,mid+3,h-2),fill='#e8e2d4');d.line((mid-4,12,mid+3,12),fill='#c8c0b0')
        d.point((mid-1,15),fill='#d8b070');d.point((mid+1,18),fill='#c8a060')
    if look.mark=='whistle':
        # 0.4.227: the attendant's lanyard down from the collar, and the whistle on it.
        for k in range(0,6):d.point((mid-4+k//2,4+k),fill='#2a3a6a');d.point((mid+3-k//2,4+k),fill='#2a3a6a')
        d.rectangle((mid-1,10,mid+1,11),fill='#c8c8cc');d.point((mid+2,10),fill='#9a9aa0')
    if look.mark in ('pell_june','pell_june_hand'):
        # 0.4.524: her reading glasses hanging on their chain on her front: the chain from either side of her collar down to the two
        # rims and the bridge between them.
        chain='#b39a5a';rim='#3e3a34'
        d.line((mid-4,0,mid-4,3,mid-3,7),fill=chain);d.line((mid+3,0,mid+3,3,mid+2,7),fill=chain)
        for x in (mid-5,mid+1):d.rectangle((x,8,x+3,10),outline=rim);d.line((x+1,9,x+2,9),fill='#c3d0d2')
        d.line((mid-1,8,mid,8),fill=rim)
    if look.mark in ('pell_june_robe','pell_june_swim'):
        # 0.4.533: one piece from the bodice down, nothing at the waist; cut high at the hip; pale in patches down the front where
        # years of sun have had it, and a seam at the bodice's edge gone thin.
        d.rectangle((0,9,w-1,h-1),fill=c)
        d.rectangle((0,h-2,1,h-1),fill=rgb(look.skin));d.rectangle((w-2,h-2,w-1,h-1),fill=rgb(look.skin))
        d.point((2,h-2),fill=a);d.point((w-3,h-2),fill=a)
        for x,y in ((4,12),(5,12),(5,13),(9,15),(10,15),(10,16),(6,19),(7,19),(11,20)):d.point((min(w-1,x),y),fill=hi)
        d.line((3,10,mid-2,10),fill=shade(c,-14));d.line((mid+1,10,w-4,10),fill=shade(c,-14))
    if look.mark=='pell_tilly':
        # The backpack's two straps over her shoulders.
        strap='#4a6680'
        for x in (2,w-4):d.rectangle((x,0,x+1,10),fill=strap);d.line((x,10,x+1,10),fill=shade(strap,-20))
    if look.mark=='pell_callum':
        # A jumper that was somebody else's first: its neck stretched wide; and wet through at the shoulders, where his hair drips.
        d.rectangle((mid-3,0,mid+2,2),fill=rgb(look.skin));d.line((mid-4,2,mid-3,3,mid+2,3,mid+3,2),fill=lo)
        for x0 in (0,w-4):d.rectangle((x0,0,x0+3,3),fill=shade(c,-20))
        d.point((2,4),fill=shade(c,-20));d.point((w-3,5),fill=shade(c,-20))
    if look.mark=='pell_gail':
        # Her lanyard, down from her collar to the card on it: a photograph, and a strip under it.
        cord='#3c5f8a'
        for k in range(0,8):d.point((mid-4+k//3,2+k),fill=cord);d.point((mid+3-k//3,2+k),fill=cord)
        d.rectangle((mid-2,10,mid+1,14),fill='#f2f0ea',outline='#9c9a92');d.rectangle((mid-1,11,mid,12),fill='#6a5a4c');d.line((mid-1,13,mid,13),fill=cord)
    if look.style=='ragged':
        d.line((mid,3,mid,h-3),fill=lo);d.rectangle((3,h-7,5,h-4),fill=shade(c,16))
        for y in (6,12,18):d.point((mid+1,y),fill=a)
    if look.print=='skull_fire':
        # A skull, bone on the shirt, and in each socket a flame: orange with a yellow heart, its tip up over the brow.
        rows=('...SSSSS...','..SSSSSSS..','.SoSSSSSoS.','.SooSSSooS.','.SooSSSooS.','.SyySSSyyS.','.SSSSnSSSS.','..SSSnSSS..','..SSSSSSS..','...StStS...','...SSSSS...')
        ink={'S':'#f0ead8','o':'#f0741c','y':'#ffd84a','n':'#141416','t':'#141416'}
        for dy,row in enumerate(rows):
            for dx,ch in enumerate(row):
                if ch!='.':d.point((mid-6+dx,5+dy),fill=ink[ch])
        for dx in (3,4,5,6,7):d.point((mid-6+dx,15),fill='#c2bca8')
    if look.print=='jack':
        # 0.4.485: a jack-o'-lantern's face on the front of an orange shirt.
        rows=('..n.....n..','.nnn...nnn.','...........','.....n.....','....nnn....','...........','n.........n','nnn.n.n.nnn','.nnnnnnnnn.')
        for dy,row in enumerate(rows):
            for dx,ch in enumerate(row):
                if ch!='.':d.point((mid-6+dx,6+dy),fill='#1c1a18')
    if look.print=='bones':
        # A rib cage printed on black: the breastbone down the middle, four ribs a side turning down at their ends, and the hips.
        bone='#e9e7dd'
        d.rectangle((mid-1,4,mid,15),fill=bone)
        for y in (5,8,11,14):
            d.line((mid-5,y,mid+4,y),fill=bone);d.point((mid-6,y+1),fill=bone);d.point((mid+5,y+1),fill=bone)
        d.line((mid-4,18,mid+3,18),fill=bone);d.point((mid-5,19),fill=bone);d.point((mid+4,19),fill=bone);d.rectangle((mid-1,17,mid,19),fill=bone)
    if look.print=='dials':
        # A robot's works on a panel: three lamps, a dial, a slot.
        d.rectangle((mid-5,5,mid+4,14),fill='#2e3238',outline='#c8ccd0')
        for x,ink in ((mid-3,'#d23a30'),(mid-1,'#e8c23a'),(mid+1,'#4aa84a')):d.point((x,7),fill=ink)
        d.rectangle((mid-3,9,mid-1,11),outline='#c8ccd0');d.point((mid-2,10),fill='#d23a30')
        d.line((mid+1,10,mid+3,10),fill='#0e0f12');d.line((mid+1,12,mid+3,12),fill='#c8ccd0')
    costume_marks(d,look,w,h)
    if look.number:
        # The entry number, pinned on: a white card with red digits.
        x0,y0=mid-5,5;d.rectangle((x0,y0,x0+9,y0+7),fill='#efece2',outline='#9a968a')
        digits=str(look.number);x=x0+5-(len(digits)*4-1)//2
        for ch in digits:
            for row,bits in enumerate(DIGITS[ch]):
                for col,bit in enumerate(bits):
                    if bit=='1':d.point((x+col,y0+2+row),fill='#a8322c')
            x+=4
    return borrasca_cloth(im,look,side) if look.mark.startswith('borrasca_') else im


def numerals(d,digits,mid,y0,color):
    """A number in the entry cards' figures at twice their size, centred on a panel."""
    x=mid-(len(digits)*8-2)//2
    for ch in digits:
        for row,bits in enumerate(DIGITS[ch]):
            for col,bit in enumerate(bits):
                if bit=='1':d.rectangle((x+col*2,y0+row*2,x+col*2+1,y0+row*2+1),fill=color)
        x+=8


def costume_marks(d,look,w,h):
    c=set(look.costume.split())
    if 'patches' in c:
        for x,y,ink in ((2,8,'#c8a23a'),(10,15,'#8a3a2e')):
            d.rectangle((x,y,x+3,y+3),fill=ink)
            for sx,sy in ((x,y),(x+3,y),(x,y+3),(x+3,y+3)):d.point((sx,sy),fill='#2a2018')
        for x in (5,7,9,10):d.point((x,1),fill='#d8b84a')
    if 'bags' in c:
        for x in range(-h,w,6):d.line((x,0,x+h,h),fill='#4d5058')
        for x,y in ((3,5),(11,9),(6,16),(12,19)):d.point((x,y),fill='#6a6e78')
    if 'sheet' in c:
        for x,length in ((2,h-6),(6,h-10),(10,h-4),(13,h-12)):
            if x<w:d.line((x,1,x,length),fill='#4f6b2c');d.point((x+1 if x+1<w else x,length//2),fill='#6a8a3a')
    if 'weed' in c:
        for x,length in ((1,10),(4,16),(8,8),(11,14),(14,11)):
            if x<w:d.line((x,0,x,min(h-1,length)),fill='#3e5a26');d.line((x,length//2,min(w-1,x+1),length//2+2),fill='#56743a')
    if 'gown' in c:
        for x,y in ((3,9),(10,14),(6,19),(12,5)):d.ellipse((x-2,y-2,x+2,y+2),fill='#9fa8aa')
        for x in (5,11):d.line((x,h-6,x,h-1),fill='#8e9799')
    if 'flowers' in c:
        for x,y in ((2,4),(9,7),(5,12),(12,15),(3,19),(10,21)):
            if x<w and y<h:d.point((x,y),fill='#efe0a8');d.point((min(w-1,x+1),y),fill='#e8a8b8')


def lastseen_coat(im):
    """0.4.669, Last Seen: the coat Tomás's grandmother puts round his shoulders, over his own sheet. A child's duffel coat in a dark
    wool: down the torso's sides and back to the hem, open at the front so his jersey shows between its two edges with their toggles,
    the hood fallen back between the shoulders with its lining at the rim, and over the tops of his arms to the elbow."""
    wool='#33405a'
    def paste(box,draw):
        x0,y0,x1,y1=[round(v*S) for v in box];w,h=x1-x0,y1-y0
        art=im.crop((x0,y0,x1,y1));d=ImageDraw.Draw(art);draw(d,w,h,art);im.paste(art,(x0,y0))
    torso=net(16,16,8,12,4)
    def side(d,w,h,art):
        art.paste(panel((w,h),wool,'cloth','right'),(0,0));d.line((0,h-2,w-1,h-2),fill=shade(wool,-24))
    def back(d,w,h,art):
        art.paste(panel((w,h),wool,'cloth','back'),(0,0))
        # the hood, fallen back: its rim of lining, its shape down the shoulder blades, the seam up its middle
        d.polygon([(2,0),(w-3,0),(w-4,8),(w//2,10),(w//2-1,10),(3,8)],fill=shade(wool,-12));d.line((2,0,w-3,0),fill='#7a3a34')
        d.line((w//2,1,w//2,9),fill=shade(wool,-26));d.line((0,h-2,w-1,h-2),fill=shade(wool,-24))
    def front(d,w,h,art):
        for x0 in (0,w-3):
            d.rectangle((x0,0,x0+2,h-1),fill=rgb(wool));d.line((x0,h-2,x0+2,h-2),fill=shade(wool,-24))
        d.line((2,0,2,h-1),fill=shade(wool,-28));d.line((w-3,0,w-3,h-1),fill=shade(wool,-28))
        for y in (5,10,15):
            d.point((1,y),fill='#d8c8a0');d.point((w-2,y),fill='#d8c8a0');d.point((2,y),fill='#5a4a36');d.point((w-3,y),fill='#5a4a36')
    def top(d,w,h,art):
        art.paste(panel((w,h),wool,'cloth','top'),(0,0));d.line((0,h-1,w-1,h-1),fill=shade(wool,-12))
    for name,fn in (('right',side),('left',side),('back',back),('front',front),('top',top)):paste(torso[name],fn)
    for arm in (net(40,16,4,12,4),net(32,48,4,12,4)):
        def sleeve(d,w,h,art):
            d.rectangle((0,0,w-1,13),fill=rgb(wool));d.line((0,0,0,13),fill=shade(wool,-10));d.line((w-1,0,w-1,13),fill=shade(wool,-10))
            d.line((0,13,w-1,13),fill=shade(wool,-26));d.line((0,1,w-1,1),fill=shade(wool,10))
        for name in ('right','front','left','back'):paste(arm[name],sleeve)
        paste(arm['top'],top)


def paint(look):
    im=Image.new('RGBA',(look.logical*S,64*S))
    def put(box,art):
        x0,y0,x1,y1=[round(x*S) for x in box]
        if x1>x0 and y1>y0:im.paste(art.resize((x1-x0,y1-y0),Image.Resampling.NEAREST),(x0,y0))
    def fill_net(islands,color,kind='cloth'):
        for side,box in islands.items():put(box,panel((round((box[2]-box[0])*S),round((box[3]-box[1])*S)),color,kind,side))
    # Face features belong only on the front; ears belong only on side faces.
    head=net(0,0,8,8,8);fill_net(head,look.hair,'hair')
    put(head['front'],museum_face(face(look),look));put(head['bottom'],panel((16,16),look.hair if look.beard=='full' else look.skin,'hair' if look.beard=='full' else 'skin'))
    if look.cut=='receding':
        art=panel((16,16),look.skin,'skin');d=ImageDraw.Draw(art)
        d.rectangle((0,0,1,15),fill=rgb(look.hair));d.rectangle((14,0,15,15),fill=rgb(look.hair));d.rectangle((0,13,15,15),fill=rgb(look.hair));put(head['top'],art)
    for side in ('left','right'):
        art=cut_side(look,side)
        if art is not None:
            d=ImageDraw.Draw(art)
            if look.cut not in ('bob','fringe'):
                if look.glasses:d.line((0 if side=='left' else 10,7,5 if side=='left' else 15,7),fill='#666250')
                beard_side(d,look,side)
            earth_side(art,look,side);put(head[side],art);continue
        art=panel((16,16),look.hair,'hair',side);d=ImageDraw.Draw(art)
        if look.cut not in ('long','braids'):
            front=0 if side=='left' else 10
            d.rectangle((front,5,front+5,15),fill=rgb(look.skin))
            d.rectangle((front+3,7,front+5,11),fill=shade(look.skin,-16));d.line((front+4,8,front+4,10),fill=shade(look.skin,-34))
            if look.glasses:d.line((front,7,front+5,7),fill='#666250')
            beard_side(d,look,side)
        earth_side(art,look,side);put(head[side],art)
    if look.cut=='ponytail':
        art=panel((16,16),look.hair,'hair','back');d=ImageDraw.Draw(art)
        d.polygon([(0,10),(3,12),(6,13),(9,13),(12,12),(15,10),(15,15),(0,15)],fill=rgb(look.skin))
        d.line((1,5,5,9,7,10),fill=shade(look.hair,12));d.line((14,5,11,9,9,10),fill=shade(look.hair,-11))
        put(head['back'],art)
    if look.cut=='coils':
        # 0.4.679: the pass's people wear their coils in tight_coils (coil_panel's grid read as dots).
        coils=tight_coils if look.varied else coil_panel
        for side in ('top','back','left','right'):
            art=coils((16,16),look.hair);d=ImageDraw.Draw(art)
            if side in ('left','right'):
                front=0 if side=='left' else 10
                d.rectangle((front,7,front+5,15),fill=rgb(look.skin))
                d.rectangle((front+3,9,front+5,12),fill=shade(look.skin,-16));d.line((front+4,10,front+4,11),fill=shade(look.skin,-34))
            put(head[side],art)
        for side,box in net(32,0,8,8,8).items():
            if side=='bottom':continue
            art=coils((16,16),look.hair)
            if side!='top':
                # Fuller at the crown and back, thinning to an uneven edge; the face and ears stay clear.
                d=ImageDraw.Draw(art);depth={'front':3,'back':12,'left':6,'right':6}[side]
                for x in range(16):
                    edge=depth+(x*5)%3-1 if side!='front' else (depth if 2<=x<=13 else depth+1)
                    d.line((x,max(0,edge),x,15),fill=(0,0,0,0))
            put(box,art)
    for side,art in (('back',cut_back(look)),('top',cut_top(look))):
        if art is not None:put(head[side],art)
    for side,box in net(32,0,8,8,8).items():
        art=cut_hat(look,side)
        if art is not None:put(box,art)
    if 'pillow' in look.costume.split():
        for side,box in head.items():
            art=panel((16,16),'#ecebe4','cloth',side);d=ImageDraw.Draw(art)
            if side=='front':
                for x in (3,10):d.rectangle((x,6,x+2,8),fill='#1c1c1e')
                d.line((5,12,10,12),fill='#7a7a80');d.line((0,15,15,15),fill='#d0cfc8')
            put(box,art)
    if 'ghost' in look.costume.split():
        # 0.4.485: a bedsheet over the whole head: two eyeholes cut tall, and a round mouth drawn on.
        for side,box in head.items():
            art=panel((16,16),look.cloth,'cloth',side);d=ImageDraw.Draw(art)
            if side=='front':
                for x in (3,10):
                    d.rectangle((x,5,x+2,9),fill='#1c1c1e')
                    for cx,cy in ((x,5),(x+2,5),(x,9),(x+2,9)):d.point((cx,cy),fill=rgb(look.cloth))
                d.rectangle((6,11,9,13),fill='#2c2c30')
                for cx,cy in ((6,11),(9,11),(6,13),(9,13)):d.point((cx,cy),fill=rgb(look.cloth))
            put(box,art)
    if 'wraps' in look.costume.split():
        # Bandaged to the crown: strips round the head, a gap left for the eyes.
        for side,box in head.items():
            art=panel((16,16),look.cloth,'cloth',side);d=ImageDraw.Draw(art)
            for y in (1,4,10,13):d.line((0,y,15,y+1),fill=shade(look.cloth,-26))
            if side=='front':
                d.rectangle((2,7,13,8),fill='#2a2622')
                for x in (4,10):d.rectangle((x,7,x+1,8),fill='#e8e2ce');d.point((x+1,8),fill=rgb(look.eyes))
                d.line((6,12,9,12),fill=shade(look.cloth,-40))
            put(box,art)
    if 'hood' in look.costume.split():
        for side in ('top','back','left','right'):put(head[side],panel((16,16),look.cloth,'cloth',side))
    if look.mark=='cottage_bowler':
        # The ordinary native hat layer supplies the crown, leaving the actual face clear.
        for side,box in net(32,0,8,8,8).items():
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            if side=='top':art=panel((16,16),'#242326','cloth')
            elif side!='bottom':
                d.rectangle((0,0,15,5),fill='#242326');d.line((0,4,15,4),fill='#111519')
                d.line((1,1,14,1),fill='#38383a')
            put(box,art)
    if look.mark=='pizza_visor':
        # 0.4.224: a paper visor: a band round the head on the hat layer and a brim over the eyes, the hair left showing above.
        for side,box in net(32,0,8,8,8).items():
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            if side=='front':
                d.rectangle((0,2,15,4),fill='#c8302a');d.line((0,5,15,5),fill='#8a1e1a');d.rectangle((5,2,10,3),fill='#f0e2c0')
            elif side in ('left','right','back'):
                d.rectangle((0,2,15,3),fill='#c8302a');d.line((0,4,15,4),fill='#a02420')
            put(box,art)
    if look.mark=='swim_cap':
        # 0.4.227: a tight swim cap over the hair on the hat layer, and dark goggles across the eyes: nothing of the face shows above the nose.
        for side,box in net(32,0,8,8,8).items():
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            if side=='bottom':put(box,art);continue
            d.rectangle((0,0,15,7 if side=='front' else 11),fill='#d8dad6');d.line((0,7 if side=='front' else 11,15,7 if side=='front' else 11),fill='#b8bab6')
            if side=='front':
                d.rectangle((2,8,6,10),fill='#16181c');d.rectangle((9,8,13,10),fill='#16181c');d.line((7,9,8,9),fill='#2a2c30')
                d.point((3,8),fill='#4a5058');d.point((10,8),fill='#4a5058')
            if side in ('left','right'):d.line((0,9,15,9),fill='#202226')
            if side=='back':d.line((0,9,15,9),fill='#202226')
            put(box,art)
    if look.mark in ('pell_june_robe','pell_june_swim'):
        # 0.4.533: June's old rubber swimming cap on the hat layer, pulled down over her hair and ears to above her brows; its raised
        # petals, and its edge rolled. No goggles: her face shows.
        cap='#e2ded4'
        for side,box in net(32,0,8,8,8).items():
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            if side=='bottom':put(box,art);continue
            low={'front':4,'back':13,'left':11,'right':11,'top':15}[side]
            d.rectangle((0,0,15,low),fill=cap)
            if side!='top':d.line((0,low,15,low),fill=shade(cap,-24));d.line((0,low-1,15,low-1),fill=shade(cap,8))
            for x,y in ((3,1),(10,2),(6,3),(12,0),(1,6),(8,7),(13,9),(4,10),(9,12)):
                if y<low-1:d.point((x,y),fill=shade(cap,-10));d.point((x+1,y),fill=shade(cap,9))
            put(box,art)
    if look.mark=='headset':
        # 0.4.252: a switchboard operator's headset on the hat layer: a black band over the crown, an earpiece over each ear, and the
        # mouthpiece's arm from the right earpiece forward to the corner of the mouth.
        for side,box in net(32,0,8,8,8).items():
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            if side=='top':d.rectangle((0,6,15,8),fill='#1e1e22');d.line((0,7,15,7),fill='#34343a')
            elif side in ('left','right'):
                d.rectangle((6,0,9,6),fill='#1e1e22');d.rectangle((4,7,11,12),fill='#26262a');d.rectangle((5,8,10,11),fill='#3a3a40')
                if side=='right':d.line((11,11,15,13),fill='#26262a');d.line((11,12,15,14),fill='#26262a')
            elif side=='front':d.rectangle((0,12,2,14),fill='#26262a');d.point((1,13),fill='#55555c')
            put(box,art)
    if look.mark=='bike_cap':
        # 0.4.476, Gus: a ball cap on the hat layer. Its crown is the accent's; the front panel is pale, with a letter on it; the
        # brim is a dark band along the front edge; the back has the gap over its strap. (The top face's lower edge is the front.)
        crown=look.accent;pale='#efe6d2'
        for side,box in net(32,0,8,8,8).items():
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            if side=='top':
                art=panel((16,16),crown,'cloth');d=ImageDraw.Draw(art)
                d.rectangle((2,10,13,15),fill=rgb(pale));d.line((7,1,7,9),fill=shade(crown,-16));d.line((1,9,14,9),fill=shade(crown,-12))
                d.rectangle((7,6,8,7),fill=shade(crown,26))
            elif side=='front':
                d.rectangle((0,0,15,4),fill=rgb(crown));d.rectangle((2,0,13,4),fill=rgb(pale));d.line((2,0,13,0),fill=shade(pale,8))
                d.line((6,1,9,1),fill=rgb(crown));d.line((6,1,6,3),fill=rgb(crown));d.line((6,3,9,3),fill=rgb(crown))
                d.rectangle((0,5,15,6),fill=shade(crown,-36));d.line((0,5,15,5),fill=shade(crown,-20))
            elif side=='back':
                d.rectangle((0,0,15,5),fill=rgb(crown));d.line((0,5,15,5),fill=shade(crown,-27));d.line((1,1,14,1),fill=shade(crown,12))
                d.rectangle((6,3,9,5),fill=(0,0,0,0));d.line((6,2,9,2),fill=shade(crown,-27))
            elif side!='bottom':
                d.rectangle((0,0,15,5),fill=rgb(crown));d.line((0,5,15,5),fill=shade(crown,-27));d.line((1,1,14,1),fill=shade(crown,12))
            put(box,art)
    if look.mark=='pell_tilly':
        # 0.4.524: Tilly's sunhat on the hat layer: a soft crown, a band round it, and the brim turned down all round, clear of her brows.
        hat='#ece0bf';band='#b8604f'
        for side,box in net(32,0,8,8,8).items():
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            if side=='top':
                art=panel((16,16),hat,'cloth');d=ImageDraw.Draw(art);d.line((2,7,13,8),fill=shade(hat,-12));d.point((7,7),fill=shade(hat,-24))
            elif side!='bottom':
                d.rectangle((0,0,15,2),fill=rgb(hat));d.line((1,1,14,1),fill=shade(hat,8));d.line((0,3,15,3),fill=rgb(band))
                d.rectangle((0,4,15,5),fill=shade(hat,6));d.line((0,5,15,5),fill=shade(hat,-26))
            put(box,art)
    if look.mark=='pell_callum':
        # 0.4.524: his hair, wet: a shine across the crown and down the back, where it lies flat and drips.
        for side in ('top','back'):
            art=panel((16,16),look.hair,'hair',side);d=ImageDraw.Draw(art)
            for x,y in ((3,2),(4,3),(9,5),(10,6),(6,10),(12,11),(2,13)):d.point((x,y),fill=shade(look.hair,40))
            if side=='back':
                for x in (3,8,12):d.line((x,12,x,15),fill=shade(look.hair,24))
            put(head[side],art)
    if look.mark=='pell_nessa':
        # 0.4.540: frost in her hair, on the crown and down the back where it has lain against the freezer's floor.
        for side in ('top','back'):
            art=panel((16,16),look.hair,'hair',side);d=ImageDraw.Draw(art)
            for x,y in ((2,3),(5,1),(7,4),(10,2),(12,6),(4,8),(9,9),(13,11),(3,12),(8,13),(11,14),(6,15)):d.point((x,y),fill='#d6e2e8')
            for x,y in ((5,2),(10,3),(9,10)):d.point((x,y),fill='#f2f8fa')
            put(head[side],art)
    if look.mark=='king_nightcap':
        # 0.4.641: a soft wool night-cap on the hat layer, pulled down to the brows and over the ears; a turned-up band round its edge,
        # its folds lying back from the crown toward the nape, where the tall part leaves it.
        cap='#a8302b';band='#c23d36'
        for side,box in net(32,0,8,8,8).items():
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            if side=='bottom':put(box,art);continue
            if side=='top':
                art=panel((16,16),cap,'cloth');d=ImageDraw.Draw(art)
                for x in (3,7,11):d.line((x,2,x+1,15),fill=shade(cap,-18))
                d.rectangle((5,11,10,15),fill=shade(cap,-28))
            else:
                low={'front':5,'back':12,'left':9,'right':9}[side]
                d.rectangle((0,0,15,low),fill=rgb(cap))
                for x in (2,6,10,14):d.line((x,0,x-1,low-3),fill=shade(cap,-16))
                d.rectangle((0,low-2,15,low),fill=rgb(band));d.line((0,low-2,15,low-2),fill=shade(band,16));d.line((0,low,15,low),fill=shade(band,-30))
            put(box,art)
    if look.mark=='king_queen':
        # 0.4.644: the Queen's crown on the hat layer: a gilt band round the head at the brow, five points standing up from it, a stone
        # in the front point; the top open over her hair.
        gold='#d8b04a';stone='#7e1e1a'
        for side,box in net(32,0,8,8,8).items():
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            if side not in ('top','bottom'):
                # Points standing up from the band: a spike every few pixels, two pixels wide at the band and one at the tip.
                for x in (1,6,11):
                    d.rectangle((x,1,x+2,2),fill=rgb(gold));d.point((x+1,0),fill=shade(gold,26))
                d.rectangle((0,3,15,5),fill=rgb(gold));d.line((0,3,15,3),fill=shade(gold,24));d.line((0,5,15,5),fill=shade(gold,-38))
                if side=='front':d.rectangle((7,3,8,4),fill=rgb(stone));d.point((7,3),fill=shade(stone,44))
            put(box,art)
    if look.mark=='king_caterpillar':
        # 0.4.645: the coat ringed round in segments: a darker band every three pixels down the body and both arms, and a row of
        # small round buttons down the front, one to each segment.
        for part in (net(16,16,8,12,4),net(40,16,4,12,4),net(32,48,4,12,4)):
            for side,box in part.items():
                if side in ('top','bottom'):continue
                w,h=round((box[2]-box[0])*S),round((box[3]-box[1])*S);art=Image.new('RGBA',(w,h));d=ImageDraw.Draw(art)
                for y in range(5,h-1,6):d.line((0,y,w-1,y),fill=shade(look.cloth,-30));d.line((0,y+1,w-1,y+1),fill=shade(look.cloth,10))
                if part[side]==net(16,16,8,12,4)['front']:
                    for y in range(2,h-2,6):d.rectangle((w//2-1,y,w//2,y+1),fill=rgb(look.accent))
                im.paste(art,(round(box[0]*S),round(box[1]*S)),art)
    if look.mark in ('hearts_king','hearts_queen','hearts_herald'):
        # 0.4.646: the court are cards. Down the body front a card: a pale panel with a dark edge and the suit's pips, one large heart
        # in the middle and a small one in two corners (the King and Queen); the herald wears a pale tabard with a row of hearts.
        red='#b8323a';card='#efe8d8'
        def heart(d,x,y,big):
            pts=[(1,0),(3,0),(0,1),(1,1),(2,1),(3,1),(4,1),(1,2),(2,2),(3,2),(2,3)] if not big else [(1,0),(2,0),(4,0),(5,0),(0,1),(1,1),(2,1),(3,1),(4,1),(5,1),(6,1),(0,2),(1,2),(2,2),(3,2),(4,2),(5,2),(6,2),(1,3),(2,3),(3,3),(4,3),(5,3),(2,4),(3,4),(4,4),(3,5)]
            for px,py in pts:d.point((x+px,y+py),fill=rgb(red))
        for side in ('front','back'):
            box=net(16,16,8,12,4)[side];w,h=round((box[2]-box[0])*S),round((box[3]-box[1])*S)
            art=Image.new('RGBA',(w,h));d=ImageDraw.Draw(art)
            if look.mark=='hearts_herald':
                d.rectangle((2,0,w-3,h-1),fill=rgb(card));d.line((2,0,2,h-1),fill=shade(card,-40));d.line((w-3,0,w-3,h-1),fill=shade(card,-40))
                for y in range(3,h-4,7):heart(d,w//2-2,y,False)
            else:
                d.rectangle((1,2,w-2,h-2),fill=rgb(card));d.rectangle((1,2,w-2,h-2),outline=shade(card,-60))
                heart(d,w//2-3,h//2-3,True)
                if side=='front':heart(d,2,4,False);heart(d,w-7,h-8,False)
            im.paste(art,(round(box[0]*S),round(box[1]*S)),art)
        if look.mark!='hearts_herald':
            # A crown on the hat layer: four points with a heart's red in the front one, the band gilt.
            gold='#d8b04a'
            for side,box in net(32,0,8,8,8).items():
                art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
                if side not in ('top','bottom'):
                    for x in (0,5,10,14):d.rectangle((x,0,x+1,2),fill=rgb(gold))
                    d.rectangle((0,3,15,5),fill=rgb(gold));d.line((0,3,15,3),fill=shade(gold,24));d.line((0,5,15,5),fill=shade(gold,-38))
                    if side=='front':d.rectangle((7,3,8,4),fill=rgb(red))
                put(box,art)
    if look.mark=='king_cat':
        # 0.4.646: the Cat is a head. Striped fur all round it; on the front two eyes, round and pale with slit pupils, and a grin of
        # teeth from one side of the head nearly to the other. Its ears (the cast model's ears, at 122,60) are fur with a pink inside.
        fur=look.skin;stripe=shade(fur,-46);light=shade(fur,30)
        for side,box in net(0,0,8,8,8).items():
            art=Image.new('RGBA',(16,16),rgb(fur)+(255,));d=ImageDraw.Draw(art)
            if side in ('top','left','right','back'):
                for k in range(0,16,4):d.line((k,0,k+2,15),fill=stripe) if side=='top' else d.line((0,k+1,15,k+2),fill=stripe)
            if side=='front':
                for y in (0,1):d.line((5,y,10,y),fill=stripe)
                d.line((0,4,2,5),fill=stripe);d.line((13,5,15,4),fill=stripe)
                for x in (3,10):
                    d.rectangle((x,5,x+2,7),fill=rgb(look.eyes));d.line((x+1,5,x+1,7),fill='#1c1814');d.point((x,5),fill=shade(look.eyes,40))
                d.rectangle((7,8,8,9),fill='#c86a6a')
                d.line((1,10,14,10),fill='#2a1a16');d.line((1,10,1,12),fill='#2a1a16');d.line((14,10,14,12),fill='#2a1a16')
                d.rectangle((2,11,13,12),fill='#f4efe2')
                for x in range(3,14,2):d.point((x,12),fill='#c8c0b0')
                d.line((2,13,13,13),fill='#2a1a16')
                d.line((6,14,9,14),fill=light)
            put(box,art)
        for side,box in net(32,0,8,8,8).items():put(box,Image.new('RGBA',(16,16)))
        ears=Image.new('RGBA',(round(6*S),round(3*S)),rgb(fur)+(255,));d=ImageDraw.Draw(ears)
        d.rectangle((round(1*S),round(1*S),round(3*S)-1,round(3*S)-1),fill='#d89a8a')
        im.paste(ears,(round(122*S),round(60*S)))
    if look.mark=='king_guard':
        # 0.4.644: the Guard's peaked cap of folded white paper on the hat layer, its folds showing, a black peak at the front; brass
        # buttons and a ticket punch on a cord on the coat front.
        paper='#eee8da'
        for side,box in net(32,0,8,8,8).items():
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            if side=='top':
                art=panel((16,16),paper,'cloth');d=ImageDraw.Draw(art);d.line((0,8,15,8),fill=shade(paper,-30));d.line((8,0,8,15),fill=shade(paper,-20))
            elif side=='front':
                d.rectangle((0,0,15,3),fill=rgb(paper));d.line((0,1,15,1),fill=shade(paper,-24));d.rectangle((1,4,14,5),fill='#1e1e22')
            elif side!='bottom':
                d.rectangle((0,0,15,3),fill=rgb(paper));d.line((0,3,15,3),fill=shade(paper,-34))
            put(box,art)
    if look.mark=='movie_cap':
        # A flat cloth cap on the hat layer; its brim shades the front edge only.
        for side,box in net(32,0,8,8,8).items():
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            if side=='top':
                art=panel((16,16),'#6b5a44','cloth');d=ImageDraw.Draw(art)
                for x in range(1,15,3):d.line((x,1,x,14),fill='#5b4b38')
            elif side=='front':
                d.rectangle((0,0,15,2),fill='#6b5a44');d.line((0,3,15,3),fill='#3f3426');d.line((1,1,14,1),fill='#7d6a52')
            elif side!='bottom':
                d.rectangle((0,0,15,1),fill='#6b5a44');d.line((0,2,15,2),fill='#4d4030')
            put(box,art)
    if look.mark=='cottage_apron':
        art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
        d.polygon([(5,4),(10,4),(12,6),(12,9),(10,11),(5,11),(3,9),(3,6)],fill=rgb(look.hair))
        d.line((5,5,9,5,11,7),fill=shade(look.hair,15))
        put(net(32,0,8,8,8)['back'],art)
    if look.mark.startswith('borrasca_') and not look.mark.startswith('borrasca_dana'):
        if look.mark=='borrasca_kimber':
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            d.rectangle((5,4,10,13),fill=rgb(look.hair));d.line((5,6,10,6),fill='#52615c');d.line((6,8,6,12),fill=shade(look.hair,14))
            put(net(32,0,8,8,8)['back'],art)
        else:
            cap={'borrasca_kyle':'#51677b','borrasca_sheriff':'#97805a','borrasca_prescott':'#4d6650','borrasca_worker':'#bba158','borrasca_worker_two':'#e2ddd0'}[look.mark]
            for side,box in net(32,0,8,8,8).items():
                art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
                if side=='top':
                    art=panel((16,16),cap,'cloth',side);d=ImageDraw.Draw(art)
                    d.line((7,1,7,14),fill=shade(cap,-16))
                    if look.mark in ('borrasca_worker','borrasca_worker_two'):d.line((5,1,5,14),fill=shade(cap,18));d.line((10,1,10,14),fill=shade(cap,18))
                elif side!='bottom':
                    height=7 if look.mark=='borrasca_sheriff' else 5
                    d.rectangle((0,0,15,height),fill=rgb(cap));d.line((0,height,15,height),fill=shade(cap,-27));d.line((1,1,14,1),fill=shade(cap,14))
                    if look.mark=='borrasca_sheriff':d.line((0,4,15,4),fill='#55483a',width=2)
                    if look.mark=='borrasca_prescott' and side=='front':
                        d.rectangle((5,0,10,4),fill='#d6d1b9');d.line((7,1,7,4),fill='#4d6650');d.line((7,1,9,1,9,2,7,2),fill='#4d6650')
                put(box,art)
    if look.mark.startswith('diner_') and not look.varied:
        # The diner's own bun, as it was; the variety pass's knot (cut_hat) takes its place for anyone that pass draws.
        art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
        d.rectangle((5,5,11,11),fill=rgb(look.hair));d.line((6,5,10,5),fill=shade(look.hair,13))
        d.line((5,7,5,10),fill=shade(look.hair,-13));d.point((11,8),fill=shade(look.hair,8))
        put(net(32,0,8,8,8)['back'],art)
    if look.face_style=='young_teen':
        for u,v,w,h,depth in ((80,0,8,6,1),(80,8,8,10,1),(101,0,2,10,1),(111,0,2,9,1)):
            fill_net(net(u,v,w,h,depth),look.hair,'hair')
    if look.cut=='ponytail':
        for dims in ((80,0,3,7,3),(96,0,2,3,2)):fill_net(net(*dims),look.hair,'hair')
        fill_net(net(110,0,4,2,3),'#b77986','cloth')
    torso=net(16,16,8,12,4)
    for side,box in torso.items():put(box,cloth_face((round((box[2]-box[0])*S),round((box[3]-box[1])*S)),look,side))
    # Classic humanoids mirror one arm/leg; player models have the two extra left nets.
    arms=[net(40,16,3 if look.mark=='witch' or look==LOOKS.get('lake_witch_memory') else 4,12,4),net(32,48,3 if look.mark=='witch' or look==LOOKS.get('lake_witch_memory') else 4,12,4)]
    for ai,arm in enumerate(arms):
        for side,box in arm.items():
            w,h=round((box[2]-box[0])*S),round((box[3]-box[1])*S)
            art=panel((w,h),look.cloth,'cloth',side);d=ImageDraw.Draw(art)
            if side not in ('top','bottom'):
                cuff=look.sleeve*S
                if look.sleeve==0:art=panel((w,h),look.skin,'skin',side);d=ImageDraw.Draw(art)
                else:
                    if look.style=='flannel':
                        for y in range(4,min(h,cuff),7):d.line((0,y,w-1,y),fill=shade(look.cloth,-19))
                    d.rectangle((0,cuff,w-1,h-1),fill=rgb(look.skin))
                    if look.sleeve>=8:d.line((0,cuff-1,w-1,cuff-1),fill=shade(look.accent,8))
                    if look.style=='jersey':
                        # Two stripes round the short sleeve; and under it, where there is one, the long sleeve to the wrist.
                        d.line((0,cuff-4,w-1,cuff-4),fill=rgb(look.accent));d.line((0,cuff-2,w-1,cuff-2),fill=rgb(look.accent))
                    if look.under:
                        d.rectangle((0,cuff,w-1,11*S-1),fill=rgb(look.under));d.line((0,11*S-1,w-1,11*S-1),fill=shade(look.under,-22))
                if look.mark=='mourner_pocket':d.rectangle((0,5*S,w-1,7*S-1),fill='#1c2027')
                if h>=20:
                    d.line((1,h-2,w-2,h-2),fill=shade(look.skin,-18));d.point((w-2,h-4),fill=shade(look.skin,7))
                    if side in ('left','right'):d.line((1,h-5,1,h-3),fill=shade(look.skin,-22))
                if look.mark in ('pell_june','pell_june_hand'):
                    # 0.4.524: her sleeves pushed up past the elbow, bunched; and on her right hand paint at the quick of two nails.
                    d.rectangle((0,cuff-3,w-1,cuff-1),fill=shade(look.cloth,12));d.line((0,cuff-2,w-1,cuff-2),fill=shade(look.cloth,-16))
                    if ai==0 and side=='front':june_paint(d,look,h)
                if look.mark=='pell_june_hand' and ai==0:
                    # 0.4.535: her right hand wrapped in a tea towel from the wrist over the knuckles: cream linen with its blue stripe
                    # round the top, folded twice round, the end tucked in at the back, and a faint mark come through over the knuckles.
                    top=h-4*S
                    d.rectangle((0,top,w-1,h-1),fill=PELL_TOWEL);d.line((0,top,w-1,top),fill=shade(PELL_TOWEL,-24))
                    d.line((0,top+2,w-1,top+2),fill='#5a78a0')
                    for y in (top+4,top+6):d.line((1,y,w-2,y),fill=shade(PELL_TOWEL,-14))
                    if side=='back':d.line((w-3,top+3,w-1,top+5),fill=shade(PELL_TOWEL,-30))
                    if side=='front':
                        for x,y in ((2,top+5),(3,top+5),(3,top+6),(4,top+6)):d.point((x,y),fill='#bb9283')
                if look.mark in ('pell_june_robe','pell_june_swim'):
                    # 0.4.533: in the robe, its towelling sleeves to the elbow, the cuffs turned back; the paint at her nails all the same.
                    if look.mark=='pell_june_robe':
                        d.rectangle((0,0,w-1,cuff-1),fill=PELL_ROBE);towelling(d,(0,0,w-1,cuff-4),PELL_ROBE)
                        d.rectangle((0,cuff-3,w-1,cuff-1),fill=shade(PELL_ROBE,-8));d.line((0,cuff-1,w-1,cuff-1),fill=shade(PELL_ROBE,-26))
                    if ai==0 and side=='front':june_paint(d,look,h)
            elif side=='top' and look.mark in ('pell_june_robe','pell_june_swim'):
                art=panel((w,h),PELL_ROBE if look.mark=='pell_june_robe' else look.skin,'cloth' if look.mark=='pell_june_robe' else 'skin',side)
            elif side=='top' and look.style=='swim':art=panel((w,h),look.skin,'skin',side)
            elif side=='bottom' and look.mark=='pell_june_hand' and ai==0:art=panel((w,h),PELL_TOWEL,'cloth',side)
            elif side=='bottom':art=panel((w,h),'#a48f64' if look.mark=='borrasca_worker' else look.skin,'skin',side)
            if look.mark in ('truant','truant_leer') and side not in ('top','bottom'):
                # 0.4.591 (owner: "truant's hands have blue specks"): his ink was four lone pixels of bright ink on every face of
                # each hand, the same on all four sides, and read as specks. It is stains now, where ink gets on hands that write
                # and turn pages: worked into the first fingertips, a smear down the edge of the hand that drags over the page,
                # and a faint rub across two knuckles. Each is a patch with a paler rim, in ink gone blue-black and sunk into the
                # skin. His model mirrors one arm for the other, so both hands carry them.
                d=ImageDraw.Draw(art);rim=mix(look.skin,TRUANT_INK,.45)
                core,edge={'front':(((2,h-1),(3,h-1),(4,h-1),(3,h-2)),((5,h-1),(2,h-2))),
                           'back':(((3,h-4),(3,h-3),(4,h-3),(4,h-2)),((4,h-4),(2,h-3),(3,h-2))),
                           'right':((),((2,h-3),(3,h-3))),
                           'left':(((5,h-1),(6,h-1)),((4,h-1),))}[side]
                for x,y in edge:d.point((x,y),fill=rim)
                for x,y in core:d.point((x,y),fill=rgb(TRUANT_INK))
            if look.wound and ai==0 and side in ('front','right','back'):
                # 0.4.606: across the back of the right hand, a cut from the glass: a line opened along the knuckles, darker where it is
                # deepest, and two drops run down toward the fingers; or the pin's prick, one bead of blood and the start of a run.
                d=ImageDraw.Draw(art);top=h-4*S;blood='#8a2020';deep='#561212';run='#a83a32'
                def px(x,y,c):d.rectangle((x*S,top+y*S,x*S+S-1,top+y*S+S-1),fill=c)
                if look.wound=='cut':
                    cells={'front':((0,1),(1,1),(2,2),(3,2)),'right':((0,2),(1,2),(2,1)),'back':((1,1),(2,1))}[side]
                    for i,(x,y) in enumerate(cells):
                        if x*S<w:px(x,y,deep if i in (1,2) else blood)
                    if side=='front':px(1,2,run);px(2,3,run)
                elif side=='front':px(1,2,blood);d.rectangle((S,top+3*S,S+S-1,top+3*S+S//2-1),fill=run)
            if look.mark.startswith('notyet_') and side not in ('top','bottom'):
                # 0.4.663: a seam round each wrist where the hand was taken off and put back, and on the more mended a second round
                # the forearm (Bram) or one up the inside of the arm (Ines, her left).
                d=ImageDraw.Draw(art);wrist=h-4*S-1
                runs=[((0,wrist),(w-1,wrist))]
                if look.mark=='notyet_bram':runs.append(((0,7*S),(w-1,7*S)))
                if look.mark=='notyet_ines' and ai==1 and side=='front':runs.append(((w//2,5*S),(w//2,wrist-2)))
                notyet_seam(d,look,runs)
            if look.mark=='borrasca_worker' and side not in ('top','bottom'):
                d=ImageDraw.Draw(art);d.rectangle((0,h-4,w-1,h-1),fill='#a48f64');d.line((0,h-4,w-1,h-4),fill='#786b51')
            if look.mark=='borrasca_kyle' and side not in ('top','bottom'):
                ImageDraw.Draw(art).rectangle((0,2,w-1,3),fill=rgb(look.accent))
            if look.mark.startswith('borrasca_dana'):
                # Bare arms: the marks of a strap round each wrist, the band on her left with its card turned out, and on her right
                # a torn end of sleeve still hanging from the shoulder.
                if side=='top':art=panel((w,h),look.skin,'skin',side)
                d=ImageDraw.Draw(art)
                if side not in ('top','bottom'):
                    d.line((0,h-7,w-1,h-7),fill='#8b6a74');d.line((0,h-6,w-1,h-6),fill=shade(look.skin,-28))
                    if ai==1:
                        d.rectangle((0,h-9,w-1,h-8),fill='#e9e6de')
                        if side=='front':d.rectangle((1,h-10,w-2,h-8),fill='#f3f1ea');d.point((2,h-9),fill='#2c3a62');d.point((4,h-9),fill='#2c3a62')
                    if ai==0:
                        for x in range(w):d.line((x,0,x,2+(x*3)%4),fill=rgb(look.cloth))
                    if side=='front' and ai==0:d.point((1,h//2),fill='#8a7686');d.point((2,h//2+1),fill='#8a7686')
            put(box,art)
    # Elbow/knee cut surfaces are real model faces, with their own flat pigments.
    d=ImageDraw.Draw(im)
    d.rectangle((0,0,8*S-1,8*S-1),fill=rgb(look.under if look.under else look.skin if look.sleeve<=6 else look.cloth))
    d.rectangle((24*S,0,32*S-1,8*S-1),fill=rgb(look.pants))
    for li,leg in enumerate((net(0,16,4,12,4),net(16,48,4,12,4))):
        for side,box in leg.items():
            w,h=round((box[2]-box[0])*S),round((box[3]-box[1])*S)
            art=panel((w,h),look.pants,'pants',side);d=ImageDraw.Draw(art)
            if side not in ('top','bottom'):
                d.line((1,0,w-2,0),fill=shade(look.pants,-20))
                if side in ('front','back'):d.line((w//2,3,w//2,h-7),fill=shade(look.pants,7))
                if side=='back':d.rectangle((1,2,w-2,5),outline=shade(look.pants,-15))
                if look.mark=='pell_callum':
                    # 0.4.524: trousers too long for him, rolled twice at the ankle; bare feet under them, the soles dirty.
                    d.rectangle((0,h-9,w-1,h-7),fill=shade(look.pants,14));d.line((0,h-8,w-1,h-8),fill=shade(look.pants,-14))
                    d.rectangle((0,h-6,w-1,h-1),fill=rgb(look.skin));d.line((0,h-1,w-1,h-1),fill=shade(look.skin,-40))
                    if side=='front' and not look.shoes:d.line((1,h-2,w-2,h-2),fill=shade(look.skin,-12))
                    if look.shoes:
                        # 0.4.826: and at first light his shoes: canvas, gone pale at the toe, laced to the top, on a rubber sole.
                        d.rectangle((0,h-5,w-1,h-1),fill=rgb(look.shoes));d.line((0,h-5,w-1,h-5),fill=shade(look.shoes,-26));d.line((0,h-1,w-1,h-1),fill='#b9b1a0')
                        if side=='front':
                            d.rectangle((2,h-5,w-3,h-3),fill=shade(look.shoes,-16));d.line((1,h-2,w-2,h-2),fill=shade(look.shoes,30))
                            for x,y in ((2,h-5),(w-3,h-5),(3,h-4),(w-4,h-4),(2,h-3),(w-3,h-3)):d.point((x,y),fill='#d9d3c4')
                        elif side=='back':d.line((w//2,h-5,w//2,h-2),fill=shade(look.shoes,-30))
                        else:d.point((2 if side=='left' else w-3,h-3),fill=shade(look.shoes,22));d.point((w//2,h-2),fill=shade(look.shoes,-18))
                elif look.style=='swim':
                    d.rectangle((0,2,w-1,h-1),fill=rgb(look.skin));d.line((0,1,w-1,1),fill=rgb(look.accent))
                elif look.mark=='trunks':
                    # Swim trunks to the middle of the thigh, a pale hem, and bare legs below.
                    hem=round(h*.42);d.rectangle((0,hem+1,w-1,h-1),fill=rgb(look.skin));d.line((0,hem,w-1,hem),fill=rgb(look.accent))
                elif look.mark=='borrasca_kyle':
                    d.line((0,11,w-1,11),fill=shade(look.pants,-22));d.rectangle((0,12,w-1,h-6),fill=rgb(look.skin))
                    d.rectangle((0,h-6,w-1,h-4),fill='#d8d6c3');d.rectangle((0,h-3,w-1,h-1),fill='#666d6b');d.line((0,h-1,w-1,h-1),fill='#333a3b')
                elif look.mark.startswith('diner_'):
                    d.rectangle((0,0,w-1,12),fill=rgb(look.cloth))
                    if side=='front':
                        d.rectangle((0,0,w-1,7),fill=rgb(look.accent));d.line((0,7,w-1,7),fill=shade(look.accent,-19))
                    d.line((0,12,w-1,12),fill=shade(look.cloth,-20))
                    d.rectangle((0,13,w-1,h-6),fill=shade(look.skin,-7))
                    d.rectangle((0,h-5,w-1,h-1),fill='#292f33');d.line((1,h-4,w-2,h-4),fill='#505858')
                    d.line((0,h-1,w-1,h-1),fill='#1b2023')
                elif look.mark.startswith('borrasca_dana'):
                    # Bare legs under the rags of the hem, bruised at the shin, and grey felt slippers with pale soles.
                    d.rectangle((0,0,w-1,h-1),fill=rgb(look.skin))
                    for x in range(w):d.line((x,0,x,2+(x*5)%4),fill=rgb(look.cloth))
                    d.line((1,h//2,w-2,h//2),fill=shade(look.skin,-14))
                    if side=='front':d.point((2,h-9),fill='#8a7686');d.point((3,h-9),fill='#8a7686');d.point((2,h-10),fill='#9c8a92')
                    d.rectangle((0,h-4,w-1,h-1),fill='#8d8a84');d.line((0,h-4,w-1,h-4),fill='#6f6c66');d.line((0,h-1,w-1,h-1),fill='#d6d0c2')
                elif look.mark=='fallow_opal':
                    # 0.4.672: her cotton dress to the knee, a pale hem, bare shins, short socks turned down, and her shoes.
                    hem=h//2-1;d.rectangle((0,hem+1,w-1,h-1),fill=rgb(look.skin));d.line((0,hem,w-1,hem),fill=rgb(look.accent))
                    d.line((0,hem+1,w-1,hem+1),fill=shade(look.skin,-22))
                    d.rectangle((0,h-7,w-1,h-6),fill='#f2efe6');d.line((0,h-7,w-1,h-7),fill='#d9d4c6')
                    d.rectangle((0,h-5,w-1,h-1),fill=rgb(look.shoes));d.line((1,h-4,w-2,h-4),fill=shade(look.shoes,-38));d.line((0,h-1,w-1,h-1),fill=shade(look.shoes,-60))
                elif look.mark.startswith('hedidit_bea'):
                    # Her blue dress to the knee with a paler hem, bare knees, white socks to just under them, and brown shoes.
                    hem=h//2-2;d.rectangle((0,hem+1,w-1,h-1),fill=rgb(look.skin));d.line((0,hem,w-1,hem),fill=shade(look.pants,22))
                    d.line((0,hem+1,w-1,hem+1),fill=shade(look.skin,-20))
                    d.rectangle((0,hem+4,w-1,h-6),fill='#f2f0ea');d.line((0,hem+4,w-1,hem+4),fill='#dcd8ce')
                    d.rectangle((0,h-5,w-1,h-1),fill=rgb(look.shoes));d.line((1,h-4,w-2,h-4),fill=shade(look.shoes,24));d.line((0,h-1,w-1,h-1),fill=shade(look.shoes,-40))
                elif look.mark=='possessed':
                    # Barefoot under the hem: a pale shin and a dirty sole line, no shoes.
                    d.rectangle((0,h-9,w-1,h-1),fill=rgb(look.skin));d.line((0,h-9,w-1,h-9),fill=shade(look.pants,-24));d.line((0,h-1,w-1,h-1),fill=shade(look.skin,-40))
                else:
                    if look.mark=='cottage_walter':d.rectangle((0,h-7,w-1,h-6),fill='#673c3a')
                    if look.mark=='cottage_bowler':d.line((2,1,2,h-7),fill=shade(look.pants,13))
                    if look.stripe and side in ('left','right'):d.rectangle((w//2-1,1,w//2,h-6),fill=rgb(look.stripe))
                    if look.style=='smock' and side not in ('top','bottom'):
                        # The smock comes down over the top of the legs, to just above the knee.
                        hem=h//2-4;d.rectangle((0,0,w-1,hem),fill=rgb(look.cloth));d.line((0,hem,w-1,hem),fill=shade(look.cloth,-26))
                    if look.mark.startswith('lastseen_') and side=='front':
                        # Earth on the knees, dried pale at its edge, and a little down the shin.
                        k=h//2-1
                        for x,y in ((1,k),(2,k),(2,k+1),(3,k+1),(1,k+2),(2,k+4)):d.point((x,y),fill='#6e573c')
                        for x,y in ((3,k),(1,k+1),(3,k+2)):d.point((x,y),fill='#957d5a')
                        if look.mark=='lastseen_lautaro' and li==0:
                            # 0.4.669: "One knee is scraped, and it is still wet." The trouser torn open at his right knee, the graze
                            # under it raw, and one bright point where it is still wet.
                            k=h//2-2;d.rectangle((2,k,w-3,k+3),fill=rgb(look.skin))
                            d.line((1,k,w-2,k),fill=shade(look.pants,30));d.line((2,k+4,w-3,k+4),fill=shade(look.pants,22))
                            for x,y in ((3,k+1),(4,k+1),(3,k+2),(4,k+2),(5,k+2)):d.point((x,y),fill='#a8504a')
                            d.point((4,k+1),fill='#7e3430');d.point((3,k+1),fill='#e6b2a8')
                    if look.rips and side=='front':
                        # Out at the knee: the skin through it, and the threads still across.
                        k=h//2-2;d.rectangle((2,k,w-3,k+2),fill=rgb(look.skin));d.line((1,k,w-2,k),fill=shade(look.pants,34));d.point((3,k+1),fill=shade(look.pants,30));d.line((2,k+3,w-3,k+3),fill=shade(look.pants,22))
                    if look.shoes:
                        # Sneakers: the upper, a stripe along it, and a pale sole.
                        d.rectangle((0,h-5,w-1,h-1),fill=rgb(look.shoes));d.line((1,h-4,w-2,h-4),fill=shade(look.shoes,-38));d.line((0,h-1,w-1,h-1),fill=shade(look.shoes,24) if sum(rgb(look.shoes))<300 else shade(look.shoes,-60))
                    else:
                        d.rectangle((0,h-5,w-1,h-1),fill='#34302c');d.line((1,h-4,w-2,h-4),fill='#635442');d.line((0,h-1,w-1,h-1),fill='#222522')
            if side=='bottom':art=panel((w,h),look.skin if look.style=='swim' or look.mark in ('possessed','trunks','pell_callum') and not look.shoes else '#292c28','skin')
            if side=='bottom' and look.mark.startswith('borrasca_dana'):art=panel((w,h),'#d6d0c2','skin')
            put(box,art)
    if look.mark=='hivis':
        # 0.4.809 (The Night Collection): a hi-vis jacket's reflective bands, two round the body and one round each arm near the cuff.
        def band_over(box,rows):
            w,h=round((box[2]-box[0])*S),round((box[3]-box[1])*S);art=Image.new('RGBA',(w,h));d=ImageDraw.Draw(art)
            for r in rows:
                y=round(r*h);d.rectangle((0,y,w-1,y+max(1,h//12)),fill='#c9cdd0');d.line((0,y,w-1,y),fill='#eef1f3')
            im.paste(art,(round(box[0]*S),round(box[1]*S)),art)
        for side,box in net(16,16,8,12,4).items():
            if side not in ('top','bottom'):band_over(box,(.5,.72))
        for arm in (net(40,16,4,12,4),net(32,48,4,12,4)):
            for side,box in arm.items():
                if side not in ('top','bottom'):band_over(box,(.7,))
    if look.mark=='winter':
        def over(box,art):im.paste(art,(round(box[0]*S),round(box[1]*S)),art)
        # A knit cap on the hat layer: ribbed, a turned-up band, and a bobble on the crown.
        cap=look.accent
        for side,box in net(32,0,8,8,8).items():
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            if side=='top':
                art=panel((16,16),cap,'cloth');d=ImageDraw.Draw(art)
                for x in range(1,15,3):d.line((x,0,x,15),fill=shade(cap,-14))
                d.rectangle((6,6,9,9),fill=shade(cap,42));d.point((7,7),fill=shade(cap,60))
            elif side!='bottom':
                # Clear the animated brows on rows 5 and 6, including when a child looks
                # down. The band still dips over the ears and covers the nape.
                for x in range(16):
                    edge=4 if side=='front' else 7
                    if side in ('left','right'):
                        edge=min(7,4+(x if side=='left' else 15-x)//2)
                    d.line((x,0,x,edge-3),fill=shade(cap,-14) if x in range(1,15,3) else rgb(cap))
                    d.line((x,edge-2,x,edge),fill=shade(cap,-22))
                    d.point((x,edge-1),fill=shade(cap,-8))
            put(box,art)
        # A scarf wound at the neck, one end hanging down the front.
        for side,box in net(16,16,8,12,4).items():
            if side in ('top','bottom'):continue
            w,h=round((box[2]-box[0])*S),round((box[3]-box[1])*S);art=Image.new('RGBA',(w,h));d=ImageDraw.Draw(art)
            d.rectangle((0,0,w-1,4),fill=rgb(look.scarf));d.line((0,2,w-1,2),fill=shade(look.scarf,-22))
            if side=='front':
                d.rectangle((3,5,6,13),fill=rgb(look.scarf));d.line((3,10,6,10),fill=shade(look.scarf,-22))
                for x in (3,5):d.point((x,14),fill=shade(look.scarf,-10))
            over(box,art)
        # Mittens, knitted to match the cap.
        for arm in (net(40,16,4,12,4),net(32,48,4,12,4)):
            for side,box in arm.items():
                w,h=round((box[2]-box[0])*S),round((box[3]-box[1])*S);art=Image.new('RGBA',(w,h));d=ImageDraw.Draw(art)
                if side=='bottom':d.rectangle((0,0,w-1,h-1),fill=rgb(cap))
                elif side!='top':d.rectangle((0,h-6,w-1,h-1),fill=rgb(cap));d.line((0,h-6,w-1,h-6),fill=shade(cap,-24))
                over(box,art)
    if 'wraps' in look.costume.split():
        # 0.4.485: and round the arms and legs, down over the hands and the shoes; one end come loose at a wrist.
        for k,limb in enumerate((net(40,16,4,12,4),net(32,48,4,12,4),net(0,16,4,12,4),net(16,48,4,12,4))):
            for side,box in limb.items():
                if side in ('top','bottom'):continue
                w,h=round((box[2]-box[0])*S),round((box[3]-box[1])*S);art=panel((w,h),look.cloth,'cloth',side);d=ImageDraw.Draw(art)
                for y in range(1+k%2,h,4):d.line((0,y,w-1,y+1),fill=shade(look.cloth,-26))
                if k==0 and side=='front':d.line((w-2,h-7,w-2,h-1),fill=shade(look.cloth,-34))
                put(box,art)
    if look.logical==128:
        # Insets serve named geometry (coat, gown, collar, cuffs, cap), never a portrait.
        fill_net(net(64,28,9,17,5),look.cloth)
        for side,box in net(64,28,9,17,5).items():put(box,cloth_face((round((box[2]-box[0])*S),round((box[3]-box[1])*S)),look,side))
        if look.mark in ('king_brother_dum','king_brother_dee'):
            # 0.4.643: the wide white collar turned down over the coat's shoulders, its owner's name worked across it in red; a row
            # of brass buttons down the front where the jacket buttons on to the trousers.
            d=ImageDraw.Draw(im);coat=net(64,28,9,17,5);b=coat['front'];x0,y0=round(b[0]*S),round(b[1]*S);w=round((b[2]-b[0])*S)
            d.rectangle((x0,y0,x0+w-1,y0+7),fill='#f2ece0');d.line((x0,y0+7,x0+w-1,y0+7),fill='#cfc6b4')
            d.polygon([(x0+w//2-2,y0+8),(x0+w//2+1,y0+8),(x0+w//2-1,y0+10)],fill='#e2dacb')
            glyph={'D':('XX.','X.X','X.X','X.X','XX.'),'U':('X.X','X.X','X.X','X.X','XXX'),'M':('X...X','XX.XX','X.X.X','X...X','X...X'),'E':('XXX','X..','XX.','X..','XXX')}
            word='DUM' if look.mark.endswith('dum') else 'DEE'
            span=sum(len(glyph[ch][0]) for ch in word)+len(word)-1;x=x0+(w-span)//2
            for ch in word:
                for r,row in enumerate(glyph[ch]):
                    for c,on in enumerate(row):
                        if on=='X':d.point((x+c,y0+1+r),fill='#a8322c')
                x+=len(glyph[ch][0])+1
            for side in ('left','right','back'):
                sb=coat[side];d.rectangle((round(sb[0]*S),round(sb[1]*S),round(sb[2]*S)-1,round(sb[1]*S)+5),fill='#f2ece0')
            for y in range(13,30,5):d.rectangle((x0+w//2-1,y0+y,x0+w//2,y0+y+1),fill='#d8b04a')
        if look.mark=='pell_june_robe':
            # 0.4.533: June's towelling robe as the coat: to the knee, a darker band at its hem, its belt through its loops at the
            # waist; worn open, the front falling apart from the neck, wider at the top, the belt's two ends hanging either side.
            for side,box in net(64,28,9,17,5).items():
                w,h=round((box[2]-box[0])*S),round((box[3]-box[1])*S)
                art=panel((w,h),PELL_ROBE,'cloth',side);d=ImageDraw.Draw(art)
                if side not in ('top','bottom'):
                    towelling(d,(0,0,w-1,h-5),PELL_ROBE)
                    d.rectangle((0,h-4,w-1,h-1),fill=shade(PELL_ROBE,-9));d.line((0,h-4,w-1,h-4),fill=shade(PELL_ROBE,-24))
                    d.rectangle((0,14,w-1,15),fill=shade(PELL_ROBE,-7));d.line((0,16,w-1,16),fill=shade(PELL_ROBE,-26))
                if side=='front':
                    mid=w//2
                    for y in range(h):
                        half=4 if y<6 else 3 if y<12 else 2
                        for x in range(mid-half,mid+half):art.putpixel((x,y),(0,0,0,0))
                        d.point((mid-half-1,y),fill=shade(PELL_ROBE,-20));d.point((mid+half,y),fill=shade(PELL_ROBE,-20))
                    for x in (mid-5,mid+3):
                        d.rectangle((x,16,x+1,25),fill=shade(PELL_ROBE,-7));d.line((x,26,x+1,26),fill=shade(PELL_ROBE,-26))
                put(box,art)
        if look.mark=='pell_june_swim':
            # 0.4.533: in the water the robe is on the chair: the coat's net is left empty, so nothing is drawn there.
            for side,box in net(64,28,9,17,5).items():put(box,Image.new('RGBA',(round((box[2]-box[0])*S),round((box[3]-box[1])*S))))
        fill_net(net(96,28,10,14,6),look.cloth)
        for side,box in net(96,28,10,14,6).items():
            w,h=round((box[2]-box[0])*S),round((box[3]-box[1])*S)
            art=panel((w,h),look.cloth,'cloth',side);d=ImageDraw.Draw(art)
            if side not in ('top','bottom'):
                for x in range(3,w-2,6):d.line((x,3,x,h-3),fill=shade(look.cloth,-11))
                d.line((1,h-2,w-2,h-2),fill=rgb(look.accent))
                if look.mark=='cottage_apron':
                    if side=='front':
                        d.rectangle((3,0,w-4,h-3),fill=rgb(look.accent))
                        for x in (5,w-7):d.line((x,3,x,h-4),fill=shade(look.accent,-18))
                        d.line((3,h-3,w-4,h-3),fill=shade(look.accent,-24))
                    elif side=='back':
                        d.line((1,1,w-2,1),fill=rgb(look.accent));d.line((w//2,2,w//2-2,8),fill=rgb(look.accent))
            put(box,art)
        # A solid clean swatch for inner mouths/eyelids, outside every head island.
        ImageDraw.Draw(im).rectangle((64*S,0,79*S-1,4*S-1),fill=rgb(look.skin))
        # Masks have their own six-face UV net. Faces have eye holes, not a second face picture.
        if look.mark in ('mask','red_mask'):
            c='#d0c8af' if look.mark=='mask' else '#aa6d5c'
            fill_net(net(64,0,8.3,8.5,1),c,'skin')
            box=net(64,0,8.3,8.5,1)['front'];art=panel((17,17),c,'skin');d=ImageDraw.Draw(art)
            d.rectangle((3,7,5,8),fill='#3b3631');d.rectangle((11,7,13,8),fill='#3b3631');d.line((6,13,10,13),fill='#887768');put(box,art)
        if look.style=='killer':
            fill_net(net(64,0,8,8,8),look.cloth);fill_net(net(96,0,8,8,1),'#bcb294','skin')
            art=panel((16,16),'#bcb294','skin');d=ImageDraw.Draw(art)
            d.rectangle((3,6,5,8),fill='#302f29');d.rectangle((10,6,12,8),fill='#302f29')
            for x,y in ((6,3),(9,3),(7,10),(10,12),(4,12)):d.point((x,y),fill='#625f4d')
            d.line((6,13,9,13),fill='#77715b');put(net(96,0,8,8,1)['front'],art)
            for islands in (net(64,16,8,12,4),net(88,16,4,12,4),net(0,32,4,6,4)):fill_net(islands,look.cloth)
            fill_net(net(0,48,8,2,4),'#443d30');fill_net(net(16,32,4,5,4),'#2f3029');fill_net(net(32,32,4,2,1),'#34342d')
            fill_net(net(48,32,1,1,10),'#886c40');fill_net(net(72,32,2,5,3),'#9b9d90')
        if look.mark=='hardhat':
            fill_net(net(64,0,8,3,8),'#a68d49');fill_net(net(64,16,10,1,10),'#c1a35c')
        if look.mark=='caver':
            # A yellow caving helmet scuffed with clay, its brim, and the lamp's brass housing on the front of the shell.
            fill_net(net(64,0,8,3,8),'#c9a12e');fill_net(net(64,16,10,1,10),'#a8862a')
            d=ImageDraw.Draw(im);f=net(64,0,8,3,8)['front']
            for x,y in ((f[0]+1,f[1]+2),(f[0]+6,f[1]+1)):d.rectangle((x*S,y*S,x*S+S-1,y*S+S-1),fill='#8c6a3a')
            d.rectangle(((f[0]+3)*S,f[1]*S,(f[0]+5)*S-1,(f[1]+2)*S-1),fill='#7a6a46')
            d.rectangle((round((f[0]+3.5)*S),round((f[1]+.5)*S),round((f[0]+4.5)*S)-1,round((f[1]+1.5)*S)-1),fill='#e6e2c8')
            # Clay on the knees and the seat of the suit, and the harness's buckle at the waist.
            for islands,c in ((net(0,16,4,12,4),'#7a5a3e'),(net(16,48,4,12,4),'#7a5a3e')):
                b=islands['front'];d.rectangle((b[0]*S,(b[1]+5)*S,b[2]*S-1,(b[1]+7)*S-1),fill=c)
            b=net(16,16,8,12,4)['front'];d.rectangle(((b[0]+3)*S,(b[1]+8)*S,(b[0]+5)*S-1,(b[1]+9)*S-1),fill='#b8b4a6')
        if look==LOOKS.get('literary_lake_tess'):
            for box in ((64,0,82,24),(84,0,100,24)):put(box,panel((round((box[2]-box[0])*S),round((box[3]-box[1])*S)),look.hair,'hair'))
        if look.style in ('uniform','waistcoat') or look in HOTEL or look==LOOKS.get('stanley_bath_ghost'):
            fill_net(net(64,0,10,2,10),look.cloth)
            for box,c in [((64,30,96,64),look.cloth),((96,0,120,24),'#d7ccb2'),((96,24,103,32),look.skin),((104,24,116,42),'#c8ad70'),((116,24,128,42),'#4e6243'),((100,44,116,52),'#c7bea5')]:
                put(box,panel((round((box[2]-box[0])*S),round((box[3]-box[1])*S)),c))
        if look.style=='club_dress':fill_net(net(64,41,9,6,5),look.cloth)
        if look in [v for _,v in CLUB] or look.mark in ('despair','unsure'):
            fill_net(net(96,0,1,3,3),'#333b3e')
            ImageDraw.Draw(im).rectangle((96*S,0,111*S,7*S),fill='#454b4b')
        if look in [LOOKS.get('seance_'+x) for x in ('medium','mother','father','daughter')]:
            fill_net(net(64,0,9,9,1),'#625867')
            # The front veil frames the face; an opaque rectangle would hide the medium.
            ImageDraw.Draw(im).rectangle((round(66.5*S),round(2.5*S),round(72.5*S)-1,round(8.5*S)-1),fill=(0,0,0,0))
            fill_net(net(64,12,9,10,1),'#584851')
            fill_net(net(64,28,9,7,5.2),look.cloth);fill_net(net(64,42,11,7,6.4),look.cloth)
            fill_net(net(96,0,7.6,2,1.2),'#d6c8ab');fill_net(net(96,8,4.6,2,4.6),'#c9b99a')
        if look.mark=='hand':
            d=ImageDraw.Draw(im);d.line((45*S,29*S,46*S,30*S),fill='#97594a',width=S)
        if look.mark in ('bandaged','wound'):
            # Only the left-leg bandage mesh samples this island; the mirrored legs stay intact.
            fill_net(net(112,0,4,5,4),'#c9bfa6')
            d=ImageDraw.Draw(im)
            for y in (5,7,8):d.line((112*S,y*S,128*S-1,y*S),fill='#978e76',width=S)
            if look.mark=='wound':d.rectangle((116*S,5*S,119*S,8*S),fill='#763e37')
    if look.mark=='cellar_exhausted':
        d=ImageDraw.Draw(im)
        # Two clustered sweat trails and a wet collar on the same native face/cloth grid.
        for x,y in ((9*S,10*S),(14*S,9*S)):
            d.rectangle((x,y,x+S-1,y+2*S-1),fill='#a7b9aa');d.point((x,y),fill='#d5dfc5')
        d.line((21*S,21*S,23*S,24*S,25*S,22*S,26*S,21*S),fill='#434e44',width=S)
        d.line((20*S,24*S,21*S,27*S),fill='#454f43',width=S)
    if look.mark=='lastseen_tomas_coat':lastseen_coat(im)
    if look.mark=='bent_injury':
        d=ImageDraw.Draw(im)
        # Unused right-pants overlay: the independent broken-neck mesh has its own native UV island.
        d.rectangle((0,32*S,7*S-1,39*S-1),fill=look.skin)
        d.rectangle((S,34*S,3*S-1,37*S-1),fill='#79616b');d.line((4*S,33*S,4*S,37*S),fill='#95877b',width=S)
        d.rectangle((21*S,20*S,25*S-1,23*S-1),fill=look.skin);d.rectangle((23*S,21*S,25*S-1,23*S-1),fill='#79616b')
        d.line((21*S,24*S,22*S,26*S,21*S,28*S),fill='#242928',width=S);d.line((25*S,28*S,26*S,30*S),fill='#746f64',width=S)
        d.rectangle((44*S,22*S,46*S-1,25*S-1),fill='#78616a');d.line((45*S,25*S,46*S,27*S),fill='#b19e90',width=S)
        for x in (1,25):d.rectangle((x*S,11*S,(x+2)*S-1,14*S-1),fill='#79656c');d.point(((x+1)*S,12*S),fill='#59515b')
    if look.mark.startswith('borrasca_dana'):
        # 0.4.439: where the machine has cut her, drawn on the island no layer of the cast model reads, (56,16)-(64,32). The top square
        # is a torn end: ragged skin round the rim, meat and fat, a broken bone in the middle. The lower square is wet blood, for the
        # split skin and the slices nearest the slot.
        d=ImageDraw.Draw(im)
        def px(x,y,c):d.rectangle(((56+x)*S,(16+y)*S,(57+x)*S-1,(17+y)*S-1),fill=c)
        meat=['#7c1915','#8e1f1a','#a42a21','#6a1411']
        for y in range(8):
            for x in range(8):
                edge=x in (0,7) or y in (0,7)
                px(x,y,(look.skin if (x*5+y*3)%4 else shade(look.skin,-38)) if edge and (x+y)%3 else meat[(x*7+y*5)%4] if not edge else '#5a1210')
        for x,y in ((2,2),(5,5),(1,5)):px(x,y,'#d8b98e')
        for x,y in ((3,3),(4,3),(3,4),(4,4)):px(x,y,'#e3dccb')
        px(4,4,'#9a4a3a');px(2,6,'#b8342a');px(6,1,'#b8342a')
        blood=['#6d0f0c','#5a0c0a','#7e1410','#4a0907']
        for y in range(8):
            for x in range(8):px(x,8+y,blood[(x*3+y*5+x*y)%4])
        for x,y in ((1,9),(5,11),(3,14),(6,13)):px(x,y,'#a01e18')
        for x,y in ((2,12),(6,9)):px(x,y,'#2e0504')
    if look.mark=='king_knight':
        # 0.4.647 (drawn after the body, arms and legs, which it covers): plate on the arms and legs, banded, a cop at each elbow and knee, the feet in darker sabatons; mail at the body's
        # sides and back; a short surcoat down the body front and back with a checked hem; and the helmet on the hat layer, its visor
        # raised to a band across the brow and cheek-pieces either side of the face. Dents are lighter and darker pixels in the steel.
        steel=look.cloth;dark=shade(steel,-46);light=shade(steel,34);rng=random.Random(647)
        def plate(w,h,bands,cop,foot=False):
            art=Image.new('RGBA',(w,h),rgb(steel)+(255,));d=ImageDraw.Draw(art)
            for y in range(0,h,bands):d.line((0,y,w-1,y),fill=dark)
            d.line((0,0,0,h-1),fill=shade(steel,-18));d.line((w-1,0,w-1,h-1),fill=shade(steel,-24))
            if cop is not None:d.rectangle((1,cop-1,w-2,cop+2),fill=light);d.line((1,cop+2,w-2,cop+2),fill=dark)
            if foot:d.rectangle((0,h-4,w-1,h-1),fill=shade(steel,-60))
            for _ in range(w*h//40):d.point((rng.randrange(w),rng.randrange(h)),fill=light if rng.random()<.5 else shade(steel,-30))
            return art
        def mail(w,h):
            art=Image.new('RGBA',(w,h),rgb(shade(steel,-20))+(255,));d=ImageDraw.Draw(art)
            for y in range(0,h,2):
                for x in range((y//2)%2,w,2):d.point((x,y),fill=dark)
            return art
        for arm in ((40,16),(32,48)):
            for side,box in net(arm[0],arm[1],4,12,4).items():
                w,h=round((box[2]-box[0])*S),round((box[3]-box[1])*S)
                if side in ('top','bottom'):put(box,Image.new('RGBA',(w,h),rgb(dark if side=='bottom' else steel)+(255,)));continue
                put(box,plate(w,h,5,11))
                if side!='top':
                    # A leather glove at the hand.
                    g=Image.new('RGBA',(w,4),rgb('#5a4432')+(255,));im.paste(g,(round(box[0]*S),round(box[3]*S)-4))
        for leg in ((0,16),(16,48)):
            for side,box in net(leg[0],leg[1],4,12,4).items():
                w,h=round((box[2]-box[0])*S),round((box[3]-box[1])*S)
                if side in ('top','bottom'):put(box,Image.new('RGBA',(w,h),rgb(shade(steel,-60) if side=='bottom' else steel)+(255,)));continue
                put(box,plate(w,h,6,11,foot=True))
        coat=look.accent
        for side,box in net(16,16,8,12,4).items():
            w,h=round((box[2]-box[0])*S),round((box[3]-box[1])*S)
            if side in ('top','bottom'):put(box,Image.new('RGBA',(w,h),rgb(steel)+(255,)));continue
            art=mail(w,h)
            if side in ('front','back'):
                d=ImageDraw.Draw(art)
                d.rectangle((1,2,w-2,h-1),fill=rgb(coat));d.line((1,2,1,h-1),fill=shade(coat,-30));d.line((w-2,2,w-2,h-1),fill=shade(coat,-30))
                # A belt, and the hem checked like a board.
                d.rectangle((1,12,w-2,13),fill='#4a3628');d.point((w//2,12),fill='#b8a060');d.point((w//2,13),fill='#b8a060')
                for x in range(1,w-1):
                    for y in (h-4,h-3,h-2,h-1):
                        if ((x-1)//2+(y-(h-4))//2)%2==0:d.point((x,y),fill='#2e2c2a')
                # Shoulder plates show above the coat.
                d.rectangle((0,0,w-1,1),fill=rgb(steel));d.line((0,1,w-1,1),fill=dark)
            put(box,art)
        for side,box in net(32,0,8,8,8).items():
            art=Image.new('RGBA',(16,16));d=ImageDraw.Draw(art)
            if side=='top':
                art=plate(16,16,16,None);d=ImageDraw.Draw(art);d.line((8,0,8,15),fill=light);d.line((9,0,9,15),fill=dark)
            elif side=='front':
                # The visor raised: a band over the brow with its sight-slits, and cheek-pieces at the edges.
                d.rectangle((0,0,15,3),fill=rgb(steel));d.line((0,0,15,0),fill=light);d.line((0,3,15,3),fill=dark)
                d.line((2,2,6,2),fill='#1e1e22');d.line((9,2,13,2),fill='#1e1e22')
                d.rectangle((0,4,1,12),fill=rgb(steel));d.rectangle((14,4,15,12),fill=rgb(steel));d.line((1,4,1,12),fill=dark);d.line((14,4,14,12),fill=dark)
            elif side in ('left','right'):
                art=plate(16,16,16,None);d=ImageDraw.Draw(art)
                # The hinge of the visor, and holes over the ear.
                hinge=2 if side=='right' else 13
                d.rectangle((hinge-1,2,hinge+1,4),fill=light);d.point((hinge,3),fill=dark)
                for y in (8,10):d.point((hinge,y),fill='#1e1e22')
            elif side=='back':
                art=plate(16,16,16,None);d=ImageDraw.Draw(art);d.line((0,14,15,14),fill=dark)
            put(box,art)
    if look.mark=='lodging_failed_tied':
        # 0.4.602: rope round the wrists of the one tied to the post (the left arm is drawn from the right arm's pixels, so one
        # painted wrist is both): three turns over the cuff, the lay of the rope across them, and the skin gone dark above it.
        d=ImageDraw.Draw(im)
        for side,box in net(40,16,4,12,4).items():
            if side in ('top','bottom'):continue
            x0,y0,x1,y1=[round(v*S) for v in box]
            d.rectangle((x0,y1-9,x1-1,y1-7),fill='#b39b6e');d.line((x0,y1-10,x1-1,y1-10),fill=shade(look.skin,-34))
            for x in range(x0,x1,2):d.point((x,y1-9),fill='#8a744c');d.point((x+1,y1-8),fill='#8a744c');d.point((x,y1-7),fill='#8a744c')
    if look.mark.startswith('hedidit_bea'):
        # Her red hair clip, on the hat layer over the left of her fringe (the picture's right) and round the side of her head.
        d=ImageDraw.Draw(im);hat=net(32,0,8,8,8)
        x0,y0=[round(v*S) for v in hat['front'][:2]]
        d.rectangle((x0+10,y0+2,x0+13,y0+3),fill='#c8302a');d.line((x0+10,y0+2,x0+13,y0+2),fill='#e4584a');d.point((x0+13,y0+3),fill='#8a1c18')
        x0,y0=[round(v*S) for v in hat['left'][:2]]
        d.rectangle((x0,y0+2,x0+1,y0+3),fill='#c8302a');d.point((x0,y0+2),fill='#e4584a')
    # Native 256-square / 512x256 archive dimensions; art itself remains the exact two-pixel grid.
    return im.resize((look.logical*4,256),Image.Resampling.NEAREST)


def material_sheet(width,height):
    """Native cuboid materials: clumped coat hair, horn growth and simple hide."""
    im=Image.new('RGBA',(width,height));d=ImageDraw.Draw(im)
    palette=['#735e49','#c2ae7b','#3e3931','#252a28','#a9876c','#46494b','#aaa18b','#3e392f']
    tw,th=width//2,128
    for i,c in enumerate(palette[:height//128*2]):
        x0=(i%2)*tw;y0=(i//2)*th;d.rectangle((x0,y0,x0+tw-1,y0+th-1),fill=c)
        if i in (0,2,3):
            for y in range(2,th-2,8):
                for x in range(2+(y//8%3)*2,tw-5,12):
                    d.line((x0+x,y0+y,x0+x+2,y0+y+4,x0+x+5,y0+y+3),fill=shade(c,9),width=2)
                    d.line((x0+x+4,y0+y+1,x0+x+5,y0+y+6),fill=shade(c,-9),width=2)
        elif i==1:
            for y in range(3,th,10):d.line((x0,y0+y,x0+tw-1,y0+y),fill=shade(c,-12),width=2)
        elif i==4:
            for x,y in ((4,7),(17,19),(32,5),(48,29),(70,13),(96,35)):d.rectangle((x0+x,y0+y,x0+x+4,y0+y+2),fill=shade(c,-11))
        elif i in (5,7):
            for y in range(5,th,20):d.line((x0+2,y0+y,x0+tw-3,y0+y),fill=shade(c,7),width=2)
    return im


def elk_skin(wounded=False,skinned=False):
    im=Image.new('RGBA',(256,128),'#8d7150');d=ImageDraw.Draw(im)
    def paint_net(islands,color):
        for side,box in islands.items():
            rect=tuple(round(x*S) for x in box);w=rect[2]-rect[0];h=rect[3]-rect[1]
            art=panel((w,h),color,'hair',side);im.paste(art,rect[:2])
    body=net(0,0,10,12,23);head=net(68,0,8,7,10)
    for islands,color in [(body,'#8d7150'),(net(0,36,7,15,8),'#67503a'),(head,'#886d49'),(net(68,20,6,4,5),'#b49c72'),(net(100,20,6,3,2),'#a58c61'),(net(32,38,3,13,3),'#6b563e'),(net(48,38,4,2,4),'#383930'),(net(68,38,2,2,5),'#ad9670')]:paint_net(islands,color)
    # Eyes, muzzle and rump occupy their own actual head/body faces. Each eye is on its side of the head, the same two pixels back
    # from the front and the same distance down on both sides: the glow drawn over them when an elk's eyes shine is one pair of
    # boxes mirrored side to side (LiteraryRenderers.ElkEyes). Until 0.4.656 the right eye sat half a pixel nearer the front.
    for side in ('left','right'):
        x0,y0,x1,y1=head[side];x=round((x0+(2 if side=='left' else x1-x0-3.5))*S);y=round((y0+2.5)*S)
        d.rectangle((x,y,x+2,y+2),fill='#292d27');d.point((x+1,y),fill='#c2b68a')
    for box in (net(68,20,6,4,5)['front'],):
        x0,y0,x1,y1=[round(v*S) for v in box]
        d.rectangle((x0+2,y0+4,x1-3,y1-2),fill='#4f4939');d.line((x0+3,y1-1,x1-4,y1-1),fill='#927958')
    if wounded:
        for side in ('left','right'):
            x0,y0,x1,y1=[round(v*S) for v in body[side]]
            x=x0+max(2,(x1-x0)//3);y=y0+6
            d.polygon([(x,y+2),(x+4,y),(x+12,y+2),(x+15,y+7),(x+12,y+14),(x+6,y+12),(x+1,y+8)],fill='#a86c51')
            d.polygon([(x+2,y+3),(x+6,y+1),(x+12,y+4),(x+12,y+10),(x+7,y+10),(x+3,y+7)],fill='#74382e')
            d.line((x+5,y+4,x+10,y+7,x+6,y+8),fill='#bb7d61',width=2)
        for x,y in ((11,53),(20,53),(15,56),(49,55),(62,58),(57,53)):
            d.rectangle((x,y,x+6,y+2),fill='#743d31');d.point((x+2,y-1),fill='#9a5b42')
    if skinned:
        for side in ('left','right','front','back'):
            box=body[side];x0,y0,x1,y1=[round(v*S) for v in box]
            d.rectangle((x0+2,y0+2,x1-3,y1-3),fill='#a87b66')
            for y in range(y0+4,y1-3,5):d.line((x0+3,y,x1-4,y),fill='#875e4c')
    return im.resize((512,256),Image.Resampling.NEAREST)


def rabbit_skin():
    im=Image.new('RGBA',(64,32),'#d9d4c1');d=ImageDraw.Draw(im)
    # Small, grouped cream/grey tufts, in the vanilla rabbit net's pixel density.
    for x,y in ((3,5),(8,12),(17,3),(26,17),(35,5),(47,11),(55,4),(13,25),(39,26),(58,21)):
        d.line((x,y,x+2,y),fill='#e9e1cb');d.line((x+1,y+1,x+3,y+1),fill='#c5c4b5')
    return im.resize((512,256),Image.Resampling.NEAREST)


# 0.4.163, the House's body (owner, October 29): a reader whose own skin doesn't look human wears one of these inside the
# House, chosen from the read: three ages, three presentations and five hairstyles. Each is painted with grey skin and hair;
# its lower half marks the pixels painted from the skin (red) and the hair (green). The painter adds its shading to those
# colours, so the client recolours them exactly to the reader's tone and hair colour. All use wide arms.
BODY_REF='#808080'
BODY_AGES=('young','middle','older')
BODY_PRESENTATIONS=('plain','masc','fem')
BODY_CUTS=('short','coils','braids','long','close')
BODY_CLOTHES={
    'plain':(('tee','#56656b','#3a4450','#c9bc9f',4),('crew','#6b6a5c','#3f4446','#b7a27b',9),('knit','#6e6457','#4a4740','#bfb49a',10)),
    'masc':(('flannel','#7a4a3c','#38424c','#c9bc9f',9),('shirt','#4a5865','#303941','#c9bc9f',9),('cardigan','#5d5446','#3c3a34','#a89a78',10)),
    'fem':(('dress','#6d4f6a','#6d4f6a','#d8cdb8',4),('dress','#3f5e66','#3f5e66','#e0d4b8',9),('cardigan','#7a6a74','#4d4650','#c7b9a0',10)),
}


def body_look(age,presentation,cut,skin=BODY_REF,hair=BODY_REF):
    style,cloth,pants,accent,sleeve=BODY_CLOTHES[presentation][BODY_AGES.index(age)]
    return Look(skin,hair,cut,cloth,pants,style,accent,eyes='#4b3d33',age=BODY_AGES.index(age),sleeve=sleeve,logical=64,level_eyes=True)


def house_body(age,presentation,cut):
    base=paint(body_look(age,presentation,cut))
    by_skin=paint(body_look(age,presentation,cut,skin='#888888')).load();by_hair=paint(body_look(age,presentation,cut,hair='#888888')).load()
    out=Image.new('RGBA',(base.width,base.height*2));out.paste(base,(0,0));b=base.load();m=out.load()
    for y in range(base.height):
        for x in range(base.width):
            if b[x,y][3]==0:continue
            skin=by_skin[x,y][:3]!=b[x,y][:3];hair=by_hair[x,y][:3]!=b[x,y][:3]
            assert not(skin and hair),(age,presentation,cut,x,y)
            if skin or hair:m[x,y+base.height]=(255 if skin else 0,255 if hair else 0,0,255)
    return out


def brad_lamp():
    """Brad's lamp alone, for the glow drawn over his helmet when it is lit: black everywhere but the glass."""
    im=Image.new('RGBA',(128*S,64*S),(0,0,0,0));f=net(64,0,8,3,8)['front']
    ImageDraw.Draw(im).rectangle(((f[0]+3)*S,f[1]*S,(f[0]+5)*S-1,(f[1]+2)*S-1),fill=(255,255,255,255))
    return im


# ------------------------------------------------------------------------------------------------ 0.4.679, the variety pass
# The owner: "can you do a pass over each vignette and work to vary the npcs? Their faces, hairstyles, and even body compositions?"
# (docs/NPC_VARIETY_0_4_679.md). Every scene's people are told apart by the make of the face, the cut of the hair and the build of
# the body. What a person's own design gives them (a field set in their Look) is theirs and stays; what it leaves to the common
# make is chosen here, for each scene, so that nobody in a scene shares their face with anyone else in it and no cut is worn twice
# where another of its kind would do.

# What each build does to the body, read by the renderers from cast_builds.json: (height, shoulders, depth, limbs). Height scales
# the whole figure from the feet (from the hips when seated or lying); shoulders and depth the torso across and front to back, the
# arms set out with it; limbs the arms' and legs' thickness. The head is never scaled.
BUILDS={'':(1,1,1,1),'tall':(1.06,1,1,.97),'short':(.94,1,1,1),'broad':(1.02,1.12,1.06,1.06),'heavy':(1,1.14,1.3,1.1),
        'stocky':(.95,1.1,1.16,1.1),'thin':(1.02,.9,.84,.88),'lanky':(1.07,.92,.88,.88),'slight':(.96,.92,.9,.9)}
# The builds described in a person's own design notes.
DESCRIBED_BUILDS={'literary_collection_first':'broad','literary_collection_second':'lanky','borrasca_worker_two':'heavy','literary_fallow_otis':'heavy','literary_hollow_ghoul':'thin','literary_hollow_goblin':'slight',
                  'literary_kept_silas':'thin','literary_kept_petra':'thin','literary_kept_wendell':'thin','literary_kept_tamsin':'thin'}
# Scenes whose people were designed one by one with the owner and keep their cuts, faces and builds as they are (the Borrasca cast,
# the Ghosts set's family, the Pell house, the reader's own body, the lake's witch, the boy in the cell), save a build their own
# design notes give them.
KEPT_FACES=('borrasca_','ghosts_','literary_pell_','house_','lake_witch','caged_child','literary_lake_tess','literary_family_','uncanny_family_')
# A repeated cut gives way to the next of its own kind that the scene has not yet used: short hair stays short, long hair long.
CUT_ALTERNATIVES={'short':('part','side','quiff','buzz','mullet'),'part':('side','short','quiff'),'messy':('curls','side','short','part'),
                  'close':('buzz','quiff','part'),'receding':('bald','close','buzz'),'long':('fringe','tied','bob'),'bun':('tied','bob','fringe'),
                  'ponytail':('tied','braids','fringe'),'braids':('pigtails','ponytail','tied'),'coils':('curls',)}
CHILD_CUT_ALTERNATIVES={'short':('part','curls','side','messy','buzz','quiff'),'messy':('curls','part','side','buzz'),'part':('side','messy'),
                        'long':('pigtails','fringe','bob','braids'),'ponytail':('pigtails','braids','fringe'),'close':('buzz','part')}
# A cut that a costume or a cap covers stays as it is.
COVERED=('yarn','mop','hood','ghost','pillow','wraps','scarecrow')
COVERING_MARKS=('swim_cap','cottage_bowler','pizza_visor','movie_cap','knight')


# The children whose sheets do not say so (they are made small in the game by the actor's own size): their noses and jaws stay a
# child's, and their builds are a child's.
CHILDREN=re.compile(r'trailer_child_\d|lake_boy|literary_movie_jamie|literary_polybius_kid_|literary_family_child|seance_daughter|'
                    r'ghosts_merry|caged_child|literary_winter_|literary_costume_(danny|kaylee|owen|pip)$|literary_brother')


def is_child(name,look):
    return look.face_style in ('child','young_teen') or bool(CHILDREN.match(name))


# Sheets that are made alike on purpose and stay alike: the King's two brothers in the wood, "alike as two buttons" (0.4.643).
SAME_MAKE={'literary_king_dee':'literary_king_dum'}
# 0.4.792: people added to a scene after its others were painted, given their make after everyone else's, so that nobody already
# painted changes (Until Evening's Lonnie).
LATER={'literary_lowry_lonnie'}


# The words a person's other sheets are named by: the same person changed, hurt, dressed for another day, or seen another way.
VARIANTS={'aside','bandaged','bare','cap','changed','coat','cut','day','dead','despair','dinner','exhausted','grown','hand','leer','mangled',
          'memory','prick','robe','scowl','scream','shoes','smile','split','swim','unsure'}


def scene_of(name):
    parts=name.split('_');return '_'.join(parts[:2]) if parts[0] in ('literary','uncanny','borrasca','house') else parts[0]


def _rank(name,salt):
    import hashlib
    return int(hashlib.sha256((salt+name).encode()).hexdigest()[:8],16)


def vary_cast():
    """Gives each scene's people their own faces, cuts and builds (see above). The same person's sheets (a changed face, a dinner,
    a bandage) share the make: a person's other sheets are named for them and one of VARIANTS."""
    import itertools
    scenes={}
    for name,look in LOOKS.items():scenes.setdefault(scene_of(name),[]).append(name)
    combos=list(itertools.product(BROWS,EYESETS,NOSES,MOUTHS,JAWS))
    for scene,names in scenes.items():
        # One person's sheets: a sheet named for another and one of the words a person's own changes are named by (a dancer's
        # despair, the family changed, a day's clothes, a bandage) is that person. Anyone else is someone else, whatever they share.
        people={}
        def person(name):
            if name in SAME_MAKE:return person(SAME_MAKE[name])
            base=next((o for o in names if name.startswith(o+'_') and name[len(o)+1:] in VARIANTS),None)
            return person(base) if base else name
        for name in sorted(names):people.setdefault(person(name),[]).append(name)
        chosen=[];used_cuts=[];builds=[]
        for key,sheets in sorted(people.items(),key=lambda kv:(kv[0] in LATER,kv[0])):
            first=LOOKS[sheets[0]];child=is_child(sheets[0],first);kept=sheets[0].startswith(KEPT_FACES)
            change={'classic':True} if kept else {'varied':True}
            if not kept and all(plain_face(LOOKS[n]) for n in sheets) and not (first.brow or first.eyeset or first.nose or first.mouth or first.jaw):
                own=[c for c in combos if not child or (c[2]=='' and c[4]=='')]
                own.sort(key=lambda c:_rank(sheets[0]+repr(c),'face'))
                need=2 if child else 3
                pick=next((c for c in own if all(sum(a!=b for a,b in zip(c,o))>=need for o,ch in chosen if ch==child)),own[0])
                chosen.append((pick,child));change.update(brow=pick[0],eyeset=pick[1],nose=pick[2],mouth=pick[3],jaw=pick[4])
            cut=first.cut
            covered=bool(set(first.costume.split())&set(COVERED)) or first.mark in COVERING_MARKS
            if not kept and not covered and cut in used_cuts:
                for alt in (CHILD_CUT_ALTERNATIVES if child else CUT_ALTERNATIVES).get(cut,()):
                    if alt not in used_cuts:change['cut']=alt;cut=alt;break
            used_cuts.append(cut)
            build=next((DESCRIBED_BUILDS[n] for n in sheets if n in DESCRIBED_BUILDS),'')
            if not build and not first.build and not kept:
                options=('','slight','stocky','thin','short','heavy') if child else ('','tall','short','broad','heavy','stocky','thin','lanky','slight')
                if first.age>=2 and not child:options=('','short','stocky','heavy','thin','slight')
                ranked=sorted(options,key=lambda b:_rank(sheets[0]+b,'build'))
                build=next((b for b in ranked if b not in builds),ranked[0])
            builds.append(build or first.build)
            if build:change['build']=build
            if change:
                for n in sheets:
                    was=LOOKS[n];LOOKS[n]=replace(was,**change)
                    # The hotel's and the club's people are known by their looks (their hat shelf, their phone): a changed look is still theirs.
                    if was in HOTEL:HOTEL.append(LOOKS[n])
                    if was in [v for _,v in CLUB]:CLUB.append(('varied',LOOKS[n]))


vary_cast()


# 0.4.772, Until Evening, part 3 (docs/UNTIL_EVENING_0_4_772.md): the reader's camp thinner by stages, two more sheets each from their
# own finished look, made after the variety pass so the face and the cut stay theirs: the skin grayed a little and then more, the jaw
# hollowed (a child's jaw stays as it is), the build slighter and then thin.
for _who in ('walt','odile','benny','ro','tran','daniel'):
    _base=LOOKS[f'literary_lowry_{_who}']
    for _stage,_gray,_build in (('thinner',.1,'slight'),('thin',.2,'thin')):
        LOOKS[f'literary_lowry_{_who}_{_stage}']=replace(_base,skin='#%02x%02x%02x'%mix(_base.skin,'#a8a4a0',_gray),
            jaw=_base.jaw if _base.face_style=='child' else 'hollow',build=_build)


def cut_sheet(thin,name):
    """0.4.789, Until Evening, the camp, part 2: one of the six cut, lying on the floor: their thin sheet with a coat laid over them to the
    chin and the blood come through at its edges. The head is left as it is, so who it is stays plain. Every face of the body, the arms,
    the legs and the long coat's skirt (the sheet's sixteenths times its scale) is the coat, folds in it running down; the side faces
    darken to blood toward the back, where it has soaked from under them."""
    import random,zlib
    im=thin.copy();px=im.load();k=im.size[0]//128;rnd=random.Random(zlib.crc32(name.encode()))
    coat,fold,blood,dried=(0x4a,0x40,0x38),(0x3a,0x32,0x30),(0x5a,0x1a,0x18),(0x3e,0x14,0x12)
    def faces(u,v,w,h,d):
        return {'top':(u+d,v,w,d),'bottom':(u+d+w,v,w,d),'right':(u,v+d,d,h),'front':(u+d,v+d,w,h),'left':(u+d+w,v+d,d,h),'back':(u+2*d+w,v+d,w,h)}
    boxes=[faces(16,16,8,12,4),faces(40,16,4,12,4),faces(0,16,4,12,4),faces(32,48,4,12,4),faces(16,48,4,12,4),faces(64,28,9,17,5)]
    for box in boxes:
        for side,(u,v,w,h) in box.items():
            x0,y0,x1,y1=u*k,v*k,(u+w)*k,(v+h)*k
            folds={x0+rnd.randrange(max(1,x1-x0)) for _ in range(max(1,(x1-x0)//6))}
            for x in range(x0,x1):
                for y in range(y0,y1):
                    c=fold if x in folds or (x-1 in folds and rnd.random()<.5) else coat
                    if side in('right','left'):
                        # Toward the back (the right face's left edge, the left face's right edge), soaked through.
                        f=(x1-1-x)/max(1,x1-x0-1) if side=='right' else (x-x0)/max(1,x1-x0-1)
                        if f+rnd.uniform(-.15,.15)>.45:c=blood if rnd.random()<.8 else dried
                    elif side=='back':c=dried if rnd.random()<.7 else blood
                    elif side=='front' and (x-x0<k or x1-1-x<k) and rnd.random()<.55:c=blood
                    n=rnd.randint(-5,5);px[x,y]=(max(0,min(255,c[0]+n)),max(0,min(255,c[1]+n)),max(0,min(255,c[2]+n)),255)
    return im


def linen_figure(base):
    """0.4.814, Off Season: the thing in the spare bed, wrapped head to foot in crumpled, yellowed linen, and its face a face of
    crumpled linen: no eyes, only the hollows where the cloth is pulled in. Every base face is the linen; every outer layer is bare."""
    import random
    im=Image.new('RGBA',base.size,(0,0,0,0));px=im.load();k=im.size[0]//128;rnd=random.Random(81420)
    linen,fold,deep=(0xd8,0xd0,0xb8),(0xb4,0xaa,0x90),(0x7a,0x70,0x5e)
    def faces(u,v,w,h,d):
        return {'top':(u+d,v,w,d),'bottom':(u+d+w,v,w,d),'right':(u,v+d,d,h),'front':(u+d,v+d,w,h),'left':(u+d+w,v+d,d,h),'back':(u+2*d+w,v+d,w,h)}
    boxes=[faces(0,0,8,8,8),faces(16,16,8,12,4),faces(40,16,4,12,4),faces(32,48,4,12,4),faces(0,16,4,12,4),faces(16,48,4,12,4),faces(64,28,9,17,5)]
    for box in boxes:
        for side,(u,v,w,h) in box.items():
            x0,y0,x1,y1=u*k,v*k,(u+w)*k,(v+h)*k
            # The wraps run round the limbs and body in slanting bands; between them the linen is pulled into folds.
            off=rnd.randrange(6)
            for x in range(x0,x1):
                for y in range(y0,y1):
                    band=(y-y0+(x-x0)//2+off)%7
                    c=fold if band==0 else linen
                    if band==1 and rnd.random()<.4:c=fold
                    n=rnd.randint(-6,6);px[x,y]=(c[0]+n,c[1]+n,c[2]+n,255)
    # The face: the linen pulled into two hollows where eyes would be and a long one where a mouth would be, creased round them.
    u,v=8*k,8*k
    for cx,cy,rx,ry in ((2.5,3.5,1.6,1.1),(5.5,3.5,1.6,1.1),(4,6.2,2.2,.8)):
        for x in range(u,u+8*k):
            for y in range(v,v+8*k):
                fx,fy=(x-u)/k,(y-v)/k;d=((fx-cx)/rx)**2+((fy-cy)/ry)**2
                if d<1:c=deep if d<.45 else fold;n=rnd.randint(-4,4);px[x,y]=(c[0]+n,c[1]+n,c[2]+n,255)
    return im


def crayon_figure(base):
    """He Did It: Bea's drawing of her friend, brought to life. Flat dark-blue crayon over paper: the wax laid on in slanting strokes
    with the paper's white showing through in specks, the outline scribbled round every face in a darker blue and on past it on the
    outer layer. The face is only two black dots for eyes and a wide red crayon smile: no nose, no ears. The hands are five long
    crayon lines down from each wrist."""
    import random
    im=Image.new('RGBA',base.size,(0,0,0,0));px=im.load();k=im.size[0]//128;rnd=random.Random(12131)
    blue,wax,line,paper=(0x2c,0x3e,0x8e),(0x3a,0x52,0xa8),(0x16,0x1c,0x4e),(0xee,0xea,0xdc)
    def faces(u,v,w,h,d):
        return {'top':(u+d,v,w,d),'bottom':(u+d+w,v,w,d),'right':(u,v+d,d,h),'front':(u+d,v+d,w,h),'left':(u+d+w,v+d,d,h),'back':(u+2*d+w,v+d,w,h)}
    def put(x,y,c,n=5):
        n=rnd.randint(-n,n);px[x,y]=(max(0,min(255,c[0]+n)),max(0,min(255,c[1]+n)),max(0,min(255,c[2]+n)),255)
    arms=[faces(40,16,4,12,4),faces(32,48,4,12,4)]
    boxes=[faces(0,0,8,8,8),faces(16,16,8,12,4),faces(0,16,4,12,4),faces(16,48,4,12,4),faces(64,28,9,17,5)]+arms
    for box in boxes:
        for side,(u,v,w,h) in box.items():
            x0,y0,x1,y1=u*k,v*k,(u+w)*k,(v+h)*k
            # The wax goes on in slanting strokes, one way: each stroke a little heavier or lighter, the paper left in specks between.
            off=rnd.randrange(5)
            for x in range(x0,x1):
                for y in range(y0,y1):
                    band=(x-x0+(y-y0)+off)%5
                    c=wax if band==0 else blue
                    if rnd.random()<(.12 if band==4 else .03):c=paper
                    put(x,y,c)
            # The outline, gone round each face in the darker blue: two pixels deep, wavering, and here and there a stroke run on in.
            for x in range(x0,x1):
                for y in range(y0,y1):
                    edge=min(x-x0,x1-1-x,y-y0,y1-1-y)
                    if edge==0 or (edge==1 and rnd.random()<.55):put(x,y,line,4)
            for _ in range(max(1,(w+h)//4)):
                if (u,v)==(8,8):break  # the face keeps clear of stray strokes, so nothing reads as a nose
                x=rnd.randrange(x0,x1);y=rnd.randrange(y0,y1);dx,dy=rnd.choice(((1,1),(1,-1),(1,0),(0,1)))
                for i in range(rnd.randint(3,6)):
                    if x0<=x+i*dx<x1 and y0<=y+i*dy<y1:put(x+i*dx,y+i*dy,line,4)
    # The hands: from the wrist down, five long crayon lines on the paper, front and back; the sides carry the outer fingers on.
    for box in arms:
        for side in ('front','back','left','right','bottom'):
            u,v,w,h=box[side];x0,y0,x1,y1=u*k,v*k,(u+w)*k,(v+h)*k
            top=y0 if side=='bottom' else y1-4*k
            for x in range(x0,x1):
                for y in range(top,y1):put(x,y,paper,3)
            if side=='bottom':
                for x,y in ((x0+2,y0+2),(x0+5,y0+5),(x0+8,y0+8),(x0+11,y0+11),(x0+13,y0+13)):
                    if x<x1 and y<y1:put(x,y,line,3);put(min(x+1,x1-1),y,line,3)
                continue
            for x in range(x0,x1):put(x,top,line,3);put(x,top+1,line if rnd.random()<.6 else blue,3)
            cols=(1,4,7,10,13) if side in ('front','back') else (7,)
            for i,c in enumerate(cols):
                if c>=x1-x0:continue
                length=4*k-2-(i%2)-rnd.randrange(2)
                for y in range(top+2,top+2+length):
                    put(x0+c,y,line,3)
                    if c+1<x1-x0:put(x0+c+1,y,line if rnd.random()<.6 else blue,4)
    # The face: two round black dots for eyes, and a wide red crayon smile curving up nearly to the sides of the head.
    u,v=8*k,8*k
    for cx,cy in ((2.4,3.2),(5.6,3.2)):
        for x in range(u,u+8*k):
            for y in range(v,v+8*k):
                fx,fy=(x-u+.5)/k,(y-v+.5)/k
                if (fx-cx)**2+(fy-cy)**2<.36:put(x,y,(0x14,0x12,0x16),3)
    red,deep=(0xd0,0x2c,0x2a),(0xa0,0x1c,0x1e)
    for i in range(0,60):
        fx=1.0+6.0*i/59;fy=5.2+1.3*(1-((fx-4)/3)**2)
        for t in range(-1,2):
            x=u+round(fx*k);y=v+round(fy*k)+t
            if rnd.random()<.9:put(x,y,deep if t==1 else red,6)
    # The outer layer: the outline scribbled on past the edges, a stroke here and there standing proud of each face's border.
    for box in (faces(32,0,8,8,8),faces(16,32,8,12,4),faces(40,32,4,12,4),faces(48,48,4,12,4),faces(0,32,4,12,4),faces(0,48,4,12,4)):
        for side,(u,v,w,h) in box.items():
            if side in ('top','bottom'):continue
            x0,y0,x1,y1=u*k,v*k,(u+w)*k,(v+h)*k
            for x in range(x0,x1):
                for y in range(y0,y1):
                    edge=min(x-x0,x1-1-x)
                    if edge==0 and rnd.random()<.45:put(x,y,line,4)
    return im


def builds_json():
    """cast_builds.json: each painted sheet whose person is not of the common build, by its texture's name."""
    rows={name:dict(zip(('height','shoulders','depth','limbs'),BUILDS[look.build])) for name,look in sorted(LOOKS.items()) if look.build}
    return json.dumps(rows,indent=1,sort_keys=True)+'\n'


def main():
    parser=argparse.ArgumentParser();parser.add_argument('--check',action='store_true');args=parser.parse_args()
    paintings={name:paint(look) for name,look in LOOKS.items()}
    # 0.4.789, Until Evening, the camp, part 2: the six, cut, from their thin sheets.
    for who in ('walt','odile','benny','ro','tran','daniel'):paintings[f'literary_lowry_{who}_cut']=cut_sheet(paintings[f'literary_lowry_{who}_thin'],who)
    paintings['literary_offseason_linen']=linen_figure(paintings['literary_offseason_landlady'])
    paintings['literary_hedidit_friend']=crayon_figure(paintings['literary_hedidit_bea'])
    from draw_backseat_stowaway import paint as stowaway
    paintings['backseat_stowaway']=stowaway()
    # 0.4.171: the tunnel's stooping giant has her own painter (wet hair, butcher paper, no wound); her neck keeps its opaque net.
    from draw_tunnel_woman import paint as tunnel_woman
    paintings['uncanny_bent_neck']=tunnel_woman()
    # 0.4.585 (owner: "improve the texture of the boy before he transforms, too"): the boy in the cell has his own painter as well.
    from draw_caged_boy import paint as caged_boy
    paintings['caged_child']=caged_boy()
    # 0.4.656 (the owner: "Can you improve the texture for the ghost girl from hide and clap?"): the girl from the wardrobe too.
    from draw_clap_girl import paint as clap_girl
    paintings['clap_ghost_girl']=clap_girl()
    paintings['minotaur_materials']=material_sheet(256,256)
    paintings['finale_materials']=material_sheet(256,512)
    for name,wound,skinned in [('literary_elk',False,False),('literary_elk_wounded',True,False),('literary_elk_carcass',True,False),('literary_elk_carcass_skinned',True,True)]:paintings[name]=elk_skin(wound,skinned)
    paintings['literary_snow_rabbit']=rabbit_skin()
    paintings['literary_pitt_brad_lamp']=brad_lamp()
    # Historical alternate DJ sheet remains valid for resource packs, but production uses the proper head net.
    paintings['nightclub_dj_head0490']=paint(LOOKS['nightclub_dj'])
    for age in BODY_AGES:
        for presentation in BODY_PRESENTATIONS:
            for cut in BODY_CUTS:paintings[f'house_body/{age}_{presentation}_{cut}']=house_body(age,presentation,cut)
    # 0.4.826: a sheet made for a change shows one: Callum's with his shoes on was his barefoot one over again. The dead elk is the
    # wounded one, lying down.
    pictures={}
    for name,im in paintings.items():pictures.setdefault((im.size,im.tobytes()),[]).append(name)
    twice=[names for names in pictures.values() if len(names)>1 and set(names) not in ({'nightclub_dj','nightclub_dj_head0490'},{'literary_elk_wounded','literary_elk_carcass'})]
    assert not twice,('Two sheets are one picture',twice)
    (OUT/'house_body').mkdir(exist_ok=True)
    for name,im in paintings.items():
        path=OUT/(name+'.png')
        if args.check:
            with Image.open(path) as saved:
                assert saved.size==im.size and saved.convert('RGBA').tobytes()==im.tobytes(),name
        else:im.save(path,optimize=True)
    # 0.4.679: the builds, read by the renderers (client.CastBuilds).
    builds=OUT.parents[1]/'cast_builds.json'
    if args.check:assert builds.read_text()==builds_json(),'cast_builds.json differs from the builds the painter gives'
    else:builds.write_text(builds_json())
    print(f'{"Verified" if args.check else "Painted"} {len(paintings)} face-fitted character sheets, including Drisking and the recent human cast, and {builds_json().count(chr(34)+"height")} builds.')


if __name__=='__main__':main()

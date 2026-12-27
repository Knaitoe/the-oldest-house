"""The jointed-paw atlas and the envelope from the mill. No existing skin is replaced.

What else it drew is drawn elsewhere: block camp_decor's walls and floors by tools/draw_camp_boards.py since 0.4.828, what hangs on its walls by
tools/draw_camp_decor.py since 0.4.843, its iron beds and the cottage's chessboard by tools/draw_cot_and_chessboard.py since 0.4.846."""
from pathlib import Path
import json, random
import flicker
from PIL import Image, ImageDraw

ROOT=Path(__file__).resolve().parents[1]
A=ROOT/'src/main/resources/assets/the_oldest_house'

# Jointed-paw UV atlas: opaque native cube faces, dry creases and lighter tendons.
im=Image.new('RGBA',(64,32));d=ImageDraw.Draw(im);r=random.Random(483)
for y in range(32):
    for x in range(64):
        n=r.randint(-9,9);im.putpixel((x,y),(122+n,96+n,65+n,255))
for x in (2,8,14,26,31):d.line((x,0,x+1,28),fill='#a89470');d.line((x+2,0,x+2,28),fill='#554533')
for box in ((1,3,18,7),(2,9,19,10),(0,16,7,17),(12,16,19,17),(24,16,31,17)):d.rectangle(box,outline='#4e3d2d')
for x in (1,5,13,17,25,29):d.point((x,15),fill='#dac397')
im.save(A/'textures/entity/paw_clutch.png',optimize=True)
im=Image.new('RGBA',(16,16),(0,0,0,0));d=ImageDraw.Draw(im);d.rectangle((1,4,14,12),fill='#d5ccac',outline='#8a7c5d');d.line((2,5,7,9,13,5),fill='#a69873');d.rectangle((7,8,9,10),fill='#875647');im.save(A/'textures/item/mill_letter.png',optimize=True)
(A/'models/item/mill_letter.json').write_text(flicker.dumps({'parent':'minecraft:item/generated','textures':{'layer0':'the_oldest_house:item/mill_letter'}})+'\n')
p=A/'lang/en_us.json';lang=json.loads(p.read_text());lang['block.the_oldest_house.camp_decor']='Camp furnishing';lang['item.the_oldest_house.mill_letter']='Envelope from the mill';p.write_text(flicker.dumps(lang,indent=2,ensure_ascii=False)+'\n')
print('Jointed paw and readable envelope art')

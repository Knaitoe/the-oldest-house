#!/usr/bin/env python3
"""Twelve unsent letters: the House's paper helpers and packaged bitmap hands.

Art only. Reproduce with --preview; compare decoded pixels with --check --preview.
"""
import argparse
import json
import random
from pathlib import Path
from PIL import Image, ImageDraw
from draw_found_notes import ASSETS, font, write
import draw_horror_art as paper

ROOT = Path(__file__).resolve().parents[1]
ART = ROOT / 'art/unsent_letters'


def rabbit(im, x, y):
    rows = [
        '..xx..xx......', '..xx..xx......', '..xx..xx......',
        '..xx..xx......', '...xxxx.......', '..xxxxxx......',
        '..xkxxkx......', '...xxxx.......', '....xx........',
        '...xxxxx......', '..xxxxxxx.....', '..xxxxxxxx....',
        '...xxxxxxxw...', '..xxxxxxxx....', '..xxx..xxx....',
    ]
    colors = {'x':'#a69c89', 'k':'#5f5752', 'w':'#ddd4bf'}
    for dy,row in enumerate(rows):
        for dx,c in enumerate(row):
            if c in colors:
                ImageDraw.Draw(im).rectangle((x+dx*2,y+dy*2,x+dx*2+1,y+dy*2+1),fill=colors[c])


def draw(note, index):
    im = Image.new('RGBA', (256,256))
    d = ImageDraw.Draw(im)
    stock = note.get('stock','#eee6d5')
    d.rectangle((16,12,240,244),fill=stock)
    rnd = random.Random(1207120+index)
    for _ in range(35):
        x,y = rnd.randint(18,238),rnd.choice((14,15,241,242))
        d.line((x,y,min(x+2,239),y),fill=note.get('edge','#d4c8af'))
    kind = note['kind']
    start = 29
    if kind in ('folded','keys','saturday','therapy'):
        d.line((18,126,238,126),fill='#d9cfba')
        d.line((18,127,238,127),fill='#f4ecdc')
    if kind == 'folded':
        # An unaddressed envelope, tucked behind the letter's bottom corner.
        d.rectangle((158,218,237,239),fill='#ddd0b5')
        d.line((158,218,197,232,237,218),fill='#bdae92')
    if kind == 'therapy':
        font('print').line(im,'UNSENT LETTER / EXERCISE',29,25,'#7d8580')
        d.line((28,39,228,39),fill='#bdc5bd')
        start = 49
    if kind == 'hotel':
        font('print').line(im,'THE WESTGATE',89,25,'#7e7865')
        font('print').line(im,'ROOMS / DINING',87,36,'#9f9782')
        d.line((28,49,228,49),fill='#c9bfa8')
        start = 59
    if kind == 'child':
        for y in range(43,239,11):
            d.line((20,y,236,y),fill='#c8d0ce')
        d.line((32,15,32,240),fill='#d4a89c')
        start = 28
    if kind == 'keys':
        # A small rust imprint beside the fold, out of the writing area.
        d.ellipse((209,218,222,231),outline='#b5a080')
        d.line((220,228,232,239),fill='#b5a080')
    if kind == 'gratitude':
        title='THREE THINGS I AM GRATEFUL FOR'
        font('print').line(im,title,28,25,'#7c8278')
        d.line((26,29,220,28),fill='#535c66')
        for y in (51,62,73):
            d.line((25,y,231,y),fill='#e0d9c6')
        start=49
    if kind == 'birthday':
        d.rectangle((20,16,236,240),outline='#c6a1a0')
        rabbit(im,194,22)
        font('print').line(im,'FOR YOUR BIRTHDAY',30,30,'#9d6a72')
        start=63
    if kind == 'photo':
        # The reverse of a print; handwriting and the attached sheet are kept legible.
        d.rectangle((19,15,237,241),outline='#c7c4b7')
        font('print').line(im,'COPY / 6 X 4',153,224,'#b6b3a8')
    if kind == 'nice_day':
        d.rectangle((20,16,236,240),outline='#c0c9ba')
        font('print').line(im,'FOR YOU',104,26,'#82927e')
        start=49
    if kind == 'receipt':
        d.line((18,126,238,126),fill='#d9cfba')
        # Folded receipt: no invented prices to compete with the remembered count.
        d.rectangle((131,201,229,238),fill='#e3e0ce')
        for y in range(203,237,4):
            d.rectangle((130,y,132,y+1),fill=stock)
        font('print').line(im,'SANDWICH  X 2',140,209,'#797970')
        d.line((139,221,221,221),fill='#b7b5a6')
        font('print').line(im,'CUSTOMER COPY',140,228,'#8e8b7f')
    if kind == 'needed':
        font('print').line(im,'WHAT I NEEDED FROM YOU',30,25,'#7a827c')
        d.line((29,39,228,39),fill='#c3c8bf')
        start=49
    group={'at':[38 if kind=='child' else 29,start], 'width':188 if kind=='child' else 200,
           'hand':note['hand'],'ink':note['ink'],'leading':note.get('leading',11),'text':note['text']}
    bottom=write(im,group)
    limit=note.get('text_limit',240)
    assert bottom<=limit,(note['id'],bottom,limit)
    return im


def small(note,index):
    im=paper.listing().copy()
    d=ImageDraw.Draw(im)
    ink=note['ink']
    for y in (2,5,8,11):
        d.line((3,y,12-(y%3),y),fill=ink)
    if note['kind'] in ('therapy','needed','gratitude'):
        d.rectangle((1,0,14,2),fill='#c5cdc1')
    if note['kind']=='gratitude':
        d.line((2,2,13,1),fill=ink)
    if note['kind']=='birthday':
        d.rectangle((0,0,15,15),outline='#bd8d93')
        d.rectangle((11,10,13,13),fill='#a69c89')
    if note['kind']=='receipt':
        d.rectangle((9,10,14,15),fill='#d5d3bf')
        d.line((10,12,13,12),fill='#797970')
    if note['kind']=='folded':
        d.line((2,13,8,15,13,13),fill='#bdae92')
    if note['kind']=='photo':
        d.rectangle((0,0,15,15),outline='#c7c4b7')
    return im


def previews(notes,sheets):
    out={}
    # Four papers per sheet, large enough to read without a separate transcription.
    for batch in range(3):
        board=Image.new('RGBA',(1072,1156),'#272b2c')
        for i,note in enumerate(notes[batch*4:batch*4+4]):
            x,y=16+(i%2)*528,20+(i//2)*568
            board.alpha_composite(sheets[note['id']].resize((512,512),Image.Resampling.NEAREST),(x,y))
            caption=Image.new('RGBA',(256,20))
            font('print').line(caption,f"{batch*4+i+1:02d} / "+note['label'].upper(),16,12,'#ded9c8')
            board.alpha_composite(caption.resize((512,40),Image.Resampling.NEAREST),(x,y+510))
        out[ART/f'review_0{batch+1}.png']=board.convert('RGB')
    return out


def main():
    p=argparse.ArgumentParser()
    p.add_argument('--preview',action='store_true')
    p.add_argument('--check',action='store_true')
    args=p.parse_args()
    notes=json.loads((ART/'letters.json').read_text())
    assert len(notes)==12 and len({n['id'] for n in notes})==12
    sheets={n['id']:draw(n,i) for i,n in enumerate(notes)}
    outputs={}
    for i,n in enumerate(notes):
        outputs[ASSETS/f"textures/gui/unsent_letters/{n['id']}.png"]=sheets[n['id']]
        outputs[ASSETS/f"textures/block/unsent_letters/{n['id']}.png"]=small(n,i)
    if args.preview:
        outputs.update(previews(notes,sheets))
    for path,expected in outputs.items():
        if args.check:
            with Image.open(path) as actual:
                assert actual.mode==expected.mode and actual.size==expected.size and actual.tobytes()==expected.tobytes(),path
        else:
            path.parent.mkdir(parents=True,exist_ok=True)
            expected.save(path,optimize=True)
    print(('Verified' if args.check else 'Drew')+f' twelve letters, {len(outputs)} images; all text fits.')


if __name__=='__main__':
    main()

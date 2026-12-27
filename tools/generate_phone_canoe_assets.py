#!/usr/bin/env python3
"""Three original mono lake recordings and the lake phone's name; no licensed footage or audio.

0.4.846: the phone itself is drawn by tools/draw_first_items.py, at sixteen pixels."""
import json
import numpy as np
from generate_indian_lake_assets import ASSETS, ogg

def main():
    rate=24000;rng=np.random.default_rng(415)
    t=np.arange(3*rate)/rate
    waves=np.convolve(rng.normal(0,.25,len(t)),np.ones(37)/37,mode='same')*(.6+.35*np.sin(t*3.2)**2)
    for start in (.3,1.2,2.1):
        dt=np.maximum(0,t-start);waves+=np.where(t>=start,np.sin(dt*460)*np.exp(-dt*22)*.14,0)
    waves*=np.minimum(1,t/.12)*np.minimum(1,(3-t)/.4)
    ogg('phone_door',waves*.8)
    # Wood tipping, followed by a close splash and water against a small floating lens.
    knock=np.sin(2*np.pi*93*t)*np.exp(-t*18)*.24
    splash=np.convolve(rng.normal(0,.24,len(t)),np.ones(5)/5,mode='same')*np.exp(-np.maximum(0,t-.17)*7)*(t>=.17)
    ogg('phone_water',waves*.45+knock+splash)
    t=np.arange(rate//2)/rate;beep=np.sin(2*np.pi*920*t)*np.exp(-t*18)*.12
    ogg('phone_record',beep)
    path=ASSETS/'sounds.json';sounds=json.loads(path.read_text())
    for key,file,subtitle in [('leak.phone_canoe','phone_door','canoe_door'),('vignette.phone_water','phone_water','phone_water'),('vignette.phone_record','phone_record','phone_record')]:
        sounds[key]={'sounds':[{'name':f'the_oldest_house:indian_lake/{file}','attenuation_distance':18}],'subtitle':f'subtitles.the_oldest_house.{subtitle}'}
    path.write_text(json.dumps(sounds,indent=2)+'\n')
    path=ASSETS/'lang/en_us.json';lang=json.loads(path.read_text());lang.update({'item.the_oldest_house.lake_phone':'Lake phone','subtitles.the_oldest_house.canoe_door':'Water against a wooden hull','subtitles.the_oldest_house.phone_water':'Something falls into the water','subtitles.the_oldest_house.phone_record':'Recording begins'})
    path.write_text(json.dumps(lang,indent=2)+'\n')
    print('Generated three original mono recordings.')

if __name__=='__main__':main()

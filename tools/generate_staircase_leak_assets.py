"""The five quiet cues of the rooms off the great staircase (0.4.49), and the states and names of the household's pieces in them.

Since 0.4.847 the pieces themselves are drawn by tools/draw_staircase_kitchen.py, draw_staircase_linen.py, draw_staircase_rooms.py and
draw_staircase_road_and_camp.py. This tool shows each of them and asks that no kind is left without one.
"""
from pathlib import Path
import json, math, random, re, struct, subprocess, tempfile, wave
import flicker

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / 'src/main/resources/assets/the_oldest_house'
PROPS = ROOT / 'src/main/java/io/github/knaitoe/theoldesthouse/labyrinth/StaircaseLeakProps.java'
MOD = 'the_oldest_house'
TURNS = {'north': 0, 'east': 90, 'south': 180, 'west': 270}
SOCKS = dict(blue='Blue', ochre='Ochre', grey='Gray', green='Green', red='Red', single='Unmatched')

def write(path, value):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(flicker.dumps(value, indent=2) + '\n')

def kinds():
    """What StaircaseLeakProps.Kind names, in its order."""
    text = PROPS.read_text(); start = text.index('enum Kind implements StringRepresentable {')
    return [k.lower() for k in re.findall(r'[A-Z][A-Z_]+', re.sub(r'//[^\n]*', '', text[start:text.index(';', start)]).split('{', 1)[1])]

def files():
    """The states of the pieces and of the paper on the walls."""
    return {'blockstates/leak_prop.json': {'variants': {f'kind={kind},facing={facing}': {'model': f'{MOD}:block/leak/{kind}', 'y': turn}
                                                        for kind in kinds() for facing, turn in TURNS.items()}},
            'blockstates/leak_wallpaper.json': {'variants': {'': {'model': MOD+':block/leak_wallpaper'}}},
            'models/block/leak_wallpaper.json': {'parent': 'minecraft:block/cube_all', 'textures': {'all': MOD+':block/leak_wallpaper'}}}

def names():
    return {'block.the_oldest_house.leak_wallpaper': 'Faded Leaf Wallpaper', 'block.the_oldest_house.leak_prop': 'A Household Object',
            'entity.the_oldest_house.staircase_reader': 'Reader', 'item.the_oldest_house.leak_reading_sheet': 'A Loose Sheet',
            **{'item.the_oldest_house.leak_sock_'+sock: name+' Sock' for sock, name in SOCKS.items()}}

def check():
    """The cues are encoded fresh each run, so they are not compared."""
    lang = json.loads((ASSETS/'lang/en_us.json').read_text())
    for name, value in files().items():
        assert json.loads((ASSETS/name).read_text()) == value, name
    for key, name in names().items():
        assert lang.get(key) == name, key
    without = [k for k in kinds() if not (ASSETS/f'models/block/leak/{k}.json').is_file()]
    assert not without, ('kinds without a piece', without)
    print(f'Verified the states and names of {len(kinds())} household pieces off the great staircase.')

def generate():
    for name, value in files().items():
        write(ASSETS/name, value)
    lang_path = ASSETS/'lang/en_us.json'
    lang = json.loads(lang_path.read_text()); lang.update(names())
    lang_path.write_text(flicker.dumps(lang, indent=2, ensure_ascii=False) + '\n')
    sounds_path = ASSETS/'sounds.json'
    sounds = json.loads(sounds_path.read_text())
    rng, rate = random.Random(449), 22050
    with tempfile.TemporaryDirectory() as tmp:
        for name, seconds in [('drip',.65),('clock',.18),('rain',4.4),('radio',5.2),('bag',.7)]:
            samples, previous = [], 0
            for i in range(int(rate*seconds)):
                t = i/rate
                noise = rng.uniform(-1,1)
                if name=='drip': v=.28*math.sin(2*math.pi*(850*t+420*t*t))*math.exp(-t*14)
                elif name=='clock': v=(noise*.25+math.sin(t*6500)*.1)*math.exp(-t*55)
                elif name=='rain':
                    previous=.94*previous+.06*noise;v=.24*previous*min(1,t/.3,(seconds-t)/.5)
                elif name=='radio': v=(.08*math.sin(2*math.pi*196*t)+.05*math.sin(2*math.pi*293*t)+.07*noise)*min(1,t/.2,(seconds-t)/.6)
                else: v=.16*noise*(math.sin(t*14)**2)*min(1,t/.08,(seconds-t)/.15)
                samples.append(struct.pack('<h',int(max(-1,min(1,v))*32767)))
            wav = Path(tmp)/f'{name}.wav'
            with wave.open(str(wav),'wb') as out:
                out.setnchannels(1);out.setsampwidth(2);out.setframerate(rate);out.writeframes(b''.join(samples))
            target = ASSETS/f'sounds/leak/{name}.ogg';target.parent.mkdir(parents=True,exist_ok=True)
            subprocess.run(['ffmpeg','-y','-loglevel','error','-i',str(wav),'-c:a','libvorbis','-q:a','2',str(target)],check=True)
            # Keep each cue's subtitle (and anything else already set on it); only its sound file is written here.
            sounds['leak.'+name] = {**sounds.get('leak.'+name, {}), 'sounds':[MOD+':leak/'+name]}
    write(sounds_path, sounds)
    print('Five cues, the states and the names written.')

if __name__ == '__main__':
    import sys
    check() if '--check' in sys.argv else generate()

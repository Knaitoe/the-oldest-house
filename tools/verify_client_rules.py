#!/usr/bin/env python3
"""0.4.826: rules for what the mod does on a reader's own screen and speakers, read from the sources, because no server test can.

1. Words. A reader drawn as somebody else (Tilly at the Pell house, the diver's partner at the lake) is drawn by StandInLook.draw, which
   puts the words they say aloud over the figure. A handler that refuses a reader's own body and draws no words either leaves them
   silent, so it has to be one that means to hide them (HIDDEN, each with its reason).
2. Hands. Whoever moves the camera away from the reader hides their first-person hand as well: the game draws it over any view that is
   first person, wherever the camera is.
3. Loops. A sound that goes on for as long as something does is a KeptLoop, and whoever keeps it asks whether it is lost. The game drops
   every sound without a word when the sound device or the resource packs change, and a loop that only remembers having been started is
   silent from then on.
4. Fills. A picture made of many small fills goes to the screen as one, through Cells.draw. By itself each fill is a drawing of its own:
   a screen of static was some twenty thousand of them a frame.
5. Turn (0.4.827). The game puts the camera's turn on the shared matrix only when it comes to the people, after the solid and the cut-out
   blocks. A thing drawn through the shared buffers before that keeps its place on the screen and not in the world, wherever the reader
   looks: draw it at AFTER_ENTITIES or later, or put the turn there first (HouseReadReflection does).
"""
import pathlib
import re
import sys

CLIENT = pathlib.Path(__file__).resolve().parent.parent / 'src' / 'main' / 'java' / 'io' / 'github' / 'knaitoe' / 'theoldesthouse' / 'client'
QUIET = re.compile(r'"""(?:\\.|[^\\])*?"""|"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])+\'|//[^\n]*|/\*.*?\*/', re.S)

# Handlers that take a reader's own body away and mean to: there is nobody to see speaking.
HIDDEN = {
    'GhostsTakeClient': 'the frozen shot of the leap, kept clear of the reader who took it',
    'LakePhoneClient': 'the reader who holds the phone, seen from inside it',
    'LowrySnowClient': 'a reader lost to sight in the blizzard',
    'SeanceView': 'the empty room the medium sees',
    'StateRouteClient': 'the reader who has just been struck, whose body lies in the road instead',
}
# Classes that move the camera away and hide the hand in some other way.
HANDLESS = {
    'StateRouteClient': 'the shot is held with the interface hidden, and the hand with it',
}
# Classes that only get something ready at an early stage, and draw it once the turn is there.
READYING = {
    'FurnitureSlideClient': 'the moved piece is built before the frame is compiled, and drawn after the people',
    'HouseDoorSwingClient': 'the door leaf, the same',
}
EARLY = ('AFTER_SKY', 'AFTER_SOLID_BLOCKS', 'AFTER_CUTOUT_MIPPED_BLOCKS_BLOCKS', 'AFTER_CUTOUT_BLOCKS')
# How many times a loop may send a fill by itself, and what a list of things to draw is taken to hold: a few replies, a few people.
FEW, LIST = 12, 6


def code(path):
    """A source with its words and remarks blanked and its lines kept."""
    return QUIET.sub(lambda m: re.sub(r'[^\n]', ' ', m.group()), path.read_text(encoding='utf-8'))


def close(text, at):
    """Where the bracket that opens at `at` closes."""
    pair = {'(': ')', '{': '}', '[': ']'}
    stack = []
    for i in range(at, len(text)):
        c = text[i]
        if c in pair:
            stack.append(pair[c])
        elif c in ')}]':
            if not stack or stack.pop() != c:
                return len(text)
            if not stack:
                return i
    return len(text)


def statement(text, at):
    """The end of the statement that begins at `at`: a block, or everything up to its semicolon, a loop or a condition with its body."""
    while at < len(text) and text[at].isspace():
        at += 1
    if text.startswith('{', at):
        return close(text, at) + 1
    head = re.compile(r'(?:for|while|if|synchronized|switch)\s*\(').match(text, at)
    if head:
        end = statement(text, close(text, head.end() - 1) + 1)
        other = re.compile(r'\s*else\b').match(text, end)
        return statement(text, other.end()) if other and head.group().startswith('if') else end
    depth = 0
    for i in range(at, len(text)):
        c = text[i]
        if c in '({[':
            depth += 1
        elif c in ')}]':
            depth -= 1
            if depth < 0:
                return i
        elif c == ';' and depth == 0:
            return i + 1
    return len(text)


def loops(text):
    """Every loop as (where it begins, its head, where its body begins and ends)."""
    for m in re.finditer(r'\b(?:for|while)\s*\(', text):
        end = close(text, m.end() - 1)
        yield m.start(), text[m.end():end], end + 1, statement(text, end + 1)


def methods(text):
    """Every method that is handed the game's drawing hand: its name, and where its body begins and ends."""
    for m in re.finditer(r'\b(\w+)\s*\(([^(){};]*\bGuiGraphics\s+\w+[^(){};]*)\)\s*\{', text):
        yield m.group(1), m.end() - 1, close(text, m.end() - 1)


def split(text):
    """The parts of a list, at the commas outside every bracket."""
    parts, depth, last = [], 0, 0
    for i, c in enumerate(text):
        depth += (c in '([{') - (c in ')]}')
        if c == ',' and depth == 0:
            parts.append(text[last:i])
            last = i + 1
    return parts + [text[last:]]


def rounds(head, text):
    """How many times a loop goes round, as far as its head says: a number it is told or a constant names, as many as a list written out in
    it has, a handful for any other list, no end for the rest."""
    named = lambda v: v if re.fullmatch(r'-?\d+', v) else next(iter(re.findall(r'\b' + v + r'\s*=\s*(-?\d+)\s*[,;]', text)), None) if re.fullmatch(r'[A-Z][A-Z_\d]*', v) else None
    m = re.fullmatch(r'\s*(?:int|var)\s+(\w+)\s*=\s*(-?\w+)\s*;\s*\1\s*(<=?)\s*(\w+)\s*;\s*(?:\1\s*\+\+|\+\+\s*\1|\1\s*\+=\s*(\d+))\s*', head)
    if m and named(m.group(2)) and named(m.group(4)):
        first, last, step = int(named(m.group(2))), int(named(m.group(4))) + (m.group(3) == '<='), int(m.group(5) or 1)
        return max(0, (last - first + step - 1) // step)
    m = re.match(r'[^:;?]*:\s*new\s+\w+(?:\[\])+\s*\{', head)
    if m:
        return len(split(head[m.end():close(head, m.end() - 1)]))
    return LIST if re.search(r'^[^;?]*:|<\s*[\w.()]+\.(?:size\(\)|length)\s*;|=\s*[\w.()]+\.(?:size\(\)|length)\s*-\s*1\s*;', head) else float('inf')


def words(sources):
    for name, text in sources.items():
        for m in re.finditer(r'\bRenderPlayerEvent\.Pre\s+(\w+)\s*\)\s*\{', text):
            body = text[m.end() - 1:close(text, m.end() - 1)]
            if re.search(r'\b' + m.group(1) + r'\.setCanceled\s*\(\s*true', body) and name not in HIDDEN and not re.search(r'\b(?:StandInLook|SpokenClient)\.draw\s*\(', body):
                yield name, text, m.start(), "refuses a reader's own body, and what they say aloud with it: draw the stand-in with StandInLook.draw"
    stand = sources.get('StandInLook')
    if stand is None or 'SpokenClient.draw(' not in stand:
        yield 'StandInLook', stand or '', 0, 'does not draw what a reader says aloud over their stand-in (SpokenClient.draw)'


def hands(sources):
    handled = {n for n, t in sources.items() if re.search(r'@SubscribeEvent[^;{]*\bRenderHandEvent\s+\w+\s*\)', t)}
    for name, text in sources.items():
        for m in re.finditer(r'\bsetCameraEntity\s*\(\s*(?!mc\.player\s*\)|minecraft\.player\s*\))', text):
            if name not in handled and name not in HANDLESS:
                yield name, text, m.start(), "gives the reader's camera away and leaves their hand in front of it: refuse RenderHandEvent while it lasts"
        away = re.search(r'\bthis\.detached\s*=\s*true', text)
        if away:
            for owner in sorted(set(re.findall(r'\b([A-Z]\w*Client)\.', text))):
                if owner not in handled:
                    yield name, text, away.start(), f"moves the camera away for {owner}, which leaves the reader's hand in front of it"


def sounds(sources):
    keeping = re.compile(r'\bclass\s+(\w+)\s+extends\s+KeptLoop\s*\{')
    kept = {m.group(1): n for n, t in sources.items() for m in keeping.finditer(t)}
    for name, text in sources.items():
        inside = [(m.end() - 1, close(text, m.end() - 1)) for m in keeping.finditer(text)]
        for m in re.finditer(r'\blooping\s*=\s*(?!false)', text):
            if name != 'KeptLoop' and not any(a < m.start() < b for a, b in inside):
                yield name, text, m.start(), 'loops a sound that never comes back once the game drops it: make it a KeptLoop'
        for m in re.finditer(r'\bnew\s+(?:[\w.]+\.)?SimpleSoundInstance\s*\(', text):
            asked = [a.strip() for a in split(text[m.end():close(text, m.end() - 1)])]
            if 'true' in asked[:-1]:
                yield name, text, m.start(), 'loops a sound that never comes back once the game drops it: make it a KeptLoop'
        for m in re.finditer(r'\bnew\s+(\w+)\s*\(', text):
            if m.group(1) in kept and '.lost()' not in text and (kept[m.group(1)] == name or not re.search(r'\bclass\s+' + m.group(1) + r'\b', text)):
                yield name, text, m.start(), f'starts {m.group(1)}, a kept loop, and never asks whether it is lost'


def fills(sources):
    for name, text in sources.items():
        # What this source draws a single block with: its own small methods round one fill. The films (0.4.831) fill numbers of their own, by
        # Arrays.fill and by a method that only happens to bear the name: neither goes to the screen.
        held = [(m.end() - 1, close(text, m.end() - 1)) for m in re.finditer(r'\bCells\.draw\s*\(', text)]
        together = lambda at: any(x < at < y for x, y in held)
        small = {m for m, a, b in methods(text) if any(not together(a + f.start()) for f in re.finditer(r'(?<!Arrays)\.fill\s*\(', text[a:b]))}
        calls = re.compile((r'(?<![\w.])(?:' + '|'.join(sorted(small)) + r')\s*\(|' if small else '') + r'(?<!Arrays)\.fill\s*\(|\bCells\.draw\s*\(')
        found = list(loops(text))
        for call in calls.finditer(text):
            if together(call.start()):
                continue
            # Every loop round this drawing, the outermost first.
            around = [l for l in found if l[2] <= call.start() < l[3]]
            times = 1
            for l in around:
                times *= rounds(l[1], text)
            if times > FEW:
                yield name, text, around[0][0], 'sends its fills to the screen one at a time: draw them inside Cells.draw'


def turn(sources):
    for name, text in sources.items():
        turned = re.search(r'\bgetModelViewStack\s*\(\s*\)', text) and re.search(r'\.mul\s*\(\s*\w+\.getModelViewMatrix\s*\(\s*\)', text)
        if name in READYING or turned:
            continue
        for m in re.finditer(r'\bStage\s*\.\s*(?:' + '|'.join(EARLY) + r')\b', text):
            yield name, text, m.start(), "draws before the camera's turn is on the shared matrix, so it sticks to the screen: draw it at AFTER_ENTITIES"


def itself():
    """Each rule on a few lines of its own, wrong and right, so that a rule that has gone blind is noticed."""
    stand = {'StandInLook': 'static void draw(RenderPlayerEvent.Pre e){e.setCanceled(true);SpokenClient.draw(p);}'}
    loop = 'final class Hum extends KeptLoop {Hum(){super(HUM,AMBIENT);volume=1;}}'
    wrong = {
        words: ['@SubscribeEvent static void a(RenderPlayerEvent.Pre e){e.setCanceled(true);render(figure);}'],
        hands: ['void a(){mc.setCameraEntity(marker);}', 'void a(){if(!OtherClient.watching())return;this.detached=true;}'],
        sounds: ['class Hum extends AbstractTickableSoundInstance {Hum(){looping=true;}}', 'void a(){play(new SimpleSoundInstance(HUM,AMBIENT,1,1,r,true,0,NONE,0,0,0,true));}', loop + 'void a(){if(hum==null)hum=new Hum();}'],
        fills: ['void a(GuiGraphics g){for(int y=0;y<h;y+=2)g.fill(0,y,w,y+1,c);}', 'void dot(GuiGraphics g,int x){g.fill(x,0,x+1,1,c);}void a(GuiGraphics g){for(int x=0;x<w;x++)dot(g,x);}',
                'void a(GuiGraphics g){for(int y=0;y<h;y++)Cells.draw(g,()->{for(int x=0;x<w;x++)g.fill(x,y,x+1,y+1,c);});}', 'static final int ROWS=24;void a(GuiGraphics g){for(int i=0;i<ROWS;i++)g.fill(0,i,9,i+1,c);}',
                'void a(){layer((g,t)->{for(int y=0;y<h;y++)g.fill(0,y,w,y+1,c);});}', 'void fill(GuiGraphics g,int x){g.fill(x,0,x+1,1,c);}void a(){for(int x=0;x<w;x++)fill(g,x);}'],
        turn: ['void a(RenderLevelStageEvent e){if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS)return;buffers.endBatch(type);}'],
    }
    right = {
        words: ['@SubscribeEvent static void a(RenderPlayerEvent.Pre e){StandInLook.draw(e,figure,0);}', '@SubscribeEvent static void a(RenderPlayerEvent.Pre e){e.getPoseStack().pushPose();}'],
        hands: ['void a(){mc.setCameraEntity(mc.player);}', 'void a(){mc.setCameraEntity(marker);}@SubscribeEvent static void hand(RenderHandEvent e){e.setCanceled(true);}'],
        sounds: [loop + 'void a(){if(hum==null||hum.lost())hum=new Hum();}', 'class Clip extends AbstractTickableSoundInstance {Clip(){looping=false;}}'],
        fills: ['void a(GuiGraphics g){Cells.draw(g,()->{for(int y=0;y<h;y+=2)g.fill(0,y,w,y+1,c);});}', 'void a(GuiGraphics g){for(int i=0;i<4;i++)g.fill(i,0,i+1,9,c);}', 'void a(GuiGraphics g){for(var row:rows)g.fill(0,0,9,9,c);}',
                'void a(GuiGraphics g){for(int c:new int[]{1,2,3})g.fill(c,0,9,9,c);}', 'static final int ROWS=9;void a(GuiGraphics g){for(int i=0;i<ROWS;i++)g.fill(0,i,9,i+1,c);}',
                'void a(GuiGraphics g,int[] ink){for(int y=0;y<h;y++)Arrays.fill(ink,y*w,(y+1)*w,c);}', 'void a(int[] ink){for(int i=0;i<h;i++)fill(ink,i);}void fill(int[] ink,int i){ink[i]=c;}'],
        turn: ['void a(RenderLevelStageEvent e){if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_ENTITIES)return;buffers.endBatch(type);}',
               'void a(RenderLevelStageEvent e){if(e.getStage()!=RenderLevelStageEvent.Stage.AFTER_CUTOUT_BLOCKS)return;var s=RenderSystem.getModelViewStack();s.pushMatrix();s.mul(e.getModelViewMatrix());buffers.endBatch(type);}'],
    }
    for cases, broken in ((wrong, True), (right, False)):
        for rule, lines in cases.items():
            for line in lines:
                if bool(list(rule({**stand, 'Sample': line}))) != broken:
                    sys.exit(f'the {rule.__name__} rule takes this for {"right" if broken else "wrong"}: {line}')


def main():
    itself()
    # What only proves things is not what a reader plays.
    sources = {p.stem: code(p) for p in sorted(CLIENT.rglob('*.java')) if not re.search(r'(?:Proof|Smoke|SocketClient|Filmstrip)$', p.stem)}
    found = []
    for rule in (words, hands, sounds, fills, turn):
        # One line for a place, however many ways it breaks the rule there.
        found += dict.fromkeys(f'{name}.java:{text.count(chr(10), 0, at) + 1}: {why}' for name, text, at, why in rule(sources))
    gone = sorted((set(HIDDEN) | set(HANDLESS) | set(READYING)) - set(sources))
    if gone:
        found.append(f'excused here and no longer there: {gone}')
    if found:
        print('\n'.join(found))
        sys.exit(f"{len(found)} places break the client's rules (tools/verify_client_rules.py)")
    print('client rules: stand-ins speak, borrowed cameras hide the hand, loops come back, grids are drawn as one, and what is drawn stays in the world')


if __name__ == '__main__':
    main()

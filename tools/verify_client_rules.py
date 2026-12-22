#!/usr/bin/env python3
"""0.4.826: two rules for what the mod does on a reader's own screen, read from the sources, because no server test can.

1. Words. A reader drawn as somebody else (Tilly at the Pell house, the diver's partner at the lake) is drawn by StandInLook.draw, which
   puts the words they say aloud over the figure. A handler that refuses a reader's own body and draws no words either leaves them
   silent, so it has to be one that means to hide them (HIDDEN, each with its reason).
2. Hands. Whoever moves the camera away from the reader hides their first-person hand as well: the game draws it over any view that is
   first person, wherever the camera is.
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


def itself():
    """Each rule on a few lines of its own, wrong and right, so that a rule that has gone blind is noticed."""
    stand = {'StandInLook': 'static void draw(RenderPlayerEvent.Pre e){e.setCanceled(true);SpokenClient.draw(p);}'}
    wrong = {
        words: ['@SubscribeEvent static void a(RenderPlayerEvent.Pre e){e.setCanceled(true);render(figure);}'],
        hands: ['void a(){mc.setCameraEntity(marker);}', 'void a(){if(!OtherClient.watching())return;this.detached=true;}'],
    }
    right = {
        words: ['@SubscribeEvent static void a(RenderPlayerEvent.Pre e){StandInLook.draw(e,figure,0);}', '@SubscribeEvent static void a(RenderPlayerEvent.Pre e){e.getPoseStack().pushPose();}'],
        hands: ['void a(){mc.setCameraEntity(mc.player);}', 'void a(){mc.setCameraEntity(marker);}@SubscribeEvent static void hand(RenderHandEvent e){e.setCanceled(true);}'],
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
    for rule in (words, hands):
        # One line for a place, however many ways it breaks the rule there.
        found += dict.fromkeys(f'{name}.java:{text.count(chr(10), 0, at) + 1}: {why}' for name, text, at, why in rule(sources))
    gone = sorted((set(HIDDEN) | set(HANDLESS)) - set(sources))
    if gone:
        found.append(f'excused here and no longer there: {gone}')
    if found:
        print('\n'.join(found))
        sys.exit(f"{len(found)} places break the client's rules (tools/verify_client_rules.py)")
    print('client rules: stand-ins speak, and borrowed cameras hide the hand')


if __name__ == '__main__':
    main()

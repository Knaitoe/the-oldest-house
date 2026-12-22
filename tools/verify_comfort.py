#!/usr/bin/env python3
"""0.4.271: the reader's comfort settings are read one way (client/Comfort).

Distortion Effects and FOV Effects may be read only by client/Comfort.java, so every cosmetic effect scales with them the same
way and none puts a floor under them. This fails if any other source reads screenEffectScale() or fovEffectScale() directly.

0.4.826: until now it knew one way of writing a floor (Math.max), and five flashes passed it. It now works out what an effect comes to
with the setting at 0 and refuses it, however it is written, if that is more than nothing and grows with the setting. It also refuses
 - a color laid over the whole view that never asks Comfort, unless SHOWN gives the reason it must be seen;
 - snow or grain scattered over the whole view, a number of flakes at a time, that never asks Comfort (the same list);
 - a change of the field of view that does not ask FOV Effects, unless it is a LENS.
"""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent / 'src' / 'main' / 'java'
COMFORT = 'io/github/knaitoe/theoldesthouse/client/Comfort.java'
direct = re.compile(r'\b(screenEffectScale|fovEffectScale)\s*\(')
QUIET = re.compile(r'"""(?:\\.|[^\\])*?"""|"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])+\'|//[^\n]*|/\*.*?\*/', re.S)

# What a scene needs the reader to see, or not to see: laid over the whole view whatever the setting. By class and by what is laid there.
SHOWN = {
    ('BorrascaAtmosphere', '((int)(255*a))<<24'): "the dark as he takes a child, until they come to: a fade between places",
    ('CabinStormClient', '0xFF000000'): 'out cold, until it is over',
    ('CabinStormClient', '((int)(k*235)<<24)'): 'the same dark lifting',
    ('CaverCrawlClient', 'alpha<<24'): 'the blackout when the air is gone',
    ('DeadAirClient', '0x3000E5FF'): "a set with no picture: a steady tint",
    ('DeadAirClient', '0x14C8328C'): "the channel's own steady tint",
    ('DeadAirClient', '0x1032CD32'): "the channel's own steady tint",
    ('ElkDragClient', '((int)(alpha*255)<<24)|0x050101'): "the dark of the elk's drag",
    ('GoatmanClient', '(int)(dark*255)<<24|0x101020'): "the game's own dark of a sleeper, lifting",
    ('HotelAtmosphere', '0xFF000000'): 'the stretch where nobody can see',
    ('HouseFadeClient', 'a<<24'): "the House's own fade between places",
    ('LakePhoneClient', '0x30163A44,0x7A031015'): 'the water over the lens, steady',
    ('LakePhoneClient', '((int)(Mth.clamp(k*1.3F,0,1)*255)<<24)|0x020405'): 'waking on the shore: a fade between places',
    ('LakePhoneClient', 'grain'): "the phone's own picture: a lens",
    ('LiteraryView', 'color'): 'sleep coming on',
    ('LowryRideClient', '((int)(low*.62F*255)<<24)'): "the watch night's low lights, steady",
    ('NovelSceneClient', '0xFF000000'): 'the dark of the covered well',
    ('NovelSceneClient', 'alpha<<24'): 'the dark of the covered well, coming',
    ('NovelSceneClient', '0xF8000000'): 'the dark that has taken the light',
    ('PellCutClient', '0xFF000000'): 'the cut to black',
    ('PellCutClient', 'under<<24'): 'the same black lifting',
    ('SphinxDreamClient', '((int)(255*black)<<24)'): 'into the dream and out of it',
    ('TetherClient', 'Math.round(Mth.clamp(a,0,1)*255)<<24'): 'the dark between being lost and being back at a save',
    ('WayOutClient', 'alpha<<24'): 'the black the last line stands on',
}
# What keeps something of itself at 0 and may: by class and by how it is written.
LEAST = {('PellTapeClient', '(int)(150+90*k)'): "a dropout on the tape, which plays on a television in the room: not laid over sight, and dim at 0"}
# Classes that change the field of view because they are glass, not a feeling.
LENS = {'CamcorderClient': 'the camcorder', 'PlainCameraClient': 'the plain camera', 'WorkPrintViewfinder': "the film camera's viewfinder"}

# ---------------------------------------------------------------------------------------------------------- what an effect comes to at 0
# A value is what it is with the setting at 0 and whether it rises (+1) or falls (-1) as the setting goes up; None is anything else.
NUMBER = re.compile(r'(?:0[xX][0-9a-fA-F]+|(?:\d+\.?\d*|\.\d+)(?:[eE][-+]?\d+)?)[fFdDlL]?')
TOKEN = re.compile(NUMBER.pattern + r'|[A-Za-z_]\w*(?:\s*\.\s*[A-Za-z_]\w*)*|->|>>>=|<<=|>>=|>>>|<<|>>|[-+*/%&|^=!<>]=|&&|\|\||\+\+|--|\S')
OPENING, CLOSING = {'(': ')', '[': ']'}, {')', ']'}
SPLITS = ({',', '->'}, {'=', '+=', '-=', '*=', '/=', '%=', '&=', '|=', '^=', '<<=', '>>=', '>>>='}, {'?', ':'}, {'||'}, {'&&'}, {'|'}, {'^'}, {'&'},
          {'==', '!='}, {'<', '>', '<=', '>=', 'instanceof'}, {'<<', '>>', '>>>'})
CASTS = {'int', 'float', 'double', 'long', 'short', 'byte'}


class Effects:
    """Reads one source statement by statement, keeping which names stand for the setting or for something it scales."""

    def __init__(self, text):
        self.text, self.floors = QUIET.sub(lambda m: re.sub(r'[^\n]', ' ', m.group()), text), []
        # Methods whose own body asks the setting: whoever calls them asks it too.
        self.asking = {m.group(1) for m in re.finditer(r'\b(\w+)\s*\([^(){};]*\)\s*\{', self.text)
                       if re.search(r'\bComfort\s*\.', self.text[m.end():self.close(m.end() - 1)])}
        scopes, at = [({}, set())], 0
        self.reading = []
        for m in re.finditer(r'[;{}]', self.text):
            # A for's own semicolons stand inside its brackets; they part statements here as well, which does no harm.
            self.statement(at, m.start(), scopes)
            if m.group() == '{':
                scopes.append((dict(scopes[-1][0]), set(scopes[-1][1])))
            elif m.group() == '}' and len(scopes) > 1:
                scopes.pop()
            at = m.end()

    def close(self, at):
        """Where the bracket that opens at `at` closes."""
        depth = 0
        for i in range(at, len(self.text)):
            depth += self.text[i] in '({['
            depth -= self.text[i] in ')}]'
            if depth == 0:
                return i
        return len(self.text)

    def statement(self, start, end, scopes):
        scaled, reads = scopes[-1]
        tokens = [(re.sub(r'\s', '', m.group()), start + m.start()) for m in TOKEN.finditer(self.text[start:end])]
        self.reading.append((start, end, set(reads)))
        # The names given a value here, one after the other, and then the statement as a whole for what is left of it.
        for part in self.parts(tokens, {',', ';'}):
            i = next((i for i, (t, _) in enumerate(part) if t == '=' and i and re.fullmatch(r'\w+', part[i - 1][0])), None)
            self.where, self.scaled = start, scaled
            if i is None:
                self.value(part)
                continue
            name, given = part[i - 1][0], part[i + 1:]
            v = self.value(given)
            scaled.pop(name, None)
            if v and v[0] == 0 and v[1] > 0:
                scaled[name] = v
            (reads.add if any(self.asks(t, reads) for t, _ in given) else reads.discard)(name)
            self.reading.append((given[0][1] if given else end, end, set(reads)))

    def asks(self, token, reads):
        return token.startswith('Comfort.') or token in reads or token.split('.')[-1] in self.asking

    @staticmethod
    def parts(tokens, marks):
        """A run of tokens cut at the marks that stand outside every bracket; a bracket that is never closed is passed over."""
        out, depth, run = [], 0, []
        shut = sum(t in CLOSING for t, _ in tokens)
        for t, at in tokens:
            if t in OPENING and shut > depth:
                depth += 1
            elif t in CLOSING:
                if depth == 0:
                    out.append(run)
                    run = []
                    continue
                depth -= 1
                shut -= 1
            elif depth == 0 and (t in marks or t in OPENING):
                out.append(run)
                run = []
                continue
            run.append((t, at))
        return out + [run]

    def value(self, tokens):
        for marks in SPLITS:
            if any(t in marks for t, _ in tokens):
                parts = self.parts(tokens, marks)
                if len(parts) > 1:
                    for p in parts:
                        self.value(p)
                    return None
        if not tokens:
            return None
        return self.sum(tokens)

    def sum(self, tokens):
        """Terms added and taken away: whatever is known among them is put together, wherever it stands."""
        terms, sign, run, depth = [], 1, [], 0
        for t, at in tokens:
            depth += (t in OPENING) - (t in CLOSING)
            if depth == 0 and t in '+-' and run and run[-1][0] not in ('*', '/', '%'):
                terms.append((sign, run))
                sign, run = (1 if t == '+' else -1), []
            else:
                run.append((t, at))
        terms.append((sign, run))
        values = [(s, self.product(r)) for s, r in terms]
        known = [(s * v[0], s * v[1]) for s, v in values if v]
        if not known:
            return None
        # A number and a scaled part of the same sum: that is a floor, even with something else added to it.
        total = (sum(v[0] for v in known), self.way([v[1] for v in known]))
        if len(known) > 1:
            self.look(total, tokens)
        return total if len(known) == len(values) else None

    @staticmethod
    def way(ways):
        up, down = any(w > 0 for w in ways), any(w < 0 for w in ways)
        return 0 if up == down else 1 if up else -1

    def product(self, tokens):
        factors, op, run, depth = [], '*', [], 0
        for t, at in tokens:
            depth += (t in OPENING) - (t in CLOSING)
            if depth == 0 and t in '*/%':
                factors.append((op, run))
                op, run = t, []
            else:
                run.append((t, at))
        factors.append((op, run))
        values = [(o, self.single(r)) for o, r in factors]
        if any(o == '%' for o, _ in values):
            return None
        if any(v and v[0] == 0 and v[1] > 0 and o == '*' for o, v in values):
            # Something scaled, times anything: still nothing at 0. What it is times is taken to be more than nothing, unless it is a
            # difference, which can go either way (a pulse about a steady middle).
            if any(v is None and self.differs(r) for (_, r), (_, v) in zip(factors, values)):
                return 0, 0
            return 0, (-1 if sum(1 for _, v in values if v and v[0] < 0) % 2 else 1)
        if any(v is None for _, v in values):
            return None
        total, ways = 1.0, []
        for o, (zero, way) in values:
            if o == '/' and zero == 0:
                return None
            total = total * zero if o == '*' else total / zero
            ways.append(way if (o == '*') == (zero >= 0) else -way)
        return total, self.way(ways)

    def differs(self, tokens):
        """Whether this is a bracket with something taken away inside it."""
        if not tokens or tokens[0][0] != '(' or self.shuts(tokens, 0) != len(tokens) - 1:
            return False
        depth, before = 0, '('
        for t, _ in tokens[1:-1]:
            if depth == 0 and t == '-' and before not in '(*/%+-,':
                return True
            depth += (t in OPENING) - (t in CLOSING)
            before = t
        return False

    def single(self, tokens):
        if tokens and tokens[0][0] in ('+', '-'):
            v = self.single(tokens[1:])
            return v and ((-v[0], -v[1]) if tokens[0][0] == '-' else v)
        if not tokens:
            return None
        first = tokens[0][0]
        if len(tokens) == 1:
            if NUMBER.fullmatch(first):
                digits = first.rstrip('lL')
                return (float(int(digits, 16)) if digits[:2] in ('0x', '0X') else float(digits.rstrip('fFdD'))), 0
            return self.scaled.get(first)
        if first == '(' and tokens[2:3] and tokens[1][0] in CASTS and tokens[2][0] == ')' and len(tokens) > 3:
            v = self.single(tokens[3:])
            return v
        if first == '(' and self.shuts(tokens, 0) == len(tokens) - 1:
            return self.value(tokens[1:-1])
        if re.fullmatch(r'[A-Za-z_][\w.]*', first) and tokens[1][0] == '(' and self.shuts(tokens, 1) == len(tokens) - 1:
            inside = tokens[2:-1]
            if first in ('Comfort.effects', 'Comfort.fov') and not inside:
                return 0.0, 1
            args = [self.value(p) for p in self.parts(inside, {','})] if inside else []
            return self.call(first.split('.')[-1], args, tokens)
        # Anything else (an index, a chain of calls, a new object): looked through for what stands inside it.
        i = 0
        while i < len(tokens):
            if tokens[i][0] in OPENING:
                end = self.shuts(tokens, i)
                self.value(tokens[i + 1:end])
                i = end
            i += 1
        return None

    @staticmethod
    def shuts(tokens, at):
        depth = 0
        for i in range(at, len(tokens)):
            depth += (tokens[i][0] in OPENING) - (tokens[i][0] in CLOSING)
            if depth == 0:
                return i
        return len(tokens)

    def call(self, name, args, tokens):
        known = [a for a in args if a]
        if name in ('max', 'clamp') and len(args) in (2, 3) and any(a[1] > 0 for a in known):
            # The least it can be: the greatest of the numbers it is held above (a clamp's second is the lowest it goes).
            least = [a[0] for a in (args[:2] if name == 'clamp' else args) if a]
            v = (max(least), 1)
            self.look(v, tokens)
            return v if len(known) == len(args) else None
        if len(known) < len(args) or not args:
            return None
        if name == 'min':
            return min(a[0] for a in args), self.way([a[1] for a in args])
        if name == 'clamp' and len(args) == 3:
            return max(args[1][0], min(args[0][0], args[2][0])), args[0][1]
        if name in ('lerp', 'clampedLerp') and len(args) == 3:
            # Mth.lerp has the share first, Mth.clampedLerp last.
            t, a, b = args if name == 'lerp' else (args[2], args[0], args[1])
            v = (a[0] + t[0] * (b[0] - a[0]), self.way([t[1] * (1 if b[0] > a[0] else -1), a[1], b[1]]))
            self.look(v, tokens)
            return v
        if name in ('round', 'floor', 'ceil', 'abs', 'sqrt', 'square') and len(args) == 1:
            return args[0]
        return None

    def look(self, value, tokens):
        # 1 leaves a thing as it was (a size, a field of view), so growing from 1 is no floor.
        if value[0] > 1e-6 and value[1] > 0 and abs(value[0] - 1) > 1e-6:
            self.floors.append((tokens[0][1], value[0]))

    # ------------------------------------------------------------------------------------------------ what never asks
    def asked(self, at, text):
        """Whether what stands at `at` comes from the setting: by its own words, or by a name that does."""
        reads = next((r for a, b, r in reversed(self.reading) if a <= at < b), set())
        return any(self.asks(re.sub(r'\s', '', t), reads) for t in TOKEN.findall(text))


def screens(text):
    """Where the classes that are screens of their own stand: what they draw is a page, not something laid over sight."""
    out = []
    for m in re.finditer(r'\bclass\s+\w+[^{};]*\bextends\s+(?:\w+\.)*\w*Screen\b[^{};]*\{', text):
        depth = 0
        for i in range(m.end() - 1, len(text)):
            depth += (text[i] == '{') - (text[i] == '}')
            if depth == 0:
                out.append((m.start(), i))
                break
    return out


def problems(name, source):
    found, effects = [], Effects(source)
    text = effects.text
    line = lambda at: text.count('\n', 0, at) + 1
    for m in direct.finditer(text):
        found.append((line(m.start()), 'reads a comfort setting directly; use client/Comfort'))
    for at, least in effects.floors:
        begin = max(text.rfind(c, 0, at) for c in ';{}') + 1
        said = re.sub(r'\s', '', text[begin:next((i for i in range(at, len(text)) if text[i] in ';{}'), len(text))])
        allowed = {k for k in LEAST if k[0] == name and k[1] in said}
        USED.update(allowed)
        if not allowed:
            found.append((line(at), f'is still {least:g} with the setting at 0: a floor under a comfort setting'))
    pages = screens(text)
    over = lambda at: not any(a <= at < b for a, b in pages)
    # Laid over the whole view: from its corner to the window's own width and height.
    for m in re.finditer(r'\.\s*fill(?:Gradient)?\s*\(', text):
        end = effects.close(m.end() - 1)
        args = [''.join(t for t, _ in p) for p in Effects.parts([(re.sub(r'\s', '', t.group()), 0) for t in TOKEN.finditer(text[m.end():end])], {','})]
        if len(args) < 5 or args[:2] != ['0', '0'] or not WIDE.fullmatch(args[2]) or not HIGH.fullmatch(args[3]) or not over(m.start()):
            continue
        # Its color as it is written, and what a name in it was given just before.
        color = ','.join(args[4:])
        written = re.sub(r'\s', '', text[m.end():end]).split(',', 4)[-1]
        if (name, written) not in SHOWN and not effects.asked(m.start(), color):
            found.append((line(m.start()), f'covers the view with {written} and never asks Comfort'))
        USED.add((name, written))
    # Scattered over the whole view: a loop that puts its fills anywhere in the window.
    for m in re.finditer(r'\bfor\s*\(', text):
        end = effects.close(m.end() - 1)
        body = text[end:next((i for i in range(end, len(text)) if text[i] == '{'), end)]
        block = text[end:effects.close(end + 1 + (len(body) - 1))] if text[end + 1:end + 2 + len(body)].strip().startswith('{') else ''
        if not re.search(r'(?:floorMod\s*\([^;]*(?:guiWidth\(\)|\bw)\s*\)|nextInt\s*\(\s*w(?:idth)?\s*\))', block) or not re.search(r'\.\s*fill\s*\(', block) or not over(m.start()):
            continue
        if (name, 'grain') not in SHOWN and not effects.asked(m.start(), text[m.end():end]) and not effects.asked(end, text[m.end():end]):
            found.append((line(m.start()), 'scatters snow or grain over the view and never asks Comfort'))
        USED.add((name, 'grain'))
    for m in re.finditer(r'\.\s*setFOV\s*\(', text):
        if name not in LENS and not re.search(r'\bComfort\s*\.\s*(?:narrow|fov)\s*\(', text[m.end():effects.close(m.end() - 1)]):
            found.append((line(m.start()), 'changes the field of view without FOV Effects (Comfort.narrow, Comfort.fov)'))
        USED.add((name, 'lens'))
    return sorted(set(found))


WIDE, HIGH = re.compile(r'w|width|.*(?:guiWidth|getGuiScaledWidth)\(\)'), re.compile(r'h|height|.*(?:guiHeight|getGuiScaledHeight)\(\)')
USED = set()


def main():
    # The check itself, on ways of writing a floor and on things that only look like one.
    wrap = lambda body: 'class T{void t(){float s=Comfort.effects();' + body + '}}'
    floors = ('float a=.35F+.65F*Comfort.effects();', 'float a=.65F*s+.35F;', 'float a=k*(.35F+.65F*s);', 'int n=(int)(70*Comfort.effects())+20;',
              'float a=Math.max(.3F,Comfort.effects());', 'float a=Math.max(s,.3F);', 'float a=Mth.clamp(s,.3F,1);', 'float a=Mth.lerp(s,.35F,1F);',
              'float a=1-.65F*(1-s);', 'float k=t*s;float a=.3F+k;', 'fill(0,(int)(255*(.2F+s*.8F))<<24);', 'float a=k+.35F+.65F*s;', 'double a=Math.max(t*s,.2);')
    fair = ('float a=k*s;', 'float a=1-s;', 'float a=(1-.5F*s)*k;', 'float a=1+.1F*s;', 'float a=(.35F+2.4F*c*c)*s;', 'float a=Mth.clamp(k*s,0,1);', 'int n=(int)(90*s);',
            'float a=57+(90*Mth.abs(Mth.sin(t))-57)*s;', 'float a=(3+Mth.sin(t)*2.5F)*s;', 'float a=Math.max(0,1-t)*s;', 'float a=.3F*(1-s);')
    for body in floors:
        if not Effects(wrap(body)).floors:
            sys.exit(f'this check lets a floor through: {body}')
    for body in fair:
        if Effects(wrap(body)).floors:
            sys.exit(f'this check takes this for a floor: {body}')
    found = []
    for path in sorted(ROOT.rglob('*.java')):
        rel = path.relative_to(ROOT).as_posix()
        if rel == COMFORT or re.search(r'(?:Proof|Smoke|SocketClient)$', path.stem):
            continue
        source = path.read_text(encoding='utf-8')
        # Only the client draws; the rest is read for the settings alone.
        if '/client/' in rel or direct.search(source):
            found += [f'{rel}:{n}: {why}' for n, why in problems(path.stem, source)]
    if not (ROOT / COMFORT).exists():
        found.append(f'{COMFORT} is missing')
    found += [f'excused here and no longer there: {a}: {b}' for a, b in sorted((set(SHOWN) | set(LEAST) | {(n, "lens") for n in LENS}) - USED)]
    if found:
        print('\n'.join(found))
        sys.exit(1)
    print('comfort settings: every read goes through client/Comfort, with no floor; nothing covers the view or narrows it without asking')


if __name__ == '__main__':
    main()

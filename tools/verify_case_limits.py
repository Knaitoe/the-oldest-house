#!/usr/bin/env python3
"""0.4.826: a game case that waits for something has the time to.

The test server turns its ticks as fast as it can, hundreds of them in a second when nothing much is going on, while the ground a case
has asked for and whoever stands on it come in at their own pace. A case that waits for them under a limit of a hundred ticks (the
game's own, where none is given) or of a few hundred passes on a quiet machine and fails on a busy one. This fails if a case that waits,
itself or through a helper, is given fewer than FEWEST ticks. The limit costs a passing case nothing.
"""
import pathlib
import re
import sys

FEWEST = 2400
CASES = pathlib.Path(__file__).resolve().parent.parent / 'src/main/java/io/github/knaitoe/theoldesthouse/gametest'
WAITS = re.compile(r'\.(?:succeedWhen|succeedOnTickWhen|thenWaitUntil|onEachTick)\(')
CASE = re.compile(r'@GameTest\(([^)]*)\)\s*(?:(?://[^\n]*|@\w+(?:\([^)]*\))?)\s*)*public\s+static\s+void\s+(\w+)\(\s*GameTestHelper\s+\w+\s*\)')
METHOD = re.compile(r'\bstatic\s+(?:<[^>]*>\s*)?[\w.<>\[\],? ]+?\s(\w+)\(([^;{}]*?)\)\s*(?:throws [\w., ]+)?\{')
CALL = re.compile(r'(?:\b([A-Z]\w*)\.)?\b(\w+)\(\s*\w+\s*[,)]')


def body(text, at):
    """From the brace at or after a place to the one that shuts it, words in quotes and comments left out of the count."""
    start = text.index('{', at)
    depth, i, quote = 0, start, None
    while i < len(text):
        c = text[i]
        if quote:
            if c == '\\':
                i += 1
            elif c == quote:
                quote = None
        elif c in '"\'':
            quote = c
        elif text.startswith('//', i):
            i = text.find('\n', i)
            if i < 0:
                break
        elif text.startswith('/*', i):
            i = text.index('*/', i) + 1
        elif c == '{':
            depth += 1
        elif c == '}':
            depth -= 1
            if not depth:
                return text[start:i + 1]
        i += 1
    return text[start:]


texts = {path.stem: path.read_text(encoding='utf-8') for path in sorted(CASES.glob('*.java'))}
helpers = {}
for name, text in texts.items():
    for m in METHOD.finditer(text):
        if 'GameTestHelper' in m.group(2):
            helpers.setdefault((name, m.group(1)), []).append(body(text, m.end() - 1))
waiting = {key for key, bodies in helpers.items() if any(WAITS.search(b) for b in bodies)}
waiting |= {('SceneReady', m) for m in ('when', 'whenLoaded', 'whenTicking', 'whenEntity')}


def waits(name, text):
    return bool(WAITS.search(text)) or any((m.group(1) or name, m.group(2)) in waiting for m in CALL.finditer(text))


while True:
    more = {key for key, bodies in helpers.items() if key not in waiting and any(waits(key[0], b) for b in bodies)}
    if not more:
        break
    waiting |= more
# 0.4.840: a wait for a case's own ground is a wait too, as long as any other. A fixture holds it back, `f.ready(()->…)` or `f.ready().then…`, or something asks
# whether the ground is there and, when it is not, asks again a tick later.
AGAIN = re.compile(r'if\(![^{;]*\bready(?:Here)?\([^{;]*\{[^}]*\brunAfterDelay\(\s*1\s*,')
OWN = re.compile(r'\b(?:void|GameTestSequence)\s+(\w+)\(\s*(?:Runnable\s+\w+\s*)?\)\s*\{')
grounds = {}
for name, text in texts.items():
    for m in OWN.finditer(text):
        done = body(text, m.end() - 1)
        if WAITS.search(done) or AGAIN.search(done):
            grounds.setdefault(name, set()).add(m.group(1))


def lands(name, text):
    """Whether a case waits for its ground: by itself, or through a fixture of its own file or of one it names."""
    known = set().union(*(grounds.get(n, ()) for n in {name, *re.findall(r'\b(\w+Tests)\.Fixture\b', text)}))
    return bool(AGAIN.search(text)) or any(m.group(1) in known for m in re.finditer(r'\.(\w+)\((?:\(\)\s*->|\)\s*\.then)', text))


short, seen, held = [], 0, 0
for name, text in texts.items():
    for m in CASE.finditer(text):
        seen += 1
        case = body(text, m.end())
        if not waits(name, case) and not lands(name, case):
            continue
        held += 1
        given = re.search(r'timeoutTicks\s*=\s*([\w.]+)', m.group(1))
        limit = given.group(1) if given else '100'
        if not limit.isdigit():
            # A limit kept under a name may be a sum with others in it: it is at least its largest number.
            constant = re.search(r'\bint\s[^;]*\b' + re.escape(limit) + r'\s*=([^;,*/-]+)[;,]', text)
            numbers = re.findall(r'\b\d+\b', constant.group(1)) if constant else []
            limit = max(numbers, key=int) if numbers else None
        if limit is None:
            short.append(f'{name}#{m.group(2)}: its limit cannot be read')
        elif int(limit) < FEWEST:
            short.append(f'{name}#{m.group(2)}: waits, and has {limit} ticks to do it in')
declared = sum(len(re.findall(r'@GameTest\(', text)) for text in texts.values())
if seen != declared or held < 1000:
    print(f'the check has lost sight of the cases: {seen} of {declared} read, {held} of them waiting')
    sys.exit(1)
if short:
    print('\n'.join(short))
    print(f'{len(short)} cases wait under {FEWEST} ticks')
    sys.exit(1)
print(f'case limits: {held} of {seen} cases wait for something, each with {FEWEST} ticks or more')

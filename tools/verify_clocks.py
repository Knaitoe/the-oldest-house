#!/usr/bin/env python3
"""0.4.830: what is remembered is remembered by a clock that goes on. Two rules for every source outside gametest/.

1. Days are counted by the House's own calendar. /time set writes an absolute time, so a night ended with /time set day takes the
   world's own count of days back to none. Whatever had been saved with that number then waited for as many days as the world had
   lived: a reader who had killed a calf on the sixtieth day could not sleep for sixty nights, the envelope that had brought them home
   that day would not go again, the thing taken from the storeroom stayed away, and the journal began again at Day 1.
   HouseCalendar.today only ever goes forward. Nothing else divides a time by the length of a day, in figures or by name, but for the
   few in DAYS, which set the clock itself or ask how long ago something was.

2. No count of ticks since a start is saved. The server's begins at nothing at every start, and so does a creature's own whenever its
   ground comes in. After a restart the thing in the standing-still hall did not feel anyone move for as long as the server had been up
   before, the thing on the line did not come along it, and the camera waited for a picture nobody would send. The world's own time
   (getGameTime) is saved with the world and goes on. Those in TICKS are not such counts, or are asked about in a way that a new start
   cannot hurt.
"""
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent / 'src' / 'main' / 'java' / 'io' / 'github' / 'knaitoe' / 'theoldesthouse'
QUIET = re.compile(r'"""(?:\\.|[^\\])*?"""|"(?:\\.|[^"\\\n])*"|\'(?:\\.|[^\'\\\n])+\'|//[^\n]*|/\*.*?\*/', re.S)
DAY = r'(?:24_?000[lL]?\b|(?:HouseCalendar\s*\.\s*)?TICKS_PER_DAY\b)'
DAY_OF = re.compile(r'/\s*' + DAY + r'|\b(?:floorDiv|ceilDiv|divideUnsigned)\s*\((?:[^;]*?),\s*' + DAY + r'\s*\)')
UP = re.compile(r'\bgetTickCount\s*\(\s*\)|\btickCount\b')
NAMED = re.compile(r'\b(?:long|int|var|Long|Integer)\s+(\w+)\s*=\s*([^;]*?);')
SAVED = re.compile(r'\bput(?:Int|Long|Double|Float)\s*\(')
WORD = re.compile(r'(?<![\w.])[A-Za-z_]\w*\b(?!\s*[.(])')

# The file, and the code that may do it: each must still be there, and be the only place in its file.
DAYS = {
    'house/HouseCalendar.java': None,
    'command/HouseCommands.java': 'long dawn =',
    'labyrinth/RedRoom.java': 'long next =',
    'labyrinth/LowryOut.java': 'long at=',
    'labyrinth/HotelVignette.java': 'now-world.getLong("VentedAt")',
}
TICKS = {
    # When a sentence began, asked of the same reader for as long as it lasts; one that lies ahead of them is no sentence.
    ('labyrinth/BorrascaStory.java', '"BorrascaSpeechAt"'),
    # How far a missed jump had come, looked at for a second or two; an age below none is no age.
    ('labyrinth/YachtRailVault.java', '"At"'),
}


def quiet(text):
    """The code alone: words and remarks are blanked, their places kept."""
    return QUIET.sub(lambda m: re.sub(r'[^\n]', ' ', m.group()), text)


def statement(text, code, start, end):
    first = max(code.rfind(c, 0, start) for c in ';{}') + 1
    last = code.find(';', end)
    return ' '.join(text[first:last if last >= 0 else len(text)].split())


def days(text):
    """The line of every day reckoned from a clock, and the statement it stands in."""
    code = quiet(text)
    return [(code.count('\n', 0, m.start()) + 1, statement(text, code, m.start(), m.end())) for m in DAY_OF.finditer(code)]


def arguments(code, at):
    """Where each argument of the call opened just before begins and ends."""
    depth, begin, out = 1, at, []
    while at < len(code):
        c = code[at]
        if c in '([{':
            depth += 1
        elif c in ')]}':
            depth -= 1
            if not depth:
                return out + [(begin, at)]
        elif c == ',' and depth == 1:
            out.append((begin, at))
            begin = at + 1
        at += 1
    return []


def ticks(text):
    """The line of every count of ticks since a start that is saved, the name it is saved under, and the statement."""
    code = quiet(text)
    named = [(m.start(), m.group(1), bool(UP.search(m.group(2)))) for m in NAMED.finditer(code)]
    found = []
    for m in SAVED.finditer(code):
        parts = arguments(code, m.end())
        if len(parts) == 2:
            value = code[parts[1][0]:parts[1][1]]
            # What a name stands for is what it was last given above.
            given = {name: up for at, name, up in named if at < m.start()}
            if UP.search(value) or any(given.get(word) for word in WORD.findall(value)):
                found.append((code.count('\n', 0, m.start()) + 1, text[parts[0][0]:parts[0][1]].strip(), statement(text, code, m.start(), parts[1][1])))
    return found


def itself():
    """The rules, on lines that must be refused and lines that must not."""
    for line in ('long day=p.server.overworld().getDayTime()/24000;', 'int night = (int) (time / 24000L);', 'own.putLong("Day",l.getDayTime()/HouseCalendar.TICKS_PER_DAY);',
                 'long d=Math.floorDiv(l.getDayTime(), 24000L);', 'a=b/24_000;'):
        if len(days(line)) != 1:
            sys.exit(f'the rule of days lets through: {line!r}')
    for line in ('long hour=l.getDayTime()%24000;', '// getDayTime()/24000', 's="x/24000";', 'long at=(day+1)*24000L+1000;', 'int n=x/240000;', 'long t=HouseCalendar.today(server);'):
        if days(line):
            sys.exit(f'the rule of days refuses: {line!r}')
    for line in ('own.putInt("FrameTick",p.server.getTickCount());', 'var s=e.getServer();long tick=s.getTickCount();t.putLong("HT",tick);', 'm.putInt("At",actor.tickCount);',
                 'long now=server.getTickCount();own.putLong("Until",Math.max(now+40,own.getLong("Until")));'):
        if len(ticks(line)) != 1:
            sys.exit(f'the rule of ticks lets through: {line!r}')
    for line in ('own.putLong("At",l.getGameTime());', 'long tick=s.overworld().getGameTime();t.putLong("HT",tick);', 'int now=s.getTickCount();PULSE.put(id,now);',
                 'int now=s.getTickCount();own.putLong("At",t.now);', 'int age=p.tickCount-n;if(age>9)return;int age=own.getInt("Age")+5;own.putInt("Age",age);',
                 'int t=p.tickCount;own.putInt("Long",t.length);', '// own.putInt("At",p.tickCount);'):
        if ticks(line):
            sys.exit(f'the rule of ticks refuses: {line!r}')


def main():
    itself()
    found, seen, kept = [], set(), set()
    for path in sorted(ROOT.rglob('*.java')):
        rel = path.relative_to(ROOT).as_posix()
        if rel.startswith('gametest/'):
            continue
        text = path.read_text(encoding='utf-8')
        for line, words in days(text):
            if rel in DAYS and (DAYS[rel] is None or DAYS[rel] in words):
                seen.add(rel)
            else:
                found.append(f'{rel}:{line}: a day counted by a clock that /time set takes back; use HouseCalendar.today(server): {words[:150]}')
        for line, key, words in ticks(text):
            if (rel, key) in TICKS:
                kept.add((rel, key))
            else:
                found.append(f'{rel}:{line}: {key} is saved as ticks since a start; use the world\'s own time (getGameTime): {words[:150]}')
    found += [f'{rel}: named in DAYS, and no longer there: take it out' for rel in DAYS if rel not in seen]
    found += [f'{rel}: {key} named in TICKS, and no longer there: take it out' for rel, key in sorted(TICKS - kept)]
    if found:
        print('\n'.join(found))
        sys.exit(f'{len(found)} times remembered by a clock that starts again')
    print('clocks: every day is counted by the House\'s own calendar, and no count of ticks since a start is saved')


if __name__ == '__main__':
    main()

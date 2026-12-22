"""Shows the failed cases of a native test run as annotations, so that a run can be read without opening its log.

Usage:
  python3 .github/failed_cases.py LOG

They are also kept in build/failed-game-tests.txt, for a job whose log goes on for thousands of lines after them.
"""
from pathlib import Path
import re
import sys

log = Path(sys.argv[1])
if not log.exists():
    print('::error title=Failed game test::no game test log was written')
    raise SystemExit(0)
lines = log.read_text(errors='replace').splitlines()
keys = re.compile(r'(failed|FAILED|Exception|exception|Error|required tests|timed out|Caused by)')
picked = []
for i, line in enumerate(lines):
    if keys.search(line) and 'Node.js' not in line:
        text = re.sub(r'^\[[^]]*\] \[[^]]*\] \[[^]]*\]: ', '', line).strip()
        detail = ' | '.join(l.strip() for l in lines[i + 1:i + 3])
        entry = (text + ' :: ' + detail)[:900]
        if entry not in picked:
            picked.append(entry)
tail = ' | '.join(l.strip() for l in lines[-12:])[:3000]
for entry in picked[:9]:
    print('::error title=Failed game test::' + entry.replace('%', '%25'))
print('::error title=Game test log tail::' + tail.replace('%', '%25'))
Path('build/failed-game-tests.txt').write_text('\n'.join(picked[:40] + ['Game test log tail: ' + tail]) + '\n')

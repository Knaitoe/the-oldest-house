#!/usr/bin/env python3
"""0.4.849: a script that starts the game reads what the game printed to it, never the game's own logs/latest.log.

The game begins a new latest.log at midnight and packs the old one away beside it. The long run with two players went past midnight once: it
passed, and was called failed because its own first steps were not in the new file. What a started game prints goes into one file, from its
first line to its last. Run with or without --check."""
import pathlib
import re
import sys

if sys.argv[1:] not in ([], ['--check']):
    sys.exit(__doc__)
TOOLS = pathlib.Path(__file__).resolve().parent
starting = {p.name: p.read_text(encoding='utf-8') for p in sorted(TOOLS.glob('*.py'))
            if p != pathlib.Path(__file__).resolve() and 'subprocess.Popen(' in p.read_text(encoding='utf-8')}
if len(starting) < 5:
    sys.exit(f'only {len(starting)} scripts start the game: this check has lost sight of some')
wrong = [f'{name}:{n}' for name, text in starting.items() for n, line in enumerate(text.splitlines(), 1) if re.search(r'latest\.log', line)]
if wrong:
    sys.exit('these read a log the game begins anew at midnight; read what it printed instead: ' + ', '.join(wrong))
print(f'{len(starting)} scripts start the game, and each reads what it printed from the first line on')

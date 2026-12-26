#!/usr/bin/env python3
"""0.4.826: every tool that can check what it made is asked to, several at once.

A tool offers a check by taking --check, itself, through the tool whose main() it calls, or through the finish() or write() it hands its
own description to (tools/redrawn.py, tools/fittings.py; 0.4.840: thirteen of those had never been asked). The build used to name each one
on a line of its own, and seventeen had been left out; one of them no longer made the files that ship. A new tool is asked as soon as it is
there.
It fails if any of them does, and shows what that one said. With names after it, only those are asked: tools/check_all.py draw_king_art.
A verify_ or check_ tool that offers no --check has a line of its own in the build (0.4.840: two had none, and nobody had run them there).
"""
import concurrent.futures
import os
import pathlib
import re
import subprocess
import sys
import time

TOOLS = pathlib.Path(__file__).resolve().parent
named = set(sys.argv[1:])
written = {p.stem: p.read_text(encoding='utf-8') for p in sorted(TOOLS.glob('*.py')) if p != pathlib.Path(__file__).resolve()}


def offers(name):
    if re.search(r'''['"]--check['"]|\b(?:finish|write)\(__doc__\b''', written[name]):
        return True
    return any(tool in written and re.search(rf'^\s+{known}\.main\(\)', written[name], re.M) and offers(tool)
               for tool, known in re.findall(r'^import (\w+) as (\w+)$', written[name], re.M))


offered = [TOOLS / f'{name}.py' for name in written if offers(name) and (not named or name in named)]


def ask(tool):
    start = time.time()
    done = subprocess.run([sys.executable, str(tool), '--check'], cwd=TOOLS.parent, capture_output=True, text=True)
    return tool, done.returncode, (done.stdout + done.stderr).strip(), time.time() - start


if len(offered) < (len(named) or 270):
    sys.exit(f'only {len(offered)} tools offer a check: this one has lost sight of some')
build = (TOOLS.parent / '.github' / 'workflows' / 'build.yml').read_text(encoding='utf-8')
unasked = [name for name in written if re.match('verify_|check_', name) and not offers(name) and f'tools/{name}.py' not in build]
if unasked:
    sys.exit('nobody runs these: give them a line in build.yml: ' + ', '.join(unasked))
failed = []
with concurrent.futures.ThreadPoolExecutor(int(os.environ.get('CHECKS_AT_ONCE') or os.cpu_count() or 2)) as pool:
    for tool, code, said, took in pool.map(ask, offered):
        if code:
            failed.append(tool.name)
            print(f'FAILED {tool.name}\n    ' + said[-2000:].replace('\n', '\n    '), flush=True)
        elif took > 30:
            print(f'{tool.name} took {took:.0f} s', flush=True)
if failed:
    sys.exit(f'{len(failed)} of {len(offered)} tools no longer make what ships: ' + ', '.join(failed))
print(f'{len(offered)} tools still make what ships')

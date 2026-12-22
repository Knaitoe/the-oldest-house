#!/usr/bin/env python3
"""0.4.826: every tool that can check what it made is asked to, several at once.

A tool offers a check by taking --check, itself or through the tool whose main() it calls. The build used to name each one on a line of
its own, and seventeen had been left out; one of them no longer made the files that ship. A new tool is asked as soon as it is there.
It fails if any of them does, and shows what that one said. With names after it, only those are asked: tools/check_all.py draw_king_art.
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
    if re.search(r'''['"]--check['"]''', written[name]):
        return True
    return any(tool in written and re.search(rf'^\s+{known}\.main\(\)', written[name], re.M) and offers(tool)
               for tool, known in re.findall(r'^import (\w+) as (\w+)$', written[name], re.M))


offered = [TOOLS / f'{name}.py' for name in written if offers(name) and (not named or name in named)]


def ask(tool):
    start = time.time()
    done = subprocess.run([sys.executable, str(tool), '--check'], cwd=TOOLS.parent, capture_output=True, text=True)
    return tool, done.returncode, (done.stdout + done.stderr).strip(), time.time() - start


if len(offered) < (len(named) or 240):
    sys.exit(f'only {len(offered)} tools offer a check: this one has lost sight of some')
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

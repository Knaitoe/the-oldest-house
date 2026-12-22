#!/usr/bin/env bash
# Runs one part of the complete native suite (tools/structure_groups.py) and holds it to every case that part declares.
#
#   .github/structure.sh PART MINUTES
set -euo pipefail
part=$1
minutes=$2
log=build/native-gametest-$part.log
mkdir -p build run
printf 'view-distance=3\nsimulation-distance=3\n' > run/server.properties
python3 - <<'PY' &
import pathlib, subprocess, time
folder = pathlib.Path('build/gametest-diagnostics')
folder.mkdir(parents=True, exist_ok=True)
# JVM housekeeping threads; everything else is printed to the log so a stalled game server can be read without downloading the artifact.
quiet = ('GC Thread', 'G1 ', 'CompilerThread', 'VM Thread', 'VM Periodic', 'Signal Dispatcher',
         'Finalizer', 'Reference Handler', 'Common-Cleaner', 'Notification Thread', 'Service Thread',
         'Attach Listener', 'Monitor Deflation', 'JNI global', 'Heap', 'Timer hack thread')
for elapsed in (90, 180):
    time.sleep(90)
    listing = subprocess.check_output(['jps', '-l'], text=True)
    (folder / f'processes-{elapsed}.txt').write_text(listing)
    for process in listing.splitlines():
        if not any(name in process for name in ('BootstrapLauncher', 'devlaunch.Main', 'gametest.Main')):
            continue
        pid = process.split()[0]
        dump = subprocess.run(['jstack', pid], capture_output=True, text=True, timeout=30).stdout
        (folder / f'threads-{elapsed}-{pid}.txt').write_text(dump)
        blocks = [b for b in dump.split('\n\n') if b.strip() and not any(q in b.split('\n')[0] for q in quiet)]
        print(f'::group::Game server threads at {elapsed}s ({process})', flush=True)
        print('\n\n'.join(blocks), flush=True)
        print('::endgroup::', flush=True)
PY
diagnostic=$!
trap 'kill "$diagnostic" 2>/dev/null || true' EXIT
timeout --signal=QUIT --kill-after=20s "${minutes}m" gradle runGameTestServer \
  "-PgameTestNamespaces=$(python3 tools/structure_groups.py namespaces "$part")" --no-daemon -Dorg.gradle.jvmargs=-Xmx1g 2>&1 | tee "$log"
python3 - "$part" "$log" <<'PY'
import re, subprocess, sys
from pathlib import Path
part, log = sys.argv[1], Path(sys.argv[2]).read_text()
passed = re.findall(r'All (\d+) required tests passed', log)
assert 'OutOfMemoryError' not in log, 'The native test server exhausted its heap; failed native chunk saves are not valid verification.'
declared = int(subprocess.check_output(['python3', 'tools/structure_groups.py', 'declared', part], text=True))
assert passed, 'The native server never completed its required tests; a successful process exit is insufficient.'
assert int(passed[-1]) >= declared, f'Only {passed[-1]} native tests completed; {declared} are declared in the part {part}.'
print(f'Native gameplay verified, {part}: {passed[-1]} completed tests, {declared} declared.')
PY

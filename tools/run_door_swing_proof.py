"""Two real clients at the House's front door: A crosses by the handle, B watches from the hall; both capture the swing.

Run under a display, e.g.:
    LIBGL_ALWAYS_SOFTWARE=1 xvfb-run -a -s "-screen 0 1280x1024x24" python3 tools/run_door_swing_proof.py
"""
from pathlib import Path
import os
import signal
import subprocess
import time

ROOT = Path(__file__).resolve().parents[1]
os.chdir(ROOT)
os.environ.setdefault("ALSOFT_DRIVERS", "null")
world = ROOT / "run-door-swing-live"
report = ROOT / "build/door-swing-live-proof"
if (world / "server/world/level.dat").exists() or any((report / name).exists() for name in ("passed.txt", "failed.txt")):
    raise SystemExit("Use a fresh door swing proof world; move the existing world and report aside before rerunning.")
report.mkdir(parents=True, exist_ok=True)
(world / "server").mkdir(parents=True, exist_ok=True)
(world / "server/eula.txt").write_text("eula=true\n")
(world / "server/server.properties").write_text('server-ip=127.0.0.1\nserver-port=25578\nonline-mode=false\nview-distance=5\nsimulation-distance=3\nspawn-protection=0\nspawn-monsters=false\nmax-players=3\nlevel-type=minecraft:flat\ngenerator-settings={"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}],"biome":"minecraft:plains"}\ngenerate-structures=false\nsync-chunk-writes=false\n')
for role in ("a", "b"):
    folder = world / role
    folder.mkdir(parents=True, exist_ok=True)
    (folder / "options.txt").write_text('pauseOnLostFocus:false\nrenderDistance:5\nsimulationDistance:5\nmaxFps:30\nenableVsync:false\nguiScale:2\ntutorialStep:none\nrenderClouds:"false"\n')
processes = []
logs = []
flags = ["-PdoorSwingSocketSmoke", "-PproofClientHeap=1536m"]


def launch(task, name):
    log = open(report / (name + ".log"), "w")
    logs.append(log)
    process = subprocess.Popen(["gradle", task, "--no-daemon", "--max-workers=1", "-Dorg.gradle.jvmargs=-Xmx256m"] + flags, stdout=log, stderr=subprocess.STDOUT, start_new_session=True)
    processes.append(process)
    return process


def text(path):
    return path.read_text(errors="replace") if path.exists() else ""


def wait_for(check, seconds, label):
    until = time.monotonic() + seconds
    while time.monotonic() < until:
        if check():
            return
        if (report / "failed.txt").exists():
            raise RuntimeError(text(report / "failed.txt"))
        for process in processes:
            if process.poll() is not None and process.returncode:
                raise RuntimeError(f"A process stopped with {process.returncode} during {label}")
        if host.poll() is not None:
            raise RuntimeError(f"The server stopped during {label}")
        time.sleep(1)
    raise RuntimeError("Timed out: " + label)


try:
    subprocess.run(["gradle", "classes", "prepareProofServerRun", "prepareProofARun", "prepareProofBRun", "--no-daemon", "--max-workers=2"] + flags, check=True)
    host = launch("runProofServer", "server")
    wait_for(lambda: "Done (" in text(world / "server/logs/latest.log"), 300, "server startup")
    wait_for(lambda: "DOOR SWING SOCKET fixture ready" in text(world / "server/logs/latest.log"), 300, "the door built before any client connects")
    first = launch("runProofA", "client-a")
    wait_for(lambda: "OTHProofA joined the game" in text(world / "server/logs/latest.log"), 400, "A's login")
    second = launch("runProofB", "client-b")
    wait_for(lambda: (report / "passed.txt").exists(), 900, "the handle, both swings and both clients' frames")
    for process in processes:
        process.wait(timeout=120)
    for role in ("A", "B"):
        for which in ("open", "shut"):
            for frame in ("pre", "first", "mid", "last", "after"):
                assert (report / f"{role}-{which}-{frame}.png").stat().st_size > 1000, (role, which, frame)
        assert (report / f"{role}-before.png").stat().st_size > 1000, role
    assert (report / "A-held.png").stat().st_size > 1000
    print(text(report / "passed.txt"), flush=True)
finally:
    for process in processes:
        if process.poll() is None:
            os.killpg(process.pid, signal.SIGTERM)
    for log in logs:
        log.close()
    for name in sorted(report.glob("*.txt")):
        if name.name not in ("A-frames.txt", "B-frames.txt"):
            print("== " + name.name + "\n" + text(name).strip(), flush=True)
    for name in ("server", "client-a", "client-b"):
        lines = [line for line in text(report / (name + ".log")).splitlines() if any(word in line for word in ("DOOR SWING", "Exception", "Caused by", "ERROR", "FAILED"))]
        print(name + ":\n" + "\n".join(lines[-20:]), flush=True)

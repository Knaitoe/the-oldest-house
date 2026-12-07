"""One real client on Tether's hull and on a dance floor: the reader's own arms in first person, frame by frame.

Run under a display, e.g.:
    LIBGL_ALWAYS_SOFTWARE=1 xvfb-run -a -s "-screen 0 1280x1024x24" python3 tools/run_arms_proof.py
The frames, and what was going on in each (frames.txt), are written to build/arms-live-proof.
"""
from pathlib import Path
import os
import signal
import subprocess
import time

ROOT = Path(__file__).resolve().parents[1]
os.chdir(ROOT)
os.environ.setdefault("ALSOFT_DRIVERS", "null")
world = ROOT / "run-arms-live"
report = ROOT / "build/arms-live-proof"
if (world / "server/world/level.dat").exists() or any((report / name).exists() for name in ("passed.txt", "failed.txt")):
    raise SystemExit("Use a fresh arms proof world; move the existing world and report aside before rerunning.")
report.mkdir(parents=True, exist_ok=True)
(world / "server").mkdir(parents=True, exist_ok=True)
(world / "server/eula.txt").write_text("eula=true\n")
flat = '{"layers":[{"block":"minecraft:bedrock","height":1},{"block":"minecraft:dirt","height":2},{"block":"minecraft:grass_block","height":1}],"biome":"minecraft:plains"}'
(world / "server/server.properties").write_text(
    "server-ip=127.0.0.1\nserver-port=25578\nonline-mode=false\nview-distance=6\nsimulation-distance=3\nspawn-protection=0\n"
    "spawn-monsters=false\nmax-players=2\nlevel-type=minecraft:flat\ngenerator-settings=" + flat + "\ngenerate-structures=false\nsync-chunk-writes=false\n")
(world / "a").mkdir(parents=True, exist_ok=True)
(world / "a/options.txt").write_text('pauseOnLostFocus:false\nrenderDistance:6\nsimulationDistance:5\nmaxFps:30\nenableVsync:false\nguiScale:2\ntutorialStep:none\nrenderClouds:"false"\n')
processes = []
logs = []
flags = ["-ParmsSocketSmoke", "-PproofClientHeap=1536m"]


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
    subprocess.run(["gradle", "classes", "prepareProofServerRun", "prepareProofARun", "--no-daemon", "--max-workers=2"] + flags, check=True)
    host = launch("runProofServer", "server")
    wait_for(lambda: "Done (" in text(world / "server/logs/latest.log"), 300, "server startup")
    wait_for(lambda: "ARMS SOCKET fixture ready" in text(world / "server/logs/latest.log"), 300, "the station and the floor built before the client connects")
    client = launch("runProofA", "client-a")
    wait_for(lambda: (report / "passed.txt").exists(), 1200, "the walk and the dance")
    for process in processes:
        process.wait(timeout=120)
    assert any(report.glob("ahead-*.png")) and any(report.glob("dance-*.png")), "frames of the walk and the dance"
    print(text(report / "passed.txt"), flush=True)
finally:
    for process in processes:
        if process.poll() is None:
            os.killpg(process.pid, signal.SIGTERM)
    for log in logs:
        log.close()
    for name in ("server", "client-a"):
        lines = [line for line in text(report / (name + ".log")).splitlines() if any(word in line for word in ("ARMS", "Exception", "Caused by", "ERROR", "FAILED"))]
        print(name + ":\n" + "\n".join(lines[-25:]), flush=True)

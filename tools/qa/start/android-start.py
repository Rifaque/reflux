"""Starts Reflux on one Android device again and again and says how long each step took (PERF-04).

    python -I tools/qa/start/android-start.py --model A142 --runs 10 --out runs.json

The build has to be the debug app (dev.rsxdevelops.reflux.debug), best built with -Preflux.measured=true, which compiles it
as a release is. Reflux says its steps itself, under the log tag RefluxStart (MainActivity.followStart), in milliseconds
after its process started. "cold" ends the process first; "warm" leaves the app with Home and opens it again after ending
only its activity. Nothing is cleared, installed or typed. Look at what is in front on the device before running this.
"""
import argparse, json, re, statistics, subprocess, sys, time

APP = "dev.rsxdevelops.reflux.debug"
ACTIVITY = APP + "/dev.reflux.android.MainActivity"


def adb(serial, *words):
    done = subprocess.run(["adb", "-s", serial, *words], capture_output=True, text=True, encoding="utf-8", errors="replace")
    return done.stdout


def device(model):
    for line in subprocess.run(["adb", "devices"], capture_output=True, text=True).stdout.splitlines()[1:]:
        if line.endswith("\tdevice"):
            serial = line.split("\t")[0]
            if adb(serial, "shell", "getprop", "ro.product.model").strip() == model:
                return serial
    sys.exit(f"no device of model {model}")


def start(serial, kind, wait):
    if kind == "cold":
        adb(serial, "shell", "am", "force-stop", APP)
        time.sleep(1.5)
    else:
        adb(serial, "shell", "input", "keyevent", "KEYCODE_HOME")
        time.sleep(2)
    adb(serial, "logcat", "-c")
    said = adb(serial, "shell", "am", "start", "-W", "-n", ACTIVITY)
    run = {"state": (re.search(r"LaunchState: (\w+)", said) or [None, "?"])[1], "first_frame": int((re.search(r"TotalTime: (\d+)", said) or [0, -1])[1])}
    time.sleep(wait)
    log = adb(serial, "logcat", "-d", "-s", "RefluxStart:D", "ActivityTaskManager:I")
    for line in log.splitlines():
        if "RefluxStart" in line:
            for name, at in re.findall(r"(\w+)=(\d+)", line):
                run.setdefault(name, int(at))
                run[name + "_times"] = run.get(name + "_times", 0) + 1
        drawn = re.search(r"Fully drawn " + re.escape(APP) + r".*?: \+(?:(\d+)s)?(\d+)ms", line)
        if drawn:
            run["fully_drawn"] = int(drawn[1] or 0) * 1000 + int(drawn[2])
    return run


def main():
    ask = argparse.ArgumentParser()
    ask.add_argument("--model", required=True)
    ask.add_argument("--runs", type=int, default=10)
    ask.add_argument("--kind", choices=("cold", "warm"), default="cold")
    ask.add_argument("--wait", type=float, default=8)
    ask.add_argument("--out")
    asked = ask.parse_args()
    serial = device(asked.model)
    adb(serial, "shell", "setprop", "log.tag.RefluxStart", "DEBUG")
    runs = []
    for _ in range(asked.runs):
        runs.append(start(serial, asked.kind, asked.wait))
        print(runs[-1], flush=True)
    if asked.out:
        json.dump(runs, open(asked.out, "w", encoding="utf-8"), indent=1)
    names = [n for n in dict.fromkeys(n for r in runs for n in r) if n != "state" and not n.endswith("_times")]
    print(f"| step | n | median | p90 | min | max |")
    for name in names:
        had = sorted(r[name] for r in runs if name in r)
        print(f"| {name} | {len(had)} | {statistics.median(had):.0f} | {had[min(len(had) - 1, round(0.9 * (len(had) - 1)))]} | {had[0]} | {had[-1]} |")


main()

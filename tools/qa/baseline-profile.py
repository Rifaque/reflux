"""Turns what Android recorded about a run of Reflux into android/app/src/main/baseline-prof.txt.

Android compiles what the profile names when Reflux is installed or updated, instead of learning it over days of use. How to
record one, on a device with a library of its own and Android 11 or later (docs/release/RELEASE.md, "The start profile"):

    ./gradlew :android:app:assembleDebug -Preflux.measured=names    and install it
    walk through the pages by hand or with key events, then start it a few times
    adb shell cmd package dump-profiles dev.rsxdevelops.reflux.debug
    adb pull /data/misc/profman/dev.rsxdevelops.reflux.debug-primary.prof.txt recorded.txt
    python tools/qa/baseline-profile.py recorded.txt

Only names of classes and methods are in the file; nothing of the library or the device.
"""
import re
import sys
from pathlib import Path

PLAIN = {"void": "V", "boolean": "Z", "byte": "B", "char": "C", "short": "S", "int": "I", "long": "J", "float": "F", "double": "D"}
OUT = Path(__file__).resolve().parents[2] / "android/app/src/main/baseline-prof.txt"
SECTIONS = {"hot methods": "H", "startup methods": "S", "post startup methods": "P", "classes": "L"}
METHOD = re.compile(r"^(\S+) (\S+)\.([^.\s(]+)\((.*)\)$")


def descriptor(name):
    name = name.strip()
    arrays = 0
    while name.endswith("[]"):
        name, arrays = name[:-2], arrays + 1
    return "[" * arrays + (PLAIN.get(name) or "L" + name.replace(".", "/") + ";")


def left_out(rule):
    """Names the compiler makes up, which differ from one build to the next, and Android's libraries, which bring their own profile."""
    return "ExternalSynthetic" in rule or "$$Lambda" in rule or rule.startswith("Landroidx/")


def entries(line):
    """A line holds one entry, or several; a method's inline caches stand in brackets behind it."""
    line = re.sub(r"\)\[[^\]]*\]", ")", line.strip())
    depth, start = 0, 0
    for at, sign in enumerate(line):
        depth += (sign == "(") - (sign == ")")
        if sign == "," and depth == 0:
            yield line[start:at].strip()
            start = at + 1
    yield line[start:].strip()


def read(path):
    methods, classes, section, odd = {}, set(), None, 0
    for line in path.read_text(encoding="utf-8", errors="replace").splitlines():
        head = re.match(r"^\s*(hot methods|startup methods|post startup methods|classes):(.*)$", line)
        if head:
            section, line = SECTIONS[head.group(1)], head.group(2)
        elif not line.startswith("\t"):
            section = None
        if section is None:
            continue
        for entry in entries(line):
            if not entry:
                continue
            if section == "L":
                classes.add(descriptor(entry))
                continue
            found = METHOD.match(entry)
            if not found:
                odd += 1
                continue
            result, owner, name, taken = found.groups()
            rule = f"{descriptor(owner)}->{name}({''.join(descriptor(one) for one in taken.split(',') if one.strip())}){descriptor(result)}"
            methods.setdefault(rule, set()).add(section)
    return methods, classes, odd


def main():
    methods, classes, odd = read(Path(sys.argv[1]))
    # What ran only once, after the start, is not worth the room it takes compiled.
    kept = {rule: flags for rule, flags in methods.items() if flags & {"H", "S"} and not left_out(rule)}
    classes = {one for one in classes if not left_out(one)}
    lines = sorted("".join(flag for flag in "HSP" if flag in flags) + rule for rule, flags in kept.items()) + sorted(classes)
    OUT.write_text("\n".join(lines) + "\n", encoding="utf-8", newline="\n")
    print(f"{len(kept)} methods of {len(methods)}, {len(classes)} classes, {odd} lines not understood; {OUT.stat().st_size // 1024} KB")


if __name__ == "__main__":
    main()

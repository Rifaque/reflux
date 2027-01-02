"""The newest published Windows installer older than the one given, fetched from its release and held to its record's SHA-256.

    python -I tools/packaging/windows/earlier_setup.py out/reflux-<version>-windows-x64-setup.exe FOLDER

Prints its path on the last line. For the check of an update (setup.ps1): what a person has is a published file, not one made here.
"""
import hashlib
import json
import pathlib
import re
import sys
import urllib.request

ORDER = {"alpha": 0, "beta": 1, "rc": 2, None: 3}


def key(version):
    m = re.fullmatch(r"(\d+)\.(\d+)\.(\d+)(?:-(alpha|beta|rc)\.(\d+))?", version)
    if not m:
        raise SystemExit(f"not a version: {version}")
    return int(m[1]), int(m[2]), int(m[3]), ORDER[m[4]], int(m[5] or 0)


def main(setup, folder):
    version = re.fullmatch(r"reflux-(.+)-windows-x64-setup\.exe", pathlib.PureWindowsPath(setup).name)[1]
    records = [json.loads(p.read_text(encoding="utf-8")) for p in (pathlib.Path(__file__).parents[3] / "release" / "published").glob("*.json")]
    found = [
        (r, a) for r in records for a in r["artifacts"]
        if a["platform"] == "windows" and a["kind"] == "setup" and key(r["version"]) < key(version)
    ]
    if not found:
        raise SystemExit(f"no published Windows installer is older than {version}")
    record, file = max(found, key=lambda pair: (key(pair[0]["version"]), pair[0].get("revision", 1)))
    target = pathlib.Path(folder)
    target.mkdir(parents=True, exist_ok=True)
    with urllib.request.urlopen(f"{record['repository']}/releases/download/{record['tag']}/{file['name']}", timeout=120) as answer:
        content = answer.read()
    if hashlib.sha256(content).hexdigest() != file["sha256"]:
        raise SystemExit(f"{file['name']} is not the published file")
    path = target / file["name"]
    path.write_bytes(content)
    print(path.resolve())


main(*sys.argv[1:])

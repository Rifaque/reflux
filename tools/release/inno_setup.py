#!/usr/bin/env python3
"""Fetches and installs the pinned Inno Setup that builds Reflux's Windows installer (docs/release/RELEASE.md, "The Windows installer").

    python -I tools/release/inno_setup.py --dir DIR

Windows only. Reads desktop/app/packaging/windows/inno-setup.properties, downloads exactly that file, refuses any other
SHA-256 and any Authenticode signature that is not valid and the named publisher's, and installs it silently into DIR
for the current user (no shortcuts, no file association, no administrator). Prints the compiler's path, last, alone on
its line: what -Preflux.iscc or REFLUX_ISCC is given.
"""
import argparse
import hashlib
import pathlib
import subprocess
import sys
import tempfile
import urllib.request

ROOT = pathlib.Path(__file__).resolve().parents[2]
PIN = ROOT / "desktop" / "app" / "packaging" / "windows" / "inno-setup.properties"


def read_pin(text: str) -> dict:
    """The pin's values; refuses one that could fetch anything but a named file over HTTPS."""
    pin = {}
    for line in text.splitlines():
        if "=" in line and not line.lstrip().startswith("#"):
            key, value = line.split("=", 1)
            pin[key.strip()] = value.strip()
    missing = [k for k in ("version", "url", "sha256", "publisher") if not pin.get(k)]
    if missing:
        sys.exit("the Inno Setup pin lacks " + ", ".join(missing))
    if not pin["url"].startswith("https://github.com/jrsoftware/issrc/releases/download/"):
        sys.exit("the Inno Setup pin is not Inno Setup's own release: " + pin["url"])
    if len(pin["sha256"]) != 64 or any(c not in "0123456789abcdef" for c in pin["sha256"]):
        sys.exit("the Inno Setup pin's sha256 is not one")
    return pin


def fetch(url: str, sha256: str, target: pathlib.Path, attempts: int = 3) -> None:
    """Downloads [url] to [target], kept only with [sha256]."""
    said = ""
    for _ in range(attempts):
        try:
            with urllib.request.urlopen(url, timeout=120) as response:
                data = response.read()
        except OSError as problem:
            said = str(problem)
            continue
        digest = hashlib.sha256(data).hexdigest()
        if digest == sha256:
            target.write_bytes(data)
            return
        said = "SHA-256 %s (%d bytes), pinned %s" % (digest, len(data), sha256)
    sys.exit("could not fetch %s: %s" % (url, said))


def check_signature(path: pathlib.Path, publisher: str) -> None:
    script = "$s = Get-AuthenticodeSignature -LiteralPath $args[0]; $s.Status; $s.SignerCertificate.GetNameInfo('SimpleName', $false)"
    done = subprocess.run(["powershell", "-NoProfile", "-NonInteractive", "-Command", "& {" + script + "} '" + str(path).replace("'", "''") + "'"],
                          capture_output=True, text=True)
    said = [line.strip() for line in done.stdout.splitlines() if line.strip()]
    if said != ["Valid", publisher]:
        sys.exit("%s is not validly signed by %s: %s %s" % (path.name, publisher, said, done.stderr.strip()))


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    parser.add_argument("--dir", required=True)
    args = parser.parse_args()
    if sys.platform != "win32":
        sys.exit("Inno Setup runs on Windows only")
    pin = read_pin(PIN.read_text(encoding="utf-8"))
    folder = pathlib.Path(args.dir).resolve()
    with tempfile.TemporaryDirectory() as scratch:
        installer = pathlib.Path(scratch) / pin["url"].rsplit("/", 1)[1]
        fetch(pin["url"], pin["sha256"], installer)
        check_signature(installer, pin["publisher"])
        done = subprocess.run([str(installer), "/VERYSILENT", "/SUPPRESSMSGBOXES", "/NORESTART", "/CURRENTUSER", "/NOICONS",
                               "/TASKS=", "/DIR=" + str(folder)], timeout=600)
        if done.returncode != 0:
            sys.exit("Inno Setup's installer ended with %d" % done.returncode)
    compiler = folder / "ISCC.exe"
    if not compiler.is_file():
        sys.exit("Inno Setup was installed, but %s is not there" % compiler)
    print("Inno Setup %s" % pin["version"])
    print(compiler)
    return 0


if __name__ == "__main__":
    sys.exit(main())

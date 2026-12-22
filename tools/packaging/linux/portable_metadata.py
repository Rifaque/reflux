#!/usr/bin/env python3
"""The desktop entry, AppStream metainfo and icon of the AppImage and the Flatpak (docs/release/LINUX-PACKAGES.md), from
desktop/app/packaging/linux/portable and the Linux archive's own icon, written under OUT as an installed prefix has them.

    python3 -I tools/packaging/linux/portable_metadata.py ARCHIVE OUT

The release's version is the archive's name's, its date that of the version's heading in CHANGELOG.md (the Unreleased
section has none: the date is then SOURCE_DATE_EPOCH's, so the same inputs always give the same bytes)."""
import datetime
import os
import pathlib
import re
import sys
import tarfile

ROOT = pathlib.Path(__file__).resolve().parents[3]
TEMPLATES = ROOT / "desktop/app/packaging/linux/portable"
ID = "dev.rsxdevelops.reflux"
ARCHIVE_NAME = re.compile(r"reflux-(\d+\.\d+\.\d+(?:-[0-9A-Za-z.]+)?)-linux-x64\.tar\.gz")


def version_of(archive: str) -> str:
    match = ARCHIVE_NAME.fullmatch(os.path.basename(archive))
    if not match:
        sys.exit("not a Reflux Linux archive: " + os.path.basename(archive))
    return match.group(1)


def release_date(changelog: str, version: str, epoch: int) -> str:
    match = re.search(r"(?m)^## %s\s+[—-]\s+(\d{4}-\d{2}-\d{2})\s*$" % re.escape(version), changelog)
    return match.group(1) if match else datetime.datetime.fromtimestamp(epoch, datetime.timezone.utc).strftime("%Y-%m-%d")


def metainfo(template: str, version: str, date: str) -> str:
    # AppStream sorts a pre-release before its release with "~", as the .deb and the RPM do.
    values = {"@VERSION@": version.replace("-", "~", 1), "@DATE@": date, "@TYPE@": "development" if "-" in version else "stable"}
    for key, value in values.items():
        template = template.replace(key, value)
    return template


def write(out: pathlib.Path, name: str, data: bytes) -> None:
    target = out / name
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_bytes(data)
    target.chmod(0o644)


def stage(archive: str, out: pathlib.Path, epoch: int) -> None:
    version = version_of(archive)
    date = release_date((ROOT / "CHANGELOG.md").read_text(encoding="utf-8"), version, epoch)
    with tarfile.open(archive) as tar:
        icon = tar.extractfile("reflux-%s-linux-x64/lib/Reflux.png" % version).read()
    # The icon theme's folder has to be the picture's own size, which a PNG says in its header.
    size = int.from_bytes(icon[16:20], "big")
    write(out, "share/icons/hicolor/%dx%d/apps/%s.png" % (size, size, ID), icon)
    write(out, "share/applications/%s.desktop" % ID, (TEMPLATES / (ID + ".desktop")).read_bytes().replace(b"\r\n", b"\n"))
    template = (TEMPLATES / (ID + ".metainfo.xml")).read_text(encoding="utf-8")
    write(out, "share/metainfo/%s.metainfo.xml" % ID, metainfo(template, version, date).encode("utf-8"))


if __name__ == "__main__":
    stage(sys.argv[1], pathlib.Path(sys.argv[2]), int(os.environ.get("SOURCE_DATE_EPOCH", "315532800")))

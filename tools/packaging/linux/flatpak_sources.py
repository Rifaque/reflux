#!/usr/bin/env python3
"""Copies the source archives a Flatpak manifest pins out of flatpak-builder's download folder, each checked against its
pin, as <module>-<file> (build-flatpak.sh's source bundle).

    python3 -I flatpak_sources.py MANIFEST STATE_DOWNLOADS OUT
"""
import hashlib
import json
import pathlib
import shutil
import sys


def pinned(manifest: dict) -> list:
    """(module, url, sha256) of every source fetched from elsewhere; a source without a digest is refused."""
    found = []
    for module in manifest["modules"]:
        for source in module["sources"]:
            if "url" in source:
                if len(source.get("sha256", "")) != 64:
                    sys.exit("%s: %s has no SHA-256" % (module["name"], source["url"]))
                found.append((module["name"], source["url"], source["sha256"]))
    return found


def collect(manifest: dict, downloads: pathlib.Path, out: pathlib.Path) -> None:
    for module, url, digest in pinned(manifest):
        name = url.rsplit("/", 1)[-1]
        file = downloads / digest / name
        if not file.is_file() or hashlib.sha256(file.read_bytes()).hexdigest() != digest:
            sys.exit("%s: %s is not downloaded or not the pinned file" % (module, name))
        shutil.copyfile(file, out / ("%s-%s" % (module, name)))


if __name__ == "__main__":
    collect(json.loads(pathlib.Path(sys.argv[1]).read_text(encoding="utf-8")), pathlib.Path(sys.argv[2]), pathlib.Path(sys.argv[3]))

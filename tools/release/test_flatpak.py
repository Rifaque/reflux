"""The Flatpak manifest against what else states the same things: the pinned sources, release.py, and the documented
permissions (docs/release/LINUX-PACKAGES.md, "The Flatpak").

    python -I -m unittest discover -s tools/release -p 'test_*.py'
"""
import json
import pathlib
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]


def read(path):
    return (ROOT / path).read_text(encoding="utf-8")


MANIFEST = json.loads(read("desktop/app/packaging/linux/flatpak/dev.rsxdevelops.reflux.json"))


class Flatpak(unittest.TestCase):
    def test_every_permission_is_documented_with_its_reason(self):
        section = read("docs/release/LINUX-PACKAGES.md").split("### Permissions")[1].split("###")[0]
        documented = sorted(line.split("`")[1] for line in section.splitlines() if line.startswith("| `--"))
        self.assertEqual(sorted(MANIFEST["finish-args"]), documented)

    def test_no_part_of_the_home_folder_is_granted(self):
        self.assertFalse([a for a in MANIFEST["finish-args"] if a.startswith("--filesystem")])

    def test_libraries_also_built_for_windows_are_the_same_archives(self):
        pins = {}
        for line in read("tools/libmpv/sources.txt").splitlines():
            parts = line.split()
            if len(parts) == 4 and not line.startswith("#"):
                pins[parts[3]] = parts[2]
        own = []
        for module in MANIFEST["modules"]:
            for source in module["sources"]:
                if "url" in source:
                    self.assertRegex(source["sha256"], r"^[0-9a-f]{64}$")
                    if source["url"] in pins:
                        self.assertEqual(pins[source["url"]], source["sha256"], source["url"])
                    else:
                        own.append(module["name"])
        self.assertEqual(["libXpresent", "libsecret"], own)

    def test_the_release_manifest_names_the_runtime_the_flatpak_needs(self):
        needs = '"depends": "%s//%s"' % (MANIFEST["runtime"], MANIFEST["runtime-version"])
        self.assertIn(needs, read("tools/release/release.py"))


if __name__ == "__main__":
    unittest.main()

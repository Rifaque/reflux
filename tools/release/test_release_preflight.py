"""release-preflight.sh, run against a made-up repository and a made-up `gh`. Nothing outside a temporary folder is read or changed.

    python -I -m unittest discover -s tools/release -p 'test_*.py'
"""
import os
import pathlib
import shutil
import subprocess
import tempfile
import unittest

SCRIPT = pathlib.Path(__file__).with_name("release-preflight.sh")
GIT = shutil.which("git")
# On Windows the `bash` on the path can be WSL's, which sees other folders: take the one that comes with Git.
_beside_git = pathlib.Path(GIT).resolve().parents[1] / "bin/bash.exe" if GIT else None
BASH = str(_beside_git) if os.name == "nt" and _beside_git and _beside_git.exists() else shutil.which("bash")

GH = """#!/usr/bin/env bash
case "$*" in
    *artifacts*) echo "release release-notes";;
    *ci.yml*) echo 1;;
    *actions/runs/*) echo ".github/workflows/release.yml workflow_dispatch completed success $SHA";;
    *) exit 1;;
esac
"""


@unittest.skipUnless(GIT and BASH, "needs git and bash")
class ReleasePreflightTest(unittest.TestCase):
    def setUp(self):
        self.dir = pathlib.Path(tempfile.mkdtemp(prefix="reflux-preflight-"))
        self.addCleanup(shutil.rmtree, self.dir, onerror=lambda f, p, _: (os.chmod(p, 0o700), f(p)))
        self.env = {**os.environ, "GIT_CONFIG_GLOBAL": os.devnull, "GIT_CONFIG_NOSYSTEM": "1"}

    def git(self, *args):
        who = ("-c", "user.name=Test", "-c", "user.email=test@example.invalid", "-c", "core.autocrlf=false")
        return subprocess.run([GIT, *who, *args], cwd=self.dir / "work", env=self.env, check=True, capture_output=True, text=True).stdout.strip()

    def preflight(self, changelog, properties="", published=()):
        (self.dir / "work").mkdir()
        subprocess.run([GIT, "init", "-q", "--bare", str(self.dir / "origin.git")], env=self.env, check=True)
        self.git("init", "-q")
        self.git("remote", "add", "origin", str(self.dir / "origin.git"))
        (self.dir / "work/gradle.properties").write_text("reflux.version=0.9.0-beta.9\n" + properties, encoding="utf-8", newline="\n")
        if changelog is not None:
            (self.dir / "work/CHANGELOG.md").write_text(changelog, encoding="utf-8", newline="\n")
        self.git("add", "-A")
        self.git("commit", "-q", "-m", "release")
        self.git("push", "-q", "origin", "HEAD:refs/heads/main", "HEAD:refs/heads/beta-9")
        tools = self.dir / "bin"
        tools.mkdir()
        (tools / "gh").write_text(GH, encoding="utf-8", newline="\n")
        (tools / "gh").chmod(0o755)
        for name in published:
            (self.dir / "work/release/published").mkdir(parents=True, exist_ok=True)
            (self.dir / "work/release/published" / (name + ".json")).write_text("{}", encoding="utf-8")
            self.git("tag", "-a", "v" + name, "-m", name)
            self.git("push", "-q", "origin", "refs/tags/v" + name)
        env = {**self.env, "SHA": self.git("rev-parse", "HEAD"), "PATH": str(tools) + os.pathsep + os.environ["PATH"]}
        return subprocess.run([BASH, str(SCRIPT), "0.9.0-beta.9", "1"], cwd=self.dir / "work", env=env, capture_output=True, text=True, encoding="utf-8")

    def test_a_section_at_the_top_of_a_long_changelog_is_found(self):
        """`git show | grep -q` under pipefail said it was missing: always with a file longer than a pipe holds, now and then with ours."""
        ran = self.preflight("# Changelog\n\n## 0.9.0-beta.9 - today\n\n" + "- An older change.\n" * 200_000)
        self.assertIn("ok    CHANGELOG.md has its section", ran.stdout)
        self.assertIn("PREFLIGHT PASSED", ran.stdout)
        self.assertEqual(0, ran.returncode, ran.stdout + ran.stderr)

    def test_a_changelog_without_the_section_is_refused(self):
        ran = self.preflight("# Changelog\n\n## 0.9.0-beta.8 - before\n\n- Made ready for 0.9.0-beta.9 \n")
        self.assertIn("has no '## 0.9.0-beta.9' section", ran.stdout)
        self.assertIn("PREFLIGHT FAILED", ran.stdout)
        self.assertEqual(1, ran.returncode)

    def test_a_second_build_is_held_to_its_own_tag_and_record(self):
        ran = self.preflight("# Changelog\n\n## 0.9.0-beta.9 - today\n\n- x\n", "reflux.release.revision=2\n", ["0.9.0-beta.9"])
        self.assertIn("v0.9.0-beta.9-r2 not made yet", ran.stdout)
        self.assertIn("PREFLIGHT PASSED: v0.9.0-beta.9-r2", ran.stdout)

    def test_a_published_version_is_not_published_again_as_itself(self):
        ran = self.preflight("# Changelog\n\n## 0.9.0-beta.9 - today\n\n- x\n", "", ["0.9.0-beta.9"])
        self.assertIn("release/published/0.9.0-beta.9.json exists", ran.stdout)
        self.assertEqual(1, ran.returncode)

    def test_a_commit_without_a_changelog_is_refused(self):
        ran = self.preflight(None)
        self.assertIn("cannot be read", ran.stdout)
        self.assertEqual(1, ran.returncode)


if __name__ == "__main__":
    unittest.main()

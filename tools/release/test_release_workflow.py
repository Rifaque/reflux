"""Self-test of release.yml's branch and tag rules (docs/release/RELEASE.md, "Release system").

    python -I -m unittest discover -s tools/release -p 'test_*.py'

Takes the shell of three steps out of the workflow text and runs it with bash in a throwaway repository, as GitHub does
(bash -e), to check which branch may build a candidate and where a release or a candidate's tag may sit:
a candidate on beta-3 or main for any version, on beta-4 only for a beta (0.9.0-beta.N), on rc-1 only for a release
candidate (1.0.0-rc.N); a tag on main or its
hotfix branch, and on rc-1 only for a release candidate; never a stable version's tag on rc-1.
Skipped where bash or git is missing.
"""
import os
import pathlib
import re
import shutil
import subprocess
import tempfile
import unittest

WORKFLOW = pathlib.Path(__file__).resolve().parents[2] / ".github/workflows/release.yml"
BASH = shutil.which("bash")
GIT = shutil.which("git")


def step_script(name: str) -> str:
    """The `run: |` text of the step called `name`."""
    lines = WORKFLOW.read_text(encoding="utf-8").splitlines()
    start = next(i for i, line in enumerate(lines) if line.strip() == "- name: " + name)
    i = next(j for j in range(start, len(lines)) if lines[j].strip() == "run: |")
    indent = len(lines[i]) - len(lines[i].lstrip())
    body = []
    for line in lines[i + 1:]:
        if line.strip() and len(line) - len(line.lstrip()) <= indent:
            break
        body.append(line[indent + 2:])
    return "\n".join(body) + "\n"


CANDIDATE = "The candidate is a version not yet released"
RELEASE_TAG = "The tag is the version"
PROMOTE_TAG = "The tag and the candidate are the same commit"


@unittest.skipUnless(BASH and GIT, "needs bash and git")
class Workflow(unittest.TestCase):
    def sh(self, cwd, script, **env):
        full = dict(os.environ, GIT_CONFIG_GLOBAL=os.devnull, GIT_CONFIG_SYSTEM=os.devnull, **env)
        return subprocess.run([BASH, "-e", "-c", script], cwd=cwd, env=full, capture_output=True, text=True)

    def git(self, cwd, *args):
        done = subprocess.run([GIT, "-c", "user.name=t", "-c", "user.email=t@t", "-c", "commit.gpgsign=false", "-c", "tag.gpgsign=false", *args],
                              cwd=cwd, capture_output=True, text=True)
        self.assertEqual(done.returncode, 0, done.stderr)
        return done.stdout.strip()

    def repo(self, version, changelog=True, on=("rc-1",), tag=True):
        """A repository whose HEAD (version `version`) is on the branches in `on` (as origin/<branch>), tagged v<version> if `tag`."""
        tmp = tempfile.TemporaryDirectory()
        self.addCleanup(tmp.cleanup)
        d = tmp.name
        self.git(d, "init", "-q", "-b", "work")
        pathlib.Path(d, "gradle.properties").write_text("reflux.version=%s\n" % version)
        pathlib.Path(d, "CHANGELOG.md").write_text("# Changelog\n\n## Unreleased\n\n%s" % ("## %s — 2026-12-10\n" % version if changelog else ""))
        self.git(d, "add", ".")
        self.git(d, "commit", "-q", "-m", "x")
        for branch in on:
            self.git(d, "update-ref", "refs/remotes/origin/" + branch, "HEAD")
        if tag:
            self.git(d, "tag", "-a", "v" + version, "-m", "v" + version)
        return d

    def candidate(self, version, ref):
        d = self.repo(version, tag=False)
        return self.sh(d, step_script(CANDIDATE), GITHUB_REF=ref, TAG="", RUN="")

    def test_a_candidate_is_built_on_beta_3_and_main_whatever_the_version(self):
        for ref in ("refs/heads/beta-3", "refs/heads/main"):
            for version in ("0.9.0-beta.4", "1.0.0-rc.1", "1.0.0"):
                self.assertEqual(self.candidate(version, ref).returncode, 0, (ref, version))

    def test_a_candidate_is_built_on_rc_1_for_a_release_candidate_only(self):
        self.assertEqual(self.candidate("1.0.0-rc.1", "refs/heads/rc-1").returncode, 0)
        self.assertEqual(self.candidate("1.0.0-rc.12", "refs/heads/rc-1").returncode, 0)
        for version in ("0.9.0-beta.4", "0.9.0-alpha.3", "1.0.0", "1.0.1"):
            done = self.candidate(version, "refs/heads/rc-1")
            self.assertNotEqual(done.returncode, 0, version)
            self.assertIn("rc-1 builds release candidates", done.stdout)

    def test_a_candidate_is_built_on_beta_4_for_a_beta_only(self):
        """UPD-12: Beta 4's own branch builds Beta 4; a release candidate or a stable version is refused there."""
        for version in ("0.9.0-beta.4", "0.9.0-beta.12"):
            self.assertEqual(self.candidate(version, "refs/heads/beta-4").returncode, 0, version)
        for version in ("1.0.0-rc.1", "1.0.0", "0.9.0-alpha.3"):
            done = self.candidate(version, "refs/heads/beta-4")
            self.assertNotEqual(done.returncode, 0, version)
            self.assertIn("beta-4 builds betas", done.stdout)

    def test_no_other_branch_builds_a_candidate(self):
        for ref in ("refs/heads/feature", "refs/heads/rc-2", "refs/heads/hotfix/1.0.1", "refs/tags/v1.0.0-rc.1", "refs/pull/1/merge"):
            done = self.candidate("1.0.0-rc.1", ref)
            self.assertNotEqual(done.returncode, 0, ref)
            self.assertIn("a candidate is built from", done.stdout)

    def test_a_candidate_still_needs_its_version_unreleased_and_changelogged(self):
        d = self.repo("1.0.0-rc.1", tag=True)
        done = self.sh(d, step_script(CANDIDATE), GITHUB_REF="refs/heads/rc-1", TAG="", RUN="")
        self.assertIn("v1.0.0-rc.1 exists already", done.stdout)
        self.assertNotEqual(done.returncode, 0)
        d = self.repo("1.0.0-rc.1", changelog=False, tag=False)
        done = self.sh(d, step_script(CANDIDATE), GITHUB_REF="refs/heads/rc-1", TAG="", RUN="")
        self.assertIn("no section for 1.0.0-rc.1", done.stdout)
        self.assertNotEqual(done.returncode, 0)
        d = self.repo("1.0.0-rc.1", tag=False)
        done = self.sh(d, step_script(CANDIDATE), GITHUB_REF="refs/heads/rc-1", TAG="v1.0.0-rc.1", RUN="")
        self.assertIn("a candidate is built without a tag", done.stdout)
        self.assertNotEqual(done.returncode, 0)

    def release_tag(self, version, on):
        d = self.repo(version, on=on)
        return self.sh(d, step_script(RELEASE_TAG), TAG="v" + version)

    def test_a_release_tag_is_on_main_or_its_hotfix_branch(self):
        for version, on in (("1.0.0", ("main",)), ("1.0.0-rc.1", ("main",)), ("1.0.1", ("hotfix/1.0.1",))):
            self.assertEqual(self.release_tag(version, on).returncode, 0, (version, on))

    def test_a_release_candidates_tag_may_be_on_rc_1_and_nothing_else_may(self):
        self.assertEqual(self.release_tag("1.0.0-rc.1", ("rc-1",)).returncode, 0)
        for version in ("1.0.0", "1.0.1", "0.9.0-beta.4"):
            done = self.release_tag(version, ("rc-1",))
            self.assertNotEqual(done.returncode, 0, version)
            self.assertIn("is on none of main", done.stdout)
        self.assertNotEqual(self.release_tag("1.0.0-rc.1", ("beta-3", "feature")).returncode, 0)
        self.assertNotEqual(self.release_tag("0.9.0-beta.4", ("beta-4",)).returncode, 0, "a beta is tagged on main")

    def test_a_release_tag_must_still_be_annotated_matching_and_on_the_built_commit(self):
        d = self.repo("1.0.0-rc.1", on=("rc-1",), tag=False)
        self.git(d, "tag", "v1.0.0-rc.1")  # lightweight
        self.assertIn("not an annotated tag", self.sh(d, step_script(RELEASE_TAG), TAG="v1.0.0-rc.1").stdout)
        d = self.repo("1.0.0-rc.1", on=("rc-1",))
        self.assertIn("is not v1.0.0-rc.1", self.sh(d, step_script(RELEASE_TAG), TAG="v1.0.0-rc.2").stdout)

    def promotion(self, version, on):
        d = self.repo(version, on=on)
        # the step reads the run through `gh`; stop before it with a tag that is not on a numeric run
        return self.sh(d, step_script(PROMOTE_TAG), TAG="v" + version, RUN="x", GH_TOKEN="")

    def test_promotion_checks_the_same_branch_rule(self):
        done = self.promotion("1.0.0-rc.1", ("rc-1",))
        self.assertIn("not a run: x", done.stdout)  # got past the tag checks, stopped at the run
        done = self.promotion("1.0.0-rc.1", ("main",))
        self.assertIn("not a run: x", done.stdout)
        for version in ("1.0.0", "0.9.0-beta.4"):
            done = self.promotion(version, ("rc-1",))
            self.assertIn("is not on main", done.stdout, version)
            self.assertNotEqual(done.returncode, 0)


if __name__ == "__main__":
    unittest.main()

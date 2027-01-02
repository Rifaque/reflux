"""Self-test of release.yml's branch and tag rules (docs/release/RELEASE.md, "Release system").

    python -I -m unittest discover -s tools/release -p 'test_*.py'

Takes the shell of three steps out of the workflow text and runs it with bash in a throwaway repository, as GitHub does
(bash -e), to check which branch may build a candidate and where a release or a candidate's tag may sit:
a candidate on main for any version, on beta-4, beta-5 and beta-6 only for a beta (0.9.0-beta.N), on rc-1 only for a release
candidate (1.0.0-rc.N); a tag on main or its
hotfix branch, and on rc-1 only for a release candidate; never a stable version's tag on rc-1.
Skipped where bash or git is missing.

Modes evaluates every job's and step's `if` for each way the workflow is started: which of them run for a push, a release, a
candidate, a promotion, and an Android-only candidate, whose run must build, stage and draft nothing for a desktop.
"""
import os
import pathlib
import re
import shutil
import subprocess
import tempfile
import unittest

WORKFLOW = pathlib.Path(__file__).resolve().parents[2] / ".github/workflows/release.yml"


def find_bash():
    """On Windows Git's own bash: the one a bare "bash" finds there may be WSL's, which knows no Windows path."""
    git = shutil.which("git")
    if os.name == "nt" and git:
        home = pathlib.Path(subprocess.run([git, "--exec-path"], capture_output=True, text=True).stdout.strip()).parents[2]
        if (home / "bin/bash.exe").is_file():
            return str(home / "bin/bash.exe")
    return shutil.which("bash")


BASH = find_bash()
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


def evaluate(expression: str, inputs: dict, needs: dict) -> bool:
    """A job's or step's `if`, for the operators this workflow uses: && || ! == !=, inputs, needs and cancelled()."""
    text = expression.strip()
    if text.startswith("${{"):
        text = text[3:].removesuffix("}}")
    values = {"cancelled()": "False"}
    for name in re.findall(r"inputs\.(\w+)", text):
        values["inputs." + name] = repr(inputs.get(name, ""))  # GitHub: an input that was not given equals ''
    for name in re.findall(r"needs\.(\w+)\.result", text):
        values["needs.%s.result" % name] = repr(needs[name])
    for name in re.findall(r"steps\.[\w.-]+", text):
        values[name] = "''"  # a step's output, as if it had given none
    for name in sorted(values, key=len, reverse=True):
        text = text.replace(name, values[name])
    text = re.sub(r"!(?!=)", " not ", text).replace("&&", " and ").replace("||", " or ")
    return bool(eval(text.strip(), {"__builtins__": {}}))


def jobs() -> dict:
    """Every job of the workflow: its `if`, its needs, and its steps as (name or action, if, text)."""
    lines = WORKFLOW.read_text(encoding="utf-8").splitlines()
    lines = lines[lines.index("jobs:") + 1:]
    found, job, step = {}, None, None
    for line in lines:
        if re.fullmatch(r"  [a-z]+:", line):
            job = found.setdefault(line.strip()[:-1], {"if": None, "needs": [], "steps": []})
            step = None
        elif line.startswith("    if: "):
            job["if"] = line[8:]
        elif line.startswith("    needs: "):
            job["needs"] = re.findall(r"\w+", line[11:])
        elif line.startswith("      - "):
            step = {"name": line[8:].removeprefix("name: "), "if": None, "text": ""}
            job["steps"].append(step)
        if step is not None and not line.lstrip().startswith("#"):
            step["text"] += line + "\n"
            m = re.match(r"(?:      - |        )if: (.*)", line)
            if m:
                step["if"] = m.group(1)
    return found


def ran(inputs: dict) -> dict:
    """The jobs that run when the workflow is started with `inputs`, each with the steps it runs, all of them succeeding."""
    results, steps = {}, {}
    for name, job in jobs().items():
        needs = {n: results[n] for n in job["needs"]}
        if job["if"] is None:
            runs = all(r == "success" for r in needs.values())
        else:
            # A condition that names no status function is also held to its needs' success, as GitHub does.
            runs = evaluate(job["if"], inputs, needs) and ("cancelled()" in job["if"] or all(r == "success" for r in needs.values()))
        results[name] = "success" if runs else "skipped"
        if runs:
            steps[name] = [s for s in job["steps"] if s["if"] is None or evaluate(s["if"], inputs, needs)]
    return steps


class Modes(unittest.TestCase):
    PUSH = {}
    RELEASE = {"tag": "v1", "candidate": False, "android_only": False, "candidate_run": ""}
    BUILT = {"tag": "", "candidate": True, "android_only": False, "candidate_run": ""}
    PROMOTION = {"tag": "v1", "candidate": False, "android_only": False, "candidate_run": "1"}
    ANDROID = {"tag": "", "candidate": True, "android_only": True, "candidate_run": ""}
    GUARD = "Android only is a candidate, never a release or a promotion"

    def names(self, inputs, job="release"):
        return [s["name"] for s in ran(inputs)[job]]

    def test_the_other_modes_run_the_jobs_they_always_did(self):
        self.assertEqual(["libmpv", "linux", "release"], list(ran(self.PUSH)))
        self.assertEqual(["libmpv", "linux", "release", "draft", "verify"], list(ran(self.RELEASE)))
        self.assertEqual(["libmpv", "linux", "release"], list(ran(self.BUILT)))
        self.assertEqual(["promote", "draft", "verify"], list(ran(self.PROMOTION)))

    def test_the_other_modes_run_every_desktop_step_and_no_android_only_one(self):
        for inputs in (self.PUSH, self.RELEASE, self.BUILT):
            names = self.names(inputs)
            for step in ("Inno Setup, pinned", "Reflux closes as one process", "The public release's files, release notes, and store text",
                         "Build provenance for every artifact"):
                self.assertIn(step, names)
            self.assertEqual([], [n for n in names if "Android only" in n])

    def test_an_android_only_candidate_is_one_job_with_no_desktop_step(self):
        self.assertEqual(["release"], list(ran(self.ANDROID)))
        steps = ran(self.ANDROID)["release"]
        names = [s["name"] for s in steps]
        # The same checks and the same signing step as any candidate, not copies of them.
        for step in (self.GUARD, "The candidate is a version not yet released", "Build, sign, checksum, and describe (release)",
                     "Verify the release locally", "Verify the provenance against this repository, workflow, and commit"):
            self.assertIn(step, names)
        for step in ("Inno Setup, pinned", "Reflux closes as one process", "Build provenance for every artifact",
                     "Build provenance for the Linux archive and package (release)", "The public release's files, release notes, and store text",
                     "Build, sign with a throwaway key, checksum, and describe (rehearsal)"):
            self.assertNotIn(step, names)
        self.assertFalse([s["name"] for s in steps if "actions/download-artifact" in s["text"]], "nothing built for a desktop is fetched")

    def test_the_guard_is_first_and_android_only_never_reaches_a_draft(self):
        self.assertEqual(self.GUARD, jobs()["release"]["steps"][0]["name"])
        for tag in ("", "v1"):
            for candidate in (False, True):
                for run in ("", "1"):
                    started = ran({"tag": tag, "candidate": candidate, "android_only": True, "candidate_run": run})
                    self.assertEqual(["release"], list(started), (tag, candidate, run))
                    self.assertEqual(self.GUARD, started["release"][0]["name"])

    def test_only_the_draft_and_its_check_may_write_to_the_repository(self):
        text = WORKFLOW.read_text(encoding="utf-8")
        parts = re.split(r"(?m)^  (\w+):$", text[text.index("\njobs:"):])
        writers = [parts[i] for i in range(1, len(parts), 2) if "contents: write" in parts[i + 1]]
        self.assertEqual(["draft", "verify"], writers)

    def test_its_files_are_kept_under_a_name_a_promotion_does_not_take(self):
        text = WORKFLOW.read_text(encoding="utf-8")
        self.assertIn("name: ${{ inputs.android_only && 'android-only' || 'release' }}", text)
        self.assertIn("name: ${{ inputs.android_only && 'android-only-notes' || 'release-notes' }}", text)
        taken = [s["text"] for s in jobs()["promote"]["steps"] if "actions/download-artifact" in s["text"]]
        self.assertEqual(2, len(taken))
        self.assertFalse([t for t in taken if "android-only" in t])

    def test_no_release_or_candidate_passes_the_placeholder_update_keys(self):
        """Only a rehearsal's steps name the flag, and the Linux job's line gives it to a rehearsal alone."""
        for inputs in (self.RELEASE, self.BUILT, self.ANDROID):
            self.assertFalse([s["name"] for s in ran(inputs)["release"] if "placeholder-update-key" in s["text"]])
        line = next(l for l in WORKFLOW.read_text(encoding="utf-8").splitlines() if "allowPlaceholderUpdateKey" in l)
        self.assertIn("${{ inputs.tag == '' && !inputs.candidate && '-Preflux.allowPlaceholderUpdateKey=true' || '' }}", line)


CANDIDATE = "The candidate is a version not yet released"
ANDROID_ONLY = Modes.GUARD
BUILD = "Build, sign, checksum, and describe (release)"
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

    def test_a_candidate_is_built_on_main_whatever_the_version(self):
        for version in ("0.9.0-beta.4", "1.0.0-rc.1", "1.0.0"):
            self.assertEqual(self.candidate(version, "refs/heads/main").returncode, 0, version)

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
        self.assertEqual(self.candidate("0.9.0-beta.5", "refs/heads/beta-5").returncode, 0)
        self.assertIn("beta-5 builds betas", self.candidate("1.0.0-rc.1", "refs/heads/beta-5").stdout)

    def test_a_candidate_is_built_on_beta_6_for_a_beta_only(self):
        self.assertEqual(self.candidate("0.9.0-beta.6", "refs/heads/beta-6").returncode, 0)
        for version in ("1.0.0-rc.1", "1.0.0"):
            done = self.candidate(version, "refs/heads/beta-6")
            self.assertNotEqual(done.returncode, 0, version)
            self.assertIn("beta-6 builds betas", done.stdout)

    def test_no_other_branch_builds_a_candidate(self):
        for ref in ("refs/heads/beta-3", "refs/heads/feature", "refs/heads/rc-2", "refs/heads/hotfix/1.0.1", "refs/tags/v1.0.0-rc.1", "refs/pull/1/merge"):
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

    def test_a_tagged_beta_gets_a_further_android_package_only_with_a_higher_step(self):
        """D-99, D-104: the tag stays; only an Android-only run on the beta's own branch with a versionCodeStep above the tagged commit's goes on,
        also once the version's desktop files are public."""
        def run(step, android="true", ref="refs/heads/beta-4", published=False):
            d = self.repo("0.9.0-beta.4", on=("beta-4",), tag=False)
            properties = pathlib.Path(d) / "gradle.properties"
            text = properties.read_text(encoding="utf-8")
            properties.write_text(text + "reflux.android.versionCodeStep=1\n", encoding="utf-8", newline="\n")
            self.git(d, "commit", "-qam", "tagged")
            self.git(d, "tag", "-a", "v0.9.0-beta.4", "-m", "beta 4")
            properties.write_text(text + "reflux.android.versionCodeStep=%d\n" % step, encoding="utf-8", newline="\n")
            if published:
                (pathlib.Path(d) / "release/published").mkdir(parents=True)
                (pathlib.Path(d) / "release/published/0.9.0-beta.4.json").write_text("{}", encoding="utf-8")
            return self.sh(d, step_script(CANDIDATE), GITHUB_REF=ref, TAG="", RUN="", ANDROID_ONLY=android)
        done = run(2)
        self.assertEqual(0, done.returncode, done.stdout + done.stderr)
        self.assertIn("next Android package, step 2 after 1", done.stdout)
        for refused in (run(1), run(0), run(2, android="false"), run(2, android=""), run(2, ref="refs/heads/main"),
                        run(2, ref="refs/heads/beta-6")):
            self.assertNotEqual(0, refused.returncode)
            self.assertIn("v0.9.0-beta.4 exists already", refused.stdout)
        self.assertEqual(0, run(2, published=True).returncode)
        for refused in (run(1, published=True), run(2, android="false", published=True), run(2, ref="refs/heads/main", published=True)):
            self.assertNotEqual(0, refused.returncode)

    def second_build(self, *lines, first=True, tagged=None, step=4, published=()):
        """0.9.0-beta.4 tagged with step 3, then a source that declares a further build of it with `step`."""
        d = self.repo("0.9.0-beta.4", on=("beta-4", "main"), tag=False)
        properties = pathlib.Path(d) / "gradle.properties"
        text = properties.read_text(encoding="utf-8")
        properties.write_text(text + "reflux.android.versionCodeStep=3\n", encoding="utf-8", newline="\n")
        self.git(d, "commit", "-qam", "first")
        if first:
            self.git(d, "tag", "-a", "v0.9.0-beta.4", "-m", "beta 4")
        properties.write_text(text + "reflux.android.versionCodeStep=%d\n" % step + "".join(l + "\n" for l in lines), encoding="utf-8", newline="\n")
        self.git(d, "commit", "-qam", "second")
        self.git(d, "update-ref", "refs/remotes/origin/main", "HEAD")
        if tagged:
            self.git(d, "tag", "-a", tagged, "-m", tagged)
        (pathlib.Path(d) / "release/published").mkdir(parents=True)
        for name in published:
            (pathlib.Path(d) / "release/published" / (name + ".json")).write_text("{}", encoding="utf-8")
        return d

    def test_a_second_build_of_a_released_version_is_a_candidate_only_when_declared(self):
        R2 = "reflux.release.revision=2"
        def run(*lines, **kw):
            return self.sh(self.second_build(*lines, **kw), step_script(CANDIDATE), GITHUB_REF="refs/heads/beta-4", TAG="", RUN="", ANDROID_ONLY="false")
        done = run(R2, published=("0.9.0-beta.4",))
        self.assertEqual(0, done.returncode, done.stdout + done.stderr)
        for said, refused in (("v0.9.0-beta.4 exists already", run(published=("0.9.0-beta.4",))),
                              ("0.9.0-beta.4-r2 without v0.9.0-beta.4", run(R2, first=False)),
                              ("v0.9.0-beta.4-r2 exists already", run(R2, tagged="v0.9.0-beta.4-r2")),
                              ("0.9.0-beta.4-r2 is published already", run(R2, published=("0.9.0-beta.4-r2",))),
                              ("needs a versionCodeStep above 3", run(R2, step=3)),
                              ("0.9.0-beta.4-r3 without v0.9.0-beta.4-r2", run("reflux.release.revision=3"))):
            self.assertNotEqual(0, refused.returncode, said)
            self.assertIn(said, refused.stdout)

    def test_a_second_builds_tag_is_its_own_and_never_the_firsts(self):
        d = self.second_build("reflux.release.revision=2", tagged="v0.9.0-beta.4-r2")
        for step in (RELEASE_TAG, PROMOTE_TAG):
            self.assertIn("tag v0.9.0-beta.4 is not v0.9.0-beta.4-r2", self.sh(d, step_script(step), TAG="v0.9.0-beta.4", RUN="x", GH_TOKEN="").stdout)
        self.assertEqual(0, self.sh(d, step_script(RELEASE_TAG), TAG="v0.9.0-beta.4-r2").returncode)
        self.assertIn("not a run: x", self.sh(d, step_script(PROMOTE_TAG), TAG="v0.9.0-beta.4-r2", RUN="x", GH_TOKEN="").stdout)

    def test_a_published_version_without_a_tag_gets_no_candidate(self):
        d = self.repo("0.9.0-beta.4", on=("beta-4",), tag=False)
        (pathlib.Path(d) / "release/published").mkdir(parents=True)
        (pathlib.Path(d) / "release/published/0.9.0-beta.4.json").write_text("{}", encoding="utf-8")
        done = self.sh(d, step_script(CANDIDATE), GITHUB_REF="refs/heads/beta-4", TAG="", RUN="", ANDROID_ONLY="true")
        self.assertNotEqual(0, done.returncode)
        self.assertIn("is published already", done.stdout)

    def test_android_only_goes_with_candidate_and_with_nothing_else(self):
        def guard(candidate, tag="", run=""):
            return self.sh(None, step_script(ANDROID_ONLY), CANDIDATE=candidate, TAG=tag, RUN=run)
        self.assertEqual(0, guard("true").returncode)
        for refused in (guard("false"), guard("true", tag="v1.0.0"), guard("true", run="1"), guard("false", tag="v1.0.0", run="1")):
            self.assertNotEqual(0, refused.returncode)

    def test_the_signing_step_asks_for_android_alone_only_when_told_to(self):
        """The step itself, with `python` and the key stubbed: what release.py is asked for, and that the key file is removed."""
        for android, tag in (("true", ""), ("false", ""), ("false", "v1")):
            tmp = tempfile.TemporaryDirectory()
            self.addCleanup(tmp.cleanup)
            d = pathlib.Path(tmp.name)
            (d / "build/linux").mkdir(parents=True)
            for name in ("a.tar.gz", "a.deb", "a.rpm", "a.pkg.tar.zst", "a-linux-x86_64.AppImage", "a-linux-x64-setup.AppImage", "a.flatpak", "a-flatpak-libmpv-source.tar.xz"):
                (d / "build/linux" / name).write_text("x")
            done = self.sh(tmp.name, 'python() { echo "ARGS $*"; }\n' + step_script(BUILD), RUNNER_TEMP=".", TAG=tag, ANDROID_ONLY=android,
                           UPLOAD_KEY="eA==", STORE_PASSWORD="p", KEY_ALIAS="a", KEY_PASSWORD="p")
            self.assertEqual(0, done.returncode, done.stderr)
            self.assertEqual(android == "true", "--android-only" in done.stdout)
            self.assertEqual(0 if android == "true" else 2, done.stdout.count("--add build/linux/"))
            self.assertIn("--tag v1" if tag else "--candidate", done.stdout)
            self.assertEqual([], [p.name for p in d.iterdir() if p.is_file()], "the key and the signing file are removed")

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

"""The packaging check (.github/workflows/packaging.yml) can build and try the packages and can publish nothing.

    python -I -m unittest discover -s tools/release -p 'test_*.py'

The workflow is read as a structure, not searched as text, and held to lists of what it may have: anything not listed is refused,
whatever it is called and however it is written. In order of what they are worth:

1. It has nothing to publish with. The token reads the repository and nothing else, no step is given it, it is not left in the checkout, and
   no secret and no repository variable is named. Only the listed actions, each at its commit and with the listed inputs, may run.
2. It keeps what it builds. An upload names a listed path: libmpv for the next job, checksums, the manifest, crash reports.
3. Its commands are the reviewed ones. The digest of every script is written down here, so none changes unnoticed. After a change, read
   the script, run this file with --digests, and write the new line.
4. The files those scripts reach, one through another, are the listed ones, and none has a command that publishes. This is a search
   for known ways and could miss one; 1 is what makes such a command fail.

Nothing is run but the last job's own script, on made-up results.
"""
import functools
import hashlib
import json
import os
import pathlib
import re
import subprocess
import sys
import textwrap
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[2]
WORKFLOWS = ROOT / ".github/workflows"
WORKFLOW = WORKFLOWS / "packaging.yml"

CHECKOUT = "actions/checkout@3d3c42e5aac5ba805825da76410c181273ba90b1"
JAVA = "actions/setup-java@b843ebf9b913146b38da2eaa7aeddf76074ae1ad"
GRADLE = "gradle/actions/setup-gradle@8da46b539cd8fe6ab27ca75128919a18d757604c"
ANDROID = "android-actions/setup-android@be39fa834029ff78f1a44aa3bb0819b8fc2bd8fd"
CACHE = "actions/cache@55cc8345863c7cc4c66a329aec7e433d2d1c52a9"
UPLOAD = "actions/upload-artifact@cf430e030ddbb5b0abf93d22962f4752f3646cd9"
DOWNLOAD = "actions/download-artifact@9000827ccba6bdab643e8b6fd33ac0654aef8333"

# Every step that uses an action is one of these, input for input.
STEPS_WITH_ACTIONS = [
    (CHECKOUT, {"persist-credentials": "false"}),
    (JAVA, {"distribution": "temurin", "java-version": "21"}),
    (GRADLE, {"cache-read-only": "true"}),
    (ANDROID, {}),
    (CACHE, {"path": "build/libmpv", "key": "${{ steps.key.outputs.value }}"}),
    (CACHE, {"path": "${{ runner.temp }}/libmpv-sources", "key": "libmpv-sources-${{ hashFiles('tools/libmpv/sources.txt') }}"}),
    (DOWNLOAD, {"name": "libmpv", "path": "build/libmpv"}),
    (UPLOAD, {"name": "libmpv", "path": "build/libmpv/", "retention-days": "1", "if-no-files-found": "error"}),
    (UPLOAD, {"name": "linux-checksums", "path": "records/SHA256SUMS", "retention-days": "7", "if-no-files-found": "error"}),
    (UPLOAD, {"name": "windows-android-records", "path": "out/SHA256SUMS\nout/manifest.json\n", "retention-days": "7", "if-no-files-found": "error"}),
    (UPLOAD, {"name": "linux-crash-reports", "path": "hs_err_pid*.log", "retention-days": "7", "if-no-files-found": "ignore"}),
    (UPLOAD, {"name": "windows-crash-reports", "path": "hs_err_pid*.log", "retention-days": "7", "if-no-files-found": "ignore"}),
]
CONDITIONS = {"always()", "${{ !cancelled() }}", "steps.cache.outputs.cache-hit != 'true'"}
EXPRESSIONS = {
    "github.ref", "steps.key.outputs.value", "runner.temp", "hashFiles('tools/libmpv/sources.txt')", "!cancelled()", "toJSON(needs)",
}
JOBS = {  # runner, longest time, what it waits for
    "libmpv": ("ubuntu-24.04", 150, []),
    "linux": ("ubuntu-24.04", 120, []),
    "windows-android": ("windows-2025", 60, ["libmpv"]),
    "packaging-passed": ("ubuntu-24.04", 5, ["libmpv", "linux", "windows-android"]),
}
# The SHA-256 (its first 16 digits) of every script, in the order of the file: `python -I tools/release/test_packaging_workflow.py --digests`.
SCRIPTS = {
    "libmpv": ["8678cb8ecf6cfdb7", "2ad6f9bd5bc52257", "5ba072d425605c3d", "23fb8bd516591a9b"],
    "linux": ["1b18626ea6c246a2", "9d5eaaad04233e02", "f729782607f7e606", "babd4dff041cc609", "973c5f8fa4a2ff81"],
    "windows-android": ["d303ae2d56a811a5", "d0041d34d42fac77", "0916d33b30209d07", "7055a4f017007314", "0bbdeb444375e450", "1e78e335466b88bd"],
    "packaging-passed": ["35d88338a6c2f5c8"],
}
RELEASE_COMMANDS = {"build", "verify", "stage-public", "notes"}

# Every file of the repository that is run, or named by one that is run.
REACHED = {
    "gradlew",
    "gradlew.bat",
    "tools/ci/fetch_libmpv_sources.py",
    "tools/ci/libmpv_cache_key.sh",
    "tools/install/install.ps1",
    "tools/install/install.sh",
    "tools/libmpv/Dockerfile",
    "tools/libmpv/build.sh",
    "tools/libmpv/sources.txt",
    "tools/packaging/linux/build-appimage.sh",
    "tools/packaging/linux/install-command.sh",
    "tools/packaging/linux/portable.sh",
    "tools/packaging/linux/portable_metadata.py",
    "tools/packaging/linux/setup-packages.sh",
    "tools/packaging/linux/setup.sh",
    "tools/packaging/windows/earlier_setup.py",
    "tools/packaging/windows/setup.ps1",
    "tools/release/check_windows_lifecycle.ps1",
    "tools/release/inno_setup.py",
    "tools/release/make-dry-run-key.py",
    "tools/release/release.py",
}
PUBLISHES = {
    "GitHub's command line": r"""\bgh(\.exe)?["']?[\s,]+["']?(release|api|workflow|run|pr|issue|repo|auth|attestation|secret|variable|cache)\b""",
    "a Git command that writes to a remote or makes a tag": r"""\bgit(\.exe)?["']?[\s,]+(["']?-[^\s,]+["']?[\s,]+([^\s-][^\s,]*[\s,]+)?)*["']?(push|tag|commit|send-pack|remote|update-ref|notes)\b""",
    "GitHub's own addresses for writing": r"\b(api|uploads)\.github\.com\b",
    "a token": r"\b(GITHUB_TOKEN|GH_TOKEN|ACTIONS_RUNTIME_TOKEN|ACTIONS_ID_TOKEN_REQUEST_\w+|VERCEL_TOKEN|NPM_TOKEN|NODE_AUTH_TOKEN)\b",
    "Vercel": r"\bvercel\b",
    "a container registry": r"""\b(docker|podman)["']?[\s,]+["']?(push|login)\b|\bbuildx\b.*--push\b|\b(skopeo|oras|cosign)\b""",
    "a package registry": r"\b(npm|pnpm|yarn|cargo|gem|flatpak|flat-manager-client)\s+(publish|push)\b|\btwine\b",
    "a store": r"\bfastlane\b|androidpublisher|developer\.amazon\.com/api|\bgsutil\b|\baws\s+s3\b|\brclone\b",
    "an upload": r"\bcurl\b[^\n|;]*\s(-T|--upload-file|-F|--form|-d|--data\S*|-X|--request)\b|\bwget\b[^\n|;]*--(post|method|body)|"
                 r"(Invoke-WebRequest|Invoke-RestMethod|\b(iwr|irm)\b)[^\n]*-(Method|InFile|Body|Form)\b|\bmethod\s*=\s*[\"'](POST|PUT|PATCH|DELETE)|"
                 r"\b(scp|sftp|rsync)\s",
}
# Read and left: how a person checks a download, printed in the release notes; and publish-record, which RELEASE_COMMANDS leaves out.
READ_AND_LEFT = {
    "tools/release/release.py": ['gh attestation verify <file>', '["gh", "release", "view", args.github_release', "(gh release view TAG", "(gh release view --json"],
}
NOT_FOUND = "names a file that is not listed as reviewed"


class NotRead(Exception):
    """The workflow uses YAML this file does not read. That is refused, not guessed at."""


def scalar(text: str, at: int):
    """A plain, 'quoted' or [listed] value, or a refusal."""
    text = text.strip()
    if text.startswith("[") and text.endswith("]"):
        parts = [part.strip() for part in text[1:-1].split(",")]
        if not all(re.fullmatch(r"[\w.-]+", part) for part in parts):
            raise NotRead("line %d: a list of plain words only" % at)
        return parts
    if text.startswith("'") and re.fullmatch(r"'[^']*'", text):
        return text[1:-1]
    if not text or (text[0] in "\"'&*!|>{}[]%@`#,?" or text[0] == "-" and text[1:2] in ("", " ")) and not text.startswith("!cancelled"):
        raise NotRead("line %d: %r" % (at, text))
    if ": " in text or text.endswith(":") or " #" in text:
        raise NotRead("line %d: %r" % (at, text))
    return text


def parse(source: str):
    """The small part of YAML the workflow is written in: mappings, "- " lists of mappings, one-line values and "|" blocks."""
    lines = source.replace("\r\n", "\n").split("\n")
    if any(ord(c) < 32 and c != "\n" for c in source.replace("\r\n", "\n")) or not source.isascii():
        raise NotRead("a control character, a tab, or a letter that is not ASCII")
    pos = 0

    def indent(line):
        return len(line) - len(line.lstrip(" "))

    def skip():
        nonlocal pos
        while pos < len(lines) and (not lines[pos].strip() or lines[pos].lstrip().startswith("#")):
            pos += 1

    def block(outer):
        nonlocal pos
        body = []
        while pos < len(lines) and (not lines[pos].strip() or indent(lines[pos]) > outer):
            body.append(lines[pos])
            pos += 1
        text = textwrap.dedent("\n".join(body)).rstrip("\n") + "\n"
        if not text.strip():
            raise NotRead("line %d: an empty block" % pos)
        return text

    def mapping(depth):
        nonlocal pos
        found = {}
        while True:
            skip()
            if pos >= len(lines) or indent(lines[pos]) < depth:
                return found
            m = re.fullmatch(r"( *)([A-Za-z_][\w-]*):(?: (.*?))?(?: +#.*)?", lines[pos])
            if indent(lines[pos]) != depth or not m:
                raise NotRead("line %d: %r" % (pos + 1, lines[pos]))
            key, value = m[2], (m[3] or "").strip()
            if key in found:
                raise NotRead("line %d: %s twice" % (pos + 1, key))
            pos += 1
            if value == "|":
                found[key] = block(depth)
            elif value:
                found[key] = scalar(value, pos)
            else:
                skip()
                if pos >= len(lines) or indent(lines[pos]) <= depth:
                    found[key] = None
                elif lines[pos].lstrip().startswith("- "):
                    found[key] = sequence(indent(lines[pos]))
                else:
                    found[key] = mapping(indent(lines[pos]))

    def sequence(depth):
        nonlocal pos
        found = []
        while True:
            skip()
            if pos >= len(lines) or indent(lines[pos]) < depth:
                return found
            if indent(lines[pos]) != depth or not lines[pos].lstrip().startswith("- "):
                raise NotRead("line %d: %r" % (pos + 1, lines[pos]))
            lines[pos] = lines[pos].replace("- ", "  ", 1)
            found.append(mapping(depth + 2))

    whole = mapping(0)
    if pos < len(lines):
        raise NotRead("line %d is not read" % (pos + 1))
    return whole


def digest(script: str) -> str:
    return hashlib.sha256(script.encode()).hexdigest()[:16]


def scripts(workflow) -> dict:
    return {name: [digest(step["run"]) for step in job["steps"] if "run" in step] for name, job in workflow["jobs"].items()}


@functools.lru_cache(maxsize=None)  # the repository does not change while this runs
def read(path: str) -> str:
    return (ROOT / path).read_text(encoding="utf-8").replace("\r\n", "\n")


@functools.lru_cache(maxsize=None)
def named(text: str, base: pathlib.PurePosixPath) -> frozenset:
    """The repository's files that a script names: from the root, or beside the script itself."""
    found = set()
    # No way begins with "/": on Windows "//host/name.sh", from an address, would be looked for on the network.
    for token in re.findall(r"[\w./\\-]+\.(?:sh|py|ps1|psm1|bat|cmd|mjs|js|jar)\b|[\w./-]*\bgradlew\b|\btools/libmpv\b", text):
        token = token.replace("\\", "/")
        ways = [token.lstrip("./"), token.removeprefix("/src/").lstrip("/"), str(base / token.lstrip("/")), str(base / pathlib.PurePosixPath(token).name)]
        if "../" in token:
            ways.append(str(base / token[token.index("../"):]))
        for way in ways:
            path = (ROOT / way).resolve()
            if path.is_relative_to(ROOT) and path.exists() and not path.is_relative_to(ROOT / "build"):
                found.update([path] if path.is_file() else [p for p in path.iterdir() if p.is_file() and p.suffix != ".md"])
                break
    return frozenset(path.relative_to(ROOT).as_posix() for path in found)


def reached(workflow) -> set:
    """Every file the workflow's scripts name, and those that these name, to the end."""
    todo = set()
    for job in workflow["jobs"].values():
        for step in job["steps"]:
            todo |= named(step.get("run", ""), pathlib.PurePosixPath("."))
    seen = set()
    while todo:
        path = todo.pop()
        if path in seen:
            continue
        seen.add(path)
        if not path.endswith((".jar", ".txt")) and "gradlew" not in path:
            todo |= named(read(path), pathlib.PurePosixPath(path).parent)
    return seen


def publishing(text: str) -> list:
    return [what for what, pattern in PUBLISHES.items() if re.search(pattern, text, re.I)]


def walk(value):
    if isinstance(value, dict):
        for key, inner in value.items():
            yield str(key)
            yield from walk(inner)
    elif isinstance(value, list):
        for inner in value:
            yield from walk(inner)
    elif value is not None:
        yield str(value)


def problems(source: str) -> list:
    """What is wrong with the workflow, as sentences; empty when it is what this file allows."""
    try:
        flow = parse(source)
    except NotRead as refused:
        return ["not read: %s" % refused]
    said = []

    def only(where, keys, allowed):
        extra = sorted(set(keys) - set(allowed))
        if extra:
            said.append("%s: %s not allowed" % (where, ", ".join(extra)))

    only("the workflow", flow, {"name", "on", "permissions", "concurrency", "jobs"})
    if flow.get("on") != {"push": {"branches": ["beta-6"]}}:
        said.append("it starts on something other than a push to beta-6")
    if flow.get("permissions") != {"contents": "read"}:
        said.append("the token may do more than read the repository")
    if flow.get("concurrency") != {"group": "packaging-${{ github.ref }}", "cancel-in-progress": "true"}:
        said.append("concurrency is not the reviewed one")
    for text in walk(flow):
        for expression in re.findall(r"\$\{\{(.*?)\}\}", text, re.S):
            if expression.strip() not in EXPRESSIONS:
                said.append("expression not allowed: %s" % expression.strip())
        if text.count("${{") != len(re.findall(r"\$\{\{.*?\}\}", text, re.S)):
            said.append("an expression that does not end")

    jobs = flow.get("jobs") or {}
    if list(jobs) != list(JOBS):
        said.append("the jobs are not the reviewed ones")
    for name, job in jobs.items():
        if not isinstance(job, dict) or not isinstance(job.get("steps"), list):
            said.append("%s: no steps of its own" % name)
            continue
        only(name, job, {"name", "runs-on", "timeout-minutes", "needs", "steps"} | ({"if"} if name == "packaging-passed" else set()))
        runner, longest, needs = JOBS.get(name, (None, 0, []))
        if job.get("runs-on") != runner:
            said.append("%s: runs on %s" % (name, job.get("runs-on")))
        if not str(job.get("timeout-minutes", "")).isdigit() or int(job["timeout-minutes"]) > longest:
            said.append("%s: no time limit, or a longer one" % name)
        if (job.get("needs") or []) != needs:
            said.append("%s: does not wait for %s" % (name, needs))
        if name == "packaging-passed" and job.get("if") != "always()":
            said.append("%s: is not run whatever happened" % name)
        for number, step in enumerate(job["steps"], 1):
            at = "%s, step %d" % (name, number)
            if ("uses" in step) == ("run" in step):
                said.append("%s: neither an action nor a script, or both" % at)
                continue
            if "if" in step and step["if"] not in CONDITIONS:
                said.append("%s: condition not allowed: %s" % (at, step["if"]))
            if "uses" in step:
                only(at, step, {"name", "id", "if", "uses", "with"})
                if (step["uses"], step.get("with") or {}) not in STEPS_WITH_ACTIONS:
                    said.append("%s: action or inputs not allowed: %s" % (at, step["uses"]))
                continue
            only(at, step, {"name", "id", "if", "run", "shell", "env"})
            if step.get("shell", "bash") not in ("bash", "pwsh"):
                said.append("%s: shell not allowed: %s" % (at, step["shell"]))
            if step.get("env", {"RESULTS": "${{ toJSON(needs) }}"}) != {"RESULTS": "${{ toJSON(needs) }}"}:
                said.append("%s: environment not allowed" % at)
            script = step["run"]
            said += ["%s: publishes with %s" % (at, what) for what in publishing(script)]
            for command in re.findall(r"release\.py\s+(\S+)", script):
                if command not in RELEASE_COMMANDS:
                    said.append("%s: release.py %s is not allowed" % (at, command))
            if re.search(r"--(tag|candidate|add|android-only|allow-modified|allow-placeholder-update-key)\b", script):
                said.append("%s: a build meant for release, or a weaker one" % at)
        if [digest(step["run"]) for step in job["steps"] if "run" in step] != SCRIPTS.get(name):
            said.append("%s: a script is not the reviewed one" % name)
    if not said or all("jobs are not" not in s for s in said):
        extra = sorted(reached(flow) - REACHED) if all(isinstance(j, dict) and isinstance(j.get("steps"), list) for j in jobs.values()) else []
        said += ["%s %s" % (path, NOT_FOUND) for path in extra]
    return said


class PackagingWorkflowTest(unittest.TestCase):
    maxDiff = None

    @classmethod
    def setUpClass(cls):
        cls.source = WORKFLOW.read_text(encoding="utf-8").replace("\r\n", "\n")
        cls.flow = parse(cls.source)

    def test_it_is_what_is_allowed(self):
        self.assertEqual([], problems(self.source))

    def test_it_is_read_as_yaml_reads_it(self):
        try:
            import yaml
        except ImportError:
            self.skipTest("no PyYAML here")

        def plain(value):
            if isinstance(value, dict):
                return {"on" if key is True else key: plain(inner) for key, inner in value.items()}
            if isinstance(value, list):
                return [plain(inner) for inner in value]
            return {True: "true", False: "false", None: None}.get(value, str(value)) if not isinstance(value, int) or isinstance(value, bool) else str(value)

        self.assertEqual(plain(yaml.safe_load(self.source)), self.flow)

    def test_the_files_it_reaches_are_the_reviewed_ones_and_none_publishes(self):
        self.assertEqual(REACHED, reached(self.flow))
        for path in sorted(REACHED):
            if path.endswith(".jar"):
                continue
            text = read(path)
            for passage in READ_AND_LEFT.get(path, []):
                self.assertIn(passage, text, path)
                text = text.replace(passage, "")
            self.assertEqual([], publishing(text), path)

    def test_no_build_file_can_publish(self):
        files = []
        for folder, inner, here in os.walk(ROOT):
            inner[:] = [name for name in inner if name not in ("build", "node_modules", "src") and not name.startswith(".")]
            files += [pathlib.Path(folder) / name for name in here if name.endswith((".gradle.kts", ".gradle"))]
        self.assertGreater(len(files), 5)
        for path in files + [ROOT / "gradle/libs.versions.toml"]:
            text = path.read_text(encoding="utf-8")
            self.assertNotRegex(text, r"maven-publish|MavenPublication|publishing\s*\{|com\.github\.triplet|com\.gradle\.plugin-publish|jreleaser|nexus|appdistribution", str(path))
            self.assertEqual([], publishing(text), str(path))

    def test_nothing_else_is_started_by_it(self):
        for path in WORKFLOWS.glob("*.y*ml"):
            self.assertNotRegex(path.read_text(encoding="utf-8"), r"(?m)^\s*[\"']?(workflow_run|workflow_call|repository_dispatch)\b", path.name)

    def refused(self, old, new, why):
        self.assertEqual(1, self.source.count(old), old)
        said = problems(self.source.replace(old, new))
        self.assertTrue(any(why in s for s in said), "%r is not refused for %r: %s" % (new, why, said))

    def test_more_than_reading_is_refused(self):
        permissions = "permissions:\n  contents: read\n"
        for new in ("permissions:\n  contents: write\n", "permissions: write-all\n", "permissions:\n  contents: read\n  id-token: write\n",
                    "permissions:\n  contents: read\n  attestations: write\n", "permissions:\n  contents: read\n  packages: write\n", ""):
            with self.subTest(new=new):
                self.refused(permissions, new, "the token may do more")
        for new in ("permissions: {contents: write}\n", 'permissions:\n  "contents": write\n', "permissions: &p\n  contents: write\n",
                    "permissions:\n  contents: read\n  contents: write\n", "permissions:\n\tcontents: write\n", "permissions: !!str write-all\n"):
            with self.subTest(new=new):
                self.refused(permissions, new, "not read")
        self.refused("    timeout-minutes: 120\n", "    timeout-minutes: 120\n    permissions:\n      contents: write\n", "permissions not allowed")

    def test_another_way_to_start_is_refused(self):
        for new in ("[beta-6, main]", "[main]", "[beta-6, beta-5]"):
            self.refused("[beta-6]", new, "starts on something other")
        for more in ("  workflow_dispatch:\n", "  pull_request_target:\n", "  schedule:\n    - cron: 0 0 1 1 0\n"):
            self.refused("    branches: [beta-6]\n", "    branches: [beta-6]\n" + more, "starts on something other")
        self.refused("    branches: [beta-6]\n", "    branches: [beta-6]\n    tags: [v1]\n", "starts on something other")

    def test_a_secret_or_the_token_is_refused(self):
        step = "        run: ./gradlew --no-configuration-cache"
        for value in ("${{ secrets.REFLUX_UPLOAD_KEYSTORE_BASE64 }}", "${{ secrets['A'] }}", "${{ github.token }}", "${{ toJSON(secrets) }}",
                      "${{ vars.REFLUX_TRAKT_CLIENT_ID }}", "${{ github['token'] }}"):
            with self.subTest(value=value):
                self.refused(step, "        env:\n          X: %s\n%s" % (value, step), "expression not allowed")
        self.refused(step, "        env:\n          X: y\n" + step, "environment not allowed")
        self.refused("jobs:\n", "env:\n  X: y\njobs:\n", "env not allowed")
        self.refused("  linux:\n", "  linux:\n    environment: production\n", "environment not allowed")
        self.refused("          persist-credentials: false\n      - name: The libmpv", "          persist-credentials: true\n      - name: The libmpv", "inputs not allowed")

    def test_another_action_or_job_is_refused(self):
        at = "      - name: Checksums\n"
        for uses in ("actions/attest-build-provenance@4d101475d8b20a2381f78447822ac1eab6504dd8", "softprops/action-gh-release@v2", "actions/github-script@v7",
                     "./.github/actions/anything", "docker://alpine", UPLOAD, CHECKOUT, "actions/cache@v4", "actions/upload-artifact@v4"):
            with self.subTest(uses=uses):
                self.refused(at, "      - uses: %s\n%s" % (uses, at), "action or inputs not allowed")
        self.refused("  # The one result to look at.", "  more:\n    uses: ./.github/workflows/release.yml\n    secrets: inherit\n  # The one result to look at.", "the jobs are not")
        self.refused("  linux:\n", "  linux:\n    container: alpine\n", "container not allowed")
        self.refused("  linux:\n", "  linux:\n    continue-on-error: true\n", "continue-on-error not allowed")
        self.refused(at, at + "        continue-on-error: true\n", "continue-on-error not allowed")
        self.refused(at, at + "        shell: python\n", "shell not allowed")
        self.refused("    timeout-minutes: 120\n", "    timeout-minutes: 360\n", "a longer one")
        self.refused("    timeout-minutes: 120\n", "", "no time limit")

    def test_uploading_a_package_is_refused(self):
        for old, new in (("            out/manifest.json\n", "            out/manifest.json\n            out/*.apk\n"), ("path: records/SHA256SUMS", "path: desktop/app/build/release/"),
                         ("path: records/SHA256SUMS", "path: records/"), ("            out/SHA256SUMS\n", "            out/\n"), ("path: build/libmpv/\n", "path: .\n"),
                         ("          retention-days: 1\n", "          retention-days: 90\n"), ("name: linux-checksums", "name: release")):
            with self.subTest(new=new):
                self.refused(old, new, "action or inputs not allowed")

    def test_a_command_that_publishes_is_refused(self):
        at = "          mkdir records\n"
        for command, why in (
            ("gh release create v1 out/*", "GitHub's command line"), ("gh  api -X POST repos/x/y/releases", "GitHub's command line"),
            ("git push origin HEAD:main", "a Git command"), ("git -C . push", "a Git command"), ("git tag v1", "a Git command"),
            ("curl -T out/a.apk https://example.com", "an upload"), ("curl -sS --data-binary @x https://example.com", "an upload"),
            ("npx vercel deploy --prod", "Vercel"), ("docker push reflux", "a container registry"), ("npm publish", "a package registry"),
            ("fastlane supply", "a store"), ("curl https://uploads.github.com/x", "GitHub's own addresses"), ("echo $ACTIONS_RUNTIME_TOKEN", "a token"),
        ):
            with self.subTest(command=command):
                self.refused(at, at + "          " + command + "\n", "publishes with " + why)
        # Written so that no search finds it: the script is no longer the reviewed one.
        for command in ("g''h rel''ease create v1", 'eval "$(echo Z2ggcmVsZWFzZQ== | base64 -d)"', "x=pu; git ${x}sh"):
            with self.subTest(command=command):
                self.refused(at, at + "          " + command + "\n", "a script is not the reviewed one")
        self.refused(at, at + "          bash tools/release/release-preflight.sh\n", NOT_FOUND)
        self.refused(at, at + "          python3 -I tools/release/release_feed.py\n", NOT_FOUND)
        self.refused("release.py verify out\n", "release.py publish-record out\n", "publish-record is not allowed")
        self.refused(" --out out\n", " --out out --candidate\n", "a build meant for release")

    def test_the_reviewed_files_are_searched_well_enough_to_find_what_release_yml_does(self):
        self.assertEqual({"GitHub's command line", "a token"}, set(publishing((WORKFLOWS / "release.yml").read_text(encoding="utf-8"))))
        self.assertIn("a Git command that writes to a remote or makes a tag", publishing('run(["git", "push", "origin"])'))
        self.assertIn("GitHub's command line", publishing('run(["gh", "release", "create"])'))
        self.assertEqual([], publishing('run(["git", "status", "--porcelain"]); git rev-parse HEAD; curl -fsSL --retry 3 -o a https://example.com'))

    def said(self, results):
        script = textwrap.dedent(re.search(r"python3 -I - <<'PY'\n(.*?)\nPY\n", self.flow["jobs"]["packaging-passed"]["steps"][0]["run"], re.S)[1])
        env = {**os.environ, "RESULTS": json.dumps({job: {"result": result, "outputs": {}} for job, result in results.items()})}
        return subprocess.run([sys.executable, "-I", "-c", script], env=env, capture_output=True, text=True, check=False)

    def test_the_last_job_passes_only_when_every_other_succeeded(self):
        needs = self.flow["jobs"]["packaging-passed"]["needs"]
        self.assertEqual(sorted(set(self.flow["jobs"]) - {"packaging-passed"}), sorted(needs))
        good = dict.fromkeys(needs, "success")
        self.assertEqual(0, self.said(good).returncode)
        for job in needs:
            for result in ("failure", "cancelled", "skipped", ""):
                with self.subTest(job=job, result=result):
                    said = self.said({**good, job: result})
                    self.assertNotEqual(0, said.returncode)
                    self.assertIn(job, said.stderr)
            self.assertNotEqual(0, self.said({j: "success" for j in needs if j != job}).returncode)
        self.assertNotEqual(0, self.said({**good, "another": "success"}).returncode)


if __name__ == "__main__":
    if "--digests" in sys.argv:
        flow_now = parse(WORKFLOW.read_text(encoding="utf-8"))
        for job_name, digests in scripts(flow_now).items():
            print("    %s: %s," % (json.dumps(job_name), json.dumps(digests)))
        for reached_now in sorted(reached(flow_now)):
            print("    %s," % json.dumps(reached_now))
    else:
        unittest.main()

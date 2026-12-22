"""The last job of CI ("All checks passed") passes only when every other job succeeded: its own script, taken from the workflow
as it is and run on what GitHub would tell it, and the wiring that makes a shard's failure reach it. Nothing is changed or sent."""
import json
import os
import pathlib
import re
import subprocess
import sys
import textwrap
import unittest

WORKFLOW = pathlib.Path(__file__).resolve().parents[2] / ".github/workflows/ci.yml"


class AllChecksTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        cls.text = WORKFLOW.read_text(encoding="utf-8")
        starts = [(m.group(1), m.start()) for m in re.finditer(r"^  ([A-Za-z_][\w-]*):\n", cls.text[cls.text.index("\njobs:\n") :], re.M)]
        body = cls.text[cls.text.index("\njobs:\n") :]
        cls.jobs = {name: body[start : starts[i + 1][1] if i + 1 < len(starts) else None] for i, (name, start) in enumerate(starts)}
        cls.last = cls.jobs["all-checks"]
        cls.needs = re.search(r"needs: \[([^\]]*)\]", cls.last).group(1).split(", ")
        cls.script = textwrap.dedent(re.search(r"python3 -I - <<'PY'\n(.*?)\n +PY\n", cls.last, re.S).group(1))

    def said(self, results):
        env = {**os.environ, "RESULTS": json.dumps({job: {"result": result, "outputs": {}} for job, result in results.items()})}
        return subprocess.run([sys.executable, "-I", "-c", self.script], env=env, capture_output=True, text=True, check=False)

    def test_every_job_is_needed(self):
        self.assertEqual(sorted(set(self.jobs) - {"all-checks"}), sorted(self.needs))

    def test_it_passes_when_all_succeeded(self):
        self.assertEqual(0, self.said(dict.fromkeys(self.needs, "success")).returncode)

    def test_it_fails_for_any_job_that_did_not(self):
        for job in self.needs:
            for result in ("failure", "cancelled", "skipped", ""):
                with self.subTest(job=job, result=result):
                    said = self.said({**dict.fromkeys(self.needs, "success"), job: result})
                    self.assertNotEqual(0, said.returncode)
                    self.assertIn(job, said.stderr)

    def test_it_fails_for_a_job_not_reported_and_one_not_known(self):
        for job in self.needs:
            with self.subTest(job=job):
                self.assertNotEqual(0, self.said({j: "success" for j in self.needs if j != job}).returncode)
        self.assertNotEqual(0, self.said({**dict.fromkeys(self.needs, "success"), "another": "success"}).returncode)
        self.assertNotEqual(0, self.said({}).returncode)

    def test_it_runs_whatever_happened(self):
        self.assertIn("\n    if: always()\n", self.last)

    def test_nothing_hides_a_failure(self):
        # GitHub reports a matrix job as failed if one of its shards failed or was cancelled, unless it is told to go on.
        self.assertNotIn("continue-on-error", self.text)
        self.assertNotIn("|| true", self.jobs["ui-tests"] + self.jobs["ui-test-coverage"] + self.jobs["check"])
        self.assertIn("if-no-files-found: error", self.jobs["ui-tests"])
        self.assertIn("needs: [ui-tests]", self.jobs["ui-test-coverage"])
        # Skipped when the run is cancelled, which is not success above; run when a shard failed, to say what is missing.
        self.assertIn("if: ${{ !cancelled() }}", self.jobs["ui-test-coverage"])

    def test_the_limits_are_the_owners(self):
        for job in ("check", "ui-tests"):
            # The job's own limit (a job's keys are indented four spaces, a step's eight).
            self.assertEqual(["timeout-minutes: ${{ startsWith(matrix.os, 'ubuntu') && 75 || 60 }}"], re.findall(r"^    (timeout-minutes: .*)", self.jobs[job], re.M))

    def test_a_stalled_package_mirror_cannot_use_a_jobs_whole_limit(self):
        # The packages normally install in under a minute; on 2026-12-08 a slow mirror took 51 to 75 minutes of the UI shards' 75.
        for job in ("check", "ui-tests", "window-tests"):
            step = re.search(r"- name: Install libmpv, FFmpeg, and a virtual desktop\n(?:        .*\n)*", self.jobs[job]).group(0)
            limit = int(re.search(r"^        timeout-minutes: (\d+)$", step, re.M).group(1))
            self.assertLessEqual(limit, 15, job)
            self.assertIn("        run: bash tools/ci/install-linux-packages.sh\n", step, job)
        # Two mirrors that stand still are given up within the step's limit, which leaves time to ask again.
        script = (WORKFLOW.parents[2] / "tools/ci/install-linux-packages.sh").read_text(encoding="utf-8")
        attempt = int(re.search(r"timeout --kill-after=\d+ (\d+) apt-get", script).group(1))
        self.assertLess(2 * attempt, limit * 60)
        self.assertRegex(script, r"for attempt in 1 2 3;")

    def test_the_ui_tests_are_left_out_only_where_the_shards_run_them(self):
        self.assertEqual(1, self.text.count("-x :ui:jvmTest"))
        self.assertIn("-x :ui:jvmTest", self.jobs["check"])
        # On each system whose check leaves them out, every shard of the plan, and the reports of that system are asked for all.
        systems = re.search(r"\n +os: \[([^\]]*)\]", self.jobs["check"]).group(1)
        self.assertEqual(systems, re.search(r"\n +os: \[([^\]]*)\]", self.jobs["ui-tests"]).group(1))
        count = re.search(r"^shards (\d+)$", (WORKFLOW.parents[2] / "tools/ci/ui-test-shards.txt").read_text(encoding="utf-8"), re.M).group(1)
        self.assertIn("shard: [%s]" % ", ".join(str(n + 1) for n in range(int(count))), self.jobs["ui-tests"])
        for system in systems.split(", "):
            self.assertIn("pattern: ui-test-results-%s-shard-*" % system, self.jobs["ui-test-coverage"])
            self.assertIn("--results ui-test-results/%s " % system.split("-")[0], self.jobs["ui-test-coverage"])


if __name__ == "__main__":
    unittest.main()

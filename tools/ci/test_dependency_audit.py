"""Tests for dependency_audit.py: what is read from Gradle's tree, what is asked of OSV, and when it fails."""
import pathlib
import sys
import unittest

HERE = pathlib.Path(__file__).resolve().parent
sys.path.insert(0, str(HERE))
import dependency_audit as audit  # noqa: E402

TREE = """
runtimeClasspath - Runtime classpath of 'main'.
+--- project :desktop:engine
|    +--- org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.0 -> 1.11.0
|    |    \\--- org.jetbrains:annotations:23.0.0
|    \\--- com.squareup.okhttp3:okhttp:5.5.0
|         \\--- com.squareup.okio:okio:3.9.0 (*)
+--- net.java.dev.jna:jna:5.19.1
+--- org.jetbrains.kotlin:kotlin-stdlib -> 2.4.21 (c)
+--- org.jetbrains.kotlin:kotlin-stdlib:{prefer 2.1.0} -> 2.4.21 (*)
+--- org.jetbrains.skiko:skiko-awt:{strictly 0.150.1} (c)
\\--- com.example:broken:1.0 FAILED
"""


class Coordinates(unittest.TestCase):
    def test_resolved_versions_are_read_and_projects_and_failures_left_out(self):
        self.assertEqual(audit.coordinates(TREE), [
            ("com.squareup.okhttp3", "okhttp", "5.5.0"),
            ("com.squareup.okio", "okio", "3.9.0"),
            ("net.java.dev.jna", "jna", "5.19.1"),
            ("org.jetbrains", "annotations", "23.0.0"),
            ("org.jetbrains.kotlin", "kotlin-stdlib", "2.4.21"),
            ("org.jetbrains.kotlinx", "kotlinx-coroutines-core", "1.11.0"),
            ("org.jetbrains.skiko", "skiko-awt", "0.150.1"),
        ])


class Allow(unittest.TestCase):
    def test_entries_need_a_reason(self):
        self.assertEqual(audit.read_allow("# header\nGHSA-1 # not reachable: we never parse X\n\n"), {"GHSA-1": "not reachable: we never parse X"})
        with self.assertRaises(audit.AllowError):
            audit.read_allow("GHSA-1\n")
        with self.assertRaises(audit.AllowError):
            audit.read_allow("GHSA-1 GHSA-2 # two at once\n")


def osv(known):
    """A fake OSV batch API that knows the vulnerabilities in [known]: {"group:artifact:version": [ids]}."""
    asked = []

    def ask(url, payload):
        asked.append(payload)
        results = []
        for q in payload["queries"]:
            ids = known.get(f"{q['package']['name']}:{q['version']}", [])
            results.append({"vulns": [{"id": i} for i in ids]} if ids else {})
        return {"results": results}
    return ask, asked


def fetch(url):
    return {"id": url.rsplit("/", 1)[1], "aliases": ["CVE-2099-1"], "summary": "Something bad"}


class Audit(unittest.TestCase):
    def test_nothing_known_is_clean_and_each_library_is_asked_once_in_the_maven_ecosystem(self):
        ask, asked = osv({})
        libraries, findings, stale = audit.audit([TREE, TREE], {}, ask, fetch)
        self.assertEqual((len(libraries), findings, stale), (7, [], []))
        self.assertEqual(len(asked[0]["queries"]), 7)
        self.assertTrue(all(q["package"]["ecosystem"] == "Maven" for q in asked[0]["queries"]))

    def test_a_vulnerability_is_reported_with_its_library_and_summary(self):
        ask, _ = osv({"com.squareup.okio:okio:3.9.0": ["GHSA-x"]})
        _, findings, _ = audit.audit([TREE], {}, ask, fetch)
        self.assertEqual(findings, ["com.squareup.okio:okio:3.9.0  GHSA-x (CVE-2099-1): Something bad"])

    def test_an_allowed_advisory_passes_and_a_stale_allowance_does_not(self):
        ask, _ = osv({"com.squareup.okio:okio:3.9.0": ["GHSA-x"]})
        self.assertEqual(audit.audit([TREE], {"GHSA-x": "why"}, ask, fetch)[1:], ([], []))
        ask, _ = osv({})
        self.assertEqual(audit.audit([TREE], {"GHSA-x": "why"}, ask, fetch)[1:], ([], ["GHSA-x"]))

    def test_a_rich_requested_version_is_never_asked_as_a_version(self):
        ask, asked = osv({})
        audit.audit([TREE], {}, ask, fetch)
        self.assertFalse([q for q in asked[0]["queries"] if "{" in q["version"] or "prefer" in q["version"]])

    def test_the_resolved_version_is_asked_not_the_requested_one(self):
        ask, _ = osv({"org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.0": ["GHSA-old"]})
        self.assertEqual(audit.audit([TREE], {}, ask, fetch)[1], [])


if __name__ == "__main__":
    unittest.main()

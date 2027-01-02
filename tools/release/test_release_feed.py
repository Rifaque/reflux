"""Self-test of `release_feed.py` (SEC-03, UPD-01, UPD-08): the feed from published records, its signing with a key made here
in a temporary folder, and each way a feed is refused. No real key is used or made outside the temporary folder.

    python -I -m unittest discover -s tools/release -p 'test_release_feed.py'
"""
import base64
import importlib.util
import json
import pathlib
import shutil
import subprocess
import sys
import tempfile
import unittest
import unittest.mock

HERE = pathlib.Path(__file__).resolve().parent
sys.dont_write_bytecode = True
spec = importlib.util.spec_from_file_location("release_feed", HERE / "release_feed.py")
feed_tool = importlib.util.module_from_spec(spec)
spec.loader.exec_module(feed_tool)

HAVE_OPENSSL = shutil.which("openssl") is not None


def record(version, repo="https://github.com/example/reflux", sha="a" * 64):
    return {"version": version, "channel": "beta" if "beta" in version else ("rc" if "rc" in version else "stable"), "tag": "v" + version,
            "repository": repo, "builtAt": "2026-12-01T00:00:00Z",
            "artifacts": [
                {"name": "reflux-%s-android.aab" % version, "platform": "android", "arch": "universal", "kind": "aab", "size": 5, "sha256": "b" * 64, "distribution": "store"},
                {"name": "reflux-%s-windows-x64-setup.exe" % version, "platform": "windows", "arch": "x64", "kind": "setup", "size": 1234, "sha256": sha, "distribution": "github-release"},
                {"name": "reflux-%s-source.tar.xz" % version, "platform": "source", "arch": "any", "kind": "source", "size": 9, "sha256": "c" * 64, "distribution": "github-release"},
            ]}


def changelog(*versions):
    return "# Changelog\n\n" + "\n".join("## %s — 2026-12-01\n\n### Look & Feel\n\n- Change in %s with `code`.\n" % (v, v) for v in versions)


class FeedTool(unittest.TestCase):
    def setUp(self):
        self.tmp = pathlib.Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp, True)
        self.published = self.tmp / "published"
        self.advisories = self.tmp / "advisories"
        self.published.mkdir()
        self.advisories.mkdir()

    def add(self, version, **kw):
        (self.published / (version + ".json")).write_text(json.dumps(record(version, **kw)))

    def build(self, *versions, advisories=True):
        for v in versions:
            self.add(v)
        return feed_tool.build_feed(self.published, self.advisories, changelog(*versions), "2026-12-19T00:00:00Z", 120)

    def test_the_feed_lists_desktop_files_from_the_records_in_version_order(self):
        feed = self.build("1.0.0", "0.9.0-beta.4", "1.0.0-rc.1")
        self.assertEqual(["0.9.0-beta.4", "1.0.0-rc.1", "1.0.0"], [r["version"] for r in feed["releases"]])
        self.assertEqual(["beta", "rc", "stable"], [r["channel"] for r in feed["releases"]])
        file = feed["releases"][0]["files"]
        self.assertEqual(1, len(file), "no store file and no source bundle")
        self.assertEqual("https://github.com/example/reflux/releases/download/v0.9.0-beta.4/reflux-0.9.0-beta.4-windows-x64-setup.exe", file[0]["url"])
        self.assertEqual("• Change in 0.9.0-beta.4 with code.", feed["releases"][0]["notes"])
        self.assertEqual("2027-04-18T00:00:00Z", feed["validUntil"])

    def test_the_form_is_canonical(self):
        self.assertEqual(b'{"a":{"x":-5,"y":null,"z":true},"b":[1,"a\\u0001\\n\\"\xc3\xa9"]}', feed_tool.canonical({"b": [1, "a\x01\n\"é"], "a": {"z": True, "y": None, "x": -5}}))
        with self.assertRaises(SystemExit):
            feed_tool.canonical({"a": 1.5})

    def test_a_version_order_is_the_policys(self):
        v = feed_tool.parse_version
        self.assertLess(v("0.9.0-beta.3"), v("1.0.0-rc.1"))
        self.assertLess(v("1.0.0-rc.1"), v("1.0.0"))
        self.assertLess(v("1.0.1"), v("1.1.0-beta.1"))
        self.assertLess(v("0.9.0-beta.9"), v("0.9.0-beta.10"))

    def test_a_security_advisory_is_carried_with_its_paragraph(self):
        (self.advisories / "1.0.1.json").write_text(json.dumps({"version": "1.0.1", "urgency": "security", "summary": " A flaw. ", "libraryFormat": 7}))
        feed = self.build("1.0.0", "1.0.1")
        self.assertEqual({"urgency": "security", "securitySummary": "A flaw.", "libraryFormat": 7}, {k: feed["releases"][1][k] for k in ("urgency", "securitySummary", "libraryFormat")})
        self.assertEqual("normal", feed["releases"][0]["urgency"])

    def test_a_security_advisory_without_a_summary_is_refused(self):
        (self.advisories / "1.0.0.json").write_text(json.dumps({"version": "1.0.0", "urgency": "security"}))
        with self.assertRaises(SystemExit):
            self.build("1.0.0")

    def test_a_patch_with_another_library_format_is_refused(self):
        (self.advisories / "1.0.0.json").write_text(json.dumps({"version": "1.0.0", "libraryFormat": 7}))
        (self.advisories / "1.0.1.json").write_text(json.dumps({"version": "1.0.1", "libraryFormat": 8}))
        with self.assertRaises(SystemExit) as raised:
            self.build("1.0.0", "1.0.1")
        self.assertIn("a patch never changes stored data", str(raised.exception))

    def test_a_minor_may_change_the_library_format(self):
        (self.advisories / "1.0.0.json").write_text(json.dumps({"version": "1.0.0", "libraryFormat": 7}))
        (self.advisories / "1.1.0.json").write_text(json.dumps({"version": "1.1.0", "libraryFormat": 8}))
        self.assertEqual(2, len(self.build("1.0.0", "1.1.0")["releases"]))

    def test_a_record_whose_channel_disagrees_with_its_version_is_refused(self):
        (self.published / "1.0.0-rc.1.json").write_text(json.dumps(dict(record("1.0.0-rc.1"), channel="stable")))
        with self.assertRaises(SystemExit):
            feed_tool.build_feed(self.published, self.advisories, changelog("1.0.0-rc.1"), "2026-12-19T00:00:00Z", 120)

    def test_check_refuses_a_version_without_a_record_and_a_changed_file(self):
        feed = self.build("1.0.0")
        path = self.tmp / "releases.json"
        path.write_bytes(feed_tool.canonical(feed))
        self.assertEqual([], feed_tool.check(path, self.published))
        (self.published / "1.0.0.json").unlink()
        self.assertEqual(["1.0.0 has no published record"], feed_tool.check(path, self.published))
        self.add("1.0.0", sha="d" * 64)
        self.assertIn("is not as the record has it", feed_tool.check(path, self.published)[0])
        path.write_text(json.dumps(feed, indent=2))
        self.assertIn("the file is not in canonical form", feed_tool.check(path, self.published))

    @unittest.skipUnless(HAVE_OPENSSL, "needs OpenSSL 3 with Ed25519")
    def withdraw(self, version, **stop):
        (self.advisories / (version + ".json")).write_text(json.dumps({"version": version, "withdrawn": stop or {"at": "2026-12-20T10:00:00Z", "reason": "Library pages did not open"}}))

    def test_a_withdrawn_version_is_left_out_and_the_one_before_is_offered_again(self):
        self.withdraw("0.9.0-beta.5")
        feed = self.build("0.9.0-beta.4", "0.9.0-beta.5")
        self.assertEqual(["0.9.0-beta.4"], [r["version"] for r in feed["releases"]], "never offered again")
        self.assertTrue((self.published / "0.9.0-beta.5.json").exists(), "its record is kept as it is")
        # Its fix, published later with a higher number, is offered as any release is.
        self.add("0.9.0-beta.6")
        feed = feed_tool.build_feed(self.published, self.advisories, changelog("0.9.0-beta.4", "0.9.0-beta.5", "0.9.0-beta.6"), "2026-12-21T00:00:00Z", 120)
        self.assertEqual(["0.9.0-beta.4", "0.9.0-beta.6"], [r["version"] for r in feed["releases"]])

    def test_of_a_version_built_again_the_newest_build_is_offered(self):
        self.add("0.9.0-beta.6")
        again = dict(record("0.9.0-beta.6", sha="d" * 64), revision=2, tag="v0.9.0-beta.6-r2")
        (self.published / "0.9.0-beta.6-r2.json").write_text(json.dumps(again))
        feed = feed_tool.build_feed(self.published, self.advisories, changelog("0.9.0-beta.6"), "2027-01-03T00:00:00Z", 120)
        self.assertEqual(["0.9.0-beta.6"], [r["version"] for r in feed["releases"]])
        file = feed["releases"][0]["files"][0]
        self.assertEqual("d" * 64, file["sha256"])
        self.assertIn("/releases/download/v0.9.0-beta.6-r2/", file["url"])
        path = self.tmp / "releases.json"
        path.write_bytes(feed_tool.canonical(feed))
        self.assertEqual([], feed_tool.check(path, self.published))
        file["sha256"] = "a" * 64
        path.write_bytes(feed_tool.canonical(feed))
        self.assertEqual(1, len(feed_tool.check(path, self.published)), "the first build's file is not offered any more")

    def test_a_withdrawal_says_when_and_why(self):
        self.withdraw("0.9.0-beta.5", at="yesterday", reason="x")
        with self.assertRaises(SystemExit):
            self.build("0.9.0-beta.5")
        self.withdraw("0.9.0-beta.5", at="2026-12-20T10:00:00Z", reason=" ")
        with self.assertRaises(SystemExit):
            self.build("0.9.0-beta.5")

    def test_check_refuses_a_feed_that_still_offers_a_withdrawn_version(self):
        feed = self.build("0.9.0-beta.4", "0.9.0-beta.5")
        path = self.tmp / "releases.json"
        path.write_bytes(feed_tool.canonical(feed))
        self.assertEqual([], feed_tool.check(path, self.published, self.advisories))
        self.withdraw("0.9.0-beta.5")
        self.assertEqual(["0.9.0-beta.5 was withdrawn and is still offered"], feed_tool.check(path, self.published, self.advisories))

    def test_signing_with_a_key_supplied_at_release_time_verifies_and_a_change_does_not(self):
        key = self.tmp / "test-key.pem"
        subprocess.run(["openssl", "genpkey", "-algorithm", "ED25519", "-out", str(key)], check=True, capture_output=True)
        feed = self.tmp / "releases.json"
        feed.write_bytes(feed_tool.canonical(self.build("1.0.0")))
        signature = feed_tool.sign(feed, key)
        public = base64.b64encode(feed_tool.public_raw(key)).decode()
        self.assertRegex(signature, r"^ed25519 [0-9a-f]{8} [A-Za-z0-9+/=]{88}\n$")
        self.assertTrue(feed_tool.verify(feed, signature, public))
        feed.write_bytes(feed.read_bytes().replace(b"1.0.0", b"1.0.9"))
        self.assertFalse(feed_tool.verify(feed, signature, public))
        other = self.tmp / "other.pem"
        subprocess.run(["openssl", "genpkey", "-algorithm", "ED25519", "-out", str(other)], check=True, capture_output=True)
        feed.write_bytes(feed_tool.canonical(self.build("1.0.0")))
        self.assertFalse(feed_tool.verify(feed, signature, base64.b64encode(feed_tool.public_raw(other)).decode()))

    def make(self, *typed, name="new.pem", terminal=True):
        with unittest.mock.patch.object(feed_tool.getpass, "getpass", side_effect=typed), unittest.mock.patch.object(feed_tool.sys, "stdin") as stdin:
            stdin.isatty.return_value = terminal
            return feed_tool.make(self.tmp / name)

    PHRASE = "test fixture passphrase"  # protects keys made and deleted by these tests

    @unittest.skipUnless(HAVE_OPENSSL, "needs OpenSSL 3 with Ed25519")
    def test_a_new_key_is_encrypted_proved_and_opens_again(self):
        raw, line = self.make(self.PHRASE, self.PHRASE)
        self.assertTrue((self.tmp / "new.pem").read_text().startswith("-----BEGIN ENCRYPTED PRIVATE KEY-----"))
        self.assertEqual(line, (self.tmp / "new.proof").read_text())
        derived = subprocess.run(["openssl", "pkey", "-pubin", "-in", str(self.tmp / "new.pub.pem"), "-outform", "DER"], check=True, capture_output=True).stdout
        self.assertEqual(feed_tool.SPKI_HEAD + raw, derived, "the public file is the private key's own half")
        with unittest.mock.patch.object(feed_tool.getpass, "getpass", return_value=self.PHRASE):
            self.assertEqual((raw, line), feed_tool.prove(self.tmp / "new.pem"))
        with unittest.mock.patch.object(feed_tool.getpass, "getpass", return_value="another passphrase here"):
            with self.assertRaises(SystemExit) as refused:
                feed_tool.prove(self.tmp / "new.pem")
        self.assertIn("the passphrase is wrong", str(refused.exception))

    @unittest.skipUnless(HAVE_OPENSSL, "needs OpenSSL 3 with Ed25519")
    def test_a_key_is_not_made_over_another(self):
        self.make(self.PHRASE, self.PHRASE)
        before = (self.tmp / "new.pem").read_bytes()
        with self.assertRaises(SystemExit):
            self.make(self.PHRASE, self.PHRASE)
        self.assertEqual(before, (self.tmp / "new.pem").read_bytes())

    def test_a_passphrase_that_could_lock_the_key_makes_none(self):
        for typed in (("\x16",), ("short",), (self.PHRASE + "é",), (self.PHRASE + " ",), (self.PHRASE, self.PHRASE + "x")):
            with self.assertRaises(SystemExit) as refused:
                self.make(*typed)
            self.assertNotIn(typed[0], str(refused.exception).replace("Nothing was made", ""), "never repeated")
            self.assertEqual([], list(self.tmp.glob("new*")))

    def test_a_key_is_made_only_in_a_terminal_of_ones_own(self):
        with self.assertRaises(SystemExit):
            self.make(self.PHRASE, self.PHRASE, terminal=False)
        self.assertEqual([], list(self.tmp.glob("new*")))

    @unittest.skipUnless(HAVE_OPENSSL, "needs OpenSSL 3 with Ed25519")
    def test_a_key_that_fails_its_proof_is_not_kept(self):
        with unittest.mock.patch.object(feed_tool, "verify", return_value=False), self.assertRaises(SystemExit):
            self.make(self.PHRASE, self.PHRASE)
        self.assertEqual([], list(self.tmp.glob("new*")))

    def test_the_proof_is_no_feed(self):
        with self.assertRaises(ValueError):
            json.loads(feed_tool.PROOF)

    def test_appimage_and_flatpak_files_are_listed(self):
        extra = record("1.0.0")
        for kind in ("appimage", "flatpak", "snap"):
            extra["artifacts"].append({"name": "reflux-1.0.0-linux-x86_64." + kind, "platform": "linux", "arch": "x64", "kind": kind,
                                       "size": 7, "sha256": "e" * 64, "distribution": "github-release"})
        (self.published / "1.0.0.json").write_text(json.dumps(extra))
        feed = feed_tool.build_feed(self.published, self.advisories, changelog("1.0.0"), "2026-12-19T00:00:00Z", 120)
        self.assertEqual(["appimage", "flatpak", "setup"], sorted(f["kind"] for f in feed["releases"][0]["files"]))

    def openssl_key(self, name, *extra, **kw):
        path = self.tmp / name
        subprocess.run(["openssl", "genpkey", "-algorithm", "ED25519", "-out", str(path), *extra], check=True, capture_output=True, **kw)
        return path

    @unittest.skipUnless(HAVE_OPENSSL, "needs OpenSSL 3 with Ed25519")
    def test_a_wrong_missing_or_garbled_signature_is_refused(self):
        key, other = self.openssl_key("test-key.pem"), self.openssl_key("other.pem")
        feed = self.tmp / "releases.json"
        feed.write_bytes(feed_tool.canonical(self.build("1.0.0")))
        public = base64.b64encode(feed_tool.public_raw(key)).decode()
        sig = self.tmp / "releases.json.sig"
        self.assertEqual(["there is no signature file releases.json.sig"], feed_tool.check_signature(feed, sig, public))
        good = feed_tool.sign(feed, key)
        for bad in (feed_tool.sign(feed, other), good[:40], good.replace("ed25519", "rsa"), "ed25519 00000000 !!!!\n", ""):
            sig.write_text(bad)
            self.assertEqual(["the signature does not verify"], feed_tool.check_signature(feed, sig, public), bad)
        sig.write_text(good)
        self.assertEqual([], feed_tool.check_signature(feed, sig, public))
        self.assertFalse(feed_tool.verify(feed, good, "not base64"))

    @unittest.skipUnless(HAVE_OPENSSL, "needs OpenSSL 3 with Ed25519")
    def test_the_built_in_keys_are_used_when_none_is_named(self):
        source = self.tmp / "ReleaseKeys.kt"
        source.write_text('    const val CURRENT = PLACEHOLDER\n    const val NEXT = PLACEHOLDER\n')
        self.assertEqual([], feed_tool.built_in_keys(source))
        source.write_text('    const val CURRENT = "AAA="\n    const val NEXT = "BBB="\n')
        self.assertEqual(["AAA=", "BBB="], feed_tool.built_in_keys(source))

    @unittest.skipUnless(HAVE_OPENSSL, "needs OpenSSL 3 with Ed25519")
    def test_an_encrypted_key_signs_with_its_passphrase_asked_for(self):
        phrase = "test-fixture-passphrase"  # protects a key made and deleted by this test
        key = self.openssl_key("locked.pem", "-aes-256-cbc", "-pass", "pass:" + phrase)
        feed = self.tmp / "releases.json"
        feed.write_bytes(feed_tool.canonical(self.build("1.0.0")))
        with unittest.mock.patch.object(feed_tool.getpass, "getpass", return_value=phrase):
            signature = feed_tool.sign(feed, key)
            self.assertTrue(feed_tool.verify(feed, signature, base64.b64encode(feed_tool.public_raw(key)).decode()))
        with unittest.mock.patch.object(feed_tool.getpass, "getpass", return_value="wrong"):
            with self.assertRaises(SystemExit):
                feed_tool.sign(feed, key)

    @unittest.skipUnless(HAVE_OPENSSL, "needs OpenSSL 3 with Ed25519")
    def test_a_file_that_is_not_an_ed25519_key_is_refused(self):
        bad = self.tmp / "bad.pem"
        bad.write_text("not a key")
        with self.assertRaises(SystemExit):
            feed_tool.public_raw(bad)


if __name__ == "__main__":
    unittest.main()

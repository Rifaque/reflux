"""Self-test of `check_update_keys.py`, the check of the public update keys. Keys are made here in a temporary folder or
are the published RFC 8032 vectors; none is a release key.

    python -I -m unittest discover -s tools/release -p 'test_check_update_keys.py'
"""
import base64
import importlib.util
import pathlib
import shutil
import subprocess
import sys
import tempfile
import unittest

HERE = pathlib.Path(__file__).resolve().parent
sys.dont_write_bytecode = True
spec = importlib.util.spec_from_file_location("check_update_keys", HERE / "check_update_keys.py")
tool = importlib.util.module_from_spec(spec)
spec.loader.exec_module(tool)


def b64(data):
    return base64.b64encode(data).decode()


@unittest.skipUnless(shutil.which("openssl"), "needs OpenSSL 3 with Ed25519")
class UpdateKeys(unittest.TestCase):
    def setUp(self):
        self.tmp = pathlib.Path(tempfile.mkdtemp())
        self.addCleanup(shutil.rmtree, self.tmp, True)
        self.one, self.one_pub = self.make("test-one")
        self.two, self.two_pub = self.make("test-two")

    def make(self, name):
        key, public = self.tmp / (name + ".pem"), self.tmp / (name + ".pub.pem")
        subprocess.run(["openssl", "genpkey", "-algorithm", "ED25519", "-out", str(key)], check=True, capture_output=True)
        subprocess.run(["openssl", "pkey", "-in", str(key), "-pubout", "-out", str(public)], check=True, capture_output=True)
        return key, public

    def refused(self, value, words):
        for pair in ((value, str(self.two_pub)), (str(self.two_pub), value)):
            with self.assertRaises(tool.Refused) as raised:
                tool.lines(*pair)
            self.assertIn(words, str(raised.exception))
            if value:
                self.assertNotIn(value, str(raised.exception).replace(tool.PLACEHOLDER, ""))

    def test_two_public_keys_give_the_two_lines(self):
        out = tool.lines(str(self.one_pub), str(self.two_pub))
        self.assertRegex(out, r'^    const val CURRENT = "[A-Za-z0-9+/]{43}="\n    const val NEXT = "[A-Za-z0-9+/]{43}="\n$')
        raw = out.split('"')[1]
        self.assertEqual(out, tool.lines(raw, str(self.two_pub)), "the base64 of the raw bytes is taken too")
        for _ in range(8):
            self.assertTrue(tool.usable_point(tool.read(str(self.make("more")[1]))))

    def test_a_private_key_is_refused(self):
        self.refused(str(self.one), "PRIVATE key")
        der = subprocess.run(["openssl", "pkey", "-in", str(self.one), "-outform", "DER"], check=True, capture_output=True).stdout
        self.refused(b64(der), "PRIVATE key")

    def test_wrong_form_and_length_are_refused(self):
        self.refused("not base64!!", "not base64")
        self.refused(b64(bytes([7]) * 31), "31 bytes")
        self.refused(tool.PLACEHOLDER, "placeholder")
        self.refused("", "0 bytes")

    def test_points_that_are_no_key_and_test_vectors_are_refused(self):
        self.refused(b64(bytes(32)), "not a usable")
        self.refused(b64(bytes([1]) + bytes(31)), "not a usable")
        self.refused(b64(bytes([2]) + bytes(31)), "not a usable")
        self.refused(b64(bytes.fromhex("26e8958fc2b227b045c3f489f2ef98f0d5dfac05d3c63339b13802886d53fc05")), "not a usable")
        for vector in tool.TEST_VECTORS:
            self.refused(b64(vector), "published test key")

    def test_the_same_key_twice_is_refused(self):
        with self.assertRaises(tool.Refused):
            tool.lines(str(self.one_pub), str(self.one_pub))

    def test_the_test_vectors_are_those_of_the_build_gate(self):
        gate = (HERE.parents[1] / "core/src/jvmMain/kotlin/dev/reflux/core/update/ReleaseKeysCheck.kt").read_text(encoding="utf-8")
        for vector in tool.TEST_VECTORS:
            self.assertIn(vector.hex(), gate)


if __name__ == "__main__":
    unittest.main()

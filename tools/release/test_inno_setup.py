"""Self-test of inno_setup.py: the pin it reads, and that only the pinned bytes are kept.

    python -I -m unittest discover -s tools/release -p 'test_*.py'
"""
import hashlib
import importlib.util
import pathlib
import sys
import tempfile
import unittest

HERE = pathlib.Path(__file__).resolve().parent
sys.dont_write_bytecode = True
spec = importlib.util.spec_from_file_location("inno_setup", HERE / "inno_setup.py")
inno = importlib.util.module_from_spec(spec)
spec.loader.exec_module(inno)


class InnoSetup(unittest.TestCase):
    def test_the_pin_in_the_repository_is_whole_and_names_its_version(self):
        pin = inno.read_pin(inno.PIN.read_text(encoding="utf-8"))
        self.assertIn(pin["version"], pin["url"])

    def test_a_pin_that_is_not_inno_setups_own_release_is_refused(self):
        good = inno.PIN.read_text(encoding="utf-8")
        for bad in (good.replace("https://github.com/jrsoftware/", "https://example.org/"), good.replace("sha256=8", "sha256=x"), good.replace("publisher=", "by=")):
            with self.assertRaises(SystemExit):
                inno.read_pin(bad)

    def test_only_the_pinned_bytes_are_kept(self):
        folder = pathlib.Path(tempfile.mkdtemp())
        source, target = folder / "source.exe", folder / "target.exe"
        source.write_bytes(b"MZ something")
        with self.assertRaises(SystemExit):
            inno.fetch(source.as_uri(), "0" * 64, target, attempts=2)
        self.assertFalse(target.exists())
        inno.fetch(source.as_uri(), hashlib.sha256(b"MZ something").hexdigest(), target)
        self.assertEqual(b"MZ something", target.read_bytes())


if __name__ == "__main__":
    unittest.main()

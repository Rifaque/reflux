"""Self-test of `release.py verify` (docs/release/RELEASE.md, "Release system"): what passes, and each way a release is refused.

    python -I -m unittest discover -s tools/release -p 'test_*.py'

Builds small stand-in releases in a temporary folder (a Linux archive, a Windows zip with a libmpv inside, the
Windows installer, the libmpv source bundle, an AAB as the store artifact), with the manifest, SHA256SUMS (public files only), and
provenance as release.py writes them. No APK: reading one needs the Android SDK, and the APK checks run in every real
verification; the identity rules are tested on their own (check_apk_identity).
"""
import hashlib
import importlib.util
import io
import json
import pathlib
import sys
import tempfile
import unittest
import zipfile
from contextlib import redirect_stdout

HERE = pathlib.Path(__file__).resolve().parent
sys.dont_write_bytecode = True  # nothing written into the source tree
spec = importlib.util.spec_from_file_location("release", HERE / "release.py")
release = importlib.util.module_from_spec(spec)
spec.loader.exec_module(release)

COMMIT = "0123456789abcdef0123456789abcdef01234567"
DLL = b"MZ stand-in for libmpv-2.dll"


# The start of a real .deb: an ar archive whose first member, debian-binary, holds "2.0".
DEB = b"!<arch>\n" + b"debian-binary   1733376000  0     0     100644  4         `\n" + b"2.0\n" + b"control.tar.zst stand-in"


def sha(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


class Verify(unittest.TestCase):
    def setUp(self):
        self.dir = pathlib.Path(tempfile.mkdtemp())
        self.installer_extra = {"signed": False}
        self.deb_extra = {"package": "reflux", "packageVersion": "0.9.0~beta.1", "depends": "libmpv2"}
        zipped = io.BytesIO()
        with zipfile.ZipFile(zipped, "w") as z:
            z.writestr("reflux-0.9.0-beta.1-windows-x64/app/resources/libmpv-2.dll", DLL)
            z.writestr("reflux-0.9.0-beta.1-windows-x64/Reflux.exe", b"exe")
        self.files = {
            "reflux-0.9.0-beta.1-windows-x64.zip": (zipped.getvalue(), "windows", "zip"),
            "reflux-0.9.0-beta.1-windows-x64-setup.exe": (b"MZ installer stand-in", "windows", "setup"),
            "reflux-0.9.0-beta.1-linux-x64.tar.gz": (b"tar.gz stand-in", "linux", "tar.gz"),
            "reflux-0.9.0-beta.1-linux-amd64.deb": (DEB, "linux", "deb"),
            "reflux-0.9.0-beta.1-libmpv-source.tar.xz": (b"source stand-in", "source", "source"),
            "reflux-0.9.0-beta.1-android.aab": (b"aab stand-in", "android", "aab"),
        }
        self.write()

    def write(self, dll_digest=None, subjects=None, sums=None, commit=COMMIT):
        artifacts = []
        for name, (data, platform, kind) in self.files.items():
            (self.dir / name).write_bytes(data)
            artifacts.append({"name": name, "platform": platform, "arch": "x64", "kind": kind, "size": len(data), "sha256": sha(data),
                              "distribution": "store" if kind in ("apk", "aab") else "github-release"})
            if kind == "setup":
                artifacts[-1].update(self.installer_extra)
            if kind == "deb":
                artifacts[-1].update(self.deb_extra)
        manifest = {"schema": 2, "version": "0.9.0-beta.1", "linuxVersion": "0.9.0~beta.1", "tag": "v0.9.0-beta.1", "androidPackage": "dev.rsxdevelops.reflux", "commit": commit, "artifacts": artifacts}
        (self.dir / "manifest.json").write_text(json.dumps(manifest, indent=2) + "\n")
        public = [a for a in artifacts if a["distribution"] == "github-release"]
        (self.dir / "SHA256SUMS").write_text(sums if sums is not None else "".join("%s  %s\n" % (a["sha256"], a["name"]) for a in public), newline="\n")
        provenance = {
            "subject": subjects if subjects is not None else [{"name": a["name"], "digest": {"sha256": a["sha256"]}} for a in artifacts],
            "predicate": {"buildDefinition": {"resolvedDependencies": [
                {"uri": "git+https://github.com/Rifaque/reflux@" + COMMIT, "digest": {"gitCommit": COMMIT}},
                {"uri": "git+...#tools/libmpv", "digest": {"sha256": dll_digest or sha(DLL)}, "annotations": {"use": "windows libmpv-2.dll, built by tools/libmpv"}},
            ]}},
        }
        (self.dir / "provenance.intoto.json").write_text(json.dumps(provenance))

    def verify(self, folder=None, public=False):
        out = io.StringIO()
        with redirect_stdout(out):
            code = release.verify(type("Args", (), {"dir": str(folder or self.dir), "public": public})())
        return code, out.getvalue()

    def public_dir(self):
        """What the draft job attaches and a person downloads: stage-public's output."""
        target = pathlib.Path(tempfile.mkdtemp()) / "public"
        with redirect_stdout(io.StringIO()):
            code = release.stage_public(type("Args", (), {"dir": str(self.dir), "out": str(target)})())
        self.assertEqual(0, code)
        return target

    def test_a_good_release_verifies(self):
        code, out = self.verify()
        self.assertEqual(0, code, out)
        self.assertIn("verified 6 artifacts", out)

    def test_the_ubuntu_package_is_checked_as_a_debian_package_of_this_release(self):
        name = "reflux-0.9.0-beta.1-linux-amd64.deb"
        self.files[name] = (b"<html>not found</html>", "linux", "deb")
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("not a Debian package", out)
        self.files[name] = (DEB, "linux", "deb")
        self.deb_extra["packageVersion"] = "0.9.0~beta.2"
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("package version", out)

    def test_an_ubuntu_package_without_the_linux_archive_is_refused(self):
        del self.files["reflux-0.9.0-beta.1-linux-x64.tar.gz"]
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("an Ubuntu package without the Linux archive", out)

    def test_the_ubuntu_package_is_on_the_public_release(self):
        public = self.public_dir()
        self.assertTrue((public / "reflux-0.9.0-beta.1-linux-amd64.deb").exists())
        code, out = self.verify(public, public=True)
        self.assertEqual(0, code, out)

    def test_a_changed_byte_is_refused(self):
        path = self.dir / "reflux-0.9.0-beta.1-linux-x64.tar.gz"
        path.write_bytes(b"tar.gz stand-iN")
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("does not match the published", out)

    def test_a_libmpv_other_than_the_source_built_one_is_refused(self):
        self.write(dll_digest=sha(b"someone else's build"))
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("not the source-built", out)

    def test_an_installer_that_is_not_a_windows_program_is_refused(self):
        self.files["reflux-0.9.0-beta.1-windows-x64-setup.exe"] = (b"<html>not found</html>", "windows", "setup")
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("not a Windows program", out)

    def test_an_installer_without_its_zip_is_refused(self):
        del self.files["reflux-0.9.0-beta.1-windows-x64.zip"]
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("a Windows installer without the Windows zip", out)

    def test_a_program_of_another_kind_and_one_that_says_it_is_signed_are_refused(self):
        name = "reflux-0.9.0-beta.1-windows-x64-setup.exe"
        self.files[name] = (b"MZ installer stand-in", "windows", "installer")
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("an installer is of kind 'setup'", out)
        self.files[name] = (b"MZ installer stand-in", "windows", "setup")
        self.installer_extra = {"signed": True}
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("says it is not signed", out)

    def test_a_second_installer_is_refused(self):
        self.files["reflux-0.9.0-beta.1-windows-x64-other-setup.exe"] = (b"MZ another", "windows", "setup")
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("more than one Windows installer", out)

    def test_an_installer_under_another_name_is_refused(self):
        self.files["reflux-0.9.0-beta.1-windows-setup.exe"] = self.files.pop("reflux-0.9.0-beta.1-windows-x64-setup.exe")
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("not the Windows installer's name", out)

    def test_a_release_from_before_the_installer_still_verifies(self):
        del self.files["reflux-0.9.0-beta.1-windows-x64-setup.exe"]
        self.write()
        code, out = self.verify()
        self.assertEqual(0, code, out)

    def test_the_installer_is_on_the_public_release(self):
        public = self.public_dir()
        self.assertTrue((public / "reflux-0.9.0-beta.1-windows-x64-setup.exe").exists())
        self.assertIn("-setup.exe", (public / "SHA256SUMS").read_text())
        (public / "reflux-0.9.0-beta.1-windows-x64-setup.exe").unlink()
        code, out = self.verify(public, public=True)
        self.assertEqual(1, code)
        self.assertIn("missing", out)

    def test_a_windows_zip_without_its_libmpv_source_is_refused(self):
        del self.files["reflux-0.9.0-beta.1-libmpv-source.tar.xz"]
        (self.dir / "reflux-0.9.0-beta.1-libmpv-source.tar.xz").unlink()
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("source bundle is not published", out)

    def test_provenance_that_names_other_files_is_refused(self):
        self.write(subjects=[{"name": "something-else.zip", "digest": {"sha256": "0" * 64}}])
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("subjects are not the manifest's artifacts", out)

    def test_a_file_in_sha256sums_but_not_the_manifest_is_refused(self):
        self.write(sums="".join("%s  %s\n" % (sha(d), n) for n, (d, _, k) in self.files.items() if k != "aab") + "%s  extra.bin\n" % ("0" * 64))
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("in SHA256SUMS, not in the manifest", out)

    def test_a_manifest_without_a_full_commit_is_refused(self):
        self.write(commit="abc1234")
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("names no full commit", out)


    def test_the_manifest_says_where_each_artifact_is_distributed(self):
        manifest = json.loads((self.dir / "manifest.json").read_text())
        where = {a["kind"]: a["distribution"] for a in manifest["artifacts"]}
        self.assertEqual({"zip": "github-release", "setup": "github-release", "tar.gz": "github-release", "deb": "github-release", "source": "github-release", "aab": "store"}, where)
        self.assertEqual("store", release.distribution_of({"kind": "apk"}))
        self.assertEqual("github-release", release.distribution_of({"kind": "zip"}))

    def test_sha256sums_lists_only_the_public_files_and_sha256sum_c_passes_on_them(self):
        names = [line.split()[1] for line in (self.dir / "SHA256SUMS").read_text().splitlines()]
        self.assertEqual(5, len(names))
        self.assertNotIn("reflux-0.9.0-beta.1-android.aab", names)
        public = self.public_dir()
        for line in (public / "SHA256SUMS").read_text().splitlines():  # `sha256sum -c SHA256SUMS`, with no flags
            digest, name = line.split()
            self.assertEqual(digest, sha((public / name).read_bytes()))

    def test_a_store_artifact_in_sha256sums_is_refused(self):
        self.write(sums="".join("%s  %s\n" % (sha(d), n) for n, (d, _, _) in self.files.items()))
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("lists only the public release's files", out)

    def test_a_public_release_directory_verifies_without_the_store_artifacts(self):
        public = self.public_dir()
        self.assertEqual({"SHA256SUMS", "manifest.json", "provenance.intoto.json"} | {n for n, (_, _, k) in self.files.items() if k != "aab"},
                         {p.name for p in public.iterdir()})
        code, out = self.verify(public, public=True)
        self.assertEqual(0, code, out)
        self.assertIn("verified 5 artifacts", out)
        # ... and as a full build it is refused: the AAB is missing.
        code, out = self.verify(public)
        self.assertEqual(1, code)
        self.assertIn("android.aab: missing", out)

    def test_a_public_release_missing_a_public_artifact_is_refused(self):
        public = self.public_dir()
        (public / "reflux-0.9.0-beta.1-linux-x64.tar.gz").unlink()
        code, out = self.verify(public, public=True)
        self.assertEqual(1, code)
        self.assertIn("linux-x64.tar.gz: missing", out)

    def test_a_public_release_carrying_the_aab_or_an_unknown_file_is_refused(self):
        public = self.public_dir()
        (public / "reflux-0.9.0-beta.1-android.aab").write_bytes(self.files["reflux-0.9.0-beta.1-android.aab"][0])
        (public / "notes.txt").write_text("x")
        code, out = self.verify(public, public=True)
        self.assertEqual(1, code)
        self.assertIn("a store artifact is on the public release", out)
        self.assertIn("notes.txt: not part of the release", out)

    def test_a_store_artifact_marked_for_the_public_release_is_refused(self):
        manifest = json.loads((self.dir / "manifest.json").read_text())
        manifest["artifacts"][-1]["distribution"] = "github-release"
        (self.dir / "manifest.json").write_text(json.dumps(manifest))
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("distribution github-release, a aab is store", out)



# The first bytes of a real RPM (its lead) and of a Zstandard-compressed Arch package.
RPM = b"\xed\xab\xee\xdb\x03\x00\x00\x00" + b"rpm stand-in"
PACMAN = b"\x28\xb5\x2f\xfd" + b"zstd stand-in"
APPIMAGE = b"\x7fELF\x02\x01\x01\x00AI\x02\x00" + b"runtime and squashfs stand-in"
FLATPAK = b"flatpak\x00" + b"bundle stand-in"


class AndroidOnly(Verify):
    """A build of the two Android packages alone: accepted only where one is asked for, and never a public release."""

    def setUp(self):
        super().setUp()
        for path in self.dir.iterdir():
            path.unlink()
        self.files = {"reflux-0.9.0-beta.1-android.apk": (b"apk stand-in", "android", "apk"),
                      "reflux-0.9.0-beta.1-android.aab": (b"aab stand-in", "android", "aab")}
        self.write()
        self.scope("android-only")
        identity = {"package": "dev.rsxdevelops.reflux", "versionCode": 90031, "versionName": "0.9.0-beta.1", "debuggable": False, "signerSha256": "ab"}
        real, release.apk_identity = release.apk_identity, lambda apk: identity
        self.addCleanup(setattr, release, "apk_identity", real)

    def scope(self, value):
        manifest = json.loads((self.dir / "manifest.json").read_text())
        manifest["scope"] = value
        for a in manifest["artifacts"]:
            if a["kind"] == "apk":
                a["android"] = {"package": "dev.rsxdevelops.reflux", "versionCode": 90031, "versionName": "0.9.0-beta.1"}
        (self.dir / "manifest.json").write_text(json.dumps(manifest))

    def check(self, signer=None, public=False):
        out = io.StringIO()
        with redirect_stdout(out):
            code = release.verify(type("Args", (), {"dir": str(self.dir), "public": public, "android_only": True, "expect_signer_sha256": signer})())
        return code, out.getvalue()

    def test_it_verifies_when_asked_for(self):
        code, out = self.check()
        self.assertEqual(0, code, out)
        self.assertIn("verified 2 artifacts", out)
        self.assertIn("Android only", out)
        self.assertEqual("", (self.dir / "SHA256SUMS").read_text(), "nothing of it is for the public release")

    def test_the_signer_is_still_checked(self):
        self.assertEqual(0, self.check(signer="AB")[0])
        code, out = self.check(signer="cd")
        self.assertEqual(1, code)
        self.assertIn("signed by certificate", out)

    def test_it_is_refused_wherever_a_whole_release_is_expected(self):
        for public in (False, True):
            code, out = self.verify(public=public)
            self.assertEqual(1, code)
            self.assertIn("never a GitHub release", out)
        self.assertEqual(1, self.check(public=True)[0])
        target = pathlib.Path(tempfile.mkdtemp())
        with redirect_stdout(io.StringIO()):
            self.assertEqual(1, release.stage_public(type("Args", (), {"dir": str(self.dir), "out": str(target / "public")})()))
            self.assertEqual(1, release.publish_record(type("Args", (), {"dir": str(self.dir), "out": str(target / "record"), "expect_commit": None, "github_release": None})()))
        self.assertEqual([], list(target.iterdir()))

    def test_a_whole_release_is_not_an_android_only_one(self):
        self.scope(None)
        self.assertIn("does not say it is Android only", self.check()[1])

    def test_a_desktop_file_beside_or_in_it_is_refused(self):
        stray = self.dir / "reflux-0.9.0-beta.1-windows-x64.zip"
        stray.write_bytes(b"zip")
        code, out = self.check()
        self.assertEqual(1, code)
        self.assertIn("windows-x64.zip: not part of an Android-only build", out)
        stray.unlink()
        self.files["reflux-0.9.0-beta.1-linux-x64.tar.gz"] = (b"tar.gz stand-in", "linux", "tar.gz")
        self.write()
        self.scope("android-only")
        self.assertIn("one APK and one bundle", self.check()[1])

    def test_it_needs_both_packages(self):
        (self.dir / "reflux-0.9.0-beta.1-android.apk").unlink()
        del self.files["reflux-0.9.0-beta.1-android.apk"]
        self.write()
        self.scope("android-only")
        self.assertEqual(1, self.check()[0])

    def test_gradle_is_asked_for_no_desktop_task_and_for_the_same_ones_as_before_otherwise(self):
        android = ["releaseInfo", ":android:app:assembleRelease", ":android:app:bundleRelease"]
        self.assertEqual(android, release.gradle_tasks(True, android_only=True))
        self.assertEqual(android + [":desktop:app:packageDesktopArchive", ":desktop:app:packageWindowsInstaller"], release.gradle_tasks(True))
        self.assertEqual(android + [":desktop:app:packageDesktopArchive"], release.gradle_tasks(False))

    def test_it_takes_no_tag_no_desktop_file_and_no_placeholder_flag(self):
        for given in ({"tag": "v1"}, {"add": ["x.tar.gz"]}, {"allow_placeholder_update_key": True}):
            args = {"android_only": True, "candidate": True, "tag": None, "add": None, "allow_placeholder_update_key": False, **given}
            with self.assertRaises(SystemExit) as refused:
                release.build(type("Args", (), args)())
            self.assertIn("--android-only is for the stores", str(refused.exception))


# AndroidOnly uses Verify's helpers, not its tests, which are of a whole release.
for _name in [n for n in vars(Verify) if n.startswith("test_")]:
    setattr(AndroidOnly, _name, None)


class LinuxPackages(unittest.TestCase):
    """The RPM and the Arch package (RC 1 Part 8): checked like the Ubuntu package, each by its own format and version rule.
    Verify's release folder and helpers, without its own tests."""
    verify = Verify.verify
    public_dir = Verify.public_dir

    def setUp(self):
        Verify.setUp(self)
        self.files["reflux-0.9.0-beta.1-linux-x86_64.rpm"] = (RPM, "linux", "rpm")
        self.files["reflux-0.9.0-beta.1-linux-x86_64.pkg.tar.zst"] = (PACMAN, "linux", "pacman")
        self.package_extra = {
            "rpm": {"package": "reflux", "packageVersion": "0.9.0~beta.1-1", "depends": "libmpv.so.2()(64bit)"},
            "pacman": {"package": "reflux", "packageVersion": "0.9.0beta.1-1", "depends": "libmpv.so=2-64"},
        }
        self.write()

    def write(self, **kwargs):
        Verify.write(self, **kwargs)
        manifest = json.loads((self.dir / "manifest.json").read_text())
        for artifact in manifest["artifacts"]:
            artifact.update(getattr(self, "package_extra", {}).get(artifact["kind"], {}))
        (self.dir / "manifest.json").write_text(json.dumps(manifest, indent=2) + "\n")

    def test_a_good_release_with_both_packages_verifies(self):
        code, out = self.verify()
        self.assertEqual(0, code, out)
        self.assertIn("verified 8 artifacts", out)

    def test_each_package_version_follows_its_formats_rule(self):
        self.assertEqual("1.0.0~rc.1-1", release.LINUX_PACKAGES["rpm"]["version"]("1.0.0-rc.1"))
        self.assertEqual("1.0.0rc.1-1", release.LINUX_PACKAGES["pkg.tar.zst"]["version"]("1.0.0-rc.1"))
        self.assertEqual("1.0.0-1", release.LINUX_PACKAGES["rpm"]["version"]("1.0.0"))
        self.assertEqual("1.0.0-1", release.LINUX_PACKAGES["pkg.tar.zst"]["version"]("1.0.0"))
        self.package_extra["pacman"]["packageVersion"] = "0.9.0-beta.1-1"
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("package version '0.9.0-beta.1-1'", out)

    def test_a_file_that_is_not_its_format_is_refused(self):
        self.files["reflux-0.9.0-beta.1-linux-x86_64.rpm"] = (b"<html>not found</html>", "linux", "rpm")
        self.files["reflux-0.9.0-beta.1-linux-x86_64.pkg.tar.zst"] = (b"PK not zstd", "linux", "pacman")
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("not an RPM package", out)
        self.assertIn("not a Zstandard-compressed Arch package", out)

    def test_a_package_without_the_linux_archive_is_refused(self):
        del self.files["reflux-0.9.0-beta.1-linux-x64.tar.gz"]
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("a Linux package without the Linux archive", out)

    def test_a_package_recorded_as_another_kind_is_refused(self):
        self.files["reflux-0.9.0-beta.1-linux-x86_64.rpm"] = (RPM, "linux", "tar.gz")
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code)
        self.assertIn("a Linux package recorded as kind 'tar.gz'", out)

    def test_both_packages_are_on_the_public_release(self):
        public = self.public_dir()
        self.assertTrue((public / "reflux-0.9.0-beta.1-linux-x86_64.rpm").exists())
        self.assertTrue((public / "reflux-0.9.0-beta.1-linux-x86_64.pkg.tar.zst").exists())
        code, out = self.verify(public, public=True)
        self.assertEqual(0, code, out)

class LinuxSetup(unittest.TestCase):
    """Reflux Setup for Linux: of the Windows installer's kind, on the public release, beside the archive it installs."""
    verify = Verify.verify
    public_dir = Verify.public_dir
    write = Verify.write
    NAME = "reflux-0.9.0-beta.1-linux-x64-setup.AppImage"

    def setUp(self):
        Verify.setUp(self)
        self.files[self.NAME] = (APPIMAGE, "linux", "setup")
        self.write()

    def refused(self, text):
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code, out)
        self.assertIn(text, out)

    def test_it_verifies_beside_the_windows_installer_and_is_public(self):
        code, out = self.verify()
        self.assertEqual(0, code, out)
        self.assertIn(self.NAME, (self.public_dir() / "SHA256SUMS").read_text())

    def test_another_program_is_refused(self):
        self.files[self.NAME] = (b"\x7fELF\x02\x01\x01\x00\x00\x00\x00 program", "linux", "setup")
        self.refused("not a type 2 AppImage")

    def test_another_kind_is_refused(self):
        self.files[self.NAME] = (APPIMAGE, "linux", "appimage")
        self.refused("not the name and kind of Reflux Setup")

    def test_without_the_archive_it_is_refused(self):
        archive = next(n for n in self.files if n.endswith("-linux-x64.tar.gz"))
        del self.files[archive]
        (self.dir / archive).unlink()
        self.refused("Reflux Setup without the Linux archive")


class PortablePackages(unittest.TestCase):
    """The AppImage and the Flatpak: files of the public release, made from the archive, the Flatpak with its libraries' source."""
    verify = Verify.verify
    public_dir = Verify.public_dir
    write = LinuxPackages.write
    APPIMAGE_NAME = "reflux-0.9.0-beta.1-linux-x86_64.AppImage"
    FLATPAK_NAME = "reflux-0.9.0-beta.1-linux-x86_64.flatpak"
    SOURCE_NAME = "reflux-0.9.0-beta.1-flatpak-libmpv-source.tar.xz"

    def setUp(self):
        Verify.setUp(self)
        self.files[self.APPIMAGE_NAME] = (APPIMAGE, "linux", "appimage")
        self.files[self.FLATPAK_NAME] = (FLATPAK, "linux", "flatpak")
        self.files[self.SOURCE_NAME] = (b"sources stand-in", "source", "source")
        self.package_extra = {
            "appimage": {"package": "reflux", "packageVersion": "0.9.0-beta.1", "depends": "libmpv.so.2"},
            "flatpak": {"package": "dev.rsxdevelops.reflux", "packageVersion": "0.9.0-beta.1", "depends": "org.freedesktop.Platform//26.08"},
        }
        self.write()

    def refused(self, text):
        self.write()
        code, out = self.verify()
        self.assertEqual(1, code, out)
        self.assertIn(text, out)

    def test_both_verify_and_are_on_the_public_release(self):
        code, out = self.verify()
        self.assertEqual(0, code, out)
        public = self.public_dir()
        for name in (self.APPIMAGE_NAME, self.FLATPAK_NAME, self.SOURCE_NAME):
            self.assertTrue((public / name).exists(), name)
            self.assertIn(name, (public / "SHA256SUMS").read_text())

    def test_a_plain_program_is_not_an_appimage(self):
        self.files[self.APPIMAGE_NAME] = (b"\x7fELF\x02\x01\x01\x00\x00\x00\x00 program", "linux", "appimage")
        self.refused("not a type 2 AppImage")

    def test_another_file_is_not_a_flatpak_bundle(self):
        self.files[self.FLATPAK_NAME] = (b"<html>not found</html>", "linux", "flatpak")
        self.refused("not a Flatpak bundle")

    def test_a_flatpak_without_its_libraries_source_is_refused(self):
        del self.files[self.SOURCE_NAME]
        (self.dir / self.SOURCE_NAME).unlink()
        self.refused("the source of its libraries is not published beside it")

    def test_the_flatpaks_source_does_not_stand_for_the_windows_libmpv_source(self):
        del self.files["reflux-0.9.0-beta.1-libmpv-source.tar.xz"]
        (self.dir / "reflux-0.9.0-beta.1-libmpv-source.tar.xz").unlink()
        self.refused("libmpv's source bundle is not published beside it")

    def test_another_package_identity_is_refused(self):
        self.package_extra["flatpak"]["package"] = "reflux"
        self.refused("package 'dev.rsxdevelops.reflux'")


class PackageIdentity(unittest.TestCase):
    GOOD = {"package": "dev.rsxdevelops.reflux", "versionCode": 7, "versionName": "1.0.0", "debuggable": False, "signerSha256": "ab" * 32}
    WANT = {"versionCode": 7, "versionName": "1.0.0"}

    def test_the_permanent_package_passes(self):
        self.assertEqual([], release.check_apk_identity(self.GOOD, self.WANT))

    def test_a_debug_suffixed_package_is_refused(self):
        bad = release.check_apk_identity(dict(self.GOOD, package="dev.rsxdevelops.reflux.debug"), self.WANT)
        self.assertEqual(1, len(bad))
        self.assertIn("exactly 'dev.rsxdevelops.reflux'", bad[0])

    def test_a_debuggable_apk_a_wrong_version_and_a_wrong_signer_are_refused(self):
        self.assertIn("debuggable", release.check_apk_identity(dict(self.GOOD, debuggable=True), self.WANT))
        self.assertTrue(release.check_apk_identity(dict(self.GOOD, versionCode=8), self.WANT))
        self.assertEqual([], release.check_apk_identity(self.GOOD, self.WANT, "AB" * 32))
        self.assertTrue(release.check_apk_identity(self.GOOD, self.WANT, "cd" * 32))

    def test_a_signer_written_as_keytool_prints_it_is_the_same_certificate(self):
        colons = ":".join(["AB"] * 32)
        self.assertEqual([], release.check_apk_identity(self.GOOD, self.WANT, colons))
        self.assertTrue(release.check_apk_identity(self.GOOD, self.WANT, ":".join(["CD"] * 32)))


CHANGELOG = """# Changelog

## Unreleased

- Next thing, [linked](https://example.com) and `coded`.

## 0.9.0-beta.1 — 2026-12-01

- The player is **lighter**: [controls](docs/x.md) go away while you watch.
- Second change.

More text under the list.

## 0.9.0-alpha.2 — 2026-10-20

- Old.
"""


class MetadataProvider(unittest.TestCase):
    """A release carries Trakt's production Client ID; a rehearsal needs none; the ID itself is never recorded."""

    def test_a_release_without_the_client_id_fails_clearly(self):
        for environ in ({}, {"REFLUX_TRAKT_CLIENT_ID": "  "}):
            with self.assertRaises(SystemExit) as refused:
                release.metadata_provider("v0.9.0-beta.1", environ)
            self.assertIn("REFLUX_TRAKT_CLIENT_ID", str(refused.exception.code))

    def test_a_candidate_needs_it_as_a_release_does(self):
        with self.assertRaises(SystemExit):
            release.metadata_provider(True, {})
        self.assertEqual("client id supplied", release.metadata_provider(True, {"REFLUX_TRAKT_CLIENT_ID": "abc123-not-real"}))

    def test_a_rehearsal_builds_without_one(self):
        self.assertEqual("no client id", release.metadata_provider(None, {}))

    def test_the_manifest_says_whether_one_was_supplied_never_what_it_is(self):
        said = release.metadata_provider("v0.9.0-beta.1", {"REFLUX_TRAKT_CLIENT_ID": "abc123-not-real"})
        self.assertEqual("client id supplied", said)
        self.assertNotIn("abc123", said)


class Notes(unittest.TestCase):
    def test_the_versions_section_is_found_and_bounded(self):
        heading, body = release.changelog_section(CHANGELOG, "0.9.0-beta.1")
        self.assertEqual("0.9.0-beta.1 — 2026-12-01", heading)
        self.assertIn("Second change.", body)
        self.assertNotIn("Old.", body)
        self.assertNotIn("Next thing", body)

    def test_a_version_without_a_section_fails(self):
        with self.assertRaises(SystemExit) as raised:
            release.changelog_section(CHANGELOG, "0.9.0-beta.2")
        self.assertIn("no section for 0.9.0-beta.2", str(raised.exception))
        with self.assertRaises(SystemExit):  # a prefix of another version is not that version
            release.changelog_section(CHANGELOG, "0.9.0")

    def test_the_unreleased_section_stands_in_only_when_allowed(self):
        with self.assertRaises(SystemExit):
            release.changelog_section(CHANGELOG, "0.9.0-beta.2")
        heading, body = release.changelog_section(CHANGELOG, "0.9.0-beta.2", allow_unreleased=True)
        self.assertEqual("Unreleased", heading)
        self.assertIn("Next thing", body)

    def test_an_empty_section_fails(self):
        with self.assertRaises(SystemExit):
            release.changelog_section("## 1.0.0 — 2027-01-01\n\n## 0.9.0 — x\n- a\n", "1.0.0")

    def test_the_store_text_is_plain_whole_items_within_the_limit(self):
        _, body = release.changelog_section(CHANGELOG, "0.9.0-beta.1")
        text = release.store_text(body)
        self.assertEqual("• The player is lighter: controls go away while you watch.\n• Second change.\n• More text under the list.", text)
        short = release.store_text(body, 70)
        self.assertEqual("• The player is lighter: controls go away while you watch.", short)
        self.assertLessEqual(len(release.store_text("- " + "word " * 200)), 500)
        self.assertTrue(release.store_text("- " + "word " * 200).endswith("…"))

    def test_a_preface_before_the_list_is_not_a_store_item(self):
        body = "Not in a downloadable build yet.\n\n- Scene previews.\n  continued.\n"
        self.assertEqual(release.plain_text(body), ["Scene previews. continued."])

    def test_category_headings_are_not_store_items(self):
        body = "### Playback & Media\n\n- Scene previews on the timeline.\n\n### Navigation & Controllers\n\n- Y goes to the navigation.\n"
        self.assertEqual(release.plain_text(body), ["Scene previews on the timeline.", "Y goes to the navigation."])
        self.assertNotIn("#", release.store_text(body))

    def test_the_release_notes_carry_the_section_install_pointers_and_verification(self):
        _, body = release.changelog_section(CHANGELOG, "0.9.0-beta.1")
        notes = release.release_notes("0.9.0-beta.1", body)
        self.assertIn("## What's new in Reflux 0.9.0-beta.1\n", notes)
        self.assertIn("Second change.", notes)
        self.assertIn("https://reflux.rsxdevelops.dev/download", notes)
        self.assertIn("sha256sum -c SHA256SUMS", notes)
        self.assertIn("gh attestation verify <file> -R Rifaque/reflux --signer-workflow Rifaque/reflux/.github/workflows/release.yml", notes)

    def test_the_notes_verb_writes_both_files(self):
        folder = pathlib.Path(tempfile.mkdtemp())
        (folder / "CHANGELOG.md").write_text(CHANGELOG, encoding="utf-8")
        args = type("Args", (), {"version": "0.9.0-beta.1", "changelog": str(folder / "CHANGELOG.md"), "allow_unreleased": False,
                                 "out_notes": str(folder / "notes.md"), "out_store": str(folder / "store.txt"), "limit": 500})()
        with redirect_stdout(io.StringIO()):
            self.assertEqual(0, release.notes(args))
        self.assertIn("Install", (folder / "notes.md").read_text(encoding="utf-8"))
        self.assertTrue((folder / "store.txt").read_text(encoding="utf-8").startswith("• The player"))

    def test_a_versions_own_section_with_a_pending_marker_is_refused(self):
        folder = pathlib.Path(tempfile.mkdtemp())
        (folder / "CHANGELOG.md").write_text("## Unreleased\n\n- Draft. <!-- pending Phase 1 -->\n\n## 0.9.0-beta.1 — 2026-11-16\n\n- Done. <!-- pending Phase 1 -->\n", encoding="utf-8")
        args = type("Args", (), {"version": "0.9.0-beta.1", "changelog": str(folder / "CHANGELOG.md"), "allow_unreleased": False,
                                 "out_notes": None, "out_store": None, "limit": 500})()
        with self.assertRaises(SystemExit) as refused:
            release.notes(args)
        self.assertIn("pending", str(refused.exception))
        args.version, args.allow_unreleased = "0.9.0-beta.2", True  # the Unreleased draft may carry markers
        with redirect_stdout(io.StringIO()):
            self.assertEqual(0, release.notes(args))


class PublishRecord(Verify):
    """release/published/<version>.json: the verified manifest verbatim, never edited."""

    def record(self, folder=None, out=None, **extra):
        self.out = out or pathlib.Path(tempfile.mkdtemp()) / "published"
        args = {"dir": str(folder or self.dir), "out": str(self.out), "expect_commit": None, "github_release": None}
        args.update(extra)
        buffer = io.StringIO()
        with redirect_stdout(buffer):
            try:
                code = release.publish_record(type("Args", (), args)())
            except SystemExit as exit_:
                code = str(exit_)
        return code, buffer.getvalue()

    def test_the_record_is_the_manifest_byte_for_byte_from_a_build_or_a_public_release(self):
        for folder in (self.dir, self.public_dir()):
            code, out = self.record(folder)
            self.assertEqual(0, code, out)
            self.assertEqual((self.dir / "manifest.json").read_bytes(), (self.out / "0.9.0-beta.1.json").read_bytes())

    def test_a_tampered_manifest_is_refused_and_nothing_is_written(self):
        manifest = json.loads((self.dir / "manifest.json").read_text())
        manifest["artifacts"][0]["sha256"] = "0" * 64
        (self.dir / "manifest.json").write_text(json.dumps(manifest))
        code, out = self.record()
        self.assertEqual(1, code)
        self.assertIn("does not match", out)
        self.assertFalse(self.out.exists())

    def test_a_manifest_for_another_version_or_commit_is_refused(self):
        manifest = json.loads((self.dir / "manifest.json").read_text())
        manifest["version"] = "0.9.0-beta.2"
        (self.dir / "manifest.json").write_text(json.dumps(manifest))
        code, out = self.record()
        self.assertEqual(1, code)
        self.assertIn("not an artifact of version 0.9.0-beta.2", out)
        self.write()
        code, out = self.record(expect_commit="f" * 40)
        self.assertEqual(1, code)
        self.assertIn("is not the expected", out)

    def test_an_existing_record_with_other_content_is_never_overwritten_but_the_same_is_a_no_op(self):
        code, _ = self.record()
        self.assertEqual(0, code)
        target = self.out / "0.9.0-beta.1.json"
        before = target.read_bytes()
        code, out = self.record(out=self.out)
        self.assertEqual(0, code)
        self.assertIn("nothing to do", out)
        target.write_bytes(before + b" ")
        code, _ = self.record(out=self.out)
        self.assertIn("never edited", code)
        self.assertEqual(before + b" ", target.read_bytes())

    def test_a_second_build_has_a_tag_and_a_record_of_its_own(self):
        path = self.dir / "manifest.json"
        manifest = json.loads(path.read_text())
        self.record()
        first = (self.out / "0.9.0-beta.1.json").read_bytes()
        path.write_text(json.dumps(dict(manifest, revision=2, tag="v0.9.0-beta.1-r2")))
        code, out = self.record(out=self.out)
        self.assertEqual(0, code, out)
        self.assertEqual(first, (self.out / "0.9.0-beta.1.json").read_bytes(), "the first build's record is not touched")
        self.assertEqual(path.read_bytes(), (self.out / "0.9.0-beta.1-r2.json").read_bytes())
        for wrong in ({"revision": 2, "tag": "v0.9.0-beta.1"}, {"tag": "v0.9.0-beta.1-r2"}, {"revision": 2, "tag": None}, {"revision": "2"}, {"revision": 0}):
            path.write_text(json.dumps(dict(manifest, **wrong)))
            code, out = self.record()
            self.assertEqual(1, code, wrong)

    def test_the_build_is_what_gradle_properties_says(self):
        self.assertEqual(1, release.declared_revision("reflux.version=1.0.0\n"))
        self.assertEqual(2, release.declared_revision("reflux.version=1.0.0\nreflux.release.revision=2\r\n"))
        for bad in ("0", "10", "x", ""):
            with self.assertRaises(SystemExit):
                release.declared_revision("reflux.release.revision=%s\n" % bad)
        self.assertEqual(["tag v1.0.0 is not v1.0.0-r2"], release.check_tag("v1.0.0", "1.0.0", "x", 2))

    def test_github_asset_digests_are_compared_with_the_manifest(self):
        manifest = json.loads((self.dir / "manifest.json").read_text())
        public = self.public_dir()
        good = [{"name": a["name"], "digest": "sha256:" + a["sha256"]} for a in manifest["artifacts"] if a["distribution"] == "github-release"]
        good += [{"name": n, "digest": "sha256:" + sha((public / n).read_bytes())} for n in release.RECORDS]
        self.assertEqual([], release.compare_release_assets(public, manifest, good))
        bad = [dict(good[0], digest="sha256:" + "0" * 64)] + good[1:-1] + [{"name": "reflux-0.9.0-beta.1-android.aab", "digest": "sha256:1"}]
        problems = "\n".join(release.compare_release_assets(public, manifest, bad))
        self.assertIn("has digest", problems)
        self.assertIn("android.aab is not part of the public release", problems)
        self.assertIn("has no asset provenance.intoto.json", problems)
        self.assertTrue(release.compare_release_assets(public, manifest, [dict(good[0], digest=None)] + good[1:]))


class SoftwareDecodersTest(unittest.TestCase):
    """No Android package that is given to anyone holds FFmpeg (DECISIONS.md, 2026-12-20)."""

    def held(self, files):
        with tempfile.TemporaryDirectory() as folder:
            package = pathlib.Path(folder) / "app.aab"
            with zipfile.ZipFile(package, "w") as z:
                for name, data in files.items():
                    z.writestr(name, data)
            return release.software_decoders(package)

    def test_a_package_without_it_passes(self):
        # Media3's factory looks for the renderer by name: the text alone is not the renderer.
        self.assertEqual([], self.held({"base/dex/classes.dex": b"androidx.media3.decoder.ffmpeg.FfmpegAudioRenderer", "base/lib/arm64-v8a/libandroidx.graphics.path.so": b"\x7fELF"}))

    def test_its_library_its_code_and_a_renamed_library_are_found(self):
        self.assertEqual(1, len(self.held({"lib/arm64-v8a/libffmpegJNI.so": b"\x7fELF"})))
        self.assertEqual(1, len(self.held({"classes2.dex": b"..Landroidx/media3/decoder/ffmpeg/FfmpegLibrary;.."})))
        self.assertEqual(1, len(self.held({"lib/x86/libsound.so": b"\x7fELF..Lavc60.3.100"})))


if __name__ == "__main__":
    unittest.main()

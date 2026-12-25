#!/usr/bin/env python3
"""Reflux's release tool (docs/release/RELEASE.md, "Release system"): one clean commit in, named and checksummed artifacts out.

    python -I tools/release/release.py build  [--signing-env FILE] [--out DIR] [--add FILE ...] [--android-only] [--allow-modified]
    python -I tools/release/release.py verify DIR [--public | --android-only] [--expect-signer-sha256 HEX]
    python -I tools/release/release.py stage-public DIR --out PUBLIC_DIR
    python -I tools/release/release.py notes --version V [--allow-unreleased] [--out-notes FILE] [--out-store FILE]
    python -I tools/release/release.py publish-record DIR [--out release/published] [--expect-commit SHA] [--github-release TAG]

build
    Requires a clean tree (a release is never built from uncommitted changes). Reads the release identity from the
    Gradle `releaseInfo` task (the only place a version is derived), builds the Android release APK and app bundle
    (R8, resource shrinking, signed with the key named in --signing-env, a file of REFLUX_SIGNING_* lines that is
    passed to Gradle through its environment and never printed) and this machine's desktop archive, checks each
    artifact's identity, and writes into DIR (default build/release-out/<version>):

      reflux-<version>-android.apk         sideloadable APK (internal testing, Fire TV uploads)
      reflux-<version>-android.aab         Google Play bundle
      reflux-<version>-windows-x64.zip     or reflux-<version>-linux-x64.tar.gz, as this machine builds
      reflux-<version>-windows-x64-setup.exe  on Windows, the installer with that zip's contents (kind "setup")
      reflux-<version>-linux-amd64.deb     with --add, the Ubuntu package with the Linux archive's contents (kind "deb")
      reflux-<version>-linux-x86_64.rpm    with --add, the RPM made from the Linux archive (kind "rpm")
      reflux-<version>-linux-x86_64.pkg.tar.zst  with --add, the Arch package made from it (kind "pacman")
      reflux-<version>-linux-x64-setup.AppImage  with --add, Reflux Setup for Linux, made from it (kind "setup")
      reflux-<version>-linux-x86_64.AppImage     with --add, the AppImage made from it (kind "appimage")
      reflux-<version>-linux-x86_64.flatpak      with --add, the Flatpak bundle made from it (kind "flatpak"), and
      reflux-<version>-flatpak-libmpv-source.tar.xz  beside it, the source of the libraries the Flatpak compiles
      SHA256SUMS                           sha256sum format; lists only the files of the public GitHub release
      manifest.json                        release identity and every artifact (platform, arch, size, SHA-256,
                                           and "distribution": "github-release" or "store")
      provenance.intoto.json               in-toto statement, SLSA v1 provenance predicate (unsigned locally)

    On Windows it needs the pinned Inno Setup compiler for the installer: REFLUX_ISCC (tools/release/inno_setup.py).

    --add includes an artifact built elsewhere (the Linux archive, the Ubuntu package, the RPM, the Arch package, the
    AppImage, the Flatpak and its source from the release workflow's Linux jobs), checked against the same commit.
    --android-only builds and signs the APK and the bundle alone, for the stores: the same checks, nothing for a desktop,
    and a manifest that says so ("scope": "android-only"). It takes no tag and no --add, and what it makes is refused by
    verify without --android-only, by stage-public and by publish-record, so it cannot become a GitHub release. The desktop's
    update keys are not in an Android package; every desktop build goes on refusing placeholders (core:verifyReleaseKeys).
    --tag v<version> (the release workflow passes it) refuses a tag that is not v<version> or is not an annotated tag
    on this commit; --candidate (the workflow's, instead) is a release build before its tag exists. The APK must be exactly the permanent package (never a debug-suffixed one) and not debuggable;
    --expect-signer-sha256 (or REFLUX_EXPECTED_SIGNER_SHA256) also refuses an APK signed by any other certificate.

Distribution (store-only Android): the public GitHub release carries only the artifacts whose distribution is
"github-release" (desktop archives, the Windows installer, libmpv source) and the three records. The APK and AAB are distribution "store":
built, verified, attested, and listed in the manifest and provenance, but they reach the stores as workflow
artifacts and are never attached to the public release.

verify
    Re-hashes every artifact against SHA256SUMS and the manifest, checks the manifest's commit, version, and Android
    package identity, and exits non-zero on any difference: what a downloader or the release workflow runs. On a full
    build folder every artifact must be present. With --public (a downloaded GitHub release) every github-release
    artifact must be present and hashed, and a store artifact (APK, AAB) must NOT be there.

stage-public
    Copies the public release's files (github-release artifacts and the three records) into PUBLIC_DIR, with a
    SHA256SUMS of exactly those files, and verifies the result with --public. The draft job attaches that folder.

notes
    Writes the version's GitHub release notes (its CHANGELOG.md section, install pointers, verification commands) and
    the plain store "What's new" text (same section, plain, at most --limit characters, default 500, Google Play's).

publish-record
    Re-verifies DIR (a downloaded public release or a full build folder) and writes release/published/<version>.json
    as a byte-identical copy of its manifest.json. Refuses a tampered or inconsistent manifest, and a record that
    already exists with different content; identical content is a no-op. --github-release TAG also compares the
    GitHub release's asset digests (gh release view TAG --json assets) with the manifest.
"""
import argparse
import datetime
import hashlib
import json
import os
import pathlib
import platform
import re
import shutil
import subprocess
import sys
import zipfile

ROOT = pathlib.Path(__file__).resolve().parents[2]
WINDOWS = platform.system() == "Windows"
PERMANENT_PACKAGE = "dev.rsxdevelops.reflux"  # the Android application ID; debug builds use a suffix and are never a release
STORE_KINDS = {"apk", "aab"}
RECORDS = ("SHA256SUMS", "manifest.json", "provenance.intoto.json")
VERSION_RE = re.compile(r"\d+\.\d+\.\d+(?:-[0-9A-Za-z.]+)?")
REPO = "Rifaque/reflux"
SITE = "https://reflux.rsxdevelops.dev"


def run(cmd, env=None, capture=True) -> str:
    done = subprocess.run(cmd, cwd=ROOT, env=env, capture_output=capture, text=True, encoding="utf-8", errors="replace")
    if done.returncode != 0:
        tail = (done.stdout or "")[-3000:] + (done.stderr or "")[-3000:]
        sys.exit("failed: " + " ".join(map(str, cmd[:3])) + "\n" + tail)
    return done.stdout or ""


def sha256(path: pathlib.Path) -> str:
    digest = hashlib.sha256()
    with open(path, "rb") as f:
        for block in iter(lambda: f.read(1 << 20), b""):
            digest.update(block)
    return digest.hexdigest()


def signing_env(path: str) -> dict:
    env = dict(os.environ)
    for line in pathlib.Path(path).expanduser().read_text(encoding="utf-8").splitlines():
        if "=" in line and not line.lstrip().startswith("#"):
            key, value = line.split("=", 1)
            if key.strip().startswith("REFLUX_SIGNING_"):
                env[key.strip()] = value.strip()
    missing = [k for k in ("STORE_FILE", "STORE_PASSWORD", "KEY_ALIAS", "KEY_PASSWORD") if not env.get("REFLUX_SIGNING_" + k)]
    if missing:
        sys.exit("signing env lacks REFLUX_SIGNING_" + ", REFLUX_SIGNING_".join(missing))
    return env


def sdk_tool(name: str) -> pathlib.Path:
    sdk = os.environ.get("ANDROID_HOME") or os.environ.get("ANDROID_SDK_ROOT")
    if not sdk:
        props = ROOT / "local.properties"
        if props.exists():
            m = re.search(r"^sdk\.dir=(.*)$", props.read_text(encoding="utf-8"), re.M)
            sdk = m.group(1).replace("\\:", ":").replace("\\\\", "\\") if m else None
    if not sdk:
        sys.exit("no Android SDK (ANDROID_HOME or local.properties)")
    tools = sorted((pathlib.Path(sdk) / "build-tools").iterdir(), key=lambda p: [int(x) if x.isdigit() else x for x in re.split(r"[.-]", p.name)])
    for suffix in (".bat", ".exe", ""):
        candidate = tools[-1] / (name + suffix)
        if candidate.exists():
            return candidate
    sys.exit("build-tools lacks " + name)


def apk_identity(apk: pathlib.Path) -> dict:
    badging = run([str(sdk_tool("aapt2")), "dump", "badging", str(apk)])
    m = re.search(r"package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'", badging)
    sdk = re.search(r"targetSdkVersion:'(\d+)'", badging)
    debuggable = "application-debuggable" in badging
    certs = run([str(sdk_tool("apksigner")), "verify", "--print-certs", str(apk)])
    digest = re.search(r"certificate SHA-256 digest: ([0-9a-f]+)", certs)
    return {
        "package": m.group(1), "versionCode": int(m.group(2)), "versionName": m.group(3),
        "targetSdk": int(sdk.group(1)) if sdk else None, "debuggable": debuggable,
        "signerSha256": digest.group(1) if digest else None,
    }


def distribution_of(artifact: dict) -> str:
    """Where an artifact is given to people: "github-release" (the public release) or "store" (APK and AAB, via the stores)."""
    return artifact.get("distribution") or ("store" if artifact.get("kind") in STORE_KINDS else "github-release")


def check_apk_identity(identity: dict, expected: dict, signer: str = None) -> list:
    """Problems with an APK's identity: exactly the permanent package (so never a `.debug` build), the release's version, not debuggable."""
    problems = []
    if identity.get("package") != PERMANENT_PACKAGE:
        problems.append("package is %r, a release is exactly %r" % (identity.get("package"), PERMANENT_PACKAGE))
    for key, value in expected.items():
        if identity.get(key) != value:
            problems.append("%s is %r, expected %r" % (key, identity.get(key), value))
    if identity.get("debuggable"):
        problems.append("debuggable")
    # Either form of a fingerprint: keytool's colon-separated upper case, or plain hex (0.9.0-beta.1's first release
    # run failed on that difference alone, with the right certificate).
    def plain(fingerprint): return "".join(fingerprint.split()).replace(":", "").lower()
    if signer and plain(identity.get("signerSha256") or "") != plain(signer):
        problems.append("signed by certificate %s, expected %s" % (identity.get("signerSha256"), signer))
    return problems


def check_tag(tag: str, version: str, commit: str) -> list:
    """The release tag must be v<version>, an annotated tag, pointing at the built commit."""
    if tag != "v" + version:
        return ["tag %s is not v%s" % (tag, version)]
    problems = []
    kind = subprocess.run(["git", "cat-file", "-t", "refs/tags/" + tag], cwd=ROOT, capture_output=True, text=True).stdout.strip()
    if kind != "tag":
        problems.append("tag %s is not an annotated tag (VERSIONING.md)" % tag)
    target = subprocess.run(["git", "rev-parse", "--verify", tag + "^{commit}"], cwd=ROOT, capture_output=True, text=True).stdout.strip()
    if target != commit:
        problems.append("tag %s points at %s, the build is of %s" % (tag, target or "nothing", commit))
    return problems


def metadata_provider(tag, environ) -> str:
    """What the build says about its metadata provider: Trakt's Client ID supplied or not, never the ID itself.

    A real release (a tag, or a candidate for one) must carry the production Client ID (REFLUX_TRAKT_CLIENT_ID, a GitHub Actions variable);
    a rehearsal builds without one, and the app then makes no lookups."""
    supplied = bool((environ.get("REFLUX_TRAKT_CLIENT_ID") or "").strip())
    if tag and not supplied:
        sys.exit("a release needs Trakt's production Client ID in REFLUX_TRAKT_CLIENT_ID (docs/release/RELEASE.md, \"Metadata provider\")")
    return "client id supplied" if supplied else "no client id"


def software_decoders(package: pathlib.Path) -> list:
    """What an APK or a bundle holds of FFmpeg, read from its bytes: no package that is given to anyone may hold any of it until the
    reviews in DECISIONS.md (2026-12-20) are done. The classes are looked for by descriptor, which is how code names a class it
    has or calls; Media3's own factory only holds the dotted name, as text, to look for the renderer with."""
    marks = {"Landroidx/media3/decoder/ffmpeg/": ".dex", "Lavc": ".so", "Lavf": ".so", "FFmpeg version": ".so", "libavcodec": ".so"}
    found = []
    with zipfile.ZipFile(package) as z:
        for name in z.namelist():
            base = name.rsplit("/", 1)[-1].lower()
            if base.endswith(".so") and re.search(r"ffmpeg|^libav|^libsw(resample|scale)", base):
                found.append(name)
                continue
            kinds = [mark for mark, suffix in marks.items() if base.endswith(suffix)]
            data = z.read(name) if kinds else b""
            found += ["%s (%s)" % (name, mark) for mark in kinds if mark.encode() in data]
    return found


def gradle_tasks(windows: bool, android_only: bool = False, allow_placeholder: bool = False) -> list:
    """What a build asks Gradle for. Android only: the two packages and no desktop task."""
    tasks = ["releaseInfo", ":android:app:assembleRelease", ":android:app:bundleRelease"]
    if not android_only:
        tasks += [":desktop:app:packageDesktopArchive"] + ([":desktop:app:packageWindowsInstaller"] if windows else [])
    # A rehearsal that goes to no one may carry the placeholder update keys; a release may not (core:verifyReleaseKeys).
    return tasks + (["-Preflux.allowPlaceholderUpdateKey=true"] if allow_placeholder else [])


def build(args) -> int:
    android_only = getattr(args, "android_only", False)
    if android_only and (args.tag or args.add or args.allow_placeholder_update_key):
        sys.exit("--android-only is for the stores: it takes no --tag, no --add and no --allow-placeholder-update-key")
    provider = metadata_provider(args.tag or args.candidate, os.environ)
    status = run(["git", "status", "--porcelain"])
    if status.strip() and not args.allow_modified:
        sys.exit("the tree has changes: a release is built from a clean commit (commit or use a clean worktree)")
    commit = run(["git", "rev-parse", "HEAD"]).strip()
    env = signing_env(args.signing_env)
    gradle = str(ROOT / ("gradlew.bat" if WINDOWS else "gradlew"))
    started = datetime.datetime.now(datetime.timezone.utc)
    print("building " + commit[:7] + " ...")
    run([gradle, "--no-configuration-cache"] + gradle_tasks(WINDOWS, android_only, getattr(args, "allow_placeholder_update_key", False)), env=env)
    info = json.loads((ROOT / "build/release/release-info.json").read_text(encoding="utf-8"))
    if info["commit"] != commit[:7]:
        sys.exit("release-info names commit %s, HEAD is %s" % (info["commit"], commit[:7]))
    if info["modified"] and not args.allow_modified:
        sys.exit("the build saw a modified tree")
    version = info["version"]
    if not VERSION_RE.fullmatch(version):
        sys.exit("version %r is not a version" % version)
    if info["androidPackage"] != PERMANENT_PACKAGE:
        sys.exit("release-info names package %r, a release is exactly %r" % (info["androidPackage"], PERMANENT_PACKAGE))
    if args.tag:
        bad = check_tag(args.tag, version, commit)
        if bad:
            sys.exit("; ".join(bad))
    out = pathlib.Path(args.out or ROOT / "build/release-out" / version).resolve()
    if out.exists():
        shutil.rmtree(out)
    out.mkdir(parents=True)

    artifacts = []

    def add(source: pathlib.Path, name: str, platform_: str, arch: str, kind: str, extra=None):
        target = out / name
        shutil.copyfile(source, target)
        entry = {"name": name, "platform": platform_, "arch": arch, "kind": kind, "size": target.stat().st_size, "sha256": sha256(target)}
        entry.update(extra or {})
        entry["distribution"] = distribution_of(entry)
        artifacts.append(entry)

    apk = ROOT / "android/app/build/outputs/apk/release/app-release.apk"
    if not apk.exists():
        sys.exit("no signed APK: the signing env did not reach the build")
    identity = apk_identity(apk)
    expected = {"versionCode": info["versionCode"], "versionName": version}
    bad = check_apk_identity(identity, expected, args.expect_signer_sha256 or os.environ.get("REFLUX_EXPECTED_SIGNER_SHA256"))
    if bad:
        sys.exit("the APK is not a release: " + "; ".join(bad))
    bundle_path = ROOT / "android/app/build/outputs/bundle/release/app-release.aab"
    for package in (apk, bundle_path):
        held = software_decoders(package)
        if held:
            sys.exit("%s holds FFmpeg, which no distributed Android build may yet (DECISIONS.md, 2026-12-20): %s" % (package.name, "; ".join(held)))
    add(apk, "reflux-%s-android.apk" % version, "android", "universal", "apk", {"android": identity})
    add(bundle_path, "reflux-%s-android.aab" % version, "android", "universal", "aab",
        {"android": {"package": info["androidPackage"], "versionCode": info["versionCode"], "versionName": version}})
    if not android_only:
        desktop = "windows" if WINDOWS else "linux"
        archive = ROOT / "desktop/app/build/release" / ("reflux-%s-%s-x64.%s" % (version, desktop, "zip" if WINDOWS else "tar.gz"))
        add(archive, archive.name, desktop, "x64", archive.suffix.lstrip("."), {"signed": False} if WINDOWS else {})
    pin = dict(line.split("=", 1) for line in (ROOT / "desktop/app/packaging/libmpv-windows.properties").read_text().splitlines() if "=" in line and not line.startswith("#"))
    pin = {k.strip(): v.strip() for k, v in pin.items()}
    if WINDOWS and not android_only:
        # The installer of the same application, from that archive (packageWindowsInstaller), unsigned as it is.
        installer = archive.with_name("reflux-%s-windows-x64-setup.exe" % version)
        add(installer, installer.name, "windows", "x64", "setup", {"signed": False})
        # The complete source of the libmpv inside the Windows archive (THIRD-PARTY.md), published beside it.
        bundle = ROOT / "build/libmpv/libmpv-source.tar.xz"
        if not bundle.exists() or sha256(bundle) != pin["sourceSha256"]:
            sys.exit("build/libmpv/libmpv-source.tar.xz is missing or not the pinned source (tools/libmpv/README.md)")
        add(bundle, "reflux-%s-libmpv-source.tar.xz" % version, "source", "any", "source", {"of": "libmpv-2.dll in the Windows archive"})
    for extra in args.add or []:
        path = pathlib.Path(extra)
        if path.name == flatpak_source_name(version):
            require_same_commit(path, commit)
            add(path, path.name, "source", "any", "source", {"of": "the libraries compiled into the Flatpak"})
            continue
        if path.name == linux_setup_name(version):
            require_same_commit(path, commit)
            add(path, path.name, "linux", "x64", "setup", {"signed": False, "depends": "libmpv.so.2"})
            continue
        m = (re.match(r"reflux-(.+)-(linux|windows)-x64\.(tar\.gz|zip)$", path.name) or re.match(r"reflux-(.+)-(linux)-amd64\.(deb)$", path.name)
             or re.match(r"reflux-(.+)-(linux)-x86_64\.(rpm|pkg\.tar\.zst|AppImage|flatpak)$", path.name))
        if not m or m.group(1) != version:
            sys.exit("--add %s is not a desktop archive or package of %s" % (path.name, version))
        require_same_commit(path, commit)
        extra_fields = {"signed": False} if m.group(2) == "windows" else {}
        kind = m.group(3)
        if kind == "deb":
            extra_fields = {"package": DEB_PACKAGE, "packageVersion": info["linuxVersion"], "depends": "libmpv2"}
        if kind in LINUX_PACKAGES:
            kind = LINUX_PACKAGES[kind]["kind"]
            extra_fields = {"package": LINUX_PACKAGES[m.group(3)]["package"], "packageVersion": LINUX_PACKAGES[m.group(3)]["version"](version),
                            "depends": LINUX_PACKAGES[m.group(3)]["depends"]}
        add(path, path.name, m.group(2), "x64", kind, extra_fields)

    finished = datetime.datetime.now(datetime.timezone.utc)
    manifest = {
        "schema": 2, "product": "Reflux", "publisher": "RSX Develops", "version": version, "versionCode": info["versionCode"],
        "windowsVersion": info["windowsVersion"], "linuxVersion": info["linuxVersion"], "channel": info["channel"],
        "androidPackage": info["androidPackage"], "commit": commit, "repository": "https://github.com/Rifaque/reflux", "tag": "v" + version,
        "builtAt": finished.strftime("%Y-%m-%dT%H:%M:%SZ"), "builder": "local" if not os.environ.get("GITHUB_ACTIONS") else "github-actions",
        "metadataProvider": {"name": "trakt", "clientId": provider}, "artifacts": artifacts,
    }
    if android_only:
        manifest["scope"] = ANDROID_ONLY
    # LF everywhere: `sha256sum -c` on Linux and macOS reads a CRLF SHA256SUMS as names ending in \r.
    (out / "manifest.json").write_text(json.dumps(manifest, indent=2) + "\n", encoding="utf-8", newline="\n")
    # SHA256SUMS lists exactly the public release's files, so `sha256sum -c SHA256SUMS` passes on the downloaded release.
    (out / "SHA256SUMS").write_text("".join("%s  %s\n" % (a["sha256"], a["name"]) for a in artifacts if distribution_of(a) == "github-release"), encoding="utf-8", newline="\n")
    provenance = {
        "_type": "https://in-toto.io/Statement/v1",
        "subject": [{"name": a["name"], "digest": {"sha256": a["sha256"]}} for a in artifacts],
        "predicateType": "https://slsa.dev/provenance/v1",
        "predicate": {
            "buildDefinition": {
                "buildType": "https://github.com/Rifaque/reflux/blob/%s/tools/release/release.py" % commit,
                "externalParameters": {"version": version, "channel": info["channel"]},
                "resolvedDependencies": [
                    {"uri": "git+https://github.com/Rifaque/reflux@" + commit, "digest": {"gitCommit": commit}},
                ] + ([] if android_only else [
                    {"uri": "git+https://github.com/Rifaque/reflux@%s#tools/libmpv" % commit, "digest": {"sha256": pin["dllSha256"]},
                     "annotations": {"use": "windows libmpv-2.dll, built by tools/libmpv", "mpv": pin["mpv"], "ffmpeg": pin["ffmpeg"], "sourceSha256": pin["sourceSha256"]}},
                ]),
            },
            "runDetails": {
                "builder": {"id": manifest["builder"]},
                "metadata": {"startedOn": started.strftime("%Y-%m-%dT%H:%M:%SZ"), "finishedOn": manifest["builtAt"]},
            },
        },
    }
    (out / "provenance.intoto.json").write_text(json.dumps(provenance, indent=2) + "\n", encoding="utf-8", newline="\n")
    print("wrote " + str(out))
    for a in artifacts:
        print("  %s  %s  %d bytes" % (a["sha256"], a["name"], a["size"]))
    return 0


DEB_PACKAGE = "reflux"


def require_same_commit(path: pathlib.Path, commit: str) -> None:
    """An artifact built elsewhere (the workflow's Linux jobs) says which commit it is from; it must be this one."""
    built = path.with_name(path.name + ".release-info.json")
    if not built.exists():
        sys.exit("--add %s has no %s beside it: its commit is unknown" % (path.name, built.name))
    other = json.loads(built.read_text(encoding="utf-8"))
    if other.get("commit") != commit[:7] or other.get("modified") is not False:
        sys.exit("--add %s was built from %s%s, not %s" % (path.name, other.get("commit"), " (modified)" if other.get("modified") else "", commit[:7]))


def flatpak_source_name(version: str) -> str:
    return "reflux-%s-flatpak-libmpv-source.tar.xz" % version


def deb_problems(artifact: dict, path: pathlib.Path, manifest: dict) -> list:
    """Problems with the Ubuntu package: its name, a Debian package (an ar archive whose first member says 2.0), the package and
    version the manifest names, and the Linux archive beside it (the package holds that archive's contents)."""
    name, problems = artifact["name"], []
    if name != "reflux-%s-linux-amd64.deb" % manifest.get("version"):
        problems.append(name + ": not the Ubuntu package's name")
    if artifact.get("platform") != "linux" or artifact.get("package") != DEB_PACKAGE:
        problems.append(name + ": the Ubuntu package is for Linux, package %r" % DEB_PACKAGE)
    if manifest.get("linuxVersion") and artifact.get("packageVersion") != manifest.get("linuxVersion"):
        problems.append("%s: package version %r, the release's is %r" % (name, artifact.get("packageVersion"), manifest.get("linuxVersion")))
    with open(path, "rb") as f:
        head = f.read(8 + 60 + 4)
    if head[:8] != b"!<arch>\n" or head[8:24].rstrip() != b"debian-binary" or head[68:72] != b"2.0\n":
        problems.append(name + ": not a Debian package")
    if not any(a["kind"] == "tar.gz" and a["platform"] == "linux" for a in manifest["artifacts"]):
        problems.append(name + ": an Ubuntu package without the Linux archive")
    return problems


# The packages made from the Linux archive by tools/packaging/linux (docs/release/LINUX-PACKAGES.md), each versioned by its
# format's own rule from the release's version and known by the bytes at "offset".
LINUX_PACKAGES = {
    "rpm": {"kind": "rpm", "extension": "rpm", "offset": 0, "magic": b"\xed\xab\xee\xdb", "what": "an RPM package", "package": DEB_PACKAGE,
            "version": lambda v: v.replace("-", "~", 1) + "-1", "depends": "libmpv.so.2()(64bit)"},
    "pkg.tar.zst": {"kind": "pacman", "extension": "pkg.tar.zst", "offset": 0, "magic": b"\x28\xb5\x2f\xfd",
                    "what": "a Zstandard-compressed Arch package", "package": DEB_PACKAGE,
                    "version": lambda v: v.replace("-", "", 1) + "-1", "depends": "libmpv.so=2-64"},
    "AppImage": {"kind": "appimage", "extension": "AppImage", "offset": 8, "magic": b"AI\x02", "what": "a type 2 AppImage",
                 "package": DEB_PACKAGE, "version": lambda v: v, "depends": "libmpv.so.2"},
    "flatpak": {"kind": "flatpak", "extension": "flatpak", "offset": 0, "magic": b"flatpak\x00", "what": "a Flatpak bundle",
                "package": PERMANENT_PACKAGE, "version": lambda v: v, "depends": "org.freedesktop.Platform//26.08"},
}
LINUX_PACKAGE_KINDS = {spec["kind"]: spec for spec in LINUX_PACKAGES.values()}


def linux_package_problems(artifact: dict, path: pathlib.Path, manifest: dict) -> list:
    """Problems with the RPM, the Arch package, the AppImage or the Flatpak: its name, its format, the package and version the manifest names (derived
    from the release's version by that format's rule), and the Linux archive it was made from beside it."""
    spec = LINUX_PACKAGE_KINDS[artifact["kind"]]
    name, version, problems = artifact["name"], manifest.get("version", ""), []
    if name != "reflux-%s-linux-x86_64.%s" % (version, spec["extension"]):
        problems.append(name + ": not the name of the release's " + artifact["kind"] + " package")
    if artifact.get("platform") != "linux" or artifact.get("arch") != "x64" or artifact.get("package") != spec["package"]:
        problems.append(name + ": a Linux package is for Linux x64, package %r" % spec["package"])
    if artifact.get("packageVersion") != spec["version"](version):
        problems.append("%s: package version %r, the release's is %r" % (name, artifact.get("packageVersion"), spec["version"](version)))
    with open(path, "rb") as f:
        head = f.read(spec["offset"] + len(spec["magic"]))
    if head[spec["offset"]:] != spec["magic"] or (artifact["kind"] == "appimage" and head[:4] != b"\x7fELF"):
        problems.append("%s: not %s" % (name, spec["what"]))
    if artifact["kind"] == "flatpak" and not any(a["name"] == flatpak_source_name(version) for a in manifest["artifacts"]):
        problems.append(name + ": the source of its libraries is not published beside it")
    if not any(a["kind"] == "tar.gz" and a["platform"] == "linux" for a in manifest["artifacts"]):
        problems.append(name + ": a Linux package without the Linux archive")
    return problems


def linux_setup_name(version: str) -> str:
    return "reflux-%s-linux-x64-setup.AppImage" % version


def linux_setup_problems(artifact: dict, path: pathlib.Path, manifest: dict) -> list:
    """Problems with Reflux Setup for Linux: one of its name, an AppImage, beside the archive it was made from."""
    name, problems = artifact["name"], []
    if artifact["kind"] != "setup" or name != linux_setup_name(manifest.get("version", "")):
        problems.append(name + ": not the name and kind of Reflux Setup for Linux")
    if artifact.get("platform") != "linux" or artifact.get("arch") != "x64" or artifact.get("signed") is not False:
        problems.append(name + ": Reflux Setup is for Linux x64, and says it is not signed")
    if sum(1 for a in manifest["artifacts"] if a["kind"] == "setup" and a.get("platform") == "linux") != 1:
        problems.append(name + ": more than one Reflux Setup for Linux")
    if not any(a["kind"] == "tar.gz" and a["platform"] == "linux" for a in manifest["artifacts"]):
        problems.append(name + ": Reflux Setup without the Linux archive")
    with open(path, "rb") as f:
        head = f.read(11)
    if head[:4] != b"\x7fELF" or head[8:] != b"AI\x02":
        problems.append(name + ": not a type 2 AppImage")
    return problems


def installer_problems(artifact: dict, path: pathlib.Path, manifest: dict) -> list:
    """Problems with the Windows installer: as the website reads it too (release-lib.mjs): one name, one kind, beside its zip, unsigned by decision."""
    name, problems = artifact["name"], []
    if artifact["kind"] != "setup":
        return ["%s: a program of kind %r; an installer is of kind 'setup'" % (name, artifact["kind"])]
    if name != "reflux-%s-windows-x64-setup.exe" % manifest.get("version"):
        problems.append(name + ": not the Windows installer's name")
    if artifact.get("platform") != "windows" or artifact.get("arch") != "x64" or artifact.get("signed") is not False:
        problems.append(name + ": an installer is for Windows x64, and says it is not signed")
    if sum(1 for a in manifest["artifacts"] if a["kind"] == "setup" and a.get("platform") == "windows") != 1:
        problems.append(name + ": more than one Windows installer")
    if not any(a["kind"] == "zip" and a["platform"] == "windows" for a in manifest["artifacts"]):
        problems.append(name + ": a Windows installer without the Windows zip")
    with open(path, "rb") as f:
        if f.read(2) != b"MZ":
            problems.append(name + ": not a Windows program")
    return problems


# The manifest's "scope" of a build that holds the two Android packages and nothing for a desktop.
ANDROID_ONLY = "android-only"


def scope_problems(folder: pathlib.Path, manifest: dict, public: bool, android_only: bool) -> list:
    """An Android-only build is accepted only where one is asked for, never as a public release, and holds exactly the APK, the bundle and the records."""
    scope = manifest.get("scope")
    if not android_only:
        return [] if scope is None else ["the manifest's scope is %r: not a release of every platform, and never a GitHub release" % scope]
    problems = [] if scope == ANDROID_ONLY else ["the manifest does not say it is Android only"]
    if public:
        problems.append("an Android-only build has no public release")
    kinds = sorted(a["kind"] for a in manifest["artifacts"])
    if kinds != ["aab", "apk"]:
        problems.append("an Android-only build is one APK and one bundle, not %s" % ", ".join(kinds))
    expected = {a["name"] for a in manifest["artifacts"] if a["kind"] in STORE_KINDS} | set(RECORDS)
    problems += [p.name + ": not part of an Android-only build" for p in sorted(folder.iterdir()) if p.name not in expected]
    return problems


def verify_problems(folder: pathlib.Path, public: bool = False, signer: str = None, android_only: bool = False):
    """Everything wrong with a release folder, as (manifest, problems).

    A full build folder (public=False) must hold every artifact. A downloaded public release (public=True) must hold
    every github-release artifact and no store artifact; its SHA256SUMS lists exactly the github-release artifacts.
    """
    manifest = json.loads((folder / "manifest.json").read_text(encoding="utf-8"))
    sums = {}
    for line in (folder / "SHA256SUMS").read_text(encoding="utf-8").splitlines():
        digest, name = line.split(maxsplit=1)
        sums[name.lstrip("*")] = digest
    problems = scope_problems(folder, manifest, public, android_only)
    statement = folder / "provenance.intoto.json"
    dependencies = json.loads(statement.read_text(encoding="utf-8"))["predicate"]["buildDefinition"]["resolvedDependencies"] if statement.exists() else []
    libmpv_digest = next((d["digest"].get("sha256") for d in dependencies if "libmpv" in d.get("annotations", {}).get("use", "")), None)
    if not re.fullmatch(r"[0-9a-f]{40}", manifest.get("commit", "")):
        problems.append("manifest names no full commit")
    version = manifest.get("version", "")
    if not VERSION_RE.fullmatch(version):
        problems.append("manifest version %r is not a version" % version)
    if manifest.get("tag") not in (None, "v" + version):
        problems.append("manifest tag %s is not v%s" % (manifest.get("tag"), version))
    names = {a["name"] for a in manifest["artifacts"]}
    for artifact in manifest["artifacts"]:
        name = artifact["name"]
        if not name.startswith("reflux-%s-" % version) or "/" in name or "\\" in name:
            problems.append("%s: not an artifact of version %s" % (name, version))
        expected_distribution = "store" if artifact["kind"] in STORE_KINDS else "github-release"
        if distribution_of(artifact) != expected_distribution:
            problems.append("%s: distribution %s, a %s is %s" % (name, distribution_of(artifact), artifact["kind"], expected_distribution))
        path = folder / name
        is_store = distribution_of(artifact) == "store"
        if public and is_store:
            if path.exists():
                problems.append(name + ": a store artifact is on the public release")
            continue
        if not path.exists():
            problems.append(name + ": missing")
            continue
        actual = sha256(path)
        if actual != artifact["sha256"] or (not is_store and sums.get(name) != actual):
            problems.append("%s: SHA-256 %s does not match the published %s" % (name, actual, artifact["sha256"]))
        if artifact["kind"] == "apk":
            identity = apk_identity(path)
            for key in ("package", "versionCode", "versionName"):
                if identity[key] != artifact["android"][key]:
                    problems.append("%s: %s %r, manifest %r" % (name, key, identity[key], artifact["android"][key]))
            if identity["package"] != manifest.get("androidPackage"):
                problems.append("%s: package %s is not the release's %s" % (name, identity["package"], manifest.get("androidPackage")))
            for problem in check_apk_identity(identity, {}, signer):
                problems.append("%s: %s" % (name, problem))
        if name.lower().endswith("-setup.appimage") or (artifact["kind"] == "setup" and artifact.get("platform") == "linux"):
            problems += linux_setup_problems(artifact, path, manifest)
            continue
        if artifact["kind"] == "setup" or name.lower().endswith(".exe"):
            problems += installer_problems(artifact, path, manifest)
        if artifact["kind"] == "deb" or name.lower().endswith(".deb"):
            problems += deb_problems(artifact, path, manifest)
        if artifact["kind"] in LINUX_PACKAGE_KINDS or name.lower().endswith((".rpm", ".pkg.tar.zst", ".appimage", ".flatpak")):
            if artifact["kind"] in LINUX_PACKAGE_KINDS:
                problems += linux_package_problems(artifact, path, manifest)
            else:
                problems.append("%s: a Linux package recorded as kind %r" % (name, artifact["kind"]))
        if artifact["kind"] == "zip":
            with zipfile.ZipFile(path) as z:
                if z.testzip() is not None:
                    problems.append(name + ": corrupt entry")
                # The libmpv inside is the source-built one the provenance names, and its source is published beside it.
                dlls = [n for n in z.namelist() if n.endswith("/libmpv-2.dll")]
                inside = hashlib.sha256(z.read(dlls[0])).hexdigest() if len(dlls) == 1 else None
                if inside is None:
                    problems.append(name + ": not exactly one libmpv-2.dll inside")
                elif inside != libmpv_digest:
                    problems.append("%s: its libmpv-2.dll is %s, not the source-built %s" % (name, inside, libmpv_digest))
                if not any(a["name"] == "reflux-%s-libmpv-source.tar.xz" % version for a in manifest["artifacts"]):
                    problems.append(name + ": libmpv's source bundle is not published beside it")
    # SHA256SUMS names exactly the public release's files, so that `sha256sum -c SHA256SUMS` passes on a downloaded release.
    public_names = {a["name"] for a in manifest["artifacts"] if distribution_of(a) == "github-release"}
    for name in sums:
        if name not in names:
            problems.append(name + ": in SHA256SUMS, not in the manifest")
        elif name not in public_names:
            problems.append(name + ": a store artifact is in SHA256SUMS, which lists only the public release's files")
    for name in sorted(public_names - set(sums)):
        problems.append(name + ": a public artifact is missing from SHA256SUMS")
    if public:
        for extra in sorted(p.name for p in folder.iterdir() if p.is_file() and p.name not in names and p.name not in RECORDS):
            problems.append(extra + ": not part of the release")
    # The provenance statement names exactly these artifacts, by these digests, from this commit.
    if not statement.exists():
        problems.append("provenance.intoto.json: missing")
    else:
        provenance = json.loads(statement.read_text(encoding="utf-8"))
        subjects = {s["name"]: s["digest"]["sha256"] for s in provenance.get("subject", [])}
        if subjects != {a["name"]: a["sha256"] for a in manifest["artifacts"]}:
            problems.append("provenance.intoto.json: its subjects are not the manifest's artifacts")
        commits = [d.get("digest", {}).get("gitCommit") for d in provenance["predicate"]["buildDefinition"]["resolvedDependencies"]]
        if manifest.get("commit") not in commits:
            problems.append("provenance.intoto.json: does not name the manifest's commit")
    return manifest, problems


def report(problems: list) -> int:
    print("FAILED")
    for p in problems:
        print("  " + p)
    return 1


def verify(args) -> int:
    public = getattr(args, "public", False)
    android_only = getattr(args, "android_only", False)
    manifest, problems = verify_problems(pathlib.Path(args.dir), public, getattr(args, "expect_signer_sha256", None) or os.environ.get("REFLUX_EXPECTED_SIGNER_SHA256"), android_only)
    if problems:
        return report(problems)
    present = sum(1 for a in manifest["artifacts"] if not (public and distribution_of(a) == "store"))
    print("verified %d artifacts of Reflux %s (%s)%s" % (present, manifest["version"], manifest["commit"][:7], ", public release" if public else ", Android only" if android_only else ""))
    return 0


def stage_public(args) -> int:
    """Copies the public release's files out of a full build folder, with a SHA256SUMS of exactly those, and verifies them."""
    folder, out = pathlib.Path(args.dir), pathlib.Path(args.out)
    manifest, problems = verify_problems(folder)
    if problems:
        return report(problems)
    if out.exists():
        shutil.rmtree(out)
    out.mkdir(parents=True)
    for a in manifest["artifacts"]:
        if distribution_of(a) == "github-release":
            shutil.copyfile(folder / a["name"], out / a["name"])
    for record in RECORDS:
        shutil.copyfile(folder / record, out / record)
    return verify(argparse.Namespace(dir=str(out), public=True))


def changelog_section(text: str, version: str, allow_unreleased: bool = False):
    """The (heading, body) of `## <version> — <date>` in CHANGELOG.md; with allow_unreleased, `## Unreleased` stands in for an unreleased version."""
    lines = text.splitlines()
    heads = [i for i, line in enumerate(lines) if line.startswith("## ")]

    def find(pattern):
        for n, i in enumerate(heads):
            if re.fullmatch(pattern, lines[i][3:].strip()):
                end = heads[n + 1] if n + 1 < len(heads) else len(lines)
                return lines[i][3:].strip(), "\n".join(lines[i + 1:end]).strip()
        return None

    found = find(re.escape(version) + r"(?:\s+[—-].*)?")
    if found is None and allow_unreleased:
        found = find("Unreleased")
    if found is None:
        sys.exit("CHANGELOG.md has no section for %s (a heading '## %s ...' with the release date)" % (version, version))
    if not found[1]:
        sys.exit("CHANGELOG.md's section %r is empty" % found[0])
    return found


def plain_text(markdown: str) -> list:
    """A changelog section as plain one-line items: no links, code marks, or emphasis."""
    items, current = [], None
    for line in markdown.splitlines():
        if line.startswith("#"):  # a category heading ("### Playback & Media") is not an item
            current = None
            continue
        if line.startswith("- "):
            current = [line[2:].strip()]
            items.append(current)
        elif line.strip() and current is not None:
            current.append(line.strip())
        elif line.strip() and items:  # a paragraph after the list is kept as an item
            current = [line.strip()]
            items.append(current)
        elif line.strip():  # a preface before the first item (Unreleased's "Not in a downloadable build yet") is not a change
            current = None
        else:
            current = None
    plain = []
    for item in items:
        text = " ".join(item)
        text = re.sub(r"\[([^\]]+)\]\([^)]*\)", r"\1", text)
        text = re.sub(r"[`*_]{1,3}(\S(?:.*?\S)?)[`*_]{1,3}", r"\1", text)
        plain.append(text)
    return plain


def store_text(markdown: str, limit: int = 500) -> str:
    """The store's "What's new": whole items from the changelog section, in order, within the limit (Google Play: 500 characters)."""
    items = plain_text(markdown)
    out = ""
    for item in items:
        line = "• " + item
        candidate = out + ("\n" if out else "") + line
        if len(candidate) > limit:
            if not out:
                out = line[:limit - 1].rstrip() + "…"
            break
        out = candidate
    return out


def release_notes(version: str, body: str, unreleased: bool = False) -> str:
    heading = "## What's new in Reflux %s%s" % (version, " (unreleased)" if unreleased else "")
    return "\n".join([
        heading, "", body, "",
        "## Install", "",
        "- Windows: download and run `reflux-%s-windows-x64-setup.exe`, or extract the zip and run Reflux.exe; both are the same app." % version,
        "- Linux: on Ubuntu 26.04, download `reflux-%s-linux-amd64.deb` and run `sudo apt install ./reflux-%s-linux-amd64.deb`; on other distributions, download the archive and follow %s/docs/getting-started (all downloads: %s/download)." % (version, version, SITE, SITE),
        "- Linux, any distribution: `chmod +x reflux-%s-linux-x86_64.AppImage && ./reflux-%s-linux-x86_64.AppImage` (uses your distribution's libmpv), or `flatpak install --user ./reflux-%s-linux-x86_64.flatpak`." % (version, version, version),
        "- Android, Google TV, and Fire TV: from Google Play and the Amazon Appstore; this release has no Android file. See %s/download." % SITE,
        "- The Windows installer and archive are not code-signed, so Windows may warn before they run. `reflux-%s-libmpv-source.tar.xz` is the complete source of the libmpv inside it." % version, "",
        "## Verify what you downloaded", "",
        "```",
        "sha256sum -c SHA256SUMS",
        "gh attestation verify <file> -R %s --signer-workflow %s/.github/workflows/release.yml" % (REPO, REPO),
        "```", "",
        "More: %s/security" % SITE, ""])


def notes(args) -> int:
    version = args.version
    if not VERSION_RE.fullmatch(version):
        sys.exit("%r is not a version" % version)
    heading, body = changelog_section(pathlib.Path(args.changelog).read_text(encoding="utf-8"), version, args.allow_unreleased)
    unreleased = heading == "Unreleased"
    # A draft's marker ("<!-- pending ... -->") is for the people finishing the notes; a version's own section is final.
    if not unreleased and "<!-- pending" in body:
        sys.exit("CHANGELOG.md's section %r still has a '<!-- pending' marker; finish and remove it before the release" % heading)
    if args.out_notes:
        pathlib.Path(args.out_notes).write_text(release_notes(version, body, unreleased), encoding="utf-8", newline="\n")
    store = store_text(body, args.limit)
    if args.out_store:
        pathlib.Path(args.out_store).write_text(store + "\n", encoding="utf-8", newline="\n")
    print("release notes from %r; store text %d of %d characters" % (heading, len(store), args.limit))
    return 0


def compare_release_assets(folder: pathlib.Path, manifest: dict, assets: list) -> list:
    """Problems between a GitHub release's assets (gh release view --json assets) and the verified manifest and records."""
    expected = {a["name"]: a["sha256"] for a in manifest["artifacts"] if distribution_of(a) == "github-release"}
    expected.update({record: sha256(folder / record) for record in RECORDS})
    problems = []
    seen = set()
    for asset in assets:
        name = asset.get("name")
        seen.add(name)
        if name not in expected:
            problems.append("GitHub release asset %s is not part of the public release" % name)
            continue
        digest = asset.get("digest") or ""
        if digest != "sha256:" + expected[name]:
            problems.append("GitHub release asset %s has digest %r, expected sha256:%s" % (name, digest or None, expected[name]))
    for name in sorted(set(expected) - seen):
        problems.append("GitHub release has no asset %s" % name)
    return problems


def publish_record(args) -> int:
    """release/published/<version>.json: the verified manifest, byte for byte; never overwritten with different content."""
    folder = pathlib.Path(args.dir)
    listed = json.loads((folder / "manifest.json").read_text(encoding="utf-8"))["artifacts"]
    # A folder holding the store artifacts is a full build; anything else is a downloaded public release.
    public = not any((folder / x["name"]).exists() for x in listed if distribution_of(x) == "store")
    manifest, problems = verify_problems(folder, public)
    if args.expect_commit and manifest.get("commit") != args.expect_commit:
        problems.append("manifest commit %s is not the expected %s" % (manifest.get("commit"), args.expect_commit))
    if args.github_release:
        if args.github_release != manifest.get("tag"):
            problems.append("GitHub release %s is not the manifest's tag %s" % (args.github_release, manifest.get("tag")))
        if not problems:
            view = json.loads(run(["gh", "release", "view", args.github_release, "--repo", REPO, "--json", "assets"]))
            problems += compare_release_assets(folder, manifest, view.get("assets", []))
    if problems:
        return report(problems)
    data = (folder / "manifest.json").read_bytes()
    target = pathlib.Path(args.out or ROOT / "release/published") / (manifest["version"] + ".json")
    if target.exists():
        if target.read_bytes() == data:
            print("%s already holds this manifest; nothing to do" % target)
            return 0
        sys.exit("%s exists with different content; a published record is never edited" % target)
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_bytes(data)
    print("wrote %s (Reflux %s, %s)" % (target, manifest["version"], manifest["commit"][:7]))
    return 0


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = parser.add_subparsers(dest="command", required=True)
    b = sub.add_parser("build")
    b.add_argument("--signing-env", default="~/.reflux-release/dry-run.env")
    b.add_argument("--out")
    b.add_argument("--add", action="append")
    b.add_argument("--allow-modified", action="store_true")
    b.add_argument("--allow-placeholder-update-key", action="store_true", help="a rehearsal only: build with the placeholder update keys")
    b.add_argument("--tag")
    b.add_argument("--candidate", action="store_true")
    b.add_argument("--android-only", action="store_true", help="the APK and the bundle alone, for the stores")
    b.add_argument("--expect-signer-sha256")
    v = sub.add_parser("verify")
    v.add_argument("dir")
    v.add_argument("--public", action="store_true")
    v.add_argument("--android-only", action="store_true", help="the folder is an Android-only build, and must be")
    v.add_argument("--expect-signer-sha256")
    sp = sub.add_parser("stage-public")
    sp.add_argument("dir")
    sp.add_argument("--out", required=True)
    n = sub.add_parser("notes")
    n.add_argument("--version", required=True)
    n.add_argument("--changelog", default=str(ROOT / "CHANGELOG.md"))
    n.add_argument("--allow-unreleased", action="store_true")
    n.add_argument("--out-notes")
    n.add_argument("--out-store")
    n.add_argument("--limit", type=int, default=500)
    pr = sub.add_parser("publish-record")
    pr.add_argument("dir")
    pr.add_argument("--out")
    pr.add_argument("--expect-commit")
    pr.add_argument("--github-release")
    args = parser.parse_args()
    try:
        return {"build": build, "verify": verify, "stage-public": stage_public, "notes": notes, "publish-record": publish_record}[args.command](args)
    except (OSError, ValueError, KeyError) as problem:  # a missing or unreadable record is a refusal, not a traceback
        return report(["%s: %s" % (type(problem).__name__, problem)])


if __name__ == "__main__":
    sys.exit(main())

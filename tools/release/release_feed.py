#!/usr/bin/env python3
"""The signed release information the application reads (docs/release/UPDATES.md; SEC-03, UPD-01, UPD-08, UPD-11).

    python -I tools/release/release_feed.py build  --out DIR [--published release/published] [--advisories release/advisories]
                                                   [--changelog CHANGELOG.md] [--generated-at TIME] [--valid-days N]
    python -I tools/release/release_feed.py make   NAME.pem
    python -I tools/release/release_feed.py prove  PRIVATE_KEY_PEM
    python -I tools/release/release_feed.py sign   FEED --key PRIVATE_KEY_PEM [--out SIGNATURE]
    python -I tools/release/release_feed.py public --key PRIVATE_KEY_PEM
    python -I tools/release/release_feed.py check  FEED [--published release/published] [--signature SIG [--public BASE64]]

build   Makes DIR/releases.json from the published records (`release/published/*.json`), the advisories
        (`release/advisories/<version>.json`: urgency, a security summary, the library format, the publication time) and
        the changelog, in the one canonical form the application checks (sorted keys, no space; see CanonicalJson.kt). A
        version whose advisory says `"withdrawn": {"at": TIME, "reason": TEXT}` is left out: stopped, it is never offered again.
        Only desktop files named by a record are listed, with their size and SHA-256 and the record's own address. It
        refuses a patch whose library format differs from the release before it (UPD-08).
make    Makes an encrypted key pair beside each other, NAME.pem and NAME.pub.pem, and proves it as `prove` does. The
        passphrase is asked for twice in the terminal, the second time copied afresh from where it is kept. Nothing is
        overwritten, and a key that fails its proof is not kept. NAME.proof is public: a signature over a fixed text.
prove   Opens a key with its passphrase, signs that text, and checks that the signature holds for this key only. For a
        backup copy too: a key whose backup was never opened may be lost already.
sign    Signs the file's own bytes with an Ed25519 key, `ed25519 <key id> <base64>` into releases.json.sig. The key file
        is named on the command line at the moment of release and read only by OpenSSL; it is never copied, printed, or
        kept by this tool, and none is in the repository or in CI. A passphrase is asked for here and passed to OpenSSL on
        its standard input, never on a command line or in the environment.
public  Prints the key's id and the base64 of its raw public key: what goes into ReleaseKeys.kt.
check   Refuses a feed that names a version without a published record or a file the record does not have (the website
        build runs this, AC-UPD-01-2), or a version its advisory says was withdrawn; with --signature it also verifies
        the signature, against --public or, without it, against the keys built into the application (ReleaseKeys.kt).

Needs OpenSSL 3 (Ed25519) on the machine that signs. Nothing here publishes anything.
"""
import argparse
import base64
import datetime
import getpass
import hashlib
import importlib.util
import json
import pathlib
import re
import shutil
import subprocess
import sys
import tempfile

HERE = pathlib.Path(__file__).resolve().parent
ROOT = HERE.parents[1]
sys.dont_write_bytecode = True
_spec = importlib.util.spec_from_file_location("release", HERE / "release.py")
release = importlib.util.module_from_spec(_spec)
_spec.loader.exec_module(release)

SCHEMA = 1
KEEP = 10
NOTES_LIMIT = 2000
KINDS = {"setup", "zip", "deb", "rpm", "pacman", "tar.gz", "appimage", "flatpak"}
VERSION = re.compile(r"(\d+)\.(\d+)\.(\d+)(?:-(alpha|beta|rc)\.(\d+))?")
TIME = re.compile(r"\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}Z")
STAGES = {"alpha": 0, "beta": 1, "rc": 2, None: 3}
SPKI_HEAD = bytes.fromhex("302a300506032b6570032100")


def die(message: str):
    sys.exit("release_feed: " + message)


def parse_version(text: str):
    m = VERSION.fullmatch(text)
    if not m:
        die("%r is not a version" % text)
    return int(m[1]), int(m[2]), int(m[3]), STAGES[m[4]], int(m[5] or 0)


def channel_of(version: str):
    stage = VERSION.fullmatch(version)[4]
    return {None: "stable", "rc": "rc", "beta": "beta"}.get(stage)


def canonical(value) -> bytes:
    """The bytes that are signed: what CanonicalJson.kt writes. Whole numbers only."""
    def check(v):
        if isinstance(v, float):
            die("a number that is not whole cannot be signed")
        if isinstance(v, dict):
            [check(x) for x in v.values()]
        if isinstance(v, list):
            [check(x) for x in v]
    check(value)
    return json.dumps(value, sort_keys=True, separators=(",", ":"), ensure_ascii=False).encode("utf-8")


def notes_for(changelog: str, version: str) -> str:
    _, body = release.changelog_section(changelog, version)
    out = ""
    for item in release.plain_text(body):
        line = "• " + item
        candidate = out + ("\n" if out else "") + line
        if len(candidate) > NOTES_LIMIT:
            break
        out = candidate
    return out


def build_feed(published: pathlib.Path, advisories: pathlib.Path, changelog: str, generated_at: str, valid_days: int) -> dict:
    releases = []
    for version, record in records_of(published).items():
        channel = channel_of(version)
        if channel is None:
            continue  # an alpha is never offered
        if record.get("channel") not in (None, channel) and not (version.count("-") == 0 and record.get("channel") == "stable"):
            die("%s: the record says channel %r, its version says %r" % (version, record.get("channel"), channel))
        advisory = {}
        if (advisories / (version + ".json")).exists():
            advisory = json.loads((advisories / (version + ".json")).read_text(encoding="utf-8"))
            if advisory.get("version") != version:
                die("%s: the advisory names version %r" % (version, advisory.get("version")))
        if withdrawn(advisory, version):
            continue  # stopped after it was published: never offered again, its record kept as it is
        files = []
        for a in record["artifacts"]:
            if a.get("distribution") != "github-release" or a["platform"] not in ("windows", "linux") or a["kind"] not in KINDS:
                continue
            files.append({"platform": a["platform"], "arch": a["arch"], "kind": a["kind"], "name": a["name"], "size": a["size"],
                          "sha256": a["sha256"], "url": "%s/releases/download/%s/%s" % (record["repository"].rstrip("/"), record["tag"], a["name"])})
        entry = {"version": version, "channel": channel, "files": sorted(files, key=lambda f: f["name"]),
                 "publishedAt": advisory.get("publishedAt") or record["builtAt"], "notes": notes_for(changelog, version),
                 "notesUrl": "%s/releases/%s" % (release.SITE, version)}
        if not TIME.fullmatch(entry["publishedAt"]):
            die("%s: publishedAt %r is not a UTC time" % (version, entry["publishedAt"]))
        if advisory.get("urgency", "normal") == "security":
            if not str(advisory.get("summary", "")).strip():
                die("%s: a security advisory needs its summary paragraph" % version)
            entry.update(urgency="security", securitySummary=advisory["summary"].strip())
        elif advisory.get("urgency", "normal") != "normal":
            die("%s: urgency is 'normal' or 'security'" % version)
        else:
            entry["urgency"] = "normal"
        if "libraryFormat" in advisory:
            entry["libraryFormat"] = int(advisory["libraryFormat"])
        releases.append(entry)
    releases.sort(key=lambda r: parse_version(r["version"]))
    refuse_patch_with_new_format(releases)
    until = datetime.datetime.fromisoformat(generated_at.replace("Z", "+00:00")) + datetime.timedelta(days=valid_days)
    return {"schema": SCHEMA, "generatedAt": generated_at, "validUntil": until.strftime("%Y-%m-%dT%H:%M:%SZ"), "releases": releases[-KEEP:]}


def records_of(published: pathlib.Path) -> dict:
    """The record of each version. Of a version that was built again, its newest build is the one offered (VERSIONING.md)."""
    found = {}
    for path in sorted(published.glob("*.json")):
        record = json.loads(path.read_text(encoding="utf-8"))
        other = found.get(record["version"])
        if other is None or record.get("revision", 1) > other.get("revision", 1):
            found[record["version"]] = record
    return found


def withdrawn(advisory: dict, version: str) -> bool:
    """Whether the advisory stops the version (`"withdrawn": {"at": "<UTC time>", "reason": "<why>"}`): the published record is never
    edited, so the advisory is where a version that should no longer be offered is said to be stopped (RELEASE.md, "Stopping a
    release that is out")."""
    stop = advisory.get("withdrawn")
    if stop is None:
        return False
    if not isinstance(stop, dict) or not TIME.fullmatch(str(stop.get("at", ""))) or not str(stop.get("reason", "")).strip():
        die("%s: withdrawn needs its UTC time ('at') and its reason" % version)
    return True


def refuse_patch_with_new_format(releases: list) -> None:
    """A patch changes no stored data (VERSIONING.md, UPD-08, AC-UPD-08-1): its library format is the release before it."""
    for before, now in zip(releases, releases[1:]):
        a, b = parse_version(before["version"]), parse_version(now["version"])
        patch = b[3] == 3 and b[:2] == a[:2] and b[2] > a[2]
        if patch and "libraryFormat" in before and "libraryFormat" in now and before["libraryFormat"] != now["libraryFormat"]:
            die("%s is a patch of %s but its library format is %d, not %d: a patch never changes stored data"
                % (now["version"], before["version"], now["libraryFormat"], before["libraryFormat"]))


def openssl() -> str:
    found = shutil.which("openssl")
    if not found:
        die("OpenSSL 3 is needed to sign (Ed25519)")
    return found


def passphrase_of(key: pathlib.Path):
    """(OpenSSL arguments, standard input) for [key]: nothing unless the file is encrypted."""
    try:
        encrypted = b"ENCRYPTED" in key.read_bytes()
    except OSError:
        die("the key file cannot be read")
    if not encrypted:
        return [], None
    return ["-passin", "stdin"], (getpass.getpass("Passphrase of %s: " % key.name) + "\n").encode()


def public_raw(key: pathlib.Path, passphrase=None) -> bytes:
    args, given = passphrase or passphrase_of(key)
    der = subprocess.run([openssl(), "pkey", "-in", str(key), *args, "-pubout", "-outform", "DER"], input=given, capture_output=True)
    if der.returncode != 0 or len(der.stdout) != len(SPKI_HEAD) + 32 or not der.stdout.startswith(SPKI_HEAD):
        die("the key did not open: the passphrase is wrong, or the file is not an Ed25519 private key")
    return der.stdout[len(SPKI_HEAD):]


def key_id(raw: bytes) -> str:
    return hashlib.sha256(raw).hexdigest()[:8]


def sign(feed: pathlib.Path, key: pathlib.Path, passphrase=None) -> str:
    passphrase = passphrase or passphrase_of(key)
    raw = public_raw(key, passphrase)
    with tempfile.TemporaryDirectory() as tmp:
        out = pathlib.Path(tmp) / "sig"
        done = subprocess.run([openssl(), "pkeyutl", "-sign", "-inkey", str(key), *passphrase[0], "-rawin", "-in", str(feed), "-out", str(out)], input=passphrase[1], capture_output=True)
        if done.returncode != 0 or out.stat().st_size != 64:
            die("signing failed: " + done.stderr.decode(errors="replace").strip())
        signature = out.read_bytes()
    return "ed25519 %s %s\n" % (key_id(raw), base64.b64encode(signature).decode())


def verify(feed: pathlib.Path, signature_text: str, public_b64: str) -> bool:
    parts = signature_text.split()
    if len(parts) != 3 or parts[0] != "ed25519":
        return False
    try:
        raw = base64.b64decode(public_b64, validate=True)
        signature = base64.b64decode(parts[2], validate=True)
    except ValueError:
        return False
    if len(raw) != 32 or len(signature) != 64:
        return False
    with tempfile.TemporaryDirectory() as tmp:
        tmp = pathlib.Path(tmp)
        (tmp / "pub.der").write_bytes(SPKI_HEAD + raw)
        (tmp / "sig").write_bytes(signature)
        done = subprocess.run([openssl(), "pkeyutl", "-verify", "-pubin", "-keyform", "DER", "-inkey", str(tmp / "pub.der"), "-rawin", "-in", str(feed), "-sigfile", str(tmp / "sig")], capture_output=True)
    return done.returncode == 0


# What a key signs to show that it works. It is no feed, so the application would refuse it even with a good signature.
PROOF = b"Reflux: this text shows that an update key works. It is not a list of releases.\n"
PASSPHRASE_LENGTH = 20


def prove(key: pathlib.Path, passphrase=None) -> tuple:
    """(raw public key, signature line over [PROOF]) of a private key that opens, signs, and whose signatures hold for it alone."""
    passphrase = passphrase or passphrase_of(key)
    raw = public_raw(key, passphrase)
    public = base64.b64encode(raw).decode()
    with tempfile.TemporaryDirectory() as tmp:
        text = pathlib.Path(tmp) / "proof"
        text.write_bytes(PROOF)
        line = sign(text, key, passphrase)
        if not verify(text, line, public):
            die("the key's own signature does not verify")
        if any(other != public and verify(text, line, other) for other in built_in_keys()):
            die("the signature verifies with another key")
        text.write_bytes(PROOF.replace(b"works", b"Works"))
        if verify(text, line, public):
            die("a changed text still verifies")
    return raw, line


def new_passphrase() -> str:
    """Asked for twice at the terminal, never shown. The second time is the proof that it was kept."""
    if not sys.stdin.isatty():
        die("run this in a terminal of your own: the passphrase is typed there and nowhere else")
    first = getpass.getpass("New passphrase, from your password manager: ")
    # Ctrl+V can arrive as a character of its own, and other alphabets depend on the terminal: either would lock the key for good.
    if not all(" " <= c <= "~" for c in first):
        die("the passphrase has a character that is not plain ASCII (paste with a right click, not Ctrl+V). Nothing was made")
    if len(first) < PASSPHRASE_LENGTH or first != first.strip():
        die("the passphrase needs %d characters or more, and no space at its ends. Nothing was made" % PASSPHRASE_LENGTH)
    if getpass.getpass("Again. Copy it afresh from the password manager: ") != first:
        die("the two are not the same. Nothing was made")
    return first


def make(key: pathlib.Path) -> tuple:
    """A new encrypted key pair: NAME.pem, NAME.pub.pem, and NAME.proof, the signature over [PROOF]. Nothing is overwritten."""
    if key.suffix != ".pem" or key.name.endswith(".pub.pem"):
        die("the key's file is called NAME.pem")
    public, proof = key.with_suffix(".pub.pem"), key.with_suffix(".proof")
    for path in (key, public, proof):
        if path.exists():
            die("%s is there already and is not overwritten" % path.name)
    given = (new_passphrase() + "\n").encode("ascii")
    made = subprocess.run([openssl(), "genpkey", "-algorithm", "ED25519", "-aes-256-cbc", "-pass", "stdin", "-out", str(key)], input=given, capture_output=True)
    try:
        if made.returncode != 0 or not key.read_bytes().startswith(b"-----BEGIN ENCRYPTED PRIVATE KEY-----"):
            die("OpenSSL made no encrypted key: " + made.stderr.decode(errors="replace").strip())
        raw, line = prove(key, (["-passin", "stdin"], given))
    except BaseException:
        key.unlink(missing_ok=True)
        raise
    body = base64.b64encode(SPKI_HEAD + raw).decode()
    public.write_text("-----BEGIN PUBLIC KEY-----\n%s\n-----END PUBLIC KEY-----\n" % body, encoding="ascii", newline="\n")
    proof.write_text(line, encoding="ascii", newline="\n")
    return raw, line


def describe(raw: bytes) -> str:
    return "id %s\npublic %s\nsha256 %s" % (key_id(raw), base64.b64encode(raw).decode(), hashlib.sha256(raw).hexdigest())


def built_in_keys(source: pathlib.Path = ROOT / "core/src/commonMain/kotlin/dev/reflux/core/update/ReleaseKeys.kt") -> list:
    """The public keys the application holds; none while they are placeholders."""
    return re.findall(r'const val (?:CURRENT|NEXT) = "([^"]+)"', source.read_text(encoding="utf-8"))


def check_signature(feed: pathlib.Path, signature: pathlib.Path, public) -> list:
    if not signature.is_file():
        return ["there is no signature file " + signature.name]
    keys = [public] if public else built_in_keys()
    if not keys:
        return ["ReleaseKeys.kt holds no key to verify the signature with"]
    text = signature.read_text(encoding="ascii", errors="replace")
    return [] if any(verify(feed, text, k) for k in keys) else ["the signature does not verify"]


def check(feed_path: pathlib.Path, published: pathlib.Path, advisories: pathlib.Path = None) -> list:
    """What is wrong with the feed against the published records and the advisories; empty when nothing."""
    text = feed_path.read_bytes()
    feed = json.loads(text)
    problems = []
    if canonical(feed) != text:
        problems.append("the file is not in canonical form")
    records = records_of(published)
    for r in feed["releases"]:
        record = records.get(r["version"])
        if record is None:
            problems.append("%s has no published record" % r["version"])
            continue
        advisory_path = advisories / (r["version"] + ".json") if advisories is not None else None
        if advisory_path is not None and advisory_path.exists() and withdrawn(json.loads(advisory_path.read_text(encoding="utf-8")), r["version"]):
            problems.append("%s was withdrawn and is still offered" % r["version"])
        have = {a["name"]: a for a in record["artifacts"]}
        for f in r["files"]:
            a = have.get(f["name"])
            if a is None or a["sha256"] != f["sha256"] or a["size"] != f["size"]:
                problems.append("%s: %s is not as the record has it" % (r["version"], f["name"]))
    return problems


def main(argv=None) -> int:
    p = argparse.ArgumentParser(description=__doc__, formatter_class=argparse.RawDescriptionHelpFormatter)
    sub = p.add_subparsers(dest="command", required=True)
    b = sub.add_parser("build")
    b.add_argument("--out", required=True)
    b.add_argument("--published", default=str(ROOT / "release/published"))
    b.add_argument("--advisories", default=str(ROOT / "release/advisories"))
    b.add_argument("--changelog", default=str(ROOT / "CHANGELOG.md"))
    b.add_argument("--generated-at", default=datetime.datetime.now(datetime.timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ"))
    b.add_argument("--valid-days", type=int, default=120)
    s = sub.add_parser("sign")
    s.add_argument("feed")
    s.add_argument("--key", required=True)
    s.add_argument("--out")
    pub = sub.add_parser("public")
    pub.add_argument("--key", required=True)
    for name in ("make", "prove"):
        sub.add_parser(name).add_argument("key")
    c = sub.add_parser("check")
    c.add_argument("feed")
    c.add_argument("--published", default=str(ROOT / "release/published"))
    c.add_argument("--advisories", default=str(ROOT / "release/advisories"))
    c.add_argument("--signature")
    c.add_argument("--public")
    args = p.parse_args(argv)
    if args.command == "build":
        feed = build_feed(pathlib.Path(args.published), pathlib.Path(args.advisories), pathlib.Path(args.changelog).read_text(encoding="utf-8"), args.generated_at, args.valid_days)
        out = pathlib.Path(args.out)
        out.mkdir(parents=True, exist_ok=True)
        (out / "releases.json").write_bytes(canonical(feed))
        print("wrote %s (%d releases)" % (out / "releases.json", len(feed["releases"])))
    elif args.command == "sign":
        feed = pathlib.Path(args.feed)
        out = pathlib.Path(args.out) if args.out else feed.with_name(feed.name + ".sig")
        out.write_text(sign(feed, pathlib.Path(args.key)), encoding="ascii")
        print("wrote " + str(out))
    elif args.command == "public":
        raw = public_raw(pathlib.Path(args.key))
        print(describe(raw))
    elif args.command == "make":
        raw, _ = make(pathlib.Path(args.key))
        print("The key opens, signs, and its signature holds for it alone.\n" + describe(raw))
    elif args.command == "prove":
        raw, line = prove(pathlib.Path(args.key))
        print("The key opens, signs, and its signature holds for it alone.\n%s\n%s" % (describe(raw), line.strip()))
    else:
        problems = check(pathlib.Path(args.feed), pathlib.Path(args.published), pathlib.Path(args.advisories))
        if args.signature:
            problems += check_signature(pathlib.Path(args.feed), pathlib.Path(args.signature), args.public)
        if problems:
            print("\n".join(problems), file=sys.stderr)
            return 1
        print("ok")
    return 0


if __name__ == "__main__":
    sys.exit(main())

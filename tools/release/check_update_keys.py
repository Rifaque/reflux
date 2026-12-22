#!/usr/bin/env python3
"""Checks the two PUBLIC update keys and prints the two lines for ReleaseKeys.kt (docs/release/UPDATES.md).

    python -I tools/release/check_update_keys.py CURRENT NEXT

CURRENT and NEXT are each a public key: the PEM file `openssl pkey -in <key> -pubout -out <name>.pub.pem` writes, or the
base64 of the raw 32 bytes. A private key is refused. Nothing is written, sent or kept. The rules are those of the build's
own gate (ReleaseKeysCheck.kt, `:core:verifyReleaseKeys`).
"""
import base64
import binascii
import pathlib
import sys

PLACEHOLDER = "PLACEHOLDER-NOT-A-KEY-REPLACE-AT-RELEASE"
PKCS8_HEAD = bytes.fromhex("302e020100300506032b6570")
SPKI_HEAD = bytes.fromhex("302a300506032b6570032100")
# RFC 8032, 7.1: TEST 1, 2, 3, 1024 and SHA(abc).
TEST_VECTORS = {bytes.fromhex(h) for h in (
    "d75a980182b10ab7d54bfed3c964073a0ee172f3daa62325af021a68f707511a",
    "3d4017c3e843895a92b70aa74d1b7ebc9c982ccf2ec4968cc0cd55f12af4660c",
    "fc51cd8e6218a1a38da47ed00230f0580816ed13ba3303ac5deb911548908025",
    "278117fc144c72340f67d0f2316e8386ceffbf2b2428c9c51fef7c597f1d426e",
    "ec172b93ad5e563bf4932c70e1245034c35467ef2efd4d64ebf819683467e2bf")}
PUBLIC_ONLY = "Only public keys belong here. If this value left your offline computer, treat the key as exposed and make a new one."

P = 2 ** 255 - 19
D = -121665 * pow(121666, -1, P) % P


class Refused(ValueError):
    """Why a value is not a usable public key; never repeats the value."""


def usable_point(raw: bytes) -> bool:
    """A point of the curve (RFC 8032, 5.1.3) that is not one of the eight of small order."""
    y = int.from_bytes(raw, "little") & ((1 << 255) - 1)
    if y >= P:
        return False
    x2 = (y * y - 1) * pow(D * y * y + 1, -1, P) % P
    x = pow(x2, (P + 3) // 8, P)
    if (x * x - x2) % P:
        x = x * pow(2, (P - 1) // 4, P) % P
    if (x * x - x2) % P:
        return False
    for _ in range(3):
        xx, yy = x * x, y * y
        x, y = 2 * x * y * pow(yy - xx, -1, P) % P, (yy + xx) * pow(2 - yy + xx, -1, P) % P
    return not (x == 0 and y == 1)


def decode(text: str) -> bytes:
    """The raw 32 bytes of a public key given as base64 or as a PUBLIC KEY PEM."""
    if "PRIVATE" in text:
        raise Refused("is a PRIVATE key. " + PUBLIC_ONLY)
    pem = "BEGIN PUBLIC KEY" in text
    body = "".join(line for line in text.strip().splitlines() if not line.startswith("-----")) if pem else text
    try:
        raw = base64.b64decode(body, validate=True)
    except (binascii.Error, ValueError):
        raise Refused("is not base64, a public key PEM, or a file holding one.")
    if raw.startswith(PKCS8_HEAD):
        raise Refused("is a PRIVATE key. " + PUBLIC_ONLY)
    if pem:
        if len(raw) != len(SPKI_HEAD) + 32 or not raw.startswith(SPKI_HEAD):
            raise Refused("is a public key, but not an Ed25519 one.")
        raw = raw[len(SPKI_HEAD):]
    if len(raw) != 32:
        raise Refused("is %d bytes; an Ed25519 public key is 32." % len(raw))
    if raw in TEST_VECTORS:
        raise Refused("is a published test key (RFC 8032): its private half is known to everyone.")
    if not usable_point(raw):
        raise Refused("is not a usable Ed25519 public key.")
    return raw


def read(argument: str) -> bytes:
    if argument == PLACEHOLDER:
        raise Refused("is the placeholder, not a key.")
    path = pathlib.Path(argument)
    try:
        is_file = path.is_file()
    except OSError:
        is_file = False
    return decode(path.read_text(encoding="utf-8", errors="replace") if is_file else argument)


def lines(current: str, following: str) -> str:
    keys = []
    for name, argument in (("CURRENT", current), ("NEXT", following)):
        try:
            keys.append(read(argument))
        except Refused as why:
            raise Refused("%s %s" % (name, why))
    if keys[0] == keys[1]:
        raise Refused("CURRENT and NEXT are the same key; the second must be another one.")
    return "".join('    const val %s = "%s"\n' % (n, base64.b64encode(k).decode()) for n, k in zip(("CURRENT", "NEXT"), keys))


def main(argv=None) -> int:
    argv = sys.argv[1:] if argv is None else argv
    if len(argv) != 2:
        print(__doc__, file=sys.stderr)
        return 2
    try:
        print(lines(*argv), end="")
    except Refused as why:
        print("check_update_keys: %s" % why, file=sys.stderr)
        return 1
    return 0


if __name__ == "__main__":
    sys.exit(main())

#!/usr/bin/env python3
"""Known vulnerabilities in the libraries Reflux ships, from the OSV database (https://osv.dev).

    dependency_audit.py --gradle-output FILE [FILE ...] [--allow FILE] [--summary FILE] [--offline-ok]

Each FILE is the output of `./gradlew <project>:dependencies --configuration <runtime classpath>`: the resolved tree of
what one shipped program carries. Every resolved Maven coordinate in them (after Gradle's conflict resolution, `a -> b`
read as `b`) is asked of OSV's batch API in the Maven ecosystem. OSV aggregates the GitHub Advisory Database and others.

It fails (exit 1) when a library has an advisory that the allow file does not name. The allow file has one advisory ID per
line, then `#` and the reason it does not apply or is accepted; a line without a reason is an error, and so is an entry
that no longer matches anything (so the list cannot rot). It exits 2 when OSV cannot be reached, unless --offline-ok,
which only warns: an outage of a third-party service is reported as such, never as "no vulnerabilities".
Build-time tools (Gradle plugins, compilers) are not in a runtime classpath and are not checked here.
"""
import argparse
import json
import pathlib
import re
import sys
import urllib.error
import urllib.request

OSV_BATCH = "https://api.osv.dev/v1/querybatch"
OSV_VULN = "https://api.osv.dev/v1/vulns/"
# group:artifact:version, optionally "group:artifact:requested -> resolved", optionally followed by " (*)", " (c)" etc.
# The requested version may be a rich one ("{strictly 1.0}", "{prefer 1.0}"): the resolved one after "->" is what ships.
LINE = re.compile(r"^[\s|\\+`-]*([A-Za-z0-9_.\-]+):([A-Za-z0-9_.\-]+):(\{[^}]*\}|[^\s:]+)(?:\s*->\s*([^\s(]+))?")
ONLY_RESOLVED = re.compile(r"^[\s|\\+`-]*([A-Za-z0-9_.\-]+):([A-Za-z0-9_.\-]+)\s*->\s*([^\s(]+)")


class AllowError(Exception):
    pass


def coordinates(text):
    """The resolved group:artifact:version of every library in a Gradle dependency tree, sorted, without project entries."""
    found = set()
    for line in text.splitlines():
        if "project :" in line or "FAILED" in line:
            continue
        match = LINE.match(line)
        if match:
            group, artifact, version, resolved = match.groups()
            if version.startswith("{") and not resolved:
                version = version.strip("{}").split()[-1]  # "{strictly 1.0}" alone: that version
            found.add((group, artifact, resolved or version))
            continue
        match = ONLY_RESOLVED.match(line)  # "group:artifact -> version", a version chosen by a constraint or platform
        if match:
            found.add(match.groups())
    return sorted(found)


def read_allow(text):
    """{advisory ID: reason}. A reason is required."""
    allowed = {}
    for number, line in enumerate(text.splitlines(), 1):
        body = line.strip()
        if not body or body.startswith("#"):
            continue
        ident, _, reason = body.partition("#")
        ident, reason = ident.strip(), reason.strip()
        if not ident or " " in ident:
            raise AllowError(f"line {number}: expected '<advisory ID> # <reason>'")
        if not reason:
            raise AllowError(f"line {number}: {ident} has no reason")
        allowed[ident] = reason
    return allowed


def post(url, payload, timeout=60):
    request = urllib.request.Request(url, data=json.dumps(payload).encode(), headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(request, timeout=timeout) as response:
        return json.load(response)


def get(url, timeout=60):
    with urllib.request.urlopen(url, timeout=timeout) as response:
        return json.load(response)


def query(libraries, ask=post):
    """{(group, artifact, version): [advisory IDs]} for the libraries OSV knows a vulnerability in."""
    hits = {}
    for start in range(0, len(libraries), 500):
        chunk = libraries[start:start + 500]
        queries = [{"package": {"ecosystem": "Maven", "name": f"{g}:{a}"}, "version": v} for g, a, v in chunk]
        answer = ask(OSV_BATCH, {"queries": queries})
        for library, result in zip(chunk, answer.get("results", [])):
            ids = sorted(v["id"] for v in result.get("vulns", []) or [])
            if ids:
                hits[library] = ids
    return hits


def describe(ident, fetch=get):
    """One line about an advisory: its summary and aliases, or just its ID when it cannot be read."""
    try:
        vuln = fetch(OSV_VULN + ident)
    except (urllib.error.URLError, TimeoutError, ValueError):
        return ident
    aliases = ", ".join(vuln.get("aliases", [])[:3])
    summary = vuln.get("summary") or (vuln.get("details") or "").split("\n")[0][:120]
    return f"{ident}" + (f" ({aliases})" if aliases else "") + (f": {summary}" if summary else "")


def audit(texts, allowed, ask=post, fetch=get):
    """(libraries checked, findings not allowed as lines, allow entries that matched nothing)."""
    libraries = sorted({c for text in texts for c in coordinates(text)})
    hits = query(libraries, ask)
    seen = {ident for ids in hits.values() for ident in ids}
    findings = []
    for (group, artifact, version), ids in sorted(hits.items()):
        for ident in ids:
            if ident not in allowed:
                findings.append(f"{group}:{artifact}:{version}  {describe(ident, fetch)}")
    stale = sorted(set(allowed) - seen)
    return libraries, findings, stale


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__.split("\n")[0])
    parser.add_argument("--gradle-output", nargs="+", required=True, type=pathlib.Path)
    parser.add_argument("--allow", type=pathlib.Path)
    parser.add_argument("--summary", type=pathlib.Path)
    parser.add_argument("--offline-ok", action="store_true")
    args = parser.parse_args(argv)
    texts = [path.read_text(encoding="utf-8", errors="replace") for path in args.gradle_output]
    try:
        allowed = read_allow(args.allow.read_text(encoding="utf-8")) if args.allow else {}
    except AllowError as error:
        print(f"{args.allow}: {error}", file=sys.stderr)
        return 1
    try:
        libraries, findings, stale = audit(texts, allowed)
    except (urllib.error.URLError, TimeoutError) as error:
        print(f"OSV could not be reached ({error}); nothing was checked.", file=sys.stderr)
        return 0 if args.offline_ok else 2
    if not libraries:
        print("No libraries found in the Gradle output: was it a dependency tree?", file=sys.stderr)
        return 1
    lines = [f"Checked {len(libraries)} libraries against OSV."]
    lines += [f"VULNERABLE {line}" for line in findings]
    lines += [f"STALE allow entry {ident}: no library has it any more; remove it" for ident in stale]
    if not findings and not stale:
        lines.append("No known vulnerability that is not accepted in the allow file.")
    print("\n".join(lines))
    if args.summary:
        with args.summary.open("a", encoding="utf-8") as out:
            out.write("### Dependency audit (OSV)\n\n" + "\n".join(f"- {line}" for line in lines) + "\n")
    return 1 if findings or stale else 0


if __name__ == "__main__":
    sys.exit(main())

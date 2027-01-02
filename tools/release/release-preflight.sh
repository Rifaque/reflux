#!/usr/bin/env bash
# Before anything of a release is published: is everything it needs true? Reads only; changes nothing anywhere.
#
#   tools/release/release-preflight.sh <version> <candidate-run-id>
#
# The candidate is the Release workflow's run with `candidate` (docs/release/RELEASE.md, "Release system"). Exit 0 only when:
# the run is that workflow's, by hand, finished and green, its artifacts still kept; the commit it built has the version and
# a green CI run of its own; the version's own branch (origin/beta-N) holds the commit and origin/main can be fast-forwarded to it (a release candidate,
# 1.0.0-rc.N: origin/rc-1 holds the commit, and the merge to main is not a condition); the tag does not exist
# yet, or is the annotated tag of that commit; no release of that tag exists but a draft. Every failure is said; none is fatal
# before all have been looked at.
set -uo pipefail
version=${1:?version, e.g. 0.9.0-beta.3}
run=${2:?the id of the candidate run}
repo=Rifaque/reflux
bad=0
ok() { echo "ok    $*"; }
no() { echo "FAIL  $*"; bad=1; }

# The commit says which build of the version it is: v0.9.0-beta.6 is the first, v0.9.0-beta.6-r2 the second (VERSIONING.md).
git fetch -q origin || no "git fetch"
said=$(gh api "repos/$repo/actions/runs/$run" --jq '[(.path | split("@")[0]), .event, .status, .conclusion, .head_sha] | join(" ")' 2>/dev/null)
read -r path event status conclusion sha <<< "$said"
revision=$(git show "${sha:-none}:gradle.properties" 2>/dev/null | sed -n 's/^reflux.release.revision=//p' | tr -d '\r')
name=$version; [ "${revision:-1}" = 1 ] || name="$version-r$revision"
tag="v$name"
# Only this version's tag is compared: a clone from before the rewrite of 2026-12-14 has its own copies of the older ones.
there=$(git ls-remote origin "refs/tags/$tag") || no "origin's tags cannot be read"
there=${there%%[[:space:]]*}
here=$(git rev-parse -q --verify "refs/tags/$tag" || true)
if [ -n "$there" ] && [ -z "$here" ]; then git fetch -q origin "refs/tags/$tag:refs/tags/$tag" || no "$tag cannot be fetched"
elif [ -n "$there" ] && [ "$there" != "$here" ]; then no "$tag here is not the $tag on origin"; fi
[ "$path" = .github/workflows/release.yml ] && [ "$event" = workflow_dispatch ] && [ "$status" = completed ] && [ "$conclusion" = success ] \
    && ok "candidate run $run: $said" || no "candidate run $run is not a green Release run by hand: $said"
[ -n "${sha:-}" ] || { echo "no commit to check"; exit 1; }
kept=$(gh api "repos/$repo/actions/runs/$run/artifacts" --jq '[.artifacts[] | select(.expired | not) | .name] | sort | join(" ")' 2>/dev/null)
case " $kept " in *" release "*) case " $kept " in *" release-notes "*) ok "artifacts kept: $kept";; *) no "release-notes artifact gone: $kept";; esac;; *) no "release artifact gone (14 days): $kept";; esac
at=$(git show "$sha:gradle.properties" 2>/dev/null | sed -n 's/^reflux.version=//p' | tr -d '\r')
[ "$at" = "$version" ] && ok "$sha says reflux.version=$at" || no "$sha says reflux.version=$at, not $version"
# The whole file is read before it is looked through: grep -q stops at its find, git show then ends with a broken pipe, and pipefail
# would call the section missing (seen on 2027-01-02).
changelog=$(git show "$sha:CHANGELOG.md" 2>/dev/null) || no "CHANGELOG.md at $sha cannot be read"
grep -q "^## $version " <<< "$changelog" && ok "CHANGELOG.md has its section" || no "CHANGELOG.md at $sha has no '## $version' section"
ci=$(gh api "repos/$repo/actions/workflows/ci.yml/runs?head_sha=$sha&per_page=20" --jq '[.workflow_runs[] | select(.conclusion == "success")] | length' 2>/dev/null)
[ "${ci:-0}" -ge 1 ] && ok "CI green on $sha" || no "no green CI run on $sha"
case $version in
    *-rc.[0-9]*)  # a release candidate is built and tagged on rc-1 (release.yml); main may follow later
        git merge-base --is-ancestor "$sha" origin/rc-1 && ok "origin/rc-1 holds $sha" || no "origin/rc-1 does not hold $sha";;
    *)
        line="beta-${version##*-beta.}"  # 0.9.0-beta.4 is built on beta-4
        git merge-base --is-ancestor "$sha" "origin/$line" && ok "origin/$line holds $sha" || no "origin/$line does not hold $sha"
        git merge-base --is-ancestor origin/main "$sha" && ok "origin/main fast-forwards to $sha" || no "origin/main is not an ancestor of $sha";;
esac
if git rev-parse -q --verify "refs/tags/$tag" > /dev/null; then
    [ "$(git cat-file -t "refs/tags/$tag")" = tag ] && [ "$(git rev-parse "$tag^{commit}")" = "$sha" ] && ok "$tag exists, annotated, on $sha" || no "$tag exists and is not the annotated tag of $sha"
else
    ok "$tag not made yet"
fi
state=$(gh release view "$tag" -R "$repo" --json isDraft --jq 'if .isDraft then "draft" else "published" end' 2>/dev/null || echo none)
case $state in none|draft) ok "release $tag: $state";; *) no "release $tag is already $state";; esac
if [ -e "release/published/$name.json" ]; then no "release/published/$name.json exists: already published"; else ok "not recorded as published"; fi
[ $bad = 0 ] && echo "PREFLIGHT PASSED: $tag from $sha (run $run)" || echo "PREFLIGHT FAILED: nothing may be published"
exit $bad

# RC 1 release readiness (prepared 2026-12-10; nothing published)

Prepared on `rc-1` by reading the workflow, the release tool and the documents, and by running the local checks listed under "Checks run". Nothing was pushed, tagged, dispatched, drafted or submitted, and `reflux.version` is still `0.9.0-beta.3`.

## 1. The route to a candidate from `rc-1`

`release.yml` previously built a candidate only on `beta-3` or `main`, and accepted a tag only on `main` or `hotfix/<version>`. The change (workflow comments and docs describe it):

| Place | Rule now |
| --- | --- |
| Candidate step "The candidate is a version not yet released" | `beta-3` and `main`: any version, as before. `rc-1`: only a version matching `*-rc.N`. Any other ref refused. Still refused: a tag or `candidate_run` given with a candidate, an existing `v<version>` tag, an existing `release/published/<version>.json`, a missing `CHANGELOG.md` section |
| Release job "The tag is the version" | The tag must be `v<reflux.version>`, annotated, on the checked-out commit (unchanged), and the commit on `main`, or on `hotfix/<version>`, or, **for `*-rc.N` only**, on `rc-1` |
| Promotion job "The tag and the candidate are the same commit" | Same: on `main`, or for `*-rc.N` on `rc-1`. The candidate run must still be this workflow's, by hand, completed, successful, with `head_sha` equal to the tag's commit |
| Stable `1.0.0` | Unchanged and `main`-only (a test asserts a stable tag on `rc-1` is refused) |
| `tools/release/release-preflight.sh` | For `*-rc.N`: `origin/rc-1` must hold the commit; the `origin/main` fast-forward condition applies to other versions only |

Not changed: a candidate is still never tagged, drafted or published; only promotion drafts, and only from the candidate's own files; the secrets and the upload-key environment are the same; the rehearsal on every push is unchanged.

**The route decision remains the developer's** (Phase 3, "How the candidate is built from rc-1"): this workflow change (the branch stays `rc-1`; the website is not deployed by it), or merging `rc-1` into `main` first (deploys the website). With the change, the website is deployed only by the later merge to `main`.

Order with this route: promotion commit `release: 1.0.0-rc.1` on `rc-1`, pushed; hosted CI green; **candidate run on `rc-1`** (the workflow file used is the one on the dispatched ref, so the change must be on `rc-1`); annotated tag `v1.0.0-rc.1` on that commit; **promotion run** (dispatch on the tag or on `rc-1` with `tag` and `candidate_run`).

**Risks, precisely.** (1) The change cannot be exercised by the push rehearsal: that run takes the push path, in which these steps are skipped; the first real use is the candidate run, so a typo would show there. Mitigation: the shell of all three steps is run by `tools/release/test_release_workflow.py` against throwaway repositories (below). (2) `origin/rc-1` must exist when the tag job runs (the job checks out with `fetch-depth: 0`, which fetches every branch; the rule treats a missing ref as "not on it"). (3) A tag on `rc-1` is allowed for any commit reachable from `origin/rc-1`, so a commit that never reached `main` can be tagged: acceptable for a pre-release by the developer's own tagging act, still bounded by the candidate-commit equality, and stable stays main-only. (4) A version string with `-rc.` is the only gate; VERSIONING.md's grammar and `build.gradle.kts` accept only `rc.N` with N 1 to 29, so `-rc.` cannot be spoofed by another stage. (5) If rc-1 is later force-pushed, ancestry checks reflect the new history.

## 2. Release notes

`CHANGELOG.md`'s `Unreleased` was extended with the fixes made after Part 2 (Windows single process, first-window size, the installer's default button, Android controller input after touch, phone row ends, Linux screen staying awake) and a `### Known issues` list (a heading added to VERSIONING.md's categories, last). Items whose wording depends on Phase 1 carry `<!-- pending Phase 1: ... -->`: the black picture after a paused seek, the GNOME keyboard after a restore, and the known issues for Intel hardware decoding, 4K HDMI full screen, KDE full screen, and the VM sound. `release.py notes` now refuses a version's own section that still has a `<!-- pending` marker, so the promotion cannot go out with one. The `Downloads` heading was renamed `Offline` (VERSIONING.md's category).

The lead finalises: confirm each Phase 1 outcome, remove the markers, check the list against the tracker and BETA-NOTES.md, and move `Unreleased` under `## 1.0.0-rc.1 — <date>` in the promotion commit.

## 3. Artifacts expected, exact names, and how `release.py` checks them

From the candidate (`out/` in the `release` artifact, 14 days) and, public ones only, the draft:

| File | Distribution | Checked by |
| --- | --- | --- |
| `reflux-1.0.0-rc.1-windows-x64-setup.exe` | GitHub release | `verify`: name equals `reflux-<manifest version>-windows-x64-setup.exe`, kind `setup`, hash against manifest and `SHA256SUMS` |
| `reflux-1.0.0-rc.1-windows-x64.zip` | GitHub release | `verify`: hash; the bundled `libmpv-2.dll` against the pinned SHA-256 |
| `reflux-1.0.0-rc.1-linux-x64.tar.gz` | GitHub release | `verify` (added from the Linux job with `--add`, same commit) |
| `reflux-1.0.0-rc.1-linux-amd64.deb` | GitHub release | `verify`: name equals `reflux-<version>-linux-amd64.deb`, an `ar` archive starting `debian-binary` `2.0` |
| `reflux-1.0.0-rc.1-libmpv-source.tar.xz` | GitHub release | `verify` and the libmpv job's pinned SHA-256 |
| `reflux-1.0.0-rc.1-android.aab` | **store only** (Play) | `verify`: present in a full folder, absent in a public one; signer certificate equal to `REFLUX_EXPECTED_SIGNER_SHA256` |
| `reflux-1.0.0-rc.1-android.apk` | **store only** (Amazon) | `verify`: package `dev.rsxdevelops.reflux`, not debuggable, `versionName` 1.0.0-rc.1, `versionCode` 1000061, signer as above |
| `SHA256SUMS`, `manifest.json`, `provenance.intoto.json` | GitHub release (records) | `verify`; `stage-public` copies exactly the github-release files and the three records; `publish-record` writes `release/published/1.0.0-rc.1.json` byte for byte from the manifest and compares GitHub's asset digests |

Also per build: `release-info.json` per Linux file (names the commit), `gh attestation verify` for every file against this repository, workflow and commit, and (promotion) `cmp` of regenerated notes against the candidate's. Expected numbers: `versionCode` 1000061, Windows `1.0.61`, Debian `1.0.0~rc.1`; these come from `build.gradle.kts` and were **not built** here.

## 4. Ready, and what needs the developer

| Item | State |
| --- | --- |
| Workflow rule for a candidate and tag on `rc-1` | Changed in the working tree, uncommitted; tests below; not exercised by a real run |
| Promotion-marker guard in `release.py notes` | Done, tested |
| Release notes and known-issues draft | Drafted; Phase 1 markers pending |
| Version audit | Done: [VERSION-AUDIT.md](VERSION-AUDIT.md) |
| Store and signing research | Done: [STORE-AND-SIGNING-RESEARCH.md](STORE-AND-SIGNING-RESEARCH.md) |
| Store runbooks | RC 1 sections added to `release/google-play.md` and `release/amazon-appstore.md`; nothing done |
| Repository variables and secrets (`REFLUX_TRAKT_CLIENT_ID`, `REFLUX_UPLOAD_CERT_SHA256`, the four upload-key secrets) | Not readable here; the developer confirms they are still set |
| **The route decision** (workflow change or merge to `main`) | Developer |
| Phase 1 dispositions for the pending markers | Lead / developer |
| Play console reads (production access, testers, Alpha state, track choice) | Developer's console session |
| Amazon console reads (App Setup, Live App Test 1 state, route) | Developer's console session |
| G-WIN route (a), (b) or (c) | Developer; evidence in the research file |
| The commit to freeze, the promotion commit, the push | Developer's word |
| The tag `v1.0.0-rc.1` | Developer's word |
| Candidate and promotion runs (`workflow_dispatch`) | Dispatched only on the developer's word |
| Publishing the draft as a pre-release (not Latest) | Developer |
| Play and Amazon upload, review submission | Developer |
| Website merge to `main` | Developer |

## 5. Checks run (2026-12-10, Windows host)

| Command | Result |
| --- | --- |
| `python -I -m unittest discover -s tools/release -p 'test_*.py'` | 82 tests, OK (81 before the marker test was added; includes the 8 workflow-rule tests) |
| `python -I -m unittest discover -s tools/release -p 'test_release_workflow.py' -v` | 8 tests, OK: candidate on `beta-3`, `main`, `rc-1` (rc only), refusal of other refs; a tag on `main`, a hotfix branch, `rc-1` (rc only); promotion's rule; the existing annotated and version checks |
| YAML parse of `release.yml` (PyYAML, `yaml.safe_load`) | Parses; jobs libmpv, linux, release, promote, draft, verify |
| `bash -n tools/release/release-preflight.sh` | Syntax OK (not run against GitHub) |
| `python -I tools/release/release.py notes --version 1.0.0-rc.1 --allow-unreleased --out-notes ... --out-store ...` | Rendered; "release notes from 'Unreleased'; store text 452 of 500 characters"; sections in VERSIONING.md's order; known issues last |
| `python -I tools/release/release.py notes --version 1.0.0-rc.1 --out-notes ...` (without the flag) | Exit 1, "no section for 1.0.0-rc.1" (expected until promotion) |
| `node --test scripts/release-data.test.mjs` in `website/` | 6 pass (the website reads CHANGELOG.md's groups) |
| actionlint | Not installed; not run |

Not run: the Gradle build and `./gradlew check`, a real `workflow_dispatch`, any attestation, any console.

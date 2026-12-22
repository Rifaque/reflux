# Version audit for RC 1 (Part 5, Phase 2, G)

Run 2026-12-10 on `rc-1` over the working tree, with `git grep -n -I` (history excluded where noted). It repeats [Phase 0's audit](../../history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness). Version policy: `reflux.version` stays `0.9.0-beta.3` until the promotion commit; the candidate is `1.0.0-rc.1` (tag `v1.0.0-rc.1`); `0.9.0-rc.N` is never used; stable is `1.0.0`.

## Result

No active `0.9.0-rc.N` or `0.9.0~rc.N` anywhere. `reflux.version` is the only declaration of a version (`gradle.properties:2`, `0.9.0-beta.3`); the Android `versionCode`, the Windows version and the Debian version are computed from it in `build.gradle.kts` (`rc` stage: 60 + N, so `1.0.0-rc.1` is 1000061, Windows `1.0.61`, Debian `1.0.0~rc.1`; read from the code, not built here). One forward-looking word in a file this task owns was stale and is corrected (below).

## `0.9.0-rc.N`, `0.9.0~rc.N`

| Where | Kind |
| --- | --- |
| `docs/decisions/DECISIONS.md` lines 618, 625 (the 2026-10-17 entries) and 1423 (the 2026-12-09 entry that replaces them) | Historical decisions, kept; 1423 states the correction |
| `docs/history/**` (M8 to M13 plans, the roadmap archive) | Historical |
| `docs/roadmap/releases/rc-1/part-5/README.md:66, 82`, `PHASE-0`, `PHASE-2`, `PHASE-3`, `RC1-PART-4-RESULTS.md:32` | Say it is obsolete or must not appear |
| `docs/roadmap/releases/rc-1/PART-2.md:131` | Annotated in Phase 0 (the Debian version example) |
| `docs/roadmap/releases/rc-1/RC1-PART-3-LINUX-QUALIFICATION.md:40` | Closed Part 3 plan (A1's example), kept |
| `docs/verification/VERIFICATION.md:1082, 1497` | A record of an earlier check, and Phase 0's audit result |
| Code, build scripts, Gradle, workflows, `tools/`, `website/`, `release/`, `store-assets/` | **None** |

## `1.0.0-rc.1` and `1000061`

Only in documentation: VERSIONING.md (stage table, examples), DECISIONS.md, ROADMAP.md, RC 1's plan and Parts 4 and 5, the tracker, and `website/scripts/release-lib.test.mjs:104` (an ordering test, `1.0.0-rc.1 < 1.0.0`). No configuration declares it yet, correctly. `release.yml` and `release-preflight.sh` now mention `1.0.0-rc.N` in comments and branch rules (this task's change).

## `0.9.0-beta.3`

Active (correct while it is the current build): `gradle.properties`; `website/src/released.js` (`BETA3`) and `website/src/roadmap.js` (`until` / `since`), which gate Beta 3's content on its publication record; `release/published/0.9.0-beta.3.json`; ROADMAP.md, BETA.md, WEBSITE.md, `release/README.md`.

Historical records (correct, kept): the store runbooks' "State on 2026-12-02" lines in `release/google-play.md` and `release/amazon-appstore.md`; `store-assets/release-0.9.0-beta.3/**`; DECISIONS.md; the RC 1 Part 3 and Part 4 results.

Examples only: `tools/release/release-preflight.sh:13` (`e.g. 0.9.0-beta.3`) and `tools/release/check_windows_lifecycle.ps1:19` (a usage example with an archive name). They show the shape of an argument and do not claim a current version; left as they are.

**To change at the promotion commit (Phase 3, not before):** `reflux.version`, and the `CHANGELOG.md` heading `## Unreleased` to `## 1.0.0-rc.1 — <date>` with every `<!-- pending ... -->` marker removed (`release.py notes` now refuses a version's own section that still has one). Then, outside this task's files: `website/src/released.js` and the website content (RC 1 gating), BETA.md's builds table, ROADMAP.md's status.

## `1.0.0` (stable)

Correct: VERSIONING.md, V1.0.md, the website roadmap, `release/amazon-appstore.md` ("V1 production runbook", steps 1 and 2: the stable build is `1.0.0`, its `versionCode` higher than the beta's), test fixtures in `tools/release/test_release.py` and `website/scripts/release-lib.test.mjs` (invented records), `core/.../TelemetryTest.kt` (a context fixture), and `settings.gradle.kts:13` (a Gradle plugin's own version, unrelated).

## Stale forward-looking references in files this task owns

| File | Was | Now |
| --- | --- | --- |
| `docs/release/RELEASE.md` (Release system, release contract), `docs/release/VERSIONING.md` (tags) | Said a candidate is built on `beta-3` or `main` only and a tag is on `main` or its hotfix only | Say the same, plus `rc-1` for a release candidate (`1.0.0-rc.N`) only |
| `tools/release/release-preflight.sh` | Required `origin/beta-3` to hold the commit and `origin/main` to fast-forward, for any version | For `*-rc.N`: `origin/rc-1` holds the commit, no merge to main required |
| `release/amazon-appstore.md`, V1 production runbook | Compared the stable build only with the beta's 90031 | Unchanged text is still true; an RC 1 section is added before it |

## Not audited here

Website and store-listing text beyond the grep above (`website/src` mentions the release candidate only as a stage in `beta.js`, `roadmap.js` and `routes.js`, with no version number), the tracker, ROADMAP.md and part-5 documents: owned elsewhere, and Phase 3 repeats this audit on the frozen commit.

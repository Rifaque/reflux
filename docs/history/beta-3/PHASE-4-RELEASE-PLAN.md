> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phase 4 release plan

How Beta 3 is taken to the owner's approval, and what publishing would consist of. The mechanics are [RELEASE.md](../../release/RELEASE.md) and [VERSIONING.md](../../release/VERSIONING.md), which win; this plan applies them to Beta 3. The executable specification is [PHASE-4-EXECUTION-SPEC.md](PHASE-4-EXECUTION-SPEC.md).

## Preparation against publishing

| Programme does (preparation and validation) | Only the owner approves, each by name |
| --- | --- |
| Audit, tests, device and emulator acceptance | Accepting limitations and pending rows |
| Local and rehearsal builds, marked not for distribution | Changing `reflux.version` (expected `0.9.0-beta.3`) |
| Artifact verification, inventory, checksums of the rehearsal | Promotion commit, annotated tag, pushes, `main` fast-forward |
| Release notes, changelog wording, tester documents, drafts | Running the release workflow on a tag; publishing the draft release |
| Store text and artwork prepared and validated | Any console change, upload, submission, rollout |
| Website changes on a branch, built and checked | Merge to `main` (Vercel deploys production) |
| Rollback instructions | Announcements |

A rehearsal artifact is signed with a throwaway key and is **not** the release. "Built" is not "published"; "uploaded" is not "in review"; "in review" is not "available".

## Facts at Phase 0 (2026-11-29; re-check)

- `reflux.version` is `0.9.0-beta.2`; a `beta-3` build still says it. `0.9.0-beta.3` derives `versionCode` 90033, Windows 0.9.33, Linux 0.9.0~beta.3 (by VERSIONING.md's formula; computed by the build, never typed).
- Published: GitHub pre-releases `v0.9.0-beta.1`, `v0.9.0-beta.2`; Amazon Live App Test on Beta 2; **Play's closed test still on Beta 1** as of the last record (2026-11-22; the Beta 2 upload was the owner's step).
- CI and the release rehearsal passed on `beta-3` `95ad3e9`. **`main`'s last CI failed** (45894716064): Secret scan; its Windows libmpv workflow failed too (VERIFICATION.md, "Attribution cleanup": `main` lacks `.gitleaksignore`'s new lines and the verified source fetcher). Fast-forwarding `main` to `beta-3` would bring both. `main` is an ancestor of `beta-3`.
- The release workflow requires the tag's commit on `main` (as Beta 2 was).
- `beta-3` is not a protected branch on GitHub.
- The draft release "store-assets-0.9.0-beta.2" targets a deleted branch (VERIFICATION.md): not to be published as it is.
- Released `v0.9.0-beta.2`'s commits predate the history rewrite; its tag and provenance must not be touched.

## 1. Full regression audit

Every tracker entry: what guards it now, run, result. Every commit since Beta 2's tree by subsystem (at Phase 0 `beta-3` differed from `main` in 164 `.kt` files, before Phases 1 to 3). Beta 2's accepted behaviours (BETA.md, "What testers get") walked. The tracker's "Regression tracking" table brought up to date.

## 2. Cross-platform acceptance

[ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md) complete, kinds apart, pending rows listed for the owner.

## 3. Autonomous edge-case testing

PHASE-4-EXECUTION-SPEC.md, sections 10 and 12.

## 4. Build verification

From a clean clone of the candidate commit: `check` on Windows and Linux; Android release and bundle; packaged archives; the libmpv pins (`desktop/app/packaging/libmpv-windows.properties`, `tools/libmpv/sources.txt`); build twice and compare what is meant to be reproducible; About shows the commit and no "modified".

## 5. Version and package checks

`./gradlew releaseInfo`; `reflux.version` in one place; derived numbers; package `dev.rsxdevelops.reflux`; not debuggable; `minSdk`/`targetSdk`; signer (real release only); third-party notices; no AI attribution in anything shipped; debug build ID separate.

## 6. Artifacts

| Artifact | Built by | Exercise |
| --- | --- | --- |
| `reflux-<v>-windows-x64.zip` | Release workflow | Fresh folder, start, play, resume; taskbar name (B2-001); update in place over Beta 2; Defender result |
| `reflux-<v>-linux-x64.tar.gz` | Linux container in the workflow | Ubuntu VM and laptop; containers (Ubuntu 22.04, 24.04, Debian 12, Fedora 41, Arch): start, libmpv hint; renderer line; desktop entry; `install-desktop-entry --remove` |
| `reflux-<v>-android.aab` | Workflow | `bundletool` universal APK on phone, tablet and Google TV emulators; upgrade from Beta 2's |
| `reflux-<v>-android.apk` (Fire TV) | Workflow | Fire TV device if connected; identity and signer; upgrade |
| `reflux-<v>-libmpv-source.tar.xz` | `tools/libmpv` | Hash equals the pin; beside the zip |
| `SHA256SUMS`, `manifest.json`, `provenance.intoto.json` | `release.py` | `release.py verify`, `--public`; `gh attestation verify` |

## 7. GitHub release (prepared, not published)

Notes from `release.py notes`; draft checks (writers only); no APK or AAB in the public release; pre-release flag; immutable once published; `publish-record` afterwards writes `release/published/0.9.0-beta.3.json`.

## 8. Website and download links

`release/published` and `release/stores.json` drive the site; nothing typed. On the candidate: `npm audit`, `npm test`, `npm run build`, `check-dist`, `check-links` (gnu.org not asked, B-098), layout screenshots looked at, roadmap check. Beta 3 texts prepared; production only through the owner's merge to `main`.

## 9. Google Play Console

Runbook `release/google-play.md`. Prepared: the AAB, en-US notes within 500 characters, artwork under `store-assets/release-0.9.0-beta.3/` validated with the LaunchFrame tooling, data-safety text unchanged or updated (PRIVACY.md). **Owner:** upload to the closed track, review, testers; first decide whether Beta 2 is still to be uploaded or skipped (OD-12). The 12-tester, 14-day clock is the owner's to read.

## 10. Amazon Appstore

Runbook `release/amazon-appstore.md`: Live App Test, Fire TV only (no tablets, Automotive or Vega OS), DRM answer as recorded, screenshots from the physical stick. **Owner:** upload, submit.

## 11. Release notes and changelog

CHANGELOG.md `Unreleased`: each user-visible fix once, in plain words, under the fixed categories; no tracker IDs; nothing claimed that is unverified. BETA-NOTES.md: highlights, known issues, what to test. Unproven platform claims are phrased as such.

## 12. Checksums and artifact inventory

Per artifact: name, size, SHA-256, commit, run ID, signer digest, what it was exercised on. Kept in VERIFICATION.md; a local archive beside `Reflux-release-archives/0.9.0-beta.2`.

## 13. Tester documentation

BETA-3-TESTING.md replaced or updated for the released build (what is under test, how to get it, what to check, how to report); BETA.md builds table, gate and known issues; install, upgrade and uninstall notes per platform; privacy unchanged.

## 14. Upgrade, rollback and recovery

- **Upgrade tests:** Beta 2 to the candidate with a populated library, several profiles and PINs, Jellyfin with two addresses, downloads, history; nothing lost; Beta 1 to the candidate where Play testers still have Beta 1.
- **Rollback:** a published version is never rebuilt or replaced; the remedy is the next number. Windows and Linux: the earlier archive; but an older build **refuses** a newer library schema (`NewerLibraryException`), so say whether the schema changed and keep a copy of the data folder before upgrading. Android: stores do not downgrade; halt the rollout, ship `beta.4`.
- **Recovery of the repository:** tags are never moved; revert commits, never rewrite; backups per VERIFICATION.md.
- **Stop conditions after release:** crash on launch, data loss, privacy fault, playback broken: halt rollout, withdraw links (owner), fix under BETA.md's triage.

## 15. Final owner approval

The readiness report asks for, separately: (1) acceptance of each open limitation and pending row; (2) the version; (3) pushes and `main`; (4) the tag and workflow; (5) publishing the GitHub pre-release; (6) Play; (7) Amazon; (8) the website; (9) the announcement. Each is done only after its own yes, and recorded with its result.

# RC 1 Part 5, Phase 3: RC 1 release execution

**Status: prepared and rehearsed (2026-12-10, [results](PHASE-3-RESULTS.md)); nothing released. Its execution moved to RC 1 Part 7, after Part 6 ([closeout](PART-5-CLOSEOUT.md)); this plan is Part 7's starting point.** Was: planned, not started. Part of [Part 5](README.md). Starts only after Phases 1 and 2 are signed off, and each outward step (the promotion commit, the push, the tag, the GitHub publication, each store action, the merge to `main`) waits for the developer's word for that step ([CLAUDE.md](../../../../../CLAUDE.md#where-the-work-stands)).

## Objective

Execute the approved release: freeze, build `1.0.0-rc.1` once from the approved commit, verify it, tag it, publish it as a GitHub pre-release, deliver it to the approved store tracks, deploy the website, verify what the public actually receives, and hand over to the release decision.

## Scope

The steps of [RELEASE.md, "Releasing a version"](../../../../release/RELEASE.md#releasing-a-version-the-unified-process-phase-4) for `1.0.0-rc.1`, following the procedure Beta 3 used ([BETA-3-RELEASE-RUNBOOK.md](../../../../history/beta-3/BETA-3-RELEASE-RUNBOOK.md)): a candidate run, then promotion of that candidate without a rebuild.

## Non-goals

Stable `1.0.0`; new fixes beyond release blockers found during this phase (a blocker found here stops the phase; see [Stop conditions](#stop-conditions)); Play production access; Vega OS.

## Prerequisites

- Phase 1 and Phase 2 signed off (DECISIONS.md).
- The release paths chosen: the Play track, the Amazon route, and how the candidate is built from the release branch (below).
- The developer available for every outward step and for the physical acceptance checks.

## How the candidate is built from `rc-1`

`release.yml` builds a candidate only from `beta-3` or `main` (its "The candidate is a version not yet released" step refuses any other branch). RC 1's work is on `rc-1`. **Decision, prepared in Phase 2:** either merge `rc-1` into `main` first (which also deploys the website to production through Vercel, so it happens only when the website is ready to go live), or approve a workflow change that also allows `rc-1` (a CI change, tested in the rehearsal before Phase 3). Phase 3 follows the chosen route; it is not decided here.

## Work breakdown

### A. Release freeze

| Check | Pass |
| --- | --- |
| Scope frozen: the commit to release named | The developer's word |
| Phase 1 and Phase 2 sign-offs | Recorded in DECISIONS.md |
| Bug dispositions | The tracker: no open blocker or critical; every open issue a known issue, an accepted limitation or deferred, by decision |
| RC 1 exit criterion 5 (the `.deb` on the laptop) and the DualSense gap | Decided by the developer ([Part 5, open decisions](README.md#open-decisions)) |
| Version references | Phase 2's audit repeated on the frozen commit: no `0.9.0-rc.N`; `reflux.version` still `0.9.0-beta.3` until B |
| Release notes and known issues | Approved text in `CHANGELOG.md`'s `Unreleased` |
| Website and store assets | Phase 2's, reviewed; any screen changed since captured again |
| Workflows | The rehearsal green on the frozen commit |
| No unapproved change | `git log` since Phase 2's sign-off reviewed |

### B. Final build

1. **Promotion commit** `release: 1.0.0-rc.1`: `reflux.version=1.0.0-rc.1` and the changelog heading `## 1.0.0-rc.1 — <date>`, nothing else ([VERSIONING.md](../../../../release/VERSIONING.md#tags-changelog-and-promotion)). Pushed on the developer's word.
2. **Hosted CI green** on it (every job, "All checks passed").
3. **Candidate run** (`release.yml`, `candidate`) on the branch chosen above. Its artifacts, by name:

| Platform | Artifact |
| --- | --- |
| Windows | `reflux-1.0.0-rc.1-windows-x64-setup.exe`, `reflux-1.0.0-rc.1-windows-x64.zip` |
| Linux | `reflux-1.0.0-rc.1-linux-x64.tar.gz`, `reflux-1.0.0-rc.1-linux-amd64.deb` |
| Android (Play) | `reflux-1.0.0-rc.1-android.aab` |
| Fire TV (Amazon) | `reflux-1.0.0-rc.1-android.apk` |
| Source and records | `reflux-1.0.0-rc.1-libmpv-source.tar.xz`, `SHA256SUMS`, `manifest.json`, `provenance.intoto.json` |

4. **For each artifact:**

| Check | Pass |
| --- | --- |
| Version | `versionName` `1.0.0-rc.1`, `versionCode` 1000061 (Android); Windows 1.0.61; Debian `1.0.0~rc.1`; About shows `1.0.0-rc.1 (<commit>)`, not "modified" |
| Build identity | `release-info.json` and `manifest.json` name the promotion commit; the commit is the frozen one plus only the promotion |
| Signing | APK and AAB signed with the upload key (`release.py verify`); package `dev.rsxdevelops.reflux`, not debuggable; desktop files unsigned by decision, with provenance |
| Dependencies | The `.deb` depends on `libmpv2`; the Windows files carry the source-built libmpv with its source archive |
| Checksums | `SHA256SUMS` matches every file, checked again after download |
| Architecture | Windows x64; Linux x86-64 / `amd64`; Android ABIs as built |
| Attestations | Verified (`gh attestation verify`) |
| Install and smoke test | Windows: the installer over Beta 3 on the physical machine (data kept) and in the clean VM; the zip. Linux: the `.deb` and the tarball in the Ubuntu VM, the tarball in the CachyOS VM. Android: the release APK is not side-loaded over a store build; smoke on the debug-signed path or after the store delivers it (D, G). Recorded by environment |

### C. GitHub release

1. Verify the candidate's outputs (B.4).
2. **Tag** `v1.0.0-rc.1` (annotated) on the promotion commit, on the developer's word; verify `git rev-parse v1.0.0-rc.1^{commit}` equals the candidate's commit.
3. **Promotion run** (`release.yml` with the tag and `candidate_run`): the candidate's own files, no rebuild; the draft and the independent verification on another OS.
4. Review the draft: notes, known issues, every artifact and record.
5. **Publish as a pre-release** (not Latest) on the developer's word. `release.py publish-record --github-release` writes `release/published/1.0.0-rc.1.json`.
6. Download every public artifact again and check it against `SHA256SUMS`.

The tag and the release are never moved, rewritten or replaced after publication. A defect found later is fixed in `1.0.0-rc.2`.

### D. Google Play

On the track chosen in Phase 2 (Open testing only if the account has production access; otherwise Closed testing - Alpha):

1. Upload the candidate's AAB (the same file as in `SHA256SUMS`); release name "1000061 (1.0.0-rc.1)"; notes from `release.py notes`.
2. Confirm countries and devices as in Phase 2.
3. Send for review; record the time.
4. When available: the testing link works; the developer installs it on a phone or tablet over Beta 3 (RC 1's mandatory check: data kept), and on a TV device or the Google TV emulator from the store if possible.

Record **uploaded**, **sent for review**, **approved** and **available** as separate states with times, in `release/google-play.md`.

### E. Amazon Appstore

On the route chosen in Phase 2 (a Live App Test version, or a submission):

1. Release Tracks, the Fire OS track: "Add upcoming version"; upload the candidate's APK; targeting Fire TV only.
2. App Setup complete; listing, images and declarations as prepared.
3. "Submit for review" on the developer's word.
4. Record the review status; when live, the developer installs from the Appstore (or Live App Testing) on the Fire TV Stick over Beta 3: data kept, launch, playback.

**Uploaded, submitted, approved and published are different states**, each recorded with its time in `release/amazon-appstore.md`.

### F. Website deployment

After the GitHub release and the store states are known:

1. Commit `release/published/1.0.0-rc.1.json` and `release/stores.json` (each store's actual state and route; `release.py`'s rules on `testing` with a tester route).
2. The site identifies RC 1 as a **release candidate, not stable**: home page messaging, downloads (only what is published), documentation links, release notes, screenshots, the video, store links; stale Beta 3 messaging removed where it no longer applies.
3. `npm test`, `npm run build`, `check-dist` (the download page matches the record), `check-links`, `check-layout --screenshots`, `check-roadmap` green.
4. Merge to `main` on the developer's word; Vercel deploys production.
5. Verify the live site on desktop and mobile with screenshots, and every download link (the file it reaches and its checksum).

### G. Post-release verification

| Check | Pass |
| --- | --- |
| GitHub release and tag | Pre-release, not Latest; the tag on the candidate commit; assets as listed |
| Artifacts | Every public file downloaded and its SHA-256 checked |
| Windows | The public installer installs over Beta 3 on the physical machine (data kept) and in the clean VM; uninstall; the zip runs |
| Linux | The public `.deb` and tarball in the Ubuntu VM, the tarball in the CachyOS VM (VM results, not physical) |
| Google Play | The release on its track and installable, or its state recorded |
| Amazon | Its review state, and installation when available |
| Website | Live, its downloads match the record, the documentation current |
| Upgrade from Beta 3 | Windows and Android physical (the developer's devices), Android TV on the emulator (RC 1 exit criterion 6) |
| Controller | The developer's controller on Windows or Fire TV (B2-009's checklist); a DualSense only if one is available |
| Records | VERIFICATION.md's section; BETA.md's builds; ROADMAP.md's status; the tracker's current status; DECISIONS.md for the release |

### Stop conditions

Stop and ask the developer when: CI or the candidate fails for a reason other than a recorded transient (B-162's kinds); any artifact check fails; the tag would land on another commit; a store refuses the binary; a blocker is found. A defect found after the tag is a Path B question ([Part 5](README.md#after-rc-1-the-release-decision)), never a rebuild of `1.0.0-rc.1`.

## Dependencies

Phase 1 and 2 sign-offs; the developer's word at each outward step; the stores' review times (not in the project's control); the candidate branch route.

## Risks

| Risk | Handling |
| --- | --- |
| A store review is slow or refuses | States recorded as they are; Phase 3 can close with "submitted, under review" stated, never "available" before it is |
| The merge to `main` deploys the site before the release exists | The site's release gating shows RC 1 only once its record is committed; merge order chosen so nothing points at a missing file |
| A rebuild slips in | Promotion uses the candidate's files only; hashes compared at every step |
| An Android build reaches a device outside the store | The release APK is not side-loaded over a store installation ([VERSIONING.md](../../../../release/VERSIONING.md#the-distribution-chain-m11)) |

## Evidence

The runs (CI, candidate, promotion) by ID; `SHA256SUMS` and the downloaded files' hashes; the tag's target; console states with times; install logs and screenshots by environment in `docs/verification/rc-1-part-5-release/`; VERIFICATION.md; Phase 3's results.

## Acceptance criteria

1. RC 1 built once, from the approved commit plus its promotion commit.
2. Final hosted CI green on that commit.
3. `v1.0.0-rc.1` on the candidate commit, verified.
4. The GitHub pre-release published, its files verified after download.
5. Windows artifacts verified (physical and VM, each said).
6. Linux artifacts verified (VM, said).
7. Google Play: the testing release available, or its eligibility blocker or review state documented.
8. Amazon: its state recorded (uploaded, submitted, approved, available, each as it is).
9. The website deployed; public download links verified.
10. Documentation complete: ROADMAP.md, RC 1's plan, BETA.md, the tracker, VERIFICATION.md, DECISIONS.md.
11. The RC 1 handover recorded.

## Exit gate

The criteria met; the developer accepts the release in their own words (recorded in DECISIONS.md, as Beta 3's was).

## Expected handover

The published state of every channel; the known issues as published; what testing RC 1 needs before the release decision; the decision itself (Path A, a stable `1.0.0` process; Path B, `1.0.0-rc.2`) left to the developer.

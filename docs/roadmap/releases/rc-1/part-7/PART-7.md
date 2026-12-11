# RC 1, Part 7: the plan

**Execution status (2026-12-11): Part 7 is closed ([closeout](PART-7-CLOSEOUT.md)).** Phases 7.0 to 7.4 are done; the go/no-go, CONDITIONAL GO, is historical; 7.5 was prepared and not executed, and release publication moves to [Part 9](../part-9/PART-9.md) after [Part 8](../part-8/PART-8.md). The plan below is as written before they ran; where a result differs (the candidate `.deb`'s lifecycle was blocked, so its static checks moved to 7.2 and its lifecycle became a condition), the results documents say so.

Part 7 takes `1.0.0-rc.1` from a prepared, rehearsed candidate to a published release candidate, and verifies what was published. It is split into six phases. The first five end in a report; only the sixth publishes anything, and only on the developer's explicit approval for each action. Index and status: [README.md](README.md).

## Objective

`1.0.0-rc.1` built once from one approved commit, verified, published as a GitHub pre-release and delivered to the approved store tracks, the website updated, and every published file checked after publication. Every known issue carries an evidence-based disposition. RC 1 is a genuine candidate for `1.0.0` (DECISIONS.md, 2026-12-10): it is not published with a known major or release-blocking defect.

## Versions

| Version | Where it comes from | State |
| --- | --- | --- |
| `0.9.0-beta.3` | `gradle.properties` (`reflux.version`); tag `v0.9.0-beta.3` on `7113a04`, versionCode 90033 | Current, until the promotion commit |
| `1.0.0-rc.1` | The promotion commit `release: 1.0.0-rc.1` (version and changelog heading only), tag `v1.0.0-rc.1` | Planned. Expected identities, from Part 5's local rehearsal: versionCode 1000061, Windows 1.0.61, Debian `1.0.0~rc.1`; Phase 7.2 confirms them from the build, not from this table |
| `1.0.0` | Built from the final `rc.N` commit with only the version changed ([VERSIONING.md](../../../../release/VERSIONING.md)) | A separate process and approval after RC 1's testing; not Part 7's |
| `0.9.0-beta.x` | Betas keep their versions | Unchanged |

## Phases

### Phase 7.0: Windows environment and release baseline

**Purpose.** Establish the Windows workstation as the control environment and verify the repository, CI, release automation and the VMs.

**Scope.** Windows and tool inventory; authentication (without reading or recording any secret); repository and branch baseline; CI and rehearsal on Part 6's commits; the release workflows read and mapped; VM discovery and one safe access check; Part 7's documents; the first risk and dependency register.

**Exit criteria.** Windows documented; repository verified; CI checked; release automation understood; VMs identified; Part 7 documented; no publication action.

**Plan and record:** [PHASE-0-BASELINE.md](PHASE-0-BASELINE.md), [PHASE-0-RESULTS.md](PHASE-0-RESULTS.md).

### Phase 7.1: Final qualification and release blockers

**Purpose.** Complete the release-critical qualification that remains, and give every outstanding defect an evidence-based disposition.

**Scope.**
- **The candidate `.deb`'s lifecycle in `Reflux-QA-Ubuntu-26.04`** (Part 6's prerequisite 2): fresh install, launch and desktop integration (menu entry, icon, window class), upgrade from Beta 3's data, removal, purge, reinstallation; package ownership of files under `/opt/reflux`; user data left in place by removal and by purge, as [RELEASE.md](../../../../release/RELEASE.md) states ("neither `apt remove` nor `apt purge` touches `~/.local/share/reflux`"). Built as a qualification build carrying `1.0.0-rc.1` in a scratch worktree, as Parts 5 and 6 did, or from the candidate if 7.2 has run; which one is recorded.
- **B-161:** its disposition. Part 6 did not reproduce it (0 to 4 drops against 60 and 89) while NVIDIA's libraries and kernel module differed. The only run that can change that is on the physical laptop's Ubuntu, after a boot in which they match, on the HDMI screen. A Windows VM cannot establish that condition. Optional by Part 6's report; whether to run it is the developer's.
- **B-165:** its disposition. Not reproduced on physical Ubuntu (one 21.3 ms gap in 33 plays; standalone `mpv` worse on the 5.1 AC-3 film). Its original condition, the CachyOS VM, was never re-run. Phase 7.1 may re-run it in `Reflux-QA-CachyOS` with the same continuity measure, or record it as unqualified. It is never closed on clean logs alone.
- **B-159 and B-168:** their evidence kept as Part 6 recorded it; no repetition without a reason.
- **The other limitations,** each dispositioned again or carried explicitly: Plex playback (blocked: no account; a Plex server cannot be confined to loopback); VM suspend and resume; NVIDIA rendering; other Intel generations; physical KDE and CachyOS; the sound card's own timing; the 1280 × 800 window tests; `PlayerChromeResizeTest` under desktop pointer permissions.
- **B-169** (phone Search with the mini-player open): checked on the physical phone if it is attached, as Part 5 deferred.
- **Release-risk register** brought to its final form ([RISK-REGISTER.md](RISK-REGISTER.md)).

**Environments.** The Ubuntu and CachyOS QA VMs on this Windows host (VM results, said as such); hosted CI; containers if Docker Desktop is started. A VM never stands for a physical GPU, display path or sound card.

**Exit criteria.** The package lifecycle done or explicitly blocked with its reason; every outstanding issue with an accurate disposition; release blockers named; limitations documented; nothing hidden or silently downgraded.

### Phase 7.2: Candidate build and artifact verification

**Purpose.** Produce and verify the candidate's artifacts, tied to one exact source commit.

**Scope.**
1. Source: `rc-1`, clean, pushed, CI and rehearsal green; the commit to release frozen and named.
2. Version consistency: Part 5's [version audit](../../../../verification/rc-1-part-5-release/VERSION-AUDIT.md) repeated on the frozen commit.
3. **Promotion commit** `release: 1.0.0-rc.1` (`reflux.version` and the changelog heading only), pushed to `rc-1` **on the developer's word**; CI and rehearsal green on it.
4. **Candidate run**: `release.yml` dispatched on `rc-1` with `candidate: true`, **on the developer's word** (it signs with the upload key). No tag, no draft ([trigger map](RELEASE-TRIGGER-MAP.md)).
5. Every artifact inspected: names, versions (versionName, versionCode, Windows file version, Debian version, About's version and commit), signing (`release.py verify`, upload-key certificate), package metadata (`.deb` control data, `Depends: libmpv2`), architecture, `SHA256SUMS`, `manifest.json`, attestations (`gh attestation verify`).
6. Smoke tests: the Windows installer and zip (the clean Windows VM and the developer's machine, each said), the `.deb` and tarball in the Ubuntu VM, the tarball in the CachyOS VM. Android packages are not side-loaded over store installations.
7. Provenance recorded: run IDs, commit, hashes.

Artifact names and the set of platforms are read from the build, not assumed. Part 5's rehearsal produced, for reference: the Android APK and AAB, the Windows zip and installer, the libmpv source archive; the Linux tarball and `.deb` come from the workflow's Linux job.

**Exit criteria.** Exact commit identified; artifacts built and inspected; checksums recorded; smoke tests passed; rehearsal passed.

### Phase 7.3: Distribution and store readiness

**Purpose.** Prepare every channel and the public material, publishing nothing.

**Scope.**
- **GitHub:** release title, notes, known issues, install instructions (`release.py notes` from `CHANGELOG.md`), assets and checksums. A draft is created only by the release workflow given an existing tag ([trigger map](RELEASE-TRIGGER-MAP.md)); since the tag is a 7.5 step, a draft before 7.5 is not possible without it. Notes are reviewed as rendered text instead.
- **Google Play:** the production-access application's outcome (applied for 2026-12-10, under review at Part 5's close); tracks, version codes, managed publishing; RC 1's notes; package and signing requirements. The track is the developer's decision (Open testing only with production access; otherwise Closed testing, as the betas). No upload.
- **Amazon Appstore:** Live App Test 1's state; Beta 3's test; the Fire TV build's targeting; fresh RC 1 screenshots from the physical Fire TV Stick once the candidate exists; upcoming-version metadata. Live App Testing and a Release Tracks submission are kept distinct. No upload.
- **Website:** the Vercel preview of `rc-1` audited (versions, download links and checksums against the record, known issues, release notes, layout at every size, browser console); the mobile LCP above 2.5 s (Part 5) revisited. No production deployment.

**Exit criteria.** Materials prepared; store readiness assessed; preview verified; every publication action still gated.

### Phase 7.4: Final go/no-go review

**Purpose.** Decide, on evidence, whether the candidate is a credible release candidate for `1.0.0`.

**Scope.** CI and rehearsal evidence; commit and artifact provenance; every platform; bug dispositions; blockers; accepted limitations; security and privacy (statistics off, no third-party SDK, nothing sent before opt-in, secrets); the channels' readiness; documentation consistency (tracker, roadmap, VERIFICATION.md, DECISIONS.md).

**Verdict:** GO, CONDITIONAL GO or NO-GO, in a formal readiness report. **A GO does not authorise publication.**

**Exit criteria.** The report complete and evidence-backed; blockers and accepted limitations listed; the developer has the decision.

### Phase 7.5: Release execution, on the developer's approval

**Purpose.** Release RC 1, once the developer approves it.

**Possible scope, each step on its own approval:** the annotated tag `v1.0.0-rc.1` on the candidate's commit; the promotion run (`release.yml` with the tag and `candidate_run`: the candidate's own files, no rebuild); the draft reviewed; the pre-release published (not Latest); the publication record; the Google Play upload and release on the chosen track; the Amazon upload and submission on the chosen route; the merge to `main` that deploys the website; public downloads and checksums verified; an announcement if the developer approves one; Part 7's closeout.

**Nothing in Phases 7.0 to 7.4 grants permission for any of this.** Store states (uploaded, sent for review, approved, available) are recorded separately with their times.

## Rules for every phase

1. Work stays on `rc-1`. Pushes to `origin/rc-1` only as a phase's brief authorises; never a force-push; no merge to `main` before 7.5 (a merge to `main` deploys the website to production).
2. No tag, release, draft, workflow dispatch, store upload or production deployment outside 7.5, except the candidate dispatch of 7.2 on the developer's word.
3. The version changes only in the promotion commit, on the developer's word ([VERSIONING.md](../../../../release/VERSIONING.md)).
4. The fix-only freeze holds ([RC 1](../README.md#scope-lifecycle-and-the-fix-only-freeze)). A fix found necessary is a tracker entry with tests, and the developer's approval.
5. Evidence kinds are kept apart: automated, emulator, VM, container, physical off-screen, physical on screen. A VM result is never called physical ([AGENTS.md](../../../../../AGENTS.md#evidence-and-status), [CLAUDE.md](../../../../../CLAUDE.md#testing-environment)).
6. Never drive the developer's desktop or devices while they are in use; VMs run headless with audio off; no VM snapshots are taken or restored without the developer's decision.
7. No secret, password, key, device serial or network address is written into a file or printed.
8. Results use the status words PASS, FAIL, BLOCKED, NOT STARTED, IN PROGRESS and NOT APPLICABLE; issues keep the [tracker's](../../../../BETA-BUG-TRACKER.md) states.
9. Tracker, roadmap, VERIFICATION.md and DECISIONS.md agree at each phase's exit.

## Open decisions

| Decision | Needed by |
| --- | --- |
| How the Ubuntu VM is brought to a clean state for the `.deb`'s fresh install: purge Part 5's `1.0.0~rc.1` in place, or restore the snapshot "before-part5-phase1" ([results](PHASE-0-RESULTS.md#6-vm-availability)) | Phase 7.1 |
| How `sudo` is given in the Ubuntu VM for `dpkg` (the developer types it in the VM's console, or a temporary rule the developer approves); it is never written into a file | Phase 7.1 |
| Whether B-161 is re-run on the physical laptop's Ubuntu (needs the host rebooted into Ubuntu by the developer) | Phase 7.1 |
| Whether B-165's original condition is re-run in the CachyOS VM | Phase 7.1 |
| The candidate's route: the `rc-1` candidate rule (`545f0b9`) or a merge to `main` first | Phase 7.2 |
| The promotion commit and the candidate run (upload key) | Phase 7.2 |
| The Google Play track, after Google answers the production-access application | Phase 7.3 |
| The Amazon route: a Live App Test upcoming version, or a Release Tracks submission | Phase 7.3 |
| The website direction and the product video (Part 5, still open) | Phase 7.3 |
| The DualSense gap; RC 1 exit criterion 5 on the laptop (Part 5, still open) | Phase 7.4 |
| Release itself, and each step of 7.5 | Phase 7.5 |
| After RC 1: Path A (stable `1.0.0` process) or Path B (`1.0.0-rc.2`) | After 7.5 |

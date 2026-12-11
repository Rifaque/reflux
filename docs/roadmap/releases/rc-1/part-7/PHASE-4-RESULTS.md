# RC 1 Part 7, Phase 7.4: go/no-go review (2026-12-11)

> **Historical (2026-12-11).** This CONDITIONAL GO assessed the Part 7 candidate and the platforms RC 1 then had. It is **not current approval for any release**: release publication was postponed until after Parts 8 and 9, and Part 9 produces its own go/no-go ([closeout](PART-7-CLOSEOUT.md#4-why-the-conditional-gono-go-no-longer-stands)).


The formal readiness review of `1.0.0-rc.1`, from the evidence of Phases 7.0 to 7.3 and Parts 5 and 6. Plan: [PART-7.md](PART-7.md#phase-74-final-gono-go-review). **A GO or CONDITIONAL GO is a recommendation to the developer. It is not permission to publish:** that is [Phase 7.5's](PHASE-5-HANDOFF.md), on a separate word.

## 1. Verdict: CONDITIONAL GO

**`1.0.0-rc.1` is a credible release candidate for `1.0.0`, technically ready, subject to the conditions in section 2.** No release blocker is known. The candidate was built once, from one commit, signed with the upload key, attested and independently checked; hosted CI and the rehearsal are green on its commit. What stops this being an unconditional GO is evidence that could not be gathered in this run, not a known defect:

- the `.deb`'s `dpkg` lifecycle has not been run (no root);
- no Android phone, tablet, Fire TV or Google TV device was available, so nothing of the candidate has run on a device, and the upgrade from Beta 3 has not been exercised on any platform with the candidate;
- Google Play production access is still pending, so the intended channel (Open testing) does not yet exist.

If the developer will not accept any of these, the verdict for that part is NO-GO until it is met; the rest of the candidate is unaffected.

## 2. Conditions

| # | Condition | Why | Who and when |
| --- | --- | --- | --- |
| C1 | **Run `tools/qa/deb-lifecycle.sh` in the Ubuntu VM** and record a PASS (install, upgrade, removal, purge, reinstall, launch, data kept) | The `.deb` is RC 1's Linux installer and its lifecycle is unrun on this build ([PHASE-1-RESULTS.md](PHASE-1-RESULTS.md#2-the-deb-lifecycle-blocked)). Static checks, the apt simulation and Part 5's run on an earlier build stand, nothing more | The developer, a few minutes with `sudo`, before 7.5 publishes the Linux files. Alternatively the developer accepts publishing the `.deb` without it, in writing |
| C2 | **Physical acceptance of the upgrade from Beta 3** with the candidate: Windows (the installer over the developer's Beta 3, data kept) and Android (the AAB's build from the store track over the Beta 3 build, data kept), as RC 1's exit criteria 6 and 7 require | None of it has run with the candidate (installer not run on this machine by design; no device) | The developer, at or just after 7.5's store steps, on their own devices |
| C3 | **Fire TV captures and acceptance** from the physical stick before the Amazon upload | The only captures are Beta 3's; no device was attached | The developer |
| C4 | **Google Play production access approved** and Open testing offering a release | The intended track does not exist until then | Google |
| C5 | The developer's decisions: the Amazon route (Live App Test upcoming version or Release Tracks); the DualSense gap; RC 1's exit criterion 5 on the laptop; accepting B-161, B-165 and B-169 as known issues (below) | They are the developer's | Before 7.5 |
| C6 | Tag and promote before **2026-12-24T20:47:54Z**, or build a new candidate | The candidate's files expire | Phase 7.5 |

Recommended, not conditions: the physical retests of B-161 (on the laptop's Ubuntu) and B-165 (by ear in the CachyOS VM), whose procedures are in [PHASE-1-RESULTS.md](PHASE-1-RESULTS.md).

## 3. Source and build integrity

| Check | Result |
| --- | --- |
| Source commit | `77f4aac703545b5b2e00701416171838bb01cabb`, `rc-1`, pushed; the tree was clean at the dispatch |
| Version | `1.0.0-rc.1` in the one declaration; every derived value read from the built files ([PHASE-2-RESULTS.md](PHASE-2-RESULTS.md#4-version-audit)) |
| CI on the commit | **PASS**: run 48630191839, 19 of 19 jobs |
| Release rehearsal | **PASS**: run 48630192178, on attempt 2 (attempt 1: Maven Central HTTP 429, an external rate limit) |
| Candidate | **PASS**: run 48641121371, on attempt 2 (the same 429 on attempt 1). One dispatch, `candidate: true`; no tag, draft or release |
| Signing | **PASS**: APK and AAB carry the upload key's certificate (`288c3810…`), equal to the repository variable and to Beta 3's; Windows and Linux files unsigned by decision, with provenance |
| Provenance | **PASS**: all 7 package files attested against this repository, the `release.yml` workflow and the commit |
| Checksums | **PASS**: `SHA256SUMS` verified, and every file hashed independently after download |
| Source changes since Part 6 | Release notes and tooling only; website test; changelog. **No application code changed**; B-159's and B-168's fixes are as Part 6 verified them |
| Uncommitted changes affecting the candidate | None |

## 4. Issues and limitations

Severity is the tracker's. "Known issue" means listed in the release notes with its workaround; it is not an accepted limitation until the developer says so (C5). Nothing was lowered in severity or closed in this run.

| ID | Severity | Disposition | Evidence | Supported configuration affected | Core workflow | Blocks RC 1 | Follow-up |
| --- | --- | --- | --- | --- | --- | --- | --- |
| B-159 Intel dashes | High | **Verified fixed** (physical, on screen, Arrow Lake) | Part 6: 0 of 70 plays; 10 of 10 without the fix | Linux on Intel graphics; fix verified on one Intel generation | Playback | No | Other Intel generations unverified; about a third of a core more at 2160p; one unexplained 714-frame burst (not repeated). Listed in the changelog as fixed |
| B-168 KDE maximise | Not set | **Verified fixed** in KWin 6.6.7 nested on the physical laptop | Part 6 | Linux KDE on Wayland | Windowing | No | Not physical KDE, not Plasma 6.8.4 |
| B-161 4K HDMI full-screen drops | Medium | **Open; not reproduced** (0 to 4 drops in four runs; Part 3: 60 and 89); not fixed; cause unknown | Parts 3 and 6; [procedure](PHASE-1-RESULTS.md#3-b-161-nvidia-driven-4k-hdmi-full-screen) | Linux, Intel drawing with NVIDIA scanning out a 4K screen at 143.85 Hz, one machine | Playback (about 1 % of frames, no stall) | **No**, on the evidence | Physical retest after the laptop's reboot; **known issue** in the notes |
| B-165 sound breaking up | Not set | **Open; not reproduced on physical Ubuntu**; the CachyOS VM condition not re-run | Parts 5 and 6; [procedure](PHASE-1-RESULTS.md#4-b-165-sound-breaking-up) | Seen in a VirtualBox guest only | Playback sound | **No**, on the evidence, with the caveat that it was heard by a person | A by-ear retest in the VM; **known issue** in the notes. If Reflux alone breaks up there, it is a Linux question for the developer |
| B-169 phone Search with the mini-player | Not set | **Open, Not Started** | Emulator, 2 of 2 | Android phone | Search (with the mini-player open) | No (workaround: close the mini-player or press Back) | Check on a physical phone; **known issue** in the notes (added in this run) |
| B-061 Windows Skia crash | — | Accepted by the developer, option A (2026-12-04) | One occurrence, never reproduced | Windows | — | No | Listed |
| The 60 fps film on a 60 Hz display (B-164) | — | Not Reproduced beyond the refresh rate's minimum | Part 4 | Windows | — | No | Listed |
| DualSense controllers | — | A known gap (no device) | Part 4 | All | Input | No, if the developer accepts it (C5) | Listed |
| Plex playback | — | **BLOCKED** (no account; cannot be confined to loopback) | Part 6 | All | Sources | No: no Plex code changed in RC 1 since Part 5; unit tests run in CI | Limitation |
| VM suspend and resume | — | **BLOCKED / NOT RUN** | Part 6, 7.1 | Linux VMs | — | No | Limitation |
| NVIDIA rendering; other Intel generations; AMD; physical KDE and CachyOS; a sound card's timing | — | **NOT RUN** | Part 6 | Linux | Playback | No (the NVIDIA path is unchanged since Beta 3) | Limitations, none called passed |
| `.deb` lifecycle | — | **BLOCKED** | 7.1 | Linux Ubuntu 26.04 | Installation | **Condition C1**, not a blocker | The developer runs the script |
| Candidate on Android and Fire TV devices; upgrade from Beta 3 | — | **NOT RUN** | 7.2, 7.3 | Android, Fire TV, Windows | Install, upgrade | **Conditions C2, C3** | The developer's devices |
| Windows installer on a clean machine | — | **NOT RUN** here | 7.2 | Windows | Install | Part 4 and the hosted lifecycle check cover the build; C2 covers the developer's upgrade | The Windows VM or the developer's machine |

**No new defect was found in 7.1 to 7.4** (the failures met were the 429s and one website test that had assumed an `Unreleased` heading, fixed in `aa28d18`). **Release blockers: none.**

## 5. Security and privacy

- **Secrets:** the secret scan passed in CI on the candidate commit; the signing key lives only in GitHub secrets and was not read or printed; no credential was written into any file in this run.
- **Defaults** that are acceptance criteria (haptics off, controller rumble off, statistics off, nothing sent before an informed opt-in): this run changed no application code, and Part 6's two fixes (Intel's frame layout, KWin's resizes) do not touch them.
- **The Android package** requests: `INTERNET`, `VIBRATE`, `USE_BIOMETRIC`, `READ_MEDIA_VIDEO`, `READ_EXTERNAL_STORAGE` (to API 32), `WRITE_EPG_DATA` (Android TV), `ACCESS_NETWORK_STATE`, `WAKE_LOCK`. It is not debuggable, has no backup, and targets SDK 36. It was not compared permission by permission with Beta 3's file (the store build was not available).
- **Distribution:** Windows and Linux files are unsigned by the developer's decision, with SHA-256, attestation and the release page saying so.
- **Metadata:** the production Trakt Client ID is a repository variable (the manifest says "client id supplied"), not a secret.

## 6. Channels

| Channel | Ready | Detail |
| --- | --- | --- |
| GitHub | Yes | Notes rendered and read; seven package files and three records attested; no tag or draft ([PHASE-3-RESULTS.md](PHASE-3-RESULTS.md#2-github)) |
| Google Play | AAB ready; **track not yet available** | Production access PENDING; Open testing unavailable; managed publishing on; versionCode 1000061 |
| Amazon | APK ready; **captures missing** | Live App Test 1 runs Beta 3; no upcoming version; App Setup "Incomplete" |
| Website | Yes | Preview shows Beta 3 as current and RC 1 only as next; with the record it shows RC 1 correctly (dry run); production untouched |

## 7. Documentation consistency

The tracker, VERIFICATION.md, DECISIONS.md, ROADMAP.md, RC 1's plan and Part 7's documents were updated together; `git diff --check`, the link check and the website checks pass ([PHASE-2-RESULTS.md](PHASE-2-RESULTS.md#3-source-and-ci)). The one thing Phase 7.0's plan said that changed: the candidate `.deb` could not be tested in 7.1 before the candidate existed, so its static checks are in 7.2 and its lifecycle is a condition.

## 8. What the developer receives

- **The decision to release** (and each step of it): [PHASE-5-HANDOFF.md](PHASE-5-HANDOFF.md).
- **Conditions C1 to C6**, above; C1 and C5 are the ones that need the developer before anything is published.
- **The recommendation:** accept B-161, B-165 and B-169 as listed known issues, run C1, and when Google approves production access, release RC 1 to Open testing following the handoff.

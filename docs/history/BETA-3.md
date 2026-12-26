# Beta 3 (`0.9.0-beta.3`): the historical record

**Historical.** The work from Beta 2's release to Beta 3's qualification, 2026-11-22 to 2026-12-02: the CachyOS and Ubuntu audits, the Beta 3 remediation programme, the release, the audit after it and the qualification decision. It is not a current plan. Current status is [ROADMAP.md](../ROADMAP.md).

It replaces the Beta 3 programme folder (plans, specifications, reviews, closeouts, registers, checklists, runbook, audit and decision), the CachyOS handover and Ubuntu transition procedure, the Ubuntu validation and integration reports and the testing handoff. The originals are in Git at `37ce4450`. The measurements and scripts of Phase 1 are kept in [beta-3/phase1-evidence/](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/history/beta-3/phase1-evidence). Each issue's current state is the [tracker](../BETA-BUG-TRACKER.md), which outranks this file; each run is in [VERIFICATION.md](../verification/VERIFICATION.md).

## Contents

[Scope](#scope) · [Timeline](#timeline) · [Linux: CachyOS and Ubuntu](#linux-cachyos-and-ubuntu) · [Programme](#the-programme) · [Personal issues](#personal-issues) · [Decisions](#decisions) · [Release](#release) · [Final audit](#final-audit) · [Qualification](#qualification-decision) · [Verification matrix](#verification-matrix) · [Store status](#store-status) · [Limitations](#known-limitations) · [Follow-up](#follow-up-and-checklists) · [Lessons](#lessons-still-in-force)

## Scope

Finish Beta 3 by resolving the known bugs systematically and validating the result: the developer's 19 personal issues (B2-001 to B2-019), 36 related tracker issues, and end-to-end release readiness. It also shipped F-P1 (with B-091), B-085 (keyboard), B-086 (PIN pad), F-006 (controller rumble off until turned on), F-007 (menu sounds), F-008 (motion between pages), and the Linux integrated renderer (B-084).

Out of scope: B-056, F-003, B-027, B-038, B-040, F-005, F-004 beyond the validated off state, B-022, B-041, and any refactoring or upgrade no issue required.

## Timeline

| Date | What |
| --- | --- |
| 2026-11-25 | CachyOS final audit closed; the laptop's drive was to be wiped |
| 2026-11-26 | Ubuntu 26.04.1 validation; CachyOS work integrated into `beta-3` |
| 2026-11-27 | Attribution trailers removed from `main` and `beta-3` ([commit map](verification/COMMIT-MAP-2026-11-27.md)); development paused for testing |
| 2026-11-29 | Freeze lifted; Phase 0 (planning) and Phase 1 (reliability, connectivity, playback, data integrity) |
| 2026-11-30 to 12-01 | Phase 2 (controller, keyboard, focus, navigation, accessibility) complete 2026-12-01 |
| 2026-11-30 to 12-02 | Phase 3 (visual quality, performance, desktop integration, test reliability), accepted 2026-12-02 |
| 2026-12-02 | Phase 4: candidate, release, audit, qualification |
| 2026-12-03 | Seven commit messages on `beta-3` reworded ([commit map](verification/COMMIT-MAP-2026-12-03.md)); the programme archived |

## Linux: CachyOS and Ubuntu

**The CachyOS laptop** was the only physical Linux desktop Reflux had been developed and verified on. Read on 2026-11-25: CachyOS rolling, kernel 7.3.5, Hyprland 0.57.2 (Wayland, Reflux through XWayland), Noctalia 5.6.0, Dolphin; a 2560 x 1600 panel at scale 1.6 and a 2560 x 1440 monitor at 1.25; Intel Arrow Lake graphics and an NVIDIA RTX 5060; Mesa 26.3.1, intel-media-driver 26.3.5, libva 2.24.1; mpv 0.42.0, FFmpeg 9.1, PipeWire 1.6.11; Skiko drew with OpenGL on the Intel GPU, decoding `vaapi-copy`. Its audit record is [CACHYOS-FINAL-AUDIT-LEDGER.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md).

**The Linux player as it stood** (still the design): the integrated picture (`linux-mpv-gl-integrated`, B-084) renders libmpv into a texture in Skiko's OpenGL context, so picture and controls are one window; the fallback (`linux-x11-shape-fallback`) is a shaped native X window, used where Skiko does not draw with OpenGL. The log names which was used (`Video renderer: …`). Optional variables: `REFLUX_NATIVE_VIDEO_WINDOW=1` (force the fallback), `REFLUX_RENDER_HWDEC`, `REFLUX_SCALE`, `REFLUX_STARTUP_TRACE`.

**Ubuntu validation (2026-11-26),** on the physical laptop (Ubuntu 26.04.1, GNOME 50.1 on Wayland, NVIDIA 595.99.02, Mesa 26.0.8), code `406382b`:

| Area | Result |
| --- | --- |
| Environment, libmpv 0.41 | Pass |
| Unit check | Pass: 1,639 tests, 0 failed |
| Window suite | Pass on Xvfb in CI's environment; fail on Xvfb with GNOME's environment and on the real desktop (test assumptions and one unexplained Xvfb stall); playback tests passed |
| Integrated renderer, formats (H.264, HEVC 8 and 10 bit, 4K HEVC, VP9, AV1; MKV, MP4, WebM; AAC, AC-3, E-AC-3 5.1, Opus), transport, fullscreen, mini-player, PipeWire, shutdown (8 of 8), desktop entry | Pass |
| Hardware decoding on the drawing GPU | Fail: B-104, decodes on the NVIDIA GPU |
| Fallback renderer, zero-copy VA-API | Pass |
| Not tested | Software decoding, rounded clipping by eye, audio device change, keyring sign-in |

Recommendation then: ready with documented limitations. The acceptance procedure that came out of it is [LINUX-PLAYBACK-ACCEPTANCE.md](../verification/LINUX-PLAYBACK-ACCEPTANCE.md). A "major playback blocker" was defined as no picture, no sound, a crash, a hang, or a player that cannot be closed, on the default path for a common format.

**Integration (2026-11-26):** the Linux work was already in `beta-3`'s history; one merge (`8eaf79c`) of `76b526a`. A Windows CI failure was a file-watcher test race (B-105), reproduced under load and fixed in the test only.

## The programme

Five steps per issue, in order and never merged: research; solution selection; implementation; acceptance testing; regression and closure. No phase started itself. Each phase had a plan, a specification and an independent review.

| Phase | Content | Status at close | Evidence |
| --- | --- | --- | --- |
| 0 | Preparation | Complete 2026-11-29 (`6c3667f`) | |
| 1 | Group A, 8 issues | Complete, rows needing the developer's devices carried | Independent review; every finding answered; no Critical, High or Medium left in the code |
| 2 | Group B, 7 issues, plus F-006 to F-008 | Complete 2026-12-01 | Full check on `662efc7`: 1,799 tests, 0 failed, 41 skipped; CI 46588997085 green on attempt 2 (first: github.com 503); 618 of 618 UI tests executed |
| 3 | Group C, 4 issues | Accepted 2026-12-02 with named limits | CI 46751806646 green; 1,846 tests, 0 failed (`8a41dcb`) |
| 4 | Release readiness | Released 2026-12-02 | Candidate run 46826961179 |

CI changes during the programme: UI tests moved into a dedicated sharded job (four shards for Linux and for Windows, no time limit raised, OD-20); the link check retries github.com's transient failures (OD-21).

Container and VM notes worth keeping: the Android emulator crashed in SwiftShader's generated code seven times and once in the NVIDIA driver; the Ubuntu VM froze with soft lockups up to 477 s, voiding 26 runs. Neither was Reflux.

## Personal issues

Final states are the [tracker's index](../BETA-BUG-TRACKER.md#personal-issues-b2-001-to-b2-019) (later than this programme: B2-013 and B2-014 were resolved on 2026-12-07; Linux items were accepted in the Ubuntu VM on 2026-12-04). "Phase" records below are what Beta 3's programme found. At Beta 3's qualification, 0 were accepted, rejected or deferred.

### B2-001

Windows taskbar showed the long marketing description instead of "Reflux". Fixed in Phase 3; on a folder never run before, the taskbar read "Reflux - 1 running window" (physical Windows 11, UI Automation). The developer's look was pending.

### B2-002

Ubuntu VirtualBox audio unreliable. Not reproduced in Phase 1. Cause found later (RC 1 Part 1): a playback started with the sound server down did not start (libmpv opened `sndio`); fixed in `935c4d4` with `ao=pipewire,pulse,alsa` (B-108, B-131), verified in the VM. An outage during playback still freezes the picture until the server returns.

### B2-003

CachyOS: blurry video and controls in a detached translucent layer. Fixed in source before Phase 1 by the integrated renderer (B-084); verified in a VM. Hyprland cannot be reached again.

### B2-004

Jellyfin Continue Watching did not synchronise across devices. Fixed: a source can say what was watched last and where one path stands, and Reflux asks at each availability check and before resuming (`201af48`); a source that keeps no position early is told so (`keepsPositionsFrom`, 5 % for Jellyfin, `c8367ae`). Live servers, two emulators and independent review; two physical devices pending. A server slower than 1.5 s is not heard before Play (R8, accepted).

### B2-005

Ubuntu mini-player video did not clip to rounded corners. Fixed in `405f139` (B-100): the corners are cut from the surface's X shape; measured in a container, WSL2 and the VM.

### B2-006

Ubuntu player tooltips behind the video, on the fallback renderer only: the label did not report its area to the shape. Fixed in `405f139`.

### B2-007

Windows mini-player corners clipped inconsistently while scrolling: the holder behind the native picture painted one fixed colour while the dock was glass. Fixed in Phase 3; measured at 100, 125 and 150 % (224 looks, worst 0 at 100 %).

### B2-008

SQLite snapshot write conflicts during refresh: transactions began deferred, so one that read before writing lost its snapshot. Reproduced (258 of 1,132 operations failed); fixed in `167b96c` (write transactions begin immediately, wait up to 15 s): 0 failures in 3 runs and 1,000 scan cycles. Android emulator stress and independent review; devices pending.

### B2-009

Controller Sources/Menu button toggling the sidebar. Fixed before the programme; the developer decided that rails and televisions keep opening Sources (OD-3).

### B2-010

Quick View took 5 to 6 s for large series. Measured with a generated show of 171 episodes on the Pad 7 and Fire TV Stick 4K Plus (cold 815 ms, warm 239 ms on Fire TV); no change needed beyond the earlier work.

### B2-011

Linux dock icon and branding inconsistent. Verified in the Ubuntu VM: Reflux's icon, one grouped window.

### B2-012

Android playback tiny with black on four sides. Blocked on the film and phone (with B-088); a separate Android shape fault was found and fixed. Later Not Reproduced.

### B2-013

Complete Xbox-style keyboard redesign. Fixed in source in Phase 2 (`3ff8f6c`, `8e60318`): an Xbox keyboard's order, buttons on the keys, Down goes to the key beneath. Resolved 2026-12-07 after measurement.

### B2-014

Compact PIN keypad. Fixed in source in Phase 2; measured 2026-12-04 with one gap fixed (B-134, the pad covering the field on a television). Resolved 2026-12-07.

### B2-015

Desktop trackpad momentum. Deferred by specification: no change without a physical recording of the events. Compose 1.12.1 has both wheel and trackpad scrolling logic.

### B2-016

Jellyfin reported disconnected at startup: last session's "unavailable" shown as today's, availability changes not announced, one slow first attempt not retried, a throwing check ending the watch. Fixed in `b5b25cc`; a real outage is still reported in bounded time.

### B2-017

Controller scrolling cut off card labels (126 of 267 focused cards were not whole). Fixed in `b57c0fc`, `8e60318`: the whole card is brought into view.

### B2-018

Home could not reliably receive focus from the sidebar: the wait was counted in frames, so it was shorter on faster displays. Fixed in `b57c0fc`, `8e60318`, `6b3629b`.

### B2-019

Continue Watching thumbnail scaled apart from its words. Fixed in `b57c0fc`: one card, one focus ring, one lift.

## Decisions

Decisions are in [DECISIONS.md](../decisions/DECISIONS.md). The programme's numbered ones (OD-1 to OD-21): the freeze lifted (OD-1); a second launch brings the first window forward (OD-2); rails and televisions open Sources (OD-3); Linux acceptance later settled by the VM rule (OD-5); phase pushes approved one at a time (OD-8); the whole of Group A in Phase 1 (OD-15); the UI tests sharded (OD-20). Still open or accepted-as-limit ones are carried in the [tracker](../BETA-BUG-TRACKER.md#open-decisions-carried-from-beta-3): OD-6, OD-9, OD-13, OD-16 (B-061, later accepted), OD-18, OD-19.

## Release

| Item | Value |
| --- | --- |
| Version | `0.9.0-beta.3`, versionCode 90033, package `dev.rsxdevelops.reflux`, targetSdk 36, Windows 0.9.33, Linux `0.9.0~beta.3` |
| Commit and tag | `7113a046decb23af0d177d244e8c6d77b7ec9f1d`; annotated `v0.9.0-beta.3` (tag object `49eb2f0`) on it on GitHub. In rewritten clones the tag points elsewhere |
| Candidate CI and release | CI 46826944804 (18 of 18); release run 46826961179 (superseding candidate 46813608139, built before B-119) |
| Promotion | 46856456836: no rebuild, draft verified independently |
| Publication | Pre-release 2026-12-02 10:13:47 UTC; record `release/published/0.9.0-beta.3.json` (`4d795de`) |
| Signing | APK signer `288c3810…3b1370`, the same key as Beta 2 |
| Google Play | Approved and published 2026-12-02 15:43 IST, Closed testing - Alpha, 178 countries, "Reflux Beta" (12 users) |
| Amazon | Live App Test 1, APK 90033, Fire TV only (86 devices), live about 15:48 IST |
| Store assets | `store-assets/release-0.9.0-beta.3`: 33 captures (7 from the physical Fire TV) |
| Artifacts | GitHub run artifacts expired on 2026-12-16; release assets and the developer's local archive remain. The superseded candidate's files share names with the real ones: check hashes against `SHA256SUMS` |

The release used the staged procedure now in [RELEASE.md](../release/RELEASE.md): preflight, tag and fast-forward `main`, promote the candidate without rebuilding, publish, record and deploy the site, then the stores.

## Final audit

On the evening of 2026-12-02: repository integrity, artifact integrity pass; CI, installation and upgrade, platform and functional qualification partial. Its exit verdict was "FAIL (exit not yet justified)": no blocker or critical defect known, but the evidence BETA.md's exit to 1.0 needs did not exist. It was superseded the same evening by the qualification decision, because that exit is 1.0's gate, not Beta 3's. Its findings of fact stand.

## Qualification decision

**Beta 3 is QUALIFIED FOR BETA DISTRIBUTION; the milestone is complete** (the developer, 2026-12-02; DECISIONS.md, "Beta 3 qualified for beta distribution").

Basis: Reflux is a hobby project whose primary user is its developer, who tested the released Windows build and installer in real use, confirmed the bugs of concern fixed, knew of no critical defect, and accepted the listed limitations. Tester adoption, an announcement, an observation window and physical testing of every platform are not gates for Beta 3. The release is the existing immutable candidate; nothing was rebuilt and no announcement was sent.

It does not mean every platform was tested on hardware, that testers use Reflux, that Reflux is bug free, that Beta 3 is stable, or that 1.0 is authorised. BETA.md's exit to 1.0 and the [V1.0 criteria](../roadmap/releases/V1.0.md#criteria) are unchanged.

| Criterion | State |
| --- | --- |
| Candidate identity and artifact integrity; CI and release checks | Met |
| No known critical or release-blocking defect; major defects dispositioned | Met (B-061 kept open by decision) |
| Platform claims supported by evidence, gaps disclosed; store and tester gaps disclosed | Met as disclosure |
| Stable IDs and states for known issues; checklists for physical tests; decision documented; no unapproved change | Met |

## Verification matrix

Kinds: **P** physical device, **E** emulator, **V** VM, **C** container, **H** hosted CI, **S** static (consoles, logs, files), **O** the developer's own word. On the released build unless said.

| ID | Test | Kind | Outcome |
| --- | --- | --- | --- |
| Q-01, Q-02 | Artifact identity, checksums, attestations; full CI on the candidate | H, S | Pass |
| Q-03, Q-04 | Windows installer: fresh, silent install and uninstall, 50 launches, update in place, downgrade refused, interrupted, locked file, library kept | P (Windows 11) | Pass |
| Q-05 | The developer's use on Windows | P, O | Pass |
| Q-06 | Windows: Beta 2's library read by Beta 3 (schema 8) | P | Pass |
| Q-07 | Linux tarball starts with and without libmpv; menu entry (Ubuntu 22.04 and 24.04, Debian 12, Fedora 41, Arch) | C | Pass |
| Q-08 | Linux desktop session, 47 of 47 closes | V (Ubuntu 26.04) | Pass |
| Q-09 | Linux physical desktop | P | Blocked |
| Q-10 | Release APK installs and starts | E | Pass |
| Q-11, Q-12 | Android upgrade in place 90032 to 90033: profiles, PIN, settings, WebDAV, watched, favorites, download, local folder, Jellyfin sign-in and progress (111 s to 141 s) | E (`Reflux_Phone`) | Pass |
| Q-13 | Android TV upgrade | E | Not tested |
| Q-14, Q-15, Q-17 | Play upgrade on the Phone 2a and Pad 7; Fire TV through Amazon's test | P | Blocked |
| Q-16, Q-19 | Tablet layouts; Google TV | E | Pass (no physical Google TV exists in the project) |
| Q-18 | Fire TV navigation, sounds, Quick View timing, on debug and instrumented builds of Beta 3's code | P | Pass for the code |
| Q-20 | A person with a controller on the final build | P | Blocked |
| Q-21 | TalkBack | E | 0 wrong; Narrator and high contrast not seen |
| Q-22, Q-24 | Play availability; Amazon test running | S | Pass |
| Q-23, Q-25 | Testers' use and reports | S | Not tested: no data yet |
| Q-26 | B-061 recurrence | P, S | No `hs_err` or WER report since 2026-11-25; absence is not proof |

Observations recorded on the release day: the candidate installer on the developer's PC started twice and played local films; a Beta 2 log showed one `SQLITE_BUSY_SNAPSHOT` (B2-008's signature); six heap-corruption crash records from 11-18 and 11-19 predate the B-050 fix; `main`'s CI turned red from cached Gradle state (B-123) and was green after three cache entries were deleted with approval.

## Store status

As read on 2026-12-02: Play's 12-tester and 14-day criteria shown met and production access offerable, not applied for; Open testing locked until then; statistics about 4 users and 6 devices on 90032, none yet on 90033. Amazon: 1 tester (the developer's alias), invitation delivered, not accepted; outside recruitment approved but the developer's to send.

## Known limitations

- No tester use of Beta 3 confirmed; no physical Android, Fire TV, Linux or Google TV result on the released build.
- Windows builds unsigned (G-WIN; SmartScreen may warn).
- B-056 (mini-player close blank) accepted as minor; B-061 could recur and its crash log has no fixed location.
- Not verified in the audit: Trakt live, Jellyfin at two addresses, Windows 10, Narrator and high contrast, the installer at 150 to 200 %.
- The integrated renderer was verified on one physical machine (Intel, Mesa); decoding copies back to system memory on Mesa.
- CI can turn red without a product fault (github.com, restored cache state).

## Follow-up and checklists

Optional, never Beta 3 blockers, when devices are free: the Nothing Phone and Pad 7 store upgrades; Fire TV through Beta Hub; a physical Linux desktop; a controller walk; Play's 90033 statistics; B-061's upstream report ([draft](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/engineering/B-061-UPSTREAM-REPORT-DRAFT.md), not submitted without approval). Each device check is an install or upgrade keeping data, then playback, resume, navigation with that device's input and the About page's version.

**Testing during the freeze** (2026-11-27 to 11-29): findings were entered in the tracker with device, build and reproduction; nothing was fixed until the freeze was lifted.

## Lessons still in force

- Read-only release preflight, then promote the already built and verified candidate; never rebuild a tagged version.
- Name a superseded candidate's archive so its files cannot be mistaken for the release's.
- Judge a milestone by its own gate; 1.0's exit is 1.0's.
- Reproduce before fixing; keep a negative control for every test-only fix.
- A wait counted in frames depends on the display's rate; count time.
- Devices and people that are not available are named as limitations, never turned into passes.

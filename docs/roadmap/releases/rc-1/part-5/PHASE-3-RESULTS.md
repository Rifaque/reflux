# RC 1 Part 5, Phase 3: preparation and rehearsal (2026-12-10)

Plan: [PHASE-3-RC1-RELEASE.md](PHASE-3-RC1-RELEASE.md).

**Status: prepared and rehearsed; not released.** Nothing was published:
- no `release: 1.0.0-rc.1` commit on `rc-1`;
- no tag, no candidate or promotion run, no draft or pre-release;
- no store upload or submission, no production website deployment.

Every outward step below is the developer's, one action at a time.

## Where the candidate stands

| Item | State |
| --- | --- |
| Source | `rc-1` at the commit that records this file, pushed. The project's version is still `0.9.0-beta.3` |
| Route | Built from `rc-1` with the workflow's release-candidate rule (`545f0b9`), or by merging to `main` first. The choice is the developer's ([READINESS.md](../../../../verification/rc-1-part-5-release/READINESS.md), section 1) |
| Promotion commit | Rehearsed locally only: `release: 1.0.0-rc.1` (`gradle.properties` and the changelog's heading, nothing else) on a local branch `rehearsal/1.0.0-rc.1` in a separate worktree. Never pushed. The real one is made on `rc-1` when the developer says so, with the day's date in the heading |
| Hosted CI on Part 5's commits | `9b89dad`: CI 48484406959 (19 jobs) and Release rehearsal 48484406999 (6 jobs), both success. `dd2a4ae`: CI 48486998192 (19 jobs) and Release 48486998240 (6 jobs), both success. The commit with this file: recorded in VERIFICATION.md once its run ends |
| Version audit | No active `0.9.0-rc.N` anywhere ([VERSION-AUDIT.md](../../../../verification/rc-1-part-5-release/VERSION-AUDIT.md)) |

## Local rehearsal of `1.0.0-rc.1` (Windows 11, physical, 2026-12-10)

From the promotion commit rehearsal `ecb70a1`, run in a clean worktree:
- `release.py build`, signed with the **throwaway dry-run key** (certificate "Reflux internal dry run (not for distribution)"), Inno Setup 7.1.1 fetched and checked by `inno_setup.py`, the pinned `libmpv-2.dll`. It took 3 min 10 s.
- `release.py verify`: **verified 5 artifacts of Reflux 1.0.0-rc.1 (ecb70a1)**.

| File | Bytes | SHA-256 | Distribution |
| --- | --- | --- | --- |
| `reflux-1.0.0-rc.1-android.apk` | 6,864,737 | `ac7bfd6a…3ccb` | store (package `dev.rsxdevelops.reflux`, versionName `1.0.0-rc.1`, versionCode **1000061**, targetSdk 36, not debuggable) |
| `reflux-1.0.0-rc.1-android.aab` | 12,084,136 | `7db9676f…7fc21` | store |
| `reflux-1.0.0-rc.1-windows-x64.zip` | 110,800,605 | `a809dada…b203` | GitHub release |
| `reflux-1.0.0-rc.1-windows-x64-setup.exe` | 95,906,399 | `b30a198c…cfb5` | GitHub release |
| `reflux-1.0.0-rc.1-libmpv-source.tar.xz` | 62,568,712 | `53853ac9…9bfa` | GitHub release |

`release.py notes --version 1.0.0-rc.1` (without `--allow-unreleased`) rendered the release notes from the `1.0.0-rc.1` section, and the store text in 452 of 500 characters.

**These files are rehearsal output, never distributed:** they are signed with the throwaway key, built locally (RELEASE.md: "Never cut a release locally"), and kept outside the repository. The real candidate comes from the workflow's candidate run, signed with the upload key.

The Linux tarball and `.deb` for `1.0.0-rc.1` were built and installed as qualification builds in Phase 1 ([PHASE-1-RESULTS.md](PHASE-1-RESULTS.md)). The hosted candidate run builds them again with the rest.

**Not run locally:** `check_windows_lifecycle.ps1`, which starts Reflux on the desktop the developer was using. The hosted rehearsal runs it on a Windows runner on every push, green above.

## Risk register for the RC 1 decision

Evidence is in the tracker entry for each item. Each recommendation is a judgement, for the developer to accept or reject.

| Issue | Severity | Reproduction | Platforms | Workaround | Recommendation |
| --- | --- | --- | --- | --- | --- |
| [B-159](../../../../BETA-BUG-TRACKER.md#b-159) dashes over 10-bit HEVC, Intel hardware decoding | High | Physical laptop once (Part 3). Not reproduced in 170 VM plays, which can't use Intel decoding | Linux, Intel | `REFLUX_RENDER_HWDEC=no` (in the known issues) | Accept for RC 1 as a documented known issue; RC 1's testers on Intel Linux are the way to learn more. **Developer's decision** |
| [B-161](../../../../BETA-BUG-TRACKER.md#b-161) frames dropped in full screen on a 4K HDMI screen driven by another GPU | Medium | Physical laptop (Part 3). Not testable in a VM | Linux, cross-GPU | Windowed playback | Accept for RC 1 as a known issue (listed). **Developer's decision** |
| [B-165](../../../../BETA-BUG-TRACKER.md#b-165) sound breaks up, most on the first play after login | not set | Reproduced in the CachyOS VM without host load (118 device errors against 0 for a tone and `mpv`). Never counted on physical Linux | Linux (VM) | none known | **Needs the developer's decision.** It's the one Linux finding that is reproducible and unexplained. Options: (a) accept as a known issue (listed) and count xruns on a physical Linux machine during RC 1; (b) hold Linux, or RC 1, until it is found. I lean to (a), because it is unseen on physical hardware |
| [B-168](../../../../BETA-BUG-TRACKER.md#b-168) KDE: maximise leaves the content at its old size | not set | VM, also on Beta 3 | Linux, KDE | full screen, or GNOME | Accept for RC 1 (listed; not a regression); carry to RC 2 |
| [B-169](../../../../BETA-BUG-TRACKER.md#b-169) phone Search with the mini-player open | not set | Emulator, 2 of 2 | Android phone | close the mini-player, or Back | **Developer's decision:** check it on the physical phone first; if it shows there, a fix before RC 1 is small in scope. Not in the known issues yet |
| [B-061](../../../../BETA-BUG-TRACKER.md#b-061) Windows Skia crash | — | once | Windows | restart | Already accepted (option A, 2026-12-04); listed |
| DualSense | — | no device | all | — | A known gap (Part 4); the developer accepts or not at the freeze |
| Fire TV store screenshots | — | — | Amazon | — | Beta 3's physical captures; re-capture on the stick before the Amazon upload |
| Mobile LCP of `/` 3,079 ms (lab) | — | lab | website | — | Not a release blocker; Phase 2 follow-up |
| `FirstRunTest` with the GTK look on GNOME | — | VM | Linux tests | Metal look | A test limitation, not a product defect |

**Judgement, separate from the evidence.** None of the open issues comes from a regression in the RC 1 code. B-160, B-166 and B-167 were fixed and verified in the VMs; Windows' full check and the hosted CI are green.

The candidate is technically ready for the developer's review. Releasing it needs these decisions first:
- B-165 and B-169;
- B-159 and B-161's risk;
- the route;
- the console reads.

## The developer's actions, in order

1. Decide the Linux risks (B-159, B-161, B-165) and B-169; sign off Phases 1 and 2. This includes approving the website's direction and reviewing the video.
2. Read the Play Console and Amazon Developer Console states: production access, testers, track choice, Live App Testing.
3. Choose the route: the `rc-1` candidate rule, or a merge to `main`.
4. Approve the promotion commit `release: 1.0.0-rc.1` on `rc-1`, and its push.
5. Dispatch the candidate run, check its files, then approve the tag `v1.0.0-rc.1` and the promotion run.
6. Publish the draft as a pre-release (not Latest), then the record, the website deployment, the Play upload and the Amazon upload, each separately.

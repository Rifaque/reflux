# RC 1 Part 5: closeout (2026-12-10)

**Part 5 is complete. Part 6 has not started. RC 1 has not been released.**

Part 5 is complete as **preparation and review**. That is not platform qualification:
- Linux still has open issues, which go to Part 6.
- The release itself is Part 7's.

The developer decided this structure on 2026-12-10 ([DECISIONS.md](../../../../decisions/DECISIONS.md#2026-12-10--rc-1-part-5-closed-part-6-linux-qualification-and-part-7-the-release)).

## 1. Scope and verdict

Part 5's [plan](README.md) had four phases. The first three are complete. Phase 3 is complete only as far as preparation and a local rehearsal:

| Phase | Planned | Outcome |
| --- | --- | --- |
| 0, documentation | The Part 5 plan, its phases, gates and risks | **Completed** (2026-12-09) |
| 1, Linux (VMs) | B-159, B-160, B-161; Linux regression pass; the `.deb` | **Completed with documented limitations** ([results](PHASE-1-RESULTS.md)): B-160, B-166, B-167 Verified (Linux VM); B-159 and B-161 not testable in a VM; B-165 and B-168 found and open |
| 2, website and readiness | Website redesign, LaunchFrame images, video, channels prepared, release notes, version audit, rehearsal | **Completed with documented limitations** ([results](PHASE-2-RESULTS.md)): the redesign built and checked (not deployed); Fire TV images still Beta 3's (no device); B-169 found |
| 3, RC 1 release | Freeze, promotion, candidate, tag, pre-release, stores, website, verification | **Preparation and local rehearsal completed** ([results](PHASE-3-RESULTS.md)). **Execution moved to Part 7** (developer's decision, 2026-12-10). Nothing promoted, tagged, built as a candidate, published, uploaded or deployed |
| Final review | GO / NO-GO audit of the repository, website, consoles | **Completed** ([review](FINAL-RC1-READINESS-REVIEW.md)) |

Phase 3 also planned **physical acceptance on the developer's devices**. That moves to Part 7 with the candidate it applies to.

Nothing in Part 5 is cancelled. What is not done is deferred (section 5).

## 2. Commits and CI

| Commit | Content | CI | Release rehearsal |
| --- | --- | --- | --- |
| `d50e892` | fix(desktop): B-160, B-166, B-167 | green (with `9b89dad`) | green |
| `9b89dad` | Phase 1 records and evidence | 48484406959 | 48484406999 |
| `545f0b9`, `dd2a4ae` | Release tooling and workflow; website redesign | 48486998192 | 48486998240 |
| `1f5b77f`, `6ce23c5` | Phase 2 and 3 records, store assets | 48490924559 (19 jobs) | 48490924493 (6 jobs) |
| `f90018e`, `5a45703` | Website wording; final readiness review | 48500504706 (19 jobs) | 48500504701 (6 jobs) |
| `3830bc0` | Preparation findings: website, Amazon, Play | the run on that commit (VERIFICATION.md) | |

Every run listed passed. Windows `./gradlew check` on the Phase 1 code: 2,009 tests, 0 failed, 48 skipped.

## 3. Deliverables

**In the repository:**
- The Linux fixes (B-160, B-166, B-167).
- `release.yml`'s candidate rule for `rc-1`.
- Release tooling tests (82).
- The website redesign.
- Store text and the asset sets (`store-assets/release-1.0.0-rc.1/`; images are gitignored).
- Release notes and the version audit.
- Every phase's results, the readiness review and this closeout.

**Kept out of Git on purpose:**
- The demo video (`brag-output-rc1/brag.mp4`).
- The local rehearsal worktree and branch `rehearsal/1.0.0-rc.1` (throwaway-key builds, never distributable).

## 4. Release channel states (2026-12-10)

| Channel | State |
| --- | --- |
| GitHub | No `v1.0.0-rc.1` tag, no RC 1 release |
| Google Play | Closed testing "Alpha" on `0.9.0-beta.3`. **Production access applied for by the developer on 2026-12-10, under Google's review** (dashboard: "We have your application for production access… Applied today, 2:31 PM"). No outcome yet; open testing stays unavailable until Google approves |
| Amazon | Live App Test 1 on `0.9.0-beta.3`; RC 1's route is "Add upcoming version"; nothing changed |
| Website | Production still Beta 3; the redesign only on the team preview of `rc-1` |

## 5. Deferred work

| Item | To | Reason |
| --- | --- | --- |
| B-159, B-161, B-165, B-168 and the Linux limitations below | Part 6 | Need physical hardware, or cause not established |
| Promotion commit, candidate run (upload key), tag, GitHub pre-release, store uploads, website deployment, verification of what was published | Part 7 | The developer's decision; each step needs the developer's word |
| Physical acceptance on the developer's devices; B-169 on the physical phone; Fire TV re-capture on the stick | Part 7 (before the stores) | Devices not attached in Part 5 |
| Mobile LCP above 2.5 s (one script) | Part 7, before the website deploys, or later | Not a blocker; recorded in the [review](FINAL-RC1-READINESS-REVIEW.md#addendum-release-preparation-2026-12-10-later) |
| Hosted candidate run on `rc-1` never exercised | Part 7 | Runs only with the upload key, on the developer's word |

## 6. Developer decisions still open

Collected in [Part 5, "Open decisions"](README.md#open-decisions) and the [review's decision table](FINAL-RC1-READINESS-REVIEW.md#19-decisions). Whether any Linux issue blocks RC 1 is now decided after Part 6, not in Part 5. Still open:
- the build route for the candidate;
- approval of the website direction and the video;
- the Play track once Google answers;
- the DualSense gap;
- Path A or B after RC 1.

## 7. Linux handover to Part 6

None of these is resolved. **Potentially release-blocking** means not yet shown otherwise: under the developer's rule, RC 1 doesn't knowingly ship a major or release-blocking defect, and these issues are assessed in Part 6.

### B-159: dashes in 10-bit HEVC, Intel hardware decoding (High)

- **Status:** Open. Mitigated by `opengl-pbo=yes` (`641935e`), not fixed.
- **Evidence:** [tracker](../../../../BETA-BUG-TRACKER.md#b-159); `docs/verification/rc-1-part-3-linux/b159/` (physical); `docs/verification/rc-1-part-5-linux/b159/` (VM).
- **Reproduction:**
  - Physical laptop (Intel Arrow Lake, Mesa 26.0.8, iHD), integrated renderer, `vaapi-copy`, Jellyfin streams of HEVC Main 10.
  - About 1 dashed play in 41 to 46 with the mitigation; the first play after launch was heavily dashed.
  - **Not reproduced** in 170 VM plays, all software-decoded (no VA-API in the guest).
- **Requires:** physical Intel GPU with VA-API (iHD), Mesa, the integrated renderer.
- **Tried:** the PBO upload (large reduction). Ruled out: the decoder (bit-identical), the compositor, Reflux's frame texture.
- **Remaining:** the mechanism (the Mesa lossless-compression hypothesis, `INTEL_DEBUG=noccs`); whether a default change (software decoding for 10-bit HEVC on Intel) is justified.
- **Workarounds:** `REFLUX_RENDER_HWDEC=no`, `REFLUX_NATIVE_VIDEO_WINDOW=1`.
- **Potentially release-blocking:** yes (High).

### B-161: full-screen frame drops on 4K HDMI driven by another GPU (Medium)

- **Status:** Open, cause not established.
- **Evidence:** [tracker](../../../../BETA-BUG-TRACKER.md#b-161); `docs/verification/rc-1-part-3-linux/b161/`; `docs/verification/rc-1-part-5-linux/b161/`.
- **Reproduction:**
  - Physical: about 1 frame in 90 in full screen on HDMI 4096 × 2304 at 143.85 Hz driven by NVIDIA, with Intel rendering. 0 drops windowed, and 0 on the laptop panel.
  - VM: one valid 10-minute run (1 drop). The other eleven were lost to guest clock stalls under Hyper-V. **Not a qualification.**
- **Requires:** a hybrid-GPU laptop with an external high-refresh 4K screen on the second GPU.
- **Tried:** `opengl-pbo` off (not the cause).
- **Remaining:** separate the cross-GPU path, the resolution and the refresh rate.
- **Workaround:** windowed playback.
- **Potentially release-blocking:** to be decided in Part 6 (Medium, about 1 %, no stall, sound unaffected).

### B-165: sound dropouts while Reflux plays (priority not set)

- **Status:** Open, reproduced in the VM, cause not established.
- **Evidence:** [tracker](../../../../BETA-BUG-TRACKER.md#b-165); `docs/verification/rc-1-part-5-linux/b165/`.
- **Reproduction:** CachyOS KDE VM, host quiet, PipeWire device errors per 60 s:
  - Reflux 118 on its first play after login, then 7 and 3;
  - a test tone 0;
  - `mpv` with Reflux's settings 0 to 1.

  The developer heard it as unusable.
- **Requires:** physical Linux with real sound hardware (PipeWire, and ideally PulseAudio) to learn whether people hear it; the VM for the comparison.
- **Tried:** nothing. No buffering was changed without a cause.
- **Remaining:** count on physical hardware; find what in Reflux's process (start-up work, threads, the integrated renderer) starves the sound server.
- **Potentially release-blocking:** yes, until physical evidence says otherwise.

### B-168: KDE maximise leaves the content at its old size (priority not set)

- **Status:** Not Started.
- **Evidence:** [tracker](../../../../BETA-BUG-TRACKER.md#b-168); `docs/verification/rc-1-part-5-linux/matrix/screens/`.
- **Reproduction:** KDE Plasma 6.8.4 on Wayland (Reflux through XWayland), VM. Maximise or keyboard resize: KWin's frame fills the screen, the content stays put. The released Beta 3 tarball does the same, so it is **not a regression**. GNOME is unaffected.
- **Requires:** a KDE Plasma session; a VM is sufficient to reproduce.
- **Tried:** nothing. B-167's fix (full screen) didn't cover it.
- **Remaining:** whether Java's X11 toolkit receives KWin's configure events; a fix in the same family as B-167. Physical KDE not checked.
- **Workaround:** full screen, or GNOME.
- **Potentially release-blocking:** to be decided in Part 6.

### Other Linux limitations carried to Part 6

From [Phase 1 results, §18 and the matrix](PHASE-1-RESULTS.md):
- **Native-window fallback:** incomplete on CachyOS GNOME (both attempts overlapped a guest freeze).
- **Not run:** M11 and M15 on Ubuntu (no throwaway server in that guest); Plex playback (needs the developer's server); pointer-target checks under scaling (no pointer input into the VMs); VM suspend.
- **Test limitations, not product defects:**
  - `FirstRunTest` fails under GTK's file chooser on GNOME (passes with Metal).
  - `PlayerChromeResizeTest` triggers GNOME's remote-interaction prompt, which is never granted.
  - `BrowsingWindowTest` and `OfflineWindowTest` assume the desktop layout and fail at 1280 × 800.
- **VM timing:** under Hyper-V, the VirtualBox guests' clocks fall behind every few minutes. Frame-pacing and sound timing in these VMs are indicative only.

## 8. Current release status

- `reflux.version` is `0.9.0-beta.3`, the current release; `1.0.0-rc.1` is not built, tagged or published.
- Part 5's final review recommended a **conditional GO**. It is **not approval to publish**: the developer's 2026-12-10 decision puts Part 6 before any release step, and Part 7 needs its own approvals.

## 9. Prerequisites

**To begin Part 6:**
- Its plan, made separately and approved by the developer.
- The hardware it needs, or an explicit decision about what can't be obtained: a physical Intel Linux machine with VA-API (B-159, B-165), a hybrid-GPU laptop with a 4K HDMI screen (B-161), a KDE session (B-168).
- The QA VMs as needed (disposable; no snapshots).

**To begin Part 7:**
1. Part 6 complete, with every Linux issue above dispositioned on evidence and no known major or release-blocking defect left unresolved.
2. The developer's decisions on the build route and the website direction.
3. Google's answer on production access, which decides Play's track.
4. Devices for physical acceptance, B-169 and the Fire TV re-capture.
5. Then each release step on the developer's word: the promotion commit, the candidate run, the tag, the pre-release, the website, Play, Amazon.

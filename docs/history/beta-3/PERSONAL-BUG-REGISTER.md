> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md). **Each B2 issue's current status is the tracker's [index](../../BETA-BUG-TRACKER.md#personal-issues-b2-001-to-b2-019)**; this file keeps the detail.

# Personal bug register: B2-001 to B2-019

The owner's personal Beta 3 issues, entered on 2026-11-29 (Phase 0) from the owner's prompt. **The IDs are the owner's and are never renumbered**; they are separate from the tracker's B-IDs ([BETA-BUG-TRACKER.md](../../BETA-BUG-TRACKER.md)), which stay authoritative for B- and F-entries. Each entry has the owner's words **copied verbatim** in a quotation, then what Phase 0 found.

**Rules for this file.** Update an entry as the work happens, with the status words in [CLAUDE-EXECUTION-PROTOCOL.md](CLAUDE-EXECUTION-PROTOCOL.md). Never edit the owner's quotation. A hypothesis stays labelled unverified until evidence is recorded. "Source findings" were read at `95ad3e9`; line numbers move.

**What Phase 0 did not do:** nothing was reproduced, no test was run and no device was used. "Not Started" means exactly that.

## Index

*The "Status at Phase 0" column is historical. The current state of every B2 issue is in the tracker's [index](../../BETA-BUG-TRACKER.md#personal-issues-b2-001-to-b2-019); RC 1 Part 1's outcome for each is also [at the end of this file](#rc-1-part-1-2026-12-04).*

| ID | Title | Group, phase | Priority | Status at Phase 0 |
| --- | --- | --- | --- | --- |
| [B2-001](#b2-001) | Windows taskbar displays a long marketing description instead of the application name | C, Phase 3 | Low | Fixed; taskbar name read on a fresh folder and in the packaged build (Phase 3); the owner's look open |
| [B2-002](#b2-002) | Ubuntu VirtualBox playback audio is unreliable | A, Phase 1 | High | Not Reproduced (VM) |
| [B2-003](#b2-003) | CachyOS video is blurry and the player controls appear in a detached translucent layer | A, Phase 1 | High | Implemented in source for the reported machine; acceptance open |
| [B2-004](#b2-004) | Jellyfin Continue Watching progress does not synchronise across devices | A, Phase 1 | High | Fixed in source (automated, live, emulators); devices pending |
| [B2-005](#b2-005) | Ubuntu mini-player video does not consistently clip to rounded corners | A, Phase 1 | Medium | Fixed in source (container, VM; B-100 fixed); physical Linux pending |
| [B2-006](#b2-006) | Ubuntu player tooltips appear behind the video | A, Phase 1 | Low | Fixed in source (container, VM); physical Linux pending |
| [B2-007](#b2-007) | Windows mini-player background corners clip inconsistently while scrolling | C, Phase 3 | Medium | Fixed; measured at 125% and 150%; the owner's look open |
| [B2-008](#b2-008) | SQLite snapshot write conflicts during library refresh | A, Phase 1 | High | Fixed in source; devices pending |
| [B2-009](#b2-009) | Controller Sources/Menu button toggles the sidebar | B, Phase 2 | Medium | In source; OD-3 decided; automated, emulators; physical open |
| [B2-010](#b2-010) | Quick View takes 5–6 seconds for large TV series | C, Phase 3 | Medium | Measured: Pad 7 cold median 192 ms; Fire TV (final code) cold median 815 ms, warm 239 ms |
| [B2-011](#b2-011) | Linux dock/taskbar Reflux icon and branding are inconsistent | C, Phase 3 | Low | Fixed; the Ubuntu VM's dock shows Reflux's icon and groups its window (2026-12-02); a physical Ubuntu desktop not tried |
| [B2-012](#b2-012) | Android playback sometimes appears tiny with black bars on all four sides | A, Phase 1 | Medium | Blocked on evidence |
| [B2-013](#b2-013) | Complete Xbox-style on-screen keyboard redesign | B, Phase 2 | High | Fixed in source; automated; emulators; the owner's acceptance open |
| [B2-014](#b2-014) | Dedicated compact PIN keypad | B, Phase 2 | Medium | Fixed in source; automated; emulators; the owner's acceptance open |
| [B2-015](#b2-015) | Desktop trackpad scrolling lacks natural momentum | B, Phase 2 | Medium | Investigating; no change without a physical recording |
| [B2-016](#b2-016) | Jellyfin incorrectly reported as disconnected during application startup | A, Phase 1 | High | Fixed in source; devices pending |
| [B2-017](#b2-017) | Controller scrolling cuts off media card labels | B, Phase 2 | Medium | Fixed in source; automated; emulators; physical acceptance open |
| [B2-018](#b2-018) | Home cannot reliably receive focus from the sidebar | B, Phase 2 | Medium | Fixed in source; automated; emulators; physical acceptance open |
| [B2-019](#b2-019) | Continue Watching thumbnail scaling is inconsistent with episode metadata | B, Phase 2 | Medium | Fixed in source; automated; emulators; physical acceptance open |

B2-001 was listed under the Group A heading in the owner's prompt with a note assigning it to Group C; it is Group C here.

## Group A: reliability, connectivity, playback and data integrity (Phase 1)

<a id="b2-002"></a>

### B2-002: Ubuntu VirtualBox playback audio is unreliable

| Field | Value |
| --- | --- |
| ID | B2-002 |
| Group and phase | A, Phase 1 |
| Platform | Ubuntu Linux, particularly the VirtualBox environment |
| Priority | High |
| Reported build | Unknown unless the quotation says |

**Status after Phase 1:** Not Reproduced (VM); the reported fault's cause is not known (work record below).

**Status at Phase 0 (evidence-backed):** **Not Started.** Not reproduced in this repository's records. Physical Ubuntu results do not close it.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platform: Ubuntu Linux, particularly the VirtualBox environment.
>
> Priority: High.
>
> Reported behaviour:
>
> Audio playback on Ubuntu VM is unreliable.
>
> The same movie plays correctly on native Windows and CatchyOS.
>
> Existing evidence:
>
> - Logs showed direct play and local decoding.
> - Audio channel transitions from 1 to 6 channels were observed.
> - No explicit decoder failure was established.
> - Physical Ubuntu laptop validation successfully played test files with audio through both renderers.
>
> Important distinction:
>
> Physical Ubuntu playback success does not prove that the original VirtualBox issue is fixed.
>
> Investigation:
>
> - Reproduce the original VM issue.
> - Inspect the VirtualBox audio controller and host audio backend.
> - Inspect PipeWire/PulseAudio routing and device selection.
> - Investigate channel changes, media formats and output reinitialisation.
> - Compare the VM and physical Ubuntu environments.
> - Inspect libmpv and application audio configuration.
>
> Acceptance:
>
> - Repeatable playback with stable audio.
> - No unexplained channel switching or silent playback.
> - Playback remains functional after pause, seek, stop and restart.
> - VM and physical-device results are reported separately.

**Known reproduction steps.** In an Ubuntu VirtualBox guest, play the film the owner used (title and format **unknown**) and listen; pause, seek, stop, start again. The exact VM the owner used is **unknown**: `Reflux-QA-Ubuntu-26.04` is the registered one; an older unregistered `Ubuntu` VM folder also exists (CLAUDE.md).

**Repository cross-references.** None in the tracker. Related record: UBUNTU-VALIDATION-REPORT.md section 4.2 (physical sound PASS) and Finding 2 (one playback per GNOME-environment Xvfb suite stuck in `LOADING`; unattributed, a different symptom).

**Current source-code findings.**

- `playback/mpv/.../MpvPlayer.kt:300` sets `audio-fallback-to-null=yes`: where no audio device can be opened, the picture plays with **no sound and no error**. That is by design ("a missing or disconnected audio device must not stop video playback").
- Reflux sets no `ao`, `audio-channels`, `audio-buffer` or passthrough (`audio-spdif`) option for playback; libmpv's defaults choose the output and the channel layout.
- `MpvPlayer.reportAudioOutput` reports source against output channel counts **once per file**, so a later channel change or device loss is not recorded.
- The VM as configured now (read 2026-11-29, powered off): `audio="default"`, output on, input off, VMSVGA with 3D.

**Existing implementation.** None specific.

**Existing tests and their coverage.** `MpvEngineTest` (engine), `DesktopCapabilitiesTest` (channel limits). Nothing found exercises a real audio device, a device change, or a 1-to-6 channel transition.

**Previous verification evidence.** Owner: the log showed direct play, local decoding and 1-to-6 channel transitions, with no explicit decoder failure. Physical Ubuntu 26.04.1 (2026-11-26): PipeWire stream running and test tone measured at the default output on both renderers. Not the VM.

**Known limitations.** A VM result is never a physical result. VirtualBox audio depends on the Windows host's backend and device. Software rendering load in a VM can starve audio.

**Preliminary hypotheses.** *Unverified hypotheses:* (1) the VirtualBox audio device or host backend underruns; (2) output reinitialises when the channel count changes; (3) the null-output fallback takes over silently; (4) CPU starvation from software rendering.

**Dependencies.** Shares `playback/mpv` with B-104. Needs the VM started.

**Open research questions.** Which VM, film and audio format? Does `mpv` alone in the VM show it? Does another player? Which audio output does libmpv choose? Does the null fallback ever engage?

**Proposed investigation strategy.** Start the VM; record E1 facts (LINUX-PLAYBACK-ACCEPTANCE.md); log libmpv's `current-ao`, device, `audio-out-params` and underruns through a run; measure the signal at the sink monitor; compare `mpv` alone, `speaker-test`, stereo and 5.1 files; vary the VM audio controller; repeat on the physical laptop when the owner offers it.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 1, 2026-11-29).** **Status:** Not Reproduced (VM); the reported fault's cause is not known.

- **Environment (VM).** `Reflux-QA-Ubuntu-26.04`: Ubuntu 26.04, kernel 7.0, PipeWire 1.6.2, libmpv 0.41.0, emulated ICH AC'97 card, 4 vCPU. Whether it is the VM the owner used, and the film, are unknown (OD-13). The guest's output was muted throughout, so nobody listened and the host's own output is untested; the level was read from the PipeWire monitor of the default output, which carries the signal all the same.
- **Attempts.** `AudioWalkTest` (on request, never in CI): 4 files (mono AC-3, stereo AC-3, 5.1 AC-3, 44.1 kHz AAC), 3 rounds, so 12 playbacks with 6-to-1 and 1-to-2 channel changes between them, each measured after its start, a pause and a seek: **36 of 36 at -24.1 dBFS**, silence before. Output `pipewire`, device `auto`. The reported fault did not appear.
- **Not attempted or void.** `mpv` alone (not installed; needs the VM's administrator). Under CPU load (8 busy loops on 4 cores) the VM starved and nothing was measured: no result. Host sound, a default-device change and a real 1-to-6 change inside one film: not run.
- **Side finding, [B-108](../../BETA-BUG-TRACKER.md#b-108).** With the guest's sound server stopped for 10 s during playback, Reflux (libmpv choosing among every output it has) went to `sndio` in 2 of 3 outage runs that began normally, and to `pulse` in the other; in a fourth run the server was already down at the start and it chose `sndio` at once. In that run `/proc/asound` shows Reflux's own process holding the sound card, its pointer moving in real time, so **the monitor's silence under `sndio` does not show that nothing was heard**; what it shows is the card taken from PipeWire, and other programs silent with it until Reflux let go. With the list limited to `pipewire,pulse,alsa` it recovered through `pulse` in 3 of 3 outages (the last run's closing checks cut off by a time limit). Runs are few and were not balanced; one earlier set of four runs was discarded because a build had failed and all four ran the same binary. **No product change**: it is not shown to be the owner's fault, and a list chosen for a VM could be wrong on a real machine.
- **For the owner, when it happens again.** In the VM, before stopping the film: `wpctl status`, `cat /proc/asound/card0/pcm0p/sub0/status` (its `owner_pid` says who has the card), and a run with `REFLUX_MPV_LOG` set, whose log names the audio output. `sndio` there points to B-108; `null` to the silent fallback; `pipewire` with a running card to the VirtualBox host side.
- **Evidence.** Source: no fix (test only, `d1a5be9`). Automated: Not applicable (the walk needs a sound server). VM: Passed for 36 measurements, with the limits above. Emulator: Not applicable. Physical: not run in this phase (Ubuntu laptop, 2026-11-26, stands on its own). Integrated: Not run. Packaged: Not run. Released: No.

<a id="b2-003"></a>

### B2-003: CachyOS video is blurry and the player controls appear in a detached translucent layer

| Field | Value |
| --- | --- |
| ID | B2-003 |
| Group and phase | A, Phase 1 |
| Platform | Linux, especially CachyOS with Hyprland |
| Priority | High |
| Reported build | Unknown unless the quotation says |

**Status after Phase 1:** Fixed in source before this phase; verified in a VM; the owner's acceptance pending (work record below).

**Status at Phase 0 (evidence-backed):** **Implemented in source for the reported machine; acceptance open.** B-084 redesigned the Linux player; the owner's formal acceptance and the fallback path are outstanding.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platform: Linux, especially CachyOS with Hyprland.
>
> Priority: High.
>
> Reported behaviour:
>
> - Video appears blurry.
> - Player controls appear in a separate translucent or double-pane layer.
> - The controls and video can appear detached from each other.
>
> Existing repository work:
>
> Repository B-084 introduced an integrated Linux rendering approach using libmpv's render API and an OpenGL-based renderer.
>
> It was validated on physical CachyOS and Ubuntu GNOME.
>
> Do not assume the existing fix is complete for every scenario.
>
> Investigation:
>
> - Inspect B-084 and the integrated renderer implementation.
> - Inspect renderer selection and fallback behaviour.
> - Inspect OpenGL context ownership and lifecycle.
> - Inspect video scaling, framebuffer sizing and compositing.
> - Determine whether blur comes from rendering resolution, scaling, texture filtering or another cause.
> - Test integrated and shaped-window fallback renderers separately.
> - Inspect resizing, fullscreen and mini-player transitions.
>
> Acceptance:
>
> - Video is sharp at expected resolutions.
> - Controls and video form one coherent player.
> - No independently draggable or detached translucent layer.
> - No rendering regressions during resizing, fullscreen, mini-player transitions or context replacement.
> - Both supported rendering paths are understood and tested.

**Known reproduction steps.** On a Linux desktop play a film; look at sharpness and at whether controls and picture are one window; move, resize, fullscreen, dock. Repeat with `REFLUX_NATIVE_VIDEO_WINDOW=1` (fallback).

**Repository cross-references.** B-084 (main), B-099 (context replacement, Fixed), B-092 (fallback window tests, Fixed), B-100 (fallback corners, Open), B-104 (decode GPU, Open), B-058 and B-063 (Wayland cover; display scale, Fixed). CACHY-002 and CACHY-011.

**Current source-code findings.**

- Integrated path: `LinuxGlVideo.kt`, `SkikoGl.kt`, `MpvGlRender.kt`, `GlibcTrim.kt`; drawn in `Main.kt`'s `VideoStage` canvas at the canvas's own device-pixel size (`glVideo.draw(canvas, size.width, size.height)`).
- Selection and fallback: `DesktopPlatform.kt:150-180`; chosen only where Skiko draws with OpenGL (`LinuxGlVideo.available`), otherwise `linux-x11-shape-fallback` (`LinuxVideoShape.kt`), with the reason logged.
- Last changes: `LinuxGlVideo.kt` `df7f80a` (2026-11-25), `LinuxVideoShape.kt` `51762b4` (2026-11-24).

**Existing implementation.** Yes: B-084 and CACHY-011 (`51762b4`, `568bdde`, `abc7533`), B-099 (`df7f80a`). On `beta-3`; in no released build. Released Beta 2 still has the two-window player.

**Existing tests and their coverage.** `MpvGlRenderTest`, `LinuxGlVideoTest` (pins Skiko 0.150.1), `LinuxVideoShapeTest`, `VideoCutoutsTest`; window tests `EmbeddedPlaybackTest`, `MiniPlayerWindowTest`, `PlayerChromeResizeTest`, `IntegratedContextReplacementTest`; opt-in `IntegratedPlayerLifecycleTest`, `IntegratedPlayerPerfTest`, `HyprlandWalkTest`. **Hosted CI exercises the fallback only** (no OpenGL).

**Previous verification evidence.** Physical CachyOS/Hyprland (2026-11-24 and 25) and physical Ubuntu GNOME (2026-11-26): integrated picture, one window, 0 dropped frames when visible (one VP9 sample 23), lifecycle 8 of 8, context replacement passed. One laptop, Intel Mesa drawing.

**Known limitations.** CachyOS is retired: its result cannot be repeated on that install. Not covered: NVIDIA drawing, AMD, KDE, HDR, software decoding, resize on GNOME (inconclusive, Finding 3), sharpness measured as such.

**Preliminary hypotheses.** *Unverified:* remaining blur, if any, could come from display scaling (B-063), compositor scaling of XWayland windows, or the fallback; none is shown.

**Dependencies.** Same subsystem as B2-005, B2-006, B-099, B-100, B-104: one implementer at a time.

**Open research questions.** Does the owner see blur on `beta-3` at all? At which scale? Is the fallback ever selected on a real desktop?

**Proposed investigation strategy.** Re-establish the integrated path on an available Linux desktop; measure sharpness with a test card (pixel comparison at 1:1 and at fractional scale); walk each transition on both renderers; only then decide whether anything remains to change.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 1, 2026-11-29).** **Status:** Fixed in source before this phase; verified in a VM; the owner's acceptance pending.

- **No product change in this phase.** VM (`Reflux-QA-Ubuntu-26.04`, GNOME on Wayland through XWayland, VMSVGA): the **integrated renderer** was chosen (`linux-mpv-gl-integrated`) and `EmbeddedPlaybackTest`, `MiniPlayerWindowTest`, `OfflineWindowTest` and `IntegratedContextReplacementTest` passed on it; the first three passed on the forced fallback too. `PlayerChromeResizeTest` failed on both, waiting for a window of 1814 x 1037 on a 1280 x 800 screen (a known limit of that test on mutter).
- **Sharpness, new.** `LinuxOverVideoWindowTest.thePictureIsSharp`, the screen read by the VM's host: white and black bars, 19 edges of 0 or 1 px each on **both** renderers at 0.95 times the size. The control, the same bars blurred in the file, came later (7f28f7c) and ran only where the window-suite line below says.
- **Not shown.** Any real GPU, fractional scale, a second monitor, the reported CachyOS/Hyprland machine (retired, OD-5).
- **Evidence.** Source: Passed (earlier commits). Automated: the CI image's window suite (container, Xvfb, fallback renderer), from an LF checkout of 7f28f7c, 2 repetitions: 107 tests, 0 failed, 15 skipped in each, FirstRunTest among those that ran (2 of 2); in LinuxOverVideoWindowTest the sharp bars' edges 0 to 1 px, the blurred ones 8 to 9 px. VM: Passed as above. Emulator: Not applicable. Physical: Pending owner (Ubuntu laptop); CachyOS cannot be run. Integrated: Passed (VM). Packaged: Not run. Released: No.

<a id="b2-004"></a>

### B2-004: Jellyfin Continue Watching progress does not synchronise across devices

| Field | Value |
| --- | --- |
| ID | B2-004 |
| Group and phase | A, Phase 1 |
| Platform | Windows, Android and Ubuntu |
| Priority | High |
| Reported build | Unknown unless the quotation says |

**Status after Phase 1:** Fixed (automated, live servers, two emulators, independent review; two real devices pending) (work record below).

**Status at Phase 0 (evidence-backed):** **Not Started.** Reporting and reconciliation exist and have tests, one against a real server. The cross-device failure is not reproduced; structural gaps are identified below.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platforms: Windows, Android and Ubuntu.
>
> Priority: High.
>
> Reported behaviour:
>
> Playback progress recorded on one device does not reliably appear on another device.
>
> For example:
>
> - Watch a film or episode for approximately five minutes on Windows.
> - The progress is visible on Windows.
> - Open the same media on another device.
> - The other device may start from the beginning instead of the saved position.
>
> Investigation:
>
> - Inspect Jellyfin playback start, progress and stopped reporting.
> - Inspect the server item and playback session identity.
> - Inspect profile selection.
> - Inspect local playback state and caching.
> - Inspect WatchReconciler and metadata reconciliation.
> - Inspect server API compatibility, including relevant ReportPlayback operations.
> - Determine whether progress is not uploaded, not downloaded, or incorrectly reconciled.
> - Separate this issue from initial source connectivity.
>
> Acceptance:
>
> - Start playback on device A.
> - Advance to a known timestamp.
> - Stop playback.
> - Confirm Jellyfin receives the correct progress.
> - Open the same item on device B.
> - Confirm the correct resume position appears.
> - Repeat in the opposite direction.
> - Test episodes, films and multiple profiles.
> - Test interrupted playback and normal playback completion.

**Known reproduction steps.** Two devices, one Jellyfin account: play on A past 5 minutes, stop; on B, with Reflux **already running** and then **newly started**, open the same item. Record the server's stored position between the steps. Film length, and film or episode: **unknown** in the report.

**Repository cross-references.** No tracker entry. WATCH_STATE.md ("Sources that keep their own watch state"). Distinct from B2-016, but see dependencies. B-080 (live-server session facts) is a neighbour.

**Current source-code findings.**

- Upload: `SyncingWatchReporter` (`library/.../WatchSync.kt`) sends progress and stop best-effort and **swallows failures**; it sends nothing when the playing profile is not the source's sync profile. `JellyfinSource.kt:220-244` posts `Sessions/Playing`, `/Progress`, `/Stopped`.
- **Download was found only in a scan** (`Library.scan` → `scanCatalog` → `reconcile`). Scans run at start, when a source goes from not available to available, when the source reports changes, and on request. `LibraryPipeline.watch` re-checks availability every 30 s but does **not** rescan a source that stayed available. Nothing found reads one item's server position when it is opened or played (`Library.planPlayback`).
- Reconciliation: `core/.../watch/Reconciliation.kt`, with a first-comparison rule, a 1 s tolerance and a 60 s minimum resume (`WatchRules.MIN_RESUME_MS`).
- WATCH_STATE.md records from Jellyfin 12.2.0: no position is kept in items a few minutes long, and the first report's position is not stored.

**Existing implementation.** Two-way reconciliation at scans, and direct reporting while playing. No live push and no per-item read found.

**Existing tests and their coverage.** `WatchReconcilerTest`, `WatchHandoffTest`, `ServerPlayedThresholdTest`, `ProfileIsolationTest`, `CatalogSourceTest`, `JellyfinPlaybackTest`; live: `JellyfinLiveTest.watchStateRoundTripsWithARealServer`, `JellyfinTwoAccountsLiveTest`. None found runs two Reflux installations against one server.

**Previous verification evidence.** `JellyfinLiveTest` and an engine walk against Jellyfin 12.2.0 (WATCH_STATE.md). No two-device result.

**Known limitations.** What another device sees depends on the server's own resume rules, which an administrator can change.

**Preliminary hypotheses.** *Unverified hypotheses:* (1) B was running and no scan happened, so the new position was never read; (2) B's start-up scan failed or was marked unavailable (B2-016) or was lost to a snapshot conflict (B2-008); (3) the server did not store the position (its minimum resume percentage: five minutes of a two-hour film is about 4%; the usual default is believed to be 5%: check the server's setting); (4) the stop was lost (best effort); (5) profile mismatch.

**Dependencies.** **After B2-008 and B2-016 are understood**: both can stop the scan that carries positions. Stays a separate issue.

**Open research questions.** Where is the loss: upload, server, download or reconciliation? What are the server's resume settings? Was B running? Which profile is the sync profile on each device?

**Proposed investigation strategy.** Use the throwaway server (`tools/ci/jellyfin-test-server.sh`, 40-minute film) and two `REFLUX_HOME` folders as devices A and B, reading the server's stored user data directly between steps; then the live server with a test account; then physical devices. Prove which hop loses the value before proposing anything.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 1, 2026-11-29).** **Status:** Fixed (automated, live servers, two emulators, independent review; two real devices pending).

- **Ledger before.** Two homes, one server: B already running never learned of A's place (only a scan downloads); opening the work on B started at the wrong place; a scan at start was right. Separately, a stop at 5 of 120 minutes is stored by Jellyfin as 0 (its minimum is 5 %), and that 0, dated later, **erased A's own place**.
- **Fix.** `201af48`: a source may say what was watched last (`recentUserStates`) and where one path stands (`userState`); Reflux asks at each availability check after the first, and as a work is about to be resumed (1.5 s of patience, then it starts as it would have). What is playing here is not taken back from the server. `c8367ae`: a source that keeps no position so early (`keepsPositionsFrom`, 5 % for Jellyfin) does not erase one by its silence, and after such a stop the place is written to the server's user data.
- **After.** Every hop right on a throwaway Jellyfin 12.4.0 and the live 12.2.0: film and episode, both directions, killed without a stop, going back, finished, five minutes kept on the server, A and B. Controls: with the poll and the plan-time reading off, and with the early-position rule off, the tests fail.
- **Limits.** Both homes were processes on one Windows machine. Background reading on a phone or television, profile 2 live, and clock skew live were not run.
- **Evidence.** Source: Passed. Automated: Passed (`WatchRefreshTest` 7, `JellyfinWatchStateReadTest`, `WatchReconcilerTest`). VM or container: hosted Linux CI of `201af48`. Emulator: Not run for two devices. Physical: Pending (two devices). Integrated: Passed (live server). Packaged: Not run. Released: No.
- **Completion (2026-11-30).** The independent review found the fix unsound in two places (R1: on Android Play waited for the whole request and then dropped the answer; R2: a scan that began earlier undid what was settled since) and more that followed ([report](PHASE-1-INDEPENDENT-REVIEW.md), [answers](PHASE-1-REVIEW-DISPOSITION.md)). Corrected in `563360c`, `b3a9568`, `3c18a6e`: `WatchRefreshTest` 22 tests, 14 of them failing on the code before each correction. Final verdict of the review: supported.
- **Two emulators, corrected code:** 81 checks passed (film and episode, both directions while the other runs, killed, early place, real zero, server away, late answer in time and too late, stale answer, lost stop, reports kept from the server, clocks 3 h apart either way, finished, two profiles). Control `b5b25cc`: 5 of 12 fail, the report's own symptom among them. **Evidence now:** Emulator: Passed. Packaged: Not run (debug builds on the emulators). Physical: Pending. The rest as above.
- **Open:** a server slower than 1.5 s is not heard before Play (R8, owner); R15 to R17, T4.

<a id="b2-005"></a>

### B2-005: Ubuntu mini-player video does not consistently clip to rounded corners

| Field | Value |
| --- | --- |
| ID | B2-005 |
| Group and phase | A, Phase 1 |
| Platform | Ubuntu Linux |
| Priority | Medium |
| Reported build | Unknown unless the quotation says |

**Status after Phase 1:** Fixed (container and VM; the Ubuntu laptop pending) (work record below).

**Status at Phase 0 (evidence-backed):** **Implemented in source for the integrated renderer; the fallback is known open (B-100).** Visual acceptance on Ubuntu not done.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platform: Ubuntu Linux.
>
> Priority: Medium.
>
> Reported behaviour:
>
> The mini-player's video does not consistently follow the rounded corners of its container.
>
> Existing work:
>
> The integrated Linux renderer received clipping work. Repository B-100 separately records square corners in the shaped-window fallback mini-player.
>
> Investigation:
>
> - Inspect integrated renderer clipping.
> - Inspect fallback rendering and shaped-window clipping.
> - Inspect the mini-player's Compose shape and video surface.
> - Test different window sizes and display scaling.
> - Test docking, scrolling and resizing.
> - Determine whether the problem is renderer-specific.
>
> Acceptance:
>
> - Video and its background follow the intended rounded shape.
> - No square video corners or exposed backing surfaces.
> - Integrated and fallback paths are independently tested.
> - No clipping regressions during resizing and docking.

**Known reproduction steps.** Ubuntu: play, dock to the mini-player, look at all four corners at rest, while scrolling, resizing and at scales 1.0, 1.25, 1.333. Repeat with `REFLUX_NATIVE_VIDEO_WINDOW=1`.

**Repository cross-references.** B-084 (`pictureClip`), B-100 (fallback square corners, Open), B-092. Windows counterpart: B2-007.

**Current source-code findings.**

- Integrated: the canvas is clipped with `pictureClip(placement.pictureRadius)` (`VideoSurface.kt:160`, used in `Main.kt`).
- Fallback: `LinuxVideoShape.kt` shapes the surface with rectangles minus the controls' holes; `SurfaceCorners` acts only on Windows, so corners stay square (B-100).

**Existing implementation.** Integrated clipping: `abc7533` (2026-11-24). Fallback: none.

**Existing tests and their coverage.** `LinuxVideoShapeTest`, `PictureRadiusTest`, `MiniPlayerTest`; `MiniPlayerWindowTest`; opt-in `MiniPlayerCornersWalkTest`, which needs Hyprland's `grim`/`hyprctl`.

**Previous verification evidence.** Physical CachyOS (2026-11-25): corners measured correct on the integrated path at the display's scale and 1.25. Ubuntu: rounded clipping **NOT TESTED** visually. Fallback: square, measured.

**Known limitations.** No corner-measuring tool for GNOME exists yet.

**Preliminary hypotheses.** *Unverified:* the report may be about the fallback, an earlier build, or the rim. B-100's proposed fix (cutting corners from the X shape) is untested.

**Dependencies.** Shares renderer files with B2-003, B2-006, B-100.

**Open research questions.** Which renderer was in use when it was seen? Does the docking animation expose it?

**Proposed investigation strategy.** Read the renderer line from `reflux.log`; capture Reflux's own window only; compute corner pixels per renderer, size and scale; then treat B-100 separately.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 1, 2026-11-29).** **Status:** Fixed (container and VM; the Ubuntu laptop pending).

- **Reproduced** on the fallback, by pixels: the film reached every corner pixel (0, 0, 0, 0). The integrated renderer was already round.
- **Fix** `405f139` (B-100): the corners are cut from the surface's X shape along the dock's curve. **After:** the film starts 5 px in on all four corners at three window sizes (container, WSL2, and the VM's forced fallback); on the integrated renderer in the VM, 6 px on all four at three sizes. Edges stay the film's own.
- **Not shown.** Corners while scrolling, at fractional scales, and through the docking animation. The integrated renderer's own negative control was not run.
- **Evidence.** Source: Passed. Automated: Passed (`LinuxVideoShapeTest`; pixel control failed before). VM or container: Passed. Emulator: Not applicable. Physical: Pending owner. Integrated: Passed (VM). Packaged: Not run. Released: No.

<a id="b2-006"></a>

### B2-006: Ubuntu player tooltips appear behind the video

| Field | Value |
| --- | --- |
| ID | B2-006 |
| Group and phase | A, Phase 1 |
| Platform | Ubuntu Linux |
| Priority | Low |
| Reported build | Unknown unless the quotation says |

**Status after Phase 1:** Fixed (container and VM; the Ubuntu laptop pending) (work record below).

**Status at Phase 0 (evidence-backed):** **Not Started.** Not reproduced on `beta-3`; a structural gap exists on the fallback.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platform: Ubuntu Linux.
>
> Priority: Low.
>
> Reported behaviour:
>
> Hovering player controls can display tooltips behind the video surface.
>
> Possible relationship:
>
> The older native video surface could cover Compose overlays.
>
> The integrated renderer may address this, but explicit acceptance evidence is not established.
>
> Investigation:
>
> - Inspect overlay layering.
> - Inspect Compose popup and tooltip windows.
> - Inspect native and integrated renderer z-order.
> - Test hover and focus behaviour.
> - Test fullscreen, mini-player and normal playback.
>
> Acceptance:
>
> - Tooltips always render above the video.
> - All relevant player controls are covered.
> - No clipping or hidden popup behaviour.
> - Integrated and fallback renderers are tested.

**Known reproduction steps.** Ubuntu: full player, rest the pointer on each icon for over 0.6 s; look at whether the label is above the picture. Repeat docked, fullscreen, and on the fallback.

**Repository cross-references.** No tracker entry. Related: B-084, B-058.

**Current source-code findings.**

- `HoverLabel` (`ui/.../components/Controls.kt:406`) is a Compose `Popup`, shown after 600 ms in pointer modality.
- On the fallback, only what is reported through `Modifier.cutsVideo()` shows through the native surface. The loader, top bar, menus, transport and cards report themselves; **`HoverLabel` does not** (searched at `95ad3e9`).
- On the integrated path picture and controls are one Compose scene; whether a Popup lands in the same layer is not verified.

**Existing implementation.** None specific.

**Existing tests and their coverage.** `PointerTest.anIconThePointerRestsOnSaysWhatItIsAndItsKey` (the label exists; not its layering). `VideoCutoutsTest` (cutout bookkeeping).

**Previous verification evidence.** None on layering.

**Known limitations.** Headless UI tests cannot show native z-order.

**Preliminary hypotheses.** *Unverified hypothesis:* the fallback (or the earlier two-window player) hid the Popup because it cuts no hole.

**Dependencies.** Shares `VideoCutouts`, `PlayerOverlay`, `LinuxVideoShape` with B2-003/B2-005. `Controls.kt` is shared with Phase 2: keep the change to the label.

**Open research questions.** Which Compose popup layer mode is in effect on desktop? Does it differ under the integrated renderer? On Windows?

**Proposed investigation strategy.** Capture Reflux's own window while hovering, on both renderers, per control and presentation; then decide between reporting the label as a cutout and another layer.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 1, 2026-11-29).** **Status:** Fixed (container and VM; the Ubuntu laptop pending).

- **Reproduced** on the fallback: half of a label's area was still the film. **Cause:** the label did not report its area to the shape, so the native picture stayed above it. **Fix** `405f139`: `HoverLabel` cuts the video as the controls do.
- **After:** 0 % film in the label's area for Minimize and Pause on the fallback (container, VM) and on the integrated renderer (VM). The Audio and Subtitles icons were not on screen in that film, so they and the other icons rest on the shared code and `VideoCutoutsTest`. Window edge, focus and fullscreen not walked.
- **Evidence.** Source: Passed. Automated: Passed (control failed before). VM or container: Passed for two icons. Emulator: Not applicable. Physical: Pending owner. Integrated: Passed (VM). Packaged: Not run. Released: No.

<a id="b2-008"></a>

### B2-008: SQLite snapshot write conflicts during library refresh

| Field | Value |
| --- | --- |
| ID | B2-008 |
| Group and phase | A, Phase 1 |
| Platform | Ubuntu/Linux, with investigation required across all platforms |
| Priority | High |
| Reported build | Unknown unless the quotation says |

**Status after Phase 1:** Fixed (automated, WAL on Windows and Linux, Android emulator stress, independent review; devices pending) (work record below).

**Status at Phase 0 (evidence-backed):** **Not Started; confirmed to occur on Windows as well.** One occurrence in the owner's desktop log matches the reported path.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platform: Ubuntu/Linux, with investigation required across all platforms.
>
> Priority: High.
>
> Reported behaviour:
>
> SQLite reports `SQLITE_BUSY_SNAPSHOT` during library refresh and metadata writes.
>
> Previously observed locations include:
>
> - `MetadataSync.store`
> - `LibraryQueries.upsertMetadata`
> - `Library.scanCatalog`
> - `PlanApplier.apply`
> - `insertItemIfAbsent`
>
> Technical background:
>
> A stale read snapshot can fail when promoted to a write transaction after another connection has committed.
>
> A busy timeout alone may not solve this.
>
> Investigation:
>
> - Inspect transaction boundaries.
> - Inspect all database connections and writer concurrency.
> - Inspect read-to-write transaction promotion.
> - Inspect refresh and metadata synchronization paths.
> - Identify whether multiple independent writers are operating concurrently.
> - Inspect rollback and retry behaviour.
> - Evaluate serialized writes, transaction redesign and whole-transaction retry.
> - Ensure operations are idempotent.
> - Examine whether partial library state can be left behind after a failed refresh.
>
> Acceptance:
>
> - Concurrent library refresh and metadata operations complete reliably.
> - No unexplained snapshot write conflicts.
> - Retry logic does not duplicate data.
> - Failed transactions roll back safely.
> - Database integrity is maintained.
> - Stress tests exercise concurrent operations and repeated refreshes.

**Known reproduction steps.** Not deterministic. Concurrent library refresh with other writes: start-up refresh plus availability checks, playback progress, downloads sync, metadata. A stress harness must be built in Phase 1.

**Repository cross-references.** No open tracker entry. History: `DownloadsUiTest` `SQLITE_BUSY` (Beta 1, CI 43873870448, a plain BUSY while opening a connection, not a snapshot conflict); `setPin` met `SQLITE_BUSY` in a read-then-write transaction and was made one conditional statement (VERIFICATION.md, "Phase 2").

**Current source-code findings.**

- Desktop opens `JdbcSqliteDriver` with WAL, `synchronous=NORMAL`, `busy_timeout=5000` (`library/src/jvmMain/.../LibraryDatabase.kt`). No transaction mode is set there.
- `Library.scanCatalog` (`Library.kt:218`) reads (the source row, the plan's inputs) and then writes inside one transaction; the first write is `PlanApplier.apply` → `insertItemIfAbsent` (`PlanApplier.kt:35`). `scanFiles`, `MetadataSync.store` (reads `metadataOf` in `retireOtherProvider` before `upsertMetadata`), `switchProfile`, `deleteProfile`, `changePin` and others have the same read-then-write shape.
- `LibraryPipeline`'s mutex serialises refreshes (and Identify) only, not progress saving, availability updates, settings, downloads or watch sync.
- No retry or serialised-writer mechanism was found. `AppState.refresh` reports "Refreshing the library failed" and shows `LIBRARY_NOT_UPDATED`. In `LibraryPipeline.watch`'s 30 s loop an exception from `refreshAvailability` or `refresh` is **not caught**.
- Android uses `AndroidSqliteDriver`, a different locking model.

**Existing implementation.** None.

**Existing tests and their coverage.** `LibraryPipelineTest` (joining refreshes), `RemovalDuringScanTest`, `SearchFreshnessTest`. No concurrent-writer stress test found; in-memory databases share one connection and cannot show this.

**Previous verification evidence.** **Owner's Windows log, 2026-11-22T20:37:47Z, released Beta 2 `ff98a0d`** (read 2026-11-29): one `SQLITE_BUSY_SNAPSHOT`, seven seconds after start, `Library.scanCatalog(Library.kt:218)` → `PlanApplier.apply(35)` → `insertItemIfAbsent`; a playback's audio output was reported eight seconds later. No other in that log (8 to 29 November).

**Known limitations.** One sample. `MetadataSync.store` was reported by the owner and is not in this log.

**Preliminary hypotheses.** *Unverified but consistent with the stack:* a transaction's read snapshot went stale before its first write. A busy timeout does not resolve that error.

**Dependencies.** **First in Phase 1.** Can cause B2-004 (lost reads) and B2-016 (a dead watch loop, a failed start-up refresh). Touches every writer; B-106 (construction order in `AppState`) stays Phase 3's.

**Open research questions.** Which writers overlap in practice? What does SQLDelight 2.4.1 with sqlite-jdbc 3.53.4.0 allow for immediate transactions? Would serialising block the UI thread? Nested transactions? Is Android affected?

**Proposed investigation strategy.** Write a failing stress test on a file database first (concurrent scan, metadata, progress, availability); compare immediate transactions, one writer, and whole-transaction retry for correctness, latency and nesting; verify idempotence and rollback with injected failures; run integrity checks.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 1, 2026-11-29).** **Status:** Fixed (automated, Windows and Linux; devices pending).

- **Reproduced.** 258 of 1,132 operations failed in a stress of the app's own paths on a file database (138 `SQLITE_BUSY_SNAPSHOT`, 120 `SQLITE_BUSY`); 196 in a second run; a deterministic read-then-write test failed every time. **Cause:** transactions began deferred, so one that read before its first write lost its snapshot to another writer, which no busy timeout can wait out.
- **Options compared.** `BEGIN IMMEDIATE` (chosen); one lock for all writers (17,375 operations, 0 failed, longest wait 1.5 s; not chosen, since it does not cover a second process); bounded retry (repeats side effects).
- **Fix** `167b96c`: `LibraryDriver` begins write transactions immediately, waits up to 15 s, and is left clean if a begin fails. **After:** 0 failures in 3 runs and in 1,000 scan cycles (14,906 operations, longest wait 3.6 s under that stress); an 11,000-item scan holds the lock 0.7 to 1.5 s. Killed process, injected failure part-way and failed begin leave a consistent library. Controls fail on the old driver.
- **Limits.** Disk full and read-only were not injected; UI-thread waits were not measured apart from the stress; Android already began its transactions so and was not stressed.
- **Evidence.** Source: Passed. Automated: Passed (`LibraryConcurrencyTest` 6). VM or container: Passed (WSL2, library 277, 0 failed, 1 skipped). Emulator: ordinary instrumented walks passed (36 on `Reflux_Phone`); stress not run. Physical: Windows development machine (tests); devices pending. Integrated: Passed. Packaged: Not run. Released: No.
- **Completion (2026-11-30).** Desktop, **WAL** (checked; a packaged library's header says the same): 19,495 operations over 1,000 scans, 0 failed; 80 scans three times, 0 failed; kills whole. The old driver in the same runs: 284 of 1,384 and 276 of 1,433 failed. Android tablet emulator (`LibraryStressOnDeviceTest`): 0 failed in every run that finished, the largest 25,068 operations, on its own file and on the installed application's library with its window open; three kills whole. **Android's library is not in WAL and has one connection: that is why it never had this failure, and its result says nothing of the desktop's fix.** A first control there assumed WAL and was replaced. Review: supported. **Evidence now:** Emulator: Passed (as Android's own soundness). The rest as above. Open: disk full, read-only.

<a id="b2-012"></a>

### B2-012: Android playback sometimes appears tiny with black bars on all four sides

| Field | Value |
| --- | --- |
| ID | B2-012 |
| Group and phase | A, Phase 1 |
| Platform | Android phones |
| Priority | Medium |
| Reported build | Unknown unless the quotation says |

**Status after Phase 1:** Blocked on the owner's film and phone; a separate Android shape fault found and fixed (work record below).

**Status at Phase 0 (evidence-backed):** **Blocked on evidence** (as B-088): needs the phone and an affected film, or a reproduction from generated media.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platform: Android phones.
>
> Priority: Medium.
>
> Reported behaviour:
>
> Video sometimes appears as a small rectangle surrounded by black bars on all four sides.
>
> Existing repository work:
>
> Repository B-088 records Android playback geometry issues, including the possibility of source windowboxing or a surface-buffer/display-size mismatch.
>
> Investigation:
>
> - Obtain screenshots and exact reproduction steps.
> - Identify affected media files.
> - Run FFmpeg crop detection where appropriate.
> - Inspect SurfaceFlinger layer buffer and display dimensions.
> - Inspect Media3 surface sizing and aspect-ratio calculations.
> - Determine whether the black borders are part of the actual source or introduced by the rendering pipeline.
> - Test different resolutions and aspect ratios.
> - Compare local files and Jellyfin streams.
>
> Acceptance:
>
> - Video occupies the correct display area for the selected scaling mode.
> - Source windowboxing is distinguished from application-introduced black bars.
> - No unexpected tiny video surface.
> - Different media aspect ratios are tested.
> - Physical Android acceptance is required where hardware is available.

**Known reproduction steps.** Play the affected film on the phone. Film and steps are **unknown**; "sometimes".

**Repository cross-references.** B-088 (Blocked), B-001 (surface attachment, Verified).

**Current source-code findings.**

- `MainActivity.VideoLayer` (`MainActivity.kt:587`): the surface is laid out at the video's aspect and given a fixed buffer of the decoded size (`setFixedSize(width, height)`), centred over black.
- `Media3Player.kt:159-170`: aspect = width × pixel ratio ÷ height; `videoSize` = width, height. Rotation metadata is not read (searched: no `unappliedRotationDegrees`).
- `videoSize` becomes null (`Media3Player.kt:210`), and the surface effect does nothing on null, so a kept surface holds its previous fixed size until the next size arrives.

**Existing implementation.** None for this symptom.

**Existing tests and their coverage.** `SurfaceHandoverOnDeviceTest`, `SurfaceContinuityOnDeviceTest`, `MediaMatrixOnDeviceTest`, `PictureInPictureTest`. None found checks displayed video bounds over many aspect ratios.

**Previous verification evidence.** Code analysis only (CACHY-007).

**Known limitations.** No device was attached on 2026-11-29. A windowboxed source would look identical.

**Preliminary hypotheses.** *Unverified:* a windowboxed source; a stale or mismatched fixed size (previous film, rotation, crop, or a resolution change in an adaptive stream).

**Dependencies.** Phone access; the film. Android-only files: no overlap with the Linux renderer.

**Open research questions.** Which film, what played before it, stream type, orientation, scaling mode?

**Proposed investigation strategy.** Generate a matrix (aspect, rotation, non-square pixels, windowboxed, mid-stream size change), play in sequences on the phone emulator, read SurfaceFlinger's layer sizes, then run the same on the phone; `cropdetect` on the owner's file.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 1, 2026-11-29).** **Status:** Blocked on the owner's film and phone; a separate Android shape fault found and fixed.

- **Matrix** (`VideoGeometryOnDeviceTest`, `Reflux_Phone` **emulator**, 1080 x 2400, judged by the screen's pixels): eight shapes in every-after-every order, the dock and back, rotation and fullscreen, all in their right bounds. A size change mid-stream is skipped there (its decoder never announces it).
- **The report's picture, produced on purpose:** a file with bars of its own (540 x 303, black on all four sides) looks exactly as reported, and there the bars are the source's. Whether the owner's film is such a file is not known (OD-6). A zoom to fill would be a feature.
- **Found and fixed** `8491834`: choosing tracks replaced the decoder's shape with the file's stored one, so a rotated film fell from 1080 x 1920 to 1080 x 609. The test failed before. This gives a band with black above and below, not the reported four sides.
- **Evidence.** Source: Passed (the rotated film only). Automated: Passed. VM: Not applicable. Emulator: Passed (13 tests; then 36 walks). Physical: Pending owner (phone and film). Integrated: Passed (emulator). Packaged: Not run (release build assembles). Released: No.

<a id="b2-016"></a>

### B2-016: Jellyfin incorrectly reported as disconnected during application startup

| Field | Value |
| --- | --- |
| ID | B2-016 |
| Group and phase | A, Phase 1 |
| Platform | All platforms using Jellyfin |
| Priority | High |
| Reported build | Unknown unless the quotation says |

**Status after Phase 1:** Fixed (automated, packaged Windows and Android emulator, independent review; devices pending) (work record below).

**Status at Phase 0 (evidence-backed):** **Not Started.** Not reproduced; several code facts could explain it; none is proven.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platform: All platforms using Jellyfin.
>
> Priority: High.
>
> Reported on: November 29, 2026.
>
> Reported behaviour:
>
> A Jellyfin server is already configured in Reflux.
>
> On approximately 90% of application launches, Reflux reports that Jellyfin cannot be reached.
>
> The Home screen displays a disconnected/no-connection logo over movies.
>
> The user is on the home network.
>
> If the user opens Sources and presses Refresh, Jellyfin connects and loads normally.
>
> Expected behaviour:
>
> Reflux should connect automatically during startup and accurately reflect source availability.
>
> Investigation:
>
> - Compare application startup source initialisation with manual Sources refresh.
> - Trace startup request sequencing.
> - Inspect network readiness and request timeouts.
> - Inspect endpoint selection and existing failover.
> - Inspect stale connection state and Home UI state.
> - Determine whether startup performs a one-shot request without recovery.
> - Inspect server availability and endpoint health checks.
> - Compare cold and warm launches.
>
> Important existing repository relationship:
>
> Repository B-003 already implements multiple Jellyfin endpoints, prioritising home-network addresses, using alternate endpoints such as Tailscale where configured, and retaining the last responding endpoint.
>
> There are automated tests for endpoint selection, but live two-address physical acceptance was outstanding in the previous evidence.
>
> Do not implement another retry mechanism without inspecting B-003 and the existing startup path.
>
> Acceptance:
>
> - Repeated launches on the home network connect automatically.
> - Home does not display a false disconnected state.
> - Temporary network/server unavailability is handled safely.
> - Connection recovers without requiring manual Sources refresh.
> - LAN and alternate endpoint behaviour remains correct.
> - Manual refresh and automatic startup behave consistently.
>
> This is distinct from B2-004, which concerns cross-device playback progress.

**Known reproduction steps.** With a configured Jellyfin server on the home network, start Reflux repeatedly (cold and warm); observe Home's not-connected marks; then Sources → Refresh. Reported on about 90% of launches. Number of addresses configured: **unknown**.

**Repository cross-references.** B-003 (several addresses; live acceptance outstanding), B-032 (badge), B-005, B-022 (start-up), B-074 (tests of a server going away), B-006 (metadata latency).

**Current source-code findings.**

- The badge is `MediaCard.offline` = entry availability UNAVAILABLE (`Models.kt:63`), read from the **persisted** `source.availability`; a new start shows the last session's value until something updates it.
- `AppState.start()` runs a full `refresh()` and `pipeline.watch` together. `JellyfinSource.availability()` probes `System/Info/Public` and turns **any** exception into UNAVAILABLE, unlogged.
- `Library.scan` sets UNAVAILABLE again if a catalog request throws `SourceUnavailableException`, and returns. Timeouts: connect 10 s, request 30 s (`JdkHttpFetcher.kt`; Android connect 10 s, read 30 s). Pages ask for media sources; the Windows audit saw a cold server take 170 s for a first sync and 8 s warm (B-097).
- `library.changes()` observes `anyPlayables` (tables `item`, `version`), **not** `source`; so an availability change alone does not advance `AppState.revision`. `AppState.refresh` calls `invalidate()` only after the whole pipeline (scan of every source, probing, metadata, artwork) ends; the watch loop's own refresh does not call it.
- Sources → Refresh is `checkSource` → `refresh(id)`: one source, then `invalidate()`.
- The watch loop visits sources one after another, every 30 s; a slow source delays the rest, and an exception can escape it (B2-008).
- `EndpointSelector` starts at the most preferred address in each run; which address last answered is kept **in memory only**.

**Existing implementation.** B-003 (`b58d1c4`): preference, stickiness, fail-over only on no answer, recheck at most once a minute.

**Existing tests and their coverage.** `EndpointSelectorTest`, `JellyfinEndpointsTest`, `JellyfinEndpointsLibraryTest`, `LibraryPipelineTest.reconnectedSourcesAreRescanned`, `SourcesUiTest`. None found starts with a persisted UNAVAILABLE and asserts what Home shows, and when.

**Previous verification evidence.** The owner's Windows log has no availability line (availability failures are not logged). VERIFICATION.md, Phase 1: B-003 not verified at two real addresses.

**Known limitations.** The two-address live setup is not available to the agent (CLAUDE.md).

**Preliminary hypotheses.** *Unverified hypotheses:* (H1) the stale persisted state stays on Home until the long first refresh ends; (H2) the first catalog request times out on a cold server and marks it unavailable; (H3) the network is not ready at the first probe; (H4) a preferred address that does not answer costs 10 s; (H5) the watch loop died; (H6) availability recovered in the database but Home was not told.

**Dependencies.** Read B-003 first; related to B2-008. B2-004's start-up scan depends on it. `AppState.kt` is shared with B-106 (Phase 3): Phase 1 keeps its change local.

**Open research questions.** Is the database UNAVAILABLE, or only the screen stale, when it is seen? How long until it clears by itself? Which address is tried? What do the server's logs show?

**Proposed investigation strategy.** Evidence first (temporary, redacted logging of each probe, address rank, latency and state write); reproduce with a fake server that is slow, refuses, or answers late, and a persisted UNAVAILABLE; a start-up timeline test; then many cold and warm starts against the live server; only then choose.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 1, 2026-11-29).** **Status:** Fixed (automated and live engine starts; app starts and devices pending).

- **Reproduced.** With the server as the only source, 4 of 5 new tests failed before the fix: the database said available while Home said not connected. **Causes:** last session's "unavailable" was shown as today's; a change of availability alone was not announced; one failed or slow first attempt was not asked again soon; a check that threw ended the watch.
- **Fix** `b5b25cc`: the remembered "unavailable" is forgotten at start (not "available" claimed), availability changes are announced, each source is watched by itself with a quick recheck (3 s, doubling), and a scan that fails re-asks. B-003's `EndpointSelector` is untouched. A real outage is still said, in bounded time.
- **Live** (engine, LAN, Windows): 20 of 20 starts available in 23 to 79 ms and never away. These are engine starts in one process, **not** the 20 cold and 20 warm starts of a packaged app that the matrix asks for.
- **Evidence.** Source: Passed. Automated: Passed (`StartupAvailabilityTest` 5, `LibraryPipelineTest`). VM or container: hosted Linux CI of `201af48`. Emulator: Not run for this. Physical: live engine on Windows only; app and devices pending. Integrated: Passed. Packaged: Not run. Released: No.
- **Completion (2026-11-30).** Packaged, corrected code, a throwaway server behind a proxy. **Windows** (a Windows desktop of its own, so nothing reached the owner's): 20 of 20 cold, 20 of 20 warm; 0 of 1141 readings falsely away while the server answered; a hanging server 2 of 2: said after 33 s and 33 s, back 2 s and 3 s after it answered; a refused sign-in is said. **Android** (minified release, phone emulator): 20 of 20 COLD, 20 of 20 WARM as Android reports them; 0 of 172 screen readings and 0 of 1633 pictures falsely away. Sources' Try again, and browsing while away, on Android only: nothing can be pressed on that Windows desktop. Cold is a killed process and warm a closed one on Windows; on Android they are its own words; no machine was restarted. **Control** `167b96c`: Windows fails where requests are held up (and passes the plainest case); Android fails cold and warm, still away at 40 s. Review: supported, R4 to R6 and N1 corrected (`563360c`, `b3a9568`). **Evidence now:** Emulator: Passed. Packaged: Passed (Windows; Android on an emulator). Physical: devices, and a live server, pending. Open: first address dead (B-003), several sources with one dead.

## Group B: controller, keyboard, focus, navigation and accessibility (Phase 2)

<a id="b2-009"></a>

### B2-009: Controller Sources/Menu button toggles the sidebar

| Field | Value |
| --- | --- |
| ID | B2-009 |
| Group and phase | B, Phase 2 |
| Platform | Desktop and supported controller/remote platforms |
| Priority | Medium |
| Reported build | Unknown unless the quotation says |

**Current status (evidence-backed):** **Implemented in source; automated; physical acceptance open.** Platform expectation to confirm with the owner.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platforms: Desktop and supported controller/remote platforms.
>
> Priority: Medium.
>
> Reported requirement:
>
> The controller's Sources/Menu button toggles between the normal sidebar and compact icon-only sidebar.
>
> Existing work:
>
> The feature has been implemented in the Beta 3 source, with related repository B-091 work ensuring controller Start closes Quick View.
>
> Investigation:
>
> - Inspect the actual Beta 3 implementation.
> - Verify controller button mapping.
> - Inspect keyboard and remote equivalents.
> - Inspect interaction with Quick View and focus state.
>
> Acceptance:
>
> - Button toggles sidebar correctly.
> - Sidebar state is consistent.
> - Quick View closes as expected when required.
> - Physical controller and remote behaviour are verified where available.
>
> Do not duplicate an existing implementation.

**Known reproduction steps.** Controller Start (≡) while browsing at a desk (window 1200 dp wide or more): the sidebar shrinks to icons and back; with Quick View open it closes Quick View.

**Repository cross-references.** F-P1 (Fixed), B-091 (Fixed), CACHY-004.

**Current source-code findings.**

- `InputMapping.kt:32` maps START to `COLLAPSE_NAVIGATION` while browsing; `AppState.toggleNavigationCollapsed` keeps the choice (`navigation_collapsed`); the sidebar is 216 dp, or 76 dp shrunk.
- Only `NavigationStyle.SIDEBAR` collapses. **On a tablet rail, television rail and phone bar Start opens Sources**, by decision (DECISIONS.md, 2026-11-24). A remote's Menu opens Quick View on a card (INPUT_MODEL.md).
- Implemented in `d72862d` and `51762b4`; B-091's fix in `8265ea6`.

**Existing implementation.** Yes (above).

**Existing tests and their coverage.** `SidebarCollapseTest` (5), `QuickViewUiTest.aControllersStartClosesQuickView_withoutTouchingTheSidebarOrSources`, `DirectionalInputTest`, `InputTest`.

**Previous verification evidence.** Automated on Windows and hosted CI; Google TV emulator for Quick View closing; controller buttons read (not pressed) on physical Linux.

**Known limitations.** No recorded walk with a person pressing a physical controller.

**Preliminary hypotheses.** None.

**Dependencies.** Shared focus and `AppState.dispatch` with every Phase 2 issue.

**Open research questions.** Does the owner expect a collapse on television and tablet rails? What is the "remote equivalent"?

**Proposed investigation strategy.** Verify only: do not reimplement. Controller walk (Windows; TV emulator), state across restart and pages, interaction with Quick View, the keyboard and the player.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 2, 2026-11-30).** **Status:** Fixed before this phase; not walked by a person. Nothing changed but that the sidebar's size is now one motion with the page (F-008) and is heard (F-007). `SidebarCollapseTest`, `QuickViewUiTest` green. **OD-3 decided by the owner (2026-12-01): rails and televisions keep opening Sources;** kept by `SidebarCollapseTest.whereThereIsNoSidebarStartStillOpensSources` (a rail), `QuickViewUiTest.aRemotesMenuOnACardOpensIt_butAControllersStartStillOpensSources` (a television), `AppStateTest`, and on emulators. No person has pressed the button. Emulator (2026-11-30, `startShrinksTheSidebarOrOpensSources`): passed on `Reflux_Tablet` (a sidebar; the same element keeps focus through six presses), `Reflux_Tablet7` and `Reflux_TV` (a rail: Sources, and B back; a television's B goes to the navigation first). Again on `efd152a` and on `662efc7` (2026-12-01): passed on the three emulators. Physical: Pending. Packaged: Not run. Released: No.

<a id="b2-013"></a>

### B2-013: Complete Xbox-style on-screen keyboard redesign

| Field | Value |
| --- | --- |
| ID | B2-013 |
| Group and phase | B, Phase 2 |
| Platform | Desktop, Android TV, Fire TV and tablet |
| Priority | High |
| Reported build | Unknown unless the quotation says |

**Current status (evidence-backed):** **Open by the owner's word.** B-085's "Fixed" is an implementation status, not acceptance.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platforms: Desktop, Android TV, Fire TV and tablet.
>
> Priority: High.
>
> Reported requirement:
>
> The on-screen keyboard should have a compact, coherent Xbox-style design and interaction model.
>
> Requirements:
>
> - Compact layout.
> - Correct Shift placement.
> - D-pad navigation.
> - Left-stick click activates Shift.
> - LT activates symbols (`&123`).
> - Space.
> - Backspace.
> - Enter.
> - Search results remain visible.
> - No duplicate text-entry field.
> - No excessive whitespace.
> - Mouse, physical keyboard and controller remain usable.
>
> Existing repository relationship:
>
> Repository B-085 records an earlier compact keyboard implementation, but the owner explicitly stated that the complete redesign remains open and has not been accepted.
>
> Do not close this issue based solely on B-085's existing status.
>
> Investigation:
>
> - Inspect keyboard layout and composables.
> - Inspect controller event handling.
> - Inspect focus traversal.
> - Inspect interaction with text fields and search results.
> - Compare desktop, tablet and TV layouts.
>
> Acceptance:
>
> Perform complete keyboard-entry walks on desktop, TV and tablet, including Shift, symbols, deletion, spaces, Enter and navigation.

**Known reproduction steps.** Open Search with a controller, press A on the field; type, Shift, symbols, erase, space, done; look at the results.

**Repository cross-references.** B-085 (Fixed, not accepted), B-087, B-023, B-051, B-054, B-064, B-065, F-P4, B-011. CACHY-005.

**Current source-code findings.**

- `RefluxKeyboard.kt` (panel as wide as its keys, unit 56 dp desk, 50 dp television), `state/Keyboard.kt` (`KeyboardSession`), `state/KeyboardLayouts.kt` (ten-column grid with an Erase, Space, Done column; Shift at the bottom left; &123), `TextEntry.kt`.
- `InputMapping.kt` TEXT_ENTRY: left-stick press = Shift, LT = symbols, X erase, Y space, LB/RB cursor, Start done. **The controller grid's Enter is the key called Done.**
- The field is repeated only where the panel would cover it.
- Docked at the foot by decision (DECISIONS.md, 2026-11-24).

**Existing implementation.** B-085 in `d72862d` (2026-11-24).

**Existing tests and their coverage.** `KeyboardRendersTest` (6), `KeyboardTest`, `KeyboardWalkTest`, `KeyboardSessionTest`, `KeyboardLayoutsTest`, `AdaptiveKeyboardTest`, `PointerKeyboardTest`, `InteractionContractTest`.

**Previous verification evidence.** Renders in `docs/verification/cachyos-audit/` (before and after); emulator look in the Windows audit. No controller walk on television, tablet or desk recorded for this design.

**Known limitations.** The reference Xbox screenshot was **not available** to the CachyOS session and is not in the repository. Follow the interaction and proportions; do not copy another company's artwork.

**Preliminary hypotheses.** None.

**Dependencies.** `RefluxKeyboard.kt` is shared with B2-014: one implementer. Text entry must keep F-P4's and D5's rules.

**Open research questions.** What exactly did the owner find incomplete? Which reference? Is "Done" the required Enter? Is the desk (pointer) keyboard in scope?

**Proposed investigation strategy.** Measure the current panel against each listed requirement on four layouts (render and device), produce a gap list, confirm the gaps with the owner if a reference is still missing, then design.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 2, 2026-11-30).** **Status:** Fixed in source; the owner's look pending (OD-4 unanswered, no reference). Gaps found: Space a small key at the right, Enter called Done, erasing in two places, a row of hints under the keys. **Change** `3ff8f6c`, `8e60318`: an Xbox keyboard's order, buttons on the keys, Down to the key beneath (average 3.9 presses between keys, worst 8). Left-stick Shift, LT symbols, Space, Backspace, Enter, results in sight, no second field: `TypingWalkTest` on desk, television, tablet and phone screens (in the harness; no remote's walk). Renders looked at by the implementer. Emulator (2026-11-30): `aControllerWritesAWholeText` passed twice on `Reflux_TV`, `Reflux_Tablet` and `Reflux_Tablet7`; `aRemoteTypesOnTheControllersGrid` 5 of 5 on `Reflux_TV`. Again on `efd152a` and on `662efc7` (2026-12-01): passed on the three emulators. **The owner's acceptance: not given.** Physical: Pending. Packaged: Not run. Released: No.

**Work record (RC 1 Part 2, Phase One, C2, 2026-12-04).** Measured requirement by requirement on the code and on renders at desk (1440 × 900), tablet (1280 × 800, 960 × 600), phone (412 × 915 and sideways) and television (960 × 540), large text included (`KeyboardPlacementTest`, `KeyboardRendersTest`, `TypingWalkTest`, `KeyboardLargeTextTest`). Compact: the panel is as wide as its keys (692 × 284 dp at a desk, 620 × 266 on a television, 388 × 364 on a phone). Shift at the foot's left with LS on it; LT the `&123` page; Space a long bar with Y; Backspace (X) and Clear at the right; Enter (≡) at the foot's right; D-pad: every key within 9 presses of every other (`everyKeyIsWithinAFewPresses`). No second field where the field is in sight (Search on every layout); the field is repeated only where the panel must cover it (a television's sign-in form, the designed fallback). Mouse, a desk's keyboard and a controller: the existing walks pass. **No objective gap was found in the keyboard itself.** What remains is placement: on a television, and in short desk or tablet windows, the docked panel covers most of the first row of results, which is the placement question of section C1 (left open for the developer's decision). **Status unchanged:** open by the developer's word; not accepted; OD-4's questions in [PHASE-ONE-RESULT.md](../../roadmap/releases/rc-1/PHASE-ONE-RESULT.md#6-b2-013-and-b2-014).

<a id="b2-014"></a>

### B2-014: Dedicated compact PIN keypad

| Field | Value |
| --- | --- |
| ID | B2-014 |
| Group and phase | B, Phase 2 |
| Platform | All relevant platforms |
| Priority | Medium |
| Reported build | Unknown unless the quotation says |

**Current status (evidence-backed):** **Open by the owner's word.** B-086's "Fixed" is an implementation status, not acceptance.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platforms: All relevant platforms.
>
> Priority: Medium.
>
> Reported requirement:
>
> The PIN entry interface should have a dedicated compact numeric keypad.
>
> Requirements:
>
> - Proportional layout.
> - No excessively wide empty panel.
> - Correct focus order.
> - No duplicate PIN field.
> - Touch, mouse and controller operation.
>
> Existing repository relationship:
>
> Repository B-086 records an earlier compact PIN implementation, but the owner explicitly stated that the issue remains open and has not been accepted.
>
> Do not treat B-086 as proof of completion.
>
> Acceptance:
>
> - PIN entry works through all supported input methods.
> - Focus moves correctly.
> - Layout is compact and proportional.
> - No duplicate or unnecessary input elements.
> - Physical and emulator behaviour is recorded.

**Known reproduction steps.** Open a profile with a PIN (use a test profile; never the Pad 7's Main). Enter, erase, wrong PIN, cancel, by controller, mouse, touch, keyboard.

**Repository cross-references.** B-086 (Fixed, not accepted), B-019 to B-021, B-049, B-060. CACHY-006.

**Current source-code findings.** `RefluxKeyboard.kt` with `InputKind.PIN`: three by four and Done (`KeyboardLayouts.kt:89`), unit 68 dp desk, 60 television, 76 phone; panel sized to its keys; no copy of the gate's field. Gate: `ProfilesScreen.kt`, `AppState.profileGate`.

**Existing implementation.** B-086 in `d72862d`.

**Existing tests and their coverage.** `KeyboardRendersTest` (`pin-pad-desk`, `pin-pad-tv`, `pin-gate-desk`), `InteractionContractTest.aPinIsEnteredWithAControllerOverTheQuestionOfWhoIsWatching`, `ProfileSecurityTest`, `ProfilesUiTest`.

**Previous verification evidence.** Renders `pin-pad-*.png`, `pin-gate-after.png`. No device walk recorded.

**Known limitations.** The Pad 7's Main PIN is never guessed, cleared or changed (CLAUDE.md).

**Preliminary hypotheses.** None.

**Dependencies.** One file with B2-013; do together.

**Open research questions.** What is missing from B-086? Which key takes focus first? The phone layout?

**Proposed investigation strategy.** The same gap analysis as B2-013; security behaviour (attempt counting, waiting) must be untouched.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 2, 2026-11-30).** **Status:** Fixed in source; the owner's look pending. The pad is as it was in size and focus, its buttons on its keys, Close named beneath; a first mouse press no longer moves the keys from under itself. Controller, mouse, touch and typing: `TypingWalkTest.aPinByEachInput` (harness). Security untouched. Emulator (2026-11-30): `aControllerEntersAPin` passed on `Reflux_TV`, `Reflux_Tablet` (twice each) and `Reflux_Tablet7` (once). Again on `efd152a` and on `662efc7` (2026-12-01): passed on the three emulators. **The owner's acceptance: not given.** Physical: Pending. Packaged: Not run. Released: No.

**Work record (RC 1 Part 2, Phase One, C2, 2026-12-04).** Measured against each listed requirement. Compact and proportional: 224 × 294 dp at a desk, 200 × 264 on a television (with B-134's fix; 327 tall before it, while it repeated the field), 248 × 318 on a phone, digits three across (`compact()`: no wider than 260 dp, aspect 0.8 to 1.6). Focus starts on 1; the D-pad moves through three columns, Clear, 0 and Erase, then Done across the width; touch, mouse, a desk's keyboard and a controller enter a PIN (`aPinByEachInput`). **Gap found and fixed: [B-134](../../BETA-BUG-TRACKER.md#b-134).** On a television the docked pad covered the gate's own field and so repeated it (a duplicate PIN field), and at a desk it covered Forgot PIN; the gate now keeps to the room above the pad (`theGateKeepsItsFieldAboveThePadOnEveryScreen`, failing before the fix). PIN checking, attempts and waiting are untouched; no real profile's PIN was used (test profiles "Sam" and "Placement test" in the harness). **Status unchanged:** open by the developer's word; not accepted. Emulator and physical runs of this change: not done in this phase.

<a id="b2-015"></a>

### B2-015: Desktop trackpad scrolling lacks natural momentum

| Field | Value |
| --- | --- |
| ID | B2-015 |
| Group and phase | B, Phase 2 |
| Platform | Desktop Windows and Linux; exact devices to be established |
| Priority | Medium |
| Reported build | Unknown unless the quotation says |

**Current status (evidence-backed):** **Not Started.** No scroll-momentum handling of Reflux's own was found in the source.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platforms: Desktop Windows and Linux; exact devices to be established.
>
> Priority: Medium.
>
> Reported behaviour:
>
> Trackpad scrolling follows the finger movement but stops abruptly.
>
> Expected behaviour:
>
> Natural deceleration and momentum after the user releases the trackpad.
>
> Investigation:
>
> - Inspect current Compose Multiplatform version.
> - Inspect native OS scroll event handling.
> - Inspect precision touchpad event paths on Windows.
> - Inspect Linux touchpad event handling.
> - Inspect nested scroll containers.
> - Determine whether native momentum information is available.
> - Inspect relevant Compose Multiplatform limitations, including previously discussed CMP-1610, and verify current applicability.
>
> Acceptance:
>
> - Natural deceleration after a swipe.
> - No artificial or excessive momentum.
> - Mouse-wheel behaviour remains correct.
> - Nested scrolling works.
> - Test Windows precision touchpad and Linux touchpad separately.
>
> Do not claim access to native gesture information without verifying it.

**Known reproduction steps.** Two-finger swipe on Home, a row, Details and lists; release mid-swipe. Devices **unknown** ("to be established").

**Repository cross-references.** No tracker entry. B-048 and B-073 touch scrolling.

**Current source-code findings.**

- Compose Multiplatform 1.12.1 (`gradle/libs.versions.toml`), Skiko 0.150.1 (the Ubuntu report). Scrolling is Compose's own; search found no scroll or fling handling in the product except the player's wheel volume (`PlayerOverlay.kt:265`) and `PullToRefresh`.

**Existing implementation.** None.

**Existing tests and their coverage.** `PointerTest.theWheelScrollsThePageAndTheNavigationBarIsSolid`; `WindowHarness` synthesises wheel events, not precision-touchpad streams.

**Previous verification evidence.** None.

**Known limitations.** Whether the development machine has a precision touchpad is **not established**. CMP-1610's current state was **not checked** in Phase 0.

**Preliminary hypotheses.** *Unverified:* the toolkit delivers wheel events with no gesture phase, so neither Compose nor Reflux knows when the fingers lift; Windows may itself send inertia events.

**Dependencies.** A global scroll change affects every page: isolate it; coordinate with `FocusScrollInsets` (B2-017).

**Open research questions.** What events arrive after release on Windows and on X11/XWayland? How does Compose 1.12.1 animate them? Is a newer Compose a fix (a dependency upgrade needs its own risk review: `SkikoGl` pins Skiko)?

**Proposed investigation strategy.** Record raw events (type, precise rotation, timing) on a physical touchpad before and after release, per OS; read the Compose source for the version in use; decide between accepting the platform, an upgrade, and app-side deceleration with strict bounds.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 2, 2026-11-30).** **Status:** Investigating; **decision recorded (2026-11-30, by the specification): no change without a physical recording**, which is the owner's. **No change, and none without a recording.** Read in Compose 1.12.1's classes: `MouseWheelScrollingLogic` tracks velocity, and there is a `TrackpadScrollingLogic`; which of them a trackpad reaches here is not known. This machine has a precision touchpad, enabled, so events can be recorded; that takes a person's fingers. CMP-1610: a search found nothing about it; not checked at its own address. Emulator: see VERIFICATION.md, Beta 3 Phase 2. Physical: Pending. Packaged: Not run. Released: No.

<a id="b2-017"></a>

### B2-017: Controller scrolling cuts off media card labels

| Field | Value |
| --- | --- |
| ID | B2-017 |
| Group and phase | B, Phase 2 |
| Platform | Controller-driven UI, including TV and desktop |
| Priority | Medium |
| Reported build | Unknown unless the quotation says |

**Current status (evidence-backed):** **Not Started.** A structural explanation exists in code; unproven.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platform: Controller-driven UI, including TV and desktop.
>
> Priority: Medium.
>
> Reported behaviour:
>
> When scrolling through media cards with a controller, the poster becomes visible but the title or metadata below it can remain cut off.
>
> Expected behaviour:
>
> The entire focused media card should be visible, including poster, title and relevant metadata.
>
> Investigation:
>
> - Inspect lazy-list scrolling and bring-into-view behaviour.
> - Inspect focus bounds and card dimensions.
> - Inspect scroll calculations.
> - Determine whether scrolling only considers the poster bounds.
> - Inspect different card layouts and screen sizes.
>
> Acceptance:
>
> - Entire focused card is visible.
> - Titles and metadata are not clipped.
> - Works when scrolling upward and downward.
> - Works with different card heights and display sizes.
> - No excessive empty scrolling.

**Known reproduction steps.** Controller: move down through Home's rows and through a grid (Movies, Shows, See all) at several window heights; look at the title under the focused poster. Then upward.

**Repository cross-references.** No tracker entry. B-009 (Fixed), B-015 (Not Reproduced), B-013.

**Current source-code findings.**

- `PosterCard` (`Artwork.kt`): the focusable control is the poster (`Pressable`); title and caption are a separate column **below** it, and step down by the lift (`liftedBy`).
- Pages keep the focused control in view with `FocusScrollInsets(start = top chrome, end = bottom chrome + 8 dp)` (`RefluxApp.kt:545`; `InsetBringIntoViewSpec` in `Focus.kt`). No allowance for a caption below the control was found.
- Television Home places rows itself (`FocusScrollsNothing`, `HomeScreen.kt`); grids are `BrowseScreen.kt`.

**Existing implementation.** None.

**Existing tests and their coverage.** `CardLayoutTest.aFocusedCardsRingNeverCrossesItsTitleOrTheRowsTitle` (overlap, not visibility), `TelevisionTest`, `HomeFocusTest`. None found asserts that the caption is inside the viewport after a focus move.

**Previous verification evidence.** None.

**Known limitations.** Fake data and real text sizes differ; large-text settings matter.

**Preliminary hypotheses.** *Unverified hypothesis:* scrolling brings the poster's bounds into view and ignores the words.

**Dependencies.** Shares `Artwork.kt` and focus scrolling with B2-019 and B2-018: one implementer, in order.

**Open research questions.** Which screens? Is the ring's reach included? What of `WideCard` captions?

**Proposed investigation strategy.** Write the failing viewport test first (down, up, several sizes and layouts), then compare options (bring the whole card into view; a larger end inset; per-row placement), checking for over-scrolling.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 2, 2026-11-30).** **Status:** Fixed in source. **Cause:** what focus brings into view was the poster; the words are outside it. 126 of 267 focused cards were not whole (Home and Movies, five sizes, large text, television; down and up). **Fix** `b57c0fc`, `8e60318`: whatever in a card asks to be brought into view, all of it is, a poster's card with its lift (a wide card's lift and ring are not: P8). After: 0 of 298, and on emulators (`Reflux_TV`, `Reflux_Tablet`, `Reflux_Tablet7`; a remote and a controller) 129 of 129 whole, the pictures looked at. **They showed one thing more:** going up with a controller on a television, its hints covered the card's top (7 of 81 in the harness once it looked there); focus now stops beneath them. Nothing already in sight is scrolled (a loose bound). `CardFocusTest`. Emulator: see VERIFICATION.md, Beta 3 Phase 2. Again on `efd152a` and on `662efc7` (2026-12-01): passed on the three emulators. Physical: Pending. Packaged: Not run. Released: No.

<a id="b2-018"></a>

### B2-018: Home cannot reliably receive focus from the sidebar

| Field | Value |
| --- | --- |
| ID | B2-018 |
| Group and phase | B, Phase 2 |
| Platform | Controller-driven UI |
| Priority | Medium |
| Reported build | Unknown unless the quotation says |

**Current status (evidence-backed):** **Not Started.** B-008 and B-072 fixed earlier forms; whether this is a regression, a remainder or an environment effect is unknown.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platform: Controller-driven UI.
>
> Priority: Medium.
>
> Reported behaviour:
>
> Home cannot reliably receive controller focus when navigating from the sidebar.
>
> Expected behaviour:
>
> Home should be a reliable and reachable navigation destination.
>
> Investigation:
>
> - Reproduce the exact issue.
> - Inspect Home focus restoration.
> - Inspect sidebar selection and focus transitions.
> - Inspect scroll state and lazy-list item availability.
> - Compare current behaviour against repository B-008.
> - Determine whether this is a regression, a related defect or an environment-dependent test failure.
>
> Acceptance:
>
> - Home can be focused reliably from the sidebar.
> - Focus remains visible and does not jump unexpectedly.
> - Navigation away and back restores expected focus.
> - Repeat navigation tests across different content states.

**Known reproduction steps.** From the sidebar choose Home, press Right, immediately and after a pause; from each other destination; with and without work in progress; with a source away; after playback. Build and device **unknown**.

**Repository cross-references.** B-008 (Fixed), B-072 (Verified by the owner, 2026-11-20), B-062, B-076, B-025, B-007, B-090.

**Current source-code findings.**

- `FocusEntry`/`RailFocus` and `rememberFocusReturn` (`Focus.kt`); Home offers the hero's Play, or Details where it cannot play (`HomeScreen.kt:273`).
- `WideCard` (Continue Watching) does **not** call `rememberFocusReturn`; `PosterCard` does.
- Home shows a loader or the empty state until `homeModel()` is read; the hero's Play is disabled while its work is not connected, which B2-016 could cause at start.
- B-072: Right waits up to about 1.5 s for the page's start.

**Existing implementation.** B-008 and B-072 fixes are in source (Beta 2).

**Existing tests and their coverage.** `RailEntryTest.rightFromTheSidebarEntersHomeHoweverSoonAfterChoosingIt`, `HomeFocusTest` (6), `HeroFocusTest`, `SidebarCollapseTest`, `NavigationTest`, `TelevisionTest`.

**Previous verification evidence.** `HomeFocusTest.everyRoundTripFromHomeComesBackUsable` failed once on hosted Windows with two test JVMs (B-079, run 44991408564); none recorded since with one JVM.

**Known limitations.** Tests use small fixtures that load fast.

**Preliminary hypotheses.** *Unverified:* a slow first read outlasts the wait; a Continue Watching card as the return point; the collapsed sidebar; a disconnected hero.

**Dependencies.** After Phase 1 (B2-016 changes Home's start-up states). Before B2-017/B2-019 edits to the same files.

**Open research questions.** Does it reproduce on `beta-3`? With a controller, a remote or keys? Collapsed or full sidebar?

**Proposed investigation strategy.** Matrix test over content states and delays with slowed library reads; trace `hasFocus`/`inChrome`; compare with B-072's delay table before touching anything.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 2, 2026-11-30).** **Status:** Fixed in source. **Reproduced:** 7 of 18 cells of display rate by read time failed, and 9 of 15 places left were not found again. **Causes:** the wait for Home's start was counted in frames (1.5 s at 60 Hz, 0.6 s at 144, 0.4 s at 240); and Continue Watching, See all and the featured title's buttons were not come back to. **Fix** `b57c0fc`, `8e60318`, `6b3629b`: time, up to ten seconds, ended by the viewer's next move in another direction, another page, a panel or another hand; a page scrolled from its start is entered where it is. After: all cells, all places, 100 of 100 entries (`HomeEntryMatrixTest`). Controls: without the cancel a viewer is pulled in; without entering as it is, never in. Not run: television, stick, remote in the matrix. Emulator (2026-11-30): `homeIsEnteredFromItsNavigationEveryTime` 60 of 60 entries, a remote and a controller, three emulators. Again on `efd152a` and on `662efc7` (2026-12-01): passed on the three emulators. Physical: Pending. Packaged: Not run. Released: No.

<a id="b2-019"></a>

### B2-019: Continue Watching thumbnail scaling is inconsistent with episode metadata

| Field | Value |
| --- | --- |
| ID | B2-019 |
| Group and phase | B, Phase 2 |
| Platform | Continue Watching UI |
| Priority | Medium |
| Reported build | Unknown unless the quotation says |

**Current status (evidence-backed):** **Not Started.** A structural difference between the two card types is visible in code.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platform: Continue Watching UI.
>
> Priority: Medium.
>
> Reported behaviour:
>
> The thumbnail zoom/scale does not match the episode title/metadata and focus outline.
>
> Expected behaviour:
>
> The thumbnail, metadata and focus outline should behave as one coherent media card.
>
> Investigation:
>
> - Inspect image scaling and clipping.
> - Inspect card layout measurements.
> - Inspect focus-border dimensions and transforms.
> - Inspect thumbnail and metadata animations.
> - Compare with other media-card implementations.
>
> Acceptance:
>
> - Thumbnail and metadata remain aligned.
> - Focus outline encloses the intended complete card.
> - No independent or inconsistent scaling.
> - Mouse hover and controller focus behave consistently.
> - No layout jumps during focus transitions.

**Known reproduction steps.** Focus and hover Continue Watching cards; watch the thumbnail, ring, title on the image and the words below through the transition.

**Repository cross-references.** No tracker entry. B-009, B-042, B-015.

**Current source-code findings.**

- `WideCard` (`Artwork.kt`): the 16:9 picture is a `Pressable` with `lift = 0.6`; it scales with its ring and the title drawn **on** the image. The caption and time left are a separate static column below.
- `PosterCard` moves its words with the lift (`liftedBy`); **`WideCard` does not**.
- `Pressable` scales its whole box by `graphicsLayer`, with the ring and clip inside it.

**Existing implementation.** None.

**Existing tests and their coverage.** `CardLayoutTest` (poster cards). No `WideCard` transition test found.

**Previous verification evidence.** None.

**Known limitations.** "Inconsistent with episode metadata" may mean the words below, the words on the image, or both.

**Preliminary hypotheses.** *Unverified hypothesis:* the static caption against a scaled picture is the mismatch seen.

**Dependencies.** Same file as B2-017; check every `WideCard` caller.

**Open research questions.** Should the whole card scale as one, or the words follow as posters do?

**Proposed investigation strategy.** Frame-by-frame bounds test of picture, ring and words through focus and hover on both cards; compare alternatives against DESIGN.md's motion rules.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 2, 2026-11-30).** **Status:** Fixed in source. **Cause:** the picture scaled with its ring and the words beneath were apart from it. **Fix** `b57c0fc`: a Continue Watching card is one thing to focus, its ring round all of it, lifted as one; followed frame by frame by focus and by hover (`CardFocusTest`), and looked at in a render. Emulator (2026-11-30): the pictures of `aFocusedCardIsWhole` looked at on three emulators. Again on `efd152a` and on `662efc7` (2026-12-01): passed on the three emulators. Physical: Pending. Packaged: Not run. Released: No.

## Group C: visual quality, performance, desktop integration and test reliability (Phase 3)

<a id="b2-001"></a>

### B2-001: Windows taskbar displays a long marketing description instead of the application name

| Field | Value |
| --- | --- |
| ID | B2-001 |
| Group and phase | C, Phase 3 |
| Platform | Windows |
| Priority | Low |
| Reported build | Unknown unless the quotation says |

**Current status (evidence-backed):** **Not Started.** Likely text source located in the build configuration and the built executable (below); not yet confirmed on the taskbar.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platform: Windows.
>
> Priority: Low.
>
> Reported behaviour:
>
> The Windows taskbar displays a long description similar to:
>
> "Reflux, a media player for your own..."
>
> instead of a concise application name.
>
> Expected behaviour:
>
> The taskbar should identify the application as `Reflux`.
>
> Investigation:
>
> - Inspect the native window title.
> - Inspect executable and application metadata.
> - Inspect taskbar identity and shortcut metadata.
> - Determine whether the problem comes from Compose, JPackage, Windows application identity or another source.
> - Verify packaged and development launches separately.
>
> Acceptance:
>
> - Taskbar displays the correct application name.
> - Window title and taskbar identity are consistent.
> - Packaged application behaviour is correct.
>
> Note: Although this is visually observable, its likely technical scope is application identity and platform integration. It is assigned to Group C in this programme, not Group A.

**Known reproduction steps.** Start a packaged Reflux on Windows (`Reflux.exe`) and look at its taskbar button: the label, the hover text and the right-click (jump list) entry. Which of the three the owner saw is **unknown**. The same from `./gradlew :desktop:app:run`, where the process is `java.exe`.

**Repository cross-references.** None in the tracker. BETA-3-TESTING.md listed "Windows taskbar identity" as not yet in the tracker.

**Current source-code findings.**

- The window title is already `Reflux` (`desktop/app/src/main/kotlin/dev/reflux/desktop/Main.kt:202`).
- `desktop/app/build.gradle.kts:119` sets the package `description = "Reflux, a media player for your own media"`, which matches the reported text.
- **Measured 2026-11-29 (Windows 11, read only):** three locally built `Reflux.exe` files (file versions 0.9.2, 0.9.31, 0.9.31) all have `FileDescription = "Reflux, a media player for your own media"` and `ProductName = "Reflux"`. The published Beta 2 executable was not unpacked.
- No AppUserModelID is set anywhere in `desktop/app/src/main` (searched: none). `packageName = "Reflux"`, `menuGroup = "Reflux"`.

**Existing implementation.** None.

**Existing tests and their coverage.** None asserts the executable's version resource or the taskbar identity. `LinuxDesktopEntryTest` covers Linux only.

**Previous verification evidence.** The version-resource reading above. No taskbar observation exists.

**Known limitations.** Windows caches display names per executable path, so a changed resource can look unchanged until the cache is refreshed or the folder is new. The same `description` value may be used by the Linux package.

**Preliminary hypotheses.** *Unverified hypothesis:* Windows shows the executable's FileDescription where no other application identity exists. Other causes (the second, transparent controls window; a pinned shortcut's own name) are not excluded.

**Dependencies.** None on other issues. Changing packaging metadata in `build.gradle.kts` affects artifacts: hand the result to Phase 4 (artifact metadata check).

**Open research questions.** Which taskbar element shows the text? Is it the same for the released Beta 2 zip? Does the controls window (`VideoOverlay`) appear as a second taskbar item while playing? Which other consumers read `description`?

**Proposed investigation strategy.** Build the archive to a new folder; read the version resource; observe label, hover and jump list with the owner's agreement to use the desktop; then compare the candidates (a short description only; an explicit AppUserModelID; both). Check the development run separately.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 3, 2026-11-30).** **Status:** Fixed; built (2026-11-30, Windows 11, `packageDesktopArchive`, not launched: the executable's FileDescription and ProductName are `Reflux`); **the taskbar's name read (2026-11-30, physical Windows 11, through UI Automation): from a folder Reflux had never run in, "Reflux - 1 running window".** From the build folder the old sentence was still shown: Windows keeps the name it once read for a path (MuiCache, read and not changed), so an installation that stays at its path, and a pinned shortcut to it, keep the old name until Windows reads it again. The packaged description, which jpackage writes as the executable's FileDescription, is `Reflux`; `packageDesktopArchive` reads it from the executable it packs and fails otherwise (the reading finds the old sentence in an executable built before). It is every package's description, not only Windows'. No AppUserModelID was set. Pending: the owner's look (hover, jump list, pinned), a development run (`java.exe`, unchanged). Released: No.

<a id="b2-007"></a>

### B2-007: Windows mini-player background corners clip inconsistently while scrolling

| Field | Value |
| --- | --- |
| ID | B2-007 |
| Group and phase | C, Phase 3 |
| Platform | Windows |
| Priority | Medium |
| Reported build | Unknown unless the quotation says |

**Current status (evidence-backed):** **Not Started.** Not reproduced.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platform: Windows.
>
> Priority: Medium.
>
> Reported behaviour:
>
> The mini-player video may have rounded corners while the black backing/background remains square at certain scroll positions.
>
> Investigation:
>
> - Inspect mini-player composition and background surfaces.
> - Inspect video and backing clipping.
> - Reproduce at different scroll positions.
> - Test resizing and display scaling.
> - Check whether the issue is related to a previous one-pixel clipping fix.
>
> Acceptance:
>
> - Video and backing use consistent rounded clipping.
> - No exposed square background.
> - No scrolling-related clipping changes.
> - Resizing and display scaling remain correct.

**Known reproduction steps.** Windows: play, dock, scroll the page behind the mini-player; look at all four corners at several positions, window sizes and display scales.

**Repository cross-references.** No tracker entry. Windows sibling of B2-005 and B-100; B-002 (monitors), B-056 (blank on close; **deferred, not to be pulled in**).

**Current source-code findings.**

- `SurfaceCorners.kt`: a `CreateRoundRectRgn` region on the native surface's window, remade after each reshape; hard-edged; one pixel larger because its right and bottom edges are exclusive.
- `Main.kt`: on Windows the surface is in a `SwingPanel` whose holder paints `DockGlass` in the cut corners; `MiniPlayerSurface` with `pictureRim` is in the controls window above.
- `MiniPlayer.kt`: the dock's own picture box is clipped `Shapes.large` over black.

**Existing implementation.** Corner region (DECISIONS.md, 2026-11-13).

**Existing tests and their coverage.** `SurfaceCornersTest` (geometry), `MiniPlayerWindowTest` (checks the region on Windows), `PictureRadiusTest`.

**Previous verification evidence.** `MiniPlayerWindowTest` passed on Windows in the 2026-11-24 audit; no scroll-position check recorded.

**Known limitations.** Needs the owner's desktop free; capture Reflux's own windows only (PrintWindow, which may not show the composed result).

**Preliminary hypotheses.** *Unverified:* the Swing holder or the clear area behind a moved SwingPanel is visible while scrolling; or the region lags a move by a frame.

**Dependencies.** Phase 1 owns `Main.kt`'s Linux branches and the Linux renderer; Phase 3 changes the Windows branch and `SurfaceCorners` only, after Phase 1's exit.

**Open research questions.** At rest or only during scrolling? Which scale? Does the dock itself move with scrolling?

**Proposed investigation strategy.** Instrument bounds and region per frame during scroll in a window test; then an on-screen look with the owner present.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 3, 2026-11-30).** **Status:** Fixed; physical Windows at two scales; a third scale and the owner's look pending. **Cause, the surface named:** the corners cut from the native picture show what its holder paints, one fixed colour (`DockGlass`, the glass over an empty page); the dock round it was glass, so over a bright page it lightened and the four corners stood out dark. It follows what is scrolled behind, not the scrolling: the same moving and at rest. Not the one-pixel region. **Reproduced and measured** (`MiniPlayerBackingWindowTest`, 224 looks: 40 bright and dark posters scrolled beneath, moving and at rest, two window sizes, the 125% and the 150% display): a corner was as much as **60** (of 255) from the dock beside it. **Compared:** painting the holder from what is behind (it cannot be seen there), the region's timing (not the fault), a flat backing. **Fix:** where the picture is the platform's own window (`Platform.flatDock`, Windows) the dock is that flat colour too, one value for both (`DockFlat`). **After: 0 in 224.** The unchanged code fails the test (60), the changed passes. Linux, Android and closing untouched. **It changes the look:** the Windows dock is no longer see-through: the owner's to judge. `MiniPlayerWindowTest`, `EmbeddedPlaybackTest`, `PlayerChromeResizeTest`, `DesktopShellTest` passed with it. **Not measured:** 100% scale (the display settings were not changed).

**Work record (Phase 3, 2026-12-01).** **100 %:** measured on physical Windows 11 with the toolkit's own scale set to 1 for the test's process (`-Dsun.java2d.uiScale=1.0`; no display setting was touched): **224 looks, worst 0**. The window suite's corner, dock and monitor classes pass (`5343382` and the Phase 3 code). L6: nothing behind the opaque dock is drawn and blurred any more (`509303a`; the same pixels within the rounding, `GlassTest`). **Pending:** the owner's look.

<a id="b2-010"></a>

### B2-010: Quick View takes 5–6 seconds for large TV series

| Field | Value |
| --- | --- |
| ID | B2-010 |
| Group and phase | C, Phase 3 |
| Platform | All platforms, with device-specific performance measurements |
| Priority | Medium |
| Reported build | Unknown unless the quotation says |

**Current status (evidence-backed):** **Implemented in source (B-082); device acceptance open.** Confirmed present on `beta-3`.

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platforms: All platforms, with device-specific performance measurements.
>
> Priority: Medium.
>
> Reported behaviour:
>
> Opening Quick View for a large TV series can take approximately five to six seconds.
>
> Existing repository work:
>
> Repository B-082 records a substantial optimisation:
>
> - 171-episode model construction improved from approximately 143–161 ms to 6–7 ms.
> - Shell cold timing improved from approximately 813 ms to 202 ms.
> - Shell warm timing improved from approximately 242 ms to 81–84 ms.
>
> However, actual Pad 7 and Fire TV performance acceptance remained outstanding in the earlier evidence.
>
> Investigation:
>
> - Verify the current optimisation is included in beta-3.
> - Re-measure cold and warm opening.
> - Inspect large-library and large-series behaviour.
> - Inspect rendering and model construction.
> - Measure on physical devices where available.
>
> Acceptance:
>
> - No regression in the measured optimisation.
> - Large series open within a reasonable measured time.
> - Pad 7 and Fire TV results are recorded separately.
> - No excessive recomposition or unnecessary repeated model construction.

**Known reproduction steps.** X on a large show (over 150 episodes): time from press to pane, cold and warm.

**Repository cross-references.** B-082 (Fixed), F-P3, B-069. CACHY-003.

**Current source-code findings.** `Library.showOutline` (`Library.kt:402`) and `quickViewModel` (`ui/.../state/Models.kt`, its `showOutline` call at line 380) are at `95ad3e9`; `QuickView.kt` last changed in `d72862d`.

**Existing implementation.** Yes.

**Existing tests and their coverage.** `QuickViewModelTest` (3), `QuickViewUiTest` (7); opt-in `QuickViewTimingTest`, `QuickViewWalkTest`.

**Previous verification evidence.** Physical Linux: model 143–161 → 6–7 ms (171 episodes); shell cold 813 → 202 ms, warm 242 → 81–84 ms (80 ms poll).

**Known limitations.** No Pad 7, Fire TV, phone or Windows timing. The details page still builds the full model (named in the ledger as the next slow screen; not this issue).

**Preliminary hypotheses.** None.

**Dependencies.** Physical devices. Re-measure after Phase 1 (database changes) and Phase 2 (focus changes).

**Open research questions.** What is "reasonable" on the Fire TV? Propose a budget with evidence; the owner accepts it.

**Proposed investigation strategy.** Verify only, unless a device measurement fails: the same method per device, at least 10 samples, cold and warm, recorded separately; profile before any further change.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record (Phase 3, 2026-11-30).** **Status:** Measured on the Pad 7; Fire TV pending. No change. **Method:** `QuickViewTimingOnDeviceTest` (opt-in, `-e quickViewTiming true`): a generated library of one show, 171 episodes in 8 seasons, no artwork, no lookups, the debug build of `2b5e48a` (`0.9.0-beta.2`, versionCode 90032) as `dev.rsxdevelops.reflux.qvtest.debug`; from `openQuickView` to its pane being in the accessibility tree, looked for without pause, a look costing 28 to 85 ms (medians of the runs), so the times are upper bounds by about one look. **Cold** is the first opening of a fresh process, three seconds after Shows came, not the start of the application.

| Physical Pad 7, HyperOS, Android 16 | n | min | median | 90th | max |
| --- | --- | --- | --- | --- | --- |
| Cold | 10 | 172 | 192 | 228 | 264 ms |
| Warm | 100 | 84 | 117 | 140 | 161 ms |
| `showOutline` alone | 100 | 5 | 5 | 15 | 45 ms |

By the side of B-082's physical Linux (cold 202, warm 81 to 84 ms, an 80 ms poll). **Not measured:** a real library with artwork, other work going on, a release build, Fire TV. The test build was removed; the beta and the debug build on the Pad had the same versions and install times before and after.

**Work record (Phase 3, 2026-12-01).** The owner attached the Pad 7 and the **Fire TV Stick 4K Plus**. The same test (`QuickViewTimingOnDeviceTest`, 171 episodes in 8 seasons, debug build as `…qvtest.debug` beside the others, which were as they were before and after), on the Phase 3 code:

| Physical | Lookups | Cold n, min, median, 90th, max (ms) | Warm n, min, median, 90th, max | `showOutline` median, max |
| --- | --- | --- | --- | --- |
| Fire TV Stick 4K Plus (Fire OS 8, Android 11) | off | 20: 718, **806**, 932, 949 | 200: 152, **239**, 292, 450 | 39, 63 |
| The same | allowed | 3: 715, 726, 797, 797 | 30: 191, 231, 297, 308 | 39, 49 |
| Pad 7 (HyperOS, Android 16) | off | 10: 187, **225**, 255, 255 | 100: 82, **115**, 134, 154 | 5, 38 |
| The same | allowed | 3: 180, 209, 234, 234 | 30: 90, 111, 143, 146 | 5, 38 |

Four further Fire TV runs are void: two were seen with the system's screensaver in front, and the two before the test said so failed the same way. A look costs 14 to 18 ms there (medians). The five to six seconds reported are not met on either. **Proposed budget, for the owner:** Fire TV cold 1.2 s, warm 0.5 s; Pad 7 cold 0.4 s, warm 0.25 s (each about a quarter over the worst seen). L7: the test says whether lookups are allowed and puts the library's setting back (`cf83e65`). **No change to the product:** no measurement failed. **Not measured:** a real library with artwork, a release build.

<a id="b2-011"></a>

### B2-011: Linux dock/taskbar Reflux icon and branding are inconsistent

| Field | Value |
| --- | --- |
| ID | B2-011 |
| Group and phase | C, Phase 3 |
| Platform | Linux desktop |
| Priority | Low |
| Reported build | Unknown unless the quotation says |

**Current status (evidence-backed):** **Implemented in source (B-083, B-102); the Ubuntu dock icon has not been looked at.**

**The owner's entry, verbatim** (reported and expected behaviour, investigation, acceptance):

> Platform: Linux desktop.
>
> Priority: Low.
>
> Reported behaviour:
>
> Reflux sometimes displays a generic icon rather than its proper branding in the dock or file manager.
>
> Existing repository work:
>
> B-083/B-102 implemented Linux desktop identity and desktop-entry management.
>
> Physical CachyOS dock and file-manager checks were performed. Ubuntu GNOME validation also confirmed creation of the desktop entry, but the dock icon was not explicitly inspected there.
>
> Investigation:
>
> - Verify packaged archive behaviour.
> - Inspect application ID and window class.
> - Inspect desktop entry creation and update rules.
> - Inspect icon path and installation behaviour.
> - Test fresh install and moved application folders.
> - Ensure user-created desktop entries are not overwritten.
>
> Acceptance:
>
> - Correct Reflux branding appears in the dock and file manager.
> - Window grouping is correct.
> - Existing user customisations are preserved.
> - Fresh packaged installation works.
> - Ubuntu and CachyOS behaviour is recorded.

**Known reproduction steps.** Extract the archive fresh; start; look at the dock and file manager; pin; move the folder; start again; edit and remove the entry; start again.

**Repository cross-references.** B-083 (Fixed), B-102 (Fixed), CACHY-001.

**Current source-code findings.** `LinuxWindowClass.kt` (class `reflux`), `LinuxDesktopEntry.kt` (per-user entry, managed mark, respects edits and removal), `packaging/linux/install-desktop-entry`.

**Existing implementation.** Yes (`d72862d`, `df7f80a`, `b3ba0f3`). In no released build.

**Existing tests and their coverage.** `LinuxDesktopEntryTest` (6).

**Previous verification evidence.** Physical CachyOS: dock and file manager showed the logo. Physical Ubuntu GNOME: entry valid, class `reflux`; **dock icon not looked at**.

**Known limitations.** CachyOS is retired. A VM look is a VM look.

**Preliminary hypotheses.** None.

**Dependencies.** Packaging (Phase 4). B-103 affects window-grouping expectations.

**Open research questions.** "Sometimes generic": which build and launch route? Development runs write no entry, by design.

**Proposed investigation strategy.** Ubuntu VM and, when offered, the laptop: look at the dock; moved folder; user-edited entry; fresh install.

**Acceptance criteria.** The quotation's acceptance list in full, plus this ID's rows in [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md).

**Work record.** *(Phase 3 writes here: reproduction, root cause and evidence, options compared, fix and commit, tests, platform results by kind, limitations.)*

## RC 1 Part 1 (2026-12-04)

Appended; nothing above is changed. Under the rules of DECISIONS.md, 2026-12-04, "RC 1 Part 1: how it is accepted", Linux is accepted in the Ubuntu QA VM and there is no manual testing; physical-only evidence is a limitation for V1.0's criteria 7 and 12. The tracker's [index](../../BETA-BUG-TRACKER.md#personal-issues-b2-001-to-b2-019) gives each issue's disposition; what Part 1 added:

- **B2-002:** a cause found and fixed. A playback started with the sound server down did not start (libmpv opened `sndio`); after the server returned, playback could stall. Proven with the VM's own libmpv, fixed in `935c4d4` (`ao=pipewire,pulse,alsa`), tracked as B-131 with B-108. In the VM on that build: the server stopped, the film started silently; the server back, the next episode's PipeWire stream was `[active]`. Verified (Linux VM). An outage *during* playback freezes the picture until the server returns (libmpv's output, either list) and is recorded as a limitation.
- **B2-003:** the integrated renderer in the VM draws picture and controls in one window and one scene (2026-12-04). Verified (Linux VM); Hyprland is not reachable (OD-5 settled by the VM rule).
- **B2-005:** the dock's corners are rounded on the integrated renderer in the VM (2026-12-04). Verified (Linux VM).
- **B2-006:** Phase 1's VM measurement stands. Verified (Linux VM).
- **B2-011:** the VM's dock shows Reflux's icon and groups its one window (2026-12-04), and a second launch adds no process or window (B-103). Verified (Linux VM).
- **B2-012:** Not Reproduced (the emulator matrix), with B-088; reopen with the film and phone (OD-6).
- **B2-013, B2-014:** OD-4 is still open. The keyboard and PIN pad as built (B-085, B-086) are kept, and their redesign is deferred to RC 1 Part 2, section C. A sizing defect reported at Part 1's start is B-129, fixed.
- **B2-015:** deferred. There is still no change without a physical recording of trackpad events.
- **B2-001, B2-004, B2-007 to B2-010, B2-016 to B2-019:** fixed on their recorded automated, emulator or measured evidence. The rest is physical (controllers, two devices, two Jellyfin addresses) and belongs to V1.0.

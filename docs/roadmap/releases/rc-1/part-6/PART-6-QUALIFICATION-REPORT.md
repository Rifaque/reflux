# RC 1, Part 6: Linux qualification report (2026-12-10)

The formal outcome of RC 1 Part 6, Linux Qualification and Stabilisation: what the evidence establishes, and whether Linux is ready to be part of `1.0.0-rc.1`. The plan: [PART-6.md](PART-6.md); the starting point: [PART-6-BASELINE.md](PART-6-BASELINE.md); every run: [PART-6-RESULTS.md](PART-6-RESULTS.md); the evidence: [docs/verification/rc-1-part-6-linux/](../../../../verification/rc-1-part-6-linux/README.md).

Made autonomously under the developer's delegation for Part 6. It decides this phase only: whether RC 1 is released, and with what, stays the developer's decision in Part 7.

## 1. Verdict

**PASS WITH DOCUMENTED LIMITATIONS**, for the scope in section 2.

**Why not FAIL:** B-159 is fixed and verified.
- **The defect:** dashes and coloured specks in the picture on Intel graphics. Part 6's first verdict, written the same day, was FAIL because of it. It was then:
  - reproduced on the developer's screen, first by the developer and then under capture;
  - located: two-plane frames drawn on Intel's OpenGL;
  - fixed in Reflux;
  - verified on the developer's own screen, server and films, in the order the developer played them.
- **Before and after:** the episode that showed it went from 10 corrupted plays in 10 without the fix to 0 in 10 with it, and 0 in 70 on-screen plays in all (section 9). The superseded verdict is recorded in DECISIONS.md, 2026-12-10.

**Why not PASS:**
- **B-161:** not reproduced in its exact condition, but not fixed: its cause was never found, and NVIDIA's libraries differ from Part 3's.
- **What the evidence leaves out:**
  - other Intel generations, AMD and NVIDIA rendering;
  - KDE Plasma and CachyOS (Part 5's VM results only);
  - the `.deb`'s `dpkg` lifecycle (Part 5's VM run; the packaging is unchanged since);
  - Plex;
  - a sound card's own timing.
- **Why these are limitations, not blockers:** each is stated in section 13 with its effect. None is a known serious defect in the qualified scope.

**The rest:**
- B-168 is found and fixed.
- B-165 is not reproduced on the physical machine.
- The window suites pass on GNOME and KWin.
- The package's payload launches, upgrades Beta 3's data and exits cleanly.
- Pointer-driven tests pass at four scales.

## 2. Qualified Linux scope

What Part 6's evidence supports, and no more:

| Scope | Qualified by Part 6 | Level |
| --- | --- | --- |
| Ubuntu 26.04.1, GNOME 50.1 on Wayland (Reflux through XWayland), Intel Arrow Lake rendering (Mesa 26.0.8), libmpv 0.41.0 | Playback through the integrated renderer, with Intel hardware decoding (`vaapi-copy`), local and streamed from Jellyfin; B-159's fix; full screen on the HDMI screen; pointer-driven window tests at scales 1.0, 1.25, 1.5 and 2.0; the package's payload | **Physical, on screen** (the developer's session, authorised for the B-159 incident) |
| The same machine | The full window suite; the native-window fallback; sound continuity (private sound graph) | **Physical, off-screen** (nested GNOME on the real GPU) |
| KWin 6.6.7 on Wayland (XWayland) | The full window suite; B-168's fix | **Physical, off-screen** (nested KWin) |
| Full screen on the 4K HDMI screen driven by NVIDIA while Intel renders (B-161) | B-161's condition: 0 to 4 drops in 4 minutes (Part 3: 60 and 89), with and without B-159's fix | Physical, on screen |
| NVIDIA rendering | **Not qualified**: NVIDIA's OpenGL could not be used in this boot (kernel and library versions differ). NVIDIA drove the HDMI screen throughout | — |
| Other Intel generations, AMD | **Not qualified**: B-159's fix applies to every Intel GPU, but was verified on Arrow Lake only | — |
| CachyOS (KDE Plasma 6.8.4, GNOME 51) and the Ubuntu QA VM | **Not run in Part 6** (the VMs are on the laptop's Windows installation; reaching them needs a reboot). Part 5's VM results stand as they were | — |
| Other distributions, desktops, physical KDE | **Not qualified** | — |
| The `.deb`'s install, upgrade, removal and purge by `dpkg` | **Not run in Part 6** (no root, VM or container). Part 5 ran it in the Ubuntu QA VM; `desktop/app/packaging/` is unchanged since, and Part 6's build has the same control data, maintainer scripts and lintian tags | Static checks and payload launches: physical, on screen |

## 3. The physical environment

**The machine:** the developer's laptop, booted from Ubuntu 26.04.1 on its external SSD; inventory in [PART-6-BASELINE.md, section 2.1](PART-6-BASELINE.md#21-physical-the-developers-laptop-ubuntu-on-the-external-ssd).
- **System:** kernel 7.0.0-44, GNOME Shell 50.1 on Wayland, desktop scale 2.
- **CPU and GPUs:**
  - Intel Core Ultra 7 255HX;
  - Intel Arrow Lake graphics (i915, Mesa 26.0.8 iris; iHD 26.1.2, VA-API 1.23 with HEVC Main 10);
  - NVIDIA RTX 5060 Laptop (595.99.02 kernel module against 595.112 libraries: its OpenGL not usable this boot).
- **Screens:**
  - the panel, eDP-1, 3840 × 2400 at 164.97 Hz, on Intel;
  - **HDMI-1, 4096 × 2304 at 143.85 Hz, on NVIDIA**, B-161's screen.
- **Software:** PipeWire 1.6.2, WirePlumber 0.5.13, libmpv2 0.41.0 (FFmpeg 8), OpenJDK 21.0.13.

**Two ways of running, kept apart:**
- **Off-screen (most of Stages 1 to 3).** The developer was using the machine, so runs went to environments built on it ([environments](../../../../verification/rc-1-part-6-linux/env/ENVIRONMENTS.md)):
  - a nested GNOME and a nested KWin rendering on the real Intel GPU with virtual outputs;
  - a private PipeWire graph with a null sink.

  The GPU, driver, CPU and libraries are physical, but nothing is scanned out, so these are **not** display-path results, and the timer-driven sink is **not** a sound card.
- **On screen (the B-159 incident and after).** The developer authorised control of the desktop. From then on, Reflux ran on the real session (`:0`), its window on the HDMI screen, with sound still going to the private graph.

## 4. Virtual environments

None ran: `Reflux-QA-Ubuntu-26.04` and `Reflux-QA-CachyOS` are VirtualBox VMs of the laptop's own Windows installation, which could not run without a reboot ([baseline, section 2.2](PART-6-BASELINE.md#22-the-qa-vms)). **No result in Part 6 is a VM result.** Part 5's VM results are unchanged, and are what CachyOS and KDE Plasma 6.8.4 rest on.

## 5. Issues and their final dispositions

| Issue | Priority | Final disposition | Basis |
| --- | --- | --- | --- |
| [B-159](../../../../BETA-BUG-TRACKER.md#b-159) Dashes and specks in the picture on Intel | High | **VERIFIED FIXED** (physical, on screen: Intel Arrow Lake, Ubuntu 26.04) | Reproduced on screen by the developer, then under capture (10 of 10 with the fix off). Cause narrowed to two-plane frames drawn on Intel's OpenGL. Fixed; regression tests; 0 corrupted in 70 on-screen plays and two 10-minute full-screen holds with the fix. Not verified on other Intel generations |
| [B-165](../../../../BETA-BUG-TRACKER.md#b-165) Sound breaking up | Not set | **VERIFIED NON-REPRODUCTION** (physical, private sound graph); the VM's condition **ENVIRONMENT UNQUALIFIED** | 33 Reflux plays: no gap in 32, one 21.3 ms gap in one; no device error. Standalone `mpv` on the same 5.1 AC-3 film at 4 cores: gaps in 2 of 3 runs (up to 491 ms). The VM's 118/7/3 errors a minute not seen. The VM itself not run |
| [B-161](../../../../BETA-BUG-TRACKER.md#b-161) Full-screen drops on the 4K HDMI screen | Medium | **VERIFIED NON-REPRODUCTION** (physical, on screen, its exact condition); not fixed | 4 runs of 5 minutes, B-159's fix off and on: 0, 4, 0, 0 drops after the first minute, where Part 3 had 60 and 89. NVIDIA's libraries are newer than Part 3's (595.112 against the 595.99.02 module); whether that is why is not established |
| [B-168](../../../../BETA-BUG-TRACKER.md#b-168) KWin's resizes never reach the content | Not set | **VERIFIED FIXED (KWin 6.6.7 nested on the physical laptop)**; not physical KDE, not Plasma 6.8.4 | Cause found in Java's X11 toolkit, fixed, tested with and without the fix; KWin window suite 180 tests, 0 failed |
| [B-167](../../../../BETA-BUG-TRACKER.md#b-167) KDE full-screen strip | — | Verified (Linux VM) in Part 5; unchanged, and its correction passes with B-168's fix | KWin suite |
| [B-160](../../../../BETA-BUG-TRACKER.md#b-160) Window tests on GNOME | Low | Verified (Linux VM) in Part 5; the GNOME suite here: 181, only `FirstRunTest` failing, then fixed (below) | Nested GNOME |
| Part 5 limitation: `FirstRunTest` under GTK's chooser | — | **VERIFIED FIXED (test harness)** | Java's GTK look drops a folder given in code; a person types or picks it and presses Open, which works; the harness now does that. Passed on GNOME and KWin |
| Part 5 limitation: `PlayerChromeResizeTest`'s pointer | — | **ACCEPTED LIMITATION (test)** | Its real pointer (XTest) asks the desktop for permission (GNOME's prompt in Part 5; under KWin the call blocks). Not a product defect; the test is unchanged and excluded only where it cannot run |
| Part 5 limitation: `BrowsingWindowTest`/`OfflineWindowTest` at 1280 × 800 | — | **ENVIRONMENT UNQUALIFIED** (not re-run; no VM at that size) | Part 5 |
| Native-window fallback (CachyOS GNOME's open item) | — | **Passed on GNOME (physical, off-screen)**; CachyOS GNOME itself not run | `EmbeddedPlaybackTest`, `MiniPlayerWindowTest` passed |
| M11, M15 (server-dependent) | — | **PASSED** (throwaway Jellyfin 12.4 on 127.0.0.1, physical, no display) | 10 engine live tests: 9 passed at first; the trickplay test then passed once the server had made its images |
| Plex playback | — | **BLOCKED** | No Plex account or token. Plex Media Server cannot be confined to 127.0.0.1 (it listens on every interface and announces itself on the network), which the developer's isolation rules forbid. `PlexConnector`'s unit tests run in CI |
| Scaling and pointer targets | — | **PASSED** (physical, on screen) at 1.0, 1.25, 1.5 and 2.0 | `BrowsingWindowTest` (mouse and controller) and `EmbeddedPlaybackTest` (mouse in the player), 3 of 3 at each scale, Reflux's scale read back from its log |
| VM suspend and resume | — | **BLOCKED** | No VM could run; suspending the physical host is outside Part 6's authority |
| Package lifecycle (install, upgrade, remove, purge, reinstall) | — | **ENVIRONMENT UNQUALIFIED** for `dpkg` itself (Part 5's VM run stands; packaging unchanged); static checks and payload launches **PASSED** | Section 12 |
| Desktop integration | — | **PASSED** (payload, on screen): window class `reflux`, title, the menu entry validated, each process gone within 2 s of its window closing | Section 12 |
| [B-031](../../../../BETA-BUG-TRACKER.md#b-031), [B-063](../../../../BETA-BUG-TRACKER.md#b-063), [B-100](../../../../BETA-BUG-TRACKER.md#b-100), [B-103](../../../../BETA-BUG-TRACKER.md#b-103), [B-142](../../../../BETA-BUG-TRACKER.md#b-142) | — | Unchanged (their physical checks were not part of Part 6's runs; B-142 needs a controller) | — |
| [B-101](../../../../BETA-BUG-TRACKER.md#b-101) A closed Reflux stayed running | — | Not reproduced in Part 6: every closed window's process ended, within 2 s for the package's launches | Section 12 |
| [B-139](../../../../BETA-BUG-TRACKER.md#b-139) Playback slows, sound ahead | — | Not reproduced in Part 6: in every timed play the position matched the clock (64.06 s after 63.3 s; 599.4 s after 600 s held) | B-165's runs, B-159's holds |

**No new issue:** none was found, so no ID was allocated, and the next free ID is still **B-170**.
- **The audio leak at the start of Stage 1:** the test's own routing, an incident, not a defect of Reflux ([results](PART-6-RESULTS.md#the-audio-leak-an-incident-not-an-issue)).
- **714 frames dropped at the start of one 2160p60 play with B-159's fix:** recorded under B-159, not as an issue. It did not happen in the three plays after it, and its cause is not established (section 9).

## 6. Root-cause findings

- **B-159: located, and the faulty step avoided.**
  - **Exonerated:** the decoder, copy-back, the pixel buffer and Mesa's compression.
    - The frames as decoded and copied back were identical in every play, corrupted ones included.
    - `opengl-pbo=no` changed nothing.
    - `INTEL_DEBUG=noccs` made the damage smaller, not rarer.
  - **What corrupts:** a frame in a **two-plane layout** (NV12, P010), drawn by libmpv in Skiko's OpenGL context on Intel's driver, is sometimes drawn from corrupted textures, whatever produced the frame: software-decoded frames converted to NV12 or P010 corrupt too. Three-plane frames never do.
  - **Why it looked like hardware decoding:** `vaapi-copy` always delivers two-plane frames.
  - **Why the earlier mitigation failed:** Part 3's `opengl-pbo=yes` rested on small comparisons on different days; on screen it made no difference (6 of 10 with it, 5 of 10 without).
  - **Why 160 off-screen plays saw nothing:** the nested GNOME, on the same GPU and driver, never showed it. What the real session adds is not established.
  - **Not established:** which part of Intel's driver corrupts two-plane textures. The research found no matching upstream report ([notes](../../../../verification/rc-1-part-6-linux/b159-incident/RESEARCH.md)).
- **B-168: found.**
  - Java's X11 toolkit takes KWin for a window manager that reparents, and drops every size from KWin until a reparenting that never comes under Wayland ("visible but not reparented, skipping").
  - Reproduced with a plain AWT frame and no Reflux code.
  - The same assumption makes Java guess its insets, which is probably B-167's source.
- **B-165: not reproduced as described.**
  - One 21.3 ms gap in 33 Reflux plays, in the most constrained condition.
  - Standalone `mpv` had more on the same film.
  - The VM's error rate was not seen on physical hardware.
- **B-161: not found.** The drops did not return in its exact condition, with or without B-159's fix. What changed since Part 3 is NVIDIA's libraries, waiting for a reboot to match the kernel module; whether that matters is not established.

## 7. Fixes and affected commits

All in Part 6's closing commit on `rc-1`, "fix(linux): draw Intel's two-plane frames as three planes (B-159); close RC 1 Part 6" `a604cb2`:

| Change | Files | Kind |
| --- | --- | --- |
| **B-159: two-plane frames converted to three planes before they are drawn, on Intel's OpenGL** (`vf=lavfi=[noformat=…]`) | `desktop/app/src/main/kotlin/dev/reflux/desktop/DesktopPlatform.kt` (`planarFilter`, `drawnByIntel`, `PLANAR_FILTER`) | Production fix, Linux integrated renderer on Intel only; `REFLUX_RENDER_PLANAR=no` turns it off |
| B-168: Java told KWin on Wayland does not reparent | `desktop/app/src/main/kotlin/dev/reflux/desktop/LinuxWindowManager.kt` (new), `Main.kt` | Production fix, Linux KWin on Wayland only; `REFLUX_KWIN_RESIZES=0` turns it off |
| `REFLUX_RENDER_PBO`, `REFLUX_RENDER_MPV` (diagnostics, like `REFLUX_RENDER_HWDEC`) | `DesktopPlatform.kt` | Production, inert unless set |
| `LinuxGlVideoTest`'s two B-159 tests, `KWinResizeTest`, `KWinMaximiseWindowTest` | `desktop/app/src/test/...` | Regression tests |
| The GTK chooser answered as a person does | `NativeDialogs.kt` | Test harness |
| Capture harness: screen choice; pointer movement; frames as decoded; a profile's own items and the plays before them; the drawn format read back | `IntegratedFrameCaptureTest.kt` | Test harness (opt-in) |
| Sound continuity analyser | `tools/qa/audio-continuity.py` | QA tool |

## 8. Test suites and results

| Suite | Where | Result |
| --- | --- | --- |
| `LinuxGlVideoTest` (with B-159's tests) | No display | 10, 0 failed |
| `KWinResizeTest` | No display | 5, 0 failed |
| Full window suite | Nested GNOME (physical, off-screen) | 181, 1 failed (`FirstRunTest`, fixed after: 3 of 3), 19 skipped |
| Full window suite (without `PlayerChromeResizeTest`) | Nested KWin 6.6.7 (physical, off-screen) | **180, 0 failed, 19 skipped** |
| Fallback (`REFLUX_NATIVE_VIDEO_WINDOW=1`) | Nested GNOME | 3, 0 failed, 1 skipped |
| Engine live tests (M11/M15) | Throwaway Jellyfin, no display | 10: 9 passed, the trickplay test failed (no images yet); re-run once they were made: 1, 0 failed |
| `BrowsingWindowTest`, `EmbeddedPlaybackTest` at scales 1.0, 1.25, 1.5, 2.0 | Physical, on screen | 3, 0 failed, at each |
| B-159 on-screen captures | Physical, on screen | Section 9 |
| `:desktop:app:check` (unit tests, detekt, third-party notices) | No display | 183 tests, 0 failed, 33 skipped (window tests need a display); BUILD SUCCESSFUL |
| Hosted CI | GitHub Actions | CI 48609387653: 19 jobs, all passed; release rehearsal 48609387870: passed (3 jobs, and the 3 that run only for a tag or a candidate skipped), on `a604cb2` |

The raw logs of the first four window-suite rows were lost when the session's temporary folder was cleared; their totals were read at the time ([earlier runs](../../../../verification/rc-1-part-6-linux/stage3/EARLIER-RUNS.md)).

## 9. Physical playback evidence

**B-159 on screen** ([incident evidence](../../../../verification/rc-1-part-6-linux/b159-incident/README.md)).

**The method:**
- Reflux runs on the developer's session, and each play is opened from its card.
- The plays before it are played for a few seconds and closed, as the developer went from film to film.
- Each play is sought to its position and paused. The drawn frame is read back from the window and compared byte for byte with the same frame decoded in software. A frame more than 500 pixels off is corrupted; clean frames differ by at most one level.
- Hardware decoding and the drawn format are read back from libmpv in every play.

| Run | Media, source | B-159's fix | Corrupted |
| --- | --- | --- | --- |
| The developer, 20:35 | An episode, streamed, after an H.264 film and a 10-bit HEVC film | before the fix | dashes over the whole picture (the developer's screenshot, kept on the laptop, not committed) |
| V1, V6 | Part 3's 10-bit HEVC film, local | before | 6 of 10, 6 of 10 |
| **P5** | **The episode, streamed, after the developer's two films** | **off** | **10 of 10** |
| **P6** | **the same** | **on** | **0 of 10** |
| P1, P2 | The episode, streamed, alone | off, on | 0 of 10, 0 of 10 |
| P4 | The 10-bit HEVC film, streamed | on | 0 of 10 |
| F2 | Part 3's film, local | on | 0 of 20 |
| S1 | 10-bit HEVC 2160p, synthetic, local | on | 0 of 10 |
| H2 | H.264 1080p, local | on | 0 of 10 (off, H1: 5 of 10) |
| E1, E2 | The episode and the 10-bit HEVC film, streamed, 10 minutes playing, full screen on HDMI | on | none of 20 window reads |

**The fix's cost**, on screen, 60 s playing, `REFLUX_PLAYBACK_TIMING`:

| Film | Pairs | Processor-seconds with the fix | Without | Frames dropped at output, with | Without |
| --- | --- | --- | --- | --- | --- |
| H.264 2160p60 | 4 | 78.6–83.2 | 58.1–60.9 | 714, 5, 1, 4 | 2, 0, 1, 1 |
| 10-bit HEVC 2160p 23.976 | 1 | 82.5 | 65.0 | 0 | 0 |

- **Processor time:** about a third of one core more at 2160p.
- **The decoder:** dropped nothing in any play.
- **The 714:** all in the first 20 s of the first play with the fix (the sound 0.5 s ahead at 10 s, then in step). Not repeated in three more plays; its cause is not established.
- **Decoding alone** (`mpv --vo=null --untimed`, 900 frames of 2160p60): 15.6 s with and without the conversion, so it does not limit the rate.

**Every timed play:** the film's position matched the clock.

## 10. Audio evidence

**How it was measured:**
- Each film's sound was a 997 Hz tone, recorded sample by sample from the private sink and checked for gaps and discontinuities.
- The analyser was calibrated: three 20 ms holes in a clean tone were all found.
- `pw-top` was read every 3 s, per node.

| Player | Runs | Plays | Gaps | Device errors |
| --- | --- | --- | --- | --- |
| Tone, all cores | 3 | 3 | 0 | 0 |
| `mpv`, all cores | 3 | 3 | 0 | 0 |
| Reflux, all cores | 3 | 9 | 0 | 0 |
| `mpv`, 4 cores, software decoding | 2 | 2 | 0 | 0 |
| Reflux, 4 cores, software decoding | 2 | 6 | 0 | 0 |
| `mpv`, 4 cores, hardware decoding | 3 | 3 | 0 | 0 |
| Reflux, 4 cores, hardware decoding | 4 | 12 | **1 (21.3 ms), in the first run** | 0 (the stream's own: 1, at the gap) |
| `mpv`, 4 cores, software decoding, **5.1 AC-3** | 3 | 3 | **3: 42.7 ms in two, then 490.7 ms** | **4, then 23** |
| Reflux, 4 cores, software decoding, **5.1 AC-3** | 2 | 6 | 0 | 0 |

- **Reading:** on this machine, the one condition that broke the sound broke it for `mpv` alone, more than for Reflux. Reflux adds nothing measurable.
- **Not covered:** the sound card's own timing, and listening by a person.

## 11. Rendering evidence

- **B-159:** section 9.
- **B-168:** with and without the fix, in the KWin where it was reproduced.
- **Full screen and the KDE strip:** `FullscreenBoundsTest` and B-167's correction pass on KWin.
- **Scales:** pointer-driven tests pass at 1.0, 1.25, 1.5 and 2.0 on the developer's session, Reflux's scale read back from its log at each forced scale (1.0 is the toolkit's own and is not logged).
- **B-161:** its exact condition on screen: 0 to 4 drops in 4 minutes after the first, draws at the film's rate, longest gap 84 ms ([evidence](../../../../verification/rc-1-part-6-linux/b161/)).

## 12. Packaging evidence

The qualification `.deb` was built with B-159's fix (`1.0.0-rc.1` for this check only; the project's version stays `0.9.0-beta.3`; SHA-256 `d9f7355e…`, in [the result](../../../../verification/rc-1-part-6-linux/pkg/result.txt)).

**Static checks:**
- `Version: 1.0.0~rc.1`, which sorts after `0.9.0~beta.3`.
- `Depends` includes `libmpv2`.
- `desktop-file-validate` clean.
- **Lintian:** the tags RELEASE.md lists as expected for a self-contained `/opt` package, and no other: the same tags and counts as the build before the fix.
- The maintainer scripts are identical to the earlier build's.

**Launched on screen from its payload,** on one throwaway home, in order:
1. Beta 3's payload;
2. this build over Beta 3's data;
3. this build again.

Each opened its window (class `reflux`, title "Reflux") within 3 s, and its process ended within 2 s of the window closing. The later launches started on the data the earlier ones left.

**Not done:** `dpkg -i`, upgrade, removal, purge and reinstall: no root, VM or container on this machine. Part 5 ran them in the Ubuntu QA VM, and the packaging is unchanged since.

## 13. Remaining limitations

| Limitation | Effect | Why not a blocker |
| --- | --- | --- |
| B-159's fix verified on Arrow Lake only | Other Intel generations are untested with it | It applies the same lossless conversion on every Intel GPU; no Intel GPU was shown to need two-plane frames |
| B-159's driver-level cause not established | A future driver could behave differently | The fix avoids the faulty input rather than relying on timing |
| B-159's fix costs about a third of a core at 2160p | Higher processor use on Intel | No decoder drops; decoding throughput unchanged |
| B-161 not fixed, only not reproduced | If its cause is NVIDIA's driver state, it may return after the laptop's next reboot | Medium; no stall; sound and sync unaffected even when it was seen |
| No VM | CachyOS and KDE Plasma 6.8.4 rest on Part 5's VM results | Part 6's changes there are B-168's fix, tested on KWin, and B-159's, which applies only where Intel draws (the VMs draw with VMSVGA) |
| NVIDIA rendering not exercised | — | NVIDIA's path (`auto-safe`, no filter) is unchanged by Part 6 |
| The `.deb`'s `dpkg` lifecycle | Not re-run | Part 5's VM run; packaging unchanged |
| Plex | Blocked | No Plex code changed in RC 1 since Part 5 |
| VM suspend | Blocked | — |
| Sound card timing | Not exercised | Reflux matched or bettered `mpv` on the same graph |
| `PlayerChromeResizeTest` | Cannot run under GNOME's or KWin's pointer permission | Not a product defect |
| The 1280 × 800 tests | Not re-run | Part 5 |

## 14. Release blockers

**None in the qualified scope.**

## 15. Part 7 prerequisites (Linux)

Before RC 1 includes Linux:
1. **Hosted CI green** on Part 6's commit: **met**, CI 48609387653: 19 jobs, all passed; release rehearsal 48609387870: passed (3 jobs, and the 3 that run only for a tag or a candidate skipped), on `a604cb2`.
2. **The release candidate's own `.deb`:** its `dpkg` install, upgrade from Beta 3, removal and purge, in the Ubuntu QA VM or on a machine with root. Part 6 could not run them.
3. **Optionally, B-161 after a reboot:** one 5-minute full-screen run on the HDMI screen once NVIDIA's libraries and module match again, to see whether the drops return. Its result does not change this verdict: B-161 is Medium.
4. **Optionally:** the developer's own look at the candidate on this laptop, playing films as on 2026-12-10. Not required by this verdict, which rests on byte-level captures of the same conditions.

Whether RC 1 is released, and with which platforms, remains the developer's decision.

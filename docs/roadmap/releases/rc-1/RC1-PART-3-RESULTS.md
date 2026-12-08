# RC 1, Part 3: results

The record of Part 3's first session ([the plan](RC1-PART-3-LINUX-QUALIFICATION.md), section 14). Every result is **physical Linux** (the developer's laptop) unless marked otherwise. No serials, network addresses, user names or credentials. Evidence: [`docs/verification/rc-1-part-3-linux/`](../../../verification/rc-1-part-3-linux/).

Results are one of: **PASS** (acceptance met, with evidence), **FAIL** (tested and failed), **BLOCKED** (could not be run, with the reason), **NOT RUN** (no test this session), **INCOMPLETE** (started; acceptance not yet met).

**Verdict of the session (2026-12-08): Part 3 is INCOMPLETE.** The package, the B-139 investigation, the 30-minute sustained run, hardware decoding per codec, the hybrid GPU (B-104) and the GameSir walk passed; B-158 (the screen locking during a film) was found, fixed and verified on the laptop; **B-159 (intermittent fixed dots in the picture with Intel hardware decoding in the integrated renderer) was found and is open, High**; and a set of checks was not reached (section 12).

**Second session, the bounded closeout (2026-12-08, afternoon; [section 13](#13-second-session-the-bounded-closeout-2026-12-08)).** B-159 was located (libmpv's per-playback picture texture, inside Reflux's own pixels) and mitigated (`641935e`, libmpv's `opengl-pbo`): from about 13 in 44 plays to about 1 in 41 to 46, but **not fixed**; it stays open, High, for the developer's decision. B-157 was resolved by documentation. C2 (30 min full screen) **failed** on dropped frames (B-161, new); A8, E10 (10 of 10), D4, D8, E8 and the developer's checks of subtitles, sound switching, keyboard and mouse passed; the final `.deb` (`94b14f4`) installed and B-158 held on it. Part 3 was INCOMPLETE at the end of that session.

**Final disposition (2026-12-08, the final Linux session): Part 3 is CLOSED administratively, with its unresolved risks carried forward** ([section 14](#14-final-disposition-and-part-4-handover)). It is **not** a pass of every check: C2 failed (B-161: the drops follow the HDMI screen, not `opengl-pbo`), B-159 (High), B-160 (Low) and B-161 (Medium) are open, and the deferred and blocked checks keep their status. No further Linux qualification, investigation or fixes under Part 3.

## Run

| | |
| --- | --- |
| Dates | 2026-12-08, one session (about 3 h 15 min) |
| Branch and commits tested | `rc-1` at `b338c38` (Part 2's close; first install) and `5e2b2a2` (B-158's fix; everything after the lifecycle) |
| `.deb` tested | `reflux-0.9.0-beta.3-linux-amd64.deb` (package version `0.9.0~beta.3`), local builds on the laptop: `b338c38` (+ the uncommitted inventory fix, logged as "modified"), SHA-256 `aeffb306…e91b`; `5e2b2a2` (clean), SHA-256 `d6139a5b…fa01` ([package/](../../../verification/rc-1-part-3-linux/package/)) |
| Older `.deb` for the upgrade | **Test-only**, named by the developer: `0.9.0~beta.2` built from `b338c38` with `-Preflux.version=0.9.0-beta.2` on the command line (nothing in the repository changed), SHA-256 `7ee6f84c…0017`, kept apart and never published |
| Tarball | `reflux-0.9.0-beta.3-linux-x64.tar.gz` from the same builds (`5e2b2a2`: SHA-256 `3f4ec699…c55f`); A8 not run |
| Test media | `tools/qa/make-sync-media.sh` at `b338c38`, FFmpeg 8.0.1-3ubuntu2, full and `--short` sets ([SHA256SUMS](../../../verification/rc-1-part-3-linux/playback/media-SHA256SUMS.txt)); plus the developer's own films from the Jellyfin server, and one of them copied locally for B-159 (not committed) |
| Official version | `0.9.0-beta.3`, unchanged. No tag, release, upload or publication |

## 1. Hardware inventory

`tools/qa/linux-inventory.sh` in the desktop session ([inventory.txt](../../../verification/rc-1-part-3-linux/inventory/inventory.txt)). The script printed a USB device's serial in a sound sink's name; the filter was fixed (`bdc6c4c`) and the inventory taken again.

| | |
| --- | --- |
| Laptop | Hybrid laptop, Intel Core Ultra 7 255HX, NVIDIA GeForce RTX 5060 Laptop GPU (Ubuntu on an external SSD) |
| Distribution, kernel | Ubuntu 26.04.1 LTS, 7.0.0-44-generic, x86_64 |
| Session, desktop, compositor | Wayland, GNOME Shell 50.1 (Mutter, `scale-monitor-framebuffer`, `xwayland-native-scaling`); Reflux through XWayland |
| CPU, memory | 20 cores (20 threads), 30 GiB total, 25 GiB available; 8 GiB swap |
| Free storage; Secure Boot | `/` (and `/opt`, home on it) 218 GB ext4, 169 GB free; Secure Boot enabled |
| GPU 1 | Intel Arrow Lake-S `8086:7d67`, `i915`, Mesa 26.0.8; `card2`, **`renderD129`**; drives the internal panel `eDP-1` |
| GPU 2 | NVIDIA GB206M `10de:2d59`, `nvidia` 595.99.02; `card1`, **`renderD128` (the first render node)**; drives the external `HDMI-A-1` |
| OpenGL renderer | GLX and Skiko: "Mesa Intel(R) Graphics (ARL)", 4.6; EGL on the NVIDIA node fails in Mesa's loader (expected without NVIDIA's EGL there) |
| Vulkan | Intel (Mesa 26.0.8), NVIDIA (595.99.02), llvmpipe |
| VA-API | Intel iHD 26.1.2 on `renderD129`: H.264, HEVC Main / Main10 / Main12 / 4:2:2 / 4:4:4, VP9 profiles 0–3, AV1 profile 0 decode. **None on `renderD128`** (no NVIDIA VA-API driver installed; nothing was installed) |
| Displays | Internal 3840 × 2400 at 164.97 Hz; external 4096 × 2304 at 143.85 Hz (primary; the window Reflux played in); Reflux applied a 2.0 scale |
| Sound | PipeWire 1.6.2 (pulse 15.0.0 interface), default sample spec float32 2 ch 48 kHz; default sink a USB headset/microphone (s24le 48 kHz); also the internal analog output and NVIDIA HDMI |
| Libraries | libmpv2 0.41.0-2ubuntu4 (Ubuntu archive), FFmpeg 8.0.1, libva 2.23, OpenJDK 21.0.13 (build only) |
| Controller | GameSir G7 Pro, USB, `3537:109c`, kernel `xpad` ("Generic X-Box pad") |

## 2. A: package and desktop integration

| # | Result | Evidence | Issue |
| --- | --- | --- | --- |
| A1 package integrity | **FAIL** (minor) | Package `reflux` `0.9.0~beta.3`, Section `video`, Maintainer RSX Develops, amd64, `Depends` includes `libmpv2`; files under `/opt/reflux` only, menu entry and hicolor icons put in place by postinst ([info](../../../verification/rc-1-part-3-linux/package/info.txt), [contents](../../../verification/rc-1-part-3-linux/package/contents.txt)). lintian: what RELEASE.md lists, plus `maintainer-script-empty` (preinst, postrm), `shared-library-is-executable` (`libapplauncher.so`) and `codeless-jar`: the first is about the scripts, which the criterion excludes ([lintian](../../../verification/rc-1-part-3-linux/package/lintian.txt)) | [B-157](../../../BETA-BUG-TRACKER.md#b-157) |
| A2 fresh install | **PASS** | `apt install ./…deb`: exit 0, `Setting up reflux (0.9.0~beta.3)`; libmpv2 already installed ([a2-install](../../../verification/rc-1-part-3-linux/package/a2-install.txt)) | |
| A3 menu, icon, identity | **PASS** | The developer: Reflux's logo in Activities and on the dock, one grouped entry; `WM_CLASS` `reflux`, `_NET_WM_NAME` Reflux; `desktop-file-validate` clean | |
| A4 no per-user entry | **PASS** | `~/.local/share/applications/reflux.desktop` absent after every launch and every package step | |
| A5 first launch | **PASS** | Launched from the menu: log names `Reflux 0.9.0-beta.3 (b338c38, modified)` (later `(5e2b2a2)`), `linux-mpv-gl-integrated`, Skiko 0.150.1, OpenGL "Mesa Intel(R) Graphics (ARL)" | |
| A6 data | **PASS** | Folder of the test media added, Jellyfin signed in, a profile PIN set, a film played; all kept after quitting and relaunching from a terminal (the developer) | |
| A7 upgrade | **PASS** | Test-only `0.9.0~beta.2` → `0.9.0~beta.3` (`5e2b2a2`): exit 0, version updated, one menu entry, 5 icons, data unchanged (`library.db` hash the same) ([lifecycle](../../../verification/rc-1-part-3-linux/package/lifecycle-a7-a9-a10-a11.txt)) | |
| A8 tarball to package | NOT RUN | Time | |
| A9 remove | **PASS** | `/opt/reflux`, menu entry and icons gone; `~/.local/share/reflux` untouched (same hash, 7 entries) | |
| A10 purge | **PASS** | As A9; nothing else in the home folder touched | |
| A11 reinstall | **PASS** | After the purge: installed, and Reflux started with the library, the Jellyfin sign-in and the PIN (the developer) | |
| A12 dependencies | **PASS** | libmpv2 from Ubuntu's archive; no unresolved library except the bundled JDK's own `libjvm.so` links (it is in `lib/runtime/lib/server/` and already loaded by the launcher) | |
| A13 MIME | **PASS** | `gio mime video/mp4`, `video/x-matroska`: Reflux not registered; the menu entry has no `MimeType=` (the registry was read; Open With was not clicked) | |
| A14 second launch | **PASS** (as decided) | A second launch while Reflux ran: one process, one window. The plan's wording ("a second Reflux opens") predates B-103's decision (OD-2: one Reflux per library); this matches the decision and the VM's 2026-12-04 result | |

**Ubuntu 26.04 and the `.deb` (section 13):** every A check run passed except A1's lintian wording (B-157, Low; no effect on installing or removing). A8 was not run.

## 3. B: GPU and rendering

| # | Result | Figures | Issue |
| --- | --- | --- | --- |
| B1 renderer per GPU | **PASS** (one display path) | `linux-mpv-gl-integrated`, OpenGL "Mesa Intel(R) Graphics (ARL)", on the external display (scanned out by NVIDIA; the compositor copies). The internal panel was not played on | |
| B2 hardware decoding per codec | **PASS** (VP9 not in the media) | `IntegratedPlayerPerfTest`, 20 s each, real session: H.264 1080p 23.976 / 25 / 30 VFR / 60 and 2160p60, HEVC 1080p 8-bit, HEVC 10-bit 2160p (`p010`), AV1 1080p: all `hwdec-current=vaapi-copy`, dropped (vo / decoder) 0 / 0, A/V ≤ 0.007 ms ([mkv](../../../verification/rc-1-part-3-linux/perf/per-codec-mkv.txt), [mp4](../../../verification/rc-1-part-3-linux/perf/per-codec-mp4.txt)) | |
| B3 decoding GPU = drawing GPU | **PASS** | Reflux's DRM clients during C1: render engine and video engine on Intel `0000:00:02.0`; NVIDIA's decoder 0 % in every run; `nvidia-smi` lists no Reflux process (only gnome-shell, compositing to the external display) | B-104 |
| B4 software fallback | **PASS** (short) | `REFLUX_RENDER_HWDEC=no` with real films (B-159's run 2): played | |
| B5 windowed vs full screen | INCOMPLETE | Windowed measured (C1); full screen not timed | |
| B6 Wayland vs X11 | NOT RUN | | |
| B7 native window | **PASS** (short) | `REFLUX_NATIVE_VIDEO_WINDOW=1` (B-159's run 1): played, about 10 films; the black bars behind the controls are the fallback's known look (B-092, B-100) | |
| B8 GPU load | **PASS** | C1: Intel decoding on the video engine, rendering on the render engine (fdinfo); NVIDIA P5, 11.7 W, 15–20 % (gnome-shell's composition to the external display) | |

**Standalone libmpv for comparison (C16):** same libmpv 0.41, `vo=gpu`, `x11egl` (Ubuntu's mpv has no GLX context; Reflux's is GLX), `vaapi-copy` on `renderD129`, 10 min windowed: A/V within 0.007 ms, correction constant, 9 output drops in one burst at 7:40; its DRM clients were Intel only and NVIDIA idle (P8, 3 %) ([log](../../../verification/rc-1-part-3-linux/playback/c16-standalone-libmpv-10min.log), [GPU](../../../verification/rc-1-part-3-linux/playback/c16-gpu-clients.txt)). A first attempt with the window covered dropped about 23 frames a second (GNOME stops frame callbacks to a hidden window) and is kept as an observation, not a result.

**At rest:** idle Reflux holds NVIDIA device files open (the start-up decoding probe initialises CUDA, as B-104's entry foresaw); NVIDIA stayed in P8.

## 4. C: playback

| # | Decoder | Played | Drops (out / dec / delayed) | A/V offset, largest | `total-avsync-change` | Memory start → end | Result |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1 H.264 1080p 23.976, 30 min, windowed (`5e2b2a2`) | `vaapi-copy` (Intel) | 29.8 min, untouched, screen on | 0 / 0 / 0 | 0.017 ms | −0.0417 → −0.0417 | RSS 1052 → 1058 MB; render 321 → 320 ms per 10 s; longest draw gap 83 ms | **PASS** ([log](../../../verification/rc-1-part-3-linux/playback/c1-30min-5e2b2a2.log)) |
| C1, first attempt (`b338c38`) | `vaapi-copy` | 7.7 min | 27 / 0 / 0, all at the screen's blank (502 ms gap), its wake (596 ms) and a build beside it (312 ms) | 0.008 ms | constant | flat | Diagnostic: found B-158 |
| C2 full screen | | | | | | | NOT RUN |
| C3 software | | | | | | | NOT RUN (software played in B-159's run 2, not timed) |
| C4 1080p 60 | `vaapi-copy` | 20 s | 0 / 0 / 0 | 0.006 ms | | | INCOMPLETE (10 min needed) |
| C5 HEVC, E-AC-3 44.1 | `vaapi-copy` | 20 s | 0 / 0 / 0 | 0.007 ms | | | INCOMPLETE |
| C6 VFR, Opus | `vaapi-copy` | 20 s | 0 / 0 / 0 | 0.007 ms | | | INCOMPLETE |
| C7 HEVC10 2160p | `vaapi-copy` (`p010`) | 20 s | 0 / 0 / 0 | 0.007 ms | | | INCOMPLETE |
| C8 AV1 | `vaapi-copy` | 20 s | 0 / 0 / 0 | 0.005 ms | | | INCOMPLETE |
| C9 H.264 2160p 60 | `vaapi-copy` | 20 s | 0 / 0 / 0 | 0.005 ms (87 % of one core) | | | INCOMPLETE |
| C10 AC-3 5.1 | `vaapi-copy` | 20 s | 0 / 0 / 0 | 0.007 ms | | | INCOMPLETE |
| C11 seeking | `vaapi-copy` | Right-stick seeking on real films (E9) | | ≤ 0.006 ms in every sample | | | **PASS** (by controller, the developer's observation and the log); 20 timed seeks and chapter skips not counted |
| C12 pause / resume | `vaapi-copy` | Paused and resumed several times (37 paused samples) | | ≤ 0.006 ms | | | **PASS** (shorter pauses than the 1 min × 5 asked) |
| C13 subtitles | | | | | | | NOT RUN |
| C14 refresh rates | | | | | | | NOT RUN |
| C15 streamed | `vaapi-copy` | Many short plays of Jellyfin films, direct play (about 40 across E9 and B-159's runs) | 0 | ≤ 0.010 ms | | | INCOMPLETE (no 10-min run); **B-159 seen here** |
| C16 standalone libmpv | `vaapi-copy` | 10 min | 9 (one burst) / 0 / 0 | 0.007 ms | constant | | **PASS** (recorded) |

**B-139: not reproduced on physical Linux with this hardware.** 30 minutes untouched with the integrated renderer and Intel hardware decoding: no drop, no drift, flat memory and render time. The only stalls seen were B-158's (the screen going and coming back), whose mechanism, a draw more than 200 ms late, is the one the investigation measured. B-139 stays open (section 13 of the plan): the tester's own log is still the evidence that would settle it.

## 5. D: audio

| # | Result | Notes | Issue |
| --- | --- | --- | --- |
| D1 backend | **PASS** | `ao=pipewire`, 48 kHz (44.1 kHz for C5's file) | |
| D2 default output | **PASS** | The session's default (the USB headset), the developer | |
| D3 device switching | NOT RUN | | |
| D4 server restart | NOT RUN | | |
| D5 start with no server | NOT RUN | | |
| D6 suspend / resume | NOT RUN | | |
| D7 long run | **PASS** | C1's 30 min: no crackle or dropouts, the flash and the tick together (the developer); offset ≤ 0.017 ms | |
| D8 sample rates | INCOMPLETE | 44.1 and 48 kHz both played (20 s each), not back to back by ear | |

## 6. E: desktop and interaction

| # | Result | Notes | Issue |
| --- | --- | --- | --- |
| E1 keyboard | NOT RUN | | |
| E2 mouse | NOT RUN (used throughout, not checked against the list) | | |
| E3 focus rings | NOT RUN | | |
| E4 window | NOT RUN | | |
| E5 mini-player | **PASS** (by controller) | Dock and back, close with RT and with B held (E9) | |
| E6 tooltips | NOT RUN | | |
| E7 high DPI | NOT RUN (the session ran at Reflux's 2.0 scale throughout) | | |
| E8 multi-monitor | NOT RUN | | |
| E9 controller | **PASS** (GameSir G7 Pro, USB) | Section 8a. 8BitDo: **not run, no pad** | |
| E10 lifecycle | INCOMPLETE | Closed while playing (the position kept, the process ended), quit from the menu, ended by SIGTERM: the process ended every time (4); the 10 tries were not run | B-101 |
| E11 folder chooser | NOT RUN | | |

## 7. F: performance and reliability

| # | Figures | Notes |
| --- | --- | --- |
| F1 start-up | NOT RUN | |
| F2 screen entry | NOT RUN | |
| F3 large library | NOT RUN | |
| F4 refresh during playback | NOT RUN | |
| F5 long session | NOT RUN (the session itself was about 3 h of mixed use; not measured) | |
| F6 CPU / GPU use | C1: 28 % of one core (`pidstat`, 177 samples); Intel video and render engines (fdinfo); NVIDIA 15–20 % from gnome-shell | |
| F7 render delays | C1: longest gap 83 ms; none over 200 ms | |

## 8. G: historical regressions

| Issue | Check | Result | Tracker updated |
| --- | --- | --- | --- |
| B-104 | B3 | **PASS**: decoding on Intel's video engine (the process's DRM fdinfo; the chosen node is not logged), NVIDIA's decoder idle; standalone mpv without the choice fails on `renderD128` and takes `nvdec` (the cause, reproduced) | Yes |
| B-139 | Section 4 | Not reproduced | Yes |
| B-083, B-102, B2-011 | A3 | PASS | |
| B-103 | A14 | PASS (as decided) | |
| B-125, B-126, B2-005 | E5 | PASS (mini-player close, by controller) | |
| B-127, B-142 | E9 | Not run with an 8BitDo (no pad); the GameSir's Xbox glyphs right | |
| B-132 | E9 | PASS (controller on the desktop) | |
| B-101 | E10 | No lingering process in 4 ends | |
| Others (B-031, B-043, B-058, B-063, B-084, B-092, B-099, B-100, B-108, B-112, B-130, B-131, B-147, B2-008, B-150, B-152, the CI intermittents) | | NOT RUN this session | |

## 8a. Controllers

| Pad | Kernel name and IDs | Glyphs | A/B/X/Y, Start, View | Sticks, triggers, D-pad | Keyboard | Player | Reconnect | Rumble | Issue |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| GameSir G7 Pro, XInput, USB | "Generic X-Box pad", `3537:109c` (`xpad`: `BTN_SOUTH`… codes) | Xbox letters: PASS | A open, B back, X Quick View, Y sidebar, Start sidebar to icons: PASS | D-pad and left stick move, LT hints, right-stick seek: PASS | Search typed, left-stick press Shift, LT symbols: PASS | Pause and resume, mini-player and back, RT and B held close it: PASS | Unplugged and replugged while browsing and while playing: PASS | None by default: PASS | — |
| 8BitDo | — | — | — | — | — | — | — | — | Not run: no pad |

Simulated (`GamepadTest`) and Android results are not entered here. Bluetooth was not tried.

## 9. Automated checks on the laptop

| Run | Tests | Failed | Skipped | Notes |
| --- | --- | --- | --- | --- |
| `:desktop:app:test :playback:mpv:test` with CI's fonts (no windows), `5e2b2a2` | 166 + 64 | 0 | 30 + 1 | The modules B-158 changed and the engine |
| `LinuxIdleInhibitorTest` with window tests on the real session | 4 | 0 | 0 | Including the live GNOME test |
| `IntegratedPlayerPerfTest` on the real session | 8 files | — | — | A measurement (B2) |
| Full `check` with CI's fonts | NOT RUN | | | About an hour; left for hosted CI and a second session |
| Window tests on the desktop (`desktop-window-tests.sh`) | NOT RUN | | | |

## 10. Changes made during Part 3 (for Part 4)

| Commit | What | Shared code? | Windows regression needed |
| --- | --- | --- | --- |
| `bdc6c4c` | `tools/qa/linux-inventory.sh`: a USB device's serial filtered out | No (a Linux QA script) | No |
| `5e2b2a2` | B-158: `LinuxIdleInhibitor`; `DesktopPlatform.createPlayer` and `releasePlayer` hold and let go of it | `desktop/app` (shared by Windows and Linux); the inhibitor runs on Linux only (`keptAwake` returns at once elsewhere) | Yes: a Windows playback start, pause and close, and the desktop tests, in Part 4 |
| `641935e` | B-159: `opengl-pbo=yes` added to `DesktopPlatform.RENDERED_OPTIONS` | `desktop/app`, but the options apply only in the Linux integrated renderer (`LINUX && gl`); Windows never receives them | A Windows playback start and the desktop tests (the file is shared) |
| `94b14f4` | `LinuxGlVideo.captureFrame` and `Gl.readPixels` (Linux); `RunningReflux.integratedCapture` in `Main.kt` (default: nothing captured); the capture test | `Main.kt` is shared: one new constructor field with a no-op default | Windows start-up and the window tests |
| `d082de2` | The capture test's sustained mode (opt-in, test only) | Test only | No |

## 11. B-159: the dots in the picture (found in this session)

The developer saw small clean dots and short lines, fixed on the screen (not moving with the picture), different from one playback to the next or absent, in the video only (never in the interface, not in other applications, never on Windows), in 5 of 8 films played from Jellyfin during E9. Every one of those films was HEVC Main 10 (`p010`), decoded with `vaapi-copy` on Intel.

| Configuration (same films) | Plays with dots |
| --- | --- |
| Default (integrated renderer, `vaapi-copy`) | 5 of 8, then 3 of 10 (the control, after the others) |
| `REFLUX_NATIVE_VIDEO_WINDOW=1` (mpv's own window, `vo=gpu`) | 0 of about 10 |
| `REFLUX_RENDER_HWDEC=no` (integrated renderer, software decoding) | 0 of 6 to 10 |
| `INTEL_DEBUG=noccs` (integrated renderer, `vaapi-copy`, Mesa's lossless colour compression off) | 0 of 6 to 10 |
| FFmpeg: the same film, 1,200 frames from 10 min, Intel VA-API (3 runs) against software | **Bit-identical**, every frame, every run ([framemd5](../../../verification/rc-1-part-3-linux/b159/)) |

What it shows: the decoder's output is right; the dots arise after it, only where copy-back hardware frames are drawn by the integrated renderer, and they did not appear with Mesa's compression off. **Not shown:** at a 30 % rate, 0 in about 8 plays happens by chance about 5 % of the time, so each run alone is indicative, not proof; and why the integrated path differs from mpv's own window (its GLX context shared with Skia; the texture upload of `p010` there) is not established. No fix was made: one inside this session would have been a guess. The tracker entry has the next steps.

## 12. Exit (plan, section 13)

- [ ] Every check has a result: **no**. Not run: A8; B5 (full screen), B6; C2, C3, C13, C14; C4 to C10 only 20 s each; C15 short; D3 to D6; E1 to E4, E6 to E8, E11; E10's ten tries; F1 to F5; most of G; the full `check` and the desktop window tests.
- [x] Ubuntu 26.04 and the `.deb`: section 2 passes except B-157 (Low, wording) and A8 (not run). Whether that suffices is the developer's decision.
- [x] B-139: recorded as not reproduced on physical Linux with this hardware.
- [ ] B-159 settled: **no**; open, High (it is seen in ordinary playback of HEVC 10-bit films on this Intel GPU).
- [ ] Tracker, VERIFICATION.md and this record committed; `rc-1` pushed; hosted CI green: committed and pushed with this record; CI to be watched.

## 13. Second session: the bounded closeout (2026-12-08)

The afternoon of the same day, on the developer's instruction a bounded closeout rather than a second full session: B-159 investigated within a fixed budget, the remaining checks automated where they could be (the window harness on the final code, scripts against the installed package), the developer's own hands used once (one short batch), and everything else **deferred with its reason**, not dropped. Physical Linux throughout, the same laptop; "automated" below means driven by a script or the window harness on that laptop, not a VM.

### Build tested

| | |
| --- | --- |
| Commits | `641935e` (B-159's mitigation), `94b14f4` (the capture test); the `.deb` and tarball from `94b14f4`, clean (`"modified": false`) |
| `.deb` | `reflux-0.9.0-beta.3-linux-amd64.deb`, `0.9.0~beta.3`, SHA-256 `bf7947a9…` ([sha256-94b14f4](../../../verification/rc-1-part-3-linux/package/sha256-94b14f4.txt)); `Depends` unchanged; lintian exactly the documented set ([lintian-94b14f4](../../../verification/rc-1-part-3-linux/package/lintian-94b14f4.txt)) |
| Tarball | `reflux-0.9.0-beta.3-linux-x64.tar.gz`, SHA-256 `3fd139d4…` |
| Installed | The final `.deb`, by the developer (`sudo apt`), after the package was removed for A8 |

### B-159

Located and mitigated, **not fixed**; Open, High, by the developer's decision of 2026-12-08 (keep `opengl-pbo=yes`; no software-decoding default without evidence that it addresses the Jellyfin reproduction; no further investigation in Part 3). The tracker entry ([B-159](../../../BETA-BUG-TRACKER.md#b-159)) has the detail; in short:

| Finding | Evidence |
| --- | --- |
| The dashes are in Reflux's own window pixels | A dashed play of a Jellyfin film in the installed `.deb`: FFmpeg's x11grab of Reflux's X window alone held them (the dash detector: 5,947 runs; clean frames tens to hundreds) |
| They are in libmpv's per-playback picture texture, not Reflux's frame texture | The window made smaller while paused (Reflux's texture made again, libmpv drawing the paused frame into it again): still there, moved with the picture |
| `opengl-pbo=yes` reduces them | With it: 0 of 15 mixed films, 0 of 15 plays of one episode, then 1 dashed (the first play after launch, heavily) in about 11 to 16 on the final `.deb`. Without it: 2 to 4 of 9 plays of that episode, about 13 of 44 over the day |
| It is in force, and Intel still decodes | `opengl-pbo=yes`, `hwdec-current=vaapi-copy`, `p010` read from the engine in every captured play ([captures](../../../verification/rc-1-part-3-linux/b159/second-session/)) |
| Its cost | One core's share, 20 s per file, against `5e2b2a2`: H.264 1080p 36 → 38 %, 1080p60 47 → 47 %, 2160p60 87 → 89 %, HEVC 10-bit 2160p 91 → 106 %; 0 drops ([with-pbo-mp4](../../../verification/rc-1-part-3-linux/perf/with-pbo-mp4.txt)); the MKV set 24 to 32 % (was 33 to 38 %), its engine counters not read in that run ([with-pbo-mkv](../../../verification/rc-1-part-3-linux/perf/with-pbo-mkv.txt)) |
| Ruled out | The decoder (bit-exact); the compositor and the NVIDIA output; Reflux's frame texture; the first play only (dashed plays were 1st, 9th and deep in a session); the process's age |
| Not reproduced in automation | 0 of 54 captured plays of a local copy of a 10-bit HEVC film (41 without the buffer, 13 with it, 8 of those a fresh process's first play). Every dashed play was streamed from Jellyfin; the harness cannot reach the server without its credentials |
| Not established | The mechanism (Mesa's compression off also prevented it in the first session: a hypothesis, no upstream claim) |
| Workarounds | `REFLUX_RENDER_HWDEC=no`; `REFLUX_NATIVE_VIDEO_WINDOW=1`; closing a dashed playback and playing again |

The first 9 fresh-process captures were taken at 3 s, on the film's opening black, where dashes cannot show; they were discarded and taken again at 12 s. The dash detector flags line art too (a comic page scored 405): a flagged frame was looked at, never counted by its number alone.

### Reconciliation of every check left open by the first session

"First session" results stand unless the row says otherwise; B-159's change touches only the integrated renderer's upload of decoded frames, so package, desktop and controller results are not invalidated by it.

| Check | First session | Second session | Result |
| --- | --- | --- | --- |
| A1 package integrity | FAIL (minor, B-157) | B-157 resolved by documentation; lintian on `94b14f4` gives exactly the documented set | **PASS** (as documented) |
| A2 to A7, A9 to A14 | PASS | Not repeated (no package change); the final `.deb` installed cleanly | Previously passed, still valid |
| A8 tarball to package | NOT RUN | The package removed; the tarball's Reflux run (its per-user entry written); the final `.deb` installed; the package's Reflux removed the tarball's entry on first start ("an archive's, so the package's entry is the one shown"); one menu entry. Data: every table of `library.db` kept or grew against the morning's backup (3 sources, 34 watch states), nothing lost ([a8](../../../verification/rc-1-part-3-linux/second-session/a8-tarball-to-package.txt)) | **PASS** |
| B5 windowed vs full screen | INCOMPLETE | Both play; full screen on the HDMI screen drops about one frame in 90, windowed none (C1, C2); full screen on the laptop panel none (B-161's diagnostic) | Difference recorded (B-161) |
| B6 Wayland vs X11 | NOT RUN | Ubuntu 26.04's GNOME 50 offers no X11 session ("Ubuntu on Xorg" is gone; only an Openbox session happens to be installed) | **DEFERRED** (not applicable as written; a GNOME-less X11 session is not the plan's target) |
| C2 full screen 30 min | NOT RUN | Automated (the window harness, final code): 30 min untouched, full screen on the HDMI screen (4096 × 2304, 143.85 Hz), `vaapi-copy` on Intel, `opengl-pbo=yes`. A/V offset ≤ 0.007 ms, `total-avsync-change` constant, memory 836 → 861 MB and render time flat, longest gap after the first minute 83 ms (none over 100 ms); **output drops 476 after the first minute, about 164 per 10 min**, steady throughout (2 to 3 every 10 s), against the criterion's ≤ 1 per 10 min (C1, windowed, before the buffer change: 0). Five full-screen grabs of the window: no dashes. The test's exit 1 is the harness's: the 30-minute film ended with the hold, so the last read found no picture ([log](../../../verification/rc-1-part-3-linux/second-session/c2-fullscreen-30min.log), [summary](../../../verification/rc-1-part-3-linux/second-session/c2-fullscreen-30min-summary.txt)) | **FAIL** (drops, on the HDMI screen; B-161). F7 for it: PASS. The same full screen on the laptop panel: 0 drops in 5 min (B-161's diagnostic) |
| C3 software 10 min | NOT RUN (short) | Not run | **DEFERRED** (software decoding played in the first session; only one sustained run authorised) |
| C4 to C10 at full length | INCOMPLETE (20 s each) | Repeated short after the change (20 s each, 0 drops; `vaapi-copy` read for the four MP4-set files, the MKV set's decoder not read in that run) | **DEFERRED** at full length; the short checks passed before the change, and after it as stated. Not a full qualification |
| C13 subtitles | NOT RUN | The developer, a Jellyfin episode: tracks switched while playing, shown and timed | **PASS** (physical, by the developer; the formats were not identified) |
| C14 refresh rates | NOT RUN | Not run (a display mode change is not safely automated on the developer's session) | **DEFERRED** |
| C15 streamed | INCOMPLETE | Many short Jellyfin plays in both sessions; no 10-minute streamed run | **DEFERRED** (B-159 found here) |
| D3 device switching | NOT RUN | The developer: output switched in Settings while playing, sound moved, picture went on | **PASS** (physical, by the developer; the time to move not measured) |
| D4 server restart | NOT RUN | Automated: `systemctl --user restart pipewire pipewire-pulse wireplumber` 50 s into a film: it went on, libmpv moved from `pipewire` to `pulse`, one 0.4 s slip in position, 0 drops, offset ≤ 0.13 ms ([d4](../../../verification/rc-1-part-3-linux/second-session/d4.log)) | **PASS** |
| D5 start without a sound server | NOT RUN | Attempted: the session restarts PipeWire on demand (socket activation), so the film still had `ao=pipewire`; masking the user's services was judged too intrusive | **BLOCKED** on this desktop; B-131's VM evidence stands |
| D6 suspend and resume | NOT RUN | Not run (suspending the developer's laptop is not automated) | **DEFERRED** |
| D8 sample rates | INCOMPLETE | Automated: 44.1 kHz E-AC-3 then 48 kHz AAC back to back, `ao=pipewire`, each at exactly real-time speed, offset ≤ 0.007 ms ([d8](../../../verification/rc-1-part-3-linux/second-session/)) | **PASS** (speed measured; pitch not judged by ear) |
| E1 keyboard | NOT RUN | The developer: Space, F, M, arrows, Escape in the player; Tab, arrows and Enter on Home | **PASS** (physical, by the developer) |
| E2 mouse, E6 tooltips | NOT RUN | The developer: controls with the pointer and hiding, tooltips in front of the video | **PASS** (physical, by the developer) |
| E3 focus rings at 150 % | NOT RUN | Not run | **DEFERRED** (covered in the automated UI tests, H2 to H4) |
| E4 window | NOT RUN | Window tests on the GNOME session: 146 passed, 18 skipped and 4 failed of 168 in the full run (two of the four passed alone); `PlayerChromeResizeTest` fails twice (the window not given the size asked for, B-160). Full screen in and out: C2 | **INCOMPLETE** (B-160 open, Low) |
| E7 high DPI | NOT RUN | Not run at other desktop scales; the session at 2.0 throughout; `LinuxDisplayScaleTest`, `WindowSizeTest` in the window tests | **DEFERRED** (other scales) |
| E8 two screens | NOT RUN | Automated: the playing window moved laptop → HDMI → laptop; picture present after each move, 0 drops, draw gaps ≤ 55 ms ([e8](../../../verification/rc-1-part-3-linux/second-session/e8.log)). libmpv reports no display rate with `vo=libmpv`, so "the rate follows the display" cannot be read | **PASS** (moves); the rate part not measurable |
| E10 lifecycle | INCOMPLETE (4) | Automated against the installed `.deb`: launched, closed by the window manager's close request (WM_DELETE_WINDOW to Reflux's window alone), 10 times: the process gone 1.2 to 1.4 s after each, none left ([e10](../../../verification/rc-1-part-3-linux/second-session/e10-lifecycle.txt)). Closing while playing: the first session | **PASS** |
| E11 folder chooser | NOT RUN | `ChooserKeysWindowTest`: typing goes to the chooser (pass); focus where it was when Reflux comes forward fails twice (GNOME gives the window no focus, B-160) | **INCOMPLETE** (B-160 open, Low) |
| F1 start-up | NOT RUN | Warm: the window mapped 1.6 to 2.1 s after launch (E10's runs, under the `check`'s load); "Recently Added visible" not timed; cold not run | **DEFERRED** |
| F2 screen entry, F3 large library, F4 refresh during playback, F5 long session | NOT RUN | Not run | **DEFERRED** (performance, not gating Linux behaviour) |
| F6, F7 | Recorded (C1) | C2 below | See C2 |
| B-031 numeric locale | NOT RUN | Attempted; the laptop has no `de_DE` locale, so the run proved nothing; generating one is a system change | **DEFERRED**; VM evidence stands |
| B-043 install hint | NOT RUN | Needs libmpv2 removed (a system change) | **DEFERRED**; container evidence stands |
| B-058 controls over the video | NOT RUN | The developer saw the controls in front of the video throughout | **PASS** |
| B-084 one window | — | One window in every launch (E10, A14) | **PASS** |
| B-099 context replaced | — | `IntegratedContextReplacementTest`: failed once in the full window run, passed alone (6 s) | **PASS** on the rerun; the first failure recorded |
| B-101 lingering process | 4 ends | E10, 10 of 10 | **PASS** |
| B-108, B-131 sound server away | NOT RUN | D4 PASS; D5 blocked | D4 PASS; D5 on VM evidence |
| B-112 chooser keys | NOT RUN | E11 | See E11 |
| B-130, B-150, B-152 | NOT RUN | Not seen in the windows used; not checked as written | **DEFERRED** |
| B2-008 database under load | NOT RUN | F4 deferred | **DEFERRED** |
| B-147, B-089, CI intermittents | NOT RUN | The full `check` with CI's fonts: 1,939 tests, 0 failed, 58 skipped; BUILD SUCCESSFUL in 2 h 17 min (the laptop's `rc-1` tree at `94b14f4`) | **PASS** |
| 8BitDo (E9) | Not run, no pad | No pad | **BLOCKED** (no hardware) |

### Automated checks on the laptop

| Run | Result |
| --- | --- |
| `:desktop:app:test :playback:mpv:test` with CI's fonts, `641935e` | 168 + 64 tests, 0 failed (31 + 1 skipped: window and opt-in tests) |
| Full `check :tools:cli:installDist` with CI's fonts, `REFLUX_REQUIRE_ENGINE_TESTS=true`, `--rerun-tasks`, `94b14f4` | 1,939 tests, 0 failed, 58 skipped; BUILD SUCCESSFUL in 2 h 17 min (the laptop's `rc-1` tree at `94b14f4`) |
| Window tests (`tools/ci/desktop-window-tests.sh`) on the GNOME session, after the `check` | 168 tests, 4 failed, 18 skipped. The four run again once, alone: `IntegratedContextReplacementTest` and `EmbeddedPlaybackTest` passed; `ChooserKeysWindowTest.comingForwardLeavesFocusWhereItWas` and `PlayerChromeResizeTest` failed again (B-160: GNOME gave no focus, or not the size asked for) |

### Release risks carried out of Part 3

1. **B-159 (Open, High):** with the integrated renderer and Intel `vaapi-copy`, a streamed 10-bit HEVC film can show fixed black dashes for its whole playback, now about one play in forty (was about one in three). Workarounds as above. Cause unknown.
2. **B-139 (Open):** not reproduced on physical Linux; the tester's own log is still the evidence that would settle it.
3. **B-161 (Open, Medium):** full-screen playback on the HDMI screen (4096 × 2304 at 143.85 Hz, driven by the NVIDIA GPU while Intel renders) drops about one frame in 90 (C2). With `opengl-pbo` off it still dropped (89 after the first minute in 5 min); on the laptop panel with it on, none. A display-specific correlation, not a PBO regression; cause not established.
4. **B-160 (Open, Low):** on GNOME Wayland, after Reflux comes forward (a second launch, a restore) the toolkit's keyboard focus owner can be empty, so keys may need a click first (`ChooserKeysWindowTest`; possible product issue, unverified by hand). `PlayerChromeResizeTest`'s failure is a test limitation of the window manager.
5. The deferred checks above: C3, C4 to C10 at full length, C14, C15's 10-minute streamed run, D6, E3, E7 at other scales, F1 to F5, B6, B-031, B-043, B-130, B-150, B-152, B2-008; and D5 and the 8BitDo, blocked. None is reported as passed.

## 14. Final disposition and Part 4 handover

**Final session, 2026-12-08**, on the developer's final instruction: exactly two diagnostic runs for B-161, B-160's triage from the evidence, and the closeout. Physical Linux (the laptop); the two runs automated through the window harness.

### B-161's diagnostic

The same file (C1's H.264 1080p 23.976, AAC 48 kHz), harness and full screen; 5 minutes each, enough because C2's drops were steady at 2 to 3 every 10 s. `opengl-pbo` set by a temporary, uncommitted edit in a scratch worktree of `c3756a9`, read back from the engine for each run; the worktree was removed after ([evidence](../../../verification/rc-1-part-3-linux/b161/)).

| Run | Screen, its GPU | `opengl-pbo` | Drops after the first minute | Max A/V offset | Longest gap after 1 min | Draws per 10 s | Interruptions |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C2's same span | HDMI 4096 × 2304, 143.85 Hz, NVIDIA | yes | 60 in 4 min | 0.007 ms | 83 ms | 230 to 238 | None |
| 1 | HDMI, the same | **no** | 89 in about 4 min | 0.019 ms | 147 ms | 228 | None |
| 2 | Laptop panel 3840 × 2400, 164.97 Hz, Intel | yes | **0** | 0.037 ms | 90 ms | 236 | None |

Reflux rendered on Intel (Mesa 26.0.8, ARL) in every run, `vaapi-copy`, `vo=libmpv`, no decoder drops, memory (about 840 MB) and render time flat. **Reading:** turning the buffer off did not remove the drops; moving to the panel did. A display-specific correlation (full screen on the screen the NVIDIA GPU drives, at 4096 × 2304 and 143.85 Hz, with Intel rendering), not a likely `opengl-pbo` regression. Two runs do not show the cause: the cross-GPU path, the resolution and the refresh rate were not separated.

### Final statuses

| | Status |
| --- | --- |
| **Part 3** | **CLOSED administratively**, 2026-12-08, with its unresolved risks carried forward. Not reopened: no further Linux qualification, investigation, fixes or manual testing under it. Linux issues found during Part 4 are recorded for a future, separately authorised task |
| B-157 | Fixed (documentation) |
| B-158 | Verified (physical Linux), on the final package too |
| B-159 | **Open, High**, mitigated (`opengl-pbo=yes`, about 1 dashed play in 41 to 46 against about 13 in 44), not fixed; seen only in plays streamed from Jellyfin (0 of 54 local plays in automation); cause unproven. Workarounds: play again; `REFLUX_RENDER_HWDEC=no`; `REFLUX_NATIVE_VIDEO_WINDOW=1`. A known issue and release risk |
| B-160 | **Open, Low**: `ChooserKeysWindowTest`, a possible product issue on GNOME (keys may need a click after Reflux comes forward), unverified; `PlayerChromeResizeTest`, a test limitation of the window manager |
| B-161 | **Open, Medium**: full-screen drops on the HDMI screen; display-specific correlation; cause not established |
| B-139 | Open: not reproduced on physical Linux |

### Checks

- **Passed:** A1 (as documented), A2 to A14 (A8 in the second session); B1 to B4, B7, B8 (first session); C1, C11, C12, C16 (first session); C13; D1, D2, D4, D7 (first session's records stand), D8 (speed); E1, E2, E5, E6, E8 (moves), E9 (GameSir), E10; F7 (C1 and C2); the full `check` (1,939 tests, 0 failed); B-058, B-084, B-099 (on the rerun), B-101, B-104, B-158.
- **Recorded (a measurement, no pass mark):** F6.
- **Failed:** C2 (drops on the HDMI screen; B-161).
- **Open (issues):** B-139, B-159, B-160, B-161.
- **Incomplete:** E4, E11 (B-160).
- **Deferred, with the reason in section 13:** B6 (no GNOME X11 session on Ubuntu 26.04); C3; C4 to C10 at full length (only 20-second runs: not a full qualification); C14 (refresh-rate changes); C15's 10-minute streamed run; D6 (suspend); E3; E7 at other scales; F1 to F5; B-031, B-043 (system changes); B-130, B-150, B-152; B2-008.
- **Blocked:** D5 (the session restarts PipeWire on demand; VM evidence stands); the 8BitDo (no pad).

### Part 4 handover

- **Commits of Part 3 on `rc-1`:** `bdc6c4c`, `5e2b2a2` (B-158), `abf0b33`, `641935e` (B-159), `94b14f4`, `d082de2`, `c3756a9`, and this record's commit. Hosted CI: green on `c3756a9` (second attempt; the first failed only the dependency audit, Gradle not reaching the Kover plugin). Version `0.9.0-beta.3`; no tag, release or upload.
- **Linux environment (for reference):** Ubuntu 26.04.1 LTS, kernel 7.0.0-44, GNOME 50.1 on Wayland (Reflux through XWayland), scale 2.0; Intel Core Ultra 7 255HX (Arrow Lake graphics, Mesa 26.0.8, iHD 26.1.2) and NVIDIA RTX 5060 Laptop; the panel 3840 × 2400 at 164.97 Hz (Intel), HDMI 4096 × 2304 at 143.85 Hz (NVIDIA); PipeWire; libmpv2 0.41 from Ubuntu ([inventory](../../../verification/rc-1-part-3-linux/inventory/inventory.txt)).
- **Shared code Part 4 must check on Windows** (section 10): `DesktopPlatform.createPlayer` and `releasePlayer` (B-158's hold and release; a no-op off Linux); `DesktopPlatform.RENDERED_OPTIONS` (B-159; Linux's integrated renderer only); `Main.kt`'s `RunningReflux` (a new field, no-op by default). On Windows: playback start, pause, seek and close; the player's chrome; the window tests (`-Preflux.windowTests=true`); the full `check`.
- **Risks for Windows testing:** none of B-159, B-160 or B-161 is expected on Windows (each lives in Linux-only code or the GNOME session), but that is not tested; B-161's correlation with a screen driven by another GPU is worth watching on a hybrid Windows laptop. Anything Linux found during Part 4 is recorded, not worked on.


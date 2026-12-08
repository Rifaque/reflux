# RC 1, Part 3: results

The record of Part 3's first session ([the plan](RC1-PART-3-LINUX-QUALIFICATION.md), section 14). Every result is **physical Linux** (the developer's laptop) unless marked otherwise. No serials, network addresses, user names or credentials. Evidence: [`docs/verification/rc-1-part-3-linux/`](../../../verification/rc-1-part-3-linux/).

Results are one of: **PASS** (acceptance met, with evidence), **FAIL** (tested and failed), **BLOCKED** (could not be run, with the reason), **NOT RUN** (no test this session), **INCOMPLETE** (started; acceptance not yet met).

**Verdict of the session (2026-12-08): Part 3 is INCOMPLETE.** The package, the B-139 investigation, the 30-minute sustained run, hardware decoding per codec, the hybrid GPU (B-104) and the GameSir walk passed; B-158 (the screen locking during a film) was found, fixed and verified on the laptop; **B-159 (intermittent fixed dots in the picture with Intel hardware decoding in the integrated renderer) was found and is open, High**; and a set of checks was not reached (section 12).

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

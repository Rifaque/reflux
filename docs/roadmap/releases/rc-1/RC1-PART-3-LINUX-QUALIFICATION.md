# RC 1, Part 3: physical Linux qualification

**Status: CLOSED administratively on 2026-12-08, with its unresolved risks carried forward** ([its results](RC1-PART-3-RESULTS.md); section 13 for the reconciliation, section 14 for the final disposition and the Part 4 handover). Three sessions on 2026-12-08: the package (A8 included), the 30-minute run (B-139 not reproduced), hardware decoding per codec, B-104, the GameSir, the lifecycle (10 of 10) and the developer's desktop checks passed; B-158 was found, fixed and verified; B-157 was resolved by documentation; **B-159 (dashes in the picture with Intel hardware decoding) is mitigated but open, High**, by the developer's decision; **C2 (30 min full screen) failed on dropped frames on the HDMI screen (B-161, open, Medium; not `opengl-pbo`, by the final session's two runs)**; two window tests fail on GNOME (B-160, open, Low); and the checks not run are deferred there, each with its reason. Added by the developer's decision of 2026-12-06 ([DECISIONS.md](../../../decisions/DECISIONS.md)). Part of [RC 1](README.md); follows [Part 2](PART-2.md), followed by [Part 4](RC1-PART-4-WINDOWS-QUALIFICATION.md). Release preparation is separate and comes after Part 4.

**Where:** the developer's physical Ubuntu laptop. **What:** everything Linux that a VM, a container or hosted CI cannot establish: the `.deb` on real hardware, the GPU, its drivers and hardware decoding, the real sound path, a real compositor, physical input, and [B-139](../../../BETA-BUG-TRACKER.md#b-139). Results go in [VERIFICATION.md](../../../verification/VERIFICATION.md) (the environment named with each), findings in the [tracker](../../../BETA-BUG-TRACKER.md) with the next free ID; the filled-in [results template](RC1-PART-3-RESULTS-TEMPLATE.md) is the record of the run.

**Rules.** The physical laptop's results are "physical Linux", never confused with the QA VM's. Discover the GPU and drivers (section 1); assume nothing. Device serials, network addresses, user names and credentials stay out of the repository and the results. A failure is compared with Beta 3 (`v0.9.0-beta.3`) before it is called a regression. Playback-affecting settings are not changed to make a check pass; a change needs its own tracker entry and evidence (B-139's rule).

## 0. What to bring

| Item | Where it comes from |
| --- | --- |
| The `.deb` under test | The Release workflow's Linux job on the commit Part 3 starts from (`reflux-<version>-linux-amd64.deb` and `SHA256SUMS`; artifact `linux`), or `./gradlew :desktop:app:packageLinuxDeb -Preflux.android=false` on the laptop (Linux only; needs `dpkg-deb`, `fakeroot`). Record the file's SHA-256 and the commit |
| The previous package, for the upgrade | A `.deb` built from the Part 2 closing commit (or the earlier of two Part 3 builds); Beta 3 had no `.deb`, so its tarball is the "tarball to package" path |
| The tarball | `reflux-<version>-linux-x64.tar.gz` from the same release run (the archive path stays supported) |
| Test media | `tools/qa/make-sync-media.sh <dir>` (section 4): eight files, H.264, HEVC 8- and 10-bit, AV1, CFR and VFR, 23.976 to 60 fps, 1080p and 4K, AAC, E-AC-3, Opus, 5.1 AC-3. Plus real films with SRT, ASS and PGS subtitles, one HDR file if an HDR display exists, and the Jellyfin test server for one streamed film |
| Tools on the laptop | `sudo apt install pciutils mesa-utils vulkan-tools vainfo vdpauinfo intel-gpu-tools radeontop nvtop ffmpeg libmpv2 lintian desktop-file-utils xdotool wmctrl x11-utils sysstat pipewire-bin pulseaudio-utils` (each optional; the inventory script says what is missing) |
| Repository checkout | For the automated checks (A1 to A3 of the acceptance procedure) and the scripts in `tools/qa/` |

## 1. Hardware inventory (do first)

Run `tools/qa/linux-inventory.sh > inventory.txt` in the desktop session (not over SSH, so the session type and display are the real ones) and copy it into the results template, section 1. It reads only, and prints no serial, MAC or IP address, host name or user name. From it, record:

- Distribution, kernel, architecture, session type (X11 or Wayland), desktop and compositor.
- Processor, memory (total and available), free storage on `/`, `/opt` and the home folder, Secure Boot state (read only).
- Every GPU, which drives the internal display and which an external one, the kernel driver of each (`i915`/`xe`, `amdgpu`, `nvidia`, `nouveau`), Mesa and NVIDIA versions.
- OpenGL renderer string (GLX and EGL), Vulkan devices.
- VA-API: the driver per render node and the profiles for H.264, HEVC Main and Main10, AV1, VP9.
- Displays: resolution, refresh rate, scale.
- Sound server (PipeWire or PulseAudio), its version, the default sink and its sample format; the outputs available (speakers, HDMI, Bluetooth, USB).

A hybrid laptop (two GPUs) is the case B-104 was found on: record which render node is first.

## 2. A: Ubuntu package and desktop integration

Each line is pass or fail, with its evidence (command output, a screenshot of Reflux's own window or the dock).

| # | Check | Command or action | Pass when |
| --- | --- | --- | --- |
| A1 | Package integrity | `dpkg-deb --info reflux_*.deb`; `dpkg-deb --contents …`; `lintian reflux_*.deb` | Package `reflux`, version in Debian syntax (`0.9.0~rc.1` style), Section `video`, Maintainer RSX Develops, `Depends` includes `libmpv2`; files under `/opt/reflux`, the menu entry and hicolor icons only; lintian reports nothing about the control file, scripts or menu entry (RELEASE.md, "The Ubuntu package", lists what it always reports) |
| A2 | Fresh install | `sudo apt install ./reflux_*.deb` on a laptop without Reflux | Exit 0; `libmpv2` pulled in if missing; `dpkg -s reflux` installed |
| A3 | Menu, icon, identity | Open Activities, search "Reflux"; launch; check the dock | Reflux's icon (not a generic one) in the menu and dock, name "Reflux"; the running window grouped under that icon (`xprop WM_CLASS` → `reflux`; B-083, B-102, B2-011); `desktop-file-validate /usr/share/applications/reflux.desktop` clean |
| A4 | No per-user entry | `ls ~/.local/share/applications/reflux.desktop` after the first launch | Absent (the package's Reflux writes none and removes an archive's old one) |
| A5 | First launch | Launch from the menu | Reflux starts; `~/.local/share/reflux/reflux.log` names the version and commit, the renderer line (`linux-mpv-gl-integrated`), Skiko's API |
| A6 | Data | Add a folder of the test media, sign in to the Jellyfin test server, set a profile PIN, watch part of a film | All kept after quitting and relaunching |
| A7 | Upgrade | `sudo apt install ./reflux_<newer>.deb` over the older | Exit 0, version updated, A6's data intact, menu entry and icon still there, no duplicate entries |
| A8 | Tarball to package | With the tarball's Reflux used first (its entry written to `~/.local/share/applications`), install the package | The package's entry is the one in the menu; the tarball's per-user entry removed by the package's Reflux on its first start; data kept |
| A9 | Remove | `sudo apt remove reflux` | `/opt/reflux` gone, menu entry and icons gone (menu caches refreshed), `~/.local/share/reflux` untouched |
| A10 | Purge | Reinstall, then `sudo apt purge reflux` | As A9; nothing else in the home folder touched |
| A11 | Reinstall | `sudo apt install ./reflux_*.deb` after A10 | Starts with the kept data (library, profiles, watch state) |
| A12 | Dependencies | `apt-cache policy libmpv2`; `ldd /opt/reflux/lib/runtime/lib/*.so 2>/dev/null \| grep 'not found'` | libmpv from Ubuntu's archive; no unresolved library |
| A13 | MIME and file manager | Right-click a video file → Open With | Reflux is **not** offered (it registers no MIME types by design; "Open with Reflux" is a V1.3 item); no error |
| A14 | Second launch | Launch Reflux again while it runs | As decided (B-103): a second Reflux opens; record it |

## 3. B: GPU and rendering

Follow [LINUX-PLAYBACK-ACCEPTANCE.md](../../../verification/LINUX-PLAYBACK-ACCEPTANCE.md), Part 1 (E1, R1 to R6, P1 to P9, D1 to D4) and Part 2, on this laptop; record each check's ID. In addition:

| # | Check | How | Pass when |
| --- | --- | --- | --- |
| B1 | Renderer per GPU | Play a film on the internal display; if there is an external display on the other GPU, there too | `linux-mpv-gl-integrated` both times; the log's OpenGL renderer matches the GPU driving that display |
| B2 | Hardware decoding per codec | Each test file, windowed; read Playback details (Advanced → Playback details) after 120 frames, or the timing log | `hwdec-current` is `vaapi-copy` (Mesa) or the NVIDIA path for every codec the GPU's VA-API profiles list (section 1); `no` only where the profile is absent |
| B3 | The decoding GPU is the drawing GPU (B-104) | On a hybrid laptop: `REFLUX_PLAYBACK_TIMING=1`, play the 4K HEVC 10-bit file; `intel_gpu_top` / `radeontop` / `nvtop` beside it | The GPU that decodes is the one drawing Reflux's window; record both |
| B4 | Software fallback | `REFLUX_RENDER_HWDEC=no` | Plays; processor use higher; no failure |
| B5 | Windowed vs full screen | The 1080p 60 and 4K 23.976 files, windowed then full screen, 5 min each, timing log on | Dropped frames and the largest gap between draws (`timingSample`) recorded for both; no growth over time |
| B6 | Compositor | Under Wayland (default) and an X11 session (log out, "Ubuntu on Xorg" if offered) | Both play; record any difference in drops or gaps |
| B7 | Native window comparison | `REFLUX_NATIVE_VIDEO_WINDOW=1`, same files | Plays in libmpv's own window; drops compared with B5 |
| B8 | GPU load | `intel_gpu_top` / `radeontop` / `nvtop` during B5 | Video engine busy with hardware decoding; render engine not saturated |

## 4. C: Playback (with B-139)

**Media:** `tools/qa/make-sync-media.sh ~/reflux-media` (about 20 minutes on a laptop; `--short` makes 20-second versions to check the decoders first). A white square flashes for the first 42 ms of every second and a 1 kHz tone sounds for the first 50 ms, so an offset can be seen and heard. Record `SHA256SUMS` (the hashes differ from section 7 of the investigation, made with another FFmpeg build).

**Logging:** launch with `REFLUX_PLAYBACK_TIMING=1 /opt/reflux/bin/Reflux` (or from a terminal with the variable exported). One line every 10 s goes to `~/.local/share/reflux/reflux.log`: position, A/V offset, `total-avsync-change`, drops (output, decoder), delayed and mistimed frames, rates, decoder, outputs, the renderer's draws and longest gap, memory and processor time. No file names or titles are written.

| # | File | Mode | Length | Pass when |
| --- | --- | --- | --- | --- |
| C1 | H.264 1080p 23.976, AAC | windowed, hardware decoding | **30 min** | A/V offset stays within ±40 ms (`avsync`, every sample); `total-avsync-change` does not trend; output drops after the first minute ≤ 1 per 10 min; resident memory and render time flat (first 5 min vs last 5) |
| C2 | Same | full screen | 30 min | As C1 |
| C3 | Same | software decoding (`REFLUX_RENDER_HWDEC=no`) | 10 min | As C1 |
| C4 | H.264 1080p 60 | windowed and full screen | 10 min each | As C1 |
| C5 | HEVC 8-bit 1080p 24, E-AC-3 44.1 kHz | windowed | 10 min | As C1; audio resampled without drift |
| C6 | H.264 30 fps VFR, Opus | windowed | 10 min | As C1; no drift from the missing frames |
| C7 | HEVC 10-bit 2160p 23.976 | full screen | 5 min | As C1, or the GPU's limit recorded (decoder drops with a reason) |
| C8 | AV1 1080p 23.976 | windowed | 5 min | As C1 where VA-API lists AV1; otherwise software decoding recorded |
| C9 | H.264 2160p 60 | full screen | 5 min | As C1, or the limit recorded |
| C10 | AC-3 5.1 48 kHz | windowed | 5 min | Plays; downmix or passthrough as configured; no drift |
| C11 | Seeking | Any long file | 20 seeks forward and back, chapter skips on a film with chapters | Picture and sound resume together; offset back within ±40 ms within 2 s |
| C12 | Pause and resume | C1's file | Pause 1 min, resume, 5 times | No offset step after resume |
| C13 | Subtitles | Real films with SRT, ASS, PGS | Switch tracks while playing | Shown, timed, styled as Settings say (J) |
| C14 | Refresh rates | If the display offers 60 and another rate (e.g. 120/144 or 50) | C1's file 5 min at each | As C1 |
| C15 | Streamed | One film from the Jellyfin test server | 10 min | As C1 |
| C16 | Comparison outside Reflux | C1's file with the standalone libmpv client (investigation, section 6) | 10 min | Same libmpv's behaviour recorded beside Reflux's |

**B-139 specifically:** if any run shows the picture slowing or the sound running ahead, keep that log whole, note the time it began, and repeat the same file with `REFLUX_NATIVE_VIDEO_WINDOW=1` (takes Reflux's drawing out) and with `REFLUX_RENDER_HWDEC=no` (takes copy-back decoding out). Those three logs, with section 1's inventory, are the evidence B-139 needs ([PLAYBACK-SYNC-INVESTIGATION.md, section 8](PLAYBACK-SYNC-INVESTIGATION.md#8-status)). If no run shows it, B-139 is recorded as not reproduced on physical Linux with this hardware, and stays open until the tester's own log or a fix exists.

## 5. D: Audio

| # | Check | How | Pass when |
| --- | --- | --- | --- |
| D1 | Backend in use | Playback details, or the timing log's `ao=` | `pipewire` (or `pulse`) on Ubuntu 26.04; record it and the rate (`audio-rate=`) |
| D2 | Default output | Play C1's file | Sound through the session's default output |
| D3 | Device switching | While playing, switch output in Settings → Sound (speakers ↔ headphones, HDMI, Bluetooth if present) | Sound moves within 2 s; picture continues; offset recovers (Bluetooth adds its own latency: record it) |
| D4 | Sound server restart | `systemctl --user restart pipewire pipewire-pulse wireplumber` while playing | Playback continues or recovers; Reflux does not hang (B-131, B-108's behaviour) |
| D5 | Start with no sound server | `systemctl --user stop pipewire pipewire-pulse wireplumber pipewire.socket pipewire-pulse.socket`, then play | Picture plays; nothing hangs (B-131); after restarting the server, the next playback has sound |
| D6 | Suspend and resume | Pause, suspend the laptop 1 min, resume, play | Sound and picture resume together |
| D7 | Long run | C1's 30 min with D1's output | No crackle or dropouts noted; offset bounded as C1 |
| D8 | Sample rates | 44.1 kHz (C5) and 48 kHz (C1) back to back | Both play at the right pitch and speed |

## 6. E: Desktop and interaction

| # | Check | Pass when |
| --- | --- | --- |
| E1 | Keyboard: every screen reachable by Tab/arrows, Enter, Escape as Back; shortcuts (Space, F, M, arrows in the player) | As INPUT_MODEL.md |
| E2 | Mouse: hover, click, scroll, the player's controls appear with the pointer and hide | As Windows |
| E3 | Focus: the ring visible with keyboard, not with mouse; the ring whole at 100 % and 150 % interface size (H2 to H4, B-144) | No clipped or overlapping ring |
| E4 | Window: resize, maximise, full screen (F11 and the button), move between displays | Layout follows; video follows (P3) |
| E5 | Mini-player: dock, rounded corners (B2-005), back to the full player, close (B-125) | As described |
| E6 | Tooltips over the video (B2-006) | In front of the video |
| E7 | High DPI: 100 %, 125 %, 200 % desktop scale (and `REFLUX_SCALE`) | Sharp, right size (B-063) |
| E8 | Multi-monitor, different refresh rates | Window and video move cleanly; playback rate follows the display |
| E9 | Controller (if a physical one is attached; the procedure is [section 10](#10-controllers-e9-in-full)): Xbox, PlayStation, 8BitDo; D-pad, A/B/X/Y, Start, View, sticks, triggers (INPUT_MODEL.md, "Controller mapping"); disconnect and reconnect while browsing and while playing | Layout and glyphs right for the family (B-127, B-142: an 8BitDo's numbered buttons); no stuck input; reconnect resumes |
| E10 | Lifecycle: close the window while playing (position kept); quit; `pgrep -f Reflux` empty (B-101) | Process ends every time (10 tries) |
| E11 | Folder chooser keys (B-112) | Typing in the chooser does not trigger Reflux's shortcuts |

## 7. F: Performance and reliability

| # | Measure | How | Record |
| --- | --- | --- | --- |
| F1 | Start-up | Cold (after reboot) and warm launch to Home with the library loaded: time from launch to "Recently Added" visible (stopwatch or `reflux.log` timestamps) | Seconds, 3 runs each |
| F2 | Screen entry | `./gradlew :ui:jvmTest --tests dev.reflux.ui.ScreenEntryPerformanceTest --rerun -Preflux.perf=true` in the checkout (the JVM harness on this machine) | The table it prints; compare with [PERFORMANCE-AUDIT.md](PERFORMANCE-AUDIT.md) |
| F3 | Large library | Point Reflux at a folder of 1,000+ files (the CLI's fixture generator or real media) | Scan time; Home, Movies, Search responsiveness; memory |
| F4 | Library refresh during playback | Refresh a large source while C1's file plays | No stutter (drops as C1); no database lock error in the log |
| F5 | Long session | 2 h of mixed browsing and playback | Resident memory (`ps -o rss`) at start and end; no growth trend; no errors |
| F6 | CPU and GPU use | `pidstat -u -r -p $(pgrep -f /opt/reflux) 10` during C1; GPU tool beside it | Average processor %, GPU engine % |
| F7 | Render delays | The timing log's longest gap between draws during C1/C2 | No gap > 200 ms after the first minute (the mechanism the VM found) |

## 8. G: Historical Linux regressions

Each issue below is retested on the laptop and its tracker entry updated with the result (or marked not applicable with the reason). Status is today's (2026-12-06).

| Issue | What | Today | Part 3 check |
| --- | --- | --- | --- |
| B-031 | libmpv under non-C numeric locales | Fixed; VM and containers | Launch under `LC_NUMERIC=de_DE.UTF-8`; plays |
| B-043 | Install hint names the right package | Fixed | Remove libmpv2 temporarily (tarball): hint names `libmpv2` |
| B-058 | Video over the controls on Wayland | Fixed | C1 under Wayland: controls in front (P2) |
| B-063 | Scaled desktop drawn at 100 % | Fixed (VM only) | E7 |
| B-083, B-102, B2-011 | Dock icon, window class, logo | Fixed; VM | A3 |
| B-084 | Two windows on Hyprland | Fixed (physical pending) | One window under GNOME; Hyprland not required |
| B-092, B-100 | Fallback renderer cosmetics, square corners | Fixed / known | R5, P4 |
| B-099 | OpenGL context replaced during playback | Fixed (physical) | P5 |
| B-101 | A process left without a window | Open, not reproduced | E10 |
| B-103 | A second launch opens a second Reflux | Decided | A14 |
| B-104 | `vaapi-copy` on the wrong render node (hybrid) | Fixed in source; hybrid laptop pending | B3 |
| B-108, B-131, B2-002 | Sound server away | Fixed, VM | D4, D5 |
| B-112 | Folder chooser keys | Fixed | E11 |
| B-125, B-126, B2-005, B2-006 | Mini-player close, outlines, corners, tooltips | Fixed | E5, E6 |
| B-127, B-142 | 8BitDo layout and glyphs | Fixed (simulated, fixtures) | E9 with a physical 8BitDo |
| B-130 | A black bar at the window's foot (Hyprland, once) | Not reproduced | Watch during E4; reopen only if seen |
| B-132 | A controller's skip and D-pad volume on desktop | Fixed (automated) | E9 |
| B-139 | Playback slows, sound ahead | **Open** | Section 4 |
| B-089 | Phone-layout tests and fonts | Fixed in source | A1 of the acceptance procedure (`check` with CI's fonts) |
| B-076 to B-081, B-106, B-107 | Hosted-CI intermittents | Fixed / not reproduced | A1 to A3 of the acceptance procedure on the laptop |
| B-147 | Details' actions on one line by touch (Linux text width) | Fixed; hosted Ubuntu | Covered by A1 (`DetailActionsLayoutTest`) |
| B2-008 | `SQLITE_BUSY` under concurrent writes (a PIN set while the library wrote; the WAL snapshot history in [VERIFICATION.md](../../../verification/VERIFICATION.md)) | Fixed | F4: no "database is locked" or `SQLITE_BUSY` in the log while a large source refreshes during playback |
| B-026 | Windows only: the JDK 21 launcher's second process | Fixed (Windows VM, hosted) | Not applicable to Linux's launcher; E10 is Linux's lifecycle check |
| B-150, B-152 | The first window's size; the minimum size above 100 % (Windows) | B-150 fixed on every system; B-152 open, Windows | E4 and E7: the first window fits the work area at 100 % and 200 %; note whether the window can be made smaller than the minimum (B-152 has been seen only on Windows) |

## 9. Automated checks on the laptop

From the checkout, as LINUX-PLAYBACK-ACCEPTANCE.md A1 to A3: `FONTCONFIG_FILE=$PWD/tools/ci/fonts.conf REFLUX_REQUIRE_ENGINE_TESTS=true ./gradlew check :tools:cli:installDist -Preflux.android=false --continue --rerun-tasks`, then `tools/ci/desktop-window-tests.sh --no-daemon --rerun` in the desktop session with windows visible. Record test counts and failures; compare with hosted CI.

## 10. Controllers (E9 in full)

Three kinds of evidence, never counted as one another:

| Kind | Where it stands | What it shows |
| --- | --- | --- |
| Simulated (automated) | `GamepadTest` (event fixtures for 8BitDo in XInput and DInput modes, Linux and Windows), `ControllerGlyphTest`, `TypingWalkTest`, the controller walks in the UI harness | That the mapping and glyphs follow from the names and button numbers the fixtures assume; not that a real pad reports them |
| Android, physical | The phone, tablet and Fire TV walks (Part 2, I1 and I2) | Android's input stack only; says nothing of Linux's |
| Linux, physical | This section, on the laptop | The real pad's identity, numbering and behaviour under Linux's kernel drivers |

For each pad available (an 8BitDo first, in every mode its switch offers; then Xbox and PlayStation if at hand), USB and then Bluetooth:

1. Before Reflux: `cat /proc/bus/input/devices` (the pad's `Name` and `Vendor`/`Product` only; drop `Uniq`, which is the Bluetooth address), and `evtest` on its event node for each button. Record name, vendor:product, mode, connection, and the kernel code of each face button.
2. Launch Reflux. The hint bar's glyphs: Xbox letters for XInput and 8BitDo pads, PlayStation symbols only for a Sony pad (B-127). A, B, X (Media Quick View on a film), Y (sidebar), Start (sidebar to icons), View, LB/RB, LT (hints), RT, both sticks and their presses, the D-pad: each as [INPUT_MODEL.md](../../../product/INPUT_MODEL.md), "Controller mapping". The face button marked Y opens the sidebar and the one marked X Quick View, whatever their numbers (B-127, B-142).
3. Type a search with the Reflux keyboard; enter a profile PIN.
4. Player: play, pause, seek with the right stick (B-029), the mini-player and back (B-068), close with RT or B held (B-052).
5. Unplug (or switch off) while browsing and while playing; reconnect: input resumes, nothing stuck, no repeated press.
6. Rumble: off by default (F-006); turned on, a tick on move and a firmer one at a row's end, if the pad has motors.

Record each pad as a row: model, mode, connection, name and IDs as the kernel reports them, glyphs shown, each mapping step pass or fail. A pad whose name or numbering differs from `GamepadTest`'s fixtures gets a fixture of its own and a tracker entry.

## 11. The first session (commands)

In a terminal **in the laptop's graphical session** (not over SSH), from the checkout at the commit under test:

```sh
git fetch origin && git checkout rc-1 && git pull --ff-only && git rev-parse --short HEAD
ev=~/reflux-part3/$(date +%Y%m%d)-$(git rev-parse --short HEAD)
mkdir -p "$ev"/inventory "$ev"/package "$ev"/playback "$ev"/audio "$ev"/desktop "$ev"/controllers "$ev"/perf "$ev"/automated
tools/qa/linux-inventory.sh > "$ev/inventory/inventory.txt"; less "$ev/inventory/inventory.txt"   # read it before keeping it
tools/qa/make-sync-media.sh ~/reflux-media --short > "$ev/playback/media-short.txt"            # the decoders, quickly
sha256sum reflux_*_amd64.deb > "$ev/package/deb.sha256"; dpkg-deb --info reflux_*_amd64.deb > "$ev/package/info.txt"
```

Then section 2 (A1 onward), then the full media (`tools/qa/make-sync-media.sh ~/reflux-media`, about 20 minutes) while A runs. Launch for every playback check with `REFLUX_PLAYBACK_TIMING=1 /opt/reflux/bin/Reflux` and copy `~/.local/share/reflux/reflux.log` into `"$ev/playback/<check>.log"` after each (it names no files or titles). Fill [the results template](RC1-PART-3-RESULTS-TEMPLATE.md) as each check finishes; commit evidence from `$ev` only after reading it (no names, addresses or serials).

**Evidence layout** in the repository, when committed: `docs/verification/rc-1-part-3-linux/` with the same folders (`inventory/`, `package/`, `playback/`, `audio/`, `desktop/`, `controllers/`, `perf/`, `automated/`); screenshots of Reflux's own window only.

## 12. Prerequisites and known risks

- **Prerequisites:** the laptop on mains power, sleep disabled for the long runs (C1, C2, F5) and restored after; the Jellyfin test server reachable for A6 and C15 (its address is not written down); about 25 GB free for the media and logs; the user in the `video` and `render` groups; `sudo` for the package checks only.
- **Nothing in Part 3 changes the boot configuration, Secure Boot, the boot loader, partitions or drivers.** If a driver is missing (VA-API, NVIDIA), record it as found; installing one is a separate decision of the developer's, and its result is labelled with it.
- **Hybrid graphics** (B-104): which GPU decodes depends on the render node order; record it, and do not force a GPU with environment variables except in B3's comparison.
- **Wayland vs XWayland:** Reflux runs through XWayland; `xrandr` sees XWayland's outputs, GNOME's own view is the inventory's "Monitors" line.
- **B-139 may not reproduce** on this hardware; a recorded non-reproduction is a result, not a fix (section 4).
- **The `.deb` upgrade** needs two package versions (A7): a build from the Part 2 closing commit and one from Part 3's, or a local build with `-Preflux.version=` of a version the developer names; a build made only for the test is labelled so and never published.

## 13. Exit

- Every check above has a result (pass, fail with a tracker entry, or not applicable with the reason).
- Ubuntu 26.04 is supported for the `.deb` only if section 2 passes (RC 1, "Supported Ubuntu versions").
- B-139: either evidence that settles it, or a recorded "not reproduced on physical Linux" with this hardware.
- Every change made in Part 3 is listed for [Part 4](RC1-PART-4-WINDOWS-QUALIFICATION.md)'s cross-platform regression.
- Results and logs committed (logs without names or addresses), the tracker updated, `rc-1` pushed, hosted CI green.

## 14. The first session: a three-hour plan

Part 2 closed on 2026-12-07 ([its verdict](PHASE-TWO-RESULT.md#m-part-2-complete-2026-12-07)). The first session is a focused qualification and debugging session of **three hours at most**. What does not fit is recorded as not run, with the reason; no acceptance criterion is weakened to fit.

**Scope:** sections 1 to 10 only. Windows (Part 4: B-026's physical check, B-152, Steam Input, Big Picture, the Steam Deck) is out of scope.

**Hardware and what to confirm before starting:**

| Item | Needed for | State known on 2026-12-07 |
| --- | --- | --- |
| The Ubuntu 26.04 laptop, on mains power, sleep off | Everything | The developer's; confirm the release, GPUs and session in step 1 |
| GameSir G7 Pro (USB, then Bluetooth if offered) | E9 | Available (used for Part 2's check) |
| An 8BitDo pad | E9 for B-127 and B-142 | Confirm whether it is at hand; if not, E9's 8BitDo row is "not run: no pad" |
| An external display, headphones or HDMI sound | B1's second display, D3 | Optional; record what exists |
| The Jellyfin test server | A6, C15 | Optional for this session; its address stays out of the repository |
| A checkout of `rc-1` at the Part 2 closing head or later | Building the `.deb`, section 9, `tools/qa/` | Push builds do not produce a `.deb` artifact; build it on the laptop (section 0) |

**Reused, not repeated:** the `.deb`'s structure, lintian, install, upgrade, remove and purge in containers and the Ubuntu QA VM (Part 2, E; software-side only); the Linux unit and engine tests in hosted CI on `3c4a875`; B-139's investigation so far ([PLAYBACK-SYNC-INVESTIGATION.md](PLAYBACK-SYNC-INVESTIGATION.md)); the Android and Windows results of Part 2. None of these stands for the laptop. They only mean a laptop failure is compared with them before it is called new.

**Acceptance for this session:** each check below meets its "Pass when" in sections 2 to 10. Section 13 is still Part 3's exit.

| Time | Block | Checks, in priority order |
| --- | --- | --- |
| 0:00 to 0:15 | Environment | Pull `rc-1`; start `./gradlew :desktop:app:packageLinuxDeb -Preflux.android=false` (section 0). Run `tools/qa/linux-inventory.sh` in the desktop session (section 1): GPUs, driver, VA-API profiles, sound server. Run `make-sync-media.sh --short`, then start the full media in the background. Any missing prerequisite is recorded and decides what follows (for example, no VA-API driver means B2 is recorded as found). |
| 0:15 to 1:30 | Install, render, play, controller | A1 to A5 and A12 (package, install, menu and icon, first launch with `linux-mpv-gl-integrated`). B1, B2 per codec on the short media; B3 if the laptop is hybrid (B-104). C1, 30 min windowed with `REFLUX_PLAYBACK_TIMING=1`, run while D1 and D2 are read. Then C5, C7 and C11 (B-139's sharpest cases). E9 with the GameSir, and the 8BitDo if present. E10 (lifecycle, B-101). Then A9, A10 and A11 (remove, purge, reinstall, data kept). A7 (upgrade) needs a second version: a test-only build with `-Preflux.version=` the developer names, never published; without one, A7 is "not run". |
| 1:30 to 2:30 | Targeted debugging | Only for a mandatory check above that failed: reproduce it, find the likely cause, compare with Beta 3, apply the smallest safe fix with a test, and add a tracker entry (next free ID). B-139 evidence, if it appears, is kept whole (section 4). Unrelated findings are filed, not chased. |
| 2:30 to 3:00 | Regression and records | Re-run the failed checks and the automated tests for anything changed. Fill the [results template](RC1-PART-3-RESULTS-TEMPLATE.md) and VERIFICATION.md (labelled "physical Linux"), update the tracker, then commit, push and watch hosted CI. |

**Left for a second session, stated as not run rather than dropped:** C2 to C4, C6, C8 to C10, C12 to C16; D3 to D8; E1 to E8 and E11; F1 to F7; section 9's full `check` (about an hour on a laptop, and it loads the machine during playback measurements); G's rows not covered above. B-139 is settled only by evidence or a recorded non-reproduction on this hardware (section 13).

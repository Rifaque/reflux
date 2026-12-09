# RC 1, Part 4: results

The record of Part 4, Windows qualification ([the plan](RC1-PART-4-WINDOWS-QUALIFICATION.md)). Every result says its environment: **physical** (the Windows 11 development machine), **VM** (`Reflux-QA-Windows-11`, VirtualBox; never physical) or **hosted CI** (GitHub's runners, named by run). No serials, network addresses, user names or credentials.

Results are one of: **PASS** (acceptance met, with evidence), **FAIL** (tested and failed), **BLOCKED** (could not be run, with the reason), **NOT RUN** (not run, with the reason), **INCOMPLETE** (started; acceptance not yet met), **WAIVED** (waived by the developer; none was), **ACCEPTED KNOWN LIMITATION** (a recorded decision keeps it).

**Verdict: Part 4 is closed (2026-12-09).** Every check has a result. Everything automation, the VM, the physical machine and the developer's own session could reach passed, with two exceptions that are named and not passed: the **DualSense checks are BLOCKED** (no DualSense is available; carried, by the developer's decision) and **C4 at 59.951 Hz** is recorded as the refresh rate's arithmetic, not as a Reflux defect (B-164, Not Reproduced after a controlled comparison; C4 is judged on a display at least as fast as the film, and passes there). No version changed, nothing was tagged or published. Sections 12 to 16 are the dispositions, the limitations, what remains before RC 1, the repository's state and the Phase 5 recommendation.

## 0. P4-0: starting point, environment and plan

### Starting point

| | |
| --- | --- |
| Branch | `rc-1`, fast-forwarded from `b338c38` to `origin/rc-1` (8 commits, no local changes) |
| Starting commit | `a0ff9a5` "docs: close RC 1 Part 3 administratively and hand over to Part 4" |
| Hosted CI on it | CI 48087328685, green on attempt 3; Release 48087328549, green. Attempt 1: Linux UI shards 1 and 2 cancelled at their 75-minute limit, having spent 65 and 75 minutes in "Install libmpv, FFmpeg, and a virtual desktop" (Ubuntu's mirror answering slowly); attempt 2: Linux shard 2 spent 51 minutes there, then Gradle could not resolve the Kover plugin (`UnknownPluginException`). No test failed in any attempt |
| Official version | `0.9.0-beta.3` (`gradle.properties`), unchanged |

### Environment

| | |
| --- | --- |
| Development machine (physical) | Windows 11 Home 10.0.26300; Intel Core Ultra 7 255HX, 31.4 GB; hybrid graphics: Intel Graphics (driver 32.0.101.8860, the laptop panel 2560 × 1600 at 165 Hz) and NVIDIA GeForce RTX 5060 Laptop GPU (32.0.16.2135, an external 2560 × 1440 at 143 Hz); a virtual display driver also installed; 122 GB free on C: |
| Build tools | Gradle 9.7.1 (wrapper), launcher JDK Temurin 22.0.2, the build's JDK 21 toolchain; JDK 25 present (B-026's launcher); Android SDK at the user's default location; libmpv in `.reflux/native/` (engine tests run) |
| Android devices | **None attached** (`adb devices`, 2026-12-09) |
| Steam | Installed on the development machine |
| Windows QA VM | `Reflux-QA-Windows-11`: powered off, current snapshot "clean, before Reflux" (Windows 11 Home 10.0.26300, Guest Additions 7.2.22, no Reflux; taken 2026-12-06); 4 vCPU, 8 GB, VBoxSVGA, 3D acceleration off; VirtualBox 7.2.22 |

### Plan corrections made

- **The RC's number:** `1.0.0-rc.1`, never `0.9.0-rc.1` (the developer, 2026-12-09; DECISIONS.md). Corrected in VERSIONING.md's stage table and examples, the RC 1 plan, ROADMAP.md and BETA.md. Historical records keep what they said.
- **Status:** the RC 1 plan's status line still said Part 3 was next; ROADMAP.md and BETA.md likewise. Corrected, with Part 3's closure and handover.
- **The Part 4 plan:** the starting commit and Part 3's handover (section 14, not only 10); 2.1's command (`check` already includes `:ui:jvmTest` locally); 2.3 now runs `tools/ci`'s tests as CI does; 2.5 (Android unit tests and lint are hosted CI's Android job, not in 2.1); 2.6 only if Android or shared code changed (nothing did since Part 2); the installer is a local build (the rehearsal keeps none); the version-dependent checks use the qualification-only `1.0.0-rc.1` build as Part 2 did; B-026's physical confirmation spelled out.

### What Part 3 changed that Windows runs

`git diff 3c4a875 a0ff9a5`, outside `docs/`: only `desktop/app` (`DesktopPlatform.kt`, `LinuxGlVideo.kt`, `LinuxIdleInhibitor.kt`, `Main.kt` and their tests, `WindowHarness.kt`) and `tools/qa/linux-inventory.sh`. Nothing under `core`, `library`, `ui`, `playback`, `sources` or `android`.

## 1. Commits

| | |
| --- | --- |
| Start | `a0ff9a5` (Part 3's closure) |
| Under test | `b185284`: the P4-0 corrections, the CI changes (B-162) and the VM scripts; every local, VM and physical result below is of this commit's build unless it says otherwise |
| Then | `7a5d204`: one test waits for its own saves (B-163); `682b834`, `16579b0`: the records. The closeout commit: B-164's comparison (the measurement test made to run on Windows), a Steam regression test, the developer's session, and these records; its SHA and CI run are in VERIFICATION.md's Part 4 closeout section |
| Official version | `0.9.0-beta.3` throughout; `gradle.properties` never changed |

## 2. Builds used

Made locally with the pinned Inno Setup 7.1.1 (`tools/release/inno_setup.py`); none published, tagged or uploaded. SHA-256 in [logs/installers.sha256](../../../verification/rc-1-part-4-windows/logs/installers.sha256).

| Build | What | SHA-256 (first 16) |
| --- | --- | --- |
| `cur-setup.exe`, `cur.zip` | `b185284`, `0.9.0-beta.3` (FileVersion 0.9.33), the commit under test | `1691993B13403F49`, `5CE24E1500FBB05C` |
| `QUALIFICATION-ONLY-1.0.0-rc.1-setup.exe` | the same commit built in a detached worktree with `-Preflux.version=1.0.0-rc.1` (FileVersion 1.0.61, Installed apps "1.0.0-rc.1"); the worktree was removed; the main tree stayed clean with `reflux.version=0.9.0-beta.3` | `4A2ACA8333E8AC80` |
| `beta3-setup.exe` | Beta 3 as published (`7113a04`); matches the release's `SHA256SUMS` | `579F6ABF9D5A0949` |

## 3. Automated qualification (physical Windows 11 and hosted CI)

| Check | Environment | Result |
| --- | --- | --- |
| `./gradlew check :ui:jvmTest :tools:cli:installDist -Preflux.android=false --continue --rerun-tasks` | physical, `b185284`'s tree with the P4-0 edits uncommitted | 1,939 tests, 1 failed, 48 skipped, 54 min 54 s. The failure: `BuildIdentityTest.theBuildRecordsTheCommitItWasMadeFrom`, because files were edited while the run was going (the build recorded a clean tree, the test then saw a modified one). **PASS** once committed: the test alone on `b185284`, clean, `commit=b185284`, `modified=false`. Every other suite passed, including both of B-044's intermittents at the first attempt |
| Desktop window tests, `-Preflux.windowTests=true` | physical, `b185284` | 168, 1 failed, 22 skipped, 9 min 35 s. The failure is B-121 (`ChooserKeysWindowTest.comingForwardLeavesFocusWhereItWas`, this PC's displays: a second 800 × 600 screen at −800, 0); its class alone again: 2, 1 failed, the same. Accepted limitation, unchanged. `EmbeddedPlaybackTest` and `MiniPlayerTest` (B-090) passed |
| `tools/ci` tests | physical | 52, 45 pass, the 7 `test_libmpv_cache_key` failures are Windows-only (a `bash` path) and the same at `a0ff9a5`; hosted CI runs them on Linux, green |
| Hosted CI on `b185284` | CI 48156441614 | Every job green but Windows UI shard 4: one test, B-163; the coverage gate and "All checks passed" failed with it, as designed. Release rehearsal 48156441694 green |
| Hosted CI on the final commit | see section 11 | |
| Android unit tests, lint, minified release | hosted CI's Android job | **PASS** (no Android device attached; nothing under `android/` or the shared modules changed since Part 2, so no on-device run was needed: 2.6) |
| Website, release tools, links, workflow lint, secrets, OSV | hosted CI | **PASS** |

## 4. Installer lifecycle (VM: `Reflux-QA-Windows-11`)

From the snapshot "clean, before Reflux", driven only through VirtualBox (keystrokes and the VM's own screen). Logs and screenshots in [rc-1-part-4-windows](../../../verification/rc-1-part-4-windows/). The guest's display went dark after a few minutes idle the first time, which looked like a frozen VM; the session was restarted from the snapshot with the display timeout off.

| # | Check | Result |
| --- | --- | --- |
| 3.1 | Fresh install, interactive and silent | **PASS**: the wizard's pages ([20](../../../verification/rc-1-part-4-windows/20-wizard-2.png), [21](../../../verification/rc-1-part-4-windows/21-wizard-done.png)); `%LOCALAPPDATA%\Programs\Reflux`; Installed apps "Reflux", 0.9.0-beta.3, RSX Develops, icon; Start menu shortcut; no desktop shortcut; `win.norestart=true` in `Reflux.cfg`. Silent installs exit 0 (`running.txt`, `install-beta3.txt`) |
| 3.2 | First launch | **PASS**: window in 14 s; `reflux.log` "Reflux 0.9.0-beta.3 (b185284) started"; one Reflux process |
| 3.3 | Identity | **PASS** for the name and icon: `FileDescription` and `ProductName` "Reflux", company RSX Develops; the taskbar button shows Reflux's icon ([30](../../../verification/rc-1-part-4-windows/30-launched.png)). Grouping under the Start menu shortcut: not in the VM (started by its path); **PASS** on the physical machine, the developer's E1 and E2 (section 6) |
| 3.4 | Playback | **PASS** (VM, software decoding): a 3-minute H.264/AAC film from the shared folder played ([40](../../../verification/rc-1-part-4-windows/40-playing-a.png)); Space paused at 0:23 ([42](../../../verification/rc-1-part-4-windows/42-paused.png)); three Right arrows from there to 1:00 ([43](../../../verification/rc-1-part-4-windows/43-seeked.png)); Escape docked it, playing ([45](../../../verification/rc-1-part-4-windows/45-mini.png)); closed while playing by WM_CLOSE: ended in 1.32 s, exit 0, nothing left. Two-channel output seen; sound not heard (headless VM) |
| 3.5 | Settings, Profile, Sources, Downloads | **PASS** in part: a folder source added through Windows' folder picker by keyboard ([35](../../../verification/rc-1-part-4-windows/35-library.png)); Settings walked on the physical machine (section 6). A profile PIN and a download: **NOT RUN** (Part 2's automated coverage stands) |
| 3.6 | Keyboard, focus, window | **PASS** for the keyboard: Tab, Shift+Tab and the arrows reach the first-run buttons, Play, the cards and the sidebar, each with its ring whole. Mouse, resize and maximise: not in the VM; **PASS** on the physical machine, the developer's C1 to C5 (section 6) |
| 3.7 | Upgrade | **PASS**: `b185284` → the qualification-only 1.0.0-rc.1, silent, exit 0, same folder, Installed apps 1.0.0-rc.1, `library.db` untouched by Setup, Reflux "1.0.0-rc.1 (b185284) started" with the library. And Beta 3 as published → 1.0.0-rc.1 over its library: the same (`upgrade-rc.txt`, [25](../../../verification/rc-1-part-4-windows/25-rc-over-beta3-library.png)) |
| 3.8 | Downgrade | **PASS**: over 1.0.0-rc.1, `b185284`'s and Beta 3's installers each exit 7, nothing changed: "Reflux 1.0.0-rc.1 is installed, and this is an older one (0.9.0-beta.3) … To install it anyway, add /ALLOWDOWNGRADE." |
| 3.9 | Setup while Reflux runs | **PASS**: silent exit 7, `Reflux.exe` unchanged, Reflux still running; after a normal close (WM_CLOSE, ended in 0.77 s, exit 0) the same Setup exits 0 |
| 3.10 | Uninstall | **PASS**: exit 0; install folder, Installed apps entry and Start menu shortcut gone; `%LOCALAPPDATA%\Reflux` and `library.db` kept |
| 3.11 | Reinstall | **PASS**: Beta 3 then 1.0.0-rc.1 over the kept data; `library.db` unchanged; Reflux opened with it |
| 3.12 | Scaling and contrast | **PASS** at 150 % ([54](../../../verification/rc-1-part-4-windows/54-setup-150-a.png), [55](../../../verification/rc-1-part-4-windows/55-setup-150-b.png): Setup scaled, every word and control readable, operable by keyboard; on the guest's 1024 × 768 screen it fills the screen) and with the "High contrast black" theme ([58](../../../verification/rc-1-part-4-windows/58-setup-hc-a.png), [59](../../../verification/rc-1-part-4-windows/59-setup-hc-b.png): system colours, real check boxes, bordered buttons, the artwork hidden). **200 %** (added 2026-12-09, the guest at 1920 × 1200, `LogPixels` 192: [60](../../../verification/rc-1-part-4-windows/60-desk-200.png), [61](../../../verification/rc-1-part-4-windows/61-setup-200-a.png), [62](../../../verification/rc-1-part-4-windows/62-setup-200-b.png)): **PASS**, every word and control readable and reachable by keyboard; observation: at 960 × 600 effective the window is a little taller than the work area, its bottom margin under the taskbar and the buttons' lower edge touching it (minor, not filed). First checked here; open since Part 2 |
| B-026 | `check_windows_lifecycle.ps1` on `cur.zip` | **PASS**: one Reflux process; ended within 0.77 to 0.95 s each time it was asked to close, three ways, two rounds each (`taskkill /pid` and `/im` without /f, the window's close); Setup's in-use test saw it running, then nothing |

Also seen: Beta 3 as published ran as **two** processes (B-026's launcher) and both ended at a WM_CLOSE to the window; `b185284` and 1.0.0-rc.1 ran as one.

## 5. B-026 on the physical machine

| Check | Result |
| --- | --- |
| `tools/release/check_windows_lifecycle.ps1 -Archive cur.zip` (unpacked to its own folder, its own `REFLUX_HOME`; the everyday installation not running and not touched) | **PASS**, 1 min 2 s: one Reflux process; ended within 0.67 to 0.85 s each time, three ways, two rounds each; exit code 0 each time; Setup's in-use test (`Reflux.exe` cannot be opened for writing) true while running and false after ([physical/lifecycle-physical.txt](../../../verification/rc-1-part-4-windows/physical/lifecycle-physical.txt)) |
| Alt+F4 while a film plays (the mini-player docked) | **PASS**: the process ended, no Reflux process left, no error box, no Application-log event naming Reflux |
| Setup itself on the physical machine | **NOT RUN** by design: installing would replace the everyday installation. Its in-use test is the check above; the VM ran Setup itself (section 4) |

B-026 is **Verified (physical)**.

## 6. Physical Windows: playback, GPU and interaction

The isolated copy (`cur.zip`, its own `REFLUX_HOME`) on the development machine, driven only through its own window (input sent only while it was in front and nobody else was using the machine; only its windows captured), with `REFLUX_PLAYBACK_TIMING=1`. The media from `tools/qa/make-sync-media.sh` (WSL2 Ubuntu 24.04, FFmpeg 6.1.1; 13 min 17 s; hashes in [logs/media.sha256](../../../verification/rc-1-part-4-windows/logs/media.sha256)). Timing log and summary: [physical/](../../../verification/rc-1-part-4-windows/physical/).

**The GPU:** Reflux ran on the NVIDIA GeForce RTX 5060 Laptop GPU (`nvidia-smi pmon`: Reflux.exe, C+G, its decoder busy); the display in use was the 2560 × 1440 screen on that GPU, at **59.951 Hz** (mpv's `display-fps`). Hardware decoding found at start: H.264, HEVC 8- and 10-bit, AV1 8- and 10-bit, VP9 up to 3840 × 2160 (H.264 10-bit in software). B-161 (Linux, HDMI) has no Windows counterpart here: nothing dropped on the NVIDIA-driven screen but what the refresh rate requires (C4).

| Case | Film | Run | hwdec / vo | A/V offset | Drops after the first minute | Result |
| --- | --- | --- | --- | --- | --- | --- |
| C1 | H.264 1080p 23.976, AAC, 30 min | windowed, 30 min, 179 samples | `d3d11va` / `gpu-next`, `wasapi` | max 0.0 ms; `total-avsync-change` constant (−0.020) | 0 output, 0 decoder, 0 delayed | **PASS** |
| C4 (overnight, 59.951 Hz) | H.264 1080p 60, AAC, 10 min | windowed, 10 min | `d3d11va` / `gpu-next` | max 0.3 ms | **48** output (52 in all), 0 decoder | FAIL against "≤ 1 per 10 min" as first read; superseded by B-164's investigation (below) |
| C4 (overnight, 59.951 Hz) | same | full screen (both windows 2048 × 1152, the whole display), 10 min | `d3d11va` / `gpu-next` | max 0.0 ms | **42** output (47 in all), 0 decoder | as above |
| C4 (143.912 Hz) | same | windowed, 570 s, 57 samples (the measurement test) | `d3d11va` / `gpu-next` | max 0.0 ms, `total-avsync-change` flat | 0 output, 0 decoder, 0 delayed | **PASS** |
| C4 (143.912 Hz) | same | full screen, 600 s, 60 samples (the developer's session; full screen by their observation) | `d3d11va` / `gpu-next` | max 0.0 ms, flat | 0 / 0 / 0 | **PASS** |
| C7 | HEVC 10-bit 2160p 23.976, 5 min | full screen, 5 min | `d3d11va` / `gpu-next` | max 0.0 ms | 0 / 0 / 0 | **PASS** |
| C8 | AV1 1080p 23.976, Opus, 5 min | windowed, 5 min | `d3d11va` (AV1 in hardware) / `gpu-next` | max 0.0 ms | 0 / 0 / 0 | **PASS** |

### B-164: C4's drops, investigated

Measured by a script the developer started, with no keyboard or mouse input sent ([b164/](../../../verification/rc-1-part-4-windows/b164/), its scripts in [scripts/](../../../verification/rc-1-part-4-windows/scripts/)): Sync C4 for 4 minutes per run, the same file and the same `libmpv-2.dll` (SHA-256 `E52F3F45…90A4`), through Reflux's own shell and embedded player (`IntegratedPlayerPerfTest`, made to run on Windows for this: `.mp4`, a hard link where a symbolic one needs a privilege, the Linux-only memory reading optional, a configurable length) and through libmpv alone in mpv's own window (a comparator); `d3d11va`, `gpu-next`, `video-sync=audio`.

| Display | Reflux, embedded | libmpv alone | The minimum the rate requires |
| --- | --- | --- | --- |
| 59.951 Hz | 10 output drops, 0 decoder, offset 0.003 ms | 11, 0 | about 11.8 |
| 60 Hz | **BLOCKED**: the driver kept 59.951 Hz when 60 was asked | BLOCKED | — |
| 143.912 Hz | 0, 0 | 0, 0 | 0 |
| 59.951 Hz, `display-resample` | — | 94 output drops, 138 mistimed, 42 delayed, offset up to 12 ms | — |

**Reading:** Reflux drops what libmpv drops, and both what the mismatch requires (a player that keeps the picture with the sound must lose at least 0.049 frames a second here): the embedding adds nothing. Nothing drops on a display faster than the film. Resampling is worse on this machine, so it is not adopted. The overnight runs' larger rate (about 5.3 a minute against 2.9) did not recur under control; its cause is not established. **Disposition:** B-164 **Not Reproduced** beyond the rate's minimum; C4 is judged on a display at least as fast as the film (DECISIONS.md, 2026-12-09) and **passes** there, windowed and full screen. A first 600-second run sampled past the film's end and is kept, marked invalid, not counted.

**Controls, physical:** Space paused (position 9.8 → 15.5 s over a 10-second sample), Space resumed, three Right arrows sought +30 s (55.3 s at the next sample), Escape docked the film in the mini-player ([ctl-mini-1](../../../verification/rc-1-part-4-windows/physical/ctl-mini-1.png)), F entered full screen, and Alt+F4 while playing ended Reflux cleanly (section 5). PrintWindow cannot read the video surface (black), so the picture is not in the captures; the timing log is the evidence.

**Keyboard walk, physical (5.1):** Home, the hero and Recently Added, Movies, a title's page (Play, watched, favourite, Identify, Version), the player, the mini-player, Search (tabs, a "Start with" suggestion, results), Settings (each row, Interface size, the Steam card), the folder picker. The focus ring was whole on each; no finding.

### The developer's session (physical, 2026-12-09)

The developer pressed and clicked; the isolated copy, its own data folder, the timing log on; results as the developer reported them.

| # | Check | Result |
| --- | --- | --- |
| F1 | C4 full screen, 10 min | **PASS** (above) |
| C1 to C5 | Mouse: hover, Downloads, Sources, the profile page, a title and Back, the player's controls and seek bar, resizing and maximising | **PASS** |
| C6 | "Add Reflux to Steam" by mouse | **PASS** |
| A1 to A9 | Xbox Wireless Controller: glyphs, focus, LB / RB, Y and Start for the sidebar, X for Quick View, playback, the mini-player (B, RS, B held), LT for the hints, View for full screen | **PASS** |
| B | DualSense | **BLOCKED**: no DualSense available. Carried (DECISIONS.md, 2026-12-09); the evidence for PlayStation controllers stays the simulated controller tests and `ControllerGlyphTest`, which measured the drawn marks (the triangle: within half a pixel of centre, 39 to 42 % of its circle, hint bar and keyboard, densities 1 and 2) |
| E1, E2 | Start-menu grouping: the everyday Reflux started from the Start menu | **PASS**: one Reflux button with its icon; it went at close |
| — | The Reflux keyboard's glyphs, looked at by the developer | **NOT RUN** (no result reported); `ControllerGlyphTest` passed (3 of 3) |

## 7. Steam (physical; the isolated copy)

The isolated copy unpacked to its own folder outside `%TEMP%` (a first copy under `%TEMP%` lost unlocked files at 02:55 to a temporary-files clean-up: the zip's entries carry 1980 timestamps; recorded, not a Reflux defect). This PC's Steam has six account folders; account 1 already had one non-Steam game, a "Reflux" pointing at the everyday installation. Steam was closed for every change.

| # | Check | Result |
| --- | --- | --- |
| 4.1 | Add, Steam closed | **PASS**: in all six accounts a "Reflux" shortcut whose target is the isolated `Reflux.exe` and its five images (`3786293802p`, wide, `_hero`, `_logo`, `_icon`); account 1's everyday entry kept |
| 4.2 | Start Steam: the entry and its artwork | **PASS**: the files Steam reads stayed through two Steam sessions, and the developer saw the entry with its artwork (capsule, hero, logo, icon). The developer also noted that the Beta's earlier entry had shown only the name and a logo, without artwork: fixed in this build |
| 4.3 | Launch from Steam | **PASS**: `steam://rungameid/16262008052671053824` started the isolated `Reflux.exe` (its parent `steam`). A launch through Steam does not carry `REFLUX_HOME`, so it opened the default data folder, the everyday one, and logged one start there ("0.9.0-beta.3 (b185284)"); `b185284` changes no table of the library (two queries added since `7113a04`), so the everyday Beta 3 reads it as before. Closed at once |
| 4.4 | Restart Steam | **PASS**: after two Steam sessions the entries and images are there in every account (Steam rewrote account 1's file, to 836 bytes, as it records a launch) |
| 4.5 | Remove, Steam closed, then Steam | **PASS**: account 1's `shortcuts.vdf` byte for byte as before the test (SHA-256 `70040F8D…`, 370 bytes, the everyday entry only); every image gone; unchanged after a Steam session. Accounts 2 to 6, which had no `shortcuts.vdf`, were left an empty one (13 bytes): harmless; removed by hand after the test |
| 4.6 | Add again | **PASS**: the entry and the five images again in all six accounts, account 1's everyday entry kept (the launch from Steam not repeated, as it opens the everyday data folder); removed again, leaving Steam as it was |
| 4.7 | Steam Input | **PASS**: launched from Steam, Reflux opened and the Xbox controller worked in it; closing Reflux from Steam worked |

**The developer's session's Steam steps:** the developer started Steam themselves, so its launch again opened the everyday data folder (one start of `b185284` logged there, 08:57 UTC; as above, the everyday Beta 3 reads the library as before). The developer also deleted their own old "Reflux" entry in Steam, which Steam then wrote out (account 1's file without it); Reflux did not remove it: a new regression test, `SteamShortcutsTest.anotherCopysShortcutIsKeptWhenThisOneIsAddedAndRemoved`, shows adding and removing this copy keeps another copy's "Reflux" entry exactly (10 of 10 pass). The developer removed the isolated entry in Steam, which cleans only the signed-in account; the five images in each account and the files in accounts 2 to 6, which held only the isolated entry and had not existed before, were removed afterwards. Account 1 is as the developer's own deletion left it.

## 8. Historical Windows regressions

| Issue | Evidence | Disposition |
| --- | --- | --- |
| B-044 | `PointerTest.controlsLeaveWhilePlayingAndReturnWithThePointer` and `AccessibilityTest.withoutAScreenReaderTheyStillGo` passed at the first attempt in the full check, and on hosted Windows and Linux | Fixed; no recurrence |
| B-061 | No crash and no Application-log event naming Reflux in about an hour of hardware-decoded playback on the NVIDIA GPU, full screen and windowed | Accepted known issue; not seen |
| B-090 | `EmbeddedPlaybackTest` and `MiniPlayerTest` passed in the physical window suite and hosted Linux's | Fixed (automated); unchanged |
| B-110 | `FirstRunTest` passed in the full check (online lookups on) and on hosted CI | Fixed; unchanged |
| B2-001 | `Reflux.exe`'s `FileDescription` and `ProductName` are "Reflux"; the taskbar button shows Reflux's icon (VM) | Fixed; unchanged |
| B-146 | The UI suite's tests for it passed, locally and hosted | Fixed (automated); unchanged |
| B-148 | Not seen in CI 48156441614 | Not reproduced; still watched |
| B-121 | Reproduced (section 3) | Accepted limitation; unchanged |
| Issues with Windows in their platforms whose state changed since Part 2 | B-157 to B-161 are Linux; none other changed | — |

## 9. Part 3's changes on Windows

| Change (Part 3, section 14) | On Windows | Evidence |
| --- | --- | --- |
| `DesktopPlatform.createPlayer` / `releasePlayer` (B-158's hold) | `keptAwake` returns at once and `releasePlayer` only releases the hold on Linux; on Windows playback starts, pauses, resumes, seeks, docks, ends and is closed with Reflux as before | sections 4 to 6: 6 physical playbacks and the VM's, every close clean |
| `RENDERED_OPTIONS` (`opengl-pbo`, B-159) | applied only when Linux's integrated renderer is used; on Windows `vo=gpu-next`, `d3d11va` | the timing log of every physical playback |
| `RunningReflux.integratedCapture` (a default that does nothing) | no change on Windows | the full check and the window suite passed; every start and close above |

None of these changed the Android or shared UI code; no Android walk was needed. Nothing Linux was run or investigated (Part 3 stays closed).

## 10. CI audit

[CI-PERFORMANCE-AUDIT.md, section 13](../../../engineering/CI-PERFORMANCE-AUDIT.md#13-rc-1-part-4-audit-2026-12-09) and B-162. In short: `rc-1` had never written its caches (the approved L1 scope named only `main` and `beta-3`), so every push re-ran every test and fetched plugins that `main`'s 2026-12-03 caches predate, which is where the Kover resolution failures came from; a stalled Ubuntu mirror used whole job limits. Changed: every push writes its branch's caches, each job's Gradle home is restored only from its own job (B-123), the package step stops after 10 minutes, and Linux shard 3 gave two classes to shards 1 and 4 (its longest step 67.7 → 50.2 min). Kept: every job, the four shards per system, the coverage gate and the aggregation, which together caught B-163 on the first push.

## 11. Hosted CI

| Run | Commit | Result |
| --- | --- | --- |
| CI 48156441614, 53 min | `b185284` | Everything green but Windows UI shard 4 (B-163), and with it the coverage gate and "All checks passed" |
| Release 48156441694, 11 min | `b185284` | Green (nothing promoted, drafted or published) |
| CI 48179370901, 66 min | `682b834` (B-163's fix and these records) | **Green**: every job, the coverage gate and "All checks passed". Check 1 min on each system (5.3 and 6.4 before: `rc-1`'s caches now restore); UI steps Linux 64.2 (shard 1), 45, 44, 45 min, Windows 21, 23, 19, 25 min; B-163's test passed on Windows. Shard 1's 64.2 min (49.9 on the same classes one run earlier) is runner variance within the 75-minute limit; watched, not changed on one measurement |
| Release 48179371011 | `682b834` | Attempt 1 failed in "Linux archive and Ubuntu package" before any build: Maven Central answered **429 Too Many Requests** for a Compose plugin's POM (infrastructure). Attempt 2 of that job: **green**, and with it the run (Android, Windows and provenance, including B-026's "Reflux closes as one process"; nothing promoted, drafted or published) |
| CI 48192160136, 7 min 24 s | `16579b0` (records only) | **Green**; every UI shard 0 to 1 min, its tests from `rc-1`'s cache: B-162's measurement. Release 48192160054 green |
| The closeout commit | this record | its CI run is recorded in VERIFICATION.md's Part 4 closeout section |

## 12. Dispositions

- **PASS:** the automated suite (sections 3 and 11); 3.1, 3.2, 3.4, 3.7 to 3.11, 3.12 (150 %, 200 % and high contrast); B-026 in the VM and on the physical machine; C1, C4 (at 143.912 Hz, windowed and full screen), C7, C8; the physical controls and close; the keyboard walk; the developer's mouse walk, Xbox controller and Start-menu grouping; Steam 4.1 to 4.7; Part 3's changes on Windows; the CI audit and its change.
- **FAIL:** none standing. C4's first reading at 59.951 Hz is superseded by B-164's investigation (section 6).
- **INCOMPLETE:** 3.5 (a profile PIN and a download in the VM; Part 2's automated coverage stands).
- **NOT RUN:** Setup on the physical machine (it would replace the everyday installation; the VM ran it); the developer's look at the Reflux keyboard's glyphs (no result reported; automated evidence stands).
- **BLOCKED:** the DualSense checks (no device); C4 at a 60 Hz mode (the driver would not leave 59.951 Hz).
- **WAIVED:** none.
- **ACCEPTED KNOWN LIMITATION:** B-121 (a window test and this PC's second display); B-061 (Windows crash after a Direct3D failure; not seen).

## 13. Issues

| Issue | Part 4's disposition |
| --- | --- |
| B-026 | **Verified** (physical Windows 11, the VM, hosted Release runs) |
| B-162 | **Verified** (hosted CI): caches per branch, the package step bounded, shard 3 rebalanced |
| B-163 | Fixed (test), passing in hosted CI; watched |
| B-164 | **Not Reproduced** beyond the refresh rate's minimum; C4 judged on a display at least as fast as the film |
| B-044, B-090, B-110, B-146, B2-001 | Unchanged, their tests and checks passing |
| B-148 | Not seen; watched |
| B-121, B-061 | Accepted, unchanged |
| B-159, B-160, B-161 | Linux (Part 3), not touched: Open, High, Low and Medium |

## 14. What remains before RC 1

1. **The Linux risks carried from Part 3:** B-159 (High) and B-161 (Medium) are open, and B-160 (Low). Part 3 is closed and Part 4 did not touch them; they need a separately authorised task or a recorded decision to carry them into `1.0.0-rc.1` as known issues.
2. **The DualSense checks**, whenever a DualSense is to hand (about 5 minutes: section 6's A1, A2, A5, A6, A7 with PlayStation glyphs).
3. **Release preparation**, only when the developer asks: the version change to `1.0.0-rc.1`, the tag, the release notes, the store builds and store assets.

## 15. Repository state

`rc-1`, in step with `origin/rc-1` after the closeout push; no tag made, nothing published; the version `0.9.0-beta.3`. The qualification-only `1.0.0-rc.1` installer was built in a removed worktree and is not in the repository. Evidence under [rc-1-part-4-windows/](../../../verification/rc-1-part-4-windows/), user paths replaced by `%USERPROFILE%`.

## 16. Phase 5 recommendation (not started)

- **Decide the Linux risks first:** a bounded, separately authorised Linux task for B-161 (it follows the HDMI screen driven by the NVIDIA GPU) and B-159, or a decision to carry them as known issues of `1.0.0-rc.1`. This is the only open item of Medium or higher severity.
- **Then release preparation for `1.0.0-rc.1`** as RELEASE.md sets out: version and `versionCode` 1000061, the tag, the release notes (B-164's reading of 60 fps on slower displays and the carried items among the known issues), the store builds and assets, the Release workflow's promotion. Each step on the developer's word.
- **Not RC 1:** B-006, B-022, B-094 (measurement or unreachable hardware), B-148 (watched), and the V1.1 candidates (B-027, B-038, B-040).
- **For the developer to decide:** whether the DualSense gap is acceptable for `1.0.0-rc.1`; whether Setup's 200 % fit (its bottom margin under the taskbar at 960 × 600 effective) is worth a change.

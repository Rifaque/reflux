# RC 1, Part 4: return to Windows

**Status: closed on 2026-12-09** ([results](RC1-PART-4-RESULTS.md)): every check has a result; the DualSense checks are blocked (no device) and carried; C4 is judged on a display at least as fast as the film (B-164, DECISIONS.md, 2026-12-09). [Part 3](RC1-PART-3-LINUX-QUALIFICATION.md) was closed administratively on 2026-12-08 with its risks carried forward; it stays closed, and Linux findings made here are recorded for a separately authorised task, not worked on. Added by the developer's decision of 2026-12-06 ([DECISIONS.md](../../../decisions/DECISIONS.md)). Part of [RC 1](README.md). Release preparation (the version `1.0.0-rc.1`, tag, notes, stores) is separate and comes after this part; the version stays `0.9.0-beta.3` throughout it. Results: [RC1-PART-4-RESULTS.md](RC1-PART-4-RESULTS.md).

**Where:** the Windows 11 development machine (physical), the clean Windows 11 VM (`Reflux-QA-Windows-11`, VirtualBox), the attached Android devices, hosted CI. **What:** re-establish everything on Windows after Part 3's changes, and qualify the installed Windows application end to end. Results in [VERIFICATION.md](../../../verification/VERIFICATION.md) with their environment; findings in the [tracker](../../../BETA-BUG-TRACKER.md).

## 0. Starting point

- **Branch:** `rc-1` at `a0ff9a5`, the commit that closed Part 3 ([its handover, section 14](RC1-PART-3-RESULTS.md#14-final-disposition-and-part-4-handover), lists Part 3's commits; section 10 says which touched shared code). Part 2's commits are listed in [PHASE-TWO-RESULT.md](PHASE-TWO-RESULT.md).
- **Dependencies:** Part 3 closed and pushed (done 2026-12-08); hosted CI green on `a0ff9a5` (CI 48087328685, third attempt: the first two lost Linux UI shards to a stalled package mirror and a plugin-portal failure, no test failed).
- **Part 3's shared code to regress on Windows:** `DesktopPlatform.createPlayer` and `releasePlayer` (B-158's hold, a no-op off Linux), `DesktopPlatform.RENDERED_OPTIONS` (B-159's `opengl-pbo`, applied only in Linux's integrated renderer), and `RunningReflux` in `Main.kt` (a new field, no-op by default). Nothing under `core`, `library`, `ui`, `playback`, `sources` or `android` changed after Part 2 (`git diff 3c4a875 a0ff9a5`), so no Android walk is needed for Part 3's changes.

## 1. Repository and build

| # | Step | Pass when |
| --- | --- | --- |
| 1.1 | `git fetch origin && git status` on the development machine; no local changes left from before (stash or commit them first) | Clean tree |
| 1.2 | `git switch rc-1 && git pull --ff-only` | Fast-forward to Part 3's last commit; `git log -1` matches it |
| 1.3 | A clean checkout as well: `git clone --branch rc-1 <origin> reflux-part4` in a new folder | Builds there too (no dependency on local state) |
| 1.4 | JDK 21 and the Android SDK as in [the README](../../../../README.md); `./gradlew --version` | Gradle and the JDK as the build expects |
| 1.5 | `./gradlew assemble -Preflux.android=true` | BUILD SUCCESSFUL |

## 2. Automated suite

| # | Run | Pass when |
| --- | --- | --- |
| 2.1 | Once, on the physical machine: `./gradlew check :ui:jvmTest :tools:cli:installDist -Preflux.android=false --continue --rerun-tasks` (hosted CI's check plus the UI tests it runs in shards; locally `check` already includes `:ui:jvmTest`, named only to make it explicit). Unlike hosted Windows, the machine has libmpv, so the engine tests run, and `~/.reflux-live`, so the live-server tests run | 0 failed; known intermittents (CLAUDE.md, B-044) re-run and both runs recorded; live-server timeouts re-run alone and recorded |
| 2.2 | Window tests: `./gradlew :desktop:app:test -Preflux.windowTests=true --rerun-tasks` (they open windows: run with the screen free; hosted CI's Windows runner has no window tests) | 0 failed |
| 2.3 | Tool tests as CI runs them: `python -I -m unittest discover -s tools/release -p "test_*.py"`; `python -I -m unittest discover -s tools/ci -p "test_*.py"` (the shard plan's tests among them); `python -I tools/docs/check_links.py .` | All pass; 0 broken links |
| 2.4 | Website: `npm test`, `npm run build`, `npm run check-dist`, `npm run check-links`, `node scripts/check-layout.mjs --screenshots` in `website/` (screenshots looked at). Hosted CI's Website job runs the same on every push; locally only if `website/` changed | All pass |
| 2.5 | Android unit tests, lint, platform API and the minified release: hosted CI's Android job (not in 2.1, which leaves the Android modules out) | Pass |
| 2.6 | On-device suite on the phone, the tablet and the Fire TV (debug build, `am instrument -w -r dev.rsxdevelops.reflux.debug.test/androidx.test.runner.AndroidJUnitRunner`); the Fire TV's screensaver off for the run and restored after. Needed only if Android or shared code changed after Part 2's device runs (nothing did in Part 3) | 0 failed (opt-in cases skip) |
| 2.7 | Hosted CI's Linux jobs (check, UI shards, window tests) stand for Linux here; no physical Linux run (Part 3 is closed) | Green |

## 3. The installer and the installed application

On the clean VM, from its snapshot "clean, before Reflux" (Part 2 made it; restore it first), as Part 2's section D audit did (VERIFICATION.md, "RC 1 Part 2 close-out, Windows"). **The installer:** the Release rehearsal builds and checks one on every push but keeps it only on tag and candidate runs, so it is built locally from the commit under test with the pinned compiler (`python -I tools/release/inno_setup.py --dir <folder>`, then `./gradlew -Preflux.iscc=<folder>\ISCC.exe :desktop:app:packageWindowsInstaller :desktop:app:packageDesktopArchive`); record its SHA-256 and the build identity About shows. **Version-dependent checks (3.7, 3.8, B-154):** a second, `QUALIFICATION-ONLY-` build with the build's existing override `-Preflux.version=1.0.0-rc.1` (Windows 1.0.61), as Part 2 did on 2026-12-06; `gradle.properties` unchanged, never published or tagged, deleted after. The published Beta 3 installer (0.9.33) is the older version.

| # | Check | Pass when |
| --- | --- | --- |
| 3.1 | Fresh install (interactive and `/VERYSILENT /SUPPRESSMSGBOXES /NORESTART /LOG=…`) | Exit 0; `%LOCALAPPDATA%\Programs\Reflux`; Installed apps entry (name, version, publisher); Start menu shortcut; no desktop shortcut unless asked |
| 3.2 | First launch | Reflux opens, version and commit in About; `%LOCALAPPDATA%\Reflux\reflux.log` written |
| 3.3 | Identity | Taskbar icon and name Reflux; the window grouped under the shortcut (B2-001) |
| 3.4 | Playback | A test film plays through the integrated renderer; Playback details name the decoder; sound |
| 3.5 | Settings, Profile, Sources, Downloads | Each opens; a folder source added; a profile with a PIN; a download (from the Jellyfin test server where reachable) |
| 3.6 | Keyboard, mouse, focus, window | Tab and arrows reach every control; the focus ring whole; resize, maximise, full screen |
| 3.7 | Upgrade | Install Part 2's installer first, then this one over it: same folder, data kept, no questions |
| 3.8 | Downgrade | The older installer over the newer: refused (silent exit 7), unless `/ALLOWDOWNGRADE` |
| 3.9 | Running Reflux | Installer while Reflux runs: says so and waits (silent exit 7) |
| 3.10 | Uninstall | Files and shortcuts gone; `%LOCALAPPDATA%\Reflux` kept and named in the message |
| 3.11 | Reinstall | After 3.10: starts with the kept library |
| 3.12 | Scaling and contrast | 150 % and 200 % display scale; a high-contrast theme: Setup readable and operable |

Then the same on the development machine's installed copy only if the developer agrees to replacing it (it is their everyday Reflux).

**From Part 2's run (2026-12-06; results in [VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-close-out-windows-2026-12-06)).** 3.1 (silent), 3.2, 3.9, 3.10 (silent) and 3.11 passed; 3.3 to 3.7 partly; 3.8 and 3.12 not run. What to know before the run:

- The VM runs with **3D acceleration off**: with it on, Windows setup hung on a black screen. Its snapshot "clean, before Reflux" was taken powered off.
- VirtualBox's guest control cannot sign in to this guest. The checks are scripts on a shared folder (Q:) started by typed keystrokes (`VBoxManage controlvm … keyboardputstring`), with the screen captured by `screenshotpng`; the scripts are in [rc-1-part-2-windows-vm/scripts](../../../verification/rc-1-part-2-windows-vm/scripts).
- Close Reflux as a person does (Alt+F4, or a close to the application process only, as `close.ps1` does), never `taskkill /im Reflux.exe`: that leaves the launcher behind (B-026) and every later install step then refuses.
- 3.7 and 3.8 need two installers of **different version codes**: a build of the starting commit carries 0.9.33, like Beta 3, so Setup treats it as the same version again. Use the qualification-only `1.0.0-rc.1` build above; the official version is not changed for this.

### B-026 on the physical machine

Part 2 fixed B-026 and verified it in the VM and in the hosted Release run; **its physical confirmation is Part 4's** (the tracker keeps it Fixed until then). On the development machine, without touching its installed Reflux: the Windows zip of the build under test, unpacked into its own folder with its own `REFLUX_HOME`, and `tools/release/check_windows_lifecycle.ps1` on it (one process; Setup's in-use test sees it; `taskkill /pid`, `taskkill /im` and the window's close each end it with code 0, no message box, nothing left), plus a close by Alt+F4 while a film plays. Never `taskkill /im Reflux.exe` as a stand-in for a person's close outside that script's own cases. Then Setup run against that state: it must not report Reflux as open once Reflux is closed. Replacing the everyday installation needs the developer's permission.

## 4. Steam (P3)

The integration registers the Reflux that is running (its own launcher path) in the Steam library, so use an **isolated copy**: the Windows zip from the same release run, unpacked into its own folder, never the everyday installation. Steam must be closed while Reflux changes its library (Reflux says so otherwise).

| # | Check | Pass when |
| --- | --- | --- |
| 4.1 | From the isolated copy: Settings → Add to Steam, with Steam closed | "Added"; `userdata/<account>/config/shortcuts.vdf` has an entry named Reflux whose target is the isolated `Reflux.exe` |
| 4.2 | Start Steam | Reflux in the library with its cover, wide, hero, logo and icon |
| 4.3 | Launch from Steam | The isolated copy starts (About shows its version and commit) |
| 4.4 | Restart Steam | The entry and its artwork are still there |
| 4.5 | Remove (Steam closed), start Steam | The entry and its five images are gone; other non-Steam games untouched |
| 4.6 | Add again | As 4.1 to 4.3 |
| 4.7 | Controller through Steam Input (if a controller is attached) | Reflux receives input as without Steam |

## 5. Interaction and controllers

| # | Check | Pass when |
| --- | --- | --- |
| 5.1 | Keyboard and mouse walk of Home, Movies, Shows, Search, Details, Quick View, Downloads, Sources, Profile, Settings, the player and the mini-player | No finding, or each filed |
| 5.2 | Controller (physical, if available): Xbox, PlayStation, 8BitDo over USB and Bluetooth; INPUT_MODEL.md's mapping; disconnect and reconnect | Glyphs and actions per family (B-127, B-132); no stuck input |
| 5.3 | The automated controller coverage (simulated): `ControllerGlyphTest`, `TypingWalkTest`, `CollisionAuditTest`, `CollisionAuditDevicesTest`, the controller walks | In 2.1 |

## 6. Playback and GPU (Windows)

On the development machine (physical), with `REFLUX_PLAYBACK_TIMING=1`: the media from `tools/qa/make-sync-media.sh` (made in WSL2 or on the Linux laptop), C1, C4, C7 and C8 of Part 3's matrix on the integrated renderer, recording the GPU in use (Intel or NVIDIA), `hwdec-current` (`d3d11va`), drops and the A/V offset. Pass as Part 3's C1.

## 7. Historical Windows regressions

Retest and update each entry: B-044 (the known intermittents), B-061 (Skia after a Direct3D failure: an accepted known issue; watch for it), B-090 (Back after the dock's Stop), B-110 (FirstRunTest with online lookups), B2-001 (taskbar identity), B-146 (a mouse press near a phone's bar: shared code), B-148 (the PIN walk once in hosted CI), and every issue whose Platforms include Windows and whose state changed since Part 2 (BUG-AUDIT.md, regenerated).

## 8. Cross-platform regression of Part 3's changes

For each commit in Part 3's results, section 10: if it touched shared code (`core`, `library`, `ui`, `playback/mpv`, `desktop/engine`), rerun the tests that cover it on Windows (2.1 includes them) and walk the screens it changed on Windows and one Android device; if it touched Linux-only code, confirm Windows builds and 2.1 passes.

## 9. Hosted CI and exit

- Push `rc-1`; hosted CI green on the final commit (every job, both operating systems' UI shards), the Release workflow's rehearsal green.
- Every check above has a result; findings filed; VERIFICATION.md, the tracker and BUG-AUDIT.md updated.
- Then RC 1's development and qualification are complete, and release preparation may begin when the developer decides.

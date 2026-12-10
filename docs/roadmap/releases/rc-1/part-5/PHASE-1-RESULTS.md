# RC 1 Part 5, Phase 1: results

**Status: complete for everything the VMs can reach; the exit gate waits for the developer's decision on the remaining Linux risks** (see [Release implications](#19-release-implications)). Plan: [PHASE-1-LINUX.md](PHASE-1-LINUX.md). Dates: 2026-12-09 to 2026-12-10. Every Linux result below is from a **VM** (VirtualBox) or a container. None is a physical Linux result. Windows results are from the physical development machine and say so.

## 1. Verdict

| Issue | Severity | Disposition | Tracker status |
| --- | --- | --- | --- |
| [B-159](../../../../BETA-BUG-TRACKER.md#b-159) Intel hardware decoding, dashes in the picture | High | **Not reproduced in the VM; hardware-specific, not testable** (170 software-decoded plays, no dash; the VMs have no Intel decoder) | Open (High) |
| [B-160](../../../../BETA-BUG-TRACKER.md#b-160) GNOME: keys lost after a second launch | Low | **Reproduced and fixed** (CachyOS GNOME; fix checked on CachyOS GNOME and KDE and on Ubuntu GNOME, by test and by a person's steps) | Verified (Linux VM) |
| [B-161](../../../../BETA-BUG-TRACKER.md#b-161) full screen on a 4K HDMI/NVIDIA screen drops frames | Medium | **Hardware-specific, not testable**; the VM's comparison is blocked by the environment (one clean run, then VirtualBox's timing under Hyper-V) | Open (Medium) |
| [B-165](../../../../BETA-BUG-TRACKER.md#b-165) sound in the CachyOS VM | not set | Open: reproduced in the VM without host load (Reflux 118 dropouts on its first play, then 7 and 3; tone and `mpv` 0 to 1); cause not established | the developer |
| [B-166](../../../../BETA-BUG-TRACKER.md#b-166) black picture after a seek while paused (found here) | not set | **Reproduced and fixed** (KDE 20 of 20 and GNOME 70 of 70 after the fix, 21 of them with the drop that made it black) | Verified (Linux VM) |
| [B-167](../../../../BETA-BUG-TRACKER.md#b-167) KDE full screen keeps the windowed size (found here) | not set | **Reproduced and fixed** (KWin's state read before and after; window tests and screenshots) | Verified (Linux VM) |
| [B-168](../../../../BETA-BUG-TRACKER.md#b-168) KDE: a window-manager resize never reaches the content (found here) | not set | **Reproduced, unresolved**; the released Beta 3 does the same | Not Started |

The `.deb` for Ubuntu 26.04 installs, upgrades from the Beta 3 tarball and from an older `.deb`, removes, purges and reinstalls with the user's data untouched. The window suites pass on all three desktops at 1920 × 1200, apart from the test-harness limitations named in [§16](#16-automated-tests). Windows' full `./gradlew check` passed with every Phase 1 change.

## 2. Commits

- Start: `1b421f5` (`docs: plan RC 1 Part 5 and its three phases`).
- End: the Phase 1 commit that records this file; hosted CI on it is in [§17](#17-hosted-ci).

## 3. Repository state

Branch `rc-1`. Phase 1's code changes are in `desktop/app`: `SingleInstance.kt`, `LinuxGlVideo.kt`, `Fullscreen.kt` and their tests ([§15](#15-code-changes)). Evidence is in `docs/verification/rc-1-part-5-linux/`. Nothing was tagged, released or published. The project's version is still `0.9.0-beta.3`; the `1.0.0-rc.1` packages are qualification-only builds made with a version given for that build alone.

## 4. VM configurations

| VM | Configuration |
| --- | --- |
| `Reflux-QA-Ubuntu-26.04` | VirtualBox 7.2.22, 4 vCPU, 8 GB, VMSVGA with 3D, 128 MB; Ubuntu 26.04, GNOME on Wayland (Reflux through XWayland), `libmpv2` 0.41; audio output off; no VA-API. Started 2026-12-10 from its state after an abandoned live snapshot (journal replayed, disk clean). Inventory: [`inventory/`](../../../../verification/rc-1-part-5-linux/inventory/) |
| `Reflux-QA-CachyOS` | Created 2026-12-09: VirtualBox 7.2.22, 4 vCPU, 6 GB, VMSVGA with 3D (Mesa SVGA3D 26.3.1); CachyOS, kernel 7.3.7-2-cachyos; KDE Plasma 6.8.4 and GNOME 51.2 in one installation, each a Wayland session chosen at Plasma Login Manager (Reflux through XWayland); mpv/libmpv from CachyOS; audio output off; no VA-API; snapshot "clean, before Reflux" |
| Both | VirtualBox runs through Hyper-V (`NEM`), not VT-x. The guests' clocks fall a minute behind every few minutes, and they also stopped for minutes at a time while the Ubuntu VM's live snapshot was written ([`env/`](../../../../verification/rc-1-part-5-linux/env/)). Every run was checked against VirtualBox's log; runs overlapping a stall are kept and marked `STALLED-`, `DISCARDED-` or `INVALID-`, and are not counted |

## 5. Ubuntu GNOME

[Evidence and table](../../../../verification/rc-1-part-5-linux/ubuntu/):

- **M1 to M3, M6, M7 (the package):** PASS.
- **M9 (scaling):** PASS at 100, 125, 150 and 200 %, keyboard only.
- **M16 (credentials):** PASS. Stock 26.04 has no `secret-tool`, and an automatic sign-in leaves the login keyring locked; both are recorded.
- **B-160:** 3 of 3 runs, and the person's steps passed.
- **M12 (native-window fallback):** 2 of 2.
- **M18 (automated):** the window suite at 1920 × 1200, 175 tests, 1 failed (`FirstRunTest`, a test limitation), 18 skipped.
- **NOT RUN:** M11 and M15 (no throwaway server reachable from this guest), Activities typed search.

## 6. CachyOS KDE Plasma

- **B-160:** `ChooserKeysWindowTest` 4 of 4; the person's steps passed.
- **B-166:** 20 of 20 after the fix.
- **B-167:** found here, fixed here.
- **B-168:** found here.
- **Window suite at 1920 × 1200:** 175 tests, 0 failed.
- **M4:** version, commit and renderer logged, no error.
- **M5:** the tarball's entry, one taskbar button, Reflux's icon.
- **M8:** normal and full screen right; maximised: B-168.
- **M13:** a folder scan.
- **M16:** Secret Service through gnome-keyring, store and read back.
- **M17:** one process, none left 2 s after closing.

Evidence: [matrix](../../../../verification/rc-1-part-5-linux/matrix/), [b160](../../../../verification/rc-1-part-5-linux/b160/), [b159](../../../../verification/rc-1-part-5-linux/b159/).

## 7. CachyOS GNOME

- **B-160:** reproduced (failed 3 of 3 before the fix), fixed (3 of 3), and the person's steps passed.
- **B-166:** 70 of 70 after the fix.
- **B-159:** 90 of its 170 plays.
- **Window suite at 1920 × 1200:** 171 tests, 1 failed (`FirstRunTest`, the GTK look; passes with Metal).
- **M8:** maximised right.
- **M9:** 200 % clean.
- **M12:** the integrated renderer with `REFLUX_RENDER_HWDEC=no`, 2 of 2. The native-window fallback is INCOMPLETE: both attempts overlapped a guest freeze.

## 8. B-159

[Evidence](../../../../verification/rc-1-part-5-linux/b159/):

- **The plays:** 170 plays of a 10-bit HEVC film, paused at a fixed time, with Reflux's frame texture and window read back and compared byte for byte across plays. GNOME and KDE, local and streamed through a throwaway Jellyfin.
- **Result:** no dash in any play. Every play was software-decoded: the VMs have no VA-API device.
- **Disposition:** not reproduced in the VM; hardware-specific, not testable. The condition is Intel's hardware decoder (`vaapi-copy`) on Arrow Lake graphics. No rendering change was made for B-159.
- **Release-note wording (in `CHANGELOG.md`, Known issues):** dots or short lines may show with Intel graphics and hardware decoding; seen on one physical laptop, not reproduced in VMs. The workaround is `REFLUX_RENDER_HWDEC=no`.

## 9. B-161

[Evidence](../../../../verification/rc-1-part-5-linux/b161/):

- **The one run that counts:** full screen at 1280 × 800, 10 minutes, no stall or clock catch-up. It dropped 1 frame after the first minute, with 0 decoder drops and A/V within 0.1 ms. The host CPU was at 26 %, above the protocol's 20 %.
- **What didn't run:** the second run did not finish (a stall), and the remaining ten never started.
- **Why the comparison is blocked:** the guests' clocks drop a minute every few minutes under Hyper-V, so a frame-pacing comparison in these VMs is not a qualification.
- **Disposition:** hardware-specific, not testable. The condition is a 4K HDMI screen at 143.85 Hz driven by NVIDIA while Intel renders.
- **Release-note wording (in `CHANGELOG.md`, Known issues):** kept as written.

## 10. B-160

- **Cause:** a second launch brings the window forward. GNOME activates it about 1.6 s later and ends a burst of focus events with the window focused but nothing inside it focused, so the keys typed next go nowhere.
- **Fix:** `bringForward` watches for 4 s, one watch at a time. Whenever the window has the focus and nothing in it has, for 60 ms, the part that had it before gets it back. Nothing that has the focus is moved; a Reflux dialog that has it keeps it.
- **Regression test:** `SingleInstanceTest.focusIsRestoredOnlyWhereNothingHasIt`.
- **Results:**
  - CachyOS GNOME: failed 3 of 3 before the fix, passed 3 of 3 after.
  - KDE: 4 of 4.
  - Ubuntu GNOME: 3 of 3.
  - A person's steps passed on all three desktops.
  - Windows: the full `./gradlew check` passed.
- **Separate limitation, not B-160:** `PlayerChromeResizeTest` moves the real pointer, and GNOME asks for remote interaction. The prompt was refused every time and stays open; a class run after it while it is open fails. Those runs are kept as `INVALID-`.

Evidence: [b160](../../../../verification/rc-1-part-5-linux/b160/), [ubuntu](../../../../verification/rc-1-part-5-linux/ubuntu/).

## 11. B-165, B-166, B-167, B-168

- **B-165 (sound in the CachyOS VM):** the controlled comparison ran on 2026-12-10 with no VirtualBox stall or clock catch-up: three rounds, each a test tone, `mpv` with Reflux's settings and Reflux, 60 s each. PipeWire's device errors: Reflux 118 on its first play since login (steadily, about 2 a second), then 7 and 3; the tone 0, 0, 0; `mpv` 1, 0, 0. Reproduced in the VM; cause not established; not fixed; Open. Not measured on physical Linux ([`b165/`](../../../../verification/rc-1-part-5-linux/b165/)).
- **B-166:**
  - Found in B-159's captures: some plays read an all-black picture after a seek while paused.
  - Cause: libmpv announces a frame, then releases it unrendered when the render is late, and never announces it again. Reflux drew only frames still announced.
  - Fix: `LinuxGlVideo` also draws when libmpv has called back since the last draw.
  - Regression test: `LinuxGlVideoTest.aFrameAnnouncedIsDrawnEvenAfterLibmpvLetItGo`.
  - Results: 15 of 40 streamed KDE plays were black before the fix; 20 of 20 KDE and 70 of 70 GNOME plays were right after it. 21 of those 70 had the drop forced on purpose (the event thread held after the seek).
- **B-167:**
  - Symptom: in KDE full screen, KWin reports no frame (`_NET_FRAME_EXTENTS` 0,0,0,0), but Java keeps insets 25/5/5/5, so the content was laid out short.
  - Fix: `Fullscreen.set` grows the bounds by Java's insets when the window is at the screen's size.
  - Regression test: `FullscreenBoundsTest`.
  - Results: `EmbeddedPlaybackTest` and `MiniPlayerWindowTest` now pass on KDE; screenshots before and after.
- **B-168:** on KDE, maximising or a keyboard resize leaves the content at its old size. The released Beta 3 does the same. Likely Java's X11 toolkit under KWin through XWayland; not investigated further. A known issue for RC 1 unless the developer decides it blocks.

## 12. Matrix

Each row is marked PASS, FAIL (filed), BLOCKED or NOT RUN, with its reason. "U" is Ubuntu GNOME, "K" is CachyOS KDE and "G" is CachyOS GNOME.

| Row | Result |
| --- | --- |
| M1 integrity | PASS (container): version `1.0.0~rc.1`, amd64, `libmpv2`, entry validates; lintian shows four tags RELEASE.md did not list, now listed |
| M2 install | U PASS |
| M3 entry, icon, identity | U PASS (dock icon, one entry, 5 icons); launched by command, not typed into Activities |
| M4 first launch, log | U and K PASS (version and commit; renderer `linux-mpv-gl-integrated` on playback) |
| M5 tarball | K PASS; U: the Beta 3 tarball ran (A8 path) |
| M6 upgrade | U PASS (tarball → `.deb`; `.deb` → `.deb`) |
| M7 remove, purge, reinstall | U PASS |
| M8 windows | U and G PASS; K FAIL: maximised (B-168, filed); full screen PASS after B-167 |
| M9 scaling | U PASS (100, 125, 150, 200 %); G PASS (200 %); pointer targets NOT RUN (no pointer input into the VMs) |
| M10 local playback | K and G PASS by `EmbeddedPlaybackTest` (play, pause, seek, resume, Up Next, close) and the B-159 plays; U PASS by `EmbeddedPlaybackTest` in the suite |
| M11 server playback | K and G PASS: `JellyfinLiveTest` (watch state written back) and 60 streamed plays (direct play); Plex BLOCKED (needs the developer's server); U NOT RUN (the tunnel was not set up again; the same code path passed on CachyOS) |
| M12 rendering paths | integrated and `REFLUX_RENDER_HWDEC=no` PASS (G); native-window fallback PASS on U (`EmbeddedPlaybackTest`, `MiniPlayerWindowTest`, 2 of 2), INCOMPLETE on G (both attempts overlapped a guest freeze) |
| M13 library and metadata | K PASS (folder scan); identification with artwork shown on U's existing library (screens) |
| M14 search and watch state | U PASS (Search, Continue Watching shown with the user's watch state kept across upgrade) |
| M15 downloads and offline | K PASS by `DesktopOfflineTest` (engine); U NOT RUN (needs the throwaway server in the guest) |
| M16 credentials | U PASS; K PASS (gnome-keyring as the Secret Service, not KWallet); the session-only path is A-09's, covered by `CredentialStorageTest` |
| M17 lifecycle | K and U PASS (second launch brings the window forward, B-160; one process; none left after closing); VM suspend NOT RUN |
| M18 automated | see §16 |

## 13. Packaging

[Evidence](../../../../verification/rc-1-part-5-linux/deb/):

- **The build:** `reflux-1.0.0-rc.1-linux-amd64.deb`, SHA-256 `b4b0a67d095e8f71a7b52a19100c86e01132b8823f487a05757714b5b6d3a320`. Built in the CI container from `1b421f5` with the working tree, with the version given for this build only.
- **Package facts:**
  - Debian version `1.0.0~rc.1`, ordered between `0.9.0~beta.3` and `1.0.0`.
  - Architecture amd64.
  - `Depends` names the runtime's libraries and `libmpv2`.
  - The menu entry has `StartupWMClass=reflux`, with icons from 48 to 512.
- **Target:** Ubuntu 26.04 only, installed with `sudo apt install ./reflux-1.0.0-rc.1-linux-amd64.deb`. Ubuntu 24.04 was not tried.
- **The pushed build:** the hosted rehearsal builds the same `.deb` on the pushed commit; it is recorded in §17.

## 14. Evidence index

`docs/verification/rc-1-part-5-linux/`:

- `b159/`: the 170 plays and B-166's plays before and after.
- `b160/`: runs, the focus trace, screenshots.
- `b161/`: the one clean run.
- `b165/`: the sound comparison.
- `deb/`: the package checks.
- `env/`: VirtualBox's timing.
- `inventory/`: each desktop's inventory.
- `matrix/`: the window suites, B-167, screenshots.
- `ubuntu/`: the Ubuntu rows.

Screenshots were looked at, not only counted. Runs not counted keep their prefix and say why.

## 15. Code changes

| File | Change | Issue |
| --- | --- | --- |
| `desktop/app/src/main/kotlin/dev/reflux/desktop/SingleInstance.kt` | after `bringForward`, a bounded focus watch restores the field that had the focus (`shouldRestoreFocus`) | B-160 |
| `desktop/app/src/main/kotlin/dev/reflux/desktop/LinuxGlVideo.kt` | draws when libmpv has called back since the last draw (`shouldRender`); the flag is cleared when a playback ends | B-166 |
| `desktop/app/src/main/kotlin/dev/reflux/desktop/Fullscreen.kt` | on Linux, grows a full-screen window's bounds by the insets Java still holds (`fullscreenBoundsFor`) | B-167 |
| tests | `SingleInstanceTest`, `LinuxGlVideoTest`, new `FullscreenBoundsTest`; `IntegratedFrameCaptureTest` gains streamed, late-read and forced-stall modes (opt-in capture test, not run in CI) | |

No change to buffering, timing, decoding options, packaging, versions or the release workflow came from Phase 1.

## 16. Automated tests

| Run | Environment | Result |
| --- | --- | --- |
| `./gradlew check` | Windows 11, physical, working tree with every Phase 1 change | BUILD SUCCESSFUL: 2,009 tests, 0 failed, 48 skipped |
| Window suite | CachyOS KDE, 1920 × 1200 | 175, 0 failed, 19 skipped |
| Window suite | CachyOS GNOME, 1920 × 1200 | 171, 1 failed (`FirstRunTest`: the GTK look's chooser; passes with Metal), 18 skipped |
| Window suite | Ubuntu GNOME, 1920 × 1200 | 175, 1 failed (`FirstRunTest`, the GTK look, as on CachyOS GNOME), 18 skipped; one guest stall inside the run ([ubuntu/](../../../../verification/rc-1-part-5-linux/ubuntu/#m18)) |
| At 1280 × 800 (KDE, GNOME) | | 4 failed each: `BrowsingWindowTest` and `OfflineWindowTest` assume the desktop layout, which needs a 1200 dp window (the first window is 0.9 of the screen, 1152 dp); the others are B-167 (fixed) and the prompt |
| Engine tests | CachyOS KDE | `CredentialStorageTest` 15 (1 skipped, Windows only), `DesktopEnvironmentTest` 7, `DesktopOfflineTest` 1, `JellyfinLiveTest` 1: all passed |

## 17. Hosted CI

Recorded in the commit that follows this file's commit, and in [VERIFICATION.md](../../../../verification/VERIFICATION.md).

## 18. Limitations

- **No physical Linux.** Everything Linux here is a VM or a container. The VMs have no Intel or NVIDIA GPU, no VA-API and no physical screen.
- **VirtualBox's timing under Hyper-V.** The guests' clocks fall behind by minutes, and they stalled for minutes while a live snapshot was written. Frame-pacing and sound timing are not qualified in these VMs.
- **No pointer input into the VMs.** The checks were keyboard-only, and pointer targets were not checked.
- **Plex:** not tested (needs the developer's server).
- **KWallet:** not tested (CachyOS's KDE session used gnome-keyring).
- **Untried:** Ubuntu 24.04, a physical KDE installation, VM suspend.

## 19. Release implications

For the developer's decision (each: known issue, accepted limitation, or blocker), to be recorded in DECISIONS.md:

| Issue | Proposed for RC 1 |
| --- | --- |
| B-159 (High) | Known issue, with its workaround in the release notes. It can't be qualified without the Intel laptop; it is the main Linux risk |
| B-161 (Medium) | Known issue (one configuration: cross-GPU 4K HDMI at 143.85 Hz) |
| B-165 | Open, reproduced in the VM, cause unknown: the developer decides whether RC 1 ships with it as a known issue |
| B-168 | Known issue on KDE Plasma (already in the notes); predates RC 1 |
| `PlayerChromeResizeTest` on GNOME | Test limitation; the prompt is never granted |
| Native-window fallback (M12) | Passed on Ubuntu GNOME (2 of 2); not on CachyOS (VM freezes) |
| `.deb` without `libsecret-tools` | Accepted behaviour (A-09: session-only sign-ins with a note), or add it to the package (packaging change, Phase 2/3) |

## 20. Handover to Phase 2

- **Release-note wording:** in `CHANGELOG.md` (Unreleased, Known issues). B-160, B-166 and B-167 are listed as fixed; B-159, B-161 and B-168 as known issues.
- **`.deb` facts for the download page:** Ubuntu 26.04, `sudo apt install ./reflux-1.0.0-rc.1-linux-amd64.deb`, depends on `libmpv2`; for sign-ins kept in the keyring, `sudo apt install libsecret-tools`.
- **CachyOS VM details:** in CLAUDE.md.
- **Hosted CI run:** §17.

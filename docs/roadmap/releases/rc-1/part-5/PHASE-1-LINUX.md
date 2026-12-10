# RC 1 Part 5, Phase 1: Linux qualification and fixes

**Status: complete for what the VMs can reach (2026-12-10); the exit gate waits for the developer's decision on the remaining Linux risks.** Results: [PHASE-1-RESULTS.md](PHASE-1-RESULTS.md). Part of [Part 5](README.md).

## Objective

Give B-159, B-160 and B-161 evidence-based dispositions, fixing what the evidence justifies; qualify Linux for `1.0.0-rc.1` with a targeted regression pass in the Ubuntu 26.04 and CachyOS VMs; verify the Ubuntu `.deb` for the declared target; and state Linux's release-readiness position, with every limitation named, for the developer's sign-off.

## Scope

- B-159 (High), B-161 (Medium), B-160 (Low): investigation in VMs, fixes where justified, before-and-after evidence.
- The Linux regression matrix ([below](#l4-linux-regression-matrix)) on Ubuntu 26.04 (the `.deb`) and CachyOS (the tarball).
- The `.deb` for `1.0.0-rc.1`: identity, dependencies, desktop integration, install, upgrade, remove, checksums, the release workflow.
- Automated Linux tests and hosted CI.

## Non-goals

- Physical Linux testing (none planned; Part 3 was the physical part and is closed).
- New features, application redesign, `.rpm`, Flatpak, AppImage, Ubuntu 24.04 support claims.
- Changing the version, tagging, publishing.
- Any Windows, Android or website work, except running the shared suites if shared code changes.

## Prerequisites

| # | Prerequisite | State on 2026-12-09 |
| --- | --- | --- |
| P1 | Phase 0 committed, pushed, CI green | Phase 0's exit |
| P2 | `Reflux-QA-Ubuntu-26.04` (VirtualBox 7.2, Ubuntu 26.04, GNOME on Wayland, Reflux through XWayland, VMSVGA with 3D acceleration, libmpv2 0.41, SSH by key at `127.0.0.1:2222`; [CLAUDE.md](../../../../../CLAUDE.md#testing-environment)). A snapshot taken before Phase 1 installs anything | Registered; its state is checked at start |
| P3 | **A CachyOS VM**, proposed name `Reflux-QA-CachyOS`: VirtualBox 7.2, EFI, 4 vCPU, 8 GB, VMSVGA with 3D acceleration, from CachyOS's official ISO; the `mpv` package (libmpv) from CachyOS's repositories; ffmpeg; an SSH server by key on a NAT forward; a snapshot "clean, before Reflux". Added to CLAUDE.md's environment table when made. **Decision:** its desktop. Proposed: KDE Plasma on Wayland (CachyOS's default), which also gives Phase 1 a second window manager beside GNOME | **Created 2026-12-09** (Phase 1): `Reflux-QA-CachyOS`, VirtualBox 7.2, EFI, 4 vCPU, **6 GB** (not 8: the host's memory), VMSVGA with 3D acceleration, 128 MB; CachyOS rolling (ISO 261123), kernel 7.3.7-2-cachyos, **both** KDE Plasma 6.8.4 and GNOME 51.2 (Wayland sessions, chosen at Plasma Login Manager); mpv 0.42.0; SSH by key on a NAT forward; audio output off; snapshot "clean, before Reflux" |
| P4 | Docker Desktop running, for the throwaway Jellyfin (`tools/ci/jellyfin-test-server.sh`) and the container checks | Installed |
| P5 | Test media: the synthetic files of `tools/qa/make-sync-media.sh`; a 10-bit HEVC file of the kind B-159 was seen on (HEVC Main 10, `p010`, 1920 × 804 to 1080); Part 3's C1 file (H.264 1080p 23.976, AAC 48 kHz) for B-161. Only media the project may use (open films or synthetic) | Synthetic tools present; a suitable 10-bit HEVC open film to be chosen and recorded by hash |
| P6 | The developer's desktop not in use when a VM window or the host is driven ([CLAUDE.md](../../../../../CLAUDE.md#testing-environment)). VMs run headless where possible; input through `VBoxManage controlvm … keyboardputscancode` and SSH, never xdotool or host keystrokes | Checked at each session |

## What a VM can and cannot show

Recorded before any result so no result is read beyond it.

| Factor | Ubuntu or CachyOS VM (VirtualBox) | Original environment |
| --- | --- | --- |
| GPU and driver | VMSVGA with 3D acceleration: Mesa's SVGA3D driver (or llvmpipe with 3D off) | Intel Arrow Lake, Mesa 26.0.8 (iHD 26.1.2 for VA-API); NVIDIA RTX 5060 Laptop |
| Hardware decoding | **Expected unavailable** (no VA-API device in the guest); confirmed or refuted by `vainfo` and the player's log | `vaapi-copy` on Intel |
| Intel's lossless colour compression (the `INTEL_DEBUG=noccs` lead) | Not present | Present |
| Display path | One virtual display; its resolution can be set (`VBoxManage controlvm <vm> setvideomodehint`); refresh rate fixed by the virtual device | 4096 × 2304 at 143.85 Hz over HDMI, scanned out by NVIDIA while Intel renders (cross-GPU) |
| Window manager | GNOME on Wayland (Ubuntu); KDE Plasma (CachyOS, if chosen) | GNOME 50.1 on Wayland, scale 2.0 |
| Reflux's own code paths | The same integrated renderer, window lifecycle, full-screen transition and timing instrumentation | The same |

So: B-160 can be investigated fully in the Ubuntu VM (it is a GNOME window-manager question). B-161's resolution and windowing factors can be separated in a VM; its cross-GPU and refresh-rate factors cannot. B-159's suspected layer (Intel hardware frames drawn by the integrated renderer) is probably out of the VM's reach; what the VM can test is whether the integrated renderer produces the dashes on any path, including streaming. **No VM result verifies B-159 or B-161 on the hardware they were found on.**

Optional diagnostic configurations, only where a specific question needs them and recorded as such: the Ubuntu VM with 3D acceleration off (llvmpipe); a container or WSL2 for command-line decoding comparisons. WSL2's Mesa `d3d12` driver reaches the host GPU through Direct3D 12, which is neither the iHD driver nor the Linux display path, so it is not evidence for B-159's hardware. GPU passthrough is not available in VirtualBox on a Windows host and is not planned.

## Evidence rules for this phase

- **Screenshots are mandatory for B-159 and B-161's visual checks**, and for every matrix row about appearance. Two kinds, kept apart: the guest's whole display from the host (`VBoxManage controlvm <vm> screenshotpng <file>`), and Reflux's own frame from inside the guest (`IntegratedFrameCaptureTest`: the frame texture through `glReadPixels` and Reflux's X window through FFmpeg's x11grab of that window alone).
- Each screenshot is looked at, not only scored. The dash detector kept with Part 3's evidence ([`dashes.py`](../../../../verification/rc-1-part-3-linux/b159/second-session/)) is a triage aid; a flagged frame is looked at, never counted by its score alone.
- Originals are kept unmodified, with a SHA-256 list. Each capture has a configuration record beside it: the VM and its snapshot, the guest's renderer (`glxinfo -B`), `vainfo`'s output, the build's commit and whether it was the `.deb` or the tarball, the file and its hash, the source (local or streamed), environment variables, and the Reflux log's renderer and `hwdec` lines.
- Annotated or cropped copies, if any, are separate files that name their original.
- Every run is recorded, clean and failed alike. Intermittent results record every attempt.
- Evidence lives in `docs/verification/rc-1-part-5-linux/` (`b159/`, `b160/`, `b161/`, `matrix/`, `deb/`), user paths replaced, no serials, addresses or credentials. Large video files are not committed; their hashes and where they came from are.

## Dispositions

Each of B-159, B-160 and B-161 ends Phase 1 with exactly one of these, in its tracker entry and Phase 1's results:

| Disposition | Meaning | Tracker status it allows |
| --- | --- | --- |
| **Reproduced and fixed** | Reproduced in a VM, the cause established (the reproduction turns on and off with it), a fix made, the reproduction repeated without the symptom, regression tests added | Fixed; Verified (Linux VM) only if the VM exercises the issue's own acceptance conditions |
| **Reproduced, unresolved** | Reproduced; no justified fix | Open (with severity), a known issue unless the developer decides it blocks |
| **Not reproduced in the VM** | A real, recorded attempt under the closest conditions the VM allows | Unchanged (Open). Not "Not Reproduced" in the tracker's sense, because the original conditions were not available |
| **Hardware-specific, not testable** | The issue's conditions are outside every available environment | Unchanged (Open); the limitation stated |
| **Cause identified, physical confirmation unavailable** | A cause established in the VM, or a fix whose mechanism is shown, but the original hardware is not available to confirm | Fixed at most; never Verified |

A change of status beyond these (Deferred, an accepted limitation) is the developer's decision, recorded in DECISIONS.md.

## Work breakdown

### L0. Environments and baseline

1. Check the Ubuntu VM's state; take a snapshot "before Part 5". Create the CachyOS VM (P3) and its snapshot.
2. Build the tarball and the `.deb` from `rc-1`'s head as hosted CI's Release rehearsal does, or take them from the rehearsal run of that commit (named by run and hash). For version-dependent checks, a qualification-only `1.0.0-rc.1` build from a scratch worktree, never committed ([Part 5, "Versions"](README.md#versions)).
3. In each VM, run `tools/qa/linux-inventory.sh` and record: kernel, Mesa and the renderer (`glxinfo -B`), `vainfo` (expected: no device), libmpv's version, the session (Wayland or X11, the window manager), the scale, the display's mode. **Exit of L0:** both inventories recorded; what each VM can reach of B-159's and B-161's conditions written down against the table above.

### L1. B-159: dashes in the picture (High)

Read first: the [tracker entry](../../../../BETA-BUG-TRACKER.md#b-159) and its evidence ([`b159/`](../../../../verification/rc-1-part-3-linux/b159/)); `DesktopPlatform.RENDERED_OPTIONS` (`opengl-pbo=yes`, `641935e`), `LinuxGlVideo.kt`, and how the integrated renderer creates its frame texture and hands libmpv its GL context.

1. **The media and conditions, from the record:** HEVC Main 10 (`p010`), 1920 × 804 to 1080, streamed from Jellyfin, `vaapi-copy`, the integrated renderer (`linux-mpv-gl-integrated`), Arrow Lake graphics; dashes in fixed screen positions per play, black runs one or two rows tall with coloured specks, in libmpv's per-playback textures; about 13 dashed plays in 44 without the pixel buffer, about 1 in 41 to 46 with it; none in 54 local plays in automation. Write these as the reproduction's target conditions.
2. **Renderer in the VM:** record which path Reflux takes (the log's renderer and `hwdec` lines). If hardware decoding is unavailable, the `vaapi-copy` path is unreachable; say so before any play.
3. **Reproduction attempts**, each with host and in-guest captures of every play and the detector's score:
   - a. Local 10-bit HEVC file, the integrated renderer, defaults (`opengl-pbo=yes`): at least 20 plays.
   - b. The same file **streamed through the throwaway Jellyfin** (`tools/ci/jellyfin-test-server.sh`, direct play): at least 20 plays. This tests the open question whether streaming matters, without the developer's server or credentials.
   - c. If a or b shows dashes: the same with `opengl-pbo=no` (a temporary, uncommitted change in a scratch worktree, read back from the engine, as Part 3 did), `REFLUX_RENDER_HWDEC=no`, and `REFLUX_NATIVE_VIDEO_WINDOW=1`.
   - Twenty plays: if the original rate of about 30 % applied, none in 20 would happen by chance less than 0.1 % of the time; at the mitigated rate (about 2 %) 20 plays say almost nothing, which is recorded as such.
4. **If reproduced:** find the responsible layer before any change (decoder output compared with software decoding by frame hashes, as Part 3 did; the frame texture against libmpv's textures by resizing while paused; the context and texture formats). A fix only when the reproduction turns on and off with the cause. Repeat the attempts after the fix; keep before and after captures; add a regression test that fails on the unchanged code if one can be made to.
5. **If not reproduced:** the disposition is "not reproduced in the VM" or "hardware-specific, not testable", with the exact limitation. No graphics change without a reproduction: one would be a guess (the developer's decision of 2026-12-08 stands: keep `opengl-pbo=yes`, no software-decoding default without evidence).
6. **Release notes:** draft B-159's known-issue wording with its workarounds (`REFLUX_RENDER_HWDEC=no`, `REFLUX_NATIVE_VIDEO_WINDOW=1`, playing again), for Phase 2.

**Pass:** a disposition from the table with its evidence. **Fail:** a dashed play after a fix that claimed to remove them. **Inconclusive:** too few plays to read a rate, said with the numbers.

### L2. B-161: full-screen frame drops on a 4K HDMI display (Medium)

Read first: the [tracker entry](../../../../BETA-BUG-TRACKER.md#b-161), C2's log and the [diagnostic](../../../../verification/rc-1-part-3-linux/b161/); the decision on judging frame drops (DECISIONS.md, 2026-12-09: on a display at least as fast as the film).

1. **Code reading:** the full-screen transition on Linux (what changes in the window, the surface and the GL context when full screen is entered), frame scheduling and presentation in the integrated renderer, `video-sync` and display-refresh handling. Write down where full screen and windowed differ in Reflux's own code; that is the hypothesis space.
2. **Measurements in the VM**, the C1 file, `REFLUX_PLAYBACK_TIMING=1`, the window harness, 10 minutes each (C2's drops were steady, 2 to 3 every 10 s, so 10 minutes separates the cases), output and decoder drops, draws per 10 s, longest gap, A/V offset:
   - windowed and full screen at the VM's default resolution;
   - windowed and full screen at **4096 × 2304** (set by `setvideomodehint`), to separate resolution from the display path.
   Record the virtual display's refresh rate; it must be at least the film's (23.976).
3. **Reading:** drops in full screen only at 4096 × 2304 point at resolution and Reflux's full-screen path (fixable and testable in the VM); none anywhere leaves the cross-GPU path and the refresh rate as the remaining factors, **not testable** without the original hardware.
4. **A fix** only if a VM reproduction turns on and off with a cause in Reflux's code. Before and after measurements; the regression test, if one can be made.
5. Release-note wording for Phase 2 if it stays open.

**Pass:** C2's criterion (at most 1 output drop per 10 minutes) met in full screen in the VM at both resolutions, recorded as a VM result that says nothing about the HDMI and NVIDIA path. **Fail:** drops in the VM in full screen. **Inconclusive:** a refresh rate below the film's, or runs too short.

### L3. B-160: two window tests on GNOME Wayland (Low)

Read first: the [tracker entry](../../../../BETA-BUG-TRACKER.md#b-160) and its triage; `SingleInstance.kt` (`bringForward`), `ChooserKeysWindowTest`, `PlayerChromeResizeTest`.

1. In the Ubuntu VM's own GNOME session (not Xvfb): `tools/ci/desktop-window-tests.sh --rerun`, then the two tests alone, three runs each. On CachyOS (KDE) the same.
2. `PlayerChromeResizeTest`: confirm whether Mutter refuses the test's `setSize`; if it is the window manager's answer, the test is limited on GNOME. Any change to the test must not weaken it (for example, a precondition that the window manager honoured the size, reported as a skip with its reason, while the assertion on the controls stays).
3. `ChooserKeysWindowTest`: is it a product issue? Reproduce what a person does, at the VM's keyboard: Reflux minimised, a second launch (which calls `bringForward`), then keys typed through `VBoxManage controlvm … keyboardputscancode` into a field; screenshots before and after. If the keys go nowhere until a click, it is a product defect on GNOME: a fix is justified within the freeze (a bug fix), with the test as its regression test. If they arrive, the test's assertion on the toolkit's focus owner is stricter than what a person meets: record it as a test limitation.
4. Compare with KDE on CachyOS.

**Pass:** each test classified (product defect fixed, test limitation documented, or environment limitation) with its evidence. Accepting a test limitation the way B-121 was accepted is the developer's decision.

### L4. Linux regression matrix

Release-relevant coverage only. "Ubuntu" is `Reflux-QA-Ubuntu-26.04` with the `.deb`; "CachyOS" is the CachyOS VM with the tarball. Every row records its environment, build and evidence.

| # | Area | Environment | What | Pass |
| --- | --- | --- | --- | --- |
| M1 | `.deb` integrity and identity | Ubuntu; a container | `dpkg-deb --info`, `--contents`; `lintian` | Package `reflux`, version `1.0.0~rc.1` (from the qualification-only build), `Depends` naming `libmpv2`, architecture `amd64`; lintian shows only the tags RELEASE.md accepts |
| M2 | Install | Ubuntu | `sudo apt install ./reflux-<v>-linux-amd64.deb` on the clean snapshot | Exit 0; `libmpv2` pulled in if missing; `dpkg -s reflux` installed |
| M3 | Desktop entry, icon, identity | Ubuntu | Activities search, launch, the dock; `desktop-file-validate`; the entry's `StartupWMClass=reflux` | Reflux's name and icon in the menu and dock, one dock icon while running; screenshots |
| M4 | First launch and log | Ubuntu, CachyOS | Launch; read `~/.local/share/reflux/reflux.log` | Version and commit named; renderer `linux-mpv-gl-integrated`; no error |
| M5 | Tarball | CachyOS; Ubuntu | Extract, `bin/Reflux`, `bin/install-desktop-entry` | Starts; libmpv found; the per-user entry has Reflux's icon |
| M6 | Upgrade | Ubuntu | `.deb` of `rc-1`'s head over Beta 3's tarball (A8's path); then `1.0.0-rc.1` qualification build over an older local `.deb` (A7's path) | Data kept (library, profiles, watch state, downloads); one menu entry; version updated |
| M7 | Remove, purge, reinstall | Ubuntu | `apt remove`, `apt purge`, reinstall | `/opt/reflux` and entries gone; `~/.local/share/reflux` untouched; data back after reinstall |
| M8 | Windows | Ubuntu, CachyOS | Normal, maximised, full screen, back; screenshots | Layout correct in each; controls reachable |
| M9 | Scaling | Ubuntu at 100, 150, 200 % (GNOME's fractional scaling); CachyOS at 100 and 200 % if supported | Home, the player, Settings; screenshots | No clipped or overlapping text; pointer targets correct |
| M10 | Local playback | Both | Synthetic files and an open film; play, pause, seek, chapters, audio and subtitle tracks, close | Each action works; no error in the log; screenshots of the player |
| M11 | Server playback | Both | The throwaway Jellyfin: sign in, browse, play, resume, watch state written back. Plex only with the developer's server (otherwise BLOCKED, with what would unblock it) | As M10, and the server shows the watch state |
| M12 | Rendering paths | Both | Default (integrated) and fallback (`REFLUX_NATIVE_VIDEO_WINDOW=1`), and software decoding (`REFLUX_RENDER_HWDEC=no`) | Picture and controls correct in each; screenshots |
| M13 | Library and metadata | Both | A folder scan; identification; artwork; Identify on a weak match | Works offline from cache after the source goes away |
| M14 | Search and watch state | Both | Smart Search filters; Continue Watching; Next Up | As documented |
| M15 | Downloads and offline | Ubuntu | Download an episode from the throwaway Jellyfin; stop the server; play it | Plays offline |
| M16 | Credentials | Ubuntu (GNOME Keyring); CachyOS (KWallet); a session without a Secret Service | Sign in; restart | With a Secret Service: kept. Without: session only, the note shown, nothing written in the open (A-09) |
| M17 | Lifecycle | Both | Second launch (B-103's decided behaviour), close while playing, suspend of the VM (if supported) | As decided; no crash; one process left when closed |
| M18 | Automated | Ubuntu VM; WSL2 or the CI container; hosted CI | `tools/ci/desktop-window-tests.sh --rerun` in the VM session; `tools/ci/linux-check.sh`; the CI run on the phase's commits | Green, or every failure filed or tied to B-160; known intermittents re-run and both runs recorded |

Not in the matrix: anything already covered by Part 3's physical results and unchanged since, unless Phase 1's changes touch it.

### L5. The `.deb` for `1.0.0-rc.1`

| Check | How | Pass |
| --- | --- | --- |
| Debian version mapping | `build.gradle.kts` computes `1.0.0~rc.1`; check with the qualification build's control file; `dpkg --compare-versions 0.9.0~beta.3 lt 1.0.0~rc.1` and `1.0.0~rc.1 lt 1.0.0` | Both true; the control file says `1.0.0~rc.1` |
| File name | `release.py` requires `reflux-<version>-linux-amd64.deb` | `reflux-1.0.0-rc.1-linux-amd64.deb` in the qualification build |
| Dependencies | `Depends` and `ldd` on the installed tree | `libmpv2` from Ubuntu's archive; nothing "not found" |
| Desktop entry | The installed entry | `Name=Reflux`, `StartupWMClass=reflux`, `Exec=/opt/reflux/bin/Reflux`; icons at the hicolor sizes |
| Install, upgrade, remove | M2, M6, M7 | As there |
| Architecture | `dpkg-deb --info` | `amd64` only; no other is claimed |
| Checksums | The rehearsal's `SHA256SUMS` and `manifest.json` include the `.deb` | Present and matching |
| Release workflow | `release.yml` builds, verifies and attests the `.deb` in the rehearsal | Green, with the `.deb` among the verified artifacts |
| Targets | Ubuntu 26.04 only. 24.04 is not claimed (its condition, 2026-12-04, is a desktop check and a decision); 22.04 has no `.deb`; Debian 12 cannot install it (t64 names) | The release notes and website say exactly this |

### L6. Closeout

The tracker entries updated as the work happens; Phase 1's results (`PHASE-1-RESULTS.md`); VERIFICATION.md sections per session; DECISIONS.md for any decision; hosted CI green on the closing commit; the Linux release-readiness statement: what is verified, by what kind of evidence, and what is not.

## Dependencies

- Phase 2's release notes and known issues depend on L1 to L3's dispositions.
- A fix in shared desktop code needs Windows regression (the window tests with `-Preflux.windowTests=true` on the development machine, and hosted CI), as Part 4 did for Part 3's changes.
- The developer's decisions: the CachyOS desktop; any accepted limitation; the remaining risk at the exit.

## Risks

| Risk | Handling |
| --- | --- |
| Neither VM reaches B-159's conditions | Expected; recorded as such (L0, L1.2); not a failure of the phase |
| A fix for B-159 or B-161 made on a hypothesis | Not allowed: a change needs a reproduction that turns on and off with it |
| CachyOS's rolling packages change libmpv during the phase | Record libmpv's version with every result; snapshot after setup |
| A window test needs a change | Never weakened; a skip only with its reason, and the developer told |
| Driving a VM disturbs the developer | Headless VMs; the CLAUDE.md checks before any host interaction |

## Acceptance criteria

1. B-159, B-160 and B-161 each have a disposition from [the table](#dispositions), with evidence, in the tracker and the results.
2. The Ubuntu half of the matrix is complete: each row PASS, FAIL (filed), BLOCKED or NOT RUN with its reason.
3. The CachyOS half likewise.
4. Screenshots and logs retained, originals unmodified, with configuration records.
5. The `.deb`'s checks (L5) pass for the declared target.
6. Linux automated tests and hosted CI green on the phase's last commit.
7. Tracker, VERIFICATION.md and DECISIONS.md agree; hardware-specific limitations written out.

## Exit gate

The criteria met, and the developer approves the remaining Linux risks (each open issue: known issue, accepted limitation or blocker), recorded in DECISIONS.md. No VM result is presented as physical GPU qualification anywhere in the records.

## Expected handover

To Phase 2: each issue's disposition and its release-note wording; the `.deb`'s verified facts for the download page and documentation (target, command, dependency, file name); the matrix's results; any fix's commit; the CachyOS VM's details for CLAUDE.md; the hosted CI run.

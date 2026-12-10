# RC 1, Part 6: baseline (Stage 0, 2026-12-10)

Part 6's starting point: the repository, the Linux issues, the machines and what each can show. The plan: [PART-6.md](PART-6.md). The outcome: [PART-6-RESULTS.md](PART-6-RESULTS.md).

## 1. Repository

| Item | State at the start |
| --- | --- |
| Branch | `rc-1`, tracking `origin/rc-1`, level with it |
| HEAD | `692cb9f` ("docs: close RC 1 Part 5 and add Parts 6 and 7 to the plan"), the Part 5 closeout |
| Working tree | Clean; one worktree; local branches `main`, `rc-1`, `cachyos-final-audit` |
| Version | `0.9.0-beta.3` (unchanged in Part 6; RC 1 will be `1.0.0-rc.1`, Part 7's) |
| Hosted CI on `692cb9f` | CI 48511628332 (19 jobs) and release rehearsal 48511628372 (6 jobs), green (Part 5 closeout) |
| Build here | `:desktop:app:testClasses --offline` succeeds with the Gradle caches on the laptop |

## 2. The machines

### 2.1 Physical: the developer's laptop (Ubuntu on the external SSD)

Re-inventoried at the start (`tools/qa/linux-inventory.sh`, [inventory](../../../../verification/rc-1-part-6-linux/env/inventory-physical.txt)); the same hardware as RC 1 Part 3.

| Item | Value |
| --- | --- |
| System | Ubuntu 26.04.1 LTS, kernel 7.0.0-44-generic, x86_64 |
| Session | GNOME Shell 50.1 on Wayland; Reflux through XWayland; the desktop at scale 2 |
| CPU | Intel Core Ultra 7 255HX (20 threads); 30 GB memory |
| GPUs | Intel Arrow Lake-S (i915; Mesa 26.0.8 iris, "Mesa Intel(R) Graphics (ARL)"; `/dev/dri/renderD128`) and NVIDIA GeForce RTX 5060 Max-Q/Mobile (open kernel module 595.99.02; user-space libraries 595.112, a **version mismatch**: `nvidia-smi` fails with "Driver/library version mismatch" until the next boot, so NVIDIA's own OpenGL is not usable in this boot; not changed, rebooting being outside Part 6's authority) |
| VA-API | libva 2.22 (VA-API 1.23), iHD 26.1.2; HEVC Main 10 decoding (`VAProfileHEVCMain10`) |
| Screens | Laptop panel eDP-1, 3840 × 2400 at 164.97 Hz, driven by Intel; **HDMI-1, 4096 × 2304 at 143.85 Hz, driven by NVIDIA** (`card2`, the screen GNOME has as primary). This is B-161's original screen |
| libmpv / mpv | libmpv2 0.41.0-2ubuntu4; mpv 0.41.0, FFmpeg 8.0.1, libplacebo 7.360 |
| Sound | PipeWire 1.6.2, WirePlumber 0.5.13; default sink the Intel ACE analog output (ALC287); also the NVIDIA HDMI output and a USB microphone with a headphone output |
| Java | OpenJDK 21.0.13 (the window tests); the packaged runtime is the build's Temurin toolchain |
| Tools present | `vainfo`, `ffmpeg`, `pw-top`, `pw-record`, `lintian`, `fakeroot`, `desktop-file-validate`, `wmctrl`, `xprop`, `Xvfb`. **Absent:** `sudo` without a password, VirtualBox, Docker and Podman; unprivileged user namespaces are refused by Ubuntu's AppArmor policy (`apparmor_restrict_unprivileged_userns=1`) |
| Restart during Part 6 | The laptop restarted at 19:57 IST on 2026-12-10, partway through Part 6. Part 6 did not cause it: it has no authority to restart, and no means (no `sudo`). Afterwards the kernel, Mesa, iHD, libmpv, PipeWire and both screens were unchanged, and **NVIDIA's kernel module and libraries agreed (595.112.07)**, so NVIDIA's driver was usable from then on. The restart ended every Part 6 process and cleared the session's temporary folder ([what was lost](../../../../verification/rc-1-part-6-linux/stage3/EARLIER-RUNS.md)) |
| In use | Throughout Part 6 the developer was using this desktop (Firefox playing sound; at one point the installed Reflux `0.9.0~beta.3`, started from GNOME). Runs were planned around that (section 4) |

### 2.2 The QA VMs

`Reflux-QA-Ubuntu-26.04` and `Reflux-QA-CachyOS` are VirtualBox VMs of the laptop's **own Windows installation**, on the internal NVMe (`nvme0n1p3`, NTFS). They aren't stored on another machine, and Windows wasn't running. They could run only after a reboot into Windows, which is outside Part 6's authority. The NTFS partition wasn't mounted or touched. Checked: the LAN holds no other machine of the developer's with remote access configured (one other device answers; no SSH keys, shares or VirtualBox here). **Not reachable in Part 6.** What each was for, and what stands in for it:

| VM | Used for in Part 5 | In Part 6 |
| --- | --- | --- |
| Ubuntu GNOME | The `.deb` install, upgrade and removal; Ubuntu's window suite | The physical Ubuntu (a nested GNOME on it); the package's install lifecycle is blocked (section 5) |
| CachyOS KDE | B-165, B-167, B-168 | A nested KWin on the physical laptop, from Ubuntu's own packages unpacked into a private folder |
| CachyOS GNOME | The native-window fallback | A nested GNOME on the physical laptop |

### 2.3 Environments built for Part 6 (all on the laptop, all private to the test processes)

| Environment | How | What it is, and is not |
| --- | --- | --- |
| **Nested GNOME** | `gnome-shell --headless --wayland --virtual-monitor 1920x1080@60` in `dbus-run-session`, `GSETTINGS_BACKEND=memory`; its Xwayland `:2` | The physical Intel GPU (`glxinfo`: "Mesa Intel(R) Graphics (ARL)", Mesa 26.0.8) and VA-API; GNOME's own compositor. **Off-screen**: nothing is scanned out, so it is not a display path (not B-161's) |
| **Nested KWin** | KWin 6.6.7 (`kwin-wayland 4:6.6.7-0ubuntu0.1`), 125 Ubuntu packages fetched with `apt-get download` and unpacked with `dpkg-deb -x` into a private folder; `kwin_wayland --virtual --xwayland`, 1920 × 1200, its Xwayland `:4`, private session bus and XDG folders | A real KWin acting as XWayland's window manager on Wayland, as Plasma's. Virtual output; KWin 6.6.7, not Part 5's 6.8.4 |
| **Private sound** | PipeWire 1.6.2 with `pipewire.conf` plus one null sink (48 kHz stereo, the graph's driver, quantum 1024), and WirePlumber with every hardware monitor disabled, on a private bus and runtime folder; test processes reach it through `PIPEWIRE_RUNTIME_DIR`/`PIPEWIRE_REMOTE` (Pulse pointed at nothing) | Real-time scheduling as the session's (`data-loop.0` RR 20); no sound device is opened. Every test process's sound goes here; nothing reaches the developer's devices. The sink is timer-driven: a sound card's own timing is not exercised |
| **Throwaway Jellyfin** | Jellyfin Server 12.4.0 (`jellyfin_12.4-amd64.tar.gz` from `repo.jellyfin.org`, SHA-256 `e835e224…5875`, self-recorded, not an authenticity proof; the launcher ELF SHA-256 `ce32ad61…bf86`); unprivileged, private data, config, cache and log folders; `network.xml` restricting it to 127.0.0.1 (checked: one TCP listener, `127.0.0.1:8096`, no UDP); a library of symlinks to the test media only; a throwaway account | The first run of the downloaded server was refused by the session's permission policy. Run once the developer confirmed it, with the archive inspected first (466 entries, all under `jellyfin/`, no setuid, one executable, the .NET launcher) |

### 2.4 Test media

| File | What | Use |
| --- | --- | --- |
| `~/reflux-film-test/d8696f0069b54f5d3.mkv` | A local copy of a 10-bit HEVC film from the developer's library (HEVC Main 10, 1920 × 804, 23.976; E-AC-3 5.1 Atmos), Part 3's B-159 sample | B-159, local and through the throwaway server (as "Arrow Film (2020)") |
| `~/reflux-media/*` | The synthetic performance set (H.264, HEVC, HEVC 10-bit 2160p, AV1; Part 3) | B-161 (the 30-minute H.264 1080p 23.976, C1/C2's film) |
| `tone-*.mkv`, `tone.wav` (made for Part 6, outside the repository) | The video streams of the synthetic HEVC 10-bit 2160p and H.264 1080p files, copied unchanged, with a continuous 997 Hz tone as their sound (AAC 256 kb/s stereo); a 1080p HEVC 10-bit re-encode; the bare tone | B-165: any gap or discontinuity in the recorded tone is found sample by sample (`tools/qa/audio-continuity.py`) |

## 3. Linux issue inventory

Reconciled against the tracker, the Part 5 closeout and Phase 1's results. "Physical pending" means the tracker's own entry names a physical check this laptop could supply.

| Issue | Title (short) | Priority | Status at the start | Where | Depends on | Evidence before Part 6 | Release-blocking potential |
| --- | --- | --- | --- | --- | --- | --- | --- |
| [B-159](../../../../BETA-BUG-TRACKER.md#b-159) | Dashes in 10-bit HEVC, Intel hardware decoding, integrated renderer | High | Open, mitigated (`opengl-pbo=yes`, `641935e`) | Linux, every desktop | Intel GPU with iHD and Mesa; `vaapi-copy` | Part 3 physical (about 1 in 41–46 plays with the mitigation, 13 in 44 without, Jellyfin streams); Part 5 VM 170 plays clean (software decoding only) | **Yes** (High) |
| [B-161](../../../../BETA-BUG-TRACKER.md#b-161) | About 1 frame in 90 dropped, full screen on the 4K HDMI | Medium | Open, cause not established | Linux, GNOME | The HDMI screen on NVIDIA while Intel renders, 4096 × 2304 at 143.85 Hz | Part 3 physical (498 drops in 30 min full screen; 0 windowed; 0 on the panel) | To decide |
| [B-165](../../../../BETA-BUG-TRACKER.md#b-165) | Choppy sound while Reflux plays | Not set | Open, VM only | Seen on KDE in the CachyOS VM | Unknown | VM: Reflux 118, 7, 3 device errors a minute against 0–1 for `mpv` and a tone | **Yes**, until physical evidence says otherwise |
| [B-168](../../../../BETA-BUG-TRACKER.md#b-168) | KWin's maximise and resizes never reach the content | Not set | Not Started | KDE Plasma on Wayland | KWin's Xwayland window manager | VM screenshots; Beta 3 the same | To decide |
| [B-160](../../../../BETA-BUG-TRACKER.md#b-160) | Window tests on a real GNOME session | Low | Verified (Linux VM) | GNOME | — | Part 5 | No; its test limitations are below |
| [B-166](../../../../BETA-BUG-TRACKER.md#b-166), [B-167](../../../../BETA-BUG-TRACKER.md#b-167) | Black picture after a paused seek; KDE full-screen strip | — | Verified (Linux VM) | Linux; KDE | — | Part 5 | Regression checks only |
| [B-031](../../../../BETA-BUG-TRACKER.md#b-031) | libmpv under non-C numeric locales | — | Fixed; physical pending | Linux | — | VM, containers | No |
| [B-063](../../../../BETA-BUG-TRACKER.md#b-063) | Scaled desktops drawn at 100 % | — | Fixed; VM only | Linux | A scaled desktop | VM | No; this laptop runs at scale 2 |
| [B-100](../../../../BETA-BUG-TRACKER.md#b-100) | Fallback mini-player's square corners | — | Fixed; physical pending | Linux fallback | — | Container, VM | No |
| [B-101](../../../../BETA-BUG-TRACKER.md#b-101) | A closed Reflux once stayed running | — | Open, not reproduced | Linux | — | 1 of 2 tries, once | Watched (every close in Part 6 checked) |
| [B-103](../../../../BETA-BUG-TRACKER.md#b-103) | A second launch opens a second Reflux | — | Fixed; physical pending | Linux | — | Windows; VM pending | No |
| [B-104](../../../../BETA-BUG-TRACKER.md#b-104) | `vaapi-copy` on the wrong render node of a hybrid laptop | — | Fixed in source; the hybrid laptop pending (its status line); Part 3's change history records it Verified (physical) | Linux, hybrid | This laptop | Part 3 | No |
| [B-139](../../../../BETA-BUG-TRACKER.md#b-139) | Playback slows, sound ahead of the picture | — | Open, not reproduced | Linux (a tester) | Unknown | Not reproduced physically in Part 3 | Unknown |
| [B-142](../../../../BETA-BUG-TRACKER.md#b-142) | 8BitDo with numbered buttons | — | Fixed; physical pending | Linux | A physical 8BitDo | — | No; no controller attached |

**Part 5's carried limitations** ([closeout, section 7](../part-5/PART-5-CLOSEOUT.md#other-linux-limitations-carried-to-part-6)):
- the native-window fallback on CachyOS GNOME;
- M11 and M15 on Ubuntu;
- Plex playback;
- pointer targets under scaling;
- VM suspend;
- the three window-test limitations: `FirstRunTest` under GTK's chooser, `PlayerChromeResizeTest`'s remote-interaction prompt, and `BrowsingWindowTest`/`OfflineWindowTest` at 1280 × 800.

**No duplicate or missing records found.** Every Linux finding in Part 5's documents has a tracker entry. The next free ID was **B-170**.

## 4. How the runs avoid the developer's desktop

The developer was using the laptop throughout, so the runs avoid their screens and sound:
- **Off-screen playback** (B-159, B-165, the window suites): in the nested GNOME or KWin. No window appears on the developer's screens.
- **Sound:** every test process's sound goes to the private sink.
- **One exception (at the start):** one 4-second check of `PIPEWIRE_PROPS` routing with mpv was also linked to the default device. So a few seconds of a test file's sound may have reached the speakers. That route was abandoned for the private instance.
- **B-161 on the real screens:** each run starts only after 10 minutes without input on an unlocked screen, and its process group is ended at the first input. The screen never blanks (`idle-delay` 0).
- **The developer's data:** their Reflux profile (`~/.local/share/reflux`) and media were never written. Every run had a throwaway data folder (the harness's own temporary folder; for the packaged launches, a throwaway `HOME` and XDG folders).
- **Exclusive runs:** heavy runs hold one lock, so no two overlap.

## 5. Stage plan, as executed

| Stage | Plan | Constraint |
| --- | --- | --- |
| 1, B-159 | The same 10-bit film, one variable at a time: local and streamed; hardware decoding on and off; `opengl-pbo` on and off (the new diagnostic `REFLUX_RENDER_PBO`); read while playing and paused at a fixed time | Off-screen; the original dashed plays were on screen and in the developer's own use |
| 1, B-165 | A tone, `mpv` with Reflux's settings, Reflux's first, second and third plays: sink errors (`pw-top`) and the recorded tone's continuity; then the VM's constraints (4 cores, software decoding) on the physical CPU | The private sink, not the sound card |
| 2, B-161 | The same harness as Part 3's C2: full screen on HDMI, windowed on HDMI, full screen on the panel, software decoding | Only while the developer is away |
| 2, B-168 | Reproduce in the nested KWin with a plain Java window, find the layer, fix, window test | KWin 6.6.7 nested |
| 3 | M11/M15 against the throwaway server; the fallback's playback tests; the full window suites in both nested desktops; pointer-driven tests at forced scales; the `.deb` | No root, no VM, no container |

## 6. Baseline measurements

Recorded in [PART-6-RESULTS.md](PART-6-RESULTS.md) with each stage. Each states the code it ran on:
- B-159's and B-165's first batches ran on `692cb9f` plus the diagnostic `REFLUX_RENDER_PBO` and the harness's screen choice (neither changes a default);
- B-168's fix and everything after it ran on the working tree that became Part 6's commit.

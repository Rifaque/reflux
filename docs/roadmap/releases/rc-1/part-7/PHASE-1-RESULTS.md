# RC 1 Part 7, Phase 7.1: results (2026-12-11)

> **Part 7 is closed (2026-12-11);** this is its historical record. Release publication is postponed to after [Part 8](../part-8/PART-8.md) and [Part 9](../part-9/PART-9.md): see the [closeout](PART-7-CLOSEOUT.md). The candidate it describes is evidence, not the candidate for the eventual release.


Plan: [PART-7.md](PART-7.md#phase-71-final-qualification-and-release-blockers). Run on the Windows workstation under the developer's overnight brief for Phases 7.1 to 7.4. Environment facts: [PHASE-0-RESULTS.md](PHASE-0-RESULTS.md).

## 1. Verdict

**PASS WITH LIMITATIONS: no release blocker found; the `.deb`'s `dpkg` lifecycle is BLOCKED and is the main open item.**

| Item | Status | Section |
| --- | --- | --- |
| `.deb` install, upgrade, removal, purge, reinstall | **BLOCKED** (no privileged environment without the developer) | 2 |
| `.deb` static checks | Done on the candidate's own `.deb` in Phase 7.2 | [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md) |
| B-161 | **OPEN, not reproduced in Part 6**; physical retest procedure written | 3 |
| B-165 | **OPEN, not reproduced on physical Ubuntu**; the VM condition not re-run, reason recorded | 4 |
| B-159, B-168 | **Unchanged**; evidence kept | 5 |
| Other gaps | Listed with their dispositions | 6 |
| Release blockers | **None known** | 7 |

## 2. The `.deb` lifecycle: BLOCKED

**What was needed:** the candidate package installed, upgraded over the previous one, removed, purged and reinstalled by `dpkg`, in a disposable Ubuntu 26.04 machine, with launch checks. That needs root.

**What was found:**
- `Reflux-QA-Ubuntu-26.04` is usable (Phase 7.0) but `sudo` asks for a password. The VM still holds Part 5's installed `reflux 1.0.0~rc.1` and user data.
- Cloning the VM from the snapshot "before-part5-phase1" is possible (the disk chain is about 23 GB, 77 GB free on C:), but a clone carries the same account, so it gives no administrative path either.
- No password was guessed or searched for, no `sudoers` rule was made, and the VM's authentication was not changed, as the brief requires.
- **A disposable root environment was tried and refused.** Importing Ubuntu 26.04.1's own WSL image into a throwaway WSL distribution (root by default, checksum verified against Ubuntu's published SHA256SUMS, nothing run in it) was denied by the session's permission check. The attempt was not worked around: no Docker container, no existing WSL distribution as root, and no unprivileged `dpkg --instdir` emulation was used instead, since none of them is the lifecycle on a real system. The downloaded image was deleted; no distribution was created (`wsl -l -v` lists only `Ubuntu` and `docker-desktop`, as before).

**Evidence that exists instead:** Part 5 ran the lifecycle in the Ubuntu QA VM on a `1.0.0-rc.1` qualification build ([Part 5, Phase 1](../part-5/PHASE-1-RESULTS.md)); Part 6 checked the new build's control data, maintainer scripts (identical), lintian tags and menu entry, and launched its payload on screen three times ([report, section 12](../part-6/PART-6-QUALIFICATION-REPORT.md#12-packaging-evidence)). The maintainer scripts are unchanged: `postrm` and `preinst` do nothing; `prerm` removes only the menu entry and icons on removal; `postinst` installs them. Nothing here is the candidate's `dpkg` lifecycle.

**What unblocks it** (the developer's, a few minutes in the VM): the script `tools/qa/deb-lifecycle.sh`, committed with this phase, runs the whole sequence and prints PASS or FAIL for each check, with a log.

```text
# on the Windows host, with the Ubuntu QA VM running (headless is fine; never together with another VM that forwards port 2222)
scp -P 2222 reflux-<previous>.deb reflux-1.0.0-rc.1-linux-amd64.deb <user>@127.0.0.1:
# in the VM's own terminal or over ssh -t, where sudo can ask for the password
sha256sum -c <(echo "<sha from SHA256SUMS>  reflux-1.0.0-rc.1-linux-amd64.deb")
tools/qa/deb-lifecycle.sh reflux-<previous>.deb reflux-1.0.0-rc.1-linux-amd64.deb
```

The candidate's `.deb` and its SHA-256 are in [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md). Beta 3 shipped no `.deb` (Part 5's qualification build is installed in the VM, but its file is not kept, only its [hashes](../../../../verification/rc-1-part-5-linux/deb/README.md)). With the candidate given as both arguments the script runs install, remove, purge and reinstall; the upgrade step then reinstalls the same file, so a real upgrade over an older package is a separate manual check (`sudo apt install ./<newer>.deb` over the installed Part 5 build, which the VM still has, if it is done before that package is purged).

Expected behaviour is the package's own policy ([RELEASE.md](../../../../release/RELEASE.md#the-ubuntu-package)): removal takes the menu entry and icons away and keeps the package's configuration state; purge removes `/opt/reflux`; neither touches `~/.local/share/reflux` (the script plants a marker there and requires it to survive every step).

**Status: BLOCKED.** It is a release condition in [PHASE-4-RESULTS.md](PHASE-4-RESULTS.md) (the go/no-go review), not a pass.

## 3. B-161: NVIDIA-driven 4K HDMI full screen

**Disposition: OPEN. Not reproduced in Part 6; not fixed; cause unknown.** Not marked fixed.

**Evidence reviewed:** [tracker, B-161](../../../../BETA-BUG-TRACKER.md#b-161) and [Part 6's results](../part-6/PART-6-RESULTS.md#b-161-dropped-frames-in-full-screen-on-the-4k-hdmi-screen-physical-on-screen).

| Run | Condition | Drops after the first minute (4 min) |
| --- | --- | --- |
| Part 3, C2 | HDMI 4096 × 2304 at 143.85 Hz, NVIDIA scanning out, Intel drawing, `opengl-pbo=yes` | 60 |
| Part 3 diagnostic | the same, `opengl-pbo=no` | 89 |
| Part 3 diagnostic | laptop panel 3840 × 2400, Intel | 0 |
| Part 6, four runs | the same HDMI condition, B-159's fix off and on | 0, 4, 0, 0 |

**What changed since Part 3:** in Part 6, NVIDIA's user-space libraries (595.112) were newer than the running kernel module (595.99.02), which waited for a reboot; NVIDIA's own OpenGL was unusable that boot. The laptop has since been rebooted (Windows last booted 2026-12-10 18:30 local), so its next Ubuntu boot should load a matching pair, which is a different condition from both Part 3 and Part 6.

**What cannot be done from here:** the condition needs the laptop booted into its own Ubuntu with the HDMI screen on NVIDIA. This session may not reboot the host, and a Windows-hosted VM cannot reproduce it (Part 5's VM attempt: not testable).

**The physical retest, to run once, later (about 25 minutes):**
1. Boot the laptop into Ubuntu 26.04.1 with the 4K HDMI screen attached as primary; log in; leave the session to itself.
2. Record `nvidia-smi` (it must work: module and libraries matching), `modinfo nvidia | grep ^version`, the GL renderer (`glxinfo -B`), and that Intel draws (Reflux's log: `linux-mpv-gl-integrated`, Mesa ARL).
3. With the candidate (or the `rc-1` build the candidate was built from), play C2's film (H.264 1080p 23.976, local) full screen on the HDMI screen, `REFLUX_PLAYBACK_TIMING=1`, for 5 minutes, four times, B-159's fix on (the default) and off (`REFLUX_RENDER_PLANAR=no`) alternating, as Part 6 did. Count `dropped(vo)` after the first minute, draws per 10 s, the longest gap.
4. **Outcome rule** (Part 3's criterion: at most 1 output drop per 10 minutes): all four runs at or under about 4 drops in 4 minutes: Not reproduced, a known issue stays recorded as Medium; any run near Part 3's 60 or 89: Reproduced, a release question for the developer (Medium: steady, about 1 % of frames, no stall, sound and sync unaffected).
5. Record the result in the tracker and VERIFICATION.md with the environment ("physical, on screen").

**Is it release-blocking?** On the evidence, **no**: Medium, one display condition (cross-GPU 4K at 143.85 Hz on one machine), no stall, sound and sync unaffected, the same film played with 0 to 4 drops in four recent runs, and the windowed and panel cases clean. It is carried as a **known issue**, to be re-opened by the retest above. This is a judgement for the developer to accept or reject.

## 4. B-165: sound breaking up

**Disposition: OPEN. Not reproduced on physical Ubuntu; the original condition (the CachyOS VM) not re-run. Not marked fixed.**

**Evidence reviewed:** [tracker, B-165](../../../../BETA-BUG-TRACKER.md#b-165) and [Part 6's sound results](../part-6/PART-6-QUALIFICATION-REPORT.md#10-audio-evidence): Reflux, 33 plays, one 21.3 ms gap and no device errors; standalone `mpv` on a 5.1 AC-3 film broke up more (gaps up to 490.7 ms) at four cores.

**Why the VM was not re-run in this phase.** The brief asks for a visible desktop and the VM's real sound output, with audible behaviour judged and counters not accepted as proof. Neither is met:
- An AI session cannot listen. Without a person, the only evidence available is what Part 5 and Part 6 already used: device-error counters and sample-exact capture, which the brief does not accept alone.
- The QA VMs' sound output was turned off at the developer's request after the original incident (it played on the development machine's speakers), and the developer's standing instruction is to keep it off for playback tests. Turning it on and opening a visible VM window overnight on the developer's machine, whose desktop and speakers may be in use, is not something this run does without them.
- A headless run with output off would repeat Part 5's counter measurement, which says nothing about what is audible.

**What would settle it** (the developer, about 30 minutes, with the VM's output on and their own ears): in `Reflux-QA-CachyOS` (KDE Plasma, snapshot not restored), alone on the host, play the original film (*Sintel*, HEVC Main 10 and H.264, 1080p, AC-3 5.1) through Reflux twice in a row from a fresh login, then the same film with standalone `mpv --vo=gpu --hwdec=no --audio-device=pipewire` for comparison, noting by ear whether Reflux's first play is choppy and `mpv`'s is not; keep `pw-top` open for the error counters beside it. If Reflux alone is choppy: Reproduced, a Reflux defect (Part 5 measured 118 errors in the first play, 7 and 3 after). If both are clean: Not reproduced on this VM now.

**Is it release-blocking?** On the evidence, **no**, with a caveat. It has never been counted or heard on physical Linux (Part 3 had no sound complaint; Part 6's physical run is clean), and `mpv` alone is worse in Part 6's most constrained run, so it points at the VM's emulated sound device and the host's load. But the original report was a person hearing choppy sound they called unusable, so it is carried as a **known issue** (Linux, seen in a VM only, not reproduced on hardware) and not as an accepted limitation. If the retest above reproduces it with Reflux alone, that is a Linux release question for the developer.

## 5. B-159 and B-168

Kept as Part 6 recorded them; nothing in this run changes their code.

- **B-159: Verified fixed** (physical, on screen, Intel Arrow Lake; 0 of 70 plays corrupted; 10 of 10 corrupted without the fix). Code: `DesktopPlatform.kt` (`planarFilter`, `drawnByIntel`, `PLANAR_FILTER`); Intel only; `REFLUX_RENDER_PLANAR=no` turns it off. Caveats unchanged: verified on one Intel generation; about a third of a core more at 2160p; one unexplained burst of 714 output drops in the first 20 s of one 2160p60 play, not repeated in three further plays.
- **B-168: Verified fixed in KWin 6.6.7 nested on the physical laptop; not physical KDE, not Plasma 6.8.4.** Code: `LinuxWindowManager.kt`, `Main.kt`; KWin on Wayland only; `REFLUX_KWIN_RESIZES=0` turns it off.

## 6. Remaining qualification gaps

| Gap | Status | Release effect |
| --- | --- | --- |
| Plex playback | **BLOCKED** (no account or token; a Plex server cannot be confined to loopback). `PlexConnector`'s unit tests run in CI; no Plex code changed in RC 1 since Part 5 | Accepted limitation, listed in the notes |
| VM suspend and resume | **BLOCKED** in Part 6 (no VM could run); not run here (it needs a visible VM session; no new evidence) | Accepted limitation |
| NVIDIA rendering | **NOT RUN**: the NVIDIA path (`auto-safe`, no filter) is unchanged since Beta 3 | Accepted limitation |
| Other Intel generations, AMD | **NOT RUN**; B-159's fix applies to every Intel GPU, verified on Arrow Lake only | Accepted limitation |
| Physical KDE, CachyOS physical | **NOT RUN** (none available) | Accepted limitation; Part 5's VM results stand |
| Sound-card timing | **NOT RUN** | Accepted limitation |
| `.deb` lifecycle | **BLOCKED** | **Condition** for the go/no-go ([PHASE-4-RESULTS.md](PHASE-4-RESULTS.md)) |
| B-169 (phone Search with the mini-player open) | **NOT RUN on a physical phone** (no device attached; `adb devices` lists none). Emulator, 2 of 2 | Open, not set; known issue |
| `PlayerChromeResizeTest`; 1280 × 800 window tests | Unchanged from Part 6 | Accepted limitation (test) |

No tracker entry is closed or downgraded by this phase. No new issue was found.

## 7. Release blockers and accepted limitations

**Release blockers: none known.**

**Conditions that remain open and are named in the go/no-go:**
1. the candidate `.deb`'s `dpkg` lifecycle (the script the developer runs, section 2);
2. B-161 and B-165 physical retests (optional by Part 6; recommended, sections 3 and 4).

**Known issues for the notes:** B-161, B-165, B-169, B-061, and the Linux limitations above.

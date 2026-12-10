# RC 1, Part 6: results (2026-12-10)

What Part 6 did, stage by stage, and what each result shows. The plan: [PART-6.md](PART-6.md); the starting point: [PART-6-BASELINE.md](PART-6-BASELINE.md); the verdict: [PART-6-QUALIFICATION-REPORT.md](PART-6-QUALIFICATION-REPORT.md). The evidence is in [docs/verification/rc-1-part-6-linux/](../../../../verification/rc-1-part-6-linux/README.md).

**How each result is labelled.** Every result carries one of the labels below, and none is turned into another:
- **Physical (on screen):** the developer's laptop, on its real screens.
- **Physical (off-screen):** the laptop's own GPU, CPU and libraries, but in a nested desktop with a virtual output. Nothing is scanned out, and the sound goes to a private PipeWire graph.
- **Synthetic media:** made for the test.
- **Not reproduced:** the failure did not occur under the stated conditions.
- **Blocked:** stopped by access, permissions or a missing service.
- **Not tested.**

**No VM result in Part 6:** the QA VMs could not run (baseline, section 2.2).

**Two phases of running.** Until the developer's test of the Part 6 build, every run was off-screen or, for the gated runs, waited for the screen to be idle. When the developer reproduced B-159 on screen (20:35), they authorised control of the desktop; every run after that is on the real session.

## Stage 0: inventory and baseline

Done ([PART-6-BASELINE.md](PART-6-BASELINE.md)). In short:
- **The repository:** `rc-1` at `692cb9f`, clean.
- **The laptop:** the Part 3 laptop, re-inventoried. Intel Arrow Lake and an RTX 5060; the 4096 × 2304 at 143.85 Hz HDMI screen on NVIDIA; the panel on Intel. NVIDIA's user-space and kernel versions don't match in this boot, so NVIDIA's own OpenGL can't be used until a reboot, which Part 6 may not do.
- **The VMs:** on the laptop's own Windows installation, reachable only by rebooting, so **not reachable**.
- **Stand-ins built on the laptop:**
  - a nested GNOME and a nested KWin 6.6.7 (unpacked from Ubuntu's packages, no root);
  - a private PipeWire graph with a null sink;
  - a throwaway Jellyfin 12.4 bound to 127.0.0.1.
- **The issues:** 14 Linux issues and 6 carried limitations inventoried; no duplicate or missing record. The next free ID was B-170.

## Stage 1: B-159 and B-165

### B-159: dashes with Intel hardware decoding (Physical, off-screen)

**Conditions:**
- **Harness:** `IntegratedFrameCaptureTest`, as in Parts 3 and 5. Each play reads libmpv's texture (`session-NN.ppm`) and the window's own pixels (`window-NN.ppm`), each frame scored by Part 3's dash detector.
- **Display:** the nested GNOME on the physical Intel GPU (`glxinfo`: "Mesa Intel(R) Graphics (ARL)"), Mesa 26.0.8, iHD 26.1.2, libmpv 0.41.0.
- **Film:** the same HEVC Main 10 film as Part 3 (1920 × 804, `p010`), local and streamed through the throwaway Jellyfin server.
- **Decoding path, checked rather than assumed:** each play's own report reads it back from libmpv: `hwdec-current=vaapi-copy`, `dec-format=p010` for hardware decoding; `hwdec-current=no`, `yuv420p10` for software decoding; and `opengl-pbo` as set.
- **Method:** one variable changed at a time. The pixel buffer was switched by the diagnostic variable `REFLUX_RENDER_PBO`, new in Part 6; it changes nothing unless it is set.

| Batch | Source | Decoding (read back) | `opengl-pbo` | How the frame is read | Plays | Dashed | Scores (lowest to highest) |
| --- | --- | --- | --- | --- | --- | --- | --- |
| A1 | Local | `vaapi-copy`, `p010` | yes (default) | Playing, about 11 s in | 10 | 0 | 13–54 |
| J1 | Streamed | `vaapi-copy`, `p010` | yes | Playing | 10 | 0 | 13–54 |
| A2 | Local | `vaapi-copy` | **no** | Playing | 20 | 0 | 13–54 |
| J2 | Streamed | `vaapi-copy` | **no** | Playing | 20 | 0 | 13–54 |
| J3 | Streamed | **software**, `yuv420p10` | yes | Playing | 10 | 0 | 14–54 |
| A3 | Local | **software** | yes | Playing | 10 | 0 | 14–54 |
| J4 | Streamed | `vaapi-copy` | no | Paused at 600 s | 10 | 0 | 12 |
| A4 | Local | `vaapi-copy` | no | Paused at 600 s | 10 | 0 | 12 |
| W1 | Local | `vaapi-copy` | no | Playing for 20 s with the pointer moving over the picture every 400 ms (the controls come and go) | 20 | 0 | 0–415 |
| W2 | Streamed | `vaapi-copy` | no | As W1 | 20 | 0 | 201–415 |
| W3 | Streamed | `vaapi-copy` | yes (default) | As W1 | 20 | 0 | 201–415 |
| **All** | | | | | **160** | **0** | |

**Reading:**
- **Scores against Part 3's:** Part 3's dashed frames scored 743 to 5,947; its clean frames tens to low hundreds.
- **W batches' scores of 201, 321 and 415:** frames of the film's opening (a studio logo of fine halftone dots), checked by eye. The same values recur at the same moment in every batch: a local and a streamed frame with the same score are **identical byte for byte**, compared with `frame-diff.py`.
- **Paused frames:** at 600 s they differ between plays by at most one level in fewer than a thousand of 3.4 million bytes, which is rounding, not dashes.
- **Streamed against local:** the same frames as local whenever the time matches.

**What it shows:**
- Off-screen, on the same Intel GPU, driver and film, **the dashes do not occur**: not with Intel hardware decoding, not with the pixel buffer off, and not with the pointer bringing the controls over the picture.
- With the pixel buffer off, Part 3 found **13 dashed plays in 44** on screen; here **0 in 70**.
- So the condition that produces the dashes is not in the decoder, libmpv's upload or the GPU alone. It lies in what an off-screen session lacks: the developer's real session (GNOME on Wayland at scale 2, the window on the HDMI screen driven by NVIDIA while Intel renders, the compositor's scan-out), or the developer's own pattern of use.

**What it does not show:**
- that B-159 is gone;
- a cause;
- anything about the screen path.

**The idle-gated on-screen runs** never started: the screen was not idle for 10 minutes before the developer's own test superseded them.

### B-159: the developer's test, the incident and the fix (Physical, on screen)

The full record is B-159's entry in the [bug tracker](../../../../BETA-BUG-TRACKER.md#b-159); the evidence is [b159-incident/](../../../../verification/rc-1-part-6-linux/b159-incident/README.md). In order:

1. **The developer's test:** the Part 6 build, installed apart from their own Reflux, signed in to their Jellyfin server. The third thing they played (an episode of a series, **H.264**, streamed, `vaapi-copy`, NV12) was dashed over the whole picture. The process was kept open and its log, renderer, decoder and window were preserved.
2. **Reproduced under capture on the real session:** Part 3's 10-bit HEVC film, paused at 600 s, frames read back from the window: 6 of 10 plays corrupted (V1).
3. **One variable at a time** (10 plays each):
   - **Decoding:** software decoding 0 of 10.
   - **Pixel buffer and driver switches:** `opengl-pbo=no` 5 of 10; `INTEL_DEBUG=noccs` 8 of 10, smaller damage; `nofc` 6 of 10.
   - **The frames as decoded:** identical in every play, corrupted ones included (V6).
   - **Software decoding converted to two planes:** to P010, 3 of 10; to NV12, 7 of 10.
   - **Hardware decoding converted to three planes:** 0 of 10.
   - **H.264 hardware decoding:** 5 of 10.
4. **Cause, as far as established:** two-plane frames drawn on Intel's OpenGL (section 6 of the [report](PART-6-QUALIFICATION-REPORT.md#6-root-cause-findings)).
5. **The fix and its first failure:**
   - **The first form** named only the two-plane formats, and 10-bit frames came back as P010 by way of a big-endian format: F1, 10 of 20 corrupted.
   - **The corrected form** passed F2: 0 of 20.
6. **Verification:** the developer's own episode after their two films, as they played them: 10 of 10 corrupted with the fix off (P5), 0 of 10 with it (P6). The other runs and the cost are in the [report, section 9](PART-6-QUALIFICATION-REPORT.md#9-physical-playback-evidence).

**Disposition:** VERIFIED FIXED; see the [qualification report](PART-6-QUALIFICATION-REPORT.md#5-issues-and-their-final-dispositions).

### B-165: sound breaking up (Physical, off-screen sound)

**Conditions:**
- **The sound graph:** every run's sound went to a **private PipeWire 1.6.2 graph** whose only device is a null sink (48 kHz stereo, quantum 1024, the graph's driver). Its WirePlumber has no hardware monitors, and it uses the same real-time scheduling as the session's (`data-loop.0` RR 20).
- **Why private:** to keep the developer's speakers and settings untouched.
- **The recording:** the sink was recorded sample by sample (`pw-record`, 32-bit float), and `pw-top` was read every 3 s.
- **The films:** each has a continuous 997 Hz tone as its sound, so `tools/qa/audio-continuity.py` finds any gap (silence of 1 ms or more) or discontinuity in the recording.
- **The analyser's calibration:**
  - A clean tone: 0 gaps, 0 breaks.
  - The same tone with three 20 ms holes: 3 gaps, 3 breaks.
- **Several plays in one recording:** the pauses between plays (2 s or more) are reported apart and are not counted as gaps. The 20 ms at each edge of a pause is not examined.
- **Order:** the VM's sequence, in rounds: idle, then a tone (`pw-play`), then `mpv` with Reflux's settings for 60 s, then Reflux.
- **Reflux's runs:** one fresh process plays the 2160p HEVC 10-bit tone film three times, 60 s each (its first, second and third plays, as B-165's 118/7/3). Each run uses the integrated renderer with `vaapi-copy`.

| Run | Device errors (`pw-top` ERR) | Plays | Gaps | Discontinuities | Worst residual |
| --- | --- | --- | --- | --- | --- |
| Idle (rounds 1, 3) | 0 | — | — | — | — |
| Tone (rounds 1–3) | 0 | 1 each | 0 | 0 | 0.001 |
| `mpv` (rounds 1–3) | 0 | 1 each | 0 | 0 | 0.012 |
| Reflux (rounds 1–3) | 0 | 3 each (9) | 0 | 0 | 0.012 |
| `mpv`, 4 cores, software decoding (×2) | 0 | 1 each | 0 | 0 | 0.001 |
| Reflux, 4 cores, software decoding (×2) | 0 | 3 each (6) | 0 | 0 | 0.001 |
| Reflux, 4 cores, hardware decoding (×4) | 0 (the stream's own: 1, at the gap) | 3 each (12) | **1 (21.3 ms), in the first run's second play** | 2 | — |
| `mpv`, 4 cores, hardware decoding (×3) | 0 | 1 each | 0 | 0 | 0.001 |
| `mpv`, 4 cores, software decoding, 5.1 AC-3 (×3) | **4, 0, 23** | 1 each | **2 (42.7 ms), 0, 1 (490.7 ms)** | 2, 0, 2 | 0.345 |
| Reflux, 4 cores, software decoding, 5.1 AC-3 (×2) | 0 | 3 each (6) | 0 | 0 | 0.001 |

**Notes on the runs:**
- **The constrained runs:** the VM had 4 virtual CPUs and decoded in software. Those runs held the player and the private graph to 4 of the laptop's cores (`taskset`) and turned hardware decoding off, on a 1080p HEVC 10-bit tone film.
- **Load and timing:** load stayed at 1.2 to 1.5 at most. No frame was dropped, and the film's position after each 60 s hold matched the clock (63.3 s held, 64.06 s played), which also bears on B-139.
- **Round 2's idle baseline is missing:** that run was invalidated (the runner script was edited while it ran, and its helpers were stopped). It is kept, marked invalid, and not counted.

**What it shows:**
- **33 Reflux plays** on the physical machine: first, second and third plays in one process, with hardware and with software decoding, on all cores and on four, stereo and 5.1 AC-3. **No device error** in any, and **one gap** (21.3 ms, one cycle of the graph) in one play.
- **Standalone `mpv`** on the same 5.1 film and cores had more: gaps in 2 of 3 runs, one of 490.7 ms with 23 device errors. The breaks this machine produces are not Reflux's.
- The first run of the 4-core hardware-decoding set was read before its folder was lost ([earlier runs](../../../../verification/rc-1-part-6-linux/stage3/EARLIER-RUNS.md)).
- B-165's VM figures (118, 7 and 3 errors a minute) **did not occur**.

**What it does not show:**
- **The sound card:** the null sink keeps time by a timer, not a sound card's clock, so a card's own timing and its driver are not exercised. Playing to the developer's devices was ruled out by their instructions.
- **The VM:** whether the VM's breakup was the VM. The VM could not be run, and Part 5 recorded that the host was writing an 8 GB live snapshot during every run.
- **A listener:** no person listened; the continuity analysis is what stands for listening, and it is sample-exact for gaps and jumps.

### The audio leak (an incident, not an issue)

At the start of Stage 1, one 4-second check of `mpv` with `PIPEWIRE_PROPS` routing linked the stream to the default output as well as to the test sink. So about 4 seconds of a test file's sound may have played on the laptop's speakers while the developer was using it. The route was abandoned at once (its sink removed, checked) for the private graph, which nothing else can reach.

## Stage 2: B-161, B-168, the native-window fallback

### B-168: KWin's maximise never reached the content (Physical, off-screen, nested KWin 6.6.7)

**Reproduction:**
- **Setting:** a nested KWin 6.6.7 on Wayland (`kwin_wayland --virtual --xwayland`), with Reflux through its XWayland, as on Plasma.
- **Reflux:** maximising gave B-168's exact symptom: KWin's frame filled the 1920 × 1200 output, and the content stayed at 1350 × 830 with insets 25/5/5/5.
- **A plain Java `Frame`** ([B168.java](../../../../verification/rc-1-part-6-linux/b168/B168.java)), with no Reflux code, did the same:
  - Java reported `STATE 6` (maximised), and the frame and its child stayed at the old size;
  - the toolkit's own log said `reparented=false, visible=true, WM=8` and "visible but not reparented, skipping" ([log](../../../../verification/rc-1-part-6-linux/b168/plain-awt-default-toolkit-log.txt)).

**Cause (in the JDK, not KWin or Reflux):**
- Java's X11 toolkit identifies KWin by name (window-manager id 8) and assumes it reparents every window into a frame of its own.
- Until a window is reparented, `XDecoratedPeer.handleConfigureNotifyEvent` drops every size the window manager sends.
- KWin on Wayland manages XWayland's windows **without** reparenting them, so the moment never comes: every resize by KWin is dropped.
- The same assumption makes Java guess the frame's insets (25/5/5/5) instead of reading KWin's (`_NET_FRAME_EXTENTS`, top 36). That is the likely source of B-167's strip.
- **Not compositor-specific blame:**
  - GNOME's XWayland window manager reparents, so GNOME is unaffected (as Part 5 saw).
  - KWin on X11 also reparents.

**The fix:** `LinuxWindowManager.kt`, `followKWinResizes()`, called once from `runReflux` before the first window.
- **What it does:** sets the toolkit's switch for non-reparenting window managers, which `_JAVA_AWT_WM_NONREPARENTING` also sets.
- **When:** only on a Wayland session, with Java's X11 toolkit, with KWin as the window manager, and when the user has not set the variable.
- **With it:** the same plain `Frame` went to 1920 × 1200 (content 1920 × 1164, insets top 36, KWin's own) and back to 1350 × 830 ([log](../../../../verification/rc-1-part-6-linux/b168/plain-awt-nonreparenting.txt)).
- **To turn it off:** `REFLUX_KWIN_RESIZES=0`.
- **Not a workaround:** it is not a delay or forced sizes. Java is told the truth about the window manager, and its own resize path then works.

**Tests:**
- **`KWinResizeTest` (unit):** the decision for KWin on Wayland, other window managers, KWin on X11, the user's own setting, and other systems.
- **`KWinMaximiseWindowTest` (window test, KWin on Wayland only):**
  - three maximise and restore cycles, each checking the **content pane** against the window less its insets, not only the frame;
  - then a resize by the window manager (`wmctrl`) to 1500 × 900, with the content following.

| Run (nested KWin, physical laptop) | Result |
| --- | --- |
| K1, with the fix | Passed (1 cycle; the unit test 5 of 5) |
| K2, `REFLUX_KWIN_RESIZES=0` (the fix off) | **Failed with B-168's symptom**: "window 1360x860, insets 25/5/5/5, content 1350x830, work area 1920x1200" |
| K3, with the fix again | Passed |
| The full window suite on KWin, with the extended test (3 cycles and a WM resize) | **180 tests, 0 failed, 19 skipped** (without `PlayerChromeResizeTest`, section 3.7) |

**Not tested:**
- KDE Plasma 6.8.4 (Part 5's VM), and any physical KDE installation;
- a scaled KDE desktop;
- moving between screens under KWin (the nested KWin has one output).

### B-161: dropped frames in full screen on the 4K HDMI screen (Physical, on screen)

**The idle-gated plan** (four runs, one variable apart, each only after 10 minutes without input) never started: the screen was not idle long enough before the B-159 incident. After the developer authorised control of the desktop, B-161's own condition was run directly.

**The condition:** C2's film (H.264 1080p 23.976, local), full screen on the HDMI screen (4096 × 2304 at 143.85 Hz, driven by NVIDIA), Intel drawing, `vaapi-copy`, 5 minutes per run as in Part 3's diagnostic. B-159's fix was the one variable, off and on, alternating ([evidence](../../../../verification/rc-1-part-6-linux/b161/)).

| Run | B-159's fix | Drops in the first minute | After it (4 min) | Longest gap after it |
| --- | --- | --- | --- | --- |
| Part 3's C2, same span | (before) | — | **60** | 83 ms |
| Part 3's diagnostic, `opengl-pbo=no` | (before) | — | **89** | 147 ms |
| 1 | off | 5 | 0 | 83 ms |
| 1 | on | 5 | 0 | 84 ms |
| 2 | on | 8 | 0 | 83 ms |
| 2 | off | 5 | 4 | 83 ms |

**Reading:**
- **Not reproduced**, with or without B-159's fix: draws stayed at the film's rate (239 to 241 per 10 s), the decoder dropped nothing, sound and picture stayed in step.
- **B-159's two 10-minute holds** on the same screen, with other films, agree: 7 and 0 drops after the first 20 s.
- **What changed since Part 3:** NVIDIA's libraries were updated to 595.112, while the running kernel module is still Part 3's 595.99.02 until a reboot. Whether that is why is not established.

**Disposition:** VERIFIED NON-REPRODUCTION in its exact condition; not fixed.

### The native-window fallback (Physical, off-screen, nested GNOME)

With `REFLUX_NATIVE_VIDEO_WINDOW=1` (mpv's own window, CachyOS GNOME's open item from Part 5), in the nested GNOME:
- `EmbeddedPlaybackTest` and `MiniPlayerWindowTest` **passed**;
- `IntegratedContextReplacementTest` skipped itself: with mpv's own window there is no integrated picture to replace.

**Not tested:** the fallback on CachyOS GNOME itself (no VM), and on a real screen.

## Stage 3: remaining gaps

### M11 and M15 (Physical, no display; throwaway Jellyfin 12.4 on 127.0.0.1)

- **The server:** downloaded from Jellyfin's own repository. Its archive's SHA-256 is recorded, but no published checksum was found to check it against, so it identifies the file without proving its authenticity. The archive and binary were inspected before it ran. It ran unprivileged and bound to 127.0.0.1 only. Its data, configuration, cache and logs were in a disposable folder, and its library was symbolic links to test media ([environments](../../../../verification/rc-1-part-6-linux/env/ENVIRONMENTS.md)).
- **The engine's live tests** (`JellyfinLiveTest`, `LiveJellyfinTest`, `DesktopOfflineTest`, `JellyfinTrickplayLiveTest`): 10 tests, 9 passed. `JellyfinTrickplayLiveTest` failed its precondition: the server had not yet made trickplay images.
- **After the server's trickplay task finished** (1,318 s), that test passed: 1 of 1 ([run](../../../../verification/rc-1-part-6-linux/stage3/M11-trickplay/)).

### Plex (Blocked)

There is no Plex account or token. Plex Media Server listens on every interface and announces itself on the network, so it cannot be confined to 127.0.0.1 as the developer's isolation rules require. `PlexConnector`'s unit tests run in CI.

### Scaling and pointer targets (Physical, on screen)

**The first attempt was invalid.** It ran in a nested 4K GNOME, but the harness never found that display: every test failed before it reached Reflux ([earlier runs](../../../../verification/rc-1-part-6-linux/stage3/EARLIER-RUNS.md)). It was repeated on the developer's session:
- **Display:** the real session, the window on the HDMI screen.
- **Scale:** forced with `REFLUX_SCALE`, read back from Reflux's log ("The desktop's scale is applied by Reflux: x1.25 …"); at 1.0 Reflux applies nothing over the toolkit and logs nothing.
- **Tests:**
  - `BrowsingWindowTest.theMouseBrowsesTheRealWindow`: pointer targets, hover and click on the real window;
  - `aControllerBrowsesTheRealWindow`: focus and keys;
  - `EmbeddedPlaybackTest.playsInsideTheWindowAndAnswersToTheMouse`: the player's controls under the pointer.

| Scale | Tests | Failed |
| --- | --- | --- |
| 1.0 | 3 | 0 |
| 1.25 | 3 | 0 |
| 1.5 | 3 | 0 |
| 2.0 | 3 | 0 |

[Runs](../../../../verification/rc-1-part-6-linux/stage3/). **Not tested:** small screens (no VM at 1280 × 800) and dialogs at each scale.

### VM suspend and resume (Blocked)

No VM could run, and suspending the physical host is outside Part 6's authority.

### The package and desktop integration (Physical, on screen; payload only)

The qualification `.deb` was rebuilt with B-159's fix (SHA-256 `d9f7355e…`, `1.0.0-rc.1` for this check only) and checked ([evidence](../../../../verification/rc-1-part-6-linux/pkg/)).

**Static checks:**
- **Version and dependencies:** `1.0.0~rc.1`, which sorts after `0.9.0~beta.3`; `Depends` includes `libmpv2`.
- **The menu entry:** `desktop-file-validate` clean.
- **Lintian:** exactly the tags RELEASE.md accepts, the same counts as the build before the fix.
- **Maintainer scripts:** identical; `desktop/app/packaging/` unchanged.

**Launches on screen from the payload,** one throwaway home, in order:
1. Beta 3's payload;
2. this build over Beta 3's data;
3. this build again.

Each opened its window (class `reflux`, title "Reflux") within 3 s, and each process ended within 2 s of its window closing. No process was left.

**Not done:** `dpkg` itself (install, upgrade, removal, purge, reinstall), which needs root, a VM or a container. Part 5 ran it in the Ubuntu QA VM.

### Window-test limitations from Part 5

- **`FirstRunTest` under GTK's chooser: a harness defect, fixed.** Java's GTK look ignores a folder set in code. A person types or picks the folder and presses Open, and that works, so the harness now does the same. Passed on GNOME and KWin.
- **`PlayerChromeResizeTest`: the environment.** Its real pointer (XTest) asks the desktop for permission (GNOME prompts; under KWin the call blocks). Not a product defect. It stays as it is, excluded only where it cannot run.
- **`BrowsingWindowTest` and `OfflineWindowTest` at 1280 × 800:** not re-run (no VM).

## Stage 4: regression

**Code changes in Part 6:**
- B-159's filter;
- B-168's toolkit switch;
- three diagnostic variables, inert unless set;
- test harnesses.

None touches shared code, Android or Windows. B-159's filter applies only to Linux's integrated renderer when Intel draws. B-168's switch applies only on a Wayland session with KWin.

| Check | Where | Result |
| --- | --- | --- |
| `LinuxGlVideoTest`, `KWinResizeTest` | No display | 10 and 5, 0 failed |
| Full window suite | Nested GNOME, nested KWin (physical, off-screen) | 181 (1 failed, since fixed) and 180 (0 failed) |
| Pointer-driven tests at four scales | Physical, on screen | 12, 0 failed |
| B-159 captures, with and without the fix | Physical, on screen | 0 of 70 with the fix |
| H.264 and HEVC at 2160p, with and without the fix | Physical, on screen | About a third of a core more; see the [report, section 9](PART-6-QUALIFICATION-REPORT.md#9-physical-playback-evidence) |
| `:desktop:app:check` (unit tests, detekt, third-party notices) | No display | 183 tests, 0 failed, 33 skipped (window tests need a display) |
| Hosted CI | GitHub Actions | CI 48609387653: 19 jobs, all passed; release rehearsal 48609387870: passed (3 jobs, and the 3 that run only for a tag or a candidate skipped), on `a604cb2` |

**Intermittents:** none was seen in Part 6's suites. The one failure, `FirstRunTest`, was deterministic and was a harness defect.

**Beta 3:**
- **Its payload** launched first in the package check.
- **B-159 and B-168 were in Beta 3 as well:** B-159 since the integrated renderer, B-168 by Part 5's own finding.
- Nothing measured here is worse than Beta 3 except processor time with B-159's fix.

## Stage 5: dispositions and verdict

In the [qualification report](PART-6-QUALIFICATION-REPORT.md): **PASS WITH DOCUMENTED LIMITATIONS**.

The first verdict, FAIL because of B-159, was superseded the same day, once B-159 was reproduced, fixed and verified on screen (DECISIONS.md, 2026-12-10).

## Stage 6: documentation, commit and CI

- **Documents updated:** the bug tracker, VERIFICATION.md, DECISIONS.md, the roadmap, RC 1's plan, the changelog and CLAUDE.md.
- **Commit and CI:** `a604cb2`, pushed to `origin/rc-1`; CI 48609387653: 19 jobs, all passed; release rehearsal 48609387870: passed (3 jobs, and the 3 that run only for a tag or a candidate skipped), on `a604cb2`.
- **Nothing published:** no tag, release, store upload or website deployment; Part 7 not started.

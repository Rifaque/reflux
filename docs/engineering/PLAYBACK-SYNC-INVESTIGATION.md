# Playback slowing down and sound running ahead (B-139): investigation

RC 1 Part 2, Phase Two. The issue is [B-139](../BETA-BUG-TRACKER.md#b-139); this is its working record: what was reported, what was read, how Reflux plays on each platform, the media and the method, the measurements, and what they do and do not show. Every result names the environment it ran in; nothing from a VM, a container or an emulator is a physical result.

## 1. The report

> "When you start playing a video, as you go further in the video, the FPS starts getting lower and the audio starts playing ahead of the video."

Reported on Linux. The tester's distribution, desktop, GPU, driver and files are not known, nor whether the files were local or from a server. Whether other platforms are affected is not known.

The words fit more than one failure, which the measurements have to tell apart:

1. the picture is decoded or presented at a falling rate (frames dropped or shown late), while the sound plays on at its own rate, so the sound gets ahead;
2. the A/V offset itself grows (a clock drifting), whether or not frames are lost;
3. something that accumulates over time (memory, work per frame, a growing scene) makes each frame cost more;
4. the file's own timestamps.

## 2. How Reflux plays, per platform

| Platform | Engine | Where the picture is drawn | Who paces frames |
| --- | --- | --- | --- |
| Linux (integrated renderer, `linux-mpv-gl-integrated`) | libmpv (the system's, 0.37 on Ubuntu 24.04, 0.41 on 26.04) | libmpv's render API into a texture in Skiko's OpenGL context; Compose draws it as the bottom of the window's scene (`LinuxGlVideo`) | libmpv decides when a frame is due (`video-sync=audio`, the default); the frame reaches the screen only when Compose next draws the whole window. `MPV_RENDER_PARAM_BLOCK_FOR_TARGET_TIME` is 0, and `mpv_render_context_report_swap` is called right after rendering, not at the window's buffer swap |
| Linux (fallback, `REFLUX_NATIVE_VIDEO_WINDOW` or when the integrated one cannot start) | libmpv | its own X11 child window (`vo=gpu-next,gpu,xv,x11`) | libmpv, against its own swaps |
| Windows | libmpv 0.42 (bundled) | its own child window (`vo=gpu-next,gpu`) | libmpv, against its own swaps |
| Android phone, tablet, Android TV, Fire TV | Media3 1.11.1 `ExoPlayer` (MediaCodec, `DefaultAudioSink`) | a `SurfaceView` | MediaCodec releases each frame to the surface at its time on the audio sink's clock; Compose does not draw the picture |

The integrated Linux renderer is the one path where every video frame waits for Reflux's own drawing. That makes it the first place to look for a fall in frame rate seen on Linux only, but it is a suspicion to measure, not a finding.

Hardware decoding: Linux integrated, `vaapi-copy,auto-copy-safe` on Mesa (Intel, AMD), `auto-safe` on NVIDIA, on the GPU that draws (`DesktopPlatform.renderedHwdec`, `drawingNode`); elsewhere `hwdec=auto-safe`. Audio: Linux `ao=pipewire,pulse,alsa` (B-108), with `audio-fallback-to-null`.

## 3. Research

Read for failure patterns and ways to measure, not for settings to copy.

**libmpv's render API** ([render.h](https://github.com/mpv-player/mpv/blob/master/include/mpv/render.h), [vo_libmpv.c](https://github.com/mpv-player/mpv/blob/master/video/out/vo_libmpv.c)):

- `MPV_RENDER_PARAM_BLOCK_FOR_TARGET_TIME` defaults to 1: libmpv renders a little ahead and waits until the frame's display time. Turned off, the header warns of "A/V sync being slightly off". Reflux turns it off because it renders on the toolkit's drawing thread.
- `mpv_render_context_report_swap` is optional, "but can help the player to achieve better timing"; "If you use it inconsistently, expect bad video playback." Its timing code "expects that the user thread blocks on vsync (by either delaying the render call, or by making a call to mpv_render_context_report_swap() at vsync time)".
- In `vo_libmpv.c`, `flip_page` waits at most 200 ms for the client to take the frame. A frame not taken by then is counted as dropped (`vo_increment_drop_count`), and "mpv_render_context_render() not being called or stuck" is logged at verbose level. A client that draws late therefore loses frames while the sound plays on. That is the first of the failures in section 1.

**mpv issues:**

- [mpv #12615](https://github.com/mpv-player/mpv/issues/12615): A/V desync growing over hours with `--ao=wasapi` (Windows), the picture behind the sound. A Linux user reports none over about 12 hours with `--ao=pipewire --video-sync=audio`; the maintainer notes that PipeWire is a pull output and would not be affected the same way. Growth over hours, not minutes.
- [mpv #8839](https://github.com/mpv-player/mpv/issues/8839): PipeWire making the vsync ratio unstable, with mistimed and dropped frames under `video-sync=display-resample`; `ao=pulse` was fine. Reflux does not use display-resample.
- [mpv #4300](https://github.com/mpv-player/mpv/issues/4300), [#12028](https://github.com/mpv-player/mpv/issues/12028): desync from frame-rate-changing filters and from speed changes with scaletempo2; neither applies at normal speed without filters.
- [skathi #10](https://github.com/argon-chat/skathi/issues/10): an embedding that called `report_swap` from its frame callback with display-resample played slow, with delayed frames; giving the render more room before the swap fixed it there. A different embedding; it shows that when `report_swap` is called matters to libmpv's timing.
- [seanime #965](https://github.com/5rahim/seanime/issues/965): an embedded libmpv stuttering, with "mpv_render_context_render() not being called or stuck" in its log; the log has no frame counters, so a quiet log does not prove no drops.
- The manual ([mpv(1)](https://mpv.io/manual/stable/)): `--video-sync=audio` (the default) keeps the picture to the sound by dropping or repeating frames; `display-*-desync` modes do not keep them in sync at all; the `avsync`, `total-avsync-change`, `frame-drop-count`, `decoder-frame-drop-count`, `vo-delayed-frame-count`, `mistimed-frame-count`, `estimated-vf-fps`, `display-fps`, `vsync-ratio` and `display-sync-active` properties are what the timing log reads.

**Android:** [androidx/media #696](https://github.com/androidx/media/issues/696) reports streams drifting by hundreds of milliseconds after several hours, attributed to the elapsed-time clock; a different use (several players at once, hours). [google/ExoPlayer #7294](https://github.com/google/ExoPlayer/issues/7294): constant drops where a TV's decoder was too slow, not a drift.

**Compose Desktop and Skiko:** no report of frame rate falling over time was found; reports of slow drawing on some Linux OpenGL drivers exist (Kotlin Slack, not bug reports), and Skiko limits drawing to the display's refresh rate.

**Linux in general** (VA-API, PipeWire, compositors): forum reports pair desync with hardware decoding and suggest `hwdec=no` as a first test ([Linux Mint forum](https://forums.linuxmint.com/viewtopic.php?t=408000)). These are diagnostics. No upstream fix matching this symptom was found.

None of these is evidence that Reflux has the same cause.

## 4. Diagnostics added

`REFLUX_PLAYBACK_TIMING` (commit `601508d`, `PlaybackTimingLog`): every 10 s while a film plays, and at its end, one line in the diagnostics log with the fields in section 3, the decoder, video and audio outputs and the audio rate, the integrated renderer's draws, rendered frames, libmpv's update callbacks, longest gap between draws and time in libmpv's render call (Linux), and the process's heap, resident memory and processor time. Off by default; nothing that names a file, a server or a title (`PlaybackTimingLogTest`, real libmpv on Windows 11).

For a comparison outside Reflux with the same libmpv: a small standalone client (Python, ctypes) that plays a file in libmpv's own window and prints the same properties. It is not committed; the command is in section 6.

## 5. Test media

Made with FFmpeg (2026-01-26 build, Windows) so the same files play everywhere. A white square flashes for the first 42 ms of every second and a 1 kHz tone sounds for the first 50 ms of every second, so the offset can also be checked by eye and ear. Hashes: section 7.

| File | Video | Audio | Length |
| --- | --- | --- | --- |
| `h264-1080p23976-aac48k-30min.mp4` | H.264 1920 × 1080, 23.976 fps CFR | AAC 48 kHz stereo | 30 min |
| `h264-1080p60-aac48k-10min.mp4` | H.264 1080p, 60 fps CFR | AAC 48 kHz | 10 min |
| `hevc-1080p24-eac3-44k-10min.mkv` | HEVC 8-bit 1080p, 24 fps | E-AC-3 44.1 kHz | 10 min |
| `h264-1080p30vfr-opus48k-10min.mkv` | H.264 1080p, 30 fps with every 7th frame removed (VFR) | Opus 48 kHz | 10 min |
| `hevc10-2160p23976-aac48k-5min.mp4` | HEVC 10-bit 3840 × 2160, 23.976 fps | AAC 48 kHz | 5 min |
| `av1-1080p23976-opus48k-5min.mkv` | AV1 1080p, 23.976 fps | Opus 48 kHz | 5 min |

Synthetic pictures are cheap to decode compared with films; they test the pipeline, not a decoder's limits.

## 6. Method

One variable at a time; the same file on each platform; at least 30 minutes for the long run.

- **Reflux:** launched with `REFLUX_PLAYBACK_TIMING=1`; the log's lines compared at the start, every 10 s, and at the end.
- **Standalone libmpv (Linux):** `python3 mpvsample.py FILE SECONDS 10 vo=gpu [hwdec=…] [ao=…]` in the same session, same libmpv.
- **Experiments:** hardware decoding on and off; the integrated renderer against the native video window (`REFLUX_NATIVE_VIDEO_WINDOW=1`); windowed and full screen; the frame rates and codecs above.

## 7. Measurements

### Environments

| | Ubuntu QA VM (`Reflux-QA-Ubuntu-26.04`) | Windows 11 development machine |
| --- | --- | --- |
| Kind | **VM** (VirtualBox 7.2) | **Physical** |
| System | Ubuntu 26.04, kernel 7.0.0-44, GNOME on Wayland, Reflux through XWayland | Windows 11 Home 10.0.26300 |
| Processor | 4 vCPU of an Intel Core Ultra 7 255HX, 8 GB | Intel Core Ultra 7 255HX (20 threads) |
| GPU | VMSVGA with 3D: OpenGL "VMware, Inc. SVGA3D" (LLVM), 128 MB video memory | Intel Graphics (driver 32.0.101.8860) and NVIDIA GeForce RTX 5060 Laptop GPU (32.0.16.2135); which one decoded was not recorded |
| Decoding | software only (no VA-API in the VM): `hwdec-current=no` | `d3d11va` |
| Display | 1280 × 800, rate not reported to libmpv under the render API | 143.9 Hz |
| Audio | PipeWire (`ao=pipewire`), 48 kHz, VirtualBox's emulated device | `wasapi`, 48 kHz |
| libmpv | 0.41.0 (Ubuntu's `libmpv2`) | 0.42 (bundled with Reflux) |
| Reflux | the `.deb` built from `601508d` plus `188f240`, installed with apt | (standalone client only) |
| Window | windowed, about 1213 × 731 | windowed, off-screen, 640 × 360 |

No physical Linux machine, Android device or Fire TV was available for this work.

### Media hashes (SHA-256)

| File | SHA-256 |
| --- | --- |
| `h264-1080p23976-aac48k-30min.mp4` | `f3e476a17f7d2c7673a0380827eb9e95b9970d9b39ff3ef85122dde04a04b3de` |
| `h264-1080p60-aac48k-10min.mp4` | `fb3fb4745a51f6abf95a0b0c477e06bbbac0039d23683e93a4fc3a3d537e0bbd` |
| `hevc-1080p24-eac3-44k-10min.mkv` | `9ac0feae77c9a69ca47f88ef4cb2b930a977855cf54fb684e2e442ba2adfdf6a` |
| `h264-1080p30vfr-opus48k-10min.mkv` | `3b0410ea07f7f933851b0e4357a2cd53143fcb8df79062c1bc5feff305bbf9b8` |
| `hevc10-2160p23976-aac48k-5min.mp4` | `d73134250857b34b825962d55af5f81a6e6e2cf3f135c32c995ef989e3dfc29f` |
| `av1-1080p23976-opus48k-5min.mkv` | `7f3a1c219d45db0620a55b771de432a021d4f9fdbccc8ac1ca84c88ce3ef7780` |

### Runs (2026-12-05)

| Run | Kind | Length played | Dropped (output / decoder / delayed) | A/V offset, largest | `total-avsync-change` | Other |
| --- | --- | --- | --- | --- | --- | --- |
| Reflux, integrated renderer, H.264 1080p 23.976, 30 min | VM | 1,795.6 s, to the end | 8 / 0 / 0 | 0.012 ms | −0.0417 s at 10 s, unchanged to the end | 43,150 frames rendered of 43,157; one draw per frame; all 8 drops in the first 6.5 min, none in the last 23; render 5.7 ms a frame in the first 5 min, 5.4 ms in the last 5; resident memory 805 MB at 20 s, 839 MB at the end; about 47 % of one processor |
| Reflux, integrated renderer, HEVC 10-bit 2160p 23.976, 5 min | VM | 298.8 s, to the end | 2 / 0 / 0 | 0.085 ms | unchanged | render about 10 ms a frame; resident memory 1,128 to 1,143 MB |
| Standalone libmpv, `vo=gpu`, H.264 1080p 23.976 | VM | 623 s | 0 / 0 / 0 | 0.008 ms | unchanged | |
| Standalone libmpv, `vo=gpu`, HEVC 10-bit 2160p | VM | 249 s in 300 s | 0 / 0 / 0 | 0.008 ms | unchanged | the whole playback, sound included, ran at 0.83 × (see below) |
| Standalone libmpv, `vo=gpu`, H.264 1080p 60 | VM | 305 s | 0 / 0 / 0 | 0.006 ms | unchanged | |
| Standalone libmpv 0.42, `vo=gpu-next`, `d3d11va`, H.264 1080p 23.976, 30 min | **Physical** (Windows) | 1,799.6 s at 1,800 s | 0 / 0 / 0 | 0.010 ms | −0.0204 s, unchanged | 72 s of processor time in all |

The raw logs (one line every 10 s, or 30 s on Windows) were kept outside the repository; the figures above are taken from them.

### What the runs show

- **No progressive degradation was reproduced.** Over 30 minutes in Reflux's integrated renderer the A/V offset stayed within 0.012 ms, libmpv's correction did not move after the first seconds, the frames rendered matched the film's, render time per frame and memory did not grow, and drops did not accumulate. The same held for 4K HEVC 10-bit, which the VM can only decode in software.
- **The integrated renderer loses frames when the window draws late, and only then.** Reflux dropped 8 frames in 30 minutes where libmpv's own window dropped none on the same file in the same VM. Each interval with a drop had a gap between the window's draws of 125 to 230 ms, against a median longest gap of 79 ms. libmpv counts a frame the client did not take within 200 ms as dropped (section 3). Late draws, not decoding, cost those frames. Here the loss is small and not cumulative; on a machine where the window's drawing is slow or often late, the same mechanism would drop frames while the sound plays on. That fits the first failure in section 1, but it is a mechanism, not a reproduction of the report.
- **In the VM, playback's speed follows the emulated audio device.** Position advanced against the VM's own clock at 1.02 to 1.06 × in some runs and 0.83 × in one, with the picture and the sound together (the offset stayed under 0.1 ms). With `video-sync=audio` the audio device sets the pace, and VirtualBox's emulated device is fed at the host's pace. On Windows the position matched the wall clock to 0.4 s in 30 minutes. This is the VM's, not a desync.
- **Windows (physical): no drops, no drift**, with the engine and options Reflux uses there.

### Found on the way

The timing log's first version reached for `java.management`, which the packaged runtime does not include: with the log on, Reflux ended as playback started. Found in the VM, fixed in `188f240` (processor time from `ProcessHandle`; a log that cannot start is recorded and left out). It never affected Reflux without `REFLUX_PLAYBACK_TIMING`.

## 8. Status

*As of 2026-12-05. What was found since: [section 10](#10-a-decoder-slower-than-the-film-beta-6-2026-12-28).*

**Open. Not reproduced; cause not confirmed; no playback change made.** No setting was changed: the measurements give no reason to change `video-sync`, decoding or the audio output, and the report's environment is unknown.

Ruled out in the environments measured: a clock drifting over time (A/V offset bounded, correction constant); a leak or growing work per frame in the integrated renderer (memory and render time flat over 30 minutes); the synthetic files' timestamps, CFR and VFR (no drift with any).

Not ruled out:

1. **Late window drawing in the integrated renderer** on the tester's machine, for example a slow OpenGL driver, a large or full-screen 4K window, or a compositor that holds Reflux's frames; measured here as a mechanism that drops frames.
2. **Copy-back hardware decoding** (`vaapi-copy` on Intel and AMD) at high bit rates or 4K: each frame is copied from the GPU to memory and uploaded again. Not measurable in the VM (no VA-API).
3. The tester's audio path (PipeWire, PulseAudio or ALSA, a Bluetooth device's latency) and their files.

**Evidence that would settle it**, from the tester's machine: the diagnostics log of one playback that shows the problem, started with `REFLUX_PLAYBACK_TIMING=1` (no file names or addresses are in it); the distribution, desktop and session type, GPU and driver; whether the film was local or from a server; whether it is full screen. Then the same file with `REFLUX_NATIVE_VIDEO_WINDOW=1` (libmpv's own window), which takes Reflux's drawing out of the picture's path. A physical Linux machine with Intel or AMD graphics can run the same matrix with VA-API.

Not run: Android phone and tablet, Android TV, and Fire TV (no device attached; the Fire TV's network address was not available; an emulator run needs a playback harness not written yet). Android's picture does not go through Reflux's drawing (section 2), so the integrated renderer's mechanism does not apply there; that is an architectural difference, not a measurement.

## 9. RC 1 completion pass (2026-12-05)

**Still open. No new evidence was available, and no playback change was made.** In this pass:

- **The tester's evidence:** no diagnostics log with `REFLUX_PLAYBACK_TIMING=1` and no system details have been received.
- **A physical Linux machine with VA-API:** none is available here. The Ubuntu QA VM has no VA-API and paces playback by VirtualBox's emulated audio device (section 7), so it cannot test the two open mechanisms (late drawing on a real GPU and compositor; copy-back decoding at high bit rates).
- **Android, Android TV and Fire TV:** no device was attached (`adb devices` listed none), and the Fire TV's address was not available.
- **No speculative change:** `video-sync`, the audio backend and hardware decoding are as they were. Section 8's list of what is ruled out, what is not, and the evidence that would settle it is unchanged.

B-139 is not closed; its release impact stays unknown until one of section 8's pieces of evidence exists.

## 10. A decoder slower than the film (Beta 6, 2026-12-28)

**The report's symptom reproduced, one cause found and put right.** Every machine measured before decoded faster than the film plays. Here libmpv was held to a few processor cores while it decoded in software: HEVC, 10 bit, 3840 × 2160, 60 frames a second, full of noise (about 100 Mbit/s), no picture or sound output. "Behind" is how far the picture is behind the sound at the end of 28 seconds; it grew all the time without the change.

| Where | Cores | Behind, before | Behind, after | Skipped before decoding |
| --- | --- | --- | --- | --- |
| Windows 11 (physical), Reflux's libmpv | 2 | 2.94 s, growing | 0.03 s | 126 |
| Windows 11 (physical), Reflux's libmpv | 1 | over 10 s, growing | 6.07 s, growing | 622 |
| WSL2 Ubuntu 24.04 (**VM**), its libmpv 0.37 | 2 | 2.98 s, growing | 0.12 s | 140 |
| WSL2 Ubuntu 24.04 (**VM**), its libmpv 0.37 | 3 | 0.00 s (0.29 s between) | 0.00 s | 20 |

- **Why:** libmpv's own choice (`framedrop=vo`) drops late frames after they are decoded. That saves nothing where decoding is what takes the time, so the picture shows fewer frames and falls ever further behind the sound: what the tester described.
- **The change:** `framedrop=decoder+vo`: frames that are already late are skipped before they are decoded, those that no other frame needs first.
- **Where decoding keeps up nothing changes:** the same file and a 24-frame one on all cores, in software and with `d3d11va-copy`: no frame dropped and no offset, before and after.
- **What it cannot do:** a computer that is slower than about half of what a film needs still falls behind (the second row).
- **Still not known:** whether this was the tester's case. A Linux computer whose graphics card does not decode the film, or whose distribution leaves the codec out of it, is where it would show. Android was not measured: its player drops late frames by its own rules.

## 11. What to ask the tester

Written on 2026-12-29; not sent, and not to be sent before section 12 is settled: question 5 now has an answer from the developer, and question 6 (Bluetooth) is the one that matters most. Beta 6 may already be right for them, so the first question is whether it is.

1. Does it still happen, and with which version (Settings, About Reflux)?
2. The computer: distribution, desktop, Wayland or X11, processor, graphics card and its driver, and the screen's refresh rate.
3. How Reflux was installed: `.deb`, archive, Reflux Setup or Flatpak.
4. One film that shows it: resolution, picture codec and bit depth, frame rate, sound codec, and whether it comes from a disk, a share or a server. Not its title.
5. After how many minutes it is noticed, and whether a jump or a pause puts it right.
6. The sound: loudspeakers, HDMI, USB or Bluetooth.
7. One playback of about ten minutes with Reflux started from a terminal: `REFLUX_PLAYBACK_TIMING=1 /opt/reflux/bin/Reflux` for the `.deb`, `REFLUX_PLAYBACK_TIMING=1 ~/.local/opt/reflux/bin/Reflux` where Reflux Setup installed it for one person. Right after it, before Reflux is closed, "Save a support report" (Settings, About Reflux): it holds the end of the log, with the timing lines, and no titles, paths or addresses.
8. The same film once with `REFLUX_NATIVE_VIDEO_WINDOW=1` as well: is it better, worse or the same?

**What the answers decide:** many frames skipped by the decoder is the cause found in section 10. Long gaps between draws point at late drawing. Neither, with a growing offset, points at the sound's way.

## 12. After a pause (Beta 6, 2026-12-29)

**The report, from the developer:** pause, and the picture stops at once while the sound goes on for less than half a second. Play, and the sound is ahead of the picture. Pause and Play again, and it is right. The device was not named.

### Android: reproduced

`SoundAfterPauseOnDeviceTest` compares the engine's clock, which the picture follows, with what the sound output says it has presented (`AudioTrack.getTimestamp`), after pauses of 50 ms to 4 s one after another, at no volume. Above zero the clock, and so the picture, is ahead of the sound. Milliseconds, the range over the six pauses of a run (all **physical**, media made for the test):

| Device and output | Sound | 0.25 to 0.5 s after Play | 1 to 2 s | 2 to 3 s |
| --- | --- | --- | --- | --- |
| Phone, Bluetooth headphones | AAC, mono | -217 to -156 | -106 to -43 | -12 to -5 |
| Tablet, its loudspeakers | AC-3, six channels | -21 to 195 | 1 to 86 | -1 to 3 |
| Tablet, its loudspeakers | Opus, stereo | -1 to 14 | -2 to 1 | -2 to 1 |
| Tablet, its loudspeakers (three runs) | AAC, mono | 1 to 14 | -2 to 2 | -2 to 2, once 177 |
| Fire TV Stick, HDMI | AAC, mono | -15 to 36 | -16 to 63 | -16 to 63 |

- **Which of the two is wrong:** on the tablet with AC-3 the output's own times lie on one straight line from 50 to 260 ms after Play onwards. The clock is what moves, by a tenth of the speed, until it meets them.
- **The one that stays:** on the Fire TV, after the first pause, the output's times moved by 65 ms about 0.2 s after Play. The clock had already taken over the earlier ones and stayed 63 ms off until the next pause, which put it right. That is the report's last sentence. The 177 ms on the tablet was seen once in three runs and has no trace.
- **Why, in Media3 1.11.1:** `AudioTrackPositionTracker` forgets on a pause what it had learnt. After Play it takes the output's head less a delay the system states, which is not the delay there is. `AudioTimestampPoller` then believes the first two times that agree to within a millisecond, and asks again only ten seconds later. A difference is closed by at most a tenth of the speed: 200 ms take two seconds.
- **The sound after the pause:** what the mixer and the headphones already hold is still played. That is the output's delay, and Bluetooth's is the longest. It is normal, and by itself it does not put the two apart.
- **Not shown:** the phone's own times were not traced against the wall clock: the headphones were in use. What the headphones add beyond what the system reports is not seen by this test. A film from a server was not measured apart; the fault is after the decoder, where both are the same.

### Desktop: not reproduced

A tone that rises evenly was played by libmpv, the output recorded, and the place in the film read from the tone and compared with libmpv's own. The zero is the offset before the first pause.

| Where | Pauses | Largest offset after Play |
| --- | --- | --- |
| WSL2 Ubuntu 24.04 (**VM**), PulseAudio, libmpv 0.37: FLAC, AAC, AC-3 | 54, of 0.1 to 5 s | 16 ms (readings that reached into the next pause left out) |
| The same, the output asked for 400 ms of delay | 16 | 11 ms |
| The same, 4K at 60 frames on two cores | 8 | 16 ms |
| Windows 11 (physical), WASAPI to a virtual output, Reflux's libmpv: FLAC, AC-3 | 21, of 0.1 to 1 s | 20 ms (up to 35 ms in the first quarter of a second) |
| The same, 4K at 60 frames | 4 | 15 ms (47 ms once, in the first quarter of a second) |

The Windows recording lost samples now and then; that was measured and taken out, and leaves about 10 ms of doubt. **Not measured:** Bluetooth on Windows (the headphones were in use), PipeWire, hardware decoding with a pause.

### Proposed, not made

Made on 2027-01-02, below. The proposal: a layer of Reflux's own over Android's sound output (Media3 lets an application give its own).

1. **Do not believe the output's times after Play until they are settled:** until several in a row lie on one line. Until then the output's last time from before the pause is handed on, which Media3 already treats as "not yet". No fixed wait.
2. **Begin from the delay that was measured before the pause,** head less presented, and not from the one the system states, so that there is little to close.

It is accepted when `SoundAfterPauseOnDeviceTest` stays within 60 ms from half a second after Play on the phone (Bluetooth and loudspeaker), the tablet and the Fire TV, and `SoundAndPictureOnDeviceTest` passes as before.

### Made (2027-01-02)

`PausedOutputs` in `SoundAfterPause.kt` does the two things above, for decoded sound. Sound that goes undecoded to a receiver keeps Media3's own way.

| Device and output | Runs | First quarter of a second | From a quarter of a second on |
| --- | --- | --- | --- |
| Fire TV Stick (**physical**), HDMI, AAC | 3, of six pauses each | -84 to 1 ms | -25 to -2 ms, in every pause |

**On the phone and the tablet it was not enough.** After a pause of 4 s with six-channel sound the tablet's count left out some 180 ms, or said that more had been presented than was given. The layer followed it. Clicks were played aloud and recorded with a microphone beside the tablet, and compared with the engine's clock:

| Tablet, AC-3, six channels | Before the 4 s pause | After it |
| --- | --- | --- |
| The layer as first made | -1 to 24 ms | the sound 152 to 163 ms ahead of the clock, to the end |
| The count not followed where it contradicts the delay before | -2 to 18 ms | -4 to 14 ms |

So the output's count was wrong and the delay before the pause right. Over Bluetooth, whose delay can change, the count is still followed.

Recorded again after the two changes for [B-391](../BETA-BUG-TRACKER.md#b-391), now click by click: twice with the final code, twice without the output's early start. With the final code every click in the middle of a stretch was within 26 ms of the clock, before and after each pause. Without the early start the sound came some 200 ms late for two clicks, about eight seconds into both runs, and was right again after the next pause; why was not in a log. A fifth recording, of the final code, showed shifts of 120 to 220 ms in a coarser reading that also counts clicks cut by a pause. It was deleted before it could be read click by click, and is not counted either way.

**The final code,** all **physical**, no volume, media made for the test, six pauses of 50 ms to 4 s in each run. The clock against the sound, milliseconds:

| Device and output | Sound | Runs | First quarter of a second | 0.5 to 3 s |
| --- | --- | --- | --- | --- |
| Phone, loudspeaker | AAC | 3 | -108 to -4 | -11 to 5 |
| Phone, loudspeaker | AAC, 4K film | 2 | -68 to -15 | -6 to 8 |
| Phone, Bluetooth | AAC | 3 | -17 to 4 | -11 to 1 |
| Phone, Bluetooth | AAC, 4K film | 2 | -4 to 12 | -5 to 8 |
| Tablet, loudspeakers | AAC | 3 | -63 to 6 | -5 to 2 |
| Tablet, loudspeakers | AAC, 4K film | 5 | -59 to 13 | -3 to 4 |
| Tablet, loudspeakers | AAC, 4K film | 2 | -31 to 16 | up to 172: see below |
| Tablet, loudspeakers | AC-3, six channels, against what the output has taken | 3 | -75 to 41 | -19 to 22 |
| Tablet, loudspeakers, at next to no volume | AAC, 4K film and AC-3 | 7 | not listed | within 23 ms |
| Fire TV Stick, HDMI | AAC | 3 | -74 to 13 | -17 to 6 |
| Fire TV Stick, HDMI | AAC, 4K film | 2 | -74 to 16 | -20 to 2 |
| Fire TV Stick, HDMI | AC-3, six channels | 3 | -48 to 9 | -22 to 27 |

- **The two runs at 172 ms, and a third with the AAC clip (177 ms):** the sound itself stood still for some 170 ms and the clock went on. The test played without any volume. After eight seconds of silence this tablet puts its loudspeaker to rest ("silencelowpower" in its log), and the output is held up while it does so. Of 14 runs whose logs were kept, it did so in one, the one that failed. Neither Reflux nor the pause is the cause; the 177 ms of 29 December is of the same size. The test now plays at next to no volume. A film that is wholly silent for that long may meet the same; Media3 looks at the output's times again after ten seconds at the latest.
- **AC-3 on the phone:** it has no decoder for it, so there is no sound to measure ([B-230](../BETA-BUG-TRACKER.md#b-230)).
- **Another output during a film:** the clock jumped some four seconds, with and without this layer. Corrected the same day: the same layer recognises it and the film goes back ([B-392](../BETA-BUG-TRACKER.md#b-392)).

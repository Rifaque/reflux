# Playback slowing down and sound running ahead (B-139): investigation

RC 1 Part 2, Phase Two. The issue is [B-139](../../../BETA-BUG-TRACKER.md#b-139); this is its working record: what was reported, what was read, how Reflux plays on each platform, the media and the method, the measurements, and what they do and do not show. Every result names the environment it ran in; nothing from a VM, a container or an emulator is a physical result.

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

Recorded as they are taken, below.

## 8. Status

Open. Not reproduced yet; no cause; no fix.

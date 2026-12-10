# B-159: the incident on the developer's screen, and the fix (RC 1 Part 6, 2026-12-10)

The evidence for [B-159](../../../BETA-BUG-TRACKER.md#b-159)'s reproduction, diagnosis, fix and verification. It is summarised in the [qualification report, section 9](../../../roadmap/releases/rc-1/part-6/PART-6-QUALIFICATION-REPORT.md#9-physical-playback-evidence).

**Where it ran:** the developer's laptop, on their real session (`:0`, GNOME 50 on Wayland, Reflux through XWayland). Reflux's window was on the HDMI screen (4096 × 2304 at 143.85 Hz, driven by NVIDIA), and Intel Arrow Lake drew it (Mesa 26.0.8). This was authorised by the developer for the incident. **Physical, on screen.** Sound went to the private PipeWire graph ([environments](../env/ENVIRONMENTS.md)).

## The incident

The developer tested the Part 6 build at about 20:35. The third thing they played was dashed over the whole picture.
- **Images:** the developer's screenshot, and the same process's window read twice while it was still open (paused at 298 s; resized at 126 s). They are [kept on the laptop](#images), not committed.
- [reflux-log-excerpt.txt](reflux-log-excerpt.txt): its renderer and playback lines, with paths and addresses removed. The play was an episode of a series (H.264 1280 × 544), streamed by direct play from the developer's Jellyfin, `vaapi-copy`, NV12, `opengl-pbo=yes`.

## How each run worked

**The runner:** [run-visible.sh](run-visible.sh) runs `IntegratedFrameCaptureTest` on the real session.
- **Each session** opens the film, seeks to a position and pauses. It reads the drawn frame back from Reflux's window (`session-NN.ppm`, not kept) and writes `report.txt`: the decoding path, the decoded and drawn formats, and `vf`, all read back from libmpv.
- **Warm-up:** with `REFLUX_CAPTURE_WARMUP` (files) or `REFLUX_CAPTURE_WARM_ITEMS` (library items), other films are played for 6 s each and closed before every session.
- **Profile mode** (`REFLUX_CAPTURE_PROFILE`, `REFLUX_CAPTURE_ITEM`): a copy of the test build's library, so items stream from the developer's Jellyfin as they did for the developer. The copy reads the profile's sealed sign-in without writing to it.

**Classifying a frame:** [classify.py](classify.py) compares each frame with a clean reference of the same frame (software decoding). A frame is corrupted if more than 500 pixels differ by more than 8 in a channel; clean frames of one build differ by at most 1. Its output is `classified.txt`.
- **`dashes.txt`:** Part 3's dash detector, kept for comparison with Parts 3 and 5. It also scores fine detail in the film (fences, wire, halftone), so its scores are not used on their own.
- **[dash-positions.py](dash-positions.py):** compared the dashes' positions across frames of the incident's process.

**Each folder:**
- `run.txt`: the run's settings and the screens;
- `report.txt`: as above;
- `renderer.txt`: the renderer line from Reflux's log, with `vf` when set;
- `timing.txt`: `REFLUX_PLAYBACK_TIMING`'s samples, where it was on;
- `capture.txt`: the harness's own lines.

## The runs

| Folder | What changed | Result |
| --- | --- | --- |
| V1, V6 | Nothing (the build as tested); V6 also saved each frame as decoded, before OpenGL (`decoded-sha256.txt`) | 6 of 10 corrupted each; V6's decoded frames all identical |
| V2, V3 | `INTEL_DEBUG=noccs`, `nofc` | 8 of 10 (smaller), 6 of 10 |
| V4, V7 | Software decoding (V7 without direct rendering) | 0 of 10 each |
| V5 | `opengl-pbo=no` | 5 of 10 |
| V8, V11 | Hardware decoding, then `vf=format=yuv420p10` | 0 of 10 each |
| V9, V10 | Software decoding converted to P010, to NV12 | 3 of 10, 7 of 10 |
| H0, H1, H2 | H.264 1080p: software reference; hardware without the filter; hardware with the filter's first form (8-bit was already right) | —, 5 of 10, 0 of 10 |
| F1 | 10-bit HEVC with the filter's first form | 10 of 20 (drawn `p010`: the first form failed) |
| F2 | 10-bit HEVC with the corrected filter | 0 of 20 |
| S0, S1 | 10-bit HEVC 2160p, synthetic: software reference; the fix | —, 0 of 10 |
| P0–P2 | The episode, streamed from the developer's server: software reference; fix off; fix on | —, 0 of 10, 0 of 10 |
| P3, P4 | The 10-bit HEVC film, streamed: software reference; fix on | —, 0 of 10 |
| **P5, P6** | **The episode after an H.264 film and a 10-bit HEVC film, the developer's order: fix off; fix on** | **10 of 10; 0 of 10** |
| E1, E2 | The episode and the 10-bit HEVC film, 10 minutes playing full screen on HDMI, the window read every 60 s | No corrupted read (each looked at) |
| T, T2–T4 | 60 s playing, fix on and off, H.264 2160p60 (four pairs) and 10-bit HEVC 2160p (one) | Processor time and drops: report, section 9 |
| B161-* | B-161's condition, fix off and on | [B-161](../../../BETA-BUG-TRACKER.md#b-161) |

## Images

The frames are of the developer's own films and episodes, so they are **not committed** (this repository is public). They are kept on the laptop, in the incident folder the developer named (`~/.cache/reflux-part6/runs/B-159-incident/images/`), as JPEGs:
- `owner-screenshot-20-35-reflux-window.jpg`: the developer's screenshot, cropped to Reflux's window.
- `window-20-41-paused-298s.jpg`, `window-20-43-resized-126s.jpg`: the incident's process, read from its window.
- `V1-session-01-corrupted.jpg`, `V1-session-02-clean.jpg`: two plays of one build, the same frame.
- `V6-decoded-01-same-play-as-corrupted-gl.jpg`: the clean decoded frame of a play whose drawn frame was corrupted.
- `V10-session-01-swdec-as-nv12-corrupted.jpg`: software-decoded frames, converted to NV12, corrupted too.
- `H1-session-01-h264-nv12-corrupted.jpg`, `H2-session-01-h264-fixed.jpg`: H.264 without and with the fix.
- `P5-session-01-episode-history-fix-off-corrupted.jpg`, `P6-session-01-episode-history-fixed.jpg`: the episode after the developer's two films, without and with the fix (the same frame).

The byte-level classification of every frame is committed (`classified.txt` in each folder).

**Research:** [RESEARCH.md](RESEARCH.md).

**Not kept:** the raw frames (`.ppm`, about 3 to 28 MB each). **Not committed:** the images above, and anything carrying the developer's paths, addresses or sign-in.

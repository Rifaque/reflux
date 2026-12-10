# B-159 evidence (RC 1 Part 5, Phase 1)

[B-159](../../../BETA-BUG-TRACKER.md#b-159). Environment for every item: `Reflux-QA-CachyOS` (**VM**: VirtualBox 7.2 on Hyper-V (NEM), VMSVGA with 3D acceleration, Mesa's SVGA3D driver, 4 vCPU, 6 GB; CachyOS, kernel 7.3.7-2-cachyos; 1280 × 800, scale 1; Reflux through XWayland). Source `rc-1` at `1b421f5` with the working tree's `IntegratedFrameCaptureTest.kt` (streaming and late-read modes). Times are 2026-12-09.

**What these plays can and cannot show.** The guest has no VA-API device (`vainfo`: none), so every play here was **software-decoded** (`hwdec-current=no`, `dec-format=yuv420p10`), although Reflux asked for `vaapi-copy,auto-copy-safe`. B-159 was seen with Intel's hardware decoder (`vaapi-copy`) on Arrow Lake graphics. A clean play here says nothing about that path.

## The film

`sintel-hevc10.mkv`: Sintel (Blender Foundation, CC BY 3.0, `https://download.blender.org/durian/movies/Sintel.2010.1080p.mkv`) re-encoded to HEVC Main 10 (`libx265`, `yuv420p10le`), 1920 × 818, 24 fps, 888 s, AC-3 audio, the original's subtitle tracks. SHA-256 `508427797c18b28e57524fa321e182df9d9e2d4ba36e83113f69d20a5ea97ca3`. Not committed.

## Method

`IntegratedFrameCaptureTest` in the logged-in session, one Reflux window per play: start the film, pause, seek exactly to the time given (`REFLUX_CAPTURE_AT_S`), wait 2.5 s, then read Reflux's frame texture (`glReadPixels`, `session-NN.ppm`) and Reflux's own X window (FFmpeg x11grab of that window only, `window-NN.ppm`). The same paused frame in every play, so plays are compared with each other: byte for byte (SHA-256) and against the median of all plays ([`cmp_plays.py`](cmp_plays.py): pixels more than 24 of 255 away from the median, grouped, dash-shaped groups counted). The automatic dash detector of Part 3 is not used for counting here: it flags the film's own rock edges. Frames are also looked at.

Each run's folder: `report.txt` (per play: time, `vo`, `hwdec-current`, formats, `opengl-pbo`), `compare-*.csv`, `SHA256SUMS-frames.txt`, Reflux's `diagnostics.log` (VDPAU and CUDA probe lines removed), and the frames named below as PNG. The raw frames (PPM, 2 MB each) are not committed; their hashes are.

## GNOME 51.2 (Wayland)

| Run | Source | Paused at | Plays | Result |
| --- | --- | --- | --- | --- |
| [`gnome-local-hevc10-at120`](gnome-local-hevc10-at120/) | local file | 120 s (a dark scene) | 20 | **20 of 20 byte-identical**, texture and window; no dash. [Frame](gnome-local-hevc10-at120/texture-play-01.png) looked at: clean |
| [`gnome-local-hevc10-at30`](gnome-local-hevc10-at30/) | local file | 30 s (bright snow) | 20 | **18 identical**, no dash; plays 10 and 17 **entirely black** ([texture](gnome-local-hevc10-at30/texture-play-10-black.png), [window](gnome-local-hevc10-at30/window-play-10-black.png): the player at 0:30, paused, controls drawn, picture black). [Frame](gnome-local-hevc10-at30/texture-play-01.png) looked at: clean |
| [`gnome-stream-hevc10-at30`](gnome-stream-hevc10-at30/) | streamed from a throwaway Jellyfin 12.4.0 server (Docker image `jellyfin/jellyfin:latest`, direct play of the same file, no transcode) | 30 s | 20 | **19 identical, and identical to the local plays' frame**; play 01 black ([window](gnome-stream-hevc10-at30/window-play-01-black.png)). [Frame](gnome-stream-hevc10-at30/texture-play-02.png) looked at: clean (the dark marks are the film's footprints and stones, the same in every play) |
| [`gnome-late-b1`](gnome-late-b1/) to [`b3`](gnome-late-b3/) | local file | 30 s, read again 8 s later | 30 | 29 identical at both reads; batch 1's play 08 black at both reads ([late read](gnome-late-b1/texture-play-08-late-still-black.png)). A fourth batch overlapped a VM stall and is not counted |

**Dashes:** none in any of the 90 GNOME plays (every play either the common frame, byte for byte, or entirely black).

**Black plays: B-166.** At 30 s, 4 of 70 plays read an entirely black picture that stayed black while paused. In those four plays, and only those, the renderer drew one frame fewer than libmpv announced (its release line in `diagnostics.log`; [`late-reads-and-render-counts.txt`](late-reads-and-render-counts.txt)). Filed as [B-166](../../../BETA-BUG-TRACKER.md#b-166): a different symptom from B-159 (the whole picture, not dashes), seen in software decoding.

## KDE Plasma 6.8.4 (Wayland), same VM

| Run | Source | Paused at | Plays | Result |
| --- | --- | --- | --- | --- |
| [`kde-local-at30-b1`](kde-local-at30-b1/), [`b2`](kde-local-at30-b2/) | local file | 30 s | 20 | **20 of 20 byte-identical**, texture and window; no dash. [Frame](kde-local-at30-b1/texture-play-01.png) looked at: clean |
| [`kde-stream-at30-b1`](kde-stream-at30-b1/), [`b3`](kde-stream-at30-b3/) | streamed (the same server) | 30 s | 20 | 13 identical (and identical to the local frame); **7 black** ([texture](kde-stream-at30-b1/texture-play-02-black.png), [window](kde-stream-at30-b1/window-play-02-black.png)): B-166. Batch 2 overlapped a VM stall and is not counted |
| [`kde-stream-drops-b1`](kde-stream-drops-b1/), [`b2`](kde-stream-drops-b2/) | streamed | 30 s | 20 | as above, with libmpv's `frame-drop-count` read before the seek and at the read (in `report.txt`): 8 black; every play from the second on with a drop after the seek is black, every one without is right |
| [`kde-stream-fixed-b1`](kde-stream-fixed-b1/), [`b2`](kde-stream-fixed-b2/) | streamed | 30 s | 20 | **with B-166's fix**: **20 of 20 right**, frames drawn equal to libmpv's updates in every play; batch 2's play 09 had a drop after the seek and is right ([texture](kde-stream-fixed-b2/texture-play-09-drop-but-drawn.png), [window](kde-stream-fixed-b2/window-play-09-drop-but-drawn.png)) |

[`late-reads-and-render-counts.txt`](late-reads-and-render-counts.txt) lists every play's frames drawn and libmpv updates, its drop counts and its frame hash.

**Dashes:** none in any of the 80 KDE plays either.

## Reading

170 plays of a 10-bit HEVC film in the VM, local and streamed, under GNOME and KDE, all software-decoded: no dash in any. Streaming changes nothing in the decoded picture in this path (software decoding, one paused frame): the frame textures of streamed and local plays are byte-identical. The window grabs differ between the two only because the player shows the film's title ("Capture, 2020" locally, "Sintel, 2010" streamed) over the picture. The one defect found, the black picture after a paused seek, is B-166, a different symptom, now fixed. **B-159 is not reproduced in the VM**, and the VM cannot reach its conditions: Intel's hardware decoder (`vaapi-copy`) on Arrow Lake graphics. That is a hardware limitation, not evidence of a fix.

## Limits of this method

- One paused frame per play, at a fixed time; nothing is read while the film plays, and the first play after start-up is not singled out.
- Software decoding only, with `opengl-pbo=yes` (the mitigation of `641935e`) in every play; Part 3 had already found software decoding clean on the physical laptop. There is no `opengl-pbo=no` control and no positive control showing the comparison would catch a dash here.
- The comparison is against the other plays: a mark common to every play would not stand out (each frame was also looked at). At 120 s the scene is dark (mean luma about 22), below the comparison's threshold of 24 for a black mark. The window is 1280 × 800, so the film is drawn smaller than its 1920 × 818.
- Black plays defeat `cmp_plays.py`'s shape count (it skips grouping above 200,000 differing pixels); the evidence for them is the frame hash.
- The build is `1b421f5` with the working tree's changes; the `kde-stream-fixed-*` plays include B-166's change to `LinuxGlVideo.draw`, so they are counted apart from the 150 before it.
- In `kde-stream-fixed-b2`, the window grabs of plays 09 and 10 differ from the other 18 while their textures are identical: the player's controls over the picture, not the picture.

## B-166 after the fix, GNOME

2026-12-10, GNOME 51.2, the same VM and film; the build is `1b421f5` with the working tree's B-166 fix (`shouldRender`) and its flag cleared when a playback ends, and the capture test's new `REFLUX_CAPTURE_STALL_MS` mode, which holds the event thread right after the seek so that libmpv lets the frame go unrendered on purpose. Every play reads the picture 2.5 s after the seek and again 8 s later (`REFLUX_CAPTURE_LATE_S=8`).

| Run | Source | At | Plays | Drop after the seek | Result |
| --- | --- | --- | --- | --- | --- |
| [`gnome-fixed-local-b2`](gnome-fixed-local-b2/), [`b3`](gnome-fixed-local-b3/), [`b4`](gnome-fixed-local-b4/) | local | 30 s | 30 | 2 | 30 of 30 `98fd0e79cd`, at both reads |
| [`gnome-fixed-stream-b1`](gnome-fixed-stream-b1/), [`b2`](gnome-fixed-stream-b2/) | streamed (the same Jellyfin server) | 30 s | 20 | 5 | 20 of 20 `98fd0e79cd`, at both reads |
| [`gnome-fixed-stall-b3`](gnome-fixed-stall-b3/) | local, event thread held 1.5 s after the seek | 30 s | 10 | 9 (2 or 3 frames each) | 10 of 10 `98fd0e79cd`, at both reads ([texture](gnome-fixed-stall-b3/texture-play-02-forced-drop-drawn.png), [window](gnome-fixed-stall-b3/window-play-02-forced-drop-drawn.png), play 02: 0 → 3 dropped, looked at: right) |
| [`gnome-fixed-at120-b1`](gnome-fixed-at120-b1/) | local | 120 s | 10 | 5 | 10 of 10 `ed70864f36`, at both reads |

**70 of 70 right**, 21 of them with libmpv's drop after the seek, the case that was black before the fix. No window grab was black (each grab's mean level equal across the plays of a run). Frames drawn equal updates in every play without a forced stall; in the forced plays libmpv announced one or two frames more than were drawn, the frames it dropped. `report.txt` in each run holds `frame-drop-count` before the seek → at the read. Not counted: `DISCARDED-gnome-fixed-local-b1`, `DISCARDED-gnome-fixed-stall-b1` and `b2` (each overlapped a VM stall).

## Runs not counted

Runs that overlapped a VM stall (VirtualBox's log: "Guest seems to be unresponsive"; the host was short of memory while another VM's snapshot was being written) were renamed `STALLED-*` or `DISCARDED-*` in the guest and are not used. Every counted run was checked against VirtualBox's log.

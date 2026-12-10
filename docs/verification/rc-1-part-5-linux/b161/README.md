# B-161: full screen against windowed, in the CachyOS VM

**What B-161 is.** On the physical laptop, Reflux dropped about one frame in 90 in full screen on a 4K HDMI screen. That screen is driven by the NVIDIA GPU at 143.85 Hz while Intel renders. Windowed, there were none. See the [tracker entry](../../../BETA-BUG-TRACKER.md#b-161). A VirtualBox guest has neither GPU, nor that screen, nor its refresh rate, so it cannot reach B-161's conditions.

**What was planned.** The protocol ran in `Reflux-QA-CachyOS`, GNOME 51.2 on Wayland, VMSVGA:

- Windowed and full screen, at 1280 × 800 and 4096 × 2160. The VM offers no 4096 × 2304 mode; 4096 × 2160 at 60.000 Hz was the closest.
- Three 10-minute runs per cell, in random order (seed 161).
- The film was *Sintel*, re-encoded to HEVC Main 10, 1920 × 818 at 24 fps, software-decoded.
- Reflux logged its timing (`REFLUX_PLAYBACK_TIMING=1`).
- The host had to have at least 6 GB free and CPU under 20 %, with one VM running.

**What ran.** One run counts: [`full-1280-run1`](full-1280-run1/).

- **Conditions:**
  - full screen, 1280 × 800 at 60.000 Hz (`gdctl`);
  - 2026-12-10, 03:27:05 to 03:37:36 IST;
  - host 9.1 GB free, CPU 26 %, above the protocol's 20 %. The Ubuntu VM's live snapshot was still being written.
  - Neither a stall nor a clock catch-up in VirtualBox's log over the run ([`../env/`](../env/)).
- **Result:**
  - `dropped(vo)` 9 over the run, 1 after the first minute (1.1 per 10 minutes);
  - decoder drops 0;
  - A/V offset at most 0.1 ms;
  - longest gap between draws after the first minute 172 ms;
  - `video-sync=audio`, `hwdec=no`, `vo=libmpv`.

**What didn't run.** The second run, windowed at 4096 × 2160 from 03:37, did not finish. The guest stopped and its clock ran behind for hours: VirtualBox's log shows stalls at 04:50 to 06:33 VM time. The batch was stopped at 10:30 and the run is not counted. The other ten runs never started.

**Why the protocol was not completed.** The guests' clocks fall behind by a minute at a time, every few minutes, even with one VM running on a quiet host ([`../env/README.md`](../env/README.md)). VirtualBox runs here through Hyper-V, not VT-x. A count of frames dropped against the display is measured against that clock, so in this environment it is not a qualification of frame pacing. The one clean run is a single observation: one VM-side full-screen run at 1280 × 800 with about one drop in ten minutes.

**Disposition.** Hardware-specific, not testable, for B-161 itself (the NVIDIA-driven 4K HDMI screen). The VM's frame-pacing comparison is blocked by the environment (VirtualBox's timing under Hyper-V). Nothing here shows B-161 is gone.

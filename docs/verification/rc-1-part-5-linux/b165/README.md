# B-165: sound in the CachyOS VM, the controlled comparison (2026-12-10)

**Environment:** `Reflux-QA-CachyOS` (**VM**: VirtualBox 7.2 through Hyper-V, emulated AC'97, PipeWire), KDE Plasma on Wayland. It was the only VM running. VirtualBox's audio output was **off** throughout: the guest's sound server and device run as normal, but nothing reaches the host's speakers. Build: `rc-1` at `1b421f5` with Phase 1's changes, integrated renderer, software decoding.

**Method:** `b165.sh` (in the guest), three rounds. Each round plays three things in a rotating order:
- a 60 s test tone (`ffmpeg -f pulse`);
- standalone `mpv` with Reflux's settings on the same file;
- Reflux playing the same file.

Before and after each item it reads PipeWire's error count (xruns) for the output device, and samples it every 3 s (`r<N>-<item>.samples`).

**Attempts:**
- **Attempt 1** stopped in its first round. That was a bug in the script, fixed before attempt 2. Its condition log also records three clock catch-ups, so it would not have counted anyway ([attempt-1-conditions.txt](attempt-1-conditions.txt)).
- **Attempt 2** is the one that counts ([attempt-2-conditions.txt](attempt-2-conditions.txt)):
  - Host CPU was 13 to 18 %, with 8.8 to 10.3 GB free.
  - VirtualBox logged **no stall and no clock catch-up** from start to end, 11:20:58 to 11:31:49 IST.

**Results** ([attempt-2-rounds.txt](attempt-2-rounds.txt)):

| Round | Test tone | `mpv` alone | Reflux |
| --- | --- | --- | --- |
| 1 (Reflux's first play since login) | 0 | 1 | **118**, rising steadily at about 2 a second through the whole play, from the moment sound started ([r1-refl.samples](r1-refl.samples)) |
| 2 | 0 | 0 | 7: 3 at the start, 3 more about 40 s in |
| 3 | 0 | 0 | 3 |

**What this shows:**
- The dropouts are **reproduced under controlled conditions** with no VM stall. Reflux causes them; the test tone and `mpv` with the same settings on the same file don't.
- They are worst on Reflux's first play after login and much smaller on later plays. That matches yesterday's loaded runs (61 in the first play, then 1 to 4).

**Not established:**
- The cause. Candidates are the Java process's own start-up work starving the sound thread, something done once per session, and the guest's emulated sound device. Testing them is development work, not qualification.
- Whether a physical Linux machine shows it. Part 3's physical laptop played sound with no reported problem, but nobody counted xruns there.

No buffering or timing setting was changed.

**Disposition:** reproduced in the VM, cause not established, not fixed. Open, for the developer's decision for RC 1.

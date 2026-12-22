# RC 1 Part 6: Linux evidence

The evidence behind [RC1-REHEARSAL.md](../../history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation) and the [qualification report](../../history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation).

**Where it ran:** the developer's physical laptop.
- **Until the B-159 incident, off-screen:** a nested GNOME or KWin on its Intel GPU, with sound to a private PipeWire graph ([environments](env/ENVIRONMENTS.md)).
- **From the incident on, on the developer's real session,** which they authorised: [b159-incident/](b159-incident/README.md), the `scale-onscreen-*` runs and the package's launches.

**Nothing here is from a VM.**

**What is left out:** raw media, sound recordings and frame dumps (`.ppm`, `.raw`), and anything carrying the developer's paths, addresses or credentials. Home folders appear as `~`; the throwaway server's password as `<throwaway>`.

| Folder | What |
| --- | --- |
| [env/](env/) | The laptop's inventory (`inventory-physical.txt`); how the nested desktops, the private sound graph and the throwaway Jellyfin server were made ([ENVIRONMENTS.md](env/ENVIRONMENTS.md)), with the server's download, checksum and version |
| [b159/](b159/) | Each batch's frame report (decoding path read back from libmpv, `opengl-pbo`, frame time), dash scores (Part 3's detector), frame hashes and run line; `batches.txt` summarises them; `frame-diff.py` compares two frames byte by byte |
| [b165/](b165/) | Each run's continuity analysis (`tools/qa/audio-continuity.py --play-gap-ms 500`), error counts from `pw-top`, load, run line and, for Reflux, the capture report and diagnostics excerpt; `run.sh` is the runner; `pwtop-errs.py` counts the highest `ERR` per node and ID |
| [b159-incident/](b159-incident/README.md) | B-159 on the developer's screen: the incident, the one-variable runs, the fix, its verification and cost |
| [b168/](b168/) | The plain-Java reproduction (`B168.java`, `run-case.sh`), its output without and with the toolkit's switch, the toolkit's own log, and the K1–K3 window-test summaries |
| [stage3/](stage3/) | Suites and checks of Stage 3, with their JUnit XML where kept (the four scales on screen; the trickplay test); [EARLIER-RUNS.md](stage3/EARLIER-RUNS.md) for the runs whose raw logs were lost when the laptop restarted |
| [pkg/](pkg/) | The qualification `.deb` with B-159's fix: static checks, lintian, its maintainer scripts and menu entry, and the payload's launches on screen (`check.sh`, `result.txt`) |

**Two notes on b165/:**
- **The first runs' `pwtop-errors.txt`:** made by a first version of the counter that compared each node *name*'s first and last sample. Recounted at the time per node ID (the current `pwtop-errs.py`), they agreed: each run had a single player node. The runs since were counted per ID.
- **Recordings:** they were 32-bit float, 48 kHz stereo, and are not kept.

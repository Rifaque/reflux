# RC 1, Part 6: Linux qualification and stabilisation

**Status:** executed 2026-12-10, under the developer's autonomous-execution brief for Part 6 (Stages 0 to 6). Results: [PART-6-RESULTS.md](PART-6-RESULTS.md); the verdict: [PART-6-QUALIFICATION-REPORT.md](PART-6-QUALIFICATION-REPORT.md); the starting point: [PART-6-BASELINE.md](PART-6-BASELINE.md). Evidence: [docs/verification/rc-1-part-6-linux/](../../../../verification/rc-1-part-6-linux/README.md).

Part 6 was added by the developer's decision of 2026-12-10 ([DECISIONS.md](../../../../decisions/DECISIONS.md#2026-12-10--rc-1-part-5-closed-part-6-linux-qualification-and-part-7-the-release)). It must be complete before Part 7 (the release) begins.

## Scope

The Linux issues Part 5 handed over ([closeout, section 7](../part-5/PART-5-CLOSEOUT.md#7-linux-handover-to-part-6)), each dispositioned on evidence:

- B-159: dashes in 10-bit HEVC with Intel hardware decoding (High).
- B-161: full-screen frame drops on the 4K HDMI screen driven by the other GPU (Medium).
- B-165: sound dropouts while Reflux plays (seen in the CachyOS VM).
- B-168: KDE Plasma's maximise never reaches Reflux's content.
- The limitations Part 5 carried:
  - the native-window fallback on CachyOS GNOME;
  - M11 and M15 on Ubuntu;
  - Plex playback;
  - pointer targets under scaling;
  - VM suspend;
  - the three window-test limitations.

Also in scope: any Linux issue found on the way. The full inventory is in the baseline.

**Not in scope:** anything of Part 7's. That covers the version change, the candidate, the tag, the pre-release, the stores, the website deployment and announcements. Nothing is published, tagged or submitted in Part 6.

## Stages

| Stage | What | Required result |
| --- | --- | --- |
| 0 | Inventory and baseline: repository, issues, environment, test media, tools | [PART-6-BASELINE.md](PART-6-BASELINE.md) |
| 1 | B-159 and B-165 on the physical laptop | Evidence, a cause where it can be shown, fixes where justified |
| 2 | B-161 and B-168; the native-window fallback | The same |
| 3 | The remaining gaps: Plex, server checks, scaling, suspend, packaging, desktop integration, test limitations | Each run, or blocked with its exact reason |
| 4 | Fixes consolidated; regression in every reachable environment | Test evidence |
| 5 | Every issue's disposition; the Linux verdict | [PART-6-QUALIFICATION-REPORT.md](PART-6-QUALIFICATION-REPORT.md) |
| 6 | Tracker, VERIFICATION.md, decisions, roadmap; commit, push, hosted CI | On `origin/rc-1` |

## Environments

| Environment | Kind | Notes |
| --- | --- | --- |
| The developer's laptop: Ubuntu 26.04.1 on the external SSD, GNOME 50.1 on Wayland | **Physical** | Intel Arrow Lake (Mesa 26.0.8, iHD 26.1.2), NVIDIA RTX 5060 Laptop GPU, a 3840 × 2400 panel and the 4096 × 2304 at 143.85 Hz HDMI screen. This is B-159's and B-161's original hardware. The developer was using it throughout, so runs that need no screen ran **off-screen**, in a nested headless GNOME on the same Intel GPU (below) |
| Nested headless GNOME on the laptop (`gnome-shell --headless --virtual-monitor 1920x1080`) | **Physical GPU, off-screen** | A private session bus, in-memory settings, its own Xwayland (`:2`). Mesa's iris on the Arrow Lake GPU, VA-API through iHD. It is not a display path: nothing is scanned out |
| Nested KWin 6.6.7 on the laptop (`kwin_wayland --virtual --xwayland`) | **Physical machine, virtual output** | Ubuntu's own packages unpacked into a private folder (no system change). It stands in for the CachyOS KDE VM |
| A private PipeWire 1.6.2 and WirePlumber on the laptop | **Physical CPU, virtual sink** | Every test process's sound goes to a null sink in this private graph, never to the developer's devices |
| `Reflux-QA-Ubuntu-26.04`, `Reflux-QA-CachyOS` | **VMs, not reachable** | They live on the laptop's own Windows installation (the internal NVMe). Windows isn't running, and rebooting is outside Part 6's authority |
| Hosted CI | Automated | `ci.yml` and `release.yml` on the push |

## Boundaries (from the brief)

- Never on the physical host: reboot, driver, kernel or desktop changes, system-wide audio changes, firmware or boot changes, sudo.
- Never touch the developer's Reflux profile or media.
- Never open disruptive windows on the developer's active desktop, and never take their audio devices. Runs that need the real screens wait until the developer has been away from the machine for 10 minutes, and stop at the first input.
- No VirtualBox snapshots.
- Nothing merged, tagged, released, uploaded, submitted or deployed. Commits and a push to `rc-1` are authorised.
- Sonnet-only subagents.

## Acceptance

The brief's status model for every issue:
- Verified fixed;
- Verified non-reproduction;
- Mitigated;
- Accepted limitation;
- Environment unqualified;
- Release blocker;
- Deferred.

Its Part 6 verdict is one of PASS, PASS WITH DOCUMENTED LIMITATIONS or FAIL. Special rules:
- **B-159** is never closed without physical Intel hardware decoding evidence.
- **B-165** is never closed on counters alone.
- **B-161** is never closed on a condition other than the one it was seen under.
- **B-168** may be verified in a KDE session that is not physical, said as such.

The tracker's own status words ([definitions](../../../../BETA-BUG-TRACKER.md#status-definitions-and-how-this-tracker-is-kept)) stay the tracker's. The report maps each issue to both.

## Completion

Part 6 is complete when every item above has a disposition on evidence, the documents are updated, the work is pushed to `rc-1`, and hosted CI is checked. A FAIL verdict is a valid completion: it means Linux is not yet qualified for RC 1, and Part 7's Linux prerequisite is unmet.

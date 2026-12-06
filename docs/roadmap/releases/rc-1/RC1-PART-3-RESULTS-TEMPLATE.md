# RC 1, Part 3: results (template)

Copy this file to `RC1-PART-3-RESULTS.md` when Part 3 begins and fill it in as the checks run; the plan is [RC1-PART-3-LINUX-QUALIFICATION.md](RC1-PART-3-LINUX-QUALIFICATION.md). Every result is **physical Linux** unless marked otherwise. No serials, network addresses, user names or credentials. Each failure: a tracker entry with the next free ID, linked in its row.

## Run

| | |
| --- | --- |
| Dates | |
| Branch and commit tested | `rc-1` at `…` |
| `.deb` tested | `reflux_…_amd64.deb`, SHA-256 `…`, from (release run ID / local build) |
| Older `.deb` for the upgrade | |
| Tarball | `reflux-…-linux-x64.tar.gz`, SHA-256 `…` |
| Test media | `tools/qa/make-sync-media.sh` at commit `…`; FFmpeg version; `SHA256SUMS` attached below |

## 1. Hardware inventory

Paste the output of `tools/qa/linux-inventory.sh` (read it first), then summarise:

| | |
| --- | --- |
| Laptop model (make and model only) | |
| Distribution, kernel | |
| Session, desktop, compositor | |
| CPU, architecture, memory (total / available) | |
| Free storage (/, /opt, home); Secure Boot | |
| GPU 1 (driver, version, render node, drives which display) | |
| GPU 2 | |
| OpenGL renderer (GLX / EGL) | |
| Vulkan | |
| VA-API driver and profiles (H.264, HEVC, HEVC10, AV1, VP9) | |
| Displays (resolution, refresh, scale) | |
| Sound server, default sink, format; outputs available | |
| libmpv, FFmpeg, Mesa / NVIDIA versions | |

## 2. A: package and desktop integration

| # | Result (pass / fail / n.a.) | Evidence | Issue |
| --- | --- | --- | --- |
| A1 package integrity | | | |
| A2 fresh install | | | |
| A3 menu, icon, identity | | | |
| A4 no per-user entry | | | |
| A5 first launch | | | |
| A6 data | | | |
| A7 upgrade | | | |
| A8 tarball to package | | | |
| A9 remove | | | |
| A10 purge | | | |
| A11 reinstall | | | |
| A12 dependencies | | | |
| A13 MIME | | | |
| A14 second launch | | | |

## 3. B: GPU and rendering

Acceptance procedure IDs (E1, R1–R6, P1–P9, D1–D4, A1–A3) with results, then:

| # | Result | Figures | Issue |
| --- | --- | --- | --- |
| B1 renderer per GPU | | | |
| B2 hardware decoding per codec | | H.264: · HEVC: · HEVC10: · AV1: · VP9: | |
| B3 decoding GPU = drawing GPU | | | |
| B4 software fallback | | | |
| B5 windowed vs full screen | | drops / longest gap, each | |
| B6 Wayland vs X11 | | | |
| B7 native window | | | |
| B8 GPU load | | | |

## 4. C: playback

| # | Decoder (`hwdec-current`) | Played | Drops (out / dec / delayed) | A/V offset, largest | `total-avsync-change` start → end | Memory start → end | Result |
| --- | --- | --- | --- | --- | --- | --- | --- |
| C1 H.264 1080p 23.976, 30 min, windowed | | | | | | | |
| C2 same, full screen | | | | | | | |
| C3 same, software | | | | | | | |
| C4 1080p 60 | | | | | | | |
| C5 HEVC, E-AC-3 44.1 | | | | | | | |
| C6 VFR, Opus | | | | | | | |
| C7 HEVC10 2160p | | | | | | | |
| C8 AV1 | | | | | | | |
| C9 H.264 2160p 60 | | | | | | | |
| C10 AC-3 5.1 | | | | | | | |
| C11 seeking | | | | | | | |
| C12 pause / resume | | | | | | | |
| C13 subtitles | | | | | | | |
| C14 refresh rates | | | | | | | |
| C15 streamed | | | | | | | |
| C16 standalone libmpv | | | | | | | |

**B-139:** reproduced (yes / no). If yes: the three logs (default, native window, software decoding), when it began, and what changed between them.

## 5. D: audio

| # | Result | Notes | Issue |
| --- | --- | --- | --- |
| D1 backend | | | |
| D2 default output | | | |
| D3 device switching | | | |
| D4 server restart | | | |
| D5 start with no server | | | |
| D6 suspend / resume | | | |
| D7 long run | | | |
| D8 sample rates | | | |

## 6. E: desktop and interaction

| # | Result | Notes | Issue |
| --- | --- | --- | --- |
| E1 keyboard | | | |
| E2 mouse | | | |
| E3 focus rings | | | |
| E4 window | | | |
| E5 mini-player | | | |
| E6 tooltips | | | |
| E7 high DPI | | | |
| E8 multi-monitor | | | |
| E9 controller (which models) | | | |
| E10 lifecycle | | | |
| E11 folder chooser | | | |

## 7. F: performance and reliability

| # | Figures | Notes |
| --- | --- | --- |
| F1 start-up (cold / warm ×3) | | |
| F2 screen entry (the test's table) | | |
| F3 large library | | |
| F4 refresh during playback | | |
| F5 long session (RSS start → end) | | |
| F6 CPU / GPU use | | |
| F7 render delays | | |

## 8. G: historical regressions

| Issue | Check | Result | Tracker updated |
| --- | --- | --- | --- |
| B-031 | | | |
| B-043 | | | |
| B-058 | | | |
| B-063 | | | |
| B-083, B-102, B2-011 | | | |
| B-084 | | | |
| B-092, B-100 | | | |
| B-099 | | | |
| B-101 | | | |
| B-103 | | | |
| B-104 | | | |
| B-108, B-131, B2-002 | | | |
| B-112 | | | |
| B-125, B-126, B2-005, B2-006 | | | |
| B-127, B-142 | | | |
| B-130 | | | |
| B-132 | | | |
| B-139 | | | |
| B-089 and the CI intermittents | | | |
| B-147 | | | |
| B2-008 (`SQLITE_BUSY`) | | | |
| B-150, B-152 (window size) | | | |

## 8a. Controllers (plan, section 10)

| Pad (model, mode, USB / Bluetooth) | Name and vendor:product (kernel) | Glyphs | A/B/X/Y, Start, View | Sticks, triggers, D-pad | Keyboard, PIN | Player | Reconnect | Rumble | Issue |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| | | | | | | | | | |

Simulated (`GamepadTest`) and Android results are not entered here.

## 9. Automated checks on the laptop

| Run | Tests | Failed | Skipped | Notes |
| --- | --- | --- | --- | --- |
| `check` with CI's fonts | | | | |
| Window tests on the desktop | | | | |

## 10. Changes made during Part 3 (for Part 4)

| Commit | What | Shared code? | Windows regression needed |
| --- | --- | --- | --- |

## 11. Exit

- [ ] Every check has a result
- [ ] Ubuntu 26.04 support decided from section 2
- [ ] B-139 settled or recorded as not reproduced on this hardware
- [ ] Tracker, VERIFICATION.md and this record committed; `rc-1` pushed; hosted CI green

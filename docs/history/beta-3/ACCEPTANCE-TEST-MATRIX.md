> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Acceptance test matrix

What each issue must be shown to do, where, and with what evidence. Evidence kinds and their rules: [CLAUDE-EXECUTION-PROTOCOL.md](CLAUDE-EXECUTION-PROTOCOL.md), "Status and evidence". Environment rules: CLAUDE.md, "Testing environment". Nothing here is a result; results go in the register, the tracker and VERIFICATION.md (Phase 1's: "Beta 3 Phase 1").

## Environments

"Seen 2026-11-29" is what Phase 0 read without starting anything. **Every phase re-checks before relying on it.**

| Environment | Kind | Seen 2026-11-29 | Cannot show |
| --- | --- | --- | --- |
| Windows 11 development machine (build 26300; NVIDIA and Intel GPUs) | Physical | Available; Reflux's libmpv present in `.reflux/native` and `build/libmpv`; FFmpeg on PATH; JDK 22 on PATH (builds use the JDK 21 toolchain) | Anything while the owner is using the desktop |
| Nothing Phone (2a), Android 16 | Physical, USB | **Not attached** (`adb devices` empty) | — |
| Xiaomi Pad 7, Android 16 | Physical, USB | **Not attached**; installs need the owner on the device; its Main has a PIN; no vibrator | — |
| Fire TV Stick 4K Plus | Physical, network adb | **Not connected** (address changes: ask) | — |
| Emulators `Reflux_Phone`, `Reflux_Tablet`, `Reflux_Tablet7`, `Reflux_TV`, `Reflux_TV_Release` | Emulator | AVDs present, not started | Physical behaviour, real decoders, refresh rates, haptics |
| Google TV | Emulator only | No physical Google TV exists in the project | Physical Google TV |
| Ubuntu GNOME on the owner's laptop | Physical | Not reachable by the agent; the owner's | — |
| CachyOS / Hyprland | Physical, **retired 2026-11-25** | Gone | Any new CachyOS result. Earlier results stand for the code they ran on |
| `Reflux-QA-Ubuntu-26.04` (VirtualBox) | VM | Registered, powered off | Physical Linux; real GPU decoding; **but is the right place for B2-002** |
| WSL2 Ubuntu | VM | Stopped | A desktop, a display, sound |
| Docker Desktop containers | Container | Not running | A desktop |
| Hosted CI | Hosted | Last runs on `95ad3e9`: CI 45904784390 and Release 45904784242, every applicable job passed | The integrated Linux renderer (software Skia there); Windows window tests |
| Live Jellyfin | Live server | `~/.reflux-live/jellyfin.env` exists (not read); reachability not checked | Two addresses at once |
| Physical controller | Physical | Not checked | Presses need a person |

## Issue by platform

**R** required acceptance, **V** regression verification, **—** not applicable. P physical, E emulator, VM virtual machine, A automated. A cell lists the kinds wanted.

| Issue | Windows 11 | Ubuntu GNOME | CachyOS/Hyprland | Phone | Tablet | Google TV (E) | Fire TV | Virtual |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| B2-001 | R P (packaged, dev) | — | — | — | — | — | — | — |
| B2-002 | V P | R P, separately | V (retired: history only) | — | — | — | — | **R VM** |
| B2-003 | V A | R P (both renderers) | R P, **pending: machine retired** | — | — | — | — | V VM |
| B2-004 | R A P | R VM or P | — | R E P | V E | V E | V E P | R throwaway server |
| B2-005 | V A | R P (both renderers) | V (history) | — | — | — | — | V VM |
| B2-006 | V P | R P (both renderers) | V (history) | — | — | — | — | V VM |
| B2-007 | R P (scales 100, 125, 150 %) | V | — | — | — | — | — | — |
| B2-008 | R A stress P | R A stress VM or P | — | R E | V E | V E | V P | R WSL2, container |
| B2-009 | R A P (controller) | V A P | — | V A | R E P (Sources: OD-3) | R E (Sources: OD-3) | R P (Sources: OD-3) | — |
| B2-010 | R P timing | V timing | — | V timing | **R P (Pad 7)** | V E | **R P** | — |
| B2-011 | — | R P (dock, files) | V (history) | — | — | — | — | R VM |
| B2-012 | — | — | — | **R P** | V P E | V E | V P | R E matrix |
| B2-013 | R A P | V A P | — | V A E | R E P | R E | R P | — |
| B2-014 | R A P | V A | — | R E P touch | R E P touch | R E | R P remote | — |
| B2-015 | R P precision touchpad | R P touchpad | V (history: none) | — | — | — | — | not valid in VM |
| B2-016 | R A P live | R VM or P | — | R E P | R E P | R E | R P | R fake server |
| B2-017 | R A P | V A P | — | — | R E P controller | R E | R P | — |
| B2-018 | R A P | V A P | — | — | R E P | R E | R P | — |
| B2-019 | R A P | V A P | — | V E | R E | R E | R P | — |

## Platforms in detail

### Windows 11

- **Issues:** B2-001, 004, 006, 007, 008, 009, 010, 013, 014, 015, 016, 017, 018, 019; B-061, B-103 (behaviour), B-026 neighbour.
- **Automated:** full `check`; `:desktop:app:test -Preflux.windowTests=true` (owner's desktop free).
- **Physical:** taskbar look; mini-player at three scales and two monitors; precision-touchpad recording; controller walk; cold and warm start-ups against the live server (at least 20).
- **Evidence:** commit, build kind (dev, distributable, archive), Reflux-window captures, log lines (redacted), counts.
- **Limits:** PrintWindow may not show the composed desktop; SmartScreen and unsigned state are by decision.

### Ubuntu GNOME

- **Issues:** B2-002, 003, 005, 006, 011, 015; B-084, B-099, B-100, B-101, B-103, B-104.
- **Procedure:** [LINUX-PLAYBACK-ACCEPTANCE.md](../../verification/LINUX-PLAYBACK-ACCEPTANCE.md) (E1, R1–R6, P1–P9, D1–D4, A1–A3); its rules count, the visible-window one first.
- **Physical:** the owner's laptop, when offered. **VM:** `Reflux-QA-Ubuntu-26.04`, reported as a VM.
- **Evidence:** the renderer line and decoding report from `reflux.log`, per renderer; sink-monitor levels for sound; corner pixels; dock looked at by a person.
- **Limits:** `PlayerChromeResizeTest` on mutter; `MiniPlayerCornersWalkTest` needs Hyprland tools; HDR, device change, keyring, software decoding untested so far.

### CachyOS / Hyprland

- **Issues:** B2-003 (reported there), B2-005, B2-006, B2-011 (history).
- **State:** the machine was wiped. Existing evidence: the CachyOS ledger and VERIFICATION.md. A new Hyprland check needs a machine or a VM (a VM has no such GPU path); see OD-5.
- **Never** write a CachyOS pass from another system's result.

### Android phone

- **Issues:** B2-012 (primary), B2-004, 008, 014, 016; B-096 (is it phone too?), B-095.
- **Automated:** Android unit tests and lint; instrumented classes on `Reflux_Phone` (clean data; B-095).
- **Physical:** the Nothing Phone (2a) with the owner's film; SurfaceFlinger layer sizes; touch PIN.
- **Evidence:** `dumpsys SurfaceFlinger` excerpt without identifiers, screenshot, `cropdetect` output, `ffprobe` stream facts.
- **Limits:** emulator decoders differ; never an emulator result for physical acceptance of B2-012.

### Android tablet

- **Issues:** B2-009, 010 (Pad 7 timing), 013, 014, 016, 017, 018, 019; B-096 (Pad 7), B-095 (`Reflux_Tablet7`).
- **Layouts:** Pad 7 and `Reflux_Tablet7` have the rail; `Reflux_Tablet` (1280 dp) the desktop sidebar.
- **Limits:** installs need the owner; the PIN rule; no vibrator.

### Google TV (emulator) and Android TV

- **Issues:** B2-009, 013, 014, 016, 017, 018, 019; B-007, B-010.
- **Method:** `Reflux_TV` headless; instrumented television walks; remote and controller key events.
- **Result word:** "Verified on emulator", always.

### Fire TV Stick 4K Plus

- **Issues:** B2-010 (timing), B2-008, 009, 013, 014, 016, 017, 018, 019; B-094.
- **Method:** debug build with clean debug data; check what is in front before any key; instrumented classes; at least 10 runs for B-094 per build.
- **Limits:** one stick; network adb address from the owner.

### Virtualised environments and CI

- **WSL2, containers:** Linux unit and engine tests, fallback window tests on Xvfb, archive on clean distributions.
- **VirtualBox VM:** B2-002 (its own place), GNOME walks as VM results.
- **Hosted CI:** every push the owner approves; "All checks passed" is the gate; a first-attempt failure is recorded even if a re-run passes.

## Scenarios each issue must pass

| Issue | Reported and normal | Edge, failure, recovery, stress | Negative control |
| --- | --- | --- | --- |
| B2-002 | 10 plays in the VM with sound measured at the sink; pause, seek, stop, restart | Stereo, 5.1, mono to 5.1 file; default device change; no device (says so or continues as designed); host device busy | `mpv` alone, same files |
| B2-003 | One window, sharp test card at scale 1 and fractional | Resize, fullscreen, dock, context replacement, second monitor, forced fallback, renderer failure mid-use | Fallback forced; card blurred deliberately is detected |
| B2-004 | A to B and B to A; film and episode; profile 1 and 2 | Killed during playback; server away at stop, back later; near the end; under the server's minimum; B running; clock skew; completion | Reporter disabled: B must not resume |
| B2-005 | Corners clean at rest, both renderers | Scroll, resize, scales, docking animation, letterboxed film | Clip removed: the check fails |
| B2-006 | Every player icon's label above the picture | Fullscreen, dock, window edge, focus, both renderers | Label's reporting removed on the fallback |
| B2-008 | Full refresh while playing, browsing, marking watched, syncing metadata | 1,000 concurrent cycles; process killed mid-scan; disk full or read-only; injected failure at each write; repeated refresh; integrity check; no duplicates | Fix reverted: the stress test fails |
| B2-012 | Aspect and rotation matrix, local and Jellyfin, correct bounds | Film after film of another shape, size change mid-stream, PiP, dock and back, rotation | Deliberate wrong buffer size is detected |
| B2-016 | 20 cold and 20 warm starts connect; Home never falsely disconnected | Server late, slow, refusing, 401, 500; first address dead; network up after start; server lost and back; several sources with one dead; persisted UNAVAILABLE | Start-up recovery disabled |
| B2-009 | Start shrinks and back, state kept; Quick View closes | During keyboard, dialog, player; each layout; rapid presses | B-091's dispatch removed |
| B2-013 | Words with Shift, lock, symbols, erase, spaces, Enter/Done; results in sight | Long text, cursor in the middle, physical keyboard typing meanwhile, mouse switch, rotation, large text, television | Mapping removed |
| B2-014 | Right and wrong PIN by each input | Wait after failures, cancel, erase, focus return, restart, screen reader | Focus order reversed |
| B2-015 | Natural stop after a swipe | Wheel unchanged, nested row in page, reversal, list end, reduced motion, high refresh | Momentum off |
| B2-017 | Focused card whole, moving down and up | Last row, first row, short window, large text, one and two lines, wide cards, grid and rows; no over-scroll | Inset removed |
| B2-018 | 100 sidebar to Home entries, all reach the page | Delays 0 to 2,000 ms, slow reads, empty, loading, offline hero, in-progress, collapsed sidebar, after playback | B-072's wait removed |
| B2-019 | Picture, ring, words move as one | Rapid focus changes, hover while focused, missing artwork, long titles, reduced motion | Offset removed |
| B2-001 | Taskbar says Reflux, packaged | Pinned, two instances, after update in place, dev run | Old description restored in a scratch build |
| B2-007 | Corners at every scroll position | Scales, monitors, resize, letterbox, reduced motion | Region removed |
| B2-010 | Open time recorded cold and warm, per device | 171+ episodes, library change during read, metadata running | Old model on a scratch branch, for comparison |
| B2-011 | Logo in dock and files | Moved, edited, removed entries; fresh; `%` in path | Entry absent |

## Required evidence per result

Issue, commit, build kind and hash if packaged, environment (E1 facts) and its kind, steps or test names, command, counts (run, passed, failed, skipped with reason), raw evidence location, who looked, what was not run. Evidence files stay outside the repository unless small, private-data-free and needed (as `docs/verification/cachyos-audit/`).

## Where Phase 2's rows stand (2026-12-01)

Pointers only; the results are in VERIFICATION.md ("Beta 3 Phase 2"). **A** automated, **E** emulator, **P** physical.

| Issue | A | E (TV, tablet) | P | Owner's acceptance |
| --- | --- | --- | --- | --- |
| B2-009 | Done | Done | Pending | OD-3 decided (2026-12-01); a press not given |
| B2-013, B2-014 | Done (harness) | Done | Pending (controller, remote, touch) | Not given |
| B2-015 | — | — | No recording | Decision: no change without one |
| B2-017, B2-018, B2-019 | Done, with controls | Done | Pending (Fire TV, Pad 7, Windows controller) | Not given |

## Where Phase 3's and Phase 4's rows stand (2026-12-02)

| Platform | Kind | State |
| --- | --- | --- |
| Windows 11 | Physical | Two full checks; the packaged build (name, taskbar, second launch, closes); the installer's matrix; the window suite in full and closes with playback on the final code are pending an idle PC (VERIFICATION.md) |
| Ubuntu 26.04 | VM | Dock and identity (B2-011), second launch 50 of 50, closes with and without playback; physical Ubuntu not tried |
| Linux distributions | Containers | The candidate's archive starts on five, its menu entry made and removed |
| Android TV, tablets, phone | Emulators | Every walk green; the candidate's signed APK starts on TV and phone |
| Pad 7 | **Substituted** by `Reflux_Tablet7` (the owner's authorisation, 2026-12-02) | HyperOS, its install prompt and real touch not tried |
| Fire TV Stick 4K Plus | Physical | Group B, sounds, surfaces, B-119, Quick View timing |
| Nothing Phone (2a) | Physical | Not attached in Phases 3 and 4 |
| Owner's eye and ear | Owner | Pending: sounds, motion, the installer's real title bar |

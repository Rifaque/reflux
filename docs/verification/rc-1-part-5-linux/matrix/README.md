# RC 1 Part 5, Phase 1: window suites and B-167

Environment for every item: `Reflux-QA-CachyOS` (**VM**: VirtualBox 7.2 on Hyper-V (NEM), VMSVGA with 3D acceleration, Mesa's SVGA3D driver, 4 vCPU, 6 GB; CachyOS, kernel 7.3.7-2-cachyos; KDE Plasma 6.8.4 and GNOME 51.2, each a Wayland session with Reflux through XWayland; software decoding only). Source `rc-1` at `1b421f5` with the working tree's Phase 1 changes, as named per run. Window tests run with `tools/ci/desktop-window-tests.sh --rerun` in the logged-in session (`-Preflux.windowTests=true`). Each run's JUnit XML files are in its folder, with `run.log` (Gradle's output). Every counted run was checked against VirtualBox's log for guest stalls; a run that overlapped one is kept as `STALLED-*` and not counted. Dates are 2026-12-09 (KDE baseline) and 2026-12-10 (the rest).

## The whole window suite

| Run | Desktop, screen | Code | Tests | Failed | Skipped | Failures |
| --- | --- | --- | --- | --- | --- | --- |
| [`kde-window-suite/full-suite-with-fixes`](kde-window-suite/full-suite-with-fixes/) | KDE, 1280 × 800 | B-160 and B-166 fixes | 171 | 4 | 19 | `EmbeddedPlaybackTest`, `MiniPlayerWindowTest` (B-167); `BrowsingWindowTest`, `OfflineWindowTest` (window size, below). The same four fail on unchanged `1b421f5` ([`kde-four-baseline-1`](kde-window-suite/kde-four-baseline-1/)) |
| [`gnome-window-suite/gnome-window-suite`](gnome-window-suite/gnome-window-suite/) | GNOME, 1280 × 800 | B-160, B-166 | 171 | 4 | 18 | `BrowsingWindowTest`, `OfflineWindowTest` (window size); `ChooserKeysWindowTest` (GNOME's Remote Desktop prompt left open by `PlayerChromeResizeTest`); `FirstRunTest` (GTK look, below) |
| [`gnome-window-suite/gnome-1920-window-suite`](gnome-window-suite/gnome-1920-window-suite/) | GNOME, 1920 × 1200 | B-160, B-166 | 171 | 1 | 18 | `FirstRunTest` (GTK look) |
| [`kde-window-suite/kde-1920-window-suite`](kde-window-suite/kde-1920-window-suite/) | KDE, 1920 × 1200 | B-160, B-166, B-167 | 175 | **0** | 19 | none |

Skipped tests are opt-in or need hardware (physical controllers, `PhysicalLinuxGateTest`, the capture and walk tests, `LinuxOverVideoWindowTest`'s virtual-display-only checks); they are not evidence either way.

## What each failure is

- **Window size (`BrowsingWindowTest.aControllerBrowsesTheRealWindow`, `OfflineWindowTest`).** Reflux sizes its first window to at most 0.9 of the screen; at 1280 × 800 that is 1152 dp wide, below the 1200 dp where the desktop layout (a sidebar) begins, so the window is in the tablet layout: Start opens Sources instead of shrinking a sidebar there is none of, and the episode's download mark is below the fold. The tests assume a desktop-sized window (CI's virtual screen is 1600 × 1000). At 1920 × 1200 both pass on GNOME ([`gnome-1920-browsing-offline`](gnome-window-suite/gnome-1920-browsing-offline/)) and on KDE (the 1920 suite). A test assumption, not a product defect.
- **GNOME's Remote Desktop prompt.** `PlayerChromeResizeTest` moves the real pointer through Java's `Robot`, which makes GNOME ask for remote interaction; the prompt is refused, never granted, but it stays open and holds the keyboard, so `ChooserKeysWindowTest` after it fails. The three runs made with it open are kept as `INVALID-remote-desktop-prompt-open-*`. With it dismissed (restarting `xdg-desktop-portal-gnome`, which grants nothing), `ChooserKeysWindowTest` passed 3 of 3 ([`gnome-chooser-first-clean-1`](gnome-window-suite/gnome-chooser-first-clean-1/) to `-3`).
- **`FirstRunTest` on GNOME.** The test replaces the desktop's dialog helpers so the toolkit's folder chooser opens, and answers it programmatically. Under GNOME Java picks its GTK look, whose chooser does not take that answer; run with the Metal look (`JAVA_TOOL_OPTIONS=-Dswing.systemlaf=javax.swing.plaf.metal.MetalLookAndFeel`) it passes ([`gnome-firstrun-metal`](gnome-window-suite/gnome-firstrun-metal/)). A harness limitation; the GTK-look chooser itself was not tried by hand.

## B-167 (KDE full screen)

- [`b167/b167-before-xwatch.txt`](b167/b167-before-xwatch.txt): KWin's state for Reflux's windows every half second during `EmbeddedPlaybackTest` before the fix (`xprop` `_NET_WM_STATE`, `_NET_FRAME_EXTENTS`; `xdotool getwindowgeometry`, reading only). Windowed: extents 0, 0, 28, 0; full screen: `_NET_WM_STATE_FULLSCREEN`, extents 0, 0, 0, 0, 1280 × 800 at 0, 0. The test's failure ([`kde-b167-before`](b167/kde-b167-before/)) shows Java's insets at 25/5/5/5 and the picture 1270 × 770. ([`STALLED-kde-b167-before`](b167/STALLED-kde-b167-before/): the first attempt, overlapped a stall.)
- With the fix: [`kde-b167-patch`](b167/kde-b167-patch/) (`EmbeddedPlaybackTest` and `FullscreenBoundsTest`, 5 of 5) and [`kde-b167-patch-1`](b167/kde-b167-patch-1/) to `-3` (`EmbeddedPlaybackTest` and `MiniPlayerWindowTest`, 2 of 2 each); [`b167-patch-xwatch.txt`](b167/b167-patch-xwatch.txt).
- Screens: before, [the picture in 1270 × 770](screens/kde-fullscreen-playing-picture-1270x770.png) and [its right edge, 4×](screens/kde-fullscreen-right-edge-x4-crop.png); after, [the screen](screens/kde-fullscreen-after-b167-patch-screen.png) (VirtualBox's screenshot; the "Web resource" label is KDE's tooltip under the resting pointer) and [the window's own pixels](screens/kde-fullscreen-after-b167-patch-window.png) (1280 × 800), both looked at: the film across the whole width, letterboxed and centred.

## Rendering paths (M12)

- `REFLUX_RENDER_HWDEC=no` ([`gnome-1920-m12-hwdecno`](gnome-window-suite/gnome-1920-m12-hwdecno/)): `EmbeddedPlaybackTest` and `MiniPlayerWindowTest` 2 of 2, renderer `linux-mpv-gl-integrated`.
- `REFLUX_NATIVE_VIDEO_WINDOW=1` (the fallback): both attempts overlapped a guest freeze of five minutes or more ([`STALLED-gnome-1920-m12-native`](gnome-window-suite/STALLED-gnome-1920-m12-native/), [`STALLED-2-…`](gnome-window-suite/STALLED-2-gnome-1920-m12-native/)), the only freezes that long in the session, with the guest kernel logging `vmwgfx` errors ("failed to create vmw_framebuffer: -22", "Failed to open channel") as they began. **Not counted, inconclusive:** the fallback's separate video window and VMware's virtual GPU driver do not work together here; nothing is said about the fallback on real hardware.

## Other screens

- [`kde-tarball-entry-launch.png`](screens/kde-tarball-entry-launch.png): M5, the qualification tarball's desktop entry, launched from the menu, one taskbar button with Reflux's icon.

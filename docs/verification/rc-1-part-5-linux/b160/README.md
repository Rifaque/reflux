# B-160 evidence (RC 1 Part 5, Phase 1)

[B-160](../../../BETA-BUG-TRACKER.md#b-160). Environment for every item: `Reflux-QA-CachyOS` (**VM**: VirtualBox 7.2, VMSVGA with 3D, 4 vCPU, 6 GB; CachyOS, kernel 7.3.7-2-cachyos; one installation with KDE Plasma 6.8.4 and GNOME Shell 51.2, both Wayland sessions from Plasma Login Manager; Reflux through XWayland; 1280 × 800, scale 1). Source `rc-1` at `1b421f5`, with the working tree's `SingleInstance.kt` where a row says so. Times are the guest's (UTC), 2026-12-09.

## Test runs

`ChooserKeysWindowTest.comingForwardLeavesFocusWhereItWas`, run with `tools/ci/desktop-window-tests.sh --rerun --tests …` in the logged-in session. Each folder holds the JUnit results (`run*.xml`, or `xml*/` for the runs of both tests).

| Folder | Session | Code | Result | Notes |
| --- | --- | --- | --- | --- |
| [`runs/cachyos-kde`](runs/cachyos-kde/) | KDE Plasma | `1b421f5` | both tests passed, 3 of 3 | with `PlayerChromeResizeTest` |
| [`runs/cachyos-gnome`](runs/cachyos-gnome/) | GNOME | `1b421f5` | chooser failed 3 of 3; `PlayerChromeResizeTest` passed 3 of 3 | GNOME's remote-desktop prompt (raised by `PlayerChromeResizeTest`'s `java.awt.Robot`) was refused, never granted |
| [`runs/cachyos-gnome-chooser-alone-before-fix`](runs/cachyos-gnome-chooser-alone-before-fix/) | GNOME | `1b421f5` | **failed 3 of 3** (13:28 to 13:29) | alone; overview closed; no other window, no prompt |
| [`runs/focus-trace-original-code.xml`](runs/focus-trace-original-code.xml) | GNOME | `1b421f5` + a temporary trace (not committed) | failed | the toolkit's focus changes (`B160TRACE` lines in its output) |
| [`runs/variant-norequest`](runs/variant-norequest/) | GNOME | not asking for the focus at all | failed 3 of 3 | experiment, not committed |
| [`runs/variant-settled-check`](runs/variant-settled-check/) | GNOME | a check 150 ms after the window gains the focus | passed 3 of 3 (13:40 to 13:41) | experiment, not committed |
| [`runs/variant-debounce-focusowner-only`](runs/variant-debounce-focusowner-only/) | GNOME | watching the focus owner only | failed 3 of 3 (13:51 to 13:52) | the last event is the window's, not the owner's |
| [`runs/cachyos-gnome-chooser-final`](runs/cachyos-gnome-chooser-final/) | GNOME | **the fix** (owner and window watched, 60 ms, 4 s) | **passed 3 of 3** (13:53 to 13:54) | |
| [`runs/cachyos-kde-chooser-final`](runs/cachyos-kde-chooser-final/) | KDE Plasma | the fix (the build above, its comment amended) | **passed 4 of 4** (`run1`, 15:41; `run11` to `run13`, 15:50 to 15:51) | one run at a time, each checked for a stall and for the session being on screen; `STALLED-run2` spans a stall; the eight `INVALID-console-on-greeter-*` ran after it, while the guest's console had been switched to the login screen (the session not shown), and stop before the focus check ("Point Reflux at your media" never shown) |
| [`runs/cachyos-gnome-chooser-final-cpu-load`](runs/cachyos-gnome-chooser-final-cpu-load/) | GNOME | the fix, two cores kept busy | inconclusive: 3 of 3 stopped at "it to be minimised", before the focus check | the guest stalled (below) |

[`runs/guest-watchdog-journal.txt`](runs/guest-watchdog-journal.txt): the guest's system services missed their 3-minute watchdogs at 13:36, 13:48, 13:57, 14:20, 14:29 and 14:36 while the host was short of memory (the Ubuntu VM's live snapshot being written). Later stalls (VirtualBox: "Guest seems to be unresponsive", 48 to 352 s) came every few minutes through the evening, all while that snapshot was being written; each run since 21:00 (host time) is checked against VirtualBox's log and kept only without one. No run counted in the table spans one. A clean-up of the 150 ms variant run at 13:42 to 13:48 did span the 13:48 stall and is not used. The 14:29 stall took the GNOME session down; the VM was then shut down and started again.

## The person's check (screenshots)

The built application (`createDistributable`, `-Preflux.version=1.0.0-rc.1` for the run only), keys typed through the VM's keyboard (`VBoxManage controlvm … keyboardputscancode`), screens captured by VirtualBox (`screenshotpng`), each looked at.

| Step | Before the fix (`1b421f5`) | After the fix |
| --- | --- | --- |
| Search, "abc" typed | [screen](screens/before-fix-L33-2-search-abc.png) | [screen](screens/after-fix-2-search-abc.png) |
| Minimised (Super+H) | [screen](screens/before-fix-L33-3-minimised.png) | [screen](screens/after-fix-3-minimised.png) |
| Reflux launched again: it comes back | [screen](screens/before-fix-L33-4-forward.png) | [screen](screens/after-fix-4-forward.png) |
| "xyz" typed | [**nothing arrives**: "abc"](screens/before-fix-L33-5-typed-xyz.png) | [**arrives**: "abcxyz"](screens/after-fix-5-typed-xyz.png) |
| Control: minimised, back with Alt+Tab, "g" typed | [arrives](screens/before-fix-L33-10-alttab-g.png) (from [minimised](screens/before-fix-L33-9-min2.png)) | |

**KDE Plasma, after the fix** (15:37): minimised with Super+Page Down ([screen](screens/kde-after-fix-3-minimised.png)), brought back by a second launch ([screen](screens/kde-after-fix-4-forward.png)), "xyz" typed: [arrives, "abcxyz"](screens/kde-after-fix-5-typed-xyz.png). An attempt before it used Super+H, which does not minimise on Plasma, and typed an "h" into the field ([discarded](screens/kde-INVALID-meta-h-did-not-minimise.png)).

Also after the fix, with CachyOS's welcome window open (it had the focus while Reflux was minimised): ["abcxyz"](screens/after-fix-hello-window-open-typed-xyz.png). A first attempt after the fix, during the 14:29 stall, typed into the login screen instead and is discarded.

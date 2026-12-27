# Development environments

The kinds of virtual machine, emulator, WSL distribution and container that Reflux is developed and checked with: what each is for, and whether it stays. The rules are in [AGENTS.md](../../AGENTS.md#development-environment-and-storage-hygiene), those for the devices shared with other projects [in a section of their own](../../AGENTS.md#shared-test-devices).

**This page names no device and no machine.** Names, identifiers, sizes, sign-ins and what other projects keep on the development machine are in a local file, `.reflux/kept/environments/DEVICES.md`, which Git ignores. Until 2026-12-27 they stood here; dated records elsewhere keep the names of their day.

## What Reflux is tested on

| Category | Kind | Used for | Stays |
| --- | --- | --- | --- |
| Windows 11 computer | Physical | The desktop application, packaged builds, the full check, window tests | — |
| Android phone, Android tablet | Physical | Touch, playback, background work, updates | — |
| Fire TV stick | Physical | Fire TV, the remote, playback on a television | — |
| Phone emulator | Emulator | Phone layouts and walks when no phone can be used. 1080 × 2400, 420 dpi | Yes, shared |
| Tablet emulator | Emulator | Tablet layouts by size override: the desktop sidebar, and the tablet rail. 1600 × 2560, 320 dpi | Yes, shared |
| Google TV emulator | Emulator | Android TV and Google TV. There is no physical one | Yes, shared |
| Ubuntu QA VM | VM | The Linux gate (D-90): a desktop session with GNOME | Yes, shared |
| Windows QA VM | VM | Install, update, repair and removal on a clean Windows; notifications; what a screen reader is given | Yes, shared |
| WSL Ubuntu | VM | Linux unit and engine tests, packaging | Yes |
| Containers (Ubuntu, Debian, Fedora, Arch) | Containers | Clean-distribution checks of the archive and of Reflux Setup | Made for a run, removed after it |

A result is recorded with its kind. An emulator, a VM or a container never stands for a physical device.

## What is kept, and why

- **Each VM has a starting snapshot** that is never changed or deleted. The Windows one has no Reflux in it: for an update test the older version is installed first, under a temporary snapshot.
- **The emulators' system images** and the VMs' installation images stay: they are used again.
- **Docker:** Reflux's own is the volume `reflux-gradle`, the Gradle cache of the Linux check (`tools/ci/linux-check.sh`), and the images of its distributions and test servers. `qualify.sh` makes its `reflux-qualify-*` volumes again when it runs. Everything else there belongs to other projects and is left.

## What went

- 2026-12-16: the earlier Ubuntu and CachyOS QA VMs, on purpose ([D-76](../decisions/DECISIONS.md#beta-4-programme)).
- 2026-12-25 and 26: a small tablet emulator, a television emulator with a release-signed Alpha 2, and the older tablet emulator. The tablet emulator of today gave the same results and identical pictures at both tablet sizes ([comparison](../verification/VERIFICATION.md#dev-tablet-compared-with-reflux_tablet-emulators-2026-12-26)).

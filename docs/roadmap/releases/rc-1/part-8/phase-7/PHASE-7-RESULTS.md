# RC 1 Part 8, Phase 8.7: cross-cutting qualification

**Final result (2026-12-11): PASS WITH DOCUMENTED LIMITATIONS.** The container layers PASS for every package and the archive. The desktop layer ran in three disposable VMs, one per package (§3), and the packages passed it: install, menu launch, the folder chooser, local playback through the integrated renderer, upgrade, downgrade and removal, with SELinux enforcing on Fedora. It also found two application defects: a keyring sign-in loses its token at restart ([B-171](../../../../../BETA-BUG-TRACKER.md#b-171-linux-a-server-or-share-sign-in-kept-in-the-keyring-loses-its-token-when-reflux-restarts)), and the first sign-in fails without a keyring ([B-172](../../../../../BETA-BUG-TRACKER.md#b-172-linux-the-first-sign-in-fails-while-the-keyring-asks-for-a-new-keyrings-password)). The physical layer was not run. No result speaks for a GPU, hardware decoding or audible sound. This phase was first recorded with the desktop layer BLOCKED (the paragraph below, kept as written). The desktop runs were then authorised under the delegated decision D.

*As first recorded:* the container layers PASS. The desktop (VM) and physical layers are BLOCKED. Every package and the archive install, start, load libmpv and decode Reflux's probe samples in containers of every family. A user moving from the archive to a package keeps their data and ends with one menu entry. Nothing in Part 8 ran in a desktop session. Parts 5 and 6 did, for the archive and the `.deb` (§2, last row). Installing a package in either QA VM needs root there, and the VMs' sign-ins are the developer's (decision D). No physical Linux machine was used. So no result below speaks for a GPU, hardware decoding, sound, a keyring, a window manager or SELinux.

## 1. The evidence by layer

The five layers are [Phase 8.0's qualification plan](../phase-0/PHASE-0-QUALIFICATION-PLAN.md). Results, 2026-12-11, containers on the Windows 11 development machine (Docker Desktop):

| Environment | Format | 1. Build | 2. Lifecycle | 3. Application (start, libmpv, probe) | 4. Desktop (VM) | 5. Physical |
| --- | --- | --- | --- | --- | --- | --- |
| Ubuntu 24.04 | `.deb` | PASS | PASS 27/27 | PASS | NOT STARTED (no VM made) | NOT STARTED |
| Ubuntu 26.04 | `.deb` | PASS | PASS 27/27 | PASS | **PASS with B-171, B-172** (VM, §3) | NOT STARTED |
| Debian 13 | `.deb` | PASS | PASS 27/27 | PASS | NOT STARTED (no VM) | NOT STARTED |
| Debian 12 | `.deb` | — | FAIL (expected: no `t64` names) | — | — | — |
| Fedora 44 | RPM | PASS | PASS 27/27 | PASS, **fewer codecs** | NOT STARTED (no VM) | NOT STARTED |
| Fedora 45 | RPM | PASS | PASS 27/27 | PASS, **fewer codecs** | **PASS, SELinux enforcing; sign-in blocked by B-172** (VM, §3) | NOT STARTED |
| Rocky Linux 10 | RPM | PASS | PASS 27/27 | PASS, **no H.264** | NOT STARTED | NOT STARTED |
| AlmaLinux 10 | RPM | PASS | PASS 27/27 | PASS, **no H.264** | NOT STARTED | NOT STARTED |
| Arch | Arch package | PASS | PASS 27/27 (after B-170) | PASS | **PASS with B-171** (VM, §3) | NOT STARTED |
| CachyOS | Arch package | PASS | PASS 27/27 (after B-170) | PASS | NOT STARTED (the existing QA VM was not changed) | NOT STARTED |
| Manjaro | Arch package | PASS | PASS 27/27 (after B-170) | PASS | NOT STARTED | NOT STARTED |
| Ubuntu 22.04 | archive | — | PASS 10/10 | PASS | NOT STARTED | NOT STARTED |
| Ubuntu 26.04 | archive | — | PASS 10/10 | PASS | PASS (archive, then the `.deb`, B-173; VM, §3) | NOT STARTED |
| Debian 12 | archive | — | PASS 10/10 | PASS | NOT STARTED | NOT STARTED |
| Fedora 45 | archive | — | PASS 10/10 | PASS, fewer codecs | NOT STARTED | NOT STARTED |
| Arch | archive | — | PASS 10/10 | PASS | NOT STARTED | NOT STARTED |
| openSUSE Tumbleweed | archive | — | PASS 10/10 | PASS, fewer codecs | NOT STARTED | NOT STARTED |

"Application" here means the container's limit: Reflux starts on a virtual display, loads the distribution's libmpv, and decodes its bundled probe samples in software. Nothing was played from a server, nothing was drawn on a GPU, and no sound was produced.

The codec differences are in [Phase 8.3, §4](../phase-3/PHASE-3-RESULTS.md#4-codecs). One correction to Phase 8.0, which is not rewritten: its matrix says Fedora's "H.264/HEVC need RPM Fusion". In fact **8-bit H.264 decodes on Fedora** through Cisco's OpenH264, which Fedora installs with `mpv-libs`. HEVC and 10-bit H.264 do not decode.

## 2. Cross-cutting checks

| Check | How | Result |
| --- | --- | --- |
| A packaged Reflux writes no per-user menu entry | Every lifecycle run (`installed-by-package`) | **PASS**, all 10 package environments |
| The archive's Reflux writes one naming its own launcher, and `install-desktop-entry --remove` takes it away | Every portable run | **PASS**, 6 environments |
| From the archive to the package: the packaged Reflux removes the archive's per-user entry, keeps the user's data, and leaves one entry | `tools/packaging/linux/archive-to-package.sh`, Ubuntu 24.04 container | **PASS** 6/6 ([log](../../../../../verification/rc-1-part-8-linux/archive-to-package-ubuntu-24.04.log)) |
| Removal leaves the user's library and settings (`~/.local/share/reflux`) | Every lifecycle run | **PASS** |
| Nothing named Reflux is left after removal | Every lifecycle and portable run | **PASS** |
| `secret-tool` present after a default install | Every lifecycle run | **PASS**: `.deb` and RPM through their weak dependency; Arch present through other packages |
| A sign-in kept in a keyring (Secret Service, KWallet) and read back after a restart | Desktop VMs with GNOME Keyring (Ubuntu, Arch) and `oo7` (Fedora) | **FAIL**: the token is lost at restart, because `secret-tool store` keeps only the first line (B-171; Ubuntu and Arch). On Fedora under automatic login nothing can be stored (B-172). KWallet not tested |
| Hardware decoding (VA-API), the integrated renderer (`linux-mpv-gl-integrated`), sound | Desktop VMs (VMSVGA, no VA-API) | Integrated renderer **PASS** in all three VMs (local films; Jellyfin H.264 on Ubuntu and HEVC Main10 on Arch). Sound: mpv's PipeWire stream reached the sink, nothing was heard. Hardware decoding **NOT STARTED**: a VM has none |
| Single instance, dock grouping by `StartupWMClass=reflux`, close and reopen | Desktop VMs | **PASS** for menu launch, window class `reflux`, close and reopen. Dock grouping not checked separately |
| SELinux enforcing (Fedora, EL) | Fedora 45 VM, enforcing | **PASS** on Fedora: no AVC naming Reflux or Java through install, playback, upgrade, downgrade, removal. Reflux runs as `unconfined_t`. EL 10 not run on a desktop |
| Wayland compositors (GNOME, Plasma, COSMIC), XWayland | Desktop VMs | **PASS** on GNOME 50.1 and 51.x Wayland (XWayland) in the three VMs. Plasma and COSMIC not run in Part 8. Earlier evidence for the same application: Part 6, physical (Ubuntu 26.04, GNOME on Wayland, Intel; [report](../../part-6/PART-6-QUALIFICATION-REPORT.md#2-qualified-linux-scope)); Part 5, VM (CachyOS with Plasma and GNOME) |

## 3. The desktop layer, in disposable VMs

Under the delegated decision D, three new VirtualBox VMs were made from official cloud images (checksums verified), given GNOME, and deleted after their runs, with `tools/qa/rc-1-part-8-desktop/`. The existing QA VMs were not touched. Each run was driven over SSH inside the logged-in session and through the VM's own keyboard and screen. Every result is **VM**, never physical. Evidence: [desktop-ubuntu-26.04](../../../../../verification/rc-1-part-8-linux/desktop-ubuntu-26.04/README.md), [desktop-fedora-45](../../../../../verification/rc-1-part-8-linux/desktop-fedora-45/README.md), [desktop-arch](../../../../../verification/rc-1-part-8-linux/desktop-arch/README.md).

| | Ubuntu 26.04 `.deb` | Fedora 45 RPM | Arch package |
| --- | --- | --- | --- |
| Install from nothing, menu entry, menu launch, window class | PASS | PASS | PASS |
| libmpv and probe | PASS, every codec | PASS, Fedora's codecs (no HEVC) | PASS, every codec |
| Folder chooser (zenity) | PASS | PASS | PASS |
| Local playback, integrated renderer | PASS | PASS (VP9) | PASS |
| Jellyfin sign-in and playback in that session | PASS (H.264 direct play), after the keyring was made (B-172) | FAIL: no keyring under automatic login (B-172) | PASS (HEVC Main10 direct play) |
| Sign-in kept across a restart | **FAIL** (B-171) | not testable | **FAIL** (B-171) |
| Upgrade, downgrade, removal (and purge for the `.deb`), no leftovers | PASS | PASS | PASS |
| SELinux | n/a | PASS, enforcing | n/a |
| Archive, then package | PASS, with B-173 (documentation, fixed) | — | — |

Not covered: physical hardware (hardware decoding, HDMI, audible sound), KDE Plasma and KWallet, Debian 13, EL 10 and the derivatives on a desktop, and the `.deb` on Ubuntu 24.04 in a desktop.

*As first recorded (the reasons the layer was blocked before the delegation):* each QA VM needs root to install a package, and its sign-in is the developer's; a new disposable VM per distribution needed the developer's decision (D).

## 4. Changed files

`tools/packaging/linux/archive-to-package.sh` (new), its log, and this document. In the completion pass: `tools/qa/rc-1-part-8-desktop/` (new) and the three `desktop-*` evidence folders.

## 5. Handoff

Phase 8.8 brings the build and the lifecycle into the release workflow.

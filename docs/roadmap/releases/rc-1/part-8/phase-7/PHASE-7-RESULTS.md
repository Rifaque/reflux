# RC 1 Part 8, Phase 8.7: cross-cutting qualification

**Verdict (2026-12-11): the container layers PASS. The desktop (VM) and physical layers are BLOCKED.** Every package and the archive install, start, load libmpv and decode Reflux's probe samples in containers of every family. A user moving from the archive to a package keeps their data and ends with one menu entry. Nothing in Part 8 ran in a desktop session. Parts 5 and 6 did, for the archive and the `.deb` (§2, last row). Installing a package in either QA VM needs root there, and the VMs' sign-ins are the developer's (decision D). No physical Linux machine was used. So no result below speaks for a GPU, hardware decoding, sound, a keyring, a window manager or SELinux.

## 1. The evidence by layer

The five layers are [Phase 8.0's qualification plan](../phase-0/PHASE-0-QUALIFICATION-PLAN.md). Results, 2026-12-11, containers on the Windows 11 development machine (Docker Desktop):

| Environment | Format | 1. Build | 2. Lifecycle | 3. Application (start, libmpv, probe) | 4. Desktop (VM) | 5. Physical |
| --- | --- | --- | --- | --- | --- | --- |
| Ubuntu 24.04 | `.deb` | PASS | PASS 27/27 | PASS | BLOCKED | NOT STARTED |
| Ubuntu 26.04 | `.deb` | PASS | PASS 27/27 | PASS | BLOCKED | NOT STARTED |
| Debian 13 | `.deb` | PASS | PASS 27/27 | PASS | NOT STARTED (no VM) | NOT STARTED |
| Debian 12 | `.deb` | — | FAIL (expected: no `t64` names) | — | — | — |
| Fedora 44 | RPM | PASS | PASS 27/27 | PASS, **fewer codecs** | NOT STARTED (no VM) | NOT STARTED |
| Fedora 45 | RPM | PASS | PASS 27/27 | PASS, **fewer codecs** | NOT STARTED (no VM) | NOT STARTED |
| Rocky Linux 10 | RPM | PASS | PASS 27/27 | PASS, **no H.264** | NOT STARTED | NOT STARTED |
| AlmaLinux 10 | RPM | PASS | PASS 27/27 | PASS, **no H.264** | NOT STARTED | NOT STARTED |
| Arch | Arch package | PASS | PASS 27/27 (after B-170) | PASS | NOT STARTED (no VM) | NOT STARTED |
| CachyOS | Arch package | PASS | PASS 27/27 (after B-170) | PASS | BLOCKED | NOT STARTED |
| Manjaro | Arch package | PASS | PASS 27/27 (after B-170) | PASS | NOT STARTED | NOT STARTED |
| Ubuntu 22.04 | archive | — | PASS 10/10 | PASS | NOT STARTED | NOT STARTED |
| Ubuntu 26.04 | archive | — | PASS 10/10 | PASS | BLOCKED | NOT STARTED |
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
| A sign-in kept in a keyring (Secret Service, KWallet) and read back after a restart | Needs a desktop session with a keyring | **NOT STARTED** (decision D) |
| Hardware decoding (VA-API), the integrated renderer (`linux-mpv-gl-integrated`), sound | Needs a GPU, a desktop and an audio device | **NOT STARTED**; never claimed from a container |
| Single instance, dock grouping by `StartupWMClass=reflux`, close and reopen | Needs a desktop session | **NOT STARTED** (the menu entry's fields are checked by `desktop-file-validate`, which is not the same) |
| SELinux enforcing (Fedora, EL) | Containers do not load the host's policy | **NOT STARTED** (R12) |
| Wayland compositors (GNOME, Plasma, COSMIC), XWayland | Needs a desktop | **NOT STARTED** in Part 8. Earlier evidence for the same application, not for the new packages: Part 6, physical (Ubuntu 26.04, GNOME on Wayland, Intel; [report](../../part-6/PART-6-QUALIFICATION-REPORT.md#2-qualified-linux-scope)); Part 5, VM (the `.deb`'s `dpkg` lifecycle in `Reflux-QA-Ubuntu-26.04`, and CachyOS with Plasma and GNOME) |

## 3. Why the desktop layer is blocked, and what unblocks it

Each QA VM needs root to install a package, and its sign-in is the developer's. The Part 8 brief forbids changing a QA VM, or the developer's data, to get access. A new disposable VM per distribution (Debian 13, Fedora 45, an Arch or EndeavourOS desktop) was not created: it needs the developer's decision on capacity and on how root is provided (decision D; risk R24, 77 GB free in Phase 8.0). What would unblock the layer, in order of value:

1. The developer installs each package once in `Reflux-QA-Ubuntu-26.04` (`.deb`) and `Reflux-QA-CachyOS` (Arch package), or grants a scoped `sudo` rule for `apt`, `dnf` and `pacman` in them. A walk then runs as in Parts 5 and 6: the integrated renderer, a local and a server film, a keyring sign-in kept across a restart, the menu entry and dock, removal.
2. One new Fedora 45 Workstation VM (GNOME), for the RPM, SELinux enforcing and Fedora's codecs on a desktop.
3. Physical hardware for hardware decoding and HDMI, as for B-159 and B-161: a VM never stands for it.

## 4. Changed files

`tools/packaging/linux/archive-to-package.sh` (new), its log, and this document.

## 5. Handoff

Phase 8.8 brings the build and the lifecycle into the release workflow.

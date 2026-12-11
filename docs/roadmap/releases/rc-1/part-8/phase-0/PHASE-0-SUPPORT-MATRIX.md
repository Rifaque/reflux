# RC 1 Part 8, Phase 8.0: proposed Linux support matrix

**Status: PROPOSED, awaiting the developer's approval. Nothing here is supported, promised or tested by this document.** Part of [Phase 8.0](PHASE-0-RESULTS.md). Versions are as of 2026-12-11 ([distribution research](PHASE-0-DISTRIBUTION-RESEARCH.md)). A row becomes a support claim only when Part 8's phases record its evidence (Rule 5 of [Part 8](../PART-8.md#rules)); the final matrix is Phase 8.9's, and Part 9 qualifies it.

## 1. What the words mean

| Level | Meaning | Evidence required |
| --- | --- | --- |
| **Supported** | A package for it is built by the release chain, and its lifecycle, application and desktop checks ([qualification plan](PHASE-0-QUALIFICATION-PLAN.md)) passed on that exact release | Container lifecycle + a desktop VM or physical run of that release |
| **Package generated, compatible** | Same package as a supported sibling; install and start checked in a container; no desktop run | Container |
| **Best effort** | Expected to work (tarball, or a family package), not qualified; problems are accepted as reports, not blockers | None beyond its family's |
| **Exploratory** | Investigated in Part 8; no claim either way until results exist | — |
| **Not supported** | Known not to work, or out of scope | A stated reason |

Each result also names its **evidence kind**: automated (CI), container, VM, physical. A container never stands for a desktop; a VM never stands for a physical GPU (CLAUDE.md).

## 2. The proposal

All rows are x86_64 only ([section 4](#4-architecture)).

| Family | Distribution | Version proposed | Release model | Method | Proposed level at Part 8's end | Priority | libmpv (version) | Build environment | Test environment | Known issues |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Ubuntu | Ubuntu LTS | **26.04** | Fixed, LTS | `.deb` | Supported | Primary | `libmpv2` 0.41 | Ubuntu 24.04 (release runner) | Container (lifecycle); `Reflux-QA-Ubuntu-26.04` VM (desktop) | Lifecycle never run (no root) |
| Ubuntu | Ubuntu LTS | 24.04 | Fixed, LTS | `.deb` (same) | Package generated, compatible → Supported if a desktop run is added | Secondary | `libmpv2` 0.37 | same | Container; desktop: none today | Desktop playback with the integrated picture unverified (DECISIONS.md 2026-12-04) |
| Ubuntu | Ubuntu | 22.04 | Fixed, LTS | Tarball | Best effort (`libmpv1`) | — | `libmpv1` 1.109 API | — | Container (exists) | `.deb` refused (no `t64`, no `libmpv2`) |
| Debian | Debian Stable | **13 "trixie"** | Fixed | `.deb` (same) | Supported, if a desktop VM is made; otherwise compatible | Primary | `libmpv2` 0.40 | same | Container; a Debian 13 GNOME VM (to create) | Install unproven ([research A4](PHASE-0-DISTRIBUTION-RESEARCH.md#a4-findings)) |
| Debian | Debian | 12 | Oldstable (LTS) | Tarball | Best effort | — | `libmpv2` | — | Container (exists) | `.deb` refused |
| Debian derivative | Linux Mint | 22.3 (Ubuntu 24.04 base) | Fixed, LTS to 2029 | `.deb` (same) | Package generated, compatible | Secondary | Ubuntu's | same | Container (Ubuntu 24.04 stands for the packages); Cinnamon untested | — |
| Debian derivative | LMDE | 7 (Debian 13 base) | Fixed | `.deb` (same) | Best effort | — | Debian's | same | Covered by Debian 13's container | — |
| Debian derivative | Pop!_OS | 24.04 (Ubuntu 24.04 base) | Fixed, LTS | `.deb` (same) | Package generated, compatible | Secondary | Ubuntu's | same | Container; COSMIC desktop untested | COSMIC is a newer compositor; XWayland behaviour unknown |
| Fedora | Fedora Workstation | **45** (and 44 while supported) | Fixed, ~13 months each | `.rpm` | Supported | Primary | `mpv-libs` 0.41; **H.264/HEVC need RPM Fusion** | Fedora 45 container | Container (lifecycle); a Fedora 45 GNOME VM (to create) | Codec gap without RPM Fusion; SELinux to check |
| Fedora | Fedora KDE Plasma | 45 | Fixed | `.rpm` (same) | Supported | Primary | same | same | Container; the same VM with Plasma, or a second VM | B-168 (KWin) fixed on CachyOS; Fedora unverified |
| RHEL | RHEL | 10.1 | Fixed, 10 years | `.rpm` (EL build) | Exploratory → compatible | Secondary | EPEL 10 `mpv-libs` 0.40 | EL 10 container (Rocky or Alma, freely available) | Container | Needs EPEL; codecs need RPM Fusion EL; no RHEL subscription assumed |
| RHEL compatible | Rocky Linux | 10.1 | Fixed | `.rpm` (EL build) | Package generated, compatible | Secondary | EPEL 10 | same | Container | same |
| RHEL compatible | AlmaLinux | 10.1 | Fixed | `.rpm` (EL build) | Package generated, compatible | Secondary | EPEL 10 | same | Container | same |
| RHEL | RHEL 9 and clones | 9.x | Fixed | Tarball | Best effort | — | EPEL 9 0.35 | — | — | Older stack |
| Arch | Arch Linux | Rolling (snapshot recorded) | Rolling | PKGBUILD → `.pkg.tar.zst` | Supported | Primary | `mpv` 0.42, `libmpv.so=2-64` | Arch container | Container (lifecycle); desktop: CachyOS stands for neither Arch nor Manjaro, so an Arch desktop run is a VM to create or "compatible" | — |
| Arch derivative | CachyOS | Rolling | Rolling, own optimised repos | Arch package (same) | Supported | Primary | CachyOS's mpv build | Arch container | `Reflux-QA-CachyOS` VM (Plasma, GNOME); the developer's physical laptop | Own binaries (x86-64-v3/v4) |
| Arch derivative | EndeavourOS | Rolling | Rolling, Arch's repos | Arch package (same) | Package generated, compatible | Secondary | Arch's | same | Arch container stands for the packages | — |
| Arch derivative | Manjaro | Stable branch | Rolling, held 1 to 4 weeks behind Arch | Arch package (same) | Exploratory → compatible | Secondary | Manjaro's | same | A `manjarolinux/base` container if usable, else none | Lag: test, never assume |
| Atomic | Bazzite | Current image (recorded) | Image-based, Fedora Atomic | **Flatpak** | Supported if Phase 8.5 finds it feasible | Primary | Built in the manifest | `flatpak-builder` with the 25.08 runtime | A Bazzite (or Kinoite) VM, to create | Local folders need a decision ([architecture](PHASE-0-ARCHITECTURE-DECISION.md#5-what-a-flatpak-needs-from-the-application)) |
| Atomic | Fedora Silverblue | 45 | Image-based | Flatpak (same) | Package generated, compatible | Secondary | same | same | The Flatpak runs the same on any host with Flatpak; a Silverblue VM optional | — |
| Atomic | Fedora Kinoite | 45 | Image-based | Flatpak (same) | Package generated, compatible | Secondary | same | same | same | KWallet's Secret portal backend unknown |
| SUSE | openSUSE Tumbleweed | Rolling | Rolling | Tarball (and Flatpak) | Exploratory; best effort | Exploratory | mpv in the main repositories; codecs via Packman | — | Container | Packman's future unverified |
| SUSE | openSUSE Leap | 16.0 | Fixed | Flatpak | Best effort | Exploratory | **No official mpv** | — | — | Tarball cannot play without a third-party libmpv |
| Others | Any glibc x86_64 distribution with X11/XWayland | — | — | Tarball; Flatpak where installed | Best effort | — | The distribution's | — | — | — |
| — | AppImage | — | — | Not built ([research E](PHASE-0-DISTRIBUTION-RESEARCH.md#e-portable-formats)) | Not supported (decision requested) | — | — | — | — | — |

### Recording a rolling distribution

Every result on Arch, CachyOS, EndeavourOS, Manjaro, Tumbleweed or Bazzite names: the date; the image or ISO; `uname -r`; the versions of `mpv`/`libmpv`, `ffmpeg`, `mesa`, `glibc` (and on Bazzite `rpm-ostree status`' image digest, and `flatpak --version` with the runtime's commit). A result is valid for that snapshot; the matrix says "tested on <date> snapshot", never "supports Arch".

## 3. Minimum baselines (proposed)

| Family | Proposed minimum | Why |
| --- | --- | --- |
| Debian family `.deb` | Ubuntu 24.04 / Debian 13 (`t64` names) | What one Ubuntu 24.04 build can serve |
| Fedora `.rpm` | The two Fedora releases supported on the day of the release (45 and 44 now) | Fedora's own support window |
| EL `.rpm` | EL 10 | EPEL 9's mpv 0.35 is older than anything exercised; EL 9 keeps the tarball |
| Arch package | The current snapshot | Rolling |
| Flatpak | Freedesktop runtime 25.08; host Flatpak 1.15.6 or later for `--device=input` | Runtime with `codecs-extra`; controller access |
| libmpv | Client API 2.x (`libmpv.so.2`) for packages; the tarball keeps `libmpv.so.1` | [Dependency matrix](PHASE-0-DEPENDENCY-MATRIX.md#b-libmpv) |

## 4. Architecture

x86_64 only in Part 8. ARM64 is **out of the support promise**: no ARM64 build exists, `release.py` names only `x64`/`amd64`, and no ARM64 test machine is recorded. The stack could follow later (Temurin, Skiko and distribution libmpv exist for aarch64; GitHub offers ARM64 runners) **[I]**; that is a separate decision, recommended after Part 9.

## 5. Distributions tested where

| Kind | Proposed set |
| --- | --- |
| CI (automated, containers) | Build: Ubuntu 24.04 (`.deb`), Fedora 45 and EL 10 (`.rpm`), Arch (`.pkg.tar.zst`), Flatpak builder. Lifecycle: Ubuntu 24.04 and 26.04, Debian 13, Fedora 44 and 45, Rocky 10, Arch |
| VM (desktop) | Ubuntu 26.04 (exists), CachyOS (exists), Fedora 45 Workstation/KDE (new), Debian 13 (new, optional), Bazzite or Kinoite (new) |
| Physical | The developer's CachyOS laptop (exists): GPU decoding and displays only |
| Not tested | Mint, Pop!_OS, LMDE, EndeavourOS desktops; RHEL itself; Manjaro desktop; openSUSE |

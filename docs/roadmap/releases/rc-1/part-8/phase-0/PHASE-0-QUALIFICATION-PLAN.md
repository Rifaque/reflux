# RC 1 Part 8, Phase 8.0: qualification plan

**Status: PROPOSED.** Part of [Phase 8.0](PHASE-0-RESULTS.md). It defines what "supported" requires ([support matrix](PHASE-0-SUPPORT-MATRIX.md#1-what-the-words-mean)); Phases 8.2 to 8.8 execute it. Result words are Part 8's: PASS, FAIL, BLOCKED, NOT RUN, IN PROGRESS, NOT APPLICABLE, ACCEPTED LIMITATION. Every result goes into VERIFICATION.md with its environment and evidence kind.

## 1. Principle

A package format is not a supported distribution, and a successful build is not a qualified installation. A distribution is **Supported** only with layers 1, 2 and 5 on its own release (container is enough) and layers 3 and 4 on a desktop of that release (VM or physical). A family member may share layers 1 and 2 with a sibling **only** when it uses the same repositories and package names (Mint and Pop!_OS with Ubuntu 24.04; EndeavourOS with Arch; Rocky and Alma with each other), and then it is "Package generated, compatible", not Supported.

## 2. Layers

### Layer 1: build validation (automated, CI)

| Check | DEB | RPM | Arch | Flatpak | Tarball |
| --- | --- | --- | --- | --- | --- |
| Builds from the payload on a clean commit | ✓ | ✓ | ✓ | ✓ | ✓ |
| Metadata reads back (name, version, arch, licence, dependencies) | `dpkg-deb --info` | `rpm -qpi`, `rpm -qpR` | `pacman -Qip` | `flatpak info` on the bundle | `release-info.json` |
| Linter, findings compared with an accepted list | `lintian` | `rpmlint` | `namcap` | `flatpak-builder-lint` (manifest, AppStream) | — |
| libmpv dependency present and exact | `libmpv2` | `libmpv.so.2()(64bit)` | `mpv` / `libmpv.so` | libmpv module present | Hint text |
| No private library advertised as a Provides | — | `rpm -qp --provides` shows no `/opt/reflux` library | `lib:` provides none | — | — |
| File ownership root, modes (launcher 0755, data 0644), no setuid, no world-writable | ✓ | ✓ | ✓ | ✓ | ✓ |
| `installed-by-package` mark present (packages only) | ✓ | ✓ | ✓ | ✓ | absent |
| Desktop file validates (`desktop-file-validate`), `StartupWMClass=reflux`; AppStream validates | ✓ | ✓ | ✓ | ✓ | — |
| SHA-256 in `SHA256SUMS`, manifest entry, provenance attested and verified | ✓ | ✓ | ✓ | ✓ | ✓ |
| Rebuild from the same commit gives the same bytes (or the differences are listed) | Recorded | Recorded | Recorded | Recorded | Already fixed timestamps |

### Layer 2: installation lifecycle (containers, root inside; never the host)

| Step | DEB | RPM | Arch | Flatpak |
| --- | --- | --- | --- | --- |
| Fresh install, dependencies from the distribution's repositories only | `apt install ./x.deb` | `dnf install ./x.rpm` | `pacman -U` | `flatpak install --user x.flatpak` (VM; containers rarely run Flatpak) |
| Files where expected; menu entry and icons present; launcher starts under Xvfb and logs the version and commit | ✓ | ✓ | ✓ | ✓ |
| Upgrade from the previous package (the last published, else a rehearsal build of the previous version) | ✓ | ✓ | ✓ | `flatpak update` |
| Reinstall same version | ✓ | `dnf reinstall` | `pacman -U` again | ✓ |
| Downgrade | `apt install ./older.deb` (allowed, recorded) | `dnf downgrade` | `pacman -U older` | `flatpak update --commit=` |
| Removal | `apt remove`: menu entry and icons gone | `dnf remove` | `pacman -R` | `flatpak uninstall` |
| Purge / complete removal | `apt purge` | — (NOT APPLICABLE) | `pacman -Rns` | `--delete-data` only on request |
| User data preserved through every step | A seeded `~/.local/share/reflux` with a known hash, checked after each | ✓ | ✓ | `~/.var/app/...` |
| Interrupted install recovered | `dpkg --configure -a` after a killed `postinst`; scripts' idempotency | `rpm --verify` after a killed transaction | `pacman` lock removal and reinstall | NOT APPLICABLE (atomic) |
| Reinstall after removal | ✓ | ✓ | ✓ | ✓ |

### Layer 3: application (desktop VM, physical where the item needs hardware)

Per supported distribution, a short walk with the release's package: launch, About shows version and commit; local folder added and scanned; Jellyfin (the loopback or demo server) connected and played; Plex where credentials are available (else NOT RUN with the reason); SMB and WebDAV against the test servers (`tools/ci/share-test-servers.sh`); video and sound (VM audio caveats as recorded); subtitles; hardware decoding where the environment has a GPU path (physical only; VMs record "software only"); scaling and multiple displays where the environment has them. The renderer in the log must be `linux-mpv-gl-integrated` (CLAUDE.md).

### Layer 4: Linux desktop integration

GNOME and KDE Plasma, each on Wayland (XWayland) and, where the distribution still offers it, X11; menu entry and icon; the window's class matches the entry (dock icon); folder dialog; removable storage (a USB image attached to the VM); Secret Service: sign in, restart, still signed in (GNOME Keyring; KWallet on Plasma); session-only fallback where none; screen-saver inhibition during playback. Flatpak adds: the folder grant or portal, the Secret portal, `--device=input` with a controller where one can be attached.

### Layer 5: security

No maintainer script or scriptlet does more than install or remove Reflux's own files (read and reviewed); no network in scripts; root-owned files, correct modes; no secret in any log (the redaction checks); Flatpak permissions each justified in the manifest; SELinux on Fedora in enforcing mode: `ausearch -m avc` empty after layer 3; checksums and attestations verified on the downloaded files; signatures if the developer decides to sign ([risk register](PHASE-0-RISK-REGISTER.md)).

## 3. Mandatory per distribution, shared per family

| | Layer 1 | Layer 2 | Layer 3 | Layer 4 | Layer 5 |
| --- | --- | --- | --- | --- | --- |
| Per package build (once) | Mandatory | — | — | — | Mandatory (script review, permissions) |
| Per Supported distribution | — | Mandatory, in its own container | Mandatory, its own desktop | Mandatory, GNOME or Plasma as it ships | SELinux where enabled |
| Per "compatible" member | — | Install, start, remove in its own container | NOT RUN | NOT RUN | — |
| Physical | — | — | Hardware decoding, displays, sound | — | — |

## 4. Evidence kinds and where each runs

| Kind | Used for | Never used for |
| --- | --- | --- |
| Automated (CI containers) | Layers 1 and 2 for every container-capable family | A desktop claim |
| Container on the workstation | Reproducing CI; first lifecycle runs before CI exists | A desktop claim |
| VM | Layers 3 and 4 | Physical GPU, display path or sound card |
| Physical | GPU decoding, displays, sound on the developer's CachyOS laptop | Other distributions' packages |

**Root:** containers run as root inside by design, which is how the `.deb` lifecycle BLOCKED in Part 7.1 can now run without anyone's password. VMs: layers 3 and 4 need no root once the package is installed; the install itself in a VM needs root, provided as the developer decides ([decision 12](PHASE-0-RESULTS.md#5-decisions-for-the-developer)). No password is guessed and no `sudoers` rule is made without approval (Rule 6).

## 5. Not required

- Physical machines for every distribution: a VM suffices for layers 3 and 4; physical only for hardware.
- RHEL itself: Rocky or AlmaLinux containers stand for EL packages; "RHEL" in the matrix says "EL 10 build, tested on Rocky/Alma".
- Manual testers: what automation cannot reach is a recorded limitation (CLAUDE.md).

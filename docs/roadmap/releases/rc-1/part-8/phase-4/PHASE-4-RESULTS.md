# RC 1 Part 8, Phase 8.4: Arch Linux

**Verdict: PASS WITH LIMITATIONS (2026-12-11).** The PKGBUILD makes a pacman package from the archive. It passed the whole lifecycle in Arch, CachyOS and Manjaro containers after one packaging defect was found and fixed (B-170: no font declared). It is **not published to the AUR**: §5 gives the procedure for when the developer decides. Nothing here ran on a desktop, a VM or physical hardware.

## 1. Changed files

| File | What it is |
| --- | --- |
| `desktop/app/packaging/linux/arch/PKGBUILD` (new) | A template, as an AUR `-bin` package would be: the archive repackaged into `/opt/reflux`, with the menu entry, icon and licence |
| `tools/packaging/linux/build-arch.sh` (new) | Fills in the version and the checksums, and runs `makepkg` as an unprivileged `builder` user (makepkg refuses root) in an `archlinux` container. Writes the package and the filled-in `reflux-<version>-PKGBUILD` |
| `tools/packaging/linux/lifecycle.sh` (new) | Family `arch` |
| `docs/BETA-BUG-TRACKER.md` | B-170 |

## 2. The package

| Field | Value |
| --- | --- |
| File | `reflux-1.0.0-rc.1-linux-x86_64.pkg.tar.zst`, SHA-256 `9414bfb9…106632` |
| Version | `1.0.0rc.1-1`: pkgver allows no hyphen, and `vercmp` sorts `1.0.0rc.1 < 1.0.0rc.2 < 1.0.0` ([Phase 8.1](../phase-1/PHASE-1-ARCHITECTURE.md#3-versions-per-format)) |
| Licence | `GPL-3.0-or-later`; the licence text in `/usr/share/licenses/reflux/` |
| Depends | `libmpv.so=2-64` (provided by Arch's `mpv`), `alsa-lib`, `fontconfig`, `freetype2`, `gcc-libs`, `glibc`, `hicolor-icon-theme`, `libglvnd`, `libx11`, `libxext`, `libxi`, `libxrender`, `libxtst`, `zlib`, `ttf-dejavu` |
| Optional | `libsecret` (secret-tool), `zenity`, `kdialog`, `xdg-utils` |
| Options | `!strip`, `!debug`: the runtime ships as built |
| Installed size | 174.24 MiB, 275 entries |
| Build date | 1980-01-01 (`SOURCE_DATE_EPOCH`) |

**namcap** (Arch, 2026-12-11) on the package:

- 2 errors, both expected for a self-contained `/opt` package and recorded as such:
  - "ELF files outside of a valid path ('opt/')": `/opt` is where AUR `-bin` packages of bundled applications go;
  - "Dependency java-runtime detected and not included": the runtime is bundled.
- Warnings:
  - unstripped ELF files (`!strip`, on purpose);
  - "Dependency included, but may not be needed" for each declared library, and for `libmpv.so=2-64`: namcap cannot see the runtime's or JNA's `dlopen`;
  - "uninstalled dependency" for `libjvm.so` and the X11 libraries: the runtime loads them by path;
  - one empty directory (`lib/app/resources`, as jpackage makes it).

On the filled-in PKGBUILD, the only warning is "Missing Maintainer tag". That is for the AUR submission to add (§5).

## 3. Lifecycle results

The same 27 checks as [Phase 8.2](../phase-2/PHASE-2-RESULTS.md#2-what-was-tested), with `pacman -U` for install, upgrade, downgrade and reinstall, `pacman -Rns` for removal, and `pacman -Qkk` for integrity. pacman has no purge, so the purge steps check that removal left nothing. Containers on the Windows 11 development machine (Docker Desktop), 2026-12-11:

| Distribution (image) | libmpv | Result |
| --- | --- | --- |
| Arch (`archlinux:latest`) | `mpv` 1:0.42.0-3 | **PASS** 27/27 |
| CachyOS (`cachyos/cachyos:latest`) | `mpv-git` (see below) | **PASS** 27/27 |
| Manjaro (`manjarolinux/base:latest`) | `mpv` 1:0.41.0-7 | **PASS** 27/27 |

On each, Reflux decoded every probe sample: H.264, HEVC, AV1 and VP9 at 8 and 10 bits, with the full decoder list as on Ubuntu. `secret-tool` was present, brought by other packages' dependencies: for Reflux, `libsecret` is only optional.

Logs: [`lifecycle-arch.log`](../../../../../verification/rc-1-part-8-linux/lifecycle/lifecycle-arch.log), [`-cachyos`](../../../../../verification/rc-1-part-8-linux/lifecycle/lifecycle-cachyos.log), [`-manjaro`](../../../../../verification/rc-1-part-8-linux/lifecycle/lifecycle-manjaro.log).

**CachyOS has two providers of `libmpv.so=2-64`.** A non-interactive `pacman -U --noconfirm` took its first, `mpv-git` (0.42.0 plus 269 commits, built by CachyOS). Run by hand, pacman asks which provider to use. Reflux worked with `mpv-git`. Its being a development snapshot is CachyOS's choice, recorded here as an observation, not a defect.

## 4. Defects

**B-170, fixed.** Arch's `fontconfig` brings no font, unlike Debian's and Fedora's. With none, the bundled runtime stopped Reflux at start in all three containers ("Fontconfig head is null"). A first fix depended on the virtual `ttf-font`. Arch and Manjaro then passed, but CachyOS still failed: pacman's default `ttf-font` provider there is `gnu-free-fonts`, which is OpenType only. Tested side by side on CachyOS, Reflux stopped with only `gnu-free-fonts` and started with `ttf-dejavu`. The PKGBUILD now depends on `ttf-dejavu`. See the [tracker entry](../../../../../BETA-BUG-TRACKER.md#b-170).

## 5. AUR: procedure, not done

Publication needs the developer's decision (decision E), and an AUR account with an SSH key, which is the developer's. The procedure follows the AUR's usual practice. The [AUR submission guidelines](https://wiki.archlinux.org/title/AUR_submission_guidelines) could not be read from here on 2026-12-11 (the Arch wiki refused automated requests), so read them before submitting:

1. Name the package `reflux-bin`: it repackages a binary release, and `reflux` would claim a source build. Add `provides=('reflux')` and `conflicts=('reflux')`, and a `# Maintainer:` line.
2. Change `source` to the release's URL (`https://github.com/Rifaque/reflux/releases/download/v<version>/reflux-<version>-linux-x64.tar.gz`) with its SHA-256, and the menu entry to a raw file at the tag. Only a published release can be the source.
3. Generate `.SRCINFO` (`makepkg --printsrcinfo > .SRCINFO`), and build once in a clean chroot (`extra-x86_64-build`) to confirm the dependencies.
4. `git clone ssh://aur@aur.archlinux.org/reflux-bin.git`, add `PKGBUILD` and `.SRCINFO`, commit and push. Each release then changes `pkgver`, the checksum and `.SRCINFO`.

The AUR has no rule against AI-assisted PKGBUILDs comparable to Flathub's. The developer's account and its submissions remain the developer's to make.

## 6. Derivatives

| Distribution | Evidence | Level it can reach from this evidence |
| --- | --- | --- |
| Arch | Container lifecycle PASS | See the [closeout's matrix](../phase-9/PART-8-CLOSEOUT.md#4-distribution-support-matrix) |
| CachyOS | Container lifecycle PASS. Its desktop VM (`Reflux-QA-CachyOS`) was not used: decision D | as above |
| Manjaro | Container lifecycle PASS. Manjaro's packages lag Arch's by weeks (`mpv` 0.41 against 0.42) | Compatible, not qualified |
| EndeavourOS | None: no official container image. It uses Arch's repositories directly | Compatible, not qualified |

## 7. Limitations

- Not published (decision E). The package exists as a release-workflow artifact only.
- The lifecycle images are moving targets (rolling releases): a pass is a pass on that day.
- No desktop session (Phase 8.7).

## 8. Risks

- **R10** (Arch rolling breakage): the soname dependency on `libmpv.so=2-64` is what protects Reflux. A future `libmpv.so.3` would make pacman refuse the update rather than break Reflux.
- **R11** (derivatives diverge): seen (CachyOS's `mpv-git`, Manjaro's older mpv). Each is labelled separately.

## 9. Handoff

Phase 8.5 assesses Flatpak and the immutable systems.

# Linux packaging architecture

**Status: the design Phases 8.2 to 8.8 implement (2026-12-11).** It narrows [Phase 8.0's recommendation](../history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers) (option C, a shared payload with a backend per format) after re-reading each format's official rules and checking the existing implementation. Which formats are *supported* is not decided here: that is the [support matrix](../history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers), and its support levels await the developer's approval. Results and the decision reconciliation: [RC1-REHEARSAL.md](../history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers).

## 1. The shared payload

**The payload is the Linux archive, `reflux-<version>-linux-x64.tar.gz`, unchanged.** It is what `:desktop:app:packageDesktopArchive` already makes and the release already publishes. Every package is made *from* that file, by the backend for its format; none rebuilds the application. Phase 8.0 had considered a new staged tree made by Gradle. Using the archive instead needs no Gradle or application change. It also keeps each package's contents traceable to one hashed file in the release manifest. And it lets the same recipes later serve an AUR `-bin` package or a Copr build, which start from a published archive.

The payload contract, which every backend follows:

| Item | Rule |
| --- | --- |
| Install location | `/opt/reflux/`, holding the archive's `bin/` and `lib/` byte for byte (the bundled Temurin 21 runtime included) |
| Texts | The archive's `LICENSE.txt`, `NOTICE.txt` and `third-party/` move into `/opt/reflux/lib/` (as the `.deb` has done since Part 2) |
| Removed | `bin/install-desktop-entry` (a per-user helper for the archive; a package owns the system entry instead) |
| Mark | `/opt/reflux/lib/installed-by-package`, holding the format's name (`deb`, `rpm`, `arch`). Reflux only checks that it exists (`LinuxDesktopEntry`), and then writes no menu entry of its own |
| Launcher | `/opt/reflux/bin/Reflux`, mode 0755; no wrapper and no symlink on `PATH` (Reflux is a desktop application started from the menu) |
| Menu entry | `/usr/share/applications/reflux.desktop`, from the one source file `desktop/app/packaging/linux/deb/reflux.desktop` (`Exec=/opt/reflux/bin/Reflux`, `Icon=reflux`, `StartupWMClass=reflux`, which the window's class matches) |
| Icon | `reflux` in the hicolor theme. The `.deb` installs 48 to 512 px, scaled at build time. The RPM and Arch packages install the archive's 512 × 512 master only, which the icon theme specification scales |
| Not bundled | libmpv and FFmpeg. They come from the distribution, and every backend declares them, because they are loaded with `dlopen` by name (`LibMpv.kt`) and no packaging tool can see that |
| Architecture | x86_64 only (decision 10; ARM64 excluded from Part 8) |

`/opt` is right for a self-contained vendor package under the FHS. Fedora's rule that `/opt` packages use `/opt/fedora` applies to packages in Fedora's own repositories ([Fedora Packaging Guidelines, "Limited Usage of /opt"](https://forge.fedoraproject.org/packaging/guidelines), read from its git repository at `8da0188`, 2026-12-10). A package that bundles a Java runtime could never be in those repositories anyway (the same guidelines, "Bundling and Duplication of System Libraries"). Reflux's packages are vendor packages, published beside the release.

## 2. Backends

| Format | Recipe | Build tool and environment | Output name |
| --- | --- | --- | --- |
| Debian (`.deb`) | `PackageLinuxDeb` (`desktop/app/build.gradle.kts`) and `desktop/app/packaging/linux/deb/` | jpackage `--type deb --app-image` on the unpacked archive, `fakeroot`, Ubuntu 24.04 (the release runner) | `reflux-<version>-linux-amd64.deb` (existing) |
| RPM | `desktop/app/packaging/linux/rpm/reflux.spec`, built by `tools/packaging/linux/build-rpm.sh` | `rpmbuild` in a `fedora:45` container, pinned by digest in CI | `reflux-<version>-linux-x86_64.rpm` |
| Arch | `desktop/app/packaging/linux/arch/PKGBUILD` (a template: the version and checksums are filled in), built by `tools/packaging/linux/build-arch.sh` | `makepkg` as an unprivileged user in an `archlinux` container, pinned by digest in CI | `reflux-<version>-linux-x86_64.pkg.tar.zst` |
| Archive | `packageDesktopArchive` | Existing | `reflux-<version>-linux-x64.tar.gz` (existing) |
| Flatpak | Not built in Part 8 (§6) | — | — |
| AppImage | Not built (decision 9; §6) | — | — |

Each name keeps the release's pattern, `reflux-<version>-<platform>-<arch>.<ext>`, with the architecture spelled the way the format spells it (`amd64` for Debian, `x86_64` for RPM and pacman). `release.py`'s `--add` and `verify` learn the two new kinds (Phase 8.8).

**One RPM, not two.** Phase 8.0 proposed a second RPM build for EL 10. The bundled runtime makes the package almost independent of the system: its automatic requirements are the runtime's ELF dependencies (glibc and the X11, font and ALSA libraries), which EL 10 provides as Fedora does, and libmpv by soname, which EPEL 10's `mpv-libs` provides. Phase 8.3 tests that one package on Fedora and on EL 10, and a second build is made only if that evidence demands one.

## 3. Versions per format

The release version is `reflux.version` (`1.0.0-rc.1` on `rc-1`; decision 17 keeps it during Part 8). Each format's version is derived mechanically from it, never written by hand:

| Format | Rule | `1.0.0-rc.1` becomes | Source of the rule |
| --- | --- | --- | --- |
| Debian | first `-` → `~` (`reflux.linuxVersion`), plus jpackage's revision | `1.0.0~rc.1` | [VERSIONING.md](VERSIONING.md) (existing) |
| RPM | `Version:` first `-` → `~`; `Release: 1` | `1.0.0~rc.1-1` | Fedora Versioning Guidelines ("the two release candidates should use `0.5.0~rc1`…"); rpm-version(7): "The tilde operator causes a segment to sort older, and is used for pre-release versions" |
| Arch | `pkgver` = the version with its first `-` removed; `pkgrel=1` | `1.0.0rc.1-1` | PKGBUILD(5): pkgver "is not allowed to contain colons, forward slashes, hyphens or whitespace"; vercmp(8): `1.0rc < 1.0` |
| Flatpak | AppStream `<release version="1.0.0-rc.1">` (not a sort key for the package manager) | — | — |

**Ordering tested** on 2026-12-11, in containers, with each format's own comparison:

| Pair | `dpkg --compare-versions` (Ubuntu 24.04) | `rpm.vercmp` (Fedora 45) | `vercmp` (Arch, pacman 7.1) |
| --- | --- | --- | --- |
| 0.9.0-beta.3 < 1.0.0-rc.1 | lt | -1 | -1 |
| 1.0.0-rc.1 < 1.0.0-rc.2 | lt | -1 | -1 |
| 1.0.0-rc.2 < 1.0.0 | lt | -1 | -1 |
| 1.0.0-rc.9 < 1.0.0-rc.10 | lt | -1 | -1 |
| 1.0.0-alpha.1 < 1.0.0-beta.1 < 1.0.0-rc.1 | lt, lt | -1, -1 | -1, -1 |
| 1.0.0 < 1.0.1 | — | — | -1 |

All three agree with the release order. No `epoch` is used anywhere.

## 4. Dependencies per format

| Need | Debian (`.deb`, existing) | RPM | Arch |
| --- | --- | --- | --- |
| libmpv | `libmpv2` | `Requires: libmpv.so.2()(64bit)` (Fedora `mpv-libs`; EL 10 `mpv-libs` from EPEL) | `depends=('libmpv.so=2-64')`, the soname the `mpv` package provides (archlinux.org, `mpv 1:0.42.0-3`, "Provides: libmpv.so=2-64") |
| The runtime's system libraries | jpackage's computed list (`libc6`, `libx11-6`, `libasound2t64`…) | RPM's automatic requirements from the runtime's ELF files, with the runtime's own libraries filtered out (`%__requires_exclude`), and nothing in `/opt/reflux` provided (`%__provides_exclude_from`), per Fedora's "Filtering Auto-Provides and Auto-Requires" | Declared by name (makepkg detects nothing outside its library paths): `alsa-lib fontconfig freetype2 gcc-libs glibc libglvnd libx11 libxext libxi libxrender libxtst zlib` |
| A TrueType font (the runtime stops without one) | `fontconfig-config` depends on a font, `fonts-dejavu-core` first | Fedora's `fontconfig` requires `font(:lang=en)`, which `default-fonts-core-sans` provides | `ttf-dejavu`, declared: Arch's `fontconfig` brings no font, and the virtual `ttf-font` may resolve to an OpenType-only font the runtime cannot use (B-170, found in Phase 8.4) |
| OpenGL (Skiko, the integrated picture) | `libgl1` (computed) | `Requires: libGL.so.1()(64bit)` (Skiko's own library is inside a jar, unseen by RPM) | `libglvnd` |
| Icon theme | — | `hicolor-icon-theme` | `hicolor-icon-theme` |
| `secret-tool` (credentials across restarts, A-09) | `Recommends: libsecret-tools` (added, decision 19) | `Recommends: /usr/bin/secret-tool` | `optdepends: libsecret` |
| `notify-send` (notifications of new media, NOTIF-01) | `Recommends: libnotify-bin` | `Recommends: /usr/bin/notify-send` | `optdepends: libnotify` |
| Folder dialog | — | `Suggests: zenity` | `optdepends: zenity`, `kdialog` |
| Opening links | `xdg-utils` (jpackage's template) | `Recommends: xdg-utils` | `optdepends: xdg-utils` |
| Codecs | Whatever the distribution's libmpv links | Fedora's `ffmpeg-free`. **RPM Fusion is never required** (decision 14, and the Part 8 brief); it is documented as the user's choice | Arch's `ffmpeg` |

**libmpv discovery and failure.** These are unchanged and in the application: `LibMpv` tries `mpv`, `mpv-2`, `libmpv-2`, `libmpv.so.2`, `libmpv.so.1`. If none loads, Reflux still starts and explains what to install, by family (`LinuxPlaybackSetup`). A package makes that state unreachable by declaring libmpv. The archive leaves it to the user, as now.

## 5. Desktop integration and lifecycle

| Expectation | Debian | RPM | Arch |
| --- | --- | --- | --- |
| Menu entry and icon owned by the package | No: copied by `postinst` from `/opt/reflux/lib/share` and deleted by `prerm` (existing; Phase 8.0's observation 1, kept as it works) | Yes: `%files` | Yes: `package()` |
| Menu entry validated at build | No | `desktop-file-install` and `desktop-file-validate` (Fedora's rule: "one MUST run `desktop-file-install`… OR `desktop-file-validate`") | No (validated in the lifecycle test) |
| Desktop database and icon cache refresh | `postinst` and `prerm` run `update-desktop-database` and `gtk-update-icon-cache` when present | None needed: the distribution's file triggers do it (rpm-scriptlets(7): "Domain specific registries, databases, caches and such are much better handled centrally by file triggers") | None needed: pacman hooks shipped by `desktop-file-utils` and `gtk-update-icon-cache` |
| Maintainer scripts | `preinst`, `postinst`, `prerm`, `postrm` (existing) | None | None |
| User data on removal | Never touched: `~/.local/share/reflux` and chosen download folders stay | Same | Same |
| Purge | `dpkg --purge`: nothing system-wide beyond removal | Not applicable | Not applicable (`pacman -Rns` removes the package and its unneeded dependencies) |
| Application ID | `reflux` (package), window class `reflux`, desktop ID `reflux.desktop` | Same | Same |
| MIME types | None registered (Reflux opens folders and servers, not files from a file manager) | None | None |

**Lifecycle expectations** (each tested in Phase 8.2 to 8.4 by `tools/packaging/linux/lifecycle.sh`):

1. Install from the distribution's repositories only.
2. Pass the package manager's own verification.
3. Install the files and a valid menu entry.
4. Find every system library the bundled runtime needs.
5. Launch as an ordinary user, load and probe libmpv, and write no menu entry of its own.
6. Upgrade, downgrade and reinstall.
7. Remove, leaving the user's data in place.
8. Purge where the format has it, then reinstall.
9. Leave nothing named Reflux outside home, caches and the package databases.

## 6. Formats not built in Part 8

- **Flatpak.** Flathub's requirements (read 2026-12-11) say "Flathub manifests must not contain AI-generated or AI-assisted content", and "Disclosure does not exempt manifests from this restriction". The same Generative AI policy forbids AI tools to "open or automate Flathub submission pull requests". So a manifest written in these sessions could never go to Flathub, and a developer-written Flathub manifest should not be derived from one. A self-hosted bundle (decision 7) is not covered by that rule. It does need three decisions that change what Reflux is or ships: the runtime's `codecs-extra` (decision 15), the FileChooser portal, which is an application change under the freeze (decision 16), and building libmpv inside the manifest. **Phase 8.5 therefore specifies what a Flatpak needs and does not write a manifest** ([RC1-REHEARSAL.md](../history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers)).
- **AppImage.** Decision 9 recommends against it. Phase 8.0 found little gain over the archive without bundling libmpv and FFmpeg. The Part 8 brief allows it only when the existing scope or a recorded decision approves it, and neither does. Not built.
- **openSUSE RPM.** Decision 4: exploratory only. Leap 16 has no official mpv, so the Fedora RPM is not claimed for openSUSE.

## 7. CI and the release chain

| Where | What changes (Phase 8.8) |
| --- | --- |
| `release.yml`, Linux job | After the archive and `.deb`: the RPM and the Arch package are built from that archive by `build-rpm.sh` and `build-arch.sh` in containers pinned by digest. Then the lifecycle test runs for one container per family (Ubuntu 24.04, Fedora 45, Arch). The new files join the job's `SHA256SUMS`, its rehearsal provenance and the `linux` artifact of a candidate |
| `release.yml`, release job and verification job | `--add` the two new files. The lists of attested and verified files include `*.rpm` and `*.pkg.tar.zst` |
| `release.py` | `--add` accepts the two names, each with its `release-info.json`. The manifest records `package`, `packageVersion` and `depends` for each, as for the `.deb`. `verify` checks each name, the package version derived from the release's, and the file's format (RPM lead magic `ed ab ee db`; Zstandard magic `28 b5 2f fd`), and that the Linux archive they were made from is in the release |
| `tools/packaging/linux/qualify.sh` | The whole matrix, run locally with Docker |

No new workflow is added, and no job gains a publishing path. The rehearsal still keeps nothing, and a draft still needs a tag ([trigger map](RELEASE-TRIGGER-MAP.md)). **Whether the two new files go on the public GitHub release at Part 9** is the developer's decision (decision A in [RC1-REHEARSAL.md](../history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers)). They are classified `github-release` like the `.deb`, so publication is decided by publishing the draft, as today.

## 8. Qualification matrix

| Layer | Environment | What runs |
| --- | --- | --- |
| 1. Build | The release runner (CI) and `qualify.sh` (local Docker) | Package built from the archive; metadata read back; the RPM's `%check` |
| 2. Lifecycle | Containers: Ubuntu 24.04, 26.04; Debian 12, 13; Fedora 44, 45; Rocky Linux 10, AlmaLinux 10 (with EPEL); Arch, CachyOS, Manjaro | `lifecycle.sh` |
| 3. Application | The same containers (Xvfb, no GPU, no sound) | Start, libmpv loaded and probed, the log read back. Codec availability is what Reflux's own start-up probe of libmpv reports ("software decoders: …" in its log); no media is played in a container |
| 4. Desktop | QA VMs (`Reflux-QA-Ubuntu-26.04`, `Reflux-QA-CachyOS`) | Needs root in the VM (decision 12); see Phase 8.7 |
| 5. Physical | None in Part 8 | GPU, hardware decoding and sound are never claimed from a container or VM |

The support level a distribution may reach from this evidence is set in the [closeout's matrix](../history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers).

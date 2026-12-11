# RC 1 Part 8, Phase 8.0: the Linux baseline

**Status: record of 2026-12-11.** Part of [Phase 8.0](PHASE-0-RESULTS.md) of [Part 8](../PART-8.md). Research and reading only: nothing was built, installed, run in a VM or changed in the application, the build or CI. Every statement here is a **repository fact** read from the source at `0aa003e` on `rc-1`, unless it is marked otherwise.

## 1. Repository state

| Check | Result |
| --- | --- |
| Branch | `rc-1` |
| HEAD | `0aa003e` "docs: close RC 1 Part 7 with the release postponed; add Parts 8 and 9" (the Part 7 closeout commit) |
| Remote | `git fetch origin`: `rc-1...origin/rc-1`, neither ahead nor behind |
| Working tree | Clean before Phase 8.0's documents |
| `reflux.version` | `1.0.0-rc.1` (`gradle.properties`); Linux package version `1.0.0~rc.1` (root `build.gradle.kts`: `refluxVersion.replaceFirst("-", "~")`) |
| Toolchain | Kotlin 2.4.21, Compose Multiplatform 1.12.1, JNA 5.19.1 (`gradle/libs.versions.toml`); Java toolchain 21 (Eclipse Temurin, `jvmToolchain(21)` and `javaHome` in `desktop/app/build.gradle.kts`) |

## 2. How the Linux build works today

One chain, one payload:

```
./gradlew :desktop:app:createDistributable          Compose's jpackage app image: bin/Reflux, lib/app/*.jar, lib/runtime (jlinked Temurin 21)
  -> :desktop:app:packageDesktopArchive             + LICENSE.txt, NOTICE.txt, third-party/, bin/install-desktop-entry
                                                     -> desktop/app/build/release/reflux-<v>-linux-x64.tar.gz
       -> :desktop:app:packageLinuxDeb              unpacks that tar.gz, marks lib/installed-by-package, adds the menu entry
                                                     and icons under lib/share, runs jpackage --type deb --app-image
                                                     -> desktop/app/build/release/reflux-<v>-linux-amd64.deb
```

- **The tarball is already the shared payload.** `PackageLinuxDeb` (`desktop/app/build.gradle.kts`, lines 381 to 470) takes the archive "byte for byte" and gives it to the same Temurin 21 jpackage that made the image ("another one refuses the image"). Whatever Part 8 adds can follow the same rule.
- **Exact commands.** Release workflow, Linux job (`.github/workflows/release.yml`, job `linux`, `runs-on: ubuntu-24.04`): `sudo apt-get install -y -qq fakeroot`, then `./gradlew --no-configuration-cache releaseInfo :desktop:app:packageDesktopArchive :desktop:app:packageLinuxDeb -Preflux.android=false`, then `sha256sum` and (rehearsal) `actions/attest-build-provenance` and `gh attestation verify`. Locally: `tools/ci/linux-check.sh package` in the `tools/ci/Dockerfile` container (Ubuntu 24.04, `openjdk-21-jdk`, the packages in `tools/ci/linux-packages.txt`), which adds `packageLinuxDeb` only where `dpkg-deb` and `fakeroot` exist.
- **Release assembly.** The Windows job of `release.yml` runs `tools/release/release.py build ... --add build/linux/*.tar.gz --add build/linux/*.deb`. `release.py` recognises Linux files by name only: `reflux-(.+)-(linux|windows)-x64.(tar.gz|zip)` and `reflux-(.+)-(linux)-amd64.(deb)` (line 259); a `.deb` gets `{"package": "reflux", "packageVersion": <linuxVersion>, "depends": "libmpv2"}` in the manifest (line 271); `verify` checks a `.deb` is beside a Linux tar.gz and named for the manifest's version (lines 320 to 330). **Any new format needs `release.py`, the manifest schema, `SHA256SUMS`, the attestation step and the website's reader to learn it** (Rule 3 of [Part 8](../PART-8.md#rules): proposed, rehearsed and approved first).
- **Cross-compilation:** none. Each package is built on the OS it is for (the Linux job, the CI container); `PackageLinuxDeb` refuses anything but Linux. Compose and jpackage say the same of themselves ([distribution research](PHASE-0-DISTRIBUTION-RESEARCH.md#f-build-tools)).

## 3. Current-state inventory

| Area | Current implementation | Evidence | Gap |
| --- | --- | --- | --- |
| Linux application build | Compose Multiplatform `compose.desktop.application`, main class `dev.reflux.desktop.MainKt`, `createDistributable` (jpackage app image), not minified | `desktop/app/build.gradle.kts` lines 124 to 158 | x86_64 only (`reflux-<v>-linux-x64`, `amd64`); no ARM64 build or runner |
| JVM runtime | **Bundled**, jlinked from the pinned Temurin 21 toolchain; modules `java.instrument`, `java.naming`, `java.net.http`, `java.security.jgss`, `java.sql`, `jdk.unsupported` (+ Compose's defaults). The runtime has no `java` launcher. JVM option `--add-opens java.desktop/sun.awt.X11=ALL-UNNAMED` on Linux (window class, B-168) | Same file, lines 129 to 143, 122; VERIFICATION.md Phase 1 ("the tarball's runtime has no `java` launcher") | A distribution's own JDK is never used; every format must carry this runtime or prove another works |
| libmpv integration | **Not bundled on Linux.** Loaded at run time by name through JNA: `mpv`, `mpv-2`, `libmpv-2`, `libmpv.so.2`, `libmpv.so.1`, first found wins; the client API subset is "stable, string-based"; the render API (`mpv_render_context_*`) is bound to the same library for the integrated picture (B-084). Missing libmpv: the app runs and names the install command (`LinuxPlaybackSetup`) | `playback/mpv/.../LibMpv.kt` lines 33 to 49; `MpvGlRender.kt` lines 30 to 35, 101; `desktop/app/.../LinuxPlaybackSetup.kt` | Package managers cannot see this dependency: it is declared by hand (`--linux-package-deps libmpv2`); see [dependency matrix](PHASE-0-DEPENDENCY-MATRIX.md#b-libmpv) |
| JNA integration | JNA 5.19.1 jar; its own `libjnidispatch.so` comes from inside the jar (not in the image's file list), so JNA unpacks it at run time. Linux libraries loaded by name: `mpv`, `GL` (GLX), `X11`, `Xext`, `dbus-1`, `c` | `rg "Native.load"` over `desktop/`, `playback/`; the `.deb` contents ([Part 3 contents](../../../../../verification/rc-1-part-3-linux/package/contents.txt)) list no `jnidispatch` | Every `Native.load` is invisible to `dpkg-shlibdeps`, RPM's ELF generator and makepkg |
| Native dependencies | In the image: `lib/app/libskiko-linux-x64.so` (Skia; unpacked at build time, `-Dskiko.library.path=$APPDIR`), the runtime's own `.so` files, `lib/libapplauncher.so`. At run time from jars: `libjnidispatch.so` (JNA), the SQLite JDBC native library (`sqlite-jdbc-3.53.4.0`). From the system: libmpv, libGL/GLX, libX11/libXext, libdbus-1, glibc, ALSA (the runtime's `libjsound`), fontconfig/freetype, and so on | Part 3 `contents.txt`; `Reflux.cfg` (`java-options=-Dskiko.library.path=$APPDIR`); the `.deb`'s `Depends` | Run-time extraction to a temporary folder (JNA, SQLite) matters where `/tmp` or `$HOME` is `noexec` (hardened RHEL); unmeasured |
| Debian packaging | `:desktop:app:packageLinuxDeb`: jpackage `--type deb --app-image` with Reflux's `control`, `copyright`, `preinst`, `postinst`, `prerm`, `postrm` (`desktop/app/packaging/linux/deb/`). Package `reflux`, Section `video`, installs `/opt/reflux`. `Depends`: what jpackage derives from the runtime's libraries **on the build host** (Ubuntu 24.04: `libasound2t64`, `libpng16-16t64`, ... `xdg-utils`, `zlib1g`) plus `libmpv2`. `postinst configure` copies `reflux.desktop` and icons (48 to 512) into `/usr/share`; `prerm remove` deletes them; `postrm` does nothing (remove and purge leave `~/.local/share/reflux`) | `desktop/app/build.gradle.kts` 381 to 470; packaging files; [Part 7 Linux checks](../../../../../verification/rc-1-part-7-release/linux-checks.txt) (control data, lintian counts, `apt-get -s install` on 26.04) | **Lifecycle never run** (Part 7.1 BLOCKED, no root). The menu entry and icons are made by `postinst`, so `dpkg` does not own them (Debian Policy 9.6 expects desktop files to be installed by the package). The package also carries jpackage's own unused `lib/reflux-Reflux.desktop` (`Categories=Unknown`, [Part 5 deb checks](../../../../../verification/rc-1-part-5-linux/deb/deb-checks.txt)). `t64` names refuse Debian 12 and Ubuntu 22.04. Not signed |
| Portable tarball | `reflux-<v>-linux-x64.tar.gz`, `tar --sort=name --mtime=1980-01-01 --owner=0 --group=0 --numeric-owner`; `bin/Reflux`, `bin/install-desktop-entry` (per-user menu entry, `--remove`), licences | `build.gradle.kts` 242 to 302; `packaging/linux/install-desktop-entry` | Needs the distribution's libmpv; no update mechanism; unsigned (SHA-256 and provenance only) |
| Desktop integration | Window class `reflux` (X11 `WM_CLASS`, set through `sun.awt.X11`, CACHY-001); `StartupWMClass=reflux`; **Reflux writes its own per-user entry** at every start when it is an extracted archive (`LinuxDesktopEntry.keep`: `$XDG_DATA_HOME/applications/reflux.desktop` with `X-Reflux-Managed=true`, and `Reflux.desktop` in its folder) and writes none when `lib/installed-by-package` exists (and removes an earlier managed one). X11 only: under Wayland Reflux runs through XWayland; `followKWinResizes` sets the toolkit's non-reparenting switch under KWin on Wayland (B-168) | `LinuxDesktopEntry.kt`, `LinuxWindowClass.kt`, `LinuxWindowManager.kt` | A new package format must place the mark (or Reflux writes a shadowing per-user entry). No AppStream metainfo file exists |
| Hardware acceleration | Integrated picture (`linux-mpv-gl-integrated`): libmpv render API into Skiko's **GLX** OpenGL context, `vo=libmpv`, `opengl-pbo=yes`; `hwdec` = `auto-safe` on NVIDIA, else `vaapi-copy,auto-copy-safe`; `vaapi-device` set to the drawing GPU's render node from `/sys/class/drm` (B-104); a `noformat` filter on Intel (B-159). Fallback: a native X11 child window, `gpu-context` held to X11 contexts (B-058), `vo=gpu-next,gpu,xv,x11` | `DesktopPlatform.kt` lines 173 to 430; `MpvPlayer.kt` 300 to 326 | All decoding and GPU work is **libmpv's and the host driver's**; Reflux only chooses options. VA-API zero-copy is impossible here (GLX, not EGL). Evidence exists only for Intel Arc (physical CachyOS laptop and Ubuntu laptop) and software decoding (VMs, containers) |
| Audio | libmpv `ao=pipewire,pulse,alsa` on Linux, `audio-fallback-to-null=yes` (B-108, B-131). Java's own `libjsound` links ALSA (hence `libasound2t64` in `Depends`) | `MpvPlayer.kt` 322 to 326 | Which outputs exist is the distribution libmpv's build choice |
| Credential integration | `SecretServiceStore` runs **`secret-tool`** (`store`/`lookup`/`clear`, attributes `application reflux entry <name>`, secrets on stdin); without it or without a running Secret Service, sign-ins live for the session only (`session:v1:`, A-09) | `desktop/engine/.../SecretStores.kt` 180 to 245; RELEASE.md "Credentials" | `secret-tool` is a separate package (`libsecret-tools` on Ubuntu, not installed by default); not a declared dependency; the Linux store's round trip has never been tested on a desktop with a keyring (RELEASE.md) |
| Other desktop helpers (run as programs) | Folder dialog: `kdialog` on KDE, else `zenity`, else Swing's `JFileChooser`. Scale: `gsettings`, `xrdb`. Idle inhibition: D-Bus `org.freedesktop.ScreenSaver` through `libdbus-1` (JNA). Links: `java.awt.Desktop.browse`. Controllers: `/dev/input/js*` and event nodes (rumble), no root. Steam shortcuts: writes `userdata/<id>/config/shortcuts.vdf` under `~/.steam/steam`, `~/.local/share/Steam` or the Steam Flatpak's folder | `FolderPicker.kt`, `LinuxDisplayScale.kt`, `DesktopAccessibility.kt`, `LinuxIdleInhibitor.kt`, `gamepad/Linux*.kt`, `steam/SteamShortcuts.kt` | **No XDG desktop portal is used anywhere.** Each helper is optional and has a fallback |
| User data | `$REFLUX_HOME`, else `$XDG_DATA_HOME/reflux`, else `~/.local/share/reflux` | `desktop/engine/.../DesktopEnvironment.kt` `AppDirectories.data` | No package format touches it; that must stay true in every format |
| CI/build environment | `ci.yml`: Linux check on `ubuntu-24.04` with `tools/ci/linux-packages.txt` (libmpv2, ffmpeg, Xvfb, openbox, Mesa); release workflow's Linux job on `ubuntu-24.04`; `tools/ci/Dockerfile` (Ubuntu 24.04) reproduces both | `.github/workflows/ci.yml`, `release.yml`, `tools/ci/` | No Fedora, Arch or Flatpak build environment; no package lifecycle test anywhere in CI |

## 4. Answers to the brief's questions

| Question | Answer | Kind |
| --- | --- | --- |
| Bundled JVM runtime? | Yes: a jlinked Eclipse Temurin 21 in `lib/runtime` | Repository fact |
| `jlink`? | Yes, through Compose's `createDistributable` (`modules(...)`) | Repository fact |
| System JVM? | Never | Repository fact |
| Bundled native libraries? | Skiko's `libskiko-linux-x64.so`, the runtime's libraries, `libapplauncher.so`; JNA's and SQLite's natives are unpacked from jars at run time | Repository fact (image listing); run-time unpacking is the libraries' documented behaviour, not measured here |
| libmpv from the host? | Yes, always on Linux | Repository fact |
| Native libraries loaded dynamically through JNA? | Yes: libmpv, libGL, libX11, libXext, libdbus-1, libc | Repository fact |
| Fixed filesystem paths? | The `.deb` installs to `/opt/reflux` and its menu entry says `Exec=/opt/reflux/bin/Reflux`; the app itself reads `/etc/os-release`, `/sys/class/drm`, `/sys/class/input`, `/dev/input`, `/proc/self/status`, and finds its resources relative to the launcher (`jpackage.app-path`) | Repository fact |
| Per-user desktop integration? | Yes, from an archive (`LinuxDesktopEntry`, `bin/install-desktop-entry`); none from a package | Repository fact |
| Registers desktop entries itself? | Yes (above) | Repository fact |
| Desktop portals? | No | Repository fact |
| Distribution-specific services? | Optional: a Secret Service (through `secret-tool`), the session bus's `org.freedesktop.ScreenSaver`, `zenity`/`kdialog`, `gsettings` | Repository fact |

## 5. Observations for the developer (not defects of a shipped package)

No tracker ID is allocated for these: none is a failure of a released artifact, and each is the developer's to classify (Rule 7 of [Part 8](../PART-8.md#rules)).

1. `LinuxPlaybackSetup`'s KDoc still says Reflux "cannot carry a libmpv of its own ... Reflux ships only LGPL code (DECISIONS.md, 2026-11-18)"; since 2026-11-19 Reflux is GPL-3.0-or-later and a GPL libmpv may be bundled (RELEASE.md). A comment only; the application is frozen.
2. The `.deb`'s menu entry and icons are written by `postinst` rather than shipped as package files: `dpkg -S` cannot name their owner, and a failed `prerm` leaves them. jpackage only installs into its install directory, which is why it was done this way.
3. The `.deb` carries jpackage's unused `lib/reflux-Reflux.desktop` (`Categories=Unknown`, `desktop-file-validate` error), which nothing installs.
4. The openSUSE hint (`sudo zypper install libmpv2`) is untested, and openSUSE Leap 16.0 has no official mpv ([distribution research](PHASE-0-DISTRIBUTION-RESEARCH.md#b4-opensuse)).
5. The Flatpak-relevant limits ([architecture decision](PHASE-0-ARCHITECTURE-DECISION.md#5-what-a-flatpak-needs-from-the-application)): the folder dialog does not use the FileChooser portal; credentials go through the `secret-tool` program rather than libsecret in process; Steam shortcuts need write access to Steam's folder.

## 6. Environments that exist today

| Environment | Kind | What it gives Part 8 |
| --- | --- | --- |
| `Reflux-QA-Ubuntu-26.04` (VirtualBox) | VM | GNOME on Wayland, libmpv 0.41; SSH by key; **no sudo for the agent's sessions** (Part 7.1) |
| `Reflux-QA-CachyOS` (VirtualBox) | VM | KDE Plasma and GNOME on Wayland, CachyOS's mpv; SSH by key; snapshot "clean, before Reflux"; software decoding only |
| The developer's CachyOS laptop | **Physical** | Intel Arc with Mesa, two displays; the only physical Linux GPU evidence (Parts 3, 5, 6) |
| Docker Desktop containers | Containers | Ubuntu 22.04, 24.04, Debian 12, Fedora 41, Arch used before (VERIFICATION.md); **root inside**, so package lifecycles can run there |
| WSL2 Ubuntu 24.04 | VM | Builds and unit tests; not a desktop |
| GitHub-hosted `ubuntu-24.04` runners | CI | The release and check jobs |
| Disk | Host | 77 GB free on 2026-12-11 ([Part 8](../PART-8.md#dependencies)) |

Fedora, Debian 13, RHEL-compatible, openSUSE, Manjaro, EndeavourOS, Bazzite or Fedora Atomic VMs do not exist.

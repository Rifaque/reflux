# RC 1 Part 8, Phase 8.0: native dependencies and runtime

**Status: record of 2026-12-11.** Part of [Phase 8.0](PHASE-0-RESULTS.md). Labels: **[R]** repository fact, **[U]** official upstream source (linked, read 2026-12-11), **[S]** secondary or community source, **[I]** technical inference, **[?]** unknown. Nothing was installed or measured in this phase; package names come from the repository's own evidence or a cited page, never from memory.

## A. JVM

| Question | Finding |
| --- | --- |
| Java version | 21, Eclipse Temurin, from the Gradle toolchain (`JvmVendorSpec.ADOPTIUM`) **[R]** |
| Runtime modules | `java.instrument`, `java.naming`, `java.net.http`, `java.security.jgss`, `java.sql`, `jdk.unsupported`, plus what Compose adds **[R]** |
| `jlink` | Yes, through Compose's `createDistributable` **[R]** |
| Bundled runtime suitable everywhere? | For glibc x86_64 distributions: the same image already starts on Ubuntu 22.04 to 26.04, Debian 12, Fedora 41, Arch and CachyOS (containers, VMs, the physical laptop; VERIFICATION.md) **[R]**. Temurin's Linux x64 build targets an older glibc than any target here **[I]**. For Flatpak, the runtime runs on the Freedesktop runtime's glibc **[I]**; the alternative is Flathub's `org.freedesktop.Sdk.Extension.openjdk21` **[U]** ([extension](https://flathub.org/apps/org.freedesktop.Sdk.Extension.openjdk21), [its README](https://github.com/flathub/org.freedesktop.Sdk.Extension.openjdk)) |
| Distribution JDK instead? | Not recommended: the build pins a vendor and version on purpose (an end-of-life JDK 22 was once picked up; RELEASE.md) and the X11 window class needs `--add-opens java.desktop/sun.awt.X11` on that JDK's internals **[R]**. Fedora, Debian and Arch policies prefer system JDKs only for packages in their own archives, which Reflux's are not **[I]** |
| Architecture | x86_64 only today **[R]**. Temurin 21, Skiko and the distributions' libmpv exist for aarch64 **[I]**, but there is no ARM64 build, runner or test machine **[R]** |
| Startup | jpackage's `bin/Reflux` launcher reads `lib/app/Reflux.cfg` (class path, `java-options`) **[R]**; it locates itself, so the image works from any folder (the tarball) or `/opt/reflux` (the `.deb`) **[R]** |

## B. libmpv

| Question | Finding |
| --- | --- |
| Loading | `LibMpv.loadOrNull()`: `NativeLibrary.addSearchPath` for `compose.application.resources.dir` (Windows' bundled DLL), then `Native.load` with `mpv`, `mpv-2`, `libmpv-2`, `libmpv.so.2`, `libmpv.so.1` in turn **[R]**. On Linux, `mpv` maps to `libmpv.so`; where only the versioned file exists (no `-dev` package), JNA's Linux-specific matching or the explicit `libmpv.so.2` / `libmpv.so.1` names find it **[R]**, **[U]** ([JNA `NativeLibrary`](https://java-native-access.github.io/jna/5.13.0/javadoc/com/sun/jna/NativeLibrary.html): `jna.library.path`, `jna.platform.library.path`, `matchLibrary()` "is very Linux specific"; `addSearchPath` goes "ahead of any system paths") |
| SONAMEs accepted | `libmpv.so.2` (client API 2.x, mpv 0.35 and later) and `libmpv.so.1` (Ubuntu 22.04's 1.109, checked 2026-11-18) **[R]** (RELEASE.md, "Native runtime") |
| SONAMEs shipped today | Arch `mpv 1:0.42.0-3` provides `libmpv.so=2-64` **[U]** ([archlinux.org](https://archlinux.org/packages/extra/x86_64/mpv/)); Fedora 43/44 `mpv-libs` provides `libmpv.so.2()(64bit)`, 0.41.0 **[U]** ([Fedora packages](https://packages.fedoraproject.org/pkgs/mpv/mpv-libs/)); EPEL 10 `mpv-libs` 0.40.0, EPEL 9 0.35.1 (0.37.0 in testing) **[U]** (same site, [EPEL 10.2](https://packages.fedoraproject.org/pkgs/mpv/mpv-libs/epel-10.2.html), [EPEL 9](https://packages.fedoraproject.org/pkgs/mpv/mpv-libs/epel-9.html)); Ubuntu 26.04 `libmpv2` 0.41.0-2ubuntu4 **[U]** ([packages.ubuntu.com](https://packages.ubuntu.com/source/resolute/mpv)); Debian 13 mpv 0.40.0-3+deb13u1 **[U]** ([tracker](https://tracker.debian.org/pkg/mpv)) |
| Minimum version | Not enforced in code: the binding avoids anything newer than the stable string API and the render API (`mpv_render_context_*`, present since well before client API 2.0) **[R]**. `opengl-pbo` and the `noformat` filter are ignored where unsupported (`DesktopPlatform.kt` comments) **[R]**. **Proposed floor for packages: client API 2.x (`libmpv.so.2`), mpv 0.35** **[I]**, the oldest seen in a target repository (EPEL 9); exercised versions are 0.37 (24.04, container), 0.40 (Debian 13 untested), 0.41 (26.04, VM and physical), 0.42 (CachyOS/Arch) |
| Package name vs ABI | Names differ (`libmpv2`, `mpv-libs`, `mpv`, `libmpv2` on openSUSE) and say nothing of the ABI; the SONAME does. RPM and Arch can depend on the SONAME itself (`libmpv.so.2()(64bit)`, `libmpv.so=2-64`), which is the ABI promise mpv makes for its client API **[U]** (the providers above), **[I]** (that this is the better dependency). Debian has no SONAME dependency syntax; `libmpv2` is the package carrying `libmpv.so.2` by Debian's library naming **[I]** |
| Detection by package tools | **Not detected.** Debian Policy 8.6: dependencies come from ELF `NEEDED`; packages "using a shared library (for example using dlopen()) should compute appropriate dependencies ... at build time" **[U]** ([Debian Policy ch. 8](https://www.debian.org/doc/debian-policy/ch-sharedlibs.html)). RPM's generators read ELF attributes of packaged files **[U]** ([rpm-dependency-generators(7)](https://rpm-software-management.github.io/rpm/man/rpm-dependency-generators.7)); a JNA `dlopen` inside the JVM is in no ELF file **[I]**. makepkg's `lib:` autodeps record sonames of files in `LIB_DIRS` and add `lib:` depends only where a provide exists **[U]** ([alpm-soname(7)](https://man.archlinux.org/man/extra/alpm-docs/alpm-soname.7.en)). **Every format must declare libmpv explicitly**, as the `.deb` does with `--linux-package-deps libmpv2` **[R]** |
| Optional components | X11 output (`vo=x11`, `gpu` with X11 contexts) needs a GPL build of mpv (`meson.build`: `x11` requires `gpl`) **[R]** (VERIFICATION.md, workstream 12). The integrated picture needs only the render API and OpenGL; the fallback window needs X11 contexts **[R]**. Audio outputs, VA-API, NVDEC and Vulkan support are the distribution build's options **[I]** |
| Codecs | Decoding is FFmpeg's, inside the distribution's libmpv. **Fedora's `ffmpeg-free` disables the native H.264, HEVC, VC-1 and VVC decoders**; Fedora's own guide sends users to RPM Fusion for "H.264 video files, and HEVC" **[U]** ([Fedora quick docs](https://docs.fedoraproject.org/uk/quick-docs/installing-plugins-for-playing-movies-and-music/)), **[S]** ([guide](https://computingforgeeks.com/rpm-fusion-codecs-fedora/)). openSUSE's mpv needs Packman's FFmpeg for full playback **[S]** ([openSUSE forum](https://forums.opensuse.org/t/packman-discontinued-from-jan-1st-2027-but-heres-your-chance/195731)). Ubuntu, Debian and Arch ship full FFmpeg in their main archives **[I]** (consistent with the container playback of H.264 on Ubuntu, VERIFICATION.md Phase 1) |
| Hardware acceleration | libmpv's and the driver's ([section D](#d-hardware-acceleration)) |
| Flatpak | No libmpv in the Freedesktop runtime **[I]** (the Flathub mpv and Celluloid apps build their own: [io.mpv.Mpv](https://github.com/flathub/io.mpv.Mpv), [Celluloid's manifest](https://github.com/celluloid-player/celluloid/blob/master/README.md) **[S]**). A Reflux Flatpak builds libmpv (GPL, X11 on) in its manifest against the runtime's FFmpeg; from runtime 25.08 the full codecs are the `codecs-extra` extension, "automatically installed along with the runtime" **[U]** ([Freedesktop SDK 25.08 announcement](https://discourse.flathub.org/t/freedesktop-sdk-25-08-0-released/10399)) |

## C. JNA and the other native integrations

| Integration | Mechanism | Required? | Notes |
| --- | --- | --- | --- |
| JNA dispatch library | `libjnidispatch.so` from the JNA jar, unpacked at run time **[R]** (absent from the image's file list) | Required | Unpacked into a cache or temporary folder; a `noexec` mount there breaks it **[I]**; a package could ship it unpacked and set `jna.boot.library.path` **[I]** (a build change, for 8.1) |
| SQLite JDBC | `sqlite-jdbc-3.53.4.0` unpacks its native library at run time **[R]** (jar on the class path), **[I]** (its documented behaviour) | Required (library database) | Same `noexec` consideration |
| Skiko | `libskiko-linux-x64.so` in `lib/app`, `-Dskiko.library.path=$APPDIR` **[R]** | Required | Links freetype, expat, libjpeg, zlib statically (lintian `embedded-library`) **[R]** |
| OpenGL | `Native.load("GL")` for GLX (`glXGetProcAddressARB`) **[R]**; Skiko draws with GLX **[R]** | Required for the integrated picture; without it the fallback window | `libgl1`, `libglx0`, `libglvnd0` in the `.deb`'s `Depends` come from the runtime's own linking **[R]** |
| X11 | `Native.load("X11")`, `"Xext"` (shape, error guard, keyboard layout) **[R]**; AWT's `libawt_xawt.so` **[R]** | Required: Reflux is an X11 client; on Wayland through XWayland **[R]** | No native Wayland path exists **[R]** |
| Vulkan | Not used by Reflux **[R]**; `gpu-next` in the fallback window may use it if the libmpv build has it **[I]** | Optional | — |
| D-Bus | `Native.load("dbus-1")` for `org.freedesktop.ScreenSaver` `Inhibit` (session bus, `DBUS_SESSION_BUS_ADDRESS` or `$XDG_RUNTIME_DIR/bus`) **[R]** | Optional (the screen may blank during playback without it) | — |
| Secret Service | The `secret-tool` program (libsecret), stdin/stdout **[R]** | Optional; without it sign-ins are kept for the session only (A-09) **[R]** | Ubuntu's desktop does not install `secret-tool` (`libsecret-tools`) **[R]** (SecretStores.kt comment). KWallet answers the Secret Service API itself on Plasma 6 **[I]** (CachyOS KDE evidence not recorded for credentials) |
| KDE Wallet | Only as a Secret Service provider **[R]** | Optional | No KWallet-specific code **[R]** |
| File chooser | `kdialog`/`zenity` programs, then Swing **[R]** | Optional (Swing always works outside a sandbox) | No portal **[R]** |
| Display scale | `gsettings`, `xrdb`, XSETTINGS **[R]** | Optional | — |
| Audio | libmpv `ao=pipewire,pulse,alsa`; Java `libjsound` (ALSA) **[R]** | libmpv's outputs optional (falls back to no sound); ALSA's library is a `Depends` of the `.deb` **[R]** | — |
| Controllers | `/dev/input/js*` read, event nodes written for rumble; seat ACLs (`uaccess`), never root **[R]** | Optional | Flatpak: `--device=input` (Flatpak 1.15.6 and later) **[U]** ([sandbox permissions](https://docs.flatpak.org/en/latest/sandbox-permissions.html)) |
| Media access | Plain file paths for local sources; SMB, WebDAV, Jellyfin, Plex over the network **[R]** | Required | Flatpak needs `--share=network` and file access ([architecture decision](PHASE-0-ARCHITECTURE-DECISION.md#5-what-a-flatpak-needs-from-the-application)) |

## D. Hardware acceleration

Reflux chooses options; libmpv, FFmpeg and the driver decode and draw **[R]**.

| Path | Reflux's part | Evidence | Status for Part 8 |
| --- | --- | --- | --- |
| VA-API (Intel, AMD) | `hwdec=vaapi-copy,auto-copy-safe`, `vaapi-device` = the drawing GPU's render node (B-104); copy, not zero-copy, because Skiko draws with GLX **[R]** | Intel Arc, physical (Parts 3, 6, CACHY-011) **[R]**; AMD: none | Intel only, physical; AMD untested |
| Intel two-plane frames | `noformat` filter on Intel (B-159) **[R]** | Physical laptop **[R]** | Fixed and verified (Part 6) |
| NVIDIA NVDEC | `hwdec=auto-safe` when the GL vendor is NVIDIA (CUDA interop with GLX) **[R]** | None recorded | Untested |
| OpenGL | Required for the integrated picture **[R]** | Mesa (physical, VMs with VMSVGA 3D) | — |
| Vulkan | Not used directly | — | Not applicable unless the fallback's `gpu-next` uses it |
| Software decoding | Always available | VMs, containers **[R]** | — |
| Inside Flatpak | Mesa's GL and VA-API drivers come from the runtime's GL extension; Intel's media driver is a separate `org.freedesktop.Platform.VAAPI.Intel` extension **[S]** ([Mozilla bug 1755180](https://bugzilla.mozilla.org/show_bug.cgi?id=1755180)); NVIDIA's from a driver-matched `GL.nvidia` extension **[?]**. Needs `--device=dri` **[U]** | None | Phase 8.5 test |

## E. Audio and desktop integration

| Component | Status | Kind |
| --- | --- | --- |
| PipeWire | First audio output tried | Optional |
| PulseAudio | Second | Optional |
| ALSA | Third; Java's runtime links `libasound.so.2` | Library required (runtime link), output optional |
| Secret Service / GNOME Keyring / KWallet | Through `secret-tool` | Optional, graceful fallback |
| Desktop portals | Not used | — |
| Wayland | Through XWayland only | XWayland required on a Wayland session |
| X11 | Required | — |
| GNOME, KDE Plasma | Both walked in VMs (Ubuntu 26.04 GNOME; CachyOS Plasma and GNOME) and Plasma/Hyprland on the physical laptop (VERIFICATION.md, Parts 5 and 6) | Evidence exists |

## F. Dependency matrix

Mandatory means Reflux does not start or cannot play without it; optional means a feature degrades. Debian names are those in the built `.deb` ([Part 7 checks](../../../../../verification/rc-1-part-7-release/linux-checks.txt)) or the hint (`LinuxPlaybackSetup`). Fedora, Arch and openSUSE names are **unknown** unless a cited page or a repository record gives them.

| Dependency | Purpose | Required/Optional | Loading mechanism | Debian package | Fedora package | Arch package | Flatpak strategy |
| --- | --- | --- | --- | --- | --- | --- | --- |
| libmpv (`libmpv.so.2`, or `.so.1`) | Playback and probing | Mandatory for playback; app starts without it | JNA `dlopen` by name | `libmpv2` (`libmpv1` on 22.04/Debian 11) | `mpv-libs`; dependency on `libmpv.so.2()(64bit)` | `mpv`; dependency on `libmpv.so=2-64` | Built in the manifest (GPL, X11) |
| FFmpeg codecs | Decoding inside libmpv | Mandatory for playback; breadth varies | Linked by libmpv | Pulled by `libmpv2` | `ffmpeg-free` by default (no H.264/HEVC); RPM Fusion `ffmpeg` is a policy decision | Pulled by `mpv` | Runtime FFmpeg + `codecs-extra` (25.08) |
| Java runtime (Temurin 21) | Runs Reflux | Mandatory | Bundled | Bundled | Bundled | Bundled | Bundled from the image, or the openjdk21 SDK extension |
| glibc, libstdc++, libgcc | Runtime, Skiko | Mandatory | ELF `NEEDED` | `libc6`, `libstdc++6`, `libgcc-s1` | unknown (auto-generated by RPM from ELF) | unknown (base system) | Runtime |
| libGL / GLX (glvnd) | Skiko, integrated picture | Mandatory on a desktop | ELF + JNA | `libgl1`, `libglx0`, `libglvnd0` | unknown | unknown | Runtime + GL extension, `--device=dri` |
| libX11, libXext, libXi, libXrender, libXtst, libxcb | AWT, window shape, error guard | Mandatory | ELF + JNA | `libx11-6`, `libxext6`, `libxi6`, `libxrender1`, `libxtst6`, `libxcb1` | unknown | unknown | Runtime, `--socket=x11` |
| fontconfig, freetype, libpng, zlib, brotli, bz2, expat | Fonts and images (runtime) | Mandatory | ELF | `libfontconfig1`, `libfreetype6`, `libpng16-16t64`, `zlib1g`, `libbrotli1`, `libbz2-1.0`, `libexpat1` | unknown | unknown | Runtime |
| ALSA library | Java sound library link | Mandatory (link) | ELF | `libasound2t64` | unknown | unknown | Runtime |
| PipeWire / PulseAudio | Sound | Optional | libmpv | Not declared | Not declared | Not declared | `--socket=pulseaudio` |
| libdbus-1 | Screen-saver inhibition | Optional | JNA | Not declared (present on desktops) | unknown | unknown | Runtime; `--talk-name=org.freedesktop.ScreenSaver` |
| `secret-tool` (libsecret) | Credentials across restarts | Optional | Program | `libsecret-tools`, not declared | unknown | unknown | Bundle `secret-tool`; libsecret then uses the Secret portal **[S]** |
| `zenity` / `kdialog` | Folder dialog | Optional | Program | Not declared | unknown | unknown | Not available; needs the FileChooser portal (application change) |
| `xdg-utils` | jpackage's template dependency | Declared by jpackage | — | `xdg-utils` | unknown | unknown | — |
| `gsettings`, `xrdb` | Display scale | Optional | Program | Not declared | unknown | unknown | Not available; XSETTINGS still works **[I]** |
| `/dev/input` | Controllers, rumble | Optional | Files | — | — | — | `--device=input` |

"unknown" stays until Phase 8.3 and 8.4 build the packages and read what their tools generate: the brief forbids inventing names.

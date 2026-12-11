# RC 1 Part 8, Phase 8.0: distribution research

**Status: research of 2026-12-11.** Part of [Phase 8.0](PHASE-0-RESULTS.md). Every external claim is linked and was read, or found by search, on **2026-12-11**. Labels as in the [dependency matrix](PHASE-0-DEPENDENCY-MATRIX.md): **[R]** repository, **[U]** official upstream, **[S]** secondary or community, **[I]** inference, **[?]** unknown. [Section G](#g-sources-that-could-not-be-read) lists the pages that could not be read and what that leaves unverified.

## A. Debian family

### A1. What exists

The `.deb` ([baseline](PHASE-0-BASELINE.md#3-current-state-inventory)): jpackage-built, `/opt/reflux`, `Depends` derived on Ubuntu 24.04 plus `libmpv2`, menu entry by `postinst`. **[R]**

### A2. Requirements that apply

| Topic | Requirement | Source | Reflux today |
| --- | --- | --- | --- |
| Maintainer scripts | Must be idempotent; exit 0 on success; `postinst configure <version>`, `postrm remove`/`purge`, `old-postrm upgrade <new>` and the abort forms | **[U]** [Debian Policy ch. 6](https://www.debian.org/doc/debian-policy/ch-maintainerscripts.html) | Scripts use `set -e`, handle every documented argument and only copy or delete fixed files: idempotent by reading **[R]**, **[I]**; never run as root ([Part 7.1](../../part-7/PHASE-1-RESULTS.md)) |
| Desktop entries | "The desktop entry files are installed by the packages in the directory /usr/share/applications" | **[U]** [Debian Policy 9.6](https://www.debian.org/doc/debian-policy/ch-opersys.html) | Created by `postinst`, not owned by the package **[R]** |
| Shared-library dependencies | From ELF `NEEDED`; a `dlopen` user "should compute appropriate dependencies ... at build time" | **[U]** [Debian Policy 8.6](https://www.debian.org/doc/debian-policy/ch-sharedlibs.html) | `libmpv2` added by hand **[R]** |
| `/opt` | Debian Policy defers to the FHS; the Policy page itself does not mention `/opt` | **[U]** (same page) | `/opt/reflux`; lintian `dir-or-file-in-opt` accepted because Reflux is not in Debian's archive **[R]** |
| Signing | A standalone `.deb` is not signature-checked by `apt install ./file.deb` **[I]**; trust in apt comes from a signed repository (`Release`/`InRelease`, `signed-by`) **[I]** | Debian's repository format (not read in this phase) | SHA-256 and GitHub attestation **[R]** |

### A3. Releases (2026-12-11)

| Distribution | Current | libmpv | `t64` library names | Source |
| --- | --- | --- | --- | --- |
| Debian 13 "trixie" (stable, 13.8 of 2026-11-21) | Stable | mpv 0.40.0-3+deb13u1 (`libmpv2`) | Yes (`libasound2t64` 1.2.14 in trixie) | **[U]** [debian.org/releases](https://www.debian.org/releases/), [mpv tracker](https://tracker.debian.org/pkg/mpv), [alsa-lib control](https://tracker.debian.org/media/packages/a/alsa-lib/control-1.2.14-1deb13u1) |
| Debian 12 "bookworm" | Oldstable; the releases page calls it "under LTS support" while its table's end date (2026-07-11) has passed: **inconsistent on the page** | `libmpv2` (container check, VERIFICATION.md) | No: refuses the `.deb` **[R]** | **[U]**, **[R]** |
| Ubuntu 26.04 LTS "resolute" | Current LTS | `libmpv2` 0.41.0-2ubuntu4 | Yes | **[U]** [packages.ubuntu.com](https://packages.ubuntu.com/source/resolute/mpv) |
| Ubuntu 24.04 LTS "noble" | Previous LTS | `libmpv2` (container check) | Yes; the `.deb` installs (container) **[R]** | **[R]** |
| Ubuntu 22.04 LTS | Older LTS | `libmpv1` only | No **[R]** | **[R]** |
| Linux Mint 22.3 "Zena" (and 22, 22.1, 22.2) | Current, "supported until April 2029" | Ubuntu's | Base "Ubuntu Noble" (24.04) | **[U]** [linuxmint.com](https://www.linuxmint.com/download_all.php) |
| LMDE 7 "Gigi" | Current Debian edition | Debian's | Base "Debian Trixie" | **[U]** (same page) |
| Pop!_OS 24.04 LTS (COSMIC Epoch 1, 2025-12) | Current | Ubuntu's | Based on Ubuntu 24.04 | **[S]** [UbuntuHandbook](https://ubuntuhandbook.org/index.php/2025/12/pop_os-24-04-released-cosmic-desktop-arm/); one report speaks of a 26.04 base, unresolved |

### A4. Findings

1. **Debian 13 very probably satisfies the existing `.deb`'s `Depends`** **[I]**: trixie has `libmpv2` and the `t64` names Ubuntu 24.04 introduced. Unproven until a container `apt install` runs (Phase 8.2).
2. **Mint 22.x and Pop!_OS 24.04 share the build host's base (Ubuntu 24.04)**, so the same names resolve **[I]**; their desktops (Cinnamon; COSMIC, a Wayland compositor with XWayland) are what is untested.
3. **One `.deb` built on Ubuntu 24.04 can plausibly serve Ubuntu 24.04 and 26.04, Debian 13, Mint 22.x, LMDE 7, Pop!_OS 24.04** **[I]**; Debian 12 and Ubuntu 22.04 would need a second build on an older base (pre-`t64` names, and `libmpv1` on 22.04). Recommendation: leave them to the tarball ([support matrix](PHASE-0-SUPPORT-MATRIX.md)).
4. The `.deb` does not need redesigning. Its open items are the lifecycle (never run), the `postinst`-made menu entry (a Policy point, [architecture decision](PHASE-0-ARCHITECTURE-DECISION.md#4-recommendation)), and the stray jpackage desktop file.

## B. Fedora and the RPM family

### B1. Requirements

| Topic | Requirement | Source |
| --- | --- | --- |
| Automatic dependencies | RPM generates dependencies from file attributes with a "curated set" of generators "such as ELF binaries"; per package `%__requires_exclude`, `%__requires_exclude_from`, `%__provides_exclude`, `%__provides_exclude_from` filter them | **[U]** [rpm-dependency-generators(7)](https://rpm-software-management.github.io/rpm/man/rpm-dependency-generators.7) |
| Consequence for Reflux | The bundled runtime's and Skiko's libraries would be **advertised as Provides** (`libjava.so`, `libawt.so`, ...) unless filtered (`%__provides_exclude_from ^/opt/reflux/.*$`), and their `NEEDED` entries become Requires automatically (which is what Reflux wants for system libraries) **[I]**. libmpv must be an explicit `Requires: libmpv.so.2()(64bit)` **[I]** | from the above |
| Scriptlets | Fedora prefers RPM file triggers "if at all possible" for shared work such as caches | **[S]** search excerpt of [Fedora Scriptlets](https://docs.fedoraproject.org/en-US/packaging-guidelines/Scriptlets/); page not readable, [section G](#g-sources-that-could-not-be-read) |
| `/opt` | Fedora's own packages must not use `/opt` (FHS: add-on software); a third-party RPM may | **[?]** guideline page not readable |
| SELinux | Files under `/opt/reflux` get the default `usr_t`-like labels; a user-session application with no daemon or policy module normally runs unconfined (`unconfined_t`) on Fedora Workstation. Run-time unpacking into `$HOME/.cache` or `/tmp` (JNA, SQLite) and `execmem` by the JVM are the points to check | **[I]** |
| Signing | `rpmsign` with a GPG key; `dnf install ./file.rpm` does not require a signature for a local file by default; repositories (Copr, own) carry the key | **[I]** (`localpkg_gpgcheck`, not read in this phase) |

### B2. Fedora

| Release | State (2026-12-11) | Source |
| --- | --- | --- |
| Fedora 45 | Current, released 2026-11-03 after two slips | **[U]** [Red Hat blog](https://www.redhat.com/en/blog/announcing-fedora-45), **[S]** [Phoronix](https://phoronix.com/news/Fedora-45-Released) |
| Fedora 44 | Supported; end of life about 2027-06 **[S]** | secondary EOL trackers |
| Fedora 43 | **End of life** (reported 2026-12-02) | **[S]** [linuxcompatible.org](https://www.linuxcompatible.org/story/fedora-43-reaches-end-of-life-security-updates-cease-december-2-2026/); Fedora's EOL page not readable |

- libmpv: `mpv-libs` in Fedora itself (0.41.0 on 44 and Rawhide), providing `libmpv.so.2()(64bit)` **[U]** ([packages.fedoraproject.org](https://packages.fedoraproject.org/pkgs/mpv/mpv-libs/fedora-44.html)). mpv moved from RPM Fusion into Fedora in 2022 **[U]** ([review request](https://bugzilla.redhat.com/show_bug.cgi?id=2124244)).
- **Codec gap:** Fedora's FFmpeg is `ffmpeg-free`, without H.264 and HEVC decoders ([dependency matrix](PHASE-0-DEPENDENCY-MATRIX.md#b-libmpv)). A Reflux RPM depending only on Fedora's packages installs and starts, and **will not play most H.264 and HEVC files** until the user swaps to RPM Fusion's `ffmpeg` **[I]**. Hardware decoding through VA-API may still decode them where the GPU can **[I]** (Fedora's Mesa VA-API codec support is also restricted, [?]). This is the policy question Part 8 already names ("libmpv from third-party repositories").
- Fedora KDE Plasma and Fedora Workstation share one package set; one RPM serves both **[I]**; the desktops are separate test targets.

### B3. RHEL, Rocky Linux, AlmaLinux

| Release | State | libmpv | Source |
| --- | --- | --- | --- |
| RHEL 10.1 (2025-11-12), Rocky 10.1, AlmaLinux 10.1 | Current major; no 10.2 found | Not in RHEL; **EPEL 10** `mpv-libs` 0.40.0 | **[U]** [RHEL 10.1 notes](https://docs.redhat.com/en/documentation/red_hat_enterprise_linux/10/html/10.1_release_notes/overview), [Rocky 10.1](https://rockylinux.org/news/rocky-linux-10-1-ga-release), [AlmaLinux 10.1](https://almalinux.org/cs/blog/2025-11-24-almalinux_101_release/), [EPEL 10.2](https://packages.fedoraproject.org/pkgs/mpv/mpv-libs/epel-10.2.html) |
| RHEL 9 and clones | Supported | EPEL 9 `mpv-libs` 0.35.1 (0.37.0 in testing) | **[U]** [EPEL 9](https://packages.fedoraproject.org/pkgs/mpv/mpv-libs/epel-9.html) |

Findings: on EL, libmpv needs **EPEL** (a Fedora-run repository, so "third-party" only in RHEL's terms) and full codecs need RPM Fusion's EL repository **[I]**. One RPM built on Fedora would require newer library versions (glibc symbol versions from the runtime and Skiko are old enough, but RPM's auto-generated `Requires` would name Fedora's sonames, which may not exist on EL) **[I]**: **one RPM for Fedora and EL is not assumed**; EL needs its own build in an EL container (Phase 8.3), as Part 8's plan already says.

### B4. openSUSE

- Tumbleweed carries mpv (0.41.0+git20251221) **[U]** ([software.opensuse.org](https://software.opensuse.org/package/mpv)); **Leap 16.0 has no official mpv** **[U]** (same page: "There is no official package available for openSUSE Leap 16.0"). The `libmpv2` page itself refused access (HTTP 403).
- Full codecs come from Packman **[S]**; a forum thread titled "Packman discontinued from Jan 1st 2027" was found and **not verified** **[S]** ([forum](https://forums.opensuse.org/t/packman-discontinued-from-jan-1st-2027-but-heres-your-chance/195731)). If true, openSUSE's codec route changes in three weeks.
- openSUSE uses RPM but different package names, macros and policies; a Fedora RPM is not an openSUSE package **[I]**. Recommendation: **exploratory**; the tarball (and a Flatpak) serve openSUSE.

## C. Arch family

| Topic | Finding | Source |
| --- | --- | --- |
| libmpv | `extra/mpv 1:0.42.0-3`, `provides: libmpv.so=2-64` | **[U]** [archlinux.org](https://archlinux.org/packages/extra/x86_64/mpv/) |
| Library dependencies | makepkg's autodeps record `lib:` provides for sonames under `LIB_DIRS` and add `lib:` depends only when a provide exists; off with `!autodeps` | **[U]** [alpm-soname(7)](https://man.archlinux.org/man/extra/alpm-docs/alpm-soname.7.en), **[S]** [pacman-dev thread](https://lists.archlinux.org/archives/list/pacman-dev@lists.archlinux.org/thread/2QGC64MLN375SCD2KUNSLGYERVCOVI7X) |
| Consequence | A PKGBUILD repackaging the image under `/opt/reflux` would advertise the runtime's libraries as `lib:` provides unless autodeps are off or the files are outside `LIB_DIRS` **[I]**; libmpv is declared by hand (`depends=('mpv')` or `'libmpv.so'`) **[I]** | — |
| AUR rules | Packages using prebuilt deliverables when sources exist take `-bin`, "an exception to this is with Java" (contested); nothing duplicating an official package; rule-breaking packages "may be deleted without warning" | **[S]** [Arch wiki mirror, 2026-04](https://wikipedia.jakami.de/content/archlinux_en_all_maxi_2026-04/AUR_submission_guidelines), [aur-general](https://lists.archlinux.org/archives/list/aur-general@lists.archlinux.org/message/5QPB2XKEMIMD6NJ5HKDQNNOKLLP3FZVC); the live wiki was not readable |
| Official repositories | Entry is by an Arch package maintainer's choice, not by request of upstream **[I]**; not a Part 8 route | — |
| Versions | `pkgver` cannot hold `-` (Part 8's plan); how `1.0.0rc1` or `1.0.0.rc.1` sorts against `1.0.0` must be checked with `vercmp` in a container (Phase 8.1) **[?]** | wiki not readable |
| Validation and reproducibility | `namcap` and reproducible-builds tooling exist; their pages were not readable **[?]** | — |
| CachyOS | Rebuilds Arch's `core` and `extra` for x86-64-v3, v4 and Zen 4 with its own repositories **[U]** ([CachyOS wiki](https://wiki.cachyos.org/cachyos_repositories/what_are_the_cachyos_repo)): its mpv and FFmpeg are not Arch's binaries | — |
| Manjaro | Unstable synced from Arch several times a day, stable "snapped from testing" about two weeks later, "anything from one to four weeks" **[U]** ([Manjaro wiki](https://wiki.manjaro.org/index.php/Manjaro:A_Different_Kind_of_Beast)); stable updates roughly monthly **[S]** | — |
| EndeavourOS | Uses Arch's repositories directly with a small repository of its own **[I]** (not read in this phase) | — |

Findings: one upstream PKGBUILD is suitable for Arch, EndeavourOS and CachyOS (same names, ABI per soname) **[I]**; Manjaro lags by weeks, so a package built against Arch's current libraries can meet older ones there **[I]**: Reflux's only system ABI dependency of note is `libmpv.so.2`, which both have, so the risk is low but must be tested, never assumed. For a rolling distribution a result names its snapshot: the date, `pacman -Q mpv ffmpeg mesa glibc`, and the kernel.

## D. Flatpak and immutable systems

### D1. Flatpak and Flathub requirements

| Topic | Requirement | Source |
| --- | --- | --- |
| Build from source | "All source available submissions must be built entirely from source code"; "Binary or precompiled files must not be present in the submission pull request"; exceptions "to well-known vendors on a case-by-case basis" | **[U]** [Flathub requirements](https://docs.flathub.org/docs/for-app-authors/requirements) |
| Offline build | "There is no network access during the build process"; every dependency is a declared source | **[U]** (same) |
| **AI-assisted content** | Per the requirements page (read through a summarising fetch, so a paraphrase): AI tools must not open or automate Flathub submission pull requests or write their descriptions or review replies, and **Flathub manifests must not contain AI-generated or AI-assisted content** | **[U]** (same; paraphrase, to be re-read by the developer) |
| Upstream vs third party | A third-party submission is rejected when upstream already provides a Flatpak elsewhere | **[U]** (same) |
| App ID | At least 3, at most 5 components; the domain must be "directly related to the project" and reachable over HTTPS; verification by `/.well-known/org.flathub.VerifiedApps.txt` | **[U]** (same) |
| Metadata | A validating MetaInfo (AppStream) file, a desktop file, an SVG or at least 256 × 256 PNG icon; the licence declared and matching the source | **[U]** (same) |
| Permissions | "Static permissions must be kept to an absolute minimum"; where a portal exists, "using the portal becomes mandatory" | **[U]** (same); [Flathub linter](https://docs.flathub.org/docs/for-app-authors/linter) |
| Sockets | Apps without native Wayland "should use only `--socket=x11`" | **[U]** [Flatpak sandbox permissions](https://docs.flatpak.org/en/latest/sandbox-permissions.html) |
| Devices | `dri` for GL; `input` (controllers) since Flatpak 1.15.6; `all` otherwise | **[U]** (same) |
| D-Bus | Minimal `--talk-name`s; whole-bus access "is a security risk"; the Secret Service name is `org.freedesktop.secrets` | **[U]** (same; linter) |
| Network | `--share=network` | **[U]** (same) |
| Runtime | Freedesktop SDK 25.08: `ffmpeg-full` and `openh264` replaced by `codecs-extra`, installed with the runtime | **[U]** [announcement](https://discourse.flathub.org/t/freedesktop-sdk-25-08-0-released/10399) |
| Java | `org.freedesktop.Sdk.Extension.openjdk21` (jdk-21.0.11), `install.sh` puts a JRE in `/app/jre` | **[U]** [Flathub](https://flathub.org/apps/org.freedesktop.Sdk.Extension.openjdk21), [README](https://github.com/flathub/org.freedesktop.Sdk.Extension.openjdk) |
| Secrets in a sandbox | libsecret 0.20 and later uses the Secret portal (`org.freedesktop.portal.Secret`) when sandboxed; its backend is implemented by GNOME Keyring; KWallet lacked it (KDE bug 466197) | **[S]** [Snapcraft docs](https://snapcraft.io/docs/how-to-guides/snap-development/use-the-secret-portal/), [KDE bug 466197](https://bugs.kde.org/show_bug.cgi?id=466197); current KWallet status **[?]** |

### D2. Bazzite and Fedora Atomic

- Bazzite "is a custom image of Fedora Kinoite (KDE Plasma images) or Fedora Silverblue (GNOME images)" from Universal Blue; its documented order of installation methods puts the Bazaar store (Flatpak) first "for most apps", then Homebrew, containers, AppImage; `rpm-ostree` layering last, "advised to avoid using it if possible" because "layered packages can break future upgrades" **[U]** ([docs.bazzite.gg](https://docs.bazzite.gg/), [Fedora Atomic comparison](https://docs.bazzite.gg/General/Fedora_Atomic_Comparison/), page dated 2026-12-08). Its current Fedora base is not stated there **[?]**.
- So on Bazzite, Silverblue and Kinoite, **Flatpak is the route**; an RPM layered with `rpm-ostree` is possible but discouraged by Bazzite itself, and is not proposed.

### D3. Can Reflux work in the sandbox without application changes?

| Feature | In a Flatpak with minimal permissions | Without application change? |
| --- | --- | --- |
| Start, window | X11 through XWayland, `--socket=x11`, `--device=dri` | Yes **[I]** |
| Playback | libmpv built in the manifest; codecs from the runtime | Yes (the loader finds `/app/lib/libmpv.so.2` on the library path) **[I]** |
| Hardware decoding | Runtime GL extension; Intel media driver extension | Yes, if the extensions are present **[I]** |
| Network sources (Jellyfin, Plex, WebDAV, SMB) | `--share=network` | Yes **[I]** |
| **Local folders** | The folder dialog runs `zenity`/`kdialog` (absent in the sandbox), then Swing's `JFileChooser`, which sees only the sandbox | **No**, unless a static `--filesystem` grant (for example `xdg-videos:ro`, or `home:ro`) is given; the portal route (a picked folder is then reachable, under `/run/user/<uid>/doc/...`) needs the dialog to call the FileChooser portal: **an application change** |
| Remembered folders across restarts | Document-portal paths persist per app **[I]** | Depends on the change above |
| Credentials | `secret-tool` must be bundled; it then uses the Secret portal **[S]**, which works where the portal backend exists (GNOME Keyring); elsewhere Reflux falls back to session-only sign-ins | Yes, degraded where no backend **[I]**; untested |
| Screen-saver inhibition | `--talk-name=org.freedesktop.ScreenSaver` (or the Inhibit portal) | Yes with the talk name **[I]** |
| Controllers, rumble | `--device=input` (Flatpak 1.15.6+) | Yes **[I]** |
| Display scale | `gsettings`/`xrdb` absent; XSETTINGS still read | Partly **[I]** |
| Menu entry | Exported by Flatpak from the manifest; Reflux must write none (the `installed-by-package` mark in the image) | Yes, with the mark **[R]**, **[I]** |
| Steam shortcuts | Writing Steam's `userdata` needs a filesystem grant to Steam's folder | No without a grant: an accepted limitation or a scoped permission |
| Data folder | `$XDG_DATA_HOME` is `~/.var/app/<id>/data`: a Flatpak library is **separate from a tarball or `.deb` library** on the same machine | Behavioural difference to document **[I]** |
| Window class vs app ID | `StartupWMClass=reflux` versus a Flatpak app ID (`dev.rsxdevelops.reflux` if chosen) | Desktop file keeps `StartupWMClass=reflux` **[I]** |

### D4. Update and rollback

Flatpak updates per app and can roll back to an earlier commit (`flatpak update --commit=`) **[I]**; Bazzite's image itself rolls back with `rpm-ostree`, independently of Flatpak apps **[I]**.

## E. Portable formats

| Format | Assessment |
| --- | --- |
| **Tarball (existing)** | Works wherever glibc x86_64, X11/XWayland and a distribution libmpv exist **[R]**; tells the user the libmpv command **[R]**; no updates. Keep as the universal fallback |
| **AppImage** | AppImage's own guidance: build "on a system not newer than the oldest base system", bundle every library "not part of all of the base systems", never bundle `libGL.so.1` (or harfbuzz, freetype) **[U]** ([best practices](https://docs.appimage.org/reference/best-practices.html), [concepts](https://docs.appimage.org/introduction/concepts.html)). For Reflux that means **bundling libmpv and FFmpeg** (the point of the format), which brings the owner's codec exclusion and the GPL source offer into force for every decoder bundled (RELEASE.md); the GPU drivers stay the host's, so VA-API needs the host's driver to match the bundled libva **[I]**; Compose does not produce AppImage **[U]** ([Compose native distributions](https://kotlinlang.org/docs/multiplatform/compose-native-distribution.html)). Benefit over the tarball: no libmpv install. Cost: a libmpv/FFmpeg build chain for Linux, its licence review, an older build base, ~1.5× size **[I]**. **Not recommended in Part 8**; revisit if the Flatpak is not feasible |
| Snap | Out of Part 8's scope (V1.3) **[R]** |

## F. Build tools

| Tool | Facts | Source |
| --- | --- | --- |
| Compose Multiplatform | Linux formats `TargetFormat.Deb`, `TargetFormat.Rpm` (no AppImage); "Cross-compilation is currently not supported"; uses jpackage (JDK 17+); settings `debMaintainer`, `rpmLicenseType`, `appCategory`, `menuGroup`, `appRelease`, `debPackageVersion`, `rpmPackageVersion` | **[U]** [kotlinlang.org](https://kotlinlang.org/docs/multiplatform/compose-native-distribution.html) |
| jpackage 21 | `--linux-package-deps`, `--linux-rpm-license-type`, `--linux-app-release`, `--linux-shortcut`, `--linux-app-category`, `--linux-deb-maintainer`, `--linux-menu-group`, `--linux-package-name`; "Each format must be built on the platform it runs on" | **[U]** [jpackage man page](https://docs.oracle.com/en/java/javase/21/docs/specs/man/jpackage.html) |
| jpackage's own dependency derivation | Not documented on the man page; **observed**: the `.deb`'s `Depends` lists 24 system packages Reflux never named, so jpackage derives them from the image's libraries on the build host **[R]** | [Part 7 checks](../../../../../verification/rc-1-part-7-release/linux-checks.txt) |
| `rpmbuild`, `makepkg`, `flatpak-builder`, `appimagetool` | Each runs on its own family; `makepkg` refuses root; `flatpak-builder` needs a working `bwrap` (privileged container or VM in CI) **[I]** | — |

## G. Sources that could not be read

| Source | Result | What stays unverified |
| --- | --- | --- |
| docs.fedoraproject.org (Packaging Guidelines, Scriptlets, AutoProvidesAndRequiresFiltering, EOL page) | Anubis bot challenge, "Access Denied" | Fedora's exact `/opt`, bundling and scriptlet rules; official EOL dates. RPM's own manual stood in for filtering |
| wiki.archlinux.org (Arch package guidelines, PKGBUILD, AUR submission guidelines, namcap, reproducible builds) | Anubis challenge | `pkgver` characters, `-bin` rule wording, namcap, reproducibility; a 2026-04 offline mirror and man pages stood in |
| software.opensuse.org/package/libmpv2 | HTTP 403 | Whether Tumbleweed's library package is named `libmpv2` |
| docs.flathub.org permissions page | HTTP 404 | The linter page stood in |
| wiki.manjaro.org "Switching Branches" | HTTP 404 | Another Manjaro wiki page stood in |
| Debian Policy ch. 8 | Read in part (truncated) | The `dlopen` sentence was read verbatim; the rest was not used |

These are to be read by the developer in a browser, or rechecked in Phase 8.1, before an implementation choice rests on them.

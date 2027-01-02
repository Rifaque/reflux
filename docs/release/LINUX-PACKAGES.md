# Linux packages

How Reflux is packaged for Linux, how to install each package, what each needs, how to build and verify one, and what is not done yet. It was written in RC 1 Part 8 ([record](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers)); the design is [LINUX-PACKAGE-ARCHITECTURE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/release/LINUX-PACKAGE-ARCHITECTURE.md). The evidence-based level of each distribution is under [Distribution support levels](#distribution-support-levels). This page describes the packages. It does not promise support for a distribution.

**Nothing on this page is published yet.** The packages are built and tested by the release workflow, and reach users only when a release is published. The AppImage and the Flatpak are Beta 4's additions.

**From Beta 5 there are two official Linux downloads:** Reflux Setup and the `.tar.gz` archive (the developer, 2026-12-25; [the plan](LINUX-SETUP.md)). Setup was shown on seven desktops on 2026-12-26, so the other files on this page are not part of Beta 5's downloads. Whoever installed one keeps it, and Setup takes over an RPM, a `.deb` or an Arch package through its own manager. Their build scripts stay until the developer has decided about the Flatpak.

## The files

| File | For | Installs to |
| --- | --- | --- |
| `reflux-<version>-linux-x64.tar.gz` | Any x86_64 Linux with glibc and the distribution's libmpv | Wherever it is extracted |
| `reflux-<version>-linux-amd64.deb` | Ubuntu, Debian and their derivatives (the `t64` generation: Ubuntu 24.04 and later, Debian 13) | `/opt/reflux` |
| `reflux-<version>-linux-x86_64.rpm` | Fedora; Rocky Linux and AlmaLinux 10 with EPEL | `/opt/reflux` |
| `reflux-<version>-linux-x86_64.pkg.tar.zst` | Arch Linux and Arch-based distributions | `/opt/reflux` |
| `reflux-<version>-linux-x86_64.AppImage` | Any x86_64 Linux with glibc and the distribution's libmpv, without installing | One file, wherever it is kept |
| `reflux-<version>-linux-x86_64.flatpak` | Any distribution with Flatpak; brings its own libmpv | `~/.local/share/flatpak` (`--user`) |
| `reflux-<version>-flatpak-libmpv-source.tar.xz` | Not installed: the source of the libraries the Flatpak compiles | |

All hold the same application: every package is made from the archive, byte for byte, with Reflux's own Java runtime inside. Only x86_64 is built.

No Linux file carries a signature of its own. Each is covered by `SHA256SUMS` and by GitHub's build provenance ([Verification](#verification)).

## Installing

| Distribution | Command |
| --- | --- |
| Ubuntu, Debian | `sudo apt install ./reflux-<version>-linux-amd64.deb` |
| Fedora | `sudo dnf install ./reflux-<version>-linux-x86_64.rpm` |
| Rocky Linux, AlmaLinux 10 | `sudo dnf install epel-release && sudo dnf config-manager --set-enabled crb`, then `sudo dnf install ./reflux-<version>-linux-x86_64.rpm` |
| Arch and Arch-based | `sudo pacman -U ./reflux-<version>-linux-x86_64.pkg.tar.zst` |
| Any, one file (AppImage) | `chmod +x reflux-<version>-linux-x86_64.AppImage`, install the distribution's libmpv, run `./reflux-<version>-linux-x86_64.AppImage` |
| Any with Flatpak | `flatpak install --user ./reflux-<version>-linux-x86_64.flatpak`, then `flatpak run dev.rsxdevelops.reflux` or the applications menu |
| Any other (archive) | `tar -xzf reflux-<version>-linux-x64.tar.gz`, install the distribution's libmpv, run `reflux-<version>-linux-x64/bin/Reflux` (and `bin/install-desktop-entry` for a menu entry) |

**Updating**: install the newer file the same way; each package manager replaces the older version. For the AppImage, replace the file; for the Flatpak bundle, `flatpak install --user --reinstall ./reflux-<newer>-linux-x86_64.flatpak`. **Removing**: `sudo apt remove reflux` (or `purge`), `sudo dnf remove reflux`, `sudo pacman -R reflux`. No package ever touches a user's library, settings or downloads (`~/.local/share/reflux` and the folders chosen for downloads); removing them is the user's choice. The AppImage is removed by deleting the file; [its section](#the-appimage) lists what it leaves. The Flatpak: [its section](#the-flatpak).

## What each package needs

| Need | `.deb` | RPM | Arch |
| --- | --- | --- | --- |
| libmpv (playback) | `libmpv2` | `libmpv.so.2()(64bit)`: Fedora's `mpv-libs`; EPEL's on EL 10 | `libmpv.so=2-64`: Arch's `mpv` |
| System libraries for the bundled runtime | Listed by name (computed at build) | Found by RPM from the runtime's files | Listed by name |
| `secret-tool` (keeps server sign-ins across restarts) | Recommended: `libsecret-tools` | Recommended: `/usr/bin/secret-tool` (`libsecret`) | Optional: `libsecret` |
| `notify-send` (tells you about new media) | Recommended: `libnotify-bin` | Recommended: `/usr/bin/notify-send` (`libnotify`) | Optional: `libnotify` |
| Folder dialog | `zenity` or `kdialog` if present; otherwise Reflux's own | Suggested: `zenity` | Optional: `zenity`, `kdialog` |
| A TrueType font | Through the system's `fontconfig` | Through the system's `fontconfig` | `ttf-dejavu` (B-170) |

Reflux depends only on each distribution's **own** repositories (EPEL on EL 10). It never adds or requires a third-party repository.

### Codecs

Reflux plays through the distribution's libmpv, which decodes with the distribution's FFmpeg. What plays therefore depends on the distribution:

- **Fedora** ships `ffmpeg-free`, which leaves out several patented decoders. The codec results in the [Phase 8.3 results](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers) show which. Fedora documents [how to add them from RPM Fusion](https://docs.fedoraproject.org/en-US/quick-docs/installing-plugins-for-playing-movies-and-music/). That is the user's decision, because it adds a third-party repository. Reflux does not require it.
- **EL 10**: EPEL's mpv links EPEL's FFmpeg, with Fedora's omissions. It also installs `noopenh264`, a stub, so **H.264 does not decode** unless the user installs Cisco's OpenH264 themselves.
- **Debian, Ubuntu and Arch** ship a full FFmpeg.

What the bundled decode probe found in containers (every decode in software, 2026-12-11):

| Distribution | Samples decoded | Decoders the engine has |
| --- | --- | --- |
| Ubuntu, Debian, Arch (for comparison) | H.264 8/10-bit, HEVC 8/10-bit, AV1 8/10-bit, VP9 8/10-bit | H264 HEVC AV1 VP9 VP8 MPEG2 MPEG4_PART2 VC1 |
| **Fedora 44, 45** (`ffmpeg-free`) | H.264 **8-bit only**, AV1 8/10-bit, VP9 8/10-bit | H264 AV1 VP9 VP8 MPEG2 MPEG4_PART2: **no HEVC, no VC-1** |
| **Rocky, Alma 10** (EPEL) | **no H.264**, AV1 8/10-bit, VP9 8/10-bit | the same as Fedora |
| openSUSE Tumbleweed (archive, Phase 8.6) | as Fedora | as Fedora |

## Desktop integration

Each package puts Reflux in the applications menu as `reflux.desktop`, with its icon in the hicolor theme. The entry matches the window class `reflux`, so docks group the window with the entry. A Reflux installed by a package writes no per-user entry of its own. A Reflux from the archive writes one when it starts, or `bin/install-desktop-entry` does.

## Troubleshooting

| Symptom | Cause | What to do |
| --- | --- | --- |
| Reflux starts, but Play says playback is not set up | libmpv is missing (archive only; the packages depend on it) | Install the libmpv Reflux names for the distribution (`libmpv2`, `mpv-libs`, `mpv`) |
| A film plays sound but no picture, or does not play at all, on Fedora or EL | Its codec is not in the distribution's FFmpeg | See "Codecs" above |
| Server sign-ins are asked for again after every restart | No `secret-tool`, or no keyring running | Install `libsecret-tools` / `libsecret`; make sure a Secret Service keyring (GNOME Keyring, KWallet) runs in the session |
| A server's or share's films are listed but do not play, and Sources says to sign in again | Its connection was kept by a build from before 2026-12-12, in a keyring without a password, which kept only the first line ([B-171](../BETA-BUG-TRACKER.md#b-171-linux-a-server-or-share-sign-in-kept-in-the-keyring-loses-its-token-when-reflux-restarts)) | Sign in to it again in Sources, once. The new sign-in is kept whole |
| A server sign-in says that this device's secure storage didn't keep it | The session has no usable keyring yet, as after an automatic login on a new account ([B-172](../BETA-BUG-TRACKER.md#b-172-linux-the-first-sign-in-fails-while-the-keyring-asks-for-a-new-keyrings-password)) | With GNOME Keyring, answer its prompt: Reflux waits two minutes for it. On Fedora 45 (`oo7`) no prompt appears under automatic login: log in with your password, which opens the Login keyring, then sign in to the server again. On Debian 13, the first session of a new account cannot store anything: log out and in once |
| After an automatic login, servers are not connected until the keyring's password is given | The keyring has a password, and automatic login does not open it | Give the keyring's password when the desktop asks, then start Reflux again; or log in with your password. Reflux keeps the sign-in meanwhile |
| `dnf` cannot find `libmpv.so.2()(64bit)` on Rocky or Alma | EPEL or CRB is not enabled | The EL 10 commands above |
| `apt` refuses the `.deb` on Ubuntu 22.04 or Debian 12 | Their library names predate the `t64` generation | Use the archive with `libmpv2`/`libmpv1` |
| After installing a package, the menu still opens the archive's Reflux | The archive's Reflux wrote `~/.local/share/applications/reflux.desktop`, which has the package entry's name and takes its place in the menu. The packaged Reflux removes that file when it starts, but the menu never starts it | Run `/opt/reflux/bin/Reflux` once, or delete `~/.local/share/applications/reflux.desktop` |

## The AppImage

The archive's folder, unchanged, in a SquashFS image behind the AppImage project's static runtime ([type2-runtime](https://github.com/AppImage/type2-runtime), release 20251108, pinned by SHA-256 in `tools/packaging/linux/build-appimage.sh`). `appimagetool` is not used: it would do the same concatenation and download its runtime unpinned. The runtime needs no `libfuse2`. It mounts the image through the system's `fusermount`; where FUSE is missing (containers, some hardened systems), run it with `--appimage-extract-and-run`. `desktop/app/packaging/linux/appimage/RUNTIME-NOTICE.txt`, inside the image, states what the runtime links and under which licences.

- **libmpv** is not inside. The AppImage uses the distribution's, as the archive does (`libmpv2`, `mpv-libs`, `mpv`), and so decodes what that distribution's FFmpeg decodes.
- **Data** is where every other package except the Flatpak keeps it: `~/.local/share/reflux`. An existing library is used as it is.
- **Menu entry**: Reflux writes `~/.local/share/applications/reflux.desktop` when it starts, naming the AppImage file, with a copy of its icon in `~/.local/share/reflux`. Start it once again after moving or renaming the file. The same file name is written into the background-check timer and a Steam shortcut.
- **Removing**: delete the file, then `~/.local/share/applications/reflux.desktop`, and turn off background checks first if they were on. `~/.local/share/reflux` holds the library and settings.
- **Secrets and dialogs**: `secret-tool`, `zenity` and `kdialog` are the system's, as for the archive. No portal is used.

## The Flatpak

The application ID is `dev.rsxdevelops.reflux`; the manifest is `desktop/app/packaging/linux/flatpak/dev.rsxdevelops.reflux.json`. The runtime is `org.freedesktop.Platform` 26.08, which its project supports for two years from August 2026. It comes from Flathub, which `flatpak install` adds or asks to add from the bundle's own note; the runtime and its GL and codec extensions are about 1 GB on first install, shared with other applications. Reflux itself is about 80 MB to download and 185 MB installed.

It is **not on Flathub**. Flathub's [requirements](https://docs.flathub.org/docs/for-app-authors/requirements) (read 2026-12-22) say "Flathub manifests must not contain AI-generated or AI-assisted content", require everything to be "built entirely from source code", and require portals over static permissions. This manifest does not meet the first two. A Flathub package would be written by the developer personally and build Reflux from source.

### What the bundle contains

| Contents | Version | Licence | Built |
| --- | --- | --- | --- |
| Reflux and its Kotlin and Java libraries | The release | GPL-3.0-or-later; the libraries' own, in `third-party/` | The archive's files, unchanged |
| Java runtime (jlink) | As in the archive | GPL-2.0 with the Classpath Exception | The archive's files, unchanged |
| mpv (`libmpv`) | 0.42.0 | **GPL-2.0-or-later** (built with X11) | From source |
| libplacebo | 7.387.0 | LGPL-2.1-or-later | From source |
| libass | 0.17.5 | ISC | From source |
| libXpresent | 1.0.1 | MIT (X11) style | From source |
| libsecret and `secret-tool` | 0.21.8 | LGPL-2.1-or-later (the tool is the library's own) | From source |
| `zenity` stand-in (`reflux-portal-chooser.c`) | This repository | GPL-3.0-or-later | From source |

**FFmpeg is not in the bundle.** libmpv uses the runtime's FFmpeg, and patented decoders such as H.264 and HEVC come from the runtime's `codecs-extra` extension, which Flatpak downloads from Flathub. libplacebo is built with its headers-only submodules (glad, jinja, markupsafe, fast_float, Vulkan-Headers).

mpv is a GPL build because its X11 output, which Reflux's Linux player needs, is GPL-only. That is compatible with Reflux's licence; it differs from the LGPL libmpv of the Windows package. The source archive beside the bundle holds every source archive compiled, the manifest and the chooser.

**Where the decoders come from.** Reflux's manifest names the runtime and no codec extension. The runtime declares `org.freedesktop.Platform.codecs-extra` itself, and Flatpak installs it with the runtime, without being asked. This is kept on purpose: a second FFmpeg in the bundle would only repeat it.

- Checked on 2026-12-24 with the candidate's bundle, clean, in an Ubuntu 24.04 container (Flatpak 1.14.6, software decoding): `codecs-extra` 26.08-extra (45.7 MB) was installed by itself, and the bundle's libmpv loaded FFmpeg from it. H.264 and HEVC, each in 8-bit and 10-bit, decoded every frame with their sound. That drove the bundle's libmpv, not Reflux's own screens. An earlier build played H.264 and HEVC from its screens in the Ubuntu virtual machine.
- **Without the extension** Reflux starts, but H.264, HEVC and VC-1 show no picture, and E-AC-3 has no sound. It is missing only when someone blocks it (`flatpak mask`), removes it, or installs with `--no-related`. `flatpak update` brings it back.
- Reflux then says that the format cannot be played, and not how to get the extension back. A clearer message is a possible improvement.
- Not every way of installing a Flatpak has been tried: not a system-wide installation without Flathub, nor a computer that is offline and has the runtime without the extension.

**The licence, source and patent review for Beta 4** (2026-12-24): the versions and licences are those in the table; every source compiled is in the source archive beside the bundle; no FFmpeg and no patented decoder is distributed by the project in this package. The developer approved publishing it on that footing (D-102). The review is the project's own reading of the licences and of what the files contain. It is not a legal opinion, and says nothing of patents in any one country.

### Permissions

| Permission | Why |
| --- | --- |
| `--share=network` | Media servers and shares, artwork and details, accounts, update checks |
| `--socket=x11` | The window; Reflux's runtime and video output are X11 (XWayland on Wayland) |
| `--share=ipc` | Shared memory, which X11 drawing needs |
| `--socket=pulseaudio` | Sound |
| `--device=all` | GPU decoding and drawing, and game controllers (`/dev/input`). The narrower `--device=input` needs Flatpak 1.15.6, newer than Ubuntu 24.04's |
| `--talk-name=org.freedesktop.ScreenSaver` | Keeping the screen on while a film plays |

There is **no filesystem permission**. A folder is chosen in the desktop's own dialog through the FileChooser portal, which gives Reflux that folder alone. Where the desktop has no portal, or a folder on a drive is not offered, grant it by hand, read-only: `flatpak override --user --filesystem=/path/to/films:ro dev.rsxdevelops.reflux`. Downloads to a folder of your choice need it without `:ro`.

Server sign-ins are kept by `secret-tool`, which inside the sandbox uses the Secret portal: an encrypted keyring file in Reflux's own folder, its key held by the desktop's keyring. Reflux has no access to the rest of the keyring. A desktop without that portal keeps no sign-in across restarts.

### Updating, removing, data

- From a bundle: `flatpak install --user --reinstall ./reflux-<newer>-linux-x86_64.flatpak`. A bundle installed this way has no repository to update from, so `flatpak update` updates only the runtime. (Flatpak 1.14.6 also upgrades with a plain `flatpak install --user` of the newer bundle, and answers "already installed" to `--reinstall` of the very bundle that is installed.)
- From the repository (below): `flatpak update dev.rsxdevelops.reflux`. A bundle cannot be installed over it: the bundle is unsigned and the repository's remote requires a signature.
- Remove: `flatpak uninstall --user dev.rsxdevelops.reflux` keeps the library; add `--delete-data` to delete it.
- Data is in `~/.var/app/dev.rsxdevelops.reflux`, **separate from the other packages'** `~/.local/share/reflux`. To bring a library over, with Reflux closed and before first start of the Flatpak: `mkdir -p ~/.var/app/dev.rsxdevelops.reflux/data && cp -a ~/.local/share/reflux ~/.var/app/dev.rsxdevelops.reflux/data/`. Folders are then chosen again, so that the portal grants them.

### Limits

- The background check for new titles uses a systemd user timer, which a sandbox cannot make. It does not run.
- Steam is not visible to the sandbox, so Reflux cannot add itself to it.
- A folder granted by the portal appears to Reflux under `/run/user/<id>/doc/`, not under its own path.

### The Flatpak repository

A repository makes `flatpak update` work. It is a folder of static files signed with a GPG key **that the developer makes and keeps**; the release workflow never has it. No key exists yet and no repository is published.

One time, on the developer's machine:

1. `gpg --quick-generate-key "Reflux Flatpak repository" rsa4096 sign 5y`, with a passphrase.
2. Back up the key (`gpg --armor --export-secret-keys <ID>`) somewhere offline. Without it, users must add the repository again.

For each release, after verifying the bundle (`sha256sum -c`, `gh attestation verify`):

```sh
tools/packaging/linux/flatpak-repo.sh ~/reflux-flatpak-repo reflux-<version>-linux-x86_64.flatpak https://<host>/flatpak <ID>
```

Then upload the folder's whole contents to that address. Keep the folder between releases: it holds the history updates are made from. It needs any static HTTPS host that serves many small files and a few of up to about 80 MB (object storage behind a domain does; GitHub Pages limits a site to 1 GB and a file to 100 MB). Allow about 250 MB for each release kept, and `--prune-depth=3` keeps three. A user then installs with:

```sh
flatpak install --user https://<host>/flatpak/dev.rsxdevelops.reflux.flatpakref
```

## Building

The archive and the `.deb` come from Gradle (`:desktop:app:packageDesktopArchive`, `:desktop:app:packageLinuxDeb`, on Linux; [RELEASE.md](RELEASE.md#desktop-artifacts)). The RPM and the Arch package are made from that archive with Docker. Nothing is installed on the host:

```sh
docker run --rm -v "$PWD:/src:ro" -v "$OUT:/out" fedora:45 \
    bash /src/tools/packaging/linux/build-rpm.sh /out/reflux-<version>-linux-x64.tar.gz /out
docker run --rm -v "$PWD:/src:ro" -v "$OUT:/out" archlinux:latest \
    bash /src/tools/packaging/linux/build-arch.sh /out/reflux-<version>-linux-x64.tar.gz /out
```

The recipes are `desktop/app/packaging/linux/rpm/reflux.spec` and `desktop/app/packaging/linux/arch/PKGBUILD`. The PKGBUILD is a template: `build-arch.sh` fills in the version and checksums and writes the filled-in file beside the package as `reflux-<version>-PKGBUILD`. The release workflow runs the same two commands with each image pinned by digest.

| Format | Version of `1.0.0-rc.1` | Rule |
| --- | --- | --- |
| `.deb` | `1.0.0~rc.1` | first `-` becomes `~` |
| RPM | `1.0.0~rc.1-1` | first `-` becomes `~`; release 1 |
| Arch | `1.0.0rc.1-1` | first `-` removed (pkgver allows no hyphen); pkgrel 1 |

The AppImage and the Flatpak are built on Ubuntu 24.04 from the same archive, so neither skips a check the desktop build makes:

```sh
tools/packaging/linux/build-appimage.sh OUT/reflux-<version>-linux-x64.tar.gz OUT   # squashfs-tools
REFLUX_FLATPAK_INSTALL_DEPS=1 tools/packaging/linux/build-flatpak.sh OUT/reflux-<version>-linux-x64.tar.gz OUT   # flatpak, flatpak-builder, Flathub added for the user
```

The AppImage is byte-for-byte reproducible from the same archive. The Flatpak's commit is (the same commit from two builds in empty work folders), but `flatpak build-bundle` does not pack it into the same bytes each time, so the `.flatpak` file's checksum differs from build to build. The runtime is pinned by branch, not by commit.

All three package managers' versions sort a pre-release before its release; tested with `dpkg --compare-versions`, `rpm.vercmp` and `vercmp` ([Phase 8.1](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/release/LINUX-PACKAGE-ARCHITECTURE.md#3-versions-per-format)).

## Qualification

`tools/packaging/linux/qualify.sh DIR [labels]` builds the RPM and the Arch package from the archive in `DIR`. It then runs `tools/packaging/linux/lifecycle.sh` for every package, each in a disposable container where it is root inside. Nothing is installed on the host. For each package it checks:

- install from the distribution's repositories, and the package manager's own verification;
- the menu entry, which must pass `desktop-file-validate`;
- that every system library the bundled runtime needs is present;
- a start on Xvfb as an ordinary user, with libmpv loaded and probed and no per-user menu entry written;
- upgrade, downgrade, reinstall, removal (the user's data stays), purge, and reinstall;
- that nothing named Reflux is left behind.

The upgrade and downgrade use the same contents under the next pre-release number. `tools/packaging/linux/smoke-portable.sh` starts the AppImage and the installed Flatpak on a virtual display, requires the release's version and a probed libmpv in Reflux's log, and removes the Flatpak again. The workflow runs it for both.

A container proves the package and its dependencies. It proves nothing about a desktop session, a GPU, hardware decoding or sound ([CLAUDE.md](../../CLAUDE.md#testing-environment)).

The release workflow's Linux job runs the lifecycle for Ubuntu 24.04, Fedora 45 and Arch on every push. The full matrix is local:

```sh
tools/packaging/linux/qualify.sh <folder with the archive and the .deb>
```

## Verification

`release.py verify` checks each package beside the archive:

- its name;
- its format (the `.deb`'s `ar` header, the RPM lead `ed ab ee db`, the Zstandard magic `28 b5 2f fd`, the ELF header and `AI\x02` of a type 2 AppImage, the Flatpak bundle's `flatpak` header);
- that a Flatpak has its source archive beside it;
- the package version derived from the release's version;
- its SHA-256 against `SHA256SUMS` and the manifest.

Each file also carries GitHub's build provenance, which the workflow verifies against the repository, the workflow and the commit.

A downloader can check a package with `sha256sum -c SHA256SUMS --ignore-missing` and `gh attestation verify <file> --repo Rifaque/reflux`.

## Not done

- **Flathub**: not submitted, and this manifest is not eligible ([The Flatpak](#the-flatpak)).
- **The signed Flatpak repository**: the script exists; the key and the host are the developer's.
- **openSUSE**: no package. The archive works with openSUSE's own `libmpv2`.
- **ARM64**: not built.
- **Repositories** (apt, dnf, the AUR, Copr): none. Each is a publication that needs its own approval.

## Distribution support levels

These levels date from 2026-12-11 (RC 1 Part 8) and describe evidence, not a promise of any release. B-171 and B-172 were fixed and verified in VMs afterwards (2026-12-12, [history](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-810-sign-ins-in-the-keyring)); the levels were not re-set. They are set conservatively:

- a container lifecycle shows packaging compatibility only;
- a VM desktop run is not physical verification;
- nothing is claimed for a GPU, hardware decoding, audible sound, KWallet or physical hardware;
- a derivative gets no level from its base's tests.

**No row is "Supported"**: Phase 8.0 reserves that word for a desktop VM or physical run that passes, and B-171 fails every keyring-backed sign-in after a restart. The levels below are what the evidence reaches. What the release promises is set at Part 9.

| Distribution | Format | Evidence (Part 8) | Level |
| --- | --- | --- | --- |
| Ubuntu 26.04 LTS | `.deb` | Container lifecycle PASS; **desktop VM** (GNOME, Wayland): lifecycle, menu, local and Jellyfin playback PASS; B-171, B-172 | **Desktop-VM-tested, limited** (B-171). Physical: Part 6 ran Reflux's own build, not this package |
| Ubuntu 24.04 LTS | `.deb` | Container lifecycle PASS; CI on every push | Packaging-tested |
| Debian 13 | `.deb` | Container lifecycle PASS | Packaging-tested |
| Linux Mint 22, Pop!_OS 24.04, Zorin | `.deb` | None of their own | Unverified (expected to work: Ubuntu 24.04 base) |
| Ubuntu 22.04, Debian 12 | archive | Container PASS (archive); `.deb` refused | Best effort (archive) |
| Fedora 45 | RPM | Container lifecycle PASS; CI; **desktop VM** (GNOME, Wayland, SELinux enforcing): lifecycle, menu, local playback PASS; sign-in refused under automatic login (B-172) | **Desktop-VM-tested, limited**: Fedora's codecs (no HEVC, no 10-bit H.264), B-171, B-172 |
| Fedora 44 | RPM | Container lifecycle PASS | Packaging-tested, Fedora's codecs |
| Rocky Linux 10, AlmaLinux 10 (RHEL 10) | RPM | Container lifecycle PASS with EPEL and CRB; no H.264 | Experimental |
| EL 9 | archive | None | Not supported (EPEL 9's mpv 0.35 untested) |
| Arch | Arch package | Container lifecycle PASS (after B-170); CI; **desktop VM** (GNOME, Wayland): lifecycle, menu, local and Jellyfin (HEVC Main10) playback PASS; B-171 | **Desktop-VM-tested, limited** (B-171) |
| CachyOS | Arch package | Container lifecycle PASS. Part 5's VM ran Reflux's archive, not this package | Packaging-tested |
| EndeavourOS | Arch package | None (no image) | Unverified |
| Manjaro | Arch package | Container lifecycle PASS; packages lag Arch | Experimental |
| openSUSE Tumbleweed | archive | Container PASS; fewer codecs | Best effort |
| openSUSE Leap 16 | — | None; no official mpv | Not supported |
| Bazzite, Silverblue, Kinoite | Flatpak | None on these distributions | Unverified |
| Any other glibc x86_64 distribution | archive | — | Best effort |
| ARM64, any distribution | — | No build | Not supported (decision 10) |

A desktop-VM-tested row could become Supported once B-171 is fixed and its own desktop run passes again. RPM distributions do not share one codec set: Fedora's and EL's are measured and documented (this page, "Codecs"), and no other RPM distribution is claimed.

## Publishing later

These steps belong to Part 9, and each one needs the developer's approval:

1. **GitHub release.** The release workflow already builds, attests and verifies the RPM and the Arch package with the rest. Publishing the draft publishes them, and the AppImage and Flatpak with them (the Flatpak after the review above). Whether they go out at all is the [decision recorded in Phase 8.1](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers).
2. **AUR** (`reflux-bin`). An AUR maintainer account with an SSH key does the following:
   1. Clone `ssh://aur@aur.archlinux.org/reflux-bin.git`.
   2. Make the PKGBUILD from `desktop/app/packaging/linux/arch/PKGBUILD`. Name it `reflux-bin` with `provides=('reflux')` and `conflicts=('reflux')`, and make its `source` the release's archive URL and `reflux.desktop`.
   3. Generate `.SRCINFO` with `makepkg --printsrcinfo`.
   4. Build it once in a clean chroot, then push.
   The AUR's own rules should be re-read in a browser first, because automated readers could not reach them in Part 8.
3. **Copr or another dnf repository**: a repository and a key the developer owns, built from `reflux.spec`.
4. **Website**: the download page lists a file once a published record has it ([WEBSITE.md](WEBSITE.md)).

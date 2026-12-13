# Linux packages

How Reflux is packaged for Linux, how to install each package, what each needs, how to build and verify one, and what is not done yet. It was written in RC 1 Part 8 ([closeout](../roadmap/releases/rc-1/part-8/phase-9/PART-8-CLOSEOUT.md)), and its design is [Phase 8.1's architecture](../roadmap/releases/rc-1/part-8/phase-1/PHASE-1-ARCHITECTURE.md). The support level of each distribution is in the [closeout's support matrix](../roadmap/releases/rc-1/part-8/phase-9/PART-8-CLOSEOUT.md#4-distribution-support-matrix). This page describes the packages. It does not promise support for a distribution.

**Nothing on this page is published yet.** The packages are built and tested by the release workflow, and reach users only when a release is published (Part 9).

## The files

| File | For | Installs to |
| --- | --- | --- |
| `reflux-<version>-linux-x64.tar.gz` | Any x86_64 Linux with glibc and the distribution's libmpv | Wherever it is extracted |
| `reflux-<version>-linux-amd64.deb` | Ubuntu, Debian and their derivatives (the `t64` generation: Ubuntu 24.04 and later, Debian 13) | `/opt/reflux` |
| `reflux-<version>-linux-x86_64.rpm` | Fedora; Rocky Linux and AlmaLinux 10 with EPEL | `/opt/reflux` |
| `reflux-<version>-linux-x86_64.pkg.tar.zst` | Arch Linux and Arch-based distributions | `/opt/reflux` |

All four hold the same application: the packages are made from the archive, byte for byte, with Reflux's own Java runtime inside. Only x86_64 is built.

## Installing

| Distribution | Command |
| --- | --- |
| Ubuntu, Debian | `sudo apt install ./reflux-<version>-linux-amd64.deb` |
| Fedora | `sudo dnf install ./reflux-<version>-linux-x86_64.rpm` |
| Rocky Linux, AlmaLinux 10 | `sudo dnf install epel-release && sudo dnf config-manager --set-enabled crb`, then `sudo dnf install ./reflux-<version>-linux-x86_64.rpm` |
| Arch and Arch-based | `sudo pacman -U ./reflux-<version>-linux-x86_64.pkg.tar.zst` |
| Any other (archive) | `tar -xzf reflux-<version>-linux-x64.tar.gz`, install the distribution's libmpv, run `reflux-<version>-linux-x64/bin/Reflux` (and `bin/install-desktop-entry` for a menu entry) |

**Updating**: install the newer file the same way; each package manager replaces the older version. **Removing**: `sudo apt remove reflux` (or `purge`), `sudo dnf remove reflux`, `sudo pacman -R reflux`. No package ever touches a user's library, settings or downloads (`~/.local/share/reflux` and the folders chosen for downloads); removing them is the user's choice.

## What each package needs

| Need | `.deb` | RPM | Arch |
| --- | --- | --- | --- |
| libmpv (playback) | `libmpv2` | `libmpv.so.2()(64bit)`: Fedora's `mpv-libs`; EPEL's on EL 10 | `libmpv.so=2-64`: Arch's `mpv` |
| System libraries for the bundled runtime | Listed by name (computed at build) | Found by RPM from the runtime's files | Listed by name |
| `secret-tool` (keeps server sign-ins across restarts) | Recommended: `libsecret-tools` | Recommended: `/usr/bin/secret-tool` (`libsecret`) | Optional: `libsecret` |
| Folder dialog | `zenity` or `kdialog` if present; otherwise Reflux's own | Suggested: `zenity` | Optional: `zenity`, `kdialog` |
| A TrueType font | Through the system's `fontconfig` | Through the system's `fontconfig` | `ttf-dejavu` (B-170) |

Reflux depends only on each distribution's **own** repositories (EPEL on EL 10). It never adds or requires a third-party repository.

### Codecs

Reflux plays through the distribution's libmpv, which decodes with the distribution's FFmpeg. What plays therefore depends on the distribution:

- **Fedora** ships `ffmpeg-free`, which leaves out several patented decoders. The codec results in the [Phase 8.3 results](../roadmap/releases/rc-1/part-8/phase-3/PHASE-3-RESULTS.md#4-codecs) show which. Fedora documents [how to add them from RPM Fusion](https://docs.fedoraproject.org/en-US/quick-docs/installing-plugins-for-playing-movies-and-music/). That is the user's decision, because it adds a third-party repository. Reflux does not require it.
- **EL 10**: EPEL's mpv links EPEL's FFmpeg, with Fedora's omissions. It also installs `noopenh264`, a stub, so **H.264 does not decode** unless the user installs Cisco's OpenH264 themselves.
- **Debian, Ubuntu and Arch** ship a full FFmpeg.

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

All three sort a pre-release before its release; tested with `dpkg --compare-versions`, `rpm.vercmp` and `vercmp` ([Phase 8.1](../roadmap/releases/rc-1/part-8/phase-1/PHASE-1-ARCHITECTURE.md#3-versions-per-format)).

## Qualification

`tools/packaging/linux/qualify.sh DIR [labels]` builds the RPM and the Arch package from the archive in `DIR`. It then runs `tools/packaging/linux/lifecycle.sh` for every package, each in a disposable container where it is root inside. Nothing is installed on the host. For each package it checks:

- install from the distribution's repositories, and the package manager's own verification;
- the menu entry, which must pass `desktop-file-validate`;
- that every system library the bundled runtime needs is present;
- a start on Xvfb as an ordinary user, with libmpv loaded and probed and no per-user menu entry written;
- upgrade, downgrade, reinstall, removal (the user's data stays), purge, and reinstall;
- that nothing named Reflux is left behind.

The upgrade and downgrade use the same contents under the next pre-release number. A container proves the package and its dependencies. It proves nothing about a desktop session, a GPU, hardware decoding or sound ([CLAUDE.md](../../CLAUDE.md#testing-environment)).

The release workflow's Linux job runs the lifecycle for Ubuntu 24.04, Fedora 45 and Arch on every push. The full matrix is local:

```sh
tools/packaging/linux/qualify.sh <folder with the archive and the .deb>
```

## Verification

`release.py verify` checks each package beside the archive:

- its name;
- its format (the `.deb`'s `ar` header, the RPM lead `ed ab ee db`, the Zstandard magic `28 b5 2f fd`);
- the package version derived from the release's version;
- its SHA-256 against `SHA256SUMS` and the manifest.

Each file also carries GitHub's build provenance, which the workflow verifies against the repository, the workflow and the commit.

A downloader can check a package with `sha256sum -c SHA256SUMS --ignore-missing` and `gh attestation verify <file> --repo Rifaque/reflux`.

## Not done

- **Flatpak**: evaluated and not built (2026-12-11). Flathub requires a manifest written without AI assistance, and the developer decides the channel and the application change for local folders. See [Phase 8.5](../roadmap/releases/rc-1/part-8/phase-5/PHASE-5-RESULTS.md). It is opened again when Flathub's policy changes, when the developer writes the manifest personally, or when the developer chooses another host (D-33, not decided).
- **AppImage**: not built ([Phase 8.6](../roadmap/releases/rc-1/part-8/phase-6/PHASE-6-RESULTS.md)).
- **openSUSE**: no package. The archive works with openSUSE's own `libmpv2`.
- **ARM64**: not built.
- **Repositories** (apt, dnf, the AUR, Copr, Flathub): none. Each is a publication that needs its own approval.

## Publishing later

These steps belong to Part 9, and each one needs the developer's approval:

1. **GitHub release.** The release workflow already builds, attests and verifies the RPM and the Arch package with the rest. Publishing the draft publishes them. Whether they go out at all is the [decision recorded in Phase 8.1](../roadmap/releases/rc-1/part-8/phase-1/PHASE-1-RESULTS.md#4-decisions-that-remain-the-developers).
2. **AUR** (`reflux-bin`). An AUR maintainer account with an SSH key does the following:
   1. Clone `ssh://aur@aur.archlinux.org/reflux-bin.git`.
   2. Make the PKGBUILD from `desktop/app/packaging/linux/arch/PKGBUILD`. Name it `reflux-bin` with `provides=('reflux')` and `conflicts=('reflux')`, and make its `source` the release's archive URL and `reflux.desktop`.
   3. Generate `.SRCINFO` with `makepkg --printsrcinfo`.
   4. Build it once in a clean chroot, then push.
   The AUR's own rules should be re-read in a browser first, because automated readers could not reach them in Part 8.
3. **Copr or another dnf repository**: a repository and a key the developer owns, built from `reflux.spec`.
4. **Website**: the download page lists a file once a published record has it ([WEBSITE.md](WEBSITE.md)).

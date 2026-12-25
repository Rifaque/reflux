# Reflux Setup for Linux

The plan and design of Reflux's graphical installer for Linux: Beta 5's workstream 21 ([scope and criteria](../roadmap/releases/BETA-5.md#linux-04-reflux-setup-for-linux)).

**Status (2026-12-25): investigated and designed. Nothing is built, and nothing here is verified** unless a line says so. The next step is a prototype of the pages that installs nothing; the installation itself starts only when the developer has approved how it looks.

## What is offered

The developer decided on 2026-12-25 that Reflux has two official Linux downloads ([decision](../decisions/DECISIONS.md)):

| File | For |
| --- | --- |
| `reflux-<version>-linux-x64-setup.AppImage` | Everyone: opened, it is Reflux Setup |
| `reflux-<version>-linux-x64.tar.gz` | Whoever installs by hand, and systems Setup does not suit |

The `.deb`, the RPM, the Arch package and the Flatpak are retired as downloads once Setup is verified. The portable AppImage of Beta 4 goes too, since only these two remain. Until then the release workflow keeps building all of them.

## The Windows installer it follows

Read from the source on `beta-5` and the captures of [RC 1 Part 4](../verification/rc-1-part-4-windows/).

- **Technology:** Inno Setup 7.1.1, pinned by version, SHA-256 and publisher (`desktop/app/packaging/windows/inno-setup.properties`). It makes Windows installers only.
- **Source:** `reflux.iss` (what is installed), `install.iss` (what it does to the computer), `pages.iss` (pages and words), `look.iss` (how the controls are painted), `assets/` (from `tools/brand/make-installer-assets.py`).
- **Controls:** Windows' own, painted by Reflux with GDI+. A high-contrast theme, or `/NOSTYLE`, gives Windows' own look.
- **Build:** `:desktop:app:packageWindowsInstaller` packs the Windows zip's own files; `release.yml` checksums and attests the result. It is unsigned.

### Its look, to be reproduced

| Part | Value |
| --- | --- |
| Page | 745 × 540 units, scaled as one. No motion between pages |
| Text | From x = 56. Title at y = 150 (122 on the folder page); lead 344 wide, 16 under the title; small print at y = 396 |
| Type | Segoe UI Semibold 30 and 22 (titles), 10 (buttons); Segoe UI 11 (lead), 10 (switches, field), 9 (small print) |
| Colours | Page `#0A0A0B`, field `#1D1D20`; text `#F5F5F6`, `#B2B2B8`, `#85858C`; error `#F08080` |
| Buttons | One row from the left at y = 450, 46 high, fully round, at least 96 wide. The main one is `#F5F5F6` at 90 % with dark text; the others are white at 8 %. White ring for the keyboard |
| Field | 506 × 44, corners of 12, its edge lit while it has focus |
| Switch | 38 × 22 |
| Progress | 633 × 8 at y = 250, with its percentage at the right of the line above |
| Pictures | The lockup at 56, 46 on each page. Welcome and Finished also have the mark, large at the right, on graphite lit from the top |

### Its pages

1. **Welcome**, in four forms: new ("Your media, played well."), update, the same version again, and an older version over a newer one, where Cancel is the default.
2. **Install Reflux:** the folder, the room it needs, two switches. New installations only.
3. **Reflux is open**, only when it is. Setup never closes it.
4. **Installing**, with what it is doing and how far it is.
5. **Reflux is ready:** Open Reflux, Close.
6. **Reflux wasn't installed**, with the reason, and Back.

## The toolkit: Compose

| | Compose (chosen) | Qt 6 | GTK 4 | Qt Installer Framework |
| --- | --- | --- | --- | --- |
| Same look as Windows | Draws every pixel itself; the drawing code of `look.iss` carries over | Possible with QML | Works against GTK's own look | A native wizard with style sheets; most pages would be replaced |
| Added to the download | Almost nothing: the archive already holds the Java runtime and Compose | Qt's libraries | GTK, or the system's, whose versions differ | Its own runtime |
| Upkeep | The language and toolkit Reflux has | A second of each | A second of each | Its own scripts, and its own record of what it installed |
| Screen readers on Linux | **None** ([B-281](../BETA-BUG-TRACKER.md#b-281-on-linux-no-screen-reader-can-read-reflux)) | Yes | Yes | Yes |
| Wayland | Through XWayland | Native | Native | Native |

Compose's two weak points are Reflux's own on Linux today, so an installer without them would lead to an application with them. The keyboard alone must be enough, and a command line does the same without a window.

**Type.** Microsoft does not allow Segoe UI to be redistributed. [Selawik](https://github.com/microsoft/Selawik) is Microsoft's open replacement for it, under the SIL Open Font License 1.1. It fits: Setup's lines are as wide as in Segoe UI to 0.06 % in the regular weight, and 1.4 to 2 % wider in the semibold (version 1.01, measured 2026-12-25). It is inside the file with its licence, never taken from the system. It has no Cyrillic, Greek or Asian letters, so a folder's name in those is drawn in a font of the system.

## How it is built

**One file, one program.** The Setup AppImage is the Linux archive, unchanged, behind the same pinned AppImage runtime that `build-appimage.sh` uses today. Its `AppRun` starts the archive's own launcher with `--setup`, which opens Setup instead of the library. Nothing is added to the download but Setup's own code and its font (about 0.1 MB), so it should be about as large as today's AppImage (96 MB); to be measured.

| Part, in `:desktop:app` | Holds | Knows nothing of |
| --- | --- | --- |
| `dev.reflux.desktop.setup`, the engine | Detection, ownership, install, update, recovery, removal, the command line | Compose |
| `dev.reflux.desktop.setup`, the pages (`SetupLook`, `SetupPages`) | The pages and their controls | Files and packages: they are given a `SetupView` and send choices through `SetupActions` |

A module of its own was considered. It would need its own launcher and its own copy of what Reflux knows about scales, KWin and tiling compositors (B-063, B-168, B-291), so Setup lives beside them.

The pages are drawn by tests at three scales and in the shapes a tiling desktop gives. The engine is tested against a temporary home folder, and stopped at each step.

### What is found out at the start

| Question | How | If it cannot be told |
| --- | --- | --- |
| Distribution | `ID`, `ID_LIKE`, `VERSION_ID`, `UBUNTU_CODENAME` in `/etc/os-release` | Installing for this user is still offered; no package command is run |
| Tested or not | A list of what passed. A derivative is never counted as its base | Said plainly: "Reflux has not been tested on …" |
| Processor, glibc | `uname`, `gnu_get_libc_version` | Setup does not go on |
| libmpv | Loaded, as Reflux loads it (`LibMpv`), not looked up in a package list | Taken as missing |
| Read-only system | `/run/ostree-booted`, whether `/usr` can be written | Taken as an ordinary system |
| Desktop, session, compositor | `XDG_CURRENT_DESKTOP`, `XDG_SESSION_TYPE`, and what `NIRI_SOCKET`, `SWAYSOCK` and the like say | Nothing depends on it but the log |
| Password agent | Whether `pkexec` is there and an agent answers | The command is shown to copy |

### Installing for this user

Files go to `~/.local/opt/reflux`, or a folder the person chooses. The rules are `install.iss`'s: a list of every file (`install-manifest.txt`), the old files set aside in `.previous` until the new ones are in place, and refusal of a folder with other files in it or of the library's own.

1. One Setup at a time, by a lock the system lets go of when the process ends.
2. The new files are unpacked beside the old, on the same drive, and each is checked against the list.
3. The old folder is renamed to `.previous`, and the new one takes its name. A rename either happens or does not.
4. The menu entry, the icon and the record of this installation are written.
5. `.previous` is deleted.

Stopped anywhere, the next start of Setup finds which step was reached and goes back, or finishes. Before step 3 nothing that was there has changed.

**The menu entry** is `~/.local/share/applications/reflux.desktop`, the name the window's class matches, with an action "Uninstall Reflux". The icon goes into the hicolor theme under `~/.local/share/icons`, at 48 to 512 pixels. Reflux writes such an entry itself when it runs from the archive (`LinuxDesktopEntry`); a mark in `lib` tells it that Setup owns this one.

**Removing** takes away the listed files, the entry, the icon and the background check's timer. `~/.local/share/reflux` stays unless a separate switch, off at first, is turned on and confirmed. Films kept in a folder the person chose are never deleted.

### libmpv

Reflux needs the distribution's libmpv. It is not packed with Setup. The licence would allow it, since Reflux is GPL-3.0-or-later; but a libmpv Reflux bundles for Linux may hold no software decoder for H.264, HEVC, AAC, AC-3, E-AC-3, DTS or TrueHD (the developer, 2026-11-19), and would play less than the distribution's.

Where it is missing, Setup names the package (`libmpv2`, `mpv-libs`, `mpv`) and why. It offers to install that one package through the system's own package manager, after the system's own password prompt (`pkexec`). The command is fixed by Setup and shown before it is run. Setup's window is never run as root, and no repository is ever added. Refused or impossible, the command is shown to copy, and Reflux can still be installed.

### Installing for everyone

**Recommended: not in Beta 5.** Without packages as downloads there are three ways to do it:

| Way | For | Against |
| --- | --- | --- |
| Setup writes `/opt/reflux` itself, as root | One way for each distribution | Files outside every package manager in a place packages use; an update and removal as root to write and keep safe |
| Setup carries a `.deb`, an RPM and an Arch package | The package manager owns the files | Four times the download, or the packages are built and published after all |
| Setup makes the package on the computer | The same, with a small download | Three package formats to write, on systems without the tools for it |

Installing for one person needs no password, is what the Windows installer does, and is the whole of what most people need. The page has no choice of scope until a way has been approved and verified.

## Who owns the Reflux that is there

Setup looks for each kind before it offers anything, and never writes over files it did not put there.

| Found | Known by | What Setup does |
| --- | --- | --- |
| Setup's own | Its record and `install-manifest.txt` | Updates it, puts it back, or removes it |
| `.deb`, RPM, Arch package | `lib/installed-by-package`, then `dpkg -S`, `rpm -qf` or `pacman -Qo` on the launcher | Changes nothing. Says who owns it and shows the command that removes it; the library stays. Then Setup can install |
| Flatpak | `flatpak info dev.rsxdevelops.reflux` | Changes nothing. Its library is apart, in `~/.var/app/dev.rsxdevelops.reflux`; Setup says so |
| Portable AppImage, archive | The managed menu entry's `Exec` | Installs beside it, points the menu entry at the new one, and says where the old one is. Deletes nothing |
| A `reflux.desktop` that Reflux did not write | No `X-Reflux-Managed` in it | Leaves it, and says so |

### Moving people over

- **DEB, RPM, Arch, portable AppImage, archive:** the library is in `~/.local/share/reflux` whichever way Reflux was installed, so the new one opens the same library. Nothing is moved.
- **Flatpak:** the library is in the sandbox's folder, and folders were granted by the portal under other paths. Copying it over, and choosing the folders again, is a step only the person can start. **Not designed yet; needs the developer's decision**, as every change to people's data does.
- **What Beta 4 says about Beta 5:** Reflux looks for the kind of file it was installed from. Where the release has none, Beta 4 says "There is no file for this kind of installation in this release; its page lists them", with a button to that page (`UpdateNotice.kt`). So nothing breaks, and **the release's page has to explain the move**. A Flatpak instead says to run `flatpak update`, which finds nothing.
- **The new file needs a kind of its own** in the release data. Under the present kind `appimage`, a Beta 4 AppImage would call Setup its own replacement.

### What is lost without the packages

- **Fedora, Rocky and Alma:** their own libmpv has no HEVC, and on EL 10 no H.264. The Flatpak was the only Reflux that played both there without another repository.
- **Read-only systems** (Silverblue, Kinoite, Bazzite): the Flatpak was the way that needed no change to the system. The archive runs there only once libmpv has been layered. The Flatpak was never tried on one of them.
- **Updates through the package manager:** there was no repository, so nobody had these.

## Starting it with a double click

**This is the largest open risk.** A browser saves a file without permission to run, and no file can give itself that permission.

| Case | What is known | To be shown in a VM |
| --- | --- | --- |
| GNOME Files, as downloaded | Reported not to start: the file has to be allowed first, in Properties, "Executable as Program" | What Ubuntu 26.04 and Fedora 45 do |
| KDE Dolphin, as downloaded | Has a question of its own that allows and starts a program; reports differ on AppImages | What Plasma 6 does |
| Thunar, Nemo, Caja | Not looked at | Each |
| Allowed to run | Expected to start on each | Each |
| No FUSE | The runtime needs no `libfuse2`, but it does need `fusermount`. `--appimage-extract-and-run` works without | That a file manager's double click reaches the fallback, or says why not |
| No XWayland | Compose cannot open a window | niri, Sway and Hyprland without it: a sentence on the terminal is all there is |

| Way | For | Against |
| --- | --- | --- |
| **A. The AppImage as it is, with the one step shown on the page** | One file, one name, as decided | On GNOME a step before the double click |
| B. The same AppImage inside a small archive, which keeps the permission | GNOME opens an archive with a double click; the program in it then starts with another | Two steps for everyone; another kind of file |
| C. A `.deb` or RPM only to start Setup | A real double click on those systems | The packages that are being retired |

**Recommended: A**, with the step in a picture beside the download. No wording may promise a plain double click where it has not been seen to work.

## Windows, tiles and scales

- An ordinary window with the system's own title bar; never fullscreen, maximised or placed by coordinates.
- It asks for 745 × 540, scaled. Smaller, the page scrolls and the row of buttons stays in sight; larger, the page keeps its measure and the background fills the rest.
- The rules found for Reflux under niri (B-291) are used again: no frame is assumed under an unknown compositor, and the scale is read once more after the window has opened.

## On the website

- **Get Reflux** opens on the visitor's platform; all the others stay one click away. Today's page already does this from the browser's name (`useHere` in `website/src/downloads.jsx`), but does not tell Android TV from a phone, and the button itself always leads to the same address.
- **Android TV:** a browser there usually says "Android" and a model. It is told apart only where it says TV by name; a screen's size decides nothing.
- **Distribution:** some Firefox builds name Ubuntu or Fedora; most browsers say only "Linux". It is used to put a guide first, never to choose a file. There is one file anyway.
- **Linux:** Setup first, the archive beneath. The DEB, RPM, Arch, Flatpak and portable AppImage entries leave the page in the same change that brings Setup, not before. The page is built from the published record, so an older release keeps its files.
- Nothing is published without the developer's approval.

## In the release

| Step | Change | When |
| --- | --- | --- |
| Build | `tools/packaging/linux/build-setup.sh`, from the archive, with `build-appimage.sh`'s pinned runtime | Phase 2 |
| `release.py` | The new name, `kind: "setup"` with `platform: "linux"`, and its format check | Phase 2 |
| Updates | An install kind for Setup, whose notice says to open the newer file | Phase 3 |
| Tests in `release.yml` | Setup's lifecycle without a window in Ubuntu, Debian, Fedora and Arch containers | Phase 3 |
| Checksums and attestation | The same steps, for the two files | Phase 2 |
| Retiring | The `.deb`, RPM, Arch, Flatpak and AppImage steps, and what `release.py` requires of them | Phase 7, after Setup has passed. Published releases are not touched |

## Phases

| Phase | What | State |
| --- | --- | --- |
| 0 | Investigation and design: this page | Written; the double click still to be measured |
| 1 | Prototype: Welcome, Install Reflux, Installing. Installs nothing | Built on `feat/b5-linux-setup` and [walked under three window managers](../verification/VERIFICATION.md#reflux-setups-prototype-under-three-window-managers-headless-in-wsl2-vm-2026-12-25). **Stops for the developer's approval of the look** |
| 2 | The Setup AppImage, its start, FUSE | After approval |
| 3 | Install, update, put back, cancel, recover, remove, for this user | |
| 4 | Menu entry, icon, search, removal | |
| 5 | The missing libmpv, by APT, DNF and Pacman. Installing for everyone, only if approved | |
| 6 | Website | |
| 7 | The whole matrix, security review, retiring the old formats, release | |

## What has to be tested where

A container shows packages and files, never a desktop. A virtual machine is never physical.

| System | Desktop | Where | Shows |
| --- | --- | --- | --- |
| Ubuntu 26.04 | GNOME (Wayland) | VM, exists | The whole lifecycle, double click, launcher |
| CachyOS | KDE Plasma, GNOME | **To be made again:** the VM of RC 1 Part 5 is gone, its installer is still there | The whole lifecycle, double click, launcher |
| A tiling compositor | niri, headless | WSL, as for B-291: not a desktop | Tiles, size, focus |
| Debian, Fedora, Arch | none | Containers | Files, libmpv's package, the command line |
| Fedora | GNOME | **To be made again:** one ran the RPM in RC 1 Part 8 and is gone | Double click, launcher |
| Linux Mint, XFCE, MATE | Cinnamon and others | **VMs are needed** | Double click, launcher |
| Sway, Hyprland, i3 | tiling | **To be added to a VM** | Tiles, size, focus |
| openSUSE, Manjaro, Pop!_OS | | **None** | Not claimed until tried |

Only what passed is named as supported.

## Decisions asked of the developer

1. **The first start on GNOME:** A, the step shown beside the download, is recommended.
2. **Installing for everyone:** recommended to leave out of Beta 5.
3. **The Flatpak's library:** whether Setup may offer to copy it over, or the notes describe how.
4. **Read-only systems and Fedora's codecs:** whether losing the Flatpak there is accepted.
5. **The look**, from the prototype.

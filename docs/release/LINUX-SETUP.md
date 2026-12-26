# Reflux Setup for Linux

The plan and design of Reflux's graphical installer for Linux: Beta 5's workstream 21 ([scope and criteria](../roadmap/releases/BETA-5.md#linux-04-reflux-setup-for-linux)).

**Status (2026-12-26): built, in `beta-5`; not released.** The developer approved the look and the installation's work on 2026-12-25. What was seen where: [What has been shown](#what-has-been-shown). Anything not named there is not claimed.

## What is offered

The developer decided on 2026-12-25 that Reflux has two official Linux downloads ([decision](../decisions/DECISIONS.md)):

| File | For |
| --- | --- |
| `reflux-<version>-linux-x64-setup.AppImage` | Everyone: opened, it is Reflux Setup |
| `reflux-<version>-linux-x64.tar.gz` | Whoever installs by hand, and systems Setup does not suit |

The `.deb`, the RPM, the Arch package, the Flatpak and the portable AppImage of Beta 4 are retired as downloads: the release workflow no longer builds them. What builds them is still in the repository until the developer has decided on [what is lost without them](#what-is-lost-without-the-packages).

## The Windows installer it follows

Read from the source on `beta-5` and the captures of [RC 1 Part 4](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-4-windows).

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
| Distribution | `ID` and `ID_LIKE` in `/etc/os-release` | Installing for this user is still offered; no package command is run |
| Processor, C library, a display | `AppRun`, before anything else: `uname`, glibc's loader at its usual place, `DISPLAY` | Said in the desktop's own dialog and on the terminal; Setup does not go on |
| libmpv | Loaded, as Reflux loads it, not looked up in a package list | Taken as missing |
| Read-only system | `/run/ostree-booted` | Taken as an ordinary system |
| Desktop | `XDG_CURRENT_DESKTOP` | Only whether a desktop shortcut is offered depends on it |
| Someone to ask for a password | Whether `pkexec` is there | The command is shown to copy |

### Installing for this user

Files go to `~/.local/opt/reflux`, or a folder the person chooses. A folder with other files in it, the library's own, the home itself and the like are refused. `SetupEngine` does it, in this order:

1. One Setup at a time, by a lock the system lets go of when the process ends. An unfinished earlier one is put right first.
2. The new files are copied beside the old folder, as `.reflux-new-…`, with a list of each and its SHA-256 (`install-manifest.txt`) and the mark `lib/installed-by-setup`.
3. The copy is started once (`--setup-trial`): a drive that lets nothing run is found here, before anything of the old Reflux has changed.
4. The old folder is renamed to `.reflux-old-…` and the new one takes its name.
5. Files in the old folder that are not on its list are somebody's own and move over. One whose name is taken is kept under another.
6. The menu entry, the shortcut and the record are written, and the old folder is deleted.

A journal in `~/.local/share/reflux-setup` names the step. Stopped before the new folder has its name, the next Setup puts the old Reflux back; after it, it finishes. Cancel works until step 4.

Setup never replaces or removes a Reflux that is open, and never closes it.

**The menu entry** is `~/.local/share/applications/reflux.desktop`, the name the window's class matches, with the action "Uninstall Reflux" and the icon by its path. An entry Reflux did not write is left. Reflux writes such an entry itself when it runs from the archive (`LinuxDesktopEntry`); the mark tells it that Setup owns this one.

**Removing** takes away the listed files, the entry, the shortcut and the background check's timer. The library, settings and downloads stay, and Setup says where. It has no way to delete them.

### libmpv

Reflux needs the distribution's libmpv. It is not packed with Setup. The licence would allow it, since Reflux is GPL-3.0-or-later; but a libmpv Reflux bundles for Linux may hold no software decoder for H.264, HEVC, AAC, AC-3, E-AC-3, DTS or TrueHD (the developer, 2026-11-19), and would play less than the distribution's.

Where it is missing, Setup names the package (`libmpv2`, `mpv-libs`, `mpv`) and why. On Debian's, Fedora's and Arch's families it offers to install that one package through the system's own package manager, after the system's own password prompt (`pkexec`). The command is fixed by Setup and shown before it is run. Setup's window is never run as root, and no repository is ever added. Refused or impossible, the command is shown to copy, and Reflux can still be installed.

### Installing for everyone

A switch on the folder's page, off at first and shown only where there is a way: APT, DNF or Pacman, and `pkexec`. Setup makes the package from its own files (`SetupPackage`), and the package manager installs it with what it needs, after the system's own question. Setup writes nothing outside the home folder.

- The package is what Reflux's packages were: `/opt/reflux`, a menu entry, an icon, the same name and version. It has **no scripts**, and is unsigned.
- It is made in a folder of its own under the temporary folder and deleted afterwards. Between the two it belongs to the person who runs Setup, as any file they would install by hand.
- Setup writes the three formats itself, since a computer without developer tools cannot. Each is installed by its real package manager in the check below.
- A package of the same manager already there is updated, or put back, by that manager when asked. A newer one is not replaced by an older one.
- Not offered on read-only systems, nor by Zypper: neither was tried.

### Repair, reinstall, and the terminal

Opened over a Reflux it installed, Setup offers Update (or, for the same version, Repair as the main button), Repair, Reinstall and Uninstall. `SetupEngine.repair` compares every file with Setup's own by SHA-256; if any is missing or changed, the list itself included, the whole folder is put in place again in the way above. The menu entry is written again in any case. For everyone, the package manager does the four (`SetupEveryone`).

The same four in a terminal are `SetupCommand`, over the same engine: `--terminal` asks, and `--install`, `--update`, `--repair`, `--reinstall`, `--uninstall --yes` name one. `--help` lists the rest. Setup opened from a terminal without a desktop asks there.

**The website's command** is `curl -fsSL https://reflux.rsxdevelops.dev/install.sh | sh`, or with `wget -qO-` where there is no curl ([the script](../../tools/install/install.sh), [how it is filled in](WEBSITE.md#the-install-commands)). It refuses root, another processor and a system without glibc; takes HTTPS only; checks the SHA-256 before anything is opened; unpacks in a folder of its own under `~/.cache`, so it needs neither FUSE nor a `/tmp` that programs may run from; and leaves nothing behind. Cut off on its way, the script does nothing. `--uninstall` uses the installed Reflux's own copy of Setup, without a download.

## Who owns the Reflux that is there

Setup looks for each kind before it offers anything, and never writes over files it did not put there.

| Found | Known by | What Setup does |
| --- | --- | --- |
| Setup's own | Its record and `install-manifest.txt` | Updates it, puts it back, or removes it |
| `.deb`, RPM, Arch package | `lib/installed-by-package`, then `dpkg -S`, `rpm -qf` or `pacman -Qo` on the launcher | Offers to have that manager update it. Otherwise changes nothing, says who owns it and shows the command that removes it; the library stays |
| Flatpak | Its folder under `/var/lib/flatpak` or the home | Changes nothing. Its library is apart, in `~/.var/app/dev.rsxdevelops.reflux`; Setup says so |
| Portable AppImage, archive | The managed menu entry's `Exec` | Installs beside it, points the menu entry at the new one, and says where the old one is. Deletes nothing |
| A `reflux.desktop` that Reflux did not write | No `X-Reflux-Managed` in it | Leaves it, and says so |

### Moving people over

- **DEB, RPM, Arch, portable AppImage, archive:** the library is in `~/.local/share/reflux` whichever way Reflux was installed, so the new one opens the same library. Nothing is moved.
- **Flatpak:** the library is in the sandbox's folder, and folders were granted by the portal under other paths. Copying it over, and choosing the folders again, is a step only the person can start. **Not designed yet; needs the developer's decision**, as every change to people's data does.
- **What Beta 4 says about Beta 5:** Reflux looks for the kind of file it was installed from. Where the release has none, Beta 4 says "There is no file for this kind of installation in this release; its page lists them", with a button to that page (`UpdateNotice.kt`). So nothing breaks, and **the release's page has to explain the move**. A Flatpak instead says to run `flatpak update`, which finds nothing.
- **From Beta 5 on** a package whose release has no file for it says that Reflux comes as Setup, and what to do.
- **Setup is a kind of its own** in the release data (`setup`, for Linux). Under the kind `appimage`, a Beta 4 AppImage would call Setup its own replacement.

### What is lost without the packages

- **Fedora, Rocky and Alma:** their own libmpv has no HEVC, and on EL 10 no H.264. The Flatpak was the only Reflux that played both there without another repository.
- **Read-only systems** (Silverblue, Kinoite, Bazzite): the Flatpak was the way that needed no change to the system. The archive runs there only once libmpv has been layered. The Flatpak was never tried on one of them.
- **Updates through the package manager:** there was no repository, so nobody had these.

## Starting it with a double click

A browser saves a file without permission to run, and no file can give itself that permission. What a double click on it does, seen on 2026-12-26:

| File manager | As downloaded | What opens it |
| --- | --- | --- |
| Dolphin, Plasma 6 | "Would you like to launch this file?" | Launch, then Continue |
| Files, GNOME 51 (Fedora 45) | "Could Not Display" | Properties, "Executable as Program" |
| Files, GNOME 50 (Ubuntu 26.04) | Nothing to be seen | The same |
| Thunar, XFCE | Asks for a program to open it with | Properties, Permissions, "Allow this file to run as a program" |
| Nemo | "Unknown file type" | The permission, not walked |

Setup's command line also ran on Debian 11 (glibc 2.31) and CentOS 7 (2.17), in containers; its window was not tried on either.

Without FUSE the file is unpacked to run (`setup.sh`, containers). Without XWayland it says so.

| Way | For | Against |
| --- | --- | --- |
| **A. The AppImage as it is, with the one step shown on the page** | One file, one name, as decided | On GNOME a step before the double click |
| B. The same AppImage inside a small archive, which keeps the permission | GNOME opens an archive with a double click; the program in it then starts with another | Two steps for everyone; another kind of file |
| C. A `.deb` or RPM only to start Setup | A real double click on those systems | The packages that are being retired |

**Recommended: A**, and the download page says it that way: KDE first, then the step for the others. No wording promises a plain double click where it has not been seen to work.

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
| Build | `tools/packaging/linux/build-appimage.sh ARCHIVE OUT setup`, with the pinned runtime | Built |
| `release.py` | The new name, `kind: "setup"` with `platform: "linux"`, and its format check | Built |
| Updates | An install kind for Setup, whose notice says to open the newer file | Built |
| Tests in `release.yml` | `setup.sh`, the whole life for one person on the runner; `install-command.sh`, the same through the website's command; `setup-packages.sh`, the package for everyone in Ubuntu, Fedora and Arch containers | Run there, passed (2026-12-26) |
| Checksums and attestation | The same steps, for the two files | Built |
| Retiring | The `.deb`, RPM, Arch, Flatpak and AppImage steps are out of the workflow, and `release.py` refuses to add them. Published releases are not touched | Done |

## Phases

| Phase | What | State |
| --- | --- | --- |
| 0, 1 | Investigation, design, the prototype | Done; the look approved 2026-12-25 |
| 2 | The Setup AppImage, its start, FUSE | Built |
| 3, 4 | Install, update, put back, cancel, recover, remove; menu entry and shortcut | Built |
| 5 | The missing libmpv, and installing for everyone, by APT, DNF and Pacman | Built |
| 6 | Website | Built, not published |
| 7 | Desktops, retiring the old formats | Done in virtual machines (2026-12-26). Release: not begun |

## What has been shown

Every system below is a virtual machine or a container on x86-64. **No physical Linux computer has run Setup.** The runs are in [VERIFICATION.md](../verification/VERIFICATION.md#beta-5-reflux-setup-on-linux-2026-12-26).

| Where | Kind | Shown |
| --- | --- | --- |
| Ubuntu 26.04, Fedora 45, Arch Linux | Containers | `setup-packages.sh`, 45 checks each, no failure: the package made for everyone, installed, put back and removed by APT, DNF and Pacman; then the whole life for one person, killed at five moments among it. Again with the terminal and the command: [parity](#parity) |
| Ubuntu 24.04 (WSL2), and CI's runner | VM | `setup.sh`: the whole life for one person, with FUSE |
| Fedora 45, KDE Plasma on Wayland | VM, QEMU | The file as a browser saves it opens by a double click, then Launch and Continue. By keyboard alone: libmpv refused, then installed by DNF; installed; found in the launcher and started; uninstalled there, the library byte for byte as before. Whole at 100, 150 and 200 % |
| Fedora 45, GNOME 51 | VM, QEMU | Opens once "Executable as Program" is on. Installed for everyone through GNOME's own question; found in Activities. Whole at 100, 150 and 200 % |
| Ubuntu 26.04, GNOME 50 | VM, QEMU | The same switch. libmpv by APT; installed for one person; found, started, uninstalled |
| Fedora 45, Sway and i3 | VM, QEMU | Alone on the screen and as a third of it, by keyboard from the first moment; installed. From Sway's launcher Reflux starts |
| Fedora 45, XFCE and MATE | VM, QEMU | Opens once allowed under Permissions; installed; found in the menu under multimedia and started |
| Beside Beta 4's published files | The same VMs | The RPM and the `.deb`: Setup names DNF or APT as the owner, has it take the new package, and the library stays as it was. The Flatpak: named, and none of its 245 files changed. The archive's menu entry: named, and pointed at the new Reflux |

<a id="parity"></a>**The window and the command do the same**, by these runs of 2026-12-26 ([VERIFICATION.md](../verification/VERIFICATION.md#beta-5-setup-in-a-window-and-a-terminal-2026-12-26)): 

| | Linux, window | Linux, command | Windows, window | Windows, command |
| --- | --- | --- | --- | --- |
| Install | Desktops in VMs, above | WSL2 and three containers | VM | VM |
| Update | Pressed over an older version recorded, GNOME 50, VM; Beta 4's packages, above | An older version recorded, in the same four | Pressed over the published Beta 3, VM | From the published Beta 3, VM |
| Repair | Pressed over a changed file, GNOME 50, VM | The same four | Pressed, VM | VM |
| Reinstall | Pressed, GNOME 50, VM | The same four | Pressed, VM | VM |
| Uninstall | Pressed, GNOME 50, VM; desktops above | The same four | Pressed, VM | VM |
| Stopped half-way | Tests | Killed twice, then repaired | The same Setup as the command's | Killed twice, then repaired |
| Library kept | Same SHA-256, in VMs | Same SHA-256 | Folder left; not compared | Same SHA-256 |

"Tests" are `SetupFlowTest` and `SetupEngineTest`, on real files without a desktop. Both sides run the same Setup, so what the command shows about files holds for the window. In the window, Repair, Reinstall and Uninstall were pressed for one person; for everyone they ran by command only.

**Not shown, and not claimed:** Cinnamon (its shell did not start in the test machine; its file manager asks for the permission too), Hyprland, Debian, openSUSE, Mint, Manjaro and Pop!_OS desktops; Arch on a desktop; Beta 4's AppImage and Arch package beside Setup on a desktop; a window moved to a second screen; Fedora's read-only relatives. Under niri the keyboard reaches the window only after a click ([B-298](../BETA-BUG-TRACKER.md)).

## Decisions asked of the developer

Answered on 2026-12-25: the look is approved, and installing for everyone is in, through the package managers ([decision](../decisions/DECISIONS.md)). Open:

1. **The first start on GNOME:** A, the step shown beside the download, is recommended.
2. **The Flatpak's library:** whether Setup may offer to copy it over, or the notes describe how.
3. **Read-only systems and Fedora's codecs:** whether losing the Flatpak there is accepted.

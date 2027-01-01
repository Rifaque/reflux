# Beta 5: scope and criteria

**`0.9.0-beta.5`: its release was ordered on 2026-12-26** ([decision](../../decisions/DECISIONS.md)). Where each channel stands is in [BETA.md](../../release/BETA.md#builds). A release between Beta 4 and the release candidates; Android's `versionCode` is 90038. The developer opened the work on 2026-12-25 and added workstreams 10 to 22. What is shown, and what is still owed, is under [State](#state).

The faults are described in [BETA-BUG-TRACKER.md](../../BETA-BUG-TRACKER.md), the feature in [FEATURE-INVENTORY.md](../../product/FEATURES.md#down-13-share-export-and-manage-several-downloads).

## Workstreams

Fixes and the feature are separate commits on `beta-5`. Fixes come first and can be released without the feature.

| Order | Workstream | Kind | Holds | Depends on |
| --- | --- | --- | --- | --- |
| 1 | Testers' reports from Beta 4 | Fixes | What they find, by severity | Beta 4's test |
| 2 | Playback on the television | Fix | B-251 | The physical Fire TV Stick, and a television whose sound output can be changed |
| 3 | The home network on Android | Fix | B-290: the permission asked for in Reflux | A decision on the target SDK; the notes for Google Play |
| 4 | Focus on the television | Fixes | B-288, B-289 | The physical Fire TV Stick |
| 5 | Small faults on Android | Fixes | B-283, B-284, B-285 | — |
| 6 | Downloads, first part | Feature | DOWN-13: share and export one copy | 3 is not needed; the store's download path stays as it is |
| 7 | Downloads, second part | Feature | DOWN-13: several at once, on every platform | 6 |
| 8 | Downloads: speed | Improvement | Measured first, then decided | — |
| 9 | Playback by touch | Improvement | Small points, to be listed by the developer | — |
| 10 | Settings by subject | Improvement | One category for each subject; whose a setting is; receiver formats together ([SETTINGS.md](../../product/SETTINGS.md)) | — |
| 11 | Sidebar and pinned places | Improvement | A tighter sidebar, pinned places apart, a menu and a picture for each | — |
| 12 | Library toolbar and scrolling | Improvement | Sort, Filter and a magnifier as icons; the wheel works beside a page's rows | — |
| 13 | Linux under niri | Fix | B-291 | niri |
| 14 | Website: Linux and test devices | Fix | Linux in what each platform plays; no model names or private addresses | Published only by the developer |
| 15 | Controllers on Linux | Fix | B-293: a tester found Reflux unusable with a controller on Linux | — |
| 16 | The player's controls | Improvement | PLAY-18 to PLAY-24: layout, volume, touch gestures, jumps, dividers. With them B-294: a click on the picture makes Reflux the active window | — |
| 17 | Collections from the server and from Reflux | Change | LIB-13; nobody makes one by hand any more | — |
| 18 | Recently Added is never nearly empty | Improvement | HOME-13 | — |
| 19 | The episodes of a show | Improvement | DETAIL-7: the page's room is used | — |
| 20 | Sources and pinned places | Improvement | SRC-13: one hierarchy of text, one rhythm of space | — |
| 21 | Reflux Setup for Linux | Feature | LINUX-04: one graphical installer, two official Linux downloads, and a Get Reflux page that opens on the visitor's platform ([design](../../release/LINUX-SETUP.md)) | The look approved by the developer before the installation is built |
| 22 | Setup in a window and a terminal, Linux and Windows | Feature | SETUP-01: install, update, repair, reinstall and uninstall, the same by window and by one command | 21 |

Also owed since Beta 4: a 5 GB copy with the screen off (AC-DOWN-01-1), and the Fire TV cases not tried ([VERIFICATION.md](../../verification/VERIFICATION.md)).

## Fixes: done when

| Issue | Done when | Tested on |
| --- | --- | --- |
| B-251 | Dolby and DTS films start, jump and end 20 times of 20 without a pause nobody asked for; a change of the television's sound output during a film does not leave it paused; headphones pulled out still pause it | Fire TV Stick (physical), the Google TV emulator, a phone |
| B-288 | From a card at least 15 places along a row, Back returns to that card, 10 of 10, in three rows | Fire TV Stick, by remote; `RunTwoFindingsWalkOnDeviceTest` |
| B-289 | Remove puts the focus on Keep, 10 of 10 | Fire TV Stick, by remote |
| B-290 | On Android 17, Reflux says why and asks when a home address is added; allowed, the source is added without a restart; refused, it says how to allow it later. Shown from a new installation, from Beta 3, and **from 90036 and 90037 with the refusal still recorded** | A phone with Android 17 (physical), by the store's own update; Android 16 is not asked |
| B-283 | Reproduced and fixed, or 50 of 50 presses open the show | Nothing Phone (2a) |
| B-284 | Paused, a jump into a line and a change of track each show the right line within a second | Phone and tablet; `SubtitleSeekOnDeviceTest`, paused |
| B-285 | A file that is cut short is called incomplete; one that is gone is still called gone | Unit test, one phone |

## Added on 2026-12-25: what the developer found in use

All of it is in Beta 5. Order: the Fire TV fixes and B-293 first, then the player and collections, then the pages.

### B-293 Controllers on Linux

- **AC-B293-1** The cause is named and shown by a test that fails without the fix.
- **AC-B293-2** One press of a real kernel controller is one step, with and without a second, virtual controller that repeats it.
- **AC-B293-3** A controller at rest moves nothing, from the moment it is connected.
- **AC-B293-4** By controller alone: Home, Movies, Shows, Search, Collections, Downloads, Sources, Settings and Profiles, a sheet and a dialog opened and left, and focus is on something at each step.
- **AC-B293-5** By controller alone in the player: play, jump, volume, a list opened and left.
- **AC-B293-6** The keyboard and the Fire TV's remote pass what they passed before.

### B-294 A click on the player makes Reflux the active window (desktop)

- **AC-B294-1** With another program active, a click on the picture or on the player's controls makes Reflux the active window: its title bar is the active one, and the next key goes to it.
- **AC-B294-2** The same click still plays or pauses, once.
- **AC-B294-3** In a window, maximized, in fullscreen and in the mini-player.
- **AC-B294-4** Nothing but a click does it: not the pointer passing over, not the wheel, not anything the film does.
- **AC-B294-5** On Linux the same is true, by whatever way the window manager gives a clicked window the keyboard.

### PLAY-18 One layout of the player's controls

- **AC-PLAY-18-1** From 560 dp the timeline has a row of its own across the bar; beneath it, playback and the volume are at the left and what is chosen (lists, speed, fullscreen) at the right, in the same order at every width.
- **AC-PLAY-18-2** At 360 × 800, 800 × 360, 1280 × 800, 1920 × 1080 and 3840 × 2160 no control overlaps, is cut off or is under 40 dp (48 dp by touch).
- **AC-PLAY-18-3** On a wide window the bar uses the window's width, within its margins.

### PLAY-19 The volume can be seen

The volume is the system's, as decided before (D-58, D-59); Reflux has none of its own beside it.

- **AC-PLAY-19-1** Muted, low, medium and high have four different speakers.
- **AC-PLAY-19-2** A change made outside Reflux shows on the speaker within a second.
- **AC-PLAY-19-3** The wheel over the picture changes the system's volume, and the level is shown while it changes, controls up or away.
- **AC-PLAY-19-4** The level opens beside the speaker, in the bar; nothing opens over the picture.

### PLAY-20 The volume by finger (phone and tablet)

- **AC-PLAY-20-1** A finger drawn up or down on the right half of the picture changes the device's media volume, with a vertical level at that side that goes away by itself.
- **AC-PLAY-20-2** A tap, a double tap, a drag along the timeline, a sideways drag and a drag from the screen's edge do not change it.

### PLAY-21 The volume by remote, controller and keyboard

- **AC-PLAY-21-1** The volume is reached by moving focus, raised, lowered and muted there, and left again, with a remote, a controller and the arrow keys.
- **AC-PLAY-21-2** Where the system's volume is fixed or cannot be reached, no control pretends to change it.

### PLAY-22 Hold for double speed (phone and tablet)

- **AC-PLAY-22-1** Holding a finger on the picture plays at 2×, with a sign that says so; letting go gives back the speed there was, whichever it was.
- **AC-PLAY-22-2** A tap, a double tap, and a volume drag never start it; leaving the player while holding gives the speed back. (Until Beta 6 a paused film did not either; since [B-365](../../BETA-BUG-TRACKER.md#b-365) it plays while held and is paused again.)

### PLAY-23 A jump shows what it did

- **AC-PLAY-23-1** A jump by key, button, remote, controller or double tap shows its direction and amount at the place on the timeline, and goes away by itself.
- **AC-PLAY-23-2** Quick jumps add up, and what is shown is what the position moved by, at the film's start and end too.

### PLAY-24 Dividers in the player's lists

- **AC-PLAY-24-1** The tabs have a divider between each two, of one size and spacing, or none; the rule holds for every set of tabs.

### LIB-13 Collections from the server and from Reflux

Replaces LIB-09 and LIB-10 as far as making collections goes.

- **AC-LIB-13-1** No screen, menu or key offers to make, rename, reorder or fill a collection.
- **AC-LIB-13-2** A Jellyfin or Plex collection appears with the server's name and those of its works that are in the library.
- **AC-LIB-13-3** Reflux makes a collection only from a franchise its metadata names, with two or more works present, and not where a server's collection has its name, or holds those works and is at least half made of them.
- **AC-LIB-13-4** No two collections shown have the same works, or the same franchise.
- **AC-LIB-13-5** Refreshing twice, renaming on the server, removing on the server and a server that is away each leave what they should, with no double.
- **AC-LIB-13-6** Collections made in an earlier version are kept in the library, and can be opened.
- **AC-LIB-13-7** A source with no collections, an empty one and a library with none each show a page that says so.

### HOME-13 Recently Added is never nearly empty

- **AC-HOME-13-1** Every title added within the window is shown, however many.
- **AC-HOME-13-2** With fewer than eight, the newest before the window follow until there are eight; the whole library, where it has fewer. (Beta 6, [B-385](../../BETA-BUG-TRACKER.md#b-385): until the row is full at the page's width, instead of eight.)
- **AC-HOME-13-3** Newest first throughout, no title twice, the window's edge counted as inside, and the same order each time for equal dates.

### DETAIL-7 The episodes of a show

- **AC-DETAIL-7-1** At 1280, 1920 and 3840 px wide and on a television no region without content is larger than an episode's row, with short and with missing descriptions.
- **AC-DETAIL-7-2** Each episode shows its number, title, length, date and description where the source has them, and nothing in place of what it has not.
- **AC-DETAIL-7-3** The episode in focus and the season it is in can be told at a glance, and every episode is reached by keyboard, controller and remote.

### SRC-13 Sources and pinned places

- **AC-SRC-13-1** Sources and the arrangement of the navigation use at most four text styles each: heading, name, description, and value.
- **AC-SRC-13-2** Everything that could be done there before still can, by pointer, touch, keyboard and remote.
- **AC-SRC-13-3** Nothing is cut off or overlaps at phone, tablet, desktop and television sizes, or at the largest text.

### LINUX-04 Reflux Setup for Linux

Part of Beta 5, and Beta 5 is not released without it (the developer, 2026-12-25). Design, open risks and phases: [LINUX-SETUP.md](../../release/LINUX-SETUP.md). The look was approved on 2026-12-25. Shown on 2026-12-26, in virtual machines, containers and tests: criteria 2, 4 to 6, 8 to 10 and 14. **In part:** 1 (the workflow makes the two files; the page and the attestation come with a release), 3 (the window on an older glibc was not tried; the command line runs from 2.17), 7 (beside the AppImage and the Arch package only in tests), 11 (not moved to another screen), 12 (built and tested, not published) and 13 (read in Beta 4's code; the page comes with the release). What is built and what was seen where: the same page, "What has been shown".

- **AC-LINUX-04-1** The official Linux downloads are the Setup AppImage and the `.tar.gz`, each with its checksum and attestation. The other formats are gone from the page and the workflow, and older releases are untouched.
- **AC-LINUX-04-2** On each desktop named as supported, the file as a browser saved it opens Setup, by the steps shown beside the download and no others.
- **AC-LINUX-04-3** Without FUSE, without XWayland, on another processor or an older glibc, Setup starts another way or says why not.
- **AC-LINUX-04-4** Welcome, Install Reflux and Installing match the Windows captures in layout, colour and words at 100, 150 and 200 %, and the developer has approved them.
- **AC-LINUX-04-5** Installed for one person without a password, Reflux is found by its name in the desktop's launcher, with its icon, and starts from there: seen on the desktop, not read from a file.
- **AC-LINUX-04-6** New, update, again, older, cancelled, full drive, and Setup killed at each step: afterwards either the old Reflux or the new one works, and the library is byte for byte what it was.
- **AC-LINUX-04-7** Beside a `.deb`, RPM, Arch package, Flatpak, AppImage or archive already there, no file of theirs is changed, and Setup says what to do.
- **AC-LINUX-04-8** Uninstalled, nothing of Reflux is left but the library, settings and downloads, and Setup says where they are. It offers no way to delete them.
- **AC-LINUX-04-9** A missing libmpv is named, and installed by the system's own package manager after the system's own prompt. Refused, nothing has changed.
- **AC-LINUX-04-10** Each page is done with the keyboard alone, and the same is done from a command line.
- **AC-LINUX-04-11** In a window, tiled, narrow, at a fractional scale and moved to another screen, on GNOME, KDE Plasma and at least one tiling compositor, nothing is cut off or out of reach.
- **AC-LINUX-04-12** Get Reflux opens on the visitor's platform, says when it does not know, and leaves every platform one click away.
- **AC-LINUX-04-14** For everyone, chosen and not proposed, the system's package manager installs a package Setup made, after the system's own question; it owns every file, updates it and removes it. Refused, or where there is no such manager, nothing has changed and installing for one person is still offered.
- **AC-LINUX-04-13** Reflux from Beta 4, installed in each of the retired ways, leads to a page that says how to change over.

### SETUP-01 Setup in a window and in a terminal, on Linux and Windows

Added by the developer on 2026-12-26 ([decision](../../decisions/DECISIONS.md)). What was shown: [Linux](../../release/LINUX-SETUP.md#parity), [Windows](../../verification/VERIFICATION.md#beta-5-setup-in-a-window-and-a-terminal-2026-12-26).

- **AC-SETUP-01-1** On Linux and on Windows, one command from the website installs Reflux without a file downloaded by hand; on Linux without a desktop.
- **AC-SETUP-01-2** Over an existing Reflux, the window and the command both offer Update (first), Repair, Reinstall and Uninstall, and replace nothing unasked.
- **AC-SETUP-01-3** Each of the four can be named as an argument and then asks nothing, but for uninstalling, which needs a yes.
- **AC-SETUP-01-4** Repair puts back what is missing or changed, the program and the list of files among it. The library, settings and downloads are the same bytes after all four.
- **AC-SETUP-01-5** Another file than the published one is not opened; without a network, with an unknown argument, or stopped in the middle, Reflux is as it was or is put right by the next run.
- **AC-SETUP-01-6** The window and the command run the same Setup, and no operation is written twice.
- **AC-SETUP-01-7** The website shows, for Linux, Setup, the command and the `.tar.gz`; for Windows, Setup, the command and the zip. Nothing of it appears before a release that has them.

## B-290: the decision that is asked for

**Way B is built (2026-12-26);** when target 37 comes is still the developer's decision. Reflux targets Android 16 (36), runs from Android 8 (26), and does not declare the local network permission.

What Android says ([local network permission](https://developer.android.com/privacy-and-security/local-network-permission), [changes for apps that target Android 17](https://developer.android.com/about/versions/17/behavior-changes-17), read 2026-12-25):

- **Target 36:** an app with the internet permission has the home network without asking, and is told neither to declare the permission nor to ask for it. That holds for a new installation of Reflux and for an update from Beta 3. A phone that had 90035 or 90036 keeps the refusal it recorded then.
- **Target 37:** the home network is closed until the viewer allows it, in the group "Nearby devices". A blocked connection usually ends as a timeout, so Reflux has to look at the permission and not at the error. Android 16 and older are not affected.
- **Both ways of finding a server are covered:** discovery and an address typed by hand. The page does not say how VPN addresses are treated; on the phone one worked while the home network was refused.
- **Target 37 brings more:** a large screen no longer honours a fixed orientation or size, sound in the background needs a service of the right kind, and native libraries loaded by path have to be read-only. Each needs a check of its own on a phone, a tablet and a television.
- **Google Play** asks for target 36 today; no date for 37 was found.

| Way | For | Against |
| --- | --- | --- |
| A. Target 37 now, declare and ask | The lasting answer; Reflux's own question, already written (SRC-10) | Every tester on Android 17 is asked, those without the fault too; all of target 37's changes come into a beta that is nearly finished |
| **B. Stay on 36 in Beta 5; where Android 17 has refused, say so and open Reflux's page in Android's settings. Target 37 as a piece of work of its own, after it** | Small; only those with the fault see it; no new question for the others | One switch by hand, once. Whether the refusal can be read while the permission is not declared has to be shown on the phone first |
| C. Leave it to the notes | Nothing to build | The viewer sees "Nothing answered" and no reason |

**Recommended: B.** If the phone shows that the refusal cannot be read under target 36, the same words are offered on Android 17 whenever a home address does not answer.

**Proposed criterion, in place of the one above:** on Android 17, updated from 90036 and from 90037 with the refusal recorded, adding a home address says that Android is keeping Reflux from the home network and opens the right page of the settings; once allowed, the same address is added without a restart. A new installation, an update from Beta 3, and Android 16 and older see nothing new. Discovery, an address typed by hand and one reached through a VPN are each tried. Shown on a phone with Android 17, by the store's own update.

## The feature: sharing, export and several at once

The criteria are AC-DOWN-13-1 to 13-12. Until 2026-12-27 they and the feature were numbered DOWN-10, which [the rules for network, battery and space](../../product/FEATURES.md#down-10-rules-for-network-battery-and-space) had already; records and commits from before say DOWN-10 for both. What holds for all of them:

- **Where copies are kept does not change.** They stay in Reflux's own storage, and none is moved.
- **Android, one copy:** Play; Share, through a content address with a permission that ends; Export, to a place chosen in Android's own file picker (Storage Access Framework).
- **Several at once:** films and episodes are chosen together, with one action to share, export or delete, progress for the whole and a result for each file.
- **Windows and Linux:** show a copy in the file manager, and export to a chosen folder.
- **Television:** export and delete by remote, where the system has a picker; where it has none, the action is not offered.

Risks: a file system that refuses files over 4 GB; an application that cannot take what is shared; a drive pulled out during an export; Fire OS without a file picker. Each is looked at before the screens are designed.

## State

As of 2026-12-26.

| Workstream | State | Still owed |
| --- | --- | --- |
| 1 Testers' reports | None received | — |
| 2 B-251 | Fixed; the criterion is met on the Fire TV Stick: 20 of 20 for each of five films, in two full passes of the final build of that day (`9a5b30c7`) | A receiver; a television's own menu; the Google TV emulator; headphones on a phone |
| 3 B-290 | Built, by way B: a home address that does not answer on Android 17 says that Android may be keeping Reflux from the home network, and opens Reflux's page in Android's settings. The target stays 36; no permission is added | A phone with Android 17; target 37, as work of its own |
| 4 B-288, B-289 | Fixed; both criteria met on the Fire TV Stick | — |
| 5 B-283, B-284, B-285 | B-283: 50 of 50 on the Nothing Phone (2a), where it was seen, on the Fire TV Stick and on an emulator; what had looked like it in the walk was B-295, fixed. B-284 and B-285 fixed, B-284 shown on the phone and the Pad 7, B-285 on the Fire TV Stick and the phone emulator | B-285 on a phone: a film cut short, and one that is gone |
| 6 and 7 DOWN-13 | Built on every platform | [Below](#the-feature-what-is-shown) |
| 8 Speed of downloads | Measured on the Fire TV Stick (2026-12-26): Reflux takes no longer than the barest copy of the same file ([numbers](../../verification/VERIFICATION.md#speed-of-downloads-2026-12-26)). Nothing was changed | Over a real network; a phone, a tablet and a drive |
| 9 Playback by touch | **Not started**: no list | The developer's list |
| 10 Settings | Built; every category opened and left by remote on the Fire TV Stick | A phone and a tablet by hand |
| 11 Sidebar | Built; a pinned place's menu used by remote on the Fire TV Stick | A desktop by hand |
| 12 Toolbar and scrolling | Built | A mouse wheel and a finger by hand |
| 13 niri | Fixed in a headless session (VM) | niri on a physical computer |
| 14 Website | Changed and checked on the branch; not published | Publication |
| 15 Controllers on Linux (B-293) | Fixed; shown in a Linux VM with controllers the kernel reports, and in the real window there | A controller in the hand on a Linux computer |
| 16 The player's controls | PLAY-18 to PLAY-24 built, with their tests; the remote's part shown on the Fire TV Stick, whose volume over HDMI is the television's, so that no volume is offered there; the finger's part (volume, 2× held) on the phone and the Pad 7. B-294 fixed: [the tracker](../../BETA-BUG-TRACKER.md) | — |
| 17 to 20 | Built, with their tests ([criteria](#added-on-2026-12-25-what-the-developer-found-in-use)). Collections walked by controller in a Linux VM | A look by the developer, in a real library |
| 21 Reflux Setup for Linux | Built; the two downloads are the only Linux files the workflow makes ([what was shown](../../release/LINUX-SETUP.md#what-has-been-shown)) | A physical Linux computer; the open decisions there |
| 22 Setup in a window and a terminal | Built. The command's whole life shown on Windows 11 (VM), Ubuntu 24.04 (WSL2), and Ubuntu 26.04, Fedora 45 and Arch (containers); the window's on Windows 11 and Ubuntu 26.04 (VMs) ([record](../../release/LINUX-SETUP.md#parity)) | The Linux window's four for everyone, with a password; the published addresses, which come with the release; [B-300](../../BETA-BUG-TRACKER.md#b-300) |
| 23 Old sign-ins ([B-302, B-303](../../BETA-BUG-TRACKER.md)) | Built, with their tests; the cleaning shown on the Fire TV Stick and the phone emulator ([record](../../verification/VERIFICATION.md#beta-5-old-sign-ins-2026-12-26)) | The notice and the move into a keyring, in a GNOME and a KDE desktop |

### The feature: what is shown

| Criterion | State | By |
| --- | --- | --- |
| AC-DOWN-13-1 | Shown on the Nothing Phone (2a) and the Pad 7 (physical), and the emulator | `TransferOnDeviceTest`: another application reads the shared copy, cannot write it, and reads no other |
| AC-DOWN-13-2 | Shown | `ExporterTest` (Windows, Linux); `TransferOnDeviceTest` through Android's own folder picker (both devices, physical) |
| AC-DOWN-13-3 | Shown in the interface's tests | `DownloadTransferUiTest`; by hand not tried |
| AC-DOWN-13-4 to 13-8 | Shown | `ExporterTest` |
| AC-DOWN-13-9 | Shown with 5 GB of made-up data, not with a file on a drive | `ExporterTest.aLargeFileTakesNoMoreMemoryThanASmallOne` |
| AC-DOWN-13-10 | Shown | `DownloadTransferUiTest` |
| AC-DOWN-13-11 | Shown on the Nothing Phone (2a) and the Pad 7 (physical) | `TransferOnDeviceTest` |
| AC-DOWN-13-12 | The command is tested; the file manager's window was not looked at | `FileManagerTest` |

On Fire OS there is no folder picker, so Export is not offered there. Subtitle files beside a copy are not exported.

### What a phone and a tablet still have to show

Shown there by the instrumented suite on 2026-12-25 ([the record](../../verification/VERIFICATION.md#beta-5-on-the-phone-and-the-pad-7-physical-2026-12-25)): 2, 3, 7, 8, 14 and 17, and the part of 9 that needs no drive. The rest is still to be shown, on the Nothing Phone (2a) and the Pad 7:

1. Update over the store's Beta 4: library, downloads, pins, profiles and every setting kept.
2. B-283: `RunTwoFindingsWalkOnDeviceTest.okOnAShowsCardOpensItEveryTime` on the phone, 50 of 50.
3. B-284: pause, jump into a line, change the track: the right line within a second.
4. B-285: a film cut short is called incomplete; one that is gone is called gone.
5. B-286: a version the device cannot play says why, whole, on a narrow screen and with the largest text.
6. Headphones pulled out during a film pause it: with a cable, and with Bluetooth.
7. Dolby and DTS films: `CodecMatrixOnDeviceTest`; the twenty rounds.
8. Share one copy, and several, to an application used every day; it opens them, and they stay in Reflux.
9. Export 20 copies to a folder with Reflux out of sight and the screen off; cancel one export; export to a card or a USB drive, and pull the drive out.
10. A 5 GB copy: downloaded with the screen off (AC-DOWN-01-1), then exported.
11. Settings: every category, its search, Back; a profile that does not manage the device; a guest; TalkBack.
12. Pinned places: a long press for the menu, a picture chosen and taken back, the bar's fifth place.
13. Downloads: choose several by touch, and delete them; the largest text.
14. The find field with the system's keyboard, and with a controller.
15. B-287's cases again: Reflux left during a download, with and without a VPN.
16. B-290 on Android 17: the words, the button, and the same address added once allowed.
17. The volume by finger along the picture's right half, beside the system's own gestures at the edges; holding the picture for 2×, and the speed given back.

### Readiness, against the gates

What a gate still lacks went into the release as a known limitation, by the decision of 2026-12-26. The results of the signed build are in [VERIFICATION.md](../../verification/VERIFICATION.md).

| Gate | State |
| --- | --- |
| 1 Every fix meets its line | Met but for B-290, which is built and not yet seen on a phone with Android 17; it is a known issue of the release |
| 2 The feature's criteria | Open: 10-3 and 10-12 were not looked at by hand |
| 3 CI | Met on the released commit `641bd198`: run 51975037555 |
| 4 The regression pass from every published build | In part: from Beta 4's published Windows installer and Linux package, in virtual machines, the library kept. Not from the builds of Google Play and Amazon |
| 5 The signed build through the stores | Open: the build is with testers in both stores ([where](../../release/BETA.md#builds)); the update through Amazon was seen on the Fire TV Stick, the one through Google Play not yet |
| 6 Known issues, notes and website agree | Met |

## Gates

1. Every fix above meets its line, or is deferred by name by the developer.
2. The feature meets its criteria on each platform it is offered on, or is left out of the release there.
3. CI is green on the release commit at the first attempt, with a test for each fix that fails without it.
4. The regression pass: update from Beta 4 **from every build a store has published**, library and downloads kept; B-287's cases (Reflux left, Wi-Fi cut, opened again) with the signed build; playback, subtitles, search and profiles.
5. The signed build is updated through the stores on the phone, the tablet and the Fire TV Stick. A test build does not stand for it.
6. Known issues, patch notes and the website agree with the tracker.
7. Reflux Setup for Linux meets [its criteria](#linux-04-reflux-setup-for-linux), with the evidence in [VERIFICATION.md](../../verification/VERIFICATION.md).

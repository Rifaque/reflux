# Reflux Beta 4: guide for testers

For the people who test `0.9.0-beta.4`, and for whoever invites them. The public version is the website's [Testing page](https://reflux.rsxdevelops.dev/testing); this one can be copied into an e-mail. It names no invitation link: Google Play and Amazon admit only the accounts that were added.

## What Reflux is

Reflux makes one library of the films and shows you already have: folders, Jellyfin, Plex, SMB shares and WebDAV. The same film from two places is one poster, and Reflux plays the copy that suits the screen you are at. There is no Reflux account, no server of ours, and nothing about your library is sent to us. Reflux comes with no films.

Beta 4 is a test version. New in it: pinned places, sorting and filters, collections, a Home you arrange, profiles, and downloads that go on when you leave the app on Android. The list is in the [patch notes](https://reflux.rsxdevelops.dev/patch-notes/beta-4).

What helps most: use it for what you would watch anyway, on your own library, and write when something is wrong, slow or unclear. Updating from Beta 3 keeps your library; an older Reflux cannot open it afterwards.

## Which version you should have

| Platform | How you get it | Build |
| --- | --- | --- |
| Android phone, tablet, Android TV, Google TV | Google Play, closed test | 90037 |
| Fire TV | Amazon Appstore, Live App Test | 90036 |
| Windows | Website, Download | 90035 |
| Linux | Website, Download | 90035 |

All four are Beta 4. The later Android and Fire TV builds change only how downloads continue out of sight and, on Android, how the home network is reached. Settings, About Reflux shows the version.

## Installing

**Android (8.0 or later).** Send the Google account you use on the device. Once it is added, open the invitation page while signed in to that account, become a tester, and install from Google Play. It may take a while to appear. Please stay opted in for at least 14 days: Google asks for that before Reflux can be offered to everyone. Updates come from Google Play.

> **Android 17, and Reflux cannot find your server or share at home?** Open Android's Settings, Apps, Reflux, Permissions, Nearby devices, and choose Allow. This is needed once, if you had an earlier Beta 4. A new installation, or an update straight from Beta 3, does not need it.

**Fire TV (Fire OS 7 or later).** Send the e-mail address of your Amazon account. Amazon sends an invitation. On the Fire TV, signed in to that account, install Appstore Beta Hub and open Reflux in it. If it does not appear: Settings, Account & Profile Settings, Sync Amazon Content. Fire TV devices with Vega OS cannot run Reflux.

**Windows 10 or 11, 64-bit.** From [Download](https://reflux.rsxdevelops.dev/download#windows), run the installer, or extract the zip and open `Reflux.exe`. Reflux is not signed by a publisher yet, so Windows may warn: More info, Run anyway. Where Smart App Control is on, it does not open.

**Linux, 64-bit x86.** From [Download](https://reflux.rsxdevelops.dev/download#linux):

| File | For | Installing |
| --- | --- | --- |
| `.deb` | Ubuntu 24.04 or later, Debian 13 | `sudo apt install ./reflux-….deb` |
| `.rpm` | Fedora | `sudo dnf install ./reflux-….rpm` |
| `.pkg.tar.zst` | Arch and its relatives | `sudo pacman -U reflux-….pkg.tar.zst` |
| `.flatpak` | Any distribution with Flatpak and Flathub | `flatpak install --user ./reflux-….flatpak` |
| `.AppImage` | Other distributions, with libmpv installed | `chmod +x`, then run it |
| `.tar.gz` | Everything else, Ubuntu 22.04 and Debian 12 too | Extract, run `bin/Reflux` |

Every file's SHA-256 is on the Download page and in `SHA256SUMS`. Windows and Linux do not update themselves.

## Known problems

*High: something you want to do does not work, and there is a way round. Medium: it works, but not as it should. Low: a small fault.*

| Platform | Severity | What happens | What to do |
| --- | --- | --- | --- |
| Android 17 | High | Servers and shares on the home network cannot be reached after an earlier Beta 4 | Allow Nearby devices, above |
| Android, Fire TV | Medium | A downloaded or local file whose only sound is AC-3, E-AC-3, DTS or TrueHD has no sound if the device cannot decode it | Stream it from Jellyfin or Plex, which convert the sound |
| Android | Low | After a jump or a change of subtitles while paused, no subtitle shows | Press Play |
| Android | Low | A file that is cut short is said to have been moved or deleted | Check the file |
| Android | Low | Subtitle timing cannot be moved | None yet |
| Android | Low | Once, OK on a show's card did not open it | Press again, and tell us |
| Fire TV | High | Playback has stayed paused by itself after a start, a jump or near the end. Not explained | Press Play, and tell us what was playing |
| Fire TV | Medium | Back from a title far along a row on Home can come back to another card | None yet |
| Fire TV | Medium | Moving can lag, most while a direction is held | Press step by step |
| Fire TV | Low | When you remove a source, the highlight goes to Add media instead of the question | Press Down. Nothing is removed until you confirm |
| Fire TV | Low | With some stereo E-AC-3 sound, a jump into a film's last seconds ends it | None yet |
| Windows | Medium | Not signed by a publisher: Windows may warn, or refuse with Smart App Control | Above |
| Windows | Medium | Narrator cannot read Reflux | NVDA is given every control |
| Windows | Low | Reflux closed once while its window was resized, after about twelve hours | Start it again |
| Windows | Low | Above 100 % scaling the window can be made too small | Make it larger |
| Linux | Medium | Which formats play depends on the distribution; the Flatpak gets H.264 and HEVC from an extension | `flatpak update` |
| Linux | Medium | Orca cannot read Reflux | None yet |
| Linux | Medium | Without a keyring service, servers ask you to sign in again after a restart | Install one |
| Linux | Low | One tester saw playback slow down with the sound ahead. Not reproduced | Tell us |

**Not tested, so tell us how it goes:** a physical Google TV; HDR on an HDR screen; sound passed through to a receiver; a DualSense controller; very large downloads with the screen off; and Linux beyond virtual machines and one laptop. Not every way of installing the Flatpak was tried.

## Reporting a problem

One e-mail per problem, to support@rsxdevelops.dev. Copy this:

```text
Platform and device:
System version (Android, Fire OS, Windows, distribution):
Reflux version and build (Settings, About Reflux):
Media source (folder, Jellyfin, Plex, SMB, WebDAV):
Area (setup, library, search, playback, subtitles, downloads, profiles, navigation, other):

What I did, step by step:
What I expected:
What happened:
Every time, sometimes, or once:

Attached (a screenshot, or the report from Settings, About Reflux, Save a support report):
```

**Leave out** passwords, sign-in codes and keys, server addresses, private films or pictures, and account details. The support report has passwords, addresses, paths and titles taken out; look at it before you send it. Security problems go through [Security](https://reflux.rsxdevelops.dev/security).

## What comes next

Beta 5 is planned to work on the Fire TV faults above, the subtitle and wording faults on Android, asking for the home network permission inside Reflux, and downloads: sharing a copy, exporting it, and doing so with several at once. What testers report can change that. No date is promised.

# Reflux Beta 5: guide for testers

For the people who test `0.9.0-beta.5`, and for whoever invites them. The public version is the website's [Testing page](https://reflux.rsxdevelops.dev/testing); this one can be copied into an e-mail. It names no invitation link: Google Play and Amazon admit only the accounts that were added.

## What Reflux is

Reflux makes one library of the films and shows you already have: folders, Jellyfin, Plex, SMB shares and WebDAV. The same film from two places is one poster, and Reflux plays the copy that suits the screen you are at. There is no Reflux account, no server of ours, and nothing about your library is sent to us. Reflux comes with no films.

Beta 5 is a test version. New in it: films that keep playing on Fire TV, player controls in one order, the volume and double speed by finger, downloads you can export and share, and Reflux Setup for Linux. The list is in the [patch notes](https://reflux.rsxdevelops.dev/patch-notes/beta-5).

What helps most: use it for what you would watch anyway, on your own library, and write when something is wrong, slow or unclear. Updating from Beta 4 keeps your library, settings and downloads.

## Which version you should have

| Platform | How you get it | Build |
| --- | --- | --- |
| Android phone, tablet, Android TV, Google TV | Google Play, closed test | 90038 |
| Fire TV | Amazon Appstore, Live App Test | 90038 |
| Windows | Website, Download | `0.9.0-beta.5` |
| Linux | Website, Download | `0.9.0-beta.5` |

Settings, About Reflux shows the version.

## Installing

**Android (8.0 or later).** Send the Google account you use on the device. Once it is added, open the invitation page while signed in to that account, become a tester, and install from Google Play. It may take a while to appear. Please stay opted in for at least 14 days: Google asks for that before Reflux can be offered to everyone. Updates come from Google Play.

> **Android 17, and Reflux cannot find your server or share at home?** Open Android's Settings, Apps, Reflux, Permissions, Nearby devices, and choose Allow. Reflux says so itself and opens the page. This is needed once, if you had an early Beta 4; others do not need it.

**Fire TV (Fire OS 7 or later).** Send the e-mail address of your Amazon account. Amazon sends an invitation. On the Fire TV, signed in to that account, install Appstore Beta Hub and open Reflux in it. If it does not appear: Settings, Account & Profile Settings, Sync Amazon Content. Fire TV devices with Vega OS cannot run Reflux.

**Windows 10 or 11, 64-bit.** From [Download](https://reflux.rsxdevelops.dev/download#windows), run Reflux Setup, use the one command shown there in PowerShell, or extract the zip and open `Reflux.exe`. Reflux is not signed by a publisher yet, so Windows may warn: More info, Run anyway. Where Smart App Control is on, it does not open.

**Linux, 64-bit x86.** From [Download](https://reflux.rsxdevelops.dev/download#linux), one of:

- **Reflux Setup** (`.AppImage`): allow it to run, open it, and follow it. It installs, updates, repairs and removes Reflux.
- **The command** shown there, in a terminal. It does the same, without a desktop too.
- **The archive** (`.tar.gz`): extract it and run `bin/Reflux`.

Coming from Beta 4's `.deb`, RPM, Arch package, Flatpak or AppImage: open Setup, and it says what to do. A Flatpak's library stays in the Flatpak's own folder and is not brought over.

Every file's SHA-256 is on the Download page and in `SHA256SUMS`. Windows and Linux do not update themselves.

## Known problems

*High: something you want to do does not work, and there is a way round. Medium: it works, but not as it should. Low: a small fault.*

| Platform | Severity | What happens | What to do |
| --- | --- | --- | --- |
| Android 17 | High | Servers and shares on the home network cannot be reached after an early Beta 4 | Reflux opens the settings page: allow Nearby devices |
| Android, Fire TV | Medium | A downloaded or local file whose only sound is AC-3, E-AC-3, DTS or TrueHD has no sound if the device cannot decode it | Stream it from Jellyfin or Plex, which convert the sound |
| Everywhere | Low | Settings, Downloads can appear in parts: a tap in its first moment can land on the next row | Wait a moment, or change it back |
| Android | Low | Subtitle timing cannot be moved | None yet |
| Fire TV | Medium | Moving can lag, most while a direction is held | Press step by step |
| Fire TV | Low | With some stereo E-AC-3 sound, a jump into a film's last seconds ends it | None yet |
| Windows | Medium | Not signed by a publisher: Windows may warn, or refuse with Smart App Control | Above |
| Windows | Medium | Narrator cannot read Reflux | NVDA is given every control |
| Windows | Low | Reflux closed once while its window was resized, after about twelve hours | Start it again |
| Windows | Low | Above 100 % scaling the window can be made too small | Make it larger |
| Linux | Medium | Which formats play depends on your distribution's libmpv | Its guide names the package |
| Linux | Low | Reflux crashed once in testing as it was closing | Tell us |
| Linux | Medium | Orca cannot read Reflux | None yet |
| Linux | Medium | Without a keyring service, servers ask you to sign in again after a restart | Install one |
| Linux | Low | One tester saw playback slow down with the sound ahead. Not reproduced | Tell us |

**Not tested, so tell us how it goes:** a physical Google TV; HDR on an HDR screen; sound passed through to a receiver; a DualSense controller; very large downloads with the screen off; and Linux beyond virtual machines and one laptop. Reflux Setup for Linux was tested in virtual machines and containers only.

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

Beta 6, a longer piece of work. What testers report about Beta 5 decides what comes first. No date is promised.

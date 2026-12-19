# Background monitoring and notifications

What Reflux does about new media while it is closed (BG-01 to BG-06, NOTIF-01 to NOTIF-07, SEC-02). The research and the decisions behind it are in `docs/roadmap/v1-completion/stage-1/BACKGROUND-MONITORING-RESEARCH.md` and `DECISIONS.md` (D-28 to D-30, adopted provisionally by D-85). This page says how it works now, what each platform can and cannot promise, and which checks are not yet made.

## The rules

- **Off until a profile turns it on** (Settings, "Notify me of new media"). Nothing is scheduled, run or recorded before that, and nothing is sent anywhere: a check asks a source what a normal refresh asks it. Statistics stay off and are unrelated.
- **Per profile and per device.** A profile chooses its kinds and its muted sources; the device chooses networks and quiet hours. Two profiles have separate choices and separate histories.
- **A profile with a PIN is never told outside Reflux** (D-29). Its news is recorded and is in its New in your library page, which is behind the PIN like the rest of the profile.
- **Every event is told once.** Each file, work, season and outage has a key; a key is stored once for a profile, so a retry, a second pass or two passes at once cannot tell it twice.

## One engine

`MonitorRunner` (library, common code) is the whole of it; each platform only schedules it and shows its notifications.

1. A pass starts only if some profile wants notifications, the network allows it (unmetered unless the device allows otherwise), no other pass holds the library (an in-process lock and, between processes, `FilePassLock`), and no application has asked for the library.
2. For each source that is included, is not a downloads source and can be made: skip it if the store holding its sign-in is locked (see SEC-02 below); ask its change signal; read it only if the signal says something moved or its slower pace has come.
3. A source with no standing yet (its first pass, an upgrade, a replaced connection) is read and taken as known: **its baseline, silent** (AC-BG-01-2).
4. After a reading, the files that are not accounted for are the news. A file is accounted for when its version, its size and time (a rename or a move), or the work it is a copy of (a second copy of an episode) is known. So a rename, a move, an Identify correction and a second copy give nothing (AC-BG-01-3, AC-NOTIF-02-2).
5. The news and the new standing are written in one transaction. A process that ends before it loses nothing: the files are found new again. One that ends after it tells nothing twice.
6. What is pending is told: by the profile's choices, then to the platform's sink. A sink that is told again of the same event replaces the earlier notification, so one that ends between telling and writing it down shows one notification (at-least-once, under one name).

The pass ends cleanly if an application asks for the library (`FilePassLock.openApplication`, called when Reflux starts; it waits at most five seconds, AC-BG-01-4). Writes are atomic and SQLite serialises them, so the two never write at once.

### Change signals (BG-06)

A source that implements `ChangeSignalSource` (core) answers `Unchanged`, `Changed(watermark)` or `Unknown` in one cheap request. Unchanged is still read whole every 12 hours, so a server that never moves its counter is noticed (AC-BG-06-2). A source with no signal is read at its own pace: a folder on the device at every pass, anything else every two hours.

**Status:** the policy, its pace and the fixtures that count requests are made and tested. No source implements the signal yet: Jellyfin and Emby (items saved since a time), Plex (newest additions), SMB and WebDAV (folder times) and DLNA (update counter) each need a request in their adapter (`sources/**`), which this batch did not change. Until they do, those sources are read whole every two hours. Local folders are read at every pass.

### Events, grouping, wording (NOTIF-02, NOTIF-05)

| Event | When | Message |
| --- | --- | --- |
| Episode added | new episodes of a show | "Episode added" / "Black Clover - Episode 11 added for Season 2"; several: "Episodes added" / "Black Clover - 4 new episodes for Season 2" |
| Season added | three or more episodes of a season the library had none of | "Season added" / "Black Clover - Season 2 added (8 episodes)" |
| Movie added | new films | "Movie added" / the title; several: up to three titles and a count |
| Library updated | more than 25 works in one pass | "Library updated" / "40 new titles in <source>" |
| Download finished / failed | written by whoever finishes a copy (`recordDownloadNews`) | "Download finished", "Download failed" with the reason |
| Source unavailable / available again / sign-in ended | after three failed passes, once per outage; off by default | the source's name only |

News of a show or a batch of films grows one message for six hours while it is unread, then starts another (AC-NOTIF-05-2). When every source fails at once the network is away, not the sources, and nobody is told (AC-NOTIF-04-2).

An unidentified file is named as the library shows it: the check does not look anything up online, so a title may be the file's own until the application next enriches it.

## New in your library (NOTIF-07)

A page of the open profile's events, newest first, in days, unread marked for the visit and marked read on leaving, each opening its work, the downloads or the sources. Every event is in it, whether it was told, blocked by the system (AC-NOTIF-01-2), muted (AC-NOTIF-06-2) or withheld for a PIN. Kept 90 days and 500 events; cleared with `clearNews`.

## Secrets (SEC-02)

The check uses the sources and the credential store the application uses and writes no copy of a secret. A source whose sign-in cannot be read because the store is locked (`couldNotRead`, or a source that cannot be made) is left exactly as it was: no request, no prompt, no "signed out" mark, no "lost" message (AC-SEC-02-1). A PIN guards what is shown, not the check: nothing of a PIN profile is shown outside Reflux.

**Threat review (AC-SEC-02-2), written before it ships:**

| Threat | Answer |
| --- | --- |
| The worker keeps a secret where others can read it | It opens the same sealed connection the application does, in memory, and writes nothing |
| A locked keyring or device makes the worker look like a lost sign-in | It skips the source and never marks it; the next pass tries again |
| A notification shows a title on a lock screen | Android shows a generic "New media" publicly; a PIN profile gets no notification at all |
| A second process corrupts the library | One writer at a time (lock file, SQLite's own serialising, atomic transactions); the application's start ends the pass |
| The schedule outlives the choice | Removed when the last profile turns notifications off; Windows' uninstaller removes the task; the Linux unit skips itself if the program is gone (`ConditionPathExists`) |
| A run is started by someone else | The task and units are the signed-in person's own; the entry takes one argument that only checks |
| The history is read across profiles | Every query names the profile; a test checks it |

## Platforms (BG-02 to BG-05)

| Platform | How | Promise |
| --- | --- | --- |
| Android phone, tablet | WorkManager periodic work, 60 minutes, `UNMETERED` unless allowed. No exact alarm, no service, no battery-exemption request. A notification channel "New media"; the permission is asked for when the viewer turns it on | "About every hour while Android allows it": Doze, Standby buckets, battery saver and the makers' limits (HyperOS, Nothing OS) may delay it. After a forced stop nothing runs until Reflux is next opened, which catches up (AC-BG-02-2) |
| Android TV, Google TV | The same; a new episode also brings Watch Next up to date | Whether the television shows the notification is not known: recorded after a test on the emulator (AC-BG-05-2). New in your library has everything |
| Fire TV | The same check; no system notification (Fire OS shows none for an application it does not know); New in your library has the news | Nothing promised outside Reflux |
| Windows | A task `Reflux\Background check` of the signed-in person, every 30 minutes, started with `Reflux.exe --background-check`; toasts through PowerShell under an application name Reflux writes in `HKCU` | While the person is signed in. Whether Windows shows the toast (Focus assist, settings) is a device check; the metered-network rule cannot be asked, so Windows has no such switch |
| Linux | A systemd user timer (`reflux-background-check.timer`, service `Type=oneshot`), 5 minutes after sign-in and every 30 minutes; `notify-send` for the notification; NetworkManager's `Metered` for the network rule | Where user systemd and a notification service run. A locked keyring pauses server checks without calling any sign-in lost. Without `notify-send` (libnotify-bin) there is no notification, and Settings says so |

Without an installed Reflux (a build run from the source tree) nothing can be scheduled and Settings says so.

## What remains, and the device checks

- **Per-source signals** (see above): `sources/**`.
- **Metadata later than the file:** an unidentified file is announced under the library's own name.
- **Notification opens the right place** (NOTIF-08): an Android notification opens Reflux; opening the work, the profile and the Windows and Linux links need the deep-link routing of NOTIF-08.
- **Device checks** (to be done on the devices and recorded in VERIFICATION.md, not claimed here):
  1. Phone and tablet, a day each: turn notifications on, close Reflux, add an episode on a test server, record the delay; repeat with the screen off overnight. Pad 7 (HyperOS): record whether battery rules ("Battery saver" for Reflux, autostart) delay the work, and which setting fixes it. Nothing Phone (2a): the same.
  2. Windows: the task is in Task Scheduler after turning it on and gone after turning it off and after uninstalling; a new file is notified within 30 minutes; the toast appears with the name "Reflux" (the identity key in `HKCU\Software\Classes\AppUserModelId`).
  3. Ubuntu VM: the timer is listed by `systemctl --user list-timers`; a new file is notified; with the keyring locked no source is marked signed out (AC-BG-04-2); no unit file after turning it off.
  4. Google TV emulator: whether the notification shows, and the Watch Next row; Fire TV Stick: that no notification appears and New in your library has the news.

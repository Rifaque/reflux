# Smart Offline

Reflux can keep the right copy of something on the device, so that it plays without its source. The user says *that* they want it; which version, from which source, and whether it fits is Reflux's to work out.

This is not a download manager. There is no list of files to administer and no question about codecs. There is one action where a film, an episode, or a season is, one sheet that proposes what to keep and is confirmed, and a Downloads page with the copies that exist.

## In the application

1. Download is offered where the thing to keep is, never larger than Play:
   - a film's details page and an episode's own page: the action beside watched and favorite;
   - each episode on its show's page: a small mark beside the row (on a television a step to the right of it; on a phone at the row's end), which says whether the episode is kept, on its way (a thin ring that moves only with the download), or did not finish;
   - a season: "Download season" at the end of the seasons' row, over the episodes' marks (beneath the season button on a phone, where an episode's own download is in the sheet its button opens), with how much of it is kept beside it ("1 of 4 episodes on this device");
   - a show: the action on its page keeps the episode to watch next and the two after it, a convenience over its episodes.
2. One tap on any of them keeps it: Reflux works out the version, queues it, says so ("Preparing the best offline version for this device."), and the action turns to "Downloading". Nothing is asked. A season only partly kept has the rest fetched; a copy that was paused or did not finish is picked up again. A second tap while the first is still being worked out is ignored.
3. The sheet opens only where there is a copy to look after: one that is complete (or whose file is away) or in progress, and a season or show of which every episode is kept. It names the work ("Slow Horses · Season 1"), lists the copies of it, each in plain terms (`1080p · HDR10 · 4.3 GB · from Living Room`), with what can be done about each: pause, continue, try again, cancel (at once) or remove (asked first). It opens at the button on a desktop and a large tablet, from the bottom on a phone, and at the side otherwise, and its heading is where the copy stands ("On this device", "Downloading", "Download paused", "Download didn't finish"). A film's or an episode's one finished copy offers "Play from this device" and "Remove from this device" (B-323). Removing takes it from this profile; the file stays while another profile keeps it, and the sheet says who (B-322). Within a season each line is an episode. A season or show with several copies offers "Remove all from this device", asked once. "Keep what you're watching" on the Downloads page opens the same sheet on a proposal, which is confirmed with Download or left with Done; that proposal explains each choice ("Chosen because it plays best on this device.", "…looks the same here in less space.", "The best version that fits in the space on this device.", "The version you chose for this.") and what it needs and what is available.
4. The page then says how far it is in one quiet line, with a thin progress bar, and about how long it will still take once there is enough to go by (B-320). A film's or an episode's action becomes "Downloading", then a lit "Downloaded". A show or a season is counted episode by episode: "3 of 30 episodes on this device" while some are kept, and only with every episode kept is it "Downloaded" ("All 6 episodes on this device", "Season on this device").
5. A card carries a small filled mark before its caption when its work is kept, and an outline mark on a show of which some episodes are; the copy is listed among the work's versions as the closest one.
6. **Downloads** is a page of its own, reached from the download button in the navigation (beside Search; at the top of a phone) and from the media sources. It lists every copy under "Downloading" (under way), "Waiting" (waiting or paused, in the order they will be made, each saying in words what it waits for and movable up, down or to the front without dragging; Pause all, Resume all, Retry all that stopped above), "Didn't finish" (with why and what to do, and whether Reflux will try again), and "On this device" (by work, a show's episodes in order), each with its work's artwork and name, the version kept, its size and source, where it stands, and its actions beside it. A line opens the work's page (an episode's own page). Above them: how many copies, how much room they take, and how much is available, and "Keep what you're watching" when Reflux has something to propose, which opens the sheet on what is being watched. Two or more of a show's episodes that come together in a group are gathered under the show, named once with its poster, how many episodes and their size; each episode's line is then its number and name, its buttons still naming the show for a screen reader, and the heading is no stop for a remote (RC 1 Part 2, M2; `DownloadsUiTest.aShowsEpisodesAreGatheredUnderTheShowAndAFilmStandsAlone`). A film, and a show's one episode, stay lines of their own. While the page reads, a loader shows; if it cannot read, it says so with Try again (B-140). It is not a second library: nothing is browsed or played from it. While something downloads, the navigation's button has a thin arc round its icon for the combined progress (it steps in eighths with motion reduced, and does not turn on its own), and after a copy did not finish a small mark stays until Downloads is opened; its name says both ("Downloads, downloading 40 percent, one did not finish").

Why a version was chosen comes from the planner itself (`PlannedDownload.choice`), so the sheet explains the decision rather than guessing at it. When the version the user pinned cannot be had right now and another is proposed, the sheet says so ("The version you chose can't be downloaded right now. This is the best one that can be."); the pin stays.

## A download is a version, not a work

```text
Media work (movie, episode)
    |
    +-- Unified watch state
    |
    +-- Version / cut
           +-- Jellyfin representation
           +-- WebDAV / SMB representation
           +-- Local file
           +-- Downloaded copy        <- one more of these
```

A finished download is registered as one more version of the work its origin belongs to, in a source of Reflux's own (`DownloadsSource`, type `downloads`, on the device). Nothing new appears in the library and nothing is identified: the copy says which version it was made from, and it is a version of whatever work that version is. If the origin is later re-identified or merged into another work, the copy follows. If the origin goes away for good (its source is removed), the copy stays with the work it last belonged to, and that work stays in the library for as long as the copy exists.

Because it is an ordinary version:

- **Best Version** treats it like any other. It describes the same file as its origin, so the two are equal in everything the device can show, and the copy wins as the closest one (local-first). With the origin's source away, it is simply the version that can be played.
- **Watch state** is the work's. A position reached on the server resumes on the copy and the other way round, by the existing timeline rules; a copy of one cut never resumes another cut's position blindly. There is no offline history.
- **A pin** on the origin is honored by its copy: the copy is that version. A pin on something else is not overridden by a download existing.

Where downloads are kept is not one of the user's sources and is not listed among them.

## What can be downloaded

A source says so itself: the `DOWNLOAD` capability, and `DownloadableSource.downloadTarget(path)`, which is the file as it is, byte for byte, never a transcode. Jellyfin (its static stream), WebDAV, and SMB are downloadable. A local folder is not, because it is already on the device. Nothing in the Media Core knows how any of them does it.

## What Reflux chooses

`OfflinePlanner` (in `core`, pure and deterministic) answers "what should be kept" for a list of works:

1. The versions are ranked exactly as Best Version ranks them for this device: what it can play at all, the cut the viewer is in, a pinned version, how well it plays (hardware decoding, no tone mapping), and resolution, dynamic range, and audio *as far as this device's display and outputs reach*.
2. If a copy that plays here is already on the device, nothing is downloaded.
3. Among versions the device shows and plays equally well, the **smallest** is kept. Streaming breaks that tie the other way; a shelf of limited room should not.
4. If the first choice does not fit, the best version of the same cut that does fit is kept instead, and the user is told it was made to fit.
5. **A pinned version is downloaded or nothing is.** If it does not fit, the work is left out and the reason given; something else is never put in its place.

So 4K is not "better" on a 1080p screen, a 10-bit encode is not "better" on a device that plays the 8-bit one more cleanly, and a different cut is not a smaller copy of the one being watched.

Asked without a selection ("prepare for offline"), Reflux proposes what the user is in the middle of, most recent first, and for a show the episode after the one in progress; at most eight works. Asked for a show, it keeps the episode to watch next and the two after it, not the whole run. Asked for a season, it keeps every episode of it, watched or not: choosing a season is choosing all of it. Each episode is planned on its own, by the rules above, so a season of episodes in several versions keeps the right one of each, a pinned episode keeps its pin, and an episode that is here or on its way is not planned again.

## Room

Reflux never fills the device. A reserve always stays free: the larger of 500 MB and 5% of the volume. What downloads already accepted will still write is spoken for too. A plan says what it needs, how much may be used, and what was left out and why. The room is checked again when each copy starts, because things change between planning and doing.

A file whose source does not give its size is estimated from its bitrate and running time, and the plan says "about".

## Audio and subtitles

A copy is the whole file, so every audio and subtitle track inside it comes along. Subtitles kept in separate files are fetched with it when they are in a language the viewer reads (the system's languages), or do not say what language they are in; other languages are not. A subtitle that cannot be fetched does not fail the download.

## States

| State | Meaning |
| --- | --- |
| Queued | Waiting its turn; copies are made one at a time |
| Preparing | The source is asked for the file and the room is checked |
| Downloading | With progress, when the source says how large the file is |
| Paused | Stopped by the user, with what it has |
| Completed | The copy is a version of its work |
| Failed | Stopped, kept with what it has, and says why (below) |
| Cancelled | Leaves nothing behind: no record, no file |
| Unavailable | It was completed, but the file is not there now |

Failures: not enough room; the source could not be reached; the connection broke; the place downloads are kept cannot be written to; the source no longer has the file; the source did not allow it. The first three of the network kind (source away, connection broken) are tried again by themselves when Reflux starts and whenever the library is refreshed, from the bytes already there if the source can continue part-way. Nothing stays stuck without a reason shown.

## Removing

Removing a download deletes the copy and the subtitle files that came with it. The work stays in the library while another version of it exists, and what was watched is never removed. Removing the origin's source does not remove copies made from it.

If the storage the copies are on is away, they are kept in the library and marked as away, like any disconnected source. If a single file is missing while the storage is there, that download becomes *unavailable*, the copy is no longer a version, and downloading again restores it.

## The Downloads page

First what is being made, with what waits and what did not finish; then **On this device**, the copies that can be watched. With nothing kept, the page says what downloads are for and leads to Movies and Shows, and shows no storage. The choices about storage are in Settings, Downloads ([SETTINGS.md](SETTINGS.md)), behind a button at the page's head.

A finished copy has Play and a menu: Share or Show in folder, Export, Remove. **Select** turns the page into a choice of several: every finished copy gets a box, a show or a season chooses all of its copies, and a bar says how many are chosen and how large they are, with Select all, Clear, Export, Share (Android) and Remove. On a television Select and Done are buttons like any other; nothing needs a long press.

## Taking a copy elsewhere

**Where copies are kept does not change, and none is moved.** An export is a second file, in a folder the viewer chose.

- **Export** (`Exporter`, `library/transfer`): each file is written under a temporary name, a piece at a time, and gets its own name once whole. A name that is taken gets a number; nothing is written over. The room is checked before the start. A file that fails is named with its reason, the others go on, and it can be tried again alone. Cancel removes the unfinished file. An export goes on while the viewer is elsewhere in Reflux. A file over 4 GB is refused before the start on a file system that cannot hold one (Windows and Linux).
- **Windows and Linux:** the system's folder dialog, and Show in folder, which selects the copy in the file manager.
- **Android:** the system's folder picker (Storage Access Framework); a foreground service keeps an export going out of sight. Where the system has no picker, as on Fire OS, Export is not offered.
- **Share, on Android:** `CopyProvider` gives the chosen copies to the application the viewer picks, as `content://` addresses with a read permission that ends. It is not exported, cannot be written to or listed, and shows no path.

**Limits.** Subtitles kept in separate files beside a copy are not exported or shared with it. Sharing hands over the original file: an application that does not play the format refuses it. Windows' and Linux's share sheets are not used. What has been verified on which device is in [BETA-5.md](../roadmap/releases/BETA-5.md).

## Platform boundary

Shared, and the same on every platform: the model and planner (`core/offline`), and in `library` the download records, `Offline` (planning against the library, the queue, the copy itself, registration of copies), `DownloadsSource`, and the two things a platform has to bring, behind interfaces: `DownloadStore` (a private place to write) and `DownloadTransport` (fetching what a source hands out). `FileDownloadStore` and `HttpDownloadTransport` implement them for any JVM.

Android supplies where the copies go and when they are made:

- Copies are kept in the application's **own internal storage**. No other application can read them, no permission is needed or asked for, and they go when Reflux is uninstalled. They are not offered on removable storage.
- Copies are made in a scope that outlives any one screen, and **continue with Reflux out of sight** (DOWN-01; D-06 reverses the 2026-10-14 decision against it, for downloads only, not for playback). The engine is the same one; Android asks the system to keep the process working while there is something to make, and shows one notification with the progress, **Pause** and **Cancel download** (named actions). The notification names no title for a profile with a PIN.
  - Android 14 and later: the user-initiated data transfer job (`JobScheduler`, `setUserInitiated`). The system lists it in its task manager and may stop it; the copies in progress are then **paused with that reason** ("stopped by the system") and continue **from the bytes they already have** (the `.part` file's length is the offset) when the job runs again, never from the start and never as a broken file. A viewer who ends it in the task manager is not run again by itself.
  - Below Android 14, and where the job cannot be scheduled (a call made while Reflux is not in front): a foreground service of type `dataSync`. On Android 15 the system ends it after its daily time (`onTimeout`); the copies are paused the same way.
  - Android TV, Google TV and Fire OS take the foreground-service route (Fire TV Stick 4K Plus runs Android 9, which has no user-initiated jobs). Their notification drawer is the system's own; what a television shows of it is not verified.
  - **Notification permission** (Android 13 and later): asked once, at the first download the viewer starts, never at start. If refused, the download still runs and the Downloads page says the notification is off, with a way to Android's notification settings. **Cancel this download** gives up only the copy it names. These three choices (permission timing, retries not holding the service, Cancel's meaning) are defaults taken by the coordinator and revisable by the developer.
  - Nothing is held while nothing can be made: copies that wait for an unmetered network or the battery let the work end, and it is started again when the condition changes.
- **Network and battery** (DOWN-10) come from the device: `ConnectivityManager` (a network without `NET_CAPABILITY_NOT_METERED` is metered; no network is not treated as metered) and `BatteryManager` (below 20% and not charging, or power saver on, is low; a television has no battery and is never low). Automatic copies wait for an unmetered network and a battery that is not low, say so ("Waiting for a network that isn't metered", and so on), and one already under way goes back to waiting, keeping its bytes, when the network turns metered or the battery low. A copy asked for by hand on mobile data asks once before it starts. Automatic copies stop at the limit the viewer sets (by default a tenth of the free space); one made by hand may pass it after a warning.
- **Retries**: a broken connection or an unreachable source is tried again when the network returns, then after 30 seconds, 2, 10 and 30 minutes and 2 hours, at most five times, then the page says it gave up and why. A source that no longer has the file, or does not hand it out, is never tried again. While copies only wait for a scheduled retry the foreground service or job is **not** held (Android 15 limits how long a data-sync service may run per day): a `JobScheduler` job with a network constraint wakes Reflux at the due time or when a network is back, and the foreground work starts again only when a copy actually transfers. While Reflux runs, its own loop does the same. A retry wake does not survive a restart of the device; the next start looks again.
- The defaults of automatic downloads (off until switched on for a show; three episodes; a limit of a tenth of the free space; finished copies kept) are implemented as settings. **Decision D-54 is pending**: they are the recommended values, not yet confirmed.
- Not verified: a 5 GB copy with the screen off on the phone and the tablet (AC-DOWN-01-1), on any Fire OS or Google TV device, and the Android 14 job and Android 15 timeout on a device. The notification permission (Android 13 and later) is declared; where it is refused the work still runs, without the notification.

Windows and Linux supply the same (DECISIONS.md, 2026-10-17, "Smart Offline on the desktop is in V1"):

- Copies are kept in Reflux's **data directory** (`downloads` inside it: `%LOCALAPPDATA%\Reflux` on Windows, `$XDG_DATA_HOME/reflux` on Linux), never in one of the user's folders.
- Copies are made **while Reflux is running**, in the application's own scope, and continue from where they were at the next start, as on Android.

Where a platform offers no `Platform.offline`, nothing about downloads is shown.

## Not there yet

Planned for Beta 4 ([the records DOWN-01 to DOWN-12](FEATURES.md#down-downloads)), not built, unless a line says otherwise:

- Downloads on Windows and Linux do not continue with the application closed; on Android they do (see the platform boundary), not yet verified on a device.
- A server that only offers a transcoded stream for a file is not a download source.
- A copy made from a file whose identity the user corrected follows it; a merge of two works while the origin is permanently gone does not move the copy.

## What the Downloads page decides, per profile

Recommended in [DECISIONS.md](../decisions/DECISIONS.md#beta-4-programme) as D-25 and D-54, built along the recommendation and not yet accepted: the page keeps lists (Downloading, Waiting, Didn't finish, On this device), not a poster grid; Reflux keeps nothing ready by itself until it is switched on for a show, then three episodes ahead (up to ten); what automatic copies may take together is a tenth of the free room unless chosen; watched copies are kept unless the viewer chooses to be asked or to have watched episodes removed after a day (never a film, never anything not watched to the end by every profile that keeps or sees it).

- **Keeping.** A copy has keepers, the profiles that asked for it; letting go removes the file only when no one else keeps it. A private copy is seen only by those who keep it; a guest keeps nothing and sees only copies of sources open to guests. The page says who else keeps a copy only where the copy is the profile's to see.
- **Versions and seasons.** Two kept versions of a work are one entry, "2 versions", each by quality; a show's copies are grouped by season with "3 of 4 kept" and "Remove season", which states the room it frees.
- **Next episodes.** Per show and profile, off by default. When the page opens, and when a rule is changed, the next missing episodes are planned by the usual planner within the limit and the room; the page says how many were added and which limit ended it.
- **Where copies are kept (desktop).** The page offers a folder for new copies, on another drive or a removable one. A copy whose drive is not connected is marked away and plays again when the drive is back; nothing is deleted. Moving copies writes the new file, checks it, and only then removes the old one, so an interrupted move loses no copy. Reflux only ever removes its own files from the folder. Android keeps copies in the app's own storage.
- **A newer copy.** Downloading the newer version leaves the old copy playable until the new one is whole; breaking it off keeps the old copy.
- **"On this device"** is a filter on Movies and Shows (the call site is in the library page).
- **Not on this page yet.** Downloading with the application closed.

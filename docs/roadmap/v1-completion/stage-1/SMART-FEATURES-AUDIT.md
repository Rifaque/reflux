# Smart Downloads and Smart Offline: what they do

Research for Beta 4 (`0.9.0-beta.4`), 2026-12-13, read on `beta-4` at `2d7333a`. Status: research; nothing here is implemented.

Scope: Smart Downloads and Smart Offline. Smart Search is audited elsewhere. Nothing was run; every code claim is from reading the file at the line cited. Existing records (DOWN-01 to DOWN-07, in [FEATURE-INVENTORY.md](FEATURE-INVENTORY.md); [LIBRARY-AND-DOWNLOADS-RESEARCH.md](LIBRARY-AND-DOWNLOADS-RESEARCH.md) section 7) are not repeated; this note says what must be added or changed.

## 1. Summary

Confirmed in code:

- "Smart Offline" is a deterministic planner plus a one-at-a-time download queue. Every download starts because the user pressed something. `Offline.suggest()` is called from three places only: the Downloads page to decide whether to show "Keep what you're watching" (`ui/.../DownloadsScreen.kt:75`), the sheet (`ui/.../state/OfflineModels.kt:160`) and the button's action (`ui/.../state/AppState.kt:682`). Nothing schedules it, watches for new episodes or reacts to viewing.
- "Smart Downloads", read as downloads that happen by themselves from what the viewer watches, does not exist. What exists is a smart choice of which version to keep (`core/.../offline/Offline.kt:249-300`) and a modest proposal list (`library/.../Downloads.kt:269-280`).
- There is no Wi-Fi-only, metered-network, battery or charging rule anywhere in `core`, `library`, `ui` or `android/app/src/main` (searched for the platform terms; no match outside telemetry's comment). Android downloads run only while Reflux runs (`docs/product/OFFLINE.md`, "Platform boundary"); DOWN-01 changes that.
- Smart Offline's strongest part is the offline model: a copy is one more version of its work, so playback falls to it, progress is shared, and the server is told later. That is tested (section 4).

Recommendation: do not extend the word "smart" to anything without a stated rule, a visible reason and a user control. Section 5 lists the rules worth adding; section 6 what to refuse.

## 2. Smart Downloads audit

Verdicts: does it, partly, no.

| Capability | Verdict | Evidence (confirmed in code unless marked) |
| --- | --- | --- |
| Chooses content worth downloading | Partly | Only a short list from Continue Watching: in-progress works, then for an episode in progress the next one; at most 8 (`library/.../Downloads.kt:269-280`). A show asked for by the user keeps the episode to watch next plus two (`Downloads.kt:287-296`). Movies not started, new episodes, a watchlist or favourites are never proposed. Proposal only, never started without a press (`AppState.kt:680-686`). Reason labels "Continue watching" / "Next episode" are shown (`OfflineModels.kt:177-181`). |
| Prioritises next episodes | Partly | Planning order puts the next episode after the one in progress (`Downloads.kt:277`), and `Library.following` takes the next N in watching order (`Downloads.kt:346-351`). The queue itself has no priority: it takes the first `QUEUED` row of `library.downloads()`, "oldest first" (`library/.../Offline.kt:95`, `Downloads.kt:113`). Rows enqueued by one plan share one `created_at` (`Offline.kt:142`, one `time`), so their order among themselves depends on the query's tie-break. Hypothesis: it is insertion order; confirm by reading `allDownloads` in `Library.sq`. DOWN-04 plans reordering by hand only. |
| Avoids duplicates | Does | A work with a pending download is skipped (`core/.../Offline.kt:258`); id is a hash of the origin version, so one origin gives one row (`library/.../Offline.kt:144`); `OfflineTest.aSeasonIsEveryEpisodeOfItAndWhatIsKeptIsNotKeptTwice`. Two different versions of one work are still two rows (DOWN-06 covers display). |
| Manages storage | Partly | A reserve (larger of 500 MB and 5% of the volume) is never used; bytes still to be written by accepted downloads are subtracted (`core/.../Offline.kt:111-121`, `library/.../Offline.kt:125`); the plan spends room in order and leaves out what does not fit (`core/.../Offline.kt:221-243`); room is checked again when each copy starts (`library/.../Offline.kt:282-284`, `OfflineTest.roomIsCheckedAgainWhenTheCopyStartsAndWhatIsOnItsWayCounts`). Missing: a user budget ("use at most 20 GB"), any removal to make room, free-space re-check during a long copy (a full disk becomes `INTERRUPTED` or `INSUFFICIENT_STORAGE` after the failure, `Offline.kt:259-262`). Sizes of unknown files are estimated and said to be "about" (`core/.../Offline.kt:307-317`). |
| Respects chosen quality | Does, with one gap | Version is Best Version's order for this device, with ties broken by smallest size; a pinned version is downloaded or the work is left out (`core/.../Offline.kt:272-276`, `VersionSelector.kt:143-157`); `OfflinePlannerTest.aPinnedVersionIsDownloadedOrNothingIs`. Gap: the "already on the device" check at `core/.../Offline.kt:255` runs before the pin check at line 272, so a work that has a copy of version A is never planned again when the user later pins version B. Confirmed by reading; not reproduced in the running application. There is no user "download quality" setting (a ceiling such as 1080p), only device capability and pin. |
| Skips what is already offline | Does | `ALREADY_ON_DEVICE` for a finished copy and for the user's own local file, unless the copy is of a different cut (`core/.../Offline.kt:255-257, 303-305`); `OfflinePlannerTest.whatIsAlreadyOnTheDeviceIsNotDownloadedAgain`; the Details action is not offered for a work already local (`OfflineModels.kt:116-119`). |
| Handles unavailable sources | Does | Source away at plan time: skipped with `SOURCE_UNAVAILABLE` (`core/.../Offline.kt:263-264`). Away during a copy: `FAILED` with a reason, kept with its bytes (`library/.../Offline.kt:274-276, 266-270`), retried when Reflux starts and after each library refresh (`Offline.kt:91, 206-211`; `AppState.kt:525`). `OfflineTest.aSourceThatIsAwayIsWaitedForNotGivenUpOn`. Not retried by a network change, a timer or backoff. `MEDIA_GONE`, `NOT_ALLOWED` and `STORAGE_UNAVAILABLE` wait for the user. |
| Resumes interrupted downloads | Does (while running) | Bytes are written to a `.part` file and continued from its length (`library/.../Offline.kt:279, 292`); a source that cannot continue starts over (`Offline.kt:293-298`); on start, `PREPARING`/`DOWNLOADING` go back to `QUEUED` (`Offline.kt:88-90`). `OfflineTest.aBrokenTransferContinuesFromWhereItStopped`, `...aDownloadInterruptedByTheApplicationStoppingContinuesAtTheNextStart`. Nothing continues with the application closed until DOWN-01. |
| Queue | Partly | One at a time, oldest first, pause/resume/cancel/retry per line (`library/.../Offline.kt:94-105, 175-188`). No parallelism, no priority, no pause-all, no order change (DOWN-04). |
| Removes or keeps finished downloads by preference | No | No setting and no rule: a finished copy stays until the user removes it (`library/.../Offline.kt:217-232`). A repository search for watched-based removal found nothing. The Downloads page does not show whether a kept episode was watched (`DownloadItem`, `OfflineModels.kt:215-237`). |
| Adapts to viewing | Partly, and only in the proposal | The list is derived from Continue Watching (`Downloads.kt:269-280`). It is not learning: it is the viewer's own recent state. No history beyond that is used, and none should be (section 6). |

Further confirmed facts that matter for expectations:

- Subtitle files are kept only in the viewer's languages (`core/.../Offline.kt:324-340`); a subtitle failure does not fail the film (`library/.../Offline.kt:343-348`).
- `WatchNext` (`library/.../WatchNext.kt`) is the launcher's "continue" row; it has nothing to do with downloads, and its name should not be read as offline preparation.

## 3. Why "Smart Downloads" is not yet a fair name

The developer's expectation is genuine, reliable usefulness. Today a viewer who finishes episode 4 on a train gets nothing prepared for episode 5 unless they remembered to press Download on the show earlier, and even then only three episodes were kept (`Downloads.kt:287-296`). The planner is good at the single decision it makes (which version, whether it fits, why). It makes no decision about when. The missing "when" is where users usually look for the word smart. Keep the user-facing name for the whole to "Smart Offline" until the section 5 rules exist; use "Downloads" for the page.

## 4. Smart Offline audit

| Question | Verdict | Evidence |
| --- | --- | --- |
| Knows local / remote / downloaded | Does | Each version has a locality (`SourceLocality`); a copy is a version in the `downloads` source with locality `DEVICE` (`library/.../Downloads.kt:85-96`, `syncDownloads` 192-235). Best Version ranks "closest copy" last among equals (`VersionSelector.kt:154`). Cards show "downloaded" and "partly" marks (`ui/.../state/Models.kt:55-58`). |
| Knows which source has the best version | Does | `Library.selectVersion` feeds the same ranking for play and for download (`library/.../Library.kt:587-605`; `core/.../Offline.kt:249-250`). The planner explains its choice in a sentence (`OfflineModels.kt:354-360`). |
| Knows whether the copy is still valid (source changed, replaced by better) | No | `syncDownloads` registers a copy with the origin's stream facts at the time of sync and `modifiedAtEpochMs` = completion time (`Downloads.kt:215-231`). No origin size, modified time or hash is stored or compared afterwards. A replaced or upgraded origin file is invisible: the planner returns `ALREADY_ON_DEVICE` (`core/.../Offline.kt:255`), so no better version is offered. Only "file missing" is detected (`UNAVAILABLE`, `Downloads.kt:204-206`). |
| What happens when a source goes away | Does | The library stays as it was; the work stays `AVAILABLE` through its copy; play chooses the copy and resumes at the shared position; `OfflineTest.theCopyPlaysWhenItsSourceIsAwayAndProgressIsTheWorks` (`library/src/jvmTest/.../OfflineTest.kt:334-376`). Real window, server stopped: `OfflineWindowTest` and the Windows VM capture `docs/verification/rc-1-part-2-windows-vm/logs/d2/dl06-plays-downloaded-copy-server-down.png` (VM evidence, not physical). Removing the source keeps the copies and the work (`OfflineTest.removingADownloadOrItsSourceNeverTakesTheWorkOrItsHistoryWithIt`). |
| Does the UI say playback fell to the copy | Unreproduced | Details shows a "Not connected" chip and disables Play only when the whole work is unavailable (`ui/.../DetailsScreen.kt:325, 348`). That the copy is what plays while the server is away is shown by the copy's own state ("On this device"), not by a sentence at Play. Hypothesis: a viewer may not know why a film plays offline while the server is down; confirm in a walk with the server stopped, recorded as emulator or VM. |
| Is a downloaded episode watched | Partly | Watch state is the work's, shared by all versions (`OFFLINE.md`, "A download is a version"). The Downloads page does not show it (`DownloadItem` has no watched field), so "what can I delete" cannot be answered there. |
| Are local and remote copies the same work | Does | A copy follows its origin through identity corrections (`OfflineTest.aCopyFollowsItsOriginThroughCorrectionsAndSurvivesItsStorageGoingAway`); a user's own local file counts as already offline (`core/.../Offline.kt:255`; `dl02-two-copies-local-recommended-no-download.png`, VM). A different cut is not treated as the same (`OfflineTest.aCopyOfOneCutNeverResumesAnotherCutsPosition`). |
| Offline-first Home and browse when disconnected | Partly | Everything browsed is read from the local library, so Home and grids still open (`library/.../Home.kt:142, 162` prefers available works). That is a consequence of the design, and no test or record here covers launching with no network at all (cold start, artwork, metadata). Hypothesis; confirm with a cold start in airplane mode on the emulator (DOWN-01 AC-DOWN-01-3 is the nearest existing criterion). No "Downloaded only" filter exists on Movies or Shows (the card marks exist, `Models.kt:55-58`; filters are LIB-05/LIB-07). |
| Watch state recorded offline and synced | Does | Playback writes to the library first; reports to the server are best-effort (`library/.../WatchSync.kt:20-24, 77-86`). On return, reconciliation tells the server what it missed and keeps the later position (`WatchSync.kt` `deliver`; test lines 357-370 of `OfflineTest`). What cannot be delivered stays pending for the next scan. Marking watched while offline reports failures to the caller (`setWatchedEverywhere`). |

What is good and should not be disturbed: the copy-is-a-version model; per-profile visibility (`visibleDownloads`); the rule that a pin is honoured or the work is left out; the explanation strings.

## 5. Gaps worth closing

Each rule is deterministic, shows its reason, can be turned off, and has stated limits. All of them extend what DOWN-01 builds (a transfer that runs without the app in front); without DOWN-01 on Android they would only run while Reflux is open.

### 5.1 Keep the next episodes ready (per show, opt in)

- Inputs: the show's `nextUp` and watch state (`Library.following`, `Downloads.kt:346`), episodes that have a downloadable version, storage budget, network rule (5.4).
- Rule: for a show the viewer switched on, keep the next N unwatched episodes in watching order on the device (N from 1 to 5, default 3, the value already used by `offlineSelection`). When an episode is completed (`WatchRules`), plan the next missing one through the existing planner, so version choice, pins and reserve apply unchanged.
- Limits: stops when the budget (5.3) or the reserve is reached; never downloads more than N ahead; never downloads a watched episode; one show at a time in the queue's order (5.5).
- User control: a switch on the show's page ("Keep the next 3 episodes ready"), a global off switch, the reason in the Downloads line ("Next episode of Slow Horses").
- Never automatic: deletion (see 5.2), turning the rule on for a show the viewer did not choose.

### 5.2 Finished episodes: offer, do not delete

- Inputs: a downloaded episode whose work is completed, the viewer's setting.
- Rule: three settings per profile: "Keep" (default, today's behaviour), "Ask me" (a quiet line on Downloads: "3 watched episodes use 4.2 GB. Remove?" with Remove all and Keep), "Remove after watching" (explicit opt in).
- Limits: only a copy whose work is completed by Reflux's own rule and whose progress was recorded in the library; the final episode of a show and any movie are always kept unless the viewer removes them; never removes an unwatched or part-watched copy; never removes while the work is playing.
- User control: setting, per-show override, Undo through re-download offered in the same line (needs the origin to be reachable).
- Never automatic: deleting unwatched copies, deleting to make room for a new automatic download. If the budget is full, 5.1 stops and says so.
- Comparison: Netflix deletes a watched episode and fetches the next one for its Download Next Episode option and keeps the last episode of a series ([Netflix](https://help.netflix.com/en/node/101262) via search summary, and [Smart Downloads](https://help.netflix.com/en/node/122916), read 2026-12-13). Reflux should be more cautious by default because the source is the user's own server and a re-download costs their bandwidth.

### 5.3 A budget the viewer sets

- Rule: "Use up to N GB for downloads" (or a share of free space). Automatic downloads (5.1) count only against it; manual downloads ignore it but are warned. Reserve rules stay.
- Extends DOWN-05 (storage by film, show, source).

### 5.4 Network, battery and storage constraints (Android)

- Rule: automatic downloads (5.1) run on an unmetered network, with battery not low and storage not low by default; manual downloads run on any network after the viewer chooses (ask once about metered). Charging-only is a viewer option, off.
- Official basis: WorkManager constraints include `NetworkType` such as `UNMETERED`, `BatteryNotLow`, `RequiresCharging`, `DeviceIdle`, `StorageNotLow`; when a constraint stops being met while work runs, WorkManager stops the worker and retries when all are met ([Define work requests](https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work), read 2026-12-13). User-initiated data transfer jobs (Android 14 and later) must be scheduled while the app is visible or under the listed exceptions, require a notification, accept `setRequiredNetwork`, `setRequiresBatteryNotLow`, `setRequiresStorageNotLow`, `setRequiresCharging`, are stopped by the system for thermal state or low memory, and cannot be rescheduled after the user presses Stop in Task Manager ([User-initiated data transfers](https://developer.android.com/about/versions/14/changes/user-initiated-data-transfers), read 2026-12-13). Consequence: a rule that downloads the next episode while Reflux is closed is not a user-initiated job (nothing visible started it), so it needs a deferred path (WorkManager with constraints, possibly a foreground service of the data-sync kind where permitted); that choice and its store review belong to DOWN-01, and its AC-DOWN-01-1 and -3 must include a stop by the system. Not confirmed here: which of these paths Fire OS and Android TV allow (DOWN-01 already requires a check).
- Desktop: no metered-network API is assumed; only the budget and the reserve apply. Hypothesis to check: whether Windows' metered-connection flag is worth honouring.

### 5.5 Queue order that follows intent

- Rule: manual downloads before automatic ones; within a class, the next episode of the show most recently watched first, then creation order, with the final tie broken by version id so the order is the same every run.
- Extends DOWN-04 (manual reorder); the automatic order must be stated in the Downloads line ("Waiting: after 2 you asked for").

### 5.6 Copy validity, shown not enforced

- Inputs: origin version size and modified time recorded at download (new columns), the origin's current values at each refresh, Best Version for the origin's work.
- Rule: if the origin changed (size or modified time) or a clearly better version now exists (higher rank on this device by `VersionSelector`, not merely larger), mark the copy "A newer version is available" on its Downloads line, with Download again (keeps the old copy until the new one completes) and Dismiss.
- Never automatic: replacing or deleting the copy.
- Limits: a pinned version's copy is never flagged against another version.

### 5.7 Defects and small changes in existing items

- Pin versus existing copy (section 2): a pinned version other than the copy's origin should be planned when the viewer asks to download that version, instead of `ALREADY_ON_DEVICE`. Extends DOWN-06.
- Downloads page shows watched, progress and "source away" per card; extends DOWN-03.
- Retry waiting downloads when connectivity returns, with exponential backoff (WorkManager's default policy is exponential from 30 seconds, minimum 10 seconds, same page above), instead of only at start and refresh; extends DOWN-01.
- "Downloaded only" filter on Movies and Shows; extends LIB-07.

## 6. What should not be done

- No recommendation algorithm: no "downloads for you" picked from taste, genres, ratings or other users' behaviour. Netflix documents such an option, with titles it predicts the viewer will like ([Smart Downloads](https://help.netflix.com/en/node/122916), read 2026-12-13); Reflux has no catalogue to recommend from, only the viewer's own libraries, no data worth modelling, and nothing may be sent off the device (statistics are an opt-in default off).
- No download of unwatched content the viewer did not ask for, beyond the next N of a show they switched on.
- No automatic deletion of unwatched or part-watched copies, and no deletion to make room.
- No silent use of mobile data for automatic downloads.
- No learning from viewing history beyond what Continue Watching already holds; no per-time-of-day guessing ("download before your commute").
- No whole-show download as a default for a show; the three-episode default stays.

## 7. Competitor documentation, briefly

Only pages actually opened are cited. Official help pages only.

| Product | What its help documents | Notes |
| --- | --- | --- |
| Netflix | Smart Downloads has Download Next Episode (deletes a watched episode, downloads the next; the last episode of a series is kept) and Downloads for You (titles Netflix predicts the viewer will like); not on ad-supported plans ([help.netflix.com/en/node/122916](https://help.netflix.com/en/node/122916), read 2026-12-13). Wi-Fi-only, storage-per-profile and last-episode details come from the search listing of its other help pages and were not opened. | Closest to 5.1 and 5.2. "Downloads for You" is what section 6 declines. |
| Plex | Its Downloads FAQ page returned 403 and could not be opened. A search listing of its help pages summarises a Wi-Fi-only setting, downloads needing the app in the foreground, watch status synced when the app next connects, and no mobile auto-delete after watching. | Not verified by reading; do not rely on it. |
| Infuse | Downloading is manual, from a video's details view, on iOS and macOS only; the only automatic setting named is subtitle download ([support.firecore.com article 215091037](https://support.firecore.com/hc/en-us/articles/215091037-Downloading-Files), read 2026-12-13). | Evidence that a respected player ships downloads without automation. |
| Jellyfin | Its clients page ([jellyfin.org/docs/general/clients](https://jellyfin.org/docs/general/clients/), read 2026-12-13) says nothing on downloads, offline or automatic downloads. Not verified elsewhere. | Reflux's server-side source gives no help here. |

## 8. Proposed requirements

| Proposed item | Extends | Kind | Behaviour wanted | Acceptance criteria | Platforms | Depends on | Suggested tests | Risk |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Keep the next N episodes ready | new (extends DOWN-01) | feature | Per show opt in; after an episode is completed the next missing one is planned through `OfflinePlanner` (5.1). | 1. With N=3 and episode 2 completed, episodes 3 to 5 are kept and 6 is not. 2. Off by default; a show never switched on downloads nothing. 3. Stops at the budget or reserve and says why. 4. Pin, version choice and "already on device" behave as in manual downloads. | Android phone, tablet; Fire TV and Android TV after DOWN-01's check; Windows and Linux while running | DOWN-01, 5.3, 5.4 | `AutoNextEpisodesTest` (library, fake clock and transport); `DownloadsUiTest` for the switch and line text; physical run on the Pad 7 recorded as physical | Medium: wrong download on a metered network; mitigated by 5.4 |
| Finished-copy handling by preference | new | feature | Keep (default), Ask me, Remove after watching; never touches unwatched copies (5.2). | 1. Default changes nothing. 2. Under Ask me, only completed works are listed with their size; Keep leaves them. 3. Under Remove after watching, a completed episode's copy is removed and the next one is fetched when 5.1 is on; the last episode and movies are kept. 4. A part-watched copy is never removed (property test over random watch states). | All | DOWN-03 (watched on cards) | `FinishedCopyPolicyTest`, `OfflineTest` extension; `OfflineUiTest` | Medium: data loss if "completed" is wrong; use `WatchRules`, never a position guess |
| Storage budget for automatic downloads | DOWN-05 | feature | "Use up to N GB" counted against automatic downloads only (5.3). | 1. Automatic plan stops at N and names the budget. 2. Manual download ignores N but shows a warning. 3. Reserve unchanged. | All | none | `OfflinePlannerTest` additions | Low |
| Network and battery rules for automatic downloads | DOWN-01 | feature | Unmetered, battery not low, storage not low by default; charging optional (5.4). | 1. On a metered network an automatic download waits and says "Waiting for Wi-Fi". 2. Battery saver stops it and it resumes when lifted. 3. Manual download on mobile data asks once. 4. A stop by the system leaves a resumable copy. | Android; Fire OS and Android TV after a check | DOWN-01 | instrumented `OfflineOnDeviceTest` (emulator, labelled) plus physical Pad 7 run | Medium: rules differ by system version |
| Queue order: manual before automatic, next episode first | DOWN-04 | UX improvement | Deterministic order with a stated reason (5.5). | 1. A manual request overtakes waiting automatic ones. 2. Equal rows keep an order that is the same on every run. 3. The line says what it waits behind. | All | DOWN-04 | `OfflineTest.queueOrderIsDeterministic`; `DownloadsUiTest` | Low |
| Copy validity notice | new | feature | "A newer version is available" when the origin changed or ranks better (5.6); never replaces automatically. | 1. A changed origin size marks the copy. 2. A clearly better version marks it; a larger file that plays no better does not. 3. Download again keeps the old copy until the new one completes. 4. A pinned copy is never marked against another version. | All | `Library.sq` migration for origin size and time | `CopyValidityTest`, migration test, `DownloadsUiTest` | Medium: schema migration and false positives |
| Pinned version is not blocked by a copy of another version | DOWN-06 | confirmed behaviour, a design question: the code says that a copy which is here and plays is enough (`core/offline/Offline.kt:253`) | Asking for the pinned version downloads it even when another version's copy exists. | 1. With copy of A and pin on B, `planFor` plans B. 2. Without a pin, behaviour is unchanged. 3. The sheet says why. | All | none | `OfflinePlannerTest.aPinnedVersionIsPlannedEvenWhenAnotherCopyIsHere`; reproduce first in `OfflineTest` | Low |
| Retry when connectivity returns, with backoff | DOWN-01 | UX improvement | Waiting downloads retry on network return and then at growing intervals, not only at start and refresh. | 1. Losing and regaining the network resumes without a press. 2. Retries back off and stop after a limit, leaving a stated reason. 3. `MEDIA_GONE` and `NOT_ALLOWED` are never retried. | Android first; desktop on a timer | DOWN-01 | `OfflineTest.waitingDownloadsRetryAfterTheNetworkReturns` with a fake connectivity signal | Low |
| Downloads page shows watched, progress and source away | DOWN-03 | UX improvement | Each kept card says watched or not, resume position, and "source away; plays from this device". | 1. Watched copies are marked and can be listed. 2. Sizes of watched copies sum in one line. 3. Source-away text appears only when the origin is `UNAVAILABLE`. | All | DOWN-03 | `DownloadsUiTest` additions | Low |
| Say that playback uses the copy while the source is away | new | investigation | Confirm whether Details/Play says why a film plays offline; add one line if not. | 1. Walk with the server stopped recorded with environment. 2. If silent, Play's sheet or the Details line says "Playing the copy on this device". | All | none | extend `OfflineWindowTest`; emulator walk | Low |
| Cold start with no network | new | investigation | Record what Home, grids and details show with the source and internet away from launch. | 1. Result recorded per platform as emulator, VM or physical. 2. Artwork and metadata for kept works present, or the gap listed. | Android, desktop | QA-01 fixture | emulator airplane-mode walk; window test | Low |
| "Downloaded only" filter | LIB-07 | feature | Movies and Shows can be limited to works on this device. | 1. The filter lists works with at least one finished copy. 2. A show with some kept episodes is shown as partly kept. | All | LIB-07 | `BrowseFilterTest` addition | Low |
| Naming rule for smart features | new | UX improvement | Only a capability with a stated rule, visible reason and user control carries "smart" in the interface. | 1. "Smart Offline" text appears only where the page explains what it did. 2. Reasons are visible for every proposed or automatic download. | All | none | string audit test | Low |

# Background monitoring and new-media notifications: research

Stage 1 research and planning, 2026-12-13. Nothing here is implemented. Evidence labels: **[R]** repository, **[O]** official documentation, **[T]** third-party, **[I]** engineering inference. Confidence is high, medium or low.

## Summary and recommendation

**Goal.** Reflux notices new media and notifies the viewer when it is not open, wherever the operating system allows it. Reference notification: title "Episode added", body "Black Clover - Episode 11 added for Season 2", the app icon, a timestamp.

**What exists.** Nothing runs while Reflux is closed. Change detection lives in `LibraryPipeline.watch`, started from `AppState` (`ui/.../state/AppState.kt:438`) [R]. It debounces a source's change signal (only `LocalFolderSource` has one, a `WatchService`) and re-checks availability every 30 s, then runs a full, deterministic rescan. The decision "Change detection" (DECISIONS.md, 2026-10-08) says correctness never depends on interpreting individual file events [R]. The Android app has no WorkManager, no notification channel, no `POST_NOTIFICATIONS` permission and no `reflux://` intent filter (`android/app/src/main/AndroidManifest.xml`) [R]. The desktop app has no tray, no startup entry and no scheduled task; the Windows installer states "No service, task, startup entry" (RELEASE.md, "The Windows installer") [R]. Downloads run only while Reflux runs (OFFLINE.md, "Platform boundary") [R].

**Recommendation.**

1. **One implementation of the logic, thin adapters.** A `LibraryMonitor` in shared code (the `library` module) runs one *monitor pass*: ask each eligible source for a cheap change signal, run the existing `LibraryPipeline.refresh` only when the signal says something moved (and at a slower backstop interval), diff the library before and after, write *events* to an outbox table, and hand undelivered events to a `NotificationSink` port. Three ports are platform code: `BackgroundScheduler` (WorkManager, Task Scheduler, systemd user timer), `NotificationSink` (Android channels, Windows toast, `org.freedesktop.Notifications`) and `DeepLinkOpener`.
2. **Detect by diff, not by event stream.** An event is a version that is in the library after a reconcile and was not before, minus the baseline. This follows the existing change-detection decision and works for every source, including ones with no push signal [I, high].
3. **Poll first, push where it is free.** A scheduled one-shot pass is the baseline on every platform. Push signals (Jellyfin and Emby WebSocket, SMB change notify, local `WatchService`) apply only while a Reflux process is alive, so they shorten latency in the open app and in an optional resident mode; they are never the promise [I, high].
4. **Quiet by default and honest.** Notifications are off until the viewer turns them on. The first pass for a source is a silent baseline. Locked profiles get no titles. The promise is stated per platform in the table below: "within about N minutes while the device allows it", never "always".
5. **Desktop: scheduled headless one-shot first, tray residency later and optional.** A one-shot run avoids a resident JVM; its cost has to be measured (open item 1).
6. **Order of work:** shared model and diff with tests, then Android (largest audience, best-defined APIs), then Windows, then Linux, then per-source cheap signals. See "Recommended order".

**Findings that change scope.**

- Download completed and failed cannot be notified while Reflux is closed unless downloads continue in the background, which OFFLINE.md and DECISIONS.md rule out for now [R]. Either those two events are in-app only, or the developer reopens "no foreground service" (pending decision D3).
- Emby and DLNA adapters do not exist (V1.3 plan) [R]; their rows below are design intent, not a plan for current code.
- Android TV notification visibility could not be established from official documentation; it needs a test on the emulator (open item 4).
- A second process on one SQLite library is the main technical risk; `SingleInstance` guards only the interactive process [R]. Section "Database contention" gives the rule.

## Current behaviour

| Area | State today | Evidence |
| --- | --- | --- |
| Scan, probe, metadata, artwork | One pipeline; refresh queues, joins an identical waiting refresh, runs under a mutex | `library/.../LibraryPipeline.kt` `refresh`, `takeTurn`, `runRefresh` [R] |
| Change signal | `ChangeNotifyingSource.changes(): Flow<Unit>`; implemented only by `LocalFolderSource` (`newWatchService`) | `core/.../source/MediaSource.kt:157`, `sources/local/.../LocalFolderSource.kt:124` [R] |
| Availability | Per source loop, 30 s, with back-off for a source that does not answer; a source that is back is read whole | `LibraryPipeline.watchAvailability` [R] |
| "New" marker | `item.added_at` is set to `now()` when a row is first inserted (`PlanApplier.kt:30,51`); Home "Recently Added" sorts by it | `Library.sq`, `Home.kt:98` [R] |
| Catalog sources | `catalog()` lists the whole catalog; Jellyfin pages `Items` with `Recursive`, `IncludeItemTypes=Movie,Episode`, `Fields=…DateCreated…`, `SortBy=SortName`; Plex pages `library/sections/{id}/all` and reads `addedAt`/`updatedAt` | `JellyfinSource.kt:137-147`, `PlexSource.kt:113,290` [R] |
| File sources | `files()` walks the whole tree: SMB with smbj 0.15.0, WebDAV with `PROPFIND` Depth 1 asking only `resourcetype`, `getcontentlength`, `getlastmodified` | `WebDavSource.kt:85,188`, `gradle/libs.versions.toml:9` [R] |
| Source scope | `source.profile_id` null means shared by every profile; set means that profile's account (`visibleSources`) | `Library.sq:5-26,393` [R] |
| Profile lock | Optional PIN per profile (`pin_salt`, `pin_verifier`); Watch Next publishes nothing for a PIN profile because the launcher is outside the lock | `Library.sq:29-40`, PRIVACY.md [R] |
| Secrets | Android `KeystoreSeal`; Windows Credential Manager (`WindowsCredentials`, `KeychainSeal`); Linux `secret-tool` Secret Service, else a session-only seal | `desktop/engine/.../SecretStores.kt`, `android/.../engine/KeystoreSeal.kt` [R] |
| Library database | SQLite, WAL, `busy_timeout` 15 s, one in-process write serialiser (`LibraryDriver`); a newer library is refused (`NewerLibraryException`) | `library/src/jvmMain/.../LibraryDatabase.kt` [R] |
| Single instance | Lock file beside the library plus a loopback socket; a second launch raises the first | `desktop/app/.../SingleInstance.kt`, DECISIONS.md 2026-11-30 (B-103) [R] |
| Deep link precedent | `reflux://watch/<item>` and legacy `reflux://play/`, with an optional profile, used by Android TV Watch Next | `android/.../launcher/WatchNextLink.kt` [R] |

Implementation status of the feature as a whole: **Missing**. Parts: change detection while open **Implemented and verified** for local folders and availability, **Partially implemented** for servers (full rescan on availability only, no server push).

## Shared architecture

```mermaid
flowchart TD
    subgraph Platform adapters
        S1[Android WorkManager periodic work]
        S2[Windows Task Scheduler one-shot or tray]
        S3[Linux systemd user timer or autostart]
        S4[Open app: in-process timer and push]
    end
    S1 --> RUN
    S2 --> RUN
    S3 --> RUN
    S4 --> RUN
    RUN[MonitorRunner.runOnce - budget, lock, eligible sources]
    RUN --> SIG[SourceChangeProbe per source: cheap signal]
    SIG -->|unchanged and backstop not due| QUIET[Record check, no scan]
    SIG -->|changed or backstop due| SNAP1[Snapshot before: version ids and episode identities]
    SNAP1 --> REF[LibraryPipeline.refresh source]
    REF --> SNAP2[Snapshot after]
    SNAP2 --> DIFF[EventDetector: after minus before minus baseline]
    DIFF --> OUT[(monitor_event outbox: dedupe key, grouping)]
    OUT --> POL[NotificationPolicy: profile, PIN, quiet hours, preferences]
    POL --> SINK[NotificationSink port]
    SINK --> N1[Android channel notification]
    SINK --> N2[Windows toast]
    SINK --> N3[freedesktop notification]
    SINK --> HIST[In-app notification history]
    N1 --> DL[DeepLinkOpener: reflux://...]
    N2 --> DL
    N3 --> DL
    HIST --> DL
```

### Components

| Component | Where | Responsibility |
| --- | --- | --- |
| `BackgroundScheduler` (port) | `library` (interface), per platform (implementation) | Schedule and cancel a recurring pass; tell the runner the platform's time budget |
| `MonitorRunner` | `library`, common code | One pass: choose sources, probe, refresh, detect, store, notify. Idempotent; safe to kill at any point |
| `SourceChangeProbe` | optional capability of a source, observed not declared | `suspend fun signal(since: Watermark): Signal` returning `Unchanged`, `Changed(newWatermark)` or `Unknown` (the principle "capabilities observed, never declared") |
| `EventDetector` | `library`, pure | Takes two snapshots plus baseline and returns events; no I/O, fully unit-testable |
| `monitor_event`, `monitor_state` | `Library.sq` (forward-only migration) | Outbox with delivery state; per-source watermark and baseline |
| `NotificationPolicy` | `library`, pure | Which profile may see which event, wording tier, quiet hours, grouping |
| `NotificationSink` (port) | per platform | Post, replace and withdraw a notification; report whether the OS allows it |
| `DeepLinkOpener` | `ui` (routing), per platform (entry) | Open `reflux://…` on the right profile and screen |

One implementation of business logic: probe choice, diff, dedupe, grouping, wording keys, preferences and policy are common code under the existing `library`/`core` split; the adapters contain only OS calls [I, high]. Wording lives in the same string resources as the app, so notifications follow the app language.

### Detecting events: the before and after diff

The library already has a stable identity for a file version (`StableIds.versionId(MediaLocation(sourceId, path))`) and for a work (`identity_key`, `item` rows) [R]. A pass takes, per source:

1. `before`: set of version IDs at the source, plus for each its episode identity (show key, season, episode) or movie identity.
2. The refresh.
3. `after`: the same.
4. `added = after - before`, then `new work = identity not present anywhere in the visible library before` (so a second copy of an episode already held from another source is a *new version*, not a new episode).

Rules that follow from the data model:

- **Renames and moves** create a new version ID. Treat a path that disappears and a path that appears in the same pass with the same size and modified time as one file, not an addition [I, medium].
- **Re-identification** (`unifyWorks`, Identify) can change an item ID. Events use the version IDs and `identity_key`, never `item.id`, as the dedupe basis, so merging two works does not produce a second "added" [I, high].
- **Watermark from the source, not the device clock.** For Jellyfin and Emby, keep the greatest `DateLastSaved` seen; for Plex, the greatest `addedAt`/`updatedAt`; compare only with the server's own values [I, high].
- **Metadata appearing later.** A file can be added before its title is identified. The event is held until the enrichment stage has run in the same pass, up to one retry window, so the first notification names "Black Clover" rather than a file name; if still unidentified it uses the file-name parse, which the library already shows [I, medium].

### Baselines and the quiet first scan

- A source with no `monitor_state` row, a source just added, and a source whose connection was replaced get a **baseline pass**: the pass runs, `monitor_state.baseline_at` is set, and no event is emitted. This is needed because `added_at` is the insertion time, so adding a 4,000-item server would otherwise read as 4,000 additions [R, `PlanApplier.kt:51`].
- Enabling notifications for the first time baselines every source at that moment.
- A source back after being unavailable is not a baseline: its *return* is an event (source restored), and files that appeared meanwhile are real additions. A source whose scan came back `EMPTY_KEPT` or `UNAVAILABLE` (`ScanReport.Status`) never produces "removed" or "added" events, matching the library's rule that availability never changes the library [R].
- A very large diff (default: more than 25 works in one pass) is summarised as one *library updated* event, not 25 notifications.

### Dedupe keys and grouping

| Event | Dedupe key | Grouping |
| --- | --- | --- |
| Movie added | `movie:<identity_key>` | By pass: up to 3 titles named, then a count |
| Episode added | `ep:<show identity>:<season>:<episode>` | By show and season within one pass and, for a quiet period of 6 hours, by show: a later pass replaces the earlier notification and widens its range |
| Season added | `season:<show identity>:<season>` | A season that appears whole (at least 3 episodes in one pass, none earlier) replaces its episode events |
| Library updated | `lib:<source id>:<pass date>` | One per source per day |
| Download completed / failed | `dl:<download id>:<state>` | By pass; failures never merged with successes |
| Source unavailable / restored | `src:<source id>:<state>:<outage start>` | One of each per outage |

A key is stored with the event; an insert that conflicts is dropped, so a crash, a retry or two overlapping passes cannot notify twice [I, high]. An event is *delivered* once; replacement of a grouped notification uses the platform's replace mechanism (Android notification ID, `replaces_id` on Linux, toast tag and group on Windows) [O for Linux below].

### Outbox and notification history

Proposed tables (forward-only migration, a MINOR change under VERSIONING.md [R]):

```text
monitor_state(source_id PK, watermark TEXT, baseline_at INTEGER, last_check_at INTEGER,
              last_changed_at INTEGER, last_error TEXT, failures INTEGER)
monitor_event(id PK, dedupe_key UNIQUE, kind, source_id, profile_id NULL, item_id NULL,
              show_key NULL, season NULL, first_number NULL, last_number NULL, count,
              created_at, notified_at NULL, read_at NULL, channel_state)
```

`monitor_event` doubles as the in-app "What's new" history, the only surface that works on every platform, including those where system notifications are blocked or absent. It is bounded (90 days or 500 rows) and cleared with the profile's history clear (`history_cleared_at`) [R].

### Profiles and privacy

- Sources are shared (`profile_id` null) or one profile's account [R]. An event carries `profile_id` null for a shared source and the owning profile otherwise.
- **PIN profile:** no titles in any system notification. Either nothing (the Watch Next precedent) or a generic "New media is available" with no title, source or profile name, with Android's public version (`setPublicVersion`) and `VISIBILITY_PRIVATE` [I, medium]. Recommendation: nothing by default, one opt-in generic line. Events are still recorded and appear in the in-app history after the profile is unlocked.
- **Several profiles:** a notification is posted for each profile that has notifications on and no PIN, and names the profile when more than one profile is visible (the library keeps a single profile invisible until a second exists [R, `Profiles.kt`]). Which profile opens on tap is carried in the link (`profile=` as `WatchNextLink` does) [R].
- **Content ratings and hidden items:** the library has no per-profile visibility column beyond `item`/`version.visible` and source inclusion (`included`) [R]; the monitor must evaluate the same visibility the home screen uses (`visibleSources`, `included`) before it names a title. A source with `included=0` produces no events.
- **Lock screen and screenshots:** the title of personal media is sensitive. Default notification content on a locked Android device is the generic version; the full text shows after unlock [I, medium].

### Preferences

Stored per profile (`profile_setting`) except device-level ones (`setting`):

| Setting | Default | Level |
| --- | --- | --- |
| Notify about new media | **Off** (informed opt-in, like statistics [R]) | profile |
| Movies / episodes / seasons / library updates | On once the master switch is on | profile |
| Download completed / failed | On, in-app only until background downloads exist | profile |
| Source unavailable / restored | **Off** (noisy on laptops that move networks) | device |
| Only on Wi-Fi / unmetered | On | device |
| Check interval | 60 min (Android 15 min floor [O]); desktop 30 min | device |
| Quiet hours | Off | device |
| Per-source mute | Off | source |

### Deep links

Extend the existing scheme [R] rather than add one: `reflux://item/<id>?profile=<id>` (movie, show), `reflux://season/<show id>/<n>`, `reflux://downloads`, `reflux://source/<id>`, `reflux://whatsnew`. Android uses an explicit, immutable `PendingIntent` to `MainActivity` (`launchMode=singleTask` [R]), so no exported intent filter is needed. Windows registers `reflux` under `HKCU\Software\Classes` at install and uses toast `activationType="protocol"` [I, medium, verify]; Linux uses the desktop entry's `MimeType=x-scheme-handler/reflux` [I, medium]. `SingleInstance` forwards a link to the running instance as it forwards a raise today [R]; its current message carries only "come forward", so it needs a payload (open item 6).

## Database contention and the desktop process model

**Facts [R].** `LibraryDatabase.open` sets WAL, `synchronous=NORMAL`, `busy_timeout=15000`. `LibraryDriver` serialises writes inside one process. `LibraryConcurrencyTest` documents that another program holding the library longer than Reflux waits makes the write fail. A large library scan writes in one transaction, "seconds long on a slow machine". `SingleInstance` locks a file beside the library and refuses a second *interactive* Reflux.

**Risk.** A scheduled worker is a second process on the same file. SQLite WAL allows concurrent readers with one writer across processes, so reads are safe; a long scan transaction in the worker can starve the open app's writes (watch state saves, favourites) past 15 s, and the converse [I, high].

**Rule: one writer process at a time.**

1. The worker takes the same instance lock as the app. If the app holds it, the worker exits at once: the app's own in-process monitor does the work while open (`AppState` already runs the pipeline) [I, high].
2. If the app is launched while a worker holds the lock, the worker is asked to yield: it finishes the current batch, commits, closes and exits, and the launch proceeds. This needs a new message in `SingleInstance` (the held lock currently ends in "STARTING" or "STUCK" answers for a holder without a window [R]) and a bounded wait in the launcher; **Research required** (open item 6).
3. The worker commits in small batches (the pipeline already enriches in `BATCH = 50` units [R]) so the window in which it holds the write lock stays short; scans stay one transaction per source as today, which is the part to measure.
4. Android is one process for the app and WorkManager (same UID, same process unless `android:process` is set), so the in-process serialiser applies and no second writer exists [I, high]. The pipeline mutex must be shared between the activity and the worker: a process-scoped singleton `LibraryPipeline` is required (today `AppState` owns it) [I].

### Headless desktop mode versus tray residency

| Option | What runs | Cost | Promise | Verdict |
| --- | --- | --- | --- | --- |
| A. Scheduled one-shot, headless (`reflux --monitor-once`) | A short JVM start, one pass, exit | No resident memory; each run pays JVM start (windowed start to a mapped window was 2.8 s warm, 6.5 s cold in the Linux VM, B-041 [R], of which Compose and mpv are most; a headless pass loads neither) | Latency up to the interval; only while the user session exists | **Recommended default** |
| B. Resident tray process | JVM stays; watchers and WebSocket live | A resident JVM; the windowed app measured about 1.05 GB RSS during 1080p playback [R, RC1-PART-3-RESULTS C1]; a headless one has not been measured | Near-immediate for push sources | Optional later mode; no tray exists today [R] |
| C. Hide window, keep app | Compose runtime stays loaded | The largest | Same as B | Rejected |

**Feasibility of A [I, medium].** The library, sources, HTTP and SQLDelight need no AWT. `Main.kt` runs `prepareToolkit` and Compose before anything else, so a second entry point (a `main` that parses `--monitor-once`) is needed, built into the same jlinked runtime. It must avoid the Windows launcher-plus-child pair noted in B-026 [R] (two processes named Reflux): the scheduled task should start the child directly or use a console-subsystem launcher. **Not established:** headless RSS and CPU. Settle by measuring `java -Xmx256m -XX:+UseSerialGC` one-shots against a 5,000-item Jellyfin library and a 20,000-file SMB share, recording peak RSS and wall time in VERIFICATION.md.

**Secrets in the worker.** The worker needs the source credentials the app holds:

| Platform | Store | Background access | Locked case |
| --- | --- | --- | --- |
| Windows | Credential Manager, current user | Works in the user's session without UI | Not signed in: no session, no run |
| Linux | Secret Service through `secret-tool`; `SessionSeal` otherwise | A locked keyring fails (`SecretServiceStore.locked()` throws "the keyring is locked") | The worker must **not** treat a locked keyring as a lost sign-in; B-171 fixed the same mistake in the app (commit `ead7b52`). Mark the source "waiting for keyring", skip it, notify nothing, retry next pass. A session-only seal is empty in a new process, so those sources cannot be monitored |
| Android | `KeystoreSeal` (AndroidKeyStore; no unlocked-device or authentication requirement found in the code) | Readable after first unlock [I, medium] | Before first unlock after boot: skip |

## Sources

Legend: **Push** = a signal that works only while a process is connected; **Poll** = a request a scheduled pass can make; **Cost** = what one check costs.

| Source | Change signal available | Mode | Cheapest check | Full cost today | Background credential |
| --- | --- | --- | --- | --- | --- |
| Local folder | `WatchService` (Windows, Linux) [R]; Android SAF: none implemented | Hybrid (push while open, poll otherwise) | Walk and compare `modifiedAtEpochMs`; or compare root and subdirectory `lastModified` | One tree walk, cheap on local disks | None |
| Jellyfin | WebSocket `LibraryChanged` (`LibraryUpdateInfo`: `itemsAdded`, `itemsRemoved`, `itemsUpdated`, `foldersAddedTo`) [O]; `GET /Items` with `minDateLastSaved` and `startIndex`/`limit` [O] | Hybrid | `GET /Items?Recursive&IncludeItemTypes=Movie,Episode&MinDateLastSaved=<mark>&Limit=1` returns the count of changed items | Whole catalog paged | Per-profile token, from the keyring |
| Plex | WebSocket and server-sent events notifications [T, low]; webhooks need Plex Pass on the server's admin account [O] | Poll (webhooks excluded) | Newest entries by `addedAt` per section; `library/sections` per-section timestamps unverified | Whole sections paged | `X-Plex-Token` per server |
| Emby (planned) | WebSocket `LibraryChanged`, delivery may lag about a minute [O, T]; `MinDateLastSaved` present in the OpenAPI [O] | Hybrid | As Jellyfin | Whole catalog | Token |
| SMB | `CHANGE_NOTIFY` (a held request, optional watch tree) [O]; smbj has `Directory.watchAsync` on master [O], not confirmed in 0.15.0 | Poll in a worker; push while open | Compare directory write times by descending the tree | One directory query per directory | Username and password |
| WebDAV | None; `getetag`, `getlastmodified` properties [O RFC 4918] | Poll | `PROPFIND` Depth 1 with `getetag` on the root, trusted only if the server is observed to change a collection's tag when a descendant changes | `PROPFIND` per directory | Basic or Digest credentials |
| DLNA (planned) | `SystemUpdateID` (poll) and evented `LastChange`/`ContainerUpdateIDs` [O spec, T] | Poll | `GetSystemUpdateID` is one SOAP call; compare to the stored value | Browse every container | None (LAN) |

Per-source notes.

- **Jellyfin [O].** The stable OpenAPI (fetched 2026-12-13) lists `LibraryChanged` among the session message types and gives `GET /Items` the parameters `minDateLastSaved` ("The minimum last saved date. Format = ISO.") and `minDateLastSavedForUser`. `DateLastSaved` changes on any save, including metadata refresh, so a changed count means "something changed", not "something was added"; the diff decides. Reflux already requests `DateCreated`; using it as the arrival time for an item that the first scan finds late is a refinement. The WebSocket needs a long-lived connection and is not available to a one-shot pass. Confidence: high for the REST parameters, medium for WebSocket behaviour without a live server.
- **Plex.** Official notification documentation for the server's WebSocket could not be found; the sources are community threads and AsyncAPI listings [T, low]. Webhooks, including `library.new`, are a Plex Pass feature for the server's admin account and are sent to a URL the user configures, which a local-first player cannot receive [O: support.plex.tv webhooks article; I]. Reflux reads `addedAt` and `updatedAt` already [R], so a "newest N per section" check is feasible; whether `library/sections` exposes a section timestamp cheap enough to skip the listing needs a live server (research required). Pointing a server at a third-party webhook relay would send the user's library events off the device, against the project's principles.
- **Emby.** Same shape as Jellyfin, with the lag caveat; Emby's webhook plugin requirement is **not established** (not found in the pages opened).
- **SMB.** The protocol defines `CHANGE_NOTIFY` as a request the server holds until a change, and a server whose object store does not support it answers `STATUS_NOT_SUPPORTED` [O]. A worker that exits cannot hold it, so the signal helps the open app and a resident mode only. Every Reflux walk lists each directory once; cost scales with directory count, not file count [I].
- **WebDAV.** RFC 4918 defines `getetag` for resources; it does not say a collection's tag changes when a member's descendant does. Servers that propagate tags (some sync servers) make a one-request check; others do not. Reflux must observe this per share (write nothing: it can only compare tags over time, so the first signal is "tag changed on a pass where the listing also changed" before it trusts the shortcut) [I, medium].
- **DLNA.** `SystemUpdateID` is a counter a control point can poll [T via Microsoft documentation]; some servers never change it, so a source that returns the same value across a listing that changed is marked "signal unreliable" and falls back to browsing [I].
- **Local on Android.** SAF tree URIs can be queried with `DocumentsContract` but walking is slow and observation of a tree URI by a `ContentObserver` varies by provider; not verified. Research required.

**Credentials when the keyring is locked:** covered above. Every source adapter must report `SignInRequired` (the `sign_in_required` column exists [R]) separately from "credential store unavailable", and a notification about the latter is never sent for a locked keyring.

## Platforms

"Can run" means the platform allows scheduling; "guaranteed" means a promise Reflux can make. None of the platforms below gives a guarantee for a user-space app; the honest promise column states what Reflux says.

### Android phone and tablet

| Topic | Fact | Source |
| --- | --- | --- |
| Periodic work | Minimum repeat interval 15 minutes; actual time depends on constraints and system optimisation; constraints can delay or skip a run | [O] developer.android.com WorkManager "Define your work" |
| Doze | Defers jobs, network, standard alarms; `WorkManager` tasks do not run in Doze, until a maintenance window | [O] Doze and App Standby |
| App Standby buckets | Active, working set, frequent, rare, restricted; limits apply on battery. Restricted (Android 13 and later: 8 days without interaction) allows jobs once per day in a 10-minute batched session, and only with another job running | [O] App Standby buckets |
| Notification as interaction | Tapping a notification promotes the app to the active bucket; swiping it away does not | [O] same page |
| Battery exemption | Google Play policy prohibits requesting exemption from Doze and App Standby unless the core function is adversely affected | [O] Doze page |
| Notification permission | `POST_NOTIFICATIONS` runtime permission from Android 13; a new install has notifications off until granted; ask in context | [O] Notification runtime permission |
| Channels | From Android 8 every notification needs a channel; users control each | [O] Create and manage notification channels |
| Push | FCM would need a server that sends messages; Reflux has no backend and no Google Play Services dependency (none found in the build files) | [R, I] |
| OEM behaviour | Some vendors add their own background limits with no API (for example Xiaomi's MIUI, documented by a third party; the Xiaomi Pad 7 used for testing runs HyperOS, which was not checked against that page) | [T] dontkillmyapp.com/xiaomi |

Design: a `PeriodicWorkRequest` (unique work name, `KEEP`) with `NetworkType.CONNECTED` (or `UNMETERED` per preference), no charging constraint, repeat 60 minutes with a flex window; a `CoroutineWorker` calling `MonitorRunner.runOnce(budget = 8 minutes)`. WorkManager (Apache-2.0, to be confirmed against the dependency licence check [I]) is not in the build today [R]. No foreground service, no exact alarm, no battery-optimisation request (policy and DECISIONS.md "no background playback"). The app suggests, in Settings, the system page for the user to choose "unrestricted" only where the vendor is known to kill background work and only as a help link, never a prompt.

Honest promise: "Reflux checks about every hour when Android allows it. If you have not opened Reflux for several days, Android may check only once a day, and some phones stop background work entirely. Open Reflux to see what is new." Latency: typically 15 to 90 minutes; worst case about a day or never on a restricted bucket or aggressive OEM. Android 13 and later: permission requested when the viewer turns the switch on, with the rationale shown first; a denial leaves the in-app history working.

### Android TV and Google TV

[O, could not establish] Google's current documentation for TV-specific notification presentation was not found in the pages opened. Android TV renders notifications in a system panel on some builds and not others; whether a one-APK Reflux notification is shown on Google TV 16 is **Research required**: post a test notification on the `Reflux_TV` emulator and read what the launcher does. Until then the TV surfaces are: the **Watch Next row** (a "new episode" program for shows the viewer already follows, extending `WatchNextPublisher` [R], which already runs on Android TV and is skipped on Fire OS), and in-app "What's new". A TV is mostly off or asleep, so a periodic pass on a TV mostly finds the device idle; the honest promise is "when you open Reflux and in the Watch Next row".

### Fire TV (Fire OS)

[O] Fire TV uses the standard Android notifications API with three local types: heads-up (bottom of the screen, fades after a few seconds), toasts (not stored) and standard (stored in the Notification Center under Settings). Progress displays and stacked notifications are not supported, so grouping is not available; Amazon's Fire OS 7 notes say Android 8 background-service limits apply and recommend job schedulers. Amazon's pages were opened 2026-12-13 and do not describe a periodic scheduling limit beyond that [O]. Reflux publishes no Watch Next rows on Fire OS by decision (DECISIONS.md 2026-10-18) because the home screen does not read them [R]. Honest promise: "A short heads-up while the Fire TV is awake, and the entry in Notification Center; nothing while it is asleep." Default **off**; the in-app history is the reliable surface. Fire OS 8 blocks custom-view toasts from the background; text toasts remain [O]. Not verified on the physical Fire TV Stick (needs a run).

### Windows

| Mechanism | Runs when | Pros | Cons | Verdict |
| --- | --- | --- | --- | --- |
| Task Scheduler task, per user, at logon plus repeating | Signed-in session; can catch up after wake | No resident process; standard; installer can create it from the per-user install (no administrator needed for a per-user task [I]) | The installer states "no task" today [R]; the ZIP has no installer, so creation must be an in-app opt-in | **Recommended default** |
| Run at login, tray resident (`HKCU\...\Run`) | Signed-in session | Push sources work | A resident JVM; no tray exists in the app [R] | Optional later |
| Windows App SDK background | Packaged apps | Official activation model | Needs MSIX packaging; Reflux is unpackaged | Not applicable until a Store package exists |

**Toast from an unpackaged JVM app [O].** Microsoft's AppUserModelID article states that "without a valid shortcut installed in the Start screen or in All Programs, you cannot raise a toast notification from a desktop app", and recommends the installer set the shortcut's AppUserModelID. Reflux sets none: its shortcuts "name no AppUserModelID because the app sets none" (RELEASE.md) [R]. So: the installer adds an explicit AUMID (for example `dev.rsxdevelops.Reflux`) to the Start-menu shortcut (Inno Setup `[Icons]` supports an AppUserModelID parameter [I, verify]), the process sets the same ID, and the JVM calls the WinRT toast API through JNA or a small native helper (`ToastNotificationManager.CreateToastNotifier(aumid)`) [I, medium]. A ZIP install has no shortcut, so toasts need a first-run "create shortcut" step or fall back to `java.awt.TrayIcon.displayMessage` ("Displays a popup message near the tray icon") [O, Javadoc], which needs a tray icon and is shown under the Java process's identity. Activation after the process has exited needs either protocol activation (toast `activationType="protocol"`, with `reflux://` registered by the installer) or a COM activator CLSID; the quickstart I opened covers MSIX and WinUI only, so the unpackaged route is **Research required** with a prototype. Toasts are not shown for elevated apps [O], so the worker must run un-elevated. Unsigned: toasts, tasks and protocol handlers do not depend on a signature [I]; Smart App Control, where on, blocks the whole app (RELEASE.md "Windows: unsigned distribution") [R].

Honest promise: "While you are signed in to Windows, Reflux checks every 30 minutes (every few minutes for a folder on this computer, if you choose the resident option) and shows a Windows notification. Not while signed out, asleep or off." Latency typically up to the interval.

### Linux (Ubuntu .deb, .rpm, Arch, tarball)

- **Scheduling [O].** A `systemd` user timer with `Persistent=true` triggers the service immediately on activation if a run was missed while the machine was off (`systemd.timer(5)`). `loginctl enable-linger` keeps a user manager alive after logout, but a lingering user has no session for notifications or an unlocked keyring, so it is not recommended [I]. The simplest path that works on every desktop is an XDG autostart entry for a resident process; the more frugal path is a user timer the app writes into `~/.config/systemd/user/` when the viewer opts in (the same "app writes its own per-user file" pattern as `LinuxDesktopEntry`, but never for a package-managed install without the user's choice) [R, I].
- **Notifications [O].** `org.freedesktop.Notifications.Notify(app_name, replaces_id, app_icon, summary, body, actions, hints, expire_timeout)`; `replaces_id` lets a later pass update the same notification, which implements grouping. Reflux reaches the keyring by running `secret-tool`, so a `notify-send` or `gdbus call` process fits the existing pattern [R, I]. The "default" action and click handling require the *caller* to stay alive to receive `ActionInvoked`; a one-shot worker exits, so click-to-open works only in a resident mode or through the portal notification interface [I, medium, research required]. Honest wording: a notification from a timer pass is informational; the in-app history is the target.
- **When there is no session** (SSH, console, a headless server): no notification daemon, no keyring: Reflux monitors nothing there and says so.
- **Package-managed installs** carry `lib/installed-by-package` [R]; they update through the distribution, and the timer unit would be created per user on opt-in. Flatpak is not delivered [R], so no portal sandbox concerns now.

Honest promise: "While you are signed in to your desktop session and a notification service is running, every 30 minutes. A locked keyring pauses monitoring of servers until it is unlocked."

### Table: platform by source, latency and honest promise

Latency is the expected time from the change to the notification when the platform allows a run; it is [I] until measured. "Open" means a Reflux process is running.

| Platform | Source | Expected latency (background) | Latency (app open) | Honest promise |
| --- | --- | --- | --- | --- |
| Android phone, tablet | Jellyfin, Emby | 15 to 90 min, up to a day if the app is rarely used | seconds (WebSocket, later) | Best effort, about hourly, not guaranteed |
| | Plex | 15 to 90 min | availability check cadence | As above |
| | SMB, WebDAV | 30 to 120 min (a tree walk each pass on mobile data is off by default) | pass cadence | As above; Wi-Fi only by default |
| | Local (SAF) | Not provided in the first version | scan on open | In-app only |
| Android TV, Google TV | Any | Not promised | on open | Watch Next row and in-app history; system notification pending a test |
| Fire TV | Any | Not promised | on open | Heads-up when awake, Notification Center entry; default off |
| Windows | Local folder | 30 min (scheduled), seconds (resident) | seconds | While signed in |
| | Jellyfin, Emby, Plex | 30 min | seconds (WebSocket later) | While signed in |
| | SMB, WebDAV | 30 to 60 min | pass cadence | While signed in |
| Linux | Local folder | 30 min (timer), seconds (resident) | seconds | While signed in, with a notification service |
| | Jellyfin, Emby, Plex | 30 min | seconds | While signed in; keyring must be unlocked |
| | SMB, WebDAV | 30 to 60 min | pass cadence | As above |
| Any | DLNA (planned) | 30 min via `SystemUpdateID` | pass cadence | As above |

## Events

Wording uses the reference style: title is the event name; body is `{Show} - Episode {n} added for Season {s}`. Titles come from the library's own display title; nothing is fetched to build a notification.

| Event | Trigger | Dedupe key | Grouping rule | Default | Deep link | Wording (title / body) |
| --- | --- | --- | --- | --- | --- | --- |
| Episode added | New episode identity in a source, after baseline | `ep:<show>:<s>:<e>` | By show and season in a pass; later passes in 6 h widen the same notification | On (when master on) | the episode's show page, episode focused | "Episode added" / "Black Clover - Episode 11 added for Season 2"; several: "3 episodes added" / "Black Clover - Episodes 11 to 13 added for Season 2" |
| Movie added | New movie identity | `movie:<identity>` | Up to 3 titles named, then "and N more" | On | movie page | "Movie added" / "Dune: Part Two added" |
| Season added | At least 3 episodes of a season, none earlier, in one pass | `season:<show>:<s>` | Replaces the episode events it contains | On | show page, season selected | "Season added" / "Black Clover - Season 2 added" |
| Library updated | Over 25 works in a pass, or a rescan with removals and additions | `lib:<source>:<day>` | One per source per day | On | home, Recently Added | "Library updated" / "Home Server has 40 new items" |
| Download completed | Download state becomes `COMPLETED` | `dl:<id>:completed` | By pass | On, **in-app only** until background downloads exist | Downloads screen | "Download complete" / "Dune: Part Two is ready offline" |
| Download failed | State `FAILED` or `UNAVAILABLE`; the failure category is the pipeline's `DownloadFailure` | `dl:<id>:failed` | Never merged | On, in-app only | Downloads, the item | "Download failed" / "Dune: Part Two could not be downloaded. Not enough space." |
| Source unavailable | A source that was `AVAILABLE` has not answered for 3 consecutive passes (not one) | `src:<id>:down:<start>` | One per outage | **Off** | Sources | "Source unavailable" / "Home Server cannot be reached" |
| Source restored | Availability returns | `src:<id>:up:<start>` | One per outage; only if "unavailable" was shown | **Off** | Sources | "Source restored" / "Home Server is back" |

Events for a PIN profile follow the privacy rule above. "Sign-in required" (the `sign_in_required` flag) is a separate, default-on, once-per-source event with the same shape, because a monitor that silently stops is the worse failure; its wording names the source, not media.

## Acceptance criteria

1. With notifications on and a source baselined, adding one episode to a Jellyfin, Plex, local, SMB and WebDAV source while Reflux is closed produces exactly one notification with the reference wording within the platform's stated latency, on the platform's test environment (device, emulator, VM) labelled as such in VERIFICATION.md.
2. Adding a new source, enabling the feature, restoring a source and the first pass after an upgrade produce no "added" notification (quiet first scan).
3. Two passes that see the same files produce one notification (dedupe); killing the process between writing the event and posting it produces one notification on the next pass, not zero or two.
4. A rename, a move, an Identify correction and a work merge produce no addition.
5. With a PIN on the active or owning profile, no title appears in any system notification; the history shows the events after unlock.
6. A locked Linux keyring, an unreachable source and a sign-in required are each distinguishable in the history and never reported as "removed" or as additions.
7. The open app and a scheduled worker never run a scan in parallel on one library; launching the app during a worker pass starts within the stated bound (proposed: 5 s) and leaves the database intact.
8. Notifications stay off until chosen, nothing is sent to a Reflux server, and the Settings text states each platform's promise. PRIVACY.md is updated for the new local notification record and the new background requests (same hosts as today).
9. Tapping a notification opens the named item on the right profile on Android, Windows and Linux (Linux only where the platform allows, otherwise the history screen).
10. A pass on a 5,000-item Jellyfin library with no change completes in under 10 s and one request; the figure is to be confirmed by measurement, not assumed.

## Risks

| Risk | Effect | Mitigation |
| --- | --- | --- |
| Android background limits and vendor task killers | Late or no checks | Honest wording; in-app history; no policy-violating exemptions; test on the Xiaomi Pad 7 as the known-hostile case |
| Two writers on SQLite | Failed writes, slow UI | One-writer rule, yield protocol, small batches |
| Large diffs from re-identification | Notification floods | Version-ID based diff, flood cap, baseline |
| Titles on locked screens | Privacy leak | PIN rule, public versions, off by default |
| Windows toast prerequisites for unpackaged apps | No toasts on ZIP installs | Installer-created AUMID shortcut, tray balloon fallback, history |
| Linux without a notification daemon or with a locked keyring | Silent monitor | Report state in Settings, never fake success |
| Metadata provider (Trakt) being asked from background | Extra network use | Off the monitor path: background passes skip enrichment beyond file-name identification unless the user has online metadata on, and use the same rate gate |
| Battery and data use | User annoyance | Wi-Fi only default, no wake-ups under 15 min, back-off after failures |
| Scope creep into downloads in the background | Reopens an explicit decision | Keep D3 explicit |

## Pending decisions

- **D1.** Default check interval: 60 min on Android, 30 min on desktop (proposed).
- **D2.** Locked-profile policy: nothing, or a generic line (proposed: nothing by default).
- **D3.** Whether downloads may continue with the app closed; without it, download events are in-app only.
- **D4.** Desktop resident mode (tray): needed at all, and whether it ships in 1.0.
- **D5.** Which profiles are notified when several exist and none is active.
- **D6.** Whether to add WorkManager as a dependency (licence and size review).

## Open items to settle

1. Headless one-shot memory, CPU and wall time (measure).
2. Plex per-section timestamp cheap check; Plex notification stream behaviour (live server).
3. WebDAV tag propagation behaviour on at least two servers.
4. Android TV and Google TV notification presentation on `Reflux_TV`; Fire TV on the physical stick.
5. Windows unpackaged toast with protocol activation, from the JVM, installed and ZIP.
6. `SingleInstance` yield and link-forward protocol.
7. smbj 0.15.0 `Directory.watchAsync` present in the shipped jar.
8. Linux click-to-open through the notification portal.

## Recommended order

1. Shared model: tables, `EventDetector`, baseline, dedupe, policy, history screen, tests with fake sources. No platform code.
2. Android: scheduler, channels, permission flow, deep link, Jellyfin and Plex cheap checks. First device verification on the Pad 7 and the Nothing Phone.
3. Windows: headless entry point, per-user task, AUMID shortcut, toast, protocol link.
4. Linux: user timer, `notify-send`-style sink, locked-keyring handling.
5. Cheap signals for SMB, WebDAV, local; WebSocket while open.
6. Emby and DLNA signals when their adapters exist.
7. TV surfaces after the emulator and Fire TV findings.

## Sources (accessed 2026-12-13)

- WorkManager, define work: https://developer.android.com/develop/background-work/background-tasks/persistent/getting-started/define-work [O]
- App Standby buckets: https://developer.android.com/topic/performance/appstandby [O]
- Doze and App Standby: https://developer.android.com/training/monitoring-device-state/doze-standby [O]
- Notification runtime permission: https://developer.android.com/develop/ui/views/notifications/notification-permission [O]
- Notification channels: https://developer.android.com/develop/ui/views/notifications/channels [O, from search result]
- Fire TV notifications: https://developer.amazon.com/docs/fire-tv/notifications [O]
- Fire OS 7: https://developer.amazon.com/docs/fire-tv/fire-os-7.html [O]
- Jellyfin OpenAPI (stable): https://api.jellyfin.org/openapi/jellyfin-openapi-stable.json [O]
- Jellyfin `LibraryUpdateInfo`: https://kotlin-sdk.jellyfin.org/dokka/jellyfin-model/org.jellyfin.sdk.model.api/-library-update-info/index.html [O]
- Emby WebSocket: https://dev.emby.media/doc/restapi/Web-Socket.html [O]; Emby OpenAPI: https://swagger.emby.media/openapi.json [O]; LibraryChanged delay: https://emby.media/community/topic/78368-handling-real-time-library-updates-to-the-client [T]
- Plex webhooks: https://support.plex.tv/articles/115002267687-webhooks/ [O]; Plex notifications: https://forums.plex.tv/t/websockets-on-pms/68116 [T]
- MS-SMB2 CHANGE_NOTIFY: https://learn.microsoft.com/en-us/openspecs/windows_protocols/ms-smb2/598f395a-e7a2-4cc8-afb3-ccb30dd2df7c [O, from search result]; smbj `Directory`: https://github.com/hierynomus/smbj/blob/master/src/main/java/com/hierynomus/smbj/share/Directory.java [T]
- RFC 4918 (WebDAV): https://datatracker.ietf.org/doc/html/rfc4918 [O]
- UPnP ContentDirectory v4: https://openconnectivity.org/wp-content/uploads/2015/11/UPnP-av-ContentDirectory-v4-Service-20101231.pdf [O, listed, not read in full]
- Desktop toast with an AppUserModelID: https://learn.microsoft.com/en-us/windows/win32/shell/enable-desktop-toast-with-appusermodelid [O]
- App notifications quickstart (packaged WinUI): https://learn.microsoft.com/en-us/windows/apps/develop/notifications/app-notifications/app-notifications-quickstart [O]
- `TrayIcon.displayMessage`: https://docs.oracle.com/en/java/javase/21/docs/api/java.desktop/java/awt/TrayIcon.html [O]
- systemd timers: https://www.freedesktop.org/software/systemd/man/latest/systemd.timer.html [O]; linger: https://www.freedesktop.org/software/systemd/man/latest/loginctl.html [O]
- Desktop Notifications specification: https://specifications.freedesktop.org/notification-spec/latest/protocol.html [O]
- OEM background limits (Xiaomi): https://dontkillmyapp.com/xiaomi [T]

Repository documents: [OFFLINE.md](../../../product/OFFLINE.md), [PRIVACY.md](../../../release/PRIVACY.md), [VERSIONING.md](../../../release/VERSIONING.md), [RELEASE.md](../../../release/RELEASE.md), [DECISIONS.md](../../../decisions/DECISIONS.md), [BETA-BUG-TRACKER.md](../../../BETA-BUG-TRACKER.md), [V1.3 plan](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15).

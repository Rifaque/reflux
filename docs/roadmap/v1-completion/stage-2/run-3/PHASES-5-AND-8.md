# Phases 5 and 8: code map and plan

Read-only mapping. Line numbers are from the working tree of 2026-12-16 on `feat/beta-4-foundations`. Several library and ui files have uncommitted edits by another process (Home.kt, KeptHome.kt, Models.kt, AppState.kt, Navigator.kt, RefluxApp.kt); line numbers in those may drift. "inferred" marks anything not read in code.

Pending decisions that govern both phases (DECISIONS.md, "Pending decisions", all still pending): D-28 desktop = scheduled runs, tray only if too heavy; D-29 profiles that turned it on are notified, a PIN profile gets nothing outside Reflux (history inside has it); D-30 hourly Android, 30 min desktop, unmetered, WorkManager yes; D-37 updates (Settings plus one quiet line, link first then hand-over, key offline with second built in, separate advisory file, no Play update library, two backups); D-41 Windows signing (open).

## Findings that shape everything in Phase 5

- The only background-capable detection is `LibraryPipeline.watch` (library/src/commonMain/kotlin/dev/reflux/library/LibraryPipeline.kt:226), started by `AppState` (ui/src/commonMain/kotlin/dev/reflux/ui/state/AppState.kt:495). It reads sources whole. `Library.scan` (library/.../Library.kt:290) returns `ScanReport` (library/.../Models.kt:129) which carries only counts (`added`, `updated`, `removed`, `unchanged`), no identities of what was added. An event detector needs either a before/after snapshot of versions (the research doc's design) or an extension of the report built in `PlanApplier` (PlanApplier.kt:179).
- Writes are serialised in-process by `Library.writing` (Library.kt:323, internal Mutex). Across processes only SQLite WAL with a 15 s busy timeout (library/src/jvmMain/kotlin/dev/reflux/library/LibraryDatabase.kt:40-52). `SingleInstance` (desktop/app/src/main/kotlin/dev/reflux/desktop/SingleInstance.kt) guards the interactive process only; its protocol answers HERE/LEAVING/STARTING/STUCK and has no "yield" message.
- Android: a periodic job runs in the app process (shared `RefluxApplication.environment`, android/app/.../MainActivity.kt:137), so the same `Library`, `LibraryPipeline` (AndroidEnvironment.kt:217) and mutex serve both. No second writer. On desktop `DesktopEnvironment` (desktop/engine/.../DesktopEnvironment.kt:87) owns the pipeline and a worker would be a second process.
- Android already has: POST_NOTIFICATIONS and foreground-service permissions in android/app/src/main/AndroidManifest.xml:13-16 (the BG-02 evidence text "no notification permission in the manifest" is stale), a "downloads" channel (BackgroundDownloads.kt:173, created in `build` at :143), a just-in-time permission ask (download/NotificationAsk.kt, called from MainActivity.kt:310-313), JobScheduler use (BackgroundDownloads.kt:74, :108). No WorkManager in gradle/libs.versions.toml or android/app/build.gradle.kts (androidx entries there: activity, tvprovider, splashscreen only).
- Desktop start-up is not safe for a worker as it stands: `DesktopEnvironment`'s init block runs `connections.sealStored()`, `migrateExcludedSections()`, `adoptProfiles()`, `askForLostSignIns()`, and the registry loads sources with the seal; a worker must not run the writing ones and must not mark sources signed out when the keyring is locked. `ConfigSeal.couldNotRead` (library/.../SourceConnections.kt, `ConfigSeal` at :66) and `SecretServiceStore.locked()` (desktop/engine/.../SecretStores.kt:295) already distinguish "locked" from "lost". The in-memory seal (SecretStores.kt:106) is empty in a fresh process, so such sources cannot be checked by a worker.
- Naming collision: NOTIF-07 "What's new: notification history" and UPD-10 "What's new" (release notes) both claim a "What's new" page. Recommend: NOTIF-07's page is titled "News" and UPD-10's is "What's new in this version" inside About. Needs the developer's choice.

# Phase 5

## BG-01 Background engine
- Status: Missing. ACs: (1) one added episode gives one event, also after a crash between recording and delivering; (2) first pass, restored source and upgrade give no "added"; (3) rename, move, Identify correction give none; (4) app and worker never write together, opening Reflux during a pass starts within 5 s.
- Current code: `LibraryPipeline.refresh` (LibraryPipeline.kt:132), `refreshChanges` (:140), private `refresh(ids)` (:148), `read` (:172), `watch` (:226), `watchAvailability` (:258). `Library.scan` (Library.kt:290), `scanFiles` (:356), `scanCatalog` (:374), report built in PlanApplier.kt:179. `item.added_at` (Library.sq, table item at :101). Stable version ids are described in the research doc as `StableIds.versionId` (not opened, inferred). Desktop lock: SingleInstance.kt. Android in-process mutex: `Library.writing`.
- Missing: `monitor_state` and `monitor_event` tables; before/after diff; a "pass" entry point that runs without UI; per-source baseline; an event key store; a desktop "yield to the app" message; a headless desktop entry (`main()` at desktop/app/.../Main.kt:86 takes no arguments).
- Proposed: new library files `Monitor.kt` (MonitorRunner: choose eligible sources, snapshot versions, call `LibraryPipeline.refresh`, snapshot again, hand to detector, write events), `MonitorEvents.kt` (pure detector, dedupe keys per the research table), queries in `Library.sq` plus `10.sqm` (number inferred: 1..9.sqm exist). UNIQUE dedupe key so a crash or replay cannot double-notify; `notified_at` set after delivery; at-least-once plus key gives AC-1. Baseline: no `monitor_state` row means a silent pass. `ScanReport.Status.UNAVAILABLE` and `EMPTY_KEPT` give no events. Event identity from version id plus `identity_key`, never `item.id`. Desktop: `--monitor-once` branch in Main.kt before `prepareToolkit`, a reduced environment (see BG-03), the instance lock taken by the worker, and a "yield" message so the app can ask a running worker to finish its batch (bounded wait under 5 s). Must NOT change: `Library.scan`'s transaction shape, ProviderGate, Offline.
- Tests: existing `LibraryPipelineTest`, `LibraryConcurrencyTest`, `PartialListingTest`, `RemovalDuringScanTest`, `Beta3MigrationTest`, `ProfileMigrationTest` (migration pattern), desktop `SingleInstanceTest`. Add `MonitorDetectorTest` (rename, move, Identify, second copy, 40 films, whole season), `MonitorOutboxTest` (crash between record and deliver, two runs at once), `MonitorMigrationTest` (10.sqm from Beta 3 libraries; `ProfileIsolationTest` refuses tables without a stated profile or device scope). Environment: JVM; two-process check on Windows and the Ubuntu VM.
- Depends: LIB-01 and LIB-11 (Phase 1), SEC-02. Risks: a long scan transaction in the worker starving the app's 15 s busy timeout (measure on the 11,000-file library); Models.kt and PlanApplier.kt are edited by another process now. Open question: diff by snapshot (recommended) vs extending `ScanReport`; recommend snapshot, leaving `ScanReport` as is.

## BG-02 Background checks on Android
- Status: Missing. ACs: (1) closed Reflux, new episode on a test server notified on both Android devices with the delay recorded; (2) after a forced stop nothing promised and the next start catches up.
- Current code: JobScheduler already used for download retry (BackgroundDownloads.kt:74-82, DownloadRetryJobService.kt) and the user-initiated transfer (DownloadJobService.kt; `scheduleJob` :108). `RefluxApplication` (MainActivity.kt:137) owns the environment; `AndroidEnvironment` (AndroidEnvironment.kt:121) builds library (:144), pipeline (:217), offline, `backgroundDownloads` (:254). `KeystoreSeal` (android/app/.../engine/KeystoreSeal.kt:23) opens "" on any failure (:35-45).
- Missing: WorkManager (or another periodic job), a worker using the shared environment, constraints (unmetered per D-30), "only after first unlock" handling, the Settings promise text.
- Proposed: add `androidx.work:work-runtime-ktx` to gradle/libs.versions.toml and android/app/build.gradle.kts (D-30 says yes; no-dependency alternative: a periodic `JobInfo`, 15 min floor, in a JobService like DownloadRetryJobService, inferred viable). New `android/app/src/main/kotlin/dev/reflux/android/monitor/MonitorWorker.kt` and `MonitorScheduler.kt` (enqueue unique periodic work when a profile's switch is on, cancel when off). The worker must exit quietly when the environment cannot open (library refused, see `LibraryNotOpenedActivity`) or the keystore is unavailable. Must NOT change: DownloadService, DownloadJobService, manifest permissions already present.
- Tests: existing `BackgroundTest` (android/app/src/test/.../BackgroundTest.kt), `DownloadNoticeTest`, on-device `BackgroundDownloadsOnDeviceTest`. Add JVM `MonitorSchedulePolicyTest` (what is scheduled per preference state; nothing on a fresh install), on-device `MonitorOnDeviceTest`. Physical: Nothing Phone (2a) and Xiaomi Pad 7, at least a day each, closed app, a test Jellyfin server adding an episode; record the delay. Never ask for a battery exemption.
- Depends: BG-01, NOTIF-06. Risks: Doze and maker kills (HyperOS, Nothing OS); the 15 min floor. Open: WorkManager vs JobScheduler; recommend WorkManager per D-30.

## BG-03 Background checks on Windows
- Status: Missing. ACs: (1) closed Reflux, person signed in, a new file notified within the stated interval; (2) after turning off and after uninstalling, no task or process remains.
- Current code: none found for tasks (searched `schtasks`, `Register-ScheduledTask`, `autostart` in desktop/ and tools/; only taskkill in tools/release/check_windows_lifecycle.ps1). Installer: desktop/app/packaging/windows/reflux.iss (`CloseApplications=no` :54, `[Tasks]` :104, `[UninstallDelete]` :121). Shelling out: `ProcessRunner` (SecretStores.kt:354). Credentials: `WindowsCredentials` (SecretStores.kt:133). Lock: SingleInstance.kt.
- Missing: headless entry, task creation and removal, an uninstall hook, a worker that avoids window toolkit start-up.
- Proposed (D-28 scheduled runs): `desktop/engine/src/main/kotlin/dev/reflux/desktop/engine/MonitorTask.kt` with a Windows scheduler that creates a per-user task (`schtasks /Create /SC MINUTE /MO 30`, no elevation) running `Reflux.exe --monitor-once`, and deletes it when turned off; Main.kt dispatches on args before `prepareToolkit`; `reflux.iss` gets an `[UninstallRun]` that deletes the task so AC-2 holds even if the person never turned it off; update RELEASE.md's "no service, task, startup entry" statement. Point the task at the child process directly to avoid the launcher-plus-child pair (B-026, research doc; packaging not checked).
- Tests: existing `WindowsInstallerScriptTest` (desktop/app/src/test/.../WindowsInstallerScriptTest.kt), tools/release/check_windows_lifecycle.ps1, `test_inno_setup.py`. Add `MonitorTaskCommandTest` (exact schtasks arguments, JVM) and a Windows script check: create, run, delete, uninstall leaves nothing. Physical: Windows 11 development machine; check it is not in use before driving it.
- Depends: BG-01, NOTIF-06. Risks: JVM start cost per run on a 30 min cadence; a console window flashing (unverified). Open: none beyond D-28.

## BG-04 Background checks on Linux
- Status: Missing. ACs: (1) Ubuntu VM: a new file notified with Reflux closed (VM result); (2) keyring locked: no source marked signed out, nothing notified as lost; (3) turning it off leaves no unit file.
- Current code: none found (searched `systemd`, `autostart`, `OnCalendar` in desktop/ and tools/packaging/linux/; only the window-class `.desktop` writer desktop/app/.../LinuxDesktopEntry.kt). Keyring: `SecretServiceStore` (SecretStores.kt:245), `locked()` (:295), `DesktopSecrets.seal` (:400) falling back to the in-memory seal when no Secret Service answers.
- Missing: user systemd timer and service writer (`~/.config/systemd/user`), enable and disable through `systemctl --user`, a "waiting for keyring" state, Settings text saying an in-memory sign-in cannot be checked in the background.
- Proposed: `LinuxUserTimer` in MonitorTask.kt (desktop/engine), writing units only when turned on and removing them on off, run through `ProcessRunner`. The worker builds its seal via `DesktopSecrets.seal`; if `couldNotRead(id)` or the seal is the in-memory one, it skips the source with state "waiting for keyring" and writes no `sign_in_required`. Packages (tools/packaging/linux/*.sh) install no units, so package removal needs no hook.
- Tests: existing `SecretServiceStoreTest`, `CredentialStorageTest`, `SecretsLeaveNoTraceTest`, `SecretServiceLiveTest`. Add `LinuxUserTimerTest` (generated text, JVM), `MonitorLockedKeyringTest` (a SecretStore that throws; asserts no sign-in-required write). Environment: Ubuntu QA VM `Reflux-QA-Ubuntu-26.04`, recorded as a VM result; no snapshots.
- Depends: BG-01, NOTIF-06, SEC-02. Risks: user timers need a logged-in user (or lingering): say so in Settings; VM stalls on this host.

## BG-05 New media on televisions
- Status: Partially implemented. ACs: (1) Google TV emulator: a new episode of a watched show reaches Watch Next (emulator evidence); (2) what each television does with a notification is recorded before any promise.
- Current code: `WatchNextPublisher` (android/app/.../launcher/WatchNextPublisher.kt: `publish` :61, `publishes(tvProvider, fireOs)` :176, false on Fire OS), `WatchNext.plan` (library/.../WatchNext.kt:92), `WatchNext.programs(library)` (:30), `WatchNextLink` (android/.../launcher/WatchNextLink.kt:13-36), `MainActivity.keepWatchNextCurrent` (:286). Tests: `BackgroundTest.watchNextIsWrittenOnlyWhereALauncherShowsIt`, `WatchNextTest`, on-device `WatchNextOnDeviceTest`.
- Missing: an event-driven "new episode of a followed show" row (programs derive from continue and next-up state; body of `programs` not fully read), the "What's new" surface (NOTIF-07), a recorded notification test on Google TV and Fire TV, Fire TV default off.
- Proposed: the monitor pass calls `WatchNextPublisher.publish` after events are written (same process on Android); extend `WatchNext.programs` with next unwatched episode of shows that have a new-episode event; notification sink for televisions gated by a per-device capability record, off by default on Fire TV. PIN rule unchanged (nothing for a PIN profile).
- Tests: `WatchNextTest`, `BackgroundTest`, `WatchNextOnDeviceTest` plus a new-episode case. Environment: Reflux_TV emulator (label emulator evidence), Fire TV Stick 4K Plus physical (ask for its address; do not write it down).
- Depends: BG-01, NOTIF-07. Risk: Fire OS and Android TV notification visibility unknown.

## BG-06 Cheap change signals for each source
- Status: Partially implemented. ACs: (1) per source kind, a pass without changes makes the stated number of requests, shown by a fixture; (2) a server that never moves its counter is still noticed at the slower pace.
- Current code: `ChangeNotifyingSource.changes()` (core/src/commonMain/kotlin/dev/reflux/core/source/MediaSource.kt:157), implemented only by `LocalFolderSource.changes()` (sources/local/src/main/kotlin/dev/reflux/sources/local/LocalFolderSource.kt:124). `CatalogSource.catalog()` reads whole (core/.../source/CatalogSource.kt:79; Jellyfin `catalog` at sources/jellyfin/.../JellyfinSource.kt:113 with `Recursive=true` at :143; Plex at sources/plex/.../PlexSource.kt:104). SMB and WebDAV are listing sources (`FileEnumeratingSource`, MediaSource.kt:147). Searched `MinDateLastSaved`, `ModifiedSince`, `SystemUpdateID`, `updateId` in non-test code: none found. No Emby or DLNA source exists (sources/ holds jellyfin, local, plex, smb, webdav).
- Missing: a probe capability, per-source watermark, the slower full-read backstop.
- Proposed: optional interface in core `MediaSource.kt` (`signal(since)` returning Unchanged, Changed(new), Unknown); implement for Jellyfin (items saved since), Plex (newest additions), SMB and WebDAV (folder times), local (mtime compare); `MonitorRunner` probes first and refreshes only on Changed or Unknown, plus a full read every N passes. Files: core MediaSource.kt, each `sources/*/…Source.kt`, library Monitor.kt. Must NOT change the `catalog()` and `files()` contracts or the rule that availability never changes the library.
- Tests: new per-source probe tests counting requests, `MonitorBackstopTest`. JVM; live tests (`JellyfinLiveTest` in desktop/engine) need a server, not run here.
- Depends: BG-01. Risk: Jellyfin parameter names and Plex semantics unverified. Phase 7's Emby and DLNA will use the same interface.

## NOTIF-01 Notification delivery and form
- Status: Missing. ACs: (1) the reference notification appears on both Android devices, Windows and the Ubuntu VM; (2) with notifications blocked, Settings says so and the history fills.
- Current code: Android downloads only: channel and builder `BackgroundDownloads.build` (:143-164), `NotificationAsk.shouldAsk`, `DownloadNotices.of` (DownloadNotice.kt:26, hides titles when `hidesTitles`), `Profile.hasPin` (library/.../Profiles.kt:22). Desktop: none found (searched `notify-send`, `Notifications`, `SystemTray`, `toast` in desktop/).
- Missing: a `NotificationSink` port, an Android channel for new media, Windows and Linux sinks, "blocked" detection, the reference copy, public/private variants.
- Proposed: `library/.../NotificationPolicy.kt` (pure: wording keys, PIN rule per D-29, quiet hours, grouping) and `NotificationSink.kt` (post, replace, withdraw, `allowed()`); Android `android/.../monitor/AndroidNotificationSink.kt` (new channel, `VISIBILITY_PRIVATE` with a public version, immutable PendingIntent into MainActivity using a `WatchNextLink`-style link); Linux sink through the Notifications D-Bus service via `gdbus` or `notify-send` with `ProcessRunner` (inferred); Windows sink: toast through PowerShell or `java.awt.SystemTray` (inferred, untested; toasts need an application identity, unverified). Do NOT change the downloads channel.
- Tests: `NotificationPolicyTest` (JVM), extend the `DownloadNoticeTest` pattern; screenshots on both phones. Environment: phone and tablet physical, Windows physical, Ubuntu VM (VM result).
- Depends: BG-01, D-29. Open: Windows toast mechanism; recommend a spike before committing.

## NOTIF-02 Episode, film, season and library events
- Status: Missing. ACs: (1) one episode, three, a whole season and forty films each give the one specified notification; (2) a second copy of an episode already in the library gives none.
- Current code: none; the basis is in `item` (season_number, episode_number, show_id, identity_key; Library.sq:101). Research doc thresholds: more than 25 works in a pass gives one library event; a season is at least 3 episodes arriving whole.
- Missing: event kinds, thresholds, wording, naming of unidentified files ("the name the library shows").
- Proposed: in MonitorEvents.kt, kinds MOVIE_ADDED, EPISODE_ADDED, SEASON_ADDED, LIBRARY_UPDATED; hold an event until enrichment has run in the pass (one retry window), then fall back to the parsed file name; wording alongside the app's strings (location not opened).
- Tests: `MonitorDetectorTest` table-driven (the four AC-1 cases plus second copy). JVM.
- Depends: NOTIF-01, BG-01. Risk: late enrichment changes the title after notifying.

## NOTIF-03 Download events
- Status: Missing (the Downloads page shows both). ACs: (1) a download finishing with Reflux in the background on Android is notified once and opens the film; (2) a failure names its reason and offers Try again.
- Current code: completion in `Offline.run` (library/.../Offline.kt:409-414, `setState(..., COMPLETED)`); failure `Offline.fail` (:431, `setState(..., FAILED, failure)` :435); `DownloadFailure` (core/.../offline/Offline.kt:45) and `Download.failure` (:79); `Offline.changes` (Offline.kt:74); `Offline.retryAllFailed` (:298); DownloadsScreen.kt:144 "Retry all that stopped"; in-app `notice` in AppState.kt (:1289). Android: `BackgroundDownloads.start` collects `offline.changes` (:62-64); `DownloadActionReceiver` (PAUSE, RESUME, CANCEL).
- Missing: events on terminal states, a finished/failed notification (the ongoing one only says "Finished", DownloadNotice.kt:44), reason words per `DownloadFailure`, a Try again action.
- Proposed: in `BackgroundDownloads`, observe transitions to COMPLETED and FAILED and write `monitor_event` rows keyed `dl:<id>:<state>`; add a RETRY action to `DownloadActionReceiver` calling the Offline resume of that download (exact method not read beyond :298 and :344-357); add a failure-text table beside `waitingText` in DownloadNotice.kt. Desktop: in-app notice only while open, plus the NOTIF-01 sink (D-28: downloads run only while Reflux runs). Must NOT change the Offline state machine.
- Tests: extend `DownloadNoticeTest`, `OfflineTest`, on-device `BackgroundDownloadsOnDeviceTest`. Physical phone and tablet.
- Depends: NOTIF-01, DOWN-01 (built in Phase 4). Risks: double announcement beside the ongoing notification; PIN profile hides titles.

## NOTIF-04 Source unavailable and restored
- Status: Partially implemented. ACs: (1) one missed pass tells nothing, a lasting outage tells once and its end once; (2) leaving the home network does not produce one message per source.
- Current code: `watchAvailability` (LibraryPipeline.kt:258) with its `misses` counter; `Library.refreshAvailability` (Library.kt:211); `availability`, `last_available_at` columns (Library.sq table source :13); sign-in ended: `SourceSignInRequiredException` handled in `Library.scan` (Library.kt:307-310, `setSourceSignInRequired`).
- Missing: outage tracking (start, told flag), consecutive-pass threshold, aggregation across sources, a distinct "signed out" message.
- Proposed: `monitor_state.failures` and `last_error` used by the runner; threshold 3 passes (recommendation, no number in D-30); key `src:<id>:<state>:<outage start>`; if more than half of sources fail in one pass, one "network away" message (inferred rule). Off by default.
- Tests: `MonitorOutageTest` (one miss, outage, restore only if told, mass failure). JVM.
- Depends: NOTIF-01. Open: the threshold and aggregation rule; answers recommended above.

## NOTIF-05 Grouping and no duplicates
- Status: Missing. ACs: (1) two passes over the same files give one message; (2) a fourth episode an hour later changes the existing message where the system allows.
- Current code: none (searched `setGroup`, `replaces_id`, `InboxStyle`). `setOnlyAlertOnce(true)` exists for downloads (BackgroundDownloads.kt:155).
- Proposed: UNIQUE `dedupe_key` insert (BG-01) for AC-1; Android stable notification id per show and season plus `setGroup`, updated in place; Linux stored `replaces_id`; Windows toast tag and group; 6 h window per show (research doc).
- Tests: `NotificationGroupingTest` (pure policy output), an on-device check that one id is updated. Depends: NOTIF-02. Risk: replace semantics differ per platform.

## NOTIF-06 Notification preferences
- Status: Missing. ACs: (1) a new installation schedules nothing until the switch is on; (2) a muted source gives no message but appears in history; (3) two profiles have different choices.
- Current code: per-profile `profile_setting` (Library.sq:63) read through `Library.profileSetting(key)` (e.g. Home.kt:139, DownloadKeeping.kt:231); device `setting` table (Library.sq:1561); Settings list `settings(app)` (ui/.../screens/SettingsScreen.kt:176), `Section` (:363); `ProfileSettings.kt`, `ProfilePreferences.kt`; Android permission ask NotificationAsk.kt and MainActivity.kt:310.
- Missing: keys, rows, the "off until turned on" sentence, the permission ask at that moment, schedule and cancel wiring.
- Proposed: `library/.../MonitorPreferences.kt` (master switch per profile; kinds; per-source mute; unmetered-only, quiet hours and interval per device; all default off); rows in SettingsScreen.kt `settings(app)` and an `AppState` method; on switch-on ask the Android permission (reuse `NotificationAsk.shouldAsk`) and call the platform scheduler. Nothing scheduled on a fresh install.
- Tests: `MonitorPreferencesTest` (defaults, per-profile isolation, `ProfileIsolationTest` pattern), a ui test in ui/src/jvmTest.
- Depends: PERS-06 (Phase 2, settings structure still changing). Open: D-29 and D-30 numbers.

## NOTIF-07 What's new: notification history
- Status: Missing. ACs: (1) every delivered and every blocked event is in the list of its profile only; (2) clearing history empties it.
- Current code: none (searched `whatsNew` and `WhatsNew` in ui and library). History clear: `profile.history_cleared_at` (Library.sq:42 area, table profile) used at Library.kt:383 and :514. Screens in ui/.../screens/ (no News screen); navigation in ui/.../state/Navigator.kt.
- Proposed: `monitor_event` doubles as history (90 days or 500 rows per research doc); `library/.../MonitorHistory.kt` (list, mark read, clear, prune); new `ui/.../screens/NewsScreen.kt` with day headings, remote-reachable via the helpers in components/Focus.kt, a route in Navigator.kt, an entry in Settings or the sidebar; shown only after unlock for PIN profiles; cleared with the profile's history clear.
- Tests: `MonitorHistoryTest`, `ProfileIsolationTest` (new tables), ui `NewsScreenTest`. JVM, then Fire TV and Reflux_TV for remote reach.
- Depends: BG-01. Risk: Navigator.kt, AppState.kt and RefluxApp.kt have uncommitted edits; do this after they merge.

## SEC-02 Secrets used in the background
- Status: Missing. ACs: (1) store locked: a check ends without a request, a prompt or a "signed out" mark; (2) the worker's threat review is written before it ships.
- Current code: `ConfigSeal.couldNotRead` (SourceConnections.kt), `KeychainSeal.open` (SecretStores.kt:62-79: locked gives "" and records unread), `SecretServiceStore.locked()` (:295), `SourceConnections.askForLostSignIns` (:172-182, skips `couldNotRead`), Android `KeystoreSeal.open` (KeystoreSeal.kt:35, returns "" on any failure; no `couldNotRead` override found).
- Missing: an Android equivalent of `couldNotRead` (a failed keystore read looks like a lost key, so a worker running before first unlock cannot tell); a "skip, never mark" rule in the worker; the threat review.
- Proposed: `KeystoreSeal.couldNotRead` distinguishing unavailable-key errors from a missing alias (inferred exception classes); `MonitorRunner` skips a source while `seal.couldNotRead(id)` and writes nothing; the worker never calls `sealStored`, `migrateExcludedSections`, `adoptProfiles` or `askForLostSignIns`; threat review in docs (the monitoring product document named in Phase 5). Notifications never carry credentials.
- Tests: existing `CredentialStorageTest`, `SecretServiceStoreTest`, `SecretsLeaveNoTraceTest`, `SourceConnectionsTest`; add `MonitorLockedStoreTest`. Environment: JVM; Ubuntu VM with a locked keyring (VM result); Android emulator for keystore failure paths (emulator evidence).
- Depends: SEC-01 (out of scope), BG-01.

# Phase 8

## UPD-01 Release information the application can trust
- Status: Missing. ACs: (1) a changed, unsigned, wrongly signed or older file gives no notice and no download, one test each; (2) the website build fails if the file names a version without a published record.
- Current code: manifests release/published/0.9.0-beta.{1,2,3}.json (keys include schema, version, channel, tag, commit, artifacts with name, platform, arch, kind, size, sha256, distribution); writers in tools/release/release.py: `build` (:193, manifest dict :284), `publish_record` (:645), `verify_problems` (:392), `release_notes` (:590), `changelog_section` (:525), `sha256` (:93); website scripts/release-data.mjs (reads the published folder :47-54, `validatePublished`, `presentPublished` from release-lib.mjs), tests release-data.test.mjs and release-lib.test.mjs; .github/workflows/release.yml.
- Missing: a signed `releases.json` (versions, channels, notes, files, sizes, SHA-256), a detached signature, a second built-in key, offline signing tooling, the separate advisory file (D-37), a website emit step and a build check against published records.
- Proposed: `release.py` subcommands `index` (build releases.json from release/published and CHANGELOG) and `sign-index` (offline key; ed25519 inferred, key never in CI); `website/scripts/release-data.mjs` and `release-lib.mjs` emit `public/releases.json` and its signature and fail on an entry with no published record (AC-2). No change to the Android signing path.
- Tests: extend `tools/release/test_release.py`, `test_release_workflow.py`, `website/scripts/release-lib.test.mjs`, `release-data.test.mjs`; app-side refusals in SEC-03. Environment: Windows host, Python and node, no device.
- Depends: none. Risks and open: D-37 key custody (recommend offline key plus a second built-in key; advisory in a separate file); algorithm availability in the packaged runtime (unverified).

## SEC-03 Integrity of updates
- Status: Missing. ACs: (1) changed file, changed information, old information, wrong key: each refused by a test; (2) a change of key is rehearsed with a test release.
- Current code: none in the app (searched `releases.json`, `Signature.getInstance`, `checkForUpdate`). Release side: `sha256` (release.py:93); provenance steps in release.yml (rehearsal, around :151-167); tools/release/make-dry-run-key.py is for the Android dry-run key, not an index key.
- Proposed: pure core code `core/.../update/ReleaseIndex.kt` (signature checked before parsing, hash before running) and two embedded public keys; the key's making, keeping, change and loss written in docs/release/RELEASE.md before first use. Never a private key in CI or repo.
- Tests: `ReleaseIndexVerificationTest` (four refusals), `KeyRotationTest`, a signer test in tools/release. JVM. Depends: UPD-01. Risk: loss path; the rehearsal needs two test keys.

## UPD-02 Check and notice
- Status: Missing. ACs: (1) with it off, no request leaves, shown by a recorded run; (2) `0.9.0-beta.3 < 1.0.0-rc.1 < 1.0.0 < 1.0.1 < 1.1.0-beta.1` orders correctly and no lower version is offered.
- Current code: none; `BuildIdentity` (core/src/commonMain/kotlin/dev/reflux/core/BuildIdentity.kt:7: `version`, `label`); ui/.../screens/AboutScreen.kt shows the version; `JdkHttpFetcher` is the desktop HTTP client (DesktopEnvironment.kt); opt-in precedent in core/.../telemetry/Telemetry.kt (nothing sent before consent). No version comparator found (core/.../versions holds only `VersionSelector.kt`, about media versions, inferred).
- Proposed: `core/.../update/Version.kt` (grammar of docs/release/VERSIONING.md: `MAJOR.MINOR.PATCH[-STAGE.N]`, stages alpha < beta < rc), `desktop/engine/.../UpdateChecker.kt` (at most daily, only while running, "Check now"; request without version, platform or identifier: check the fetcher's user-string header first), device setting in `setting`, default off; `ui/.../screens/UpdateNotice.kt` with Download, Later, Skip; Settings row; PRIVACY.md and the website text updated before shipping. No Android code.
- Tests: `VersionOrderTest` (AC-2 table), `UpdateCheckerOffTest` (fake fetcher records zero calls), ui notice test (announced once). Environment: JVM; a recorded off-run on Windows.
- Depends: UPD-01, PERS-06. Open: D-37 "ask once or only in Settings"; recommend Settings plus one quiet line.

## UPD-03 Updating on Windows
- Status: Partially implemented. ACs: (1) in a Windows VM an installed N becomes N+1 with library, sources, profiles and watch state intact; (2) failed or cancelled Setup leaves N running and says so; (3) a one-byte-changed file is deleted and never run.
- Current code: installer updates in place (desktop/app/packaging/windows/reflux.iss, `CloseApplications=no` :54; install.iss, pages.iss, look.iss); tools/release/check_windows_lifecycle.ps1; library backup before a schema change (`LibraryBackup`, library/src/jvmMain/.../LibraryBackup.kt, used in `LibraryDatabase.open` :40, so UPD-09 appears built). No hand-over code in the app.
- Proposed: `desktop/engine/.../UpdateDownloader.kt` (download into Reflux's own temp folder, compare size and SHA-256 with the verified index, delete on mismatch), start Setup visibly through `ProcessBuilder` (never elevated), then exit cleanly (Setup never closes Reflux per RELEASE.md) and start again afterwards. Zip: notice and link only. SmartScreen: explain, never bypass.
- Tests: `UpdateDownloaderTest` (temp files, JVM), extend `WindowsInstallerScriptTest`, a Windows VM walk N to N+1.
- Depends: UPD-01, UPD-02, UPD-09, SEC-03. Open: D-37 "link first, hand-over in the same release if it passes"; recommend the link path first behind the same notice.

## UPD-04 Updating on Linux
- Status: Missing. AC: each of the four formats shows its own file and command, checked in containers.
- Current code: a packaged copy carries `lib/installed-by-package` (`PACKAGED_MARK`, desktop/app/.../LinuxDesktopEntry.kt:42); packaging scripts tools/packaging/linux/{archive-to-package,build-rpm,build-arch,portable,lifecycle,qualify}.sh; docs/release/LINUX-PACKAGES.md. The format (deb, rpm, arch, tarball) is not detectable from the mark alone (inferred).
- Proposed: record the format at build time in the marker (packaging scripts); `UpdateNotice` shows the file name, the command (apt, dnf, pacman, extract) and a copy button; Reflux never runs it.
- Tests: `UpdateCommandTest` per format; the install and upgrade container job in release.yml (:138). Environment: Ubuntu VM and containers. Depends: UPD-02.

## UPD-05 and UPD-06 Updating through Google Play and the Amazon Appstore
- Status: Implemented, needs refinement. ACs: UPD-05-1 the Beta 3 store build upgrades with everything kept on a physical phone or tablet; UPD-06-1 the published Beta 3 upgrades on the Fire TV Stick.
- Current code: no in-app update library (searched `AppUpdateManager`, `play.core`: none); About shows the version (AboutScreen.kt, `BuildIdentity`); store distribution is recorded per artifact in release/published/*.json; release/google-play.md, release/amazon-appstore.md; on-device `AboutOnDeviceTest`, `LibraryBackupOnDeviceTest`.
- Missing: About wording "Updated through Google Play" or "Amazon Appstore" (installer package check, inferred `PackageManager.getInstallSourceInfo`), the "what changed" line (UPD-10).
- Proposed: an About row in android/app from the installer package; no code that downloads an APK. Tests: extend `AboutOnDeviceTest`; the upgrade is a recorded procedure on physical devices through the store tracks, not scripted.
- Depends: UPD-10. Risk: AC depends on the store tracks and developer accounts; no automation.

## UPD-07 Release channels
- Status: Partially implemented. AC: a table of current version and channel gives exactly the expected offer.
- Current code: `channel` in manifests (release.py:285); stage grammar in VERSIONING.md.
- Proposed: `core/.../update/Offer.kt`, a pure function (current version, chosen channel, index) giving an offer; channels stable, rc, beta; a pre-release build starts on its own channel; never lower. Tests: `OfferTableTest`. JVM. Depends: UPD-01, UPD-02.

## UPD-08 Kinds of update
- Status: Partially implemented. ACs: (1) the release tool refuses a patch whose library format differs from the release before it; (2) each kind shows its own notice from a test release file.
- Current code: kinds in VERSIONING.md; library schema number `RefluxDatabase.Schema.version` (LibraryDatabase.kt `schemaVersion`); no library-format field in tools/release (searched `schemaVersion`, `user_version`).
- Proposed: record `libraryFormat` in the build manifest (release.py `build`, manifest dict at :284; bump manifest `schema`), refuse a patch bump when it differs from the previous published record; the index carries `kind`; notice variants in ui. Tests: extend `test_release.py`; `UpdateKindNoticeTest`. Depends: UPD-01, UPD-09. Risk: website `release-lib.mjs` must accept the new field.

## UPD-10 What changed
- Status: Partially implemented. ACs: (1) after an upgrade the line appears once, a new installation never shows it; (2) the text equals the changelog's section for that version.
- Current code: `release.py notes` (:607), `changelog_section` (:525); website changelog via release-data.mjs; `BuildIdentity.version`; the Android build identity is read from assets (AndroidEnvironment.kt, `BUILD_IDENTITY`). No "last seen version" store found.
- Proposed: `lastSeenVersion` in `setting` (empty means new install: record only); a build step copies the version's changelog section into app resources (desktop and Android) with a test comparing it to CHANGELOG.md; `ui/.../screens/WhatsNewScreen.kt` plus a quiet line on Home, never a dialog; avoid the NOTIF-07 title (see the collision above).
- Tests: `WhatsNewTest`, `ChangelogResourceTest`. Depends: none.

## UPD-11 Security-critical updates
- Status: Missing. ACs: (1) a flagged test release shows the standing notice and never interrupts playback; (2) a skipped version returns after seven days only if it is a security fix.
- Current code: none (SECURITY.md's process has no signal, per the record).
- Proposed: advisory entry in the signed index (D-37: separate advisory file) with `securityFix` and one paragraph; standing notice on Home and in Settings; "Later" is 7 days; not conveyed by colour alone; never shown while the player route is open. Tests: `SecurityNoticeTest` with a fake clock. Depends: UPD-02. Risk: "no remote switch": the advisory only informs.

## WIN-02 A Windows build people can trust
- Status: Blocked by an external dependency. ACs: (1) the decision is recorded in DECISIONS.md with cost and consequences; (2) if signing is chosen, installer, executable and uninstaller carry a valid signature, checked by the release tool.
- Current code: unsigned by decision of 2026-11-08 (RELEASE.md, "Windows: unsigned distribution"); tools/release/inno_setup.py verifies the Inno Setup compiler's own signature; `release.py` `installer_problems` (:373) has no signature check.
- Proposed: first the decision (D-41) written into DECISIONS.md; if a signing service is chosen, add signature verification to `installer_problems` and a workflow step with no key in the repository; if unsigned, put the explanation into the update notice (UPD-03). Tests: `test_release.py` signed and unsigned fixtures. Depends: none, but it decides UPD-03's presentation.

# Dependency graph (records in scope)

```
SEC-01 (out of scope) --> SEC-02
LIB-01, LIB-11 (Phase 1) --> BG-01 <-- SEC-02
BG-01 --> BG-06, NOTIF-01, NOTIF-07
NOTIF-01 --> NOTIF-02 --> NOTIF-05
NOTIF-01 --> NOTIF-03 (also DOWN-01, built), NOTIF-04
PERS-06 (Phase 2) --> NOTIF-06 --> BG-02, BG-03, BG-04
BG-01 + NOTIF-07 --> BG-05
UPD-01 --> SEC-03, UPD-02 --> UPD-04, UPD-07, UPD-11
UPD-01 + UPD-02 + SEC-03 + UPD-09 (built) --> UPD-03 <-- WIN-02 (presentation only)
UPD-01 + UPD-09 --> UPD-08
UPD-10 --> UPD-05, UPD-06
```

# Recommended order in small bounded phases

- **P5-A Engine and outbox (BG-01 core, NOTIF-02 and NOTIF-05 logic, NOTIF-07 data).** Files: library Monitor.kt, MonitorEvents.kt, MonitorHistory.kt (new), Library.sq plus 10.sqm. Tests: `MonitorDetectorTest`, `MonitorOutboxTest`, `MonitorMigrationTest`, `ProfileIsolationTest`, `LibraryConcurrencyTest`. Physical check: none (JVM). First; everything else depends on it.
- **P5-B Preferences and secrets rule (NOTIF-06, SEC-02).** Files: library MonitorPreferences.kt, SettingsScreen.kt rows, `KeystoreSeal.couldNotRead`, the runner's skip rule. Tests: `MonitorPreferencesTest`, `MonitorLockedStoreTest`, existing credential tests. Physical check: Ubuntu VM with a locked keyring.
- **P5-C Android (BG-02, NOTIF-01 Android sink, NOTIF-03, NOTIF-04 delivery).** Files: android/app/.../monitor/*, AndroidManifest.xml, gradle/libs.versions.toml, android/app/build.gradle.kts, DownloadActionReceiver.kt, DownloadNotice.kt. Tests: `NotificationPolicyTest`, `DownloadNoticeTest`, on-device monitor and download tests. Physical check: Nothing Phone (2a) and Xiaomi Pad 7, a day each, new episode on a test server, delay recorded (never touch the Pad 7's PIN).
- **P5-D Desktop (BG-03, BG-04, NOTIF-01 Windows and Linux sinks).** Files: desktop/app Main.kt, SingleInstance.kt (yield message), desktop/engine MonitorTask.kt and sinks, reflux.iss `[UninstallRun]`, RELEASE.md. Tests: extend `SingleInstanceTest`, `MonitorTaskCommandTest`, `LinuxUserTimerTest`, `WindowsInstallerScriptTest`. Physical check: Windows 11 machine (not while in use), Ubuntu VM.
- **P5-E Televisions and the history page (BG-05, NOTIF-07 UI).** Files: ui NewsScreen.kt, Navigator.kt, library WatchNext.kt, WatchNextPublisher.kt. Tests: `WatchNextTest`, `NewsScreenTest`, `WatchNextOnDeviceTest`. Physical check: Fire TV Stick 4K Plus; Reflux_TV emulator.
- **P5-F Cheap signals (BG-06).** Files: core MediaSource.kt, sources/*/…Source.kt, library Monitor.kt backstop. Tests: per-source probe tests, `MonitorBackstopTest`. Physical check: a real Jellyfin server if one is available.
- **P8-A Signed index (UPD-01, SEC-03).** Files: tools/release/release.py, test_release.py, website/scripts/release-data.mjs and release-lib.mjs (+tests), core update/ReleaseIndex.kt, RELEASE.md key section. Tests: the refusal tests and the website's `npm test`. Physical check: none. Needs the D-37 key custody answer first.
- **P8-B Check, order, channels, kinds, urgency (UPD-02, UPD-07, UPD-08, UPD-11).** Files: core update/Version.kt and Offer.kt, desktop/engine UpdateChecker.kt, ui UpdateNotice.kt and a Settings row, release.py `libraryFormat`, PRIVACY.md and website privacy text. Tests: `VersionOrderTest`, `OfferTableTest`, `UpdateCheckerOffTest`, `UpdateKindNoticeTest`, `SecurityNoticeTest`. Physical check: a recorded off-run on Windows.
- **P8-C Install hand-over (UPD-03, UPD-04).** Files: desktop/engine UpdateDownloader.kt, installer script, Linux format marker in tools/packaging/linux/*.sh. Tests: `UpdateDownloaderTest`, `UpdateCommandTest`, the release.yml container job. Physical check: Windows VM N to N+1; Ubuntu VM and containers.
- **P8-D What changed and store wording (UPD-10, UPD-05, UPD-06).** Files: ui WhatsNewScreen.kt, a build resource step, an Android About row. Tests: `WhatsNewTest`, `ChangelogResourceTest`, `AboutOnDeviceTest`. Physical check: phone or tablet and the Fire TV Stick, upgrading from the published Beta 3 through the store tracks.
- **P8-E Windows signing decision (WIN-02).** Files: DECISIONS.md, release.py check if signing is chosen. Needs D-41; can run in parallel with P8-A.

Separable between implementers without file conflicts (inferred from the file lists): P5-C (android/) and P5-D (desktop/) touch disjoint trees once P5-A has landed; P5-F (core and sources) is independent of both once the runner interface exists; P8-A, P8-E and P8-C touch no Phase 5 file (P8-C and P8-B share desktop/engine only by adding separate new files). P8-D shares ui/ with P5-B and P5-E (SettingsScreen.kt, Navigator.kt): serialise those or give them to one implementer. P5-A and P5-B share library/ and Library.sq: one implementer. All of Phase 5 should wait for the uncommitted Models.kt, Home.kt and AppState.kt edits now in the tree to be committed.

# Facts not verified

- Whether release.yml's publish steps could host `releases.json`; where the website deploy picks up `public/` (workflow read by headings and greps only).
- Windows toast requirements (application identity, Start-menu shortcut) and whether `java.awt.SystemTray` works from the packaged runtime; whether a headless run of the packaged launcher shows a console window or creates the launcher-plus-child pair (B-026).
- Android: WorkManager behaviour on HyperOS and Nothing OS with the app closed; whether the keystore key can be used before first unlock after a reboot; Fire OS and Android TV notification visibility.
- Jellyfin query parameters for "saved since" and Plex "newest additions" semantics; SMB and WebDAV folder-time reliability; per-source fake-server test class names (not opened).
- The next sqm number (10) and the value of `RefluxDatabase.Schema.version` (only that 1..9.sqm exist was read); whether `StableIds.versionId` has the shape the research doc claims (not opened).
- Availability of ed25519 in the packaged runtime's modules (JDK 15 and later provide it, inferred).
- The exact Offline resume signature (only `resume(it.id)` at Offline.kt:298 seen); the body of `WatchNext.programs` for new episodes; the layout of ui strings for notification wording.
- The default user-string header text used by `JdkHttpFetcher` (DesktopEnvironment passes `the user-string constant`; not read), which matters for the "no version in the request" rule of UPD-02.
- D-28 to D-30, D-37 and D-41 are listed as pending in DECISIONS.md; nothing here assumes they have been answered.

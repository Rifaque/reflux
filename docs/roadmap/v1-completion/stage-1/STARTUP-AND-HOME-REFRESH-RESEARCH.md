# Android start, connection state and Home refresh

Research for Beta 4 (`0.9.0-beta.4`), 2026-12-13, read on `beta-4` at `2d7333a`. Status: research; nothing here is implemented.

Evidence labels: **Confirmed** (read in code), **Reported** (the developer, not reproduced), **Hypothesis** (with how to confirm), **Recommendation**. Nothing was run: no build, device or measurement.

## 1. Reports

Reported, from the Google Play Beta 3 build, on a phone and, worse, a tablet; not noticeable on Windows or Linux:

| # | Report |
| --- | --- |
| a | Opening shows Home, sometimes as disconnected. The library takes long to connect. The loading logo does not always appear. The app may refresh by itself; a manual refresh is sometimes needed. |
| b | Two spinners at once during a refresh: one in the centre, one in the top-right status. |
| c | Every return to Home shows the loading logo and reloads Home. |

Wanted: the previous Home at once; refresh in the background; changes applied to the row or item; scroll and focus kept; a failed refresh handled; no duplicates or flicker; one loading language that tells startup, source reconnection, library refresh, metadata loading, background monitoring and a user-requested refresh apart.

Beta 3 is tag `v0.9.0-beta.3`, commit `7113a04` (the tag object is `49eb2f0`). That the Play build is that commit is taken from the project's records, not checked against the store.

## 2. What happens at start (Confirmed)

Sequence of a cold start on Android, in order:

1. `RefluxApplication.environment` is `by lazy` (`MainActivity.kt:130`). It is first touched in `MainActivity.onCreate` (`MainActivity.kt:171`), after `installSplashScreen()` (`:167`) and before `setContent`, so on the **main thread** and before the first frame.
2. `AndroidEnvironment`'s constructor runs there (`engine/AndroidEnvironment.kt:116-191`): opens the SQLite driver and, at the first query, the database and any schema migration (`:134`, `:171`); creates `KeystoreSeal` (`:154`); builds `SourceRegistry` and calls `load(library.sources())` (`:159-170`), which runs every source factory. For Jellyfin, Plex, WebDAV and SMB each factory calls `seal.open(...)` (`:165-168`): one Android Keystore decryption per source, on the main thread. Then `sealStored()`, `migrateExcludedSections()` and `adoptProfiles()` (`:187-190`), which read every source record again.
3. `KeystoreSeal.open` does `KeyStore.getInstance("AndroidKeyStore").load(null)`, `getKey` and a new `Cipher` on every call, with no cached key (`engine/KeystoreSeal.kt:31-46`). A failure returns `""`, indistinguishable from no credential (`:38`).
4. `AppState` is created per **activity** (`MainActivity.kt:184`), then `start()` (`AppState.kt:416`): collects `library.changes()` into `revision++`; then, in one coroutine, `forgetUnavailable`, `refresh()` (not awaited: it returns a `Job`, `AppState.kt:515`) and `watchSources()` at once (`AppState.kt:429-432`).
5. `refresh()` is `pipeline.refresh(null)`, a **full** pass: for every source in turn, `library.scan(source)` (`LibraryPipeline.kt:129-143`), then `enrich()`: probe in batches of 50, metadata batches while the provider is reachable, stale-metadata re-reads, `unifyWorks`, and artwork prefetch of every film and show (`LibraryPipeline.kt:146-178`). All of it holds one mutex (`:72`, `:117-120`).
6. `scan` first asks `refreshAvailability` (one request: Jellyfin `System/Info/Public`, `JellyfinSource.kt:104`), and if the source is not available returns at once (`Library.kt:218-223`). A reachable catalog source then reads its whole catalog in pages of 500 (`JellyfinSource.kt:783`) and writes it in one transaction (`Library.kt:267-290`).
7. `watchSources()` starts one availability loop per source (`LibraryPipeline.kt:181-208`, `:213-268`): a check every 30 s while the source answers; after a miss, 3 s, then doubling to the 30 s cap. A source that comes back is read in full; one that answers is also asked for watch state at each pass (`:243-251`).
8. Meanwhile `HomeScreen` reads `homeModel` through `libraryState` (see section 3).

### 2.1 Local database or network

| Work | Source | Where |
| --- | --- | --- |
| Home rows, hero, source list, availability marks | Local database only | `Models.kt:144-153`, `Home.kt:91-123` |
| Artwork shown | Local cache; fetched only when missing | `ArtworkCache` (`AndroidEnvironment.kt:136`) |
| Whether a source is there | Network, one request | `Library.kt:177`, `JellyfinSource.kt:104` |
| What a source contains now | Network, whole catalog | `Library.kt:218-241` |
| Titles and details for new works | Network (Trakt) | `LibraryPipeline.kt:155-165` |
| Artwork of the whole library | Network, for what is not cached | `LibraryPipeline.kt:171-176` |

So Home never needs the network to show; what waits for it is the correction of what Home shows.

### 2.2 Timeouts and parallelism

- Every request: connect 10 s, read 30 s (`AndroidEnvironment.kt:91-92`; WebDAV the same, `WebDavTransport.kt:95-96`). There is no deadline on a scan, on a source or on the whole pass. A source whose answers crawl can hold the pipeline for many requests of up to 30 s each.
- Sources are scanned **one after another** inside one run (`LibraryPipeline.kt:131-137`). A slow or unreachable first source delays the rest, and a later source's cards stay as they were until its turn.
- Availability checks are **parallel**, one loop per source (`:197-203`), but a source that is "back" queues a `refresh(id)` behind the same mutex.
- A refresh requested while another runs waits for it, including its enrichment and artwork pass (`:100-127`); a pull-to-refresh at start can therefore spin until the whole initial pass ends. **Hypothesis** for the length: confirm with the traces in section 8.

### 2.3 Process and activity recreation

- The engine lives in the application object, the `AppState` does not: a new activity makes a new `AppState`, runs `start()` again and starts a new full `refresh()` and a new watch (`MainActivity.kt:184`; `onDestroy` cancels the old scope, `:604`). Leaving by Back and reopening while the process lives is a warm start with a new full pass.
- `Navigator` is a `mutableStateListOf(Home)` with no saver (`Navigator.kt:112`; no `Saver` or `rememberSaveable` in `Navigator.kt` or `AppState.kt`). After process death Reflux opens on Home, whatever was open.
- `homeSession` (the hero's shuffle seed) is per `AppState` (`AppState.kt:362`), so the hero's order changes at each activity start.

## 3. Why every return to Home starts from null (Confirmed)

- `libraryState` is `remember(*keys) { mutableStateOf(null) }` plus `LaunchedEffect(revision, *keys) { state.value = read { block() } }` (`AppState.kt:2145-2149`). The previous value is kept only while the composable stays in composition (its doc comment says so).
- Pages are shown through `AnimatedContent(contentKey = destination)` (`RefluxApp.kt:678-683`). Opening Details or another section leaves Home's composition; coming back composes it afresh, so `remember` starts at `null` and the whole `homeModel` is read again.
- While `model == null`, Home returns only the loader: `RefluxLoader(size = 64.dp, label = "Loading your library")` (`HomeScreen.kt:114-117`). The loader shows after a 400 ms grace (`Brand.kt:82-84`), so it appears only when the read takes longer than that. Report (c) therefore says that on the tablet the Home read takes more than 400 ms at every return. **Hypothesis**; confirm with the Home read time (section 8).
- What one read costs: `home()` loads all films and all shows, `franchises()`, two smart searches per genre and for 4K HDR, the hero's suggestions and their overviews (`Home.kt:91-123`, `Models.kt:144-153`). Since Beta 3 it reuses the lists for the smart searches (`Library.kt`, the `smartSearch(query, limit, movies, shows)` overload) and reads the Home layout from profile settings; the hero's suggestions add reads (B-138 records about 17 ms each before it was fixed, `Models.kt:156-162`). Cost grows with library size, not with what Home shows (20 per row).
- Vertical scroll is likely kept across a return, because `rememberLazyListState` is saveable and Home sits in a `SaveableStateProvider` (`RefluxApp.kt:711`), but only once the model exists, since the list is made after the null check (`HomeScreen.kt:132`). The hero carousel (`rememberHeroCarousel(count)`, `HomeScreen.kt:300`) and focus are not saved. **Hypothesis** for scroll; confirm on device.

## 4. Why a refresh reloads Home, and what it replaces (Confirmed)

- `Library.changes()` merges the `anyPlayables` query listener with a `quietChanges` flow (`Library.kt:713`). Each committed write to playables, and each availability change, emits. `AppState.start` turns each into `revision++` (`AppState.kt:417`). There is no debounce or merge.
- A scan writes one transaction per source; probing, metadata and artwork write in batches of 50. A full pass on a library with new works therefore changes `revision` many times; each change restarts Home's `LaunchedEffect`. A read cannot be interrupted (`AppState.kt:441-446`), so earlier reads finish unused on `Dispatchers.Default` while the next starts.
- The result replaces the whole model. Equal values do not recompose, but a changed hero choice does: `Featured.choose` prefers works whose source is `AVAILABLE` (`Home.kt:137-145`), so an availability change can swap the hero. `rememberHeroCarousel` is `remember(count)`, so a changed number of suggestions resets the carousel to the first (`HomeScreen.kt:300`).
- Rows are keyed by `row.id` (`HomeScreen.kt:156`), so row reordering is stable; row contents are replaced as a list.

## 5. Why there is a disconnected look at start (Confirmed mechanism, cause Hypothesis)

- `forgetUnavailable` sets sources that were away at last exit to `UNKNOWN` (`Library.kt:198-205`, `Library.sq:405`). The first check then decides. A check that fails writes `UNAVAILABLE` and emits (`Library.kt:186-190`); cards of that source get the "not connected" mark and dimming (`Artwork.kt:288-331`, `Models.kt:63`); a Home with only unavailable sources says "Your media isn't connected" (`HomeScreen.kt:546-553`).
- The retry is at 3, 6, 12 s, up to 30 s (`LibraryPipeline.kt:266`, `:322`), and a source that answers again is read in full, which then clears the marks.
- **Hypothesis**: on a phone or tablet the first request of a cold start fails or times out because the radio or Wi-Fi is not up, the device is in Doze, or a VPN is not ready, giving a visible "not connected" that corrects itself seconds later. Confirm by logging the first availability result and its time against the connectivity state (section 8). It would also explain "the library takes long to connect": the first request can take up to the 10 s connect timeout, and the full pass waits on it.
- Android 17's local-network permission is **not** the cause for the Beta 3 build: `targetSdk = 36` and no permission in the manifest (see SRC-10 in `FEATURE-INVENTORY.md`).
- A refresh that ends with every source unreachable is silent: `AppState.refresh` discards the pipeline's reports and notifies only on an exception (`AppState.kt:517-523`). `ScanReport.Status.UNAVAILABLE` and `EMPTY_KEPT` say nothing to the viewer beyond the card marks.

## 6. The two spinners, and the other signals (Confirmed)

| Signal | Where | Shown when |
| --- | --- | --- |
| Centre logo, delay 400 ms | `HomeScreen.kt:114-117` | Home's model is `null` |
| Centre logo, delay 0, "Building your library" | `HomeScreen.kt:561` | Home is empty and the pipeline is active |
| Pull sign, top centre | `PullToRefresh.kt:105-129` | A pull, until `refresh()` finishes |
| Activity sign, top right | `RefluxApp.kt:1085`, `:1484`, `:1577-1600` | Any pipeline activity: a dot and words in the page bar of a rail layout (tablet), a turning arc on a phone or television |
| Notice | `AppState.kt:522`, `Problems.kt:23` | A refresh threw |

The activity sign is driven by one value, `PipelineActivity` (`Scanning name`, `Probing`, `FetchingMetadata`, `FetchingArtwork`, `Idle`; `activityLabel`, `RefluxApp.kt:1646-1652`). Both spinners at once happen whenever the pipeline is active while another sign is on:

1. A pull-to-refresh on Home: the pull sign and the activity sign (every refresh sets `Scanning`), on a tablet with the words "Scanning X".
2. A cold start or return with a slow read: the centre logo and the activity sign, because the start's full pass is running.
3. An empty or all-away Home during a scan: the centre logo, the headline "Building your library", the body "Scanning X…" and the activity sign.

Findings that make the language incoherent:

- "Scanning X" is also shown while the pipeline is only asking whether X is there (`LibraryPipeline.kt:131-133` sets it before `scan`, whose first step is the availability request), so reconnection and library refresh share one label.
- A user's pull runs the full enrichment pass, not "check for changes" only (`PullToRefresh.kt:28-37` says it checks; `runRefresh` also probes, fetches metadata and prefetches artwork), so its sign can outlast the visible change by minutes.
- The 30 s watch checks and watch-state polls do not set activity (`LibraryPipeline.kt:232-251`), so background monitoring has no label; its effects (availability flips) arrive as marks.
- The tablet shows words, the phone an arc: the same event is more prominent on the tablet. No tablet-only start work was found in the traced paths (no `FormFactor.TABLET` branch in `HomeScreen.kt` or `RefluxApp.kt`); the differences found are the wording of the sign, larger hero artwork decoded for the window (`HomeScreen.kt:122-126`) and, **Hypothesis**, the number of sources and the library's size on that device.

## 7. Beta 3 against `beta-4`

`git diff v0.9.0-beta.3 HEAD` on the paths: **unchanged** are `LibraryPipeline.kt`, `ProviderGate.kt`, `AndroidEnvironment.kt`, `KeystoreSeal.kt`, `PullToRefresh.kt`, `Brand.kt`; and, by reading the diff, `AppState.start`, `libraryState`, `pullToRefresh`, `refresh`, the loader branch of `HomeScreen`, and the activity sign. So reports (a) to (c) are reproducible from the code of the build the developer tried, and nothing changed since removes them.

Changed since: Home gained the hero carousel, a shuffled suggestion list with per-suggestion reads (`Models.kt`, `Home.kt`), and a per-profile Home layout read (`Home.kt:91`); `Library.smartSearch` takes pre-read lists (`Library.kt`); `AppState` gained `homeSession`, `setHomeLayout`, `uiScale` and subtitle-style reads at start (`AppState.kt:2116-2137`); `MainActivity` changed by 94 lines, none in the traced start path. `SourceConnections.kt` added secure-storage handling used by desktop (`askForLostSignIns`, called only from `DesktopEnvironment.kt:151`, not Android). Net: a Home read does somewhat more work than in Beta 3, so (c) is no better, possibly worse.

## 8. Desktop start, for comparison

`desktop/app/.../Main.kt:86-94` builds `DesktopEnvironment` before the window, `AppState.start()` at `Main.kt:200-201`: the same `start()`, pipeline and `libraryState`. Differences: one `AppState` for the process (no activity recreation, no per-launch full pass); credentials from the platform store instead of the Android Keystore; an always-on network and faster storage and CPU. **Hypothesis**: the same sequence is there but shorter than the 400 ms grace and the first check seldom fails, so it is not noticed. Confirm by running the section 9 probes on Windows.

## 9. Measurement method and baseline metrics

Method, from Android's documentation (read 2026-12-13): <https://developer.android.com/topic/performance/vitals/launch-time> defines cold, warm and hot start; TTID is the first frame (logcat `Displayed`, or `adb shell am start -S -W`); TTFD is when the app reports it is fully drawn, through `reportFullyDrawn` or Compose `ReportDrawnWhen`, and **without that call no TTFD exists**; Android vitals treats cold start of 5 s or more, warm 2 s or more and hot 1.5 s or more as excessive, measured by TTID. <https://developer.android.com/topic/performance/vitals/anr> gives 5 s input dispatch as the ANR limit, names I/O and long work on the main thread as the usual causes, and `StrictMode` for finding accidental main-thread I/O. Not opened: the Macrobenchmark and baseline-profile pages (only linked from the launch-time page); their use here is a Recommendation, not verified.

What exists: the repository measured Android launch only as `am start -W` TTID (medians 238 to 480 ms, [PERFORMANCE-AND-INPUT-RESEARCH.md](PERFORMANCE-AND-INPUT-RESEARCH.md), section A; `VERIFICATION.md` line 53), which stops at the first frame, before any data. No `reportFullyDrawn` call exists in `android/app/src/main`, and no baseline-profile or Macrobenchmark source was found under `android/`. Those numbers say nothing about report (a) or (c). No target number is set here.

Baseline metrics to take, per device (Nothing Phone (2a), Xiaomi Pad 7), on the debug build installed beside the store build and on a release-like build, with the developer's real library kept read-only and a second with an empty library:

| Metric | How | Why |
| --- | --- | --- |
| TTID, cold and warm | `am start -S -W`, logcat `Displayed`, 10 runs after force-stop, 10 after a reboot | The first frame |
| TTFD, defined as "Home has content from the database" | `reportFullyDrawn` (or `ReportDrawnWhen`) added for the run | The missing number |
| Time to the first availability answer and its result, per source | A trace mark at first `refreshAvailability`, with connectivity state | Report (a), "disconnected" |
| Main-thread time in `onCreate` before `setContent`, split into database open, each `seal.open`, `sealStored`, `adoptProfiles` | `android.os.Trace` sections; Perfetto | Whether step 2 of section 2 blocks the frame |
| Home read time, cold and at each return, with row and work counts | Timing around `read { homeModel }` | Report (c), the 400 ms grace |
| Reads of Home during one full pass, and reads started but unused | Counter in `libraryState` | Section 4 |
| Length of a full pass, per phase (scan per source, probe, metadata, artwork) | `PipelineActivity` transitions with times | Why a pull spins |
| Skipped frames and jank while a pass runs | `dumpsys gfxinfo` as in B-041 | Tablet feel |
| Main-thread I/O at start | `StrictMode` on the debug build | ANR risk |
| Journal mode | `PRAGMA journal_mode` on the debug build's database | **Hypothesis**: no explicit WAL setting was found for Android (`LibraryDatabase.kt:30` sets it for desktop only), so a scan's write transaction could delay reads; confirm before relying on it |

Conditions recorded with each run: library size (works, sources), network state (Wi-Fi up at launch or not, VPN), battery and Doze, free storage, whether the app had been killed or swiped away. Results go to `VERIFICATION.md` with the device kind; an emulator is never given as a physical result.

## 10. State table: what the user sees

"Now" is the code as read; "Wanted" is the developer's stated behaviour.

| Operation | Now | Wanted |
| --- | --- | --- |
| Cold start, library present | Splash, then (after environment build on the main thread) Home blank for the read; logo after 400 ms if still reading; activity sign at once; sources may flip to "not connected" and back | Home from the database at the first frame or the next; no logo for a read that is short; one quiet sign for background work |
| Cold start, empty library | Empty-state screen; "Building your library" logo and words when a source is scanning | The same, with one signal |
| Return to Home | Blank, logo after 400 ms if the read is slow, whole model replaced | The previous Home at once; changes applied in place |
| Source unreachable at start | Marks and dimming after the first failed check; recovery after 3 to 30 s; no message | Said once, plainly, with the cached library untouched |
| Source back | Marks clear after a full read of the source | Marks clear when reachable; the read is background |
| Background check (30 s) | Nothing, except availability flips | Nothing |
| Pull to refresh | Pull sign and activity sign; lasts the whole pass; silent if everything was unreachable | One sign; a result; a failure said |
| Refresh failure by exception | Notice "Couldn't update the library. Reflux will try again." | Kept |
| Metadata and artwork fetching | Activity sign words ("Finding titles and details", "Fetching artwork") | Distinct from refresh and from reconnection |

## 11. Recommendations

1. Keep the last good `HomeModel` in `AppState` (not in composition) and show it at once; read again in the background and replace it only if it differs (**Recommendation**; touches `libraryState`, `HomeScreen`). This removes the null branch for returns and, from the second launch in a process, for starts; a first-ever read still needs the loader.
2. Coalesce `revision` (a short debounce, one read in flight, the last result wins) and apply differences per row and per item where the model allows (**Recommendation**).
3. Build the environment off the main thread, or lazily per source, with the Keystore key cached (**Recommendation**, subject to the section 9 numbers; this is the only item on the first-frame path).
4. Scan sources in parallel with a per-source deadline, and treat a first-start failure as "checking", not "not connected", until a second miss (**Recommendation**; changes `Availability` semantics, so a decision for the developer).
5. Split the pass: a quick change check on pull and at start, enrichment and artwork as separate background work with its own label.
6. One loading language: startup (the system splash only), source connecting ("Connecting to X"), library refresh, metadata and artwork ("Updating details"), background monitoring (silent), user refresh (the pull sign alone, the activity sign suppressed while it shows).
7. Report `reportFullyDrawn` when Home has content, so TTFD is measured by the platform.

## Proposed requirements

| Proposed item | Extends | Kind | Behaviour wanted | Acceptance criteria | Platforms | Depends on | Suggested tests | Risk |
| --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Measure Android start and Home | PERF-01 | investigation | The section 9 metrics, per device, with the library and network conditions | 1. Every metric has a recorded median and p90 over at least 10 runs on each device. 2. TTFD exists through `reportFullyDrawn`. 3. Reports (a) and (c) are reproduced or recorded as not reproduced, with conditions. | Android phone, tablet | None | `StartupBaselineTest` (instrumented), Perfetto traces | Low |
| Home shown from a kept model | UX-19 | UX improvement | The last Home is shown at once on return and at start after the first read | 1. Return to Home from Details shows content in the first frame, no logo. 2. Scroll position and the focused item are the same as when it was left. 3. A changed library replaces only the changed rows or items. 4. No loader for a read under the grace. | All | Measure item | `HomeReturnKeepsContentTest`, `HomeReturnKeepsScrollTest` (UI harness) | Medium |
| One read per burst of changes | PERF-02 | confirmed defect | A scan's many commits cause one Home read at a time | 1. A scan of N changed batches starts at most one read at a time. 2. The last result is the one shown. 3. A fixture of 1,000 works shows no skipped frames above the baseline. | All | Measure item | `HomeReadCoalescingTest`, `LibraryStateRevisionTest` | Low |
| Environment off the main thread | PERF-02 | investigation | No Keystore or database work blocks the first frame | 1. `StrictMode` reports no disk or Keystore work on the main thread in `onCreate`. 2. TTID is no worse than baseline. 3. A source whose credential cannot be read is shown as needing sign-in, not as disconnected. | Android | Measure item | `StartupMainThreadTest`, `KeystoreOpenCachedTest` | Medium |
| Honest connection state at start | UX-19 | developer observation | A source not yet asked is "checking", not "not connected" | 1. At start no card is marked "not connected" before a source's second consecutive failed check. 2. A source that is down is said so once, with its name. 3. Returning online clears it without user action. | All | Measure item | `AvailabilityStartupTest`, `FakeSourceFirstCheckFailsTest` | Medium |
| Failed or empty refresh is said | UX-19 | confirmed defect | A refresh whose sources were all unreachable ends with a message | 1. Pull with every source down shows a notice naming the cause. 2. The cached Home is unchanged. 3. No notice for a refresh that changed nothing. | All | None | `PullRefreshAllSourcesDownTest` | Low |
| Parallel, bounded source connection | PERF-02 | UX improvement | Sources connect and scan independently, each with a deadline | 1. A hung source delays no other. 2. A deadline ends a stuck source's pass and reports it. 3. Pipeline serialisation of writes is kept. | All | Honest connection state | `LibraryPipelineParallelScanTest` | High |
| Separate quick check from enrichment | UX-19 | feature | A pull and a start run a quick change check; enrichment runs apart | 1. A pull returns when the change check is done. 2. Metadata and artwork carry their own label. 3. Enrichment resumes after a restart. | All | Parallel connection | `QuickCheckVersusEnrichmentTest` | Medium |
| One loading language | UX-19, DOWN-02 | UX improvement | Startup, connecting, refreshing, metadata, monitoring and user refresh each look and read differently, and never twice at once | 1. Pull shows one sign. 2. "Scanning X" is not shown while only asking whether X is there. 3. Empty Home during a scan shows one signal. 4. Each state has a screen-reader description. | All | Quick check split | `LoadingLanguageTest`, `ActivityIndicatorStateTest` | Low |
| Process start restores place | UX-19 | unreproduced | After the system ends the process, Reflux returns to the page and scroll it was on | 1. After `am kill`, relaunch opens the last top-level page. 2. Home scroll is restored once content exists. | Android | Kept model | `ProcessRecreationRestoresPageTest` | Medium |
| Beta 3 reports reproduced | PERF-01 | unreproduced | The developer's three reports are reproduced on the Pad 7 and the phone with the Beta 3 build | 1. Each report is reproduced or recorded as not, with the steps and the conditions tried. | Android | None | Manual script recorded in `VERIFICATION.md` | Low |

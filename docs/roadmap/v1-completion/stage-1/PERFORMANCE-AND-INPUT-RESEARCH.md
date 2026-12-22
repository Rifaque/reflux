# Performance and input research for V1.0

Research only, made on `planning/v1-completion-stage-1` (from `rc-1` at `97617b7`) on 2026-12-13. Nothing here was run, built or driven: the findings come from reading the code, the [bug tracker](../../../BETA-BUG-TRACKER.md), the [verification log](../../../verification/VERIFICATION.md) and the documents named in each section. Where a claim needs a measurement to settle it, the measurement is named.

Evidence labels: **[R]** repository (path and symbol), **[O]** official external documentation (URL, accessed 2026-12-13), **[I]** engineering inference. Confidence is high, medium or low. A hypothesis is never a finding; each is listed with how it would be proved or refuted.

| Topic | Status |
| --- | --- |
| A. Windows cold start | Measured once on one machine (B-022, B-041); the breakdown stops at "environment 0.78 s"; cold-start cause **not established** |
| B. Window resizing | **No measurement exists**; no tracker entry; hypotheses only |
| C. Arrow keys failing during playback | **Not reproduced (investigated by code reading only)**; one concrete code path found that fits an intermittent |
| D. Keyboard and controller carry-over | Fixed in source, automated evidence only; no physical 8BitDo or DualSense result |

---

## A. Windows cold start

The developer reports a warm start of 2 to 3 s and a cold start of 7 to 10 s.

### A.1 What is recorded today

| Figure | Value | Source | Kind |
| --- | --- | --- | --- |
| Start to window, packaged, empty library, 7 runs, Phase 1 | median 2.6 to 2.7 s; first (cold) run 5.0 to 5.2 s | [R] B-022, B-041 | Physical Windows 11 development machine |
| Same, Phase 3 (2026-11-20) | median 2.23 s; cold run 5.09 s; the other six 2.16 to 2.24 s | [R] B-022 | Physical |
| Breakdown, warm, ms after JVM start | `main` 0; environment about 780; composition about 940; window about 1,660; first frame about 1,970 | [R] B-022 | Physical |
| Working set at 6 s | 446 to 490 MB (cold run 359 MB) | [R] B-022 | Physical |
| Close to processes gone | 0.68 to 0.82 s | [R] B-022, B-026 | Physical |
| Linux start to window, run 1 after a page-cache drop | cold 6.45 s; warm 2.84 to 3.35 s | [R] B-041 | **VM** (Ubuntu QA VM, 4 vCPU) |
| Android cold start (`am start -W -S`) | medians 238 to 480 ms on four devices | [R] B-041 | Physical, and Google TV on an emulator |

What the table does not say:

- **The recorded cold runs are 5 s, not 7 to 10 s.** The developer's figure is higher than anything in the repository. The difference is unexplained: the measured library was empty, the developer's is not; the measured "cold" was the first run after other runs (its page cache state was not controlled), the developer's may be after a reboot; Defender or other software state was not recorded. [I] medium.
- Every number is from one machine, an **empty library**, and a "first run" that was cold only in the sense of being first. No run followed a reboot or a controlled cache flush.
- "Start to window" was taken from outside (the process's window appearing), so it includes the launcher.
- [R] B-022's own outstanding list: a profile of `DesktopEnvironment`'s construction, and a large-library run. Both are still open; B-022 is carried to the V1.0 performance check (reconciliation 2026-12-04).
- [R] [PERFORMANCE-AUDIT.md](../../../engineering/PERFORMANCE-AUDIT.md), "Not covered": "Startup (B-022): measured with a breakdown in Phase 3; not repeated here." That audit measured screen entry on an 11,000-file library in a JVM harness, not application start.

### A.2 The start sequence and its checkpoints

Order of events in a packaged Windows start, with the existing checkpoint (`StartupTrace.mark`, [R] `desktop/app/.../StartupTrace.kt`; opt-in with `REFLUX_STARTUP_TRACE=1`, `-Dreflux.startupTrace=true` or `REFLUX_STARTUP_TRACE_FILE`; marks are milliseconds since the JVM's own start, printed at the first frame):

| # | Step | Where | Checkpoint today |
| --- | --- | --- | --- |
| 1 | `Reflux.exe` launcher starts the runtime (one process since B-026; JDK 25 jpackage launcher, Temurin 21 runtime) | [R] `desktop/app/build.gradle.kts`, `WindowsLauncher` | none (outside the JVM: the JVM start time itself is the zero of every mark) |
| 2 | JVM boot, `MainKt.main` entered | `Main.kt` `main()` | `main` |
| 3 | `NumericLocale.prepareProcess()`, `prepareToolkit()` (turns off Java2D's Direct3D on Windows) | `Main.kt` | none |
| 4 | `SingleInstance.launch` (file lock in the data folder; may wait up to its patience and bring a running Reflux forward) | `SingleInstance.kt` | none |
| 5 | `DesktopEnvironment()` constructed on the main thread (details in A.3) | `DesktopEnvironment.kt` | `environment` |
| 6 | `runReflux` -> Compose `application { }`; `AppState` created and `state.start()`; `startOffline` | `Main.kt` | `composition` |
| 7 | `Window(...)` created; first effect runs | `Main.kt` | `window` |
| 8 | First frame (`withFrameNanos`) | `Main.kt` | `first frame` |
| 9 | Background: library refresh, source discovery, artwork, decode probe after `DECODE_PROBE_DELAY_MS` = 3,000 ms (`MpvDecodeProbe`, "about a second or two") | `Main.kt`, `DesktopEnvironment.probeDecoding` | none |

### A.3 What `DesktopEnvironment` does before the window exists

[R] `desktop/engine/.../DesktopEnvironment.kt`, in construction order. All of it runs synchronously on the main thread before any Compose code:

1. `JdkHttpFetcher` (java.net.http client), `DiagnosticLog` (opens `reflux.log`).
2. `LibraryDatabase.open(library.db)`: `refuseNewer` (a read-only JDBC connection and `PRAGMA user_version`), then SQLDelight's `JdbcSqliteDriver(...)` with `RefluxDatabase.Schema` (creates or migrates; **7 migration files**, `library/src/commonMain/sqldelight/.../1.sqm` to `7.sqm`), then WAL and a second driver (`LibraryDriver`). First use of the SQLite JDBC native library (extracted and loaded) is inside this step. [R] `library/src/jvmMain/.../LibraryDatabase.kt`.
3. `ArtworkCache` (directory), the `device-id` file read or written.
4. `DesktopSecrets.seal(...)` (the credential store: the Windows credential API on this platform), and in `init`: `connections.sealStored()`, `migrateExcludedSections()`, `adoptProfiles()`, `askForLostSignIns()` (B-171). These read every stored connection and may call the credential store once per connection.
5. `SourceRegistry(...).apply { load(library.sources()) }`: instantiates every source (local, Jellyfin, Plex, SMB, WebDAV; each source's `open` is a lambda, so network is not touched here [I]).
6. `TraktProvider.fromClientId(...)`, `packedCredential()` (reads a packed properties resource).
7. **`val prober = MpvProbe.createOrNull()`**: this calls `LibMpv.loadOrNull()` ([R] `playback/mpv/.../MpvProbe.kt` line 92; `LibMpv.kt`), which adds the resources folder to JNA's search path and calls `Native.load("mpv", ...)`, trying up to five names. **libmpv is therefore loaded at environment construction, on the main thread, before the window**, not when playback starts. libmpv on Windows is a large DLL (the packaged copy is fetched by `prepareLibmpv`; its size was not measured here) with its own dependencies. Confidence that it loads here: high [R]; that it is a significant part of the 780 ms: **unknown**.
8. `LibraryPipeline(...)` (constructed, not run); `ObservedCapabilities`.

Not at construction: `LocalStreamServer` (lazy), `connections` (lazy, but `init` forces it as above), `pinKey` (lazy). The decode probe (`MpvDecodeProbe.createOrNull()`, a second libmpv handle) runs 3 s after the window, off the UI thread.

### A.4 Measured and not measured

| Phase | Measured today? | Note |
| --- | --- | --- |
| Launcher and JVM boot before `main` | **No**, only inferred as "the rest of the 2.2 s" | The zero of every mark is the JVM's start time, so launcher time is invisible to it |
| JVM class loading / JIT warm-up | No | |
| Compose and Skiko initialisation (native library unpack and load, GPU context, first layout) | Partly: "composition to window about 0.7 s" lumps them with `AppState` creation | No separate marks for Skiko load, Direct3D context creation or first layout |
| Wiring (`DesktopEnvironment` fields other than the database) | **No** | One mark for the whole constructor |
| Database open and migrations | **No** (only inside the 780 ms) | On an empty library there is nothing to migrate; an upgraded 0.9.0-beta.3 library has not been timed |
| Source records and credential store reads | **No** | |
| libmpv load | **No**, although it is in the constructor | |
| Metadata (Trakt) and source discovery | Not at start; background; not timed at start | |
| Artwork cache | Not at start | First-frame artwork loading not timed on desktop |
| Window creation | Yes, as `composition` to `window` | |
| First frame | Yes (`first frame`) | A frame is drawn, which is not "usable" |
| **First interactive frame** (library content shown and a key or click acted on) | **No** | The audit that matters to the person; no mark exists |
| Shutdown | Yes (0.7 to 0.8 s) | B-026 |
| Large-library start | **No** | B-022 outstanding |
| Cold (rebooted / cache-dropped) start | **No** on Windows. Once on Linux, after a page-cache drop, in a VM | |
| Defender or other real-time scanner effect | **No** | |

### A.5 Hypotheses, ranked by prior likelihood. None is a finding.

Ranking is [I], low to medium confidence, and exists only to order the measurements. The cold-versus-warm gap (about 2 s measured, 5 to 8 s reported) points at **I/O and scanning**, not CPU.

| Rank | Hypothesis | Why it is plausible | What would prove or refute it |
| --- | --- | --- | --- |
| H1 | A cold file cache makes reading the runtime, Skiko and libmpv DLLs and the jar set slow; the application image is large (about 500 MB working set; runtime, `app` jars, libmpv, ffmpeg-related DLLs) | The Linux page-cache drop alone took 2.9 s to 6.45 s; Windows' first run was 5.1 s [R] | Process Monitor / WPR file I/O of a cold start: bytes read and time per file, by directory; repeat after a reboot and after standby-list clearing |
| H2 | Microsoft Defender real-time scanning of unsigned `Reflux.exe`, the runtime's DLLs and libmpv on first execution after install or after the cache is cold; the executable is unsigned (docs: unsigned installer) | A first launch of unsigned binaries is scanned; the developer's machine state differs from the measured one | Same cold start with the install folder excluded (a test machine only), compared; `MpCmdRun.exe -CheckExclusion` [O] to record the state; WPR file/CPU view of `MsMpEng.exe` |
| H3 | libmpv is loaded on the main thread before the window (A.3 item 7), and loading a large DLL with many imports is slow when cold | It is the single largest native load on the path and is not needed for the first frame | A mark before and after `MpvProbe.createOrNull()`; a run with that line deferred in a local experiment |
| H4 | JVM class loading and interpretation of Kotlin, Compose, SQLDelight and Skiko classes dominates the warm 2 s (no class-data sharing archive for the application) | No CDS, AppCDS or AOT setting exists in the build [R] (grep of `*.kts`/`*.kt` found none) | `-Xlog:class+load` count and `-Xshare` states; a startup with an AppCDS archive in an experiment (A.7) |
| H5 | Skiko initialisation: unpacking and loading the native library and creating the Direct3D context, and the first layout pass | "composition to window" is 0.7 s | A mark around `Window` creation and Skiko's redrawer; JFR; WPR GPU/CPU view |
| H6 | The credential store reads in `connections.*` (once per saved source) are slow on a machine with many connections or a slow credential provider | They run before the window on the main thread | Timing around `sealStored` and `askForLostSignIns` with N sources |
| H7 | SQLite open and the schema check on a large or upgraded database | WAL and migrations before the window | Time `LibraryDatabase.open` against a large and an upgraded beta 3 database (fixtures in [TEST-STRATEGY.md](../stage-3/TEST-STRATEGY.md)) |
| H8 | `SingleInstance.launch` waits (it can wait for a starting instance) | Only if another instance exists or a stale lock | Mark around it; run with no other instance |
| H9 | Antivirus or the machine's power state (laptop on battery) rather than Reflux | Cold figures vary by machine state (Quick View's cold run ranged 216 to 951 ms in one audit [R]) | Machine record in A.6; AC power; repeat on a second machine |

The warm 2 to 3 s is a CPU, class-loading and initialisation cost (H4, H5, H3, H7); the cold excess is I/O and scanning (H1, H2, H3). They are likely two separate problems with two separate remedies.

### A.6 Benchmark protocol

Goal: numbers that can be compared between builds and between machines, with the cold state defined and reproducible.

**Definitions.**

- **Cold start:** the first launch after the machine has booted and the person has signed in, with nothing else started by the benchmark, Reflux never started in this boot, and the install folder not read since boot. Reached by a **reboot** (the honest method). A second, cheaper method is acceptable only if it is shown to agree with the reboot method on the same machine: empty the standby list (for example with RAMMap's "Empty Standby List", a Sysinternals tool [O] https://learn.microsoft.com/en-us/sysinternals/downloads/rammap , page not opened in this pass: verify before relying on it). Copying the folder to another path is **not** a cold method (the copy warms the cache).
- **Warm start:** the next launch after a clean exit of the previous one, within one minute, with no other change.
- **Start to window:** from process creation to the window visible; **first frame:** the `first frame` mark; **first usable frame:** a new mark (below), defined as the first frame in which Home shows library content (or its empty state) and a key press is accepted.

**Build under test.** The packaged build, never Gradle or `run`: the `createDistributable` image or the installed Inno Setup build, release, with the commit and hash recorded. The Compose docs say `run` uses the full non-minified runtime [O] https://kotlinlang.org/docs/multiplatform/compose-native-distribution.html (accessed 2026-12-13), so it is not representative.

**Machine record** (stored with the results, never in the repository if it holds identifiers): CPU, RAM, storage type and free space, Windows build, power mode and AC or battery, Defender state and exclusions (`Get-MpPreference`), other real-time scanners, startup programs, display setup, the runtime's JDK build, the data folder's size, library size (items), sources configured.

**Procedure.**

1. Fixtures: empty library; the large fixture (1,000 films and 200 shows of 50 episodes, as B-006); a library upgraded from a 0.9.0-beta.3 database; a profile with three sources (one of them unreachable).
2. For each fixture and each of cold and warm: **N = 10 cold** (each preceded by a reboot, so this is 10 reboots: scheduled, automated by a scheduled task that starts Reflux at sign-in and records), **N = 20 warm**. Seven runs, as used so far, give a median but a poor p90.
3. Report **median and p90**, min and max, and every run (do not drop outliers; mark them).
4. The same protocol before and after any change, in alternating order where the machine allows, in one session.
5. Close with `WM_CLOSE` and wait for the process to be gone before the next run (as B-022's method).
6. Never use the developer's desktop while it is in use; run on a test machine or the Windows QA VM (a VM result is labelled VM and never stands for physical; CLAUDE.md "Testing environment").

**Instruments.**

| Tool | Use | Source |
| --- | --- | --- |
| `StartupTrace` (existing) plus new marks: before/after `DesktopEnvironment` fields (database, credential store, registry, libmpv), launcher-to-`main`, Skiko load, window shown, first usable frame | Phase attribution inside the JVM | [R] |
| `-Xlog:class+load`, `-Xlog:startuptime` style logging via `-Xlog:` | Classes loaded and from where (`source: shared objects file` shows CDS use) | [O] JDK 21 `java` man page, https://docs.oracle.com/en/java/javase/21/docs/specs/man/java.html (the page documents the `-Xlog` syntax and that `source: shared objects file` appears for archived classes; the specific tags `startuptime` and `cds` were not confirmed on the page in this pass: check `-Xlog:help` on the JDK in use) |
| JFR: `-XX:StartFlightRecording=duration=...,filename=...,settings=profile` | CPU and class-loading samples of the first seconds | [O] same page |
| Windows Performance Recorder / Analyzer: `wpr -start CPU -filemode` ... `wpr -stop trace.etl`, analysed in WPA; `-onoffscenario Boot` and the boot-trace options exist for boot scenarios | CPU, disk I/O, file system and process view of the whole machine, including `MsMpEng.exe` | [O] https://learn.microsoft.com/en-us/windows-hardware/test/wpt/windows-performance-recorder and https://learn.microsoft.com/en-us/windows-hardware/test/wpt/wpr-command-line-options |
| Process Monitor | File system, registry and process/thread activity with stacks; boot logging is listed as a capability | [O] https://learn.microsoft.com/en-us/sysinternals/downloads/procmon |
| Defender | Real-time protection state; exclusions are path, extension, process or contextual; Microsoft's own page says exclusions are usually not needed; `MpCmdRun.exe -CheckExclusion -Path` checks a path | [O] https://learn.microsoft.com/en-us/defender-endpoint/configure-exclusions-microsoft-defender-antivirus |

The Defender comparison (H2) is made only on a test machine and the exclusion is removed afterwards. **Reflux's documentation must never advise users to exclude it from antivirus** [I]; the result is for diagnosis.

**Report format:** a table per fixture and state: n, median, p90, min, max for each of start-to-window, first frame, first usable frame, working set at 6 s; plus the per-phase marks. Recorded in [VERIFICATION.md](../../../verification/VERIFICATION.md) with the environment kind.

### A.7 Candidate remedies, each only "if the measurement shows X"

None is recommended now. Each names its trigger and what to check first.

| If the measurement shows | Candidate | Official source and status | Cost and risk |
| --- | --- | --- | --- |
| Warm start dominated by class loading (H4), many classes loaded from jars | **AppCDS**: a dynamic archive (`-XX:ArchiveClassesAtExit`, `-XX:SharedArchiveFile`) or `-XX:+AutoCreateSharedArchive` | [O] JDK 21 `java` man page: the archive must match the JDK build; the class path at runtime must match the one at dump (same jars, none modified); it is ignored or recreated when the JDK changes; `-Xshare:auto` is the default. Compose Multiplatform's Gradle plugin documents an `aot` block with modes `AppCdsAuto` (JDK 19+), `AppCdsPrebuild` (JDK 21+), `AotPrebuild` (JDK 25+): https://kotlinlang.org/docs/multiplatform/compose-native-distribution.html | The packaged runtime is Temurin 21 [R]: `AppCdsPrebuild` is within reach without changing the JDK. A prebuilt archive must be made on the machine class it targets and shipped inside the installer; stale archives are silently ignored (measure that it is actually used with `-Xlog:class+load`). Compatibility with the jlinked runtime and with `--add-opens` flags must be tested (the man page says options such as `--patch-module` disable CDS) |
| Warm start dominated by class loading and linking, and a JDK 24+ runtime is acceptable | **JDK AOT cache** (JEP 483, AOT class loading and linking; JEP 514, AOT command-line ergonomics; JEP 515, AOT method profiling) | [O] https://openjdk.org/jeps/483 , /514 , /515 . **These pages returned HTTP 403 to the fetch tool in this pass and were not read**; the release numbers (JDK 24, 25, 25) are from the JEP numbering and the Compose docs' "`AotPrebuild` needs JDK 25 or later", not from the pages. Verify before use | Requires moving the packaged runtime from Temurin 21 to 25 (a Gradle toolchain already provisions Temurin 25 for the launcher's jpackage [R]). A runtime change touches the Linux packages, the support matrix and every platform; it is a V1.0 decision, not a startup tweak |
| libmpv load is a significant slice (H3) | **Lazy libmpv**: do not construct `MpvProbe` in `DesktopEnvironment`'s constructor; load on first scan, probe or play, off the main thread | [R] code path in A.3; no external source needed | The pipeline's prober is passed at construction (`prober?.let`); a lazy prober changes `LibraryPipeline`'s construction, and `canPlay` (`MpvPlayer.isAvailable`) must stay truthful. Needs a test that a missing libmpv still reports clearly |
| Credential-store or database work is a significant slice (H6, H7) | **Deferred wiring**: open sources and run `askForLostSignIns` after the first frame | [R] | The window must not show a state that the later work contradicts (B-171's sign-in prompts); the order dependence `sealStored` then registry load must be kept |
| Window appears late but work before it is irreducible | **A splash or an immediate lightweight window** | For a JVM app, a splash needs a native or `-splash:` image shown by the launcher before the runtime is up (the `java` launcher's `-splash` option is part of the Java launcher; not opened in this pass) | Purely perceptual; it does not shorten start. Worth it only if the developer wants it, after the measurable parts are done |
| Defender scanning dominates (H2) | **Code signing** of `Reflux.exe` and the DLLs (reputation, SmartScreen) and a smaller application image | [I]; Microsoft's reputation behaviour was not researched here | Signing needs a certificate and a decision (the build is unsigned today); remains a cost decision |
| The runtime image is large and cold I/O dominates (H1) | Trim modules, stop shipping unused DLLs, or compress | [R] `modules(...)` already lists six JDK modules | Risk of removing something a rare path needs; measure bytes read in WPR first |

### A.8 Proposed targets (for the developer to accept or change)

[I] The targets follow what the repository has measured; they are proposals, set so that the protocol can fail them.

| Metric | Reference machine class | Proposed V1.0 target |
| --- | --- | --- |
| Start to window, warm, empty library | the development machine (2.2 s today) | median at most 2.0 s, p90 at most 2.5 s |
| Start to first usable frame, warm, large library | to be measured | median at most 3.0 s |
| Start to window, **cold after reboot**, empty library | to be measured (developer reports 7 to 10 s) | median at most 5 s, p90 at most 7 s |
| Cold to warm ratio | | at most 2.5 |
| Working set at 6 s | 446 to 490 MB today | no more than today (a regression gate, not a target) |
| Regression gate | | median more than 10 percent above the recorded baseline on the same machine and fixture fails the performance check |

If the first cold measurement already meets the cold target on the test machine, the developer's 7 to 10 s is a machine-state problem, and the result is the machine record, not a code change.

### A.9 Status

B-022 stays **Investigating**; this section changes nothing in the tracker. The first action is the measurement in A.6 with the extra marks of A.6's table, before any remedy.

---

## B. Window resizing smoothness

No tracker entry reports it as an issue and no measurement exists; the developer describes it as not smooth. The only resize-related records are B-061 (a crash in Skiko's Direct3D fallback during a resize) and the window tests (`PlayerChromeResizeTest`, `MiniPlayerWindowTest`, `KWinResizeTest`), which check **placement**, not frame time. [R] The RC 1 performance audit states: "Recomposition counts, memory over time, and frame times while scrolling: not measured in this pass."

### B.1 What runs per resize event [R]

1. The OS sizes the window; AWT delivers a size change; Compose's window panel resizes the Skia layer. On Windows, the Compose window draws through Skiko's Direct3D (Java2D's own D3D pipeline is turned off, `Main.kt` `prepareToolkit`), so the layer's swap chain is resized.
2. `RefluxTheme` -> `ScaledTheme` is a `BoxWithConstraints` ([R] `ui/.../RefluxApp.kt`, `RefluxTheme` and `ScaledTheme`, lines 328 to 366). Its content is a **subcomposition**: every change of the window's constraints re-runs the block that calls `AdaptiveLayout.profile(maxWidth, maxHeight, television, modality, navigationCollapsed)`, selects the material tier, and creates `layout = target.copy(...)`.
3. `LayoutProfile` ([R] `design/.../Layout.kt`) is a data class. On a desktop window, most fields do not depend on the exact width (form factor, poster width, margin, gutter, navigation). Fields that do: `columns` (a function of width), `dock` (the rail's rule uses the width) and, on a television, `safeMarginDp`. So for a desktop window, the profile value only **changes when the column count changes** (at width steps set by the poster width, gutter and margin, [I]); between those, `LocalLayout` is provided with an equal value. `LocalLayout` is `compositionLocalOf` (not static), so equal values should not invalidate its readers [I] (to be confirmed with recomposition counts).
4. Under the provider, `content` (the whole application) is a lambda parameter: it is re-run only if the provider's inputs change or the lambda is not skippable [I]; this is the main thing to measure.
5. Layout: the page measures at the new size. `BrowseScreen`'s `PosterGridContent` uses `LazyVerticalGrid` with `EqualColumns(layout.posterWidthDp.dp)` ([R] `BrowseScreen.kt` line 149): `calculateCrossAxisCellSizes` is called on every width change and returns equal widths summing to the available width, so **every visible cell is re-measured on every pixel of resize** (the cell width changes continuously even when the count does not). Cards use `fill = true` (`fillMaxWidth`), and `PosterCard` records its height with `onSizeChanged { posterHeight = ... }` ([R] `Artwork.kt` line 377): a state write per card per resize frame, which feeds `liftedBy` and `liftReach` and can cause a recomposition of each visible card per frame. [I] medium confidence that this is the largest per-frame cost in grids; unmeasured.
6. `HomeScreen`: rows are `LazyRow`s of cards at a fixed `posterWidthDp`, so a width change re-lays the row without re-measuring card widths; hero and chrome insets depend on the width. Not read in full.
7. Artwork: `rememberArtwork(choices, width)` takes the **layout's `posterWidthDp`** (not the cell's actual width) and buckets the pixel width by 160 ([R] `Artwork.kt`, `SIZE_BUCKET_PX`, "so that layout animations do not reload images"). So a window resize does **not** reload or re-decode artwork; the bitmap is drawn scaled by `ContentScale.Crop`. Decoding happens when the bucket changes: a change of **interface size** (`app.uiScale`, `RefluxTheme` multiplies the density) or of display scale moves `pixels` and can change the bucket for every card at once. [R] `DesktopArtworkLoader` keeps decoded bitmaps in a memory-bounded map keyed by locator and width.
8. The navigation page offset is animated (`animateFloatAsState(layout.navigationWidthDp ...)`) but a change of the navigation style itself is a `snap` ([R] `RefluxApp.kt` ~580), so crossing a form-factor breakpoint (600 dp and 1200 dp, `AdaptiveLayout.formFactor`) re-lays the whole shell in one frame.
9. Interface size (`uiScale`, a percentage from `UI_SCALES`) changes the density first, so the same window is laid out as a narrower or wider one; a large interface size near a breakpoint can flip the form factor during a resize.
10. The player: `VideoOverlay` aligns a separate transparent window to the video on every component move and resize and calls `overlay.validate()` ([R] `VideoSurface.kt` lines 118 to 140); this is a second window's resize per event. On Linux there is also the integrated renderer and X11 surface.
11. Frame drawing: Skia redraws on the AWT thread; Compose draws in the same event dispatch loop as layout, so any work on the AWT thread delays both [I].

### B.2 Hypotheses for stutter (none established)

| # | Hypothesis | Why plausible | Prove or refute |
| --- | --- | --- | --- |
| R1 | Per-frame `BoxWithConstraints` subcomposition re-runs more of the app than necessary | Subcomposition re-executes its block on every constraint change; whether `content` skips depends on stability | Recomposition counts (below): count `ScaledTheme` and a representative card per resize frame |
| R2 | Every visible card recomposes per frame (`onSizeChanged` state write, `fillMaxWidth` cells) | Section B.1 item 5 | Recomposition count of `PosterCard` per frame during a 2 s drag; try the same drag on Home (fixed widths) for comparison |
| R3 | The window's backdrop blur or material tier (`MaterialTiers.select`, `LocalBackdropBlur`) is re-rendered at each size | Blur is expensive per pixel and scales with area | Frame time with `reduceTransparency` / the BASIC tier versus the full tier at the same size |
| R4 | The Direct3D swap-chain resize and redraw path (Skiko, `Direct3DRedrawer`) is slow or synchronous with resize | B-061 shows the path is fragile; Skiko redraws synchronously on `reshape` [R] B-061 reading | Frame times with `skiko.renderApi` forced to another API on a test machine; WPR GPU view |
| R5 | The video overlay window's `setBounds`/`validate` per resize event, and the native child surface, add a second layout and an extra DWM composition per event | Section B.1 item 10 | Resize while paused with and without a video; frame times in the player and on Home |
| R6 | Decoding of artwork after a bucket change (uiScale or display scale change) | Bucket change reloads for every card | Count `loader.load` calls and decode time during a pure resize (expected: zero) and a uiScale change (expected: many) |
| R7 | Dual-display scale differences (150 percent beside 125 percent, B-002) cause a size change loop between the toolkit and Compose | The toolkit sized a translucent window unscaled on another display [R] B-002 | Resize across a display boundary on two scales; compare frame times |
| R8 | The Windows live-resize modal loop starves Compose's frame clock (frames driven by `withFrameNanos` only when AWT posts a paint) | The OS runs a modal sizing loop on the UI thread [R] `VideoSurface.kt` comment about the OS's sizing loop | `withFrameNanos` interval log during a drag versus idle |

The renderer choice is not exposed: [R] Reflux sets no `skiko.renderApi` (grep found only reading helpers in `SkikoGl.kt` and a test); `SKIKO_RENDER_API` and `skiko.renderApi` were not found in the Compose Multiplatform distribution page I read [O] https://kotlinlang.org/docs/multiplatform/compose-native-distribution.html , so whether and how it is documented remains to be checked in Skiko's own repository (not opened in this pass).

### B.3 How to measure

1. **Frame times.** In a test build only, a debug effect that records the interval between `withFrameNanos` callbacks while a scripted resize runs; report p50, p90, p99 and the count of frames over 16.7 ms (60 Hz) and over 33 ms. Android's `gfxinfo` method of B-041 is the model; the desktop has no equivalent today. Skia-level timing: Skiko's own frame logging if available [not verified].
2. **Recomposition counts.** Compose compiler metrics (`reportsDestination` / `metricsDestination`) show whether composables are skippable and stable [O] https://developer.android.com/develop/ui/compose/performance/stability/diagnose (not opened in this pass: verify the desktop equivalent); at run time, a `SideEffect` counter in a test wrapper around `ScaledTheme` and `PosterCard`. There is no Layout Inspector for desktop Compose [I]: counters in the JVM UI harness are the portable substitute.
3. **JFR.** `-XX:StartFlightRecording` on a packaged build during a scripted drag (execution samples on the AWT thread, allocation, GC pauses) [O] JDK 21 `java` man page.
4. **A scripted resize** in the real window: the window tests already create real windows (`-Preflux.windowTests=true`); a resize is `setSize` in steps of 8 px from 900 x 600 to 1600 x 1000 and back at a fixed cadence (about 60 steps per second). This is an automated resize, not a hand drag, so it excludes the OS's modal sizing loop (R8); a hand drag on a test machine is the second, manual measure. Run only with the guard in C.6 (never on the developer's desktop while in use).
5. **Harness measure.** The JVM UI harness (offscreen, software) can count recompositions across a series of constraint changes; it measures work, not frame time ([PERFORMANCE-AUDIT.md](../../../engineering/PERFORMANCE-AUDIT.md), "What the numbers are").
6. **Fixtures.** Library of 11,000 items (B-006), Movies grid, Home, a long show page, the player (paused) and the mini-player; interface size 100 and 150; one and two displays at different scales.

### B.4 Proposed acceptance numbers

[I] Proposed, to be set from the first baseline: on the reference machine, a scripted 2-second resize on Movies with a 1,000-film grid at 100 percent: **p50 frame time at most 8 ms, p90 at most 16 ms, p99 at most 33 ms, no frame over 100 ms, and no artwork loads during a pure resize**; a card's recompositions per resize frame at most 1 per visible card on the frames where the column count changes and 0 elsewhere. On Home and in the player the same percentiles. A regression is more than 20 percent worse p90 than the recorded baseline. These numbers are not claimed to be currently met or unmet.

---

## C. Arrow keys sometimes do not seek during playback

**Status: the report is not reproduced; one mechanism that fits it is demonstrated in the code (C.3).** The developer saw it once while a game (Minecraft) ran and Reflux played on a second monitor, and it is intermittent. There is no tracker entry. The desktop was not driven.

### C.1 The path of a key [R]

Windows and Linux, `desktop/app/src/main/kotlin/dev/reflux/desktop/`:

1. The toolkit delivers an AWT `KeyEvent` to the focused component of the **active window**. A `KeyEventDispatcher` registered on the process-wide `KeyboardFocusManager` (`Main.kt` ~269) sees every key of every window of the process first.
2. `KEY_PRESSED`: `isReflux(event.component)` must be true (the component's window is a `ComposeWindow` or `ComposeDialog`; the folder chooser and message boxes are not, B-112). Then `event.toRefluxKey()` (`Keys.kt`) maps the key code to `Key.ARROW_*`. **Presses with Ctrl, Alt or Meta held return null** (except Ctrl/Command with 1 to 6); Shift does not block. `KEY_RELEASED` goes to `KeyRepeats.released`.
3. `KeyRepeats.pressed(key)` (`KeyRepeats.kt`) returns `repeat = !down.add(key)`: **true if the key is already in its `down` set**. A release is not believed at once: it is acted on 40 ms later (`RELEASE_GRACE_MS`) unless the key is pressed again.
4. `AppState.onKey(key, repeat)` ([R] `ui/.../state/AppState.kt` ~1285). In order: the Reflux keyboard open (arrows move among its keys, or `physicalKeyOnKeyboard`); `browsing = watching == null` (the mini-player counts as browsing); `Tab` swallowed in the player; with `browsing && textInputActive`, arrows other than up and down are left to the field; `panelWaits`; then `InputMapping.map(key, context)`. `context` is `PLAYBACK` only when `keyboard == null && watching != null && watching.menu == null`, otherwise `BROWSE` (`AppState.context`). In `PLAYBACK`, left and right map to `SEEK_BACKWARD`/`SEEK_FORWARD`; in `BROWSE` they are `NAVIGATE_LEFT`/`NAVIGATE_RIGHT`.
5. **The repeat branch** (`AppState` line 1313): if `repeat` is true, not browsing, the action is a seek, and no profile gate is up, and the session has no menu and no error, it calls `session.seekKey(action, repeat = true)` and returns. Otherwise `dispatch(action)` -> `act` -> `PlaybackSession.handle(action)`.
6. `PlaybackSession.seekKey` ([R] `PlaybackSession.kt` 653): with `repeat = false` it commits any earlier hold, calls `seekHold.press` and `controller.handle(action)` (the immediate 10 s seek). With `repeat = true` it calls `seekHold.repeat(now) ?: return`, and `SeekHold.repeat` returns **null when no hold is active** ([R] `core/.../SeekHold.kt`: `if (!held) return null`). So a repeat with no hold in progress does **nothing, silently**.
7. A release: `AppState.onKeyReleased` -> `watching?.seekKeyReleased()` -> `commitSeekHold` makes the one seek of a hold.

Controller path: `GamepadInput` polls on `reflux-gamepads` (a daemon thread); `GamepadInput.active = { isReflux(focus.activeWindow) }`. `Gamepads.kt` `update(states, now, active)`: with `active` false, presses and holds are **not** delivered, but button state is still tracked, "so coming back to Reflux with a button held does not count as pressing it". A controller used in another application therefore does **not** drive Reflux while another window is active, and does not switch modality: `onSignal(GamepadButtonPress)` is only reached through `onGamepadButton`, which only runs on delivered presses; `onRightStick` is gated by `inUse`. Windows reads controllers through XInput (and the joystick API for non-XInput pads, asked only after a settled 4 s, B-050). [I] A controller that Minecraft is using cannot move Reflux's focus or change its modality; confidence medium-high, because I read the gate and not every call site.

### C.2 Every state in which an arrow does not seek in the player

| # | State | Effect | Intermittent? | Proof / test |
| --- | --- | --- | --- | --- |
| K1 | **Reflux is not the active window**, so the key goes elsewhere (a game on the other monitor kept focus; clicking a second monitor moves focus) | No `KeyEvent` reaches Reflux at all | Yes, whenever focus is elsewhere | Log `KeyboardFocusManager.activeWindow`/`focusOwner` at each key; check Windows' foreground window (`GetForegroundWindow`) |
| K2 | **A stale entry in `KeyRepeats.down`**: a release was never delivered (the window lost focus while the key was held, the key-up went to the other application) | Every later press of that key is a "repeat"; `seekKey(repeat=true)` finds no hold and returns. The first press after refocus does nothing; its own release clears the entry, so it **self-heals on the next press** | **Yes, a strong fit for "intermittent" and "after another application had focus"** | Hold Right, move focus to another window, release there, return: the next Right press should do nothing. A unit test on `KeyRepeats` with a missing release, plus `AppState` with `seekKey(repeat=true)` and no hold, fails on the unchanged code |
| K3 | A modifier makes the key null: Ctrl, Alt or Meta held (Alt-Tab, Win key shortcuts, a game's Alt) | `toRefluxKey()` returns null; nothing happens, the toolkit may handle the key | If a modifier is stuck in the toolkit's view | Log the event's modifier bits for each key |
| K4 | A menu is open in the player (`menu != null`): context `BROWSE`, left and right move between menus | Not a seek by design | No | Existing tests of `handleInMenu` |
| K5 | The player has an **error** (`error != null`) | Only Back and "leaving" actions act; arrows do nothing | When the engine fails | `PlaybackSession.handle` |
| K6 | A **scene scrub** is under way (right stick, B-029): arrows fine-tune by one scene; nothing else acts | Different behaviour, not none | After a stick use | `sceneScrub != null` |
| K7 | The **Reflux keyboard** is open (a controller opened it, or a search field): arrows move among its keys | Not seeking | With text entry | `keyboard != null` |
| K8 | `watching == null`: the player is in the **mini-player** or a page is in front; keys are the page's | Arrows move focus | By design | `AppState.onKey` "browsing" |
| K9 | A **profile gate**, **Quick View**, the folder picker or the offline sheet is up (`covered`) | Arrows go to that surface | By design | `AppState.act` |
| K10 | Presentation is `SYSTEM` (the system's window): `act` returns false | Keys are the system's | Linux/Windows system presentation only | `playback?.presentation` |
| K11 | `isReflux(event.component)` is false because the event's component belongs to another toolkit window (a message box, a chooser, B-112), or the key arrives with focus on a window Reflux does not own | Dropped by design | Yes, only with such a window | Log `event.component` class |
| K12 | The video overlay (`VideoOverlay`, a `ComposeDialog` with `focusableWindowState = false`) or the native surface took focus | Documented as never taking focus ([R] `VideoSurface.kt`), so keys should go to the owner | No evidence of it | Log `focusOwner` after a click on the video |
| K13 | Seeking is not possible: the session's `controller` is null while loading, or the media is not seekable (no duration), so the 10 s seek is a no-op | The key is "handled" and nothing moves | During load, live content | `controller?.handle`, `seekTo` |
| K14 | **Directional modality**: after any controller button press in Reflux, `input.modality` becomes `DIRECTIONAL`; up and down then open the lists and skip (B-132), not the volume; **left and right still seek** | Up and down behave differently, which can be read as "arrows broken" | After a controller press | `PlaybackSession.directional` |
| K15 | The first press of a hold is a seek, a repeat only moves the target and commits on release or after 400 ms idle (`SeekHold.IDLE_MS`): a very quick tap and release can leave the preview unset; and with the Windows toolkit sending **no release between repeats** the commit relies on the 400 ms idle timer | Delayed seek, which looks like "nothing" | Short | `SeekHoldTest` (core) covers the hold maths |
| K16 | **A text field is focused** with `textInputActive` true (search left focused) and the player in the mini-player: arrows other than up/down are the field's | By design while browsing | If a field kept focus | `Modifier.textEntry` is the only way to set it |
| K17 | The window lost the **Compose focus** (focus cleared by the overlay or a window switch) while still OS-active | The dispatcher still sees the key (it is process-wide), so not a cause for the seek | No | |

K1 and K2 are the two that depend on "another application ran and had focus", which is the only circumstance the developer reported. K2 is the only one where a key is silently swallowed **with Reflux focused** and that is intermittent. [I] K2: medium confidence as a cause; the code path is certain, whether the key-up goes missing in the reported scenario is not known. A game that captures the keyboard exclusively (raw input, or a full-screen exclusive mode) can consume key-ups; Windows delivers key-up to the window that has focus at release time.

### C.3 Existing tests [R]

| Test (by name) | What it covers |
| --- | --- |
| `DesktopKeysTest` (`desktop/app`) | `toRefluxKey` mappings, media keys, back button |
| `core/.../KeyboardModeArbiterTest`, `InputTest` | Arbiter and the mapping tables |
| `core/.../SeekHoldTest` | The hold maths (press, repeat, release, idle) |
| `ui/.../state/PlaybackSessionTest`, `PlayerM10Test` | Seeking through the session, controller up/down (B-132) |
| `desktop/app/.../gamepad/GamepadTest` | Translator, families, 8BitDo layouts |
| `ChooserKeysWindowTest` (window test) | B-112: a key typed in the chooser is not Reflux's |
| `PointerTest.controlsLeaveWhilePlayingAndReturnWithThePointer`, `AccessibilityTest.withoutAScreenReaderTheyStillGo` | Known intermittents (B-044) |

`DesktopKeysTest` also covers `KeyRepeats` for held keys on Windows and X11. **Not found:** a test for a key whose release never arrives, or for `AppState.onKey(repeat = true)` with no hold.

**A temporary test** (2026-12-13, Windows 11, headless, on `97617b7`; not kept) ran the unchanged `KeyRepeats` and `SeekHold` in the order `PlaybackSession.seekKey` uses them, with the release left out:

| Case | The next press, 30 s later |
| --- | --- |
| The key had been held long enough to repeat, then its release was lost | Counted as a repeat; `SeekHold.repeat` gives nothing, so **no seek** |
| The key had only been tapped, and its release was lost | Counted as a repeat; the target is 310 s instead of 20 s, so **a jump of about five minutes** |

So K2 is certain once a release is lost, and it has a second effect that nobody reported. What is still unproven is that the window switch in the report loses the release; that needs C.6.

Tracker pointers: B-044 (a test intermittent, not a product defect), B-064 (adaptive keyboard following the mouse), B-112 (chooser keys), B-113 (a full player's surface over the page while the engine closes: a click lost, not a key), B-109 (Quick View focus with a controller), B-121 (a window test that cannot minimise on the developer's current displays), B-029 and B-132 (stick and D-pad in the player). None reports arrow keys failing in playback.

### C.4 How each hypothesis is proved

A diagnostic build or an instrumented test run, never the developer's desktop:

1. **K2 (stale `down`).** Unit level, no desktop: `KeyRepeats` with a manual clock, press Right, no release, press Right again: `pressed` returns true. At `AppState` level: a session with no hold receives `onKey(ARROW_RIGHT, repeat = true)`: position unchanged. Both are expected to show the behaviour on the unchanged code, which is the premise of a regression test. Then reality: a guarded two-monitor run (C.6) holding Right while moving focus away.
2. **K1.** Log the foreground window and `activeWindow` per key; with the log, a "no key arrived" is separated from "key arrived and nothing happened".
3. **K3.** Log `event.modifiersEx` for each arrow key press in the diagnostic build.
4. **K11, K12.** Log `event.component` and `focusOwner` for dropped keys.
5. **K13.** Log `controller`'s null state and the session status for each seek key.

A diagnostic is a record of what each key did (key, active window class, repeat flag, hold active, context, result), written to the existing `DiagnosticLog` behind a developer switch like `StartupTrace`'s. Not implemented; a change to the product.

### C.5 If K2 is confirmed (remedy candidates, not applied)

- Clear `KeyRepeats`' `down` and any hold when the window **loses focus** (`windowLostFocus`) and when the application becomes inactive, so a release that goes elsewhere cannot leave a key down; the hold's own 400 ms idle commit (`SeekHold.IDLE_MS`) already exists.
- Make `seekKey(repeat = true)` with no hold start a press (a fresh hold) instead of returning, so a repeat is never a lost key.
- Add the tests in C.4(1), failing on today's code.

### C.6 A guarded reproduction procedure, Windows, two monitors

Run by the developer or on a test machine only; **not run for this document**. Per [CLAUDE.md](../../../../CLAUDE.md) (the desktop and devices are never driven while in use) and its input-automation guard: send keys only after checking the foreground window is the Reflux test process (raise it with `AttachThreadInput`, never by sending keys); move the pointer only where Reflux's window is under it; capture only Reflux's own windows (`PrintWindow`).

1. Test machine with two monitors; packaged Reflux build with the diagnostic of C.4 enabled; a test video of 10 minutes or more from a local folder; a second application that takes focus and reads keys (a game or a small test window; a real game is the reported case, a test window is the controlled one).
2. Reflux plays on monitor 2 in the full player; the other application is on monitor 1.
3. Case A (K1): click the other application, press Right: expected no seek; check the log shows no key arrived. Click back on Reflux, press Right: seeks.
4. Case B (K2): focus Reflux; hold Right (the held key is a hold seek); while held, click the other application; release there; click back on Reflux (by pointer or alt-tab); press Right once. Record: seek or not; the log's repeat flag. Press again; record.
5. Case C (K3): hold Alt, press Tab to the other application and back; press Right; record the modifier bits.
6. Case D: repeat B with the controller in the other application only (a controller press in Reflux changes modality; one in the game must not).
7. Record each attempt, pass or fail, with the commit, the machine record, and whether the runs were hand or scripted. Five attempts of B at least; a result of "not reproduced" after five is still **Not Reproduced**, not fixed.

### C.7 Linux

The same dispatcher runs. Differences [R]: X11 auto-repeat is a release and a press with the same timestamp, which is why the 40 ms release grace exists; a focus loss on X11 or XWayland and the compositor's grab behave differently from Windows, and Reflux runs through XWayland on GNOME Wayland. K2 applies the same way. Verification would use the Ubuntu QA VM (a result there is Verified (Linux VM)) and CI's window tests, which draw with the fallback renderer.

---

## D. Keyboard navigation audit and controller issues to carry

### D.1 Keyboard navigation

- Keyboard and focus coverage that exists [R]: JVM UI harness tests by name include `CardFocusTest`, `DetailsFocusTest`, `FocusEntryTest`, `FocusPatienceTest`, `HeroFocusTest`, `HomeFocusTest`, `PanelFocusTest`, `QuickViewFocusTest`, `NavigationTest`, `UtilityNavigationTest`, `PointerKeyboardTest`, `KeyboardWalkTest`, `TypingWalkTest`, `CollisionAuditTest`, `HandheldControllerAuditTest`; and the Android `ControllerNavigationOnDeviceTest`. The application-wide screen-by-input map is [UI-COVERAGE-MAP.md](../../../engineering/UI-COVERAGE-MAP.md) (made 2026-12-05); its counts are tests that open a screen, not physical walks.
- Rules fixed by code: every text field goes through `Modifier.textEntry`; a physical keyboard never presses, lights or moves a key of the Reflux keyboard (F-P4); X and Menu open Quick View, Y toggles the sidebar, Start collapses it ([CLAUDE.md](../../../../CLAUDE.md), "Input and haptics rules").
- Gaps this research found: no test for a lost key release; no test for the repeat path with no hold (C.3); no test that focus loss clears held-key state.
- The keyboard behaviour of the new V1.0 features (background monitoring, notifications, downloads management, updates) is an addition to the audit: each new screen needs a focus-order, Escape/Back and arrow-key test in the existing harness, and an entry in the coverage map.

### D.2 Controller issues carried

| Issue | True state | What remains |
| --- | --- | --- |
| **B-127** 8BitDo shown with PlayStation symbols; X and Y reversed (Linux and Windows) | **Fixed (automated, simulated).** Cause read from code: "Wireless Controller" substring classed any such name as PlayStation; Linux read xpad/hid-generic buttons positionally; Windows DInput numbering assumed DualShock order. Fix in `Gamepads.kt`, `LinuxGamepads.kt`, `WindowsGamepads.kt`/`NumberedButtons.layoutOf`. `GamepadTest` 22 of 22. The report said "worked in Beta 2", and the code is **byte for byte the same in both tags**, so that part is **not explained** (likely the pad's mode) | **No physical 8BitDo was available**; "the pad's real USB IDs, names and button numbering in each mode are not confirmed on hardware" (the tracker's words). Part 3 recorded 8BitDo as **BLOCKED (no hardware)**; a physical controller acceptance remains V1.0 criterion 12 |
| **B-142** Linux 8BitDo with numbered buttons read in another layout than on Windows | **Fixed (automated, realistic reader fixtures)**: Linux numbered buttons now use the same `NumberedButtons.layoutOf` by vendor (`6edb0f0`); tests `anEightBitDoPadThatOnlyNumbersItsButtonsOnLinuxActsAsItDoesOnWindows` and `anEightBitDoPadOnLinuxIsReadFromItsSysfsDescriptionAndItsEvents`. "It is not proven to be theirs" | Physical verification pending; no 8BitDo, and no physical Linux machine. **So the "Linux 8BitDo problem" is fixed in source with automated evidence only, and is not verified on hardware** |
| **DualSense** | A non-XInput pad goes through the joystick API, asked only after a settled 4 s because the API corrupted the heap on reconnect (B-050, Windows). B-050 is Fixed and walked with a GameSir G7 Pro. **A DualSense hot-plug walk was never done** (the developer has none); Part 3/4 checks recorded "BLOCKED (no device); carried as a gap, not passed". `ControllerGlyphTest` 3 of 3 covers the glyphs. If it still crashes, the tracker says the joystick API is to be replaced by raw HID | A DualSense on Windows and Linux: connect, hot-plug, mapping, glyphs, rumble (no rumble on the joystick API, `canRumble` is XInput only). Listed as an open decision in RC 1 Part 5 and Part 9 |
| **B-132** a controller on a desk could not take a skip or open the lists | Fixed in source; automated (`PlaybackSessionTest`), not run with a physical controller | |
| Linux rumble | `LinuxRumble.kt` exists | Not re-checked here |

### D.3 Carry list for V1.0 planning

1. Add the diagnostic and the tests for a lost release and for the loss of focus (C.4, C.5).
2. Treat DualSense and 8BitDo as hardware-blocked: V1.0 either acquires the devices, or the release notes state them as automated-only with the limitations above.
3. Record a controller test in the test strategy for new screens ([TEST-STRATEGY.md](../stage-3/TEST-STRATEGY.md)).

## Sources not opened, and what remains uncertain

- **JEP 483, 514, 515, 310, 350 (openjdk.org)** returned 403 to the fetch tool and were not read; nothing here depends on them except the JDK-version statements marked unverified in A.7.
- **Skiko's render API property** was not found in the pages read; **Microsoft's RAMMap page** and the **Compose stability diagnostics page** were not opened; the **`java` launcher's `-splash`** option and the `-Xlog` tag names `startuptime` and `cds` were not confirmed.
- The developer's 7 to 10 s cold figure is not reproduced in the repository's measurements (5 s); the cause of the gap is unknown.
- Whether libmpv's load is a material part of start (H3) and whether K2 happens in the reported scenario are unknown; each has a named measurement above.
- Related: [AGENTS.md](../../../../AGENTS.md) (evidence rules), [B-022 and B-041 in the tracker](../../../BETA-BUG-TRACKER.md), [PERFORMANCE-AUDIT.md](../../../engineering/PERFORMANCE-AUDIT.md).

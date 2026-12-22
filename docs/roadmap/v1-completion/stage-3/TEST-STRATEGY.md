# Test strategy for Beta 4

How the scope of [Beta 4](../README.md) is tested, from the first day of Stage 2 to the gates of Stage 3. It is a plan and claims no result. Where the text says "V1.0" it means this scope, which is 1.0's; the release candidates' tests are planned separately.

Counts were made on 2026-12-13 at `97617b7` by listing files named `*Test.kt` (classes, not tests); numbers of single tests are quoted with their source. Which tests belong to which feature is in the [inventory](../stage-1/FEATURE-INVENTORY.md): each record lists what exists and what is missing.

Rules that bind this strategy come from [AGENTS.md](../../../../AGENTS.md) ("Testing", "Evidence and status"), [CLAUDE.md](../../../../CLAUDE.md) ("Testing environment") and [CONTRIBUTING.md](../../../../CONTRIBUTING.md) ("Building and testing"). Evidence kinds stay separate: automated, VM or container, emulator, physical, hosted CI, packaged build. A VM, emulator or container result is never reported as a physical one.

## 1. What exists today

### 1.1 Test classes by module (counted on `97617b7`)

| Module | Test files | Notes |
| --- | --- | --- |
| `core` | 36 | Contracts, input mapping, playback state, `SeekHold`, arbiters |
| `library` | 35 | SQLite engine, pipeline, search, profiles, downloads planner, `LibraryDowngradeTest` (a newer database is refused) |
| `design` | 3 | Tokens, layout |
| `ui` | 96 | Compose JVM harness (`ui/src/jvmTest`, offscreen, software rendering); about 649 tests in total per [QUALITY-TOOLS.md](../../../engineering/QUALITY-TOOLS.md) |
| `sources/local`, `jellyfin`, `plex`, `smb`, `webdav` | 1, 9, 4, 3, 3 | Protocol fixtures; Jellyfin has live tests (below) |
| `metadata/trakt` | 1 | |
| `playback/mpv` | 8 | Real-engine tests skip without libmpv unless `REFLUX_REQUIRE_ENGINE_TESTS=true` |
| `desktop/engine` | 22 | Environment, offline, keyring (`SecretServiceStoreTest`, `SecretServiceLiveTest`) |
| `desktop/app` | 49 | 24 of them real-window tests (`-Preflux.windowTests=true`); gamepad, keys, platform |
| `android/app` | 11 JVM unit, 35 instrumented (`androidTest`) | Instrumented tests run with `am instrument` against the debug build |
| `tools/cli` | 1 | |
| `website` | scripts: `link-check.test.mjs`, `release-data.test.mjs`, `release-lib.test.mjs`, plus checks `check-dist`, `check-links`, `check-layout`, `check-a11y-basics`, `check-roadmap` | `npm test`, `npm run build` |
| `tools/ci` | `test_all_checks.py`, `test_dependency_audit.py`, `test_fetch_libmpv_sources.py`, `test_libmpv_cache_key.py`, `test_ui_test_shards.py` | The workflow's own invariants |

Measurement tests (only with `-Preflux.perf=true`): `SearchPerformanceTest`, `ScreenEntryPerformanceTest`, `IntegratedPlayerPerfTest`. Media matrix: `MediaMatrixOnDeviceTest` (Android), `MediaMatrixLiveTest`. Profile coverage by name: `ProfileIsolationTest`, `ProfileBoundaryTest`, `ProfileSecurityTest`, `ProfileMigrationTest`, `ProfilesTest`, `ProfileRulesTest`, `ProfilesUiTest`. Accessibility: `AccessibilityTest`, `DesktopAccessibilityTest`, `PlayerAccessibilityOnDeviceTest`. Offline: `OfflinePlannerTest`, `OfflineTest`, `DesktopOfflineTest`, `OfflineUiTest`, `DownloadsUiTest`, `OfflineWindowTest`, `OfflineOnDeviceTest`.

**Not found by name:** any test of updates, notifications, DLNA/UPnP, background monitoring, or an upgrade from a published 0.9.0-beta.3 database (the nearest are `LibraryDowngradeTest` and the schema migration through SQLDelight's seven `.sqm` files, exercised on open).

### 1.2 What runs where

| Environment | Kind | What runs there | Source |
| --- | --- | --- | --- |
| Hosted CI, `ubuntu-24.04` and `windows` | Hosted CI | Jobs in `.github/workflows/ci.yml`: `check` (per OS, 60 and 75 minute limits), `ui-tests` (sharded per OS), `ui-test-coverage` (every UI test once), `window-tests` (Linux, Xvfb, **fallback renderer**), `android` (unit tests, lint, platform API, minified release), `website` (audit, build, production checks, links, layout), `release-tools` (documentation links), `workflows` (lint), `secrets` (scan), `dependency-audit` (OSV), `all-checks` (the one required check) | [R] `.github/workflows/ci.yml` |
| Windows 11 development machine | Physical | Full `./gradlew check`, window tests, packaged builds | CLAUDE.md |
| Xiaomi Pad 7, Nothing Phone (2a), Fire TV Stick 4K Plus | Physical | Instrumented tests, walks, `am start -W`, `gfxinfo`; Pad 7 has a PIN rule | CLAUDE.md |
| Google TV AVD `Reflux_TV`; phone and tablet AVDs | **Emulator** | Android TV tests ("Verified on emulator"); phone or tablet when no device | CLAUDE.md |
| WSL2 Ubuntu 24.04; Docker containers (Ubuntu 22.04/24.04, Debian 12, Fedora 41, Arch) | **VM / containers** | Linux unit and engine tests, tarball, package lifecycle; **a container is never a desktop** | CLAUDE.md |
| `Reflux-QA-Ubuntu-26.04` (VirtualBox) | **VM** | Linux desktop walks; **Verified (Linux VM)** is Linux acceptance (DECISIONS.md, 2026-12-04) | CLAUDE.md |
| `Reflux-QA-CachyOS`, `Reflux-QA-Windows-11` | **VM** | A second Linux desktop; a Windows guest for installer and lifecycle (no guest control; offline snapshots) | CLAUDE.md (CachyOS); tracker, RC 1 Part 2 (Windows VM) |
| Jellyfin test server (container, `tools/ci/jellyfin-test-server.sh`) | Container server | `JellyfinLiveTest`, `JellyfinTwoAccountsLiveTest` (the latter only against a throwaway server whose administrator is named) | CONTRIBUTING.md |

**Code coverage** (Kover, on request only, `-Preflux.coverage=true`, no threshold; baseline of 2026-12-04, `935c4d4`): 81.0 percent of 15,393 lines and 62.3 percent branches over 13 modules, `ui` excluded (not finished in 90 minutes); `desktop/app` 34.1 percent (its window tests not run); `desktop/engine` 64.7 percent. [R] QUALITY-TOOLS.md.

## 2. Principles for V1.0

1. **A test must fail on unchanged code.** Each new regression test is shown failing for the stated reason against the code before the change (AGENTS.md); the issue record says how.
2. **Evidence kinds are not interchangeable.** The record of every V1.0 requirement lists: implemented in source, automated passed (names, command, counts, environment, CI run), VM/container, emulator, physical (device and build), integrated, packaged, released and accepted.
3. **A cached Gradle result is not a run**: `--rerun` and read the report. A skipped test is a skip with a reason; `REFLUX_REQUIRE_ENGINE_TESTS=true` makes a missing engine fail where green must mean "ran".
4. **Never weaken, skip or re-run a test to get green.** Intermittents are recorded run by run (section 7).
5. **Automation first, physical where only hardware settles it.** Acceptance is automated, simulated, emulator or VM evidence (CLAUDE.md); what automation cannot reach (a physical controller, a physical Google TV, a second network address, a store console) is recorded as a limitation, not claimed.
6. **Nothing is sent to the makers of Reflux, and no test depends on a Reflux server** (there is none). Tests that need a network use local fixtures or throwaway servers.
7. **Never drive the developer's desktop or devices while in use**; input automation goes through the guard in CLAUDE.md.

## 3. Strategy by layer

Format of each row: purpose; what to add for the new features; harness; environment; evidence kind; when it runs; exit condition.

### 3.1 Unit

- **Purpose:** the pure rules: parsing, models, planning, mapping, state machines.
- **Add:** rules of the new features written as pure code first: monitoring schedules and back-off, notification triggers and de-duplication, download queue and retry planner, update-check version comparison and channel rules, DLNA/UPnP description and browse parsing, Emby API shapes, profile scoping of every new setting.
- **Harness:** existing `core`, `library`, `sources/*` JVM tests (kotlin.test, file-backed SQLite as production).
- **Environment:** Windows development machine and hosted CI; Linux through CI and WSL2.
- **Evidence:** automated; hosted CI named by run.
- **When:** every push (the `check` job).
- **Exit:** every new rule has a test that fails on the unchanged code; `./gradlew check` green on Windows and Linux.

### 3.2 Integration

- **Purpose:** real components together: the pipeline over a real database; a source against a protocol fixture; engine plus library.
- **Add:** pipeline runs over a large and a multi-library fixture; Plex, Emby and DLNA source tests against recorded or local servers; downloads written to disk and resumed; an interrupted scan; credential store round trips (`SecretServiceStoreTest`/Windows).
- **Harness:** `library` and `desktop/engine` tests; `JellyfinLiveTest` pattern for live servers; server containers for Jellyfin (existing), Plex and Emby (**to be built**; see 5).
- **Environment:** development machine; hosted CI for fixtures; containers for servers.
- **Evidence:** automated; live tests record the server version.
- **When:** fixtures every push; live tests on demand and before release.
- **Exit:** each source type has a connect, browse, play-URL, error and offline test, and the fixtures run in CI without secrets.

### 3.3 UI

- **Purpose:** every screen and state under every layout and input.
- **Add:** a screen test per new surface (monitoring status, notifications settings, downloads management, updates, new source types, new profile settings) for phone, tablet, desktop and television layouts and controller, remote, pointer, touch, keyboard and screen reader; an entry per surface in [UI-COVERAGE-MAP.md](../../../engineering/UI-COVERAGE-MAP.md) (the map is regenerated by its script, and each zero checked by hand).
- **Harness:** the JVM UI harness (`ui/src/jvmTest`) and, for Android, instrumented tests; screenshots with `-Preflux.screenshots=<dir>` **looked at**, not only counted.
- **Environment:** development machine and hosted CI (Linux sharded, Windows sharded; each shard has a 75-minute limit and the shard list is `tools/ci/ui-test-shards.txt`).
- **Evidence:** automated (simulated input). Not a physical walk.
- **When:** every push that changes UI inputs; `ui-test-coverage` checks that every UI test runs once.
- **Exit:** the coverage map has no unexplained zero for a new surface; every new class is in a shard.

### 3.4 Regression

- **Purpose:** every fixed defect stays fixed.
- **Add:** a test named for the behaviour with the issue ID in the tracker entry, failing before the fix.
- **Harness:** whichever layer owns the cause.
- **Environment / evidence:** as that layer.
- **When:** every push.
- **Exit:** no tracker entry reaches Fixed without its test or a written reason there is none (AGENTS.md: "Code changed without its entry updated is incomplete work").

### 3.5 Physical Android: phone and tablet

- **Purpose:** what an emulator cannot show: touch, haptics, real decoders, thermal and memory behaviour, notification delivery, background limits, downloads on real storage, installation over the store build.
- **Add:** instrumented tests for monitoring and notifications (permission prompt, channel settings, delivery while backgrounded), downloads to the device, the update path, and the media matrix; `am start -W` cold start and `gfxinfo` frame pacing re-run for V1.0 with the same method as B-041.
- **Harness:** `am instrument` against the debug build (`dev.rsxdevelops.reflux.debug`) installed beside the store build, never over it; `tools/live/run-on-device.py`.
- **Environment:** Nothing Phone (2a), Xiaomi Pad 7 (USB; HyperOS refuses installs until accepted on the device; the debug build's PIN is never guessed).
- **Evidence:** physical device verified, naming device and build.
- **When:** at the start of Stage 2 (Beta 3 as it is, for the first numbers), at the end of each phase that changes Android, and whole in Stage 3; not in CI (no hosted device).
- **Sessions:** on the phone: start and connection, search, Home, details, episode lists, seasons, filtering, notifications, work in the background, downloads, layouts, playback. On the tablet: start and connection, adaptive layouts, Home, search, grids, filtering, details, seasons, playback, downloads, keyboard and mouse, split screen. What is checked in each: [PLATFORM-QUALIFICATION.md](PLATFORM-QUALIFICATION.md#the-physical-android-matrix). Neither device was attached on 2026-12-13.
- **Exit:** the feature's acceptance list passes on both devices, or the gap is recorded.

### 3.6 Android TV and Fire TV

- **Purpose:** remote and D-pad navigation, focus, overscan layout, 10-foot legibility, the television's own playback paths.
- **Add:** focus-order and back-behaviour tests per new surface under `television = true`; instrumented controller/remote navigation (`ControllerNavigationOnDeviceTest`); install and update on Fire OS; notifications and background work behave on a device with no phone-style notification shade.
- **Harness:** the JVM harness (television layout), instrumented tests, network adb.
- **Environment:** **Google TV AVD `Reflux_TV` (emulator; there is no physical Google TV; results are "Verified on emulator")**; Fire TV Stick 4K Plus (physical; address changes: ask).
- **Evidence:** emulator for Google TV, physical for Fire TV.
- **When:** Stage 3; the layout tests every push.
- **Exit:** every new surface reachable and leaveable with D-pad, OK and Back alone on both; the Google TV limit stated in the release notes.

### 3.7 Windows

- **Purpose:** the packaged build as users get it: installer, upgrade, uninstall, launcher, window and display behaviour, libmpv, keyring, startup time, shutdown.
- **Add:** startup measurement per the protocol in [PERFORMANCE-AND-INPUT-RESEARCH.md](../stage-1/PERFORMANCE-AND-INPUT-RESEARCH.md); update and upgrade tests (3.12); guarded input tests for the player keys (the held-key and focus-loss cases); resize frame-time script.
- **Harness:** window tests (`-Preflux.windowTests=true`), packaged-build scripts (`createDistributable`, `windowsLauncher`, Inno Setup), the Windows QA VM for installer lifecycle, `tools/qa/*`.
- **Environment:** development machine (physical); `Reflux-QA-Windows-11` VM (never called physical); hosted `windows` CI for the unit and UI shards.
- **Evidence:** physical for the development machine; VM for the guest; packaged build verified with artefact and hash.
- **When:** window tests locally before a release; the packaged checks at the end of the phase concerned and in Stage 3.
- **Exit:** install, run, upgrade over beta 3, uninstall and re-install leave no stray process or file (B-026's checks), and each recorded number meets the targets accepted for startup.

### 3.8 Linux

- **Purpose:** the tarball, `.deb`, `.rpm` and Arch package; the integrated renderer; keyring; Wayland through XWayland.
- **Add:** package lifecycle for each format on update; desktop tests of new features in the Ubuntu VM; keyring round trips with the new secrets (server credentials for Emby, tokens).
- **Harness:** `tools/qa/deb-lifecycle.sh`, `tools/ci/linux-check.sh`, `tools/ci/secret-service-check.sh`, the Docker `reflux-linux-check` image, VirtualBox VMs driven with `VBoxManage`.
- **Environment:** hosted `ubuntu-24.04` (headless; window tests use the **fallback** renderer and say nothing about the integrated one: look for `linux-mpv-gl-integrated` in the log in the VM); WSL2; containers for clean-distribution checks; Ubuntu QA VM for the desktop (**Verified (Linux VM)**); CachyOS VM; VM guests have no VA-API, so every play is software-decoded.
- **Evidence:** VM or container, never physical; B-159 and B-161 stay "not reproduced in the VM" unless hardware is used.
- **When:** CI every push; VM walks per phase concerned and in Stage 3.
- **Exit:** acceptance criteria pass in `Reflux-QA-Ubuntu-26.04`; each package format installs, updates, removes cleanly in its container and a desktop VM.

### 3.9 Playback compatibility (the media matrix)

- **Purpose:** a file or stream plays, or is explained, on each engine and platform.
- **Add:** extend the matrix beyond the current one with: the formats the new sources deliver (DLNA container and codec variety, Emby transcode and direct), subtitles (text, image, forced, styled), audio (surround, passthrough, lossless), HDR and Dolby Vision, high frame rate, interlaced and odd aspect ratios, very long and broken files, and network faults (stall, 401, 5xx, a lost server mid-play).
- **Harness:** `MediaMatrixOnDeviceTest` (Android, Media3), `MediaMatrixLiveTest`, `tools/qa/make-sync-media.sh` (generated sync media), `PLAYBACK-SYNC-INVESTIGATION.md`'s method; a generated corpus with `ffmpeg` committed as scripts, never as large binaries.
- **Environment:** development machine (libmpv), phone, tablet, Fire TV (Media3), emulator, Linux VM.
- **Evidence:** automated plus physical for decoders; a result names the codec path (hardware or software).
- **When:** at the end of the phase concerned and in Stage 3; a reduced matrix in CI where engine tests can run.
- **Exit:** every cell of the agreed matrix is Pass, Pass with explanation, or recorded as not supported with the message the person sees.

### 3.10 Background monitoring and notifications

- **Purpose:** Reflux notices library changes or new items without being open, does not drain the battery, and does not notify when it should not. (Local-first: no Reflux server, so these run on the device.)
- **Add:** a scheduler model tested with a manual clock (periods, back-off, battery and network conditions); a no-op when the source is unreachable; de-duplication and quiet-hours rules; profile scoping (a notification never leaks another profile's titles); permission-denied path; Android WorkManager behaviour; desktop behaviour while minimised or closed (B-026: a process left after close is a defect unless a visible background mode exists).
- **Harness:** pure tests in `core`/`library`; Android instrumented tests with `adb shell cmd jobscheduler` / `dumpsys` observations (**to be built**); Windows packaged-build process checks.
- **Environment:** physical phone and tablet for delivery and doze; emulator for the rest.
- **Evidence:** physical for delivery; automated for rules.
- **When:** rules every push; delivery per phase concerned and in Stage 3.
- **Exit:** schedule and conditions covered; no wake-ups in an idle hour above a budget accepted by the developer (to be set from a measurement, not assumed).

### 3.11 Downloads (offline)

- **Purpose:** copies are made, kept, resumed, listed, removed and never touch the user's files.
- **Add:** queue ordering, pause, resume after a network change or restart, disk-full, source gone, expired token, large file (above 4 GB), storage location rules, per-profile ownership, cleanup on profile deletion.
- **Harness:** `OfflinePlannerTest`, `OfflineTest`, `DesktopOfflineTest`, `OfflineUiTest`, `DownloadsUiTest`, `OfflineWindowTest`, `OfflineOnDeviceTest`, an HTTP server fixture that cuts connections and honours ranges.
- **Environment:** development machine, hosted CI, phone and tablet.
- **Evidence:** automated; physical for storage.
- **When:** every push; on-device per phase concerned and in Stage 3.
- **Exit:** a killed download resumes from its byte offset in a test; no partial file is ever shown as complete.

### 3.12 Updates and upgrade paths from 0.9.0-beta.3

- **Purpose:** a person with beta 3 installs the new build and loses nothing; updates never run without consent; a downgrade is refused safely.
- **Add:** an **upgrade fixture set**: a real beta 3 data folder per platform (library database, profiles, sealed connections, settings, artwork cache, downloads) captured from a beta 3 install; tests that open it with the new build and check: schema migrated, profile adoption, connections still sign in (B-171's keyring cases), watch state kept, settings kept, nothing written before the version check (`LibraryDowngradeTest` is the model for the refusal). The Windows installer and the Linux package upgraded in place from the published beta 3 artefact; Android updated over the beta 3 store build (instrumented, with the debug build installed beside it).
- **Harness:** `library` migration tests; installer lifecycle scripts; `deb-lifecycle.sh`; package containers; Windows VM snapshots (offline).
- **Environment:** development machine, VMs, containers, physical Android.
- **Evidence:** packaged build verified (artefact, hash, what was exercised).
- **When:** at the end of the phase concerned and in Stage 3 and whenever the schema changes.
- **Exit:** the fixture opens on every platform; a newer-library database is refused untouched; the upgrade needs no manual step.
- **Note:** the beta 3 tag is `v0.9.0-beta.3` on `7113a04` (versionCode 90033); the fixtures are made from that artefact, not from the current tree.

### 3.13 Profile isolation

- **Purpose:** nothing a profile does leaks to another: watch state, favourites, Home layout, subtitle style, settings, downloads, notifications, PINs, credentials.
- **Add:** for every new per-profile feature, a test in the `ProfileIsolationTest` / `ProfileBoundaryTest` style: a second profile sees none of it; deleting a profile removes it; PIN lock hides it; a shared source stays shared.
- **Harness:** the existing profile suites (7 classes by name).
- **Environment / evidence:** automated, hosted CI.
- **When:** every push.
- **Exit:** a checklist of every persisted key is classified shared or per-profile, with a test per per-profile key.

### 3.14 Security

- **Purpose:** secrets stay sealed, nothing is sent out, inputs are not trusted.
- **Add:** no secret in the database or logs (`ProfileSecurityTest`'s style) for every new credential; TLS and certificate behaviour for self-signed servers; SSRF-like and path-traversal checks on DLNA/UPnP descriptions and downloaded file names; the update channel's integrity (signature or hash check, no downgrade, no automatic install); permission scoping on Android; log redaction in the support report; Trakt and server tokens in the keyring on each platform; the dependency audit (OSV, `tools/ci/dependency_audit.py`) and secret scan already in CI.
- **Harness:** unit tests, `secrets` and `dependency-audit` jobs, `SecretServiceStoreTest`/`SecretServiceLiveTest`, a review checklist per release.
- **Environment:** CI, VMs (keyring), device (Keystore).
- **Evidence:** automated; reviewed.
- **When:** every push for the automated part.
- **Exit:** no high or critical advisory without a recorded disposition; no secret in any artefact.

### 3.15 Performance

- **Purpose:** thresholds that fail a build: startup, resize frame times, screen entry on a large library, scan and metadata time, memory growth, background cost.
- **Add:** the startup protocol and resize measurements of [PERFORMANCE-AND-INPUT-RESEARCH.md](../stage-1/PERFORMANCE-AND-INPUT-RESEARCH.md) as repeatable scripts; a regression threshold (B-041 set none: "regression thresholds are not set"); memory over a long session; Android frame pacing re-run; Macrobenchmark was recommended for Android and not adopted.
- **Harness:** `SearchPerformanceTest`, `ScreenEntryPerformanceTest`, `IntegratedPlayerPerfTest` (only with `-Preflux.perf=true`), `StartupTrace`, `am start -W`, `dumpsys gfxinfo`, JFR, WPR.
- **Environment:** the physical development machine and devices; **not hosted CI** for timing (its variance is large: B-162 shows one shard's UI step moving between 49.9 and 64.2 minutes on the same classes).
- **Evidence:** physical measurement with the machine record; JVM harness numbers are comparisons, not frame times.
- **When:** at the end of the phase concerned and in Stage 3, and when a change touches a measured path.
- **Exit:** accepted thresholds met on the reference machine, and no regression above the agreed percentage against the recorded baseline.

### 3.16 Accessibility

- **Purpose:** screen readers, text size, contrast, reduced motion, keyboard-only, focus visibility.
- **Add:** descriptions, states, actions and headings for every new surface (`AccessibilityTest` style); large-text layouts (`KeyboardLargeTextTest`'s style); high-contrast roles; TalkBack on a physical device driven by injected touch gestures, never activating items of the developer's own library; desktop screen reader via the existing `DesktopAccessibility` bridge.
- **Harness:** the JVM harness, `PlayerAccessibilityOnDeviceTest`, `DesktopAccessibilityTest`, website `check-a11y-basics`.
- **Environment:** development machine, physical Pad 7 and phone.
- **Evidence:** automated; physical TalkBack for the walk.
- **When:** automated every push; TalkBack per phase concerned and in Stage 3.
- **Exit:** every new control has a name, role and state; the walk is recorded, or its limit is.

### 3.17 Installation and uninstallation

- **Purpose:** every package installs, runs, upgrades and removes cleanly.
- **Add:** per-format lifecycle tests for the new version including the update-over-beta-3 path (3.12) and the new data (downloads, background mode): uninstall leaves the user's media and, by choice, the data folder, and no process; Windows Inno Setup (silent and interactive), zip, Linux tarball, `.deb`, `.rpm`, Arch package, Android install and update on each device, Fire TV sideload and Amazon route.
- **Harness:** `tools/qa/deb-lifecycle.sh`, `tools/qa/rc-1-part-8-desktop`, package containers, VM snapshots.
- **Environment:** containers (clean-distribution), VMs (desktop), physical Android.
- **Evidence:** packaged build verified; VM and container labelled.
- **When:** Stage 3.
- **Exit:** B-026's process checks and the package-specific checks pass on each format.

### 3.18 Website production validation

- **Purpose:** the static site (React 19 and Vite, Vercel) is correct, accessible and consistent with the release data.
- **Add:** checks for every new page or claim of the redesign; release-data checks tie the download table to real artefacts and hashes; link checks over the roadmap and docs.
- **Harness:** `npm test`, `npm run build`, `npm run check-dist`, `npm run check-links`, `node scripts/check-layout.mjs --screenshots` (screenshots in `website/test-results/layout/`, to be looked at), `check-a11y-basics`, `check-roadmap`; `python -I tools/docs/check_links.py` for documents.
- **Environment:** CI `website` job and `release-tools`; local.
- **Evidence:** automated; production check after deployment (a deployment is the developer's decision; nothing is deployed from here).
- **When:** every push for the build checks; after a deployment, a production check of the live URL.
- **Exit:** the `website` job green; the deployed site matches `dist`; no broken link.

### 3.19 Search

- **Purpose:** the right result first, at once, for every profile.
- **Add:** a fixed list of at least fifty queries with their expected first results (titles, beginnings, one wrong letter, surnames, original titles, years, genres, lengths, accents, other scripts); the idle page with credits and during a scan; each suggestion's count against its result; no request outside while the choice is off.
- **Harness:** library tests on a generated library with credits; the interface harness for focus, the fixed field and Back; `SearchPerformanceTest` extended.
- **Environment:** JVM in CI; the Nothing Phone (2a) for the first measurement and the result.
- **Evidence:** automated; physical for the time on a phone.
- **When:** every commit; the phone in phases 1, 2 and 3.
- **Exit:** the list passes; opening Search waits for nothing.

### 3.20 Home and details pages

- **Purpose:** Home is sensible, steady and still there on return; a page answers what can be watched.
- **Add:** each row against its rule; the same day gives the same Home; the first frame after a return; a hundred random changes without a double or lost work; a thousand commits with one read at a time; a change of profile; works of the same date; a show with twenty seasons; the row of similar works against true reasons; portraits of three shapes.
- **Harness:** library tests for rules; the interface harness with a set clock for frames, place and focus; renders by form factor.
- **Environment:** JVM in CI; both Android devices; Fire TV Stick for focus.
- **Evidence:** automated; physical for feel and frame times.
- **When:** every commit; devices at the end of phases 1 and 3.
- **Exit:** HOME and DETAIL criteria.

### 3.21 Start on Android

- **Purpose:** a number for each step of the start, and proof that nothing got slower.
- **Add:** a point at which the application reports its content as shown; a strict-mode run that fails on database or key access on the main thread; sources that hang, refuse, or answer at the second try.
- **Harness:** `adb` start and trace runs, at least ten each; library and interface tests with false sources and a set clock.
- **Environment:** Nothing Phone (2a) and Xiaomi Pad 7, cold, warm, offline, after waking. An emulator's times are not recorded as a device's.
- **Evidence:** physical, with median and 90th percentile.
- **When:** before any change (phase 0), after phase 1, in every later session.
- **Exit:** PERF-04 and PERF-05.

### 3.22 Automatic downloads

- **Purpose:** the next episodes are there, and nothing is fetched or deleted that nobody asked for.
- **Add:** the rule with a set clock; metered, low battery, limit, full storage; a thousand random watch states against deletion; two profiles with one copy; a changed origin.
- **Harness:** `OfflinePlannerTest` extended; a false device state; instrumented tests for the system's conditions.
- **Environment:** JVM in CI; the phone with Wi-Fi and mobile data.
- **Evidence:** automated; physical for the system's conditions.
- **When:** phase 4 and Stage 3.
- **Exit:** DOWN-08 to DOWN-12.

### 3.23 Movement and loading signs

- **Purpose:** movement explains and never delays; one thing that happens has one sign.
- **Add:** each relation between pages against the table; a key during a transition; reduced motion; the seven loading states with at most one moving sign; frame times.
- **Harness:** `PageMotionTest` extended, the frame harness, `gfxinfo` on devices.
- **Environment:** JVM in CI; Fire TV Stick, phone, Windows.
- **Evidence:** automated; physical for frame times and feel.
- **When:** phase 2, then with every page.
- **Exit:** UX-14, UX-23, UX-24.

## 4. Fixtures

| Fixture | State today | To build | Notes |
| --- | --- | --- | --- |
| Large library | Exists: B-006's, 1,000 films and 200 shows of 50 episodes (11,000 files, ordinary release names) scanned through the real pipeline | Larger tier (for example 50,000 items) for the V1.0 scale decision; a fixture with long names, non-Latin titles, duplicates | Generated by script, never committed as media |
| Multi-library Jellyfin | Jellyfin container exists (`jellyfin-test-server.sh`; `JellyfinLiveTest`, `JellyfinTwoAccountsLiveTest`) | A seeded server with several libraries, collections, users and a library the user cannot see | Needs generated media; version pinned and recorded (B-041 used 12.4.0) |
| Plex server | Not found: the source has tests (4 files) but no live harness | A server in a container or recorded responses for the pinned API | A Plex server needs an account and a claim; recording is the likely route (**research required**, in the sources research) |
| Emby server | Not found | A container server and a seeded library, or recorded responses | Licence terms of the server image to be checked before use |
| DLNA/UPnP server | Not found | A local server (for example MiniDLNA or a small test server) in a container, with SSDP on a bridge network | Multicast does not cross a default Docker network: needs host or macvlan networking; a VM may be simpler |
| SMB and WebDAV | Tests with fixtures (`sources/smb` 3, `sources/webdav` 3) | A container of each for the live case | |
| Upgrade databases | None: `LibraryDowngradeTest` makes its own newer database | A captured beta 3 data folder per platform (from the published artefact), one empty, one populated with profiles and connections | Real data is the developer's; fixtures must be synthetic or scrubbed, with no real credentials or paths |
| Media corpus | Generated sync media (`make-sync-media.sh`), the matrix's files | A corpus script for the matrix of 3.9 | `ffmpeg`, deterministic seeds; sizes small |
| Throwaway profiles with PINs | Test code | Same, in the packaged build for walks | PINs of the developer's devices are never written to files |

## 5. Hosted CI capacity and what it implies

- **B-079** (2026-11-22): the Linux job exceeded its 60-minute limit. Measured then: `:ui:jvmTest` 54.7 minutes on Linux against 25.2 on Windows (the same 542 tests, uniformly 1.7 times slower; software rendering on about one core of four). The remedy was to measure and shorten, not to raise the limit; UI tests are now sharded, and the window tests have a job of their own.
- **B-162** (2026-12-09): a stalled package mirror lost Linux jobs (steps of 64 and 75 minutes); plugin resolution failed three jobs; a push re-ran every test because `rc-1` wrote no cache. Changes: every push writes its branch's Gradle cache; the package step is limited to 10 minutes; shard weights rebalanced. A documentation-only push now finishes in about 7 minutes; a push that changes UI inputs runs about 66 minutes end to end. Linux shard 1's UI step moved from 49.9 to 64.2 minutes on the same classes: variance.
- **Consequences for V1.0:**
  1. Every new UI test adds to a shard that is near its limit (a shard's step reached 68 of 75 minutes). New classes must be assigned to shards in `tools/ci/ui-test-shards.txt` (`test_ui_test_shards.py` checks that every UI test is in one) and the shard weights re-measured. Adding shards is cheaper than raising limits.
  2. Heavy work (large-library scans, resize measurements, media matrix, package lifecycle, VM and device runs) does **not** run in hosted CI. CI holds the fast, deterministic layer; the rest is a local or VM run recorded in [VERIFICATION.md](../../../verification/VERIFICATION.md), each with its environment kind.
  3. Timing assertions are never made on hosted runners.
  4. A network-dependent step (package mirror, plugin portal, Maven Central 429) is not retried automatically, because a retry hides which one failed; a failed run is read with `tools/ci/failures.sh <run-id>`.
  5. Hosted Linux window tests use the **fallback** renderer: they are no evidence for the integrated one.
  6. No hosted macOS, no hosted device, no hosted Fire TV or Google TV: those layers are local.

## 6. Environments summary: what each can and cannot show

| Claim | Can be shown by | Cannot be shown by |
| --- | --- | --- |
| Rules and parsing | Unit tests, CI | |
| Screen states and focus | JVM harness | Frame times, real touch |
| Window behaviour, input, resize placement | Window tests on the development machine; Ubuntu VM | CI's fallback renderer for the integrated one |
| Android decoding, touch, haptics, notifications, doze | Physical phone and tablet | Emulator |
| Google TV behaviour | Emulator (labelled) | Any physical Google TV (none) |
| Fire TV | Physical Fire TV Stick | Emulator |
| Linux desktop | `Reflux-QA-Ubuntu-26.04` (Verified (Linux VM)) | A container; a VM for hardware decoding (B-159, B-161) |
| Controller identity and mapping | Fixtures; the GameSir and Xbox pads | 8BitDo and DualSense (no device): blocked, carried as limitations |
| Installer, uninstaller | Windows VM; development machine | A container |
| Store consoles | The developer | Everything else |

## 7. Known intermittents and flaky-test policy

- **Known intermittents** (CLAUDE.md; not to be "fixed" by weakening the test): `PointerTest.controlsLeaveWhilePlayingAndReturnWithThePointer` and `AccessibilityTest.withoutAScreenReaderTheyStillGo` (B-044: the player's chrome mixes the test clock and the wall clock). `AboutWindowTest` was a stale test, fixed in Phase 3 (B-045).
- **Policy:** a failing test is read, not re-run into green. A re-run is allowed to **diagnose**, and every run, pass and fail, is recorded (the issue entry and VERIFICATION.md). A test that fails intermittently gets a tracker entry with the failure's cause or the statement that it is not established. A real fix removes the clock or race; `@Ignore`, a longer timeout or a retry loop does not. B-163 and B-121 are the examples: a test that left its screen before its saves ran was fixed in the test's waiting; a window test that cannot minimise on the developer's present displays is recorded as an environment limit, with the same test failing on an older commit.
- **Quarantine:** none. A skipped test is reported as skipped with its reason, never as passed.
- **New V1.0 tests** must not use real time, real network or the developer's media; time is injected (the harness's `UiClock`, a manual clock in `KeyRepeats`-style classes).

## 8. Order of work

1. Fixtures and harnesses with no feature dependency: the beta 3 upgrade set, the large and multi-library fixtures, the Plex, Emby and DLNA fixtures, the media corpus script.
2. Tests written with each feature: the rules first (3.1), then integration (3.2) and UI (3.3), shard assignment (section 5).
3. Performance baselines (3.15) before the features that could regress them, so a regression has a reference.
4. Physical, VM and package layers at the end of the phase concerned and in Stage 3: 3.5 to 3.9, 3.12, 3.16, 3.17.
5. Website validation (3.18) after the website redesign, and again after any deployment.

## 9. Open items and unknowns

- Plex and Emby live servers, and a DLNA server on a bridge network: not found and need research ([sources research](../stage-1/SOURCES-AND-DISTRIBUTION-RESEARCH.md)).
- Whether the shard layout fits the V1.0 test volume without a third Windows shard: unknown until the new tests exist.
- A Macrobenchmark module for Android: recommended in B-041, not adopted; a decision for the developer.
- Physical 8BitDo, DualSense, a physical Google TV and a physical Linux machine are not available; the exit conditions above record the limits instead.
- A coverage threshold: none exists (QUALITY-TOOLS.md states a number is a baseline, not a gate); whether to set one for new code is the developer's decision.

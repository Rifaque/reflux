# Reflux Verification Log

What was run, on what, and with what result. This is history, not plan: the current product status and plan are [ROADMAP.md](../ROADMAP.md#where-reflux-is) and each release's page under [roadmap/](../ROADMAP.md#status-words); what a release still needs is [RELEASE.md](../release/RELEASE.md). Sections written before 2026-11-21 name milestones (M0 to M13) of a plan that is now archived ([BETA-1.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-1.md#milestones), historical only).

> A path such as `history/BETA-2.md` in an older entry is the name a page had then. Those pages are in Git: [closed versions](../release/BETA.md#closed-versions).

Rules for adding to it:

- One section per milestone or validation cycle, dated, on the tree it names.
- Say what ran (command, device, server, by hand or automated) and the result, including what was **not** verified and why.
- A result from an emulator, a container, or a fixture is never recorded as a physical-device, live-service, or real-hardware result.
- Linux desktop acceptance takes place in the Ubuntu QA VM (DECISIONS.md, 2026-12-04, "RC 1 Part 1: how it is accepted"): a pass there is recorded as **Verified (Linux VM)** and closes an issue's Linux acceptance; it is never called physical, and a container result never stands for it.
- Do not edit an old section to make it current; add a new one. Test counts in old sections are counts at that time.
- Milestone labels are those of the day a section was written. Before 2026-11-02, "M2" means release engineering (now M6) and "M3" real-world validation (now M7); the archived [ROADMAP-M0-M13.md, "Earlier numbering"](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-1.md#earlier-numbering) maps every one.

- Sections before Beta 2 (2026-10-08 to 2026-11-17: M0 to M11, Beta 1) are in [history/verification/VERIFICATION-ALPHA-TO-BETA-1.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/history/verification/VERIFICATION-ALPHA-TO-BETA-1.md), with their names unchanged.

## Phase 1 (Beta 2): reliability, security, playback, source integrity, observability (2026-11-18 to 19)

On `main` at `540147c` with the Phase 1 changes uncommitted (DECISIONS.md, 2026-11-18, "Beta 2, Phase 1"; plan: history/phases/PHASE-1-PLAN.md). Machines: Windows 11 Home 26300, 20 threads, 32 GB (this machine); Xiaomi Pad 7 (2410CRP4CI, Android 16) and Nothing Phone 2a (A142, Android 16), physical, over adb; Fire TV Stick 4K Plus (AFTMA08C15), physical, over adb on the network; the Google TV emulator (`Reflux_TV`, sdk_google_atv64, Android 16); WSL2 Ubuntu 24.04 (a VM, not a Linux desktop); Docker Desktop 29.9.3 containers (Ubuntu 22.04 and 24.04, Debian 12, Fedora 41). No physical Linux machine, no live Jellyfin server with two addresses. Android runs are debug builds (`dev.rsxdevelops.reflux.debug`) beside the store install, which was not touched.

**B-018, profile deletion.** Confirmed in the code first: `ProfilesScreen` → `AppState.deleteProfile` → `Library.deleteProfile` had no PIN check, and accounts and downloads went before the library was asked. `./gradlew :library:jvmTest --tests ProfilesTest --tests SubtitleMemoryTest`: 18 + 7 passed (6 new: no PIN, a PIN without a key, wrong, empty, another profile's PIN, a PIN just accepted for another profile, five wrong to delete then a wait that also blocks opening and survives reopening the library, waits from opening blocking deletion, only the target's rows go while Main's PIN, account, history, favourite, collection, and setting stay, accounts still first, the last profile kept). `:ui:jvmTest --tests ProfilesUiTest --tests ProfileBoundaryTest`: 13 + 3 passed (3 new: the screen asks for the PIN after Delete and a wrong one deletes nothing; a profile without a PIN as before; the app state reads the PIN fresh rather than trusting a stale page).

**B-001, Android frozen frame.** Cause found in `MainActivity.VideoLayer`: the engine was attached only in the `AndroidView` factory; `AppState.play` releases the old engine and makes the new one back to back, and with no frame between them the view was kept and the new engine never attached (sound and clock running, no picture; the surface still holding the old frame). New `SurfaceHandoverOnDeviceTest` (red and blue generated films, colour read off the surface with `PixelCopy`), five cases: from the mini-player to another film; close then play at once, and reopen; a film played to its end then another; stop then another; five changes in a row. **On the old `MainActivity` (Pad 7): 4 passed, the mini-player case failed** (the new film played, its picture never reached the surface). With the fix: Pad 7 5/5, Phone 2a 5/5, Fire TV Stick 4K Plus 4/4 + 1 skipped (no mini-player on a television), Google TV emulator 4/4 + 1 skipped. Unchanged and passing: `SurfaceContinuityOnDeviceTest` 2/2 (Pad 7, Phone 2a, Fire TV, emulator); `PlayerAccessibilityOnDeviceTest` 1/1 (Pad 7, Phone 2a); `ActivityRecreationOnDeviceTest` 1/1 (all four); `TelevisionOnDeviceTest` 2/2 (Fire TV, emulator); `PlaybackOnDeviceTest` 4 passed and 2 skipped by assumption (no Jellyfin URL given; the resource manager lists no decoder) on both handhelds. The Pad 7's HyperOS refused USB installs (`INSTALL_FAILED_USER_RESTRICTED`) until the owner accepted them on the device.

**B-031, Linux libmpv.** `mpv/client.h` (read 2026-11-18): "The LC_NUMERIC locale category must be set to "C"", and `mpv_create()` returns NULL otherwise. Probe (JNA, WSL2, libmpv 0.37.0-1ubuntu4): under `LANG=de_DE.UTF-8` the JVM has `LC_NUMERIC=de_DE.UTF-8` before `main`, libmpv prints "Non-C locale detected" and `mpv_create` is NULL; `setlocale(LC_NUMERIC, "C")` alone makes it work with `LC_CTYPE` still `de_DE.UTF-8`; an AWT window with input focus on Xvfb did not set it back (no real input method was available, so it is re-checked before every engine anyway). **Before and after, the same tests in WSL under `de_DE.UTF-8`:** HEAD (`git archive`) `:playback:mpv:test --tests MpvEngineTest`: 22 of 24 failed. The working tree: `MpvEngineTest` 24/24 and `NumericLocaleTest` 3 + 1 skipped (Windows only), with 50 engines made and destroyed and a real file played at speed 1.5 (a number the engine parses from text). Windows: `:playback:mpv:test` all passed (24 engine; 4 locale, 1 skipped as Linux-only; 25 capabilities; 3 decode probe; 1 fixture); `:desktop:engine:test --tests DiagnosticLogTest` 3/3 (a repeat written once and counted, causes told apart, repeats redacted). **Not verified:** a physical Linux desktop (owner check: the tarball with `LANG=de_DE.UTF-8`, a local file and a Jellyfin stream played).

**B-026, Windows process.** Packaged `Reflux.exe` (`createDistributable`), scratch `REFLUX_HOME`, closed by WM_CLOSE to the application's window. Found: a packaged Reflux is two processes, the launcher (5 threads) and the application (about 100 threads) as its child, which is what Task Manager shows as two Reflux entries while it runs. 19 rounds (5 + 7 of the working tree, 7 of HEAD): the application exited 0.70 to 0.82 s after close, the launcher within 10 ms of it with code 0, nothing left in any round. Not reproduced: a process left after closing. Not tested: closing during playback, a hung engine (the 5 s release patience). **Procedure for a tester who sees one after closing:** in PowerShell, `Get-CimInstance Win32_Process | ? ExecutablePath -like '*Reflux*' | select ProcessId,ParentProcessId,ThreadCount,CreationDate,CommandLine`, then a support report from a fresh start, both sent with whether something was playing when it was closed. My first script closed the launcher, which has no window; those rounds are not counted.

**B-003, several Jellyfin addresses.** `:core:jvmTest --tests EndpointSelectorTest` 4/4 (rank, order, sticky, fail-over, a minute's recheck, unknown addresses). `:sources:jellyfin:jvmTest` all passed: 63 existing and 7 new in `JellyfinEndpointsTest` (a second address added, not swapped, home first either way, one identity; another server or user never combined; an old connection reads back byte for byte; home, then Tailscale while home is away, streams included and requests not waiting for home, then home again a minute on; an HTTP error not failed over; one address removed, never the last; a kept token never ended at another address). `:desktop:engine:test --tests JellyfinEndpointsLibraryTest` 4/4 through the real library and connections (one source and one copy of each film with both addresses; the first session ended, one left; both addresses known; away and back across a restart; one address removed with the library untouched; another profile's account untouched). **Not verified:** a live server at two real addresses (owner check: add the server at its LAN address and again at its Tailscale address in one profile; Sources shows one card with both; with the LAN unreachable it plays; with the LAN back, the next check returns to it).

**B-033, unavailable favourites.** `:library:jvmTest --tests UnavailableFavoritesTest` 2/2 (the favourite stays, is unavailable, is removed without the source, does not return when the source does, another profile's untouched; one that is kept comes back playable). `:ui:jvmTest --tests ScreensTest` 23/23 (1 new: the page says it is a favourite and removes it).

**B-024, resolution and HDR.** `:core:jvmTest --tests VersionNamesTest` 3/3; `:ui:jvmTest --tests FormattingTest` 11/11 (1 new). `JellyfinSourceTest`'s expectation that "Heat 4K" and "Heat 1080p" are editions was changed to none: it asserted the defect.

**B-005, the scanning sign.** New `ActivityIndicatorLayoutTest` 4/4, the sign's bounds against every heading and text field: phone (412 x 915) Home, Movies with a very long source name, Search; tablet (1200 x 800), desktop (1440 x 900), and small window (960 x 640) with Home, Search, and a long name kept within 260 dp; television. Its first run found the dot over the phone's Search field (x 372 to 396 against the field's 68 to 388, the rows overlapping); it now steps aside there as the profile entry does.

**B-006, search and listings.** Fixture `SearchPerformanceTest` (`-Preflux.perf=true`): 1,000 films and 200 shows of 50 episodes from stub files, 11,000 playables, scanned for real, no metadata provider; JVM on this machine, warm, 25 runs each.

| Query | Before median / p95 | After median / p95 |
| --- | --- | --- |
| Title, a prefix ("silent") | 236 / 253 ms | 13 / 19 ms |
| Title, two words | 226 / 232 ms | 16 / 20 ms |
| Title, a miss | 157 / 163 ms | 1 / 2 ms |
| Title, an episode's show | 225 / 236 ms | 27 / 36 ms |
| Smart, structured ("movies from the 90s") | 170 / 177 ms | 99 / 107 ms |
| Smart, falls back to title | 232 / 239 ms | 17 / 23 ms |

Where the time went before: resolving metadata for every item (about 103 ms: 44 freshly compiled 500-parameter lookups, even with no metadata at all) and reading every row (about 47 ms), on every keystroke and every library revision; then availability for the whole library to show 50 hits. `SearchFreshnessTest` 3/3 (a new file, a description, a removed file, a removed source, a profile switch, a source added later: each in the very next search). Not measured: Trakt lookups (bounded by Trakt's 500 requests per 5 minutes, which is the metadata speed of a new library), artwork decoding, the fixture on an Android device.

**Statistics foundation.** `:core:jvmTest --tests "dev.reflux.core.telemetry.*"` 5 + 1 passed: off by default, nothing recorded or sent; the build's transport sends nothing even with a yes, and makes Settings offer nothing; a yes sends one batch and a no stops and forgets; a refused or offline batch is dropped once and the queue is bounded; buckets, and a version that cannot be free text; every field of every event is an enum or the build's context. Nothing in the app records or sends an event.

**Workstream 12, Linux libmpv.** mpv 0.42.0's `meson.build` read (2026-11-18): `x11` requires `gpl`; `x11_common.c` and `vo_x11.c` are GPL-only; `gl-x11`, `egl-x11`, `vdpau`, `vaapi-x11` require `x11`. No libmpv was bundled (DECISIONS.md). `:desktop:app:test --tests LinuxPlaybackSetupTest` 2/2. The packaged tarball, built in WSL from the working tree (92,000,114 bytes; not a release artifact), in clean containers under `de_DE.UTF-8`: with no libmpv it starts; with exactly the package the hint names, its engine starts (the hardware-decoding probe ran) and its log notes the numeric locale. Ubuntu 22.04 (glibc 2.35, `libmpv1`, client API 1.109), Ubuntu 24.04 (glibc 2.39, `libmpv2`), Debian 12 (glibc 2.36, `libmpv2`), Fedora 41 (glibc 2.40, `mpv-libs`). Playback through the developer CLI, with a JRE in the container (the tarball's runtime has no `java` launcher): on Ubuntu 22.04 and 24.04 the clip was probed (720p, H.264), played to its end (exit 0), and decoding and audio output reported, with no locale or initialisation problem in any log. Not run: a desktop session with a real display and sound; Arch; openSUSE.

**Baselines (WS11).** Desktop, packaged, empty library, 7 runs each, HEAD from a detached worktree (removed afterwards) against the working tree: start to window median 2.7 s and 2.6 s (5.0 to 5.2 s on each first, cold run; then 2.2 to 2.7 s); working set at 6 s median 492 MB and 500 MB; close to both processes gone 0.71 to 0.80 s and 0.71 to 0.82 s. Android release cold start (`am start -W -S` of the installed store build, whose app code is identical to `v0.9.0-beta.1` and HEAD; 7 runs): Phone 2a median 347 ms, p95 1,283 ms (one outlier; the others 313 to 412 ms); Pad 7 median 302 ms, p95 397 ms; Google TV emulator (an older `0.9.0-alpha.2` under the store ID) median 238 ms, p95 419 ms; Fire TV Stick 4K Plus (reconnected at its new address) median 480 ms, p95 517 ms (6 of 7 runs reported a time). **Not measured:** an Android release build of the Phase 1 code (none can be installed beside the store's without replacing it), Linux on hardware, scrolling frame times, Android memory and CPU, Macrobenchmark (recommended for M12, at its cost: a module, an AndroidX dependency, a benchmark build type).

**Full check:** `./gradlew check --continue` on this Windows machine, the working tree as described: BUILD SUCCESSFUL in 12 min 59 s. 1,496 tests from the result files: 0 failures, 0 errors, 24 skipped (the existing assumptions: live servers not given, Linux-only and Windows-only cases, the performance fixture without `-Preflux.perf`). Per module: android 56, core 377, design 43, desktop app 56 (13 skipped), desktop engine 51 (6), library 256 (1), Trakt 23, mpv 57 (1), Jellyfin 70, local 6, Plex 23, SMB 10 (2), WebDAV 20, ui 448 (1). Hosted CI has not run: nothing is pushed.

**Closeout (2026-11-19):** history/phases/PHASE-1-PLAN.md, "Stage F: closeout", reconciles each workstream with this evidence; Phase 1 is closed as implemented with the checks named there outstanding.

## Open-source transition: GPL-3.0-or-later (2026-11-19)

On the branch `open-source-gpl`, made from `main` at `540147c` with the Phase 1 work uncommitted in the tree (it came along unchanged). DECISIONS.md, 2026-11-19. Nothing committed, pushed, tagged, released, or entered in a store console.

- **License text:** `LICENSE` downloaded from https://www.gnu.org/licenses/gpl-3.0.txt with `curl` (the first attempt was reset by the network; the retry succeeded), 35,149 bytes, SHA-256 `3972dc9744f6499f0f9b2dbf76696f2ae7ad8af9b23dde66d6af86c9dfb36986`, the published digest of gnu.org's text; copied unmodified (LF, pinned by `.gitattributes`). `NOTICE` added.
- **Rights audit:** `git log` over 253 commits (2026-10-08 to now): authors Rifaque (two addresses) and Claude (22 commits); co-author trailers all Claude models; no merges, no pull requests. Files carrying another holder's notice: the Gradle wrapper (Apache-2.0), `design/brand/Manrope-OFL.txt`, the generated decode-probe samples (encoder strings only), `legal/` texts. `legal/components.txt` read line by line for GPL-3.0-or-later compatibility (DECISIONS.md, 2026-11-19). Not legal advice; the open questions are in RELEASE.md, "Legal review".
- **App (owner-authorised):** `:ui:jvmTest --tests AboutUiTest` 12/12 (rewritten: the notice is `NOTICE` then the GPL, the copyright line is Reflux's and never the Free Software Foundation's, "Free software · GPL-3.0-or-later", no "proprietary" on the page, the license page names GPL-3.0-or-later and shows the license's Preamble; and `everyNoticeHasItsTexts` compares the app's text with `NOTICE` + `LICENSE` word for word). `AboutWindowTest` (real window, `-Preflux.windowTests=true`, Windows): **fails on unmodified HEAD too** (2 of 2 runs, at the arrow to Reflux's terms row, which lands on Privacy, a stop added after the test was written); on this branch 1 of 2 runs passed the whole flow (About, the notice, Escape back to the row, the third-party notices) and 1 failed at the same early step. A pre-existing intermittent defect of the test, not of the change; not fixed here. `AboutOnDeviceTest` updated, not run on a device.
- **Website:** `npm test` 32/32; `npm run build`; `check-dist` 17 pages and 47 files, 0 problems; `check-layout --screenshots` 17 pages at 7 sizes, 0 problems, with the License page and Home looked at by eye at desktop and phone width; `check-links`: every internal link resolves, 31 external checked, 3 unreachable (trakt.tv twice and Plex's privacy page, both known to answer automated clients badly), the new GitHub, CONTRIBUTING, LICENSE, and gnu.org links resolve (the LICENSE link on `main` shows the old notice until the branch is merged). Found and fixed while looking: the site's font drew "7(c)" as "7©"; `NOTICE` now says "section 7, item c". The live site (reflux.rsxdevelops.dev) was not changed: it still says proprietary until a merge deploys this.
- **Wording search** (`proprietary`, `all rights reserved`, `not open source`, LGPL-only, the render API, redistribution): every remaining match reviewed by hand and kept on purpose: the `0.9.0-beta.1` changelog entry (true of that build), the superseded 2026-10-19 decision and older verification and planning sections (history), third parties' own notices (Skia, FreeType), the GPL's own text, and the test that asserts the word is absent.
- **Full check:** `./gradlew check --continue` on this branch (Windows): **BUILD FAILED** in 9 min 18 s on one test, `PointerTest.controlsLeaveWhilePlayingAndReturnWithThePointer`, the known intermittent in M12's carried backlog (ROADMAP.md); 1,496 tests, 1 failure, 0 errors, 24 skipped. `:ui:jvmTest --tests PointerTest --rerun`, three times: 18/18 each. Not caused by this change (it touches no pointer or player code); not fixed here.

## Website documentation portal, Download, and the Beta 2 register (2026-11-19)

On the branch `open-source-gpl`, uncommitted at the time of these runs (DECISIONS.md, 2026-11-19, "The website gets a documentation portal"). Nothing deployed: the live site was only read.

- **Download speed, investigated before redesigning.** The live site: pages served from Vercel's edge (`bom1`, cache `HIT`), a few kilobytes of HTML each. Desktop downloads: one redirect from github.com to GitHub's release-asset service, the transfer starting in 0.19 to 0.49 s and running at 8.3 to 11.7 MB/s from this connection (several runs, both archives). The site's own weight was its one script bundle: 396 KB (127 KB compressed) live, carrying the changelog and, on this branch, the GPL's 36 KB text. After moving the GPL to a static `/license.txt` and adding the documentation: 420,832 bytes, 130,152 compressed (`gzip -9`). The congestion seen on the old Download page was its layout (one long column of mixed text and buttons), not delivery; the new page is a card per platform.
- **Site checks**, after the last change: `npm test` 32/32; `npm run build`; `check-dist` 24 pages and 55 files, 0 problems (its first run found the new Download page missing the exact "Reflux 0.9.0-beta.1." wording and a `SHA256SUMS` link, both fixed); `check-layout --screenshots` 24 pages at 7 sizes, 0 problems (its first run found the cards' "Installation guide" links 24 px tall; now 32 px); `check-links` (with the script's own header-size option): every internal link and anchor resolves, 31 external links, 1 unreachable: Plex's privacy page, which already was before this work and answers automated clients with a redirect loop (to check in a browser). Looked at by eye: Download and the Linux guide at desktop width, the docs at phone width; found and fixed by eye: the copy button covering the end of long commands.
- **Linux guide claims, each against a run:** Ubuntu 24.04, Debian 12, Fedora 41, Ubuntu 22.04 (`libmpv1`) from Phase 1's containers (above). **Arch Linux** (`archlinux:latest` container, `pacman -S mpv`): the packaged app found libmpv and its engine started; the image has no locale data, so the non-C locale case was not exercised there. Linux Mint was not run; the guide says its commands come from its Ubuntu base and that Mint itself was not tested.
- **A defect found writing the Mint tab:** Reflux's own hint (`LinuxPlaybackSetup`) told Linux Mint 21, whose base is Ubuntu 22.04, to install `libmpv2`, which does not exist there. It now reads the base from `UBUNTU_CODENAME` (or Debian's `VERSION_CODENAME`). `:desktop:app:test --tests LinuxPlaybackSetupTest` 2/2 (Mint 21 and 22, Pop!_OS 22.04, Raspbian 11 added).
- **B-031's wording corrected:** the tester's locale was `en_US.UTF-8`, so libmpv refused to start on nearly every Linux desktop, not only comma-decimal languages; CHANGELOG, DECISIONS, the code comment, and the guide now say so. No behaviour changed.
- **The Beta 2 register** (history/phases/BETA-2-PHASES.md) was written from the owner's findings document and checked against it entry by entry for IDs and meanings; the statuses there cite only the runs in this file.

## Beta bug tracker and register reconciliation (2026-11-19)

On the branch `open-source-gpl` at `0a0396f` (the four local Beta 2 commits: `c1ca1d1` Phase 1, `c9c222f` GPL, `c9014e0` website, `0a0396f` Beta 2 plan), with the tracker work uncommitted at the time of these runs. Nothing pushed, merged, deployed, or entered in a store console.

- **Full check on the committed tree, forced:** `./gradlew check --continue --rerun-tasks` (Windows; an earlier plain `check` was all up to date and proved nothing): **BUILD FAILED** in 10 min 53 s on one test; 1,496 tests, 1 failure, 0 errors, 24 skipped. The failure: `AccessibilityTest.withoutAScreenReaderTheyStillGo`, a `ComposeTimeoutException` at `AccessibilityTest.kt:218` waiting for the player controls to leave, while every module compiled and tested at once. The test file is unchanged since `540147c` and none of the four commits touches it or the player controls. `:ui:jvmTest --tests "*AccessibilityTest*" --rerun` alone, three times: passed each time. Recorded as B-044 (tracker); not fixed, not weakened.
- **Website, on the committed tree:** `npm run build`; `npm test` 32/32; `check-dist` 0 problems.
- **Tracker consistency** (a throwaway script, not committed): every ID B-001 to B-045, F-001 to F-005 and the F-P1/F-P2 entry has exactly one anchor; no duplicate anchor; every `#anchor` link in the tracker and BETA-2.md resolves to an anchor or heading in its target file; every relative file link resolves; each status in the phase overview matches its entry's header; the summary's counts add up (42 + 5). Results in the tracker's change history.
- **New Linux QA VM:** `Reflux-QA-Ubuntu-26.04` created with VBoxManage 7.2.22 (4 vCPU, 8 GB, 60 GB VDI on SATA, EFI, VMSVGA with 3D and 128 MB, NAT, audio) from `ubuntu-26.04-desktop-amd64.iso`, and booted to the installer; the owner entered the account. No result from it yet; results from it are VM results, never physical.

## Phase 1 closeout walks: Linux desktop session (VM), Android devices, Windows (2026-11-19)

On `open-source-gpl` at `556887b`, with three new on-device test files uncommitted at the time of these runs (`LoopbackFileShare.kt`, `PhaseOneWalkOnDeviceTest.kt`, a sixth case in `SurfaceHandoverOnDeviceTest.kt`). The owner asked for Phase 1's remaining work to be carried out. Nothing pushed, merged, deployed, versioned, or entered in a store console; the store installs on the devices were not touched (the debug build sits beside them).

- **Linux desktop session, B-031 (VM, not physical).** The Ubuntu 26.04 QA VM (`Reflux-QA-Ubuntu-26.04`, VirtualBox 7.2.22: 4 vCPU, 8 GB, 60 GB, VMSVGA with 3D; GNOME on Wayland, Reflux's window through XWayland; the session's own locale `en_US.UTF-8`; the distribution's `libmpv2` 0.41.0-2ubuntu4). The tarball was built in WSL2 from `556887b` (`packageDesktopArchive`, 92,022,898 bytes; not a release artifact) and copied in; a 60 s 1080p H.264/AAC film was made with the VM's ffmpeg and added with the CLI (whose `info` probed it through libmpv under `en_US.UTF-8`). **Released `0.9.0-beta.1`** (downloaded from the GitHub release; SHA-256 `56310b3c…14e`, as in its SHA256SUMS), same session and locale, Play: stderr "Non-C locale detected. This is not supported. Call 'setlocale(LC_NUMERIC, "C");' in your code." twice, and its log "libmpv was found but could not be initialized" and "The playback engine is installed but could not be started": the tester's report, reproduced on a desktop. **The fixed build**, no workaround: under `en_US.UTF-8` the film played (screenshots: its burned-in clock at 00:00:06, then 00:00:21), the log said "The numeric locale was en_US.UTF-8; it is C for libmpv (language and formats are unchanged)" and "A playback changed what is known of the audio output"; restarted under `de_DE.UTF-8`: the same, with "was de_DE.UTF-8". The Details page's version line read "H.264 · 1920 × 1080 · AAC Mono", the measured size (B-024). Driven with VirtualBox's virtual keyboard (`keyboardputscancode`): xdotool's synthetic click made GNOME ask for remote-desktop permission, which was refused and its portal restarted; nothing was granted.
- **Linux baseline, B-041 (VM).** The same VM and build, an empty scratch library, `en_US.UTF-8`, 7 runs, run 1 after `vm.drop_caches=3`: start to window mapped (`wmctrl`) 6,451 ms cold, then 2,849 / 2,841 / 2,870 / 2,901 / 3,267 / 3,353 ms (median of 7: 2,901 ms); resident memory 6 s after start 346 MB cold (its window just up), 676–721 MB warm; close (WM_DELETE through the window manager) to the process gone 709 / 465 / 552 / 591 / 454 / 649 / 2,046 ms (median 591 ms). On Linux the packaged app is one process.
- **B-001, a server source (physical).** `SurfaceHandoverOnDeviceTest` with its new sixth case `fromAFolderToAServerAndBack`: a film from a folder, then one streamed over HTTP from a WebDAV share on the device's loopback (`LoopbackFileShare`: PROPFIND listings, GET and HEAD with byte ranges; only those methods seen), then the folder's again, the picture read off the surface each time. Phone 2a 6/6, Pad 7 6/6 (the five earlier cases unchanged and passing).
- **B-033, the reported case (physical).** `PhaseOneWalkOnDeviceTest.aFavouriteOfARemovedSourceIsKeptAndCanBeRemoved`: a favourite film; its source removed through `AppState.removeSource` (as Sources does); still a favourite; its page shows "This is no longer in your library" and "Remove from favorites"; pressed through the accessibility tree; the favourite gone. Phone 2a and Pad 7 passed; screenshots `b033-<model>-gone-page.png` and `-removed.png`, looked at.
- **B-005, the scanning sign (physical).** `PhaseOneWalkOnDeviceTest.theLibrarysSignNeverCoversALabelOrAField`: Home, Movies, and Search opened in turn, each while 400 new files are scanned; whenever the sign is on screen its bounds are checked against every other visible label and text field. First run: the tablet saw the sign on all three pages, clear; the phone only on Home (the later updates had nothing new to do). The test was changed to add new files for each page and re-run: **Phone 2a**: Home and Movies, sign seen and clear; Search, no sign (on a phone's Search the sign steps aside, as designed); **Pad 7**: all three seen and clear. Screenshots looked at: the phone's Movies heading with the dot beside the profile button, nothing covered; the tablet's Search with "Scanning Walk library" in its own bar above the field.
- **B-026, closing during playback (physical, Windows).** The packaged app (`createDistributable` of `556887b`), a scratch `REFLUX_HOME` with the film, five rounds: started; Play (Tab, Enter); a screenshot 6 s later with the film's clock running; `libmpv-2.dll` loaded in the application process; WM_CLOSE to the window. Before closing: the launcher (5 threads, 8 MB) and the application (160–168 threads, 595–646 MB). Each round, both processes gone 816 / 747 / 766 / 738 / 743 ms after the close; launcher exit code 0; nothing left. Not reproduced; still not explained.
- **B-041, Android (physical, store build).** The installed store build (`0.9.0-beta.1`, release, the owner's library as installed; read-only: performance counters and swipes), 3 runs each: memory after a cold start (`am start -W -S`, `dumpsys meminfo` TOTAL PSS at 6 s): Phone 2a 331,010 / 307,594 / 376,326 KB; Pad 7 333,773 / 279,895 / 289,038 KB. Frame pacing scrolling Home (`dumpsys gfxinfo`, 8 swipes down and 8 up): Phone 2a 2,824 / 2,796 / 2,780 frames, janky 0.04 / 0.29 / 0.43 %, p50 10 ms, p90 14–17 ms, p95 21 ms, p99 40–46 ms; Pad 7 1,344 / 1,260 / 1,352 frames, janky 0.22 / 0.16 / 0.22 %, p50 13 ms, p90 18–22 ms, p95 30 ms, p99 36–38 ms. Cold-start times during these runs: phone 641 / 566 / 485 ms, tablet 450 / 705 / 496 ms.
- **Google TV emulator** (`Reflux_TV`, sdk_google_atv64, Android 16; an emulator result, not physical): the same debug and test APKs; `PhaseOneWalkOnDeviceTest` and `SurfaceHandoverOnDeviceTest`, 8 run, OK (the mini-player case skipped by its assumption: no mini-player on a television). B-005: the sign seen and clear on Home, Movies, and Search (the Movies screenshot was taken just after the sign went; the bounds check is the evidence); B-033's walk and B-001's server case passed. The Fire TV was not connected: B-005's Fire TV walk is outstanding.
- **Full check**, forced, on this tree (`./gradlew check --continue --rerun-tasks`, Windows): **BUILD SUCCESSFUL** in 12 min; 1,496 tests, 0 failures, 0 errors, 24 skipped (the same assumptions as before). `AccessibilityTest.withoutAScreenReaderTheyStillGo` (B-044) passed this time. The on-device tests are not part of `check`; they ran above. Hosted CI has not run (nothing pushed).
- **Phase 1 against its exit criteria:** history/phases/PHASE-1-PLAN.md, "Stage G"; each issue: docs/BETA-BUG-TRACKER.md.

## Phase 2: controller, focus, interaction, input, haptics (2026-11-19)

On `open-source-gpl` from `7dbade6`, with Phase 2's changes uncommitted at the time of these runs (committed afterwards as `77b994c`, code and tests, and the documentation commit after it). The owner accepted Phase 1 and authorised Phase 2 the same day. Plan, audit and contract: history/phases/PHASE-2-PLAN.md; each issue: docs/BETA-BUG-TRACKER.md.

Nothing was pushed, merged, deployed, versioned, tagged, released or entered in a store console. The store installs on the devices were not touched (the debug build sits beside them).

**Automated (Windows 11, JVM, offscreen Compose).**
- `:ui:jvmTest :library:jvmTest :core:jvmTest`, run before the walks: ui 487 tests, 0 failures, 1 skipped; library 257, 0, 1; core 377, 0, 0. BUILD SUCCESSFUL.
- New test classes:
  - `InteractionContractTest` (8): Backspace in the deletion PIN, the unlock PIN, a profile name and Settings' rename; Escape first lets go of the field; a controller types through the Reflux keyboard; a PIN entered with a controller over the profile gate; a remote on a television; Search with a controller alone.
  - `KeyboardSessionTest` (9).
  - `HomeFocusTest` (5): B-008's routes, B-007's See all, B-013's hero.
  - `CardLayoutTest` (4): B-009, B-015, B-032, B-010.
  - `ProfileSecurityTest` (4): B-049, Forgot PIN.
  - `PullToRefreshTest` (4).
  - `HapticsTest` (7), with the source scan.
- New library test: `ProfilesTest.aPinIsChangedOrRemovedOnlyWithItself`.
- Tests changed to the new behaviour, each because the behaviour changed by design:
  - `KeyboardTest`: OK opens Reflux's keyboard, never the system's.
  - `TelevisionTest`: Up from a row's card is its See all first.
  - `DirectionalInputTest`: the hints name Y Sources and never X.
  - `ScreensTest` and `PointerTest`: no "Try"; the designed empty state.
  - `ProfilesUiTest`: Forgot PIN's new choices; `removePin` needs the PIN.
  - `WatchNextTest`: `removePin` needs the PIN.
- **Found by the tests while working:**
  - The B-008 race: a press while Home was still being read fell to the toolkit's search, which picked the rail. A `DEBUGFOCUS` trace showed `hasFocus=false`, `inChrome=false`.
  - `focusRestorer` on Home's rows broke the rail's way back in, so it was replaced by explicit row targets.
  - `setPin` inside a read-then-write transaction met `SQLITE_BUSY` under the app's concurrent writes, so it was made one conditional statement.
- Forced full check: below.

**Phone, Nothing Phone (2a), Android 16 (physical, USB).** The debug build, `PhaseTwoWalkOnDeviceTest`: **3/3 passed** (after two corrections to the test's own input: a finger's tool type on injected touches, and the query committed as an IME commits it rather than as hardware key presses). Screenshots looked at:
- **Search:** "Search your library" short and grey; chips with no "Try", each at least 48 dp tall.
- **Keyboard (B-036):** with the system keyboard up the bar stepped aside; put away with Back it came back while the field kept focus; the next Back went Home; the query "zzqx" was kept.
- **Empty state:** "No matches for “zzqx”", with Clear search and Browse movies.
- **Profiles:** no Profile button in its top row; Home and Settings have it.
- **Pull (B-048):** a pull at the top of Home showed the turning sign and found a film added on disk meanwhile. Beside the Profile button was the new library-activity arc (B-047) rather than a dot.

- **Forgot PIN with the device lock:** a scratch profile with a PIN, then Forgot PIN. "Use device lock" was offered (the phone has a screen lock) and the system's own prompt opened over Reflux; its screenshot is black, because the system keeps its prompt out of screen captures. Back cancelled it, Reflux said "Nothing was changed.", and the PIN was still there. The scratch profile was deleted with its PIN afterwards. 4/4 with this walk.

The phone was unplugged during part of the phase and plugged in again by the owner for these walks.

**Tablet: a tablet emulator (Emulator; `Reflux_Tablet`, created 2026-11-19, Android 36.1, 2560 × 1600 at 320 dpi, headless).**
- `PhaseTwoWalkOnDeviceTest` **3/3 passed**. At 1280 × 800 dp Reflux lays it out with the desktop sidebar (its rule: 1200 dp wide or more).
- **The physical Pad 7 was not walked.** Its debug build's Main profile asks for a PIN that was set during earlier testing and is not known to the agent. It was not guessed, cleared or removed. This is an owner check.

**Google TV (Emulator; `Reflux_TV`, headless).** The debug build driven with remote keys through adb:
- Left into the rail, Down three times to Search, OK. Then OK on the field opened the **Reflux keyboard** (the system keyboard never appeared).
- Right and OK twice typed "ww" (the preview showed it).
- Back put the keyboard away, with Search still shown and the query kept.
- The screenshots were looked at.

**Windows desktop (physical).**
- The packaged app (`createDistributable`) was built. The owner's machine has two monitors at different scaling (DPI 120 and 144).
- A B-002 reproduction script was run once and **stopped**: it found the owner using the machine (a game and a chat window), and its Tab/Enter keystrokes, meant to start playback, went to the foreground window. Its full-screen captures were deleted at once.
- Measured, and still valid: moving the Reflux window with `SetWindowPos`, 1280 × 800 became 1536 × 960 on the 150% monitor and 1067 × 667 back on the 125% one.
- No controls window was found, because playback had not started.
- No further desktop automation was run without the owner's go-ahead. B-002 stays Investigating; the script is ready for a session the owner allows.

**Not walked (gaps, by kind).**
- Fire TV (physical): not connected; network adb at an address the agent does not have.
- Physical controllers: no Xbox, PlayStation or other pad was used, so rumble (F-002) was not felt, and a disconnect during rumble was not tried.
- Interface haptics (F-001): not felt on a device.
- Linux VM: not run in Phase 2, because no Linux-specific code changed except the shared UI. Rumble is not offered there (no force feedback through the joystick interface).
- B-002: see above.
- The Pad 7: see above.

**Forced full check.** `./gradlew check --continue`: 1,537 tests, 0 failures, 24 skipped. **BUILD FAILED on Android lint**, with 4 errors, all real:
- `Vibrator.vibrate` and `cancel` need `VIBRATE`, and `BiometricManager.canAuthenticate` and `BiometricPrompt.authenticate` need `USE_BIOMETRIC`. Neither was declared.
- On a device, rumble and the system prompt would have quietly failed, each caught as "unavailable".
- Both were added to the manifest (normal permissions, no prompt; RELEASE.md says so). `:android:app:check` then passed (lint included).
- The Phone 2a walk was re-run with the fixed build: 4/4, Forgot PIN's system prompt included.

## Phase 2: final verification (2026-11-19)

On `open-source-gpl`, the owner's final Phase 2 verification brief and the follow-up brief. Each run's environment is named. Nothing was pushed, merged, deployed, versioned, tagged, released, or entered in a store console. No screenshot, address, serial or credential is in the repository. The Pad 7's profile PIN was given by the owner for the session and passed only on the command line.

**Windows 11 desktop (physical; two monitors at 125% and 150%).**
- **A guarded driver** replaced the B-002 script:
  - input is sent only when the foreground window is the Reflux test process, raised without sending keys anywhere (`AttachThreadInput`);
  - the pointer is moved only where Reflux's window is under it;
  - captures are of Reflux's own windows (PrintWindow);
  - the test library holds only test films.
  - It refused once when Reflux was not in front, and sent nothing.
- **B-002:**
  - **Reproduced:** on the 150% monitor the controls window was 1010 × 1044 over a 1514 × 1566 picture.
  - **Fixed** (Java2D's Direct3D pipeline off). Walked with title-bar drags each way: the controls window equalled the picture (1515 × 906 over 1514 × 904; 1264 × 755 over 1262 × 753). It held paused, in the mini-player, on expanding it, and maximised (2562 × 1494 over 2560 × 1494).
  - **Control run:** the pipeline forced on brought the fault back (1010 × 604 over 1514 × 904).
  - Captures looked at.
- **Physical controller: a GameSir G7 Pro on its 2.4 GHz receiver (XInput slot 0, both motors), used by the owner.** Its presses were logged through XInput, and Reflux's window was captured half a second after each.
  - **Round one:** moves and the left stick navigate; ticks felt on every move; X does nothing (reserved); LT/RT did nothing; LB/RB step destinations; the right stick does nothing (Trickplay, Phase 3).
    - Y opened Sources; the owner said it should toggle the sidebar (F-P2, done).
    - Two crashes (`0xc0000374`) at the moments the controller was switched off: B-050.
  - **B-050:** four probe processes, one per native path. The joystick API crashed on reconnect; XInput (with rumble) and raw input did not.
    - After the fix, the full reader and Reflux ran through three off/on cycles with no crash and no new Application Error.
  - **Round two:**
    - Y to the sidebar and back to the same poster: "works perfectly fine".
    - X erases, Y gives a space, B closes the keyboard.
    - Controller rumble off: nothing felt; on: back.
    - The keyboard's cursor jumped to the end after one letter (B-054).
  - **After the B-054 fix:** ABD, LB, C, E gave ABCED, the cursor shown in both places, holding X erases on: "All correct".
  - **Follow-up:**
    - Details lands on Play, and A again plays.
    - RT closes the mini-player, and so does holding B, with the ring filling.
    - The mouse keyboard: the button, keys clicked with none left lit, Erase, Space.
    - "All worked", except the screen's brief blank on closing the mini-player: B-056. It is the same with the B-002 change off, and the same by mouse.
  - **The hint bar (B-055):** three rounds with the owner, ending "Looks right".
- **Not walked:** a DualSense (non-XInput) hot-plug (B-050's remaining case).

**Xiaomi Pad 7 (physical, USB).** The debug build of this branch, unlocked with the owner's PIN passed as an instrumentation argument. `PhaseTwoWalkOnDeviceTest`: **5/5 passed**:
- Search with the system keyboard: the bar steps aside, Back puts the keyboard away, and the next Back goes Home;
- Profiles has no Profile button; Home does;
- a pull finds a film added meanwhile;
- Forgot PIN offers the device lock, and cancelling changes nothing;
- interface haptics: the Pad 7 has **no vibrator** (`cmd vibrator_manager list`: none), so Settings rightly offers no switch.

Screenshots looked at; on touch, Search shows no mouse-keyboard button.

**Fire TV Stick 4K Plus (physical, network adb at an address the owner gave for the session, not recorded).** The debug build of this branch. Remote key codes injected by the system's input service (`input keyevent`, as adb does); no physical remote press. `PhaseTwoWalkOnDeviceTest`, the two television walks: **2/2 passed**.
- OK on a card opens Details with the ring on Play, nothing playing, and OK again plays.
- In Search, OK opens the Reflux keyboard; the system keyboard stays hidden (Fire OS reports it hidden).
- "jun" is typed by the remote, with the caret after it in the field, and found.
- Back puts the keyboard away with the query kept.
- Screenshots fetched with `run-as` and looked at.
- On the way, the instrumentation's own key sending was seen not to reach the field as a remote does, so the walk uses the input service.

**The GameSir moved to the Fire TV (Bluetooth; the owner paired it).**
- A walk by hand was set up as an instrumentation (the test film, Reflux open, five minutes for the owner). It could not start Reflux within 45 s ("the main thread has not gone idle"), and at its end the system stopped Reflux ("Killing … due to finished inst"; at its start, "due to start instr").
- **The owner saw that as a crash; it was not one.** The crash buffer was empty. The squircle keys the owner saw were from a stale app build: only the test package had been reinstalled.
- Walks by hand are not run as instrumentations again. The controller on the television is driven by an automated walk with gamepad events from the system's input service (below).

**Not done:** the controller on the phone, the tablet and the Google TV emulator; the Phone 2a (not attached).

**Linux.** WSL2 Ubuntu 24.04 (**a VM**, no `/dev/input`, no controller). On its JDK 21, all passed:
- `:desktop:app:test` gamepad suites, including `LinuxRumbleTest` 5/5 (with the Linux-only check that libc's `open`/`ioctl`/`write` load and that a missing node is refused quietly), and `ToolkitPreparationTest` 3/3;
- `HapticsTest` 7/7 and `KeyboardSessionTest` 10/10;
- core 377/377.

**Not done:** physical Linux rumble (no Linux desktop with a controller), and the Ubuntu QA VM (not started this pass).

**Automated (Windows, JVM).** After the follow-up: core 377, library 257 (1 skipped), ui 499 (1 skipped), desktop 61 (13 skipped, the window and physical tests), 0 failures. New suites:
- `ToolkitPreparationTest`, `ControllerFeelTest`, `DetailsFocusTest`, `PointerKeyboardTest`, `HintsTest`, `LinuxRumbleTest`;
- new cases in `HomeFocusTest`, `MiniPlayerTest`, `GamepadTest`, `KeyboardSessionTest` and `InteractionContractTest`;
- `DirectionalInputTest` updated (hints; arrival on Play).

**Forced full check.** `./gradlew check --continue --rerun-tasks`, on `e5f595e`: **BUILD SUCCESSFUL** (exit 0), Android lint included.
- 1,565 tests, 0 failures, 25 skipped: the window and physical-device tests that run only on request, and the platform-specific ones.
- An earlier run, before the follow-ups, failed only on lint (`GestureBackNavigation`, fixed in `d4aa5ee`).

### Search redesign (B-057), 2026-11-19

- **Automated (Windows, JVM):** `SearchDesignTest` 6/6, plus the updated `CardLayoutTest`, `ScreensTest` and `PointerTest`. The whole suites after it: core 377, ui 506 (1 skipped), desktop 66 (14 skipped), 0 failures.
- **Rendered and looked at (offscreen Compose, the same renderer as the desktop app):**
  - a desktop window: idle, with Recent; Movies scope; no results;
  - a phone (412 × 900);
  - a tablet (1280 × 800);
  - a television (960 × 540 at 2×).
- **Xiaomi Pad 7 (physical):** `PhaseTwoWalkOnDeviceTest` all passed.
  - Search on touch: the switch on the field's line, the quick finds counted from the walk's library ("Not seen yet", "Under 2 hours", "The 2010s", 1 title each), each at least 48 dp tall.
  - The system keyboard for a finger, with no desk keyboard button.
  - Screenshot looked at.
- **Fire TV Stick 4K Plus (physical; the current app build):** 3/3. The remote walks, and a controller walk with gamepad events from the system's input service (`input gamepad keyevent`):
  - A on a card lands on Play, and B goes back;
  - X does nothing, and Y opens the sidebar on Home and returns;
  - RB and LB move between destinations;
  - LT hides the hints, leaving "LT Show hints", and shows them again;
  - in Search, A opens the Reflux keyboard, A types, X erases, and B closes it with the query kept.
  - Screenshots fetched with `run-as` and looked at. These are gamepad events from the system, not presses of the owner's GameSir.
- **Nothing Phone (2a) (physical, attached later in the pass):** `PhaseTwoWalkOnDeviceTest` all passed.
  - Search on a phone: the switch under the field; quick finds two across, each a finger's target.
  - The system keyboard and the bar stepping aside; Profiles; a pull; Forgot PIN's system prompt.
  - Interface haptics: switched on and kept, then put back.
  - Its screenshots were looked at and deleted, because a personal notification was over one of them.
- **Windows:** the packaged app was opened on the owner's PC with their own library, for the owner to look at Search; the agent did not drive or capture it.
- **Not done this pass:** the Google TV emulator; the Linux VM.

### Search, second design (B-057), 2026-11-19/20

- **Automated (Windows, JVM):** the whole ui suite, 506 tests, 0 failures, 1 skipped. `SearchDesignTest` 6/6; `TelevisionTest` updated (Up from a result reaches the tabs, then the field). Renders looked at: desktop idle with Recent, phone, television, results in sections, no results.
- **Xiaomi Pad 7 (physical):** `PhaseTwoWalkOnDeviceTest` all passed (9 reported; the television walks skip).
- **Fire TV Stick 4K Plus (physical):** the whole class, OK (9); the handheld walks now skip a television.
  - The controller walk failed once on this build. Fire OS leaves a focused card's node without words, so the walk pressed past the card. It now finds the card by its box; three runs since, three passes.
- **Nothing Phone (2a):** not driven this time; another app was open on it (the owner's).
- **Windows:** the packaged app reopened on the owner's PC with their own library for review; not driven or captured by the agent.

## Phase 2: closing walks and closure (2026-11-20)

**Owner acceptance (2026-11-20): Phase 2 ACCEPTED AND CLOSED BY OWNER**, with the limitations and exceptions below accepted as recorded (DECISIONS.md, 2026-11-20, "Phase 2 accepted and closed").

On the `open-source-gpl` working tree after `b9ddec6`, with this pass's fixes (B-058, B-059, B-060). Each result is labelled with where it ran. Nothing here is a release build: the Linux tarball and the Android packages are local test builds (`0.9.0-beta.1` in their names because the version is unchanged).

**Skipped by the owner's decision (not failures).**
- **B-056**, the blank on closing the mini-player: a minor nitpick, accepted as a known minor issue and deferred to a later beta if evidence comes up.
- **A DualSense hot-plug check:** not applicable; the owner has no DualSense. This is not a product failure. B-050's fix stays walked with the GameSir G7 Pro.

### Linux desktop, in a VM (not physical Linux)

**Environment.**
- **VM:** `Reflux-QA-Ubuntu-26.04` on VirtualBox 7.2 (4 vCPU, 8 GB, VMSVGA with 3D). Run headless and driven only through VirtualBox's own virtual mouse and keyboard (its API), never the Windows desktop.
- **System:** Ubuntu 26.04 LTS, kernel 7.0.0-43, GNOME on Wayland; Reflux through XWayland; libmpv2 0.41.0-2ubuntu4; `en_US.UTF-8`.
- **Build:** `packageDesktopArchive` from a clean export of `b9ddec6` plus this pass's changes, built in WSL2. The final tarball's SHA-256 starts `d53a165c`.
- **Library:** the test film and five short ffmpeg titles in the VM, and a two-episode show; no Trakt key, so titles come from file names and there are no genres.

| Check | Result |
| --- | --- |
| Start-up | Starts; "Reflux … started", the libmpv locale note, hardware decoding probed (software only in the VM) |
| Home, Movies, Shows by mouse | Pass: hover lights the sidebar; no focus ring for the pointer |
| Search | Pass: idle "Start with" with right counts (Not seen yet 5, Under 2 hours 5, the 2010s 2, the 2020s 3; no Genres without metadata); the desk-keyboard button shown; typing; the All, Movies and Shows tabs; Shows' scoped empty state with "Search everything" |
| Search, then Backspace after a tab click | **Failed, then fixed: B-059.** Retested "night" → Movies tab → Backspace → "nigh", still on Search |
| Details by mouse | Pass: version line "H.264 · 1920 × 1080 · AAC Mono", no ring for the pointer |
| Player | **Failed, then fixed: B-058** (the video over the controls on Wayland; also in the released beta, same VM). Retested under Wayland: mpv "Initializing GPU context 'x11egl'"; full controls over the picture; the pointer brings them back; playback 0:18 → 0:24 in 5 s; pause, +10 s, Esc to the mini-player (the picture follows), close |
| Settings | Pass: Controller rumble on by default, Media Atmosphere off |
| Final tarball (with B-060) | Installed and started ("Reflux 0.9.0-beta.1 started"). Its keyboard walk of Settings' panels was not captured: the VM's GNOME session had locked after five idle minutes, and its sign-in is the owner's. B-060 is ui code shared with the walked build, covered by tests and walked on the Google TV emulator |
| Controller in the VM | **Not done.** VirtualBox's USB passthrough of the GameSir G7 Pro failed ("busy with a previous request"), and the controller stayed "Captured". The owner replugged it, and Windows has it again (XInput slot 0 connected). Linux controller input remains covered by unit tests (`LinuxGamepads`, `LinuxRumbleTest`) only |

**Limits of a VM:**
- software decoding and VMSVGA graphics;
- no real controller;
- not a physical Linux desktop. The owner's physical procedure still applies.

### Google TV (emulator, not a physical Google TV)

**Environment:** AVD `Reflux_TV` (Android 16, 1920 × 1080), headless, with the debug build and its test package. Its library is the earlier Blender films, on a source that is not connected, plus the walks' own test film. Driven by `input gamepad keyevent` (a gamepad's buttons, as the system delivers them) and `input keyevent` (a remote).

| Walk | Result |
| --- | --- |
| `onATelevisionAControllerWalksEveryPageWhateverTheLibrary` (new) | **Pass, twice.** It covers:<br>- Home focus;<br>- RB to Movies, onto the test film;<br>- A to Details with Play focused, nothing playing;<br>- B back with focus on the same film;<br>- RB to Shows (focus there), RB to Search;<br>- A on the field opens the Reflux keyboard, with the system keyboard kept away;<br>- typing "jun" + "x", X erases, the film found, B closes it with the query kept;<br>- X does nothing while browsing, Y twice, LT hides and shows the hints;<br>- Start opens Sources, the first B goes to the navigation and the second leaves (NAVIGATION.md, 2);<br>- the controller kept the walk throughout (directional modality: no hover/focus conflict) |
| `onATelevisionTheRemoteTypesInSearchWithTheRefluxKeyboard` | Pass (after a settle before OK: the walk sent OK as the field reported ready, and the earlier run timed out; by hand OK opens the keyboard every time) |
| `profilesHasNoButtonToItselfAndHomeHasOne`, `interfaceHapticsAreOffUntilTurnedOnInSettings` | Pass |
| `onATelevisionOkOnACardOpensItsPageOnPlayAndOkAgainPlays`, `onATelevisionAControllerBrowsesChoosesTypesAndHidesItsHints` | **Not run to the end here: a test precondition.** They look for the test film on Home, and this emulator's larger library keeps it off screen. Their checks are covered by the walk above; both passed on the physical Fire TV (2026-11-19) |
| A confirmation (Settings, Clear watch history) | **Failed, then fixed: B-060.** Before, A showed the confirmation but focus fell to the sidebar, and B left Settings. After, by hand with gamepad keys: A puts focus on Keep; B closes it, stays on Settings, and focus is back on the option |
| A side effect, put right | While a walk tried to automate the Settings step, a misread of focus made A turn **Online metadata & artwork** on, twice. Each time it was turned back off by hand and checked off; no PIN was set. The walk no longer touches Settings |
| Details where the source is not connected | Correct as designed: Resume is disabled, and focus goes to the watched button (B-053's fallback) |

### Nothing Phone (2a): physical, then the phone emulator

| Walk | Where | Result |
| --- | --- | --- |
| `searchKeepsItsNavigationAndBackTellsTheKeyboardFromLeaving` | **Physical Phone (2a)**, wired adb | **Pass.** Search's layout, the short placeholder, the system keyboard up and the bottom bar stepping aside, the empty state with its actions, Back putting the keyboard away (the bar back, still on Search), the next Back to Home, the query kept |
| Further touch checks on the physical phone | Physical | **Stopped:** the owner began using the phone (another app in front), so nothing more was sent to it. The walk's screenshots and a UI dump left on it were deleted |
| `searchOnAPhoneFindsNarrowsEditsAndKeepsItsQuery` (new) | **Phone emulator** (`Reflux_Phone`, 1080 × 2400 at 420 dpi) | **Pass, three times.** It covers:<br>- a suggestion asks its question ("unwatched", "Unwatched · 1 result");<br>- Shows: the scoped empty state; "Search everything"; the Movies tab;<br>- the field again with the system keyboard and the query in it, then editing it;<br>- Back puts the keyboard away;<br>- a result opens its page, and Back returns with the query and the scope kept;<br>- Clear search returns to the index, with the opened search under Recent;<br>- the bottom bar back with the keyboard away |
| `searchKeepsItsNavigationAndBackTellsTheKeyboardFromLeaving` | Phone emulator | Pass on 4 runs; failed on 2 cold starts, once on "the short placeholder" and once on "the bar steps aside". A screenshot of each showed the right screen; these are the emulator's timing. Recorded as an intermittent of the emulator |

**Emulator housekeeping:**
- the phone emulator had a leftover display override (1200 × 1920 at 240 dpi, a tablet layout), reset to its own;
- old milestone test packages (`dev.reflux.m3`, `dev.rsxdevelops.reflux.m10` and their tests) were removed from it to free storage.

### Automated

- **New tests:**
  - `SearchDesignTest.aClickedTabLeavesTheTypingInTheField` (B-059);
  - `EmbeddedOptionsTest` (3) and `ListOptionTest` (3) (B-058);
  - `PanelFocusTest` (3) (B-060);
  - device walks `onATelevisionAControllerWalksEveryPageWhateverTheLibrary` and `searchOnAPhoneFindsNarrowsEditsAndKeepsItsQuery`.
- **Changed:** `InteractionContractTest` (B-020's Escape sequence: the panel closes before the page is left).
- **Full check:** `./gradlew check --continue` on the final tree: **BUILD SUCCESSFUL**, Android lint included: 1,575 tests, 0 failures, 25 skipped (the window and physical-device tests run only on request, and the platform-specific ones). That is the earlier 1,565 plus the 10 new tests.

## Phase 3 (2026-11-20)

On `open-source-gpl`, from `9903e86` (Phase 2 closed). Commits `dcef9fb` (M1), `b2af2b7` (M2–M4) and the closing commit. The owner's Phase 3 work order set the scope (DECISIONS.md, 2026-11-20; history/phases/BETA-2-PHASES.md, Phase 3's state); each issue's record is in docs/BETA-BUG-TRACKER.md. Nothing was pushed, merged, deployed, versioned, tagged, released, or changed in a store console.

**Environments:**
- this Windows 11 machine, physical;
- Xiaomi Pad 7 (2410CRP4CI, Android 16), physical, USB;
- Fire TV Stick 4K Plus (AFTMA08C15, Fire OS, API 30), physical, network adb (woken for the run, put back to sleep);
- the Google TV emulator (`Reflux_TV`, Android 16) and the phone emulator (`Reflux_Phone`), headless, **emulators**. The Phone 2a was not connected, so the phone form factor is emulator only.
- a Jellyfin Server 12.4.0 in Docker (`tools/ci/jellyfin-test-server.sh`, trickplay extraction turned on through its API and its task run; a **container**, removed afterwards).

**Not used:** the Linux QA VM (no Phase 3 Linux walk; Linux is covered by the shared code's tests, the XKB reader's keysym test, and a Linux-only XKB test that skipped here), a physical Linux desktop, a Plex server with generated previews, any physical controller (the owner's), the owner's mouse at the owner's desk.

**Full check:** `./gradlew check --continue` on this machine, the closing tree: BUILD SUCCESSFUL in 13 min 26 s; **1,637 tests, 0 failures, 26 skipped** (live servers not named, OS-specific cases, the performance fixture without `-Preflux.perf`), Android lint and `verifySharedSources` clean. Per module: android 56, core 393, design 43, desktop app 72, desktop engine 52, library 263, Trakt 23, mpv 60, Jellyfin 74, local 6, Plex 25, SMB 10, WebDAV 20, ui 540. Hosted CI has not run: nothing is pushed.

**Earlier full check (2026-11-20, before the last fixes):** 1,630 tests, 0 failures, 25 skipped, lint clean. `verifySharedSources` failed on one `@Synchronized` in shared code, removed and re-verified.

**Automated, new in Phase 3:**

| Area | Tests | Result |
| --- | --- | --- |
| B-016, B-017 | `ProfilesUiTest` (15, of which 3 new or replaced) | Passed |
| B-042 | `CardLayoutTest.aRestingPointerNeverLiftsACardWhileAControllerHasFocus` | Failed with the old rule (two lifted cards), passed with the fix |
| B-045 | `AboutWindowTest`, real window (`-Preflux.windowTests=true`), the owner idle for some fifty minutes | Passed (1/1) |
| B-030 | `TrickplayTest` (6), `JellyfinTrickplayTest` (4), `PlexTrickplayTest` (2), `TrickplayUiTest` (hover) | Passed |
| B-030, live | `JellyfinTrickplayLiveTest` against the Docker server | Passed: 240 pictures every 10 s, 10 × 10 sheets of 320 × 180, 3 sheets read, each a JPEG of the grid's width |
| B-029 | `StickStepperTest` (6), `TrickplayUiTest` (stick, held stick, no previews, browsing) | Passed |
| F-P3 | `QuickViewUiTest` (6) | Passed |
| B-014 | `FeaturedTest` (6) | Passed |
| B-028 | `VisualSystemTest` (perceptibility threshold raised to 0.08) | Passed |
| F-P4 | `KeyboardLayoutsTest` (8), `KeyboardModeArbiterTest` (4), `AdaptiveKeyboardTest` (5), `KeyboardSessionTest` (2 updated to the approved grid) | Passed |
| F-P4, D3 | `SystemKeyboardLayoutTest` (Windows: this machine's layout read as US 0409; keysym conversion) | Passed; the Linux XKB case skipped (not Linux) |
| B-062 | `HeroFocusTest` (2), `FeaturedTest.whatCanBePlayedNowComesFirst` | The away case failed before the fix, passed after |

**Renders looked at** (`-Preflux.screenshots`):
- the desk keyboard, AZERTY, the grid after the morph, completions;
- Quick View on desktop, phone and TV;
- the timeline preview with and without previews, and during the stick;
- Atmosphere off and on.

**Device walks (`PhaseThreeWalkOnDeviceTest`, debug build `dev.rsxdevelops.reflux.debug` beside the store build):**

| Device | Kind | Result |
| --- | --- | --- |
| Google TV `Reflux_TV` | Emulator | 3/3: Quick View from the remote's Menu (a work whose source was away: Favorite, Download, Details, no Play), Back closing it; Switch profile and Log out in Settings, Log out asking who is watching; the remote typing on the grid (OK typed w; Left wrapped to the action column's Erase; OK erased) |
| Xiaomi Pad 7 | **Physical** | 3/3 (the grid walk is a television's and skipped itself): Quick View from a long touch, closed by the system's Back after the fix below; Log out to "Who's watching?" and back into Main. Screenshots looked at |
| Fire TV Stick 4K Plus | **Physical** | 3/3: Quick View from the remote's Menu; Log out and back; the remote typing on the grid, with a word-start completion ("Jungle Walk" for "w"). Screenshots looked at |
| `Reflux_Phone` | Emulator | 3/3 |

**Found by the walks, and fixed:**
- **The system's Back did not close Quick View on Android** (the Pad 7): `backRoute` now keeps Back in the app while it is open.
- **B-062** (the Google TV emulator): a television started Home in the navigation when the featured work could not play. The build before Phase 3 (`9903e86`, built in a temporary worktree) behaved the same: it is not a regression.

**Performance (B-041, B-022; Windows, physical):**
- packaged app, empty library, 7 runs: start to window median 2,227 ms (first 5,091 ms);
- working set at 6 s: 446 to 490 MB;
- close: 682 to 714 ms;
- breakdown: environment about 0.78 s, first composition to window about 0.70 s, window to first frame about 0.31 s.

Phase 1 on the same machine and method: 2.6 to 2.7 s, 492 to 500 MB, 0.71 to 0.82 s. Details and the gaps: the tracker's B-041 and B-022.

**Statistics (F-004):** no production code records or sends; no analytics SDK in any build file or manifest. On the Google TV emulator over 30 s, the app's only sockets were its configured Jellyfin source (`10.0.2.2:8096`) and its loopback-only SMB stream server.

**Video haptics feasibility (F-003; a scratch test, not committed):** libmpv's `lavfi` `astats` on a 150 Hz low-pass, read through `af-metadata`, saw each 60 Hz pulse at −5 dB against −62 dB of quiet, about 400 ms ahead of `time-pos` with `ao=null`. Not shipped (the tracker's F-003).

**The owner's packaged build** (not Phase 3's) left a crash log in the repository's root: a Skia access violation during a window resize after 11 h 43 min. Registered as B-061; the log is left in place, uncommitted.

## Phase 3: final validation and closure (2026-11-20)

The owner's "Phase 3 Final Validation & Closure" work order, and the steers given during it: the walk's findings, Linux display scaling, and Steam artwork. Same branch; nothing was pushed, merged, deployed, versioned, tagged, released, or changed in a store console or in Steam.

**Environments:**
- **This Windows 11 machine, physical,** with the owner's **physical controller and mouse.** The owner walked it, on a scratch library (`REFLUX_HOME` in the session's scratch folder: films and the Docker Jellyfin). Only Reflux's own window was captured (PrintWindow, every 2 s, 206 frames looked at as contact sheets). No keystroke or controller input was sent by the agent.
- **The Ubuntu QA VM `Reflux-QA-Ubuntu-26.04`** (VirtualBox; GNOME on Wayland; Reflux through XWayland): a **VM**.
  - It was running in the owner's session for the first walk. For the scaling runs it was started headless and signed in by itself.
  - Its display was changed for the scaling runs and put back.
- **The Google TV emulator `Reflux_TV`,** headless: an **emulator**.
- **Fire TV Stick 4K Plus,** physical: **asleep**. It was not woken for the reruns, because that would switch on the television it is attached to.
- **Xiaomi Pad 7,** physical, attached; not walked again: its debug build asks for the owner's PIN, which was not given for this session.
- **Not used:** the Nothing Phone (2a) (not connected), a physical Linux desktop, the cousin's Surface Laptop 5 with CachyOS, Steam.

**The owner's physical walk (Windows, controller and mouse):**

| Part | The owner's result | Then |
| --- | --- | --- |
| Card focus and a resting mouse (B-042) | Correct: only the controller's card lifts; the hovered card stays flat; hover returns when the mouse moves. "I like this behaviour." | B-042 **Verified (physical)**; unchanged |
| Quick View (X, right-click, Start → Sources) | Works; too translucent, the blur behind too strong | B-069: more solid, darker, a lighter blur |
| The player: right-stick scenes, A/B, held, 8 s idle, timeline pictures by mouse, the time alone without previews | All worked; the "A Go here · B Stay" line redundant | B-069: the line removed |
| The player's hints | Wanted LT to hide them, kept across restarts, with no LT hint left | B-067 |
| B into the mini-player, and back | No obvious way back to the full player | B-068: pressing the right stick |
| The adaptive keyboard | The morph looks good; it did not work properly by mouse and controller; moving the mouse changed only the hints; an empty place where Tab is; Backspace and Space in large words | B-064, B-065: causes reproduced with real mouse events and fixed |
| Profiles | Work; Delete buttons for every profile listed below them all; the navigation's initial oversized | B-066: a Manage menu per profile; icon-sized initial |
| Atmosphere, the featured hero | No finding reported | none |

**The owner's re-walk** of the fixes (B-064 to B-069) on the physical controller is the remaining acceptance step. The fixes are automated (below) and were not driven on the owner's desktop by the agent.

**Linux, the QA VM (a VM, not physical Linux):**
- **The XKB layout reader:** read correctly for us, de and fr. With a US layout on Linux the desk keyboard shows an extra ISO `<` key (minor; noted).
- **Start-up trace:** first frame at 2,280 ms. Quick View by the keyboard's Menu key, playback, the held-seek time bubble, and the player's controls above the video on Wayland all checked.
- **B-063, display scale (2560 × 1600 virtual display).** Captures are of Reflux's own X11 window (`ffmpeg x11grab -window_id`) and compared at native pixels without resampling:

| Desktop scale | Xft.dpi | Before (`REFLUX_SCALE=1`) | After |
| --- | --- | --- | --- |
| 100% | 96 | – | nothing applied; unchanged |
| 200% | 192 | 1360 × 823 window, all half size | ×2, 2183 × 1345, crisp at native pixels |
| 125% (GNOME fractional, XWayland native) | 192 (XWayland screen 4096 × 2560) | – | ×2, matching GNOME's 2× drawing that it then reduces |

- **Not reachable in this VM:**
  - 150% ("not supported by mode" at 2560 × 1600);
  - KDE's two legacy-application modes, the Surface's panel, and a second monitor.
  - These are the owner's physical checks (the tracker's B-063).
- **The Java probe:** Java 21.0.13 under Xvfb (WSL) showed the toolkit ignoring Xft.dpi and rounding a fractional `uiScale` down.

**Android:**

| Run | Where | Result |
| --- | --- | --- |
| `PhaseThreeWalkOnDeviceTest` | Google TV emulator | **OK (3 tests)**, on the build with all of today's changes; the grid shows the new ⌫ and spacebar keys (screenshot looked at) |
| `PhaseTwoWalkOnDeviceTest`, the TV controller walk | Fire TV (before), then the emulator | **Stale since F-P3:** it said "X does nothing", and X opens Quick View; it also expected the film on Home without moving down. Both were updated, and the walk then passed X → Quick View → B, Y, the bumpers and LT on the emulator. The emulator exited twice during the long walk, leaving the rest unrun; the first exit left a `test://walk2` source behind, cleared with `pm clear` on the **emulator's** debug build. To rerun on the Fire TV when it is on |
| Quick View and the system's Back on a phone and a tablet | – | Not rerun after B-069 (appearance only). The Pad 7 passed it in Phase 3's walks |

**Steam artwork (B-070):**
- `tools/brand/make-steam-artwork.py` renders `design/brand/steam/` from the brand's master geometry.
- The files were checked for size, mode, the logo's alpha, clear space and the cover at 150 px. They were looked at as one collection, with the logo laid over the hero.
- **Not applied in Steam** on Windows or Linux.

**Website:**
- `npm test` 33/33, `npm run build`, `npm run check-dist` (24 pages, 55 files, 0 problems), and `check-layout --screenshots` (24 pages × 7 sizes, 0 problems; the Releases page looked at, desktop and phone).
- `check-links`: 25 pages and 31 external links, 1 unreachable: `https://www.plex.tv/about/privacy-legal/`, refusing the checker (not a broken link on the site).

**Automated, new or changed in the final validation:**

| Area | Tests | Result |
| --- | --- | --- |
| B-064, B-065 | `KeyboardWalkTest` (3, real mouse events) | Before the fixes: 2 failed (the first key after the morph, and a mouse move that never morphed). After: passed. `AdaptiveKeyboardTest`, `PointerKeyboardTest` and `KeyboardTest` pass unchanged |
| B-066 | `ProfilesUiTest` (16, 1 new); `InteractionContractTest` through the new menu | Passed |
| B-067 | `HintsTest` (hidden means none, kept); `MiniPlayerTest` | Passed |
| B-068 | `MiniPlayerTest.theRightStickBringsTheMiniPlayerBackToTheFullPlayer_andLtHidesThePlayersHintsToo` | Passed |
| B-063 | `LinuxDisplayScaleTest` (5) | Passed |

**Full check** (`./gradlew check --continue`, this machine, the final tree):
- **Result:** BUILD SUCCESSFUL in 15 min 19 s; **1,647 tests, 0 failures, 26 skipped**; Android lint and `verifySharedSources` clean.
- **Per module:** android 56, core 393, design 43, desktop app 77, desktop engine 52, library 263, Trakt 23, mpv 60, Jellyfin 74, local 6, Plex 25, SMB 10, WebDAV 20, ui 545.
- **Not run:** the real-window tests (`-Preflux.windowTests`), because they would drive the owner's desktop.

**After the closure: the owner's manual test of the final build (2026-11-20).**
- **Found:** B-071, B-072 and B-073, each reproduced in a test before its fix (the tracker).
- **UI and core suites:** 941 tests, 2 failures, both in `SourcesUiTest`: `aServerThatIsAwayOrStopsAnsweringIsRemovedAtOnce` and `aServerThatIsAwayStaysListedAndInTheLibraryAndCanBeSignedInAgain` (timed out waiting).
  - Rerun alone: 11/11 passed.
  - They had passed in the full check before these changes, and these changes touch no source code: timing under load, recorded as an intermittent.
- **The packaged app** was rebuilt and opened on the walk library for the owner's check.

## Phase 3: owner acceptance and formal closure (2026-11-20)

- **The owner's manual test** of the rebuilt application, on Windows (physical): B-071, B-072 and B-073 confirmed fixed ("all fixed"). Recorded as Verified and closed.
- **The latest automated result, unchanged at the closure:**
  - `:ui:jvmTest :core:jvmTest`: 941 tests, 2 failures (`SourcesUiTest`, timing under the full run; 11/11 alone; B-074).
  - The earlier full `./gradlew check` (1,647 tests, 0 failures, 26 skipped) stands as history; it was before B-071 to B-073.
  - No full check was run again for the closure, which changed documentation only.
- **Phase 3 is closed:** history/phases/BETA-2-PHASES.md, "Phase 3 closure".

## Phase 4: consolidation, store assets, website, release rehearsal (2026-11-21)

On `open-source-gpl` from `3aa5964` (Phase 3's closure) to the commits listed in history/phases/PHASE-4.md, "Closure". Machine: the Windows 11 development PC (physical), Docker Desktop 29.9.3 (containers), the Android emulators named below. No physical phone, tablet, Fire TV or Linux desktop was attached or used. Nothing was pushed, published, uploaded or deployed. The work and its decisions: history/phases/PHASE-4.md; DECISIONS.md, 2026-11-21.

**Automated tests.**
- Start: `./gradlew check --continue` (Windows): **exit 0**. Executed: `:ui:jvmTest` 548 tests, 0 failures, 1 skipped (`SourcesUiTest` passed: B-074 not reproduced); `:desktop:app:test` 77 (15 skipped, window tests off); `:android:app:testDebugUnitTest` 56; Android lint; `verifySharedSources`. Up to date from 2026-11-20 with unchanged inputs: the other modules' 969 results, 0 failures.
- End: `./gradlew check --rerun-tasks --continue` (every task executed, 160 of 160; 15 min): **1,650 tests, 2 failures, 26 skipped**; `:ui:jvmTest` 548, 0 failures (`SourcesUiTest` passed again: B-074 not reproduced in a second full run); lint and `verifySharedSources` clean. The two failures, both explained and both passing on rerun: (1) `BuildIdentityTest.theBuildRecordsTheCommitItWasMadeFrom`, the build's "modified" flag against `git status`: documents were being edited in the working tree while the run was in progress; rerun on the clean tree after committing, 1/1. (2) `JellyfinExecutionLiveTest.everyDeliveryIsPlannedNegotiatedPlayedAndConfirmed` against the owner's live server: the remux played (first frame 573 ms, seek 414 ms) but the server's session evidence came back UNKNOWN, twice in a row; after two minutes' rest, 4/4 with the remux confirmed (REMUX, video and audio preserved). The same late session report is on record from M7 (history/verification/VERIFICATION-ALPHA-TO-BETA-1.md). No product code changed in Phase 4.
- Release tools: `python -I -m unittest discover -s tools/release -p "test_*.py"`: 49 tests, OK (2 new for B-075).
- Docs: `python -I tools/docs/check_links.py .`: 477 relative links, 0 broken (341 before the consolidation, 0 broken).
- Website: `npm audit` 0 vulnerabilities; `npm test` 34/34; `npm run build`; `check-dist` 26 pages, 0 problems; `check-links` 31 external links, 0 broken; `check-layout --screenshots` 26 pages × 7 sizes, 0 problems (screenshots looked at); `check-roadmap` 0 problems. Workflows: actionlint 1.7.7 (container), clean. Secrets: gitleaks v8.24.3 over the whole history (294 commits, as CI runs it): no leaks.

**Store screenshots (LaunchFrame 2.0.0; emulators, not physical devices).** `Reflux_Phone` (1080 × 2400, 420 dpi, Android 16), `Reflux_Tablet7` (new: 1920 × 1200, 320 dpi), `Reflux_Tablet` (2560 × 1600, 320 dpi), `Reflux_TV` (Google TV image, 1920 × 1080). Debug build without a Trakt Client ID (checked in its resources); a throwaway Jellyfin 10.10.7 container on localhost with seven Blender open films, removed afterwards with its volume. 24 captures kept, 8 rejected with reasons. `validate_assets.py --final`: exit 0. Details: store-assets/release-0.9.0-beta.2/.

**Release rehearsal (dry-run key; nothing published).** `release.py build` at `85d6d26` and, with the Linux tarball built in the CI container at `1aa0ce8`, `release.py build --add` from a worktree at `1aa0ce8`: 5 artifacts, `verify` and `stage-public` pass, the public set without APK or AAB; `publish-record` into a scratch folder and a website build against it (`check-dist` passes). APK identity checked with `aapt2` and `apksigner`.

**Windows package (physical PC, no launch).** The zip extracted to a scratch folder, 276 files, SHA-256 equal to SHA256SUMS, `Reflux.exe` and `libmpv-2.dll` NotSigned (by decision). Not launched: it would open on the owner's screen.

**Linux package, clean containers (not a desktop).** Under Xvfb, `de_DE.UTF-8`, 25 s each: Ubuntu 22.04, Ubuntu 24.04, Debian 12, Fedora 41 started without libmpv and with the distribution's libmpv; with it, the engine started, set the C numeric locale for libmpv keeping de_DE, and probed decoders (software only, no GPU in a container). Arch started both ways once Mesa and fonts were installed (its base image has neither; no locale data). Not read: the in-app libmpv hint.

**Not verified in Phase 4:** a physical device of any kind; hosted CI (branch not pushed); the Play and Amazon consoles; the Windows app launching; Steam; a physical Linux desktop.

## Beta 2 release attempt (2026-11-21)

On `open-source-gpl`, the promotion commit `ecce561` (`release: 0.9.0-beta.2`) and the documentation after it. The owner's release mission of 2026-11-21. Nothing was tagged, published, uploaded or deployed.

- **Fire TV captures (physical):** Fire TV Stick 4K Plus `AFTMA08C15`, Fire OS 8.1.8.5, API 30, 1920 × 1080 at 320 dpi, adb over the network; a side-by-side capture build (`dev.rsxdevelops.reflux.shot.debug`), removed afterwards; the stick's store and debug installs untouched. Six captures, five used; `validate_assets.py --final` exit 0.
- **Version identity:** `./gradlew releaseInfo`: `0.9.0-beta.2`, `versionCode` 90032, Windows 0.9.32, Linux 0.9.0~beta.2, `dev.rsxdevelops.reflux`.
- **Local full check** on `ecce561` (Windows, every task executed): **1,650 tests, 0 failures, 26 skipped**, exit 0.
- **Hosted CI run 44912262295** on `ecce561`: Website, Android, Check (windows-2025), release tools and doc links, workflow lint, secret scan **green**; **Check (ubuntu-24.04) red on both attempts**: `DownloadsUiTest.aRemoteReachesEveryDownloadControlAndFocusComesBack` ("Timed out waiting for focus on its removal"), 548 UI tests, 1 failed. The push's Release rehearsal (run 44912262382) green.
- **B-076 investigation (Linux CI image, Docker Desktop; containers, not a Linux desktop):** reproduced 2 of 2; passes on Windows 6 of 6; bisected `044c8f0` (last green hosted Linux CI) to `da08741`: first failing commit `77b994c`; eight instrumented runs (BETA-BUG-TRACKER.md, B-076). No fix kept.
- **Not run:** the release workflow, any store upload, the website deployment.

## B-076 fix (2026-11-22)

The owner's scoped fix before Beta 2's release (BETA-BUG-TRACKER.md, B-076). On `open-source-gpl` above `9604cc5`; still `0.9.0-beta.2`.

- **Reproduced first** in the Linux CI image (Docker Desktop, `reflux-linux-check`; a container, not a Linux desktop): `77b994c` fails `DownloadsUiTest.aRemoteReaches…`.
- **Intra-commit bisect** (one change reversed per run, the table in B-076): every isolatable `RefluxApp.kt` and `AppState.kt` change still fails; reversing `components/Focus.kt`'s change alone passes.
- **Regression test** `FocusEntryTest.anItemThatBecameTheOneToComeBackToDoesNotTakeFocusBackWhenItRecomposes`: fails without the fix **on Windows** (physical development machine), passes with it.
- **With the fix, Linux CI image:** `DownloadsUiTest` 3 of 3 runs pass (all 7 of its tests, the TV-layout remote walk of every download control included); `FocusEntryTest` passes.
- **With the fix, Windows:** `FocusEntryTest`, `DownloadsUiTest`, `HomeFocusTest`, `DetailsFocusTest`, `NavigationTest`, `TelevisionTest` pass; then the **full `./gradlew check --rerun-tasks`**: 160 tasks executed, **1,651 tests, 0 failures, 26 skipped**, exit 0.
- **Not run:** the window tests (`-Preflux.windowTests=true`, they open windows on the owner's screen) and devices; the fix changes no Android-specific code. Hosted CI: below, once pushed.
- **Hosted CI run 44941967966 on `dc70958`:** attempt 1: Windows check, Android, release tools, workflow lint, secret scan **green**; Check (ubuntu-24.04) **cancelled at the job's 60-minute limit** while `:ui:jvmTest` was still running (no hang: Linux's UI tests total 48.6 min over 67 classes on the hosted runner, from run 44934158483's reports; the job was already at 59 min on `ecce561`); Website **red** on one external link, `https://www.gnu.org/licenses/gpl-3.0.html` unreachable (gnu.org timed out from this machine too, 2026-11-21 21:00 UTC: an outage on its side). Attempt 2 (failed jobs, unchanged): Linux **"Build and test" passed** (`BUILD SUCCESSFUL in 51m 32s`, `DownloadsUiTest` included: B-076 fixed on hosted CI); its "Desktop window tests" step, reached for the first time since Phase 2, failed 3 stale tests (B-078); Website red again on gnu.org.
- **B-078 (stale window tests), Linux CI image:** reproduced (3 failed); fixed in the tests; `linux-check.sh window 2`: 2 of 2 runs pass, the three cases executed.
- **B-077** (`MpvEngineTest`, a test race seen once on hosted Linux in run 44934158483) recorded for Beta 3; not fixed.
- **Hosted CI run 44953745884 on `3986850`** (B-078's fix): Windows check, Android, release tools, workflow lint, secret scan **green**. Check (ubuntu-24.04), attempts 1 and 2: **"Build and test" green** both times, then **cancelled at the 60-minute limit** during "Desktop window tests" (B-079). Website: red on attempts 1 and 2, the same unreachable gnu.org link (gnu.org timing out intermittently from this machine as well, 2026-11-21 21:00–23:00 UTC).
- **State:** every test passes on hosted Windows, and every test of "Build and test" on hosted Linux; the window tests pass in the Linux CI image (2 of 2) but have not completed on the hosted runner within the job's limit. **Beta 2 not tagged**: waiting on the owner's decision on B-079.
- **B-079, Linux CI performance (the owner's decision, 2026-11-22: measure and shorten first):** the UI tests run in two JVMs on a 4-CPU runner (`ui/build.gradle.kts`); no test, step or limit changed. Linux CI image, 4 CPUs, 14 GB (a container, not the hosted runner): the complete job (`linux-check.sh`) **twice, every task executed: exit 0, 25.8 and 26.4 min**; 549 UI tests, 0 failures, the same skips as hosted CI. Windows development machine (physical), `./gradlew check --rerun-tasks`: **32m10s before, 6m31s after**, 160 tasks, **1,651 tests, 0 failures, 26 skipped**. One earlier complete run failed `JellyfinExecutionLiveTest`'s remux case against the live server (B-080: intermittent, failed and passed alone, unrelated). Hosted before/after: below.
- **Hosted CI run 44991408564 on `2f59c37`** (UI tests in two JVMs): Website, Android, release tools, workflow lint, secret scan green (gnu.org reachable again). Check (ubuntu-24.04): "Build and test" **28.5 min, 2 UI tests failed** (`VisualSystemTest`, an uncaught exception left by an earlier test in its JVM; `SourcesUiTest`, a timeout). Check (windows-2025): **23.1 min, 1 failed** (`HomeFocusTest`, focus). None had failed with one JVM on hosted runners. **The change is reverted** (B-079): faster but less reliable. The Linux job stays at about 54 to over 64 minutes; a limit of 75 minutes is recommended to the owner, not applied.
- **The owner's decision (2026-11-22):** the Linux Check job's limit raised to 75 minutes (Windows stays at 60); the UI tests stay serial; no test or step changed. Hosted CI on it: below.
- **Hosted CI run 44994139313 on `ff98a0d`** (the 75-minute limit, the tests serial): **every job green**: Check (ubuntu-24.04) 53.8 min ("Build and test" and the window tests), Check (windows-2025) 38.3 min, Android 5.9 min, Website 4.4 min, release tools and documentation links, workflow lint, secret scan. The push's Release rehearsal, run 44994139320: green. **Beta 2's gate step 8 holds.**

## Beta 2 release (2026-11-22)

- **Tag and build:** `v0.9.0-beta.2` (annotated) on `ff98a0d`; release workflow run 44999770048 green (Windows libmpv from source, Linux archive, Android/Windows/provenance, draft, independent verification).
- **Integrity, checked on the development machine (Windows, physical):** `release.py verify` 5 artifacts (full) and 3 (public), exit 0; `sha256sum -c SHA256SUMS` OK; `apksigner verify --print-certs`: signer SHA-256 `288c3810d9509c9732fccc333ff17813db4a73a228ca2f6773b148537c3b1370` = `REFLUX_UPLOAD_CERT_SHA256`; `aapt2 dump badging`: `dev.rsxdevelops.reflux`, 90032, `0.9.0-beta.2`; `gh attestation verify` exit 0 for the Windows zip, Linux tarball, libmpv source, AAB and APK (signer workflow `release.yml`, source ref `refs/tags/v0.9.0-beta.2`).
- **Published:** GitHub pre-release, immutable, 2026-11-22T08:28:35Z; the repository has no "latest" (stable) release.
- **Website build with the record (local):** `npm test` 34/34, `npm run build` exit 0, `check-dist` 0 problems over 26 pages, `check-roadmap` 0; the Download, install, verify and testing pages name the Beta 2 files.
- **Amazon:** Live App Test 1, `0.9.0-beta.2` submitted 2026-11-22 (console: "Test submitted").
- **Google Play:** not uploaded (11.9 MB AAB over the agent's 10 MB upload limit; the owner's step, BETA.md).
- **CI on the record commit `b7d5ba2`** (run 45003843008): attempt 1, Linux's window tests failed `FirstRunTest` once (B-081, intermittent; identical code passed on `ff98a0d`); attempt 2 (the failed job, unchanged): **every job green**.
- **`main` fast-forwarded** `ff98a0d..b7d5ba2` (no merge commit, no force); Vercel deployed it. **Live site checked 2026-11-22:** `/`, `/download`, `/testing`, `/docs/install/windows`, `/docs/install/verify`, `/roadmap` answer 200 and name `0.9.0-beta.2`, with no Beta 1 download left; the Download page's links to `reflux-0.9.0-beta.2-windows-x64.zip`, `reflux-0.9.0-beta.2-linux-x64.tar.gz` and `SHA256SUMS` resolve on the GitHub release.

## Beta 2 testing activation (2026-11-22)

- **Artifacts preserved** to `Documents/Reflux-release-archives/0.9.0-beta.2/` (Windows development machine): 18 files, 462 MB. On the archived copies: `release.py verify` 5 artifacts; every `SHA256SUMS` (release, linux, libmpv) OK; all five manifest hashes match (APK and AAB included); `unzip -t` (Windows zip, AAB), `tar -t` (Linux tarball), `xz -t` (libmpv source) clean; the intermediate Linux tarball byte-identical to the release one; AAB signer (`keytool -printcert -jarfile`) and APK signer (`apksigner`) both `28:8C:38:…:3B:13:70` = `REFLUX_UPLOAD_CERT_SHA256`; APK `dev.rsxdevelops.reflux` 90032 `0.9.0-beta.2`; `gh attestation verify` exit 0 for all five (`release.yml`, `refs/tags/v0.9.0-beta.2`); `ARCHIVE-SHA256SUMS` re-read: 18 OK.
- **Google Play (console, read):** Closed testing - Alpha: 90031 (0.9.0-beta.1) "Available to selected testers", 178 countries; testers: e-mail list "Reflux Beta", 12 users; feedback support@rsxdevelops.dev; web opt-in `https://play.google.com/apps/testing/dev.rsxdevelops.reflux`. **Upload attempted and refused by the agent's tool** (10.4 MB per call; the AAB is 11.9 MB); the empty draft discarded; the track unchanged afterwards. No production release.
- **Amazon (console, read):** Live App Test 1: `0.9.0-beta.2`, FOS, started 2026-11-22, **Test in-progress**; Beta 1 no longer listed; tester group "Reflux" (1 tester). App list: current (public) version "Not Submitted": nothing in production.
- **Announcement:** not sent (no authorised channel connected to the agent); the text is in BETA.md, "Beta 2 testing".

## CachyOS final audit (2026-11-24)

The owner's brief for a last session on the CachyOS laptop; full record in [CACHYOS-FINAL-AUDIT-LEDGER.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md). **Environment:** physical laptop, CachyOS (kernel 7.3.5), Hyprland 0.57.2 on Wayland, Reflux through XWayland, Intel Arrow Lake iGPU + NVIDIA RTX 5060 Max-Q, libmpv from mpv 0.42.0 (VA-API hardware decoding), Temurin 21.0.13 (user-local), a GameSir G7 Pro controller (read only). No Android device, emulator or SDK; no Windows machine. Every run used copies of the owner's data or temporary libraries; Reflux's windows were kept on workspace 9.

| What | Result |
| --- | --- |
| `:core:jvmTest` | PASS, 393 tests |
| `:design:jvmTest` | PASS, 43 tests |
| `:library:jvmTest` | PASS, 263 tests (1 skipped: the opt-in live-server test) |
| `:ui:jvmTest` (full) | **FAIL: 563 tests, 2 failed, 1 skipped.** The two (`DetailActionsLayoutTest.withAFingerAllFourActionsStillSitOnOneLine`, `EpisodeVersionsUiTest.theVersionsAreBeneathTheEpisodeOnAPhone`) fail identically on an untouched worktree of `1d65dcf` on this machine: font-dependent, pre-existing (B-089). Every other test passed, the new ones included (`QuickViewModelTest` 3, `SidebarCollapseTest` 4, `KeyboardRendersTest` 6) |
| `:desktop:app:test` + `:desktop:engine:test`, real-window tests on (`-Preflux.windowTests=true`), helpers stubbed as CI does, physical Hyprland | **FAIL: 83 tests, 6 failed, 10 skipped (app); engine 52, 0 failed, 18 skipped.** The same six fail with the same messages on an untouched `1d65dcf` worktree run the same way: Hyprland's tiling overrides the window sizes and moves these tests ask for (`PlayerChromeResizeTest`, `MiniPlayerWindowTest`, `CapabilitiesWindowTest`, `BrowsingWindowTest.theMouseBrowsesTheRealWindow`, `EmbeddedPlaybackTest`, `OfflineWindowTest`). Pass on both: `FirstRunTest` (onboarding), `BrowsingWindowTest.aControllerBrowsesTheRealWindow` (updated for Start shrinking the sidebar), `LinuxDesktopEntryTest` (3, new), `ToolkitPreparationTest`, the rest |
| `:desktop:app:packageDesktopArchive` | PASS (a development archive, not published): `bin/install-desktop-entry` included and executable; `--add-opens java.desktop/sun.awt.X11` in `Reflux.cfg`; launched from its desktop entry through GLib, its window is class `reflux` |
| `python -I tools/docs/check_links.py .` | PASS, 480 links, 0 broken |
| Quick View timing (opt-in harnesses on a copy of the owner's library) | Model 143–161 → 6–7 ms (171 episodes); shell cold 813 → 202 ms, warm 242 → 81–84 ms |
| Hyprland walk, physical and nested (ten player states) | Two toplevels confirmed; blur over the picture with the owner's look; a `reflux` window rule gave a sharp, opaque player in all ten states **in a nested Hyprland only**. **Withdrawn (2026-11-24, below):** on the real desktop the controls window has no alpha and the rule cannot help |
| Android build, unit and instrumented tests | **NOT RUN** (no SDK or device); left to CI and the owner's devices |
| Windows | **NOT RUN** (the owner's separate session) |
| Walks with a person: controller presses, the dock pin | **NOT RUN** (BLOCKED: need the owner) |
| **Hosted CI on the branch** (`cachyos-final-audit` at `17aba72`, run 45345526419) | Attempt 1: Android (unit tests, lint, platform API, minified release) PASS; secret scan, workflow lint, release tools and documentation links PASS; Windows check FAIL (`SourcesUiTest.aServerThatIsAwayOrStopsAnsweringIsRemovedAtOnce`, the known B-074 intermittent); Linux check: `check` PASS, desktop window tests FAIL (`EmbeddedPlaybackTest` at "Home again", B-090, which fails the same way on an untouched `1d65dcf` here); Website FAIL (`https://www.gnu.org/licenses/gpl-3.0.html` unreachable from the runner; 200 from the laptop; `main` passed it on 2026-11-23; `website/` unchanged). **Attempt 2 (failed jobs re-run): Windows check PASS, Linux check PASS (window tests included); Website FAIL again on the same external link** |

### The Linux picture in Reflux's own scene (CACHY-011, 2026-11-24)

**Environment:** the owner's physical laptop (CachyOS, Hyprland 0.57.2, XWayland; Intel Arrow Lake (Mesa) drawing Skiko's GLX context, RTX 5060 Laptop on the HDMI monitor), Skiko 0.150.1, libmpv 0.42. "Real desktop" = a test workspace (3) on the HDMI monitor, the owner's approved procedure (monitor state recorded before and restored after: eDP-1 on 5 focused, HDMI-A-1 on 4; captures of Reflux's window only). "Hidden" = workspace 9, shown on no monitor. No emulator, VM or container results here.

| What | Result |
| --- | --- |
| Renderer selected (every run since the selection fix) | `linux-mpv-gl-integrated`, render context made **before** the engine opens a file (log order), `vo=libmpv`; never `linux-x11-shape-fallback` unless forced |
| Orientation, aspect, colour | Test card timecode upright at top left; 16:9 pillarboxed and letterboxed correctly; `bt.709` limited range |
| `HyprlandWalkTest`, real desktop (14 states) | PASS: playing, controls hidden, floating, resized, paused, sought, fullscreen and back, workspace move and back, mini-player, dark scene with controls, speed menu open; one Reflux window throughout; the picture under the controls in every capture |
| `IntegratedPlayerLifecycleTest` | PASS real desktop (8 playbacks) and hidden (20 playbacks, fullscreen toggles, one closed on a hidden workspace): render contexts made = released, no failure, RSS 589–760 MB (was rising ~12 MB a playback before `malloc_trim`) |
| `IntegratedPlayerPerfTest`, real desktop | 1080p H.264 and HEVC, 4K HEVC, 4K HEVC 10-bit: `vaapi-copy`, 0 dropped, A/V ~0.000003 s, CPU 23/21/42/74% of one core; native window (hidden) `vaapi` 3–5%; Skiko on NVIDIA (hidden) zero-copy `nvdec` 14% at 4K 10-bit |
| Zero-copy VA-API in Skiko's GLX context | Refused by libmpv (`hwdec-current=no`): a documented limit |
| `MpvGlRenderTest` (real libmpv), `LinuxGlVideoTest` | PASS 2, 5 |
| `:core:jvmTest`, `:design:jvmTest`, `:library:jvmTest`, `:playback:mpv:test`, `:desktop:engine:test` | PASS: 393, 43, 263 (1 skipped), 62 (1 skipped), 52 (18 opt-in skipped) |
| `:ui:jvmTest` (full) | 566, **2 FAIL**: the B-089 pair, identical on the untouched baseline (this change touches no `ui` code) |
| `:desktop:app:test` with real windows, real session (workspace 9) | 96 tests, **5 FAIL**, the same five as at `0377cab` for the same reasons (Hyprland's tiling ignores the sizes asked for; the other screen's display); the integrated picture reached each of them first |
| The three player window tests where resizes are honoured (a nested Hyprland that floats Reflux's windows) | PASS: `EmbeddedPlaybackTest` (7 playbacks), `MiniPlayerWindowTest` (2), `PlayerChromeResizeTest` (1), every one `linux-mpv-gl-integrated` (from the test logs) |
| `packageDesktopArchive` (local test build, version unchanged) | Built, 92,702,389 bytes; not played as a package |
| The docked video's rounded corners (after the owner's report), **nested Hyprland** (floating), not the real desktop | Two dock frames 1.5 s apart: all four corners clipped to the dock's radius, no video outside; `HyprlandWalkTest`, `MiniPlayerWindowTest`, `EmbeddedPlaybackTest`, `LinuxGlVideoTest` (5) PASS, every playback `linux-mpv-gl-integrated` |
| Not run | Minimise/restore (no minimise in this Hyprland), display change, HDR, power on battery (RAPL root-only), audio/subtitle menus and a controller on the real desktop; Windows and Android (no machine or device here) |
| The owner's own check | **Pending** |

### The player as one window on Linux, after the owner rejected the audit (2026-11-24)

The owner found the player broken on the real CachyOS desktop (a video window without controls, a controls window with a blank background). **Environment:** the same physical laptop and Hyprland session; a test workspace on the HDMI monitor with the owner's approval (monitors recorded and restored around every run); captures limited to Reflux's own window rectangle, taken only while the test workspace was shown; the session's runtime rules neutralised. Record: [CACHYOS-FINAL-AUDIT-LEDGER.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md), CACHY-002.

| What | Result |
| --- | --- |
| Reproduction, real desktop, before | The controls window's buffer `rgb24` (no alpha): a dark panel over the picture, controls squashed on the first frame, a black panel with controls left on the workspace when the player moved. A plain Java window with a clear background: also `rgb24`, black, under XRender, X11 and OpenGL Java 2D pipelines and Skiko's software renderer; the JDK reports per-pixel translucency supported |
| The fix on the real desktop (`HyprlandWalkTest`, eleven states) | One window in every state (no second Reflux window at any step); the picture sharp; the controls over it in playing tiled, floating, resized, paused, seeked, fullscreen and back; moved to another workspace (only the player moved, nothing left) and back; the mini-player; also tiled into half the monitor beside other windows |
| `:core:jvmTest`, `:design:jvmTest`, `:library:jvmTest` | PASS: 393, 43, 263 (1 skipped) |
| `:ui:jvmTest` (full) | 566 tests, **2 FAIL**: the font-dependent B-089 pair, identical on the untouched baseline. PASS, new or changed: `VideoCutoutsTest` 2, `SidebarCollapseTest` 5, `SourcesInlineAndBrandHomeTest`, `ShellSurfaceTest`, `PlayerControlsTest`, `MiniPlayerTest`, `TrickplayUiTest` |
| `:desktop:app:test` with real windows, real session (workspace 9) | 89 tests, **5 FAIL**, each for its baseline reason: Hyprland's tiling ignores the window size the test asks for (`PlayerChromeResizeTest`, `EmbeddedPlaybackTest` and `MiniPlayerWindowTest` at their resize steps), a row measured against a tiled window (`BrowsingWindowTest`), the move to the other screen (`CapabilitiesWindowTest`). PASS: `LinuxVideoShapeTest` 6, `LinuxDesktopEntryTest` 3, `FirstRunTest`, `OfflineWindowTest` |
| The three player window tests where resize requests are honoured (a nested Hyprland that floats Reflux's windows) | PASS: `EmbeddedPlaybackTest` (every step), `MiniPlayerWindowTest`, `PlayerChromeResizeTest`. Not the acceptance environment; it shows the remaining real-session failures are the tiling, not the player |
| Android and Windows | NOT RUN here (no SDK, device or Windows); hosted CI builds and tests both on push. Windows keeps its controls window (unchanged code path) |
| The owner's own check of the playback experience | **Pending** (the acceptance condition) |

## Windows acceptance audit of `cachyos-final-audit` (2026-11-24)

The owner's Windows-led acceptance audit of the CachyOS branch (`fec8a4a` plus this audit's fix, B-091). Every result names where it ran: **physical** devices, **emulators**, a **VM** (WSL2) and **hosted CI** are kept apart. Device serials and addresses are not recorded. The record of what was reviewed and decided is in [CACHYOS-FINAL-AUDIT-LEDGER.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md), "Windows acceptance audit".

| What | Where | Result |
| --- | --- | --- |
| Hosted CI on `fec8a4a` (run 45416718643) | GitHub Actions | Windows check, Android (unit tests, lint, platform API, minified release), Website, documentation links, secret scan, workflow lint **PASS**; **Linux check FAIL**: desktop window tests 96, 2 failed (`MiniPlayerWindowTest` line 291, `PlayerChromeResizeTest` line 58), 12 skipped, every playback on `linux-x11-shape-fallback` (no OpenGL on the runner). B-092. The Windows job does not run the window tests (its step is skipped) |
| Release rehearsal on `fec8a4a` (run 45416718996) | GitHub Actions | **PASS** (Windows libmpv from source, Linux archive, Android/Windows/provenance; the draft-release jobs skipped by design) |
| `gradlew check --continue` (with B-091) | Windows 11, physical | **PASS** in 20 min 35 s, 0 failures: `core` 393, `design` 43, `library` 263 (1 skipped), `ui` 567 (2 skipped; the B-089 pair passes here), `playback:mpv` 62 (1 skipped), `desktop:app` 96 (22 window tests skipped, not requested), `desktop:engine` 52 (6 skipped), `metadata:trakt` 23, `sources:*` 135 (2 skipped), Android unit tests 56, Android lint, release build |
| B-091 regression test | Windows 11 | `QuickViewUiTest.aControllersStartClosesQuickView_withoutTouchingTheSidebarOrSources` **FAIL before the fix, PASS after**; `QuickViewUiTest`, `SidebarCollapseTest`, `DirectionalInputTest` PASS |
| `:desktop:app:test -Preflux.windowTests=true` (real windows; the owner away from the PC; system output muted for the run and restored) | Windows 11, physical | First attempt stopped by the auditor when the owner started a game (no results kept). Second: player tests **skipped**, libmpv not on `PATH` in a fresh worktree (not a result). Third, with the pinned `libmpv-2.dll` on `PATH`: **96 tests, 83 run: 82 PASS, 1 FAIL, 12 skipped, 1 opt-in**. PASS: `MiniPlayerWindowTest`, `EmbeddedPlaybackTest`, `PlayerChromeResizeTest` (the real mouse's resize loop), `OfflineWindowTest`, `FirstRunTest`, `BrowsingWindowTest` (mouse and controller), `AboutWindowTest`, `CapabilitiesWindowTest`, `SilentSourceTest`, `EmbeddedOptionsTest`, `DesktopAccessibilityTest`, `DesktopKeysTest`, `SurfaceCornersTest`, the Linux-only unit tests (their Linux steps skip on Windows). FAIL: `PlannedPlaybackWindowTest.aPlanIsCarriedOutInTheRealWindow` (a **live-server** test): its film had left the server, on the baseline as on the branch (B-097). **After B-097's test fix: PASS** in 98 s against the live server (*American Assassin*: planned `AUDIO_CONVERSION` = actual; the other language from its place; PGS extracted, picture by 7 s, subtitle by 35 s) |
| Linux window tests on the fallback, CI-like | WSL2 Ubuntu 24.04 (**VM**; Xvfb, openbox, xcompmgr; no display or sound reachable) | `MiniPlayerWindowTest` + `PlayerChromeResizeTest`: PASS once; repeated with `EmbeddedPlaybackTest`: `MiniPlayerWindowTest` FAIL at line 291 in 2 of 3 further runs. With diagnostic logging (never committed): 6 of 6 PASS; the dock layer is laid out below the picture and receives no pointer event in any run (B-092). *Withdrawn 2026-11-25: on the real desktop and a CI-identical Xvfb the layer is exactly over the picture; the causes were the tests' synchronisation and a film shorter than its walk (B-092; "The owner's final CachyOS session", below)* |
| Device walks, the branch's debug build beside the store build | **Nothing Phone (2a), physical** | `PhaseTwoWalk` 11 (7 run, 4 TV-only skipped), `PhaseThreeWalk` 3 (2 run, 1 skipped), `PlayerWalk` 1 (opt-in, skipped), `ActivityRecreation` 1, `SurfaceHandover` 6, `PlayerAccessibility` 1: **every test run PASS**, first time |
| | **Xiaomi Pad 7, physical** | `PhaseThreeWalk`, `ActivityRecreation`, `SurfaceContinuity` 2, `PlayerWalk` PASS; `PhaseTwoWalk` 1 FAIL (`searchOnAPhone…`, line 673), **pre-existing**: the baseline fails it 4 of 5, the branch 6 of 6. Cause found (accessibility places Search's index ~200 px off while the keyboard is up: B-096); **after B-093's test fix: 5 of 5 PASS, the class 11/11** |
| | **Fire TV Stick 4K Plus, physical** | `PhaseThreeWalk` 3, `PlayerWalk`, `SurfaceContinuity` 2 PASS. `PhaseTwoWalk`: 5 TV walks failed twice on the old debug data, then **11/11 PASS** after the baseline (also 11/11) had run. `TelevisionOnDeviceTest`: branch 3 of 6 (the first three failed: path playback `ERROR`/`PAUSED`), baseline 4 of 4: **unattributed** (B-094) |
| Device walks | **Google TV emulator** (`Reflux_TV`) | `TelevisionOnDevice` 2, `PhaseThreeWalk` 3, `PlayerWalk`, `SurfaceContinuity` 2 PASS; `PhaseTwoWalk` 1 FAIL then PASS on rerun (`onATelevisionOkOnACard…`, "details"). **B-091 by hand: Start closed Quick View, Reflux stayed on Movies.** The compact keyboard seen on the TV layout |
| | **Phone emulator** (`Reflux_Phone`), **tablet emulator** (`Reflux_Tablet7`, the rail) | `PlayerWalk`, `ActivityRecreation`, `SurfaceHandover`/`SurfaceContinuity`, `PlayerAccessibility` PASS; `quickViewOpensOnAFilmAndBackClosesIt` and two Search walks FAIL **on the baseline as on the branch** (B-095). After B-093's fix: phone emulator `PhaseTwoWalk` 11/11 twice; the tablet emulator's Search walks and both `quickViewOpens…` still fail (B-095) |
| Not run | | B-088's procedure (needs the owner's film in the store app); a physical controller's presses on Windows (no controller session); a physical TV's Start on Quick View; the Linux integrated renderer (no Linux desktop with OpenGL here) |

**Hosted CI on `4be4c45`** (CI 45460552173, Release 45460552174): Windows check, Android, secret scan, workflow lint **PASS**; release rehearsal **PASS**. Three failures, each researched:
- **Documentation links:** 7 broken, `#b-091` to `#b-097`: the new tracker entries lacked the `<a id>` anchors the tracker uses. Anchors added; `tools/docs/check_links.py` 547 relative links, **0 broken** (Windows).
- **Website:** gnu.org "unreachable" from the runner (B-098); the link answers 200 here. The link check now retries transient failures only (no answer, 5xx; three attempts, 20 s each) and prints the cause; 31 external links **0 broken** here, a non-existent host still **fails** after its retries; `npm test` 34/34.
- **Check (ubuntu-24.04):** `SourcesUiTest.aServerThatIsAwayOrStopsAnsweringIsRemovedAtOnce` timed out (B-074, a known intermittent, first seen on Linux); the desktop window tests did not run after it. Not reproduced in 8 runs on Windows 11 (unloaded; one core ×3; the full UI and core suites on two cores ×2; the full `check`). Cause not found (B-074 lists what was ruled out); the wait now reports the app's state when it times out.

**Hosted CI on `5b39a27`** (CI 45477982184, Release 45477981914): Windows check, Android, documentation links, secret scan, workflow lint **PASS**; release rehearsal **PASS**; Check (ubuntu-24.04) **FAIL** only on B-092's two window tests on the Linux fallback (`MiniPlayerWindowTest` line 291, `PlayerChromeResizeTest` line 58; reserved for the owner's CachyOS session), `SourcesUiTest` (B-074) passing this time; Website **FAIL**: gnu.org `ETIMEDOUT` on all three attempts, and again on a re-run of the job on a fresh runner (B-098). The owner's decision: gnu.org is not asked from CI (only `gnu.org` and `www.gnu.org`; listed in the output); on Windows `check-links` 30 external links checked, 1 not asked, 0 broken; `npm test` 34/34.

**Hosted CI on `3197225`** (CI 45551089504, Release 45551089733): Windows check, Android (unit tests, lint, platform API, minified release), Website, documentation links, secret scan, workflow lint **PASS**; release rehearsal **PASS**; Check (ubuntu-24.04) **FAIL**: desktop window tests 96, **1 failed** (`PlayerChromeResizeTest` NullPointerException at line 58), 12 skipped, every playback on `linux-x11-shape-fallback`; `MiniPlayerWindowTest` passed on this run (B-092).

## The owner's final CachyOS session (2026-11-25)

On the owner's CachyOS laptop (Hyprland 0.57.2 with Noctalia's shell, eDP-1 2560 × 1600 at scale 1.6, HDMI-A-1 2560 × 1440 at 1.25, Intel Arc graphics with Mesa), on `cachyos-final-audit` from `3197225`. Three kinds of environment, kept apart: **physical Linux desktop** (the owner's real session; every Reflux window on an empty workspace shown on the laptop's screen by a runtime-only rule, the monitors' state put back after each run, captures of Reflux's own toplevel or the dock strip only, no sound device reachable); a **CI-identical virtual display** on the same laptop (Xvfb `:99` 1600 × 1000, openbox, xcompmgr, from the Arch packages extracted into the session's scratch folder, nothing installed; driven by `tools/ci/desktop-window-tests.sh` exactly as CI; Skiko in software, so the fallback, as on hosted CI); **hosted CI**. Every Gradle test run with `--rerun` (two earlier repeats that were cached results are not counted). Issues: B-092, B-099 to B-103 in the tracker.

| What | Where | Result |
| --- | --- | --- |
| B-092 reproduction: `MiniPlayerWindowTest` + `PlayerChromeResizeTest` alone | Xvfb `:99` (virtual display) | **PASS 2 of 2** |
| B-092 reproduction: the whole window suite (101 tests) | Xvfb `:99` | **FAIL 2 of 2**: `PlayerChromeResizeTest` both (its 150 s film ended: walk 176.6 s and 173.4 s; alone 152.2 s and 148.7 s), `MiniPlayerWindowTest` once ("a click on the picture", line 291) |
| B-092: `EmbeddedPlaybackTest` → `FirstRunTest` → `MiniPlayerWindowTest`, with diagnostics (not committed) | Xvfb `:99` | `MiniPlayerWindowTest` **FAIL 3 of 4**: the click went to (950, 504), where the dock had been before the window was made its size again; the dock was being laid out at 1006,561 |
| B-092: the production change alone (surface placed in the layout pass) | Xvfb `:99` | `MiniPlayerWindowTest` still **FAIL 3 of 6**: not the cause |
| B-092: production change + the tests' synchronisation (one-pass click and hover, the dock's own bounds awaited) + the 600 s film | Xvfb `:99` | failing sequence: `MiniPlayerWindowTest` **PASS 8 of 8** (one run had 1 failure in `EmbeddedPlaybackTest` or `FirstRunTest`, file not kept); whole suite **PASS 3 of 3** (101, 14 skipped, 0 failed; `PlayerChromeResizeTest` 126–134 s) |
| B-092 negative control: the tests' fixes kept, the production change removed | Xvfb `:99` | `MiniPlayerWindowTest` **PASS 6 of 6**: the hosted failures were the test's synchronisation; the surface's one-frame lag is real (trace) but not what failed |
| B-092, final code (after the tolerance fix: Hyprland gave the window back 1 px taller) | Xvfb `:99` | whole suite **PASS 2 of 2** (101 tests, 14 skipped, 0 failed each); the failing sequence **PASS 4 of 4** (all three classes) |
| `MiniPlayerWindowTest`, final code | **Physical Linux** (workspace 2) | fallback (`REFLUX_NATIVE_VIDEO_WINDOW=1`) **PASS 2 of 2**; integrated picture **PASS 2 of 2**. The first stricter version (exact bounds) FAILED 2 of 2 on each: corrected |
| `MiniPlayerWindowTest` before the changes, diagnostics in | **Physical Linux** (workspace 3) | fallback **PASS 4** (layer exactly over the picture: 998,557, 320 × 180; 11 pointer events each), integrated **PASS 3** |
| B-099 `IntegratedContextReplacementTest` (new) | **Physical Linux** | first run FAIL ("nothing failed": a draw between contexts marked the integrated picture failed; the picture did come back); after that fix **PASS 4 of 4**, and 2 more with the final code; **negative control** without re-selecting the video track: **FAIL** (no frame in the new context) |
| B-099 on the fallback | Xvfb `:99`, physical with the fallback forced | skipped by design (no OpenGL context to replace) |
| Mini-player rounded video (CACHY-011), `MiniPlayerCornersWalkTest` (new, opt-in) | **Physical Linux**, Reflux's toplevel captured with `grim -T` | integrated, display scale: 20 captures through the move into the dock and 2 at rest, picture 320 × 180, every corner's first video pixel 6 px in along the diagonal, **0 video pixels outside the curve**; 8× crops show the video's own edge is round (not a border over it). At `REFLUX_SCALE=1.25`: picture 400 × 225, 7 px in, **0 outside**. Full player before and after: no clip (square, as designed). The picture moves into the dock in one step (`travels = false`): there are no in-between sizes to clip. **Fallback: square** (video in the corner pixel): pre-existing, B-100 |
| Desktop entry (CACHY-001) from the packaged archive | **Physical Linux**, Noctalia's dock | `install-desktop-entry` wrote the entry; pinned in Noctalia's dock; launched by the entry (`gio launch`, the dock's own activation): class and initial class `reflux`, focused; the dock shows Reflux's logo on the pinned icon and groups the running window on it; a second launch: a second process and window, the dock counts "2" (B-103); both closed; once the first stayed running (B-101). The dock's pinned list and the entry were put back afterwards. A press on the dock with a person's finger: the owner's |
| Logo with no entry / in Dolphin | **Physical Linux** | no entry: the dock shows a **generic gear**; Dolphin: `bin/Reflux` a generic executable icon, `reflux.desktop` **Reflux's logo** (B-102) |
| B-102 self-install, the packaged archive started with no entry and nothing pinned | **Physical Linux**, Noctalia's dock, Dolphin | Reflux **added** its entry and `Reflux.desktop` beside `bin/`; the dock shows **Reflux's logo** from the first launch; Dolphin shows the logo on `Reflux.desktop`; Reflux exited on close. Entry and mark removed afterwards |
| B-102 `LinuxDesktopEntryTest` | physical Linux (unit) | **6/6 PASS** (byte-for-byte with the script for a path with `$`, quotes, a backtick and a backslash) |
| `playback:mpv`, `desktop:app` (window tests not requested), `desktop:engine` | physical Linux (unit) | 62 (1 skipped), 98 (23 skipped), 52 (18 skipped): **0 failed** |

**Hosted CI on `99fff18`** (CI 45576109106, Release 45576109022): **Check (ubuntu-24.04) PASS**: build and tests, then the desktop window tests on Xvfb (`linux-x11-shape-fallback`), BUILD SUCCESSFUL, no failure: B-092's two tests green on hosted CI for the first time on this branch. Android, Website, documentation links, secret scan, workflow lint **PASS**; release rehearsal **PASS** (Windows libmpv, Linux archive, Android/Windows/provenance; draft-release jobs skipped by design). **Check (windows-2025) FAIL**: one test, `LinuxDesktopEntryTest.aPackagedRefluxKeepsItsEntryAndAFolderLauncher` line 99, written for this session: it compared the entry's `Exec` line with a raw path, and a Windows temporary path has backslashes, which the entry's quoting (correctly) doubles. The product code was right; the test now compares the whole entry with `LinuxDesktopEntry.entry(folder)` for the moved folder, as its earlier line does (which passed on that runner); 6/6 here. Every other Windows test passed (`desktop:app` 101, 1 failed, 27 skipped).

**Hosted CI on `406382b`** (CI 45585080925, Release 45585081047), the final commit of the CachyOS work: **every job PASS**: Check (windows-2025) (the B-102 test fix confirmed), Check (ubuntu-24.04) on its **second attempt** (the first: `MpvEngineTest.theEnginesLogCarriesNoCredentials` ConcurrentModificationException, B-077, a known test race, so the window tests did not run; the job's re-run passed, build and tests 51 min 54 s, desktop window tests 4 min 54 s), Android, Website, documentation links, secret scan, workflow lint; release rehearsal **PASS**. No hosted CI was run after this (the closure session of 2026-11-25 pushed with `[skip ci]`, by the owner's instruction): the closure commit changes documentation only.

## Windows repository audit before Ubuntu (2026-11-25)

**Environment:** the Windows 11 development machine (physical), Git and the GitHub CLI only. **Nothing was run** but the documentation link check: no test, build, CI, release rehearsal or device; documentation only (the ledger, "Windows repository audit"). What was checked, and how:

| What | How | Result |
| --- | --- | --- |
| Branch heads | `git fetch`; local and `origin/` refs | `main` `1d65dcf`; `cachyos-final-audit` and `beta-3` `5de9fae`, each equal to its remote; trees identical |
| Ancestry | `merge-base --is-ancestor`, `rev-list` | `main` is an ancestor of both (12 commits, 0 merges; 0 commits on `main` not on them); `406382b` is `5de9fae`'s parent |
| `5de9fae` changes no code | `git diff --name-only 406382b 5de9fae` | 9 files, all Markdown |
| Hosted CI | `gh run list --commit` | `406382b`: CI 45585080925 and Release 45585081047, success; `5de9fae`: **no run** (`[skip ci]`) |
| Documentation links | `python -I tools/docs/check_links.py` (Windows 11), after this audit's edits | **PASS**: 585 relative links, 0 broken |

No result above is a Linux, Android or playback result. The Ubuntu validation that follows is [BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#linux-cachyos-and-ubuntu), section 4.

## Ubuntu validation (2026-11-26)

The owner's laptop after its move from CachyOS: **physical**, Ubuntu 26.04.1 LTS, kernel 7.0.0-44, GNOME 50.1 on Wayland (Reflux through XWayland), Intel Arrow Lake (Mesa 26.0.8, iHD 26.1.2) and NVIDIA RTX 5060 Laptop (595.99.02 open), libmpv 0.41.0, OpenJDK 21.0.13.1. Branch `cachyos-final-audit` at `5de9fae` (code `406382b`); no production code changed. Full record, with the environment, research, commands and evidence: [BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#linux-cachyos-and-ubuntu).

| Check | Environment | Result |
| --- | --- | --- |
| libmpv 0.41 against the code (symbols, options, properties, render API) | physical | PASS: compatible |
| `./gradlew check :tools:cli:installDist -Preflux.android=false` with `FONTCONFIG_FILE`, `REFLUX_REQUIRE_ENGINE_TESTS=true` | physical, no display | PASS: 1,639 tests, 0 failed, 49 skipped (B-089's pair passes) |
| Window suite, Xvfb `:99` + openbox + xcompmgr, verified CI-like environment | virtual display on the physical laptop | PASS |
| Window suite, Xvfb, GNOME session variables inherited | virtual display on the physical laptop | FAIL 2 of 2 runs: `FirstRunTest` (GTK look-and-feel; identical on `main`), and one playback per run stuck in `LOADING` (unattributed) |
| Window suite, the real GNOME session, windows visible | **physical Linux desktop** | 101 tests, 2 failed (`FirstRunTest`; `PlayerChromeResizeTest`: mutter rounds the odd 677-pixel height), 13 skipped; every playback test PASS, `IntegratedContextReplacementTest` (B-099) PASS |
| Integrated renderer, perf walk, 7 files (H.264, HEVC 8/10-bit, 4K HEVC, VP9, AV1; MKV, MP4, WebM) | **physical Linux desktop** | Drawn on Intel, 0 dropped frames (VP9: 23 in one sample), A/V ~0; decoded with `nvdec-copy` on NVIDIA instead of `vaapi-copy` on Intel (**B-104**) |
| Fallback renderer (`REFLUX_NATIVE_VIDEO_WINDOW=1`), perf walk | **physical Linux desktop** | PASS: zero-copy `vaapi` on Intel, 0 dropped, A/V ~0 |
| `IntegratedPlayerLifecycleTest`, 8 rounds | **physical Linux desktop** | PASS: 8 contexts made and released, memory levels off |
| Sound through PipeWire (both renderers) | **physical Linux desktop** | PASS: the `mpv` stream running and the test tone at the default output (RMS measured) |
| Packaged archive: window class, desktop entry (B-102), second launch (B-103), closing (B-101) | **physical Linux desktop** | PASS: `reflux`; entry written and valid; a second Reflux opens (as recorded); 8 of 8 processes exited within 2 s |
| Software decoding, device change while playing, keyring sign-in, rounded mini-player corners (visual), dock icon (visual) | | NOT TESTED |

A covered XWayland window is presented at about one frame a second on GNOME: real-desktop perf and window runs count only with the window visible (the report, section 4).

## Beta 3 integration (2026-11-26)

`cachyos-final-audit`'s Ubuntu validation (`76b526a`) merged into `beta-3` (`8eaf79c`), and the Windows CI failure of run 45785524870 diagnosed and fixed in the test (B-105, `cbd28ca`). Full record: [BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#linux-cachyos-and-ubuntu). Production code unchanged (that of `406382b`). Not pushed when these local runs were made; pushed afterwards with the owner's approval (`54c21a4`), hosted CI below.

| Check | Environment | Result |
| --- | --- | --- |
| `LocalFolderSourceTest.watchesForNewMediaIncludingNewFolders` before the fix: alone ×15; every core busy ×12 | Windows 11, physical | 15/15 PASS; **8/12 FAIL** (timeout at line 94, as on CI); with a 5 s wait (experiment) 12/12 PASS |
| The same after the fix: every core busy ×12; negative control (new subfolders not registered, reverted) | Windows 11, physical | **12/12 PASS**; the mutant FAILS (line 111) |
| `./gradlew check --continue`, then the nine up-to-date test tasks with `--rerun` | Windows 11, physical | **BUILD SUCCESSFUL**; 1,695 tests, 0 failed, 37 skipped (window and Linux-only tests skipped, not requested); Beta 3's feature tests 56/56 |
| `:sources:local:test :playback:mpv:test :desktop:engine:test :desktop:app:test`, clean clone, `REFLUX_REQUIRE_ENGINE_TESTS=true`, CI font | WSL2 Ubuntu 24.04.4 (**VM**), libmpv2 0.37.0 | **BUILD SUCCESSFUL**: 6 / 62 (1 skipped) / 52 (18 skipped) / 101 (23 skipped), 0 failed; `LinuxDesktopEntryTest` 6/6 |
| Documentation links | Windows 11 | PASS (count in the audit, section 7) |
| Hosted CI on `54c21a4`: CI [45811843168](https://github.com/Rifaque/reflux/actions/runs/45811843168) and the release rehearsal [45811843105](https://github.com/Rifaque/reflux/actions/runs/45811843105) | GitHub Actions | **PASS**: every applicable job passed on its first attempt: CI's Check (windows-2025), Check (ubuntu-24.04), Android, Website, Release tools and documentation links, Workflow lint and Secret scan; the rehearsal's Linux archive, Windows libmpv from source, and Android, Windows and provenance. The Windows check ran `:sources:local:test`, the folder-watcher test included, and passed. The Windows desktop-window step is Linux-only by design and was skipped; the Linux check's desktop window tests passed. The rehearsal's two draft-release jobs are skipped on a branch push by design |
| Window tests locally, physical Linux, Android devices | | NOT RUN (the audit, section 7) |

## Documentation reorganisation: hosted CI, and the libmpv source-bundle correction (2026-11-26)

`b823a74` (the reorganisation; [its report](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/history/verification/DOCUMENTATION-REORGANIZATION-REPORT.md)) was pushed with the owner's approval. A correction restores four libmpv build inputs; it is prepared, not yet committed or pushed.

| Check | Environment | Result |
| --- | --- | --- |
| CI [45829860032](https://github.com/Rifaque/reflux/actions/runs/45829860032) on `b823a74` | GitHub Actions | **FAIL**: Check (ubuntu-24.04), `:playback:mpv:test`, `MpvEngineTest.theEnginesLogCarriesNoCredentials` `ConcurrentModificationException` at line 512 (B-077), so the desktop window tests did not run. PASS: Check (windows-2025), Android, Website, Release tools and documentation links, Workflow lint, Secret scan |
| Release rehearsal [45829860004](https://github.com/Rifaque/reflux/actions/runs/45829860004) on `b823a74` | GitHub Actions | **FAIL**: Windows libmpv from source, a cache miss (the key hashes `tools/libmpv/**`), a full rebuild, then the pin check: `libmpv-2.dll` OK (`e52f3f45…`), `libmpv-source.tar.xz` FAILED (`70c934e3…`, pinned `53853ac9…`). PASS: Linux archive. Skipped: Android, Windows and provenance (after the failure), and the two draft jobs (branch push) |
| Windows libmpv [45829859927](https://github.com/Rifaque/reflux/actions/runs/45829859927) on `b823a74` | GitHub Actions | **FAIL**: `zlib: SHA-256 5ea058da…, expected 9a93b2b7…`, a transient download anomaly (below), before the build |
| `zlib-1.3.1.tar.gz` from its pinned URL, 3 downloads | Windows 11, physical | All three `9a93b2b7…`, the pin |
| The four libmpv inputs, prepared correction vs `54c21a4` | Windows 11, Git | Blobs identical (Dockerfile `6a5fc070`, build.sh `a70bb6e2`, sources.txt `3b45b6da`, README.md `061950d0`); working files hash the same |
| The source bundle, re-packed with `build.sh`'s flags from the green rehearsal's artifact ([45811843105](https://github.com/Rifaque/reflux/actions/runs/45811843105), `54c21a4`) | WSL2 Ubuntu 24.04 (**VM**), GNU tar 1.35, XZ Utils 5.4.5 | Artifact: DLL `e52f3f45…` and bundle `53853ac9…`, both the pins. Re-packed unchanged: `53853ac9…`. With `b823a74`'s four files: `70c934e3…` (the failed run's value). With the restored files: **`53853ac9…`, the pin** |
| The release cache key, `hashFiles('tools/libmpv/**', 'desktop/app/packaging/libmpv-windows.properties')`, computed from Git objects | Windows 11 | Reproduces CI's keys exactly: `54c21a4` `libmpv-05f69ba5…` (restored in the green run), `b823a74` `libmpv-0df26f07…` (the miss). The prepared correction: `libmpv-f225f870…`, because the properties file's comment line still carries the new path (its pins are unchanged) |

## Attribution cleanup and Beta 3 testing handoff (2026-11-27)

The owner's overnight instruction: finish the Windows fix, clean up branches and AI attribution in Git history, and hand Beta 3 over for testing. **Commit hashes before this entry are the old ones**: [COMMIT-MAP-2026-11-27.md](COMMIT-MAPS.md) maps them. The code under test is the tree of `10177a3` (the commit adding this entry changes documentation only).

| Check | Environment | Result |
| --- | --- | --- |
| The Windows L2 fix (`0bd84c9`, old hash): `tools/ci/verify_test_environment_inputs.sh` | WSL2 (VM) | with the fix every case as expected (unset, empty, whitespace: up to date; a file, changed contents: invalidated, Gradle naming the input; opt-in: always runs); on `fdb68c7` (control) the empty case fails the build |
| The same, CI's failing case | Windows 11, physical | `FONTCONFIG_FILE=''` `:design:jvmTest`: before "Cannot convert '' to File", after 43 of 43 |
| `./gradlew check --continue` with `FONTCONFIG_FILE=''` | Windows 11, physical | BUILD SUCCESSFUL in 16m36s: 1,695 tests, 0 failed, 37 skipped |
| Hosted, `0bd84c9`: CI [45891073808](https://github.com/Rifaque/reflux/actions/runs/45891073808), release [45891073815](https://github.com/Rifaque/reflux/actions/runs/45891073815) | GitHub Actions | **every job and "All checks passed" green**. The Linux check **1m53s** (Build and test 54s): every unit-test task `FROM-CACHE` from `beta-3`'s own cache, the same test-environment fingerprint as the run before; window tests 7m00s, run in full; Windows 27m00s (its first green run since L2, so nothing of it cached); libmpv from cache (15 s) |
| Branch cleanup | Git, GitHub | removed after backup, each with no commit outside `main` and `beta-3` and deleted under an exact-SHA lease: `cachyos-final-audit`, `open-source-gpl`, `claude/sweet-cerf-lgpf3e`, `feature/engine-foundation`, `phase/0-core-contracts` (remote); the same three plus `recovery/*` (local). Remote branches now `main`, `beta-3`. No pull request existed |
| Attribution rewrite of `main` and `beta-3` (git-filter-repo, messages only, `--preserve-commit-hashes`) | a fresh clone | 336 commits; 305 messages changed, 372 lines removed (`Co-Authored-By: Claude …`, `Claude-Session: …`); per commit: the same tree, author, committer and dates, parents mapped, message equal to the old minus those lines: **0 differences**; 0 attribution lines left; pushed atomically under exact-SHA leases |
| Not changed by the rewrite | | the tags `v0.9.0-beta.1`, `v0.9.0-beta.2` and their published pre-releases (provenance is bound to their commits); 22 commits authored and committed as `Claude <noreply@anthropic.com>` keep that identity (changing it would invent human authorship) and lose their SSH signatures (any rewrite of their descendants does) |
| Hosted, the rewritten tips: `beta-3` `0efc15e` CI [45894717175](https://github.com/Rifaque/reflux/actions/runs/45894717175); `main` `0420a79` CI [45894716064](https://github.com/Rifaque/reflux/actions/runs/45894716064), Windows libmpv [45894716075](https://github.com/Rifaque/reflux/actions/runs/45894716075) | GitHub Actions | **Secret scan failed on both**: the six reviewed fingerprints name commit hashes. `beta-3`'s run was superseded (cancelled) by the fix below. `main`'s Windows libmpv **failed on zlib** (a fourth wrong digest, `0919fda4…`): `main` has the old workflow without the verified fetcher (L5) |
| `.gitleaksignore` (`10177a3`): the six rewritten fingerprints added, the originals kept (the tags reach them) | gitleaks v8.24.3 on a clone of GitHub (main, beta-3, tags) | this file 0 findings; the previous 6; none 12, at the same 6 places only. Each new fingerprint's commit is the rewrite of the original's |
| Hosted, `10177a3`: CI [45897629306](https://github.com/Rifaque/reflux/actions/runs/45897629306), release [45897629312](https://github.com/Rifaque/reflux/actions/runs/45897629312) | GitHub Actions | attempt 1: everything green but "Desktop window tests": `SilentSourceTest` (B-107) failed at line 118; the Linux check ran its tests in full (50 min): a binutils security update changed the test-environment fingerprint, so no cached result was reused. **Attempt 2** (the failed jobs once, to classify it): **all green, "All checks passed" green**. Release green |
| B-107 locally | WSL2 (VM), Xvfb, libmpv 0.37.0 | `SilentSourceTest` 10 times: 20 of 20 executions passed (each run's report read: 2 tests, 0 skipped) |

**Backups** (outside the repository): `Documents/Reflux-git-backups/2026-11-27-branch-cleanup/` and `…/2026-11-27-attribution-rewrite/` (bundles of every ref, verified; manifests; the original messages); in the local repository, `refs/backup/branch-cleanup-20261127/` and `refs/backup/original/20261127/`.

**Left for the owner:** `main`'s CI stays red on the secret scan (and its Windows libmpv on zlib) until `main` gets `.gitleaksignore`'s six new lines (and L5); the draft release "store-assets-0.9.0-beta.2" targets the deleted branch `open-source-gpl` (set it to `main` before ever publishing it); old commits stay reachable through the two tags and may stay cached on GitHub.

## Beta 3 Phase 1 (2026-11-29)

Group A of the Beta 3 programme. Issue by issue, with causes and limits: the [register](../BETA-BUG-TRACKER.md#personal-issues-b2-001-to-b2-019)'s work records; the exit gate: [BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#the-programme).

| Check | Environment | Result |
| --- | --- | --- |
| `./gradlew check --continue` (`d1a5be9`) | Windows 11, physical; no window tests (the desktop was in use) | First run **failed**: Kotlin's incremental compiler threw on `:design:compileTestKotlinJvm`. With `:design:clean`: BUILD SUCCESSFUL, 1,726 tests, 0 failed, 40 skipped |
| Android lint, platform API, release build | Windows 11 | BUILD SUCCESSFUL |
| Instrumented: geometry and surfaces 13; engine, playback, storage, offline, walks 36 | `Reflux_Phone`, Android 16, **emulator**, clean debug data | 0 failed; a size change mid-stream skipped |
| `library` tests with `LibraryConcurrencyTest` (6) | WSL2 Ubuntu 24.04 (**VM**) | 277, 0 failed, 1 skipped |
| `linux-check.sh window`, 2 repetitions (`7f28f7c`, an LF checkout) | **Container**, Xvfb, fallback renderer | 107, 0 failed, 15 skipped in each. An earlier run from the Windows working copy failed 3 `LinuxDesktopEntryTest` cases (CRLF script) and was stopped |
| Player walks, sharpness, labels, corners | `Reflux-QA-Ubuntu-26.04` (**VM**), integrated and forced fallback | Passed on both, but `PlayerChromeResizeTest`, which failed on both (a window larger than the screen) |
| `AudioWalkTest` | the same VM, guest muted, level at PipeWire's monitor | 36 of 36 measurements -24.1 dBFS; under CPU load nothing measured; B-108 found by stopping the sound server |
| Live Jellyfin 12.2.0; throwaway 12.4.0 (container) | Windows 11, engine | Progress ledger right both ways; live, 20 of 20 engine starts available in 23 to 79 ms |
| `SearchPerformanceTest`, new and old driver, one run each | Windows 11 | scan 4,643 and 4,407 ms; searches equal within noise |
| Hosted | GitHub Actions | CI [46274683502](https://github.com/Rifaque/reflux/actions/runs/46274683502) on `7f28f7c`, attempt 1: every job and "All checks passed" green. Release rehearsal [46274683500](https://github.com/Rifaque/reflux/actions/runs/46274683500): green. |

**Completion (2026-11-30, `3c18a6e`).** Records: [phase1-evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/history/beta-3/phase1-evidence).

| Check | Environment | Result |
| --- | --- | --- |
| Full check | Windows 11 | 1,741 tests, 0 failed, 40 skipped |
| B2-016 packaged | Windows 11, physical, a Windows desktop of its own | 20 of 20 cold, 20 of 20 warm; 0 of 1141 readings falsely away while the server answered; hanging server 2 of 2: said after 33 s and 33 s, back 2 s and 3 s after it answered |
| B2-016 packaged | Phone **emulator**, Android 16 | 20 of 20 COLD, 20 of 20 WARM as Android reports them; 0 of 172 screen readings and 0 of 1633 pictures falsely away |
| B2-004, two devices | Two phone **emulators**, Jellyfin 12.4.0 (container) | 81 checks passed; control 5 of 12 fail |
| B2-008, WAL | Windows 11 | 19,495 operations, 0 failed; old driver 284 and 276 failed |
| B2-008, Android | Tablet **emulator** | 0 failed in every run that finished; not WAL |

**Not run:** any phone, tablet, Fire TV, Ubuntu laptop or controller; Windows window tests; `mpv` alone in the VM; disk full and read-only databases.

## Beta 3 Phase 2 (2026-11-30, incomplete)

| Check | Environment | Result |
| --- | --- | --- |
| Full check, `8e60318` | Windows 11; no window tests | 1,778 tests, 0 failed, 40 skipped |
| Full check, `f83521d` | Windows 11; no window tests | 1,779 tests, 0 failed, 40 skipped |
| Full check, `107f18b` | Windows 11; no window tests | 1,781 tests, 0 failed, 40 skipped |
| Focus suites, `f83521d`, five times | Windows 11, the UI harness | 48 of 48, five times |
| Hosted CI 46334634958, `f83521d` | GitHub | **Not green.** Check (ubuntu-24.04) stopped at its 75 minutes, with `HomeEntryMatrixTest.aHundredEntries` failed (`UncompletedCoroutinesError`); every other job passed, Check (windows-2025) in 42 minutes. Release rehearsal 46334634900 passed |
| Hosted CI 46345401073, `11ea7c6` | GitHub | **Not green:** Ubuntu stopped at 75 minutes with `PageMotionTest.aPosterGoesWithTheViewerToItsPage` failed; website link check, two 503s from github.com; the rest passed. Release rehearsal 46345401101 passed |
| Hosted CI 46353574746, `eedbcca` | GitHub | **Not green:** Ubuntu stopped at 75 minutes, its UI tests having begun at 04:31 and not ended at 05:44, with the same poster test failed (line 193); every other job passed. Release rehearsal 46353574743 passed |
| The poster's way, `PageMotionTest.aPosterGoesWithTheViewerToItsPage` | Windows 11, the UI harness | **Reproduced** at 40 and 90 ms a frame: the poster began 12 and 28 px off its card and went the wrong way by 1.5 and 3.7 px. The page was still coming nearer, and its scale was measured once and applied again. Two tries failed first (the place measured at each frame is the frame before's). **Fixed** by the page's own value: the first two frames agree to 0.0002 px at 4, 40, 90 and 150 ms. Two tests of one body now, at 4 ms and slow (40 ms until the poster is there); no assertion changed. Without the fix the slow one fails 3 of 3; with it both pass 5 of 5 |
| **Hosted CI 46383410758, `178371b`, attempt 1** | GitHub | **Green, every job.** UI shards 21.0, 25.7, 25.4 and 24.2 min (limit 75 each), each executed, none from the cache: 614 of 614 tests, 611 passed, 3 skipped (the three known), none left out or twice; 87.1 test minutes. Both poster tests, the leaving page's, `PointerTest`'s and `VisualSystemTest`'s passed in shard 3. Linux check 2m16s (most modules from the cache), Windows 36m50s. Release rehearsal 46383410746 passed (its two draft jobs skipped, as without a tag) |
| Hosted CI 46389150464, `91c99bc` (documents) | GitHub | Attempt 1: the website's link check failed on two 503s from github.com; attempt 2 (that job and the last): green. UI results from the cache |
| Link check, OD-21 | Windows 11, Node 22 | `npm test` 63 of 63 (a server of its own). The site: 27 pages, 31 external links, as many as the old check finds; in that very run github.com said 503 for `LICENSE`, and 200 ten seconds later |
| `AppStateConstructionTest`, B-106 | Windows 11 | Unchanged code: 3 of 3 runs fail both tests. Fixed: 10 of 10 pass, every processor busy |
| "All checks passed", its own script on every bad outcome of every job | Windows 11 (`test_all_checks.py`, in CI) | 8 tests; each of failure, cancelled, skipped, missing fails it |
| Full check with the B-106 fix | Windows 11; no window tests | 1,785 tests, 0 failed, 40 skipped (26 min) |
| Linux's UI test shards | Windows 11 | Dry runs: 612 of 612 tests in four shards, none left out, none twice. Really run, one after another: 612 reported, 610 passed, 2 skipped, 6.6, 6.1, 6.1, 6.4 min (before the poster's second test) |
| Pages that leave, `PageMotionTest.aPageThatLeavesIsGoneWhenItIsOutOfSight` (new, the review's N1) | Windows 11, the UI harness | 176 ms along, across, back and deeper. The fix as first written kept each 352 ms and fails it (2 of 2); no full check had noticed |
| Full check, that fix as first written | Windows 11; no window tests | 1,781 tests, 0 failed, 40 skipped (26 min) |
| Full check, after the review's B1, B3, B4 | Windows 11; no window tests | **1 failed** of 1,782, 40 skipped: `PointerTest.controlsLeaveWhilePlayingAndReturnWithThePointer` (line 313, B-044's clocks; test and player untouched). Its class alone: 5 of 5 |
| Full check, final tree (with N1's test), first | Windows 11; no window tests | **1 failed** of 1,783, 40 skipped: the same test, at line 323 |
| What that test has to spare | Windows 11 | Its 5 virtual seconds took 5.2 to 5.8 real ones in one run of this tree, 5.9 to 6.2 in the next, and 6.0 on `eedbcca`'s two sources; the controls wait for 3.5 real ones (B-044). The machine varies, not the code. The probe was not kept |
| Full check, final tree, second (`--continue`) | Windows 11; no window tests | 1,783 tests, 0 failed, 40 skipped (31 min). Two of three runs since the review failed on B-044's test; nothing else did |
| `HomeEntryMatrixTest` after its helper's fix | Windows 11, the UI harness | 8 of 8; with the wait cut to 0.4 s, 14 of 18 cells fail |
| Suites of what `6b3629b` changed | Windows 11 | 0 failed |
| `HomeEntryMatrixTest`, `CardFocusTest`, `TypingWalkTest`, `MenuSoundsTest`, `PageMotionTest` | Windows 11, the UI harness (software drawing) | 0 failed; before the fixes as the register says |
| `PhaseThreeWalkOnDeviceTest` (3) | `Reflux_TV`, Android 16, **emulator** | `6b3629b`: 2 runs, one with `aRemoteTypesOnTheControllersGrid` failing ("the keyboard"), one all passed. `72bc3dd`: the same failure in the one run that ended |
| Television walks in one boot | `Reflux_TV` **emulator** | Not finished: the emulator's process ended in all 3 runs of the three classes on `6b3629b` (2 with menu sounds, 1 without), the cause not found. On `72bc3dd` that sequence was not run; its process ended once in a run of one class. `TelevisionOnDeviceTest` (2) passed before it did |
| `PhaseTwoWalk`, `PhaseThreeWalk` | `Reflux_Phone` **emulator**, clean data | 14, 1 failed: `searchKeepsItsNavigation...`, "the bar steps aside for the keyboard", which failed 4 of 5 on `72bc3dd` and 6 of 6 on `6b3629b`. So it was there before Phase 2; too few runs to say Phase 2 makes it no worse. Not investigated. B-095 lists this walk, but its phone part was fixed (B-093): whether this is the same is not known |
| **Hosted CI 46398143898, `0bef988`, attempt 1** | GitHub | **Green, every job**, the UI tests executed again (not from the cache), the new link checker and the last check's own test among them. Rehearsal 46398144120 passed |
| `homeIsEnteredFromItsNavigationEveryTime` | `Reflux_TV`, `Reflux_Tablet`, `Reflux_Tablet7`, **emulators**, clean data | 60 of 60 entries |
| `aFocusedCardIsWhole` | the same three **emulators** | 129 of 129 whole. Before it a television's hints covered the card's top going up, seen in the pictures; fixed (`RefluxApp.kt`), 7 of 81 in the harness before, 0 of 298 after |
| `PhaseTwoWalk`, `PhaseThreeWalk` (corrected, B-095) | `Reflux_Phone`, `Reflux_Tablet7`, **emulators** | 11 of 11 twice and 3 of 3 on each; `Reflux_TV`: its walks nine runs in one boot, no exit |
| B-096, TalkBack on and off | `Reflux_Tablet`, **emulator** | No service 6 of 6 wrong, TalkBack 0 of 6 wrong; read fresh, 27 of 27 fingers landed |
| `aControllerWritesAWholeText`, `aControllerEntersAPin`, `startShrinksTheSidebarOrOpensSources` | the three **emulators** | All passed, the first two twice (the PIN once on `Reflux_Tablet7`). **Failed first:** the Start walk on `Reflux_TV` and `Reflux_Tablet`: it took one B for a television's two, and did not see that focus was in the navigation before it began. Corrected, and it now asks that the same element keep focus. **Ended without a result, not counted:** one run on `Reflux_Tablet7` and one on `Reflux_TV` |
| The emulator's own crash | Windows 11, Android Emulator 37.2.12 | `qemu-system-x86_64-headless.exe`, 0xc0000005, in code it generated, the same place (offset ending `c1b`) six times on 2026-11-30, on at least two AVDs; the two looked at drew with SwiftShader. Earlier triage: VERIFICATION-ALPHA-TO-BETA-1.md. Drawn with the host's GPU (`-gpu host`): 3 of 3 walks on `Reflux_TV`, one boot, no crash; too few to say it is the cure. One such crash held a script for an hour and forty minutes, its `adb logcat` without a limit; the script has limits now |
| B-090 | WSL Ubuntu (**VM**) and Windows 11 | `EmbeddedPlaybackTest` 30 of 30; `backRightAfterTheDocksStopGoesBack` 3 of 3. Not reproduced |
| Full check with the television's inset | Windows 11; no window tests | 1,785 tests, 0 failed, 40 skipped (25 min) |
| Full check with B-090's test, first | Windows 11; no window tests | **13 failed** of 1,786, 40 skipped. Twelve live Jellyfin tests: the server unreachable (connecting timed out at 19:28; it answered afterwards). `PointerTest.controlsLeaveWhilePlayingAndReturnWithThePointer`, line 313, B-044's clocks |
| **Hosted CI 46441429932, `6363c95`, attempt 1** | GitHub | **Green, every job**, the UI tests executed for the third time (shards 25.1, 24.0, 28.6, 30.2 min); Linux window tests passed; Check (windows-2025) 56 min. Rehearsal 46441429941 passed |
| **Hosted CI 46452552559, `0b05e34`, attempt 1** (Phase 3's first changes: B-044, B-077, B-089, B2-001) | GitHub | **Green, every job.** UI tests executed, 617 of 617, each once (shards 21.1, 23.8, 36.3, 24.5 min); `:playback:mpv:test` executed on Linux; Linux window tests passed; Check (windows-2025) 50 min |
| Release rehearsal 46452552652, `0b05e34` | GitHub | Attempt 1 **failed** in the Linux archive, before anything was packed: Maven Central answered 429 for `gradle-plugin-internal-jdk-version-probe-1.12.1.jar`. Attempt 2, its failed jobs only: **passed** |
| Quick View, 171 episodes (B2-010) | Xiaomi Pad 7, HyperOS, Android 16, **physical**, an isolated debug build, removed afterwards | 10 cold: 172 to 264 ms, median 192. 100 warm: 84 to 161 ms, median 117 (upper bounds; the register says how). The installed beta and debug build unchanged |
| `SingleInstanceTest` (B-103) | Windows 11, no window | 11 of 11 |
| **Hosted CI 46471600367, `0dc6452`, attempt 1** | GitHub | Green, every job; the UI tests from the cache (no UI code changed). Rehearsal 46471600372 passed |
| Window tests, `0dc6452` | Physical Windows 11, two displays (125%, 150%) | 119 without the new corner test: **1 failed** (`FirstRunTest`, B-110), 18 skipped (Linux, hardware or an opt-in), the rest passed. A first start of them ran nothing (the runner did not find Gradle). Whether someone touched the PC meanwhile is not known |
| `MiniPlayerBackingWindowTest` (B2-007) | The same | Before the fix: 60 at worst in 224 looks; after: 0 in 224. Two earlier readings of the probe were wrong (points outside the dock; the second display's coordinates) and are not counted |
| `MiniPlayerWindowTest`, `EmbeddedPlaybackTest`, `PlayerChromeResizeTest`, `DesktopShellTest` with the fix | The same | Passed; `FirstRunTest` failed again as above |
| Second launch, taskbar name, close cycles (B-103, B2-001, B-101) | Physical Windows 11, the packaged build, not published | 10 of 10; "Reflux - 1 running window" from a fresh folder; 50 of 50 |
| Focus suites, `2b5e48a` | Windows 11, the UI harness | 62 of 62, twice; the third stopped for the window tests. Five on the final code: above |
| **Hosted CI 46479833689, `0ea72e5`, attempt 1** (the last commit that changes code) | GitHub | **Green, every job.** UI tests executed, 617 of 617 in 79 classes (shards 18.7, 27.4, 28.1, 23.4 min); Linux window tests passed (Xvfb, 8 min); Check (windows-2025) 54 min. Rehearsal 46479833625 passed |
| **Full check, `efd152a`** (`check --rerun-tasks`, 2026-12-01) | Windows 11; no window tests | **1,798 tests, 0 failed, 41 skipped**; 160 of 160 tasks executed, none cached; 29 min |
| **Focus suites, `efd152a`, five times** (8 classes) | Windows 11, the UI harness | **62 of 62, five times** |
| Group B's walks as corrected, `efd152a`, 2026-12-01 | `Reflux_TV`, `Reflux_Tablet`, `Reflux_Tablet7`, **emulators**, clean data | Home entered 60 of 60 (another page reached is checked); 129 of 129 cards whole; text, PIN and Start pass. `PhaseTwoWalk`, `PhaseThreeWalk` pass on these and `Reflux_Phone` (another device's are skipped) |
| B-096's walks as corrected | **Emulators** | 6 of 6 fingers (`Reflux_Tablet`, `Reflux_Phone`); 3 of 6 on `Reflux_Tablet7`, the rest under the keyboard and not said to be in sight. TalkBack (`Reflux_Tablet`): 0 wrong |
| `Reflux_Tablet7`, first start | Windows 11 | The emulator's own crash in `nvoglv64.dll` (host GPU) at boot: no result; run again with the default renderer |
| `EmbeddedPlaybackTest` (B-090), 2026-12-01, `efd152a` | Ubuntu 26.04 **VM**, GNOME on Wayland (XWayland) | **4 of 4 valid runs passed; 26 void.** The VM froze (soft lockups 63 to 477 s), logind was killed by its watchdog and the login screen took the display (tracker B-090). **The VM session walk was not made** |
| **Phase 2's finalisation, 2026-12-01** | | |
| B-110, controls | WSL Ubuntu (**VM**), Xvfb | Old test: passes without Trakt's identifier, fails with it. New: passes both ways, 3 of 3; with Home's words taken out, fails |
| Window suite, `e418408` | Physical Windows 11, two displays | 120: **1 failed** (`EmbeddedPlaybackTest`, B-090), 18 skipped; the PC was touched meanwhile. A start before it ran nothing (a split argument) |
| B-090 before its fix | The same | `EmbeddedPlaybackTest` 7 of 8; with logging 14 of 14; rounds of dock, Stop, Back: 2 lost of 127, 1 of 38; the surface over Back in 15 of 19 |
| B-090 after it (the working tree that became `662efc7`, a comment apart) | The same | 0 lost of 358; over Back in 0 of 90. The probe was not kept |
| **Window suite in full, `662efc7`** | The same | **120, 0 failed, 18 skipped** |
| Second launch, taskbar, closes, `662efc7` | Physical Windows 11, packaged, not published | 10 of 10; "Reflux - 1 running window"; 20 of 20 (670 to 804 ms) |
| **Full check, `662efc7`** (`check --rerun-tasks`) | Windows 11; no window tests | **1,799, 0 failed, 41 skipped**; 160 of 160 executed; 26 min |
| **Focus suites, `662efc7`, five times** | Windows 11, the harness | **63 of 63, five times** |
| **Hosted CI 46588997085, `662efc7`** | GitHub | Attempt 1: every job but the website's links (503 four times each for two github.com pages). Attempt 2: that job alone, green. UI executed, 618 of 618 in 79 classes. Rehearsal 46588996698 passed. On `e418408`: CI 46578012985 green, attempt 1; rehearsal 46578013051 attempt 2 (Maven Central) |
| Session suite, `e418408` then `662efc7` | Ubuntu 26.04 **VM**, GNOME on Wayland (XWayland) | At its own 1280 × 800: 14 of 18 classes; two of the four passed when asked again (a freeze in each), two need a larger display (B-114). At 1920 × 1080: **18 of 18 on each commit.** "OK" counts a class's skipped tests as run |
| Walk with the VM's keyboard, `e418408` | The same, its own data folder | First run, Home, Movies, a film, playing, the dock, Back: as designed, looked at. B-112 seen |
| B-090's rounds, `662efc7` | WSL, Xvfb (**VM**); the Ubuntu **VM** | Fallback 56, native window 56: 0 lost. VM integrated: 0 of 61, the renderer started in all; VM native window: 21 rounds, 0 lost, **every run ended by a freeze: not a result** |
| **Emulator walks, `662efc7`** | `Reflux_TV`, `Reflux_Tablet`, `Reflux_Tablet7`, `Reflux_Phone`, clean data, one at a time | Home 60 of 60; cards 129 of 129; text, PIN, Start pass; `PhaseTwoWalk`, `PhaseThreeWalk` pass; fingers 6 of 6 (`Reflux_Tablet`), 3 of 6 (`Reflux_Tablet7`, the rest under the keyboard); TalkBack 0 wrong. Surface tests (`Reflux_Phone`): 13, 1 skipped |
| **Container, `662efc7`** | Docker, Ubuntu 24.04.5 (`reflux-linux-check`, 8 GB) | Window suite 120, 0 failed, 16 skipped (from an export with Linux line ends); `core`, `design`, the engine and the focus suites 562, 0 failed, 1 skipped; hosted Xvfb window tests green too. From a Windows checkout first: 120, 3 failed (`LinuxDesktopEntryTest`, a script with CRLF; Phase 1's note), 16 skipped |
| The same check again | Windows 11 | **Stopped, not a result:** the owner's game was running |
| `PhaseTwoWalk`, `PhaseThreeWalk` on `6363c95` | Nothing Phone (2a), Android 17, **physical**, debug build beside the store app, clean data | 14: 9 passed, 5 skipped (not a phone's) |
| `EmbeddedPlaybackTest`, B-096 rows above | | Read with the review's limits (tracker B-090, B-096) |

**Not run:** a controller, touchpad or remote in a hand; the Pad 7 and Fire TV for Phase 2's rows; TalkBack on a device; anyone's ear or eye on sounds and motion; 100% display scale; loaded runs (Phase 3's); B-111 and B-113.

## Beta 3 Phase 3 and Phase 4 (2026-12-01 to 2026-12-02)

What Phases 3 and 4 ran, in order of kind. The issues: the tracker. The phase's account: [BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#the-programme); the running record: [the checkpoint](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#the-programme).

| Check | Environment | Result |
| --- | --- | --- |
| **Hosted CI 46751806646, `0e4f904`, attempt 1** | GitHub | **Green, every job**: 4 Linux and 4 Windows UI shards (Windows' new), Windows check 6 min, slowest shard 51 of 75 min. Rehearsal 46751806658 green, the installer built and attested |
| **Hosted CI 46826944804, `7113a04` (the candidate), attempt 1** | GitHub | **Green, every job.** Rehearsal 46826944834 green |
| Hosted CI 46729553522, `8a41dcb` | GitHub | Attempt 1: every UI shard green; Windows' check stopped at its 60 min, nothing failed (the cause of section 12 of CI-PERFORMANCE-AUDIT.md). Two later runs were superseded by pushes. 46669100582, `221298f`: attempt 1 three shards stopped by an Ubuntu mirror's 503; attempt 2 two `QuickViewFocusTest` cases over five minutes (fixed without taking any press or assertion out) |
| Full check 1, `8a41dcb`, `--rerun-tasks` | Windows 11 | 1,846 tests, 0 failed, 44 skipped; 160 of 160 tasks; 29 m 29 s |
| Full check 2, `9b03ce7`, `--rerun-tasks` | Windows 11 | 1,847, **1 failed** (B-120, a test race; fixed, class 5 of 5), 44 skipped; 160 of 160; 40 m 36 s |
| Window suite, `8a41dcb` | Physical Windows 11; a second 800 x 600 display | 140, **1 failed** (B-118), 19 skipped; B-118's fix 2 of 2 |
| Focus suites after B-119 | Windows 11, harness | 126 of 126 (11 classes) |
| Container check and window suite, `c385749` | Docker, Ubuntu 24.04 | Check 1,788, 0 failed, 56 skipped; window suite green. From a Windows checkout first: 3 failed, `install-desktop-entry` with CRLF (fixed in `.gitattributes`) |
| B-044 and `SourcesUiTest` (B-074) | Container, 8 JVMs on 8 CPUs | 56 of 56 runs of 68 tests |
| B-106 | Container, 8 spinning processes | 10 of 10 |
| B-077 | Container, 8 spinning processes | 50 of 50 |
| B-089 | Container | Through Gradle with `FONTCONFIG_FILE` unset: green. Directly, with DejaVu: `DetailActionsLayoutTest` 3 of 7 fail (the negative control) |
| B-116 | Container, 6 JVMs on 3 CPUs | 23 of 24, then, the walk corrected, 24 of 24 |
| Packaged Windows (`0.9.0-beta.2` numbering, Beta 3's code) | Physical Windows 11, not published | `FileDescription` "Reflux"; taskbar "Reflux - 1 running window"; second launch 10 of 10; closes without playback 50 of 50 (median 781 ms) |
| Ubuntu 26.04, `dc08fd0`'s archive | **VM**, 1280 x 800, GNOME on Wayland | Dock icon and grouping, menu entry written and removed; second launch 50 of 50 (one process); closes with a film playing 47 of 47 valid, without 46 of 46; **7 cycles void**, at the VM's own soft lockups (43 to 57 s, kernel log) |
| The candidate's Linux archive | Containers: Ubuntu 22.04, 24.04, Debian 12, Fedora 41, Arch | Starts on all five with and without libmpv, no error in the log; menu entry written (name, icon, window class) and removed |
| The candidate's APK (upload key) | `Reflux_TV`, `Reflux_Phone` **emulators**, read-only | Installs, 90033, not debuggable, starts on the first-run screen, no crash |
| Walks, `e9ba3ed` and later | `Reflux_TV`, `Reflux_Tablet`, `Reflux_Tablet7` (for the Pad 7), `Reflux_Phone`, **emulators**, Android 16, `-gpu host` | Every walk green. The phone's keyboard walk: 1 of 3, then with a diagnostic 1 of 10, the last round's keyboard taken for the next; fixed: 20 of 20. With the software renderer the emulator crashed twice (`qemu` 0xc0000005): void |
| B-119 | `Reflux_TV` **emulator**; Fire TV Stick 4K Plus, **physical** | Emulator: old code 5 of 5 fail, new 5 of 5 pass. Stick: 3 of 3 |
| Group B, sounds, surfaces | Fire TV Stick 4K Plus, **physical** | Group B twice 5 passed, 2 skipped (their assumptions); MenuSounds 1 of 1; SurfaceContinuity 2 of 2; again with B-119: Phase Three 3 of 3, Group B as before. A first run void (an earlier script's clean-up took the build away) |
| Quick View, 171 episodes (B2-010) | Fire TV Stick 4K Plus, **physical**, final code | Cold: 9 valid, median 815 ms, p90 947, most 968 (one void: the screensaver in front). Warm: 90, median 239 ms, p90 306, most 394. One look at the library 13 to 19 ms median |
| Upgrade from Beta 2 | Windows 11 | A library made by Beta 2's own CLI (tag `v0.9.0-beta.2`): Beta 3 reads it as it was (the same films, shows and sources), schema 8 before and after (no migration), and Beta 2 reads it again after Beta 3 |
| **The candidate**, Release run 46826961179 on `7113a04` | GitHub; checked again here | `release.py verify` with the upload key's certificate: 6 artifacts; each attested to this repository, workflow and commit; 90033; Windows 0.9.33; Linux 0.9.0~beta.3; Trakt's ID supplied. Copy: `Documents/Reflux-release-archives/0.9.0-beta.3-candidate-46826961179` |
| Preflight, `release-preflight.sh 0.9.0-beta.3 46826961179` | Windows 11 | PASSED. Against another version, or a run that is not a candidate: FAILED, as it should |
| Website, Vercel previews of `beta-3` | Vercel (preview, team-only) | Built and served; Beta 2's downloads; Beta 3 not shown; the site's headers. `npm test` 71, `check-dist` 26 pages 0 problems, `check-links` 0 broken, `check-layout` 26 pages at 7 sizes 0 problems |
| Store assets | LaunchFrame 2.0.0 | `validate_assets.py --final`: 0 errors, 0 warnings; its tests 62 passed, 1 skipped (live-device) |

| **Window suite, final code (`3f212bc`)** | Physical Windows 11, two displays as they are now | 140: **139 passed or skipped as before, 1 failed**: `ChooserKeysWindowTest.comingForwardLeavesFocusWhereItWas` (**B-121**). Its class fails 6 of 6 now, and fails the same way on `8a41dcb`, where it passed this morning: the display layout changed, not the code. The packaged app minimises and is brought forward 4 of 4. 19 skipped (Linux, hardware, opt-in) |
| The candidate's installer, then 50 closes | Physical Windows 11; its own folder and library in `%TEMP%` | Silent install exit 0; **50 of 50 launches opened a window and exited on close** (median 698 ms, most 858); silent uninstall exit 0, program folder gone, **library kept**. No film played: Windows kept Claude's window in front, and the script sends no key to a window that is not in front, so these are closes **without** playback |

**Not run, and why:** Windows closes with a film playing, from a real process (the foreground was the owner's, and nothing was taken from it; the VM's 47 of 47 and the in-process window tests cover playback ending); the Pad 7 (away: the emulator stands in); the Nothing Phone (not attached); store uploads (no browser connected to this session; the browser tool also refuses files over 10 MB); anyone's ear or eye.

## Beta 3 release (2026-12-02)

On the owner's word, "GO AHEAD: RELEASE REFLUX BETA 3." The procedure and its record: [BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#release); the running record: [the checkpoint](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#the-programme). No build, test suite or device walk was run again.

| Check | Environment | Result |
| --- | --- | --- |
| The candidate archive, before promotion | Windows 11 (`sha256sum`, `gh attestation verify`) | Six files equal to `manifest.json` and `SHA256SUMS`; every file's attestation verifies (five tied to run 46826961179 on `7113a04`; the libmpv source tarball, byte-identical across runs, attested by 30 runs, the candidate's among them) |
| Preflight, `release-preflight.sh 0.9.0-beta.3 46826961179` | Windows 11 | PASSED, twice (reconciliation and step 1) |
| Promotion, Release run 46856456836 | GitHub | Success: tag and candidate the same commit; every file re-verified and attested; no build job ran; the draft verified independently |
| The published pre-release's assets | GitHub API digests against the archive | Seven of seven equal (`manifest.json`, `provenance.intoto.json`, `SHA256SUMS`, the four desktop files); public downloads 200 |
| The publication record | Windows 11, `cmp` | `published-record` byte-identical to the candidate's `manifest.json` |
| The website | `npm run build`, `npm run check-dist`; the production site | 26 pages, 71 files, 0 problems; https://reflux.rsxdevelops.dev/download offers Beta 3's three desktop files with the candidate's SHA-256, links 200 |
| Google Play | Play Console (read on screen) | 90033 on Closed testing - Alpha: sent for review, approved, **published** ("Released on Dec 2 3:43 PM", "Available to selected testers") |
| Amazon Appstore | Amazon developer console (read on screen) | Live App Test 1, `0.9.0-beta.3`, APK 90033, Fire TV only (86), "Test submitted", then **"Test in-progress"** (live; Beta 2 no longer listed) |
| CI 46845294139, `3dc8764` | GitHub | Failed only at the website's external link check: github.com answered 503 for three existing `blob/main` pages (**B-122**, external availability; the files exist) |
| The owner's acceptance | The owner, Windows 11, the candidate's installed build | Installer "1 accepted", sounds "2 accepted", motion "3 excellent and accepted" (the owner's words; not a machine result) |

**Not verified:** installing Beta 3 from Play or from Amazon's Beta Hub on a device (no tester install was made in this session).

## Beta 3 final audit (2026-12-02)

The owner's final mandate of the session. The report: [BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#final-audit). No build, test suite or device walk was run; what was run:

| Check | Environment | Result |
| --- | --- | --- |
| Branches, tag, changes since the candidate | Windows 11, Git | `beta-3` = `origin/beta-3` = `c54ba0b`, clean; `origin/main` `4d795de`, an ancestor; tag `v0.9.0-beta.3` → `7113a04`; since the candidate only documents, `tools/release/release-preflight.sh` and the publication record changed |
| The candidate archive | Windows 11, `sha256sum`, Python | `SHA256SUMS` 4 of 4; `manifest.json` 6 of 6 by hash and size; the record `cmp`-equal to `manifest.json` |
| Attestations | `gh attestation verify` | Five files: `7113a04`, run 46826961179; the libmpv source: its attestations include run 46826961179 |
| The APK | `apksigner`, `aapt2` (build-tools 36.1.0) | v2 signature, one signer, `288c3810…3b1370` = `REFLUX_UPLOAD_CERT_SHA256`; 90033, 0.9.0-beta.3, minSdk 26, targetSdk 36 |
| The GitHub release | `gh release view` | Pre-release, not draft; seven assets, digests equal to the archive's |
| Candidate CI and release runs, by job | `gh run view` | CI 46826944804: 18 of 18 success. Candidate run: build jobs success, promotion jobs skipped by mode. Promotion: the reverse |
| CI after the release | GitHub | `beta-3` 46859867822 on `c54ba0b`: 18 of 18 success. `main` 46859162393 on `4d795de`: shard 4 (Linux UI) failed at plugin resolution before any test, attempt 1 and its re-run (attempt 2), with the two jobs that depend on it; 15 others success (**B-123**). Rehearsals 46859162444, 46859867929: success |
| Devices | `adb devices` | None attached; nothing run on a device |

## Beta 3 observation period, day 0 (2026-12-02)

Read-only checks by the post-release observation session; nothing built, installed, run on a device, or changed in CI or a console. Register: [BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#verification-matrix).

| Check | Environment, kind | Result |
| --- | --- | --- |
| Repository | `git fetch`, local | `beta-3` = `703e850`, one documents commit ahead of `origin/beta-3` (`c54ba0b`); `origin/main` `4d795de`; local `main` stale at `0420a79`; tag `v0.9.0-beta.3` → `7113a04`; tree clean |
| The release | `gh release view`, hosted | Pre-release, published 2026-12-02 10:13:47 UTC; downloads 4 to 6 per asset (who: unknown) |
| CI since the audit | `gh run list`, hosted | No new runs; `main` still red (B-123) |
| B-123's cause | Job logs of CI 46856439973, 46856450360, 46859162393 (both attempts); `gh cache list --ref refs/heads/main`, hosted, static | Origin: three empty-home jobs failed to resolve the plugin live within 10:00–10:03 UTC; a failed job's home was saved and seeded shard 4 through restore-key fallback (tracker, B-123). The plugin's marker and artifact answer HTTP 200 today |
| The owner's installed build | Uninstall registry; `reflux.log`, physical Windows (read only) | 0.9.0-beta.3 installed; started twice and played on 2026-12-02 09:11–09:16 UTC without an error (O-001) |
| Crash evidence | `hs_err*` search; Windows Application log (events 1000, 1001, 30 days); WER archive, static | No `hs_err` file anywhere searched (B-061's original log is gone); six `0xc0000374` faults on 2026-11-18/19, all 0.9.31 or a development JVM, none since (B-050) |
| Devices | `adb devices` | None attached; emulators not running |

## Beta 3 observation period: the owner's approved actions (2026-12-02)

The owner's decisions: DECISIONS.md, "Beta 3 observation: the owner's decisions on the day-0 report". Register: BETA-3-OBSERVATION-REGISTER.md.

| Action | Environment, kind | Result |
| --- | --- | --- |
| Push `703e850`, `851d708` | git, hosted | Verified first: a fast-forward over `origin/beta-3` `c54ba0b`; 9 files, all Markdown (`CLAUDE.md`, `docs/`); no secret patterns (four pattern hits checked: version numbers and the word "secrets" in policy text); author the owner's identity; no AI attribution. Pushed `c54ba0b..851d708`. `main` and the tag untouched |
| B-123: cache entries | `gh cache delete`, hosted | 11440596935, 11440279609, 11439734101 (all `refs/heads/main`, 36–40 KiB Gradle homes) checked by key, then deleted; none remains. No other entry touched; no workflow change |
| B-123: re-run | CI 46859162393 attempt 3 (`gh run rerun --failed`), hosted | **Success**: run conclusion success. Linux UI shard 4 restored a healthy entry from another shard (`ui-tests[098ce22d…]-4d795de`, partial match; dependencies bundle `daeec143…`, 289 MiB) and passed (BUILD SUCCESSFUL in 25 m 43 s); "UI tests, every one once" and "All checks passed" success. `main`'s CI is green on `4d795de` |
| Android in-place upgrade 90032 → 90033 | `Reflux_Phone` **emulator**, `-read-only` | **Pass**: profiles (with a PIN, last-used kept), library, WebDAV source and sign-in, per-profile watched and favourite, the download (played offline with the server cut off), device settings kept; controller rumble reads off as F-006 intends. Detail and what it does not cover: the register, section 7. **Not a physical-device result** |
| Store consoles, read only | Google Play Console and Amazon developer console in the owner's browser (hosted, read only) | Play: Closed testing - Alpha active with 90033 (178 countries, "Available to selected testers"); "Reflux Beta" (12 users) attached; history 90031 (Nov 17) → 90032 (Nov 22) → 90033 (Dec 2); dashboard: "at least 12 testers opted-in" and "at least 12 testers, for at least 14 days" **met**, "Apply for production" offered and not pressed. Amazon: Live App Test 1, 0.9.0-beta.3, APK 90033, "Test in-progress" since Dec 2; group "Reflux", 1 tester (the owner's alias), invitation "Delivered". Nothing changed. Register, section 1A |
| Play statistics and Open testing, read only | Google Play Console in the owner's browser (hosted, read only) | Statistics Nov 4 to Dec 1 (data to Nov 30): installed audience 4 users, install base 6 devices on Nov 30, all 0.9.0-beta.2 (90032), India; **no 90033 data yet** (published Dec 2). Crashes and ANRs: 0 in 28 days. App content: nothing needing attention. Managed publishing on, nothing pending. **Open testing locked until production access.** Nothing changed. Register, section 1B |
| B-061 evidence re-read | Windows 11 development machine (physical) | Since 2026-11-25: no `hs_err_pid*.log`, no WER report for Reflux; two `RADAR_PRE_LEAK_64` diagnostics for `javaw.exe` 25.0.2 and `java.exe` 22.0.2 (not crashes, not Reflux). No new evidence |
| Android upgrade 90032 → 90033, second run | **Emulator** `Reflux_Phone` (Android 16, read-only), disposable Jellyfin 10.10.7 on `127.0.0.1:8096` (container removed afterwards) | Local folder (picker access), Jellyfin sign-in, part-watched progress and Continue Watching kept. The Jellyfin film resumed from 111 s (its burned-in clock read 00:02:14 about 20 s later), and the server recorded 141 s from a "Reflux 0.9.0-beta.3" session. The local film resumed near where it stopped. No crash or ANR. **Pass (emulator).** Not covered: Plex, a PIN on Main, store delivery, physical devices. Register, section 7A |
| Release integrity re-check and CI on `1d35f24` (2026-12-02, night) | GitHub (hosted, static): `gh release view`/`download`, the attestations API, `git` | `SHA256SUMS` = the release's asset digests = `manifest.json` (commit `7113a046…`, versionCode 90033, signer `288c3810…`) for all four desktop files; attestations present for each (SLSA provenance naming run 46826961179); tag annotated on `7113a04`, an ancestor of `main` and `beta-3`; nothing outside Markdown changed since the candidate except the preflight script and the publication record. CI 46917527313 18 of 18 success; rehearsal 46917527408 success (promotion jobs skipped by design). Not repeated: `gh attestation verify` on the files (digests unchanged since the promotion run verified them) |

## RC 1 Part 1 (2026-12-04)

On `rc-1`, from `ee955c1` (its Release workflow passed) to the commits named below. The developer's acceptance rules for this work: Linux in the Ubuntu QA VM, no manual testing (DECISIONS.md, 2026-12-04). No device serial, address or credential is recorded. Issue detail: [the tracker's reconciliation](../BETA-BUG-TRACKER.md#rc-1-part-1-reconciliation-2026-12-04).

**Automated, Windows 11 development machine (physical), full `check`.** `./gradlew check --rerun-tasks --continue` on `935c4d4` (36 min 55 s, exit 0): 1,874 tests, 44 skipped, 0 failed. core 394; design 43; library 293 (1 skipped); sources: local 6, jellyfin 77, plex 25, smb 10 (2 skipped: no SMB server), webdav 20; metadata/trakt 23; playback/mpv 64 (1 skipped); ui 649 (2 skipped); desktop/engine 61 (6 skipped: Linux-only paths); desktop/app 144 (32 skipped: real-window tests, which need `-Preflux.windowTests=true` and were not run on this PC, as it was in use; hosted CI's Linux window-test job runs them); tools/cli 7; android/app unit tests 58; Android lint, the platform-API check and the release build. The known intermittents (`PointerTest.controlsLeaveWhilePlayingAndReturnWithThePointer`, `AccessibilityTest.withoutAScreenReaderTheyStillGo`) and `SilentSourceTest` (B-107, 2 of 2) passed. An earlier `:ui:jvmTest :desktop:app:test --rerun` in the same tree showed 39 `NoClassDefFoundError`s in `ui` (`dev/reflux/library/...`): `:library` was being recompiled by another build in that tree during the run; the clean run above has none, and they are not counted as a result.

**Part 1's own tests (all in that run, all passing):** `MiniPlayerTest.theMiniPlayersCloseShowsAHeldBWhetherOrNotTheHintsAreShown` (B-125) and `…theMiniPlayersButtonsShowFocusAndHoverWithoutCrowdingTheDock` (B-126); `GamepadTest` 22 (B-127); `ControllerGlyphTest`'s three measurements (B-128, B-129); `CredentialStorageTest` 15 and `SourcesUiTest.whereSignInsCannotBeKeptTheFormSaysSoAndWhereTheyCanItSaysNothing` (A-09); `CliTest` 7 (A-10); `AudioOutputTest` 2 (B-131, B-108). Each new test failed on the code before its fix (recorded in its tracker entry).

**Static analysis (A-10).** `./gradlew detektMetadataMain detekt --rerun-tasks`, Windows: exit 0 with the adopted baselines (eight kinds of deliberate case in six modules; [QUALITY-TOOLS.md](../engineering/QUALITY-TOOLS.md)). Without the rule-set limits, `:core` alone reported 631 weighted issues (WSL2, the same commit).

**Dependency audit (A-10).** `tools/ci/dependency_audit.py` over the resolved runtime trees of `:desktop:app`, `:tools:cli` (WSL2) and `:android:app` `releaseRuntimeClasspath` (Windows), against OSV: 221 libraries. One finding: `com.google.guava:guava:33.3.1-android` (from Media3 1.11.1), GHSA-xxph-c9ww-hj94 (CVE-2026-102554, deserialisation memory exhaustion; Reflux uses no Java serialisation). Raised to 33.7.2-android by a constraint in `android/app/build.gradle.kts`; then 221 libraries, no finding. With the constraint, `:android:app:testDebugUnitTest :android:app:lintRelease :android:app:checkDebugPlatformApi :android:app:assembleRelease checkThirdPartyNotices --rerun-tasks`: exit 0. The script's own tests: 7 of 7. The audit's first run read Gradle's rich versions (`{prefer 2.1.0}`) as versions and reported two old Kotlin advisories falsely; fixed in the parser, with a test, before any result was taken.

**Coverage (A-10).** `xvfb-run ./gradlew :<module>:koverXmlReport -Preflux.coverage=true -Preflux.android=false` for 13 modules (WSL2, `935c4d4`): 81.0 % of 15,393 lines and 62.3 % of branches; per module in [QUALITY-TOOLS.md](../engineering/QUALITY-TOOLS.md#coverage-kover). The aggregate `koverXmlReport` including `ui` was stopped by its 90-minute limit (`timeout`, exit 124) while `ui`'s instrumented tests were still running, so `ui` has no figure. The 1,167 tests that finished under coverage all passed.

**Tooling tests.** `tools/ci` 51 of 51 (WSL2, Ubuntu 24.04; on Windows 7 shell-script tests cannot start `bash` with a Windows path, an environment limit, as before); `tools/release` 67 of 67; `tools/docs/check_links.py`: 0 broken after this section's links were added.

**Android, phone emulator** (AVD `Reflux_Phone`, Android 16, headless; **emulator**). The debug build (`dev.rsxdevelops.reflux.debug`) and its test APK, built from the tree after `16fa725`. The first run (`am instrument -w -r`, SwiftShader GPU) passed 14 tests, then `FormatFixtureOnDeviceTest` (it decodes every fixture format in turn) left the emulator unresponsive until the 50-minute limit. That is the emulator's software GPU under that load, not a Reflux failure, and the class was not run again in Part 1. Restarted with `-gpu host`, the rest (`-e notClass dev.reflux.android.FormatFixtureOnDeviceTest`) passed: **98 tests, 66 passed, 32 skipped by assumption, 0 failed** (672 s). The skipped tests are opt-in walks that need a wide screen or a television, a real server (Jellyfin, WebDAV), a second device, or an argument.

**Android, Google TV emulator** (AVD `Reflux_TV`, Android 16, headless, `-gpu host`; **emulator**). The same APKs; `GroupBWalkOnDeviceTest`, `PhaseTwoWalkOnDeviceTest` and `PhaseThreeWalkOnDeviceTest` (the walks that need a wide screen, which skip on the phone): **21 tests, 15 passed, 6 skipped (phone-only or keyboard-up cases), 0 failed** (345 s). The passes include a controller entering a PIN and writing a whole text on the Reflux keyboard, a remote typing on the controller's grid, Home entered from the sidebar, Start shrinking the sidebar or opening Sources, a focused card shown whole, and hints hidden. Together these cover B-128 and B-129's keyboard changes and the B2-009 and B2-017 to B2-019 paths on the television layout. Not a physical television.

**Linux desktop VM** (`Reflux-QA-Ubuntu-26.04`: VirtualBox 7.2, Ubuntu 26.04, GNOME on Wayland, Reflux through XWayland, VMSVGA with 3D, libmpv 0.41, PipeWire; driven over SSH and VirtualBox's keyboard, screenshots of the VM's own display). Builds: the Linux tarball of `d6ca128`, then of `935c4d4` (`./gradlew :desktop:app:packageDesktopArchive -Preflux.android=false` in WSL2), with a library of 5 films and a 2-episode show (H.264/AAC fixtures) added by the CLI under `de_DE.UTF-8`. Renderer every time: `linux-mpv-gl-integrated` (Skiko 0.150.1's OpenGL context, `vo=libmpv`, `hwdec=vaapi-copy`; SVGA3D).

| Check | Result |
| --- | --- |
| Launch, version line, locale (B-031) | "Reflux 0.9.0-beta.3 (`935c4d4`) started"; `de_DE.UTF-8` switched to C for libmpv; playback ran |
| Credentials without `secret-tool` (A-09) | The VM has GNOME Keyring on the bus but no `secret-tool`. The log names it ("secret-tool … is not installed … libsecret-tools"), and the Jellyfin form shows the session-only note |
| A start without a sound server (B-131, B-108, B2-002) | `d6ca128`: "did not start within 30 s", twice. `935c4d4`: the picture advanced, with no `/dev/snd` descriptor held by Reflux or anyone. After `systemctl --user start` of the server, the next episode's PipeWire stream was `[active]` |
| An outage during playback | No `/dev/snd` descriptor held. The picture froze until the server returned, then the film went on and finished (marked watched). The same freeze occurs with libmpv's default output list (a ctypes harness, `vo=null`), so it is libmpv's PipeWire output, not this change. Recorded as a limitation |
| The cause, outside Reflux | Harness against the VM's libmpv, server down: default list → `sndio`, 1 of 2 starts never began in 45 s; `pipewire,pulse,alsa` → `null`, started in 1.2 s, 2 of 2 |
| Mini-player corners (B2-005) | Rounded on the integrated renderer |
| Resize and maximise (B-130) | Home at 5 sizes: no black rows at the bottom. Playing at 4 sizes and maximised: top and bottom bars equal within 1 row (24/25, 69/69, 0/0, 93/93). Not reproduced |
| Second launch (B-103) | Still one Reflux process and one window; the launcher exited 0 |
| Dock (B2-011) | Reflux's own icon; one grouped window |
| Close (B-101) | Alt+F4: the process exited, and the unit is inactive |

The VM's idle-delay and screen-lock settings were changed for the walk and restored afterwards (300 s; lock on). **What this does not establish:** physical Linux, other desktops (Hyprland, KDE), a real GPU, or a mouse (VirtualBox gives keyboard input only; xdotool would need GNOME's remote-desktop consent, which is not granted).

**Not run in Part 1:** a physical controller (none attached), the Fire TV (not reachable), the Pad 7 and the Phone (2a) (not used), and a live Jellyfin at two addresses. These are limitations for V1.0's criteria 7 and 12.

**Hosted CI on `2ba59ab`** ([run 47298218374](https://github.com/Rifaque/reflux/actions/runs/47298218374)): every job passed except two, so **All checks passed** failed. (1) **UI tests (ubuntu-24.04, shard 4)**: 299 tests, 1 failed, `ControllerGlyphTest.theKeyboardsMarksAreCentredAndInProportionToTheirCircles` ("XBOX FACE_SOUTH off centre @1.0"). This was a fault in the test's own measurement, which saw fragments of small anti-aliased Liberation Sans text; reproduced in WSL2 with Liberation Sans and fixed (B-128's entry). (2) **Dependency audit (OSV)**: Gradle could not resolve Kover's plugin, because Maven Central answered 429 Too Many Requests (external, as in B-124); no audit ran. The Release workflow on `2ba59ab` passed ([run 47298218278](https://github.com/Rifaque/reflux/actions/runs/47298218278)).

**Hosted CI on `80e9fbd`** (the test fix above; [run 47304924783](https://github.com/Rifaque/reflux/actions/runs/47304924783)): every job passed, and so did **All checks passed**. That covers Check (Ubuntu and Windows, detekt included), the 8 UI shards and "every one once", the desktop window tests on Ubuntu, Android, the website, release tools and links, workflow lint, the secret scan, and **Dependency audit (OSV)**: 221 libraries, no known vulnerability. The Release workflow passed ([run 47304924650](https://github.com/Rifaque/reflux/actions/runs/47304924650)). No build was published.

## RC 1 Part 2, Phase One (2026-12-04)

On `rc-1`, from `11a182a` to the commits in [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life). Sections A, B and C of [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life). **Every result below is automated, on the Windows 11 development machine (physical)**, in the Compose desktop harness with simulated touch, pointer, keyboard, controller and remote input. No emulator, VM or device was used, and nothing here is a device result. No real profile's PIN was used; the harness's test profiles were.

**Section A (settings and profiles).**
- `./gradlew :ui:jvmTest --tests "*UtilityNavigationTest*" --tests "*PanelFocusTest*" --tests "*ProfileSecurityTest*" --tests "*AboutUiTest*" --tests "*InteractionContractTest*" --tests "*ProfilesUiTest*" --rerun`: the first run failed 8 tests that still looked for profile rows in Settings, or waited for a television's Profile items below the screen; those tests were rewritten to the single home, asserting the same behaviour (rename, log out, clear history, switch). Then UtilityNavigationTest 8, PanelFocusTest 3, ProfilesUiTest 16, ProfileSecurityTest 4, AboutUiTest 12, InteractionContractTest 7: all pass.
- **Negative control:** with the Profile page's links going back to `AppState.go` (the old behaviour), `UtilityNavigationTest.aPhonesProfileLeadsToSourcesAndSettingsAndBackComesBackToIt` failed ("expected [Home, Profiles, Settings] but was [Home, Settings]"); restored, it passes.
- `HandheldLayoutTest.thePhonesTopCornerIsTheUtilityAreasOneEntry` failed once with the links below the profile's settings (out of sight on 412 × 915); the links were moved above them (`e727140`); then 8 of 8.

**Section B (player).**
- `PlaybackSessionTest` 49, `PlayerControlsTest` 7, `PlayerMenusTest` 7, `SkipSegmentsTest` (core) 3: pass. `aControllerOnADesktopTakesTheSkipOfferWithUpAndOpensTheListsWithDown` failed before B-132's fix (95000, expected 150000); `commonNamesForTitlesAndEndingsAreRecognisedAndScenesAreNot` failed before B-133's ("Opening Titles": null).
- The player suites, `--tests` PointerTest, DirectionalInputTest, AccessibilityTest, TelevisionTest, ScreensTest, PlayerChromeLayoutTest, PlayerM10Test, PresentationTest, MiniPlayerTest, HintsTest, TrickplayUiTest, ChromeModelTest: first run, 5 `NoClassDefFoundError`s in PointerTest and TrickplayUiTest, an environmental failure (a compile was started in the same build folder during the run), and 2 failures from tests asserting the old Episodes list (`AccessibilityTest.whatHasNoChoiceIsAListOfActions`, `TelevisionTest.theRemoteAloneDrivesThePlayer`). The two were rewritten to the browser: the "no choice" check moved to Advanced, which still has none, and the playing episode must be the one selected radio. Rerun of the four classes: PointerTest 18, TrickplayUiTest 6, AccessibilityTest 39, TelevisionTest 5, all pass; the other eight passed in the first run (DirectionalInputTest 10, ScreensTest 23, PlayerChromeLayoutTest 3, PlayerM10Test 35, PresentationTest 17, MiniPlayerTest 21, HintsTest 1, ChromeModelTest 12).

**Section C (keyboard and PIN pad).**
- `KeyboardPlacementTest` (the C1 comparison, 16 cases in both placements): passes; its table and selected renders are in PHASE-ONE-RESULT.md, section 5, and [rc-1-part-2-phase-one/](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-phase-one).
- `TypingWalkTest.theGateKeepsItsFieldAboveThePadOnEveryScreen` (B-134): with the fix taken out (negative control), it failed on the television ("the gate's field is above the pad: 350, 285, 610, 333, the pad at 201"); with it, it passes on television, desk and phone.
- The keyboard, PIN and profile suites, `--tests` KeyboardTest, KeyboardWalkTest, AdaptiveKeyboardTest, PointerKeyboardTest, KeyboardLargeTextTest, KeyboardRendersTest, InteractionContractTest, ProfileSecurityTest, ProfilesUiTest, ProfileBoundaryTest, TypingWalkTest, KeyboardSessionTest, KeyboardLayoutsTest, SourcesUiTest: 14 classes, 89 tests, 0 failed.

**Android instrumented tests:** `PhaseTwoWalkOnDeviceTest` and `PhaseThreeWalkOnDeviceTest` updated to the new Settings and Profile; `./gradlew :android:app:compileDebugAndroidTestKotlin`: exit 0. **Not run** on an emulator or device in this phase.

**Documentation:** `python -I tools/docs/check_links.py`: 1,546 relative links, 0 broken.

**Full check.** `./gradlew check --rerun-tasks --continue` on `1a328ff` (38 min 7 s): **BUILD FAILED** on `:ui:allTests` alone, 3 of 667 UI tests. Every other module passed, and detekt passed everywhere: 1,893 tests in all, 44 skipped. By module: core 395, design 43, library 293 (1 skipped), sources local 6, jellyfin 77, plex 25, smb 10 (2 skipped), webdav 20, metadata/trakt 23, playback/mpv 64 (1 skipped), ui 667 (2 skipped), desktop/engine 61 (6 skipped), desktop/app 144 (32 skipped: real-window tests, not run with `-Preflux.windowTests=true` on this PC), tools/cli 7, android/app unit tests 58. The 3 failures were tests of the old Settings structure that the earlier focused runs had not included: `NavigationTest.aPhoneHeldUprightHasItsFourDestinationsAsIconsAlongTheBottom` asserted that Back from Sources opened from a phone's Profile goes Home, which section A changes; `QuickViewUiTest.xWithNoFilmOrShowFocusedDoesNothing` and `VisualSystemTest.theMediaAtmosphereSwitchIsAnOrdinarySwitchAndIsRemembered` waited for text Settings no longer has ("Clear watch history", "This device"). They were updated without weakening (`2a0f0c9`): NavigationTest now asserts Profile, then Home. The three classes then passed (NavigationTest 13, QuickViewUiTest 7, VisualSystemTest 10). Then `./gradlew :ui:jvmTest --rerun --continue` (49 min 23 s): 667 tests, 2 skipped, **1 failed**: `HomeEntryMatrixTest.whateverWasLeftOnHomeIsFoundAgain`, one cell of 18 ("a poster far down, back from Settings"). Focus returned to the right poster, but in 711 ms against the test's 700 ms wall-clock budget. The class then passed twice on its own (9 of 9, that cell "ok" each time), and it had passed in the full check. Recorded as [B-135](../BETA-BUG-TRACKER.md#b-135), a load-dependent intermittent; the budget was not loosened. The known intermittents of B-044 did not fail in either run.

## RC 1 Part 2, Phase Two (2026-12-05)

On `rc-1`, from `5506d14` to the commits in [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life). Unless named otherwise, **every result below is automated, on the Windows 11 development machine (physical)**, in the Compose desktop harness with simulated pointer, keyboard, controller and remote input; nothing here is a device result. The Linux results are from **containers** and the **Ubuntu QA VM** (`Reflux-QA-Ubuntu-26.04`), named as such; **no physical Linux machine was used.**

**Stage 0.** CI run 47351630063 on `5506d14`: only the dependency audit failed (Maven Central HTTP 429); the failed job's rerun passed.

**H1 (B-136).** `InteractionCollisionTest` (2): pass; both failed with the fix stashed (negative control). Renders checked by eye: the pointer's tooltips still overlap the field's rim and the dock's progress line without covering text.

**J and J3 (B-137).** `SubtitleStyleTest` (core), `SubtitleAppearanceTest` 4, `SubtitlePlacementTest` 1: pass. Negative control: with the old whole-block measurement put back, `SubtitlePlacementTest` failed ("a list opening does not move the subtitles expected:<0.17666666> but was:<0.35444444>"). `MpvEngineTest` 24 of 24 against real libmpv 0.42 on Windows, including the style properties and `sub-pos`. Android: `:android:app:compileDebugKotlin` exit 0; **not run** on an emulator or a device. The commit `47ac68f` compiled on its own in a separate worktree (`:ui:compileTestKotlinJvm :android:app:compileDebugKotlin`, the core style tests): exit 0.

**I5.** `SkipByControllerTest` 1: pass (before X was mapped in playback it failed: "expected 150000 but was 70000"). Updated, not weakened: two `PlaybackSessionTest` cases now count the Subtitles list's new last line; the bar's buttons exclude subtitle appearance, so `PlayerControlsTest` passes unchanged.

**E: the Ubuntu package.**
- Built by `:desktop:app:packageLinuxDeb` in the `reflux-linux-check` container (Ubuntu 24.04 base, Temurin 21.0.13's jpackage): `reflux-0.9.0-beta.3-linux-amd64.deb`, 82,286,972 bytes; Package `reflux`, Version `0.9.0~beta.3`, Section `video`, Maintainer `RSX Develops <support@rsxdevelops.dev>`, Depends: the runtime's derived (t64) libraries and `libmpv2`.
- **Containers**, an install test of 24 checks (install with dependencies through apt, `desktop-file-validate`, `StartupWMClass=reflux`, icons 48 to 512, no `install-desktop-entry`, licences, a start under Xvfb for 40 s, the data folder made, no per-user entry, an upgrade to a repacked `0.9.0~rc.1`, remove (program, menu entry and icons gone, data kept), purge (data kept), nothing left): **Ubuntu 26.04.1 (libmpv2 0.41) all pass; Ubuntu 24.04.5 (libmpv2 0.37) all pass; Debian 12 cannot install** (t64 names), expected and not a supported target.
- lintian 2.117: errors only of the kind every `/opt` jpackage package has (`dir-or-file-in-opt`, embedded libraries of the runtime and Skia, unstripped objects, no `/usr/share/doc` copyright or changelog); nothing about the control file, the scripts or the desktop entry. Not a gate.
- `LinuxDesktopEntryTest` 7 (3 skipped on Windows, POSIX shell), including `aRefluxInstalledByThePackageWritesNoEntryAndYieldsItsArchiveOne`. `python -I tools/release/test_release.py`: 73 OK (3 new). Website: `npm test` 74 pass (2 new); `npm run build` and `npm run check-dist`: 0 problems. actionlint on `release.yml`, shellcheck on `linux-check.sh` and the four maintainer scripts: clean.
- **Ubuntu QA VM** (VM, not physical): `apt install` was **not** done (sudo needs the developer's password). The package's payload, unpacked with `dpkg-deb -x`, started in the GNOME session (Wayland, XWayland): "Reflux 0.9.0-beta.3 (5506d14, modified) started", and the log said the archive's desktop entry was removed so the package's is shown; Home rendered. The session then locked, so the integrated renderer and playback were not exercised. The VM's earlier entry was restored and the VM powered off.
- **Physical Ubuntu laptop: not done.** No physical Linux machine was available.

**K, L, O, P1.** `HomeSuggestionsTest` (library) 5, `SmartLibraryTest` 6 (a stored layout, another profile's default): pass. `HomeChoicesTest` 5: the hero's dots, steps, wrap and pause; automatic turning after 8 s; none under reduced motion or a screen reader; a profile's hidden and moved rows stored and reset; the interface size scaling text (125 %) and kept across starts; the heart under a pointer, not a focus stop, marking the favorite. Renders at 1440 × 900 checked by eye (dots bottom right level with the buttons; the Home rows page; the heart on a hovered poster).

**The full run.** `./gradlew :core:jvmTest :library:jvmTest :ui:jvmTest :desktop:app:test :playback:mpv:test :android:app:compileDebugKotlin --continue` on the working tree of `077f37f` (37 min): core 401, library 298 (1 skipped), desktop/app 145 (32 skipped: real-window tests), playback/mpv 64 (1 skipped), Android compiled; UI 680, 2 skipped, **4 failed**, all from K and L: the hero's words were a second polite live region (`AccessibilityTest.aNoticeIsAnAnnouncementOnOneStableNode`); moving up from the rows went to the hero's dots (`HomeFocusTest.comingBackUpToTheHeroShowsAllOfIt`, `TelevisionTest.theRemoteMovesARowAtATimeAndComesBackToWhereItWas`); and the profile page's new Home entry moved the delete note below the first screen (`ProfilesUiTest.eachOtherProfileIsManagedFromItsOwnMenu_theOpenOneRenamedOnThePageButNeverDeleted`, which now scrolls to it). Fixed in `c148dd6`; those classes with HeroFocusTest and HomeChoicesTest then passed (73 tests, then ProfilesUiTest alone).

**The UI suite on `c148dd6`.** `./gradlew :ui:jvmTest --continue` (1 h 5 min 32 s): 680 tests, 2 skipped, **1 failed**: `HomeEntryMatrixTest.whateverWasLeftOnHomeIsFoundAgain`, every cell over its 700 ms wall-clock budget (836 to 1,250 ms) with focus on the right control each time ([B-135](../BETA-BUG-TRACKER.md#b-135), seen again; the run took far longer than the 37 min one before it). The class alone, `--rerun`, twice: 9 of 9 each. Not loosened.

**Hosted CI on `5142c71`** (run 47496706821): failed on two jobs. `UI tests (windows-2025, shard 1)`: `HomeEntryMatrixTest.whateverWasLeftOnHomeIsFoundAgain`, 736 and 808 ms against 700, the only UI failure of 680 ("UI tests, every one once": not run 0, run twice 0); every Linux shard passed. `Check (ubuntu-24.04)`: `MpvEngineTest.startPositionPauseSeekAndTrackSelection`, because libmpv 0.37 (Ubuntu 24.04) has no `sub-border-style` and no `sub-outline-*` (read with libmpv's own API in `ubuntu:24.04` and `ubuntu:26.04` containers: 0.37.0 refuses both, "property not found"; 0.41.0 takes them); the test now checks whichever form the engine has and passes on 0.42 (Windows). The Release workflow (run 47496706838) passed, including "Linux archive and Ubuntu package".

**B-138, the matrix's time.** Measured, not load: at `5506d14` the cells take about 350 ms (two runs), at `c148dd6` about 1,250 ms; the breakdown is in [B-138](../BETA-BUG-TRACKER.md#b-138). Fixed later the same day (below).

**Documentation:** `python -I tools/docs/check_links.py`: 1,575 relative links, 0 broken.

### Phase Two, continued (2026-12-05)

**Hosted CI on `1228f18`** (run 47502606861): Check passed on Ubuntu 24.04 and Windows (the libmpv 0.37 subtitle test fixed); `HomeEntryMatrixTest` failed in one Windows UI shard (615 ms), and the Android job could not resolve the Kover plugin (the plugin repository). The rerun of the failed jobs passed.

**B-138, the cause.** Windows 11 (physical), the UI harness, the test's one case with each cell's time and the frames drawn before focus entered printed by a change not committed, two alternating runs each: `5506d14` 15 frames (medians 307 and 300 ms), `1228f18` 24 and 25 frames (431, 448 ms). Taken away one at a time without effect: the turning, the dots, both, the hero's hover and focus hooks, the crossfade, the card's heart, the session's shuffle (24 to 24.5 frames each). The suggestions cut to the featured work: 15.5 frames. Inside `homeModel`: the suggestions 171 ms a read, their cards 20 ms; the rest was a second entry lookup per suggestion. Fixed in `4f07d41`: 16 frames, medians 304.5 and 303 ms. The overview read the new way equalled the old lookup's on all 324 suggestions read. `HomeEntryMatrixTest`, `HomeChoicesTest`, `HomeFocusTest`, `AccessibilityTest`, `TelevisionTest`, `SmartLibraryTest`: 64, all pass. The hero's crossfade: `HomeChoicesTest.theHerosPictureFadesFromTheOldSuggestionToTheNew` measures the old picture's share a quarter of the way through a step, 0.71; with the old crossfade put back, 0.005, and the test fails.

**Hosted CI on `4d32722`** (run 47510290742): every job passed, all eight UI shards included. **On `3ffafc9`** (run 47516424237, with the timing log's fix, B-140 and these records): every job passed; the Release workflow (run 47516424227), with the `.deb` job, passed. The run on `b5fbf7e` was cancelled by the push after it.

**B-140, Downloads.** `DownloadsUiTest` 8: pass, including `aPageThatCannotBeReadSaysSoAndTriesAgain`; with the old page put back that test fails (the storage failure escaped the page's read unhandled).

**B-139, the playback timing log.** `PlaybackTimingLogTest` (real libmpv 0.42, Windows 11): pass, not skipped. The playback measurements (Ubuntu QA VM: **VM**; Windows: **physical**) are in [PLAYBACK-SYNC-INVESTIGATION.md](../engineering/PLAYBACK-SYNC-INVESTIGATION.md#7-measurements): no drift and no progressive loss reproduced in 30 minutes on either; not run on Android, Android TV or Fire TV.

**E, the `.deb` in the Ubuntu QA VM** (`Reflux-QA-Ubuntu-26.04`, **VM, not physical**; Ubuntu 26.04, GNOME on Wayland, libmpv 0.41). The package built in the `reflux-linux-check` container from `601508d` and again with the timing log's fix (`188f240`), installed with `apt-get install` (the developer's password given for the session, passed on standard input, written nowhere):
- `dpkg -s reflux`: `install ok installed`, version `0.9.0~beta.3`; `/usr/share/applications/reflux.desktop` with `Exec=/opt/reflux/bin/Reflux`, `Icon=reflux`, `StartupWMClass=reflux`; 5 icons in hicolor.
- Started from its menu entry (`gio launch` in the GNOME session): the window and the dock's icon are the package's (screenshot taken in the VM); the log says "Reflux's desktop entry: removed …/reflux.desktop, an archive's, so the package's entry is the one shown", and the archive's entry was gone.
- Playback through the interface (Search, the film, Play) with `linux-mpv-gl-integrated` in the log ("libmpv render API into Skiko 0.150.1's OpenGL context, vo=libmpv, hwdec=vaapi-copy,auto-copy-safe"); a 30-minute film played to its end, and a 5-minute 4K one (the investigation, section 7).
- Found and fixed before the playback: with `REFLUX_PLAYBACK_TIMING` on, the first package ended at Play (`ClassNotFoundException: java.lang.management.ManagementFactory`; `188f240`).
- `apt-get remove`: `/opt/reflux`, the menu entry and the icons gone, the package in `rc` state; `apt-get purge`: the package gone. Reflux's data (`~/.local/share/reflux`, 184 MB, the library) kept through both.
- Restored afterwards: the archive's own entry, GNOME's screen lock and idle delay; the VM powered off. Left in the VM: the test media under `~/b139`, the local source's folder `~/b3/media/Films` (made for the test) and `~/deb-check`.
- **Physical Ubuntu laptop: not done** (no physical Linux machine). Ubuntu 26.04 is verified in the VM only.

**D, the Windows installer:** not run. Running Setup here would change the development machine's installed Reflux, its uninstall entry and shortcuts; Windows 11 Home has no Windows Sandbox. The Inno Setup script's rules were read (the data folder refused, an open Reflux waited for, the old version kept aside until the update finishes).

## RC 1 completion (2026-12-05)

On `rc-1`, from `d6f8ce8` to `503115b` and the documentation commit after it ([PHASE-TWO-RESULT.md, section K](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life)). Unless named otherwise, **every result below is automated, on the Windows 11 development machine (physical)**, in the Compose desktop harness with simulated pointer, keyboard, controller and remote input. `adb devices` listed nothing: **no Android phone, tablet or Fire TV, and no emulator run in this pass.** No physical Linux machine; the Ubuntu QA VM was not used in this pass.

**P3, Steam (B-070).** `SteamShortcutsTest` 9 (Steam's binary format read and written back byte for byte; the non-Steam app id; adding keeps every other shortcut and places the artwork; adding twice keeps the one shortcut and its play time; removing takes out only Reflux and its images; nothing changed while Steam runs; every account; nothing touched without Steam; a file not in Steam's format refused, not rewritten) and `SteamSettingsTest` 2: pass. (The desktop suite's count is the full run's, below.) A read-only probe of this machine's real `shortcuts.vdf` (370 bytes, one shortcut, Steam not running): read and written back byte for byte identical. Reflux was **not** added to that library, and nothing was seen in a Steam client (Big Picture, a Steam Deck): pending.

**I3, an 8BitDo on Linux (B-142).** `GamepadTest` 25: pass, with two new cases (the layout, and the reader against a sysfs fixture: capabilities `7fff00000000 0 0 0 0`, vendor `2dc8`). Negative control: with the reader's old standard numbering put back, both fail ("button 1 as on Windows expected:<FACE_SOUTH> but was:<FACE_WEST>"; "expected:<[FACE_WEST]> but was:<[FACE_NORTH]>"). **No physical 8BitDo on Linux.**

**Performance (B-141, B-143).** `ScreenEntryPerformanceTest` (`-Preflux.perf=true`), B-006's 11,000-file library, the figures and method in [PERFORMANCE-AUDIT.md](../engineering/PERFORMANCE-AUDIT.md). Seven runs; the machine's load was not controlled (the library's scan took 13 to 23 s), so before and after are paired runs one after the other with only the fixes taken out. Paired: a 50-episode show's page 832 / 767 to 633 / 545 ms (cold / warm), its model 580 to 222 ms, `identificationStatus` 359 to 12 ms; Home 807 / 708 to 554 / 507 ms, its model 515 to 347 ms. The player is the slowest screen after, about 1.08 s cold and 0.75 s warm, unchanged. `IdentifyTest` 4 (a show's corrected state added): pass; the `library` tests: 298 pass.

**H2 to H4, the focus audit (B-144).** `CollisionAuditTest` (a desk at 100 % and 150 %) and `CollisionAuditDevicesTest` (a television by remote, a tablet and a phone by controller), with every focus ring drawn in a probe colour (`FocusRingProbe`) and read from the frame. The first runs found, and the marked renders showed, the seven kinds in B-144; each fix was rerun until the audit passed. Two earlier versions of the detector were discarded because their findings were wrong: diffing against the frame before a move counted a scroll's moved text and an earlier ring's pixels as a ring, and a lifted control's bounds were taken before its lift. Both classes fail on any finding; in both full UI runs of 2026-12-06 (on `6015e17`) they passed on every layout with no findings, about 3 min 15 s each. Controls that show focus by their own fill or glow rather than a ring are listed in the matrix (`ui/build/collision/matrix.txt`), not counted as findings; the matrix is appended to by each run, so its totals are not one run's.

**G, the largest text (B-145).** `AccessibilityTest.everyOtherPageSurvivesTheLargestTextSize` (Shows, Identify, Sources, Profiles, Settings, About at a font scale of 2, 360 × 780 and 1440 × 900): pass; its renders looked at. Negative control: with the old rows put back it fails ("settings: "Online metadata & artwork" is cut short … 1 lines at most"). A first version of the check (`isLineEllipsized`) passed on the old rows too: Skia's text does not report it, so the check reads `didOverflowHeight`.

**B-139.** Continued, not reproduced: no tester log, no physical Linux machine with VA-API, no device; no change to video synchronisation, the audio backend or hardware decoding ([the investigation, section 9](../engineering/PLAYBACK-SYNC-INVESTIGATION.md#9-rc-1-completion-pass-2026-12-05)).

**D, the Windows installer:** not run, for the reasons in Phase Two (it would change the installed Reflux; no Windows Sandbox on Windows 11 Home). **E's physical laptop check:** not done.

**The full run (2026-12-06).** `./gradlew check :ui:jvmTest --continue` on `6015e17` (B-146's fix; 39 min 13 s): **1,948 tests, 45 skipped, 1 failed**. core 401; library 298 (1 skipped); design 43; ui 697 (3 skipped, **1 failed**); desktop app 158 (32 skipped: the window tests, not asked for); desktop engine 61 (6 skipped: Plex and the media matrix are not configured here); playback/mpv 64 (1 skipped); sources: Jellyfin 77, Plex 25, WebDAV 20, SMB 10 (2 skipped), local 6; Trakt 23; the CLI 7; Android unit tests 58; lint passed. The failure was `HomeChoicesTest.theHerosPictureFadesFromTheOldSuggestionToTheNew` on its precondition: an intermittent of the test, not of the crossfade, corrected in `503115b` ([B-138](../BETA-BUG-TRACKER.md#b-138), the correction); its class then passed, and the test alone 20 runs of 20. `503115b` changes only that test; the suite was not run again whole after it.

Before it, on the same day:
- the full run on `36024ea` failed `EpisodeVersionsUiTest.theVersionsAreBeneathTheEpisodeOnAPhone` every time: a mouse's press lost near the phone's bar, [B-146](../BETA-BUG-TRACKER.md#b-146), found by it and fixed in `6015e17` with a test that fails without the fix. With the fix, `:ui:jvmTest` alone passed whole (697 tests, 3 skipped, 0 failed; 40 min 50 s).
- the same run's twelve live Jellyfin failures in the desktop engine were the live test server not answering ("server unreachable", "HTTP connect timed out"); it answered afterwards, and `:desktop:engine:test --rerun-tasks` passed every live Jellyfin test (61 tests, 6 skipped, 0 failed). The run above passed them too.

**Hosted CI.** Run 47578852176 on `741a176` (pushed 2026-12-06) **failed**: every Windows job passed; on ubuntu-24.04, (1) shard 1's `DetailActionsLayoutTest.withAFingerAllFourActionsStillSitOnOneLine` failed, a regression from B-144 on Linux's wider text, [B-147](../BETA-BUG-TRACKER.md#b-147), fixed in `a00cb0c`; (2) the focus audit's desk and television walks reached the harness's 5-minute limit on the slower runner, so `51e8408` split each walk in two (browsing; the other pages) and asked for 10 minutes each (that limit never applied, below); (3) shard 4 could not resolve the Kover plugin (the plugin repository, as on run 47525606647). **Run 47585355132 on `9d1e0e4`** (attempt 1): **every job passed**, "All checks passed" included: Check on Ubuntu (4.9 min) and Windows (6.6 min), the 8 UI shards (Ubuntu 31.4, 44.8, 51.8, 33.6 min; Windows 20.2, 21.4, 28.1, 17.1 min) and "every one once", the desktop window tests on Ubuntu, Android, the website, release tools and links, workflow lint, the secret scan and the dependency audit. The Release workflow (run 47585355156) passed. **Run 47590404990 on `8ddf857`** (documents only) **failed**: (1) the focus audit's desk at 150 % (both halves) and the television's other pages failed on time, "After waiting for 5m", no finding among them: `runDesktopComposeUiTest` (Compose 1.12.1) keeps the JVM's 5-minute default (`kotlinx.coroutines.test.default_timeout`) on its outer `runTest` and gives `testTimeout` only to the inner one, so the 10 minutes never applied, and run 47585355132 passed because each half finished inside 5. The walk is now six tests per layout, two screens each (30 in all, the same twelve screens and checks), and the harness's ineffective `timeout` argument is removed; locally (Windows 11, physical) all 30 passed with no findings, the longest in 29 s. (2) `TypingWalkTest.aPinByEachInput` timed out once on windows-2025 waiting for a wrong PIN to be refused, [B-148](../BETA-BUG-TRACKER.md#b-148); alone, locally, 10 runs of 10 pass. (3) the Linux desktop window tests could not resolve the Kover plugin (the plugin repository again). Every other job passed; the Release workflow (run 47590404965) passed. **Run 47597930825 on `6291d7d`** (the six-part walks, `4013b25`): attempt 1, every job passed but Ubuntu UI shard 4, which could not resolve the Kover plugin before any test ran (the plugin repository); attempt 2 of the failed jobs passed, so **every job passed**, the audit's 30 parts on ubuntu-24.04 and windows-2025 included. The Release workflow (run 47597930789) passed.

## RC 1 Part 2 close-out, Windows (2026-12-06)

On `rc-1` at `e4f6cb1` and the commits after it. Each result names its environment.

**Android on-device suite (physical devices, automated).** The debug build and its tests from `e4f6cb1`, `am instrument -w -r dev.rsxdevelops.reflux.debug.test/androidx.test.runner.AndroidJUnitRunner`, the three devices at once, no opt-in arguments (so the cases that need a PIN, a live Jellyfin or WebDAV server skip themselves):

| Device | Kind | Tests | Failed | Skipped | Time |
| --- | --- | --- | --- | --- | --- |
| Nothing Phone (2a), Android 17 | Physical, USB | 99 | 0 | 31 | 914 s |
| Xiaomi Pad 7, Android 16 (debug build reinstalled first, with the developer's agreement, which cleared its PIN; HyperOS's install prompts accepted on the device) | Physical, USB | 99 | 0 | 26 | 840 s |
| Fire TV Stick 4K Plus, Fire OS (Android 11) | Physical, network | 99 | 6 | 32 | 897 s |

The Fire TV's six failures (`ActivityRecreationOnDeviceTest`, "the activity came back"; five `GroupBWalkOnDeviceTest` cases, "Timed out waiting for Home") were the device's screensaver, a full-screen advertisement activity, coming over Reflux during the run. With the screensaver off (`settings put secure screensaver_enabled 0`) the two classes were run again: **8 tests, 0 failed, 2 skipped**. The setting was put back to 1 afterwards. Not a Reflux fault; the Part 4 plan runs the Fire TV with the screensaver off and restores it.

**I1 and I2, a controller on a phone and a tablet (simulated, Compose desktop harness).** New `HandheldControllerAuditTest`, six tests: a phone (412 × 915, its bottom bar) and a tablet (1180 × 820, its rail), a platform whose loudness is the device's own and which keeps copies and docks video, as Android's does. On each of Home, Movies, Shows, Search, Downloads, Sources, Profile, Settings, a film's and a show's details, Quick View and the player: a D-pad press gives something focus; a 19-press walk keeps focus and every focused control on screen; the walk reaches more than one control; B from a stacked page (details, Quick View, the player by way of its lists and the mini-player, RT closing that) comes back to something that takes focus. **Pass**, all six (229 s). In hosted CI (run 47616508514 on `2c14eeb`) the tablet's stacked pages reached the harness's 5-minute limit on ubuntu-24.04 (83 s locally; Linux runs about three times slower): the test was too long, not a finding. It was split into twelve tests of two screens each, as the focus audit was; the checks are unchanged; locally all twelve pass, the longest 53 s, under load. Reached: phone Home 15, Movies 14, Shows 6, Search 11, Downloads 5, Sources 6, Profile 14, Settings 9, film 10, show 9, Quick View 3 controls, the player's lists 7 lines across 4 lists; tablet 12, 13, 9, 9, 7, 12, 11, 11, 6, 13, 3, and the same 7 lines. The first runs failed on the test's own fixture (no copies kept, so no Downloads; a desktop's volume keys in the player), not on Reflux; the player's lists move a highlight of their own, not toolkit focus (INPUT_MODEL.md: the player is worked by its keys), and the test follows that highlight. The rings themselves (whole, covering nothing) remain `CollisionAuditDevicesTest`'s. Not covered by automation: rotation, the system's navigation and overlays, and a physical controller on the phone and tablet, which remain for a hand-held check.

**D, the Windows installer (VM, `Reflux-QA-Windows-11`; not a physical machine).** The installer and the zip were built locally from `e4f6cb1` (the working tree held documentation and test changes only), with the pinned Inno Setup 7.1.1 (`tools/release/inno_setup.py`) and the pinned libmpv: `reflux-0.9.0-beta.3-windows-x64-setup.exe`, SHA-256 `7803c586491e5a0c6209cfdba9fdf963b98450256d273fdb1a9c0c5d8ccb2f28`; `reflux-0.9.0-beta.3-windows-x64.zip`, `86ed72582334801785ad4c79c2e14cfd3f3ee3fb8ac007f67f6c1afeaa199b4d`. (The Release workflow's rehearsal on `e4f6cb1`, run 47607110770, passed, but a rehearsal uploads only libmpv, not the installer.) For the upgrade check, Beta 3's published installer, SHA-256 `579f6abf9d5a094920f21ef099f5648c34e356a54db742c7245021f9329bd61c`, matching its release's SHA256SUMS. The VM: `Reflux-QA-Windows-11`, VirtualBox 7.2.22, Windows 11 Home (10.0.26300) from the developer's ISO by unattended install, 4 vCPU, 8 GB, 80 GB disk, EFI with Secure Boot, TPM 2.0, VBoxSVGA, NAT; created 2026-12-06, no other VM touched.

*The VM's setup.* Windows setup hung once with a black screen for about 46 minutes after the firmware (no display mode set, four virtual CPUs busy, no disk writes); with 3D acceleration off it went on to the desktop (VM log and a screenshot kept: [00-setup-hang-3d-on.jpg](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/00-setup-hang-3d-on.jpg)). The VM now runs with **3D acceleration off**. VirtualBox's guest control could not sign in to this guest ("The specified user was not able to logon on guest"), so the checks ran as scripts on a VirtualBox shared folder (Q:), started by typed keystrokes, with the guest's screen captured by VirtualBox (`screenshotpng`); the scripts are in [rc-1-part-2-windows-vm/scripts](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/scripts). A live snapshot failed at the end of saving memory (`VERR_VM_UNEXPECTED_UNSTABLE_STATE`) and left the VM suspended and unresponsive to every command; its process was ended, which powers the VM off like a pulled plug. The snapshot **"clean, before Reflux"** was then taken powered off (Windows 11 Home 10.0.26300, Guest Additions 7.2.22, no Reflux). The setup ISO's three unattended files are deleted and the medium unregistered. The answer file Windows copies to `C:\Windows\Panther` inside the guest still holds the test account's password; it is a throwaway password for this VM only and is written nowhere in the repository.

*Results* (Part 4 plan, section 3; the guest's account `tester`, a standard per-user setup; evidence in [rc-1-part-2-windows-vm](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm), logs in its `logs/`):

| # | Check | Result |
| --- | --- | --- |
| 3.1 | Fresh install | **Pass (silent):** exit 0; `%LOCALAPPDATA%\Programs\Reflux`; HKCU entry Reflux, 0.9.0-beta.3, RSX Develops; `Reflux.lnk` in the Start menu; no desktop shortcut (`logs/a.txt`, `a-install.log`). The interactive wizard was run over an installed copy (3.7, 3.9), not on a clean one: **interactive fresh install not checked** |
| 3.2 | First launch | **Pass:** Reflux opened on its first-run page ([02](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/02-first-launch.png)); `%LOCALAPPDATA%\Reflux
eflux.log` written, "Reflux 0.9.0-beta.3 (e4f6cb1, modified) started"; Settings shows "Version 0.9.0-beta.3" |
| 3.3 | Identity | **Partial:** taskbar button with Reflux's icon ([02](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/02-first-launch.png)); started by its path, so grouping under the Start-menu shortcut (B2-001) **not checked** |
| 3.4 | Playback | **Partial:** a 3-minute H.264/AAC test film from the shared folder played (its counter 11 → 22 in ten seconds, [04](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/04-playing-11s.png), [05](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/05-playing-22s.png)); Space paused it (0:31, [06](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/06-paused.png)); Escape docked it in the mini-player, paused ([07](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/07-mini-player.png)). Software decoding (the VM has no GPU); the log saw a two-channel audio output, sound itself not heard; Playback details not opened |
| 3.5 | Settings, Profile, Sources, Downloads | **Partial:** each opened by keyboard ([08](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/08-downloads.png) to [11](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/11-profile.png)); a folder source added through Windows' folder picker ("media · 1 movie"); Controller rumble off by default. A profile PIN and a download **not checked** |
| 3.6 | Keyboard, focus, window | **Partial:** Tab and the arrows reached the first-run button, Play, and the sidebar; the focus ring whole on each. Mouse, resize, maximise and full screen **not checked** |
| 3.7 | Upgrade | **Partial:** Beta 3's published installer (`7113a04`, started and seen in its log), then this one over it silently: exit 0, same folder, the installed files set aside in `.previous` and removed, the library kept, no questions (`logs/e.txt`, `e-over.log`). Both carry the package version 0.9.33, so Setup took this as the same version again (its mode 2), not as a newer one; **an update to a higher version not checked** |
| 3.8 | Downgrade | **Not checked:** needs two builds of different version codes; versions change only when the developer asks |
| 3.9 | Running Reflux | **Pass:** silently, exit 7, "Reflux is open. Close it, then run setup again. Nothing was changed." (`b-running.log`); with windows, "Reflux is open … Setup never closes it for you", and after Reflux was closed, Try again installed ([14](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/14-wizard-reflux-is-open.jpg) to [16](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/16-wizard-ready.jpg)). The silent uninstaller with Reflux open: exit 1, nothing removed (`logs/open-uninstall-second-pass/`) |
| 3.10 | Uninstall | **Pass (silent):** exit 0; the program folder, the HKCU entry and the Start-menu shortcut gone; `%LOCALAPPDATA%\Reflux` kept (`logs/c.txt`, `c-uninstall.log`). The interactive uninstaller's message naming the data folder **not seen** |
| 3.11 | Reinstall | **Pass:** exit 0; Reflux started with the kept library ([12](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/12-reinstalled-library-kept.png)) |
| 3.12 | Scaling and contrast | **Not checked** |

Also seen: opened from the wizard's last page, Home was blank with "Scanning" for about 35 seconds before the library showed ([17](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/17-opened-from-wizard-scanning.png), [18](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/18-opened-from-wizard-library.png)); the library's folder is on a VirtualBox shared folder, and earlier launches showed the library at once. Recorded, not investigated.

**B-026 reproduced (VM).** `taskkill /im Reflux.exe`, which asks *both* Reflux processes to close, the windowless launcher too, ended the application within seconds, but its launcher stayed, without a child, for the more than six minutes it was watched (four threads, 12 MB), and it kept the installer and the uninstaller from running ("Reflux is open"; `logs/b026-first-pass/`). Alt+F4 on the window, and a close sent to the application alone, ended both processes every time (three times). See [B-026](../BETA-BUG-TRACKER.md#b-026).

**Verdict for D:** the installer installs, opens, plays, refuses while Reflux runs, replaces the same version over Beta 3's installation, uninstalls keeping the library and reinstalls, in a clean Windows 11 VM. Interactive fresh install, Start-menu grouping, sound, PIN and download, mouse and window states, an update to a higher version, the downgrade refusal, and scaling and contrast remain, for Part 4.

**Hosted CI on `e4f6cb1`** (documentation only): run 47607110745 failed only on the website's link check, trakt.tv answering automated requests with 403 (other jobs' Kover resolution failures passed on re-run). The developer decided to leave trakt.tv out of the link check (DECISIONS.md, 2026-12-06); `website/scripts/check-links.mjs` now lists it among the hosts not asked, and locally `npm run check-links` checked 29 external links, 3 not asked, 0 broken.

**P3, Steam (Windows development machine, physical; the real Steam client).** With the developer's approval, an isolated copy (the zip built from `e4f6cb1`, its own `REFLUX_HOME`) was added to Steam, launched from it, kept across a Steam restart, removed, added again and removed; the everyday installation and its data were unchanged, and Steam's files were left as they were found. Pass for checks 4.1 to 4.6 of the Part 4 plan; 4.7 (Steam Input) not checked, no controller attached. Detail: [B-070](../BETA-BUG-TRACKER.md#b-070).

**Hosted CI on `2c14eeb`, `85b335a` and `8c684c9`.** `2c14eeb`: Release passed; CI failed on two UI jobs: the new handheld audit's tablet test reached the harness's 5-minute limit on ubuntu-24.04 (split into two-screen tests in `85b335a`), and `PageMotionTest.aPosterGoesWithTheViewerOnASlowMachine` failed once on windows-2025 ([B-149](../BETA-BUG-TRACKER.md#b-149), not reproduced locally). `85b335a`'s runs were cancelled by the next push. `8c684c9`: Release run 47621597832 passed; CI run 47621597887 failed first only on Kover's plugin resolution (ubuntu-24.04 Check) and **passed on re-run** (attempt 2), every UI shard included.

**Full local suite on `85b335a`** (Windows development machine, physical): `./gradlew check :ui:jvmTest --continue`, BUILD SUCCESSFUL in 55 min 47 s; 1,986 tests, 45 skipped, 0 failed (ui 735, core 401, library 298, desktop/app 158, sources/jellyfin 77, playback/mpv 64, desktop/engine 61, android/app 58, design 43, sources/plex 25, metadata/trakt 23, sources/webdav 20, sources/smb 10, tools/cli 7, sources/local 6). The VM's snapshot was saving at the same time, so it is not a timing measurement.

**Performance re-run (Windows development machine, physical, idle: the VM powered off, about 6 % CPU before the runs; `c31175c`).** `ScreenEntryPerformanceTest -Preflux.perf=true`, two runs, both passed; B-006's 11,000-file library scanned and read in 8.9 s and 7.4 s (13 to 23 s in the audit, under load). Cold / warm (median of 3) ms, run 1 then run 2, beside the audit's "after" ([PERFORMANCE-AUDIT.md](../engineering/PERFORMANCE-AUDIT.md)):

| Screen | Run 1 | Run 2 | Audit, after |
| --- | --- | --- | --- |
| Home | 381 / 404 | 424 / 364 | 554 / 507 |
| Movies | 503 / 293 | 450 / 323 | 623 / 349 |
| Shows | 206 / 190 | 188 / 241 | 292 / 282 |
| Search, opened | 553 / 204 | 438 / 204 | 692 / 324 |
| Search, results | 356 / 122 | 300 / 104 | 429 / 165 |
| Quick View, a film | 728 / 531 | 176 / 529 | 951 / 710 |
| Details, a film | 744 / 586 | 665 / 596 | 906 / 729 |
| Details, a 50-episode show | 535 / 524 | 505 / 504 | 633 / 545 |
| Sources | 422 / 206 | 359 / 207 | 478 / 283 |
| Settings | 234 / 221 | 220 / 207 | 297 / 289 |
| Profiles | 447 / 246 | 272 / 235 | 517 / 307 |
| Player, a film | 1,097 / 597 | 574 / 594 | 1,091 / 757 |

Model reads, median: a 50-episode show's details 134 and 147 ms; a film's 43 and 42 ms; Home 263 and 231 ms. Every screen is at or below the audit's figures; the difference is the idle machine as much as the code (no code changed since), so these are a baseline for Part 3 and 4, not a new finding.

## RC 1 Part 2 completion pass, Windows (2026-12-06, second pass)

Starting point: `rc-1` at `2cbd626`, equal to `origin/rc-1`, the working tree clean but for an untracked `tools/ci/__pycache__/`. Hosted runs on `2cbd626`: CI run 47629674200 **passed** (every job, both UI matrices); its Release run 47629674197 was **cancelled** by the workflow's concurrency group when the re-run of `c31175c`'s Release (run 47629427436, attempt 2) started after it; that re-run **passed**. Each result below names its environment.

**B-026, cause established and fixed (VM `Reflux-QA-Windows-11`; not a physical machine).** The VM froze once about 100 s after a headless start (guest heartbeat lost, its clock stopped; VirtualBox runs it through Hyper-V's platform, VT-x being unavailable); it did not answer an ACPI shutdown and was powered off and started again, after which it ran for the rest of the pass. Probes and scripts: [rc-1-part-2-windows-vm/scripts/b026](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/scripts/b026); logs and screenshots: [logs/b026-cause-and-fix](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/logs/b026-cause-and-fix). Every probe lists each `Reflux.exe` (PID, parent, path, command line, start time, threads, working set), its top-level and message-only windows with any message box's text, the installer's own in-use test on `Reflux.exe`, `jvm.dll` and `libmpv-2.dll`, and each process's exit time and code; each wait is bounded, and anything left is ended with `/f`.

| Way of closing (idle, installed build of `e4f6cb1`, JDK 21's launcher) | Application | Launcher |
| --- | --- | --- |
| Alt+F4 (`WM_SYSCOMMAND SC_CLOSE`); `WM_CLOSE` to the window; `taskkill /pid` of the application | ended 0.8 to 1.4 s, code 0 | ended with it, code 0 |
| `taskkill /f` of the application; of the launcher | ended at once | ended at once (the job ends the application) |
| `taskkill /pid` of the launcher; `taskkill /im Reflux.exe`; `WM_CLOSE` to the launcher's hidden window alone | **ended 0.09 to 0.16 s later, by the job** | **stayed, behind two "GetMessage() failed. System error [1400]" boxes, holding `Reflux.exe`** |

Cause, from jdk21u's `WinLauncher.cpp` and the matrix: the launcher restarts itself as a second process in a kill-on-close job and pumps a message loop filtered to a hidden window; a close sent to it destroys the window, the loop fails, the job ends the application, and the error is shown in message boxes. Detail and the fix: [B-026](../BETA-BUG-TRACKER.md#b-026). The fix (`desktop/app/build.gradle.kts`, `windowsLauncher`) takes the launcher of a pinned Temurin 25's jpackage with `win.norestart=true` (JDK-8340311), and keeps the Temurin 21 runtime: Reflux is one process.

- **Prototype:** JDK 25's launcher with the restart (no `win.norestart`): the same failure (`proto-restart.txt`). With `win.norestart=true`: one process; every graceful way, `taskkill /pid` and `/im` included, ended it in 0.75 to 1.0 s with code 0 (`proto-norestart.txt`).
- **The fixed build** (installer from `2cbd626` plus the fix, SHA-256 `3c40f42582c80bd1bbff396547b0f5d2ac346835385af18e27f7fbfcbb7888d0`), installed over the installed copy, exit 0; `Reflux.exe` FileVersion 0.9.33, FileDescription Reflux; `app/Reflux.cfg` begins `[Application]`, `win.norestart=true`.
- **Regression check** `tools/release/check_windows_lifecycle.ps1` on the fixed archive: 9 of 9, twice (0.58 to 1.48 s); on the same archive with JDK 21's launcher back: fails, "2 Reflux processes, not one". It runs in the Release workflow's Windows job from this commit on.
- **During playback** (the guest's own library, a 3-minute H.264 film, libmpv loaded in the one process): `taskkill /pid` while playing, 1.27 s; `taskkill /im` paused in the mini-player at 1:38, 1.12 s, and reopened Reflux offered "Continue watching, 1 min left"; Alt+F4's close while playing at about 2:43, 0.78 s, and the film reopened marked watched. Each code 0, nothing left.
- **Task Manager's End task** on Reflux (Windows 11 26300): ends it forcibly (exit code 1) in about a second; nothing left, files free. Not one of the failing paths.
- **Installer protection kept:** with the fixed Reflux running, Setup exit 7 and the uninstaller exit 1, Reflux untouched and nothing removed; once it had ended (`taskkill /pid`, 0.81 s), Setup exit 0.
- **Not done:** the hung-engine close (5 s patience); End task on the old build; any physical Windows machine (Part 4).

## RC 1 Part 2, D: Windows qualification in the VM (2026-12-06)

Every result here is from **`Reflux-QA-Windows-11`** (VirtualBox, Windows 11 Home 10.0.26300, a clean install restored from its "clean, before Reflux" snapshot; **a VM, not a physical machine**), driven from the host by VirtualBox's keyboard and screenshots and by scripts on the shared folder, never on the developer's desktop. The build is the installer of `2cbd626` with B-026's fix (SHA-256 `3c40f425…888d0`), and from the B-150 check on, the installer built with B-150's fix (SHA-256 `a1632c20…8804f`). Scripts: [`scripts/d2/`](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/scripts/d2); logs and screenshots: [`logs/d2/`](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/logs/d2) (screenshots scaled to 1280 wide and stored with a 256-colour palette, the high-contrast ones unchanged).

| Item | Result | Evidence |
| --- | --- | --- |
| Interactive fresh install | **Pass.** The wizard by keyboard: the per-user folder, the Start-menu shortcut on and the desktop shortcut off by default, "Reflux is ready"; HKCU's entry DisplayName Reflux, DisplayVersion 0.9.0-beta.3, Publisher RSX Develops; the log "Installation process succeeded" | `i01`–`i03`, `interactive-install.log`, `before.txt`, `after-install.txt` |
| Start-menu identity | **Pass.** Search shows Reflux with its icon; it starts as one process (`Reflux.exe`, its parent Explorer); the jump list names Reflux; pinned to the taskbar and started from the pin, one taskbar button | `i04`–`i07`, `diag.txt` |
| Sound | **Pass at the audio-session level.** A 3-minute H.264 film with AAC sound: Reflux's Core Audio session active, peak 0.0696, mean 0.0664, above zero in 40 of 40 samples; paused, the session inactive and the peak 0. Playback details: "Sound: The original, decoded here". Not heard by a person (VirtualBox's recording had no audio track: its driver attaches only at start) | `sound-meter-playing.txt`, `sound-meter-paused.txt`, `s01`–`s04` |
| Profile and PIN | **Pass.** Guest added with its own history (Main's Continue Watching and watched mark not on Guest's Home); a PIN set, entered masked; after logging out the chooser shows Guest locked; a wrong PIN refused ("That's not the PIN. Try again."), the right one opens | `p01`–`p08` |
| Download | **Pass, against a loopback server.** A throwaway Jellyfin 10.10.7 in a Docker container on the host, reached from the guest through VirtualBox's NAT (not a remote server). While the same film was in the folder source, no download was offered (by design, `OfflineModels.kt`); with the folder out of the library: Download, the "Watch offline" sheet, "On this device"; the file `downloads\dc02db90e1af248e2.mp4`, 1,727,455 bytes; with the server stopped the downloaded copy is "The only one available right now" and plays. The container and its volume were removed afterwards | `dl01`–`dl06`, `download-on-disk.txt` |
| Mouse | **Pass.** The speed list, Advanced, Playback details, Play, the full-screen button, leaving full screen and closing the player, by pointer; the wheel scrolls a page | `s03`, `s04`, `w04`, `w05`, `mouse.txt` (its notes mark three early calls the helper itself got wrong) |
| Maximise, full screen | **Pass.** Win+Up and a double-click on the title bar maximise; F and the button enter full screen; the end of the film and the button leave it, back to maximised; the title bar's Restore and a second double-click restore | `w01`–`w03`, `b150-maximised-by-title-double-click.png`, `window.txt` |
| Resize | **Partial.** The first window was taller than the work area at 1024 × 768 100 % and at 150 %, its title bar above the screen: [B-150](../BETA-BUG-TRACKER.md#b-150), fixed and verified here. Resizing by the corner with the pointer works. Above 100 % the window can be dragged to 600 × 400 at 150 %, below Reflux's 900 × 600: [B-152](../BETA-BUG-TRACKER.md#b-152), open, low (pages scroll; one fix tried and reverted) | `b150-*.png`, `b152-*.png`, `window.txt`, `b152-build.txt` |
| 150 % and 200 % | **Pass with B-150's fix.** 150 % at 1920 × 1080 and 200 % at 2560 × 1440 (Windows offers at most 175 % at 1920 × 1080), each applied live with Reflux open: it re-lays out sharply and keeps its size in device-independent pixels; a fresh start at each fits the work area (64,34 to 1216,639 in 1280 × 672). Afterwards the guest was set back to 100 % at 1024 × 768 | `sc01`–`sc07`, `window.txt` |
| High contrast | **Pass.** With a Windows contrast theme turned on, Reflux on coming to the front raised secondary text from 180 to 213, the cards' edge from 96 to 116 and the sidebar's from 44 to 58; with it off again, back to 180, 96 and 44 | `hc01`–`hc03` |
| Installer safety | **Pass.** With Reflux open: Setup silent exit 7 and the uninstaller silent exit 1, nothing changed (the B-026 pass); interactively, the uninstaller says Reflux is open ([B-151](../BETA-BUG-TRACKER.md#b-151): its text asked for "Retry" under Windows 11's "Try again"; fixed in source), Cancel and Alt+F4 on the box abort and leave everything; with Reflux closed, Try again asks "Remove Reflux from this PC?" with No the default, then removes it and says the library stays in `%LOCALAPPDATA%\Reflux`; the program folder, the uninstall entry, the Start-menu shortcut and the taskbar pin are gone, the data folder (library, downloads) kept. Reinstalled with the B-150 build: exit 0; it opened at Guest's PIN gate, the profiles and PIN kept, and `downloads` still on disk (not opened in the interface) | `u01`–`u05`, `interactive-uninstall-*.log`, `after-interactive-uninstall.txt`, `b150-install.log` |
| B-026's regression check | **Pass.** On the B-150 archive, 6 of 6 (0.76 to 0.90 s, code 0); also passed in the Release workflow on `7c9faad` (hosted runner) | `b150-build.txt` |
| A higher-version update; the downgrade refusal; the version collision | **Not run.** Each needs an installer with a version other than `0.9.0-beta.3`; choosing even a throwaway one is the developer's decision ([VERSIONING.md](../release/VERSIONING.md)) | — |
| A physical Windows machine | **Not run.** The development machine is in use and its installed Reflux is not to be touched; Part 4 | — |

**The full local suite** on `7c9faad` (Windows 11 development machine, physical): `./gradlew check :ui:jvmTest --continue --rerun-tasks -Preflux.android=true`, BUILD SUCCESSFUL in 49 min 45 s, 1,986 tests, 45 skipped, **0 failed**; B-149's `PageMotionTest.aPosterGoesWithTheViewerOnASlowMachine` among those that passed. `WindowSizeTest` (B-150) on the working tree: 3 of 3; with the old bound, 1 fails.

**Hosted runs.** On `7c9faad`: Release run 47641415923 passed ("Reflux closes as one process", 6 of 6, on the hosted windows-2025 runner); CI run 47641415930 failed on attempt 1 only in "UI tests, every one once", which could not resolve the Kover plugin from the plugin repository, and passed on attempt 2 (failed jobs re-run). On `7bbde51` (B-150's fix and this record): Release run 47648213740 passed; CI run 47648213747 failed on attempt 1 only in the dependency audit, the same plugin resolution, and **passed on attempt 2** (failed jobs re-run): every job, both UI matrices included.

**Devices (2026-12-06).** `adb devices` listed only the Fire TV Stick 4K Plus, asleep with its display off; the Nothing Phone (2a) and the Xiaomi Pad 7 were not attached. F's walk on devices and I1/I2 with a physical controller are left for the developer to make possible (the devices attached, the television on); nothing was run on the Fire TV.

## RC 1 Part 2, D: the version-dependent installer checks (2026-12-06 to 07)

**Environment:** `Reflux-QA-Windows-11` (VirtualBox 7.2.22 on Hyper-V's platform, Windows 11 Home 10.0.26300; **a VM, not a physical machine**), carried on from the section above (not restored from the snapshot: its installed Reflux and data, made in D, were the starting point). Evidence: [rc-1-part-2-windows-vm/logs/rc1q](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/logs/rc1q) (logs, inventories, screenshots `v01` to `v16`); scripts: [scripts/rc1q](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/scripts/rc1q).

**The qualification build (local only, never published).** The developer authorised `1.0.0-rc.1` as a temporary version for these checks only (2026-12-06; not a release candidate). Built from `rc-1` at `7ea83b3` with the build's existing override, `gradlew -Preflux.version=1.0.0-rc.1 -Preflux.iscc=<pinned Inno Setup 7.1.1> :desktop:app:packageWindowsInstaller :desktop:app:packageDesktopArchive`; `gradle.properties` unchanged (`reflux.version=0.9.0-beta.3`), no tag. Copied to the VM as `QUALIFICATION-ONLY-reflux-1.0.0-rc.1-*`.

| File | SHA-256 | Identity |
| --- | --- | --- |
| `reflux-1.0.0-rc.1-windows-x64-setup.exe` | `c9ab316e7198699ba049f0336c14ec692fe0817e06e27d3b824b3fc09234103d` | Setup: ProductVersion 1.0.0-rc.1, FileVersion 1.0.61, "Reflux Setup", RSX Develops |
| `reflux-1.0.0-rc.1-windows-x64.zip` | `fff155d972c3048311d8bb5d536c80e760e857673eeab3dcf5a45073be2dcb68` | `Reflux.exe` 1.0.61 (JDK 25 jpackage's launcher, 501,760 bytes); `Reflux.cfg` begins `[Application]` / `win.norestart=true` (B-026); runtime Temurin 21.0.12.1 (Eclipse Adoptium); `build-identity.properties` commit `7ea83b3`, `RefluxBuild.VERSION` 1.0.0-rc.1; `MainKt.windowSize` present (B-150) |
| Beta 3's published installer | `579f6abf9d5a094920f21ef099f5648c34e356a54db742c7245021f9329bd61c` | The GitHub release asset `reflux-0.9.0-beta.3-windows-x64-setup.exe` (its digest matches), package version 0.9.33 |

Reflux's own log names the running build: "Reflux 1.0.0-rc.1 (7ea83b3, modified) started" ("modified": the checkout had an untracked `tools/ci/__pycache__/`, nothing tracked changed). The data: two profiles (Main; Guest with a PIN), three sources (a folder, out of the library; a Jellyfin server, now unreachable; Downloaded), one completed download (1.7 MB), two watch states; `library.db` schema 8 (Beta 3's: no migration since).

| Check | Result | Evidence |
| --- | --- | --- |
| **Version collision** (same package version, different builds) | **Behaves as designed; recorded.** Beta 3's published installer (0.9.33) over the RC build from D (`0ea3040`, also 0.9.33): "Reflux is already installed. This is the version you have. Install it again…", button "Install again"; it then replaced the RC code with Beta 3's (the JDK 21 launcher, 449,024 bytes, no `win.norestart`) and said "Version 0.9.0-beta.3. Your library and settings are as you left them." Data kept (the same rows; `library.db` fingerprint equal but for scan times). Setup cannot tell two builds of one version apart: the reason every release must change the version. Reflux's log shows the same collision earlier: builds of `2cbd626` and `7c9faad` both started as "Reflux 0.9.0-beta.3". Same build again (1.0.0-rc.1 over itself, silent): mode 2 ("again"), exit 0, `library.db` unchanged | `v01`, `v02`, `1-collision-beta3.log`, `inv-0-start.txt`, `inv-1-beta3.txt`, `6-again.txt` |
| **Higher-version update** (Beta 3 → 1.0.0-rc.1, interactive) | **Pass.** "Update Reflux. From 0.9.0-beta.3 to 1.0.0-rc.1. Your library and settings stay as they are." (mode 1); "Reflux is ready. Version 1.0.0-rc.1." Same folder; `.previous` gone; 277 files, all in the new manifest, none left from Beta 3. Registry DisplayVersion 1.0.0-rc.1; the Start-menu shortcut to the same `Reflux.exe`; no desktop shortcut. `library.db` byte-identical before and after the update, the download file unchanged. Started from the Start menu: About "Version 1.0.0-rc.1"; the first window bounded (B-150); Sources as before; Guest still locked, opened with its PIN, its film watched, its download listed ("1 on this device") and played with the server down | `v04`–`v13`, `2-upgrade.log`, `inv-2-upgraded.txt`, `fp-*.txt`, `left-2-upgraded.txt`, `reflux-2-upgraded.log` |
| **Downgrade refusal** (Beta 3 over 1.0.0-rc.1) | **Pass (silent); warning (interactive), by design.** Silent: exit 7, "Reflux 1.0.0-rc.1 is installed, and this is an older one (0.9.0-beta.3), which may not open the newer one's library. Nothing was changed. To install it anyway, add /ALLOWDOWNGRADE."; `Reflux.exe` unchanged. Interactive: "This is an older Reflux. You have 1.0.0-rc.1; this is 0.9.0-beta.3…", buttons "Install anyway" (the default) and "Cancel"; Cancel left the installation and data exactly as before (inventory identical). `/ALLOWDOWNGRADE` and "Install anyway" were not exercised | `v14`, `4-downgrade.txt`, `4-downgrade-silent.log`, `5-downgrade-interactive.log`, `inv-5-after-downgrade.txt` |
| **B-151** in a packaged uninstaller | **Pass.** See [B-151](../BETA-BUG-TRACKER.md#b-151) | `v-b151-box.png`, `v15`, `v16`, `7-uninstall-running.log`, `8-b151.txt`, `8-uninstall.log` |
| Reinstall after uninstall | **Pass.** Silent, exit 0, 1.0.61, the kept data | `9-final.txt`, `9-reinstall.log` |
| Normal shutdown | **Pass.** Alt+F4 ended Beta 3 and 1.0.0-rc.1 (no Reflux process left), and `taskkill /pid` without `/f` ended 1.0.0-rc.1 in B-151's run | `inv-*.txt`, `8-b151.txt` |
| B-026's lifecycle check on the qualification archive | **Not conclusive in this VM.** From 21:45 on 2026-12-06 the VM stalled for up to 520 s at a time (VirtualBox: "Guest seems to be unresponsive", "Giving up catch-up attempt"; it runs on Hyper-V's platform, NEM, VT-x being unavailable); windows took minutes to appear and closes were not processed within the check's bounds. Run 1: 2 of 6 passed, 4 failed on time-outs. A clean shutdown and cold start did not stop the stalls (233 s at the next load). Every round in which the guest was responding passed within 0.98 to 5.61 s with exit code 0. The same check on `7ea83b3` passed 6 of 6 on the hosted runner (Release run 47654056246, 0.49 to 0.56 s), and 9 of 9 twice plus 6 of 6 in this VM earlier the same day | `9-final.txt`, `10-display-run1-stalled.txt`, `10-display.txt`, `vbox-stalls.txt` |

The interactive downgrade warning's default button, "Install anyway", is filed as [B-154](../BETA-BUG-TRACKER.md#b-154) (low, open). The VM was shut down from inside the guest (`shutdown /s`, after its display timeout was put back to 300 s and 180 s) on 2026-12-07; its snapshot "clean, before Reflux" is unchanged.

**Hosted runs on `7ea83b3`.** Release run 47654056246 passed, its "Reflux closes as one process" 6 of 6. CI run 47654056152 failed on attempt 1 only because shard 1 could not download the Kover plugin (an infrastructure failure, which then failed "UI tests, every one once" and "All checks passed"); its failed jobs were re-run and attempt 2 passed every job.

## RC 1 Part 2: the Xiaomi Pad 7 and B-153 (2026-12-07)

**Environment:** Xiaomi Pad 7 (HyperOS, Android 16), **physical**, USB adb; the debug build of `rc-1` (`dev.rsxdevelops.reflux.debug`, built from `7ea83b3` with the changes below) installed over the existing debug build, its data kept; Main has no PIN. A GameSir G7 Pro was paired over Bluetooth during the runs (the developer's; it was touched once during the first full run, which nonetheless passed).

- **The on-device suite** (`am instrument`, all 31 classes): the first attempt, with the test build of 2026-12-06, ended at once with "Process crashed" before any test (its cause was not captured). `PhaseTwoWalkOnDeviceTest` alone then ran 11: 6 passed, 4 skipped (television only), 1 failed: `searchKeepsItsNavigationAndBackTellsTheKeyboardFromLeaving` did not find the "Not seen yet" quick find, which on this tablet in landscape was under the system keyboard, below two recent searches (screenshot `p2-search-placeholder`). A test fault: the walk now puts the keyboard away when the quick find is not in view, as it already did on short screens; it then passed. The full suite then passed: **OK (99 tests), 26 skipped by assumption (television, or a device or server not present), in 939 s.**
- **B-153** ([tracker](../BETA-BUG-TRACKER.md#b-153)), the developer's report that a controller is "overly sensitive" on Android. `StickOnDeviceTest` sends a held left stick (pushed right, reported every 16 ms for 1.5 s, then let go) through the whole input pipeline. **Before the fix:** 21 system `KEYCODE_DPAD_RIGHT` presses reached Reflux, the first at once (a second move for the one push) and 20 repeats, about 14 a second. **After:** none; `StickDirectionsTest` (JVM) 5 of 5.
- **The suite on the fixed build** (100 tests, `StickOnDeviceTest` added): 99 passed, 26 of them skipped by assumption; 1 failed, `GroupBWalkOnDeviceTest.withTheKeyboardUpWhatIsReportedIsWhereItIs` (B-096's walk), and failed again twice alone: "Not seen yet" was under the keyboard in all six rounds, below the recent searches the walks themselves had left ("zzqx", "jung", "juniper"). It had passed in the first full run, before the Search walk added one. A test fault, as in the Search walk: the walk now clears the recent searches first with the page's own Clear; `GroupBWalkOnDeviceTest` then passed twice, 7 of 7.
- **Not done on the Pad 7:** I1 and I2 with a physical controller (the audits are simulated: `HandheldControllerAuditTest`); the developer's own report of the GameSir's feel is what found B-153, and the fixed build is on the tablet for them to feel again. Television (Fire TV, Google TV emulator) not run with B-153's fix.

**After B-153's fix, on `0ebee43`.** The full local suite (Windows 11 development machine, physical): `./gradlew check :ui:jvmTest --continue --rerun-tasks -Preflux.android=true`, BUILD SUCCESSFUL in 45 min 30 s, 1,994 tests, 45 skipped, 0 failed. Documentation links: `tools/docs/check_links.py`, 1,945 relative links, 0 broken. Hosted: CI run 47693825634 and Release run 47693825635 passed on the first attempt.

**Part 3's QA scripts** (WSL2 Ubuntu 24.04.4, **a VM, not the physical laptop**): `linux-inventory.sh`, `make-sync-media.sh` and `physical-linux-gate.sh` pass `sh -n`/`bash -n` and print their usage with `--help`; the inventory ran to the end (exit 0) and names no user or host; `make-sync-media.sh OUT --short` (ffmpeg 6.1.1) made all eight files of the matrix, 20 s each, and their `SHA256SUMS`, in 35 s.

## RC 1 Part 2: the controller on Android after a touch, B-155 (2026-12-07)

**The report.** The developer, Xiaomi Pad 7 (physical) with a GameSir G7 Pro, the debug build of `0ebee43`, a fresh installation: the D-pad and the stick did not navigate, A did nothing on Home, Y did not open the navigation, Settings could not be walked; LB/RB, LT, Search's keyboard and the player worked. Investigation, cause and fix: [B-155](../BETA-BUG-TRACKER.md#b-155) (and its effect on [B-153](../BETA-BUG-TRACKER.md#b-153)).

**Environment.** Xiaomi Pad 7 (HyperOS, Android 16), **physical**, USB adb; the GameSir G7 Pro paired (its D-pad reads as `ABS_HAT0X/Y`, its buttons as keys: `getevent -p`, `dumpsys input`). Controller input in the tests is **injected** through the whole input pipeline (`UiAutomation.injectInputEvent`: joystick positions for the hat and stick, `SOURCE_GAMEPAD` keys for the buttons), not pressed by a hand. Google TV emulator `Reflux_TV` (Android 16, **emulator**) for televisions. The debug build's data on the Pad 7 was cleared (`pm clear`) for the fresh-installation walk; the store build was not touched.

**The cause, measured** with `ControllerNavigationOnDeviceTest` (5 tests) against three builds installed in turn on the Pad 7:

| Build | Result |
| --- | --- |
| `7ea83b3` (before B-153) | 2 of 5 pass: the left stick's two, through the directional keys the system made from motions Reflux left unhandled. The D-pad after a touch gives nothing focus, A and Y nothing, Settings not walked |
| `0ebee43` (B-153) | 0 of 5 |
| B-155's fix | 5 of 5 |

**The fresh installation** (`FreshInstallControllerOnDeviceTest`, a cleared debug build, after a touch): the D-pad's first press lands on "Choose a folder", the next on "Connect a server or share"; A opens "Add media" and the D-pad moves there; B comes back to "Connect a server or share" (before the fix: to the navigation's Home, after "Add media" had started on its Back button, from which Down went to the navigation); A on "Choose a folder" opens the system's folder picker (`com.google.android.documentsui`) and Back returns to Reflux with focus on it; RB and LB change destination and back; the D-pad walks Settings; LT hides the hints and shows them again: **pass**.

**Suites on the fix.**
- Pad 7, the whole on-device suite (34 classes, `ControllerNavigationOnDeviceTest` and `FreshInstallControllerOnDeviceTest` added): **OK (106 tests)**, 23 skipped by assumption (television only, or a device or server not present), 1,089 s.
- `Reflux_TV` (emulator), the walks and television classes (`GroupBWalk`, `PhaseOneWalk`, `PhaseTwoWalk`, `PhaseThreeWalk`, `Television`, `PlayerWalk`, `QuickViewTiming`, `Stick`, `ControllerNavigation`): **OK (33 tests)**, 13 skipped (handheld only). A first attempt over the whole suite ended when the emulator itself crashed (exit 139, SwiftShader) in `GroupBWalkOnDeviceTest` after 18 passes; its restart found the half-added source that crash left (`Invalid URI: test://walkb`, 24 setup failures); with the debug build's data cleared the run above passed. Both are the emulator's, not Reflux's.
- Windows 11 development machine (physical): `./gradlew :ui:jvmTest :android:app:testDebugUnitTest --continue` on the fix (1 h 1 min): UI **736 tests, 0 failures, 3 skipped**; Android unit tests 63, 0 failures.
- JVM: `ControllerInputModeTest` 1, `DirectionalInputTest` 10, `HandheldControllerAuditTest` 12, `FocusEntryTest` 3, `HomeFocusTest` 6: pass.

**Not done.** A hand on the GameSir: the feel of the D-pad and of a held stick on the tablet after the fix, and a physical television, are the developer's to check (I1, I2).

## RC 1 Part 2: B-154, the older-version warning's default (2026-12-07)

**Change.** On the welcome page shown over a newer Reflux, Cancel is the default button and has focus; Next ("Install anyway") is the default everywhere else; silent installs unchanged ([B-154](../BETA-BUG-TRACKER.md#b-154)).

**Checked.** Windows 11 development machine (physical): `WindowsInstallerScriptTest` 1, pass; `:desktop:app:packageWindowsInstaller` with the pinned Inno Setup 7.1.1 compiler built `reflux-0.9.0-beta.3-windows-x64-setup.exe` (95,879,612 bytes; a local build, not a release artifact).

**The packaged warning (Windows QA VM `Reflux-QA-Windows-11`, VirtualBox, Windows 11; a VM, not physical; 2026-12-07, host idle).** Restored to "clean, before Reflux"; the local `1.0.0-rc.1` qualification build installed silently (exit 0, `Reflux.exe` 1.0.61); then this build, `201a33af0ee52cd4…` (SHA-256 prefix), run interactively. Script and log: [scripts/rc1q/b154.ps1](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/scripts/rc1q/b154.ps1), [logs/rc1q/b154.txt](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/logs/rc1q/b154.txt).
- The welcome page "This is an older Reflux" ("You have 1.0.0-rc.1; this is 0.9.0-beta.3 …") shows Cancel with the focus ring ([capture](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/19-b154-older-warning-cancel-focused.jpg)): **pass**.
- Enter: Setup closed; `Reflux.exe` still 1.0.61 with the same hash: **pass**.
- Opened again, Alt+I (Install anyway): installed; the finish page says "Version 0.9.0-beta.3. Your library and settings are as you left them." with "Open Reflux" the default ([capture](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-2-windows-vm/20-b154-install-anyway-ready.jpg)); `Reflux.exe` 0.9.33: **pass**.
- 1.0.0-rc.1 installed again, then this build with `/VERYSILENT /SUPPRESSMSGBOXES /NORESTART`: exit 7, `Reflux.exe` unchanged: **pass** (silent refusal unchanged).
- The VM was shut down afterwards; its snapshot was not changed.

## RC 1 Part 2: the phone, B-155's follow-up and B-156 (2026-12-07)

**Environments.**
- **Nothing Phone (2a)**, **physical**, USB adb: model A142, Android 17 (SDK 37), 1084 × 2412 at 420 dpi. The debug build (`dev.rsxdevelops.reflux.debug`, 0.9.0-beta.3) installed beside the store build, which was not touched; the debug build's data (earlier test artifacts only, 9.2 MB) cleared for a fresh installation. Controller input is **injected** (`UiAutomation`, as on the Pad 7); no controller was paired with the phone.
- `Reflux_Phone` (1080 × 2400, Android 16) and `Reflux_Tablet7` (1920 × 1200, Android 16): **emulators**.
- Xiaomi Pad 7: disconnected after the B-155 run above; not used here.

**Phone emulator, first attempts (environment).** With the host under load (a game running) and 2 cores, a whole-suite run ended with 22 failures: `com.android.systemui` stopped responding (`am_anr … executing service com.android.systemui/.SystemUIService, waited 20044ms`), and its "isn't responding" dialog covered the screen; a second attempt with the host idle and 4 cores crashed the emulator itself (exit 139, SwiftShader) after 72 passes. Neither is evidence about Reflux; both are recorded, not counted.

**Phone emulator, real failures (2).** In the runs that were not covered by the dialog, two `ControllerNavigationOnDeviceTest` cases failed on the phone layout, and both were Reflux's:
- "A after a touch focused … Profile and settings at 915,88": A was handed to the control Android focused by itself on leaving touch mode ([B-155, follow-up](../BETA-BUG-TRACKER.md#b-155)). Logged: the platform's focus was reported, and A cleared it as if chosen before the page's start could replace it. Fixed: A on such focus shows the page's start and chooses nothing.
- "the D-pad reached the film; focus on Shows at 561,2175": Right, Right from the hero went Play → Details → the bottom bar's Shows, then, with that blocked, the top bar's Profile and settings ([B-156](../BETA-BUG-TRACKER.md#b-156)). Fixed: neither bar is entered by Left or Right.
- The test's Y step assumed a rail or sidebar; on a phone Y has no move (`toggleNavigation` is null without side navigation), and the test now checks that it moves nothing there.

After the fixes, `Reflux_Phone` (`-gpu host`): `ControllerNavigationOnDeviceTest` **OK (7 tests)**. `Reflux_Tablet7`: `ControllerNavigationOnDeviceTest`, `FreshInstallControllerOnDeviceTest`, `StickOnDeviceTest`: 8 of 9, then the failure (`afterATouchAControllerPlaysAFilmAndComesBackToIt`, "Timed out waiting for Play focused on arrival", 8 s) passed alone twice: an intermittent on the emulator, watched; it passed on the Pad 7 (physical).

**The physical Phone (2a), the whole on-device suite** (34 classes) on the fixes: **108 run, 76 passed, 31 skipped, 1 failed**, 930 s. The failure, `TelevisionOnDeviceTest.aFolderChosenByItsPathBecomesALibraryThatPlaysAndSurvivesItsStorage` (a 15 s wait timed out), passed alone twice; seen once, not reproduced, and in code these changes do not touch. Skipped by assumption: television only (5), wide layouts only (5), no live Jellyfin or WebDAV server named (5), runs a host asks for (measurements, stress, two devices, a walk: 10), no TV provider (4), the decoder check this device's resource manager answers (1), and a library description that needs shows (1). Passed among them: the fresh installation by controller after a touch (empty Home's two ways in, "Add media", the system's folder picker and back, LB/RB, Settings, LT), `ControllerNavigationOnDeviceTest` (7: D-pad, stick, A, Y, Settings, a held stick's repeat and release, playback by controller before, during and after, turning the screen), Search on a phone with the system keyboard, the player's walks and accessibility, activity recreation, offline downloads, rotation of a playing film (`VideoGeometryOnDeviceTest`), and the haptics default (off).

**A second change on the way (television emulator).** With A's rule as first written, the `Reflux_TV` walk `PhaseTwoWalkOnDeviceTest.onATelevisionAControllerWalksEveryPageWhateverTheLibrary` failed ("Timed out waiting for the Reflux keyboard"; it passed before): after RB to Search, Android's own focus was still marked as not chosen, and A "started" the page by focusing the field that already had focus, instead of opening the keyboard. A now does this only when starting the page moves focus; where focus already is the page's start, A acts on it as before. Then `PhaseTwoWalkOnDeviceTest` on `Reflux_TV`: OK (11 tests, 4 skipped).

**On the final code** (all three fixes):
- **Phone (2a), physical**, the whole suite: 108 run, 76 passed, 31 skipped, **1 failed**, 1,452 s: `PhaseOneWalkOnDeviceTest.theLibrarysSignNeverCoversALabelOrAField` ("Movies: the sign 'Scanning Walk library' … covers Walk Film 526 at Rect(726, 0 - 1042, 307)", a card scrolled up under the top row while the library was being scanned). It passed in the first phone run and twice alone afterwards; a third run alone did not end within 25 minutes and was stopped. Not caused by these changes (which touch focus, not layout or scrolling), seen once, and recorded here as an intermittent to watch.
- `Reflux_Tablet7` (emulator): `ControllerNavigation`, `FreshInstallController`, `Stick`, `GroupBWalk`: OK (16 tests).
- `Reflux_TV` (emulator): `GroupBWalk`, `PhaseOneWalk`, `PhaseTwoWalk`, `PhaseThreeWalk`, `Television`, `Stick`, `WatchNext`, `Playback`, `Offline`, `PlayerAccessibility`: OK (40 tests, 12 skipped); Watch Next's three cases passed on the emulator's TV provider.
- **Fire TV Stick 4K Plus, physical**, network adb (AFTMA08C15, Fire OS on Android 11, SDK 30, 1920 × 1080; its address is not recorded; the debug build's data, test artifacts only, cleared): the same classes and `ControllerNavigationOnDeviceTest`: **OK (47 tests, 20 skipped)**, 1,263 s; the remote and controller walks ran with injected keys. `StoragePermissionOnDeviceTest` (new): the storage question denied through the system's own dialog, Reflux says it needs the permission and opens nothing; allowed, its folder view opens: **OK (1 test)**.
- JVM, the focus, handheld, Search and keyboard classes (24 classes): 132 tests, 0 failures.

**Start-up on the Phone (2a)** (`am start -W`, cold, the debug build, which is not optimised): 1,956, 1,642 and 1,412 ms.

**JVM:** the focus and handheld classes (`CardFocus`, `ControllerFeel`, `ControllerInputMode`, `DetailsFocus`, `DirectionalInput`, `FocusEntry`, `FocusPatience`, `HandheldControllerAudit`, `HandheldLayout`, `HeroFocus`, `HomeFocus`, `Navigation`, `PanelFocus`, `QuickViewFocus`, `UtilityNavigation`) on the fixes: 93 tests, 0 failures (Windows 11 development machine).

**Not done on the phone.** A controller in hand (none was paired). Permission denial does not apply to a phone (folders come through the system's picker; the storage question is a television's, checked on the Fire TV above), nor do deep links (Watch Next is a television's launcher).

## RC 1 Part 2: the developer's controller check and the closing evidence (2026-12-07)

**The developer's own check (physical, by hand; not automated evidence).** A GameSir G7 Pro, starting each time from a touch on the screen, on `3c4a875`'s debug build. No issue found on any device.

| Device | Checked | Result |
| --- | --- | --- |
| Xiaomi Pad 7 (physical) | From a touch the controller takes focus; the D-pad and the left stick through Home's items; A opens, B comes back; Y between the sidebar and the page; a held stick repeats at a comfortable pace and stops when let go | Pass |
| Nothing Phone (2a) (physical) | From a touch the controller takes focus; the D-pad and the left stick through Home's items, Left and Right at a row's end staying in the page (B-156); A opens, B comes back; a held stick repeats and stops when let go | Pass |
| Fire TV Stick 4K Plus (physical) | The controller's focus after a touch where one applies; the D-pad and the left stick through Home's items; A opens, B comes back; a held stick repeats and stops when let go | Pass |

Y between a sidebar and the page was checked on the tablet only (the phone has no side navigation; on the television it was not part of this check). With the injected-input results above, this closes [B-153](../BETA-BUG-TRACKER.md#b-153), [B-155](../BETA-BUG-TRACKER.md#b-155) and [B-156](../BETA-BUG-TRACKER.md#b-156) and I1 and I2. The keyboard and the PIN pad were checked by hand at the same time (B2-013, B2-014; [the decision](../decisions/DECISIONS.md#2026-12-07--rc-1-part-2-complete-od-4-b2-013-and-b2-014-resolved)).

**Hosted runs on `3c4a875`** (the last commit that changes a build input; the commits after it change only documentation):

| Workflow | Run | Result |
| --- | --- | --- |
| CI | 47810455042 | Success on attempt 2. Attempt 1: `Check (ubuntu-24.04)` failed after 15 s, Gradle unable to fetch the Kover 0.9.11 plugin (`Plugin [id: 'org.jetbrains.kotlinx.kover', version: '0.9.11'] was not found`); every other job resolved it. Infrastructure, not a regression; the failed job re-run passed |
| Release | 47810455055 | Success (candidate build; promote, draft and verify skipped by design) |

B-149 was not seen in either run.

## RC 1 Part 3, first session: physical Linux (2026-12-08)

**Environment: physical Linux.** The developer's laptop: Ubuntu 26.04.1 LTS (kernel 7.0.0-44) on an external SSD, GNOME 50.1 on Wayland (Reflux through XWayland), Intel Core Ultra 7 255HX, 30 GiB; Intel Arrow Lake (`i915`, Mesa 26.0.8, iHD 26.1.2, `renderD129`, the internal panel) and NVIDIA RTX 5060 Laptop (595.99.02, `renderD128`, the external display); PipeWire 1.6.2; libmpv2 0.41.0. Not a VM. The `.deb` built on the laptop from `b338c38`, then `5e2b2a2`. The record of every check, its result and its evidence is [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-3-physical-linux-qualification); the evidence is in [rc-1-part-3-linux/](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-3-linux).

| What | Result |
| --- | --- |
| Package (A1 to A14 except A8) | Install, menu and dock identity, data, upgrade (test-only `0.9.0~beta.2` → `0.9.0~beta.3`), remove, purge and reinstall with the data kept: pass. lintian: two script warnings RELEASE.md does not list (B-157, Low). A8 not run |
| C1, 30 min untouched, H.264 1080p 23.976 windowed, `vaapi-copy` on Intel | 0 dropped frames, A/V offset ≤ 0.017 ms, correction constant, memory and render time flat, longest gap between draws 83 ms: **pass**. B-139 not reproduced |
| Hardware decoding, 8 files (H.264 to 2160p60, HEVC 8- and 10-bit, AV1; AAC, AC-3 5.1, E-AC-3 44.1, Opus), 20 s each | All `vaapi-copy` on Intel, 0 drops; NVIDIA's decoder idle (B-104 verified). The 5 to 10 minutes C4 to C10 ask for were not run |
| Standalone libmpv, 10 min (C16) | Within 0.007 ms, one burst of 9 output drops |
| B-158: the screen locked 5 min 27 s into the film (found here) | Fixed (`5e2b2a2`); verified on the laptop: Reflux's idle inhibitor held while playing, the screen saver never activated in C1's 30 minutes; `LinuxIdleInhibitorTest` 4 of 4 on the live session |
| GameSir G7 Pro, USB (`3537:109c`, `xpad`), by the developer's hand | Glyphs, every mapping, the keyboard, player, mini-player, unplug and replug, no rumble by default: pass. No 8BitDo (not run) |
| B-159: fixed dots in the picture (found here) | Open, High: with the integrated renderer and Intel `vaapi-copy` on HEVC 10-bit films, 5 of 8 and 3 of 10 plays; none with mpv's own window, with software decoding, or with Mesa's compression off; Intel's decoding bit-identical to software |
| Automated, `5e2b2a2`, CI's fonts, no windows | `:desktop:app:test` 166, `:playback:mpv:test` 64: 0 failures. The full `check` and the desktop window tests were not run |

Not run in this session (the results' section 12 lists them): A8, B5 (full screen), B6, C2, C3, C13, C14, D3 to D6, most of E and F, most of G.

## RC 1 Part 3, second session: the bounded closeout, physical Linux (2026-12-08)

**Environment: physical Linux**, the same laptop and session as the first. "Automated" means a script or the window harness run on that laptop (not a VM, not a container). The final `.deb` and tarball from `94b14f4` (clean). The full reconciliation and every deferral with its reason: [RC1-PART-3-RESULTS.md, section 13](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-3-physical-linux-qualification).

| What | Result |
| --- | --- |
| B-159 located | In Reflux's own window pixels (x11grab of its window alone during a dashed Jellyfin play), and in libmpv's per-playback picture texture (they survived Reflux's frame texture being made again) |
| B-159 mitigated (`641935e`, `opengl-pbo=yes`) | About 1 dashed play in 41 to 46 with it, about 13 in 44 without (the developer's plays of Jellyfin films); in force and Intel still decoding (read from the engine); 0 of 54 captured local plays dashed in automation; cost +15 points of one core on 4K HEVC 10-bit only. **Open, High**, by the developer's decision |
| B-157 | Resolved by documentation (RELEASE.md); lintian on `94b14f4` gives exactly the documented set |
| A8 tarball to package | Pass: the package's Reflux removed the tarball's per-user entry; `library.db`'s tables all kept or grew against the morning's backup |
| Final `.deb` installed; B-158 | The screen-on request held by "Reflux" while playing and released after |
| E10, 10 launches of the installed `.deb` closed by the window manager's close request | The process ended every time, 1.2 to 1.4 s after the close |
| D4 sound server restarted mid-film (automated) | Played on; `pipewire` → `pulse`; one 0.4 s slip; 0 drops |
| D5 | Blocked: the desktop restarts PipeWire on demand; B-131's VM evidence stands |
| D8 (automated) | 44.1 then 48 kHz back to back at real-time speed |
| E8 (automated) | The playing window moved between the two screens and back: picture present, 0 drops, gaps ≤ 55 ms |
| C13, D3, E1, E2, E6 | Pass, by the developer (one short batch) |
| C2, full screen 30 min (window harness, final code, 4096 × 2304 HDMI) | **Fail**: about 164 output drops per 10 min, steady (criterion ≤ 1); offset ≤ 0.007 ms, memory and render time flat, no gap over 100 ms after the first minute, no dashes. B-161 |
| Full `check` with CI's fonts, `94b14f4` | 1,939 tests, 0 failed, 58 skipped; BUILD SUCCESSFUL in 2 h 17 min (the laptop's `rc-1` tree at `94b14f4`) |
| Window tests on the GNOME session | 168 tests, 4 failed, 18 skipped. The four run again once, alone: `IntegratedContextReplacementTest` and `EmbeddedPlaybackTest` passed; `ChooserKeysWindowTest.comingForwardLeavesFocusWhereItWas` and `PlayerChromeResizeTest` failed again (B-160: GNOME gave no focus, or not the size asked for) |

Deferred with their reasons (not passed): B6 (no X11 GNOME session on 26.04), C3, C4 to C10 at full length, C14, C15's 10-minute streamed run, D6, E3, E7 at other scales, F1 to F5, B-031, B-043, B-130, B-150, B-152, B2-008. Blocked: D5 (as above) and the 8BitDo (no pad).

## RC 1 Part 3, final session: B-161's diagnostic and the closeout, physical Linux (2026-12-08)

**Environment: physical Linux**, the same laptop; both runs automated through the window harness, 5 minutes each, full screen, C1's file; `opengl-pbo` set by a temporary, uncommitted edit and read back from the engine ([evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-3-linux/b161)).

| What | Result |
| --- | --- |
| HDMI (4096 × 2304, 143.85 Hz, NVIDIA output), `opengl-pbo=no` | 89 output drops after the first minute (C2 with it on: 60 over the same span); offset ≤ 0.019 ms; no interruption |
| Laptop panel (3840 × 2400, 164.97 Hz, Intel output), `opengl-pbo=yes` | 0 drops; offset ≤ 0.037 ms; no interruption |
| Reading | B-161 follows the HDMI screen, not `opengl-pbo`: a correlation, cause not established (Open, Medium) |
| B-160 triage (no new runs) | `PlayerChromeResizeTest`: a test limitation of the window manager. `ChooserKeysWindowTest`: a possible product issue on GNOME, unverified (Open, Low) |

**Part 3 closed administratively** with B-159 (High), B-161 (Medium), B-160 (Low) and B-139 open and the deferred and blocked checks unchanged ([section 14](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-3-physical-linux-qualification)).

## RC 1 Part 4: Windows qualification (2026-12-09)

**Environments, each named:** the Windows 11 development machine (**physical**; NVIDIA GeForce RTX 5060 Laptop GPU driving a 2560 × 1440 display at 59.951 Hz); the clean Windows 11 Home VM `Reflux-QA-Windows-11` (**VM**, VirtualBox, restored to "clean, before Reflux" before and after); hosted CI. The commit under test is `b185284` (version `0.9.0-beta.3`; a `1.0.0-rc.1` installer built from it in a separate worktree for upgrade and downgrade only, not published). Full results: [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-4-windows-qualification); evidence: [rc-1-part-4-windows/](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-4-windows).

| What | Environment | Result |
| --- | --- | --- |
| `check` and the UI suite, `--rerun-tasks` | physical | 1,939 tests, 48 skipped; one failure, `BuildIdentityTest`, from files edited during the run; it passed alone on the clean commit. B-044's two tests passed at the first attempt |
| Desktop window tests | physical | 168, 22 skipped; one failure, B-121 (the second display), reproduced alone; accepted |
| Installer lifecycle 3.1 to 3.12 | VM | PASS: fresh (interactive, silent), first launch, identity, playback (software decoding), upgrade (to 1.0.0-rc.1, and from Beta 3 as published), downgrade refused (exit 7), refused while running (exit 7) then installed after a normal close, uninstall keeping the library, reinstall, 150 %, 200 % (the window slightly taller than the work area at 960 × 600 effective) and high contrast. Not run: Start-menu grouping, PIN and download |
| B-026 | VM and physical | PASS both: one process, ended within 0.77 to 0.95 s (VM) and 0.67 to 0.85 s (physical) each of 6 times; Alt+F4 while playing clean. **Verified (physical)** |
| Playback, `REFLUX_PLAYBACK_TIMING=1` | physical | `d3d11va`, `vo=gpu-next`, on the NVIDIA GPU. C1 (30 min), C7 (2160p HEVC 10-bit), C8 (AV1): 0 drops, offset ≤ 0.0 ms, PASS. C4 (60 fps), windowed and full screen: 48 and 42 output drops in 9 minutes, none by the decoder: FAIL (B-164, the display's 59.951 Hz) |
| Steam, the isolated copy | physical | PASS: add, launch from Steam, restart, remove (account 1's file restored byte for byte), add again; Steam's library window not looked at; Steam Input not run |
| Keyboard walk | physical | Home, Movies, a title, the player and mini-player, Search, Settings: focus whole, no finding. Mouse, Downloads, Sources, Profiles, Quick View: not walked |
| Physical controllers | — | NOT RUN overnight; the Xbox controller PASS in the closeout session, the DualSense BLOCKED (below) |
| Hosted CI on `b185284` | CI 48156441614 | all green but one test (B-163, fixed in the test); Release rehearsal 48156441694 green |
| Hosted CI on `682b834` | CI 48179370901; Release 48179371011 | CI green, every job. Release green at its second attempt (the first lost to Maven Central's 429 before building) |

### RC 1 Part 4 closeout (2026-12-09)

The developer's session and B-164's comparison, on `b185284`'s isolated copy (its own data folder) on the **physical** development machine; the display on the NVIDIA GPU. [Results](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-4-windows-qualification); evidence in [rc-1-part-4-windows/b164/](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-4-windows/b164).

| What | Environment | Result |
| --- | --- | --- |
| Hosted CI on `16579b0` | CI 48192160136; Release 48192160054 | green, 7 min 24 s (UI tests from `rc-1`'s cache): B-162 Verified |
| B-164: Reflux and libmpv alone, 4 min each, started by a script (no input sent) | physical | 59.951 Hz: Reflux 10 output drops, libmpv alone 11, the rate's minimum about 11.8; 0 decoder drops. 143.912 Hz: 0 and 0. `display-resample` at 59.951 Hz worse (94). 60 Hz BLOCKED (the driver kept 59.951). Not Reproduced beyond the minimum |
| C4 at 143.912 Hz | physical | PASS: windowed 570 s and full screen 600 s, 0 output, decoder or delayed, offset 0.0 ms |
| Mouse walk C1 to C6 | physical, the developer | PASS |
| Xbox Wireless Controller A1 to A9 | physical, the developer | PASS |
| DualSense | — | BLOCKED (no device); carried. `ControllerGlyphTest` 3 of 3 (PlayStation marks, the triangle included, centred within half a pixel) |
| Steam: the library's artwork, Steam Input | physical, the developer | PASS: the entry with its artwork; launched from Steam, the Xbox controller worked, closed from Steam |
| Start-menu grouping E1, E2 | physical, the developer | PASS |
| `SteamShortcutsTest` (another copy's entry kept) | physical | 10 of 10 |
| Setup at 200 % | VM | PASS; its bottom margin under the taskbar at 960 × 600 effective (minor) |
| Hosted CI on `4c5f6f3` (the closeout's test and records commits) | CI 48268287215; Release 48268278134 | green: every job, "UI tests, every one once" and "All checks passed", 9.8 min; the Release rehearsal green, 12.1 min, nothing promoted, drafted or published |

## RC 1 Part 5, Phase 0: documentation baseline (2026-12-09)

Documentation only, on `rc-1` at `2ddf263` (clean, equal to `origin/rc-1` after `git fetch`); plan: [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness). Nothing was built, installed, tested on a device or VM, or published.

| What | Environment | Result |
| --- | --- | --- |
| Hosted CI on `2ddf263` | CI 48270432856; Release 48270432778 (`gh run view`) | Read: CI success on attempt 1, 19 jobs, none other than success; the Release rehearsal success. Not re-run |
| VirtualBox inventory | `VBoxManage list vms` on the development machine (read-only) | `Reflux-QA-Ubuntu-26.04` and `Reflux-QA-Windows-11` registered; **no CachyOS VM** |
| Version references | `git grep` | `reflux.version=0.9.0-beta.3`; no `0.9.0-rc.N` in code, workflows, scripts or the website; one forward-looking documentation reference annotated (PART-2.md, section E); the `.deb`'s name in RC 1's plan corrected to `reflux-<version>-linux-amd64.deb` |
| Release workflow's candidate branches | `.github/workflows/release.yml`, read | A candidate is built only from `beta-3` or `main`; recorded for Phase 2 and 3 |
| Documentation links | `python -I tools/docs/check_links.py` | Before the changes: 2,109 relative links, 0 broken. After them: 2,268, 0 broken (anchors included) |

## RC 1 Part 5, Phase 1: Linux qualification in VMs (2026-12-09 to 2026-12-10)

Every Linux row is a **VM** (`Reflux-QA-Ubuntu-26.04` and `Reflux-QA-CachyOS`, VirtualBox 7.2 through Hyper-V; no physical Linux) or the CI **container**, never physical. Windows rows are the **physical** development machine. The build is `rc-1` at `1b421f5` with Phase 1's working-tree changes, which were committed with this record. The `1.0.0-rc.1` packages are qualification-only builds; the project's version stays `0.9.0-beta.3`. Results and dispositions: [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness). Evidence: [rc-1-part-5-linux/](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux).

| What | Environment | Result |
| --- | --- | --- |
| B-160, `ChooserKeysWindowTest` | VM: CachyOS GNOME; CachyOS KDE; Ubuntu GNOME | Failed 3 of 3 before the fix (GNOME); with it: 3 of 3 (GNOME), 4 of 4 (KDE), 3 of 3 (Ubuntu) |
| B-160, a person's steps (Search, minimise, second launch, type) | VM: the three desktops | PASS on each ("abcxyz") |
| B-166, paused-seek plays | VM: CachyOS KDE, GNOME | Before the fix 15 of 40 streamed KDE plays black; after it 20 of 20 (KDE), 70 of 70 (GNOME; 21 with the drop forced) |
| B-167, KDE full screen | VM: CachyOS KDE | Reproduced (KWin's `_NET_FRAME_EXTENTS` against Java's insets), fixed; `EmbeddedPlaybackTest`, `MiniPlayerWindowTest` pass; screenshots |
| B-168, KDE maximise | VM: CachyOS KDE | Reproduced, also on the released Beta 3; not fixed |
| B-159, 10-bit HEVC same-frame plays | VM: CachyOS GNOME, KDE; local and streamed | 170 plays, no dash, all software-decoded; not reproduced in the VM, Intel decoding not reachable |
| B-161, frame pacing | VM: CachyOS GNOME | One clean 10-minute full-screen run (1 drop after the first minute); the rest blocked by the environment (VirtualBox timing under Hyper-V) |
| Window suite, 1920 × 1200 | VM: CachyOS KDE; CachyOS GNOME; Ubuntu GNOME | 175 / 0 failed; 171 / 1 (`FirstRunTest`, GTK look: test limitation); 175 / 1 (the same) |
| Window suite, 1280 × 800 | VM: CachyOS KDE, GNOME | 4 failed each: window-size assumption (2), B-167 (fixed since) or the Remote Desktop prompt left open by `PlayerChromeResizeTest` |
| `.deb` checks (M1) | Container (Ubuntu 24.04) | Version `1.0.0~rc.1`, amd64, `libmpv2`, entry valid; four lintian tags added to RELEASE.md's list |
| `.deb` install, upgrades, remove, purge, reinstall (M2, M3, M6, M7) | VM: Ubuntu GNOME | PASS; the user's data unchanged throughout |
| Scaling 100, 125, 150, 200 % (M9) | VM: Ubuntu GNOME; CachyOS GNOME (200 %) | PASS, keyboard only |
| Secret Service (M16) | VM: Ubuntu (gnome-keyring), CachyOS KDE (gnome-keyring) | PASS; stock Ubuntu lacks `secret-tool` (session-only sign-ins, A-09) |
| Rendering paths (M12) | VM: CachyOS GNOME; Ubuntu GNOME | `REFLUX_RENDER_HWDEC=no` 2 of 2; native-window fallback 2 of 2 on Ubuntu (both CachyOS attempts overlapped freezes) |
| Engine tests | VM: CachyOS KDE | `CredentialStorageTest`, `DesktopEnvironmentTest`, `DesktopOfflineTest`, `JellyfinLiveTest`: passed |
| `./gradlew check` | Physical Windows 11, the working tree | BUILD SUCCESSFUL: 2,009 tests, 0 failed, 48 skipped |

## RC 1 Part 5, Phases 2 and 3: readiness and the local rehearsal (2026-12-10)

Nothing deployed to production, tagged, uploaded, submitted or published. Results: [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness), [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness).

| What | Environment | Result |
| --- | --- | --- |
| B-165 controlled comparison | VM: CachyOS KDE, no stall or catch-up, host CPU 13 to 18 % | Reflux 118, 7, 3 device errors; test tone 0, 0, 0; `mpv` 1, 0, 0. Reproduced in the VM |
| Website checks | Physical Windows 11 (Node, Chromium) | `npm test` 74/74; build; `check-dist`, `check-links`, layout (26 pages at 7 sizes) and the a11y basics: 0 problems. Lighthouse lab: desktop 100s; mobile `/` LCP 3,079 ms |
| Release tools | Physical Windows 11 | 82 tests OK (8 for the workflow's branch rules) |
| LaunchFrame RC 1 set | Emulators `Reflux_Phone`, `Reflux_Tablet7`, `Reflux_Tablet`, `Reflux_TV` (headless); Fire TV reused from Beta 3's physical captures | `validate_assets.py --final` PASS, 0 errors, 0 warnings; `captures.py verify` OK |
| Local rehearsal of `1.0.0-rc.1` (throwaway key; local branch, not pushed) | Physical Windows 11 | `release.py build` and `verify`: 5 artifacts verified; versionCode 1000061; notes from the `1.0.0-rc.1` section, store text 452 of 500 |
| Hosted CI on `9b89dad` and `dd2a4ae` | CI 48484406959, 48486998192; Release 48484406999, 48486998240 | All success: 19 and 6 jobs each |
| Hosted CI on `6ce23c5`, `5a45703`, `3830bc0` | CI 48490924559, 48500504706, 48506892625; Release 48490924493, 48500504701, 48506892636 | All success: 19 and 6 jobs each |
| Website preview, mobile LCP re-measured | Physical Windows 11; Lighthouse 12.8.2 against the production build, no compression | Simulated throttling 5,808 to 5,832 ms (render delay 90 %); devtools throttling 2,558 to 2,584 ms; blocking time 0 to 2 ms. Above 2.5 s; not addressed ([review addendum](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness)) |
| Store consoles read | The developer's browser | Play: closed track on Beta 3; production access **applied for by the developer, 2026-12-10, under review** (dashboard). Amazon: Live App Test 1 on Beta 3, unchanged |

## RC 1 Part 5 closed (2026-12-10)

Part 5 closed as preparation and review ([closeout](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness)). No new test was run for the closeout, and no result above changes. The Linux issues go to RC 1 Part 6, and the release to Part 7. No tag, release, upload, submission or deployment.

## RC 1 Part 6: Linux qualification and stabilisation, physical Linux (2026-12-10)

Every row is the **physical** laptop (Ubuntu 26.04.1 on its external SSD; Intel Arrow Lake drawing, Mesa 26.0.8; libmpv 0.41.0). **No VM ran.** Rows marked *off-screen* ran in a nested GNOME or KWin on the real GPU, with sound to a private PipeWire graph: physical hardware, but not the display path or a sound card. Rows marked *on screen* ran on the developer's real session, authorised by them for the B-159 incident. The build is `rc-1` at `692cb9f` with Part 6's changes, committed with this record; the `1.0.0-rc.1` package is a qualification-only build, and the project's version stays `0.9.0-beta.3`. Verdict: [qualification report](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation); runs: [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation); evidence: [rc-1-part-6-linux/](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-6-linux/README.md).

| What | Environment | Result |
| --- | --- | --- |
| B-159, 10-bit HEVC same-frame plays, every variable | Physical, off-screen (nested GNOME), local and streamed | 160 plays, 0 dashed: not reproduced off-screen |
| B-159, the developer's test of the Part 6 build | Physical, on screen; the developer | Dashes over the whole picture on the third play (an episode of a series, H.264, streamed, `vaapi-copy`, NV12). Reproduced |
| B-159, one variable at a time | Physical, on screen | Corrupted whenever two-plane frames (NV12, P010) are drawn, whoever made them; never with three-plane frames; decoded frames identical; `opengl-pbo`, `noccs`, `nofc` no cure |
| B-159, the fix (`DesktopPlatform.planarFilter`) | Physical, on screen; `vaapi-copy` read back in every play | The developer's episode after their two films: 10 of 10 corrupted without, **0 of 10 with**; 0 of 70 with it in all (10-bit HEVC local and streamed, 2160p synthetic, H.264); two 10-minute full-screen holds clean; the first form of the fix failed (10 of 20) and was corrected |
| B-159, the fix's cost | Physical, on screen | 2160p: about a third of a core more; decoder drops 0; one start-up burst of 714 output drops in 4 plays of 2160p60, not repeated |
| `LinuxGlVideoTest`, `KWinResizeTest` | Physical, no display | 10 and 5, 0 failed |
| B-168, KWin maximise | Physical, off-screen (nested KWin 6.6.7) | Reproduced (also with a plain Java frame), fixed, failed with the fix off, passed with it |
| Window suite | Physical, off-screen: nested GNOME; nested KWin | 181 / 1 failed (`FirstRunTest`, harness, fixed: 3 of 3); 180 / 0 failed (without `PlayerChromeResizeTest`) |
| Native-window fallback | Physical, off-screen (nested GNOME) | 3 / 0 failed, 1 skipped |
| B-165, sound continuity (997 Hz tone, sample-exact) | Physical, private PipeWire graph | Reflux 33 plays: one 21.3 ms gap, 0 device errors; `mpv` on 5.1 AC-3 at 4 cores: gaps in 2 of 3 runs (up to 490.7 ms). The VM's 118/7/3 not seen |
| B-161, full screen on the HDMI screen (4096 × 2304, 143.85 Hz, NVIDIA-driven, Intel drawing) | Physical, on screen | Not reproduced: 0, 4, 0, 0 drops after the first minute in 4 runs of 5 minutes, B-159's fix off and on (Part 3: 60 and 89); NVIDIA's libraries newer than Part 3's |
| Scaling 1.0, 1.25, 1.5, 2.0: `BrowsingWindowTest`, `EmbeddedPlaybackTest` | Physical, on screen (`REFLUX_SCALE`) | 3 / 0 failed at each; the scale read back from Reflux's log |
| M11/M15 engine live tests | Physical, no display; throwaway Jellyfin 12.4 on 127.0.0.1 | 10: 9 passed, the trickplay test then passed (1 / 0) once the server's images existed |
| `.deb` with B-159's fix: control data, lintian, menu entry, maintainer scripts | Physical | `1.0.0~rc.1`, `libmpv2`; lintian only RELEASE.md's accepted tags (unchanged counts); entry valid; scripts unchanged |
| `.deb` payload: Beta 3, then this build on Beta 3's data, then again | Physical, on screen | Each window (class `reflux`) within 3 s; each process ended within 2 s of closing |
| `.deb` install, upgrade, removal, purge (`dpkg`) | — | Not run (no root, VM or container); Part 5's VM run stands, packaging unchanged |
| Plex; VM suspend | — | Blocked (no account; no VM) |
| `:desktop:app:check` | Physical, no display | 183 tests, 0 failed, 33 skipped; detekt and the third-party notices check passed |
| Hosted CI | GitHub Actions | CI 48609387653: 19 jobs, all passed; release rehearsal 48609387870: passed (3 jobs, and the 3 that run only for a tag or a candidate skipped), on `a604cb2` |

## RC 1 Part 7, Phase 7.0: Windows baseline (2026-12-11)

The Windows 11 development machine (physical; the laptop Part 6 used under Ubuntu) as Part 7's control environment. No build, test suite or playback ran; nothing was published. Record: [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline).

| What | Environment | Result |
| --- | --- | --- |
| Windows, hardware and tool inventory | Physical (Windows 11 Home 26H2, build 26300) | Recorded; nothing installed or changed |
| `./gradlew --version --offline` | Physical | Gradle 9.7.1 on Temurin 22.0.2; the JDK 21 toolchain provisioned |
| `tools/docs/check_links.py .` | Physical | 2721 links, 0 broken before the phase's changes |
| Hosted CI on `710312a` | GitHub Actions | CI 48615483535: 19 jobs, all passed. Release rehearsal 48615483756: attempt 1 failed (Maven Central 429 in the Linux job, external); attempt 2 (failed jobs re-run) passed, Promote, Draft and Verify skipped as expected |
| `Reflux-QA-Ubuntu-26.04`: headless start, SSH, read-only state, ACPI shutdown | **VM** (VirtualBox 7.2.22) | Reachable by key; Ubuntu 26.04 LTS, kernel 7.0.0-48; Part 5's `reflux 1.0.0~rc.1` installed; `sudo` needs a password; powered off, snapshot unchanged |
| The other QA VMs | — | Configuration read only; not started |

## RC 1 Part 7, Phases 7.1 to 7.4: the candidate (2026-12-11)

The `1.0.0-rc.1` candidate and its checks. Records: [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline) to [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline); evidence: [rc-1-part-7-release/](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-7-release/README.md). Nothing was published.

| What | Environment | Result |
| --- | --- | --- |
| Hosted CI on `77f4aac` (the candidate commit) | GitHub Actions | CI 48630191839: 19 jobs, all passed. Release rehearsal 48630192178: attempt 1 failed (Maven Central HTTP 429 in the Linux job), attempt 2 (that job re-run) passed |
| Candidate build, `release.yml` with `candidate: true` | GitHub Actions | Run 48641121371: attempt 1 failed on the same 429, attempt 2 passed; seven package files and three records; the `release` artifact expires 2026-12-24T20:47:54Z |
| Checksums, `release.py verify`, `gh attestation verify` on the downloaded files | Physical (Windows 11) | 5 of 5 `SHA256SUMS` entries OK; own hashes equal the workflow's; verified 7 artifacts; all 7 files attested to `77f4aac` |
| APK and AAB: package, versions, target SDK, signature | Physical (`aapt2`, `apksigner`, `keytool`) | `dev.rsxdevelops.reflux`, 1.0.0-rc.1, 1000061, targetSdk 36, not debuggable; certificate `288c3810…` equal to the variable and to Beta 3's |
| Windows zip: version resources, signing state, libmpv pin; start and close against a scratch profile | Physical (Windows 11, the developer idle) | 1.0.61, x64, unsigned by decision, libmpv equals the pin; `Reflux 1.0.0-rc.1 (77f4aac) started`, one process, closed in 0.9 s |
| Windows installer | — | Not run (it shares Beta 3's install identity) |
| `.deb`: control data, scripts, contents, `apt-get -s`, lintian; Linux archive started and closed | **VM** (`Reflux-QA-Ubuntu-26.04`, no root) | As expected; the archive started with window class `reflux.reflux` and ended when closed |
| `.deb` install, upgrade, removal, purge, reinstall | — | **BLOCKED** (no root); `tools/qa/deb-lifecycle.sh` is for the developer |
| Android and Fire TV devices | — | Not run (none attached) |
| B-161, B-165 | — | Not run: need the laptop's Ubuntu and a person's ears; procedures written |
| Google Play, Amazon, Vercel preview | The developer's signed-in consoles, read only | Production access pending, Open testing unavailable; Live App Test 1 on Beta 3; preview shows Beta 3 as current |
| Website with an RC 1 record (scratch copy, not committed) | Physical | `npm test` 74 pass, build, `check-dist` 0 problems; the pages present RC 1 correctly |

## RC 1 Part 7 closeout (2026-12-11)

Documentation only: no build, test run or workflow was started. Part 7 closed with the release postponed; Parts 8 and 9 were added ([closeout](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline)). The Part 7 results above stay as recorded and are historical for release purposes: they are evidence for Part 9, not approval of any release.

## RC 1 Part 8: Linux packages (2026-12-11)

Records: [Part 8's closeout](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers) and its phase results. Evidence: [rc-1-part-8-linux/](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-8-linux/README.md). **Every run in the first table is a container** on the Windows 11 development machine (Docker Desktop). The second table's runs are **VMs**: disposable VirtualBox guests made from official cloud images and deleted afterwards. None is physical hardware. The packages were local builds from `ff92770` plus the uncommitted Part 8 work. Nothing was published. The commits went to `origin/rc-1` by fast-forward (`e924366`, `bab2975`, and the completion commits).

| Check | Environment | Result |
| --- | --- | --- |
| `.deb` lifecycle (27 checks) | Ubuntu 24.04, Ubuntu 26.04, Debian 13 containers | PASS ×3 |
| `.deb` on Debian 12 | Container | Refused by `apt` (no `t64` names), as expected; the archive is the route |
| RPM lifecycle | Fedora 44, Fedora 45, Rocky Linux 10 and AlmaLinux 10 (EPEL, CRB) containers | PASS ×4. Fedora: no HEVC, no 10-bit H.264. EL 10: no H.264 (`noopenh264`) |
| Arch package lifecycle | Arch, CachyOS, Manjaro containers | PASS ×3 after B-170's fix (failed on all three before it) |
| Archive (10 checks) | Ubuntu 22.04, Ubuntu 26.04, Debian 12, Fedora 45, Arch, openSUSE Tumbleweed containers | PASS ×6 |
| From the archive to the `.deb` | Ubuntu 24.04 container | PASS (6 checks) |
| `release.py` tests (88, 6 new) | Windows host; the project's Ubuntu 24.04 CI image | PASS |
| `actionlint`, `shellcheck` | Docker | No findings |
| `rpmlint`, `namcap` | Fedora 45, Arch containers | Expected findings only for a bundled `/opt` package (Phases 8.3, 8.4) |
| The changed release workflow, `e924366` (pushed 2026-12-11) | GitHub Actions | PASS: release rehearsal run 48749754276 (RPM and Arch package built; Ubuntu 24.04, Fedora 45 and Arch lifecycles passed; provenance verified); CI run 48749754266, 19/19 |
| Desktop session, first recorded | VM or physical | NOT STARTED at first: the QA VMs need root, which is the developer's (Phase 8.7). Run later the same day in disposable VMs, below |
| The workflow again, `bab2975` | GitHub Actions | PASS: CI run 48783638111, 19/19; release rehearsal run 48783638181, success on attempt 3 (attempt 1 Maven Central HTTP 429, attempt 2 a Sigstore transparency-log HTTP 500; infrastructure, not the change) |

Desktop qualification, 2026-12-11, in three disposable VMs (VirtualBox 7.2.22, 4 vCPU, 6 GB, VMSVGA with 3D, no sound card, so PipeWire's Dummy Output). Each ran GNOME on Wayland with automatic login; Reflux ran through XWayland. Jellyfin 12.4.0 was a throwaway container on the host, with the repository's test account. Evidence: [desktop-ubuntu-26.04](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-8-linux/desktop-ubuntu-26.04/README.md), [desktop-fedora-45](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-8-linux/desktop-fedora-45/README.md), [desktop-arch](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-8-linux/desktop-arch/README.md).

| Check | Environment (VM) | Result |
| --- | --- | --- |
| Install, menu entry, launch from the menu, window class, no per-user entry | Ubuntu 26.04.1 (GNOME 50.1) `.deb`; Fedora 45 (GNOME 51.1) RPM; Arch (GNOME 51.2) Arch package | PASS ×3 |
| Folder chooser (zenity) and library | The same three | PASS ×3 |
| Local playback, `linux-mpv-gl-integrated` | The same three | PASS ×3: frame counters advanced (Ubuntu 178 → 306, Fedora 189 → 314, Arch 179 → 297) |
| Jellyfin sign-in and direct play in the same session | Ubuntu; Arch | PASS: H.264 (Ubuntu), HEVC Main10 (Arch) |
| Jellyfin sign-in | Fedora 45 (`oo7-daemon`) | FAIL: no default collection under automatic login, no prompt (B-172) |
| Sign-in kept across a restart | Ubuntu; Arch | **FAIL** (B-171): the keyring item keeps only the `server` line; Play does nothing |
| First sign-in, keyring not yet made | Ubuntu | FAIL (B-172): the keyring's password prompt outlasts Reflux's 10 s |
| Upgrade rc.1 → rc.2, downgrade, removal (purge for the `.deb`), leftovers | The same three | PASS ×3 |
| SELinux enforcing | Fedora 45 | PASS: no AVC; Reflux runs `unconfined_t` |
| From the archive to the `.deb` | Ubuntu | The archive's per-user menu entry shadows the package's until the package's Reflux runs once (B-173, documentation fixed) |
| GPU, hardware decoding, audible sound, physical hardware | — | NOT DONE |

## RC 1 Part 8.10: Linux sign-ins in the keyring (2026-12-12)

Record: [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-810-sign-ins-in-the-keyring), with each distribution's scenarios and what the runs do not show. Evidence: [rc-1-part-8-10-keyring/](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-8-10-keyring). The desktops are **disposable VMs** (VirtualBox 7.2, GNOME on Wayland); no physical Linux.

| Check | Environment | Result |
| --- | --- | --- |
| Full `./gradlew check`; Android unit tests (`bbbba9e`'s code) | Windows 11 | PASS: 2040 tests, 55 skipped; 63 tests |
| A connection through the real `secret-tool` and GNOME Keyring, across a restart: encrypted, still locked, unencrypted (`ead7b52`) | Ubuntu 24.04 (CI; container) | PASS |
| CI; release rehearsal (`ead7b52`) | GitHub Actions | PASS: 48978952536, 19/19; 48978952484 |
| A sign-in truncated by the old build asks for a new one, which survives restarts of Reflux and of the machine, and plays (B-171) | Ubuntu 26.04 and 24.04 (`bbbba9e`), Debian 13 and Arch (`ead7b52`), VMs | PASS ×4 |
| A sign-in the old build kept whole goes on working | Fedora 45 (`oo7`), VM | PASS |
| The keyring's new-password prompt is waited for (B-172) | Ubuntu 26.04, VM | PASS (about 40 s) |
| First sign-in under automatic login | Fedora 45, VM | Refused by the desktop, reported as secure storage, nothing kept |
| Password login on a new account | Ubuntu 26.04 and 24.04, Fedora 45, Arch, VMs | PASS ×4 |
| The same | Debian 13, VM | The first session cannot store (GNOME Keyring's); PASS from the second login |
| A locked keyring is not taken for a lost sign-in | All five VMs | PASS; Fedora failed on `bbbba9e` and passes on `ead7b52` |
| One-line form in an unencrypted keyring | CachyOS, Manjaro containers | PASS ×2 |
| CachyOS and Manjaro desktops, KWallet, physical hardware | — | NOT DONE |

## Beta 4, Stage 1: what the planning ran, and what earlier evidence is worth (2026-12-13)

Beta 4 (`0.9.0-beta.4`) is planned, not built. **There is no result of a Beta 4 build in this log.** Only documentation changed in this stage, so the code is that of `97617b7`.

| Check | Environment | Result |
| --- | --- | --- |
| `./gradlew :core:jvmTest :library:jvmTest --rerun` on `97617b7` | Windows 11, physical | PASS: `core` 401, 0 failed; `library` 301, 0 failed, 1 skipped |
| CI and release rehearsal on `97617b7` (2026-12-12) | GitHub Actions | PASS: 48991396220; 48991396178 |
| A key whose release is lost, in a temporary test of the unchanged seek classes; not kept | Windows 11, JVM, no window | The fault in the classes was shown: no jump, or a target of 310 s instead of 20 s (B-192) |
| The change of windows with a game in front | — | NOT REPRODUCED |
| Start, search, Home and layouts on the Nothing Phone (2a) and the Xiaomi Pad 7 | — | NOT DONE: no device was attached. B-175, B-177 and B-179 are the developer's reports with causes read in the code |
| HDR on Windows | — | NOT DONE: no HDR display (B-191) |

How the sections above count from here on:

| Kind | What it is | Worth |
| --- | --- | --- |
| RC 1's verification, Parts 1 to 8.10 | Results of the commits they name, under the name they were made | History. Never quoted as a result of Beta 4 |
| Beta 4's baseline | The same results and this section, as the state before the first change | The comparison for Stage 2 |
| Still valid | The formats, dependencies and lifecycle of packages, the licence audit, results on hardware that cannot be repeated | While what they tested is unchanged: [the list](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/REGRESSION-STRATEGY.md#what-stays-valid-and-until-when) |
| To be repeated on new code | Sources, sign-ins, library, migrations, watch state, profiles, playback, downloads, pages, input, packages, updates | [The list](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/REGRESSION-STRATEGY.md#what-is-repeated) |
| Physical qualification still owed | Phone, tablet, Fire TV, Windows for Beta 4; a Google TV device and a PlayStation controller for 1.0 | [The matrix](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/PLATFORM-QUALIFICATION.md) |
| Qualification of `1.0.0-rc.1` | A later programme, on its own commits | Nothing here counts for it |

## Beta 4, Stage 2, Phases 0 to 2: results so far (2026-12-13)

On the branch `feat/beta-4-foundations`, cut from `beta-4`. Work is in progress. **A result counts for the commit it names, not for what came after it.** No result here is a qualification of Beta 4 (Stage 3).

| Check | Environment | Commit | Result |
| --- | --- | --- | --- |
| The interface tests in their four parts | Windows 11, JVM | before `d5a6db2` | Each part ran. Failures were fixed and their classes run again. **No single clean run of all four on one commit yet** |
| `./gradlew check` without the interface tests | Windows 11, JVM | before `d5a6db2` | PASS |
| Search, mini-player, phone and tablet by controller, typing | Windows 11, JVM | the tree of `17d6874`, before its Settings and portraits | PASS: 64, 0 failed, 0 skipped |
| Settings, profiles, downloads, sources, About, pages, portraits, Steam, accessibility, television, collisions | Windows 11, JVM | the tree of `17d6874` | 98 run, 6 failed, then 81 run, 1 failed. Two were faults and are fixed (a television's Settings heading off the screen, a hint cut at the largest text); the rest were tests of the earlier wording and places, updated. Those that failed pass on their own since |
| Copies before a change of format, the change itself, a downgrade refused | Windows 11, JVM | `15f052c` and after | PASS: `LibraryBackupTest` 12, `LibraryDowngradeTest` 3, `MetadataMigrationTest` 1, `ProfileMigrationTest` 2, `Beta3MigrationTest` |
| A library whose process was killed | Windows 11, JVM | before `d5a6db2` | FAILED once with `SQLITE_IOERR_TRUNCATE`, passes otherwise; not explained (B-193) |
| A key's lost release | Windows 11, JVM | `c1f4725` | The tests failed on the code before it and pass on it (B-192) |
| One Jellyfin server, and two installations of Reflux on it | Windows 11, JVM; a test server | before `d5a6db2` | PASS: 1 and 1 |
| Start off the drawing thread; activity made again; a fresh installation by controller; controller navigation; copies; storage and sync | `Reflux_Phone` (**emulator**) | before `d5a6db2` | PASS: 1 (failed first, then fixed), 1, 1, 7, 4, 4 |
| Search typed over the mini-player (B-169); a favourite of a removed source; the library's sign over the pages | `Reflux_Phone`, Android 16 (**emulator**), debug build | `75974bd` | PASS: 1, 2. The first run of the second group was ended early: with a network it looks up details for more than a thousand invented films. It passed with the network off. On Search no sign was shown, so nothing was measured there |
| `TwoDevices`, `WatchNext` instrumented tests | `Reflux_Phone` (**emulator**) | the same | NOT COUNTED: reported OK, but most likely skipped for want of a server |

**Start on a physical phone** (Nothing Phone (2a), Android 17, a build compiled as a release), from the process to Home's content, median and 90th percentile:

| | Before (`b92d49e`) | After (`a49956a`) |
| --- | --- | --- |
| Home's content | 5,726 / 6,765 ms (10 starts) | 1,332 / 1,876 ms (9 starts) |
| Fully drawn, median | 6,482 ms | 1,365 ms |

Measured again on 2026-12-13, in the next section.

**Reading a large library** (1,000 films, 200 shows, 11,000 files; Windows 11, JVM; 25 runs; median / 95th percentile):

| | Before (`b92d49e`), median | After Phase 1 |
| --- | --- | --- |
| Movies | 24 ms | 23 / 24 ms |
| Shows | 89 ms | 77 / 85 ms |
| A source's films | 28 ms | 21 / 23 ms |
| Recently Added | 22 ms | 35 / 37 ms: **slower**, since it orders by each work's own date |
| A structured search | 93 ms | 24 / 25 ms |
| A title's beginning | 12 ms | 9 / 10 ms |
| The first reading, cold | 3,089 ms | 2,887 ms |
| Movies with what it is sorted and filtered by | — | 68 / 72 ms |
| A source's page | — | 149 / 156 ms |
| A folder of 10,000 episodes | — | 125 / 132 ms |

What was still missing here and has been done since is in the next section.

### Device sessions of Beta 4, Run 1 (2026-12-13 and 14)

**All of it physical:** Nothing Phone (2a), Android 17; Xiaomi Pad 7, HyperOS, Android 16; Fire TV Stick 4K Plus, Fire OS on Android 11, over the network. The application is the debug build of `7a7dea9`; times are from the same code compiled as a release (`-Preflux.measured=true`). The store's Reflux beside it was not touched. "Invented library" is the repository's Beta 3 library: 21 works, two profiles, five sources that do not answer. A device's own library was put aside for it and put back, compared byte for byte.

| Check | Device | Result |
| --- | --- | --- |
| Update over Beta 3 (the debug build, version code 90033, to 90034), each with the library it had | Tablet, Fire TV | PASS. Format 8 to 9; the copy is whole. Profiles, works, watch history and settings are the same in the library before, the copy and the library after (18 works and 5) |
| Search typed over the mini-player (B-169), `PhoneSearchOnDeviceTest` | Phone | PASS: the film covers 0.250 of the screen in the player, 0.000 while typing; five results in sight |
| `SystemBarsOnDeviceTest` (`e93ef09`): the bars after the mini-player, closing, picture-in-picture and a stopped application; no control under them on five pages | Phone, tablet | PASS: 4 and 4. Pictures: [phone](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/pictures/system-bars-phone.png), [tablet](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/pictures/system-bars-tablet.png) |
| `StartThreadOnDeviceTest`, `LibraryBackupOnDeviceTest` | Phone | PASS: 1 and 4 |
| A row pulled past its start, three times | Phone | PASS: it gives, returns exactly as it was, and opens nothing |

**Ten cold starts**, milliseconds from the process, median / 90th percentile. The phone has its own library of 1,097 items on a server; the tablet had a copy of that library without its pictures and sign-in; the Fire TV had the invented library. The three columns are therefore not a comparison of devices.

| Step | Phone | Tablet | Fire TV |
| --- | --- | --- | --- |
| The activity is made | 115 / 136 | 86 / 157 | 114 / 123 |
| The library is open | 175 / 206 | 108 / 199 | 159 / 169 |
| The sources are made | 201 / 239 | 132 / 220 | 216 / 224 |
| The sign-ins are checked | 229 / 276 | 156 / 246 | 251 / 261 |
| Everything the application needs | 246 / 283 | 163 / 249 | 294 / 305 |
| The content is set | 285 / 349 | 172 / 259 | 385 / 402 |
| First frame | 544 / 759 | 434 / 475 | 838 / 846 |
| Home is asked for | 474 / 665 | 264 / 325 | 783 / 793 |
| Home is read | 816 / 1,055 | 422 / 469 | 1,134 / 1,166 |
| Home with its content | 986 / 1,228 | 458 / 498 | 1,521 / 1,588 |
| Reported as fully drawn | 1,057 / 1,329 | 600 / 646 | 1,612 / 1,674 |

Warm, the phone: first frame 47 / 72 ms. On the tablet with the invented library the start is as it was before the programme: Home at 400 ms with `b92d49e`, 413 ms now.

**Search and the return to Home**, ten visits, median / highest:

| | Phone, `b92d49e`, invented library | Phone, now, invented library (9 visits) | Phone, now, 1,097 items, its server away | Tablet, now, invented library |
| --- | --- | --- | --- | --- |
| From opening Search to its suggestions | 84 / 187 ms | 0 / 1 ms | 0 / 115 ms (the first visit) | 0 / 45 ms |
| Home is read again | 32 / 42 ms | 26 / 48 ms | 94 / 125 ms | 21 / 24 ms |

**Frames while going from page to page** (`dumpsys gfxinfo`, five rounds, invented library, each version twice where two values are given):

| | `b92d49e`: late frames; median; 95th | Now: late frames; median; 95th |
| --- | --- | --- |
| Phone, 120 Hz | 3.7 %; 9 ms; 42 ms (one run; in the other Reflux was not in front, so it was stopped) | 2.9 and 5.0 %; 9 and 10 ms; 38 and 46 ms |
| Tablet, 120 Hz | 0.4 %; 12 ms; 24 and 25 ms | 0.5 and 0.6 %; 12 ms; 30 and 29 ms |
| **Fire TV** | **77.4 and 76.8 %; 26 and 25 ms; 117 ms** | **78.0 and 77.6 %; 34 and 32 ms; 117 ms** (B-200) |

An earlier run on the phone, right after installing, had 9.4 % late frames and is not in the table.

**Not done:** an update over the *published* Beta 3, or its opening of the copy; starts without a network, just after waking, and warm on the tablet; two profiles walked on a device; a whole walk of the Fire TV by remote; starts on Windows; CI on this branch.

**The whole suite afterwards** (Windows 11, JVM, `ade3703`):

| Check | Result |
| --- | --- |
| The interface tests, all four parts on one commit (`e93ef09`; the next commit changes two lines of a desktop test) | PASS: 845 run, 0 failed, 3 skipped (two measurements and the website's pictures, which run when asked for) |
| `./gradlew check -x :ui:jvmTest --rerun-tasks`, with detekt, the Android build and lint | PASS: 1,378 tests, 1,326 passed, 0 failed, 52 skipped. Those that need libmpv ran in a second run of their three modules |
| What is skipped | Tests that open windows (not asked for), need Linux, or need a Plex, SMB or second Jellyfin account. They are not counted as passed |
| `npm test`, `build`, `check-dist`, `check-links` in `website/` | PASS: 74 tests; 27 pages, 29 external links, 0 broken, 3 not asked |
| `tools/release/test_*.py` | PASS: all three files |

A first run of `check` stopped at a live Jellyfin test that no longer compiled; `ade3703` corrects it. The run of the interface tests on `dece67a` before it had two failures: a phone's title actions took two lines (a fault, fixed in `7a7dea9`), and a test looked for taller posters than a phone now has (the test, `3412fe5`).

### Checks of 2026-12-14, the night after Run 1's first closure

Fire TV Stick 4K Plus (physical), the Windows 11 development machine (physical) and WSL2 Ubuntu 24.04 under Xvfb (VM). The library is the invented one of Beta 3's form. The phone and the tablet were not available.

| Check | Environment, build | Result |
| --- | --- | --- |
| B-200: frame time, median and 90th percentile, before and after `e033949` | Fire TV, release-like build | Sidebar 105/121 → 44/57 ms; inside the sidebar 61/113 → 26/48; along a row 53/101 → 31/53; to Movies and back 53/121 → 38/61. **Improved, not smooth:** most frames still take longer than 16.7 ms |
| Two profiles (PROF-09): Home, Movies, Shows, Search, Downloads, Sources, Settings, profile page, PIN page | Fire TV, debug build | Nothing of the other profile was seen; no key pressed on the PIN page reached anything behind it. Not walked on a phone or a tablet |
| Published Beta 3's library opened by Beta 4 | Linux VM, packages of `v0.9.0-beta.3` and `06966ee` | Format 8 → 9, whole, the same counts, a copy of format 8 kept |
| That copy opened by the published Beta 3 | Linux VM | Opens with everything in it. The published Beta 3 refuses the library of format 9 with a plain message and leaves it as it was |
| A library of format 8 opened by Beta 4 | Windows, packaged application of `06966ee` | Format 8 → 9, whole (5 sources, 2 profiles, 21 items), a whole copy of format 8 kept. The library was the invented one, not made by an installed Beta 3; the copy was not opened by Beta 3 on Windows |
| Ten starts each, scratch data folder, timed from outside until the window is seen | Windows, published Beta 3 and the application of `06966ee` | Beta 3: first 4,297 ms, then median 2,154 (highest 2,169). Beta 4: first 2,531 ms with the change of format in it, then median 2,141 (highest 2,207) |
| Where a Beta 4 start goes, median of starts 2 to 10, from the process's first own mark | the same | Window 1,552 ms, first frame 1,885, Home read 2,418, Home shown 2,641. The operating system's part before that mark is about 190 ms |

The reported 7 to 10 seconds were not reproduced on Windows: the files were in the system's cache after the first start, the library is small, and no server was away for long. A start just after the computer was switched on was not tried.

### Home's start and return, 2026-12-15 (physical devices)

Builds: the `0.9.0-beta.4` debug build installed on 2026-12-14 (Run 1's code) and the published `0.9.0-beta.3` store build, side by side on each device. Times are from `adb shell am start -W` and the `RefluxStart` log (`setprop log.tag.RefluxStart DEBUG`), counted from the process's start; "home" is the first frame with Home's content. Screen recordings were read frame by frame at 4 per second. Each device's own debug library, read only; no setting or library was changed.

| Device (physical) | Build | Library | Cold start: `home_asked` → `home_read` | First frame of Home | Then a second read |
| --- | --- | --- | --- | --- | --- |
| Nothing Phone (2a), Android 17 | Beta 4 debug | 6 MB; Movies lists 182 films | 3.5 s, 6.3 s, 6.4 s | 6.6 s, 9.4 s, 9.5 s | 1.0 s, 3.3 s |
| Xiaomi Pad 7, Android 16 | Beta 4 debug | 0.3 MB, test library | 37, 27, 53 ms | 0.61 to 0.75 s | 18 to 30 ms |
| Fire TV Stick 4K Plus, Fire OS 8.1.8.6 | Beta 4 debug | 0.3 MB, test library | 97, 82, 85 ms | 2.1 to 2.6 s | 37 to 46 ms |
| Nothing Phone (2a) | Beta 3 store | its own | not readable (release build) | **about 35 to 45 s**, a full-page loader until then | |

Returning to Home on the phone:

| Build | From | What is seen | Read behind it |
| --- | --- | --- | --- |
| Beta 4 debug | Movies, Shows | Home whole in the first frames after the page's crossfade (about 250 ms); no loader | 0.56 s and 0.33 s |
| Beta 4 debug | Search | Not measured: the tap landed under the keyboard | |
| Beta 3 store | Movies | **A full-page loader for all 8.5 s recorded** | |

Conclusions: the developer's report (B-206) is reproduced with the published Beta 3, both on return and at start. On return, Beta 4 already shows the kept Home at once (HOME-07; physical evidence for AC-HOME-07-1 on the phone, not yet on the tablet or the Fire TV with a large library). At start, Beta 4 still waits for a whole read of Home before the first frame of content, and that read grows with the library: seconds on the phone's real-sized library, under 0.1 s on the small test libraries. Not measured: Settings, the tablet and the Fire TV with a large library, a start without a network.

### Background downloads on the devices, 2026-12-15 (physical devices)

Debug build of `421f9926` (`dev.rsxdevelops.reflux.debug`, beside the store build) and its instrumented tests, on the Nothing Phone (2a) (Android 17), the Xiaomi Pad 7 (Android 16) and the Fire TV Stick 4K Plus (Fire OS 8, Android 11). Each device was unlocked and on its launcher before; each was left on its launcher after.

| Check | Phone | Pad 7 | Fire TV |
| --- | --- | --- | --- |
| `BackgroundDownloadsOnDeviceTest` (3: the service is of the data-sync kind and nothing is exported; the transfer job is bound only by the system where it exists; metered network and low battery read without failing) | OK (3) | OK (3) | OK (3) |

Not run, and why: a real copy with the screen off (AC-DOWN-01-1), a forced stop (AC-DOWN-01-3), and the network lost and back (AC-DOWN-01-2) on a device. The phone was on mobile data and its debug build's sources were away ("None of your sources is connected"); the Pad 7's debug build has a PIN on Main, not known here; the Fire TV's debug build has no library, and connecting a server needs the developer's sign-in. The engine's behaviour for all three is covered by JVM tests (`OfflineTest`), which are not device evidence.

### Home kept on the device: cold starts, 2026-12-15 (physical device)

Nothing Phone (2a), Android 17, debug build of `078b341e` (HOME-11 merged), the same 6 MB library and method as "Home's start and return" above; a kept Home written by the launch before. Times from the process's start (`RefluxStart`).

| Run | `am start -W` | `home_asked` | `home_kept_read` | `home_read` | First frame of Home (`home`) |
| --- | --- | --- | --- | --- | --- |
| 1 | 2.11 s | 1.87 s | 3.25 s | 4.19 s | 4.11 s (from the kept Home) |
| 2 | 1.98 s | 1.78 s | 3.00 s | 3.53 s | 4.03 s (the full read had answered first) |
| 3 | 2.03 s | 1.84 s | 3.12 s | 3.63 s | 4.19 s (the full read had answered first) |

The first frame of Home came at about 4.0 to 4.2 s, against 6.6 to 9.5 s before HOME-11. **AC-HOME-11-1 (within 1.5 s) is not met on the phone:** the kept read itself took 1.2 to 1.4 s on the device (26 ms against 178 ms for a full read on the JVM), and it runs beside the full read, which itself now takes 1.7 to 2.3 s; in two runs of three the full read answered first. The kept read is marked twice in each run. To find: what the kept read waits on on the device (the database shared with the full read, the reading of every item it names), before a further change.

### Run 2's findings walked on the Xiaomi Pad 7, 2026-12-16 (physical device)

Xiaomi Pad 7 (HyperOS, Android 16), 3200 × 2136 at 440 dpi (the tablet rail, both ways up). Debug build and `RunTwoFindingsWalkOnDeviceTest` (instrumented, added in Run 3): a temporary folder source of ten films and a twelve-episode show, removed afterwards; real key events (keyboard source) through the instrumentation, so Android's own focus path runs; judged by the application's state, the accessibility tree and screenshots taken every 37 ms or so. The Pad 7's debug profile had no PIN and an empty library on the day (its data had been reset since 2026-12-15); no PIN was entered, set or changed.

| Check | Debug build of `ec5e4152` (Run 2's code) | Debug build of `fef3e523` (with `ec062ee5`) |
| --- | --- | --- |
| B-209: OK on a card opens that work's Details, its first control focused; Back returns to the card (a film and a show, from Home, Movies and TV Shows) | Pass, both ways up | Pass, both ways up |
| B-209: the navigation shows no focus while Details arrives | **Fail**, both ways up: the rail's current item drew its focus ring in 3 to 10 of 56 to 77 frames, between 281 and 660 ms after OK (a screen recording shows the same) | **Pass**, both ways up |
| B-211: eight presses down and fourteen up on a show's Details bring the header back whole to the top | Pass, both ways up | Pass, both ways up |
| B-212: Menu on a card opens its Quick View and Back closes it; Menu on the navigation stays on the page | Pass, both ways up | Pass, both ways up |
| Layouts of Home, Movies, TV Shows, Details of a film and a show, Search, Settings | Looked at: nothing clipped or overlapping; the rail on the left with names beneath; on Search the system keyboard opens and covers the lower half | Not looked at again |

The cause of the ring (B-209 on a tablet): the rail ignored focus the platform placed only for widening, which a tablet's rail never does; its ring was still drawn. The fix withholds focus drawing on the rail for that focus; `DetailsArrivalFocusTest.theNavigationShowsNoFocusThePlatformPlacedThere` (JVM) compares the rail's pixels before and during, and failed before the fix (146 pixels changed). Not walked: the Nothing Phone (2a), which was disconnected from the computer when its run was due.

### Home's first frame, Run 3 (HOME-11), 2026-12-16 (physical device)

Nothing Phone (2a), Android 17; the debug build's own library (6 MB, the same as on 2026-12-15); a kept Home written by the launch before. Each start: `am force-stop`, then `am start -W`; times from the `RefluxStart` log, in ms from the process's start. **AC-HOME-11-1 counts from the application's first frame** (`first_pass`), not from the process's start; the table gives `home − first_pass`. Two builds of each version: the debug build as developers install it, and the same app compiled as a release (`-Preflux.measured=true`: not debuggable, minified), first as installed, then after `cmd package compile -m speed-profile -f` (ART compiled from the runs before it, as a device does after some use). There is no baseline profile in the project.

| Build | Code | Runs: home − first_pass (ms) |
| --- | --- | --- |
| Debug | `362f969b` (Run 2's close) | 2359, 4344, 2551, 2491, 2465 (2.4 to 2.8 s; one outlier at 4.3 s) |
| Debug | `ca352bb8` (H2) | 1762, 1776, 1617, 1749, 1811, 1628 |
| Release-compiled, as installed | `b0264c0b` (without H2) | 1377, 1062, 996, 976, 790 |
| Release-compiled, as installed | `b2e67947` (with H2) | 1461, 852, 718, 646, 663 |
| Release-compiled, after ART compiles | `b0264c0b` (without H2) | 664, 573, 585, 613, 611 |
| Release-compiled, after ART compiles | `b2e67947` (with H2) | 513, 479, 579, 609, 574 |

What the measurement found (a Perfetto trace of one debug start and an SQL trace, kept outside the repository): at Run 2's close the kept Home was read twice (keyed first by no profile, then by the profile), both beside the full read, and Home was drawn from the full read every time; the wait before the profile was known was the interface's thread busy with the first composition, not the database; the kept read and the first composition of Home are CPU work (JIT and class verification in a debug build), not a lock. The change (`ca352bb8`, merged `b2e67947`): the kept Home is read from `AppState.start()` once, carrying its own viewer, and the full read waits until the kept Home is drawn (at most 2 s).

**Conclusion.** On the phone, a release-compiled build draws Home within 1.5 s of the first frame in every run, with or without the change; Run 2's 3.87 s and the 2.4 to 2.8 s above are a debug build's. The change shortens the debug start by about 0.7 s and the first starts of a release-compiled build by about 0.2 to 0.3 s. A store build was not measured: the store app on the phone is Beta 3. Not measured: the tablet and the Fire TV with a library of the phone's size (neither has one: the Pad 7's debug library is empty, the Fire TV's is small), so AC-HOME-11-1 is met on the phone only.

### Run 2's Fire TV findings and a real download, 2026-12-16 (physical devices)

Debug build (`dev.rsxdevelops.reflux.debug`) of the working tree that became `68c32f46`, installed over the earlier debug build, its library and source kept. Driven by `adb shell input keyevent`; screens captured with `screencap` and `screenrecord`, frames looked at, not counted.

| Check | Device | Result |
| --- | --- | --- |
| B-209: opening Details | Fire TV Stick 4K Plus (Fire OS 8.1.8.6) | **Pass.** A show from Latest and a film from Movies, recorded at 5 frames a second: the rail stays narrow in every frame, Details opens with its first control focused. |
| B-210: Latest | Fire TV | **Pass.** Each show once; Lanterns 7 and Sterling Point 8 new episodes; a show fully watched shows its check mark. |
| B-211: back to the top | Fire TV | **Pass.** VisionQuest: eight presses down, fourteen up; the header is whole again. |
| B-212: Menu | Fire TV | **Pass.** On the sidebar, nothing (Home stays); on a card, Quick View. |
| B-213, B-214: the library's heading line | Fire TV | Seen: Movies, TV Shows, Collections and Sort and filter on one line; no Collections in the sidebar. |
| B-215: The Accountant at 960 × 540 dp | Fire TV | **Not reproduced**: no text on text (see the tracker). |
| A real download, screen off | Fire TV | **Pass.** A film was refused with "There isn't enough room" (2.1 GB free). One episode, 525 MB, 720p: 12.6 MB at 5 s and 37.7 MB at 15 s with the screen on, `DownloadService` in the foreground; then `KEYCODE_SLEEP` (`mWakefulness=Asleep`): 59.5 MB at 3 s, 304.9 MB at 33 s, 538.1 MB at 63 s, still asleep. Downloads then listed it on the device, 525 MB. |
| B-203: menu sounds | Fire TV | **Not run**: it needs someone listening. |
| HOME-11: cold start | Nothing Phone (2a) | First start after installing: `am start -W` 2.73 s; `home_asked` 2.46 s, `home_kept_read` 3.87 s, `home_read` 4.51 s; Home drawn from the kept copy at about 3.9 s; looked right. **AC-HOME-11-1 not met** (1.5 s). On mobile data, so no source: "none of these can be played now", as it should. |
| Layout and Details | Xiaomi Pad 7 | **Not run**: its debug build is behind the PIN on Main. |

The same session's whole-set interface run of the changes: 138 run, 1 failed (`PinsUiTest.aShortWindowScrollsToEveryPinAndAPhoneHasThemAcrossTheTop`, "Timed out waiting for its page"), which passed alone (9 of 9); recorded as intermittent until the whole run at Run 2's closure says otherwise.

## B-203: menu sounds by ear on the Fire TV, 2026-12-16

- **Environment:** Fire TV Stick 4K Plus (physical), its own remote; debug build of `b56ebddb`; Movies (182 films), focus on a film card, Menu sounds on (checked in Settings first).
- **Kind of evidence:** the developer's listening, reported in their words; subjective, not a measurement. The 50 ms timing (AC-UX-29-2) is measured separately and is not part of this result.
- **Steps and what the developer reported:**
  1. Down held about 10 s: the move sounds behave reasonably and do not noticeably lag behind focus; the interface itself sometimes lags (B-221).
  2. Right held about 5 s: left and right sounds generally fine, no obvious delay; the interface can lag.
  3. Down pressed fast, then OK and Back: the Back sound is present; the OK (select) sound is disliked (B-217).
  4. Other: the select sound is the main complaint.
- **Not reported, so not passed:** sounds overlapping while a direction is held; sounds continuing after release; OK or Back swallowed by moves.
- **Result:** B-203's move sounds acceptable by ear on the stick; the check is not complete (the items above, and the timing).

## Desktop volume as the system master volume, merged, 2026-12-16 (PLAY-17, D-58, D-59, B-207)

- **Environment:** Windows 11 development machine, JVM Compose tests with a fake system volume; no window opened, no device.
- **Scope:** `5f978cb3` (merge of `b98a2805`, `d67fb29f` onto `cd848954`'s parent): the volume button and its horizontal overlay above the speaker button, the vertical indicator at the left, routing through the `SystemVolume` port, the honest label when it cannot be reached.
- **Run:** `./gradlew :ui:jvmTest --tests` VolumeUiTest, VolumeSessionTest, PlaybackSessionTest, PointerTest, PlayerChromeLayoutTest, ScreensTest, ChromeModelTest, PresentationTest, DetailsArrivalFocusTest, KeptHomeUiTest, and `:desktop:app:test`: exit 0; 374 tests, 0 failed, 38 skipped (the gated master-volume round trips). Earlier, on the branch itself: 296 tests, 0 failed, detekt clean.
- **Renders looked at:** desktop and small tablet; the overlay sits above the timeline over the speaker button and covers no control; the indicator at the left, vertically centred, clear of Skip intro.
- **Owed:** a real window on Windows (a 1 % write round trip, restored) and in the Ubuntu and CachyOS VMs with `pactl`; the operating system's own volume display beside Reflux's (D-60).

## Windows master volume round trip, 2026-12-16 (PLAY-17)

- **Environment:** Windows 11 development machine (physical), its default output device, with the developer's permission while the PC was free; branch `feat/beta-4-foundations` at `e12d0ad5`.
- **Run:** `./gradlew :desktop:app:test --tests "dev.reflux.desktop.WindowsMasterVolumeTest" -Preflux.masterVolumeTests=true --rerun-tasks`: exit 0; 3 tests, 0 skipped, 0 failed (`readsWithoutWriting`, `writesAfterCloseDoNothing`, `roundTrip`), 3.9 s.
- **What `roundTrip` did, through Core Audio's endpoint volume:** read 50 %, not muted; set 49 % and saw its own write; restored 50 % exactly; muted and unmuted; no own write was reported as an outside change. The system was left as found.
- **Not covered:** a change made outside Reflux (a volume key, the taskbar) reaching the player's indicator in a real window; a change of the default device; the operating system's own volume display beside Reflux's (D-60). Linux (Ubuntu and CachyOS VMs) still owed.

## Desktop volume in a real window on Windows, 2026-12-16 (PLAY-17, D-59, B-207)

- **Environment:** Windows 11 development machine (physical), with the developer's permission while the PC was free; `./gradlew :desktop:app:run` at `9e04930b` (Reflux 0.9.0-beta.4 (9e04930)), the developer's own library, a film from their Jellyfin server played directly (hardware decoding, d3d11va), 1700 × 1075 window. Keys sent only while Reflux was the foreground window (raised with `AttachThreadInput`); only Reflux's own windows captured (PrintWindow): the frame (`SunAwtFrame`) and the player's chrome window (`SunAwtDialog`, where the controls and the indicator are drawn).
- **Reflux to the system:** Up in the player moved Windows' master volume from 50 % to 55 % (read back through Core Audio); Down back.
- **The system to Reflux:** with the controls hidden (pointer moved, within Reflux's window, off the control bar), the master volume set to 45 % from outside Reflux (a separate process through Core Audio) showed the vertical indicator at the left, vertically centred, reading 45, in captures over about 1.2 s; nothing else appeared and the controls stayed hidden.
- **Restored:** the master volume left at 50 %, not muted, as found.
- **Not covered:** the volume keys themselves and Windows' own volume display beside Reflux's (only Reflux's windows may be captured: D-60's coexistence stays unobserved); the horizontal overlay opened by pointer; a change of the default device. Linux still owed.
- **Side effect:** the development build moved the shared library to format 8 on start, after copying it to `library.db.format-8-1797406444301.backup` (the installed 0.9.33 cannot open format 8). Recorded for the developer; see the session's report.

## Linux master volume adapter in WSL2, 2026-12-16 (PLAY-17)

- **Environment:** WSL2 Ubuntu (a **VM, not a Linux desktop session**: no GNOME, KDE or other desktop, no real sound output), OpenJDK 21.0.13.1, WSLg's PulseAudio server 17.0 (`PULSE_SERVER=unix:/mnt/wslg/PulseServer`), default sink `RDPSink` (WSLg's own; not the Windows volume), real `pactl`. A fresh local clone of `feat/beta-4-foundations` at `c7b814fc`.
- **Run:** `./gradlew :desktop:app:test --tests LinuxMasterVolumeTest --tests PulseMasterVolumeTest --tests MasterVolumeSupportTest -Preflux.masterVolumeTests=true --offline`: exit 0; 17 tests, 0 skipped, 0 failed (`LinuxMasterVolumeTest` 1: the round trip; `PulseMasterVolumeTest` 9; `MasterVolumeSupportTest` 7).
- **What the round trip did through `pactl`:** read 100 %, not muted; set 99 % and saw its own write, not reported as an outside change; restored 100 %; muted and unmuted. The sink was left at 100 %, not muted, as found.
- **What this does not show:** a Linux desktop session (GNOME, KDE Plasma or any other), X11 or Wayland, PipeWire, the player's indicator in a real window, the desktop's own volume display. Not verified on any distribution's desktop: native Linux desktop sessions are deferred by schedule to Beta 4's final testing after Run 4, on fresh Ubuntu and CachyOS QA VMs (D-76; the earlier VMs were deliberately deleted). Coverage across distributions and desktops (D-74) is being designed separately.

## Linux master volume backend chain, 2026-12-16 (PLAY-17, D-74)

- **Scope:** `5b20047a`..`cab8c812`, merged into `feat/beta-4-foundations`: libpulse through JNA, then `pactl`, `wpctl`, `amixer`, then none, chosen by probing; coverage matrix in [LINUX-VOLUME-COVERAGE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/run-3/LINUX-VOLUME-COVERAGE.md).
- **Windows host (JVM, fakes):** `./gradlew :desktop:app:test` and `:desktop:app:detekt`: exit 0; 226 tests, 47 skipped (gated and other-platform), 0 failed; `LinuxVolumeBackendsTest` 12 (order, fallback, a throwing backend, none, `wpctl` and `amixer` parsing, levels above 100 %).
- **WSL2 Ubuntu 24.04 (a VM, not a Linux desktop session)**, WSLg's PulseAudio, default sink `RDPSink`, `-Preflux.masterVolumeTests=true`: 7 tests, 5 passed, 2 skipped. Passed: the chain chose libpulse; libpulse and `pactl` each a level and mute round trip; an outside `pactl` change seen by libpulse's events and by `pactl subscribe`; a sink at 120 % read as 100. Skipped: the `wpctl` and `amixer` round trips (neither installed there; fakes only). The sink left at 100 %, not muted.
- **Not verified:** a real PipeWire server (WSLg runs PulseAudio), real `wpctl` and `amixer` output, a server restart or device change live, Flatpak and several distributions (reasoned from package metadata, marked in the matrix); no Docker container check (the engine was not running). Native desktop sessions deferred by schedule to Beta 4's final testing (D-76).

## Run 3 integration, first steps, 2026-12-16

All on the Windows 11 development machine (physical), the desktop toolkit's offscreen test harness (`:ui:jvmTest`, `:library:jvmTest`): simulated input and renders, not a device. One Gradle run at a time; the earlier session's five concurrent background suites never finished and are not counted.

- **Focus glow merged (`b0a8e44e`, B-219, B-220).** The glow's tests and those the checkpoint named as owed, in one run (`FocusGlowTest`, `FocusRoomTest`, `CollisionAuditTest`, `DetailsArrivalFocusTest`, `NavigationTest`, `CardFocusTest`, `CardLayoutTest`, `DetailsFocusTest`, `FocusEntryTest`, `HomeFocusTest`, `PanelFocusTest`, `QuickViewFocusTest`, `UtilityNavigationTest`, `HandheldLayoutTest`, `InteractionCollisionTest`, `PlayerChromeLayoutTest`, `HeroFocusTest`): 94 tests, 0 skipped, 1 failed (29 min). `CollisionAuditDevicesTest` alone: 18, 0 skipped, 0 failed, no findings.
- **The failure:** `CollisionAuditTest.aDeskAtTheLargestInterfaceSizeSourcesAndProfiles`, Sources at 150 %: the "In your library" switch's ring covers the card's header. At `f5dac112` the same test passes (ran 17 s, no findings); `1dcd2180` (the glow's drawing) alone on `f5dac112` fails it. Introduced by the glow as a finding, old as geometry: the switch's row started 4 dp from the header, a ring reaches 5 dp; the glow under the ring brightens its anti-aliased edge into the audit probe's colour range. Fixed in the layout (`120b41ea`); `CollisionAuditTest` then 12, 0 skipped, 0 failed, no findings.
- **`CollectionsUiTest.aCollectionIsListedOpenedArrangedRenamedAndDeletedWithUndo` on `feat/run3-sidebar`:** alone, fails every time it was run without an added wait: once unmodified (5 tests, 1 failed), twice with only print statements added; always at `click("Delete Friday picks night")`; passes at `f5dac112` (5 of 5 tests). Nodes captured at the failure: the page still names "Friday picks" at the moment the library holds the new name; with one more idle wait the page shows the new name. Cause: the test waits on the library's data and then presses a control by the name the screen has not drawn yet (the rename is written, then the page's model read again, by design); its "naming" wait (`has("Rename")`) matches the Rename button itself, which is how the concurrent run failed at line 49 instead. Not an application fault (Delete acts on the collection's id). The test's waits to be fixed when the sidebar is merged.
- **`DownloadsRendersTest` on `feat/run3-home12`:** alone, 3 runs: pass, pass, fail (`theStatesAtTheSixSizes`, 49 s: "Timed out waiting for the queue and what did not finish. Instead: [QUEUED, QUEUED, QUEUED, QUEUED, DOWNLOADING]"). Not home12's: nothing it changes is on this path. Cause: the test world's clock stands still, so the four copies asked for share one time and are made in the order of their ids; when the worker has not started the failing episode before the held film is queued, the film starts first and holds the queue, and the episode is never tried. More likely under load. Fixed in the test (`392c3703`: the clock moves a millisecond between requests, as time does); then 5 runs, 2 of 2 each, 0 failed.
- **New tests for Run 2's remediation (branch `test/run3-home-criteria`, `cdfc8263`, on `feat/run3-home12`), each alone:** `HomeWithoutGenresTest` 1, 0 failed (AC-HOME-01-3 met). `RecentlyAddedWindowTest` 5, 5 failed (B-224): works older than seven days, and works without a usable date, are in the row. `HeroHoldTest` 2, 1 failed (B-225): with focus on the hero's Play on the television layout, the suggestion changed after one dwell; the pointer case passes both ways.

## Run 3: full regressions after the five merges, 2026-12-16 and 17

All on the Windows 11 development machine (physical). The desktop toolkit's offscreen test harness gives simulated input and renders; it is not a device. One Gradle process at a time; each task `./gradlew <task> --rerun --continue`, one after the other.

**`1e6d39f9`** (`feat/beta-4-foundations` after glow, gridfocus, home12, volume-ui2 and sidebar), 2026-12-16, 19:20 to 20:42:

| Task | Tests | Failed | Skipped | Time |
| --- | --- | --- | --- | --- |
| `:ui:jvmTest` | 1,056 | **12** | 3 | 1 h 19 m 23 s |
| `:library:jvmTest` | 470 | 0 | 1 | 1 m 27 s |
| `:desktop:app:test` | 226 | 0 | 44 | 1 m 8 s |

Each of the 12 failed 3 of 3 times alone. Bisected over `f5dac112`, `1baceb78`, `4ee0cb54` and `1e6d39f9`. Classified in [RUN-3-REGRESSION-TRIAGE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-3-REGRESSION-TRIAGE.md):
- three product defects, B-226 to B-228;
- one test that waited on a navigation label;
- seven expectations older than the solid column (D-67) or New Episodes' cards.

**`d74a194a`** (`fix/run3-regression`: the triage's fixes, 5 commits on `1e6d39f9`), 2026-12-17, 10:25:38 to 11:58:27. The PC had been restarted, with 20.8 GB free at the start. (A first attempt at 00:43 was stopped after 3 minutes by the agent's host, the PC being low on memory; it gave no results.)

| Task | Classes | Tests | Failed | Skipped | Time (wall) |
| --- | --- | --- | --- | --- | --- |
| `:ui:jvmTest` | 157 | 1,058 | 0 | 3 | 1 h 28 m 50 s |
| `:library:jvmTest` | 53 | 470 | 0 | 1 | 2 m 28 s |
| `:desktop:app:test` | 54 | 226 | 0 | 47 | 1 m 31 s |

- **The interface suite's tests:** two more than at `1e6d39f9`, `DownloadsModelSnapshotTest` and `HomeRowsChosenUiTest.pressesInQuickSuccessionAreEachCounted`.
- **The desktop's skips:** all gated on the environment (window tests not requested, Linux only, physical controllers, the system volume round trip not requested).
  - Three more than at `1e6d39f9`: `SilentSourceTest` (2) and `PlaybackTimingLogTest` (1), "libmpv not installed" and "libmpv and ffmpeg are needed".
  - After the restart the shell did not find libmpv, so those three engine tests did not run this time.
  - The branch changes no desktop or playback code.
- **Detekt, the project's gate** (`detektMetadataMain` of the multiplatform modules, as `build.gradle.kts` wires it into `check`): `:ui:detektMetadataMain` and `:library:detektMetadataMain` pass.
  - `:library:detektJvmMain`, which is not part of the gate and has no baseline, reports findings in files the branch does not touch (`ArtworkCache.kt`, `FileDownloads.kt`, `LibraryBackup.kt`); they were there before Run 3's branch.
- **The targeted runs of each fix**, three runs alone for the product fixes: in the triage's resolution section and in the tracker entries B-226 to B-228.

**`e9ee1068`** (`fix/run3-regression` with B-224 and B-225 merged, `2ba0f564`, and the shared fixture's dates moved inside seven days, `8a06926a`), 2026-12-17. `:ui:jvmTest` from 12:51:48 to 14:08:04; then the other two:

| Task | Classes | Tests | Failed | Skipped | Time (wall) |
| --- | --- | --- | --- | --- | --- |
| `:ui:jvmTest` | 158 | 1,061 | 0 | 3 | 1 h 16 m 16 s |
| `:library:jvmTest` | 55 | 476 | 0 | 1 | 1 m 18 s |
| `:desktop:app:test` | 54 | 226 | 0 | 47 | 49 s |

- **The interface suite:** three more tests than at `d74a194a`, all `HeroHoldTest`.
- **The library suite:** six more, `RecentlyAddedWindowTest` (5) and `HomeWithoutGenresTest` (1).
- **The earlier intermittents passed this time:** `LibraryBackupTest`'s SQLite truncate error, and `HomeEntryMatrixTest`'s 1,200 ms budget. Both had failed once in class runs after the merge, and each passed 3 of 3 alone (tracker B-224).
- **The desktop's skips** are the same 47 as at `d74a194a`.

**`2f486834`** (`feat/beta-4-foundations` with H3 merged, after the regression fixes), 2026-12-17, 14:32:29 to 15:47:30, `./gradlew :ui:jvmTest --rerun --continue`:

| Task | Classes | Tests | Failed | Skipped | Time |
| --- | --- | --- | --- | --- | --- |
| `:ui:jvmTest` | 158 | 1,061 | 0 | 3 | 4,501 s |

The library suite on H3's branch had passed before the merge (503 tests, 0 failed, 1 skipped). The merge's tree is identical to that branch. The desktop suite was not run again on `2f486834`; H3 changed no desktop code.

## Beta 4 completion, 2026-12-19: Batches 2.1 and 2.2, D-83 navigation (targeted, JVM)

Environment: the Windows 11 development machine (physical), JVM tests in the desktop toolkit; no device, emulator or VM. Targeted runs only (Phase 2, D-82); the consolidated run is Phase 3's.

| Run | Classes | Tests | Result | Time |
| --- | --- | --- | --- | --- |
| `:library:jvmTest` HomeFixedRowsTest, MoreLikeThisTest, RowPlacesTest, RecentlyAddedWindowTest, SearchOfferNewProfileTest, WatchHandoffTest, ProfilesTest, Beta3MigrationTest | 8 | 73 | 72 passed, 1 failed: `HomeFixedRowsTest.continueRecentlyAddedAndLatestAreThereWhateverTheTasteSays`, a fixture that could not meet the test's own precondition; fixture fixed (`3a61368b`), rerun 2/2 passed | 47 s |
| `:ui:jvmTest` MenuSoundsTest, SoundQueueTest, SettingsTest, HomeViewingStaysTest, OfflineUiTest, HomeFocusTest, GridFocusKeptTest, SearchEpisodesUiTest | 8 | 44 | First compile failed (missing opt-in); then 43 passed, 1 failed: `HomeViewingStaysTest` waited for a row its history leaves empty; anchored on Continue Watching (`9879e155`), rerun 1/1 passed | 150 s |
| `:android:app:testDebugUnitTest` AndroidSoundsTest; `:ui:detektMetadataMain`, `:library:detektMetadataMain` | 1 | 6 | Passed | 24 s |
| `:library:jvmTest` NavigationChoicesTest (new), PinsAndFoldersTest | 2 | 14 | Passed | |
| `:ui:jvmTest` PinsUiTest (2 new), NavigationTest (one test replaced for D-83), ScreensTest | 3 | 48 | Passed | 98 s |
| `:android:app:compileDebugAndroidTestKotlin` (NavigationOnDeviceTest) | | | Compiles; **not run on a device** | |

Renders looked at: `navigation-phone-bar-five`, `navigation-phone-bar-four`, `navigation-layout-desktop`, `phone-movies`, `phone-home` (412 × 915 and 1440 × 900 dp).

## Beta 4 completion, 2026-12-19 evening: FR-01, B-209 and the first device candidates (Pad 7)

**Computer:** the Windows 11 development machine (physical), JVM tests in the desktop toolkit, on `feat/b4-states`.

| Run | Tests | Result |
| --- | --- | --- |
| One-tap merge (`38e520af`): OneTapDownload, OfflineUi, DownloadsUi, DownloadsPagesUi, DownloadsRenders, Accessibility, DetailsPhoneCriteria, PhonePages, SearchEpisodesUi, SeasonSwitch, SeasonChoice, PhoneEpisodes, QuickView; `:ui:detektMetadataMain` | 115 | Passed |
| Phone hero (`47cc6d41`): HeroPhoneLayout, HeroSwipe, HeroStates, HomeChoices, Television, CardFocus; Detekt | 39 | Passed |
| B-209 regression test, `DetailsArrivalFocusTest.aShowWhoseSeasonIsReadSlowlyStillTakesFocusAsItArrives` | 1 | Fails without `af9f791b` (focus reaches the page only in the frame the episodes come, 1808 ms); passes with it |
| With `af9f791b`: DetailsArrivalFocus, DetailsPhoneCriteria, SeasonChoice, SeasonSideRoom, SeasonSwitch, PhoneEpisodes, EpisodeVersions, SearchEpisodesUi, OfflineUi, OneTapDownload, DownloadsUi, Television, Accessibility, QuickView, CardFocus; Detekt with `--rerun` | 115 | Passed |
| FR-03, `DownloadsUiTest.aRemoteRemovesACopyFromTheSheetWithoutLosingFocus`, alone | 10 runs | 2 of 6 failed with `af9f791b`, 0 of 4 without; intermittent, recorded before the change; open |

**Physical, Xiaomi Pad 7 (USB adb), debug build beside the store build:**

| Build | Class | Result |
| --- | --- | --- |
| Candidate 1, app and tests of `b97c3438` | Offline | 3 run, passed (2 skipped: no server named) |
| Candidate 1 | Navigation, PhaseTwoWalk, GroupBWalk, RunTwoFindings | Failed; each a stale test (Search's idle page changed in `2d270cf4`; Home's show row; an uncleared accessibility cache). Corrected in `860a30eb`, `8bb7c392`, `703df468` |
| Candidate 1 app, corrected tests | RunTwoFindings' B-209 check, 3 runs | 2 failed, shows only: the B-209 regression of `295147dd`, fixed in `af9f791b` |
| Candidate 2, app of `eb68b7f6` (`b97c3438` + `af9f791b`), tests of `109141da` | RunTwoFindings 4, Navigation 1, PhaseTwoWalk 11, GroupBWalk 7, Offline 3 | Passed |
| Candidate 2 | RunTwoFindings' B-209 check, 5 runs | 4 passed; 1 failed with one sample of 36 on the rail at the first Details sample, no focus ring drawn. Classification pending a decision (session handoff) |

Not yet run: the Nothing Phone (2a) on candidate 2 (running at this writing), `EpisodeListOnDeviceTest` (FR-01's phone walk), the Fire TV on candidate 2, the phone hero on a device.

## Beta 4 completion, 2026-12-20: B-230, sound the device cannot decode (physical phone and tablet)

**Computer:** the Windows 11 development machine (physical), states of this work on `de860a3d` before it was committed: core 553 of 553; library 565, 0 failed, 1 skipped; Android unit tests 76 of 76; both `checkThirdPartyNotices` pass.

**The build on the devices.** It is *not* commit `de860a3d`: it was made from that commit with uncommitted changes, the B-230 work among them.

| | |
| --- | --- |
| Application APK | debug, `dev.rsxdevelops.reflux.debug`, built 2026-12-20 00:59, SHA-256 `d7471b22bb6093c2b4b8435970e36506b2438d7f991fc6676e2d5c4e988a8039` |
| Test APK | built 01:01:59, SHA-256 `06ce580e29287bb86d4fd65027aedbe2cd6c4f0e87d3e6cb6b2bd1bbd1fde358` |
| Source | `de860a3d` plus the tracked changes of local stash object `7ca00ec73b827c0af8305463d7a701be10abf6cf`. New files are not in that object, so it does not reproduce the build by itself |
| Limitation | The committed B-230 has not been built and run on a device again |

Fixtures: 12-second films made by FFmpeg at build time (`GenerateTestMedia`), a tone over a moving picture, read from the device's own storage. Both devices on USB, media volume at zero during the Pad's run and restored after.

| Sound | Nothing Phone (2a), physical | Xiaomi Pad 7, physical |
| --- | --- | --- |
| AC-3 stereo and 5.1 | FFmpeg | The device's (`c2.dolby.eac3.decoder.ac3`) |
| E-AC-3 stereo and 5.1 | FFmpeg | The device's (`c2.dolby.eac3.decoder.eac3`) |
| DTS core, TrueHD, stereo | FFmpeg | FFmpeg |
| AAC, MP3, FLAC, Opus | The device's | The device's |
| PCM | No decoder needed | No decoder needed |
| DTS-HD MA, Atmos | **Not tested** | **Not tested** |

- `CodecMatrixOnDeviceTest` 2 of 2 on both. Each film played, its clock moved about 3.5 s in 4 s of wall time, and it played on after a seek. The half second is the same for every format, AAC and PCM included, so it is not the software decoder's; its cause was not looked for. A film with DTS and AAC tracks changes between them, each on its right decoder.
- The first run failed on both devices, 2 of 2, by the test's own mistakes: it expected a decoder for PCM, and read the decoder's name before the new track's had started. Corrected, then the runs above.
- `PlaybackOnDeviceTest` 6 of 6 on both; its silent-DTS check now skips by assumption, since DTS has a decoder.
- **Processor use** (the whole application, share of one core, one reading per film): the phone AC-3 57.5 % and 5.1 58.6 %, E-AC-3 49 % and 43 %, DTS 51 %, TrueHD 28 %, against AAC 58.5 % and Opus 60 % on its own decoders. The Pad 10 to 33 % for everything. No cost of software decoding shows above the spread; battery was not measured.
- **What this does not show:** audible sound (muted, nobody listened); Fire TV (adb offline), Google TV; Jellyfin, Plex, SMB or WebDAV end to end; passthrough.
- **To repeat:** `assembleDebug assembleDebugAndroidTest`, install both, `am instrument -w -e class dev.reflux.android.CodecMatrixOnDeviceTest` with the debug package's runner; the readings are under the log tag `RefluxCodecMatrix`.

## Beta 4 completion, 2026-12-20: the full interface regression and the four commits

**Computer:** the Windows 11 development machine (physical), JVM tests in the desktop toolkit. Nothing here is a device result.

`gradle-locked.sh detekt :core:detektMetadataMain :library:detektMetadataMain :ui:detektMetadataMain :android:app:compileDebugKotlin :android:app:checkThirdPartyNotices :desktop:app:checkThirdPartyNotices :ui:jvmTest --continue`, on `de860a3d` with the uncommitted sheets, Details, Home rows and B-230 work:

| Run | Tree | Time | Tests | Passed | Failed | Skipped |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | `06bae9a9` | 01:10:40 to 02:20:54 | 1,178 | 1,173 | 2 | 3 |
| 2 | `aac429dd` | 02:44:56 to 03:54:23, exit 0 | 1,178 | 1,175 | 0 | 3 |

Detekt, the Android compilation and both notices checks passed in both. The three skips are gated by design (`ScreenEntryPerformanceTest`, `QuickViewTimingTest`, `WebsiteShowcaseTest`).

- **Run 1's failures, both the tests' own:**
  - `VersionChoiceTest.theChoiceIsOfferedBeneathAVersionOnAPhone`: the phone's new header is taller, so the choice stood under the navigation bar. The test now scrolls it clear of the bar, as a person would.
  - `HomeRowsChosenUiTest.pressesInQuickSuccessionAreEachCounted`: it read the setting before the second press had been written. It now waits for two changes, which is stricter. With the other two classes it touches, five runs, five green.
- **`CollectionsUiTest`** failed once in a full run on 2026-12-19 and passed alone and in both runs above: intermittent under load, cause not established. Not changed.

**Commits.** Run 2's state was divided into four commits. The tree IDs above cover tracked files only; the new files (the sheet and its tests among them) were in the working copy during both runs. After it, one unused import in a test and one blank line at the end of a source file were removed. Each interface commit was checked out alone in a temporary worktree, and the last from a clean checkout:

| Commit | What | Checked on that commit |
| --- | --- | --- |
| `e3008b6c` | One sheet for choices, season watched marks | Android compiles; ChoiceSheet, SeasonMarks, PhonePages, EpisodeVersions, VersionChoice: 22 of 22 |
| `632e2d2b` | A phone's Details header | Android compiles; DetailsArrivalFocus, EpisodeVersions, VersionChoice, PhonePages, SeasonMarks: 22 of 22 |
| `1111d263` | Home's rows in two lists | Android compiles; HomeChoices, HomeEditor, HomeRowsChosen: 13 of 13 |
| `667c1552` | B-230 | core 553 of 553; library 565, 0 failed, 1 skipped; Android unit 76 of 76; About and Offline interface tests 19 of 19; detekt; notices; the device tests compile |

The full suite was not run again on `667c1552` itself. The sheets, the phone's Details header and Home's rows have not been seen on a physical device.

## B-231, 2026-12-20: restarting Windows with Reflux, in a VM

**Environment:** a VirtualBox **VM**, Windows 11 Home 10.0.26300, 4 vCPU, 8 GB; a full clone of `Reflux-QA-Windows-11`, made for this. Not a physical-computer result. The everyday Windows was not restarted, and no probe ran on it.

**Builds:** the published Beta 3 installer (sha256 `579f6abf9d5a…`; launcher 0.9.33, two processes) and a package of `667c1552` (archive sha256 `b36ccb3f8e98…`; launcher 0.9.34 with `win.norestart=true`, one process; placeholder update keys, for the VM only).

**Method:** Reflux is started, left about 20 s, treated as the row says, and Windows is asked to restart with `shutdown /r /t 0`, without `/f`, so that an application holding it would show. Windows' settings for ending applications by itself were at their defaults. No video was playing.

| Before the restart | Restarts | Completed | VM froze | Sign-out after the request |
| --- | --- | --- | --- | --- |
| No Reflux | 6 | 6 | 0 | 1.5 to 3.1 s |
| Beta 3, main window open | 6 | 5 | 1 | 1.4 to 2.2 s |
| `667c1552`, open | 3 | 3 | 0 | 1.9 to 2.3 s |
| Beta 3, closed by its window | 2 | 1 | 1 | 2.0 s |
| `667c1552`, closed by its window | 2 | 2 | 0 | 1.5 to 2.0 s |
| Beta 3, every process asked to close: the launcher stays behind | 2 | 2 | 0 | 1.9 s |
| `667c1552`, the same: nothing stays | 2 | 2 | 0 | 4.7 to 6.5 s |
| `667c1552`, its windows asked first whether the session may end | 1 | 1 | 0 | 2.7 s |
| Beta 3 showing only its "newer library" message | 8 | 7 | 1 | 1.2 to 5.1 s |

- **No application held a restart:** no "preventing you from restarting" screen, no Application Hang or Error event.
- **The last row is a fault of the method.** Both builds first shared a data folder, so from trial 7 Beta 3 refused the library the newer build had opened and showed a message instead of its window. Those eight count only for what they were (four open, two closed, two with the launcher left behind); trials 25 to 32 repeat them with a folder for each build.
- **The three freezes** came after Windows had ended the session and begun its shutdown: VirtualBox lost the guest's heartbeat just after the USB controller was suspended. In two, Reflux had already closed. The VM also froze once on an idle desktop without Reflux, and three more attempts were lost to a VM that stopped answering before any restart was asked for; those were done again. All three freezes were in Beta 3 trials (of 18, against 14 others), which chance alone would give about one time in six; a link is neither shown nor excluded.
- **Asked whether the session may end** (`WM_QUERYENDSESSION`, five starts of each build, every top-level window): all 40 answers allow it, and Reflux has closed by itself within seconds. In an earlier round on the "newer library" message, 2 of 20 Beta 3 answers read FALSE and one gave none; in each the window no longer existed afterwards.
- **What this does not show:** the reported occurrence; a restart during playback, with an update waiting or from the Start menu; a sign-out; a physical computer.
- **Logs and scripts:** [b-231-windows-vm/](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/b-231-windows-vm).

## Beta 4 finalisation, 2026-12-20: the phone, the tablet and the Fire TV

**Devices (all physical):** Nothing Phone (2a), Android 17; Xiaomi Pad 7, Android 16; Fire TV Stick 4K Plus, Fire OS on Android 11, on a television without a receiver. **Builds:** debug, `0.9.0-beta.4`, installed beside the store's, which was not touched. No build here is the release candidate. Sound was muted and nobody listened.

**Instrumented walks** (the commit is the one the last run was made with; fixes found on the way are B-233 to B-236):

| Walk | Nothing Phone (2a) | Pad 7 | Fire TV |
| --- | --- | --- | --- |
| `RunTwoFindingsWalk` (B-209, B-211, B-212) | 4 of 4 | 4 of 4 (`96f8ebd1`) | 4 of 4, by D-89's standard (3 of 4 before it and B-239) |
| `PhaseTwoWalk` | 11 of 11 (`dc207db5`) | 11 of 11 (`96f8ebd1`) | its two failures were the test's assumptions about the library, corrected; both pass |
| `EpisodeList` (FR-01) | 3 of 3 | not run on the last build | not run |
| `Navigation` (D-83) | 1 of 1 | 1 of 1 | 1 of 1, after the test was corrected for a television |
| `Playback` | 6 of 6 | 6 of 6 (`96f8ebd1`) | 6 of 6 |
| `CodecMatrix` (sound counted at the output) | 2 of 2 | 2 of 2 | 2 of 2 |
| `PhoneSearch` | 1 of 1 | | |
| `GroupB` | | 7 of 7 | |
| `VideoGeometry`, `Television`, `Pgs`, `ControllerNavigation`, `LibraryBackup`, `StoragePermission` | | | 5, 2, 1, 7, 5 and 1: all pass |

**B-209 on the Fire TV, as measured:** after OK on a card, the page that arrives takes focus from the navigation, where the platform had put it. Accessibility's data had it there in 13 to 52 readings of 79 to 125. **No focus ring was drawn on the navigation in any of 265 frames**, and the rail did not open. Whether the readings fail the criterion is the open decision.

**By hand on the Pad 7, with an invented library:** Details, season choice, the Sort and Filter side panels, dismissal by a tap outside and by Back, Quick View; Home's rows moved, hidden and added again, the order kept after a forced stop; the hero swiped both ways, held by its stop control, and played. At 200 % text, navigation and source names were cut before `75de0069` and are whole since.

**The library while a source is read (B-239), all physical:** `LibraryStressOnDeviceTest` 8 of 8 and `LibraryBackupOnDeviceTest` 5 of 5 on all three; on the Fire TV, the film's page that stayed empty for up to 9 s in 9 of 14 runs before came with Play focused in 6 of 6 after write-ahead logging. Windows, `:library:jvmTest`: 566 tests, 1 skipped, 0 failed; one run before it had failed on B-193.

**Android packages without FFmpeg, read from their bytes (2026-12-20, D-92):** the release bundle (13,829,192 bytes, SHA-256 `de2b3124ee213207…`) and the unsigned release APK (7,464,459 bytes, `7ad937be616f3e31…`), built on Windows 11 from the tree committed as `08c079ba`, hold one native library, AndroidX's `libandroidx.graphics.path.so`, and no class of Media3's FFmpeg decoder. The word is still in them as text: licence texts shared with the desktop, and the names Media3's own factory looks for. The same check finds the library and the classes in a build that has them. They are not the candidate, which the Release workflow builds and signs.

**Sound without the decoders, Fire TV Stick 4K Plus (physical, 2026-12-20, debug build of `08c079ba`):** `CodecMatrixOnDeviceTest` 2/2 (the second by assumption, having nothing to test), `AboutOnDeviceTest` 2/2. AC-3 and E-AC-3 go to the output undecoded, AAC, Opus, FLAC, PCM and MP3 play on the device's own decoders, and DTS and TrueHD play without sound and say so. Sound was counted at the output, not heard.

**Fire TV walks (physical, 2026-12-20, debug builds of `e206d7ab` and later test corrections):** `RunTwoFindingsWalkOnDeviceTest` 4/4 (B-209 by D-89), `PhaseTwoWalkOnDeviceTest` 11/11, `PhaseThreeWalkOnDeviceTest` 3/3, `NavigationOnDeviceTest` 1/1, `PlaybackOnDeviceTest` 6/6, `TelevisionOnDeviceTest` 2/2, `ControllerNavigationOnDeviceTest` 7/7, `VideoGeometryOnDeviceTest` 5/5, `LibraryBackupOnDeviceTest` 5/5. `PhaseTwoWalk`'s controller walk had failed 4 times in about 22 runs because the test did not wait for a key to arrive; corrected (`8e4d63cb`), it passed 6 of 6. `EpisodeListOnDeviceTest` is a finger's walk and does not apply to a television. With the sources being read again, a film's Play button came 2.2 s after the film was chosen (one measurement).

**Full regression, Windows 11, on `51a2bda4` (2026-12-20, 12:11 to 13:24):** detekt on every module, both third-party notice checks, and 2,425 tests: core 553, design 46, library 566, Android unit tests 76, UI 1,184. Skipped 4. **Failed 3, all in the UI:** `DetailsArrivalFocusTest` twice, which judged focus before the page had been read (corrected in the test), and `DownloadsUiTest.itFitsUnderAThumb` (B-240, not explained). All three passed when run again alone. Device walks and recordings ran on the same machine meanwhile. This is not the candidate's regression.

**The picture against the sound (`SoundAndPictureOnDeviceTest`, physical, 2026-12-20).** A film of 1080p at 23.976 with E-AC-3 5.1, nine minutes of measuring in three parts; the frame on screen against the engine's clock, twice a second, in milliseconds (above zero, the picture is ahead).

| Device | Part | First readings | Last readings | Furthest | Dropped, underruns |
| --- | --- | --- | --- | --- | --- |
| Nothing Phone (2a) | after a pause | 31.6 | 29.1 | 43.0 | 0, 0 |
| | after a seek | 33.2 | 34.1 | 44.3 | |
| Pad 7 | from the start | 18.1 | 33.3 | 40.9 | 3, 0 |
| | after a pause | 37.1 | 36.5 | 56.2 | |
| | after a seek | 5.5 | 12.6 | 28.7 | |
| Fire TV Stick 4K Plus | from the start | 5.1 | 0.0 | 18.9 | 1, 0 |
| | after a pause | 14.4 | 8.2 | 25.2 | |
| | after a seek | 0.6 | 8.3 | 18.8 | |

No growing offset was seen. The phone's first part passed the same check, but its figures had left the device's log. The Pad's first run was stopped: earphones with wear detection had paused it; the run above replaces it, on its own speaker. Not seen by this test: what Bluetooth or a television adds after the player. Each part is three minutes, so a drift that needs hours would not show. On the desktop nothing was measured with Beta 4; RC 1 Part 4 measured 30 minutes on Windows with no offset.

**Full regression, Windows 11, on `0b220a00` (2026-12-20, 15:37 to 16:50, `check --continue --rerun-tasks`, nothing taken from a cache, libmpv supplied):** build successful. 3,028 tests, 0 failed, 63 skipped: Android unit tests 76, core 553, design 46, desktop app 235 (44 skipped), desktop engine 105 (12), library 566 (1), Trakt 23, mpv 84 (1), Jellyfin 81, local 6, Plex 27, SMB 12 (2), WebDAV 23, CLI 7, UI 1,184 (3). Skipped are the window tests and walks that take over the screen, what needs Linux or a POSIX shell, and what needs a live Plex, Jellyfin, SMB or WebDAV server. The run before it, on `b4109628` (14:20 to 15:34), had 3,028 tests, 1 failed (B-242) and 108 skipped, part of them because that working tree had no libmpv. B-242's corrected test came after `0b220a00`: `MiniPlayerTest` 21 of 21, three runs. B-240 did not appear in either run and stays open.

**Workflows and history (2026-12-20):** actionlint 1.7.7, as CI runs it, finds nothing in the workflows of `0b220a00`, and names a fault put into a copy of `release.yml`. gitleaks 8.24.3 over every commit and tag found 7 lines, none a secret: six are the reviewed test values in the commits the release tags reach, one is the names of keyboard shortcuts. They are listed in `.gitleaksignore`.

**Android packages of `0b220a00`, built as an Android-only candidate on Windows 11 with a throwaway key (a rehearsal: not built on GitHub, not signed with the upload key, not for testers):** APK 7,476,747 bytes, bundle 13,838,326 bytes; `dev.rsxdevelops.reflux`, 90034, `0.9.0-beta.4`, minimum SDK 26, target 36, not debuggable, the APK's v2 signature and the bundle's signature verify, aligned for 16 KB pages. The one native library is `libandroidx.graphics.path.so`; no class of the FFmpeg decoder. `release.py verify` without the mode's flag, and `stage-public`, refuse them.

**The phone and the Pad 7 on `0b220a00` (both physical, 2026-12-20).** The release package cannot be installed beside the store's Beta 3 (the same application, another signature), so both ran the debug build of the same commit, `0.9.0-beta.4 (0b220a0)` in About, installed over the debug build before it. The store's Beta 3 was not touched. **An update from Beta 3 itself is not tested.**

| | Nothing Phone (2a), model A142, Android 17 | Xiaomi Pad 7, model 2410CRP4CI, Android 16 |
| --- | --- | --- |
| Instrumented | 35 classes, 115 tests: 95 passed, 20 skipped, 0 failed | 35 classes, 115 tests in the last run of each: 96 passed, 17 skipped, 2 failed |
| The failures | none | both from the invented clips in its library: `LibraryDepthOnDeviceTest` (they have no pictures from a server) and one walk of `ControllerNavigationOnDeviceTest`. With the clips' source out of the library: 7 of 7, and the depth test skips itself, so it is **not verified on the Pad**. On the phone it passes against a real library |
| Cold start | 1.2 s | 1.05 s |
| By touch, looked at | Home, Movies, Shows, Filter, a film's and a show's page, search with a typing error, Sources, adding and removing a folder, Downloads, Settings, About; playback, controls, skip, mini-player | the same without adding a folder, and Sort |
| Playback | H.264 on the device's hardware decoder, AAC; a sound output open and started | the same |
| Picture against sound | `SoundAndPictureOnDeviceTest` passes, 0 frames dropped, 0 underruns | the same |

The media volume was 0: **nobody listened.** The phone's Jellyfin server could not be reached that afternoon, so no film was played from a server; Reflux said so on the film's page and on the cards. Skipped tests are a television's or a controller's on a phone, and those that need a server named. Findings: B-243 (the Pad only; the phone hides the mini-player under its keyboard) and B-244.

**The signed Android-only candidate, built on GitHub (2026-12-20, [run 50623524690](https://github.com/Rifaque/reflux/actions/runs/50623524690), `beta-4` at `afcc56ed`):** successful; the Windows and Linux jobs, the draft and the promotion were skipped. Not tagged, not released, not uploaded to a store, not installed on a device. Its artifact `android-only` is kept until 2027-01-03.

| File | Bytes | SHA-256 |
| --- | --- | --- |
| `reflux-0.9.0-beta.4-android.apk` | 7,476,747 | `9147cf7d3aa01485db457fcecce68635898ebee574602c8d3d81363819092466` |
| `reflux-0.9.0-beta.4-android.aab` | 13,838,023 | `1dcb83a65fa36b2352ee1fc8314e8187ee5f52d39d7e4d2b65657571f9310673` |

Downloaded and checked again on Windows 11: both are signed by the upload key (certificate SHA-256 `288c3810…3b1370`, the one `REFLUX_UPLOAD_CERT_SHA256` names), the APK by scheme v2; GitHub's attestation names this repository, workflow and commit; `dev.rsxdevelops.reflux`, 90034, target SDK 36, not debuggable, aligned for 16 KB pages; the one native library is `libandroidx.graphics.path.so`, and no class of the FFmpeg decoder is in either. `SHA256SUMS` in the artifact is empty, since it lists the files of a public release and there is none; the hashes are in `manifest.json`.

**The update from Beta 3 can only be tested through Google Play:** the Beta 3 on the phone and the Pad 7 is signed by Google Play's key (`4c6bf1c8…b3c1d6`), not the upload key, so Android refuses this APK over it. Play signs the bundle again when it delivers it.

## Beta 4, 2026-12-22: devices, packages, website and the first CI run with the Linux packages

Nothing here is a run of the release candidate. The device results are of debug builds and are repeated on the signed one.

**The instrumented suites (physical, debug builds of the morning's code, before the last playback changes).** "Skipped" is a test whose condition the device does not meet.

| Device | Run | Failed | Skipped | Which |
| --- | --- | --- | --- | --- |
| Nothing Phone (2a) | 134 | 2 | 34 | `SoundAndPictureOnDeviceTest.thePictureKeepsToTheSound`, `TelevisionOnDeviceTest.aFolderChosenByItsPathBecomesALibraryThatPlaysAndSurvivesItsStorage` (B-252, open) |
| Xiaomi Pad 7 | 134 | 2 | 31 | `afterATouchTheDpadTakesFocusAndMovesItAndAChooses`, `theInstalledLibraryIsDescribedAndPictured`: both from the invented clips in its library, as on 20 December |
| Fire TV Stick 4K Plus | Not whole: the application was ended at the storage-permission test, which passed when run alone; the rest, 30 tests, passed | 7, of which 5 again when repeated | 46 | The five are B-251 (open). One, Search's mini-player, was a phone's test (corrected, `ed8d390d`) |

**Codecs (`CodecMatrixOnDeviceTest` and its neighbours, physical, debug build of `6177ec44`):** phone and Pad 29 run, 0 failed, 10 skipped; Fire TV 29 run, 1 failed (E-AC-3 left paused after a seek, B-251), 9 skipped. A picture nothing decodes ends with its reason on phone and Pad (B-249). H.264 in 10 bits plays on the stick.

**Linux packages (clean Ubuntu 26.04 VM, files built locally from `93040955`):** the AppImage says what to install when libmpv is missing, and plays AV1 in software with it; the Flatpak starts, reads a folder chosen through the portal, and plays H.264 with AAC, picture and sound, in software. Upgrade, removal and other formats: not run.

**CI on `9e52de12`** ([run 51090399045](https://github.com/Rifaque/reflux/actions/runs/51090399045)): **red.** Passed: Website, Android, Check on Windows, workflow lint, dependency audit, secret scan, release tools and documentation links. Failed: Check on Ubuntu (`LinuxDesktopEntryTest`, B-255; `MpvEngineTest` with libmpv 0.37, B-249), window tests on Ubuntu (B-253, B-254, and two outdated expectations), interface group 6 on Ubuntu (system packages not downloaded in ten minutes; no test ran). The Release rehearsal's Linux job, with the AppImage and the Flatpak, passed ([run 51090398757](https://github.com/Rifaque/reflux/actions/runs/51090398757)); it publishes nothing.

**The corrections, before the next CI run:**

| What | Environment | Result |
| --- | --- | --- |
| `MpvEngineTest`, `LinuxDesktopEntryTest` | WSL2 Ubuntu 24.04, libmpv 0.37 (VM) | 26 and 9, 0 failed |
| `AboutWindowTest`, `BrowsingWindowTest` | WSL2, Xvfb (VM) | 0 failed |
| `ReturnPlaceTest` | Windows 11 (physical) | 5, 0 failed; its B-254 test failed before the correction |
| `UpdateFlowTest`: a feed built, signed with throwaway keys, served, offered, refused, withdrawn | WSL2 (VM) | 1, 0 failed |
| `:core:verifyReleaseKeys`, with the real public keys | WSL2 (VM) | Passed |
| `tools/release` tests | Windows 11 (physical) | 143, 0 failed |

**Website, on `9e52de12` (Windows 11, physical):** layout at all seven sizes, 46 pages each, no problem; 99 unit tests; the built pages, links, roadmap and accessibility checks, no problem.

**Google TV emulator (`Reflux_TV`, Android 16; an emulator, not a device), debug build:** 67 of 136 tests ended before the run was stopped: 44 passed, 21 skipped, 2 failed. One failure was a phone's test on a television (corrected, `ed8d390d`). The other is open: the emulator's decoder took H.264 in 10 bits and gave neither a picture nor an error. The run stood at a test that waited for some 1,800 invented titles to be looked up (corrected, `3e760a15`).

**Google TV emulator, the whole suite (`Reflux_TV`, Android 16; an emulator, not a device), debug build of `491c302c`, from cleared data:** 136 tests: 88 passed, 47 skipped (a phone's or a touch screen's), 1 failed (B-256). The two outside expectations of the first run are gone: Search's phone test no longer runs here, and no invented library was left behind.

**The `.deb` in the Ubuntu 26.04 VM (`Reflux-QA-Ubuntu-26.04`, GNOME Shell 50.1 on Wayland, libmpv 0.41; a VM, software decoding), file built locally from `491c302c`:**

| What | Result |
| --- | --- |
| Clean install, menu entry, start, a folder chosen in GNOME's dialog, a library of nine films | Passed; the library also came through a hard reset of the VM |
| H.264 + AAC, HEVC + E-AC-3, MPEG-2 + DTS, MPEG-4 + AC-3, VP9 + Vorbis, AV1 + Opus | Picture shown and a sound stream running, at normal speed. Nobody listened |
| H.264 + TrueHD | Plays, but at a quarter of its speed with the VM's own clock (`hpet`, about 75 µs a reading; the guest marks its TSC unstable). The same libmpv without Reflux does the same (0.20 to 0.31), and both run at full speed (1.00) once the guest uses a cheap clock; the Windows machine plays the file at 1.00 with no such change. The VM's clock is the cause, not Reflux |
| A file whose picture nothing decodes; one whose sound nothing decodes | The first says so and stops; the second plays and says there is no sound |
| Removal, then installing again | `/opt/reflux` and the menu entry go; the library is unchanged, byte for byte; a check left scheduled does nothing while Reflux is absent |
| "Notify me of new media" on, Reflux closed, a new film in the folder | The systemd timer is made; the check, started through its unit, found the film and sent the notification. **GNOME did not keep it on screen: B-259**, corrected after this build |
| "Notify me of new media" off | No unit file and no timer remains (AC-BG-04-3) |

The Linux packages built later the same day, in the same VM (each built locally from the commit in its row):

| What | Commit | Result |
| --- | --- | --- |
| `.deb`: installed over an earlier one; the notification of a check | `d84ce3c4` | The library is kept. GNOME keeps the notification in its list, with Reflux's icon (AC-BG-04-1; B-259) |
| AppImage: started on the library of the published Beta 3 (`7113a04`) | `d84ce3c4` | Library format 8 became 11; titles, watched marks and favourites are as they were; a copy of the old library is beside it; the menu entry points at the new file |
| AppImage: HEVC + E-AC-3; HDR10 | `d84ce3c4` | Both play; HDR says "HDR, shown as SDR on this screen" (AC-PLAY-03-3) |
| AppImage: its file deleted | `d84ce3c4` | A check left scheduled does nothing; the menu entry stays until it is removed by hand, as the guide says |
| `.deb`: a WebDAV share with a sign-in | `d84ce3c4` | Read, two films and then four; the sign-in is in GNOME Keyring. With its entry removed, the share asks to be signed in to again, and that works |
| `.deb`: a background check with the keyring locked and Reflux closed | `55ddb907` | No question; the share is passed over and shown as not available, not as signed out; the folder's new film is told (AC-BG-04-2). How a locked keyring is recognised changed afterwards (B-269): to be repeated |
| `.deb`: started with the keyring locked | `a0d1f479` | Window after about four seconds, one question, Cancel respected (B-265): to be repeated for the same reason |
| Flatpak: installed over the published Beta 3 | `a0d1f479` | 18 titles, format 8 became 11, a copy beside it; no notifications section in Settings (B-260) |
| Flatpak: started with the keyring locked | `a0d1f479` | **Failed: B-268**, corrected after this build |
| 150 readings of the keyring's `Locked` property, one after another | none (`busctl`) | GNOME Keyring 50 ended itself six times (B-269). 510 searches for entries instead: none |

**CI on `491c302c`** ([run 51098574998](https://github.com/Rifaque/reflux/actions/runs/51098574998)): **red.** Passed: Check on Ubuntu and on Windows, Android, window tests on Ubuntu, Website, dependency audit, secret scan, workflow lint, release tools and documentation links. Failed: interface groups 3, 6 and 7 on Ubuntu (system packages not downloaded in ten minutes; no test ran; corrected, `ef42f3c0`) and group 4 on Windows (B-257, one test, not reproduced in 83 runs). Group 4 on Ubuntu was cancelled by a push.

**CI on `b20f2f06`** ([run 51114077699](https://github.com/Rifaque/reflux/actions/runs/51114077699)): **red, by one bookkeeping check.** Every job that runs tests passed: all sixteen interface groups (eight on Ubuntu, eight on Windows), Check on both, Android, window tests on Ubuntu, Website, audits, lint, release tools. "UI tests, every one once" failed: the plan did not name the four pictures of `WebsitePilotCaptureTest`, which are made on request and skip themselves otherwise. The release rehearsal of the same commit passed ([run 51114077696](https://github.com/Rifaque/reflux/actions/runs/51114077696)).

### A locked keyring, with the packages of `2679a001` (Ubuntu VM, 2026-12-23)

Environment: `Reflux-QA-Ubuntu-26.04`, a **VM**; GNOME Keyring 50; a WebDAV share on the VM itself. `.deb` sha256 `44ab5d2a…1138`, Flatpak `e0f1f87e…c9a2`.

| Step | `.deb` | Flatpak |
| --- | --- | --- |
| Start with the keyring locked | 8 starts, one question each | 2 starts, one question each |
| Cancel | No second question in 14 s | No second question in 15 s |
| Try again, answered | The share is back, no restart | The share is back, no restart |
| Answered at the start (AC-LINUX-01-1) | Share connected without a restart, with `dc64ce50` | Keyring reachable after an answer that took more than 10 s |
| Scheduled check, locked (AC-BG-04-2) | 8 runs: no question, not marked signed out, only the new films told | The Flatpak has no scheduled check (B-260) |
| `gnome-keyring-daemon` ended | Never | Never |

`dc64ce50` itself failed the first row twice in four starts (B-270), and CI's Check on Ubuntu (run 51139968415).

### Formats and lifecycle of the Flatpak, and the other two (Ubuntu VM, 2026-12-23)

The Flatpak of `2679a001`, with its own libmpv, in the **VM** above: every picture is decoded in software there. Each film was played from its page; "plays" means the picture moved between two captures and PipeWire showed Reflux's stream running. Nobody listened.

| Film | Result |
| --- | --- |
| H.264 + AAC; HEVC + E-AC-3; MPEG-2 + DTS; H.264 + TrueHD; MPEG-4 + AC-3; VP9 + Vorbis; AV1 + Opus | All seven play, picture and sound stream |
| Sound that nothing decodes | The picture plays; no sound stream |
| Picture that nothing decodes | "This device can't decode this file's video." |
| Removed, and installed again | Application and menu entry go and come back; the library is the same, byte for byte |

The first capture of MPEG-2 + DTS stood still: the keys had gone to Home's film and paused it. It was run again on the right film. TrueHD plays slowly in this VM, whose clock is the cause.

The tarball and the AppImage of `2679a001` start on an empty library of their own. Their formats were not run again: they use the system's libmpv, as the `.deb` does.

**CI on `dc64ce50`** ([run 51139968415](https://github.com/Rifaque/reflux/actions/runs/51139968415)): **red**, by two failures. Check on Ubuntu: the Secret Service round trip (B-270, a defect). Interface group 6 on Ubuntu: `KeptPageUiTest.aPageThatWaitsReadsOnlyOnceWhatItWaitsForIsSo`, a fault of the test: it took a wait of two seconds to be counted on the test's clock, and it is counted on the machine's. Held for 2.5 s it failed on Windows too; the test now gives a wait that cannot run out, and its sibling keeps the real limit. The other fifteen interface groups, the window tests, Android, Website and the audits passed. The Release rehearsal ([51139968862](https://github.com/Rifaque/reflux/actions/runs/51139968862)) passed.

**CI on `b8b624c6`** ([run 51152503312](https://github.com/Rifaque/reflux/actions/runs/51152503312)): **green, all 27 jobs**, on the first attempt: Check and the interface groups on Ubuntu and Windows, "UI tests, every one once", Android, window tests, Website, audits, lint and release tools. The release rehearsal of the same commit ([run 51152505232](https://github.com/Rifaque/reflux/actions/runs/51152505232)) passed too. In `dc64ce50`'s run "UI tests, every one once" had also failed, because the plan did not name eight pictures that are made on request; it names them now.

**CI on `8f26b995`** ([run 51163355041](https://github.com/Rifaque/reflux/actions/runs/51163355041)): **green, every job**, on the first attempt.

### The Windows installer, playback and background check (Windows 11 VM, 2026-12-22 and 23)

Environment: `Reflux-QA-Windows-11-Final`, a **VM** (Windows 11 Home 26300, Defender on, no 3D, so nothing here says anything about hardware decoding). Setup of `5102548c`, 0.9.0-beta.4, unsigned, sha256 `2b564aa2…173e`; the published Beta 3's setup, `579f6abf…d61c`. Sound is the level Windows measures on Reflux's own session; nobody listened.

| Step | Result |
| --- | --- |
| Setup while Beta 3 is open | Stops with code 7 and says to close Reflux. Nothing changed |
| Beta 3 with a library of nine films, then setup | 20 s. The library is untouched by setup; Beta 4's first start copies it (format 8), then changes its format. Titles and the watched mark are kept |
| H.264 + TrueHD, AV1 + Opus, HEVC + E-AC-3, MPEG-2 + DTS, MPEG-4 + AC-3, VP9 + Vorbis; HDR10 | All play. Sound measured on each of the first six |
| Sound that nothing decodes; a picture that nothing decodes | The first plays silent; the second says "This device can't decode this file's video." |
| "Notify me of new media" on; Reflux closed; a film added; the scheduled task run by hand | The task ends in 11 s with code 0, and Windows shows "Movie added". Its own half-hour trigger: last row |
| "Notify me of new media" off | The scheduled task is gone. A task left behind when the VM was switched off in the middle was gone after the next start |
| Uninstall while Reflux is open | Refused, code 1, nothing removed |
| Uninstall with notifications on | Program, folder, Start menu entry, scheduled task and the notifications' registry key are gone (AC-BG-03-2, B-250). The library is the same, byte for byte |
| Setup's own windows: folder, Start menu, desktop shortcut, progress, last page | As designed, by keyboard. Cancelled at 80 %: no file, folder or entry left |
| Clean install, opened from the last page | First-run page; the shortcuts chosen are there |
| Installed again over the kept library | Titles and watched marks are back, and so is the scheduled task |
| Its own half-hour trigger, Reflux closed (AC-BG-03-1) | Started by itself at 13:59:02 by the guest's clock, five minutes after the film was added; done 13 s later, one film found and told. Windows' notification list has one entry, "Movies added: Night Ferry, Lantern Road" |

The guest froze once and was switched off and on; the step under way was run again. The trigger's first run, half an hour earlier, told nothing: the file put there was a copy with the size and time of films already known, which counts as the same file.

### Starts of Beta 3 and Beta 4 on Windows (physical computer, 2026-12-23)

Environment: the Windows 11 development machine (**physical**), Defender on, not in use; the published Beta 3's program and the zip of `5102548c`, each with an empty library in a folder of its own. Forty starts each in batches of ten, in the order 3, 4, 3, 4, 4, 3, 3, 4, timed from outside until the window is there. The computer grew slower during the hour, for both; a website test ran for a few seconds during Beta 4's third batch.

| | Medians of the four batches | Mean of those | All forty: median, 90th percentile, slowest |
| --- | --- | --- | --- |
| Beta 3 | 2,415; 2,545; 3,044; 3,076 ms | 2,770 ms | 2,918; 3,097; 3,761 ms |
| Beta 4 | 2,462; 2,623; 2,733; 3,195 ms | 2,753 ms | 2,672; 3,308; 5,071 ms |

A start with its files already in the system's cache is no slower than Beta 3's (AC-PERF-02-2), and within D-39's targets (5 s, 7 s). The very first start of each program's files took 3.8 s (Beta 3) and 4.6 s (Beta 4). A start straight after the computer is switched on was not measured on this machine.

### Home and the details page looked at, every size (renders, 2026-12-23)

Environment: the toolkit's own drawing on the Windows 11 computer, with invented films; **not** a device. `HeroRendersTest`, `SeasonSideRoomTest` and `DetailsRenderTest` with `-Preflux.screenshots`.

| What | Sizes | Result |
| --- | --- | --- |
| Home: usual, 200 % text, a long title, some sources away, all away, empty library | Phone (both directions), small and large tablet, desktop, television | Every picture looked at. Two faults at 200 % text, corrected (B-275) |
| Home, usual | A tablet upright; desktops 1100, 1440 and 1920 wide | No fault (AC-HOME-08-1) |
| A show with twenty seasons and long titles, at 100 % and 200 % text | The six sizes, and 1920 and 2560 wide | Every picture looked at. One fault in wide windows, corrected (B-276); the rest as designed (AC-DETAIL-06-5) |

### New media on Google TV (emulator, 2026-12-23)

Environment: the AVD `Reflux_TV`, Google TV on Android 16, an **emulator**; the debug build of `f05231c1`, a folder on the device. The television's clock was moved on by an hour for each check, because the system does not run hourly work early; the check itself was the system's own job, with Reflux closed.

| Step | Result |
| --- | --- |
| "Notify me of new media" turned on | An hourly job is scheduled. Settings says "A television may show no notification at all; What's new in Reflux has everything." |
| A followed show gets an episode | Found; the notification is "Episode added: Lantern Bay - Episode 3 added for Season 1" |
| Another an hour later | The same notification changes to "Episodes added: Lantern Bay - 2 new episodes for Season 1". There is no second one (AC-NOTIF-05-2) |
| What Google TV shows of it (AC-BG-05-2) | Nothing: no banner over the launcher, and no list in its quick settings. The system holds it |
| Its launcher's "Continue watching" | Only applications Google has approved appear there, so a build installed by hand does not. Reflux's entry is written to the system's Watch Next all the same (`WatchNextOnDeviceTest`) |

With the build that has B-274's fix, in the same emulator: `WatchNextOnDeviceTest` 5 of 5, among them a new episode found by the background check that reaches the system's Watch Next row (AC-BG-05-1); `CodecMatrixOnDeviceTest` and `SeekabilityOnDeviceTest`, 3 of 3 each. Before the fix the first of these failed at H.264 in ten bits, which loaded without end. AC-3, E-AC-3, DTS and TrueHD play without sound there and Reflux says so; MPEG-2, MPEG-4 and H.264 in eight bits show a picture; ProRes and FFV1 end with "no decoder".

An episode with exactly the size and the time of another file in the folder is taken for that file, moved, and is not told. The first test file was such a copy.

### CI on `a4b36398`, and the controller walk of collections (2026-12-23)

**CI run 51181345461 is red** (GitHub's Windows runners): five tests failed in three of the shards.

| Test | Cause |
| --- | --- |
| `ControllerGlyphTest` (2), `FiguresAndMiddleTest` (2) | A fault of B-275's change: every text asked for the layout, also where none is provided. It asks only for a title that keeps its words whole. The change had been checked with the suites thought to be affected, not with the whole module |
| `OneTapDownloadTest.aTapOnAPausedCopyContinuesIt` | A fault in the product that a slow machine showed: B-279 |

Environment of what follows: the toolkit's tests on the Windows 11 computer.

| What | Result |
| --- | --- |
| A collection made, named, filled, arranged, renamed and deleted with a controller's D-pad and A alone (`CollectionsByControllerTest`) | Failed at first: B-277 and B-278. Passes with both corrected |
| The same tasks with a keyboard (`KeyboardTasksTest`) | Pass |
| From Back into the page, on the layouts of a desktop, a tablet and a phone (`TopBarFocusTest`) | Pass |
| The other suites that depend on focus, 26 classes | Pass |
| `OfflineTest.aCopyPausedOrRemovedAsItsTurnComesIsNotMade` | Fails without B-279's correction, passes with it |

### Windows and screen readers, the installed package (VM, 2026-12-23)

Environment: the Windows 11 virtual machine, a **VM**; `reflux-0.9.0-beta.4-windows-x64-setup.exe` built from `a402954a` (not the candidate), installed over an earlier Beta 4 build. The Java Access Bridge was turned on for the user by its settings file, which is what NVDA writes when it is set up. The window was read through the bridge by a small client, not by a screen reader.

| Reader's way in | What it is given |
| --- | --- |
| Java Access Bridge (NVDA, JAWS) | 58 elements of Home, 20 with a name: every control, its kind (button, tab, label), the chosen tab, "watched" on a poster (B-273) |
| UI Automation (Narrator) | One unnamed pane. Narrator cannot read Reflux |

### CI on `a402954a` (2026-12-23)

CI run 51190513001 is **green**, every job, on GitHub's runners. The release workflow's rehearsal on the same commit (51190512984) passed too: it builds and signs nothing for release. Commits after this one need their own run.

### Three criteria on Android (emulators, 2026-12-23)

Environment: the AVDs `Reflux_Phone` and `Reflux_Tablet`, Android 16, **emulators**; the debug build of `a402954a`.

| What | Phone | Tablet |
| --- | --- | --- |
| An episode's opened description after the device is turned (`PhoneCriteriaOnDeviceTest`, AC-DETAIL-04-4). Reflux handles the turn itself, so the system does not make the activity anew | Stays open | Stays open |
| The background chosen for subtitles, in a capture of the screen (the same class, AC-SUB-01-1) | There, and not before it is chosen | The same |

### The main tasks with TalkBack (emulator, 2026-12-23)

Environment: `Reflux_Tablet`, an **emulator**; TalkBack 16.0, driven by gestures of a virtual touchscreen, with what it says shown on the screen. The debug build of `a402954a`. No person listened.

| Task | Result |
| --- | --- |
| Reading Home | The navigation as tabs, headings as headings, a film with its year, what is left and "not connected" |
| Adding a folder: Sources, Add media, Android's folder picker, and back | Done; reading goes on at Add media |
| Finding the film in Movies, opening it, playing it | Done |
| The player | The controls stay while TalkBack is on. Each has a name; the timeline says "0:17 of 0:40"; Stop playing leaves it |
| Settings | Headings, and each switch with its explanation |
| Where reading begins on a page that opens | In the navigation, not on the page: [B-280](../BETA-BUG-TRACKER.md#b-280-with-talkback-a-page-that-opens-is-read-from-the-navigation) |

Narrator cannot read Reflux on Windows; that is a recorded limit (B-273). With this, AC-UX-21-2 is recorded for both.

### The first start after the computer is started (VM, 2026-12-23)

Environment: the Windows 11 virtual machine, a **VM** with a virtual disk, no 3D and Defender on: slower than a computer, so the comparison counts and not the seconds. Before each start it was shut down and started again, then left for 45 s after its desktop answered. Beta 3 (the published package) and Beta 4 (`a402954a`) took turns, each with its own library. Measured from opening Reflux to its window.

| | Five starts | Median | Slowest |
| --- | --- | --- | --- |
| Beta 3 | 14.2; 12.2; 11.9; 12.1; 11.6 s | 12.1 s | 14.2 s |
| Beta 4 | 10.4; 10.9; 10.4; 11.8; 11.9 s | 10.9 s | 11.9 s |

Beta 4 is not slower (gate B5's first half). Both are above D-39's 5 s and 7 s here. **What is left, from Beta 4's own trace of one start of 11.0 s:** about 3.2 s before the Java runtime runs, 3.2 s opening the library, 2.7 s until the window is made, and the rest drawing it: files read for the first time after the restart. With the files in the system's cache the physical computer starts in 2.8 s (above), within the target. A first start after a restart is not measured on a physical computer.

Two earlier rounds are not counted: in one, Java's accessibility bridge was turned on for Beta 4 alone; in the other it kept Beta 3 from starting at all (B-273).

### The website's old addresses (2026-12-23)

`website/scripts/check-addresses.mjs` holds the list of what the published site answers: 39 addresses, and 135 places within pages that it links to. Against the site itself: none fails. Against the new site, built and served locally with its own redirects: **every address answers**, `/privacy` and `/terms` among them, and so does every place but 36: the headings within one version's changes, now on a page for each version, the entry of an alpha, and a button on Home. The deployed site is asked when Beta 4 is (AC-WEB-13-1).

### Linux and screen readers (Ubuntu VM, 2026-12-23)

Environment: `Reflux-QA-Ubuntu-26.04`, a **VM**, GNOME on Wayland, the `.deb` of `2679a001`, accessibility turned on for the session and off again after. Read through AT-SPI, which is what Orca reads; Orca itself was not run. GNOME's calculator, started beside it, gives 37 elements. Reflux is not in the list: **Orca cannot read it** ([B-281](../BETA-BUG-TRACKER.md#b-281-on-linux-no-screen-reader-can-read-reflux)).

### The Windows setup and a folder it cannot use (VM, 2026-12-23)

Environment: `Reflux-QA-Windows-11-Final`, a **VM**; the setup of `a402954a`, run without its windows and with its log read.

| Asked for | Result |
| --- | --- |
| Another folder while Reflux is installed | Stops with code 7: it is already installed, and where; uninstall it first to move it. The installation is untouched |
| `C:\Windows\RefluxQA`, which the person may not write to | Stops with code 4 and Windows' reason, "Access is denied". Nothing is left |
| A drive that is not there | "That drive isn't there, or can't be used. Choose another one." Nothing is left |
| A name with a character Windows does not allow | Says which characters. Nothing is left |
| The usual folder, after these | Installed |

### Android: downloads and background checks with Reflux out of sight (emulator, 2026-12-23)

Environment: `Reflux_Phone` (Android 16), an **emulator**; the debug build of `d0d4e69f` with B-282's fix; a WebDAV share on the computer with made-up films. The checks were started by hand (`cmd jobscheduler run -f`) with the emulator's clock moved on, so this shows what a check does, not when Android runs it.

| Done | Result |
| --- | --- |
| A download, Reflux left, the notification open | The film's name, percent and bar, Pause and Cancel |
| Pause, then Resume | "Paused" with Resume and no bar; then it goes on from where it was |
| The download finishes | The notification goes. With "Notify me of new media" on: "Download finished", the film's name |
| Android stops the job (`cmd jobscheduler stop`) | "Paused" with Resume |
| Reflux not running, a film added to the share, a check one hour after the last reading | Nothing is read: a share without a change signal is read every two hours |
| The same, more than two hours after | "Movie added", the film's name |
| A forced stop | The scheduled check is gone. After the next start it is scheduled again, and a film added meanwhile is in the library |

### What Google TV does with a notification (emulator, 2026-12-23)

Environment: `Reflux_TV` (Android 16, Google TV), an **emulator**; the debug build of `36d845f6`. An episode was added while Reflux was not running, and the check started by hand.

Android has the notification ("Episodes added", the show and how many). **Google TV shows it nowhere:** not over its home screen, and not in the panel at the side. Settings says this already ("A television may show no notification at all; What's new in Reflux has everything"), and nothing more is to be promised. Another maker's television may differ.

## The signed candidate of `0.9.0-beta.4` (2026-12-23)

Commit `36d845f6`, versionCode 90035, built and signed on GitHub: [run 51218941057](https://github.com/Rifaque/reflux/actions/runs/51218941057). Not published, not tagged, and in no store.

**CI on that commit.** [Run 51215397693](https://github.com/Rifaque/reflux/actions/runs/51215397693): green, 27 of 27 jobs. Its Release rehearsal (51215397675) stopped once when a packaging tool did not download, and passed when repeated. A second run of the same commit, on `beta-4` ([51218941243](https://github.com/Rifaque/reflux/actions/runs/51218941243)), is green only after its failed jobs were repeated: two of the interface groups on Linux had not started, because Gradle and a plugin did not download. No test failed in either. The run for the tag `v0.9.0-beta.4`, the same commit ([51276202762](https://github.com/Rifaque/reflux/actions/runs/51276202762), 23 December), is also green only after one job was repeated: one of the interface groups could not download a Gradle plugin and ran no test (B-123). All 27 passed on the second attempt; that is a repeat, not a clean full run.

### The files

Every checksum matches, the release tool's own check passes, and each file has GitHub's build attestation.

| File | Bytes | SHA-256 | Signed |
| --- | --- | --- | --- |
| `reflux-0.9.0-beta.4-android.aab` | 13,867,854 | `8b5d6bbf43e58ff4d537d32754a1ffe51276c9f6ab3314251973ae98ebd3d303` | Yes, the upload key |
| `reflux-0.9.0-beta.4-android.apk` | 7,493,131 | `43ff96e7a38e022dc1a0058493e3ccf89c087703be88d4441661b620ac49765c` | Yes, the upload key |
| `reflux-0.9.0-beta.4-flatpak-libmpv-source.tar.xz` | 13,387,748 | `29d37f18a587b4363f18851b706deb9488d2fba32482eba89b61d9588c0d6bac` | Source |
| `reflux-0.9.0-beta.4-libmpv-source.tar.xz` | 62,568,712 | `53853ac9089204270fcd4db16ce6e3d5660af0f41dde765c3fb12a489d1c9bfa` | Source |
| `reflux-0.9.0-beta.4-linux-amd64.deb` | 88,618,780 | `4bac5598385a546a61e31b7cdf54a2f33c28e4826d35e471e9574af14839f600` | No; checksum and attestation |
| `reflux-0.9.0-beta.4-linux-x64.tar.gz` | 99,348,560 | `1cd66e69f0f92f60f42ca13cc70abe6665dd70989efed76ad11815b5b86dfea1` | No; checksum and attestation |
| `reflux-0.9.0-beta.4-linux-x86_64.AppImage` | 96,082,424 | `ae655f796de13b57cfe90d2c05c92c2363a3007422b5509f9d91009ac0ed982b` | No; checksum and attestation |
| `reflux-0.9.0-beta.4-linux-x86_64.flatpak` | 86,998,240 | `454c89c194293ef0ebdc1cf5b8fabbd716893a4c806e88e9e42876c598e9dccc` | No; checksum and attestation |
| `reflux-0.9.0-beta.4-linux-x86_64.pkg.tar.zst` | 97,417,684 | `29cf035df36e25c31e9c36833172f191b5e85d4562aead79597f465dd1f788bf` | No; checksum and attestation |
| `reflux-0.9.0-beta.4-linux-x86_64.rpm` | 88,571,537 | `7cf510a2c55a0a9b1c4ec6f7095987673e835229110d3aa7cef81e3de8c097ed` | No; checksum and attestation |
| `reflux-0.9.0-beta.4-windows-x64-setup.exe` | 99,215,609 | `a4cb9ca6104301eba2135ccf4096ce01a00de4e076237b616e57ee5a0110353c` | No publisher certificate (D-41) |
| `reflux-0.9.0-beta.4-windows-x64.zip` | 114,300,589 | `2390221c7c5ce94551bb29647fdfb5c547477a7d6e587bb1d79e85e7124cb651` | No publisher certificate (D-41) |

The APK's certificate is the one of Beta 1 to Beta 3. The APK and the bundle target Android 16 (API 36), start at API 26, are not debuggable, and hold one native library, AndroidX's; **no FFmpeg**. The Windows files hold `libmpv-2.dll`, which has FFmpeg in it (LGPL build), with its source archive beside them. The licence, the notices and the third-party texts were read in the Windows zip, the tar.gz, the `.deb`, the RPM, the Arch package, the AppImage and the Flatpak.

### Windows (VM)

Environment: `Reflux-QA-Windows-11-Final`, a **VM** without 3D, Microsoft Defender on and unchanged.

| Done | Result |
| --- | --- |
| The published Beta 3's setup from Explorer, then the candidate's over it | "Update Reflux", from 0.9.0-beta.3 to 0.9.0-beta.4; the log names `36d845f` |
| The library | Format 8 to 11, integrity good, a backup made; source, profile, 12 titles, 13 versions, 13 tracks and the place in a film all kept |
| Starting with Java's accessibility bridge on (B-273) | Starts |
| H.264, HEVC, HDR, AV1, VP9, MPEG-2, MPEG-4 | Play, decoded in software, each with a running sound stream. A film without sound plays silent |
| Uninstall; install again | Nothing left but the library; the library is back |
| Silent installation over itself | Exit code 0 |
| The zip | Closes as one process, in each of the three ways |
| Defender's scan of the downloads and the installed folder | Nothing found |

**One run is not counted.** Defender stopped the setups in it, Beta 3's published one included, as `Behavior:Win32/SuspClickFix.G2`. They had been started by a hidden command typed into the Run box. The same files opened from Explorer, and the same silent installation from a visible window, run without a finding. No exclusion was added.

### Linux (VM)

Environment: `Reflux-QA-Ubuntu-26.04`, a **VM**, GNOME on Wayland, libmpv 0.41 from Ubuntu, decoding in software.

| Done | `.deb` | AppImage | Flatpak | tar.gz |
| --- | --- | --- | --- | --- |
| Starts, and the log names `36d845f` | Yes | Yes | Yes | Yes |
| H.264 + AAC, HEVC + E-AC-3, MPEG-2 + DTS, H.264 + TrueHD, MPEG-4 + AC-3, VP9 + Vorbis, AV1 + Opus | Picture, sound stream running | The same | The same | The same |
| Sound in a format nothing decodes | Plays silent | The same | The same | The same |
| Video in a format nothing decodes | "This device can't decode this file's video." | The same | The same | The same |
| Removed | Nothing left but the library, with `remove` and with `purge` | — | The library is kept | — |

A library in Beta 3's format, opened by the `.deb`: format 8 to 11, one source, one profile, 14 titles, 14 versions and the place in a film kept. An older Flatpak is replaced by the candidate's with the same command.

**Nobody listened:** a running sound stream is what was read. Eleven plays were repeated: in nine, all with the Flatpak, the keyring's password was being asked for and no film was started; one AppImage play had no window and two had opened Home's film. A first round with the tar.gz is not counted either: its clicks missed the search and opened another film. **The keyring:** with a locked one, a start asks once; after Cancel it does not ask again, and the rest of the library works.

### The packages on other distributions (containers, 2026-12-23)

The candidate's own files, compared byte for byte, each in a new **container**: no desktop, no sound, no film. The "next version" is the same content with a higher number, made for this test only.

| File | Passed on | What was done |
| --- | --- | --- |
| `.deb` | Ubuntu 24.04 and 26.04, Debian 13 | Install, start, update, downgrade, install again, remove, purge: 27 checks each |
| `.rpm` | Fedora 44 and 45, Rocky Linux 10, AlmaLinux 10 | The same 27 |
| `.pkg.tar.zst` | Arch, CachyOS, Manjaro | The same 27 |
| `.tar.gz` | Ubuntu 22.04 and 26.04, Debian 12, Fedora 45, Arch, openSUSE Tumbleweed | Extract, start with the distribution's libmpv, menu entry made and taken away, folder deleted: 10 each |

Debian 12 refuses the `.deb`, as its guide says; the archive is for it. Runs that ended because a distribution's server did not answer, or because two runs shared one package cache, were repeated alone and passed.

### The install guides, followed word for word

The website's Linux guide in that VM: the checksum command, and the commands of the `.deb`, the Flatpak, the AppImage and the tar.gz, each then started. The attestation command, on Windows. All do what the page says. Installing the very same Flatpak again is refused by Flatpak ("already installed"), which the page does not promise. The Windows guide: the setup and the zip, above. The guides for Android and Fire TV need the stores.

**The guides on using Reflux**, the same day, with the signed candidate in the phone **emulator** (Android 16, its changes thrown away) and a folder of test films:

| Guide | Followed | Result |
| --- | --- | --- |
| Quick start | Choose a folder, the scan, Home filling, Play | As written |
| Your library | Identify, its search | As written. The online match was seen, not taken |
| How playback works | The recommended version and why, Always play this, Let Reflux choose, stopping and resuming, From the start | As written, but for "Info": it is Playback details, under Advanced, since Beta 4. Corrected. The reason a version cannot be played is cut off on a phone (B-286) |
| Profiles | A second profile, switching, logging out, the Guest | "Settings has Switch profile and Log out" was Beta 3's; Beta 4 has them on the profile page. Corrected. A PIN was not set |
| Adding sources | Leaving a source out, playing from its page, bringing it back | As written. A server and removing a source were not tried |
| Troubleshooting | The support report | As written: it opens the share sheet |

A place is kept from one minute on, so a film stopped at forty seconds starts again; that is the rule, not a fault.

**The Linux guide's tabs**, by their own commands, as an ordinary user with `sudo`, in new **containers** with the candidate's tar.gz: Ubuntu 24.04 and 22.04, Debian 12, Fedora 45 and Arch, nine steps each, all pass (checksum, libmpv, extract, start with libmpv loaded, the menu entry, taking it away, the folder and the library deleted). Two runs on Arch ended because its package server did not answer; the third, with packages kept from the morning's run, passed. A first run on Ubuntu 24.04 hung on a question of the package manager that the script answered wrongly. The page had no word on the RPM and Arch packages; it has now.

**The website as it will be on the day.** The site was built with the candidate's manifest as Beta 4's record, which is what publishing writes. `check-dist` refused it: the Linux guide named Flathub. The sentence was changed, not the check. Then: 46 pages without a problem, 39 addresses and 99 places of the published site answered, and no layout problem on any page at five sizes (phone upright and on its side, tablet, laptop, desktop). Served on the computer; the deployed site is not checked by this.

The guides for Android TV and Fire TV, and the steps of the Android guide before the installation, need the stores.

### Android and Google TV (emulators)

The signed APK, in **emulators** (Android 16) whose changes were thrown away.

| Done | Google TV | Phone | Tablet |
| --- | --- | --- | --- |
| The signed Beta 1 updated by the candidate | Yes, by way of 90034 | Yes | Yes |
| The library after it | Films and shows kept, backup made | Migrated | Migrated |
| Playback | A film plays | Not tried | AV1, VP9 and H.264 play with sound, MPEG-4 without: the emulator has no AC-3. Ten-bit HEVC and MPEG-2 are not decoded there, and their pages say so |
| A network share added in Reflux | — | — | Yes, 9 films |

**Beta 3 to the candidate, phone emulator (2026-12-23).** Beta 3 was built again from its tag's code, a network share with 15 films was added, one film made a favorite and another left at 1:12. The candidate's own APK then updated it. **Both were re-signed with one throwaway key**, because the published Beta 3 for Android is Google Play's. Kept: the source, all 15 films, the favorite, and the place in the film, which goes on from 1:12. A backup of the library in format 8 was made first. It says nothing of Google Play's own delivery, which stays open.

### The upgrade on the phone and the Pad 7 (physical)

Nothing Phone (2a), Android 17, and Xiaomi Pad 7, Android 16, both **physical**, both with Beta 3 (90033) from Google Play. The signed APK, given to each over USB as an update, is refused: `INSTALL_FAILED_UPDATE_INCOMPATIBLE`. Google Play signs what it delivers with its own key, and the APK carries the upload key. Beta 3 and its library were left as they were on both. Only a release delivered by Google Play can test the upgrade.

**Google Play's Beta 3 to Google Play's Beta 4, Xiaomi Pad 7 (physical, 2026-12-23): PASS.** An everyday installation with a Jellyfin server reached over a VPN. The store's page read 0.9.0-beta.4; its Update button was pressed at 13:16 and the update was in place at 13:17. Nothing was uninstalled or cleared.

| | Beta 3 | Beta 4 |
| --- | --- | --- |
| Version, installer | 90033, `com.android.vending` | 90035, the same installer; the first install's date unchanged |
| First start | | 0.5 s, no question and no second setup. The library was copied (format 8) before it was changed |
| Source | One server, 185 films, 42 shows | The same, still signed in; it was read again at once |
| Every film's title and marks, compared one by one | 185 | 185. 184 the same; one watched film now also shows the time left of its second viewing (B-201's fix) |
| Every show | 42 | 42. Five now also say what is watched of them, which Beta 3 did not show |
| Continue Watching | Four films at the front | The same four, the same order and time left |
| A film left at 9:06 | | Goes on from there |
| Downloads | 3, 11 GB | The same 3; one played, picture and sound stream running |
| Settings, profile | Metadata and menu sounds on; rumble and Media Atmosphere off; one profile, no PIN | The same; New media notifications are off |
| A film from the server | Not tried before the update | Plays, but stopped to load again several times |

The film from the server received 2 to 3 Mbit/s with answers in 93 to 165 ms, so the connection explains it; without a run on Beta 3 to compare, that Reflux has no part in it is not shown. A touch on the timeline while it was loading did nothing. Not covered here: a PIN, a favorite, a collection, a download played with the network off, and sound as heard (the tablet was muted). 

**Google Play's Beta 3 to Google Play's Beta 4, Nothing Phone (2a) (physical, 2026-12-24): PASS.** An everyday installation with the same kind of server, reached over a VPN. The store's page read 0.9.0-beta.4; its Update button was pressed at 01:29:13 and the update was in place at 01:29:19. Nothing was uninstalled or cleared. The battery was at 3 to 5 %, charging.

| | Beta 3 | Beta 4 |
| --- | --- | --- |
| Version, installer | 90033, `com.android.vending` | 90035, the same installer; the first install's date unchanged |
| First start, and a later cold start | | 0.90 s and 0.94 s; no question, no second setup |
| Every film's title and marks, compared one by one | 185 | 185, all the same |
| Every show | 42 | 42. Five now also say what is watched of them |
| Continue Watching | Avengers: Endgame, Thunderbolts*, Dune: Part Two, Captain America, with their time left | The same |
| Source, profile, settings, downloads | One server, signed in; one profile, no PIN; metadata and menu sounds on, haptics, rumble and Media Atmosphere off; no download | The same; New media notifications are off |
| A film from the server | Starts in 5.1 s, then 55 s without a stop | Three readings: starts in 11.2 s, with one stop of 2.2 s eleven seconds later; then 42 s without a stop at about 10 Mbit/s; a second start in 7.5 s, 12 s without a stop |
| Its place | | Goes on from the second it was left at, twice |

The server answered in 73 ms on average during Beta 3's reading and in 164 ms before Beta 4's first. With one start on Beta 3 and two on Beta 4, over a connection that varied that much, a slower start is neither shown nor ruled out.

| Google Play's Beta 4 on the phone (physical, 2026-12-24) | Result |
| --- | --- |
| A download with Reflux in front | PASS: 162 MB in just under two minutes |
| **The same with Reflux out of sight, over a VPN** | **FAIL, twice of twice (B-287):** nothing more arrives about six seconds after Reflux is left |
| What becomes of it | It goes on from where it was, by itself after about two and a half minutes the first time; the second time it had not after six minutes and was due in ten, and "Retry all that stopped" started it at once |
| The question about notifications, left unanswered | The download runs, and its page says that there will be no progress outside Reflux |
| The finished copy | Plays with no traffic from the server; subtitles are offered; the sound goes on with Reflux out of sight, and Reflux comes back to it |
| Full screen and back; the mini-player; Back; Search | PASS |
| The copy removed | Gone, and its space with it |
| Crashes | None |

An episode started and stopped after some seconds stays in Continue Watching as the show's next episode; only clearing the watch history takes it away. That is how started shows work, in Beta 3 too. Not covered: a PIN, a favorite, a collection, the network switched off, the screen off, and sound as heard.

### B-287's fix: downloads with Reflux out of sight (physical phone, 2026-12-24)

Nothing Phone (2a), Android 17, **physical**. Debug build of `bbc81b88` (versionCode 90036) as an application of its own, beside Google Play's. Made-up films of 13.2 MB from a share on the development computer, held to 150 KB/s so that each takes about 88 seconds. Every download was started in front, Reflux was left after about 6 seconds, and the copy's size was read every 5 seconds to its end. All of them finished, whole.

**Home network, no VPN**

| What was done | Result |
| --- | --- |
| Left, and Reflux opened again halfway | Finished in 89 s; its page showed the progress |
| Wi-Fi off for 20 seconds (the phone went to mobile data, which cannot reach the share), then on | Went on after Wi-Fi was back; finished in 110 s |

**With a VPN**

| What was done | Result |
| --- | --- |
| Share on the home network, VPN on, left | Finished in 88 s. Before the fix nothing more arrived about 6 seconds after leaving |
| Share reached through the VPN, left | Finished in 89 s |
| Share reached through the VPN, VPN off for 20 seconds | Broke off, went on when the VPN was back; finished in 110 s |
| Share on the home network, VPN turned off halfway and left off | Broke off; Android ran the work again after about a minute; finished |
| Share on the home network, VPN turned on halfway | Broke off; tried again after 30 seconds, as planned; finished in 116 s |

A debug build, not the signed one, and small films: 5 GB with the screen off was not tried.

### The signed Android candidate 90036 (2026-12-24)

Run 51550206121, from `dd0be118`, whose CI passed at the first attempt (27 of 27 jobs, run 51548765281).

| Checked | Result |
| --- | --- |
| Both files against their manifest; provenance of each | PASS |
| Package, version, target | `dev.rsxdevelops.reflux`, 90036, `0.9.0-beta.4`, SDK 36 |
| Signer | the upload key, `288c3810…` |
| APK, bundle (SHA-256) | `66b4a899…`, `51b5ace8…` |
| The signed 90035 updated in place, on the phone **emulator** (Android 16) | PASS: starts, no crash, the first install's date unchanged. Its library was empty, so nothing is said here about data |

**The instrumented suite with the debug build of the same code, phone emulator (Android 16)**

| Part | Passed | Skipped | Failed |
| --- | --- | --- | --- |
| 1 of 4 | 37 | 3 | 1 |
| 2 of 4 | 15 | 17 | 0 |
| 3 of 4 | 31 | 9 | 0 |
| 4 of 4 | 22 | 7 | 1 |

- `RunTwoFindingsWalkOnDeviceTest.choosingACardOpensItsDetailsAndTheNavigationStaysShut`: the emulator's disk was full when the test wrote a picture. Alone, with room, its class passes (4 of 4).
- `PhaseThreeWalkOnDeviceTest.quickViewOpensOnAFilmAndBackClosesIt`: failed again alone, 3 of 3. The test waits for a page that scrolls or a row it knows; this emulator's library held one film, and Home was there with it and did not scroll. It stays counted as failed.
- The emulator stopped twice during part 3; the row above is the complete run that followed.

### Fire TV Stick 4K Plus (physical, 2026-12-24)

A debug build of 90036's code, beside the Appstore's Beta 3, which was not touched. **Not the signed build:** the store's copy carries Amazon's signature, so the signed APK cannot go over it.

| Instrumented suite | Passed | Skipped | Failed |
| --- | --- | --- | --- |
| 1 of 4 | 28 | 12 | 1 |
| 2 of 4 | 21 | 11 | 0 |
| 3 of 4 | 22 | 18 | 0 |
| 4 of 4 | 21 | 9 | 0 |

- Failed: `RunTwoFindingsWalkOnDeviceTest.choosingACardOpensItsDetailsAndTheNavigationStaysShut`, and failed again both times it was repeated: B-288.
- **B-251:** changing Fire OS's surround setting during a film makes Fire OS report its sound output as unplugged, and Reflux pauses ("audio output removed"), three of three. That is one way to a pause nobody asked for. It is not shown to be what was seen before; B-251 stays open. The setting was put back.

### The signed build on the Fire TV, from the Appstore (physical, 2026-12-24)

Fire TV Stick 4K Plus. `0.9.0-beta.4` (90036), delivered and signed by Amazon through Live App Testing, put over the store's Beta 3 by Beta Hub. Driven with remote keys. Films made for the test, on a network share, removed afterwards with their copy. Nobody listened: the sound was read from Fire OS.

| Checked | Result |
| --- | --- |
| Update over Beta 3 | PASS: the same signature and first install date |
| Library, source, Continue Watching | PASS: 185 films, 42 shows and one server before and after |
| First start after the update | 5.7 s |
| Home, Movies, Shows, Search, Details, Downloads, Sources by remote | PASS, but for B-288 and B-289 |
| Adding and removing a network share | PASS |
| H.264 with E-AC-3 5.1 | PASS: the Dolby stream goes out over HDMI undecoded |
| HEVC, 720p | PASS, on the hardware decoder |
| Pause, resume, jump forward and back | PASS |
| Change from 5.1 to a stereo track | PASS |
| Subtitles: a French track chosen | PASS, seen |
| A download with Reflux left at once | PASS: finished; then played with its share switched off |
| A 3-minute film to its end | PASS: no pause; the player closes and the film is watched |
| Back from a title far along a row on Home | **FAIL**, 2 of 2 (B-288). A title near the start: PASS |
| Focus on the question when removing a source | **FAIL**, 2 of 2 (B-289) |
| Crashes of Reflux | None |

Not tested: a film from the server, HDR, a controller, VoiceView, a start without a network, a download with the storage full, AV1. B-251 was not seen again and stays open.

### Google Play's 90036 on the phone and the Pad 7 (physical, 2026-12-24)

Nothing Phone (2a), Android 17, and Xiaomi Pad 7, Android 16. Updated from 90035 by Google Play's closed test. Films of 13.2 MB made for the test, from a share held to 150 KB/s; the share's log says what was sent, Reflux's pages what was kept. The films, their copies and the shares were removed afterwards.

| Checked | Phone | Pad 7 |
| --- | --- | --- |
| Update in place, first install date unchanged | PASS | PASS |
| Library, source, Continue Watching | PASS: 185 films, 42 shows | PASS: the same, and three downloads (11 GB) |
| A download, Reflux left at once | PASS over a VPN, 81 s | PASS on the home network |
| The connection cut for 20 seconds, Reflux out of sight | PASS: VPN off and on; went on from where it was, 97 s | PASS: Wi-Fi off and on; the same, 107 s |
| A share on the home network | **FAIL** (B-290) | PASS |
| Crashes of Reflux | None | None |

Reflux had no permission to show notifications on either device; the downloads ran without.

### The signed Android candidate 90037 (2026-12-24)

Run 51625904100, from `fc981963`, whose CI passed at the first attempt (27 of 27 jobs, run 51617844382).

| Checked | Result |
| --- | --- |
| Both files against their manifest; provenance of each | PASS |
| Package, version, target | `dev.rsxdevelops.reflux`, 90037, `0.9.0-beta.4`, SDK 36 |
| Signer | the upload key, `288c3810…` |
| APK, bundle (SHA-256) | `9f770e19…`, `2af34d8c…` |
| Compared with the signed 90036's APK | The compiled code is the same. The manifest differs in the version code and in `ACCESS_LOCAL_NETWORK`, which is gone; besides it only the two files that name the build differ |
| `LocalNetworkManifestTest` | Fails with 90036's manifest, passes with this one |

### Google Play's 90037 on the phone and the Pad 7 (physical, 2026-12-24)

Nothing Phone (2a), Android 17, and Xiaomi Pad 7, Android 16. Updated from 90036 by Google Play's closed test.

| Checked | Phone | Pad 7 |
| --- | --- | --- |
| Update in place, first install date unchanged, library kept | PASS | PASS |
| A share on the home network | **FAIL** (B-290), also after a restart of Reflux | PASS |
| A download from it, Reflux left at once | NOT TESTED: the share cannot be added | PASS, 81 s |
| Crashes of Reflux | None | None |

**The ways to 90037's manifest,** with a test application on the phone (debug builds, installed with nothing granted):

| Way | Share on the home network |
| --- | --- |
| Newly installed; installed over the same manifest, as Beta 3's | PASS; the second with a new connection after the update |
| Over a build that declares the permission, as 90035 and 90036 do | FAIL |
| The same, with Nearby devices then allowed in Android's settings | PASS |

Beta 3 itself was not installed for this: its manifest does not declare the permission, and the test build stands for it.

### The website with Home uncovered (2026-12-25)

**Fault:** Home was dark blue from top to bottom, with its words almost unreadable. **Cause:** two parts of the site used one class name. Every page shares one stylesheet; `show.css`, written on 22 December, draws the feature pages' pictures in a navy frame called `.stage`, and Home's scenes, each as large as the window, were called `.stage` too. No dialog or menu was involved. **Fix (`f51b4f18`):** Home's scenes are called `.sky-scene`. A test reads the stylesheets and fails when another one reaches into Home; with the old name it fails.

| Checked, Chromium | Before, live | Built | Live, after |
| --- | --- | --- | --- |
| Light sky on Home at 1440 × 900, 2033 × 1018 and 820 × 1180, after opening, refresh, the menu, Back, and from another page | FAIL, 15 of 15 | PASS | PASS |
| Home at 390 × 844 | FAIL below the first screen, seen in the pictures; the first screen was light | PASS | PASS |
| Menu, Download button, Forward, six other pages, no script error | PASS | PASS | PASS |

Pictures of each were looked at. The live site was also opened in Chrome on Windows. On the live site 39 addresses and 99 places answer. Not opened in Safari or Firefox, or on a real phone.

### B-287 with Google Play's 90037, over the home network (physical phone, 2026-12-25)

Nothing Phone (2a), Android 17, Google Play's signed 90037, Wi-Fi at home, no VPN. Before it, Nearby devices was allowed for Reflux in Android's settings, by hand; until then the share answered nothing (B-290). The share was a test share of made-up films, 13,209,500 bytes each, sent slowly on purpose. Reflux was left with Home as soon as a download began, and the times and bytes are the share's own log.

| Test | Began | Whole | What happened | Result |
| --- | --- | --- | --- | --- |
| A. Reflux left | 00:01:51 | 00:03:17 | One request from start to end, Reflux out of sight | PASS |
| B. Wi-Fi off for 20 seconds | 00:09:33 | 00:11:19 | Broken at about 5.3 MB; went on by itself at byte 5,177,344 at 00:10:26 | PASS |
| C. Reflux opened again on the way | 00:12:32 | 00:13:58 | One request; the page said 23 %, later 47 %, then Downloaded | PASS |
| The copies played, each to its end | | | Nothing was read from the share meanwhile | PASS, 3 of 3 |
| A copy twice, a crash | | | None | PASS |

One more run of B, before it, did not count: the download had not begun. Reflux may not show notifications on this phone, so no progress notification was seen. Media volume was low; the picture and the position were read, and the sound was not judged. Not covered: a large file, the screen off, mobile data.

### The hourly check on the phone (physical, 2026-12-24)

Nothing Phone (2a), Android 17, a debug build of 90036's code, a network share, Reflux closed. PASS: a film put on the share at 14:23 was told at 16:43 ("Movie added"), 2 h 20 min later, by a check Android started itself. The check about an hour before told nothing: a share is read in full every two hours at most, as on the Pad 7. Not tried on battery overnight, and not with the signed build.

### The phone and the Pad 7 (physical, 2026-12-23)

Nothing Phone (2a), Android 17, and Xiaomi Pad 7, Android 16, both **physical**. The builds are test builds of the candidate's commit `36d845f6`, installed beside Google Play's Beta 3, which was not touched: the debug build for the instrumented suite, and for the rest a build shrunk as a release is. **They are not the signed APK.** Media volume was at zero: a running sound stream was read, and nobody listened.

| Instrumented suite, 139 tests | Passed | Skipped | Failed |
| --- | --- | --- | --- |
| Phone | 103 | 35 | 1 |
| Pad 7 | 103 | 33 | 3 |

Skipped: tests for a television, for a server that was not named, for steps driven from a computer, for measurements made on request, and for a sound decoder the build does not have.

| Failed | Device | Repeated alone | Reading |
| --- | --- | --- | --- |
| `RunTwoFindingsWalkOnDeviceTest.choosingACardOpensItsDetailsAndTheNavigationStaysShut` | Phone | Passed 4 of 4 | OK on a show's card did not open Details, once in five. Not explained: B-283 |
| `ControllerNavigationOnDeviceTest.afterATouchTheDpadTakesFocusAndMovesItAndAChooses` | Pad 7 | Failed again | The test's own library: the D-pad moves as it should, to Home's last row, but the film the test looks for is not in the column it goes down |
| `LibraryDepthOnDeviceTest.theInstalledLibraryIsDescribedAndPictured` | Pad 7 | Failed again | The test's own library: 22 made-up episodes, none with a picture or a description to find |
| `PlaybackOnDeviceTest.aFilmPausesWhenAnotherTakesTheSoundAndPlayTakesItBack` | Pad 7 | Failed again | The tablet is set to let several applications play at once, so Android never tells Reflux that the sound was taken. The phone, without that setting, passes |

The three on the Pad 7 stay counted as failed.

| Checked by hand, made-up films on a network share | Phone | Pad 7 |
| --- | --- | --- |
| Cold start | 1.55 s | 0.57 s |
| Films with their sound | AV1 + Opus and H.264 + AAC play | The same, and HEVC + E-AC-3, MPEG-4 + AC-3, VP9 + Vorbis play |
| A format the device cannot play | Not tried | MPEG-2: its page says so. An unknown picture: "This device can't decode this file's video." An unknown sound: plays silent |
| Pause, seek forward and back | PASS | PASS |
| Audio and subtitle tracks | PASS | PASS: French subtitles seen |
| A subtitle after a seek or a change of track while paused | **FAIL** (B-284) | **FAIL** (B-284) |
| Turned during a film | PASS, keeps playing | PASS, keeps playing |
| Reflux out of sight, then back | PASS, keeps playing | PASS, keeps playing |
| To the end | PASS: the player closes and the film is watched | Not tried |
| A file cut short | PARTIAL: stops, offers Try again and Back; the reason given is wrong (B-285) | Not tried |
| Home's hero, swiped both ways | PASS | PASS |
| The hero offers what can be played | Not shown: no film there had both a source and a backdrop, and the hero then showed films that are away, as it is meant to | PASS |
| Upright and on its side: Home, Movies, a film's page | PASS (a film's page upright only) | PASS |
| A download with Reflux out of sight | PASS: progress, then "Download finished" once and nothing left behind; a tap plays the film | Not tried |
| The hourly check with Reflux closed | NOT TESTED: the phone was needed before the hour was up | PASS: a film added at 11:09, after Reflux was closed, was told at 13:16 (below) |

**The check on the Pad 7** (a test build, a network share, HyperOS's autostart permission off, charging): with Reflux closed, Android started it by itself at 12:13, 8 minutes after it was due. A share is read in full every two hours at most, so that check left it alone, as designed; the next one, at 13:16, found the film and told it. From the film's arrival to its notification: 2 h 7 min. On battery, and overnight, it was not tried.

## Beta 5 on the Fire TV Stick (physical), 2026-12-25

Fire TV Stick 4K Plus, Fire OS 8, on a television that takes only decoded stereo (`hdmi_encodings=pcm`). Debug build beside the store's Reflux, which was not touched. The Fire OS setting for surround sound was changed by the tests and put back.

| Run | Build | Result |
| --- | --- | --- |
| Playback, seeking, subtitles, kinds of sound (17 tests) | `189269a3` (Beta 4) | 12 passed, 3 skipped, 2 failed: the launcher in front took the sound (the stage, not Reflux) |
| The new tests against Beta 4's behaviour | Beta 4's playback | 3 failed, 2 passed, as they should |
| Twenty rounds for each of five films | Before the clock's fix | Dolby Digital Plus stereo 15 of 20; Dolby Digital 5.1, Dolby Digital Plus 5.1, DTS, TrueHD 20 of 20 |
| Twenty rounds, the clock held to within 0.7 s of the wall's | `afca3c9e` | 20 of 20 for all five; four wrong readings in the log, each corrected |
| Playback, seeking, subtitles (14 tests), twice | `afca3c9e` | 12 passed, 2 skipped, both times |
| Everything together (25 tests), first try | `43d564e8` | 21 passed, 2 skipped, 2 failed: both tests looked for something that a large library puts below the screen. The tests now go down to it |
| Everything together (25 tests), two passes | `9a5b30c7` | 23 passed, 2 skipped, 0 failed, both times: twenty rounds 20 of 20 for all five films; B-283 50 of 50; B-289 10 of 10 |

Skipped: a real Jellyfin server at a named address, and a report that is asked for by hand. DTS and TrueHD play without sound there and say so; their rounds are of picture, clock and controls.

By remote alone (`RunTwoFindingsWalkOnDeviceTest`), with pictures looked at: every category of Settings opened, walked to its end and left; Back on the row it was opened from; Downloads; the find field, with Reflux's keyboard, opened and closed; a pinned place's menu and its icons. The walk found B-292.

**Not done:** a receiver; a change in the television's own menu; the signed build; 4K and HDR films.

## Beta 5 on the phone and the Pad 7 (physical), 2026-12-25

Nothing Phone (2a), Android 17, upright; Xiaomi Pad 7, Android 16. The debug build beside the store's Reflux, which was not touched, installed over the debug build that was there with its library kept. Found and fixed on the way: B-295 and B-296, and four walks that took a layout for granted.

| Device | What | Build | Result |
| --- | --- | --- | --- |
| Phone | OK on a show's card, 50 presses (B-283) | `8aa440ef` | 50 of 50 |
| Phone | Everything beneath, with the walks as corrected | `8aa440ef` | 54 passed, 6 skipped, 0 failed; five films of different sound opened 20 times each |
| Phone | Short check: episodes kept from the list, B-283 again (50 of 50), Quick View, the player by finger, subtitles while paused | `4fb55edf` | 8 passed, 0 failed |
| Pad 7 | The walks by remote and controller | `8aa440ef` | 17 passed, 0 failed |
| Pad 7 | Playback, touch, episodes, navigation | `8aa440ef` | 22 passed, 5 skipped, 1 failed: the walk looked for its film in one column only; corrected, and passed in the run above |
| Pad 7 | Earlier walks, copies out of Reflux, downloads, subtitles, picture and sound | `8aa440ef` | 60 passed, 9 skipped, 1 failed: Bluetooth headphones went away during `VideoGeometry.asTheScreenTurns`, Reflux paused as it should, and the controls that came darkened the edge the test measures |
| Pad 7 | The interrupted class again, subtitles, system bars, the player by finger | `4fb55edf` | 14 passed, 1 skipped (a phone's list), 0 failed |

What they cover: play, pause, seek, subtitles while paused (B-284), kinds of sound with twenty rounds for each film, the picture's shape and the change of surface, the volume by finger and 2× held (PLAY-20, PLAY-22), system bars, Share and Export (DOWN-10, with Reflux out of sight), downloads in the background, Settings, Downloads, Search and Sources by remote.

**Bluetooth headphones that go away (Pad 7, physical, seen once and not arranged):** Android announced the lost output at 15:21:15.636 and Reflux paused at 15:21:15.642, by its own log. Which outputs the earlier films of that run played through was not recorded.

Skipped, each with its reason: a real Jellyfin server at a named address; what only a television has; a film that pauses for another application on the Pad 7, whose own setting lets several sound at once; the pinned places' menu on an upright phone, whose bar has no such rows.

**Not done:** headphones on a cable pulled out, and any headphones on the phone; a 5 GB copy with the screen off; a drive pulled out during an export; TalkBack; an update from the store's build; the signed build.

## Beta 5 in the Windows and Linux virtual machines (VM), 2026-12-25

| Where | What | Result |
| --- | --- | --- |
| Windows 11 (VM) | A click on the player while another program is active (B-294): window, maximized, fullscreen, mini-player | Without the fix never active; with it active each time, and nothing taken by a pointer that passes or a film that plays by itself |
| Windows 11 (VM) | The tests that open windows | 55 passed |
| Debian 13, X11, openbox (VM) | Controllers the kernel reports (B-293), and the application's own window walked by one | Passed; one press is one step |
| Debian 13, X11, openbox (VM) | Collections by controller, with Remove asked and kept | Passed |
| Debian 13, X11, openbox (VM) | A click on the player while another program is active | Not affected; passed |

## Beta 5 under niri, headless in WSL2 (VM), 2026-12-25

niri with xwayland-satellite in an Arch root, in a virtual screen of 1920 × 1080, software drawing. Not a physical desktop, no sound, no film played. The Linux archive built from `46256db2`.

| | 100 % | 150 % |
| --- | --- | --- |
| Opened, a third, half, 80 %, a whole column, niri's full screen and back | The content has the window's size each time (618 × 1048 to 1920 × 1080) | The same (924 × 1032 to 1920 × 1080 pixels) |
| Drawn at | 100 % | 150 %, about two seconds after the window opens (200 % before) |
| F11 and back | 3 of 3 | Not tried |

Before the fix the content stayed 1360 × 860 in a window of 1507 × 1048.

## Reflux Setup's prototype under three window managers, headless in WSL2 (VM), 2026-12-25

The prototype of `7185f032`, which installs nothing, in an Arch root with software drawing: niri, KWin 6.8.4 and Mutter 51.2 alone, on Wayland, the window through XWayland. These are the window managers, **not** the KDE Plasma and GNOME desktops: no panel, no launcher, no double click. Welcome and Install Reflux were looked at in pictures.

| | KWin | Mutter | niri |
| --- | --- | --- | --- |
| By keyboard: Enter, Tab, Space, Escape, and the focus ring | Passed | Passed | Passed after one click in the window (B-298) |
| Narrow window or tile | Passed | Passed | Passed |
| 900 × 360, or a whole column | Passed; what does not fit scrolls | Walked | Passed |
| 150 % and 200 % | **Not shown:** KWin alone does not tell the window the scale, which Plasma's session does; it stayed at 100 % | Not tried | Passed: drawn at the scale, in each tile |

**Not done:** the GNOME and KDE Plasma desktops themselves, the page Installing on a desktop, a pointer, a physical Linux computer.

## Beta 5, automated, 2026-12-25

| Where | What | Result |
| --- | --- | --- |
| WSL2 Ubuntu 24.04 (VM) | `check` without the interface's tests and Android, `43d564e8` | 1,827 tests, 0 failed, 66 skipped |
| Phone emulator, Android 16 | `TransferOnDeviceTest` (share, export through the system's picker, addresses) | 3 of 3 |
| Phone emulator, Android 16 | OK on a show's card, 50 presses, twice (B-283) | 100 of 100 |
| Hosted CI, `43d564e8` | Everything | Failed: a lint marker, a test that did not wait for its page, and Downloads at the largest text on a phone on its side. All three fixed |
| Hosted CI, `d21997e1` | Everything | One Ubuntu shard could not install its packages (the mirror); every other test job passed |
| Release rehearsal, `43d564e8` and `d21997e1` | Every package | Passed; nothing published |

`PinsUiTest.aShortWindowScrollsToEveryPinAndAPhoneHasThemAcrossTheTop` failed once on the Windows machine while a virtual machine was busy, and passed in the next four runs (B-257 records the same on hosted Windows).

## Beta 5: Reflux Setup on Linux (2026-12-26)

`beta-5` at `8c875e50` to `504a4f79`; Setup as built from it, 96.6 MB, with the version the source declares (`0.9.0-beta.4`). All in virtual machines and containers on the Windows machine: nothing here is a physical Linux computer.

- **Containers** (`tools/packaging/linux/setup-packages.sh`): Ubuntu 26.04.1, Fedora 45 and Arch, 45 checks each, 0 failures. Root runs the package manager there; the question for a password is shown on a desktop only.
- **WSL2, Ubuntu 24.04** (`setup.sh`): 0 failures. The same two scripts passed in the Release workflow on `895d0904` (job "Linux archive and Reflux Setup").
- **KDE Plasma, Fedora 45** (QEMU, 1920 × 1080, Wayland, Setup through XWayland), driven by the machine's own keyboard and pointer:
  - The file with mode 644 in Downloads, double-clicked in Dolphin: "Would you like to launch this file?", Launch; "This will start the program", Continue; Setup opens.
  - libmpv missing: the page names `dnf install -y mpv-libs`; the system's question names the same command. Refused: "libmpv wasn't installed", and nothing had been written. Asked again and allowed: installed, and Reflux after it.
  - "Reflux" typed in the launcher shows Reflux and Uninstall Reflux with their icon; Enter starts it. Over the open Reflux, `--install` refuses and changes nothing.
  - Uninstall Reflux from the launcher: Cancel is the button that Enter presses. Uninstalled, only the library is left, 7 files with the same SHA-256.
  - Two faults found and fixed on the way ([B-299](../BETA-BUG-TRACKER.md#b-299-linux-reflux-setups-page-was-cut-at-the-bottom-under-kde-and-stayed-small-on-a-scaled-desktop)); looked at again at 100, 150 and 200 %.
- **GNOME 51, Fedora 45** (the same machine): the raw file: "Could Not Display". Properties, Executable as Program, then a double click: Setup opens. For everyone: GNOME's question names `dnf install` of the package just made; afterwards `rpm -qf` names it for the program and the menu entry, and `rpm -V` finds nothing changed. Found in Activities. At 200 % on 1920 × 1080 the page scrolls with its buttons in sight.
- **GNOME 50, Ubuntu 26.04.1** (a second machine): a double click on the raw file shows nothing. After the same switch: libmpv2 by APT, Reflux installed, found in Activities, started, uninstalled.
- **Sway 1.12, i3, XFCE, MATE** (Fedora 45): installed in each, by keyboard; started from fuzzel under Sway, from the menus of XFCE and MATE. Under Sway and i3 the first key reached the window without a click. Cinnamon's shell did not start in this machine: not tested.
- **Moving over from Beta 4's published files** (checked against the release's `SHA256SUMS`): RPM on KDE and `.deb` on Ubuntu, each taken over by its own manager through Setup; the package whole afterwards, the library with the same SHA-256. `--install` for one person beside a package refuses and names the command. The Flatpak, installed from the release's file: named, and its 245 files unchanged after an installation beside it.
- Started outside the desktop's session (over SSH), the system could not ask for a password; Setup said so and changed nothing.
- **Fire TV Stick 4K Plus** (physical, 2026-12-25, application code `4fb55edf`): two full passes, each 53 tests: 39 passed, 14 skipped by their own conditions, 0 failed.
- **Website:** 106 tests, the build, `check-dist` and `check-links` passed.

### A film cut short (B-285), 2026-12-26

| Device | Result |
| --- | --- |
| Phone emulator (Android 16), before the second fix | FAIL: a cut MKV was called gone (`ERROR_CODE_IO_READ_POSITION_OUT_OF_RANGE`) |
| Phone emulator (Android 16), after it | `PlaybackOnDeviceTest`: 6 passed, 3 skipped (not a television, no Jellyfin server named, the decoder list not readable). The cut film again, as MKV and MP4: passed |
| Fire TV Stick 4K Plus (physical), after it | 3 of 3: a cut MKV and MP4 incomplete, a missing file gone, playing and seeking to the end |
| A physical phone; a cut film on a network share | Not run |

### Speed of downloads, 2026-12-26

Fire TV Stick 4K Plus (physical), debug build, `DownloadSpeedOnDeviceTest` with `-e downloadSpeedMb 150`: 150 MB over HTTP from the stick to itself, written to its storage.

| Round | Plain copy | Reflux's queue |
| --- | --- | --- |
| 1 | 258 Mbit/s | 262 Mbit/s |
| 2 | 288 Mbit/s | 307 Mbit/s |
| 3 | 333 Mbit/s | 268 Mbit/s |

The two differ by less than the rounds do, so Reflux's progress records and notices cost nothing that can be measured there. It says nothing about a server or the Wi-Fi: no network was in between. The stick serves and receives at once, so a download from elsewhere has more room than this.

## Dev-Tablet compared with Reflux_Tablet (emulators), 2026-12-26

Whether `Dev-Tablet` can stand in for `Reflux_Tablet`. Both **emulators**, Android 16, started read-only at the same time with the same debug build and cleared data, at 2560 × 1600 and at 1920 × 1200, both at 320 dpi. Twelve classes at each size: `GroupBWalk`, `PhaseOneWalk`, `PhaseTwoWalk`, `PhaseThreeWalk`, `ControllerNavigation`, `FreshInstallController`, `Stick`, `Navigation`, `RunTwoFindingsWalk`, `SystemBars`, `PlayerWalk`, `PlayerByTouch`.

- **Ten classes pass on both at both sizes.** `PlayerWalk` was skipped by its own condition, and four tests of `PhaseTwoWalk` and one of `PhaseThreeWalk`, the same on both.
- **`FreshInstallController` fails on both at both sizes,** at the same line: the walk is out of date ([B-305](../BETA-BUG-TRACKER.md#b-305-the-fresh-installations-walk-expects-the-empty-homes-buttons-one-under-the-other)).
- **One difference, not the device's:** `aRemoteOpensAndLeavesEveryCategoryOfSettings` failed once on `Dev-Tablet` at 1920 × 1200. Repeated six times on each, it failed once on each ([B-304](../BETA-BUG-TRACKER.md#b-304-settings-downloads-opened-with-a-remote-now-and-then-leaves-focus-in-the-navigation)).
- **Layout:** five pictures at each size (the empty Home, pinned places, a pin's mark, Movies, the Navigation page) are the same on both, pixel for pixel: the sidebar at 1280 × 800 dp, the rail at 960 × 600 dp.

## B-304 and B-305 on televisions and a tablet, 2026-12-26

Settings, Downloads opened with a remote's keys, and whether focus is on the page 1.5 s later. "First" is the first opening after Reflux starts. The Fire TV Stick 4K Plus is **physical** and has a real library; `Dev-TV` and `Dev-Tablet` (1920 × 1200, 320 dpi) are **emulators**, started read-only, with the walk's own films.

| Build | Fire TV Stick | `Dev-TV` | `Dev-Tablet` |
| --- | --- | --- | --- |
| Without the fix | 70 of 71; **the miss was 1 of 20 first openings.** Until focus was there, where it was timed: first 0.8 to 1.1 s, later 0.2 to 0.5 s | 72 of 72, 24 of them with the processor kept busy | 47 of 47 (3 of 16 whole walks missed earlier that day) |
| With the first form of the fix | 20 of 20, all first openings, 0.8 to 1.2 s. At a miss in 20 this alone would not prove the fix; `SettingsArrivalFocusTest`, where the reading is held back on purpose, fails without it and passes with it | 12 of 12 | 16 of 16 |
| **With the fix as it is in Beta 5** (it also leaves a viewer who has moved in the navigation where they are) | 32 of 32, 20 of them first openings, 0.7 to 1.2 s | 24 of 24 | 16 of 16: 8 at 2560 × 1600, 8 at 1920 × 1200 |

With that build too: on `Dev-TV` every category of Settings opened and left by remote, Downloads and the find field, and the navigation by keys and by controller; on `Dev-Tablet`, at both sizes, the fresh installation by controller and the navigation; on `Dev-Phone` those two, Search, and downloads (two of its tests need a Jellyfin server and were skipped). All passed.

The UI suite with this build, in eight parts on Windows: 1,288 tests, 1,272 passed, 15 skipped, one failed (`OverscrollTest`, [B-307](../BETA-BUG-TRACKER.md#b-307-a-test-of-a-row-pulled-past-its-end-fails-now-and-then-on-a-busy-computer)). Part 8 was run again whole and failed at the same test; the cause was another test's setting left on, and with the test corrected the third whole run of the part passed (582 tests). `detekt` and Android's lint passed.

`FreshInstallControllerOnDeviceTest`, corrected, passes on `Dev-Tablet` at 2560 × 1600, 1920 × 1200 and 1080 × 2400 (420 dpi, the phone's layout).

## The Windows machine's clean starting point (VM), 2026-12-26

`Dev-Windows`, Windows 11 Home 26H2. The published Beta 4 was removed with its own uninstaller, pressed in its windows. Gone: the program's folder, the Start menu's shortcut, the entry in Installed apps; no task, service, start-up entry, sign-in, certificate or firewall rule of Reflux was there afterwards. Left: the library in `%LOCALAPPDATA%\Reflux`, as both of its messages say, and records Windows itself keeps (notification settings, Start's tiles, programs that ran). No fault in the uninstaller was found. After the tests' files were deleted the machine was restarted, found without Reflux files, services or tasks, and kept as the snapshot "dev-clean-2026-12-26", which was restored and started twice. One of those runs stood still at "Shutting down", as this machine now and then does; the next shut down as it should.

## Beta 5: old sign-ins (2026-12-26)

B-302 and B-303. Every token in these runs is made up.

- **Physical, Fire TV Stick 4K Plus (Fire OS 8, Android 11), debug build:** `LibraryTracesOnDeviceTest` 4 of 4 and `LibraryBackupOnDeviceTest` 5 of 5, in databases of their own. Two made-up tokens, one deleted earlier and one still in use, are in no file after one start, and the sign-in still opens. A library made 82 MB large took 13.3 s to clean, once.
- **Emulator, `Reflux_Phone` (Android 16):** the same 9 of 9; 82 MB in 1.2 s.
- **Windows (physical), automated:** `LibraryTracesTest`: eleven processes told to end at a different moment of the cleaning; the test requires that at least six end in the middle, and every row was there after each. `CredentialStorageTest` and `SourcesUiTest`; the notice's pictures were looked at.
- **Linux (WSL2, VM), a disk that is really full:** a 24 MB library with 1, 12, 25 and 45 MB free, the check for room switched off: the cleaning failed each time, the library was whole, with every row, and it was cleaned once there was room. With 70 MB free it finished.
- **Windows (physical), the suites on the final code:** library 616 tests (1 skipped), desktop engine 120 (12 skipped: live servers, Linux only, and one more that did not run here), interface 1280 in CI's eight parts (15 skipped: measurements and website pictures, on request); detekt and Android lint passed. Part 8 of the interface suite was run twice. The first time `IdentifyUiTest.leavingChangesNothingAndAChoiceCanBeTakenBack` failed; the second time all of it passed, with nothing changed. The cause is in the test: it presses "Let Reflux identify it" without waiting for the search, whose results move the button. Its steps repeated 92 times stuck twice, both while the page was still searching; with a wait for the results, 111 times without one. The test is as it was.
- **Not run:** the notice, and the move into GNOME Keyring or KWallet, in a real Linux desktop; the phone and the Pad 7. These runs search the files for the token; they say nothing about what a drive keeps.

## Beta 5: Setup in a window and a terminal (2026-12-26)

SETUP-01, on the files built from `beta-5` with this section's change (they carry the version the source declares, `0.9.0-beta.4`). The commands ran as the website shows them, against a server on the same computer: the real address has no such script until a release has it.

- **Linux, the command** (`tools/packaging/linux/install-command.sh`, 48 checks): Ubuntu 24.04 (WSL2), and Ubuntu 26.04.1, Fedora 45 and Arch in containers, without a desktop: 0 failures in each. In it: installed; run again with and without a terminal; the four chosen by number and named; a changed file, a missing one, the program and the list of files missing, all put back; an older and a newer version recorded; stopped twice in the middle; uninstalled without a network; another file than the published one, no network, plain HTTP, two operations, an unknown one, and a script cut off on its way refused; the library the same after all.
- **Linux, for everyone** (`setup-packages.sh`): the four through Setup's command line and `sudo`, by APT, DNF and Pacman in those containers. With the command's and Setup's own, 106 checks in each, 0 failures.
- **One crash in those runs:** Reflux, told to quit by `setup.sh` in WSL2, left a crash report from Skia's text code. The check passed, because it does not look for one. 152 more starts, 144 of them told to quit, left none ([B-300](../BETA-BUG-TRACKER.md#b-300)).
- **Linux, the window:** the four in `SetupFlowTest` against real files, and the pages drawn at three scales and five shapes. Then in the Ubuntu 26.04 test machine (GNOME 50, by keyboard, 1280 × 800): a file changed beforehand, Repair, "1 file was missing or changed"; an older version recorded, Update; Reinstall; Uninstall, with Cancel as its default, and the library's file still there. It ran in a home folder of its own with the machine's own Reflux (APT) out of its sight, so the page over a package was not walked there. Found: [B-301](../BETA-BUG-TRACKER.md#b-301-linux-an-empty-xdg_data_home-put-the-library-wherever-reflux-was-started-from), and that Ubuntu's desktop has no curl: the script takes wget too, and the website shows that command.
- **Windows, the command** (`tools/packaging/windows/setup.ps1`, 51 checks, Windows PowerShell 5.1, in the Windows 11 test machine): 0 failures. The same as on Linux, an open Reflux, and an update from the published Beta 3 installer. Its first run found that Setup and the script read Windows' entry for the uninstaller with its `/LOG` as a path: fixed before anything was committed.
- **Windows, the window** (the same machine, by keyboard): over Beta 3 Update, Repair, Reinstall, Uninstall and Cancel, Reinstall pressed and done; over the same version Repair, which found 51 files of the published Beta 4 differing from this build and put them right, then none; Uninstall, whose question has No as its default, and the library left. Update pressed over Beta 3, and done. The command's menu in a real console: Repair chosen by number, and done.
- **Website**, built from a record like Beta 5's: `/install.sh` and `/install.ps1` served as text with the record's values, the commands on Download and in both guides, seen at 1280 and 390 wide. Built from the real records: neither exists. 111 tests pass.

**Not shown:** the published addresses, which come with the release; a signed Windows file; Windows 10; Smart App Control; PowerShell 7 outside the release workflow; physical Linux.

## Beta 5 release (2026-12-26)

`0.9.0-beta.5`, commit `641bd1982`, tag `v0.9.0-beta.5`, candidate run 51975036596, CI run 51975037555 (every job passed). An earlier candidate (run 51971415481, `67eec8f0`) failed its own Windows check and was not used ([B-308](../BETA-BUG-TRACKER.md#b-308-the-windows-install-command-stops-with-an-error-while-setup-goes-on)). Everything below ran on the final signed files, their checksums and build provenance checked first, unless it says otherwise.

| File | SHA-256 |
| --- | --- |
| `reflux-0.9.0-beta.5-windows-x64-setup.exe` | `ada28fa46ef0cbd8c0ddda20c837b74f1041f362f4868064a4988ecb0391eac9` |
| `reflux-0.9.0-beta.5-windows-x64.zip` | `d71079b47f8249c01b2c82c4d08badc40308ceb3dcd3e2b25f7159b543d2f85b` |
| `reflux-0.9.0-beta.5-linux-x64-setup.AppImage` | `c30a7bd32df47f410bf26e26b45ea0c003ac4a203be2ca60153a72b7d36bccdc` |
| `reflux-0.9.0-beta.5-linux-x64.tar.gz` | `cb11321d5043e00502005aec64210cc319833a1069ede210971f111971e585c4` |
| `reflux-0.9.0-beta.5-libmpv-source.tar.xz` | `53853ac9089204270fcd4db16ce6e3d5660af0f41dde765c3fb12a489d1c9bfa` |
| `reflux-0.9.0-beta.5-android.aab` (Google Play, 90038) | `f105f107c29392094a1298b604008420881c13e07881669d6d49ab3f2f641164` |
| `reflux-0.9.0-beta.5-android.apk` (Amazon, 90038) | `cb11e6dc7a9ee5591d6ef24c912a98a5f2063886d1c25188d1ea23476cfdf805` |

- **Windows 11 Home (VM), Defender on:** `setup.ps1` 51 of 51: install, update, repair, reinstall, uninstall, stopped halfway, the library as it was. Then Beta 4's published installer, opened, and Beta 5 over it: the library stayed, copied aside before its format changed, and Reflux and the zip's `Reflux.exe` opened. Uninstalled: the program and its Start menu entry gone, the library kept.
- **Defender and the command:** a download-and-run command given to the Run box was blocked as `SuspClickfix`. From an ordinary PowerShell window the install script ran in all 51 checks without a detection. Defender's history there also has the published Beta 3 and Beta 4 installers on 2026-12-22, as `SuspClickFix.G2`; how they were started that day was not recorded. The website now says to open PowerShell from the Start menu.
- **Ubuntu 26.04 (VM), GNOME on Wayland:** `setup.sh` 30 of 30 and `install-command.sh` 48 of 48. A first run of `setup.sh` had one failure because Beta 4's package was still installed for everyone there, which the check does not expect. Beta 4's published `.deb` updated through Setup and APT: the library was copied aside and shown, and a film played. A Reflux from APT was refused for `--install`, and untouched.
- **Android 16 (emulators), the signed APK over the signed Beta 4 APK:** the phone, and the tablet at 2560 × 1600 (sidebar) and 1920 × 1200 (rail): updated, opened, no crash.
- **As published:** the GitHub release's files, downloaded without signing in, have these checksums. The website's PowerShell command, typed into an ordinary window in the Windows 11 test machine (VM), fetched, checked and installed Reflux, with no detection shown. Its Linux command repaired and uninstalled in WSL2 (VM). `/install.ps1` and `/install.sh` are served as they were built.
- **Fire TV Stick 4K Plus (physical), from the Appstore, 2026-12-27:** updated from Beta 4 through Beta Hub to 90038, over the installation of 2026-11-17. The developer opened it: the library is there and a film plays. The device's log has that start, a playback session, and no crash. The film's sound format, and the highlight in Settings, Downloads, were not reported for this build.
- **Not run on the Google TV emulator:** the signed APK. An `0.9.0-alpha.2` with another signature is installed there and was left alone. The debug build of the same fixes passed there on the same day (above).
- **Not shown:** an update through Google Play on a device; Windows 10; physical Linux; a desktop other than GNOME; a signed Windows file.

## Beta 6, Phase 0: the foundation (2026-12-27)

On `beta-6` at `4488feb67`. The application's code is Beta 5's but for the feature number in eleven comments. No device, emulator or VM was used, and nothing was released.

**On the Windows 11 computer (physical) and in WSL2 Ubuntu (VM):**

| Check | Result |
| --- | --- |
| Release and packaging tool tests (`tools/release`) | 163 passed on Windows, 163 in WSL2 |
| CI tooling tests (`tools/ci`) | 55 passed on Windows, 55 in WSL2. Before the correction below 7 of the 55 failed on Windows |
| Links in the documents | 1,872 checked, 0 broken |
| actionlint 1.7.7 with shellcheck | No finding |
| gitleaks 8.24.3 over the eight commits | No leak |
| Website: tests, build, `check-dist`, `check-links` | 111 passed; 47 pages and 285 files, 0 problems; 35 external links, 3 not asked, 0 broken |
| `:core:verifyReleaseKeys`; `ExporterTest`, one of the files with a changed comment | Passed |
| What changed since `f5190c628` | Nothing in the version, the released records, the website, Beta 5's notes or its changelog section |

**The seven failures on Windows** were all of `test_libmpv_cache_key.py`: it started `bash`, Windows looks in `System32` first, and the `bash` there is WSL's, which cannot open a Windows path. In PowerShell 12 of the release workflow's tests failed for the same reason. Both now ask for the `bash` that comes with Git. What they check is unchanged.

**On GitHub, both at the first attempt:**

- **CI, run 52079801895:** success, 27 jobs of 27. Test results whose inputs had not changed came from the build cache.
- **Packaging, run 52079802183, its first:** success, 4 jobs of 4; 524 lines say PASS and none FAIL. The archive in Ubuntu 24.04, Fedora 45 and Arch (containers); Reflux Setup on Linux and Windows: install, update, repair, reinstall, uninstall; the Android packages signed with a throwaway key and verified. No crash report was left. Its token could read the contents of the repository and nothing else.
- **Its artifacts:** `libmpv` (kept 1 day), `linux-checksums` and `windows-android-records` (7 days: checksums and the manifest). No package of Reflux among them.
- **The commit with the record, `31b1a52d7`:** CI run 52081864531, 27 of 27; Packaging run 52081864395, 4 of 4, 524 PASS and no FAIL. This one left `linux-crash-reports`: [B-300](../BETA-BUG-TRACKER.md#b-300) again, in the check of Reflux Setup on Linux.
- **Nothing else started:** no run of the Release workflow, which is still switched off. Branches, tags and releases compared before and after the push: only `beta-6` is new.

**On Vercel:** the push made a preview (`dpl_6qn3MZ7NpSovfDdojFRp37xLkx4m`, no target). reflux.rsxdevelops.dev still points to the production deployment of `main` at `f5190c628`.

**Not run:** the Release workflow; anything on a device; an update from Beta 5, which needs a new version.

## Beta 6, Phase 1 (2026-12-27)

On `beta-6`, on the Windows 11 development machine unless another environment is named. No physical phone, tablet or television ran any of it.

**B-310, a download the system stops.**

- `OfflineTest` and the other offline tests of the library, `DownloadRulesTest`, `DownloadNoticeTest`, `AfterStopTest`, `DownloadNewsTest`, `DownloadsPagesUiTest`, `DownloadsUiTest`, `DownloadTransferUiTest`: passed. With the change to the retries taken out, `aCopyThatGetsFurtherWithEachTryIsNotGivenUp` fails.
- Phone emulator, Android 16, debug build: `StoppedTransferOnDeviceTest` 3 of 3. Android's own command (`cmd jobscheduler timeout`) stops the real transfer job: in view the copy advances and has a job again once Reflux is left; out of sight it is paused for the system and goes on when Reflux is opened; the retry's job makes the copy by itself.
- The same with the rule for "in view" taken out: 1 of 3 fails, `PAUSED` and `SYSTEM_STOPPED` with Reflux in view, which is what the tablet's screenshot shows.
- **Physical tablet, Android 16, debug build of `c79a05786`, 2026-12-27:** the same `StoppedTransferOnDeviceTest`, 3 of 3 in 56 seconds, none skipped. Reflux's log on the tablet names each stop ("its time ran out") and what followed. No copy, file or job was left.
- **The same tablet, a real download of 9.96 GB from the developer's server:** finished in one go in about 10 minutes, on mains power, sometimes in view and sometimes not. Followed from 7% by reading the file's size about every 8 seconds: 15.7 MB a second on average, it grew between every two readings, the process stayed the same, and Reflux's log has no stop. Android did not stop the job, so this says nothing of why it once did.
- **Not run:** a download of an hour or more, or overnight, on a physical tablet; Android 13 and older, and televisions, which use the service instead of the job.

**B-311 to B-315, settings, navigation and Home's arrangement.** Interface tests in a virtual window; the controller and the remote are simulated.

- New: `StepControlsTest` 3, `SelectionTrackTest` 1, `MenuRoomTest` 3, one in `HomeEditorUiTest`, two in `PinsUiTest`: passed. Against the interface's code from before: `StepControlsTest` 3 of 3, `SelectionTrackTest`, the one in `HomeEditorUiTest` (its menu does not scroll) and `unpinningTheLibraryThatIsOpenGoesHomeAndUndoStaysThere` fail.
- 22 test classes around them (sheets, settings, focus, navigation, gallery, typography, accessibility, television): passed.
- Looked at: the menu of a low row at 1920 × 1200, which is over its row and whole; a side panel at 1000 × 480; Home after an unpin on a television, focus on Play and nothing left in the rail.
- **Not run:** a television, a tablet or a controller in the hand.

**The whole check** (`./gradlew check`, Windows development machine), 2026-12-27.

- First run, on `3cab8d9a3`: failed, 2 of 1,299 interface tests. `HomeRowsChosenUiTest` looked for the old words "Take off Home"; the test was changed with them. `OneTapDownloadTest.aTapOnAPausedCopyContinuesIt` had met a fault in the product, [B-318](../BETA-BUG-TRACKER.md#b-318).
- Second run, on `53ebe9fe7`: passed. 3,338 tests in the result files, 0 failed, 81 skipped.
- Third run, on `f3b88c265`, with B-316 and B-317: 3,343 tests, 2 failed, 81 skipped. Both are in `HandheldControllerAuditTest`, which opened the player's options with a controller's Down, now the volume. It opens them with Y since `da240e715`, and so does `CollisionAuditTest`, which had passed without reaching the lists. Those two classes, `CollisionAuditDevicesTest`, `InteractionCollisionTest` and `PlayerMenusTest` then passed. The whole check was not run again: only these tests changed after it.

**B-316 and B-317, the player's volume.** Interface tests in a virtual window; every controller is simulated.

- `PlaybackSessionTest`, `VolumeUiTest`, `VolumeSessionTest`, `PlayerFeedbackTest`, `ChromeModelTest`, `HintsTest`: passed.
- Looked at: the upright bar at 1440 × 900 with the offer to skip beneath it; an 800 × 360 phone with the controls up. The first picture of the phone showed the offer over the bar and an arrow up that a controller no longer has. Both were put right and the picture taken again.
- **Not run:** a controller in the hand, on a computer, a phone, a tablet or a television; the volume of a real device.

## Beta 6, Phase 2: Downloads (2026-12-27)

On `beta-6`, on the Windows 11 development machine unless another environment is named. Interface tests in a virtual window; the remote is simulated.

- **New:** `TransferPaceTest` (the library), `DownloadStatesUiTest` 6, `DownloadsPagesUiTest.theRingIsRoundTheIconAndMovesNothing`: passed. With the ring drawn as before, the last one fails; with the sheet deleting the copy itself, `removingFromTheTitlesPageLeavesWhatAnotherKeeps` fails.
- **Looked at:** the title's page and its sheet in each state, the head of Downloads and the choosing of copies, from a phone to a television. Three faults were found so and put right: the page's name broke in two on a phone, its settings lay under the profile's button there, and a notice covered the sheet.
- **The whole check** (`./gradlew check`), first run, on `90a51d7ea`: 3,356 tests, 2 failed, 81 skipped. `MotionRulesTest` had met a fault in the product: the sidebar's icon changed without the usual transition. `DetailsPhoneCriteriaTest` looked for the old name of the sheet's action. Second run, on `c79a05786`, with both put right: passed, 3,356 tests, 0 failed, 81 skipped.
- **Physical tablet, Android 16, debug build of `c79a05786`, seen by the developer:** the ring is centred on the icon with the arrow inside it; the time left said 8 minutes for a 9.7 GB film, and 7.7 minutes were left at the pace measured at that moment.
- **Not run:** choosing copies and the title's sheet on a physical device; a phone; a television. The build is installed on a physical Fire TV and has not been opened there. The time left on a connection that changes much.

## Beta 6, Phase 3: Sources and Settings (2026-12-27)

On `beta-6`, on the Windows 11 development machine unless another environment is named. Interface tests in a virtual window; the remote is simulated.

- **New:** `SourceCardUiTest`, `SettingsPagesUiTest`, `JellyfinAddressProofTest`, `RedirectsTest`, `HttpDownloadTransportTest`: passed.
- **Looked at:** a source's card, its addresses and the question before removing, at the six review sizes and at larger text; the pages of Settings on a desktop, a tablet, a phone and a television. Faults found so and put right: the pictures of a choice stood in boxes too tall for them, and Remove went onto a second line on a television.
- **Found by the tests and put right:** a television took focus back from the navigation when Settings, Downloads had been read; focus did not come back to Remove after the question.
- **A real Jellyfin server, 10.10.7, in a container** (`JellyfinAddressLiveTest`): a second address through a relay was added with the sign-in there was; a server that copied the public page of the first was refused; neither had been sent the token or the device's id to find out. Not over the internet, and not with a server of the developer's.
- **B-300, in WSL2 (VM):** 132 ends of the packaged Reflux right after its first layout, 64 of them with drawing stopped first: no crash ([entry](../BETA-BUG-TRACKER.md#b-300)).
- **The Downloads closure:** B-310 was closed by the developer's decision; no download overnight was made or is planned.
- **The whole check** (`./gradlew check`) on `0162645bf`: 3,392 tests, 3 failed, 81 skipped. `StepControlsTest` (2) and `KeyboardTasksTest` had met a fault in the product: on the longer Appearance page, Tab went round without the rows scrolled out of sight. With that put right, those classes and seven others about Settings passed, and so did all of `:core` (576) and `:library` (635) with the change to downloads. The whole check on the result: see the section on the checks' speed, below.
- **Google TV emulator (Android 16, 1920 × 1080), debug build of `71abd9f60`:** `RunTwoFindingsWalkOnDeviceTest`, 3 of 3: every category of Settings opened and left by remote, with Back to its row; asked whether to remove a source, focus on Keep and then on Remove again; Settings, Downloads opened again and again with focus on its page.
- **Not run:** Sources and Settings on a physical tablet, phone or television; an address over the internet; Plex behind a server that redirects.

## Beta 6: the checks' speed, the sidebar and What's New (2026-12-28)

On `beta-6`, on the Windows 11 development machine unless another environment is named.

- **The full check, made faster** ([what changed](../engineering/CI-PERFORMANCE-AUDIT.md#14-the-full-check-on-a-developers-machine-and-the-ui-tests-everywhere-2026-12-28)): 27 min 32 s before, 11 min 46 s after, 3,399 tests, 0 failed. A later run without the home network failed in the 13 tests that ask a real Jellyfin server and in no other; with the network back that module passed (121 tests, 12 skipped).
- **The shards:** a dry run of each of the eight and of the whole suite: 1,342 tests, none left out, none twice.
- **The website's layout check:** 47 pages at 7 sizes, no problem, one page at a time and three at a time.
- **The UI suite with the sidebar, What's New and B-271 in it:** 1,342 tests, 2 failed, 15 skipped. `ShellSurfaceTest` holds the shell's geometry, and a television's rows were made smaller on purpose: its baseline is written again, only that line differs. `ResponsiveLabelsTest` found the hero's count cut at twice the text size on a small tablet; put right, and both classes and three about the hero passed (30 tests).
- **Fire TV Stick 4K (physical), a build compiled as a release from before the hero's fix:** opened with the library that was there; B-330 seen on it.
- **Hosted CI on the first push** (CI 52166981527, `2d719984d`): failed in four of its jobs, 22 passed; [why](../engineering/CI-PERFORMANCE-AUDIT.md#14-the-full-check-on-a-developers-machine-and-the-ui-tests-everywhere-2026-12-28). Packaging 52166981517: passed.
- **The whole UI suite on Linux** (WSL2, **VM**, with the hosted font) with the fixes: passed.
- **Frames on a Fire TV Stick 4K (physical), a build compiled as a release:** before and after in [B-200](../BETA-BUG-TRACKER.md#b-200) and [B-221](../BETA-BUG-TRACKER.md#b-221). Cold start, three each: 1,386, 1,107 and 1,159 ms before, 1,245, 1,206 and 1,199 ms after (to the first frame, as the system reports it).
- **Hosted CI on the second push** (`a9147396f`): CI 52173573991 passed in 14 min, Packaging 52173574062 in 17 min.
- **Android 17 (API 37), phone emulator made for this and deleted afterwards:** the four ways of [B-290](../BETA-BUG-TRACKER.md#b-290) with a WebDAV share on the development machine, by the interface: passed. A new installation, an update from Beta 5's manifest and one from 90036's; allowed, refused once, refused for good and then allowed in the settings. The builds were debug builds.
- **Redirects and the player ([B-326](../BETA-BUG-TRACKER.md#b-326)):** `PlayerAddressesTest` (11) and `MpvEngineTest` (28, with the real libmpv): passed. `:desktop:engine:test` with a real Jellyfin server and the new step in its playback: 121 tests, 0 failed, 12 skipped (among them Plex: no server). **Phone emulator (Android 16):** `SignInStaysWithItsServerOnDeviceTest`, `SubtitleSeekOnDeviceTest`, `EngineOnDeviceTest` and `WebDavOnDeviceTest`: 12 of 12.
- **A lost graphics device ([B-061](../BETA-BUG-TRACKER.md#b-061)), on the development machine's own graphics card:** without the fix 5 of 5 runs ended in Skiko's native code; with it `GraphicsLossWindowTest` and 14 runs by hand went on drawing with Direct3D.
- **A decoder slower than the film ([B-139](../BETA-BUG-TRACKER.md#b-139)):** measured with libmpv held to one, two and three cores, on Windows 11 (physical) and in WSL2 (**VM**): [the table](../engineering/PLAYBACK-SYNC-INVESTIGATION.md#10-a-decoder-slower-than-the-film-beta-6-2026-12-28). `:playback:mpv:test`: passed.
- **The library's connections ([B-335](../BETA-BUG-TRACKER.md#b-335)) and the tests' temporary folder ([B-336](../BETA-BUG-TRACKER.md#b-336)):** `:library:jvmTest` and `:desktop:engine:test` (with a real Jellyfin server): passed; the measurements are in the entries.
- **Downloads' focus, Home without repeats, sizes under a press ([B-337](../BETA-BUG-TRACKER.md#b-337), [B-338](../BETA-BUG-TRACKER.md#b-338), B-297):** the whole UI suite 1,353 tests, 0 failed, 15 skipped; `:library`, `:design` and `:desktop:app` tests and detekt passed.
- **The sidebar's opening ([B-200](../BETA-BUG-TRACKER.md#b-200)):** Fire TV Stick 4K (**physical**), a build compiled as a release, three rounds by remote keys; the figures are in the entry.
- **The start profile (B-200), the same device and kind of build:** cold start, median of seven, two rounds each, installed, started once and compiled: 811 and 917 ms without the profile, 756 and 785 ms with it. Installed and not yet compiled: about 1,200 ms either way.
- **Memory on the same device:** in front after a start 129 MB, in the background after the system asked for memory 81 MB. Forty rounds of opening and leaving a page and the player: the native heap stood at 210 MB after the first ten and at about 160 MB after each ten that followed, so it does not go on growing. These rounds played a film in short pieces, which was not intended: the script had lost its place.
- **Back to Search (B-339), the same device:** the poster that was opened, in the same place.
- **Sizes at a desk:** 40 renders before and 40 after, compared by eye; the design, interface and Android tests, lint and detekt in the full check below.
- **Blurry text (item 8):** letters measured at 1 to 1.08 times their size and at 100, 125, 150 and 200 %: no loss. A render on a computer, not a device's screen.
- **The full check with all of this** (`./gradlew --continue check`, Windows 11, physical): passed in 7 min 44 s.
- **Hosted CI on the third push** (`64f7666e3`): CI 52198494562 passed in 12 min, Packaging 52198494560 in 17 min.
- **Hosted CI on the fourth push** (`8fc86db6b`): CI 52213337313 failed in one test of the desktop window tests, [B-107](../BETA-BUG-TRACKER.md#b-107), every other job passed; Packaging 52213337225 passed. The test's fault was reproduced on purpose on Windows 11 (physical), 3 of 3, and is gone, 3 of 3.
- **Hosted CI on the fifth push** (`1d1445010`): CI 52217129287 passed in 8 min, Packaging 52217129281 passed.

## Beta 6: television sizes, Settings by device, pictures and menu sounds (2026-12-28)

On `beta-6` after `fdb33a11b`. "Compiled as a release" is a debug build with a release's compilation. The library on the devices is a Jellyfin server with 187 films and 42 shows.

- **Fire TV Stick 4K (physical), compiled as a release:** late frames and memory on Home and Movies before and after, in [B-340](../BETA-BUG-TRACKER.md#b-340) and [B-341](../BETA-BUG-TRACKER.md#b-341). The same remote keys by script, one run each, some repeated; two runs of one build differed by up to 6 points on Home. Interface size at 100, 90, 80 and 70 %. Menu sounds counted in the system's log ([B-345](../BETA-BUG-TRACKER.md#b-345)). No film was played.
- **Phone with Android 17 (physical), compiled as a release, beside the store's Reflux:** cold start 492 and 433 ms (982 ms the first time after installing), warm 41 to 55 ms. Late frames: Movies 0.09 and 0 %, Home 0 %, a title 0.4 %, back from it 1.1 %, changing pages 1.2 %, opening Search 2.7 %. Memory: 314 MB on Home, 184 MB on Movies, 127 MB in the background. Home, Movies, Profile, Settings, Appearance and Navigation upright and on its side. The home network after "Allow" ([B-290](../BETA-BUG-TRACKER.md#b-290)).
- **Tablet with Android 16 (physical), the build updated over the one there:** library, settings and the downloaded film kept (the same size before and after). Late frames while flinging: Movies 0.07 and 0 %, Home 0 %. Memory about 450 MB, most of it pictures. Home, Movies, Settings and Appearance upright and on its side.
- **Not measured before on phone and tablet,** so nothing is said about how much faster they became.
- **Google TV emulator (Android 16, 1920 × 1080), debug build of `87ac3154a`:** `TelevisionOnDeviceTest`, `NavigationOnDeviceTest`, `RunTwoFindingsWalkOnDeviceTest`, `ControllerNavigationOnDeviceTest` and `MenuSoundsOnDeviceTest`: 22 tests, 0 failed.
- **Every page of Settings** in renders at two upright phone sizes, a phone on its side, a tablet, a desktop and a television, looked at by eye.
- **The full check** (`./gradlew --continue check`, Windows 11, physical): passed in 7 min 17 s. With Collections as a library page ([B-347](../BETA-BUG-TRACKER.md#b-347)): the first run failed in `LibraryFactsTest`, which did not know the new order, and in `UpdateFlowTest`, which did not finish within its minute while other work ran beside it; the second, on the finished code, passed in 6 min 20 s.
- **Hosted CI on `b1535d680`:** Packaging 52245944993 passed. CI 52245944971 failed in two jobs. In one, installing the runner's packages took longer than its 15 minutes. In the other, `DetailsArrivalFocusTest` found nothing to scroll: a television draws a tenth smaller now ([B-342](../BETA-BUG-TRACKER.md#b-342)), and with Linux's font a film's page fitted the test's window. The window is a tenth smaller now, so it is as high as before in the television's units.

## Beta 6, Phase 4: arranging, the hero, text and motion (2026-12-28)

[B-348](../BETA-BUG-TRACKER.md#b-348) to [B-354](../BETA-BUG-TRACKER.md#b-354), on `beta-6` after `51ed2bdcf`. The builds on the devices are debug builds compiled as a release.

- **Hosted CI on `51ed2bdcf`** (the stabilisation before this): CI 52248928614 and Packaging 52248928489 passed.
- **The full check** (`./gradlew --continue check`, Windows 11, physical): the first run failed in `CollectionsRenderTest`, `MotionRulesTest` and `SidebarLayoutTest`, of which one had found a rule broken (an icon that changed without its transition) and two expected the old page. Passed in 7 min 24 s after that, and in 6 min 4 s on `2c0ec8da3`, with the two faults below put right: 1,388 interface tests, 0 failed, 15 skipped.
- **Phone with Android 17 (physical):** Home's hero with "Resume" and with "Play"; Downloads from Profile; a row's sheet on Home's page, whole upright and on its side; Appearance, Home: a row dragged by its handle, the order there after the app was stopped and started, and put back. Search opened five times: 0.58 % of 2,240 frames late.
- **Tablet with Android 16 (physical), on its side:** the menu of Collections by a long press; a row of Home dragged and put back.
- **Fire TV Stick 4K (physical), by remote keys:** the menu of Collections, a row of Home picked up, moved and put back with Back, and the page Collections. Two faults were found here and nowhere else: focus went back to a menu's row when a page was opened later, and the highlight did not go along with a row being moved. The first has a test that failed without the fix; the second is checked in the test for moving a row, which was not run without it. Both were tried again on the stick with the last build.
- **Windows 11 (physical), beside the everyday Reflux and with a library of its own:** started, and the text of Home and the sidebar looked at in a picture of its window.
- **In renders only:** dragging in Navigation, the order of genres, the other pages with the phone on its side, the tablet upright, 130 and 200 % text, and search at a desk. Nobody dragged or searched in the desktop app by hand.
- **Hosted CI on `9c79982ee`:** Packaging 52259094068 passed. CI 52259093978 failed in two tests of `HeroPhoneLayoutTest`, every other passed: the font there is wider. One had found a real fault, two dp of the count over its pause; the other held a label that Reflux does not have to one line, and now holds it to being whole ([B-351](../BETA-BUG-TRACKER.md#b-351)).
- **Not run for this:** an emulator, a virtual machine, a Linux desktop. The late frames of a drag were not measured.

## Beta 6, Phase 5: a controller's sizes and focus (2026-12-28)

[B-356](../BETA-BUG-TRACKER.md#b-356) to [B-358](../BETA-BUG-TRACKER.md#b-358). Fire TV Stick 4K (physical), compiled as a release, the same remote keys by script, three runs: on `2f28f329e` 10.4, 9.9 and 18.1 % of 182 frames late along a row and none of 18 while the sidebar opened; before the change, on `2c0ec8da3`, 12.1, 5.0 and 11.0 % along the row. The runs of one build differ by more than the builds do.

## Beta 6, Phase 6: the sidebar's movement (2026-12-28)

[B-360](../BETA-BUG-TRACKER.md#b-360) to [B-362](../BETA-BUG-TRACKER.md#b-362), on `bc8751493`.

- **How it was looked at:** the built application on Windows 11 (physical), with a library of its own, on a desktop of the system's that is not displayed, every frame kept as a picture: Home, Movies and Shows, scrolled too, at a mouse's and a controller's sizes, both ways and turned round half-way.
- **Cost of a frame while the sidebar moves** (desktop renderer in a test, 1920 × 1080): Home median 4.7 ms and 9.1 ms at the 95th percentile, Movies 7.3 and 17.4 ms. Before: Home 3.4 to 3.8 and 20 ms, Movies 2.7 and 17 to 18 ms.
- **Fire TV Stick 4K (physical), compiled as a release:** 4.4, 3.3 and 16.0 % of 181 frames late along a row, none of 18 while the sidebar opened, three runs.
- **The full check** on `bc8751493` (Windows 11, physical) passed in 5 min 46 s; the run before it failed once in `DownloadsUiTest` ([B-372](../BETA-BUG-TRACKER.md#b-372)). **Linux (VM, WSL2):** the whole interface suite passed on `f16fde0af`, the tests of this work again on `bc8751493`.

## Beta 6, Phase 7: player, Downloads and Home (2026-12-28)

[B-363](../BETA-BUG-TRACKER.md#b-363) to [B-372](../BETA-BUG-TRACKER.md#b-372), on `beta-6` after `bc8751493`. The device tests ran on a build that is compiled ahead and not debuggable, but not shrunk. Every film was made for the tests; nothing of a real library was played.

**Subtitles (B-363), three SubRip tracks of one language**

| Where | What | Result |
| --- | --- | --- |
| Tablet with Android 16 (physical), the engine | 121 rounds of seeks, track changes, pauses, standby and dropped connections over a film of full length | No loss |
| The same, 24 Mbit/s, AC-3, over HTTP, subtitles turned on during the film | 80 rounds | No lasting loss; five single lines missing after a jump into them ([B-371](../BETA-BUG-TRACKER.md#b-371)) |
| Phone with Android 17 (physical), the engine | 38 and about 40 rounds | No loss |
| Tablet, phone and Fire TV Stick 4K (physical), the whole application | Turned on during the film, ± 10 s, far jumps, each track, double speed, a pause, the mini-player where there is one, off and on, then 25 s left alone | Every line there |

The film in which it was seen was not played. The build it was seen on is shrunk; these were not.

**Double speed (B-365)** on the tablet, from the touch until the film ran at twice the speed, and from letting go until it ran at its own:

| Place | Before | After |
| --- | --- | --- |
| Middle (the system takes the touch) | 919 and 771 ms | 311 and 29 ms |
| Left | 800 and 649 ms | 228 and 19 ms |
| Low on the right | 831 and 649 ms | 237 and 33 ms |
| Paused | 264 ms | 282 ms |

One run each; 200 ms of the first number tell a hold from a tap. On the phone (physical), after: 488, 343 and 315 ms, paused 313 ms, and 69, 55 and 51 ms after letting go.

**Mini-player (B-370)**

| Where | Before | After |
| --- | --- | --- |
| Phone (physical), three times each way | 637 to 1,034 ms to the dock in 11 to 16 frames, standing still for 300 to 660 ms on the way (debug build) | 275 to 286 ms in 24 to 34 frames, the longest usually 10 to 17 ms, once 31. Later the same day 6 frames, 50 ms apart, once the display had taken the film's pace, and single stops of 450 to 515 ms ([B-374](../BETA-BUG-TRACKER.md#b-374)). With both put right 24 to 34 frames in 14 trips, also after the player had been left alone, the longest 33 ms |
| Windows 11 (physical), real windows and libmpv, on a desktop that is not displayed | One step | About 20 steps each way in one direction; the surface is in its place before the still goes; also on a second display at another scale and in fullscreen |

- **Tablet (physical):** `MiniPlayerTravelOnDeviceTest`, `PlayerByTouchOnDeviceTest`, `VideoGeometryOnDeviceTest` and `SurfaceHandoverOnDeviceTest`: 14 tests, 0 failed.
- **Phone:** `PlayerByTouchOnDeviceTest`, `SubtitlesStayOnDeviceTest` and `MiniPlayerTravelOnDeviceTest`: 6 tests, 0 failed. Earlier runs failed because the phone answers for a simulated touch only after about five seconds and the test waited for that.
- **Posters (B-368):** at most 0.0003 px off their way in a test, 10.3 px before.
- **The full check** (`./gradlew --continue check`, Windows 11, physical) passed in 7 min 27 s: 1,419 interface tests, 0 failed, 15 skipped. The first run is not counted: a second build was started beside it and replaced its classes. It and the run after it did find two breaches of the rules for movement, put right since.
- **Linux (VM, WSL2):** the tests of the player, its controls, the sidebar, cards, Downloads, the hero, grids and Collections passed.
- **Hosted CI on `b36750091`:** CI 52300610627 passed. Packaging 52300610636 made every package and failed in one question of the check of Reflux Setup on Linux, which its own kill had caused ([B-373](../BETA-BUG-TRACKER.md#b-373)). On `1173c29b3` both passed: CI 52304034991, Packaging 52304034942.
- **Installed and started,** each with its library as it was: `b36750091` over the build before it on the tablet and the Fire TV Stick (physical).
- **Not checked:** the movement on Windows on a visible display, HDR and turned films in it; the mini-player on a Linux desktop, which is unchanged; the hold's times with a mouse.

### Double speed by every input (B-375)

`HoldForSpeedOnDeviceTest` with a test film, not the library's: from 1× and 1.25×, playing and paused, 2.5 to 3.5 s each. The rate is the film's clock against the device's. "On" counts from the simulated press and includes the 200 ms that tell a hold from a press.

| Device (all physical) | Input | On after | The film went on at | Back after |
| --- | --- | --- | --- | --- |
| Tablet, Android 16 | OK, Space, R2 as a button | 222 to 301 ms | 1.91 to 2.00 | 5 to 40 ms |
| | RT as an axis | 213 to 234 ms | 1.94 to 2.00 | 16 to 27 ms |
| Phone, Android 17 | OK, Space, R2 as a button | 224 to 326 ms | 1.99 to 2.07 | 12 to 38 ms |
| | RT as an axis | 218 to 238 ms | 2.01 to 2.04 | 22 to 37 ms |
| Fire TV Stick | OK, Space, R2 as a button | 211 to 273 ms, 914 ms for the first of all | 1.93 to 2.00 | 10 to 54 ms |

- 4 tests on each device, 0 failed; on the stick the axis test is skipped, since it has no tool for a made-up controller. Earlier runs on the phone and the stick failed with rates of 1.4 to 1.6: the position is reported twice a second, and the test then measured between fixed moments. It measures from report to report now. The tablet's rates are from before that.
- A short OK and Space pause and play. A trigger trembling about 40 % and 25 % of its way is one hold. The made-up controller unplugged while held: back after 5 to 7 ms. The notifications drawn over the player end a hold. OK held into the mini-player presses nothing on the page (tablet, phone).
- The first hold after a cold start on the stick begins about 0.7 s late.
- **What this is not:** a remote or a controller in the hand. The keys are the system's simulated events; the controller is a virtual device of the kernel.
- **Windows (physical), a real window with the real engine on a hidden desktop:** `HoldSpaceWindowTest`, 1 test, 0 failed; the presses were simulated, repeated as Windows does and as X11 does.
- **The full check** (Windows 11, physical): first run 2 of 1,431 interface tests failed: a television test whose simulated remote never let OK go, which was put right, and `CollectionsUiTest` ([B-376](../BETA-BUG-TRACKER.md#b-376)). Second run: passed.
- **Hosted on `dbd2ca5cc`:** CI 52318139906 and Packaging 52318139790 passed.
- **Installed:** the shrunk build of `dbd2ca5cc` over the one before it on the tablet, the phone and the Fire TV Stick (physical). It was started on the tablet and the stick, without a crash; on the stick the library was seen as it was. It was not started on the phone, which was in use.

### The player's interface and the last playback faults (B-359, B-371, B-372, B-376 to B-379)

2026-12-28, on `5fe6122b5` with the changes of this section. All devices physical; the films are the tests' own.

**Subtitle lines (B-371).** `SubtitleSeekOnDeviceTest`, a film with lines of eight seconds and a key frame every two:

| Device | Without the fix | With it | Jumps |
| --- | --- | --- | --- |
| Fire TV Stick | 1 of 4 failed: "expected long line 2, but was empty" | 4 passed | 5 to 122 ms |
| Tablet, Android 16 | Not run | 4 passed | 11 to 108 ms |
| Phone, Android 17 | Not run | 4 passed | 11 to 240 ms |

**What the player looks like.** `PlayerPicturesOnDeviceTest` plays a film with forty chapters and twelve subtitle tracks with long names, opens every list, scrolls the chapters, holds for double speed and goes to the mini-player. It passed on the phone (Android 17, upright and on its side), the tablet (both ways) and, by simulated remote keys, the Fire TV Stick. Its pictures were looked at: the shade reaches every edge, beside the cutout too; the controls are clear of it; the lists end at their panel; the tabs stay; the hold leaves the timeline and "2×". The equal width of the seven speeds came later; it was seen on the phone.

**The mini-player.**

| Where | Sets out after | Takes | Longest step |
| --- | --- | --- | --- |
| Phone, 14 trips | 58 to 196 ms | 242 to 292 ms, 18 to 34 frames | 32 ms |
| Tablet, 14 trips | 45 to 167 ms | 247 to 298 ms, 28 to 35 frames | 29 ms |
| Windows 11, a 640 × 360 film, 6 trips | 85 to 179 ms | about 300 ms | 28 ms |
| Windows 11, a 3840 × 2160 film, 6 trips | 159 to 273 ms | about 300 ms | 33 ms |

Windows ran in real windows with the real engine on a desktop that is not displayed, and reading the window for each step is part of its times. A smaller still for large films was tried: it won about 20 ms and was not kept. On a television the picture does not travel, by design.

**The unreliable tests.** With every processor core busy: `DownloadsUiTest` failed 2 of 5 runs before its change; both tests passed 12 of 12 after. `CollectionsUiTest` did not fail in the 5 runs before; its new test fails without the fix.

**The full check** (`./gradlew --continue check`, Windows 11, physical) passed in 8 min 26 s: 1,434 interface tests, 0 failed, 15 skipped. The run before it failed in Android's lint alone, for a missing opt-in in a new file, which was put right. The website's tests, build and link checks passed.

**Hosted on `2efd58fc6`:** CI 52337380782 failed in one of 310 window tests, `PlayerChromeResizeTest`, which still expected the old sizes of the buttons; window tests are not part of the local check. With the new sizes (38, 42 and 48 dp) it passed on Linux (VM, WSL2, Xvfb). On `df942e088` CI 52340437023 passed at its second attempt (in the first, one job could not download its packages) and Packaging 52340436821 passed.

**Installed:** the shrunk build of `2efd58fc6` on the phone, the tablet and the Fire TV Stick. It started on each without a crash.

**Not checked:** a remote, a controller or a mouse in the hand; Windows on a visible display; a Linux desktop; Google TV.

## Beta 6: measurements and corrections of 2026-12-29

On `00ee67ff1`: CI 52361247910 and Packaging 52361247891 passed.

**Accepted by hand (Linux VM), 2026-12-28.** The developer used the `.deb` of `569ec5988` in the Ubuntu 26.04 VM, with a server of their own, and accepted it. It is a VM's result: not a physical computer, no hardware decoding.

**Cold starts,** seven each, from the process's start, median and 90th percentile in milliseconds. Shrunk debug build, the libraries in daily use, both devices physical.

| Step | Tablet | Fire TV Stick |
| --- | --- | --- |
| Reflux's first pass | 182 / 209 | 223 / 258 |
| First frame, as Android counts it | 448 / 496 | 699 / 744 |
| Home drawn, from what was kept | 411 / 483 | 969 / 1,025 |
| Home read whole | 671 / 820 | 2,450 / 2,457 |

Home came 0.23 s and 0.75 s after the first pass; AC-HOME-11-1 asks for 1.5 s.

**Home on the Fire TV Stick (physical),** ten steps by simulated remote keys, each round from a new start. "Compiled" is after `cmd package compile -m speed-profile`, which is what Android does by itself on an idle device.

| Way | As installed, 3 rounds: late, slowest hundredth | Compiled, 2 rounds |
| --- | --- | --- |
| First down | 29, 26, 42 %; 150 ms each | 49, 44 %; 48 and 36 ms |
| First up | 8, 14, 30 %; 69 to 105 ms | 5, 4 %; 23 and 36 ms |
| Second down | 10, 11, 11 %; 73 to 81 ms | 10, 10 %; 57 and 53 ms |
| Second up | 10, 9, 9 %; 24 and 25 ms | 4, 9 %; 19 and 23 ms |

Android counted more frames on the first way down (259 to 666) than on the others (about 140), since pictures were still arriving; its share of late frames is not to be compared with theirs.

**How Reflux ends on Linux (B-300; WSL2, VM; Xvfb; the `.deb` of `569ec5988`).**

| How it was ended | Ends | Crashes |
| --- | --- | --- |
| SIGTERM to the whole group, 0.1 to 2.5 s after the log's first line; 20 of 30 with freed memory set to be overwritten (not confirmed to have worked) | 30 | 0 |
| The display killed, Reflux told to quit, or both; 0.2 to 1.8 s | 48 | 0 |
| The same, held after each end of Skiko's by a test library | 36 | 0 |
| The display killed, held, one processor core each, 1 to 4.75 s | 16 | 6, all in libmpv's thread |
| The setup check's new steps: Reflux told to quit first, then the display | 3 | 0, and it quit each time |

With the display gone, `exit` was called by libX11 from `AWT-XAWT` or `AWT-EventQueue-0`; told to quit, by the Java machine.

### Sign-ins and the keyring with a Beta 6 build (Ubuntu VM, 2026-12-29)

Ubuntu 26.04.1, GNOME, a **VM**; the `.deb` of `569ec5988`; a library of its own; a WebDAV share with an invented sign-in on the VM itself. The old, unprotected sign-in was written into the library as Beta 1 to 3 stored it, not by one of those versions.

| Step | Result |
| --- | --- |
| No `secret-tool`, an old sign-in in the library (B-303) | "A saved sign-in isn't protected", with its two ways out; the share still opens (4 films) |
| "Set up a keyring" | The steps are shown, whole |
| The steps followed: `secret-tool` there, a new keyring, Reflux started again | GNOME asks for the new keyring's password; then the sign-in is in the keyring, the notice is gone, the share opens, and no file in Reflux's folder holds the password |
| Started with the keyring locked (B-174) | Reflux's window comes, the films are marked as not connected, one question by GNOME |
| Answered 28 s after the start | "1 source(s) connected without a restart" about 3 s later |

**Found:** GNOME's question for a new keyring holds Reflux's window back ([B-382](../BETA-BUG-TRACKER.md#b-382)). **Not tried:** forgetting the sign-in by hand, KDE. The VM stood still once for 56 s; no step above was taken from that time.

### A phone held on its side (physical, 2026-12-29)

An Android phone, **physical**, 2412 × 1080, the debug build of `024f1f9a3` not shrunk; **simulated keys**, not a remote or a controller in the hand. Four tests, one run each, all passed:

| Test | Issue |
| --- | --- |
| `RunTwoFindingsWalkOnDeviceTest.menuOpensQuickViewOnACardAndDoesNothingOnTheNavigation` | [B-295](../BETA-BUG-TRACKER.md#b-295-on-a-phone-closing-quick-view-can-leave-focus-on-another-control-than-its-card) |
| `RunTwoFindingsWalkOnDeviceTest.choosingACardOpensItsDetailsAndTheNavigationStaysShut` | [B-223](../BETA-BUG-TRACKER.md#b-223-back-from-details-to-the-movies-or-shows-grid-on-a-phone-comes-back-with-fewer-columns-and-focus-on-another-card) |
| `RunTwoFindingsWalkOnDeviceTest.backFromFarAlongARowReturnsToTheCard` (three rows, fifteen cards along) | [B-288](../BETA-BUG-TRACKER.md#b-288-on-the-fire-tv-back-from-a-title-far-along-a-row-on-home-comes-back-to-another-card) |
| `PlaybackOnDeviceTest.aFileCutShortIsSaidToBeIncomplete` (an MKV and an MP4) | [B-285](../BETA-BUG-TRACKER.md#b-285-a-file-that-is-cut-short-is-said-to-have-been-moved-or-deleted) |

### CI and Packaging of `024f1f9a3`

Packaging (run 52368021474) passed; the Setup check's new "it quits when it is told to" passed in all four of its runs, and no crash file was left. CI: run 52368021619, passed.

## Beta 6: a phone's episode list, and the sound after a pause (2026-12-29)

On `beta-6` after `824d750e9`, with the change of [B-181](../BETA-BUG-TRACKER.md#b-181-phone-the-episode-list-is-crowded).

- **The whole check** (`./gradlew --continue check :android:app:compileDebugAndroidTestKotlin`, Windows 11, **physical**): passed.
- **Renders looked at:** phone 360 and 412 dp upright, 360 dp at 200 % text, 915 dp on its side, tablet, computer, television. The tablet's, the computer's and the television's are the same to the byte as before the change.
- **On an Android phone** (**physical**, 412 dp, not shrunk, simulated input): `EpisodeListOnDeviceTest` and `PhoneCriteriaOnDeviceTest.anOpenDescriptionStaysOpenWhenTheDeviceIsTurned`, passed. Pictures looked at.
- **The sound after a pause** ([B-139](../BETA-BUG-TRACKER.md#b-139)): `SoundAfterPauseOnDeviceTest` on the phone, a tablet and a Fire TV Stick (all **physical**), and libmpv against a recording of its output on Windows (**physical**) and in WSL2 (**VM**). The numbers are in the [investigation, section 12](../engineering/PLAYBACK-SYNC-INVESTIGATION.md#12-after-a-pause-beta-6-2026-12-29). The test failed in one of three runs with AAC on the tablet (177 ms) and in its one run on the Fire TV (63 ms, 60 allowed): the fault is not fixed.
- **By the developer, in the hand:** the [checks accepted on this day](../release/BETA-6-DEVICE-CHECKS.md#accepted-on-2026-12-29).
- **Not run:** Bluetooth from Windows, and a second, traced run with the phone's Bluetooth headphones (they were in use); a remote in the hand on the television's episode list, which has not changed.
- **CI of `824d750e9`:** Packaging passed. CI failed twice in the website's layout check, each time on another page and size (`/platforms/windows` at 2560 × 1440, layout shift 0.065; `/platforms` at 1280 × 720, 0.075; 0.05 is allowed). The website had not changed in it.

## Beta 6: the sound after a pause, the keyring, Home and Settings (2027-01-02)

On `beta-6` after `1266cd250`.

- **The whole check** (Windows 11, **physical**): everything passed but four of 1,454 interface tests. Three expected the old texts or the old list of settings, and were brought up to date. The fourth came upon [B-383](../BETA-BUG-TRACKER.md#b-383), and now goes back to its row with Shift+Tab. Those four classes were run again and passed; the whole check was not run again at this point.
- **The sound after a pause** ([B-139](../BETA-BUG-TRACKER.md#b-139)): three runs on a Fire TV Stick (**physical**, simulated, no volume), passed ([numbers](../engineering/PLAYBACK-SYNC-INVESTIGATION.md#made-2027-01-02)).
- **Renders looked at:** the choices in Settings on a phone, a tablet, a computer and a television; the swipe between two suggestions; Recently Added at several widths.
- **Not run at this point:** the phone and the tablet (not at hand; [run later the same day](#beta-6-on-a-phone-a-tablet-and-a-fire-tv-stick-physical-2027-01-02)); the keyring's question in the Ubuntu VM.

### Beta 6 on a phone, a tablet and a Fire TV Stick, physical (2027-01-02)

Android 17, Android 16 and Fire OS; debug builds that are not shrunk, beside the store's Beta 5, which was not touched; simulated input, media made for the test. The code is that of the commit which brings this section.

| Check | Phone | Tablet | Fire TV Stick |
| --- | --- | --- | --- |
| The sound after a pause ([B-139](../BETA-BUG-TRACKER.md#b-139), 60 ms allowed) | Passed: loudspeaker 11 ms, Bluetooth 11 ms at most | Passed at next to no volume: 23 ms at most. Without any volume three runs failed (up to 177 ms), because the tablet puts its loudspeaker to rest. Confirmed with a microphone | Passed: 27 ms at most |
| A 4K film plays on after a pause ([B-391](../BETA-BUG-TRACKER.md#b-391)) | Stood still before, passed after | Stood still before, passed after | Passed after. Stood still with the first of the two changes alone |
| Picture against sound, a 4K film, `SoundAndPictureOnDeviceTest` | Passed: up to 84 ms in one reading, 63 ms in the middle of any part | Passed: up to 51 ms | Passed: up to 39 ms |
| The same with the small clip | Passed with the final code. Two of three runs failed earlier in the day, and it failed without the change too: this phone is near the limit of 80 ms | Passed | Passed |
| Subtitles stay, `SubtitlesStayOnDeviceTest` | Passed | Passed | Passed (holding needs a touchscreen and is left out) |
| Double speed while held ([B-365](../BETA-BUG-TRACKER.md#b-365)) | 274 to 439 ms to begin, 55 to 62 ms to end | 257 to 355 ms, 50 to 52 ms | Not applicable |
| Every kind of sound, and twenty rounds of start, jump, pause and end ([B-251](../BETA-BUG-TRACKER.md#b-251)), `CodecMatrixOnDeviceTest` | Passed | Passed | Passed, each of five films 20 of 20 |
| `SeekabilityOnDeviceTest`, `PlaybackOnDeviceTest` | Passed | Passed | Passed |

- **A test put right:** on the Fire TV Stick `everyKindOfSoundPlaysWithItsSoundOrSaysItHasNone` failed six times, with and without the changes: the output takes a whole stereo film in Dolby Digital Plus in its first second, and the test counted from then on. It now counts from the start where the sound goes undecoded: 938 buffers.
- **Runs not counted:** the phone's when earbuds came and went, and one of the Fire TV Stick that ended without a result, for a reason that is not known.
- **Found:** [B-391](../BETA-BUG-TRACKER.md#b-391) (fixed) and [B-392](../BETA-BUG-TRACKER.md#b-392) (open).
- **Not run:** six-channel AC-3 on the phone, which has no decoder; a receiver; a real film of full length; the signed build.

### The sound on another output, and a long hold, physical (2027-01-02)

On `d9f92e3f1` with [B-392](../BETA-BUG-TRACKER.md#b-392) and [B-393](../BETA-BUG-TRACKER.md#b-393) uncommitted; the same three devices, debug builds that are not shrunk, simulated input, media made for the test.

| Check | Phone | Tablet | Fire TV Stick |
| --- | --- | --- | --- |
| Sound to the earpiece and back, `OutputChangeOnDeviceTest` (3), with a small film and with one in 4K | Passed, both; [numbers](../BETA-BUG-TRACKER.md#b-392) | Not applicable: no earpiece | Not applicable |
| The sound after a pause, `SoundAfterPauseOnDeviceTest`, at most from 0.5 s on (60 ms allowed) | 18 ms; 4K film 10 ms | 6 ms; 4K 11 ms; AC-3, six channels 29 ms | 25 ms; 4K 13 ms |
| `SubtitlesStayOnDeviceTest`, `SoundAndPictureOnDeviceTest`, `SeekabilityOnDeviceTest` (3), `PlaybackOnDeviceTest` (10) | Passed | Passed | Passed |
| `CodecMatrixOnDeviceTest` (4) | Passed | Passed | Passed |
| `HoldForSpeedOnDeviceTest` (5) | Passed | Passed | Passed |

- **The whole check** on the same code (Windows 11, **physical**): passed, 3,615 tests, 85 skipped.
- **Before the runs that count,** `HoldForSpeedOnDeviceTest` failed on all three devices, each time by the test itself: a film that went on from the last test's place, a made-up touch of no kind, and the first key after a touch ([B-393](../BETA-BUG-TRACKER.md#b-393)).
- **Two builds:** the third and fourth lines ran before the limit on returns went from four to eight and before the long hold was made; the others ran after. `SubtitlesStayOnDeviceTest` and the sound after a pause ran with both, the first not again on the Fire TV Stick.
- **Bluetooth earbuds, on the phone, taken out and put back by hand:** passed, eight changes in two and a half minutes ([numbers](../BETA-BUG-TRACKER.md#b-392)).
- **Not run:** a receiver; the signed build.

### Movement on a phone, physical (2027-01-02)

The shrunk debug build of `62f7e63a5`, compiled by Android as after a night, on Android 17 at 120 Hz with a real library; swipes and taps made by the system, counted with `dumpsys gfxinfo`. Two rounds.

| What | Late frames, first round | Second round | 95th percentile |
| --- | --- | --- | --- |
| Six swipes between Home's suggestions | 7 of 630 | 0 of 1,174 | 18, 17 ms |
| Home, down and up | 1 of 1,950 | 0 of 1,942 | 12, 13 ms |
| To Movies and back | 0 of 1,002 | 0 of 1,012 | 15, 13 ms |
| Movies, down and up | 0 of 2,200 | 0 of 2,196 | 12 ms |

"Late" is Android's count of frames that missed their deadline. A slower phone was not measured.

### The packaged build in the Ubuntu VM (2027-01-02)

The Linux archive of `5320e87af`, built in WSL, with a library of its own; GNOME on Wayland, the integrated renderer (`linux-mpv-gl-integrated`); worked by keyboard, looked at in pictures. A **VM**, which decodes in software.

- A folder added, a film played, no picture dropped, sound and picture together by mpv's own count.
- The long hold ([B-393](../BETA-BUG-TRACKER.md#b-393)), subtitle tracks of one name and the choice after a restart ([B-388](../BETA-BUG-TRACKER.md#b-388)): as meant.
- **Seen, not a fault of Reflux:** a subtitle line already running when its track is switched on appears only if mpv has read it; the next line always does.

### Updates from inside Reflux, in two VMs (2027-01-02)

On `c59c7cc71` with the updater uncommitted. Two trial versions, 0.9.0-beta.5 and 0.9.0-beta.6, a throwaway key and a server on the host ([how](../release/UPDATES.md#trying-an-update)). Nothing here is a published build, the real feed or a physical computer. The pages were worked by keyboard.

**Windows 11, VM, Defender on:**

| Install | What was done | Result |
| --- | --- | --- |
| Setup | The notice came by itself; the connection was cut at 20 and at 40 MB | Went on from there; "Update now"; the new version open after 10 to 17 s; a changed setting kept |
| Setup | One byte of the file changed on the server | Refused and deleted; "Try again" then worked |
| Setup | Another program held one of Reflux's files | Setup waited, and went on once it was let go; held on to, it gave up after about 80 s, and the old version opened and said why |
| Setup | Cancelled half-way | The old version put back whole, opened, and said so |
| Zip, in a folder with a space | Updated | About 7 s; a file of the person's own in the folder stayed |
| Zip | A held file; a folder that cannot be written | Taken back whole after about 67 s; refused before anything was downloaded |
| The PowerShell command | Installed by it, then updated from inside Reflux | Passed |

Defender reported nothing in any of these. The helper of the test itself, when it was started from the Run box, was stopped by Defender as in December; started from a PowerShell window it was not.

**Ubuntu 26.04, GNOME, VM:** Reflux ran in a view of the system with an empty `/opt`, because this VM has the `.deb` of Beta 4 installed and Setup changes nothing beside it.

| Install | What was done | Result |
| --- | --- | --- |
| Setup | The connection cut at 20 and at 40 MB | Went on from there; the new version open about 11 s after "Update now" |
| The terminal command | The folder around Reflux could not be written | The old version stayed, opened and said why; once it could be written, "Try again" updated it |
| Archive, in a folder with a space | Updated | About 6 s; a file of the person's own stayed; the menu entry still right |
| Archive | A folder that cannot be written | Refused before anything was downloaded |

Not in these runs: a library with sources, places and downloads (an update does not touch the data folder, and only a changed setting was looked at); a step that fails in the middle of an archive's update on Linux (tests only); the install command's own HTTPS check was taken out for the test server.

### Old sign-ins and GNOME's keyring, in the Ubuntu VM (2027-01-02)

[B-382](../BETA-BUG-TRACKER.md#b-382), on the same trial build: two made-up WebDAV sign-ins written into the library as an early version left them, and no keyring yet. **Window before the answer:** there, with the films read. **Refused:** both as they were, asked once. **Answered:** both in the keyring, no copy of the password in the library's files. **Next start:** both read.

### The signed candidate of Beta 6 (2027-01-02)

Run 53285261429 of the Release workflow, started by hand in candidate mode on `beta-6` at `0245d4a943db75338a8a8a5db281094206fababf`. No tag, no release, nothing sent to a store. **Emulators and VMs**, no physical device.

| File (`reflux-0.9.0-beta.6-…`) | Bytes | SHA-256 |
| --- | --- | --- |
| `android.apk` | 7,693,940 | `25527f96fadd6b9fde2d2aba317881cc6be4c81654940eae0454e171a37a0c9c` |
| `android.aab` | 14,407,581 | `95a67bf3d9fad2f0b183560501f30b18376eab642c2e7b3a0aa8d4bef1dc922b` |
| `windows-x64.zip` | 115,639,438 | `6b4706a1ba80587f6c0ef455418e85ded3bd2b7c10c442a775065487c78627b4` |
| `windows-x64-setup.exe` | 100,570,188 | `cf9d090c1aed2b7701915539e3f980a4b49902e57d86f7f2d4e152fabc32a4aa` |
| `libmpv-source.tar.xz` | 62,568,712 | `53853ac9089204270fcd4db16ce6e3d5660af0f41dde765c3fb12a489d1c9bfa` |
| `linux-x64.tar.gz` | 100,687,106 | `844fdd540078f9b85b1d1fa925208697d0edb246b0829d0640c6825907d0f77d` |
| `linux-x64-setup.AppImage` | 97,417,720 | `26a5a367f94614a71d67bf585be652d86d62951014f61c881a672a816abb9562` |

- **Identity:** `0.9.0-beta.6`, Android 90039, the full commit in every build; `release.py verify` and the attestations of all seven files pass. The Android certificate is the one of Beta 5 (SHA-256 `288c3810…3b1370`). Against Beta 5 the package asks for one permission more, the home network of Android 17.
- **Secrets:** no key, keystore, token or password found in any package or in the run's log, where the signing values are masked; the search finds planted ones. Trakt's Client ID, public in every build, can be read in the log, although the workflow's comment says that it is never printed.
- **Android, phone emulator:** the published Beta 5 with a folder and a film part watched, then the candidate over it: folder, film and place kept, the film goes on, the long hold shows 2×, no crash. A new install starts; the older version is refused over the newer. **Google TV emulator:** the update, a new install and the refusal.
- **Windows 11, VM, Defender on:** `setup.ps1` with the published Beta 5 as the version before: 50 checks, no failure. By hand the same as on the phone: library and place kept, the film goes on, the long hold works. The 282 files Setup installs are those of the ZIP. Defender reported nothing (definitions 1.469.85.0). The files are not signed, as before.
- **Ubuntu 26.04, GNOME, VM:** Reflux Setup of Beta 5, then the candidate's over it, in a view of the system with an empty `/opt` (the VM has Reflux from APT, beside which Setup rightly refuses to install): 231 files as listed, library and place kept, the film goes on, the long hold works. Time to the log's "started", three starts each with an empty library: Beta 5 7.1 to 7.5 s, Beta 6 7.2 to 8.1 s. One start straight after the update, with a second VM busy, took some two minutes. The same update repeated with nothing else running started in 5 s; the cause of the slow one is not established.

**Not in these checks:** the signed build on a physical device; an update that a store delivers.

### Beta 6 published (2027-01-02)

- **The tag:** `v0.9.0-beta.6` on `0245d4a94`; CI 53303881096 and Windows libmpv 53303881016 pass on it.
- **The preflight** had called the changelog's section missing now and then: `grep -q` ended `git show` early, and `pipefail` took that for a failure. Fixed in `4d6d509c3` with three tests, two of which fail with the old script. The unchanged script had passed right before the promotion.
- **Promotion** run 53304587633 of candidate 53285261429: Promote, Draft and Verify pass. The Release workflow was switched on for it and is off again.
- **The [pre-release](https://github.com/Rifaque/reflux/releases/tag/v0.9.0-beta.6)**, 13:39 UTC: all eight files downloaded from their public addresses. `SHA256SUMS` holds, `release.py verify --public` passes, and the five packages are the candidate's. The publication record is the published manifest, byte for byte.
- **`9ff8b531f`** (the record) on `beta-6`: CI 53305303969 and Packaging 53305303916 pass, both at the first attempt. `main` was moved forward to it without force.
- **The live website:** 48 pages and 144 links answer, no address of a preview or a private network; each download's size is the record's, and the four packages' SHA-256 are on Download. `install.sh` and `install.ps1` are the built ones and name Beta 6. Seven pages at three sizes (desktop, tablet, phone; Chromium, emulated): none scrolls sideways, no script error, no failed request.
- **The live Linux command in WSL Ubuntu 24.04 (VM, no desktop):** install, status and uninstall work, and nothing is left. It ran with another `HOME`, and Setup still installed into the account's own home directory, which it takes from the system. No Reflux was there before.
- **The update keys:** the two in the published Windows ZIP and Linux archive are the developer's two public keys, and neither package is a trial build.

**Not checked:** an update that a store delivers; the signed build on a physical device; the list of releases, which is not signed yet.

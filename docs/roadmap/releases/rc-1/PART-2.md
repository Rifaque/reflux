# RC 1, Part 2: UX, Linux installer and quality of life

**Status: complete (2026-12-07, on `3c4a875`; [the verdict](PHASE-TWO-RESULT.md#m-part-2-complete-2026-12-07)).** Phase One (sections A, B and C) was done on 2026-12-04; its result and the handover are [PHASE-ONE-RESULT.md](PHASE-ONE-RESULT.md). Phase Two was partly done on 2026-12-05 (E but its physical check, the subtitle, Home, interface-size and controller work below, the Downloads page's blank state, and the playback report added to the phase, investigated and still open); its result is [PHASE-TWO-RESULT.md](PHASE-TWO-RESULT.md). A completion pass the same day did M2, N, P2, P3, Q, H2 to H4, I3, the application-wide coverage map and a performance audit ([its record](PHASE-TWO-RESULT.md#k-rc-1-completion-pass-2026-12-05)); D was run in a clean Windows 11 VM on 2026-12-06 ([its record](../../../verification/VERIFICATION.md#rc-1-part-2-d-windows-qualification-in-the-vm-2026-12-06)): every item passed or was fixed but a higher-version update, the downgrade refusal and the version collision, not run for want of a version to build, and [B-152](../../../BETA-BUG-TRACKER.md#b-152), open and low. On 2026-12-07 the walkthrough ran on the Pad 7, the Phone (2a) and the Fire TV (physical, input injected) and on emulators, and B-153 to B-156 were fixed ([the result](PHASE-TWO-RESULT.md#l-part-2-qualification-2026-12-07)); the developer's controller check by hand and the decisions on C1, OD-4, B2-013 and B2-014 followed the same day. E's physical check, I3 and B-139 are Part 3's. Part of [RC 1](README.md). Follows [Part 1](PART-1.md), whose V1.0 blocker list may reorder the work below.

## Purpose

Refine the experience Reflux already has so that it holds up on every form factor before 1.0: the settings and profile structure, the player's menus, episode browsing, the search keyboard, both desktop installers, a walk of every screen, and automated coverage of what the walk establishes. Part 2 improves existing functionality; it does not add the capabilities planned for V1.1 and later. Only the sections below are in scope; when Part 2 is complete, RC 1's [fix-only freeze](README.md#scope-lifecycle-and-the-fix-only-freeze) applies until the candidate is cut.

## Scope summary

| Section | What | Kind of work |
| --- | --- | --- |
| [A](#a-settings-and-profile-experience) | Settings and profile experience | Restructure and navigation fixes |
| [B](#b-player-ux) | Player menus, episode browser, speed, chapter skips | Redesign of existing menus |
| [C](#c-search-keyboard-and-the-keyboard-and-pin-pad) | Keyboard placement on Search (C1); the keyboard and PIN pad, B2-013 and B2-014 (C2) | Prototype and compare, then decide; measure against the recorded requirements and fix objective gaps |
| [D](#d-windows-installer) | Windows installer | Audit; fix only substantiated shortcomings |
| [E](#e-linux-installer-ubuntu-deb) | Ubuntu `.deb` | Implement and qualify |
| [F](#f-full-ui-and-ux-qualification) | Every screen and state, every form factor | Walkthrough and findings |
| [G](#g-automated-ui-testing) | UI tests for screens and interaction contracts | Tests |

Every finding from any section is entered in the [tracker](../../../BETA-BUG-TRACKER.md) with the next free ID, as Part 1's ledger.

## Phases

Part 2 is done in two phases, each able to run on its own from what the other committed.

| Phase | Sections | State |
| --- | --- | --- |
| One: product UX and interaction | A, B, C, and G's coverage map with the tests for A, B and C | Done 2026-12-04 ([result](PHASE-ONE-RESULT.md)); C1 (docked) and OD-4 decided 2026-12-07 |
| Two: release engineering and qualification | D, E, F, and the rest of G; the Phase Two mandate added H to R (below) | Partially complete 2026-12-05 ([result](PHASE-TWO-RESULT.md)): E implemented and verified in the Linux VM, without its physical laptop check; H1, I5, J, K, L, O, P1 and R done (K's regression, [B-138](../../../BETA-BUG-TRACKER.md#b-138), fixed); M1 done ([B-140](../../../BETA-BUG-TRACKER.md#b-140)); the playback report [B-139](../../../BETA-BUG-TRACKER.md#b-139) investigated, not reproduced, open. The completion pass: M2, N, P2, P3, Q, H2 to H4 ([B-144](../../../BETA-BUG-TRACKER.md#b-144)), I3 ([B-142](../../../BETA-BUG-TRACKER.md#b-142)), G's application-wide map ([B-145](../../../BETA-BUG-TRACKER.md#b-145)) and a performance audit ([B-141](../../../BETA-BUG-TRACKER.md#b-141), [B-143](../../../BETA-BUG-TRACKER.md#b-143)) done; D, F's walk on devices, I1 and I2 done 2026-12-06 to 07 ([section L](PHASE-TWO-RESULT.md#l-part-2-qualification-2026-12-07)) |

Phase Two depends on Phase One for F (the walk covers the new settings, player lists and PIN gate) and G (the coverage map). D and E do not depend on it. The fix-only freeze applies only once both phases are complete.

## A. Settings and profile experience

**Today (read from the code, 2026-12-04).**
- `Settings` is one global destination (`Destination.Settings` in `ui/.../state/Navigator.kt`) that mixes the device's settings (online lookups, Media Atmosphere, haptics, sounds) with the active profile's (its name, PIN, clearing its history).
- On a phone, the utility area is one profile entry that opens `Profiles`, which leads to Downloads, Sources and Settings ([NAVIGATION.md](../../../product/NAVIGATION.md), section 3).
- Downloads, Sources and Settings are **sections**, and the back stack's rule is "from a section other than Home, Back returns to Home" ([NAVIGATION.md](../../../product/NAVIGATION.md), section 2). Opened from Profile on a phone, Back from them therefore goes to Home, not Profile: the behaviour the developer reported is what the current specification produces.

**Work.**
1. Separate profile settings (name, PIN, avatar, history, subtitle and playback preferences that are already per profile) from device and application settings (network lookups, sounds, haptics, rumble, statistics, storage, About), with one clear entry for each.
2. Remove duplicated entry points and controls where the same setting is reachable twice; keep one home for each.
3. Review the Profile screen's utility navigation on phones, tablets, desktops and televisions.
4. Fix nested navigation: Profile → Sources and Profile → Settings on a phone return to Profile on Back. This changes NAVIGATION.md's back-stack rule for pages opened from the utility area; the specification changes with the code.
5. Check Back, focus return and scroll position for every nested path, by touch, pointer, keyboard, controller and remote.

**Out of scope.** Per-profile source and download visibility and guest mode ([V1.5](../V1.5.md)); customisable Home ([V1.4](../V1.4.md)).

**Specification.** [NAVIGATION.md](../../../product/NAVIGATION.md) (structure and Back); the settings' defaults are acceptance criteria in [CLAUDE.md](../../../../CLAUDE.md) and do not change.

**Exit.** The new structure is written into NAVIGATION.md; every nested path's Back is covered by a UI test (section G); walked on a phone, a tablet, the desktop and a television layout.

**Phase One result (2026-12-04).** Done in `39a0835` and `e727140`. Settings holds the device's settings and About; the open profile's name, PIN and watch history are on its Profile page with switching and logging out; the duplicates (Settings' Switch profile and Log out, the open profile's own Manage menu) are gone. On a phone, Downloads, Sources and Settings opened from Profile are stacked above it, and Back returns to Profile with its scroll position and focused link. NAVIGATION.md, sections 1 to 3, and WATCH_STATE.md describe it. Tests: `UtilityNavigationTest` (8; touch, pointer, keyboard, controller, a sidebar, a television), with the existing profile and focus suites updated. The layouts were walked in the Compose harness at phone, desk and television sizes; a device walk is section F's.

## B. Player UX

**Today (read from the code, 2026-12-04).**
- The player's lists are Episodes, Chapters, Audio, Subtitles, Info and Speed (`PlayerMenu` in `ui/.../state/PlaybackSession.kt`). `PlayerControls.kt` chooses which appear inline: on a phone only some lists are buttons, the rest are tabs behind one list; Info is never a button and is reached from the tabs of any list.
- **Info** lists the playback report (the plan, delivery, tracks) to every user.
- **Episodes** lists only the neighbours: the previous and the next episode (`neighbours()`), with Previous and Next also as bar buttons.
- **Chapter-based skipping** exists: chapters named as intro, recap or credits become "Skip intro", "Skip recap" and "Skip credits" (`SkipSegment` in `core/.../playback/PlayerExtras.kt`, tested by `SkipSegmentsTest`). Nothing detects an intro without a chapter.

**Work.**
1. **Phone options menu:** review the information architecture of the inline buttons and the tabbed lists; fewer, clearer entries.
2. **Info** (the product decision, the developer, 2026-12-04): the technical Info list is not an ordinary item of the player's lists or tabs. It stays reachable through a deliberate advanced shortcut or secondary route that **needs no setting to be turned on**. The support report already carries the most recent playback's report (`SupportReport.playback`) and may link to it, but must not be the only way in. Ordinary controls and menus stay focused on watching. The playback report itself, and what it explains, is unchanged ([PLAYBACK.md](../../../product/PLAYBACK.md)).
   - **The exact route is an open implementation detail of this section**, settled by a prototype and its UI tests, not before. It must work with every input, including a remote, which has only the D-pad, OK, Back and Menu ([INPUT_MODEL.md](../../../product/INPUT_MODEL.md), "Controller mapping" and "Television remote").
   - **Candidates consistent with the input model:** (1) holding the input that opens the player's lists (Y or Menu on a controller, the remote's Menu, `O` on a keyboard, a long press of the options button by touch), on the pattern B already uses for "hold to close player" (an action on release, a ring that fills while held, B-052); (2) a secondary entry at the end of the lists, behind one further step ("More", then "Playback details"), so that it is never among the first choices. A new single key or gesture with no precedent is not proposed.
3. **Episode browser:** a scrollable list of the season's episodes (and a way to change season) with the current one marked, instead of Previous/Next only. Next-episode and autoplay behaviour stay as [WATCH_STATE.md](../../../product/WATCH_STATE.md) specifies.
4. **Tablets:** video settings must be discoverable. Today the subtitles button opens a sheet that also holds episodes, speed and info; review that grouping and its labelling.
5. **Phone speed selector:** redesign it to use the screen's space (a compact choice, not a long list).
6. **All video settings and menus** reviewed per form factor (phone portrait and landscape, tablet, desktop, television), by every input.
7. **Chapter skips:** audit when the button appears and how long it stays, its focus and remote behaviour, chapter names it misses, and the end-of-episode interplay with credits and next episode. Automatic intro detection is **not** part of this ([CANDIDATES.md](../../research/CANDIDATES.md)).

**Out of scope.** New playback capabilities ([V1.2](../V1.2.md)); subtitle styling; picture controls.

**Specification.** [PLAYBACK.md](../../../product/PLAYBACK.md) (the player, sections on chrome and lists), [history/milestones/M10-PLAYER-SPEC.md](../../../history/milestones/M10-PLAYER-SPEC.md) (the chrome model, as cited by the code), [INPUT_MODEL.md](../../../product/INPUT_MODEL.md) (buttons and hints). The documents change with the code.

**Exit.** The new menu structure documented; the episode browser and speed selector built and tested; Info absent from the ordinary lists and reachable by the chosen advanced route with every input; walked on phone, tablet, desktop and television.

**Phase One result (2026-12-04).** Done in `9c20b15`; specified in [PLAYBACK.md, section 19](../../../product/PLAYBACK.md#19-the-players-lists-rc-1-part-2-b) and INPUT_MODEL.md. The route to the playback details is candidate (2): **Advanced**, the last tab, whose one row opens "Playback details"; candidate (1), a hold, was not taken because remotes without a Menu key would have no route. The episode browser lists the playing season with the current episode marked and changes season; the phone's bar is Next, Episodes, Subtitles, More and Fullscreen; tabs are grouped; speed by touch is a grid. The chapter-skip audit found two defects, fixed: [B-132](../../../BETA-BUG-TRACKER.md#b-132) (a controller on a desk could not take the offer) and [B-133](../../../BETA-BUG-TRACKER.md#b-133) (common names missed). Tests: `PlayerMenusTest` (7: pointer, keyboard, controller, remote, touch, phone upright and sideways, tablet), `PlaybackSessionTest`, `PlayerControlsTest`, `SkipSegmentsTest`; the existing player suites pass. Walked in the harness at phone, tablet, desk and television sizes; not on an emulator or device.

## C. Search keyboard, and the keyboard and PIN pad

Two pieces of work share this section and the keyboard's code, and are kept apart: **C1**, where the Search keyboard is placed; **C2**, the keyboard and PIN pad themselves, B2-013 and B2-014. Until 2026-12-04 the tracker deferred B2-013 and B2-014 here while this section described only C1; C2 corrects that.

### C1. Placement

**Today.** The Reflux keyboard is docked at the foot of the window, as console and television keyboards are. A dropdown under the field was considered and not taken: on Search it would cover the first results, and lower fields (sign-in) would leave it no room ([INPUT_MODEL.md](../../../product/INPUT_MODEL.md), "Text entry by input"; DECISIONS.md, 2026-11-24).

**Work.** Prototype the alternative (the keyboard directly below the search field) beside the current one and compare them on: how many results and suggestions stay visible; focus movement between field, keyboard and results; controller and remote navigation; typing speed; large text; phone, tablet, desktop and television windows; the sign-in and PIN fields. The comparison and its evidence are written down before anything changes.

**Decision.** Which placement, per form factor if they differ. The bottom-docked rationale stands until the comparison shows otherwise; nothing is replaced on preference alone. **The developer's decision: docked, 2026-12-07** ([DECISIONS.md](../../../decisions/DECISIONS.md#2026-12-07--rc-1-part-2-complete-od-4-b2-013-and-b2-014-resolved)).

**Exit.** The comparison recorded; the developer's decision in DECISIONS.md; INPUT_MODEL.md updated if the placement changes.

**Phase One result (2026-12-04).** The prototype is `KeyboardPlacement.BELOW_FIELD`, reachable only from tests; the product stays docked. The comparison, its measurements on 16 cases (Search on desk, tablet, phone upright and sideways, television, large text; sign-in's first and last field; the PIN gate) and the recommendation are in [PHASE-ONE-RESULT.md, section 5](PHASE-ONE-RESULT.md#5-c1-keyboard-placement). The recommendation is to keep the docked keyboard; the decision is left to the developer.

### C2. The keyboard and PIN pad (B2-013, B2-014)

**Work.** Measure the keyboard ([B2-013](../../../history/beta-3/PERSONAL-BUG-REGISTER.md#b2-013)) and the PIN pad ([B2-014](../../../history/beta-3/PERSONAL-BUG-REGISTER.md#b2-014)) against each requirement their entries record, on desk, tablet, phone and television layouts and by every input; fix the gaps that are objective; leave what only the developer can say (OD-4: what is incomplete, a reference picture, whether Done is the required Enter) as open questions. B-085 and B-086 are implementations, not acceptance. No other company's artwork is copied, and no real profile's PIN is used.

**Exit.** Each requirement measured with evidence; objective gaps fixed with tests; the open questions written down; neither issue marked accepted.

**Phase One result (2026-12-04).** One gap found and fixed: [B-134](../../../BETA-BUG-TRACKER.md#b-134) (on a television the PIN pad covered the gate's field and repeated it; at a desk it covered Forgot PIN). No objective gap in the keyboard itself. Both issues stay open by the developer's word; the measurements and OD-4's questions are in [PHASE-ONE-RESULT.md, section 6](PHASE-ONE-RESULT.md#6-b2-013-and-b2-014).

## D. Windows installer

**Today.** An Inno Setup installer since Beta 3: per user, no administrator, update in place, downgrade refused, uninstall keeps the library ([RELEASE.md](../../../release/RELEASE.md#the-windows-installer)). Tested at Beta 3: fresh install, update, downgrade, cancel and kill midway, a locked file, a running Reflux, refused folders, uninstall ([PHASE-4-REPORT.md](../../../history/beta-3/PHASE-4-REPORT.md)); the compiler is pinned and self-tested (`tools/release/test_inno_setup.py`). The developer accepted the installer on 2026-12-02.

**Work.** A lifecycle and quality audit: install, upgrade from Beta 3, repair by reinstall, uninstall, silent switches and exit codes, scaling at 150–200 %, accessibility and high contrast, what remains after uninstall, SmartScreen's presentation. Compare with what Beta 3 tested and what was explored then. Fix only shortcomings the audit substantiates.

**Out of scope.** A rewrite or a different installer technology without a demonstrated need; code signing (G-WIN is a separate decision).

**Result (2026-12-06, VM `Reflux-QA-Windows-11`; not physical).** Fresh install interactive and silent, Start-menu identity, one process, sound at the session level, profiles and PIN, a download from a loopback Jellyfin, pointer, maximise and full screen, 150 % and 200 %, high contrast, the running-application protection of Setup and the uninstaller, uninstall keeping the data and reinstall: pass ([VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-d-windows-qualification-in-the-vm-2026-12-06)). Shortcomings found and fixed: [B-026](../../../BETA-BUG-TRACKER.md#b-026) (a close sent to the launcher left two error boxes and blocked Setup), [B-150](../../../BETA-BUG-TRACKER.md#b-150) (the first window off the top of a small screen), [B-151](../../../BETA-BUG-TRACKER.md#b-151) (the uninstaller's wording). Open: [B-152](../../../BETA-BUG-TRACKER.md#b-152), low. **Version-dependent checks (2026-12-06 to 07, the same VM)**, with a local qualification build numbered `1.0.0-rc.1` (authorised for these checks only; not published, no tag, `gradle.properties` unchanged): the update from Beta 3 to it, keeping the library byte for byte, passes; the downgrade is refused silently (exit 7) and warned of interactively, Cancel changing nothing; the version collision behaves as designed ("already installed", Install again replaces the code, the data kept), and is the reason every release changes its version; B-151 verified in the packaged uninstaller ([VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-d-the-version-dependent-installer-checks-2026-12-06-to-07)). Found: [B-154](../../../BETA-BUG-TRACKER.md#b-154), low, open (the warning's default button is Install anyway). B-026's lifecycle check on the qualification build was not conclusive in the VM, which stalled for minutes at a time under the host's load; it passes 6 of 6 on the hosted runner (Release 47654056246). **Not run:** a physical Windows machine (Part 4). SmartScreen's presentation was not seen: the VM's installers are built locally and not downloaded. G-WIN's installer half: the evidence above supports treating it as satisfied.

**Exit.** The audit recorded in VERIFICATION.md with its environment; each substantiated shortcoming filed and fixed or dispositioned. The audit also confirms, or not, that the shipped installer's evidence meets G-WIN's installer half, which is provisionally treated as satisfied ([RC 1, G-WIN](README.md#g-win)).

## E. Linux installer (Ubuntu `.deb`)

**What exists (read from the build, 2026-12-02).**
- `desktop/app/build.gradle.kts`: Compose Multiplatform's `nativeDistributions` builds a jpackage application image with its own Eclipse Temurin 21 runtime; `linux { packageName = "reflux"; iconFile = reflux.png }`. No installer format is enabled; `packageDesktopArchive` tars the image into `reflux-<version>-linux-x64.tar.gz`.
- The release workflow's "Linux archive" job builds it on `ubuntu-24.04`, writes `SHA256SUMS`, and attests it.
- **libmpv is not bundled:** Reflux loads the distribution's `libmpv2` through JNA and says what to install when it is missing (`LinuxPlaybackSetup`).
- **Identity:** the X11 window class `reflux` (`LinuxWindowClass.kt`); a desktop entry `reflux.desktop` with `StartupWMClass=reflux`, which docks need to match the window to its icon (B2-011, CACHY-001).
- **Self-registration:** a packaged Reflux writes `~/.local/share/applications/reflux.desktop` at every start (`LinuxDesktopEntry.kt`, tested by `LinuxDesktopEntryTest`). The tarball also ships `bin/install-desktop-entry`.

**Format choice.** A `.deb` built by jpackage in the existing Linux job, beside the tarball, which stays supported. Flatpak, AppImage and Snap were compared in the 2026-12-02 proposal (Git history of this folder) and not chosen for RC 1: Flatpak is V1.3's evaluation; AppImage is not an installation; Snap adds a store and confinement with no advantage on Ubuntu. This section does not grow into a Flatpak project.

**Requirements.**
1. **Identity:** package `reflux`, version from `reflux.linuxVersion` in Debian syntax (`0.9.0~rc.1`, so that 1.0.0 sorts above it; since the developer's decision of 2026-12-09 the candidate is `1.0.0-rc.1`, so `1.0.0~rc.1`); maintainer `RSX Develops`, section `video`, GPL-3.0-or-later, the description.
2. **Desktop entry:** jpackage's generated entry lacks `StartupWMClass`, so it is replaced through the resource directory with the same contents `install-desktop-entry` writes (`Name=Reflux`, `StartupWMClass=reflux`, categories, keywords, `Exec=/opt/reflux/bin/Reflux`); the icon at hicolor sizes, so the dock and App Center show Reflux's icon.
3. **No duplicate per-user entry:** `LinuxDesktopEntry` must not write `~/.local/share/applications/reflux.desktop` when Reflux runs from the package (it would shadow the system entry and survive `apt remove` as a broken launcher). The smallest change: skip self-registration when the launcher is not in a user-writable folder, or when a package marker is present. Product code.
4. **libmpv:** `Depends: libmpv2`, through a custom `control` template in jpackage's resource directory (jpackage derives dependencies only from the bundled runtime; **to be confirmed**). **Supported Ubuntu versions (decided, 2026-12-04; [RC 1](README.md#supported-ubuntu-versions)):** 26.04 LTS is the initial target, supported only once the `.deb` passes the checks below there; 24.04 LTS is not supported initially and is added only after a desktop session there plays through the current renderer on its libmpv 0.37; 22.04 has no `libmpv2`, gets no `.deb`, and keeps the tarball's documented path.
5. **Clean install and removal:** nothing written outside `/opt/reflux`, `/usr/share/applications`, the icon theme and the package database; `apt remove` and `purge` leave the user's data folder (as the Windows uninstaller does); menu caches refreshed by the maintainer scripts.
6. **Upgrade:** a newer `.deb` replaces the old one in place and keeps the data folder; the tarball-to-package path is documented.
7. **Release chain:** the `.deb` is a new release asset (`SHA256SUMS`, `manifest.json`, provenance, `release.py verify`); the download page offers it for Ubuntu, the tarball for other distributions; unsigned, with integrity from checksum and attestation. **Changes to `release.yml` and `release.py` are workflow and release configuration: each needs the developer's approval.**
8. **Package integrity:** `dpkg-deb` and `lintian` read without errors that matter; file list and permissions checked.
9. **Verification:** containers (Ubuntu 26.04, the target; Ubuntu 24.04 and Debian 12 as compatibility checks only, which do not make them supported: install, start, remove, purge, upgrade over the previous `.deb`); the Ubuntu VM (menu, dock icon and name, launch, uninstall); **the developer's Ubuntu laptop** (the physical check the tarball never had).

**Decided.** Ubuntu 26.04 first, as above; **no `.rpm` in RC 1** ([RC 1](README.md#rpm)): other distributions keep the tarball.

**Exit.** RC 1's exit criterion 5 ([README.md](README.md#exit-criteria)).

**Phase Two result (2026-12-05).** Implemented as above ([RELEASE.md, "The Ubuntu package"](../../../release/RELEASE.md)); `Depends: libmpv2` is added beside the runtime's own derived dependencies, whose t64 names keep Debian 12 out. Containers: Ubuntu 26.04 and 24.04 pass the install test. The Ubuntu QA VM (a VM, not physical) installed it with apt, launched it from its menu entry with the archive's entry removed, played through `linux-mpv-gl-integrated` to the end, and removed and purged it with the data kept ([VERIFICATION.md](../../../verification/VERIFICATION.md#phase-two-continued-2026-12-05)): **Verified (Linux VM)**. **The physical laptop check is outstanding**, so 26.04 is not yet supported.

## F. Full UI and UX qualification

**Work.** Walk every screen and important state on each form factor: Home, Movies, Shows, Search, Details (film, show, season, episode), Quick View, Identify, Downloads and the offline sheet, Sources and a source's own library, Profiles and the PIN pad, Settings, About, the player (full, mini-player, picture-in-picture), first run. For each: loading, empty, error, offline source, confirmation, modal and long-text states. Layouts: phone portrait and landscape, tablet (rail and sidebar widths), desktop window sizes, television. Inputs where they apply: touch, mouse, keyboard, controller, remote.

Look for small inconsistencies, broken layouts, focus problems, navigation and Back issues, spacing, truncation, and controls that mislead. Each finding is filed with its reproduction, environment and evidence (a capture of Reflux's own window only, per the testing rules).

**Environments.** Physical where the developer's devices are available; emulators and the VM otherwise, recorded as such. Automated tests do not replace this walk.

**Exit.** Every screen walked on every form factor and recorded; every finding filed and dispositioned.

## G. Automated UI testing

**Today.** About 60 Compose UI test classes in `ui/src/jvmTest` (focus, navigation, layout per form factor, the keyboard, the player's chrome, profiles, sidebar collapse, accessibility, interaction contract); desktop window tests (`-Preflux.windowTests=true`); on-device walks in `android/app/src/androidTest` run with `am instrument` against the debug build. CI runs the UI tests in shards.

**Work.**
1. Map existing coverage per screen and state before adding anything.
2. Add tests where the map shows gaps: each screen renders in each form factor; nested navigation and Back (section A); focus entry and return; input by touch, pointer, keyboard, controller and remote; responsive layouts at the form factors' boundaries; loading, empty and error states; the new player menus and episode browser (section B).
3. Tests assert what a user sees or can do (semantics, focus, visible text, navigation results), not implementation details.
4. Deterministic and within the existing CI architecture and shards; known intermittents are not weakened.

**Distinction.** Automated coverage is recorded separately from physical qualification; neither stands in for the other.

**Exit.** The coverage map written; the gaps it lists covered or dispositioned; CI green.

**Phase One result (2026-12-04).** The initial coverage map, for the screens and interactions A, B and C touched, is [PHASE-ONE-RESULT.md, section 8](PHASE-ONE-RESULT.md#8-initial-ui-coverage-map), with the tests Phase One added. The application-wide map and its gaps are Phase Two's.

## H to R. Added by the Phase Two mandate (2026-12-05)

Hover, focus and controller collisions (H), controller audits (I), subtitle appearance (J), Home's hero suggestions (K) and rows (L), Downloads (M), the player's control layout (N), the interface size (O), the desktop heart, the minimized sidebar and Steam shortcuts (P), the keyboard's look (Q), and IntroSkipper (R). A later addition to the mandate: a tester's report of playback slowing and the sound running ahead, investigated Linux first and across platforms ([B-139](../../../BETA-BUG-TRACKER.md#b-139), [PLAYBACK-SYNC-INVESTIGATION.md](PLAYBACK-SYNC-INVESTIGATION.md)). What was done and what is outstanding: [PHASE-TWO-RESULT.md](PHASE-TWO-RESULT.md); the decisions: [DECISIONS.md, 2026-12-05](../../../decisions/DECISIONS.md).

## Dependencies

Part 1's blocker list; the developer's devices for section F's physical walks and section E's laptop check; approval of workflow and release-tool changes for section E.

## Open decisions

C1 and OD-4 were decided on 2026-12-07. Open: adding Ubuntu 24.04 once its desktop check passes (section E); any finding the walk raises that changes a documented decision. Info's route (section B) was an implementation detail and is settled: Advanced, then Playback details.

## Related documents

[README.md](README.md) (RC 1) · [PART-1.md](PART-1.md) · [NAVIGATION.md](../../../product/NAVIGATION.md) · [PLAYBACK.md](../../../product/PLAYBACK.md) · [INPUT_MODEL.md](../../../product/INPUT_MODEL.md) · [DESIGN.md](../../../product/DESIGN.md) · [RELEASE.md](../../../release/RELEASE.md) · [LINUX-PLAYBACK-ACCEPTANCE.md](../../../verification/LINUX-PLAYBACK-ACCEPTANCE.md)

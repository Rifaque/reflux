# Issue and finding register

Every open issue that touches 1.0 and everything this stage found. The [tracker](../../../BETA-BUG-TRACKER.md) owns the state of every `B-` and `F-` issue; its IDs are kept and its states are repeated here only to show where the work goes. The findings of this stage have IDs of their own (`S1-`), because most come from reading code and are **observations, not confirmed bugs**. One becomes a tracker issue when it has been reproduced or when the developer takes it in. On 2026-12-13 that happened to the ones in the tracker's section ["Beta 4 planning findings"](../../../BETA-BUG-TRACKER.md#beta-4-planning-findings-2026-12-13), B-175 to B-192.

## Open issues carried into the programme

| Issue | State in the tracker | Where it goes |
| --- | --- | --- |
| [B-027](../../../BETA-BUG-TRACKER.md#b-027-separate-jellyfin-libraries-and-aggregate-views) Jellyfin libraries | Not built | LIB-01, LIB-02, SRC-01 to SRC-04 |
| [B-038](../../../BETA-BUG-TRACKER.md#b-038-movies-and-shows-sortingfiltering) Sorting and filtering | Not built | LIB-03 to LIB-07, LIB-11 |
| [B-040](../../../BETA-BUG-TRACKER.md#b-040-home-recommendationsdiscovery-lack-variety) Home variety | Not built | HOME-01, HOME-02, HOME-05 |
| [B-006](../../../BETA-BUG-TRACKER.md#b-006-metadata-and-search-latency) Metadata latency | Investigating; local search fixed | QA-02; measured again with LIB-11 |
| [B-022](../../../BETA-BUG-TRACKER.md#b-022-windows-startup-slower-than-android) Windows start | Investigating; measured, no optimisation justified then | PERF-01, PERF-02 |
| B-044, B-074 Intermittent tests | Investigating | QA-02; never weakened to pass |
| [B-056](../../../BETA-BUG-TRACKER.md#b-056-the-screen-blanks-briefly-when-the-mini-player-is-closed-windows) Blank on closing the mini-player | Deferred: accepted as minor, 2026-11-20 | QA-03: looked at once more on Windows |
| B-061 Crash in the graphics library during a resize | Investigating; a known issue, not a blocker (2026-12-04) | PERF-03 works in the same path; its test has to include it |
| B-094 A Fire TV test that sometimes does not start playback | Open, unattributed | QA-03, Fire TV |
| B-127, B-142 8BitDo layout | Fixed by tests; no physical check | LINUX-03 |
| B-137 Subtitles and controls | Fixed by rendered tests; no device walk | SUB-04 |
| B-139 Playback slows and sound runs ahead | Open, not reproduced; its effect on a release is unknown | QA-03; the release gate needs a disposition |
| B-152 Window smaller than the minimum above 100 % scale | Open | PERF-03 |
| B-161 Dropped frames on a 4K screen, Linux | Not reproduced in its exact condition; cause unknown | QA-03 |
| B-164 60 fps film on a 59.95 Hz display | Not reproduced beyond the expected minimum | QA-03: recorded as a limit |
| B-165 Broken sound in the CachyOS VM | Not reproduced on physical hardware | QA-03 |
| B-169 Phone: search with the mini-player open | Not started (found on an emulator) | UX-15, and phase 2's walk of the phone |
| B-174 Keyring unlocked after the start | Open | LINUX-01 |
| F-003, F-005 Video haptics, controller remapping | Deferred; candidates | Outside 1.0 |
| F-004 Statistics | Groundwork, off | Outside 1.0; criterion 10 keeps it off |
| G-WIN | Open decision | WIN-02, [D-41](DECISIONS.md#pending-decisions) |

## Reported by the developer on 2026-12-13

| ID | Observation | What is known | State | Record |
| --- | --- | --- | --- | --- |
| S1-01 (B-192) | Arrow keys did not control playback, once, with a game running and Reflux on a second screen | If a key's release goes to another window, Reflux takes the next press for a repeat. A temporary test of the unchanged classes showed the two results: no seek at all, or a jump of minutes ([section C.3](PERFORMANCE-AND-INPUT-RESEARCH.md#c3-existing-tests-r)). It mends itself at that press's release | **The report is not reproduced.** The mechanism is demonstrated; that the window switch causes it is not | WIN-01 |
| S1-02 | Cold start 7 to 10 s, warm 2 to 3 s | Recorded cold starts on the development machine are 5.0 to 5.2 s with an empty library | Not reproduced; unmeasured with a real library after a reboot | PERF-01 |
| S1-03 | Resizing the window is not smooth | Never measured | Unmeasured | PERF-03 |
| S1-04 | The sidebar's icons move to the middle before it shrinks | Confirmed in code: the row is centred as soon as the state changes (`RefluxApp.kt:1417`) | Confirmed by reading | UX-01 |
| S1-05 | An 8BitDo controller misbehaves on Linux | The known faults are fixed by tests; whether this is another one is unknown until a controller is used | Needs the controller | LINUX-03 |

### On the Nothing Phone (2a) and the Xiaomi Pad 7, with Beta 3

Reported the same day. "Cause in code" means that a mechanism that explains the report was read in the code; none was reproduced on a device in this stage.

| ID | Observation | What is known | State | Record |
| --- | --- | --- | --- | --- |
| S1-25 | Home looks disconnected for a while after the start; worse on the tablet | Sign-ins and the database are opened on the main thread before the first frame, sources are read one after another. A first check that fails before the network is ready is a hypothesis. Nothing specific to the tablet was found | Observed by the developer; not reproduced; unmeasured | PERF-04, PERF-05 (B-175) |
| S1-26 | Two loading signs at once | A pull draws one, the activity message another (`PullToRefresh.kt:105`, `RefluxApp.kt:1577`) | Confirmed by reading | UX-23 (B-176) |
| S1-27 | Home shows the logo and loads again on every return | The page's model starts empty for each new composition (`AppState.kt:2145`) | Cause in code | HOME-07 (B-177) |
| S1-28 | Recently Added is in alphabetical order for Jellyfin | All works of a scan share one time; equal times are ordered by title | Confirmed by reading (S1-07 has the cause) | HOME-02, LIB-11 (B-178) |
| S1-29 | Suggestions in Search took about a minute | Up to eight searches of the whole library, begun again at each change | Cause in code; the time is unmeasured | SEARCH-01 (B-179) |
| S1-30 | The search heading and field scroll away | The field is an item of the list | Confirmed by reading | SEARCH-03 (B-180) |
| S1-31 | Episodes are crowded on the phone | About 60 dp is left for the text at 360 dp | Confirmed by arithmetic, not on the device | DETAIL-04 (B-181) |
| S1-32 | Cast portraits are cut | A circle filled from the top | Confirmed by reading | DETAIL-03 (B-182) |
| S1-33 | Changing the season is awkward | A scrolling row of tabs without counts or memory | Interface improvement | DETAIL-05 (B-183) |
| S1-34 | Every change of page is a similar fade | Different movements exist but are close to each other | Interface improvement | UX-24 (B-184) |
| S1-35 | A pale gradient on Downloads, Settings and Profiles | `AmbientBackdrop`, made for empty pages | Confirmed by reading; it goes (D-51, 2026-12-13) | UX-28 (B-185) |
| S1-36 | The status bar is seen over Reflux | Intended edge-to-edge drawing | Design question, D-53 | UX-27 |

## Found in this stage

| ID | Finding | Evidence | Confidence | Record |
| --- | --- | --- | --- | --- |
| S1-06 | A download that failed has a grey mark on Details; DESIGN.md says red | `DetailsScreen.kt:640`, DESIGN.md | Confirmed by reading | DOWN-02, [D-25](DECISIONS.md#pending-decisions) |
| S1-07 | "Date added" is the time of Reflux's scan, so Recently Added means little after a first scan | `PlanApplier.kt:51` | Confirmed by reading | LIB-11, HOME-02 |
| S1-08 | Search by genre does not know genres that only a server supplied | `metadataFacts` reads one table | High | LIB-11 |
| S1-09 | A fully watched show has no mark on its card | `MediaCard.watched`; shows have no state of their own | High; a test settles it | LIB-11, UX-02 |
| S1-10 | An item in two Jellyfin libraries is kept in the first only | `JellyfinSource.catalog` | Confirmed by reading (B-027) | LIB-01 |
| S1-11 (B-190) | No backup is made before the library's format changes | No such code in `library`, `desktop`, `android` | Confirmed by search | UPD-09 |
| S1-12 (B-191) | Reflux says that the desktop never outputs HDR; the bundled mpv may do so by itself | `ENGINE_OUTPUTS_HDR = false`; mpv's `target-colorspace-hint` default | Medium; needs an HDR display | PLAY-03, PLAY-14 |
| S1-13 | libmpv is loaded on the main thread before the first window | `MpvProbe.createOrNull()` in the start path | Confirmed by reading; its cost is unmeasured | PERF-01 |
| S1-14 | A subtitle delay cannot be set | No such control found | High | SUB-03 |
| S1-15 | Chapters can be chosen but not stepped through; a second video track cannot be chosen | `PlayerMenu` | Confirmed by reading | PLAY-10, PLAY-12 |
| S1-16 | Copies from shared sources are visible to every profile, copies from accounts are not | `visibleDownloads` | Confirmed by reading | PROF-03 |
| S1-17 | Whether an idle profile is locked again: it is not | No such rule in `PinPolicy` or the shells | High | PROF-07 |
| S1-18 | Movies, Shows and a source's library are empty without offering a next step | The audit's table of empty states | Confirmed by reading | UX-19 |
| S1-19 | Two separate rules decide on reduced motion | [APPLICATION-UX-AUDIT.md](APPLICATION-UX-AUDIT.md), section 2 | Confirmed by reading | UX-14 |
| S1-20 | An application that targets Android 17 needs a permission before it reaches a home server | Android's documentation; `targetSdk = 36` today | High | SRC-10 |
| S1-21 | No library written by the published Beta 3 is kept for tests | [TEST-STRATEGY.md](../stage-3/TEST-STRATEGY.md) | Confirmed by search | QA-01 |
| S1-22 | CI's longest jobs are close to their time limit | TEST-STRATEGY.md, section 5 | High | QA-02 |
| S1-23 | The website's public roadmap still shows 1.1 to 1.5 as later releases | `website/src/roadmap.js` | Confirmed; left as it is, being website source | WEB-14 |
| S1-37 | Smart Downloads downloads nothing by itself; no rule for mobile data, battery or a limit | [SMART-FEATURES-AUDIT.md](SMART-FEATURES-AUDIT.md) | Confirmed by search | DOWN-08 to DOWN-10 (B-186) |
| S1-38 | A start without any network has no test; a copy is not compared with its changed origin | The same | Confirmed by search | DOWN-11, DOWN-12 (B-187) |
| S1-39 | Search has no tolerance for mistakes, no bare surnames and no alternative titles | The same | Confirmed by reading | SEARCH-04 (B-188) |
| S1-40 | A refresh that reaches no source ends without a word | `AppState.refresh` drops the pipeline's reports | Confirmed by reading | PERF-05 (B-189) |
| S1-41 | `Home.kt` says that rows do not repeat works; nothing ensures it | `Home.kt:89` | Confirmed by reading | HOME-01 |
| S1-42 | A library that its server removed shows the whole source in its place | `SourceLibraryScreen.kt:68` | Confirmed by reading | SRC-12 |
| S1-43 | Non-episodes are always films; files left out are counted but not shown | `MediaPathParser`, `ScanReport` | Confirmed by reading | LIB-12 |
| S1-44 | The release workflow builds no candidate from `beta-4`, and the source declares the candidate's version | `release.yml:241`, `gradle.properties` | Confirmed by reading | UPD-12 |
| S1-24 | A comment in `SingleInstance.kt` uses wording the project no longer uses | The file | Confirmed; source, left as it is | Whoever changes the file next |

Documents that contradicted each other or the code are listed, with what was corrected, in [REPOSITORY-BASELINE.md](REPOSITORY-BASELINE.md#contradictions-found-at-the-start) and in the research documents.

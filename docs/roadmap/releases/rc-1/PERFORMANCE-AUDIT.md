# RC 1 performance audit: screen entry on a large library

How long each of Reflux's screens takes to open on a large library, which one is slowest, why, and what changed (2026-12-05, `rc-1`). It found and fixed two issues: [B-141](../../../BETA-BUG-TRACKER.md#b-141) (a long show's page) and [B-143](../../../BETA-BUG-TRACKER.md#b-143) (Home). Home's [B-138](../../../BETA-BUG-TRACKER.md#b-138) is kept below as the earlier example of the same kind of problem.

## Method

- **The library:** B-006's large fixture, the same one `SearchPerformanceTest` scans: 1,000 films and 200 shows of 50 episodes, 11,000 files with ordinary release names, in a real Reflux library (SQLite), scanned and identified by the real pipeline. Online metadata is off, so no network is involved.
- **The screens:** the real interface (`RefluxApp`) in the JVM UI harness at 1440 × 900 (a desktop layout), rendered offscreen in software, with a stand-in player engine.
- **The measure:** wall time from asking for a screen (the navigation call, or setting the search query, or Play) until its content is in the semantics tree. Each case starts from Home (Home's own case starts from Settings). "Cold" is the first time in the run. "Warm" is the median of three more, each after going back to where the case starts.
- **The test:** `ScreenEntryPerformanceTest`, only with `-Preflux.perf=true` (`./gradlew :ui:jvmTest --tests dev.reflux.ui.ScreenEntryPerformanceTest -Preflux.perf=true`). It writes `ui/build/perf/screens.txt`. It also times the model reads of the slowest pages, the median of 7, apart from drawing.
- **The machine:** the Windows 11 development machine (physical), the only one used. Its load was not controlled: how long the library took to scan varied from 13 to 23 s between runs, and every screen with it. So screens are compared with each other within one run, and before and after **in pairs**: two runs one after the other, the second with only the fixes taken out, both with the library scanned in about 14 s.

**What the numbers are.** They include the harness's own cost: drawing in software, waiting for the interface to be idle, and the page transition. Settings, a page with nothing to read, takes 0.4 to 0.5 s here, and that is about the floor. They compare screens and builds; they are not a device's frame times. Startup (B-022) is not measured here.

## Results

Milliseconds, cold / warm. **Before** is the code without the two fixes (`0de03db`'s library code), **after** is with them; the two runs were made one after the other (library scanned in 14.6 s and 13.3 s). One cold figure is a single measurement and varies most between runs (Quick View's cold figure ranged from 216 to 951 ms over seven runs); the warm figure is a median of three.

| Screen | Before | After |
| --- | --- | --- |
| Home (from Settings) | 807 / 708 | **554 / 507** |
| Movies | 598 / 339 | 623 / 349 |
| Shows | 242 / 298 | 292 / 282 |
| Search, opened | 513 / 263 | 692 / 324 |
| Search, results for "Crimson" | 400 / 174 | 429 / 165 |
| Quick View, a film | 260 / 712 | 951 / 710 |
| Details, a film | 906 / 459 | 906 / 729 |
| Details, a 50-episode show | 832 / 767 | **633 / 545** |
| Sources | 289 / 261 | 478 / 283 |
| Settings | 299 / 286 | 297 / 289 |
| Profiles | 383 / 315 | 517 / 307 |
| Player, a film (Play until the controls are there) | 1,082 / 745 | 1,091 / 757 |

The model reads, apart from drawing (median of 7, same runs):

| Read | Before | After |
| --- | --- | --- |
| Home's model (`homeModel`) | 515 ms | **347 ms** |
| A 50-episode show's page (`detailsModel`) | 580 ms | **222 ms** |
| Whether to offer Identify for it (`identificationStatus`) | 359 ms | **12 ms** |
| A film's page (`detailsModel`) | 73 ms | 66 ms |

Only Home and the show page changed beyond the runs' own variation, and both changed in their reads. The other differences are within what the same screen measured across runs (for example Sources' cold figure 289 to 499 ms, Details of a film's warm figure 432 to 729 ms).

**Under load.** The first measurement, before any fix and on a busier machine, found the show page the slowest by far: 1,446 / 1,501 ms, against Settings' 482 / 457. Two runs with only B-141's fix gave 671 / 610 and 653 / 665, and a third run with that fix reverted gave 1,408 / 1,532 again.

## The slowest screen, before: a long show's page

Before the fixes, a 50-episode show's page was the slowest screen to open, cold and warm: about 1.45 s and 1.5 s on the first run, against 0.46 s for Settings. So about one second was its own. Its model build, broken down (medians of 7 in one process, before and after one after the other):

| Read (50-episode show, 11,000-file library) | Before | After |
| --- | --- | --- |
| The page's whole model (`detailsModel`) | 592 ms | 287 ms |
| Whether to offer Identify (`identificationStatus`) | 300 ms | 15 ms |
| Its seasons and episodes (`showDetail`) | 58 ms | 62 ms |
| Its cast, its episodes' version counts | 4 ms, 4 ms | 7 ms, 5 ms |

**The cause** ([B-141](../../../BETA-BUG-TRACKER.md#b-141)). To know whether the show was identified with low confidence or by the user, `identificationStatus` read each episode's versions one at a time, with their tracks and subtitles, and kept only each file's location and confidence. That is 50 full reads for two fields of each.

**The fix.** One query for the work: `identifiedFilesOfShow` for a show, `identifiedFilesOfItem` for a film. They return the same files of the unified library, in the same order, with those two fields only. The film page also asks this, so it gains too, by less. The page shows the same thing; the tests that cover Identify's states (`IdentifyTest`, including a show's corrected state, added) and the 298 `library` tests pass.

## Home ([B-143](../../../BETA-BUG-TRACKER.md#b-143))

With the show page fixed, Home was the next: about 1.0 to 1.2 s on the busier runs, with or without B-141's fix, and its model read alone 967 ms on one of them. Broken down in one process: Home's feed (`home`) 561 ms, of which the "Stunning in 4K HDR" row's smart search was 318 ms. Every film (45 ms) and show (144 ms) list was read twice: once by Home and again by the smart search. In a library with metadata, Home asks four more smart searches (its genre rows), each of which read both lists again too.

**The fix.** Home hands the lists it has already read to its smart searches (an internal `smartSearch` that takes them; the public one reads them as before). The rows are the same. Home's feed fell to 353 ms and its model from 652 to 433 ms in that process; paired, 515 to 347 ms, and the screen from 807 / 708 to 554 / 507 ms.

## The slowest screen, after

**The player** is now the slowest to open: about 1.08 s from Play until the controls are there cold, 0.75 s warm, the same before and after (1,082 / 745 and 1,091 / 757). Its time is not a library read: the stand-in engine starts, the session is set up and the full player's chrome is laid out over the page. It was not traced further in this pass, and nothing was changed for it. Next in line are Quick View and a film's page, whose cold figures vary most between runs.

Home, the show page and the film page each read their model in under 350 ms after the fixes on this library, with Settings, at 0.3 s, as the harness's floor.

## The earlier example: Home's hero (B-138)

Phase Two's hero carousel slowed focus's return to Home: `HomeEntryMatrixTest` went from 15 frames before focus entered Home to 24 or 25. The first explanation, the dots and the turning, was noise. Counting frames instead of wall time found the real cause: every suggestion's overview was read with a second lookup, about 17 ms each, nine of them, on every read of Home. Taking the overview from the entry already in hand brought it back to 16 frames. The test's budget was not changed. As here, the cost was a read repeated per item, done before the page could be used.

## Not covered

- **Devices.** No phone, tablet, television or Fire TV was attached: Android's screens were not timed on hardware. B2-010's Quick View timing on the Pad 7 and the Fire TV (physical) is the latest device measurement.
- **Online metadata and artwork** (B-006's remaining part): this audit runs without a provider.
- **Startup** (B-022): measured with a breakdown in Phase 3; not repeated here.
- **Recomposition counts, memory over time, and frame times while scrolling:** not measured in this pass. The harness counts wall time and frames, not recompositions. Memory and render time in the player were measured flat over 30 minutes for B-139 (PLAYBACK-SYNC-INVESTIGATION.md, section 7).

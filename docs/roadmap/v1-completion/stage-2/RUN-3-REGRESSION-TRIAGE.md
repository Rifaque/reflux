# Run 3: triage of the full regression of `1e6d39f9`

**Written 2026-12-16.** The full regression (`:ui:jvmTest`, `:library:jvmTest`, `:desktop:app:test`, all with `--rerun`; 19:20 to 20:42, Windows development machine) gave these results:

- `:ui:jvmTest`: 1,056 tests, 12 failed, 3 skipped.
- `:library:jvmTest`: 470 tests, all passed, 1 skipped.
- `:desktop:app:test`: 226 tests, all passed, 44 skipped.

This document covers the 12 interface failures. Their fixes are recorded in [Resolution](#resolution-2026-12-17), at the end; what follows is the triage as it was done, with one cause corrected (failure 9).

## How it was investigated

- **Alone, three times:** each of the 9 failing classes was run by itself, one Gradle process at a time, on `1e6d39f9`.
- **Bisected:** the 9 classes together, in one Gradle process, at three commits:
  - `f5dac112`, the baseline before the five merges;
  - `1baceb78`, after glow and gridfocus;
  - `4ee0cb54`, after home12 and volume-ui2, before the sidebar.

  The bisect ran in a scratch worktree (`reflux-worktrees/base`).
- **Diagnostics:** extra output was added to tests in a second scratch worktree (`reflux-worktrees/triage`), never in the main one, and removed afterwards. Some runs saved screenshots.
- **Not touched:** the main worktree, the real Beta 3 library and the format-10 recovery files.

| | `f5dac112` | `1baceb78` | `4ee0cb54` | `1e6d39f9` |
| --- | --- | --- | --- | --- |
| Failing tests among the 12 | 0 | 0 | 1 (`PhonePagesTest`) | 12 |
| Merged by then | — | glow, gridfocus | home12, volume-ui2 | sidebar (`d0c3d1ce`), then tests and imports only |

**Every failure reproduces alone, 3 of 3 runs, with the same message each time.** None is intermittent.

Eleven of them start with the sidebar merge. Only some of them are caused by the sidebar's design:

- **Five fail because their expectations predate the column** (D-67).
- **One is a small new product defect** that came with the column.
- **Four (one test's four cases) and two others fail because of a timing change.** The column is much cheaper to draw than the glass panel, so the test harness lets far less real time pass between steps. That exposed:
  - one test that never really waited for Home (the four cases);
  - **two product races that are older than Run 3.**

## The 12 failures

### Group A: the sidebar and shared layout

**1–4. `HeroRendersTest`: `normal`, `someSourcesAway`, `everySourceAway`, `aLongTitleAndNoBackdrops`**

- **Assertion:** `HeroRendersTest.kt:35`, "the first row's title is not in view (null)", at SMALL_TABLET, LARGE_TABLET and DESKTOP.
- **Reproduction:**
  - Alone: 3 of 3 runs.
  - Bisect: passes at all three earlier commits.
- **Run 3 changes involved:** the sidebar merge; the test itself is unchanged.
- **Cause, confirmed:**
  - The test waits until "Details" (the hero's button) **or "Sources"** is on screen. On a tablet or a desktop, "Sources" is also a navigation label, so the wait ends before Home has read its library. That is the case at **both** `4ee0cb54` and HEAD: Details=[] and Sources=[the navigation's] at the moment the wait ends.
  - At `4ee0cb54` each step of the test's polling loop cost about 8 to 37 ms of real time while Home loaded (14 to 51 polls in 400 to 590 ms), because the glass panel was expensive to draw. That gave Home time to load during the test's idle wait and its 900 ms.
  - With the solid column a step costs about 1.2 to 2.5 ms (222 to 319 polls in the same time). The screenshot is now taken while Home still shows its loading mark (see the render `home-normal-desktop`).
  - Home itself is **not slower.** The hero appears 390 to 605 ms after the wait ends at both commits, 2 runs each. Once it has loaded, the first row is where it was: 417, 541 and 603 dp, identical at both commits.
- **Classification:** test defect (synchronisation), exposed by the sidebar's cheaper frames.
- **Fix:** wait for the hero's Details or the empty library's message, never a navigation label.
- **Verification:**
  - `HeroRendersTest` alone, 3 times;
  - look at the six sizes' renders.

**5. `ShellSurfaceTest.theShellInEveryWindowClassIsAsItsBaselineSays`**

- **Assertion:** `ShellSurfaceTest.kt:189`, "the shell's geometry changed".
- **Reproduction:**
  - Alone: 3 of 3 runs.
  - Bisect: passes before the sidebar.
- **Run 3 changes involved:** the sidebar (`RAIL_INSET`, `SIDEBAR_INSET`).
- **Cause, confirmed:** the regenerated baseline, written in the scratch worktree only, differs in exactly two ways:
  - On the tablet rail, the destinations start at x = 12 instead of 14.
  - On the sidebar (tablet on its side, every desktop window), they are 188 wide instead of 192 (216 − 2 × 14).

  The phone and the television are unchanged. This is the column's intended inset, which leaves room for the focus ring (AC-UX-30-6, `FocusRoomTest`).
- **Classification:** outdated expectation (a baseline that must be rewritten).
- **Fix:** write the baseline again (`REFLUX_WRITE_BASELINES=1`) and commit it, with the difference above recorded.
- **Verification:** the test alone; the difference reviewed.

**6. `SidebarCollapseTest.iconsStayOnOneLineWhileTheEdgePassesOverTheNames`**

- **Assertion:** `SidebarCollapseTest.kt:115`, "on the line at 40: [37, 37, 38]".
- **Reproduction:**
  - Alone: 3 of 3 runs.
  - Bisect: passes before the sidebar.
- **Run 3 changes involved:** the sidebar.
- **Cause, confirmed:** the test expects the icons centred at x = 38 to 42. That was the floating panel's line, set 8 dp in from the window. The column begins at x = 0, and AC-UX-30-6 puts the shrunk sidebar's icons on its centre line: 76 / 2 = 38. The measured 37 to 38 is that line.
- **Classification:** outdated expectation.
- **Fix:** expect the shrunk column's centre (38 ± 2), derived from `COLLAPSED_SIDEBAR_DP`.
- **Verification:**
  - The test alone, 3 times.
  - Its later assertions (no jump frame by frame; the page moving by exactly 140) have not run since the merge, because the first assertion stops it. They must pass too.

**7. `VisualSystemTest.capableLayoutsLetTheHeroRunUnderTheNavigationAndBasicKeepsItBeside`**

- **Assertion:** `VisualSystemTest.kt:100`, "the plain page (and the panel's shadow) beside the sidebar" fails, because the pixel at x = 3 is the column's surface colour.
- **Reproduction:**
  - Alone: 3 of 3 runs.
  - Bisect: passes before the sidebar.
- **Run 3 changes involved:** the sidebar.
- **Cause, confirmed:**
  - The test samples x = 3, "left of the sidebar's floating panel (its 8 dp margin)".
  - Its premise, that a capable desktop lets the hero run under the navigation, was replaced by D-67 and AC-UX-30-1 and -2: the column is opaque and nothing is drawn under it.
  - The PREMIUM half of the test still passes, but only by coincidence: the column's surface happens to differ from the page background.
- **Classification:** outdated expectation; the test's premise is obsolete.
- **Fix:** rewrite it to D-67:
  - on PREMIUM and BASIC alike, x = 3 is the column's opaque surface;
  - the hero's artwork begins at the column's right edge;
  - nothing of the page shows inside the column.
- **Verification:** the test alone; the saved renders looked at.

**8. `RailEntryTest.aRowsArrowsAreTheMousesAndFadeWhenTheControllerMoves`**

- **Assertion:** `RailEntryTest.kt:88`, "Timed out waiting for the mouse's arrow".
- **Reproduction:**
  - Alone: 3 of 3 runs.
  - Bisect: passes before the sidebar.
- **Run 3 changes involved:** the sidebar.
- **Cause, confirmed:**
  - The test hovers "the first scrolling node wider than tall, left of which is more than 200 px". At HEAD that node is **Home's own vertical list**, now beside the column (216 to 1440 × 0 to 900), not a row. Before, the list began at x = 0 under the floating panel, so the filter skipped it.
  - The pointer therefore rests in the middle of the page, not on a row, and no row's arrow appears. The scrolling nodes found were the page (216, 0, 1440, 900), a row (216, 638, 1440, 900) and the navigation (14, 52, 202, 900).
- **Classification:** outdated expectation: the test's selection of a row depends on the old geometry.
- **Fix:** choose the row itself, for example the scrolling node holding "Recently Added"'s cards, or one whose height is less than the window's.
- **Verification:** the test alone, 3 times. That the arrow appears on a row under a mouse is what the test then proves.

### Group B: Home

**9. `HomeRowsChosenUiTest.aCollectionIsAddedToHomeMovedFirstAndTakenOff`**

- **Assertion:** `HomeRowsChosenUiTest.kt:54`, "Timed out waiting for it moved up one place".
- **Reproduction:**
  - Alone: 3 of 3 runs.
  - Bisect: passes before the sidebar.
- **Run 3 changes involved:** the sidebar exposed it. The code at fault is from 2026-12-15 (`53d3871f`, RC 1 Part 2), older than Run 3.
- **Cause as first triaged (corrected below):**
  - The editor's Move up and Move down buttons compute the new order from the model shown on screen: `choices.moved(layout, key, -1)` in `HomeLayoutScreen.kt`. After each write the model is read again **asynchronously** (`AppState.setHome`, `attempt`, `invalidate`, `libraryState`).
  - A press that comes after the write but before the screen has reloaded computes from the old order, writes the order that is already stored, and is lost.
  - Measured at HEAD, comparing the screen and the library just before each click:
    - presses 1 to 9: the screen matched the library, and each moved the row;
    - press 10: the screen showed the row at 7, the library had it at 6, and nothing moved.
  - Before the sidebar, 0 of 15 presses were lost, in 2 instrumented runs.
  - At HEAD, 1 to 10 of 15 were lost per run. The clicks reach the button: its semantic click works, nothing overlaps it, and focus is on it.
  - The difference is how much real time passes between presses, as in failure 1.
- **Cause, corrected while fixing (2026-12-17):** computing each move from the stored order did not make the test pass, so the press itself was instrumented.
  - The second press reached the button: Press arrived over its centre.
  - Before the Release, the background read of the first change landed and moved the row 109 px up. The pointer was then outside the button (Exit, then Release at 129 px down in the button's own coordinates), and the toolkit rightly cancelled the press.
  - The stale order seen at a lost press was the same race seen from the other side: that read had not landed yet when the press began.
- **Classification:** **product defect**, a race that predates Run 3, made reliable by the cheaper frames. A viewer with a pointer or a finger who presses Move up or Move down again before the page has read the last change can lose the press, because the row leaves from under it mid-press. Each edit was also made on the order the page showed, so a keyboard's or remote's quick second press could repeat a stale order.
- **Fix, as made:**
  - Nothing on the page changes while a press is held; the order an earlier press made appears once it is let go.
  - Every change on the page is made on what is kept, one at a time (B-227).
- **Verification:**
  - the test alone, 3 times;
  - a new test of two presses with no wait between them;
  - `HomeEditorUiTest`, `HomeChoicesTest` and `HomeLayoutMigrationTest`.

**10. `PhonePagesTest.whatALongPressDoesIsDoneAnotherWayToo`**

- **Assertion:** `PhonePagesTest.kt:232`. The test expects the files `[Artwork.kt, Controls.kt, SearchScreen.kt]`; the list now also has `EpisodeCard.kt`.
- **Reproduction:**
  - Alone: 3 of 3 runs.
  - Bisect: passes at `1baceb78`, fails at `4ee0cb54`.
- **Run 3 changes involved:** home12 (`947133f6`, New Episodes cards).
- **Cause, confirmed:**
  - The test scans the source for long-press handlers. Home12's `EpisodeWideCard` passes `onContext = quickView(card)`, the same Quick View the poster cards use.
  - Its tap opens the work's Details (`Destination.Details(card.detailsId)`), where every Quick View action is. AC-UX-25-3 therefore still holds.
- **Classification:** outdated expectation.
- **Fix:** add `EpisodeCard.kt` to the expected set, with the reason in the comment.
- **Verification:** the test alone.

### Group C: other

**11. `DownloadsPagesUiTest.theQueueIsPausedResumedRetriedAndArrangedWithoutDragging`**

- **Error:** `IllegalArgumentException: Key "dff650bba8212f8b7" was already used`, thrown in the Downloads page's `LazyColumn`.
- **Reproduction:**
  - Alone: 3 of 3 runs, with the same key each time.
  - Bisect: passes before the sidebar.
- **Run 3 changes involved:** the sidebar exposed it, by timing. The code at fault (`OfflineModels.kt`, `downloadsModel`) was not changed in Run 3.
- **Cause, confirmed:**
  - `downloadsModel` reads the profile's downloads **twice**, outside a transaction:
    1. `all = visibleDownloads()` gives "Downloading", the running copies;
    2. `waitingDownloads()`, which calls `visibleDownloads()` again, gives "Waiting", the queued and paused copies.
  - The key belongs to the film that is downloading when the test presses "Pause all". Instrumented, its state was still DOWNLOADING just after the click, so the change to PAUSED came during the following reload.
  - When it changes between the two reads, the first read places it under Downloading and the second under Waiting. Both sections are keyed by the download's ID in one list, so Compose throws.
- **Classification:** **product defect**, older than Run 3, made reliable by the timing change. In the app the exception ends the process. It can happen whenever a copy changes state during the page's read, for example:
  - pausing while it downloads;
  - resuming;
  - a copy starting, or being retried.
- **Fix:** build "Waiting" from the same read: `inQueueOrder(all.filter { QUEUED or PAUSED })`. Also make each section's key unique as a guard, for example `"waiting-${id}"`, so that a state no read should produce can never end the app.
- **Verification:**
  - the test alone, 3 times;
  - a library-level test of `downloadsModel` with the state changed between reads, which is impossible once there is one read;
  - `DownloadsUiTest`, `DownloadsRendersTest`, `OfflineUiTest`, `DownloadsPagesUiTest`.

**12. `PageMotionTest.eachRelationHasItsOneMovement`**

- **Assertion:** `PageMotionTest.kt:411`. "Comes up from behind, without travelling" fails at 1440: the page moves −3.2 px across while it grows by 36.7.
- **Reproduction:**
  - Alone: 3 of 3 runs.
  - Bisect: passes before the sidebar.
- **Run 3 changes involved:** the sidebar. `pageTransition` itself is unchanged.
- **Cause, confirmed by measurement and arithmetic:**
  - The deeper transition scales the full-window container around the window's centre, x = 720.
  - Before, a page that opens on artwork filled the window under the floating panel, so its centre was the window's.
  - Now every page begins at the column, x = 216, so at 1440 its centre is at 828, 108 px off.
  - Growing in from about 0.97 (1,224 × 0.03 ≈ 36.7) moves its centre by 108 × 0.03 ≈ 3.2 px towards the middle, which is the drift measured. Its left edge also starts about 15 px clear of the column and slides to it.
- **Classification:** **product defect** introduced by the sidebar. It is a small visual one, but against AC-UX-24-1: a deeper page must scale in without travelling.
- **Fix:** scale the page about its own centre, not the window's. One way: apply the transition to the page's box beside the column, or set the transform origin to the page's centre.
- **Verification:**
  - `PageMotionTest` alone, 3 times;
  - a look at the first frames of a deeper transition at 1440 (the page's edge against the column's hairline).

## Summary

| # | Test | Classification | Caused by | Older than Run 3? | Priority | Fix effort |
| --- | --- | --- | --- | --- | --- | --- |
| 11 | DownloadsPagesUiTest | **Product defect** (crash: one download in two sections) | Double read in `downloadsModel`; exposed by the sidebar's timing | Yes | **1** | 0.5 h + 0.5 h tests |
| 9 | HomeRowsChosenUiTest | **Product defect** (lost or wrong moves in the Home editor) | Moves computed from a stale model; exposed by timing | Yes (`53d3871f`) | **2** | 1 to 1.5 h + 0.5 h tests |
| 12 | PageMotionTest | **Product defect** (a deeper page drifts 3 px and opens a gap at the column) | Sidebar | No | **3** | 0.5 to 1 h |
| 1–4 | HeroRendersTest ×4 | Test defect (waits for a navigation label) | Exposed by the sidebar's timing | The wait, yes | 4 | 0.25 h |
| 8 | RailEntryTest | Outdated expectation (picks the page as a row) | Sidebar geometry | No | 4 | 0.25 h |
| 7 | VisualSystemTest | Outdated expectation (premise replaced by D-67) | Sidebar | No | 4 | 0.5 h |
| 6 | SidebarCollapseTest | Outdated expectation (centre line 40 → 38) | Sidebar | No | 4 | 0.25 h; its later assertions unproven |
| 5 | ShellSurfaceTest | Outdated baseline (insets 14 → 12, widths 192 → 188) | Sidebar | No | 4 | 0.25 h |
| 10 | PhonePagesTest | Outdated expectation (new card, same Quick View) | home12 | No | 5 | 0.1 h |

None is intermittent: 12 of 12 failed in every run alone.

**Fix effort:** about 4 to 6 hours in all, verification included. Then one full interface run, about 80 minutes of machine time.

## Recommended order

1. A fix branch from `feat/beta-4-foundations`, in its own worktree.
2. **Product defects first, each with a test that fails without the fix:**
   - 11 (Downloads): one read, unique keys;
   - 9 (Home editor): moves from the stored order;
   - 12 (deeper transition): pivot at the page's centre.
3. **Then the tests:**
   - 1–4 (wait for the hero);
   - 8 (choose a row);
   - 7 (rewrite to D-67);
   - 6 (centre line);
   - 5 (baseline rewritten and reviewed);
   - 10 (expected files).
4. **Run each of the 9 classes alone**, one at a time: three times for 9, 11 and 12, once for the others. Then the neighbours named above.
5. Review, merge, then **one** full interface run, and the counts recorded in VERIFICATION.md.

## What this says about the process

- **The test sets missed these failures.** Glow, gridfocus, home12 and volume-ui2 each passed their targeted sets. The sidebar's set (11 classes, 85 tests) included none of these 9 classes. The full run was needed to find them, and it found them.
- **A timing change exposed three defects.** Cheaper frames are a goal of UX-30. The same change exposed one weak test and two real races that had passed for days because the old panel was slow to draw.
- **Two product races were found.** Both are older than Run 3. They should be fixed whatever is decided about the sidebar.

## Resolution (2026-12-17)

Fixed on `fix/run3-regression` (worktree `reflux-worktrees/regfix`), from `1e6d39f9`:

| Commit | What |
| --- | --- |
| `0c1d6206` | B-226 (failure 11): the Downloads page reads the queue once. New `DownloadsModelSnapshotTest`. |
| `608e71c3` | B-227 (failure 9): Home's layout page keeps a pressed row's button in place, and every change is made on what is kept. New `HomeRowsChosenUiTest.pressesInQuickSuccessionAreEachCounted`. `HomeEditorUiTest`'s restore press waits until the button is offered. |
| `d2583951` | B-228 (failure 12): each page scales about its own middle. |
| `a8d3125d` | Failure 10: `EpisodeCard.kt` among the long presses with another way. |
| `d74a194a` | Failures 1 to 8, as follows:<br>• 1–4: the hero test waits for Home, not a navigation label;<br>• 5: the shell baseline rewritten; its difference is exactly the rail's x 14 → 12 and the sidebar's w 192 → 188;<br>• 6: the centre line derived from the shrunk column;<br>• 7: the visual test rewritten to D-67 on both tiers;<br>• 8: the row chosen as what scrolls sideways under its title. |

**Each new regression test failed before its fix:**
- `DownloadsModelSnapshotTest`: "is both downloading and waiting" at the third read;
- the quick-presses test: "Timed out waiting for two places up".

`PageMotionTest` itself was the failing test for B-228.

**Targeted runs after the fixes,** one Gradle process at a time, each class alone (Windows development machine, toolkit tests):

| Class | Tests | Runs | Result |
| --- | --- | --- | --- |
| `DownloadsModelSnapshotTest` | 1 | 3 | 3 of 3 passed; 16, 13 and 13 reads across 22, 19 and 16 pauses, with no duplicate |
| `DownloadsPagesUiTest` | 16 | 3 | 3 of 3 passed |
| `HomeRowsChosenUiTest` | 3 | 3 | 3 of 3 passed |
| `PageMotionTest` | 15 | 3 | 3 of 3 passed; every relation moves 0.0 px where it should not |
| `HomeEditorUiTest` | 4 | 1 | passed |
| `HomeChoicesTest` | 6 | 1 | passed (with the first, incomplete fix; again in the full regression) |
| `CollectionsRenderTest` | 1 | 1 | passed |
| `ShellSurfaceTest` | 7 | 1 | passed |
| `PhonePagesTest` | 3 | 1 | passed |
| `SidebarCollapseTest` | 9 | 1 | passed; its later assertions (no jump frame by frame, the page moving by 140) included |
| `RailEntryTest` | 3 | 1 | passed |
| `VisualSystemTest` | 10 | 1 | passed |
| `HeroRendersTest` | 6 | 1 | passed; the desktop render looked at: Home loaded, the hero and Recently Added beside the column |


**The full regression of the fix branch** (`d74a194a`, 2026-12-17):

- `:ui:jvmTest`: 1,058 tests, 0 failed, 3 skipped.
- `:library:jvmTest`: 470, 0 failed, 1 skipped.
- `:desktop:app:test`: 226, 0 failed, 47 skipped.

The Detekt gate passes. Details in [VERIFICATION.md](../../../verification/VERIFICATION.md), "Run 3: full regressions after the five merges".

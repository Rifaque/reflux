# Downloads page audit and one-tap Download

Read from the code on `feat/b4-one-tap-download` (from `9c7de449`). No device was used: everything here is read from source or checked by the desktop UI tests, and nothing is physically verified.

## What the page already does

`DownloadsScreen` lists every copy in sections: **Downloading** (under way), **Waiting** (queued and paused, in queue order, movable), **Didn't finish** (with why and advice), **On this device** (by work; a show's episodes under the show and its seasons; several versions of one film under it). Above the lists: the summary line, "Keep what you're watching", Pause all, Resume all and Retry all that stopped, each offered only when it does something. The empty state says how to start and leads to Movies, with focus on it for a remote. Each line has the work's artwork (a letter tile without one), its title and caption, the version kept, where it stands in words, a progress bar, and one primary action (pause, continue, try again) beside a cancel or remove. Removing a finished copy asks first; giving up an unfinished one does not. A read that fails says so and offers Try again. The navigation's Downloads entry shows the combined progress and a failed mark.

## One tap

Before: every Download control opened the offline sheet, and Download had to be pressed again in it.

Now `AppState.downloadOrManage(itemId, scope, onSheet)` is the one place the rule lives, used by the film/episode/show page, an episode's mark, "Download season", the phone episode sheet and Media Quick View:

| What exists of the item | A tap |
| --- | --- |
| Nothing | Plans and queues it; the notice says it is on its way, and the control turns to "Downloading" |
| A failed or paused copy | Picks that copy up again (`download` resumes what stopped) |
| A season or show only partly kept | Fetches the rest |
| A copy in progress (queued, preparing, downloading) | Opens the sheet |
| A complete copy, or one whose file is away; a season or show with every episode kept | Opens the sheet |

`onSheet` runs only when the sheet opens, so focus returns to the control (`entry?.afterPanel`) only then. While a tap on an item is being decided the same item ignores another, so a double tap plans once. "Keep what you're watching" on this page still opens the sheet as a proposal, confirmed with Download. Removal questions are unchanged.

No criterion requires the confirmation sheet. DOWN-03 and DOWN-04 ask for reach by every input and that the page and queue work; `docs/product/OFFLINE.md` (items 2 and 3) was the only text describing the confirm step and is updated.

## Findings

| # | Finding | State |
| --- | --- | --- |
| 1 | A fresh download took two deliberate presses and a sheet that said "Preparing the best offline version" before anything started | Fixed (one tap) |
| 2 | The sheet, now opened only for a copy that exists, still said "Preparing the best offline version…" under its title | Fixed: says "On this device or on its way, with what can be done about each." unless it carries a proposal |
| 3 | The sheet's lines cut the title, caption and the version facts to one line with an ellipsis ("1080p · HDR10 · 4.3 GB · from Living Room"); the page itself deliberately never cuts those | Fixed: the facts wrap, the title and caption take two lines, as on the page |
| 4 | The page title "Downloads" is not constrained on the page (no line limit) | No defect |
| 5 | The navigation label "Downloads" is cut by the navigation's own `maxLines = 1` (`RefluxApp.kt`, the rail, bar and compact labels) | Left to the label-truncation workstream, which owns the navigation |
| 6 | "Download season" is followed by its label ("1 of 4 episodes on this device") on one line, which can be cut on a narrow screen | Left to the label-truncation workstream; same component family |
| 7 | State of a started download: a copy appears as Waiting or Downloading with its progress bar the moment it is queued, without leaving the details page | Verified by `OneTapDownloadTest.oneTapQueuesTheFilmAndItIsOnTheDownloadsPage…` (desktop) |
| 8 | Failed and completed copies are told apart (red status line and Try again; no status line and a remove action) | No defect found in the code; covered by `DownloadsRendersTest` screenshots |

Not audited by hand: TV focus order on the current build, and phone/tablet widths beyond what `DownloadsRendersTest` captures at six sizes. Those need a person looking at the screenshots and, for the Fire TV and the Android devices, a physical run.

## Tests

`OneTapDownloadTest` (new): one tap queues a film and it is on the Downloads page under way, then on the device; a failed copy is retried by a tap and not duplicated; a paused copy is continued; a complete copy and a copy in progress open the sheet; a double tap makes one download; the season button keeps the season with one tap. Updated to the new behaviour: `OfflineUiTest`, `DownloadsUiTest`, `DetailsPhoneCriteriaTest`, `AccessibilityTest` (the panel tests now reach the sheet through a kept copy). There are no instrumented tests that use the sheet.

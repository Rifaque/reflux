# Planned pause, 20 to 26 December 2026: where to resume

Development is paused on purpose from the evening of 2026-12-20 and resumes on **26 December 2026**, in the same working session as before. It is not a cancellation and not a release freeze. If that session cannot be used, this document is enough to start again.

This is the entry point. It links to the documents that own each subject and repeats only what is needed to start. Where it differs from [BETA-4-SESSION-HANDOFF.md](BETA-4-SESSION-HANDOFF.md), this one is newer.

## A. Overview

Reflux is a free, open-source media player for a person's own films and shows, on Android, Android TV, Fire TV, Windows and Linux ([ROADMAP.md](../../ROADMAP.md)). Published: `0.9.0-beta.3` (2026-12-02). In work: `0.9.0-beta.4`.

| Order on resuming | Workstream | State | Waits for |
| --- | --- | --- | --- |
| 1 | Beta 4 application and CI | Android candidate built and signed, not uploaded. CI fails | Two desktop fixes, stale tests, shard 4 (section D) |
| 2 | Website | The sky pilot (Home's showcase) is accepted. The other pages are not started in that direction | Nothing; its own branch |
| 3 | Google Play | Beta 3 in the closed test; production access refused on 12 December | The developer's account, device and approvals (section E) |
| 4 | Amazon | Beta 3 in Live App Testing | A Beta 4 build and approval (section F) |

**The closed-test target of 24 December falls inside the pause and will be missed.** The fallback in [CLOSED-TEST-ENTRY.md](stage-3/CLOSED-TEST-ENTRY.md) is 28 December.

## B. Git

Repository: `github.com/Rifaque/reflux` (public). Local: the main checkout `reflux/`, with worktrees in `reflux-worktrees/` beside it.

| Branch | Where | Head | On GitHub |
| --- | --- | --- | --- |
| `feat/b4-sheets` (Beta 4's working branch) | main checkout | `ba8f4075` and the commit that adds this document | Pushed 2026-12-20 |
| `feat/website-pilot` | `reflux-worktrees/website-pilot` | `d9dbde62` and a README commit after it | Pushed 2026-12-20, for the first time |
| `beta-4` | none | `afcc56ed` | Equal. Behind `feat/b4-sheets` by documentation only; not moved, since a merge needs its own approval |
| `main`, `beta-3` | none | `193721b6` | Equal |
| `rc-1` | none | `fc87586a` | Equal; kept as history |

Every push starts the CI and Release workflows; neither publishes. A branch push also makes a Vercel preview that only the team can open.

**Local only, on purpose.** None of it is pushed, because it is unapproved, unfinished, or replaced by what is already on `feat/b4-sheets`:

| What | Why it is kept |
| --- | --- |
| `feat/b4-notif-03` `591dd497` (worktree `notif03`) | Finished: a notification when a download ends in the background. Awaits approval to merge |
| `fix/b4-feed-withdrawal` `19af1fef` (`feed`) | Finished: withdraws a version from the desktop update feed. Awaits approval |
| `fix/b4-site-feed-check` `4b7343ce` (`sitefeed`) | Holds the one above, the feed check on the website, and its accessibility check in CI. Awaits approval |
| Worktree `fit` (`feat/b4-fit`, uncommitted tablet layout and label work) | Never reset. The same content is committed on `backup/b4-fit-wip-2026-12-19` `d891f8d8`, local too. Unreviewed |
| Worktree `coll` (`feat/beta-4-coll`, uncommitted) | The developer's own. **Never touch it.** The same content is on GitHub as `wip/beta-4-coll-2026-12-14` |
| `proto/run3-previews` `14eb7a9c` (`proto`) | Prototype, not for merging |
| `verify/b97c3438-walks` (`fr01`), worktree `split-check` | Old device candidate and check; their changes are on `feat/b4-sheets` |
| `feat/beta-4-coll-2`, `-details`, `-downloads`, `-home`, `-profiles`, `-search` and others of 14 to 17 December | Earlier versions of work since integrated by other commits. `-details`, `-home`, `-search` and `-store` are ahead of their GitHub copies by 6, 1, 2 and 2 commits |
| Worktree of `rehearsal/1.0.0-rc.1` in the temporary folder | Its files were cleared by Windows; the branch is whole on GitHub |

No stash exists. The three finished branches exist on one computer only until they are pushed.

## C. Website

**Branch** `feat/website-pilot`, from `beta-4` at `afcc56ed`. Everything is in `website/pilot/` (plus one capture test, `WebsitePilotCaptureTest`), outside the production build. How it is built, checked and measured: `website/pilot/README.md` on that branch.

**Approved, not to be reopened:**

- Wing It!'s painting as one continuous sky behind the page; navy type; the application's own dark interface, never recoloured.
- Wing It! featured on every Reflux screen; Glass Half, Caminandes (Gran Dillama and Llama Drama), Hero and Charge in the rows. Agent 327 is excluded for its artwork's licence.
- The desktop window that becomes the television, and Home taken apart on desktop and phone, with the order of movement as it is now.
- Titles in Reflux's own text. `media/manifest.json` is the source of truth for licences; `credits.html` is written from it. No paid artwork.
- The earlier dark version, the old exploded view and all old assets stay.

**Pages**

| Page | In the sky direction | In the production code today (`website/src/`) |
| --- | --- | --- |
| Home, showcase | **Accepted** as `website/pilot/sky.html`; not yet moved into the site | `pages/Home.jsx` |
| Film credits | Done, `website/pilot/credits.html` | `pages/Legal.jsx` (third-party page) |
| Features | Not started | `pages/Features.jsx`, topics in `topics.js` |
| Platforms | Not started | `pages/Platforms.jsx` |
| Services | Not started. The site calls this **Sources** (`/sources`); whether the name changes is open | `pages/Sources.jsx` |
| Roadmap | Not started | `pages/Roadmap.jsx`, `roadmap.js` |
| Beta | Not started; address `/testing`. Its text still gives 17 November to 15 December as the beta's dates | `pages/Testing.jsx` |
| Download | Not started | `pages/Download.jsx` |

**Measured on a Nothing Phone (2a), final version, five runs:** 3.5 % of frames missed a 60 Hz deadline, 0.8 % took over 34 ms, the worst 58 ms; no layout shift; 331 KB on a cold slow-4G load against a limit of 450. Verdict: pass with limitations.

**Known limitations:** the television's arrival repeats a few slow frames (6.7 % there); the closed exploded view differs from the real screen by 2.8 % on desktop and 4.1 % on a phone; letters of the row behind show between two cards; Details and the title overlap by 3 px for a moment on desktop. Not tested: Safari, other phones, a turned phone, battery power, a hot phone.

**Next:** (1) a short plan for the six pages and for moving the showcase into the React site, for approval; (2) Features first, since it sets the shared parts; (3) Platforms, Sources, Download, Beta, Roadmap; (4) the site's whole check (`npm test`, `npm run build`, `npm run check-dist`, `npm run check-links`, `node scripts/check-layout.mjs --screenshots`). The production site changes only on a separate approval. [WEBSITE-SHOWCASE-PROPOSAL.md](stage-2/WEBSITE-SHOWCASE-PROPOSAL.md) is the earlier proposal; its audit of the present site still holds, its art direction was replaced.

## D. Beta 4

**Candidate:** `0.9.0-beta.4`, versionCode 90034, commit `afcc56ed7c87c184ad4e280b6e7bae84e215d7df`, Android only ([D-93](stage-1/DECISIONS.md#decisions)), [run 50623524690](https://github.com/Rifaque/reflux/actions/runs/50623524690). Hashes and checks: [VERIFICATION.md](../../verification/VERIFICATION.md). Local copy: `reflux-worktrees/candidates/0.9.0-beta.4-android-run-50623524690/`. GitHub keeps the files until 2027-01-03, 12:20 UTC. Not uploaded, installed, tagged or distributed. **90034 counts as used: another Android build is `0.9.0-beta.5`, 90035 or higher.**

**Scope** is closed ([D-86](stage-1/DECISIONS.md#decisions)). What is built and what is deferred: [BETA-4-CRITERIA-REGISTER.md](BETA-4-CRITERIA-REGISTER.md).

**Tests:** the full regression on the Windows development machine passed on `0b220a00`: 3,028 tests, 0 failed, 63 skipped. Phone and Pad 7: 115 instrumented tests each, no failure of Reflux. That does not make CI green.

### CI on `afcc56ed` ([run 50623535777](https://github.com/Rifaque/reflux/actions/runs/50623535777)): failed

Causes read from the full reports on 2026-12-20. Check the newest run first; these may have moved. B-193 and B-241 stay open, and the [tracker](../../BETA-BUG-TRACKER.md) does not hold the causes yet.

| Failure | Cause | Kind | Fix to make |
| --- | --- | --- | --- |
| Linux, `MpvDepthEngineTest.pictureControlsReachTheEngineAndOneResetBringsThemBack` | `MpvPicture.kt` sends `video-aspect-override=no` for the original shape. Ubuntu 24.04's libmpv 0.37 reads that as square pixels. Reproduced under WSL: 768 x 576 became 720 x 576 | **Product defect, Linux**: films with non-square pixels look squeezed. Proposed as **B-245**, not entered | Send a value every supported libmpv reads as the file's own shape; prove it on 0.37 and on the newer one |
| Windows, `LibraryBackupTest.aProcessThatEndsInTheMiddleLeavesWhatThereWas` | `SQLITE_IOERR_TRUNCATE`. The driver reports code 10; the retry in `LibraryDatabase.kt` compares with 1546, so **it never runs**. `ReleasedFilesTest` passes because it makes the error by hand with 1546 | **Product defect, Windows** (B-193) | Read the driver's extended code; test with the driver's own error. Why Windows holds the file is unknown |
| Linux window tests, 11 of the 12 failures | They wait for the row "Recently Added". Since Beta 4 it appears only when the newest items were clearly added at different times; these tests add all at once. Reflux opened and drew Home each time | Stale tests | Correct the tests' library or what they wait for, without weakening them |
| Linux, `AboutWindowTest` | It looks for "Privacy", probably below the fold since What's New grew | Probably stale; not confirmed | Confirm, then correct |
| Linux, `DetailActionsLayoutTest.withAFingerAllFourActionsStillSitOnOneLine` | With that machine's font Resume is 216 dp wide and the line breaks at 412 dp | Small layout difference; a phone could show it | Look at it on a phone, then decide: layout or expectation |
| UI shard 4, both systems | Stopped at 60 min (Windows) and 75 min (Linux), so 793 tests have no result on each. Classes not named in `tools/ci/ui-test-shards.txt` go to shard 4 | Probably outgrown; a hang is not excluded | Read how far it came, then divide the classes again |
| "UI tests, every one once", "All checks passed" | Follow from the above | | |

Passed: Android (unit tests, lint, minified release), website, dependency audit, secret scan, documentation links, workflow lint, the other UI shards, and the Release and Windows libmpv workflows.

**Commands.** Through `reflux-worktrees/tools/gradle-locked.sh`, one Gradle at a time, 8 GB of memory free:

```
:library:jvmTest --tests "*LibraryBackupTest*" --tests "*ReleasedFilesTest*"
:playback:mpv:test --tests "*MpvPictureTest*" --tests "*MpvDepthEngineTest*"     (Linux: WSL, Ubuntu 24.04)
:ui:jvmTest --tests "*DetailActionsLayoutTest*"
:ui:jvmTest -Preflux.uiTestShard=4
:desktop:app:test -Preflux.windowTests=true     (opens windows; in a VM, or when the computer is free)
```

**Other open issues:** B-230 and B-236 (software sound decoders, not in distributed builds until four reviews are done, [D-92](stage-1/DECISIONS.md#decisions)), B-231 (not reproduced), B-240, B-243, B-244; FR-03 and FR-04 not attributed.

**Devices still owed:** the Fire TV on the final build; sound heard by a person on all three; the update from Beta 3 as Google Play delivers it; a listing's new screenshots.

**Blocks a release of any kind for the desktop:** the two defects above, the real update and signing keys ([D-87](stage-1/DECISIONS.md#decisions), the developer makes them), gate B6's week of use, Linux acceptance in the new Ubuntu VM ([D-90](stage-1/DECISIONS.md#decisions)).

**Order of work:** a branch from `feat/b4-sheets`; B-193; B-245; the window tests; shard 4; the actions' line; CI on the branch; tracker and VERIFICATION.md as it happens.

**A decision that comes up:** the Android files of 90034 are not touched by the desktop defects, so they can still go to testers as Beta 4 while the desktop gets its fixes in `0.9.0-beta.5`. Or everything goes out as Beta 5. This is the developer's choice and changes section E.

## E. Google Play

Read in the console on 2026-12-20, about 23:30 IST; nothing was changed. Steps: [release/google-play.md](../../../release/google-play.md), "Internal testing first".

| | |
| --- | --- |
| Closed testing, Alpha | `0.9.0-beta.3` (90033), available to testers since 2 December, 178 countries. Active |
| Internal testing | Never used |
| Production | Inactive. **Access refused on 12 December**: "more testing" |
| Testers | 12 opted in, 8 days in a row. 12 are needed, for 14 days from the review: **26 December at the earliest**, if nobody leaves. There is no margin |
| Bundles | 90031, 90032, 90033. 90034 is not uploaded |
| Publishing | Managed publishing on; nothing waiting |

**Next:** (1) read the dashboard: 12 testers, 14 days; (2) the developer names an account that was never in the closed test, and a device, for the internal test; (3) the tag for `0.9.0-beta.4`, or a written exception for the internal test; (4) only then Internal testing: Beta 3 first, then Beta 4 as its update; (5) the closed test, on its own approval; (6) the data sync declaration and its video, if asked for.

**Not to be done:** use any of the 12 for the internal test; change the list "Reflux Beta" or ask anyone to leave; apply for production again before Beta 4 was tested and there is feedback, with changes made for it, to report; upload, promote or change a track without approval.

## F. Amazon

Read in the console on 2026-12-20, about 23:30 IST; nothing was changed. Steps: [release/amazon-appstore.md](../../../release/amazon-appstore.md).

- **Live App Testing, Test 1:** `0.9.0-beta.3`, Fire OS, started 2 December, "Test in-progress". "Add upcoming version" is offered, so a place is free.
- **Release Tracks:** no release was ever created. The page says **"App Setup information is incomplete. You cannot publish this app release unless its done."** What is missing was not looked for: the form saves by itself. It does not stop the test.
- **Nothing was submitted, and no review or reply was seen to be waiting.** The case list and the notifications were not opened.

**Next:** (1) with approval, go through App Setup and note the missing fields; (2) Beta 4's APK as the upcoming version of Test 1, after it has passed on the Fire TV, Fire TV devices only (Fire Tablets 0, Automotive 0); (3) submit on the developer's word. A new build, submission or change needs approval.

## G. Decisions and limits

Product decisions: [DECISIONS.md](stage-1/DECISIONS.md#decisions), D-86 to D-93 being the newest. In force as well:

- Nothing is merged, tagged, released, deployed, uploaded or changed in a console without approval for that action. The push of 2026-12-20 was approved for that day's synchronisation.
- No force-push, no rewritten history, no deleted branch, worktree, asset or evidence.
- Keys: the developer makes and holds them. None is generated, replaced, copied or committed.
- No build with FFmpeg's decoders is distributed (D-92). No GitHub Release, no other public place for the candidate's files.
- `reflux-worktrees/coll`, the installed Reflux's own library and its preserved format-10 copies are not touched. Device tests use the debug build beside the store's, never over it, and an invented library.
- Physical, emulator and VM results are never mixed. CI is not called green while it fails, and a rerun is not called a clean regression.
- Tests are not weakened to pass.
- Storage clean-up is only inventoried ([ENVIRONMENTS.md](../../engineering/ENVIRONMENTS.md)); nothing was removed, and a report on it is owed.

**Waiting for the developer:** the internal test's account and device; tag or exception; Beta 4 and Beta 5 as in section D; entering B-245 and the causes of B-193 and B-241 in the tracker; merging the three finished branches; moving `beta-4` up to `feat/b4-sheets`; "Services" or "Sources".

## H. 26 December, in order

1. `git fetch`; compare both branches with section B; read the CI runs that the pushes of 20 December started.
2. Read Play's dashboard (testers, days). Read only.
3. **First development task:** a branch `fix/b4-ci` from `feat/b4-sheets`, and B-193: make the retry in `library/src/jvmMain/kotlin/dev/reflux/library/LibraryDatabase.kt` see the driver's real error, with a test that uses it.
4. B-245 in `playback/mpv/src/main/kotlin/dev/reflux/playback/mpv/MpvPicture.kt`, tried on libmpv 0.37 and the newer one.
5. The twelve window tests, then shard 4, then the actions' line.
6. Push the branch once approved and read CI to its end.
7. Ask for the decisions in section G; they set what is uploaded, and when.
8. Website: the plan for the six pages. It can go on while CI runs.
9. Google Play, then Amazon, as sections E and F say.

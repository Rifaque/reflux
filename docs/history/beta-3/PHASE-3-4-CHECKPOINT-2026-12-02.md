> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phases 3 and 4: checkpoint (2026-12-02, about 04:00)

Work stopped part way by a usage limit. **Phase 3 is not accepted; Phase 4 is not complete; nothing is published.** Verdict: **NOT READY.** Evidence kinds as in the protocol. To be folded into the closeout and VERIFICATION.md, then removed.

## Done, with results

| What | Where | Result |
| --- | --- | --- |
| Full check 1, `8a41dcb`, `--rerun-tasks` | Windows 11 | 1,846 tests, 0 failed, 44 skipped; 160 of 160 tasks; 29 m 29 s |
| Window suite, `8a41dcb` | Physical Windows 11, a second 800 x 600 virtual display | 140, **1 failed** (B-118), 19 skipped. B-118's fix 2 of 2. **Not run again in full** |
| W1 to W8 | | [Answers](PHASE-3-REVIEW-DISPOSITION.md); 132 affected tests green; W1's and W3's tests fail on the old code, W4's and W8's pass on it |
| B-044, B-074's `SourcesUiTest` | Container, 8 JVMs on 8 CPUs | 56 of 56 runs, 68 tests each |
| B-106 | Container, 8 spinning processes | 10 of 10 |
| B-089 | Container | Pinned 14 of 14; DejaVu (variable unset, no Gradle) 3 of 7 of `DetailActionsLayoutTest` fail; through Gradle with the variable unset, green. A run with the variable empty is void |
| B-077 | Container, 8 spinning processes | Running when this was written: see `p3w/q-b077.txt` in the session's scratch folder (14 of 14 then; 50 wanted) |
| Group B, MenuSounds, SurfaceContinuity | Fire TV Stick 4K Plus, **physical** | Group B twice 5 of 5 (2 skipped); 1 of 1; 2 of 2 |
| Walks | `Reflux_TV`, `Reflux_Tablet`, `Reflux_Tablet7` (stands in for the Pad 7), `Reflux_Phone`, **emulators**, Android 16, host GPU | All green but one: `Reflux_Phone`, `withTheKeyboardUpWhatIsReportedIsWhereItIs`, 1 failure in 3 runs (the walk's own look-up of the keyboard's window found none; not looked into). `Reflux_TV` with the software renderer: the emulator crashed twice, void |
| Packaged build (`reflux.version` 0.9.0-beta.2 then) | Physical Windows 11, not published | `FileDescription` "Reflux"; taskbar "Reflux - 1 running window"; second launch 10 of 10; closes without playback 50 of 50 (median 781 ms, most 3,304) |
| Ubuntu 26.04, `dc08fd0`'s archive | **VM**, 1280 x 800 | Dock icon, window class and menu entry right (looked at); second launches 50 of 50 (median 607 ms), one process. **Not run:** 50 closes, with playback, the window suite |
| Hosted CI 46729553522, `8a41dcb` | GitHub | Every UI shard green; Windows' check stopped at 60 min. Its re-run and 46741898462 (`e9ba3ed`) were cancelled by later pushes while Windows ran |
| **Hosted CI 46751806646, `0e4f904`** | GitHub | Windows check and its four new UI shards green; Linux shards 1 to 3 still running here. **To be read.** Rehearsal 46751806658 green, the installer built, attested and verified in it |

## Phase 4 so far

| Part | State |
| --- | --- |
| Website | Redesigned (`24a3089`), every check green; Beta 3 and its installer appear only with `release/published/0.9.0-beta.3.json`. Not deployed |
| Windows installer | `a92a1d8`; tested (RELEASE.md, "The Windows installer"); unsigned. The real title bar, 150 to 200 %, Narrator and Windows 10 not seen |
| Version | `9a25e8c` `release: 0.9.0-beta.3` (90033); `0e4f904` is the code to build |
| Release workflow | `candidate` builds signed and attested files without a tag; `candidate_run` promotes them (`beb50ed`). **The candidate has not been built** |
| CI | Windows' UI tests in the same four shards (`0e4f904`); no limit raised |
| Store assets | LaunchFrame stopped part way: `C:\rweb\store-assets\release-0.9.0-beta.3` (not validated, not committed) |
| Stores | Nothing uploaded or submitted: no browser was connected, and the upload tool's limit (10 MB) is below both packages |
| Upgrade from Beta 2 | Not run. No new schema migration since Beta 2 |

## To do, in order

1. Read CI 46751806646; green is needed on the final commit.
2. Windows: second full check, whole window suite. Linux container check and window suite (one was running, container `lc`).
3. Loops: B-077 to 50; `BrowsingWindowTest` (B-116) starved; window suite loaded on this code; B-107's 54 of 54 on `5343382` stand; whole UI suite loaded for B-074 (its proven cause is fixed).
4. VM: 50 closes without and 50 with playback, window suite at 1280 x 800. Windows: 50 closes with playback. Quick View on the final code.
5. Finish and validate the store assets. Upgrade from Beta 2 on Windows, Linux and Android.
6. Build the candidate (Release workflow, `beta-3`, `candidate`), download, verify, try its packages.
7. Records: VERIFICATION, tracker, register, cross-reference, matrix, PHASE-STATUS, MASTER-PLAN, BETA, BETA-NOTES; the closeouts; the release runbook.
8. Clean up: worktrees `C:\rweb`, `C:\rinst` and the scratch one, `C:\rinst-tools`, containers `p3base`, `p3work`, `lc`, volume `reflux-gradle2`, Docker Desktop. The VM's key and entry are removed and it is told to shut down.

Publication, tags, `main`, testers and stores wait for the owner.

## Continuation (2026-12-02, from 10:25)

**State at about 11:45.** `beta-3` = `origin/beta-3` = `b68fddc`. Code changed after `0e4f904` by B-119 (`9989d67`, Android TV focus) and tests (B-116, B-117, B-120). Running: CI 46822694744 and rehearsal 46822694884 on `b68fddc`; **candidate 46822704192 on `b68fddc`** (the one to promote if green); B-116's starved runs again in container `p3work` (`p3w/b116b`).

| What | Where | Result |
| --- | --- | --- |
| CI 46751806646, `0e4f904` | GitHub | **Green, every job, attempt 1**: 4 Linux and 4 Windows UI shards, Windows check 6 min, slowest shard 51 of 75 min. Rehearsal 46751806658 green |
| Candidate 46813608139, `9b03ce7` (superseded by B-119) | GitHub | Green; downloaded to `Documents/Reflux-release-archives/0.9.0-beta.3-candidate-46813608139`; `release.py verify` with the upload key's certificate: 6 artifacts; every one attested to this workflow and commit; 90033, Windows 0.9.33, Linux 0.9.0~beta.3, Trakt's ID supplied |
| Linux container check + window suite, `c385749` | Docker | Check 1,788, 0 failed, 56 skipped (1 h 42 m); window suite, 48 tasks, 0 failed |
| B-077 | Container, 8 spinning processes | **50 of 50** |
| B-089 | Container | Through Gradle with `FONTCONFIG_FILE` unset: green (the build pins CI's font, `ui/build.gradle.kts`). The "unpinned" failure (3 of 7 with DejaVu, JVM run directly) is the negative control the fix answers, not a fault: Reflux's layout tests model a phone's font |
| Full check 2, `9b03ce7`, `--rerun-tasks` | Windows 11 | 1,847: **1 failed** (B-120, fixed `74d7489`, then its class 5 of 5), 44 skipped; 160 of 160 tasks; 40 m 36 s |
| Phone emulator, `withTheKeyboardUp…` | `Reflux_Phone` | With a diagnostic: 1 of 10 failed, "the keyboard went away after it came" (round 2; the last round's keyboard taken for this one). Fixed `fbfb133`: **20 of 20**, the class 3 of 3 |
| B-119 | `Reflux_TV` emulator | Old 5 of 5 fail (focus at the navigation), new 5 of 5 pass; television walks green; focus suites 126 of 126 (Windows) |
| B-116 | Container, 6 JVMs on 3 CPUs | 23 of 24; the failure a press too soon (A before Down landed); walk fixed `e0a027e`; 24 more running |
| Ubuntu VM close cycles, `dc08fd0`'s archive (code of `0e4f904`) | **VM** | With a film playing: 47 of 47 valid cycles exited (median 873 ms); without: 46 of 46 (median about 600 ms). 7 cycles void, at the VM's own soft lockups (43 to 57 s, kernel log). Second launches 50 of 50 (earlier) |
| Store assets | LaunchFrame 2.0.0 | `store-assets/release-0.9.0-beta.3`: 0 errors, 0 warnings; 33 captures (7 from the physical Fire TV, the rest emulators); LaunchFrame's tests 62 passed, 1 skipped. Zip: `Documents/Reflux-release-archives/Reflux-0.9.0-beta.3-store-assets.zip` (sha256 `0ca84900…`) |
| Website | Vercel preview of `9b03ce7` (and later) | Built and served; Beta 2's downloads, Beta 3 gated, headers as `vercel.json`. Production is `main`: the owner's |
| Beta 2 library for the upgrade | Windows | Made by Beta 2's own CLI (tag `v0.9.0-beta.2`, worktree `C:\rb2`) in the scratch folder `upg/`: schema 8, a film and a show |

**Waiting for the PC to be free** (the owner was at it at 11:40): the Windows window suite in full, Windows closes with playback, the installer's look on the real desktop.

## State at about 13:30

- **Phase 3 accepted**, **Phase 4 prepared**: [closeout](PHASE-3-CLOSEOUT-AND-REPOSITORY-HANDOVER.md), [Phase 4 report](PHASE-4-REPORT.md), [runbook](BETA-3-RELEASE-RUNBOOK.md). Verdict: **READY WITH EXTERNAL STORE PROCESSING PENDING**.
- **The candidate:** Release run 46826961179, `7113a04`, CI 46826944804 green on it. The preflight passes.
- **Waiting for an idle PC** (the owner was using it). These run on their own once nobody has touched it for five minutes, until about 19:00:
  1. The Windows window suite in full on the final code (`scratchpad/winwin2.log`).
  2. Fifty closes with a film playing, from the candidate's own installer (`scratchpad/winplay.txt`), which then uninstalls itself. That also checks a silent install, a launch and an uninstall of the candidate's installer.
  Their results go into VERIFICATION.md, "Beta 3 Phase 3 and Phase 4"; if either fails, the verdict is reconsidered.
- **Left for the owner to delete:** `C:\rinst-tools` (the installer agent's logs and test scripts; its Inno Setup has been uninstalled). The installer's pages are kept in `Documents/Reflux-release-archives/0.9.0-beta.3-installer-pages`.
- **Cleaned:** the worktrees `C:\rweb`, `C:\rinst` and `C:\rb2`; the containers `p3work`, `p3base` and `lc`; the volume `reflux-gradle2`; the VM's key and test files (VM shut down); the test builds on the Fire TV.

## Final state (2026-12-02, about 14:30)

- **Phase 3 accepted. Phase 4 prepared. Verdict: READY WITH EXTERNAL STORE PROCESSING PENDING** ([Phase 4 report](PHASE-4-REPORT.md)).
- The candidate: run 46826961179, `7113a04`, CI 46826944804 green; preflight passes; runbook [here](BETA-3-RELEASE-RUNBOOK.md).
- The idle-gated runs have run, on the owner's word that the PC was free: the window suite (139 of 140; B-121 is the display layout, not the code), and the candidate's installer with 50 closes (all exited; no film played, because the foreground stayed the owner's).
- **Left for the owner:**
  1. The release itself (the runbook).
  2. Uploading to Google Play and Amazon.
  3. Deleting `C:\rinst-tools` and `%TEMP%\reflux-winplay-ffe0d832` (the test install's kept library).
  4. Listening and looking (sounds, motion, the installer's title bar).
- Nothing of this session's is running: no emulator, VM, test container or Gradle test run.

## Release (2026-12-02, from about 15:30 IST; a new session)

Started from the session handover (`Documents/Reflux-release-archives/REFLUX-BETA-3-SESSION-HANDOVER-2026-12-02.md`).

**Reconciled before acting:** `beta-3` = `origin/beta-3` = `3dc8764`, clean; `main` `0420a79`, an ancestor. The candidate archive: all six files match the manifest's SHA-256 values, `SHA256SUMS` OK, every file's attestation verifies (five tied to run 46826961179 on `7113a04`; the libmpv source tarball is byte-identical across runs and is attested by 30 runs, the candidate's among them). Preflight: **PREFLIGHT PASSED**. Artifacts `release` and `release-notes` kept until 2026-12-16. CI 46845294139 on `3dc8764` failed only at the website's external link check: github.com answered 503 for three `blob/main` pages that exist (B-122, an external availability failure).

**Owner's acceptance (about 14:45, the owner's words):** installer "1 accepted"; sounds "2 accepted"; motion "3 excellent and accepted".

**Owner's word (this session):** "GO AHEAD: RELEASE REFLUX BETA 3.", with Play review and Publish to Closed testing - Alpha, Amazon upload, save and Live App Test submission, `main`, the tag, promotion of run 46826961179, the pre-release, the publication record and the website all authorised. The two orphaned `emu.sh` scripts of the overnight run are left untouched by the owner's decision.

**Next safe action at this point:** runbook step 1 (preflight), then steps 2 to 5; the stores in their consoles. Each step's result is appended below as it happens.

- **Runbook step 1:** preflight PASSED again; the six files re-checked against `SHA256SUMS` and `manifest.json` just before promotion: all OK.
- **Runbook step 2:** `main` fast-forwarded `0420a79..7113a04`; annotated tag `v0.9.0-beta.3` (tag object `49eb2f0`, on `7113a04`) pushed.
- **Runbook step 3:** promotion dispatched: Release run **46856456836** on `main` (`tag=v0.9.0-beta.3`, `candidate_run=46826961179`); result below.
- **Google Play (about 15:30 IST; 10:00 UTC):** reconciled first: managed publishing on; "Last published on November 22, 2026"; "Changes ready to publish" empty; one change not submitted, Closed testing - Alpha, 90033 (0.9.0-beta.3), "Start full rollout"; the release holds 90033 (API 26+, target 36) as its new bundle, 90032 (0.9.0-beta.2) deactivated, none retained, the en-US notes equal to `store-whats-new.txt`. **Sent for review** ("Send changes for review"); the overview then read "Changes in review: Running quick checks for commonly found issues … Up to 14 minutes remaining". Not approved, not published yet.
- **Amazon (to about 15:42 IST; 10:12 UTC):** Live App Testing, Test 1 (0.9.0-beta.2, FOS, since 22 November, "Test in-progress"). "Add upcoming version", release name `0.9.0-beta.3`, data copied from "Recent existing test: Test 1". The owner dragged `reflux-0.9.0-beta.3-android.apk` in (the browser tool may read only shared folders): APK3, Version Code **90033**; DRM **No**; the copied APK2 (`reflux-0.9.0-beta.2-android.apk`, 90032) deleted from the draft. APK3's own targeting arrived as Fire Tablets 12, Fire TV 3, Automotive 2; set to **Fire Tablets 0, Fire TV 86, Automotive 0** (Vega devices greyed out, not selectable). Touch No, offline No (as copied). Tester group **Reflux** ticked (it was unticked in the copy). Artwork replaced with `store-assets/release-0.9.0-beta.3/amazon-appstore/`: the six `fire-tv/0[1-6].png`, `fire-tv-background/01.png`, `fire-tv-icon/01.png`, `fire-tablet-icons/02-large.png` (Beta 2's five screenshots, background and both icons removed). Content rating "Complete", export compliance ticked. **Submitted**: the list then read "0.9.0-beta.3 · FOS · Wed Dec 02 2026 · Test submitted"; 0.9.0-beta.2 still "Test in-progress". Amazon e-mails invitations when it is live.
- **Time correction:** the two times above were first written as "about 10:00 IST" and "about 10:12 IST"; they were UTC (this machine's Git Bash ignores `TZ`). Corrected here, in a later commit; the history is not rewritten.
- **Google Play, approved and published:** by about 15:42 IST the overview read "Changes ready to publish": Closed testing - Alpha, 90033, "Start full rollout", and the console's notification (2 Dec) "Your recent app update has been approved and is ready for you to publish". **Published** on the owner's word ("Publish 1 change", "Publish changes"). The overview then read "Last published on December 2, 2026", nothing waiting. The release page: "Available to selected testers · Closed testing - Alpha · Released on Dec 2 3:43 PM · Available on 21,466 devices"; rollout 100 %, "Available to 0 users", 178 of 178 countries / regions. Managed publishing still on.
- **Runbook step 3, promotion:** Release run **46856456836 succeeded** (10:13:00 UTC): "The tag and the candidate are the same commit", "Every file is the one that was built, checked and attested", "Draft the GitHub release", "Verify the draft independently"; the build jobs skipped (no rebuild). The draft's seven assets' GitHub digests checked here against the archive: all seven OK.
- **Runbook step 4:** the pre-release published, 2026-12-02T10:13:47Z (15:43:47 IST): https://github.com/Rifaque/reflux/releases/tag/v0.9.0-beta.3, pre-release, not draft; its downloads answer 200.
- **Runbook step 5:** the run's `published-record` is byte-identical to the candidate's `manifest.json`; committed as `release/published/0.9.0-beta.3.json` (`4d795de`); `npm ci`, `npm run build`, `npm run check-dist` (26 pages, 71 files, 0 problems); `beta-3` and `main` fast-forwarded to `4d795de`. **Production site:** https://reflux.rsxdevelops.dev/download offers `reflux-0.9.0-beta.3-windows-x64-setup.exe`, `…-windows-x64.zip`, `…-linux-x64.tar.gz`, each with the candidate's SHA-256 on the page, and the four release links answer 200.
- **Amazon, live:** by about 15:48 IST (10:18 UTC) Test 1 listed `0.9.0-beta.3`, FOS, "Wed Dec 02 2026", **"Test in-progress"**; `0.9.0-beta.2` no longer listed. Available to the tester group Reflux; Amazon e-mails the invitations.

## Final state (2026-12-02, about 15:50 IST)

- **Beta 3 is released**, from the candidate unchanged: tag `v0.9.0-beta.3` on `7113a04`; GitHub pre-release; production website; Google Play Closed testing - Alpha published; Amazon Live App Test live. Records: [runbook](BETA-3-RELEASE-RUNBOOK.md#what-happened-2026-12-02), VERIFICATION.md "Beta 3 release (2026-12-02)", DECISIONS.md 2026-12-02, the stores' runbooks.
- **The owner's acceptance** of the installer, sounds and motion is recorded (closeout H, Phase 4 report A, DECISIONS.md).
- **Not done, the owner's:** announcing to testers (BETA.md, "Beta operations"); deleting `C:\rinst-tools`; the two orphaned `emu.sh` scripts left running by the owner's decision. Not verified: an install from Play or Beta Hub on a device.
- **Open:** B-121 (environment), B-122 (external). Next free ID **B-123**.

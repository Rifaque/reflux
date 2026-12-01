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

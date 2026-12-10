# RC 1 Part 6: runs whose raw logs were lost

**What happened:** the session's temporary folder was cleared partway through Part 6 (2026-12-10, about 19:45 IST), when the agent's earlier process ended. Every background run stopped. The raw Gradle logs and JUnit XML of the runs below went with the folder.

**What is kept:** each run's totals and named failures, read from its results when it finished. They are given exactly as read, and they are summaries, not raw evidence. Runs after that point keep their XML in this folder.

**What survived:** the B-159, B-165 (except one run, below) and B-168 evidence had already been copied into this repository. The test media, the unpacked KWin and the throwaway server's folder survived; the media were re-checked against their SHA-256 before reuse.

**The code:** every run below used the working tree that became Part 6's commit, with two exceptions:
- the GNOME suite and the fallback run were before `NativeDialogs`' GTK change, which was then tested on its own (the chooser run below);
- the first KWin suite was before the second KWin suite.

No production code changed after the first of these runs.

| Run | Where | Gradle | Result as read |
| --- | --- | --- | --- |
| M11/M15 engine tests | No display; the throwaway Jellyfin 12.4 on 127.0.0.1 | `:desktop:engine:test --tests '*JellyfinLiveTest*' '*LiveJellyfinTest*' '*DesktopOfflineTest*' '*JellyfinTrickplayLiveTest*'` with `REFLUX_JELLYFIN_TEST*` set | 10 tests, 1 failed: `JellyfinTrickplayLiveTest` ("the server has generated trickplay images for …"). The server had not generated trickplay images, a documented precondition of that test, not a Reflux result. Passed: `watchStateRoundTripsWithARealServer`, `aSeasonIsKeptInTheDataDirectoryAndPlaysFromThereAfterTheNextLaunch`, and the 7 `LiveJellyfinTest` configuration tests |
| Native-window fallback | Nested GNOME (`:2`), `REFLUX_NATIVE_VIDEO_WINDOW=1` | `EmbeddedPlaybackTest`, `MiniPlayerWindowTest`, `IntegratedContextReplacementTest` | 3 tests, 0 failed, 1 skipped (`IntegratedContextReplacementTest`: no integrated picture with mpv's own window) |
| Full window suite, GNOME | Nested GNOME (`:2`), 1920 × 1080 | `tools/ci/desktop-window-tests.sh --rerun` | 181 tests, 1 failed (`FirstRunTest.choosingAFolderBuildsTheLibraryAndTheNextLaunchRemembersIt`, timed out waiting for "Recently Added": Part 5's chooser limitation, below), 19 skipped; 230 s |
| Full window suite, KWin, first | Nested KWin 6.6.7 (`:4`) | the same | Stopped at `PlayerChromeResizeTest`, blocked in `java.awt.Robot.mouseMove` (thread dump taken), after 96 tests: 1 failed (`FirstRunTest`, as on GNOME), 15 skipped. Passed among them: `KWinMaximiseWindowTest` (3 cycles and a window-manager resize), `KWinResizeTest` 5, `EmbeddedPlaybackTest`, `EmbeddedOptionsTest` 3, `FullscreenBoundsTest` 4, `MiniPlayerWindowTest` (2 `MiniPlayer…` walk tests skipped themselves). The blocked test process, identified as this run's on `:4`, was stopped |
| Chooser after the GTK change | Nested GNOME (`:2`) | `FirstRunTest`, `ChooserKeysWindowTest` | 3 tests, 0 failed, 0 skipped; 23 s |
| Full window suite, KWin, second | Nested KWin 6.6.7 (`:4`) | the same, with an init script outside the repository excluding only `PlayerChromeResizeTest` | **180 tests, 0 failed, 19 skipped** |

## The lost B-165 run

**`c4-reflux-hw-1`:** Reflux, 4 cores (0–3, performance cores), hardware decoding (`vaapi-copy`), the 1080p 10-bit HEVC tone film, three plays of 60 s in one process.

**What was read before the folder was cleared:**
- **Continuity:** 3 plays, 190.8 s of tone; **1 gap of 21.3 ms** at 76.011 s of tone (10.4 s into the second play); 2 discontinuities at its edges.
- **Error counters:** the sink's device ERR 0. The `mpv` stream node's ERR went from 0 (sample at 84.8 s of the recording) to 1 (sample at 87.8 s); the gap is at 85.76 s of the recording.
- **The picture:** `vaapi-copy` in all three plays, 0 frames dropped.
- **Reflux's log:** nothing coincides. The nearest entry was the 10-second playback-timing sample, 0.59 s before the gap. The window reads were 23 s away.

**Reading:** one cycle of the graph (1024 samples at 48 kHz, 21.3 ms) in which the player's stream had nothing ready, a client underrun.

**The re-measurement:** this condition was measured again with paired standalone `mpv` runs: `c4-mpv-hw-*` and `c4-reflux-hw-2` to `-4` in [b165/](../b165/).

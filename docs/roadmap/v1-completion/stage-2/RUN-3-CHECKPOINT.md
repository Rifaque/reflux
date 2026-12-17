# Run 3: progress checkpoint, 2026-12-16, updated 2026-12-17

> **Superseded 2026-12-17** by the Beta 4 completion programme (D-82). The current handoff is [BETA-4-SESSION-HANDOFF.md](../BETA-4-SESSION-HANDOFF.md) and the status record is [BETA-4-CRITERIA-REGISTER.md](../BETA-4-CRITERIA-REGISTER.md). This document is kept as history.

**Updated 2026-12-17:** the five branches are merged (`1e6d39f9`). The full regression of `1e6d39f9` found 12 failures, triaged in [RUN-3-REGRESSION-TRIAGE.md](RUN-3-REGRESSION-TRIAGE.md). All are fixed on `fix/run3-regression`, which also merges B-224 and B-225. That branch's consolidated regression at `d74a194a` passed with 0 failures (VERIFICATION.md). The session's state, commit by commit, and the next actions are in [RUN-3-SESSION-HANDOFF.md](RUN-3-SESSION-HANDOFF.md), which supersedes this file's "Branches not yet merged" and "Next actions" sections below. The progress measures, corrected, are in the audit's section 4.2a.

**Updated later on 2026-12-16, during integration:** the focus glow merged and checked; the causes of the three test failures the earlier session left unexplained found; B-224 and B-225 found. Sections below are updated; the commit counts are corrected from Git.

Where Run 3 and the Run 2 remediation stand at the end of the session of 2026-12-16, so the next session starts here without repeating work. The decisions are in [DECISIONS.md](../stage-1/DECISIONS.md) (D-58 to D-76); every issue's state is in [BETA-BUG-TRACKER.md](../../../BETA-BUG-TRACKER.md); every result with its environment is in [VERIFICATION.md](../../../verification/VERIFICATION.md); the Run 2 dispositions are in [RUN-2-REMEDIATION.md](RUN-2-REMEDIATION.md) ([RUN-2-CLOSURE.md](RUN-2-CLOSURE.md) is the unchanged historical record).

## Stage and branch

- **Stage:** A (Run 2 remediation) and B (Run 3 workstreams) in progress; C (full regression), D (Run 4 research) and E (handoff) not started.
- **Branch:** `feat/beta-4-foundations`. At this checkpoint's first commit (`f5dac112`) it held 44 commits after the Run 2 closure `362f969b` (36 commits and 8 merges; 30 on its first-parent line), the checkpoint's own commit included ("43" above it counted the commits before it); the five branches below added 14 more (3, 2, 5, 1, 3): 58 in all, not 60. Nothing pushed, merged into a protected branch, tagged or published.

## Merged into `feat/beta-4-foundations`

| Work | Merge | Evidence |
| --- | --- | --- |
| P1: Back, Escape and fullscreen (B-208) | `3ff4a19a` | JVM; Windows keyboard and Linux checks owed |
| H2: Home's first frame (HOME-11) | `b2e67947` | Phone meets 1.5 s with a release-compiled build; tablet and Fire TV owed |
| B-209 tablet ring fix | `4d95df2a` | Pad 7 walk passes, on its side and upright |
| Device walk test, phone forms | `fef3e523`, `cd848954` | Phone upright: B-211, B-212 pass; B-209's return fails on grids (B-223) |
| System volume port, Windows and Linux adapters (PLAY-17) | `38ddbb2b`, `d6db259a` | Windows round trip on the PC (physical) |
| Volume button, overlay, indicator (D-59, B-207) | `5f978cb3` | 374 JVM tests; real Windows window: Up/Down move the master volume, an outside change shows the indicator |
| Linux backend chain (D-74) | `d4efbda5` | WSL2: libpulse and `pactl` round trips; `wpctl`, `amixer` by fakes only |
| Open sound: soft pluck (B-217, D-73) | `e015797a` | Chosen and approved by ear on the Fire TV |
| On-device sound audition | `6e68d517` | Tool, not a check |
| Focus glow and its room (B-219, B-220) | `b0a8e44e` | 94 targeted tests, 1 failed (a ring collision on Sources at 150 %, exposed by the glow, old in its geometry): fixed `120b41ea`, `CollisionAuditTest` 12 pass; `CollisionAuditDevicesTest` 18 pass. Fire TV look and frame cost owed |
| Source card spacing (B-219's finding) | `120b41ea` | As above |
| Downloads render test's race | `392c3703` | 5 runs alone, 0 failed (was 1 in 3) |
| B-224, B-225 entered; first integration checks recorded | `9affe6c9`, `dd9c20f7`, `95cdb5ad` | VERIFICATION.md, "Run 3 integration, first steps" |

## Branches not yet merged (all committed, working trees clean; review, test, merge in this order)

Each was implemented and tested on its own branch; none has a finished full `:ui:jvmTest` (each started one in the background as the session ended: read its log for counts, or re-run). Merge order: glow, gridfocus, home12, volume-ui2, then sidebar (sidebar and glow both touch `RefluxApp.kt`; home12 and glow both touch `Controls.kt` in different places). After all merges, one full `./gradlew :ui:jvmTest :library:jvmTest :desktop:app:test` and detekt. (Corrected 2026-12-17: the gate `check` runs is `detektMetadataMain` for the multiplatform modules and `detekt` for the JVM ones, as `build.gradle.kts` says; the `detektJvmMain` tasks named here before are not part of it and carry no baseline.)

| Worktree, branch | Commits | Done and tested | Owed |
| --- | --- | --- | --- |
| ~~`glow`~~ merged above; row kept for its history: `fix/run3-focus-glow` (B-219, B-220) | `1dcd2180`, `eedfe877`, `4dc9de67` | Glow: six flat-alpha outlines replaced by 1-px bands on grown outlines with an S-curve, cached per size; `FocusGlowTest` 2 failed before, pass after. Room: `FocusRoom` 22 dp and `focusRoom()` on the scrolling rows and lists; `FocusRoomTest` failed before (TV rail), passes after (not re-run after the last exemption). Renders: `scratchpad\glow\before`, `after`, `compare-*` | CollisionAudit, CollisionAuditDevices, DetailsArrivalFocus, Navigation and layout tests after the change; a test for the tab row's ends; Fire TV look and frame cost (about 32 strokes while the glow animates, against 6) |
| `gridfocus`, `fix/run3-grid-focus` (B-222, B-223) | `dd447e51`, `061fd274` | B-222: Down in a grid before the previous move's cards were placed landed on unplaced cards; `GridMoves` moves by the laid-out column count. B-223: Select and Back count as a controller's keys off a TV, so the phone's layout turns directional, posters grow 15 % and 3 columns become 2; the chosen card is now kept in view and refocused (the column change itself kept as designed). `GridFocusKeptTest` 2 of 3 failed before, 3 pass after; 68 tests of the affected classes pass. **Fire TV (physical): three bursts of 8 Down kept the 5th column; 30 Down ended on the short last row as intended** | Phone walk upright and on its side (the phone was in use: Instagram in front; nothing run); full suite (log `scratchpad\gridfocus\full.log`) |
| `home12`, `feat/run3-home12` (HOME-12, D-61 to D-72) | `e0f3eeb2`, `947133f6`, `0464ec11`, `c2ab0031`, `2115533a` | Recommended order (explicit list), READY titled Highly Rated Unwatched, Hidden Gems 8.0 with a weighted daily shuffle, no line under row headings (kept for screen readers), layout v2 with the v1 migration at start (idempotent), editor's two restore actions, New Episodes as episode cards (16:9 still, the show's poster when none). `:library:jvmTest` 470, 0 failed; `HomeLayoutMigrationTest` 11, `NewEpisodesRowTest` 4, `HomeEditorUiTest` 4, `HomeNewEpisodesUiTest` 2 pass. Renders: `scratchpad\home12\` | Full `:ui:jvmTest` (the `DownloadsRendersTest` timeout is a race in that test, independent of home12, fixed in `392c3703`; `HomeChoicesTest` fixed in `2115533a`, not re-run); detekt; editor by keyboard and controller off a television (a gap against D-70); D-69 reconciled with the criteria text (8.0) |
| `volume-ui2`, `feat/run3-volume-ui-2` (D-59 refinement) | `5b429e6a` | Wheel over the speaker button: 2 % a notch, touchpad deltas accumulated, consumed; elsewhere in the player the wheel stays volume at 5 %. Left vertical indicator removed; bottom-right speaker and bar with no background (a dark edge for legibility), 1.2 s, one instance, absent with the controls or the overlay, at least 96 dp up and clear of subtitles and Skip intro. `VolumeUiTest` 14 pass; targeted set, detekt and `:desktop:app:test` pass. Renders: `scratchpad\volume2\before`, `after` | Full suite (log `/tmp/v2g.txt` in its shell); look at the dark-frame renders after the last edge tweak; a purpose-drawn low-volume glyph; touch on the overlay; real Windows window (only when the developer says the PC is free, with a scratch `LOCALAPPDATA`) |
| `sidebar`, `feat/run3-sidebar` (UX-30, D-67) | `a009bad6`, `2bdbed73`, `7836f6a4` | A flat surface column from x = 0 with a hairline, glass and shade removed on desktop, tablet and TV; pages begin at the column; TV rail 64 dp at rest, opens flat to 216 dp over the page without moving it; phone unchanged (its landscape compact rail keeps its glass card: ask the developer whether it should be flat too). `SidebarLayoutTest`, `SidebarFrameCostTest` (JVM: TV rail open and close about 35 % cheaper), `SidebarRendersTest`. AC-UX-30-1 to 8 written | Full suite (`CollectionsUiTest.aCollectionIsListedOpenedArrangedRenamedAndDeletedWithUndo` fails on this branch alone, passes at `f5dac112`: the test waits on the library's data, then presses a control by a name the page has not drawn yet; its waits to be fixed after the merge; VERIFICATION.md); replace `FocusRoomTest`'s exemption of the desktop and tablet sidebar (written for the glass panel) with checks of the solid column; detekt and unused imports in `RefluxApp.kt`; re-render after the last tweaks and look; `SidebarLayoutTest` after the compact-rail restore; Fire TV frame cost; tracker entry |

## Waiting on the developer

- **Windows library:** ~~waiting~~ **restored on 2026-12-16 at the developer's request.**
  - Beta 3 runs on a verified copy of `library.db.format-8-1797406444301.backup` (format 8).
  - The format-10 library is kept as `library.format-10.preserved-2026-12-16.db` (with `-wal`, `-shm`) and in `C:\Users\rifaq\AppData\Local\Reflux-recovery-2026-12-16\`. Nothing was deleted.
  - Leave all these files alone.
  - Any desktop run sets `LOCALAPPDATA` to a scratch folder.
- **B-218:** the Movies | TV Shows | Collections selector: alternatives to render and present; no redesign without approval.
- **AC-UX-29-2 (50 ms, D-64):** measurement on the Fire TV not yet made; no change to the criterion without the developer.
- **B-203:** overlap, after-release and burst behaviour not confirmed by ear; timing owed.

## Open issues found this session

(2026-12-17: B-224 to B-228 fixed (automated) on `fix/run3-regression`; see the tracker.) B-224 (Recently Added holds works older than seven days and works without a usable date: AC-HOME-02-5 and -6, which Run 2's closure took as met by the hero's rule) and B-225 (the hero moves on by itself while it has focus: AC-HOME-06-10), both found by new tests on `test/run3-home-criteria` (`cdfc8263`, not merged: its two failing tests are merged with their fixes); B-221 (Fire TV lag while a direction is held: debug-build numbers recorded, release-compiled build to measure), B-222 and B-223 (grid focus: fix on `fix/run3-grid-focus`), B-219 and B-220 (glow), B-218 (selector), B-216 (More Like This, Run 3).

## Devices at the checkpoint

- **Fire TV Stick 4K Plus:** the grid-focus implementer's debug build (the tree that became `dd447e51`) installed after `e015797a`; left on the Amazon launcher. Reinstall from the merged branch before the next check.
- **Nothing Phone (2a):** in the developer's use (Instagram in front at the last check); nothing installed or run since the walk; rotation 0/0.
- **Xiaomi Pad 7:** on its launcher; debug build of `fef3e523`.
- **Windows PC:** master volume 50 %, not muted; installed Reflux closed; the library as above.
- **Linux:** WSL2 only; native desktop sessions deferred to Beta 4's final testing on fresh VMs (D-76). Docker was not running.

## Next actions, in order

1. Merge gridfocus, home12, volume-ui2 and sidebar in that order, each reviewed and its tests run one at a time (glow is merged); after the sidebar, the collections test's waits and `FocusRoomTest`'s sidebar checks; then the full `:ui:jvmTest :library:jvmTest :desktop:app:test` and detekt, and the counts in VERIFICATION.md. Then fix B-224 and B-225 and merge `test/run3-home-criteria` with them.
2. Install on the Fire TV and the phone; re-run `RunTwoFindingsWalkOnDeviceTest` on the phone (upright and on its side) and the Pad 7; the Fire TV grid bursts; Home without subtitles.
3. B-221 and AC-UX-29-2 on the Fire TV with a release-compiled build (`-Preflux.measured=true`).
4. B-218 alternatives as renders.
5. Remaining Run 3 workstreams in the plan's order (S1, N, H3, C, then Phases 5 to 8); the remaining Run 2 criteria in RUN-2-REMEDIATION.md.
6. Stage C full regression (`tools/fullrun.sh`, the complete interface suite, `./gradlew check`), then Stage D (Run 4 research) and E (handoff).

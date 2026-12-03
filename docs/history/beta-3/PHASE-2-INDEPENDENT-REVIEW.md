> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phase 2 independent review (72bc3dd..14da951, and the uncommitted MOTION.md)

Method: reading only. Nothing was built or run, so "confirmed" means the path was traced in the source, not seen on a screen. Paths are in C:\Users\rifaq\Documents\Projects\reflux; `ui/` is `ui/src/commonMain/kotlin/dev/reflux/ui/`, `test/` is `ui/src/jvmTest/kotlin/dev/reflux/ui/`.

## Findings

### Focus (B2-018)

**P1. High, confirmed defect (regression).** `ui/RefluxApp.kt:192, 282-289, 383, 400-404, 407-416`. The ten-second wait also covers pages whose start is scrolled off and so never comes. `initialFocus` is withdrawn when its lazy item is disposed (`Focus.kt:191`); the start is the first grid item (`BrowseScreen.kt:138`), Home's hero, Settings' first row, Sources' "Add media", the first download.
- (a) Scroll Movies or Home well down with the wheel or a finger, then press Down on a controller or keyboard. Nothing has focus, the start is not composed: the press waits 10 s (was 30 frames, about 0.5 s at 60 Hz).
- (b) Scroll Settings down, leave, come back by the bumpers or the sidebar. The scroll is restored, the first row is not composed, `rail.enterPage` holds a disposed requester, and Settings' rows have no focus return (only About). Right from the sidebar is dead for 10 s (was about 1.5 s); by the bumpers every direction is. A television shares the path: its own effects give up after 30 frames.
- Every press cancels and restarts the wait (line 383), so someone who keeps pressing or holds the stick never reaches the fallback; before, the first wait ran out by itself. A page with nothing focusable behaves the same.

No test scrolls the start away. The wait should apply only while the page is still being read.

**P2. Medium, confirmed by reading (frame order not run).** `ui/RefluxApp.kt:402` with `:461`. In the no-focus branch the guard is `navigator.current != entry.screen`, but composition sets `entry.screen = navigator.current` on every change, so after one recomposition it compares a value with itself. Another page does not end the wait, contrary to the comment at 187-191. Scenario: an arrow pressed while Home reads, then Search chosen by finger or mouse within 10 s: focus goes to Search's field unasked. The other branch captures `page` and is sound. The window was 0.5 s.

**P3. Medium, possible risk.** Same place. Only `moveFocus` cancels the wait. Select, Back, Y, X, a click, a touch, a modality change, an open panel and the player do not, and neither branch looks at them; `inert()` (`Accessibility.kt:32`) clears semantics only, so a page behind can take focus. A panel or player that has taken focus does end it (`hasFocus`, `inChrome`); one that has not (opened by pointer; a launcher card) does not.

**P4. Low, confirmed.** `moveFocus` returns true while merely waiting, so a press that moved nothing gives the move rumble and the move tick (`AppState.kt:317`, `heard`).

**P5. Medium, missing evidence.** The plan and ACCEPTANCE-TEST-MATRIX ask for 100 repeats and delays × input kinds × after playback × sidebar state, each cell at least 10 times. `HomeEntryMatrixTest` runs 18 + 15 + 8 cells once, D-pad only, no after-playback, stick, key, remote or television. See all is not among its places, yet MOTION.md cites it for "See all, found again". `aViewerWhoMovesOnIsNotPulledIn` covers only another direction press.

**P6. Low, test weakened.** `test/HomeFocusTest.kt:85`: `awaitText("Recently Added")` became "any scrollable right of x=200", which the leaving page satisfies at once, so it no longer waits for Home. The final assertion is unchanged.

Not refuted: hero, See all and wide-card keys are unique; every focusable on a populated Home records where focus is, so B-076's condition holds; B-062 (a disabled Play falls to Details); See all's Down and its row's Up.

### Cards (B2-017, B2-019)

**P7. Low, confirmed defect.** `ui/components/Focus.kt`, `BringsAllIntoViewElement.equals` is true for every instance, so `update()` never runs and the node keeps its first lambda, which captured the first `reach` (`Artwork.kt:352-353`). Composed under touch (scale 1.0, about 6 dp) then used with a controller (1.08, about 16 dp): about 10 dp short, more than the 8 dp allowance. From a mouse it is about 6.6 dp short, inside it, so tests can pass. Also stale after a resize.

**P8. Informational.** No recursion (the one-argument `bringIntoView` starts at the ancestor); rows and television placement keep their rules; oversize cards show their beginning. The wide card is one accessibility stop, its ring encloses its words, and its words are now pressable. Its own lift and ring (about 12 dp) are not brought into view (allowance 8).

**P9. Low, missing evidence.** `CardFocusTest` lacks touch to controller, missing artwork, rapid focus, hover while focused and reduced motion. `nothingIsScrolledThatWasAlreadyInSight` ends in a loose OR that hardly bounds over-scroll, and the walk skips (`continue`) whatever is not recognised as a card. Its frame-by-frame checks of the wide card are sound and would fail on the old code.

### Keyboard and PIN (B2-013, B2-014)

**P10. Medium, confirmed regression.** `ui/components/RefluxKeyboard.kt:182`. A phone's layout with a controller now has no hints: the row is gone and `!phone` removes the key marks, while the page's hints step aside (`RefluxApp.kt:946`). The PIN pad has no Close key or mark, so B is named nowhere on any size.

**P11. Low, possible defect (arithmetic, not a render).** PIN keys are one unit: 56 dp net on a television, 64 at a desk. "X Erase" needs about 18 + 7 + 41 = 66 dp on a television (15 sp × 1.1), so the word is cut. Large text worsens it.

**P12. Medium, test quality.** `test/TypingWalkTest.kt`: the D5 check `assertEquals(chosen, app.keyboard?.chosen ?: chosen)` passes if the keyboard closed; that the key reached the field is never asserted and the text is then overwritten (`app.searchQuery = "dune"`). "The field is not shown twice" counts one exact tag and passes if the tag differs. The PIN "keyboard" case uses `performTextInput`, not keys. No remote walk on television.

**P13. Informational.** Rows are whole, neighbours consistent, Close is `Outcome.HIDE` (text kept), the address keeps `http://` and `.com`. `KeyboardLayoutsTest` and `KeyboardSessionTest` follow the design and are not weaker. PIN security is untouched.

**P14. Medium, documentation error.** `docs/product/INPUT_MODEL.md:112-122` still gives the old bottom row, "Start: done", "the keyboard's own hints name them all" and the old width. DECISIONS.md has no keyboard design entry, which spec section 13 requires.

### Menu sounds (F-007)

**P15. High, confirmed defect.** Arrow keys on a computer are silent. `core/.../InputModality.kt` `keyPressed` gives `KEYBOARD` for arrows off a television; `menusAreHeard()` (`AppState.kt`) needs `DIRECTIONAL`. Settings, SOUND.md and CHANGELOG all promise them. No test presses an arrow key.

**P16. Medium, confirmed defect.** A remote's OK is silent while browsing: `AppState.kt:1225` returns false for a key's SELECT before `dispatch` (the toolkit clicks it), so no Open or Confirm, while Back plays Close. SOUND.md says a remote is heard. Tests use only `onGamepadButton`.

**P17. Low, confirmed defect.** The Reflux keyboard's edge is not silent: `typeOnKeyboard` returns true for `Outcome.EDGE` (`AppState.kt:1113-1116`), so a move tick plays.

**P18. Low, confirmed defect.** `DesktopSounds.run`: a sound offered after the last poll timed out, while the worker drains and closes, finds it alive; nobody reads it and it plays with the next sound. Two queued sounds also play one after another, up to about 300 ms late. SOUND.md says "never queued".

**P19. Medium, possible risk and missing evidence.** The desktop success path is untested (the one test covers a throwing opener) and nobody has heard any platform. On Linux with the sound server away, ALSA's default may be the card itself, held 2.5 s after the last sound: pressing Play then competes with libmpv (B-108's situation). On Android a track stays 10 s; effect on compressed passthrough is unmeasured. `catch (Exception)` misses a linkage error.

**P20. Low, confirmed.** PCM is synthesised on the UI thread at each sound's first use (up to 14,400 pow/sin/exp steps; unmeasured on a Fire TV). Sounds are on until the setting is read, so one can play at start for someone who turned them off. Closing the mini-player by RT or a hold, and actions that finish later (Play, choosing a profile), give no Open or Close. "Nothing beside another sound" holds for MOVE only.

**P21. Low, possible risk.** `AndroidPlatform` is made per Activity (`MainActivity.kt:172`) and the executor is never shut down, so re-creation can leave a thread; `configChanges` makes it rare.

**P22. Low, test quality.** "A mouse and a finger hear nothing" partly uses `app.go`, which cannot sound by any path. `aRefusalIsHeard` injects a controller signal. The scan for other players omits `MediaPlayer`, `Ringtone`, `ToneGenerator` and `Clip`.

### Motion (F-008)

**P23. Medium, confirmed regression (consequences traced).** `pageTransition`: the leaving page's slide or scale uses `pageEnter` (320 ms), so it stays composed 320 ms (was 140) though invisible from 120. `inert(leaving)` clears semantics only, so for about 200 ms an invisible page holds focus and can be clicked wherever the arriving page has nothing of its own to take the click (a loader; Sources returns nothing until read). A second quick click on another poster opens that too; a D-pad press moves among the leaving page's cards (B-072's hazard, longer). The test checks only the fade's length.

**P24. Medium, confirmed defect.** `relation()` and `PageRelation.of`: `flow` is true for any move from AddSource or Connect to a shallower Home. From Home's empty state (`HomeScreen.kt:419`) Back from AddSource, or abandoning either page for Home by the sidebar, plays Arrival as if something had been added. A real success begun from Sources leaves to Sources (`AppState.kt:600`) and plays Back. The test pins only AddSource(3) to Home(1).

**P25. Low, confirmed.** Movies > Details (depth 3) to Settings (2) by the sidebar is Back; Home > Details (2) to Movies (2) is Across. MOTION.md says Back is "out of it" and Across is between the lists.

**P26. Low, confirmed.** `ArtworkConnection.kt`: with motion reduced `Animatable(0f)` is drawn once at the card's place before the 0 ms tween ends, a one-frame jump. The reduced-motion test does not open from a card, and its `pageTransition` loop asserts nothing.

**P27. Low, confirmed.** The poster starts from `boundsInRoot` (clipped): a partly visible card gives a squashed poster. Its own place is read while the page is scaled from 0.96 and is not re-read per frame, so the two motions compound. Staleness is bounded (item match, 700 ms, once).

**P28. Low, confirmed.** "The sidebar and the page are moved by one thing": the Back bar (`RefluxApp.kt:742`) and what floats at `:825` still use `layout.navigationWidthDp` and jump. They are two animations of one spec. `LocalChromeInsets` changes every frame for 220 ms, recomposing pages; unmeasured. On a change of navigation kind the page snaps while the rail (`:1024`) still animates.

**P29. Low, documentation stronger than evidence (MOTION.md).** "Layout and focus are where they will be from the first frame" is false for the sidebar's width. "Tested by" names suites that do not test the motion (`VisualSystemTest` for a resize, `HomeEntryMatrixTest` for See all; `PageMotionTest` only checks a relation for Settings, Sources and Details to Details). The counts (30, 16, 14) are right and the suites named (those checked) exist. It says plainly that nobody has judged it by eye.

**P30. Medium, documentation error.** `docs/product/DESIGN.md:92-105` still says a page leaving is `focusChange` and a television's pages "fade in place", with none of the new values. `VisualSystemTest` keeps that message though a television page now scales.

**P31. Low, possible risk.** Panels now scale over a docked native picture (Linux shape, Windows). Whether the cut-out follows a draw-scale each frame is untested.

**P32. Informational.** `contentKey = destination` with `PageAt`: the same destination at another depth replaces its entry; no duplicate saveable state. `MotionPolicy.reduced` is read when a spec is made; only the first composition can be wrong.

### Rumble (F-006) and records

**P33. Informational.** F-006 is right both ways; only "on" is on; the tests would fail on the old default. `HapticsTest` and `ControllerFeelTest` are adapted, not weakened.

**P34. Medium, documentation error.** The range changes neither the register, the tracker nor VERIFICATION.md; the work records of B2-013, 014, 017, 018, 019 and F-006 to F-008 are empty though PHASE-STATUS cites "Register, tracker", and CLAUDE.md calls that incomplete work. "7 of 18, 9 of 15, 126 of 267, none of 278" exist only in a commit message.

**P35. Low, documentation error.** CHANGELOG: Home takes a Right "however long your library takes": it is ten seconds. "Each button shown on the key it presses ... The PIN pad too": Close is not, and a phone shows none. F-008 has no line.

**P36. Medium, missing evidence.** No emulator, controller, TalkBack or device walk and no before and after render is recorded for any item in this range. Spec sections 5, 7, 11 and 15 require them.

## Verdicts

| Item | Verdict |
| --- | --- |
| F-006 rumble | **Accept** |
| B2-018 Home focus | **Not yet.** The cause (frames, missing return points) is addressed; P1 is a High regression, P2 and P3 allow stolen focus, evidence is short (P5) |
| B2-017 labels | **Accept in source, fix P7**; emulator evidence pending |
| B2-019 wide card | **Accept in source**; emulator and edge cases pending |
| B2-013 keyboard | **Not yet.** The listed keys are met; P10, P12, P14; walks, renders and the owner's look pending |
| B2-014 PIN pad | **Not yet.** P10 (Close unnamed), P11; evidence pending; security untouched |
| F-007 sounds | **Not yet.** P15 (High), P16, P17 contradict what it says; P18, P19 open |
| F-008 motion | **Not yet.** P23, P24; P26 to P28 small; documents overstate (P29, P30) |
| Records | **Incomplete** (P34) |

Counts: Critical 0; High 2 (P1, P15); Medium 13 (P2, P3, P5, P10, P12, P14, P16, P19, P23, P24, P30, P34, P36); the rest Low or Informational.

# Second reading (8e60318, reading only; nothing run)

| Finding | Status |
| --- | --- |
| P1 | Closed for a page scrolled off its start. Open for a page with nothing focusable: see Q1 |
| P2 | Closed |
| P3 | Closed |
| P4 | **Open**: the wait still returns true, also for each repeat |
| P6 | Partly: the new wait passes as soon as the leaving page is inert, before Home is read; the final assertion is strict, so the worst case is a false failure |
| P7 | Closed |
| P10 | Closed (Q5 is cosmetic) |
| P12 | Partly: the keyboard must stay open and the tag prefix is right; that the physical key arrives is still not asserted (length 0 passes), PIN "keyboard" is still performTextInput, no remote walk |
| P14 | Closed |
| P15 | Closed |
| P16 | Partly: see Q2; no test presses DPAD_CENTER on a television |
| P17 | Closed |
| P18 | Closed (a stranded sound is dropped); see Q4 |
| P20 | Partly: synthesis and the early sound closed; RT or hold close and later actions unchanged |
| P22 | Partly: the scan is wider; the mouse and refusal tests are unchanged |
| P23 | Closed in source; no test of how long a leaving page stays |
| P24 | Closed |
| P25 | Closed |
| P26 | Closed in source; no test opens a card with motion reduced |
| P27 | Partly: the squash is closed; the poster's travel still compounds with the page's scale |
| P29, P30, P35 | Closed |

New: Q1 Medium, Q2 Medium, Q3 Low, Q4 Low, Q5 Low, Q6 Low, Q7 Informational (in the hand-back message).

# Third reading (6b3629b, 11ea7c6; reading only, nothing run)

Q1 closed for Left, other directions still wait (as the disposition says). Q2, Q3, Q5 closed. Q4 closed in source, untested. P4 closed for the waiting press, with a new fault (R2). P16 closed but for a text field (R3). Q6, Q7, P12, P22, P27 as before.

- R1 High, confirmed by trace for a desktop (missed in the first two readings; from b57c0fc, not from 6b3629b): the PIN question and "Who's watching?" are held for ten seconds. Details in the hand-back.
- R2 Medium, confirmed: moveWaits is left true after a wait lands; Select's Confirm and every sound on the Reflux keyboard are silent until the next page move.
- R3 Low, confirmed: a remote's OK on a text field opens the keyboard silently (TextEntry.kt's own key handler, not Pressable).
- R4 Low, possible: with a panel opened by the mouse and nothing focused, Left now goes to the rail behind it.
- R5 Low, test weakness: frames of any hz are 16 ms of the test's clock; a slow machine now draws fewer.
- R6 Low, documentation.

# RC 1 Part 2, Phase One: result and handover

Phase One of [RC 1 Part 2](PART-2.md#phases) covers sections A (settings and profiles), B (the player's lists), C (the Search keyboard's placement, and the keyboard and PIN pad), and the UI tests for them. This report is the handover to Phase Two. Issue states live in the [tracker](../../../BETA-BUG-TRACKER.md); test runs and their environments are in [VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-phase-one-2026-12-04). Neither is repeated here beyond what the handover needs.

## 1. Commits

| | Commit |
| --- | --- |
| Start (`rc-1` and `origin/rc-1`, clean tree) | `11a182a` docs: record hosted CI for RC 1 Part 1 |
| A | `39a0835` feat(ui): give each setting one home and return phones to Profile |
| A, follow-up | `e727140` fix(ui): keep a phone's Profile links above the profile's settings |
| B | `9c20b15` feat(player): browse the season, move playback details behind Advanced |
| C | `1a328ff` fix(ui): keep the PIN gate above its pad; measure keyboard placement |
| Tests | `2a0f0c9` test(ui): follow the settings' new homes in navigation and Quick View tests |
| Documentation | "docs: record RC 1 Part 2 Phase One", the commit that adds this report |
| End | That documentation commit, pushed to `origin/rc-1` |

The version is unchanged (`0.9.0-beta.3`); no tag, build or release was made.

## 2. What was implemented

### A. Settings and profile experience

- **One home for each setting.** Settings holds the device's and Reflux's settings: online metadata, interface haptics, menu sounds, controller rumble, Media Atmosphere, and About. The open profile's own settings (name, PIN, clearing its watch history) moved to its Profile page, under "<name>'s settings" ("Your settings" with one profile), beside switching (choosing another row) and "Log out of <name>".
- **Duplicates removed.** Settings' Switch profile and Log out rows; the open profile's own Manage menu (Rename, Change PIN). Another profile's row keeps its menu, which only deletes it.
- **Nested Back on a phone.** Downloads, Sources and Settings chosen on a phone's Profile page open above it (`Navigator.nest`, `AppState.openUtility`); Back, from them and from what they open (About), unwinds one step at a time to Profile and then Home, with Profile's scroll position and focused link kept. Chosen from the navigation they are sections as before. On a phone the links come before the profile's own settings so they are in sight.
- **Reviewed per form factor.** Sidebar and rail layouts reach the utility area from the navigation, and Profile shows no links there; a television's Profile is a rail section. No V1.5 behaviour (guest mode, per-profile visibility) was added. Defaults and PIN security are unchanged.
- **Specifications:** NAVIGATION.md, sections 1 to 3; WATCH_STATE.md ("Switching and logging out").

### B. Player UX

- **Lists:** Episodes, Chapters, Audio, Subtitles, Speed and Advanced, with tabs grouped (what to watch; how it sounds and reads; Advanced).
- **Playback details** are no longer an ordinary list or tab. They are the one row of **Advanced**, the last tab, and open as their own panel with "Back to Advanced". Every input reaches them the same way, with no setting: pointer, keyboard (`O`, arrows, Enter, Escape), controller (Y, D-pad, A, B), remote (Down, Right, OK, Back), touch. The report's contents are unchanged. Of PART-2's two candidates, (2) the secondary entry was built and tested; (1) holding the lists' input was evaluated and not built, because remotes without a Menu key would have no route. The support report keeps its copy of the last playback's report; no link was added, since the player route needs none.
- **Episode browser:** the playing season's episodes, the current one marked "Playing" and selected, watched ones "Watched"; a season line ("Change season") lists the seasons; Back steps out of the season list. Next Episode, Up Next and autoplay are unchanged.
- **Phone bar:** Next episode, Episodes, Subtitles, More, Fullscreen. Previous moved into the episode browser. Tablet and desk keep a button per list.
- **Speed by touch:** a grid of chips, four to a row, fitting upright and sideways.
- **Chapter-skip audit:** visibility (the whole chapter, controls shown or not; aside for lists and Up Next), focus and remote (Up takes it), names, credits and Up Next (skipping credits reaches the end; Up Next's countdown runs from there). Fixed: [B-132](../../../BETA-BUG-TRACKER.md#b-132), [B-133](../../../BETA-BUG-TRACKER.md#b-133). Recorded, not changed: a desk keyboard has no key for the offer (a pointer's button). No intro detection.
- **Specifications:** PLAYBACK.md, section 19 (new) and section 9's wording; INPUT_MODEL.md (the player's up and down with a controller on a desk; the remote's route to the details).

### C. Keyboard and PIN pad

- **C1:** a test-only prototype of the keyboard under its field (`KeyboardPlacement.BELOW_FIELD`, `AppState.keyboardPlacement`, set only by `KeyboardPlacementTest`); the product stays docked. Comparison in section 5.
- **C2:** B2-013 and B2-014 measured against every recorded requirement; one objective gap fixed, [B-134](../../../BETA-BUG-TRACKER.md#b-134) (the gate keeps its field and buttons above the PIN pad). Section 6.
- **PART-2.md** now names C1 and C2 and includes B2-013 and B2-014, correcting the earlier scope mismatch.

## 3. Tests run

All results come from the **Windows 11 development machine (physical)**, run in the Compose desktop harness with simulated input. Full commands and every failure seen on the way are in [VERIFICATION.md](../../../verification/VERIFICATION.md#rc-1-part-2-phase-one-2026-12-04).

| Command | Result |
| --- | --- |
| `./gradlew :ui:jvmTest --tests "*UtilityNavigationTest*" --tests "*PanelFocusTest*" --tests "*ProfilesUiTest*" --tests "*ProfileSecurityTest*" --tests "*AboutUiTest*" --tests "*InteractionContractTest*" --rerun` | 50 tests pass, after 8 tests asserting the old Settings rows were rewritten to the new structure |
| `./gradlew :ui:jvmTest --tests "*PlayerMenusTest*" --tests "*HandheldLayoutTest*" --rerun` | 15 pass |
| `./gradlew :ui:jvmTest` over the 12 player classes (PointerTest, DirectionalInputTest, AccessibilityTest, TelevisionTest, ScreensTest, PlayerChromeLayoutTest, PlayerM10Test, PresentationTest, MiniPlayerTest, HintsTest, TrickplayUiTest, ChromeModelTest) | 190 pass; the first run's 5 `NoClassDefFoundError`s were environmental (a concurrent compile), and 2 tests of the old Episodes list were rewritten |
| `./gradlew :ui:jvmTest --tests "*PlaybackSessionTest*" --tests "*PlayerControlsTest*"`; `:core:jvmTest --tests "*SkipSegmentsTest*"` | 49, 7 and 3 pass |
| `./gradlew :ui:jvmTest` over the 14 keyboard, PIN and profile classes | 89 pass |
| `./gradlew :ui:jvmTest --tests "*KeyboardPlacementTest*" -Preflux.screenshots=<dir>` | Passes; section 5's table |
| `./gradlew :android:app:compileDebugAndroidTestKotlin` | Exit 0 (compiled, not run) |
| `python -I tools/docs/check_links.py` | 1,546 links, 0 broken |
| `./gradlew check --rerun-tasks --continue` (on `1a328ff`) | 1,893 tests, 44 skipped; failed only on 3 UI tests of the old Settings structure, which were updated in `2a0f0c9` and then passed (VERIFICATION.md); every other module and detekt passed |
| `./gradlew :ui:jvmTest --rerun --continue` (after the update) | 667 tests, 2 skipped, 1 failed: `HomeEntryMatrixTest` over its 700 ms wall-clock budget by 11 ms in one cell, with focus correct; passed twice in isolation and in the full check. Filed as [B-135](../../../BETA-BUG-TRACKER.md#b-135), budget not loosened |

**Each fix's test failed before the fix:** B-132 and B-133 (their tests); B-134 and section A's nested Back (by negative control, with the change taken out).

## 4. Documentation and tracker

- **Specifications:** NAVIGATION.md, WATCH_STATE.md, PLAYBACK.md, INPUT_MODEL.md.
- **Plans:** PART-2.md ("Phases"; results under A, B, C, G; C split into C1 and C2), the RC 1 README (status, R2a and R2b, open decisions), ROADMAP.md ("Where Reflux is" and the RC 1 rows).
- **Decisions:** DECISIONS.md, 2026-12-04, "RC 1 Part 2, Phase One".
- **Tracker:** new [B-132](../../../BETA-BUG-TRACKER.md#b-132), [B-133](../../../BETA-BUG-TRACKER.md#b-133), [B-134](../../../BETA-BUG-TRACKER.md#b-134), all fixed in source with automated evidence, and [B-135](../../../BETA-BUG-TRACKER.md#b-135), a test-timing intermittent seen once; B2-013, B2-014 and OD-4 rows updated, still open; the next free ID is **B-136**. Work records added under B2-013 and B2-014 in the [register](../../../history/beta-3/PERSONAL-BUG-REGISTER.md#b2-013).
- **CHANGELOG.md**, Unreleased.
- **VERIFICATION.md**, "RC 1 Part 2, Phase One".

## 5. C1: keyboard placement

**Method.** `KeyboardPlacementTest` opens the same keyboard in both placements, with a controller, in 16 cases, and measures what stays in sight. Both placements use the same keys, focus model and buttons; only the panel's position differs. "Under the field" puts the panel's top 8 dp under the field, and moves it up only as far as it must to stay in the window. Search queries "the" over the test library, which finds 4 results: one film and three episodes. A result counts as "not covered" when at most a quarter of it is under the panel. Reproduce with `./gradlew :ui:jvmTest --tests "*KeyboardPlacementTest*" -Preflux.screenshots=<dir>`; the table is written to `ui/build/keyboard-placement.md`. Selected renders are in [docs/verification/rc-1-part-2-phase-one/](../../../verification/rc-1-part-2-phase-one/). Results come from the Compose harness on Windows, not from a device.

| Case | Placement | Panel (dp) | Window not covered | Field in sight | Filters in sight | Results on screen | Results not covered | First result in sight | Completions |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| search-desk | docked | 692 × 284 at y 604 | 68% | yes | yes | 4 | 1 | yes | 1 |
| search-desk | under the field | 692 × 284 at y 118 | 68% | yes | no | 4 | 4 | yes | 1 |
| search-desk-small | docked | 692 × 284 at y 344 | 55% | yes | yes | 1 | 0 | no | 1 |
| search-desk-small | under the field | 692 × 284 at y 118 | 55% | yes | no | 1 | 0 | no | 1 |
| search-tablet | docked | 692 × 284 at y 504 | 64% | yes | yes | 4 | 0 | no | 1 |
| search-tablet | under the field | 692 × 284 at y 118 | 64% | yes | no | 4 | 3 | no | 1 |
| search-tablet-rail | docked | 692 × 284 at y 304 | 52% | yes | yes | 1 | 0 | no | 1 |
| search-tablet-rail | under the field | 692 × 284 at y 118 | 52% | yes | no | 1 | 0 | no | 1 |
| search-phone | docked | 388 × 364 at y 539 | 60% | yes | yes | 3 | 1 | yes | 1 |
| search-phone | under the field | 388 × 364 at y 70 | 60% | yes | no | 3 | 2 | no | 1 |
| search-phone-sideways | docked | 692 × 397 at y 3 | 3% | no | no | 1 | 0 | no | 1 |
| search-phone-sideways | under the field | 692 × 397 at y 3 | 3% | no | no | 1 | 0 | no | 1 |
| search-tv | docked | 620 × 266 at y 262 | 50% | yes | yes | 1 | 0 | no | 1 |
| search-tv | under the field | 620 × 266 at y 89 | 50% | yes | no | 1 | 0 | no | 1 |
| search-desk-large-text | docked | 1028 × 294 at y 594 | 67% | yes | yes | 4 | 1 | yes | 1 |
| search-desk-large-text | under the field | 1028 × 294 at y 124 | 67% | yes | no | 4 | 3 | no | 1 |
| search-tv-large-text | docked | 920 × 302 at y 226 | 44% | yes | yes | 1 | 0 | no | 1 |
| search-tv-large-text | under the field | 920 × 302 at y 96 | 44% | yes | no | 1 | 0 | no | 1 |
| sign-in-first-field-desk | docked | 692 × 242 at y 646 | 73% | yes | – | – | – | – | 0 |
| sign-in-first-field-desk | under the field | 692 × 242 at y 245 | 73% | yes | – | – | – | – | 0 |
| sign-in-last-field-desk | docked | 692 × 242 at y 646 | 73% | yes | – | – | – | – | 0 |
| sign-in-last-field-desk | under the field | 692 × 242 at y 435 | 73% | yes | – | – | – | – | 0 |
| sign-in-last-field-tv | docked | 620 × 285 at y 243 | 47% | no | – | – | – | – | 0 |
| sign-in-last-field-tv | under the field | 620 × 285 at y 243 | 47% | no | – | – | – | – | 0 |
| sign-in-last-field-phone | docked | 388 × 322 at y 581 | 64% | yes | – | – | – | – | 0 |
| sign-in-last-field-phone | under the field | 388 × 322 at y 467 | 64% | yes | – | – | – | – | 0 |
| pin-desk | docked | 224 × 294 at y 594 | 67% | yes | – | – | – | – | 0 |
| pin-desk | under the field | 224 × 294 at y 511 | 67% | yes | – | – | – | – | 0 |
| pin-tv | docked | 200 × 264 at y 264 | 51% | yes | – | – | – | – | 0 |
| pin-tv | under the field | 200 × 327 at y 201 | 39% | no | – | – | – | – | 0 |
| pin-phone | docked | 248 × 318 at y 585 | 65% | yes | – | – | – | – | 0 |
| pin-phone | under the field | 248 × 318 at y 518 | 65% | yes | – | – | – | – | 0 |

**What the comparison shows.**

- **Results.** Under the field, the panel always covers Search's filters (All, Movies, Shows), and usually the first result too: on a phone, a tablet, and a desk with large text. Docked, the filters are always in sight, and so is the first result at a desk and on a phone. Under the field leaves more results uncovered at a desk (4 against 1) and on a tablet (3 against 0), but those are the later ones: the first row is the one hidden.
- **Television and short windows.** At 960 × 540, at 1024 × 640 and at the rail width, neither placement leaves a result uncovered: the panel is half the window or more. Sideways on a phone, the panel covers 97% of the window either way, and the field is repeated in it.
- **Suggestions.** The keyboard's completions are inside the panel, so both placements show them equally.
- **Focus, controller and remote.** These are the same in both. The keyboard takes every direction, confirm and Back until it closes (`AppState.keyboard`), whatever its position. Placement changes where the eye goes, not a single press.
- **Typing efficiency.** Also the same, since the keys and their places do not change (every key within 9 presses). Under the field, the keys sit next to the text being typed, so the eye travels less at a desk.
- **Sign-in.** The first field: both are fine. The last field at a desk and on a phone: both keep it in sight. On a television, neither has room: the panel covers the lower fields and repeats the field (the documented fallback).
- **PIN.** Docked, with B-134's fix, the gate's field is in sight on every screen. Under the field, the pad has no room on a television and repeats the field again (200 × 327 dp at y 201).

**Recommendation: keep the docked keyboard on every form factor.** Under the field, the panel hides the filters on every layout and the first result on most of them, and it gains nothing on a television, a sideways phone, a sign-in form on a television, or the PIN gate. Docked keeps Reflux's console and television convention. The one real gain under the field, at a desk, is less eye travel and more of the later results uncovered. It does not outweigh hiding the first result and the filters. **The decision is the developer's and is open** (PART-2.md, C1). If a different placement is chosen, `KeyboardPlacement` is where to start, and INPUT_MODEL.md and DECISIONS.md (2026-11-24) change with it.

## 6. B2-013 and B2-014

Both issues stay **open by the developer's word**. B-085 and B-086 were treated as implementations to measure, not as acceptance, and nothing here marks either accepted. No reference picture is in the repository, and no other company's artwork was used.

**B2-013, the keyboard: each recorded requirement, measured.**

| Requirement | Measured (Compose harness; renders looked at) | Result |
| --- | --- | --- |
| Compact layout | Panel as wide as its keys: 692 × 284 dp at a desk, 620 × 266 on a television, 388 × 364 on a phone | Met |
| Correct Shift placement; left-stick Shift | Shift at the foot's left with LS on it; LS presses it (`TypingWalkTest`, `KeyboardSessionTest`) | Met |
| D-pad navigation | Every key within 9 presses of every other on every page (`everyKeyIsWithinAFewPresses`) | Met |
| LT symbols (`&123`) | LT changes page without moving any key (`KeyboardLargeTextTest`, `TypingWalkTest`) | Met |
| Space, Backspace, Enter | Y Space (a long bar), X Backspace, ≡ Enter; each on its key | Met |
| Search results remain visible | Docked, the first result and the filters stay in sight at a desk and on a phone; on a television and in short windows the panel covers most of the first row | Placement (C1), open |
| No duplicate text-entry field | Not repeated wherever the field is in sight (Search on every layout); repeated only where the panel must cover the field (a television's sign-in form), the designed fallback | Met; the fallback stays |
| No excessive whitespace | No margins beside the keys; hints on the keys | Met |
| Mouse, physical keyboard, controller | `PointerKeyboardTest`, `KeyboardWalkTest`, `AdaptiveKeyboardTest`, `TypingWalkTest` pass | Met |
| Desktop, tablet and TV layouts | `TypingWalkTest` on desk, tablet, phone and television sizes | Met (harness) |

No objective gap was found in the keyboard itself, so nothing in it was changed.

**B2-014, the PIN pad.**

| Requirement | Measured | Result |
| --- | --- | --- |
| Compact, proportional | Three keys across: 224 × 294 dp at a desk, 248 × 318 on a phone; `compact()` (no wider than 260 dp, aspect 0.8 to 1.6) | Met |
| No excessively wide empty panel | Panel as wide as its keys | Met |
| No duplicate PIN field | On a television the pad covered the gate's field and repeated it | **Gap, fixed: B-134** |
| Correct, predictable focus order | Starts on 1; three columns; Clear, 0, Erase; Done across the width; Down from 0 reaches Done and Up returns | Met |
| Touch, mouse, keyboard, controller | `aPinByEachInput`, `theGateKeepsItsFieldAboveThePadOnEveryScreen` | Met (harness) |
| PIN security unchanged | No change to checking, attempts or waiting; `ProfileSecurityTest` passes | Met |

Only test profiles were used ("Sam", "Placement test", in the harness). No device's real PIN was touched.

**OD-4: questions only the developer can answer.** Each is left open.

1. **What is still incomplete?** Measured against the recorded requirements, the keyboard has no objective gap and the PIN pad's one gap is fixed. If something else is meant (a look, a proportion, a key's place), the measurements above are the baseline to compare against.
2. **Is there a reference picture?** None is in the repository. Choices: provide one (its interaction and proportions would be followed in Reflux's own look, without copying its artwork); or accept the recorded requirements as the reference.
3. **Is "Done" the required Enter?** Today the text keyboards say **Enter** (≡) and the PIN pad says **Done** (≡); both submit the field. Choices: keep this; call both Enter; or call both Done.
4. **Is the desk (pointer) keyboard in B2-013's scope?** It is a desk keyboard's picture in the system's layout (F-P4), not the controller's grid. Choices: out of scope (today's reading); or in scope, with what it should change.
5. **Results on a television** are mostly covered by the docked keyboard. This is C1's placement question, not a keyboard defect, and is answered there.

## 7. Limitations and what was not verified

- **Environments.** Every result in this phase comes from the Windows 11 development machine: Compose UI tests in the desktop harness, with simulated touch, pointer, keyboard, controller and remote input. **No emulator, VM or physical device was used in Phase One.** The Android on-device walks that read Settings and Profile (`PhaseTwoWalkOnDeviceTest`, `PhaseThreeWalkOnDeviceTest`) were updated to the new structure and compiled, but not run.
- **Not walked on hardware:** the new Settings and Profile structure, the player's lists, the episode browser, the speed grid, the PIN gate above the pad. Section F's walk covers them.
- **Not built:** a desk keyboard key for the skip offer (none is specified; it stays a pointer's button). A link from the support report to the playback details: the player route needs no setting, so the optional link was not added.
- **Recorded, not changed:** on a television the sign-in form's lower fields are covered by the docked keyboard, which then repeats the field (the documented fallback); the placement comparison covers it.
- **Intermittents.** B-044's known intermittents did not fail. One timing intermittent was seen once and filed: [B-135](../../../BETA-BUG-TRACKER.md#b-135). So the last full UI run on this branch was not fully green; Phase Two's hosted CI run is the confirmation.
- **Decisions left open:** C1's placement; OD-4.

## 8. Initial UI coverage map

For the screens and interactions sections A, B and C touched: what covers each before and after Phase One, and what Phase Two still has to cover. Test classes are in `ui/src/jvmTest/kotlin/dev/reflux/ui/` unless named otherwise. Inputs: T touch, P pointer, K keyboard, C controller, R remote.

| Area | Existing coverage (before) | Added or changed in Phase One | Gaps for Phase Two (G) |
| --- | --- | --- | --- |
| Settings (device) | `AboutUiTest` (12), `SettingsMetadataUiTest` (4), `state/HapticsTest`, `MenuSoundsTest` | `UtilityNavigationTest.eachSettingHasOneHome`; `AboutUiTest` updated | Settings on a television and with the largest text (render and focus) |
| Profile page and the profile's settings | `ProfilesUiTest` (16), `ProfileSecurityTest` (4), `ProfileBoundaryTest` (3), `PanelFocusTest` (3), `InteractionContractTest` (7) | `ProfilesUiTest` rewritten to one home (switch, log out, rename, clear history on Profile); `PanelFocusTest`, `ProfileSecurityTest`, `InteractionContractTest` updated; `UtilityNavigationTest.withSeveralProfilesTheOpenOneHasNoSecondPlaceForItsSettings` | The Profile page at the rail width and with large text; a remote walk of rename and PIN setup on a television |
| Nested navigation and Back | `NavigationTest` (13), `HandheldLayoutTest` (8) | `UtilityNavigationTest` (8): phone Profile → Settings, Sources, About and back (T, P, K, C), scroll and focus kept, sidebar and television structure; a negative control proved the phone test fails on the old behaviour | Downloads opened from a phone's Profile with downloads present; a tablet in portrait (rail) |
| Player lists and the playback details | `ScreensTest` (23), `PointerTest` (18), `DirectionalInputTest` (10), `TelevisionTest` (5), `AccessibilityTest` (39), `PlayerControlsTest`, `state/PlaybackSessionTest` | `PlayerMenusTest` (7): Advanced → Playback details by P, K, C, R; tabs grouped; tablet buttons; `PlaybackSessionTest` (49, two new); `PlayerControlsTest` (7, one new); `AccessibilityTest` and `TelevisionTest` updated to the new lists | The details panel with the largest text; phone landscape bar layout (only speed is tested sideways) |
| Episode browser | Previous/Next only (`PlaybackSessionTest`) | `PlaybackSessionTest.theEpisodesListBrowsesTheSeasonsWithTheOnePlayingMarked`; `PlayerMenusTest` (T, season change and play); `TelevisionTest` (R); `AccessibilityTest` (the playing one selected) | A long season's scrolling and the lit row kept in view; a one-season show (no season line) in the UI |
| Speed | `HandheldLayoutTest` (list behind More) | `PlayerMenusTest.aPhonesSpeedIsOneCompactChoiceInSightUprightAndSideways` | Speed grid with the largest text |
| Chapter skips | `SkipSegmentsTest` (core), chrome tests | `SkipSegmentsTest` (one new, failing before), `PlaybackSessionTest` (B-132, failing before) | A UI test of the up arrow on the offer with a controller on a desk |
| Search keyboard | `KeyboardTest`, `KeyboardWalkTest`, `AdaptiveKeyboardTest`, `PointerKeyboardTest`, `KeyboardLargeTextTest`, `KeyboardRendersTest`, `state/KeyboardSessionTest`, `state/KeyboardLayoutsTest`, `TypingWalkTest` | `KeyboardPlacementTest` (the C1 comparison and its invariants) | Emulator runs of the keyboard walks on this commit |
| PIN pad and gate | `TypingWalkTest.aPinByEachInput`, `ProfileSecurityTest`, `InteractionContractTest` | `TypingWalkTest.theGateKeepsItsFieldAboveThePadOnEveryScreen` (television, desk, phone; failing before B-134's fix) | The gate with the largest text on a television |
| On-device walks (`android/app/src/androidTest`) | `PhaseTwoWalkOnDeviceTest`, `PhaseThreeWalkOnDeviceTest` read Settings' profile rows | Both updated to the new structure (compiled; not run) | Run on the emulators, and on devices where available |

## 9. Where Phase Two starts

1. **Check the branch.** `rc-1` at the end commit in section 1, pushed to `origin/rc-1`. Confirm hosted CI on it (the UI shards in particular, given [B-135](../../../BETA-BUG-TRACKER.md#b-135)); Phase One did not wait for or record a hosted run. Read [PART-2.md, "Phases"](PART-2.md#phases) and sections D to G, and this report's sections 7 and 8.
2. **D. Windows installer audit** and **E. Ubuntu `.deb`**, as PART-2.md specifies. Neither depends on Phase One. E's workflow and `release.py` changes need the developer's approval.
3. **F. Full UI and UX qualification.** Include what Phase One changed: Settings and the Profile page (phone links and Back, a television's rail), the player's lists (Advanced → Playback details, the episode browser, the speed grid, the skip offer with a controller on a desk), the PIN gate with the pad open on a television. Run the updated Android walks (`PhaseTwoWalkOnDeviceTest`, `PhaseThreeWalkOnDeviceTest`) and the keyboard walks on the emulators (`Reflux_TV`, `Reflux_Tablet`, `Reflux_Tablet7`, `Reflux_Phone`), recorded as emulator results; physical devices where the developer makes them available.
4. **G. The rest of automated coverage.** Extend section 8's map to every screen, then cover its gaps.
5. **Waiting on the developer:** C1's placement (keeping it docked is recommended), and OD-4's questions (section 6). Neither blocks D, E, F or G.
6. **Not to redo:** sections A, B and C's implementation, the C1 comparison, and the B2-013 and B2-014 measurements. If the developer picks a different placement, the prototype under `KeyboardPlacement` is the starting point.

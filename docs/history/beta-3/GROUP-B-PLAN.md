> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Group B plan: controller, keyboard, focus, navigation and accessibility

Phase 2. The operational specification is [PHASE-2-EXECUTION-SPEC.md](PHASE-2-EXECUTION-SPEC.md). Product contracts: [INPUT_MODEL.md](../../product/INPUT_MODEL.md), [NAVIGATION.md](../../product/NAVIGATION.md), [DESIGN.md](../../product/DESIGN.md), DECISIONS.md. No solution is asserted here.

## Issues

| Issue | Priority | Kind of work expected |
| --- | --- | --- |
| [B2-018](PERSONAL-BUG-REGISTER.md#b2-018) Home focus from the sidebar (with B-008, B-072) | Medium | Reproduce; tell regression, remainder, environment; fix |
| [B2-017](PERSONAL-BUG-REGISTER.md#b2-017) Card labels cut off | Medium | Failing viewport test; fix |
| [B2-019](PERSONAL-BUG-REGISTER.md#b2-019) Continue Watching scaling | Medium | Transition test; fix |
| [B2-013](PERSONAL-BUG-REGISTER.md#b2-013) Keyboard redesign (with B-085, B-087) | High | Gap analysis; complete the redesign |
| [B2-014](PERSONAL-BUG-REGISTER.md#b2-014) PIN keypad (with B-086) | Medium | Gap analysis; complete |
| [B2-009](PERSONAL-BUG-REGISTER.md#b2-009) Sidebar toggle (with F-P1, B-091) | Medium | **Verify only**; owner's answer on rails |
| [B2-015](PERSONAL-BUG-REGISTER.md#b2-015) Trackpad momentum | Medium | Platform research, then decide |
| B-090 Back after the dock's Stop | Medium | Product or test timing |
| B-096 accessibility bounds with the keyboard up | Medium | Measure with TalkBack; fix |
| B-095 emulator walks | Low | Clean data; attribute |
| B-007, B-009, B-010, B-025, B-042 | — | Contracts to keep; outstanding walks |

## Shared subsystems

| Cluster | Files | Issues | Rule |
| --- | --- | --- | --- |
| **B1 Focus entry and return** | `Focus.kt`, `RefluxApp.kt` (rail), `HomeScreen.kt`, `AppState.dispatch`, `Navigator` | B2-018, B-008, B-007, B-090, B2-009 | One implementer. Extend the architecture (B-025's decision), never replace it |
| **B2 Cards and scrolling** | `Artwork.kt`, `Focus.kt` (`FocusScrollInsets`), `HomeScreen.kt`, `BrowseScreen.kt`, `Layout.kt` | B2-017, B2-019, B-009, B-042, B-010 | After B1; the same implementer |
| **B3 Text entry** | `RefluxKeyboard.kt`, `Keyboard.kt`, `KeyboardLayouts.kt`, `TextEntry.kt`, `InputMapping.kt` | B2-013, B2-014, B-085, B-086 | One implementer; may run beside B1/B2 (shared only through `RefluxApp.kt` and `AppState.kt`: coordinate) |
| **B4 Pointer scrolling** | platform scroll, possibly a modifier on containers | B2-015 | Research in parallel; any change after B2 |
| **B5 Android accessibility** | `SearchScreen`, IME insets in `MainActivity` | B-096, B-095 | Read Phase 1's `MainActivity` changes first |

Existing contracts every change is checked against: See all belongs to its row (B-007); the last focused item is the return point (B-008); the page's start follows the navigator and Right waits for it (B-072); Details when the hero cannot play (B-062); a recomposed item never takes focus back (B-076); panels return focus (B-060); rings never cross words (B-009); hover counts only for a pointer (B-042); LT hides hints, Y never shrinks, X Quick View, right-stick and RT rules (CLAUDE.md); a physical keyboard never presses the Reflux keyboard (D5); every field through `Modifier.textEntry`; everything felt through `Haptics`.

## Investigation order

1. Baseline; re-read Phase 1's handoff for Home's start-up states.
2. **B2-018** with B-008/B-072/B-090 (focus first: later measurements depend on it).
3. **B2-017**, then **B2-019** (same files, in order).
4. **B2-013 and B2-014** gap analysis early (so OD-4's questions reach the owner at the start), implementation after.
5. **B2-009** verification.
6. **B2-015** research in parallel from the start; a decision after 3.
7. **B-096**, then **B-095**.
8. Outstanding walks of B-007, B-010, B-025, B-091.

## Methods

- **B1.** Matrix test: destination left × content state (empty, loading, populated, hero playable, hero away, in progress, after playback, sidebar full or shrunk) × delay (0 to 2,000 ms) × input (D-pad, stick, keys, remote) with library reads slowed by a controllable dispatcher. Trace `hasFocus`, `inChrome`, `screen`, offers and withdrawals. Reproduce on the real window where available. Compare the failing set with B-072's table.
- **B2.** Viewport test: after each directional move, the union of poster, ring and words lies inside the page between the chrome insets, for rows and grids, up and down, at 960×540, 1024×768, 1280×800, 1440×900, 1920×1080 and large text. Transition test sampling bounds each frame for `PosterCard` and `WideCard`. Candidates to compare: bring the whole card's rectangle into view; a layout-derived end inset; focusable area including the words; for B2-019 the words following the lift, or the card scaled as one. Check television's own row placement separately.
- **B3.** Requirement-by-requirement gap table (compact, Shift placement, D-pad, left-stick Shift, LT symbols, Space, Backspace, Enter, results visible, no duplicate field, no excess whitespace, mouse and physical keyboard usable) × desk, tablet, TV, phone, from renders and real use. Then complete **typing walks** as tests. Reference: Xbox-style means interaction and proportions, in Reflux's own visual system.
- **B4.** Raw event recording per OS on a physical touchpad; the toolkit's source for the version in use; CMP-1610's current state, with the link and date; a decision record. Nothing is claimed about gesture information that was not observed.
- **B5.** TalkBack (or an accessibility dump) with the keyboard up and down, on the tablet emulator and Pad 7; a test comparing drawn and reported bounds.

## Risks

| Risk | Guard |
| --- | --- |
| One focus fix undoes another | The named suites after each change; the contract list above as a checklist |
| Real timing differs from the harness | Slowed reads, real-window runs, physical walks |
| Bringing more into view over-scrolls or jitters | Upper bound on movement in the test; reduced motion |
| Keyboard redesign breaks pointer, physical-keyboard or phone modes | `AdaptiveKeyboardTest`, `PointerKeyboardTest`, F-P4 walks |
| PIN change weakens security | `ProfileSecurityTest`, attempts and waits unchanged |
| Momentum added on top of the system's own inertia | Measured before/after; off for wheels; reduced motion |
| Dependency upgrade breaks the Linux renderer (Skiko pin) | No upgrade without its own decision and Phase 1's renderer suite |
| Large visual changes without the owner's eye | Renders before and after put in front of the owner at the gate |
| Screen reader regressions | `AccessibilityTest`, on-device accessibility tests |

## Testing requirements

`InputTest`, `KeyboardModeArbiterTest`, `StickStepperTest`, `InteractionContractTest`, `HomeFocusTest`, `RailEntryTest`, `HeroFocusTest`, `FocusEntryTest`, `NavigationTest`, `DirectionalInputTest`, `TelevisionTest`, `SidebarCollapseTest`, `QuickViewUiTest`, `CardLayoutTest`, `PointerTest`, `HintsTest`, `PanelFocusTest`, `MiniPlayerTest`, the keyboard suites, `AccessibilityTest`, `ControllerFeelTest`, `HapticsTest`; new tests per fix; window tests (`BrowsingWindowTest`, `EmbeddedPlaybackTest`); instrumented walks `PhaseOneWalk`, `PhaseTwoWalk`, `PhaseThreeWalk`, `TelevisionOnDeviceTest`, `PlayerAccessibilityOnDeviceTest` on emulators and, when attached, devices.

## Acceptance matrix

| Issue | Must hold | Automated | Emulator | Physical | Can stay pending |
| --- | --- | --- | --- | --- | --- |
| B2-018 | Every entry reaches Home's content; focus visible; return point kept | Required, 100 repeats | TV, tablet | Windows controller; Fire TV | Physical |
| B2-017 | Whole card visible both ways; no excess scroll | Required | TV, tablet | Windows; Fire TV | Physical |
| B2-019 | One coherent card, hover and focus alike | Required | TV, tablet | Windows; Fire TV | Physical |
| B2-013 | Entry walks with every listed key; results visible | Required | TV, tablet, phone | Windows; Fire TV; Pad 7 | Physical; owner's look |
| B2-014 | All inputs; focus order; compact | Required | TV, tablet, phone | Fire TV; touch device | Physical; owner's look |
| B2-009 | Toggle, state, Quick View; per OD-3 | Existing plus gaps | TV, tablet | Controller press | Physical |
| B2-015 | Natural stop, wheel unchanged, nesting | What can be | not valid | Windows and Linux touchpads | Linux touchpad; Windows if none |
| B-090 | Back after Stop always works, or shown to be the test | Required | — | Real window | — |
| B-096 | Reported bounds equal drawn | Required | Tablet | Pad 7 TalkBack | Pad 7 |
| B-095 | Attributed; walks pass on clean data or are corrected honestly | — | Required | — | — |

## Phase exit gate

[PHASE-2-EXECUTION-SPEC.md](PHASE-2-EXECUTION-SPEC.md), section 15.

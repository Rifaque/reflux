> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phase 2 execution specification: Group B

Controller, keyboard, navigation, focus and accessibility. Executed only on the owner's Phase 2 prompt, after Phase 1's exit gate. Protocol: [CLAUDE-EXECUTION-PROTOCOL.md](CLAUDE-EXECUTION-PROTOCOL.md). Analysis, contracts, risks: [GROUP-B-PLAN.md](GROUP-B-PLAN.md). Facts: the [register](PERSONAL-BUG-REGISTER.md) and [tracker](../../BETA-BUG-TRACKER.md).

## 1. Exact scope

- **Personal:** B2-009, B2-013, B2-014, B2-015, B2-017, B2-018, B2-019.
- **Tracker:** B-007, B-008, B-009, B-010, B-025, B-042, B-085, B-086, B-090, B-091, B-095, B-096.
- **Watched:** B-011, B-013, B-015, B-019 to B-021, B-023, B-049, B-051, B-053, B-054, B-060, B-062, B-064, B-065, B-068, B-072, B-073, B-076, B-087, B-093, F-P2, F-P3, F-P4.
- **Out:** Groups A and C; B-056, F-003, F-005 (mapping customisation); changing the controller mapping (a decision); replacing the focus architecture; dependency upgrades without a decision.

## 2. Dependencies

- Entry: Phase 1's gate recorded as met; its handoff notes read (Home's start-up states, `Controls.kt`, `MainActivity`, `AppState`).
- B2-018 before B2-017 before B2-019; B2-013 with B2-014; B2-015's change after B2-017.
- Owner inputs: OD-3 (Start on rails and televisions), OD-4 (what is incomplete in the keyboard and PIN pad; a reference). If unanswered: do the gap analysis, implement what the listed requirements decide by themselves, and leave only the undecidable part open.

## 3. Investigation sequence

| Step | Issues | Output |
| --- | --- | --- |
| 1 | Baseline; gap tables for B2-013 and B2-014; B2-015 research starts | Questions to the owner in one message, early |
| 2 | B2-018, B-008, B-090 | Failing matrix cell(s) or a counted non-reproduction; cause; fix |
| 3 | B2-017 | Failing viewport test; cause; fix |
| 4 | B2-019 | Failing transition test; cause; fix |
| 5 | B2-013, B2-014 | Design decision record; implementation; walks |
| 6 | B2-009, B-091 | Verification record; gaps only |
| 7 | B2-015 | Event recordings; decision; change if decided |
| 8 | B-096, B-095 | Measurements; fix; attribution |
| 9 | Outstanding walks (B-007, B-010, B-025, B-042) | Records |
| 10 | Regression and closure | Section 15 |

## 4. Required source inspection

`core/input` (`InputMapping`, `SemanticAction`, `StickStepper`, `KeyboardModeArbiter`); `AppState.dispatch`, navigation, profile gate; `RefluxApp.kt` (rail, page, panels, chrome insets); `Focus.kt`, `Controls.kt` (`Pressable`), `Artwork.kt`, `HomeScreen.kt`, `BrowseScreen.kt`, `DetailsScreen.kt`, `SearchScreen.kt`, `ProfilesScreen.kt`; `RefluxKeyboard.kt`, `Keyboard.kt`, `KeyboardLayouts.kt`, `TextEntry.kt`; `Layout.kt`, `Motion.kt`; `Keys.kt`, `gamepad/*`, `KeyRepeats.kt`; Android `MainActivity` input and insets; INPUT_MODEL.md, NAVIGATION.md, DESIGN.md, the decisions of 2026-11-19, 20, 24; the Compose foundation source for bring-into-view and mouse-wheel scrolling at the version in use.

## 5. Reproduction requirements

| Issue | Minimum |
| --- | --- |
| B2-018 | GROUP-B-PLAN.md's matrix, each cell at least 10 times, slowed reads included; the real window; the rate of any failure |
| B2-017 | The viewport test failing on unchanged code at two or more sizes, down and up; a render of one |
| B2-019 | Per-frame bounds showing the mismatch, focus and hover |
| B2-013, B2-014 | The gap table, each row from a render **and** a walk where an environment allows |
| B2-009 | None to reproduce: verify, and probe for gaps |
| B2-015 | Raw event traces on a physical touchpad; none available means pending, not simulated |
| B-090 | The window test looped on the fallback and a real session; the event that is lost |
| B-096 | Reported against drawn bounds, keyboard up and down |

## 6. Root-cause evidence

Protocol, Stage 1. B2-018: the trace (who had focus, what was offered, what was withdrawn, on which page) for a failing entry, and why B-008's and B-072's fixes did not cover it. B2-017: the rectangle brought into view. B2-019: the transforms. B2-015: the event stream and the toolkit code that consumes it; **no statement about native gestures without a recording**. B-090: product (a person can lose Back) or test (timing), shown.

## 7. Solution comparison

Two or more per fix, as named in GROUP-B-PLAN.md. For B2-013/B2-014: layouts compared as renders on four form factors, against each requirement, the 2026-11-24 docking decision, and reach by D-pad (average and worst key distance). For B2-015: accept and document, upgrade, or app-side; the last only with strict bounds and reduced-motion respect.

## 8. Implementation constraints

- The contracts listed in GROUP-B-PLAN.md are acceptance criteria.
- Extend `FocusEntry`, `rememberFocusReturn`, `FocusScrollInsets`; do not add a second focus system.
- All fields through `Modifier.textEntry`; no screen sets `textInputActive`; haptics through `Haptics`; defaults unchanged.
- PIN security, storage, counting and waiting unchanged. No PIN in logs or tests from a real profile.
- A physical keyboard never drives the Reflux keyboard. Mouse and touch keep working.
- Accessibility semantics kept: names, roles, one stop per card.
- Reduced motion honoured; no layout jump in neighbours.
- Reflux's own visual system; no copied artwork.
- No global scroll change without nested-scroll tests.

## 9. Regression tests

New, each failing before where a defect is claimed: focus matrix; viewport; `WideCard` transition; complete typing walks (desk, TV, tablet, phone); PIN walks for each input; Back after Stop; accessibility bounds; wheel unchanged. Suites in GROUP-B-PLAN.md, "Testing requirements", all green, repeated five times for the focus suites.

## 10. Autonomous acceptance scenarios

[ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md), rows B2-009, 013, 014, 015, 017, 018, 019. Each keyboard walk types a mixed-case word, a number, a symbol, a deletion, a space and Done, with results visible throughout.

## 11. Platform-specific testing

| Platform | Required |
| --- | --- |
| Windows | Full check; window tests; controller (scripted, and physical when a person presses); precision touchpad if present |
| Linux | Container and Xvfb suites; VM session walk; touchpad and laptop if offered |
| Google TV | Emulator: television walks, remote and controller keys |
| Tablet, phone | Emulators (`Reflux_Tablet`, `Reflux_Tablet7`, `Reflux_Phone`), clean data; devices if attached |
| Fire TV | Device if connected |
| Accessibility | TalkBack or dumps on an emulator; Pad 7 if attached; desktop accessibility test |

## 12. Failure injection and edge cases

Reads slowed to seconds; library changed mid-navigation; source lost while focus is on its card; empty and one-item rows; first and last rows; very long titles; large text; right-to-left is not supported (do not add); window resized mid-focus; controller unplugged and replugged; two input kinds at once; rapid repeats; Quick View, dialogs, keyboard, mini-player and player each open; rotation with the keyboard open; IME up and down.

## 13. Documentation

Register, tracker, VERIFICATION.md "Beta 3 Phase 2", INPUT_MODEL.md, NAVIGATION.md, DESIGN.md where behaviour changed, DECISIONS.md (keyboard design, scrolling decision, any rail behaviour), CHANGELOG.md, PHASE-STATUS.md. Before and after renders kept small under `docs/verification/` only where they carry evidence.

## 14. Commits, integration, handoffs

Protocol. B1 then B2 then B3 merged in order; the full UI suite between. Handoff notes: focus timings and any start-up change (to B-106, B2-010); `Artwork.kt` changes (to B2-010's Quick View look); anything seen in the Windows dock (to B2-007).

## 15. Exit gate

1. Every scope issue has Stages 1 and 2 written and a status its evidence supports.
2. B2-017, B2-018, B2-019: fixed with negative controls, or Not Reproduced with the matrix counts; automated, TV and tablet emulator acceptance done.
3. B2-013, B2-014: every listed requirement met on desk, TV and tablet by walk; renders delivered; **the owner's acceptance asked for and recorded, or pending** (an implementation alone does not close them).
4. B2-009: verified against its acceptance and OD-3's answer; nothing duplicated.
5. B2-015: evidence and a recorded decision; a change only with physical evidence.
6. B-090, B-095, B-096 attributed and fixed or dispositioned.
7. The contracts list re-checked with no regression; focus suites five green repeats; full check and Linux window suite green.
8. Hosted CI green on the final commit if the push was approved, else pending.
9. Documents consistent; link check green; tree clean.

Pending physical rows: as Phase 1.

## 16. Blockers

Protocol. Expected: a person to press a controller; touchpads; Pad 7 and Fire TV; the owner's reference for the keyboard.

## 17. Final report

Protocol's report, plus the focus matrix before and after, the gap tables with before and after renders, the touchpad findings, the decision records. Then stop: Phase 3 needs its own prompt.

> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phase 2: answers to the independent review

The [report](PHASE-2-INDEPENDENT-REVIEW.md) reads `14da951`, then `8e60318`, then `6b3629b` and `11ea7c6`, then `107f18b` (that reading was given as a message; its findings are S1 to S4 below); a reviewer other than Phase 1's, with a context of its own, read-only. Its Q findings were given in its message and are named here. The reviewer's count after the second reading, no High left, was wrong (R1, theirs to say and they did).

**The second reading's new findings,** which its report only names: Q1 a page with nothing to focus keeps a press for 10 s; Q2 Enter and OK sound different by how long they are held (the sound was decided 110 ms after the press, the act on release); Q3 Confirm for a press of nothing, the letter K too; Q4 a sound late on a slow device; Q5 the hint row kept on a desk; Q6 the scrolled page's test is loose (and at 760 x 430 it is the phone's layout); Q7 `Navigator.finished` set by every leave.

| Finding | Severity | Answer |
| --- | --- | --- |
| P1 A wait for a start that never comes | High | **Fixed** `8e60318`: entered where it is after 0.35 s (0.56 and 0.63 s in the test; never without it) |
| P15 A keyboard's arrows silent | High | **Fixed** `8e60318`, with a test |
| P2, P3 Who ends the wait | Medium | **Fixed** `8e60318` |
| P4 A waiting move is felt and heard | Low | **Fixed** `6b3629b` |
| P5, Q6 Matrix cells missing | Medium, Low | Partly: 100 entries added; television, stick, remote, keys, the scrolled page by Right: not. Q6's looser assertions as they were |
| P6 | Low | Partly |
| P7 A card's reach kept from first | Low | **Fixed** `8e60318` |
| P10 Buttons unnamed on a phone, PIN's Close | Medium | **Fixed** `8e60318`; putting the row back showed a press that moved the keys from under itself, also fixed |
| P12 Typing walk's loose checks | Medium | Partly: tightened; no remote's walk, a physical key's arrival not shown |
| P14, P29, P30, P35 Documents | Medium to Low | **Corrected** |
| Q7 | Informational | The document corrected; `identified(from, null)` would still play Arrival |
| P16, Q2, Q3 Enter and OK | Medium | **Fixed** `6b3629b`: heard where the press acts |
| P17, P18, P20, Q4 Edge, late, made early | Low | Mostly **fixed** `8e60318`, `6b3629b`: Q4's slow device is not tested; RT's and a held B's close still silent |
| P22 | Low | Partly |
| P23 A leaving page stays 320 ms | Medium | **Fixed** `8e60318` (120 ms); no test of its length |
| P24, P25 Arrival on cancel; sections from inside | Medium, Low | **Fixed** `8e60318` |
| P26, P27 | Low | **Fixed**, the last part after the fourth reading: the poster's travel compounded with the page's 4 %, which hosted Linux failed on. Read by the second reviewer (below) |
| Q1 An empty page holds Left for 10 s | Medium | **Fixed** `6b3629b`, with a test; other directions there still wait |
| Q5 | Low | **Fixed** `6b3629b` |
| R1 The PIN's question and "Who's watching?" held for 10 s | **High** | **Fixed** `107f18b`: over the page nothing waits. `aQuestionOverThePageIsEnteredAtOnce` fails before |
| R2 Silent after a wait that landed | Medium | **Fixed** `107f18b`: asked of the wait itself. `whatIsDoneAfterAMoveThatWaitedIsHeard` fails before |
| R3 A remote's OK on a field silent | Low | **Fixed** `107f18b`; no test |
| R4 Left to the rail behind a panel | Low | **Partly** `107f18b`: not to the rail by that way. The toolkit's search is not kept to Quick View (S1) |
| S1 Focus can go behind Quick View | Medium | Not fixed: there before Phase 2. Entered as **B-109** |
| S2 A question opened from the rail may keep `inChrome`, and Right wait | Low | Not run, not changed |
| S3 One size, Down only; no test for the other panels or a locked start | Low | Recorded |
| S4 Confirm silent while a wait is under way | Informational | Recorded |
| R5 What the display-rate cells model | Low | Recorded: a frame is 16 ms of the test's clock at any rate, so those cells run the clock faster, and a slow machine draws fewer. The control shows that the wait is long enough, not that it is counted in time |
| R6 Documents | Low | **Corrected** |
| P8, P9, P13, P19, P21, P28, P31, P32, P33 | Medium to Informational | Recorded. **P19 is the one to hold:** nobody has listened, and Linux with the sound server away is not measured (B-108) |
| P11 | Low | Not so: the key draws a glyph, not the word |
| P34, P36 | Medium | Records written; emulator walks run in part (register); no TalkBack, controller in hand or device |

## The poster's way and the UI test shards (2026-11-30)

A reviewer with a context of its own, read-only, which had no part in the work; two readings of the uncommitted tree, given as messages. No Critical or High. It ran no Gradle and saw no hosted run. Both accepted: the shards once the records hold a check of the tree and hosted CI has run them.

| Finding | Severity | Answer |
| --- | --- | --- |
| A1 B-106 and S1's wait for it not answered in the records | Medium | **Corrected:** OD-20 goes before it; the hazard stays, with a third place (`sounds`) |
| A2 The coverage job ran in a cancelled run | Low | **Fixed:** `!cancelled()`; skipped is still not success |
| A3, A4 A shard's results given twice; counts without tests | Low | **Fixed**, three tests |
| A5 A re-run can come from the build cache | Low | Recorded (CI-PERFORMANCE-AUDIT.md, section 11) |
| A6, A7 `__pycache__`, a placeholder | Low | **Corrected** |
| A8, A9 A stopped shard has no reports; allowed skips are by name | Informational | Recorded |
| B1 The fix as first written kept every leaving page 320 ms, P23 again (first rated Low, then Medium by the reviewer, whose first reading of the toolkit was wrong) | Medium | **Fixed:** nothing runs for a page that leaves |
| N1 No test of how long a page stays | Low | **Fixed:** a test, which fails on the first version |
| B2, N2 A poster still travelling on a page that is left and come back to | Low, Informational | Recorded |
| B3 A very slow runner may pass the 700 ms in which a poster still travels | Low | Reduced: slow only until it is seen |
| B4 The fast case no longer tested | Informational | **Fixed:** both |
| B7 The page's scale written in two places | Informational | Recorded |
| N3 A report cut short hides the table | Informational | Recorded; it fails, by name |

N1's test was written after the second reading and not read.

## Fifth reading (2026-11-30): `91c99bc..6363c95` and Phase 3's first changes

A separate agent that wrote none of it, reading only (nothing built or run). Nothing Critical or High in product code; seven Medium, six Low.

| Finding | Answer |
| --- | --- |
| 1 B-095 "nothing asserted less" untrue | **Right.** The tracker says what is no longer asked; the condition that covered every tablet is the short ones' again. To be walked again |
| 2 A B-096 walk could pass seeing nothing | **Right.** It asks that the node return, and that a finger choose it at least once. To be walked again |
| 3 B-096 "not a fault of Reflux" overclaimed | **Right.** Not Reproduced on emulators, Pad 7 pending; the walk says what it does and compares at least three things |
| 4 B-090's test does not try its hypothesis | **Right.** Said so; a loop in a real session is not run |
| 5 Changes without records; Phase 3's authority unwritten | **Right.** Written |
| 6 B-044 moves every player test's time base | **Right.** The whole UI suite is asked of it before it is called fixed |
| 7 PHASE-STATUS inconsistent | **Right.** Corrected |
| 8 A plain flag between threads | Corrected (`AtomicBoolean`) |
| 9 A constant count; another page not checked | Corrected; to be walked again |
| 10 `clearCache` without its API level | Corrected |
| 11 The aggregator test's job names | Corrected; 8 of 8 |
| 12 fonts.conf's words | Corrected |
| 13 The description is every package's | Noted in the register |

## Sixth reading (2026-12-01): `efd152a`

A separate agent that wrote none of it, reading only. **Nothing Critical or High; Phase 2's product code accepted.** Not re-read: `RefluxKeyboard`, `KeyboardLayouts`, `Motion.kt`, `library`, the rest of `RefluxApp`'s changes. On the owner's word, findings are recorded and not fixed unless an exit condition needs it; none does.

| Finding | Severity | Answer |
| --- | --- | --- |
| M1 A Reflux whose window is frozen still answers, and every launch ends silently (B-103, Phase 3) | Medium | **Right.** Open in B-103; the decision's wording corrected |
| M2 `window.requestFocus()` may take the typing focus (B-103, Phase 3) | Medium | Open in B-103 |
| L1 to L7 Phase 3's changes (each in the [handover](PHASE-2-CLOSEOUT-AND-REPOSITORY-HANDOVER.md), section D) | Low | Open |
| L8 `AndroidSounds`' executor is never shut down, one for each Activity made again (F-007) | Low | Open |
| L9 A television's waits for focus are still 30 frames (`RefluxApp.kt`, about 518 to 545; B2-018's neighbour) | Low | Open |
| L10 An "on" for rumble from before F-006 is lost | Low | Intended |
| R1 The tracker's index disagrees with its entries; BETA.md lists B-103 as open | Record | Corrected |
| R2 PHASE-STATUS out of date | Record | Corrected |
| R3 VERIFICATION's "Not run" contradicts its rows | Record | Corrected |
| R4 B-095's words; B-103's claim | Record | Corrected |
| R6 CLAUDE.md's "Known intermittents" names B-044's tests, since changed | Record | For the owner; not edited |

## Seventh reading (2026-12-01): `e418408`, then B-090's fix (`662efc7`)

A separate agent that wrote none of it, reading only; it read what the sixth had not (`RefluxKeyboard`, the PIN pad, `Motion.kt` and the page motion) in full. **Nothing Critical, High or new Medium; Phase 2's product code accepted, B-110's test sound.** It agrees with M1, M2 and B-109 as Medium. Not read: the CI scripts beyond their changes, the last of `HomeEntryMatrixTest`, `AdaptiveKeyboardTest`'s bodies, L1 to L7's own code but `SingleInstance`.

| Finding | Severity | Answer |
| --- | --- | --- |
| N1 Keyboard words cut at twice the text size with a controller | Low | B-111, open |
| N2 `DesktopSounds` may drop two sounds as its worker goes idle (`DesktopSounds.kt`, 30 to 35) | Low | Open (F-007) |
| N3 `SingleInstance` answers before any window exists (a start-up that hangs, the "newer library" message) | Low | Open, with M1 in B-103 |
| N4 `PageMotionTest`'s reduced-motion test would pass with no page in its loop; Back from Details and ARRIVAL are not timed | Low, test | Open |
| N5 `panelWidth`'s spring and the key's press are not gated by reduced motion (older than Phase 2) | Low | Open |
| N6 B-110's entry; a comment above `browsePrompts` and the on-request `PhysicalControllerTest` (line 76) still say Start opens Sources on a desktop; phone layouts have no test of Start | Low, record | The entry corrected; the rest open |
| B-090 fix, N1 An engine now starts with its surface out of sight | Low | Run: integrated renderer 61 of 61 starts (VM), Windows, Linux fallbacks |
| B-090 fix, N2 The page can be clicked while that engine starts | Low | Open |
| B-090 fix, N3 The Windows controls window can be placed a window's width to the left for a moment | Low | Open |
| B-090 fix, N4 `VideoStage`'s comment | Low | Corrected |
| The end of a full player has B-090's fault | Low | B-113, open |

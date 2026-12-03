> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phase 3: answers to the independent review

A separate agent that wrote none of it, reading only (nothing built or run by it): `5343382..cf83e65`, then `221298f` and the uncommitted Group B walk. **No Critical or High in either reading; none Medium or above left after the second.** It asks for one look on a television: that OK's key-up on a panel a pointer opened does not press Play.

## First reading (V)

| Finding | Severity | Answer |
| --- | --- | --- |
| V1 Focus trapped in Quick View beneath a PIN's question | Medium | **Fixed** `221298f`: what goes over everything closes what was open. `aPinAskedForOverItIsGoneInto` fails before |
| V2 Patience shared by every answer, so a slow start can open a second Reflux | Medium | **Fixed** `221298f`, with a test |
| V3 Nothing held while Quick View reads | Low | **Fixed** `221298f` for a controller, and with W1 for a remote and a keyboard |
| V4 A film that gives way to another covers the page until its engine has gone | Low | **Fixed** `221298f` (`makingEngine`), with a test |
| V5 The PIN pad moves under the mouse | Low | **Fixed** `221298f`; its test with W3 |
| V6 Button pictures may change with the page | Low | **Fixed** `221298f`; addresses with W4 |
| V7 One panel's focus taken for another's | Low | **Fixed** `221298f`; the test tightened with W5 |
| V8 The note refused once on Windows | Low | **Fixed** `221298f`: replaced again |
| V9 Leaving waits for an engine without limit | Low | **Fixed** `221298f`: eight seconds, then it goes |
| V10 Assertions that cannot fail | Low | **Fixed** `221298f` |
| V11, V12 Tests that depend on the machine's speed | Low | **Fixed** `221298f` |
| V13 The sounds' queue at its edge | Low | **Fixed** `221298f` |
| V14 A second launch opens as well, at once, where the library is held by another computer or session | Informational | As it is: the owner's call |
| V15 | Informational | Recorded |
| V16 A key held as the chooser closes | Informational | `221298f`'s change had no effect (W2) and is taken out; as before it |

## Second reading (W)

| Finding | Severity | Valid | Answer | Shown by |
| --- | --- | --- | --- | --- |
| W1 A remote's arrows and Tab still move what is behind a panel that reads | Low | Yes | **Fixed** `f275091`: taken in `onKey`, neither felt nor heard | `whileItReadsNothingBehindIsMovedOrPressed` fails on the old code |
| W2 V16's change does nothing | Informational | Yes | Taken out, with its comment, `f275091` | By reading |
| W3 V5's test cannot fail | Low | Yes | **Fixed** `f275091`: a desk with a keyboard, after the mouse has taken over | Fails with V5's fix taken out (2026-12-02) |
| W4 An address keyboard may jump with LT | Low | By code; **not reproduced** at any size the test draws | **Fixed** `f275091`: both pages are measured | `theAddressKeysAreWhole` goes to the symbols (`a0c9afe`); it passes on the old code too |
| W5 V7's test is weak | Low | Yes | **Fixed** `f275091`: something has focus, and it is in the sheet | The test |
| W6 Seven quick presses are no longer quick | Low | Yes | **Fixed** `8a41dcb`: those seven are sent without waiting | The walk |
| W7 The walk expects what the product says; stale nodes kept | Informational | Yes | Partly `8a41dcb`: a node that has gone is left out and the width is written to the log. The breakpoint itself is held by the layout's own JVM tests, not by the walk | The walk |
| W8 A panel registers once | Informational | Suspected; **not reproduced** | **Fixed** `f275091`: registered whenever it is open | `openedAgainBeforeItHadGoneItIsThePanelAgain` (`a0c9afe`); it passes on the old code too |

## Earlier findings that Phase 3 was to disposition

| Finding | Disposition |
| --- | --- |
| Q1, Q2, Q3, Q5, Q7 | Confirmed and fixed in Phase 2 |
| Q4 A sound late on a slow device | Confirmed, deferred: no such device to measure on. Sounds stay dropped, not late (`DesktopSounds`, `AndroidSounds`) |
| Q6 The scrolled page's loose test | Existing accepted limitation: the matrix covers the other cells |
| P8 A wide card's lift and ring are not brought into view | Existing accepted limitation (informational; no label is cut) |
| P9 `CardFocusTest`'s missing combinations | Deferred: missing evidence, no fault shown |
| P13 | Informational: nothing asked for |
| P19 Nobody has listened; ALSA with the sound server away | Owner acceptance pending (listening). The lifecycle is tested (N2, L8); B-108 holds the Linux case |
| P21 Android's sound executor | Confirmed and fixed (L8, `546bb8d`): `AndroidSounds.close()` in `onDestroy` |
| P28 The Back bar and what floats jump with the sidebar | Confirmed, deferred: cosmetic; F-008's scope is the routes |
| P31 A panel scaling over a docked picture | Confirmed and fixed: Quick View takes the picture out of sight (B-115), as the sheet and the picker did |
| P32, P33 | Informational: nothing asked for |
| R3 A remote's OK on a field silent | Fixed in Phase 2; covered by `MenuSoundsTest` |
| R4, S1 Left to the rail behind a panel | Confirmed and fixed: B-109 |
| S2 A question opened from the rail | Covered by B-109's `panelWaits` and V1 |
| S3 One size, Down only | Fixed: every direction, three ways of opening, beside a playback (`QuickViewFocusTest`) |
| S4 Confirm silent while a wait is under way | Existing accepted limitation |
| L1 to L5 (second launch), L6 (blur), L7 (timing test), L8 (executor), L9 (frame waits) | Confirmed and fixed: `6e238c4`, `221298f`, `509303a`, `cf83e65`, `546bb8d`, `51e8a4c` |
| N2 to N6 | Confirmed and fixed: `546bb8d`, `6e238c4`, `51e8a4c` |

## Watched

| Issue | Phase 3 |
| --- | --- |
| B-002 (controls on the wrong monitor) | No regression: window suite. One test was found to assume a display's size (B-118) |
| B-026 (a Reflux left behind on Windows) | Not reproduced: the closing cycles in the closeout |
| B-022 (carried) | Unchanged |
| B-098 (gnu.org not asked by the link check) | The owner's decision kept |
| Ubuntu Findings 1 to 3 | Finding 1 (GTK's chooser on Xvfb): the fallback chooser's tests green; 2 and 3 as recorded in B-104 |

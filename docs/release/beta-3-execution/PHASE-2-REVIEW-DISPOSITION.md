# Phase 2: answers to the independent review

The [report](PHASE-2-INDEPENDENT-REVIEW.md) reads `14da951` and then `8e60318`; a reviewer other than Phase 1's, with a context of its own, read-only. Its Q findings were given in its message and are named here. **Not read by anyone yet:** `6b3629b`, which answers Q1 to Q5 and P4.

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
| P26, P27 | Low | **Fixed** for the frame and the squash; the poster's travel still compounds with the page's 4 % |
| Q1 An empty page holds Left for 10 s | Medium | **Fixed** `6b3629b`, with a test; other directions there still wait |
| Q5 | Low | **Fixed** `6b3629b` |
| P8, P9, P13, P19, P21, P28, P31, P32, P33 | Medium to Informational | Recorded. **P19 is the one to hold:** nobody has listened, and Linux with the sound server away is not measured (B-108) |
| P11 | Low | Not so: the key draws a glyph, not the word |
| P34, P36 | Medium | Records written; emulator walks run in part (register); no TalkBack, controller in hand or device |

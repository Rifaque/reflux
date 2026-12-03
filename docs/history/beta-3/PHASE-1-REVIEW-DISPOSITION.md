> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Phase 1: answers to the independent review

The [report](PHASE-1-INDEPENDENT-REVIEW.md) (first reading of `d6158d6`, then of `563360c`, `b3a9568` and `3c18a6e`) is not edited here or there. The reviewer wrote none of the code, worked read-only with a context of its own, built and ran nothing, and kept its own proposals open to refutation: one of them (N3) was shown insufficient by a test and that was agreed. It was started by the implementer's session; the owner may want a person's eye as well.

**Final verdicts (code):** B2-008, B2-016, B2-004, B2-005/B-100, B2-006, B2-003: Supported. No Critical, High or Medium finding remains in the code. Findings answered "recorded" are open and listed in [PHASE-STATUS.md](PHASE-STATUS.md).

| Finding | Severity | Answer |
| --- | --- | --- |
| R1 Android waits for the whole request | High | **Fixed** `563360c`; test fails before (6.1 s held up); emulator: PlaybackInfo 1.7 s after Play with an 8 s answer |
| R2 An older answer wins | High | **Fixed** `563360c`, `b3a9568`; two tests fail before |
| R3 Telling the server holds up Play | Medium | **Fixed** `563360c`; test fails before (60 s) |
| R4 A failed reading stops the re-read | Medium | **Fixed** `563360c`; test fails before |
| R5 A source away before is taken for there | Medium | **Fixed** for Play `563360c`, narrowed `b3a9568`; a hanging server run packaged (below). A dead first address: not run, see B-003 |
| R6 Forgetting per activity, and without an adapter | Low | Second half **fixed** `563360c`; first half **deliberate**, accepted by the reviewer, DECISIONS.md 2026-11-30 |
| R7 A stop told every 30 s | Medium | **Fixed** `563360c`, `b3a9568`; test fails before |
| R8 A server slower than 1.5 s is not heard | Medium, risk | **Recorded**: the owner's decision (WATCH_STATE.md) |
| R9 "late" passes either way | Low | **Corrected**: S11 tells 2000 from 900 |
| R10 33 of 41; 53 of 59 | Low | **Corrected** in the package. The count was read from the part of the record shown at the interruption |
| R11 The Windows control is selective | Medium | **Corrected**: all three control runs are in the package with what each shows |
| R12 1,821 readings | Low | **Corrected**: 1,048 in the launches where the server answered |
| R13 An unfinished stress run; no diffs | Low | **Corrected**: one 500-round run was ended when its command was stopped and has no result. The desktop's changes were `ROUNDS` 40 to 500 and `LibraryDriver(url, properties)` to `JdbcSqliteDriver(url, properties)`, in a worktree |
| R14 Skew, muted reporter, packaged 401, hang, several | Medium | **Run**: skew of 3 h either way on an emulator's clock; muted reporter; hang and 401 packaged. **Not run**: first address dead, several sources with one dead, packaged |
| R15 Only the 30 latest | Low | Recorded |
| R16 A query each 30 s per server | Low | Recorded, not measured |
| R17 `keepEarly` below the administrator's minimum | Low | Recorded: the owner's decision |
| R18, R19, R23 | Informational | Nothing to change; R19's remark on the comment kept for a later touch |
| R20 The label test can pass on nothing | Low | **Fixed** `563360c` |
| R21, R22 Rows not run for B2-005, B2-003 | Low | Recorded, open |
| R24 Controls without a record | Low | Recorded: run in the phase, output not kept |
| R25 Uncommitted | Low | Committed `89794ee` and with this file |
| N1 to N6 | Medium to Low | **Fixed** `b3a9568`; four tests fail before |
| T1, T2 The echo rule | Medium, Low | **Fixed** `3c18a6e`; two tests fail before |
| T3 Links, wording | Low | **Corrected** |
| T4 Deliveries overlapping a reading | Informational | Recorded |

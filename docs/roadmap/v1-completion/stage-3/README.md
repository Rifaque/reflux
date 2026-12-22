# Stage 3: qualification of Beta 4

**Status: planned, not started (2026-12-13).** It opens when [Stage 2 is finished](../stage-2/COMPLETION-CRITERIA.md#the-stage) and the developer says so.

Stage 3 takes one build of `0.9.0-beta.4` and finds out whether it is good enough for testers. It adds no feature. It is **not** the qualification of `1.0.0-rc.1`: the release candidates are a later programme with a freeze, a regression and gates of their own ([After Beta 4](../../../history/RC1-REHEARSAL.md#after-beta-4)).

| Document | Answers |
| --- | --- |
| [TEST-STRATEGY.md](TEST-STRATEGY.md) | Which kinds of test exist, where do they run and what can each show? Used from the first day of Stage 2 |
| [PLATFORM-QUALIFICATION.md](PLATFORM-QUALIFICATION.md) | What is checked on which device, with which input and equipment? |
| [REGRESSION-STRATEGY.md](REGRESSION-STRATEGY.md) | Which earlier evidence still counts, and what is run again? |
| [RELEASE-GATES.md](RELEASE-GATES.md) | What must hold before Beta 4 may be given to testers? |
| [COMPLETION-CRITERIA.md](COMPLETION-CRITERIA.md) | When are Beta 4 and the programme finished? |

## How it runs

1. **The build.** One commit of `beta-4`, with the version and the changelog, is built by the release workflow's candidate run: signed, verified, not published.
2. **Automated.** The whole CI, the engine tests, the package checks, the Linux keyring run.
3. **Platforms.** The matrix, on the packaged build, by device.
4. **Upgrade.** From the published Beta 3, on every platform.
5. **Repair.** A fault is triaged as in [BETA.md](../../../release/BETA.md#beta-operations). Blockers and critical ones are fixed on `beta-4`; the new commit repeats the automated part and whatever the repair touches. The record says which.
6. **The gates.** Each with its evidence. The developer decides on publication.

## Rules

- Every result names commit, version, package, device, system and kind of evidence, and goes into [VERIFICATION.md](../../../verification/VERIFICATION.md).
- What was not checked is written down as not checked.
- Nobody else's account, library or device is needed to pass a gate. Testers' reports come after publication.

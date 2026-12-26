# Beta 4 (`0.9.0-beta.4`)

**Historical.** The one record of the Beta 4 programme, 2026-12-13 to 2026-12-25. Its plans, research, reports and raw evidence, as they last stood: [the programme's folder](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion) and [the evidence](https://github.com/Rifaque/reflux/tree/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification).

## What it was

On 2026-12-13 the developer moved everything planned for 1.1 to 1.5 into 1.0 and made Beta 4 the release that builds it. RC 1's Parts 1 to 8.10 ([record](RC1-REHEARSAL.md)) were its baseline.

| Stage | What | End |
| --- | --- | --- |
| 1 | Research, scope and planning | Closed 2026-12-13 |
| 2 | Implementation, in Runs 1 to 3 and Phases 0 to 10 | Built and merged by 2026-12-22 |
| 3 | Qualification | The gates below |

What outlives it: the [features](../product/FEATURES.md) and the [state of their criteria](../product/CRITERIA.md), the [decisions D-01 to D-104](../decisions/DECISIONS.md#beta-4-programme), the [verification log](../verification/VERIFICATION.md) and the [tracker](../BETA-BUG-TRACKER.md).

## What was published

| Channel | Build | Since |
| --- | --- | --- |
| Windows and Linux, a GitHub pre-release and the website | 90035, tag `v0.9.0-beta.4` on `36d845f6` | 2026-12-24 |
| Google Play, closed test | 90037, after 90035 and 90036 | 2026-12-24 |
| Fire TV, Amazon Live App Test | 90036 | 2026-12-24 |

90036 fixed B-287, 90037 B-290 for new installations. `main` and `integrate/beta-4` stood on `189269a3` afterwards.

## Gates

As they stood on 2026-12-25. [The full table](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/RELEASE-GATES.md#where-each-gate-stands-2026-12-23).

| Gate | State |
| --- | --- |
| Features (A1 to A4) | A1 open: 8 criteria partial, not started or not adequately tested. HDR output and passthrough need equipment and are known issues |
| Stability (B1 to B5) | Met or accepted; CI [27 of 27](https://github.com/Rifaque/reflux/actions/runs/51215397693). B-251 was an accepted risk (D-97), and is fixed in Beta 5 |
| Platforms (C1 to C6) | Windows and Linux in virtual machines. The phone, the Pad 7 and the Fire TV Stick physically, with B-288, B-289 and B-290 left to Beta 5. Google TV on the emulator only |
| Publication (D1 to D8) | Done. Production on Google Play is not open: it is asked for after this test |

## What it left

- **Evidence owed** by 174 implemented criteria, and 53 deferred ones: each is in [CRITERIA.md](../product/CRITERIA.md).
- **For 1.0:** a week of daily use without a new critical fault (D-94), a physical Google TV and its remote, and a PlayStation controller ([V1.0](../roadmap/releases/V1.0.md#criteria)).
- **For Beta 5:** [its scope](../roadmap/releases/BETA-5.md).

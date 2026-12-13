# Execution state: end of Run 1, Run 2, preparation of Run 3

A checkpoint, so that the work can be taken up at any point without reading everything again. What counts as a result is in the closure reports and in [VERIFICATION.md](../../../verification/VERIFICATION.md), not here.

**Updated:** 2026-12-14, 02:10 · **Branch:** `feat/beta-4-foundations`, local, not pushed · **Code last verified as a whole:** `ade3703`

| Stage | State |
| --- | --- |
| A. Start and checkpoint | Done |
| B. Run 1's remaining work | In progress |
| C. Run 2 (Phases 3 and 4) | Not started |
| D. Research for Run 3 (Phases 5 to 8) | Not started |
| E. Closing | Not started |

## Devices

| Device | From 2026-12-14, 02:20 |
| --- | --- |
| Fire TV Stick 4K Plus | Available; used for physical checks |
| Nothing Phone (2a) | **Not available.** Emulator, renders and automated tests stand in; every check that needs the phone is listed as pending |
| Xiaomi Pad 7 | **Not available.** The same |

What was measured on the phone and the tablet before that time, on 2026-12-13 and 14, stands ([VERIFICATION.md](../../../verification/VERIFICATION.md#device-sessions-of-beta-4-run-1-2026-12-13-and-14)).

## Done

- A local file committed by mistake is out of every commit that can be pushed. The branch's commits from `f74948f` on have new hashes; its final tree is the same as before, compared by its Git tree. The documents cite the new hashes.

## Run 1: what is open

| Item | State |
| --- | --- |
| B-200 slow page changes on the Fire TV Stick | Next |
| B-196 one broken folder stops the library | Next |
| B-193 intermittent test | Next |
| Recently Added: one look for a cheaper read; the dates stay (accepted by the developer, 2026-12-14) | Next |
| Gallery (UX-16), typography (UX-17), page states (UX-19), review sheets (UX-22) | Next |
| Published Beta 3: update, and its opening of the copy | Next |
| Starts on Windows | Next |
| Starts of the phone and the tablet without a network and after waking | Pending: the devices are not available |
| Two profiles on a device (PROF-09) | Fire TV: next. Phone and tablet: pending |
| CI, a signed candidate | Needs a push: not allowed yet |

## Decisions that Run 2 needs and that are not taken

D-24, D-25, D-35 and D-54 have a recommendation and no decision. Work goes on along the recommendation where it can be changed later without loss; each such place is listed in the closure report as awaiting the developer.

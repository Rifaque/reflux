# What Beta 4 inherits

Everything between the published Beta 3 (`7113a04`, 2026-12-02) and the head of `rc-1` (`97617b7`, 2026-12-12): 169 commits. They were made and recorded under the RC 1 programme, Parts 1 to 8.10, and since 2026-12-13 they are the baseline of Beta 4 ([decision](../../../decisions/DECISIONS.md#2026-12-13--beta-4-is-the-next-release-rc-1-becomes-a-later-programme-of-its-own)).

Two things are kept apart. **How it was made:** as RC 1; names, dates, commits and results stay as they were written. **Where it is released:** in Beta 4. Nothing of it has been published, so users of Beta 3 get all of it at once.

## The parts

| Part | Result at the time | What Beta 4 inherits |
| --- | --- | --- |
| [1: consolidation](../../releases/rc-1/PART-1.md#result-2026-12-04) | Done, 2026-12-04 | Every issue reconciled; B-108, B-125 to B-129 and B-131 fixed; static analysis, dependency audit and coverage tools |
| [2: interface, installers, quality of life](../../releases/rc-1/PHASE-TWO-RESULT.md#m-part-2-complete-2026-12-07) | Complete, 2026-12-07 | Settings and Profile structure, the player's lists and episode browser, subtitle appearance, Home's hero suggestions, Downloads by show, the `.deb`, the Windows installer audit, the focus audit |
| [3: physical Linux](../../releases/rc-1/RC1-PART-3-RESULTS.md) | Closed administratively, 2026-12-08, risks carried | Evidence from the Ubuntu laptop |
| [4: Windows](../../releases/rc-1/RC1-PART-4-RESULTS.md) | Closed, 2026-12-09; no DualSense | Evidence for the installer, Steam and controllers; the CI's structure |
| [5: Linux risks, website, release preparation](../../releases/rc-1/part-5/PART-5-CLOSEOUT.md) | Complete as preparation, 2026-12-10 | B-160 fixed; the website's current form; the release rehearsal |
| [6: Linux qualification](../../releases/rc-1/part-6/PART-6-QUALIFICATION-REPORT.md) | Pass with documented limitations, 2026-12-10 | B-159 and B-168 fixed |
| [7: release preparation](../../releases/rc-1/part-7/PART-7-CLOSEOUT.md) | Completed with limitations, release postponed, 2026-12-11 | A rehearsed release chain and a [risk register](../../releases/rc-1/part-7/RISK-REGISTER.md). Its candidate and its conditional go are history, not release material |
| [8: Linux packages](../../releases/rc-1/part-8/phase-9/PART-8-CLOSEOUT.md) | Pass with documented limitations, 2026-12-11 | An RPM and an Arch package beside the `.deb` and the archive ([LINUX-PACKAGES.md](../../../release/LINUX-PACKAGES.md)). No Flatpak |
| [8.10: Linux sign-ins](../../releases/rc-1/part-8/phase-10/CLOSEOUT.md) | Pass with documented limitations, 2026-12-12 | B-171 and B-172 fixed |
| [9: publication](../../releases/rc-1/part-9/PART-9.md) | Never started | Nothing. It is the outline for the later release candidates |

## What is still owed from it

- Open issues: the [register](ISSUE-AND-FINDING-REGISTER.md#open-issues-carried-into-the-programme).
- Limits that were accepted then and have to be looked at again: no physical Google TV, no PlayStation controller, no Plex account for playback tests, no physical run of the new Linux packages, NVIDIA and AMD rendering on Linux. Each has a place in [PLATFORM-QUALIFICATION.md](../stage-3/PLATFORM-QUALIFICATION.md).
- No update from a real Beta 3 installation to the present code has been tested on a physical device. QA-01, UPD-09 and QA-03 carry it.

## Whether its evidence still counts

A result is valid for the code it was run on. Stage 2 changes most screens, the library's format and the start, so most results have to be repeated. [REGRESSION-STRATEGY.md](../stage-3/REGRESSION-STRATEGY.md) says which.

## The branches

| Branch | Head | Relation |
| --- | --- | --- |
| `main`, `beta-3` | `d034c05` | Ancestors of everything below |
| `rc-1` | `97617b7` | 142 commits after `main`; nothing on it is missing from `beta-4` |
| `planning/v1-completion-stage-1` | `2d7333a` | `rc-1` and one planning commit. Kept |
| `beta-4` | this programme | Made from `2d7333a`, so it contains all of `rc-1` without a merge or a copied commit |
| `rehearsal/1.0.0-rc.1` | `ecb70a1` | One local rehearsal commit, never pushed. Not part of Beta 4 |

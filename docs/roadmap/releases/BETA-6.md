# Beta 6: scope, state and qualification

**In development since 2026-12-27; not released, and no build of it exists.** It is worked on in the branch `beta-6`, begun from `f5190c628`, the last commit of `beta-5` ([decision](../../decisions/DECISIONS.md#2026-12-27--beta-6-is-opened)). The version in the code is still `0.9.0-beta.5`; it changes only when the developer asks for a build ([VERSIONING.md](../../release/VERSIONING.md)).

This page holds Beta 6's scope, its state and its stability record. Issues are in the [tracker](../../BETA-BUG-TRACKER.md#current-status), features in [FEATURES.md](../../product/FEATURES.md), what was run in [VERIFICATION.md](../../verification/VERIFICATION.md).

## Purpose

- A long development phase after Beta 5: what testers and daily use show, what earlier betas still owe, and the features the developer adds to it.
- It must be used for [two days in a row without a new bug](#stability) before it is qualified.

**Beta 5** (`0.9.0-beta.5`) is closed and with testers. Its [record](BETA-5.md), builds and tag are not changed by this work. **1.0.0** is reached through the release candidates, against [its own criteria](V1.0.md#criteria). Beta 6 may become the final beta, depending on its qualification and the developer's decision. Nothing here says that it is.

## Scope

**Not yet set.** The developer decides what goes in; each item is added here, with its criteria, before it is built. An issue or an unchecked criterion listed below is a candidate, not a commitment.

## Stages

| Stage | What happens | Ends when | State |
| --- | --- | --- | --- |
| 1 Foundation | The branch, the record of open issues, the safeguards, a check that packages without publishing | The developer accepts it and the branch is pushed | Under way |
| 2 Development | The scope is set, built and tested, item by item | The developer says the scope is complete | Not started |
| 3 Qualification | The full checks, the owed ones the developer asks for, an update from Beta 5, then the [stability rule](#stability) on a named build or commit | The rule is met and the results are recorded | Not started |
| 4 Release decision | The developer decides whether it is released, and whether it is the last beta | Released, or sent back to development | Not started |

## Known issues and checks still owed

None of this is solved by opening Beta 6.

- **Open issues:** the [tracker's current status](../../BETA-BUG-TRACKER.md#current-status). Rated High: B-290 (Android 17 and the home network), B-139 (sound ahead of the picture, not reproduced) and B-061 (an accepted known issue).
- **B-300**, one crash in Skia on Linux as Reflux was told to quit, is open and not reproduced.
- **What Beta 5 was released without** ([its state](BETA-5.md#state), [its gates](BETA-5.md#gates)): the update through Google Play seen on a device; B-290 on a phone with Android 17; Linux on a physical computer; a 5 GB copy with the screen off; exports looked at by hand; headphones pulled out; and the rest of its [list for a phone and a tablet](BETA-5.md#what-a-phone-and-a-tablet-still-have-to-show).
- **Criteria without full evidence:** [CRITERIA.md](../../product/CRITERIA.md), criterion by criterion.
- **Playback by touch:** Beta 5's workstream 9 was not started, because its list was never made.

## Stability

**The rule** ([decided for Beta 6](../../decisions/DECISIONS.md#2026-12-27--beta-6-is-opened)): two consecutive calendar days of genuine use of Reflux without a new bug being discovered.

- **It has not started.** It begins only when the developer starts qualification and names the build or the commit.
- **A day counts** when Reflux was really used on it, and the use is written down. A day without use does not count.
- **What starts the count again:** a newly discovered, reproducible bug or regression. The two days begin anew once its fix has been verified.
- **What does not by itself:** another report of a known issue, a preference, a fault of the environment (the network, a server, the computer). The reason it does not count is written down.
- **A change to the code does not start the count again by itself.** The new commit is recorded.
- **No set of platforms is required.** What was used is recorded, so that the result claims no more than it shows.

### Record

| Run | Build and commit | Started by the developer on | Day 1: use | Day 2: use | Result |
| --- | --- | --- | --- | --- | --- |
| — | — | Not started | — | — | — |

What was found during a run, each with its tracker ID:

| Run | Date | Found | Tracker | Starts the count again? | Why | Fix, and how it was verified |
| --- | --- | --- | --- | --- | --- | --- |
| — | — | — | — | — | — | — |

For each day write the date, the devices and systems used, roughly what was done and for how long.

## Working on it

- Try a build with a library of its own, never the everyday one: [A development build beside the everyday Reflux](../../release/RELEASE.md#a-development-build-beside-the-everyday-reflux).
- The Release workflow has been switched off on GitHub since 2026-12-27 and is switched on again only on the developer's word. While it is off no channel can be given a build, Beta 5's included.
- A push to `beta-6` starts [packaging.yml](../../../.github/workflows/packaging.yml) beside CI: it builds the Linux, Windows and Android packages, tries them on the runners and publishes nothing. Its result is "Packaging passed". `tools/release/test_packaging_workflow.py` refuses a change that would let it publish.
  - Until the version changes, its update check runs from Beta 4 to the new build. The update from Beta 5 is checked from the first commit that has a Beta 6 version.
  - It says nothing about the upload key, the stores or a physical device.
- What users will notice goes under `Unreleased` in [CHANGELOG.md](../../../CHANGELOG.md) with the change that makes it.

## State

As of 2026-12-27.

**Done, in the local branch only:** the branch; the tracker's correction (B-300, B-027, B-038, B-040, one place for the next free ID); the packaging check, which has not run on GitHub yet; this page and the documents that point to it. Nothing of the application has changed since Beta 5.

**Next:**

1. The developer reviews the foundation and decides on the first push of `beta-6`.
2. The developer sets the scope.
3. Before the first Beta 6 build: `release.yml` has to accept `beta-6`, and the version is changed on the developer's word.
4. Whether `beta-3` is retired is a separate decision; it has not been taken.

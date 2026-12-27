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
| 1 Foundation (Phase 0) | The branch, the record of open issues, the safeguards, a check that packages without publishing | The branch is pushed, and CI and the packaging check pass on it | **Complete** 2026-12-27 ([record](#phase-0-the-foundation-complete)) |
| 2 Development | The scope is set, built and tested, item by item | The developer says the scope is complete | Next; not started |
| 3 Qualification | The full checks, the owed ones the developer asks for, an update from Beta 5, then the [stability rule](#stability) on a named build or commit | The rule is met and the results are recorded | Not started |
| 4 Release decision | The developer decides whether it is released, and whether it is the last beta | Released, or sent back to development | Not started |

## Known issues and checks still owed

None of this is solved by opening Beta 6.

- **Open issues:** the [tracker's current status](../../BETA-BUG-TRACKER.md#current-status). Rated High: B-290 (Android 17 and the home network), B-139 (sound ahead of the picture, not reproduced) and B-061 (an accepted known issue).
- **[B-300](../../BETA-BUG-TRACKER.md#b-300)**, a crash in Skia on Linux around the moment Reflux is told to quit, is open. The packaging check met it again on 2026-12-27; it passes all the same and keeps the report.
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

**Phase 0 is complete; development is next and has not begun.** No bug has been fixed and no feature built for Beta 6. In the application's code only the feature number in eleven comments has changed since Beta 5.

**Next:**

1. The open issues are sorted with the developer, who sets the scope.
2. Before the first Beta 6 build, on the developer's word: the version is changed, its changelog section is written, and the Release workflow is [switched on again](../../release/RELEASE.md#the-release-workflow-is-switched-off). It accepts betas from `beta-6`.
3. Whether `beta-3` is retired is a separate decision; it has not been taken.

## Phase 0: the foundation, complete

Completed on 2026-12-27. Every check and its result is in [VERIFICATION.md](../../verification/VERIFICATION.md#beta-6-phase-0-the-foundation-2026-12-27).

**What it was:** what Beta 6 needs before anything is built in it. No bug, feature, release, version or store was part of it.

| Part | Outcome |
| --- | --- |
| Branch | `beta-6`, from `f5190c628`, on GitHub since 2026-12-27. `main`, `beta-5`, `beta-4`, `beta-3`, every tag and every release are as they were |
| Issues | The tracker says again what is known: B-300 open, and seen a second time by the packaging check; B-027 and B-038 built in Beta 4; B-040 built, evidence incomplete; one place for the next free ID |
| Documents | One status, one roadmap. The feature number given twice is resolved (DOWN-13), HOME-01 and HOME-05 say what the register shows, the tables are counted from their rows, and the guides, the inventory of environments and the criteria of 1.0 name kinds of test device, not the devices |
| Releases | The Release workflow is switched off on GitHub. It would accept betas from `beta-6`, no longer anything from `beta-3`, and a further Android package only from the beta's own branch |
| Packaging | A check of its own on every push to `beta-6`, which can read the repository and publish nothing |
| GitHub | The ruleset "Keep main and the beta branches" (30617079) refuses to delete or force-push `main` and every `beta-*` branch, with no exception for anyone. No pull request or status check is required. Dependabot alerts are on, its automatic updates off. Secret scanning and push protection were on already |
| Website | A push to `beta-6` makes a preview for the team; the public site stays on `main` |

**Commits,** up to the one that was checked, `4488feb67`: `5bb6249c5` (packaging check), `77157b764` (a development build beside Reflux), `93a5bcaa2` (Beta 6 opened), `872f6877c` (tracker), `073872eab` (the cache key test on Windows), `2b6171cc2` (candidates from `beta-6`), `7ca4ca727` (DOWN-13 and the counts), `4488feb67` (test devices). The commit that adds this record changes documents only.

**Known limits:**

- A green packaging check does not say that no crash happened: look for `linux-crash-reports` or `windows-crash-reports` among its artifacts.
- The Release workflow's changed rules are shown by their tests; the workflow itself was not run, on purpose.
- Until the version changes, the packaging check updates from Beta 4, not from Beta 5, and its files carry Beta 5's version. They are not Beta 5, and none is kept.
- Vercel's setting for the production branch cannot be read through its API. That it is `main` follows from what it did with a push to each branch.
- Dated records, the captures' records, and documents that report measurements on a device still name devices. Earlier versions of the documents remain in Git's history, which is not rewritten.
- No device, emulator or VM was used.

**Left for later:** setting the scope; every open issue; the checks owed since Beta 5; retiring `beta-3`; the version, `versionCode` 90039 and any build.

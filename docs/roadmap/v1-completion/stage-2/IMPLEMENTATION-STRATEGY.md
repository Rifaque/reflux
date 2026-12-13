# Implementation strategy

How Stage 2 turns records into code without breaking what works. The project's rules in [AGENTS.md](../../../../AGENTS.md) hold; this adds what the size of the programme needs.

## Principles

1. **Measure, then change.** Start, search, resize and Home have reports but few numbers. PERF-01 and PERF-04 come before any optimisation; a change that shows no gain is taken back.
2. **Extend what is there.** Home's read model, the planner for offline copies, `HomeLayout`, `SmartQuery`, the engine for collections, `Motion` and `LibraryScope` carry most of the new work. No second architecture stands beside an existing one.
3. **Shared parts first.** The view model (LIB-07), the facts (LIB-11), membership (LIB-01), the backup (UPD-09) and the motion rules (UX-14) each serve many records. They are built once, with their tests, before their users.
4. **Small steps that can be released.** Each feature is merged complete or not at all; `beta-4` can be built at any time. An unfinished one is not visible to users.
5. **Deterministic before clever.** Home, search and downloads follow rules that a test can state and a viewer can read. Nothing is called smart that cannot give its reason.

## Branches and commits

- `beta-4` is the integration branch. Each feature or small group has a branch from it, named after its record (`feat/home-07-keep-home`), and comes back when its [criteria](COMPLETION-CRITERIA.md#a-feature) are met.
- `rc-1` is not changed. `main` is not touched without the developer's word. History is not rewritten.
- A push starts CI, the release rehearsal and a preview of the website for the team only. Pushes to one branch cancel its running CI, so they are grouped.

## Architecture limits

- Domain rules stay in `core` and `library`, free of interface and platform code. Pages ask for models and never write SQL.
- Sources stay adapters with stated abilities. Emby and DLNA change no page.
- Every query is bound to the active profile; `ProfileIsolationTest` reads the SQL and must stay complete.
- The library has one writer at a time, the background run included (T-05).
- No Reflux server, no account, no analytics. A request to a third party needs a choice by the viewer and a named recipient.
- A new dependency needs a reason, a compatible licence and an entry in `legal/`.

## The library's format

1. UPD-09 and QA-01 are finished before the first migration.
2. Changes are collected: one migration for phase 1 (membership, source dates, folder reads if an index is needed), one for phase 4 (origin of copies, visibility by profile), one for phase 5 (events). More only with a reason.
3. Each migration is tested from the kept Beta 3 library and from every version since, with an interruption at each step.
4. An older build refuses the newer library, as today; the backup is the way back.

## Tests beside the code

- A fault is first shown by a test that fails on the old code. A feature brings the tests that its record lists as missing.
- Locally the tests of what was changed; the whole `./gradlew check` in CI. New interface tests are given to a shard when they are written, because the Linux shards are near their limit ([TEST-STRATEGY.md](../stage-3/TEST-STRATEGY.md), section 5).
- Every phase that changes Android ends with a session on the two devices (QA-05).
- A result carries its kind: automated, emulator, VM, container, physical.

## Interface

The [design specification](../stage-1/UX-AND-DESIGN-SPECIFICATION.md) holds for every page. Before a page is merged it has a render for each form factor, its empty, loading, error and away states, text at 200 %, reduced motion, and its review sheet (UX-22). Phones get layouts of their own, not narrower tablets (UX-25).

## Platforms

The same function everywhere, in the form that suits the device. A platform that cannot do something says so in the interface and in the record. Android work is checked on Fire TV too, because a rule of Google's system may not hold there.

## Security

A written review before merging: SRC-05 to SRC-07 (new sign-ins), SEC-02 (secrets in background runs), SEC-03 with UPD-03 (what is downloaded and started), LINUX-01 (a store of one's own), SEC-04 (input from outside), PROF-01 (guests). Passwords, tokens, titles and addresses reach no log.

## Documents

In the commit that changes the behaviour: the product document of its topic, `CHANGELOG.md`, the tracker if an issue is concerned, and the record's status in the inventory. At the end of a phase: VERIFICATION.md and ROADMAP.md, if its statement changes.

## When something does not work out

A feature that proves impossible or too costly gets a written finding and a proposal: another form, a later release or giving it up. The developer decides, and the decision log says so. It is never left out in silence.

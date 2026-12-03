> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md). Its rules on evidence, status words and commands that still apply are in [AGENTS.md](../../../AGENTS.md#evidence-and-status).

# Execution protocol for the Beta 3 programme

The permanent instructions for every session that works on this programme. [AGENTS.md](../../../AGENTS.md) and [CLAUDE.md](../../../CLAUDE.md) come first and win where they are stricter; this file adds how a Beta 3 phase is carried out. What to do in each phase is that phase's specification ([MASTER-PLAN.md](MASTER-PLAN.md) links them all).

## Before anything else in a session

1. Read AGENTS.md, CLAUDE.md, [MASTER-PLAN.md](MASTER-PLAN.md), [PHASE-STATUS.md](PHASE-STATUS.md), this file, the phase's specification and group plan, and the [register](PERSONAL-BUG-REGISTER.md) and [tracker](../../BETA-BUG-TRACKER.md) entries of every issue in it.
2. `git status -sb`, `git rev-parse HEAD`, `git fetch`, `git rev-list --left-right --count origin/beta-3...HEAD`, `git stash list`, `git worktree list`. The branch is `beta-3`. Anything uncommitted that this session did not make is the owner's: leave it alone and say so.
3. Check that PHASE-STATUS.md permits this phase, and that the previous phase's exit gate is recorded as met. If not, stop and report.
4. Re-check every environment the phase needs ([ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md), "Environments"); what Phase 0 saw may have changed.
5. Compare the code with the register's findings (written at `95ad3e9`); correct what moved before relying on it.

## The five stages

One issue, or one cluster sharing a cause, at a time. **No stage is skipped, and Stage 3 does not start until Stages 1 and 2 are written into the issue's work record.**

### Stage 1: investigation

- Read the issue's entry, its cross-references, the decisions about that code (DECISIONS.md) and the code's history (`git log -L`, `git log -S`).
- Trace the whole call path, every platform's branch included.
- Reproduce the reported behaviour. Record the build (commit), environment, steps, rate (n of m) and diagnostics. Check whether Beta 2 as released (tag `v0.9.0-beta.2`) does it too before calling anything a regression.
- Tell apart a product bug, a test fault and an environment fault, with evidence for which.
- **Root-cause evidence:** the cause is established only when (a) a reproduction turns on and off with it, or (b) a direct observation (trace, log, measurement) shows it happening in the failing case. A plausible reading of the code alone is a hypothesis and is written as one.
- Not reproduced after a real effort: record every attempt; the status is **Not Reproduced**, which is not "fixed". Ship no speculative fix; add diagnostics that would catch it next time if that is safe and private.

### Stage 2: reasoning

- List the plausible causes; say what would disprove each; do the cheapest disproof first.
- Challenge the first explanation: what does it fail to explain? Does it explain the rate and the platforms?
- Compare at least two viable approaches where there are two: correctness, complexity, every platform, performance, accessibility, privacy, regression risk, reversibility. "Do nothing" and "it is already fixed; verify" are candidates.
- Trace the chosen approach through normal use, failure, recovery, concurrency, upgrade from Beta 2's stored data, and every other caller of the code.
- Write the regression and acceptance tests **before** the change. A test must fail for the reason in question on the unchanged code.
- An approach that changes documented behaviour or architecture needs a DECISIONS.md entry, and the owner's decision where AGENTS.md leaves it to the owner.

### Stage 3: implementation

- The smallest change that removes the cause. No unrelated refactoring, dependency upgrade, setting, or redesign of something that works.
- Keep every contract the tracker's Fixed and Verified entries rest on.
- Product rules that are acceptance criteria: text fields through `Modifier.textEntry`; everything felt through `Haptics`; source-agnostic UI; Reflux's defaults (interface haptics off, rumble off since F-006, video haptics off, statistics off); nothing private in logs, documents or commits.
- Add user-visible changes to CHANGELOG.md, "Unreleased". Never change `reflux.version`, tags, stores, signing, or release configuration.
- Read the whole diff before committing. Temporary diagnostics come out, and the diff shows it.

### Stage 4: autonomous acceptance

For each issue, all of: the reported case; normal use; edge cases; failure and recovery (inject the failure); stress where concurrency, timing or lifecycle is involved; a **negative control** (revert the fix temporarily: the test must fail; record it); related functionality from the cross-reference; then the matrix's rows for every platform the issue names. Use generated media and scratch data (`REFLUX_HOME`), never the owner's library for writes.

### Stage 5: closure

Update the register's work record and status, the tracker entry of every B-ID touched, [PHASE-STATUS.md](PHASE-STATUS.md), and VERIFICATION.md (what ran, where, the result). Record commits, tests (counts, failures, skips), platforms by kind, what was **not** run and why, and the remaining limitations. Then evaluate the phase's exit gate line by line.

## Status and evidence

**Status words** are the tracker's: Not Started, Investigating, In Progress, Fixed, Verified, Blocked, Deferred, Not Reproduced ([definitions](../../BETA-BUG-TRACKER.md#status-definitions-and-how-this-tracker-is-kept)). "Fixed" means a change exists, nothing more.

**Evidence kinds are separate facts, never interchangeable.** Each issue's record lists each as *yes (evidence)*, *no*, *pending (reason)* or *not applicable (reason)*:

| Kind | What it takes |
| --- | --- |
| Implemented in source | The commit, and the code read at HEAD |
| Automated tests passed | The test names, the command, the counts, the environment; hosted CI is named with its run |
| VM or container verified | Said as such; never "Linux desktop", never physical |
| Emulator verified | Said as such; never physical |
| Physical device verified | The device and build; by whom |
| Integrated into Beta 3 | On `beta-3`, with the phase's full suite green |
| Packaged build verified | The artifact, its hash, what was exercised |
| Released and accepted | A published build, and the owner's acceptance in the owner's words |

Rules without exception:

- Never close an issue because its implementation exists, a patch compiles, or a test file exists.
- Never report a test that did not run, a device not used, a screenshot not taken, a build not made. A cached Gradle result is not a run: use `--rerun` and read the report.
- A skipped test is a skip, with its reason. CI's Linux window tests draw with the **fallback** renderer and say nothing about the integrated one.
- Never weaken, skip, `@Ignore`, lengthen or re-run a test to obtain green. Every run of an intermittent is recorded, passes and failures. A known intermittent seen again gets its run number in its entry.
- A failed run is reported with its output. The owner's acceptance is recorded only when the owner gives it.

## Devices, desktops and data

CLAUDE.md, "Testing environment", in full. In short: check what is in front before any keystroke, window move or capture; drive only the Reflux test process; capture only Reflux's windows; emulators run headless; the debug build is installed beside the store build, never over it; the Pad 7's PIN is never guessed, changed or stored; serials, addresses and credentials stay out of the repository; live servers are used with a test account and what a test changes is put back; what a test starts (daemon, emulator, container, VM) it stops.

**Autonomy does not override this.** If the owner may be using the machine, do other work first and batch the interactive checks into one request.

## Agents

Agents are used where parallel work improves quality and the phase prompt allows them.

| Role | Does | Writes |
| --- | --- | --- |
| Phase coordinator (the main session) | Owns the plan, integration, documents, gates; reviews every diff; makes every commit | Everything it integrates |
| Investigation agents | Read code and history, reproduce, gather evidence; one issue or subsystem each | Scratch only |
| Independent reasoning reviewer | Given the evidence and the proposal, tries to refute both; does not see the coordinator's preferred answer first | A written verdict |
| Implementation agent | Implements one agreed fix with its tests | Only the files listed in its brief |
| Acceptance agents | Run the acceptance matrix against the result; did not write the fix | Results, with raw evidence paths |

- Parallelise reading, reproduction on separate data, and testing on separate devices. **Serialise writing:** one writer for a file and for a subsystem (the "Subsystem ownership" table in MASTER-PLAN.md). A second implementer uses a worktree and is merged by the coordinator.
- A device, emulator, VM, window-test display or live server has one user at a time.
- An agent's claim is checked before it is recorded. No agent commits, pushes, publishes or contacts anyone.
- The attribution policy (CLAUDE.md) binds every agent: no AI author, co-author, trailer or credit anywhere. A harness's default trailer is left out.

## Blockers

Before writing "Blocked", do and record each:

1. Inspect the environment (versions, paths, environment variables, services, disk, ports).
2. Inspect dependencies and tools; install or fetch what the repository already documents (no system change on the owner's machine without agreement).
3. Look for another implementation or another test method.
4. Repair the test infrastructure where that is safe and in scope.
5. Try another environment: emulator, WSL2, container, VM, hosted CI.
6. Ask whether a weaker but honest check covers part of it, and record exactly which part.
7. Write precisely what remains impossible, what would unblock it, and who can.

Solvable, not blockers: a stopped VM, emulator or Docker; a missing SDK path; a wrong JDK on PATH (the toolchain is 21); a stale daemon; seeded emulator data; a flaky server; a missing fixture.

Genuine, and the owner's: a physical device not attached or refusing installs; a physical controller press; the owner's film; a second network address; a retired machine; consoles and publishing. Such a row stays **pending**, the issue keeps the status its evidence supports, work continues on everything else, and the phase's report lists it. Pending is never counted as passed.

**Stop and ask** only for: a decision the owner reserved; an irreversible or outward action; a conflict between the owner's instructions; risk to the owner's data.

## Commits and integration

- On `beta-3`, small commits, one issue or cluster each: `fix(area): B2-0NN: what changed` (or the B-ID), with the test in the same commit and the documents in it or next to it. English, plain, no AI attribution. Do not change the Git identity.
- No destructive reset, no discarding of others' work, no force-push, no rewriting, no branch or tag deletion, no amend of a pushed commit.
- Nothing is pushed, merged, tagged, released, deployed or uploaded without the owner's explicit approval **for that action** (a phase prompt can give it). Pushing `beta-3` starts CI, the release rehearsal and Vercel previews.
- Before each commit: targeted tests; `python -I tools/docs/check_links.py` when Markdown changed. Before the phase closes: the full check ("Commands" below).

## Scope control

- A new finding takes the next free tracker ID (B-108 onward), with the fields the tracker asks for. It is fixed in the phase only if the owner's phase prompt allows it, or it was introduced by this phase's own change.
- Excluded without the owner's explicit authorisation: B-056, F-003, F2-001 to F2-007, and everything else in MASTER-PLAN.md, "Scope exclusions".
- An issue that belongs to another group is reported with the reason; it is not moved silently, duplicated, or fixed from both sides.
- Do not start the next phase.

## Commands

| What | Command |
| --- | --- |
| Targeted | `./gradlew :ui:jvmTest --tests "*HomeFocusTest*" --rerun` (and `:library:jvmTest`, `:core:jvmTest`, `:sources:jellyfin:jvmTest`, `:desktop:engine:test`, `:desktop:app:test`, `:playback:mpv:test`) |
| Full, local | `./gradlew check --continue` (with an Android SDK it includes Android); `--rerun-tasks` when a fresh result must be proved |
| As hosted CI's check | `./gradlew check :tools:cli:installDist -Preflux.android=false --stacktrace`; on Linux with `FONTCONFIG_FILE=$PWD/tools/ci/fonts.conf REFLUX_REQUIRE_ENGINE_TESTS=true` |
| The Linux CI job in a container | `tools/ci/linux-check.sh` (Docker; `window`, a repeat count, or `package`) |
| Linux window tests | `tools/ci/desktop-window-tests.sh --rerun`, never through Gradle directly; from a clean environment on GNOME (LINUX-PLAYBACK-ACCEPTANCE.md, A2) |
| Windows window tests | `./gradlew :desktop:app:test -Preflux.windowTests=true` (opens real windows: ask first) |
| Physical controller | `./gradlew :desktop:app:test --tests "*PhysicalControllerTest*" -Preflux.windowTests=true -Preflux.controller=true -i` |
| Android unit, lint, release | `./gradlew :android:app:testDebugUnitTest :android:app:lintRelease :android:app:checkDebugPlatformApi :android:app:assembleRelease :android:app:bundleRelease checkThirdPartyNotices` |
| On a device | `adb shell am instrument -w -e class <classes> dev.rsxdevelops.reflux.debug.test/androidx.test.runner.AndroidJUnitRunner`; with live credentials `python -I tools/live/run-on-device.py <serial> [classes]` |
| Throwaway Jellyfin | `tools/ci/jellyfin-test-server.sh <scratch-dir>` (Docker), then the `REFLUX_JELLYFIN_TEST*` variables (CONTRIBUTING.md) |
| Performance fixtures | `./gradlew :library:jvmTest -Preflux.perf=true` |
| Packaged desktop | `./gradlew :desktop:app:packageDesktopArchive` on the target OS |
| Documents | `python -I tools/docs/check_links.py`; website: `npm test`, `npm run build`, `npm run check-dist`, `npm run check-links`, `node scripts/check-layout.mjs --screenshots` |
| CI evidence | `gh run list --branch beta-3`, `gh run view <id> --json headSha,attempt,jobs` |

## The phase report

Every phase ends with: branch, start and end commit, push state; per issue the root cause and its evidence, the options compared, the fix, commits, tests (with negative control), and each evidence kind; regressions looked for and found; every run including failures and re-runs; pending items and exactly what unblocks them; decisions needed; new findings with their IDs; the exit gate line by line; documents updated; and the next permitted action. Nothing in it is stated more strongly than its evidence.

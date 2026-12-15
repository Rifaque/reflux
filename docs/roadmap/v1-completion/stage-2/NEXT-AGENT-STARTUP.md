# Startup for the next session

**Superseded on 2026-12-16:** Runs 1 and 2 are closed. Start Run 3 at [RUN-3-STARTUP-HANDOFF.md](RUN-3-STARTUP-HANDOFF.md). What follows is kept as the record of how Run 2 was resumed.

**Do not repeat the overnight repository audit. Use the handover documents and existing workstream checkpoints as the starting point.**

## Read, in this order

1. `CLAUDE.md`, and `AGENTS.md` from "Core product principles".
2. [OVERNIGHT-HANDOVER.md](OVERNIGHT-HANDOVER.md).
3. [RUN-2-WORKSTREAM-STATE.md](RUN-2-WORKSTREAM-STATE.md).
4. [OVERNIGHT-EXECUTION-STATE.md](OVERNIGHT-EXECUTION-STATE.md) for what is running now, and [GITHUB-CONTRIBUTOR-CLEANUP.md](GITHUB-CONTRIBUTOR-CLEANUP.md) before any history change or push: 22 commits still name another contributor, and the prepared correction rewrites every branch.
5. For a workstream: its own `W/notes/<name>.md` and `W/tools/BRIEF.md`. Nothing more until the work asks for it.

`W` is `../reflux-worktrees/`, beside the repository's folder.

## Check the state (a minute)

```
git status --short --branch          # feat/beta-4-foundations, clean
git log --oneline -3
git worktree list                    # five trees under W
git branch --list 'wip/*'            # four safety copies
for w in home coll details search store; do echo $w; git -C ../reflux-worktrees/$w status --short; done
```

Expected: `home` clean; `coll` 13 lines, `details` 9, `search` 17, `store` 12. If a tree were ever damaged, its state is in its `wip/…` branch: `git -C W/<name> checkout wip/beta-4-<name>-2026-12-14 -- .` brings the files back.

## First action

Run 1 is closed (2026-12-15, [RUN-1-CLOSURE.md](RUN-1-CLOSURE.md)); what it owes is carried into Run 2. Continue Run 2 from [OVERNIGHT-EXECUTION-STATE.md](OVERNIGHT-EXECUTION-STATE.md), "How the rest of Run 2 is run".

## Tests

In Git Bash, from the root of the tree that is tested:

| What | Command |
| --- | --- |
| Any Gradle task (two at a time on this computer, waits for memory) | `bash ../tools/g.sh <arguments>` |
| Some interface tests, with a summary and pictures | `bash ../tools/ut.sh '*SomeTest*'` |
| Counts and failures of a module's last run | `bash ../tools/sum.sh library core` |
| One of four parts of the interface tests | `bash ../tools/shard.sh 1` |
| A record with its criteria | `PYTHONIOENCODING=utf8 python -I ../tools/rec.py DOWN-04` |

The whole run: make a tree for it (`git worktree add --detach ../reflux-worktrees/verify feat/beta-4-foundations`), copy the repository's ignored `.reflux/native` into it, then `shard.sh 1` to `4` and `g.sh check -x :ui:jvmTest --rerun-tasks`. Do not commit in that tree while it runs: the build stamps the commit. A cached result is not a run. If `g.sh` waits for ever after an interruption, look at `W/tools/slot1.who` and `slot2.who` and remove the folder `slot1` or `slot2` whose process is gone.

After a merge: the classes of the touched pages. After all merges and at Run 2's end: the whole run. Fire TV for B-200 and for what the remote does.

## Recover a workstream

1. Read its section, its note and `git diff` in its tree. **Review the changes as if someone else had written them:** the last stretch of none of the five was reviewed, `store` least of all.
2. Do its "Next" steps. Keep the tree and the branch.
3. Commit coherent pieces with explicit paths, never `git add -A`.
4. Cherry-pick onto `feat/beta-4-foundations`, test, then remove the tree. Delete its `wip/…` branch only when everything in it is committed or knowingly dropped.

## Sonnet workstreams

| At the same time | Work |
| --- | --- |
| First | Home · Details · Search · Storage, each in its own tree |
| When Home is merged | Collections and Home by choice |
| When Storage is merged | Downloads pages (DOWN-02 to 07, 11, 12) · Android transfer (DOWN-01, 10) · Profiles (PROF-01 to 08, 10) |
| After those | Next episodes and finished copies (DOWN-08, 09) · Presentation and artwork (PERS-01, 02) |

Three or four at once; five met the usage limit twice. Each gets: the brief, its section of the workstream document, its note, the files it may change, the records, the tests it runs, what it must not touch. None is asked to audit the repository. Scope, architecture, decisions, merging, Git, criteria, whole tests and closure reports stay with the one who directs.

## Devices

Fire TV Stick 4K Plus, Nothing Phone (2a), Xiaomi Pad 7: ask which are there, and for the stick's address. Check what is in front before a run. Use the invented library (`W/tools/lend.sh`, `restore` afterwards), never a device's own. The checks that wait for the phone and the tablet: [the handover, section F](OVERNIGHT-HANDOVER.md#f-devices).

## Limits

- Not allowed: push, merge into `main` or `beta-4`, tag, publish, submit, distribute, deploy, rewrite history.
- Run 3 (Phases 5 to 8) is research only and starts after Run 2's gate. Phases 9 and 10 are out of scope.
- A recommendation is not a decision: D-24, D-25, D-35 and D-54 await the developer.
- No attribution to tools in commits or documents. No addresses, serials, passwords or personal address in files or reports.

## Before any push

A push needs the developer's word. Before it, from the repository's root:

```
E=$(git config user.email)
git log -p --format=%B beta-4..HEAD | grep -cF "$E"                       # 0
git log --name-only --format= beta-4..HEAD | grep -c clean_history.py     # 0
git branch --contains cfdafc8; git branch --contains 71e69ae              # nothing
```

Push one branch by name, never all: the `wip/*` branches are local.

## Done means

| | |
| --- | --- |
| Run 1 | Whole tests on one commit, every criterion judged with its evidence, RUN-1-CLOSURE.md written, what needs a push or a device listed as owed |
| Run 2 | Every record of Phases 3 and 4 built and merged, each criterion judged, pages reviewed at six sizes, isolation shown by tests, Fire TV checked, `RUN-2-CLOSURE.md` with its twelve parts: phase summaries, records, criteria, design decisions, the hero's design, implementation, tests, devices, speed, remaining issues, commits, handover |
| Run 3 | `RUN-3-RESEARCH.md`: scope, records, status, dependencies, open decisions, risks, environments, devices, order, assignments, context files, outputs, complexity, checkpoints |

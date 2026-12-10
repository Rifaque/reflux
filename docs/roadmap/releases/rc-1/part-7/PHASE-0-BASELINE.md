# RC 1 Part 7, Phase 7.0: Windows environment and release baseline (plan)

**Status: executed 2026-12-11; record: [PHASE-0-RESULTS.md](PHASE-0-RESULTS.md).** Part of [Part 7](PART-7.md).

## Objective

Make the Windows workstation Part 7's control environment and establish, on evidence, where the release stands: the machine and its tools, the repository, CI on Part 6's commits, what the release automation can do and what triggers it, and which VMs Phase 7.1 can use.

## Work

| # | Task | Method | Changes made |
| --- | --- | --- | --- |
| 1 | Read the state | CLAUDE.md, AGENTS.md, ROADMAP.md, RC 1's plan, Part 5's plan, Phase 3 plan and results, closeout and review, Part 6's plan, baseline and report, DECISIONS.md, the tracker's status, VERIFICATION.md's recent sections, the store files, WEBSITE.md | None |
| 2 | Windows inventory | CIM queries: OS, build, CPU, memory, disks, GPUs and drivers, displays | None |
| 3 | Tools | Each tool's version, by command; required now, later, optional or not applicable | None (nothing installed or upgraded) |
| 4 | Authentication | `gh auth status` (token redacted), remote reachability, secret and variable **names** only | None |
| 5 | Repository | Branch, HEAD, remote relationship, working tree, tags, releases, worktrees | `git fetch` only |
| 6 | CI | Runs on `a604cb2` and `710312a` by workflow, with every job's result | A failed push rehearsal may be re-run (a push-event run: no tag, no candidate, no secret) |
| 7 | Release automation | Every workflow and script it calls read; Vercel's integration read from GitHub's commit statuses | None |
| 8 | VMs | `VBoxManage list vms` and `showvminfo` (read-only); for the Ubuntu QA VM only, a headless start, read-only commands over SSH, an ACPI shutdown | None to any VM's configuration or snapshots |
| 9 | Documents | Part 7's folder; links from RC 1's plan, ROADMAP.md, CLAUDE.md; VERIFICATION.md and DECISIONS.md entries | Documentation only |
| 10 | Commit and push | Link check, `git diff --check`, review; one commit to `rc-1`, pushed if CI on `710312a` has finished (a push cancels a running CI on the branch) | One documentation commit |

## Boundaries

- Not authorised: a tag, a release or draft, a workflow dispatch, any store action, a production deployment, a merge to `main`, Phase 7.1 or later, RC 2 work, changes to the application.
- The host: no reboot, firmware, driver or system setting change; no installation without an established need and the developer's approval.
- VMs: no deletion, rebuild, snapshot, restore or storage change; no package lifecycle or playback tests; headless only, audio already off.
- No secret, token, password, serial or address in any file or output.

## Exit criteria

| Criterion | Evidence |
| --- | --- |
| Windows environment documented | Results, sections 2 and 3 |
| Repository state verified | Results, section 4 |
| CI on `a604cb2` and `710312a` checked | Results, section 5 |
| Release automation understood | [RELEASE-TRIGGER-MAP.md](RELEASE-TRIGGER-MAP.md) |
| VMs identified, access checked | Results, section 6 |
| Part 7 documented | This folder |
| No publication action | Results, section 8 |

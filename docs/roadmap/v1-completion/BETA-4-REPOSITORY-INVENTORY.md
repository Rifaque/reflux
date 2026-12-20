# Beta 4: branches, worktrees and the remote (2026-12-19)

The audit of every local branch, remote branch and worktree on 2026-12-19, what was removed, what was published, and what is left to decide. "On the line" means present on `feat/b4-states`, the integration branch of Beta 4's Stage 2 (376 commits ahead of `beta-4`, with `beta-4` its ancestor), either as the same commit or as its integrated equivalent (same message; the integration rewrote commits as it merged them, and each was matched by message, the downloads and profiles pages also by their merge commits, `81eca304` and `08231a04`, which name the work they took).

## Since the audit (2026-12-20)

- `feat/b4-sheets` holds four new commits, `e3008b6c`, `632e2d2b`, `1111d263` and `667c1552`, and a documentation commit; local only. The main worktree's uncommitted work named below is in them.
- One worktree added: `reflux-worktrees/split-check`, detached at `667c1552`, clean. It checked each commit alone and built the package for B-231; it can be removed at any time.
- Nothing was pushed, merged or deleted, and `reflux-worktrees/coll` was not touched.

## Remote synchronisation

**Before (22:20 IST, after `git fetch --all --prune`):** 344 commits reachable from local branches and from no remote branch; 0 commits on the remote absent locally (nothing to pull, no divergence). No local branch tracked a remote one. 301 of the 344 are on `feat/b4-states`; the other 43 were the pre-integration copies, the unmerged work below, and the `fit` backup.

**Checked before publishing:** the patch text of all 344 commits for device serials, private addresses, e-mail addresses, keys and signing passwords. Found only test fixtures (`192.168.1.10`, `192.168.1.20` and `192.168.0.1` in address-parsing tests); no serial, no key, no address of a real machine.

**Published:** `feat/b4-states` at `de860a3d`, as a new remote branch, by an ordinary push (no force); it now tracks `origin/feat/b4-states`. A fresh fetch shows local and remote at the same commit (0 ahead, 0 behind). A local backup ref `backup/b4-states-2026-12-19` points at the same commit.

**After:** 44 commits local-only, none of them lost work: 36 pre-integration copies whose equivalents are now on GitHub, 5 commits of the four unmerged branches, the `fit` backup (1) and the prototype (1), plus the branch tips of each. Not pushed, and why:

| Branch | Head | Why it is not on GitHub |
| --- | --- | --- |
| `feat/b4-notif-03` | `591dd497` | Finished, not merged: NOTIF-03, awaiting its merge decision |
| `fix/b4-feed-withdrawal` | `19af1fef` | Finished, not merged |
| `fix/b4-open-with-off` | `e0d786e4` | Merged into `feat/b4-sheets` 2026-12-20 (`27265e6e`); the branch is kept |
| `fix/b4-site-feed-check` | `4b7343ce` | Finished, not merged (includes `19af1fef`) |
| `feat/b4-fit` and `backup/b4-fit-wip-2026-12-19` | `9c7de449`, `d891f8d8` | Unreviewed: the work in progress of the stopped `fit` agent, kept in a backup commit without touching its worktree |
| `proto/run3-previews` | `14eb7a9c` | A prototype, "not for merge" |

`beta-4` and `main` on GitHub were not changed: bringing `beta-4` up to `feat/b4-states` is a merge into the programme's branch, which is the developer's decision.

## Worktrees

53 worktrees before; 11 after. Each removed one was clean (`git status` empty), its branch is kept, and its commits are on the line; removal used `git worktree remove` without force. Ten removals stopped on paths too long for Windows inside their build output, after git had unregistered them; their leftover folders (part of a clean checkout and build output, reproducible from the kept branches) were then deleted.

Removed: b209, b21, b22, b23, base, bgdl, coll2, details, downloads, fixes, glow, gridfocus, h2, home, home11, home12, homecrit, linuxvol, motion, notif, onetap, p1, pages, play, profiles, regfix, s1, search, sidebar, sounds, src, store, taste, triage, upd, verify, volume-native, volume-ui, volume-ui2, walk, walk2, web.

| Kept | Branch, head | State | Why |
| --- | --- | --- | --- |
| `reflux` (main) | `feat/b4-sheets`, `de860a3d` | Dirty: the sheets, season, Details and Home work | Current work |
| `reflux-worktrees/coll` | `feat/beta-4-coll`, `2f54799d` | Dirty (13 changes, 5 untracked) | Protected; not touched |
| `reflux-worktrees/fit` | `feat/b4-fit`, `9c7de449` | Dirty (7 changes, 5 untracked) | Unreviewed; backed up to `backup/b4-fit-wip-2026-12-19` (its `r*.out` logs left out) |
| `reflux-worktrees/fr01` | `verify/b97c3438-walks`, `352a85eb` | Clean | The build of candidate 2, which the device evidence names |
| `reflux-worktrees/feed`, `openwith`, `sitefeed`, `notif03` | as above | Clean | Unmerged work |
| `reflux-worktrees/proto` | `proto/run3-previews` | Clean | Prototype renders |
| `…/Temp/claude/s/p1/rc1wt` | `rehearsal/1.0.0-rc.1`, `8426e31c` | Every tracked file deleted in the working tree, build output untracked | Its branch is on GitHub; removing it needs `--force`, not used |

`reflux-worktrees` itself stays: besides the worktrees it holds `tools/` (`gradle-locked.sh`, which every Gradle run here goes through, the device scripts, candidate APKs, evidence such as `EVIDENCE-2026-12-19.md`) and `notes/`. It can go only once those have another place.

## Local branches

63 before. None deleted: a branch costs nothing once its worktree is gone, and the pre-integration branches are the only copies of their original commits. Proposed for deletion, each with its equivalent on the line (pending review): `feat/b21-home-evidence`, `feat/b4-downloads-profiles`, `feat/b4-motion`, `feat/b4-navigation`, `feat/b4-notifications`, `feat/b4-one-tap-download`, `feat/b4-pages`, `feat/b4-playback`, `feat/b4-sources`, `feat/b4-updates`, `feat/b4-website`, `feat/run3-*` (nine), `fix/run3-*` (four), `test/run3-*` (three), `test/b22-named-criteria`, `stage/b4-2.1-2.2` (all ancestors of the line: nothing would be lost); `feat/beta-4-bgdl`, `-bgdl-2`, `-coll-2`, `-downloads`, `-fixes`, `-home11`, `-profiles`, `-sounds` (rewritten into the line, matched commit by commit).

## Remote branches

16 before, 17 after (`feat/b4-states` added). Proposed, not done:

| Remote branch | Proposal | Reason |
| --- | --- | --- |
| `main`, `beta-3`, `beta-4`, `rc-1`, `planning/v1-completion-stage-1` | Keep | Default, release and programme history |
| `rehearsal/1.0.0-rc.1` | Keep | Release rehearsal history; its one commit is not on the line |
| `feat/b4-states` | Keep | The integration line |
| `feat/beta-4-foundations` | Delete | An ancestor of the line: every commit is on `origin/feat/b4-states` |
| `feat/beta-4-coll`, `-details`, `-home`, `-search`, `-store` | Delete after review | Each commit's integrated equivalent is on the line (matched by message); the originals stay in local branches |
| `wip/beta-4-coll-2026-12-14`, `-details-`, `-search-`, `-store-` | Keep until reviewed | Each ends in a `wip:` commit (unfinished state of 2026-12-14) found nowhere on the line |

Tags: the four release tags are on GitHub; the three `tags/refs/backup/original/20261127/…` are local only, from the 2026-11-27 history rewrite, and stay.

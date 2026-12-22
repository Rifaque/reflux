# GitHub contributor cleanup

**Checked 2026-12-15.** Why the GitHub repository still lists a second contributor after the history rewrite and force-push of 2026-12-14, what was found, and what is prepared. Private addresses are not written here: identities are given by name, domain and the first eight characters of the address's SHA-1.

## Result in one paragraph

The contributor list is **not** a stale cache. Twenty-two commits on every branch, `main` included, are still authored and committed as `Claude` with an `anthropic.com` no-reply address. That address belongs to a GitHub account, so GitHub links the commits to it, and the contributors list counts them. The rewrite of 2026-12-14 replaced the lowercase text `claude` only: the name `Claude` (capital C) and an address without `claude` in it were left unchanged. A targeted correction of those 22 identities has been prepared and rehearsed on a copy. It has **not** been applied to this repository or pushed. Pushing needs the developer's word, and it has to wait until no workstream is committing.

## What GitHub reports

| Source | Result |
| --- | --- |
| `GET /repos/Rifaque/reflux/contributors` | `Rifaque` 435, `claude` 22 |
| `GET /repos/Rifaque/reflux/stats/contributors` | `claude` 22, `Rifaque` 434 (statistics are computed separately and lag slightly) |
| `GET /repos/Rifaque/reflux/commits?sha=main&author=claude` | 22 commits: GitHub associates them with the `claude` account |
| `main` on GitHub | 457 commits: 22 `Claude`, 435 linked to `Rifaque` |

The contributors list and graph are computed from the **default branch** (`main`). The 22 commits on `main` account for the whole `claude` entry.

## What the history contains

Every ref, local and remote (40 refs after `git fetch`):

| Author and committer | Domain | Address hash | Commits (all refs) | Linked on GitHub to |
| --- | --- | --- | --- | --- |
| Rifaque | gmail.com | `91a9c006` (the repository's `user.email`) | 931 | Rifaque |
| Rifaque | gmail.com | `eedfe57d` (the address the 2026-12-14 callback wrote) | 30 | Rifaque |
| Rifaque | users.noreply.github.com | `c0670d1a` | 12 | Rifaque |
| **Claude** | **anthropic.com** (`noreply@`) | `b6470911` | **44: 22 on branches, 22 more in local backup refs** | **claude** |

- Author and committer are the same identity in every commit.
- The 22 commits are all dated 2026-10-08 (from `feat(sources): read-only WebDAV source` to `refactor(library): split writes and metadata APIs out of Library`). They are ancestors of **every** branch: `main`, `beta-3`, `beta-4`, `rc-1`, the six `feat/beta-4-*` branches, `planning/…`, `rehearsal/…`, and the four `wip/…` branches, on GitHub and locally.
- The other 22 are older copies reachable only from local refs under `refs/backup/` (from the clean-up of 2026-11-27). They have never been pushed.
- No other identity variant exists (no `CLAUDE`, no `Claude Code`, no other AI domain).

### Co-author trailers

No branch contains a `Co-Authored-By` trailer (`main`, `beta-3`, `beta-4`, `rc-1`, `feat/beta-4-foundations`: 0). In this clone they remain only under the tags `v0.9.0-beta.1` and `v0.9.0-beta.2`, in the history of published releases that is no longer on a branch: 305 trailers (Opus 297, Sonnet 7, Fable 1). Trailers do not count in GitHub's contributor list, but GitHub shows a co-author's avatar on the commit page.

### Tags on GitHub

The force-push of 2026-12-14 pushed branches (`--all`), not tags. The three tags on GitHub still point to commits from **before** that rewrite: `v0.9.0-beta.1` → `2113fb5`, `v0.9.0-beta.2` → `ff98a0d`, `v0.9.0-beta.3` → `7113a04`. This clone has none of those objects: its own tags were rewritten and point elsewhere. The GitHub API shows the same 22 `claude` commits under `v0.9.0-beta.2`. These tags keep the old commits reachable on GitHub, but they do not enter the contributor count, which follows `main`. The tags carry published releases, so moving them is a separate decision (below).

## Why the 2026-12-14 rewrite missed them

```
--email-callback "return email.replace(b'claude', b'<a personal address>')"
--name-callback  "return name.replace(b'claude', b'Rifaque')"
```

`bytes.replace` is case-sensitive and replaces a substring. The name is `Claude`, which does not contain `claude`, and the address's local part is `noreply`, so neither callback changed these 22 commits. The 30 commits under `eedfe57d` are the ones it did change; that address is linked to the Rifaque account (all 435 non-`Claude` commits on `main` are attributed to Rifaque, those 10 included).

## Attribution setting

| Question | Finding |
| --- | --- |
| Which tool reads it | Claude Code, from `settings.json` in its configuration directory (`CLAUDE_CONFIG_DIR` if set, else `~/.claude`) |
| Valid value | `"attribution": false` turns off the commit trailer, the pull-request line and the session link; it needs Claude Code 2.1.281 or later (installed: 2.1.347). The object form `{"commit": "", "pr": ""}` is also valid. `includeCoAuthoredBy` is deprecated. Source: code.claude.com/docs/en/settings-reference, "attribution" |
| Where it was | **Not in any settings file.** `attribution: {"commit": ""}` was in `~/.claude.json`, which is the default directory's state file, not a settings file. This machine runs with `CLAUDE_CONFIG_DIR=~/.claude-account2`, whose `settings.json` had no such key |
| Effective? | No. In this session the tool still asked for a `Co-Authored-By` line (left out under CLAUDE.md's rule) |
| Done | `"attribution": false` added to `~/.claude-account2/settings.json` and `~/.claude/settings.json`, each backed up beside it as `settings.json.bak-2026-12-15`. After the change, the tool stopped asking for attribution lines in the same session |

**Where the 22 commits came from:** they were *authored* as `Claude`, not given a trailer. Commits made by Claude Code on the web carry that identity; a remote branch `claude/sweet-cerf-lgpf3e` existed (kept under `refs/backup/branch-cleanup-20261127/remote/`). The settings above do not change that identity. Work done in a cloud session must have its commits re-authored before it is merged, or it should be committed locally.

## Prepared correction

The smallest change that removes the `claude` entry: map that one identity to the repository's own identity, in author and committer, on every branch. Nothing else changes.

```
# mailmap built at run time, so no address is written to a file in the repository
printf '%s <%s> Claude <noreply@anthropic.com>\n' "$(git config user.name)" "$(git config user.email)" > "$TMP/mailmap"
git filter-repo --force --mailmap "$TMP/mailmap"
```

**Rehearsed** on a mirror clone in a temporary folder (2026-12-15):

| Check | Result |
| --- | --- |
| Tree of every branch and tag | Identical before and after (40 refs compared) |
| Commit count of every ref | Identical |
| `anthropic.com` identities on branches and tags | 0 (22 remain under local `refs/backup/original/20261127/tags/*`, whose names clash with tags and which filter-repo did not rewrite: never pushed, can be deleted) |
| Other identities | Unchanged; the 22 join `91a9c006` |
| Commit messages | Identical except short hashes of rewritten commits, which filter-repo updates (116 lines on `feat/beta-4-foundations`; zero differences with hex hashes masked) |
| Time | Under two seconds |

**Effects to accept before applying:**

1. Every commit hash changes again, on every branch. Documents that cite hashes need a commit map such as `docs/history/verification/COMMIT-MAP-2026-12-03.md` (filter-repo writes `.git/filter-repo/commit-map`).
2. Every branch on GitHub must be force-pushed again. Anyone else's clone must be re-cloned.
3. It must not run while any workstream is committing in `../reflux-worktrees/`.

## Steps, for when the developer approves

1. Stop the workstreams; commit or save each tree's work (its `wip/…` branch is rewritten with the rest).
2. A new local bundle of all refs beside `before-history-cleanup.bundle` (local only; never pushed).
3. In the repository's root, with a clean tree: the two commands above. Then, in each tree under `../reflux-worktrees/`, `git status`: the files must be exactly as before (the trees are the same; only commit metadata changes).
4. Verify: `git log --all --format='%ae %ce' | grep -c anthropic` gives 0 apart from `refs/backup/*`; trees of every branch unchanged; the privacy checks under [Before any push](#before-any-push).
5. Write the commit map to `docs/history/verification/COMMIT-MAP-<date>.md`.
6. Force-push the branches by name with `--force-with-lease`. **Requires the developer's explicit word.**
7. Tags: the developer decides whether `v0.9.0-beta.1`, `-beta.2` and `-beta.3` on GitHub are moved to the rewritten commits. Moving them leaves the published releases attached to commits with the same trees; leaving them keeps the old commits (with the `claude` identity and the trailers) visible on GitHub under those tags. Either way the contributor list is not affected.
8. After the push: check `contributors` again. GitHub recomputes the list and graph after a push to the default branch; the statistics endpoints answer `202` while they compute. There is no official button to recompute. Old commit objects stay reachable by hash until GitHub's own garbage collection, which GitHub Support can be asked to run (their documented route for removing data from a repository).

## Not done

- The correction is not applied locally and nothing is pushed: pushing needs the developer's word, and four workstreams are committing in their trees today.
- The contributor list will show `claude` until the corrected `main` is pushed. No cache will remove it, because the metadata on GitHub still names that account.

## Before any push

A push needs the developer's word. Before it, from the repository's root (the branch compared is `beta-4`):

```
E=$(git config user.email)
git log -p --format=%B beta-4..HEAD | grep -cF "$E"                       # 0
git log --name-only --format= beta-4..HEAD | grep -c clean_history.py     # 0
git branch --contains cfdafc8; git branch --contains 71e69ae              # nothing
```

Push one branch by name, never all: the `wip/*` branches are local.

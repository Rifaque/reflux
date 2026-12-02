# Commit map of the commit-message cleanup on `beta-3` (2026-12-03)

> **Historical record.** On 2026-12-03 the messages of seven commits on `beta-3` (all after `main`'s `4d795de`) were reworded so that they describe the change rather than how the work was organised. This was approved by the developer after a read-only audit of the whole history.
> - **Unchanged:** every tree, author, author date, committer and committer date, and the order and parents of the commits.
> - **New hashes:** the seven reworded commits and the seven later commits that descend from them. Their messages are otherwise unchanged.
> - **Not touched:** `main`, every tag (`v0.9.0-alpha.2`, `-beta.1`, `-beta.2`, `-beta.3`), every GitHub release, attestation and published artifact, and the local `refs/backup/*` refs.
> - **Old hashes in the documents:** the documents cite commits by their **old** short hashes (for example the push investigation of `a2b6314` in DECISIONS.md). They are left as written: find the new hash here. The original commits are kept in a backup bundle outside the repository.

Oldest first.

| Old | New | Reworded | Tree (unchanged) | Old subject | New subject |
| --- | --- | --- | --- | --- | --- |
| `c54ba0b0eb7c88c4c90e121623e4af62001c9d1e` | `e0276a8e860fcc0148ed623fe0f498e074fadb85` | yes | `1572369bea92` | docs(beta 3): the release recorded; the owner's acceptance; B-122 | docs(beta 3): record the Beta 3 release and the installer's acceptance; B-122 |
| `703e85073f7227c99294c9afaed78d0390bf1cd7` | `bc04ff76d60120b639e78c6618f81563252a0efc` | yes | `bbfb2aa5193f` | docs(beta 3): the final audit and the fresh-session handover | docs(beta 3): final release audit and status summary |
| `851d7089505d2b2439d04bd6519e2f6b2d660c7c` | `9b855691979bb49a3486adea19d2af0b8fbabbce` | no (parent changed) | `9b2bbd8b6349` | docs(beta 3): observation register opened; B-123 cause chain; B-061 and B-050 re-read | (same) |
| `eedaeabdab2f760e96bde319662ebee883b60efb` | `4735dbff91aa980e4d54b713ac05fa79697379cd` | yes | `cbe3974954a8` | docs(beta 3): the owner's day-0 decisions applied; Android upgrade on the emulator; main green | docs(beta 3): day-0 decisions; Android upgrade on the emulator; main CI green |
| `186f2d87e942b13fda3cd1a740fe678f8dc15844` | `aa8653688e7670ea70accd312d2fafe56b2467d4` | no (parent changed) | `0b3cb969f0d1` | docs(beta 3): store consoles read: Play's opt-in and 14-day criteria met; Amazon has one tester | (same) |
| `cd18f0a693086cda6d048ad344102b409ca4e421` | `f0a582285efcc068bdac511322cf53eb56300d66` | no (parent changed) | `4c273ae53a5c` | docs(beta 3): Play statistics read: 4 users on 90032, no 90033 data yet; Open testing locked until production access | (same) |
| `448dad574de15e882623dfcd47cfda35931856ac` | `8d57bbbedf77a8692bcdcd3bff5bb9c6acbf0648` | no (parent changed) | `7b2d505a436b` | docs(beta 3): announcement record searched, draft not sent; device and acceptance checklists; production and Amazon readiness | (same) |
| `a2b6314b4f52085603202b3b505bae914ff89c86` | `64fea7cb6dc3c5d5d85bac29c368fe95b623d75f` | no (parent changed) | `3f60aaaddc2c` | docs(beta 3): B-124's re-run held (it would re-run the Android and Windows rehearsal too); Fire TV tester instructions | (same) |
| `d26982524ff31c6f2e62cf4398fa13aa8377708e` | `cd193076ce80614373f93b0f9b8f7e1707401f30` | no (parent changed) | `35f072055054` | docs(beta 3): B-124 recorded as a transient Maven Central 429, not re-run; Fire TV recruitment approved | (same) |
| `370a3601f167ca754a7a4b22b7542c918b918a44` | `db809a64c4e0307b9c158c6badfb26228b5ad840` | yes | `b9b5db70fea4` | docs(beta 3): the push of a2b6314 traced to the agent's own command; B-124 closed by the owner | docs(beta 3): correct the record of how a2b6314 was pushed; close B-124 |
| `7398a0233fce7474fdfeca303bb0f824970f22e4` | `eae2ee7e4abd0b3127a40e6027ef852bcd055543` | yes | `ea9385770a11` | docs(beta 3): the owner's standing operating mandate for Beta 3 qualification recorded | docs(beta 3): record the Beta 3 qualification operating policy |
| `1d35f24befa01b3ec87d721062a6612a6f3d9766` | `dd9dfb5cc78a9b70cc80ee59f89646120fb2d291` | no (parent changed) | `0a32aae75c1a` | docs(beta 3): second emulator upgrade run passes; B-061 traced through Skiko's source; one device availability list | (same) |
| `2a3bef6ed7286a56cfc7ce34e45a79ab22abef15` | `fa39f0083df06b1bebb381cfdc8c81475f522745` | yes | `e67d717f3996` | docs(beta 3): qualification decision (INCONCLUSIVE) with the verification matrix and exit criteria; no Play announcement, by the owner; B-061 upstream report drafted, not submitted | docs(beta 3): qualification decision (inconclusive) with the verification matrix and exit criteria; Play announcement not sent; B-061 upstream report drafted |
| `dbaa16071c0bad17f477006a9f2c9106fa76a4a3` | `04104157648f25796650aafa961d3101d5fd8901` | yes | `150fb444ba09` | docs: Beta 3 qualified for beta distribution; RC 1 planning checkpoint with a native Linux package for Ubuntu | docs: Beta 3 qualified for beta distribution; RC 1 plan with a native Linux package for Ubuntu |

**Reason for each rewording:**
- the messages carried wording about approvals, sessions, handovers, checkpoints or an agent instead of the change itself;
- technical content, bug IDs and run IDs were kept;
- `2a3bef6` keeps the verdict of its day, "(inconclusive)".

**How it was verified:**
- each new commit's header (tree, author, committer, with their dates) equals the old one's, apart from its parent;
- the old and new tips have no file difference (`git diff` empty);
- the commit count (14), the order and the absence of merges are unchanged;
- the seven new messages match the approved mapping exactly.

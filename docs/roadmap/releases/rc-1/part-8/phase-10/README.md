# RC 1, Part 8.10: Linux credential persistence and Secret Service reliability

**Status: complete (2026-12-12), PASS WITH DOCUMENTED LIMITATIONS ([closeout](CLOSEOUT.md)).** A bridge phase between [Part 8](../PART-8.md) (closed 2026-12-11, PASS WITH DOCUMENTED LIMITATIONS; its verdict is unchanged) and [Part 9](../../part-9/PART-9.md) (not started). It was run under the developer's brief of 2026-12-12 for [B-171](../../../../../BETA-BUG-TRACKER.md#b-171-linux-a-server-or-share-sign-in-kept-in-the-keyring-loses-its-token-when-reflux-restarts) and [B-172](../../../../../BETA-BUG-TRACKER.md#b-172-linux-the-first-sign-in-fails-while-the-keyring-asks-for-a-new-keyrings-password). It authorises no release: no version, tag, store, website or `main` change.

## Objective

Linux sign-ins kept in the Secret Service survive a restart whole. A sign-in that cannot be kept, or cannot be read back, says so and what to do; it never fails silently. Connections already damaged are detected and recovered by signing in again, never deleted.

## Documents

| Document | What it holds |
| --- | --- |
| [RESEARCH.md](RESEARCH.md) | The specification, upstream source, issue trackers and forums read, with links and the access date |
| [ROOT-CAUSE.md](ROOT-CAUSE.md) | B-171 and B-172, separately: cause, conditions, what is affected, the reproduction on five distributions |
| [DESIGN.md](DESIGN.md) | Options A to D weighed; what was chosen, why, and its security and compatibility |
| [QUALIFICATION.md](QUALIFICATION.md) | Tests, CI, and the distribution matrix (containers and disposable VMs) |
| [CLOSEOUT.md](CLOSEOUT.md) | The verdict, the exit criteria one by one, the issues, and the handoff to Part 9 |

## Work, in order

1. Reconstruct the repository's and the issues' state (`rc-1` at `0831460`, CI and the rehearsal green).
2. Investigate in five parallel reviews: the Secret Service adapter, `ProcessRunner`, the credential architecture, the keyring under automatic login (Fedora's oo7), and security and regression.
3. Reproduce with synthetic credentials in containers: GNOME Keyring encrypted and unencrypted, libsecret's API, oo7.
4. Research, root cause, then design, before the code was changed.
5. Implement and test: unit, process, real Secret Service, restart, Windows and Android regressions.
6. Qualify on Linux distributions in disposable VMs and containers.
7. Update the tracker, DECISIONS.md, the roadmap, VERIFICATION.md, and the security, privacy, architecture and release documents; commit, push to `origin/rc-1`, and confirm CI and the rehearsal.

## Rules

From the brief: no secret in arguments, logs, messages or diagnostics; no plaintext fallback while a Secret Service answers; no custom unlock system and no change to PAM, the display manager or the keyring's configuration; no deletion of a connection and no attempt to rebuild a token. Disposable VMs only: the QA VMs and the 17 `reflux-qualify-*` Docker volumes are left as they are. B-171 and B-172 keep their IDs and close only when their acceptance criteria are met.

# Part 8.10: closeout

**Verdict: PASS WITH DOCUMENTED LIMITATIONS (2026-12-12).** Part 8's own verdict is unchanged. This approves no release: nothing was tagged, published, deployed, submitted or merged, and the version is the same.

## Dispositions

| Issue | Cause | Disposition |
| --- | --- | --- |
| [B-171](../../../../../BETA-BUG-TRACKER.md#b-171-linux-a-server-or-share-sign-in-kept-in-the-keyring-loses-its-token-when-reflux-restarts) | GNOME Keyring's unencrypted keyring keeps only a secret's first line; Reflux stored several, and said nothing when the rest was gone | Fixed, **Verified (Linux VM)** |
| [B-172](../../../../../BETA-BUG-TRACKER.md#b-172-linux-the-first-sign-in-fails-while-the-keyring-asks-for-a-new-keyrings-password) | Reflux gave the keyring's prompt 10 s; on Fedora 45 under automatic login no application can store a secret | Fixed, **Verified (Linux VM)** with GNOME Keyring. Where the desktop refuses (Fedora under automatic login, Debian 13's first session), Reflux says so and keeps nothing |
| [B-174](../../../../../BETA-BUG-TRACKER.md#b-174-linux-a-keyring-unlocked-after-reflux-has-started-is-read-only-at-the-next-start) | Sources are opened once, at start | New, **Open**, proposed Low |

## Exit criteria

| Criterion | Met | Evidence |
| --- | --- | --- |
| Root causes established, separate dispositions | Yes | [ROOT-CAUSE.md](ROOT-CAUSE.md) |
| Fix; no secret exposed; no silent truncation or authentication failure | Yes | [DESIGN.md](DESIGN.md); `46b4367`, `ead7b52` |
| Existing references compatible; a recovery path | Yes | Upgrades over a truncated connection (four VMs) and a whole one (Fedora) |
| Unit, `ProcessRunner`, real Secret Service, restart and VM tests | Yes | [QUALIFICATION.md](QUALIFICATION.md) |
| Windows and Android regressions | Yes | Local runs on `bbbba9e`'s code, CI on `ead7b52` |
| Cross-distribution qualification to the matrix | **In part** | Five distributions in VMs; CachyOS and Manjaro in containers only |
| Research, decision, tracker, verification, Part 9 handoff | Yes | [RESEARCH.md](RESEARCH.md), DECISIONS.md, the tracker, VERIFICATION.md, and below |
| Committed, pushed, CI and rehearsal green | Yes, for the code (`ead7b52`) | Runs 48978952536 and 48978952484 |

**Why not PASS:** CachyOS and Manjaro had no VM run. The other gaps are in [QUALIFICATION.md](QUALIFICATION.md#not-covered).

## Handoff to Part 9

1. **B-171 no longer blocks a Linux release, on the evidence here.** Whether the release goes ahead is Part 9's assessment and the developer's decision.
2. **The candidate must be built from `ead7b52` or later.** Part 7's candidate, and any package from before `46b4367`, has B-171.
3. **Release notes:** someone who signed in with an earlier build on an unencrypted keyring is asked to sign in once more. Going back to an earlier build needs a new sign-in too.
4. **To decide:** B-174's priority, and whether CachyOS, Manjaro or KDE with KWallet need a desktop run before the support matrix names them.
5. **For the support matrix:** on Fedora 45 a server sign-in needs a password login. On Debian 13 a new account needs a second login.

# RC 1 Part 7: dependencies and risks

> **Historical baseline (2026-12-11).** This register belongs to the closed [Part 7](PART-7-CLOSEOUT.md) and its candidate. It is the starting point for [Part 9](../part-9/PART-9.md)'s fresh register, not the current one. Its dates (the candidate's expiry, 2026-12-24T20:47:54Z) are historical facts.


Opened in Phase 7.0 (2026-12-11); each phase updates it at its exit. **Updated at the end of Phase 7.4 (2026-12-11): the table below is the form the go/no-go review used.** It continues Part 5's [risk register](../part-5/PHASE-3-RESULTS.md#risk-register-for-the-rc-1-decision) and Part 6's [remaining limitations](../part-6/PART-6-QUALIFICATION-REPORT.md#13-remaining-limitations); issue detail stays in the [tracker](../../../../BETA-BUG-TRACKER.md). Recommendations are judgements for the developer to accept or reject.

## Dependencies

| # | Dependency | Needed by | State (2026-12-11) |
| --- | --- | --- | --- |
| D1 | `Reflux-QA-Ubuntu-26.04` boots and is reachable over SSH from Windows | 7.1, 7.2 | **Met**: started headless, SSH by key, shut down by ACPI ([results](PHASE-0-RESULTS.md#6-vm-availability)) |
| D2 | `sudo` in a disposable Ubuntu 26.04 machine for `dpkg` | 7.1 | **Not met (7.1: BLOCKED).** `sudo` asks for a password; a throwaway root-by-default WSL distribution was tried and refused by the session's permission check and was not worked around. The developer runs `tools/qa/deb-lifecycle.sh` ([PHASE-1-RESULTS.md](PHASE-1-RESULTS.md#2-the-deb-lifecycle-blocked)) |
| D3 | A clean starting state in the Ubuntu VM for a fresh install | 7.1 | Part 5's `reflux 1.0.0~rc.1` is installed, with user data. Left as it was. A clone from the snapshot is possible (23 GB chain, 77 GB free) but carries the same account |
| D4 | `Reflux-QA-CachyOS` | 7.1 (B-165, if re-run), 7.2 (tarball smoke) | Registered, powered off, snapshot "clean, before Reflux"; SSH forward on 127.0.0.1:2223; not started in 7.0 |
| D5 | `Reflux-QA-Windows-11` | 7.2 (installer smoke) | Registered, powered off, snapshot "clean, before Reflux"; no SSH forward; not started in 7.0 |
| D6 | Docker Desktop | 7.1 (container checks, optional) | Installed (client 29.9.3); engine not running |
| D7 | The physical laptop booted into Ubuntu | 7.1 (B-161 re-run, optional) | Needs the developer to reboot the host into Ubuntu; not done without them |
| D8 | Physical devices: phone, tablet, Fire TV Stick | 7.1 (B-169), 7.3 (Fire TV screenshots), 7.5 (acceptance) | None attached (`adb devices`: 0) |
| D9 | Google Play production-access decision | 7.5 (the track) | **PENDING** on 2026-12-11 ("We're reviewing your application form"); Open testing not available ([PHASE-3-RESULTS.md](PHASE-3-RESULTS.md#3-google-play)) |
| D10 | The developer's word for each outward step | 7.2 (promotion commit, candidate), 7.5 (everything) | Not given; not asked for in 7.0 |
| D11 | Maven Central and Ubuntu mirrors for hosted runs | 7.2 | External; `710312a`'s rehearsal failed once on a Maven Central 429 and passed on re-run |

## Release risks

| # | Risk | Severity | Evidence | Handling and recommendation |
| --- | --- | --- | --- | --- |
| R1 | [B-161](../../../../BETA-BUG-TRACKER.md#b-161): full-screen frame drops on the 4K HDMI screen driven by NVIDIA while Intel draws | Medium | Part 3: 60 and 89 drops; Part 6: 0 to 4 in 4 runs, with NVIDIA's libraries newer than its kernel module. Cause unknown; not fixed | Since Part 6 the laptop has been rebooted (Windows last booted 2026-12-10 18:30 local), so its next Ubuntu boot should load matching NVIDIA versions: the condition for Part 6's optional re-run. A Windows VM cannot reproduce it. Recommend: a known issue for RC 1 unless the re-run shows the drops again |
| R2 | [B-165](../../../../BETA-BUG-TRACKER.md#b-165): sound breaking up | Not set | Not reproduced on physical Ubuntu (1 gap of 21.3 ms in 33 plays; `mpv` worse on 5.1 AC-3); the CachyOS VM's condition never re-run | Phase 7.1: re-run in the CachyOS VM with the continuity measure, or record its condition as unqualified. Never closed on clean logs |
| R3 | [B-159](../../../../BETA-BUG-TRACKER.md#b-159)'s fix outside Arrow Lake | — | Fixed and verified on Arrow Lake only; driver-level cause unknown; about a third of a core more at 2160p; one unexplained burst of 714 drops | Keep Part 6's evidence; a known limitation in the notes; no repetition without a reason |
| R4 | [B-168](../../../../BETA-BUG-TRACKER.md#b-168) verified in nested KWin only | — | KWin 6.6.7 nested on the physical laptop; not physical KDE, not Plasma 6.8.4 | A KDE run in the CachyOS VM in 7.1 would add a VM result, not a physical one |
| R5 | The `.deb`'s `dpkg` lifecycle not run since Part 5 | High for Linux in RC 1 | Part 6 could not (no root, VM or container) | Phase 7.1 in the Ubuntu VM (D1 to D3) |
| R6 | Plex playback untested | — | Blocked: no account; a Plex server cannot be confined to loopback | Carried as a limitation unless the developer provides a way |
| R7 | NVIDIA rendering, other Intel generations, AMD, physical KDE, CachyOS physical, sound-card timing, VM suspend | — | Not exercised in Part 6 | Carried as limitations; none to be called passed |
| R8 | [B-169](../../../../BETA-BUG-TRACKER.md#b-169): phone Search with the mini-player open | Not set | Emulator, 2 of 2 | Check on the physical phone (D8) before 7.4 |
| R9 | The candidate's files expire 14 days after the candidate run | — | `release.yml`'s artifact retention | Tag and promote within 14 days of the candidate, or build it again |
| R10 | `main` is unprotected; the local CLI can tag, dispatch and publish | — | No branch protection or ruleset; token scopes `repo`, `workflow` | Procedure only: Part 7's rules ([trigger map](RELEASE-TRIGGER-MAP.md#guards-and-their-limits)) |
| R11 | A push to `rc-1` cancels the branch's running CI | — | `ci.yml` concurrency | Push only after the previous run ends, or record the cancelled run |
| R12 | Host memory with several VMs | — | 31.4 GB host; Ubuntu VM 8 GB, CachyOS 6 GB, Windows VM 8 GB | One or two VMs at a time; no live snapshots (they stalled guests and the host in Part 5) |
| R13 | A fourth VM, another project's, forwards the same host port 2222 as the Ubuntu QA VM | — | `showvminfo` | Never run both at once; that VM is not Reflux's and is not touched |
| R14 | The DualSense gap; RC 1 exit criterion 5 on the laptop | — | Part 4 and Part 5's open decisions | The developer's decisions by 7.4 |
| R15 | Mobile LCP of `/` above 2.5 s (lab) | Low | Part 5 | Revisit in 7.3 |
| R16 | Immutable releases' setting unknown | Low | Not returned by the API | Read in the repository settings before 7.5 |

## Added in Phases 7.1 to 7.4

| # | Risk | Severity | Evidence | Handling |
| --- | --- | --- | --- | --- |
| R17 | The candidate's `.deb` lifecycle is unrun | High for Linux in RC 1 | [PHASE-1-RESULTS.md](PHASE-1-RESULTS.md); static checks of the candidate's own package in [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md) | A condition of the go/no-go: the developer runs the script before the Linux files are published, or accepts publishing them without it |
| R18 | Maven Central rate-limits the Linux job's `checkRuntime` probe on a first attempt | Low (tooling) | HTTP 429 on the first attempt of three runs across two commits (`710312a` rehearsal, `77f4aac` rehearsal, `77f4aac` candidate); each passed when only the failed job was re-run | Re-run the failed job (same run, no new dispatch); not a source defect. Caching or retrying the probe in the workflow would be a fix; not done (the freeze) |
| R19 | The candidate's files expire on **2026-12-24 20:47:54 UTC** (the `release` artifact) | Medium | Artifact API | Phase 7.5 must tag and promote before then, or build a new candidate |
| R20 | Amazon App Setup reads "Incomplete" | Low to medium | Console, 2026-12-11 | The developer reads which item; Live App Testing ran with it for Beta 3 |
| R21 | Play production access pending | Gating | Console | The release waits for Google; no workaround is proposed |
| R22 | B-169 on a physical phone unknown | Low | Emulator only | In the known issues; check when a phone is attached |

## Release blockers

**None known on 2026-12-11.** The conditions and accepted limitations are in [PHASE-4-RESULTS.md](PHASE-4-RESULTS.md).

> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Beta 3 qualification decision

**The authoritative statement of Beta 3's (`0.9.0-beta.3`) qualification and of what is proven about it.** Decided by the developer on 2026-12-02 (DECISIONS.md, "Beta 3 qualified for beta distribution"). It points to the details and does not repeat them:
- observations, store readings and the personal-issue table: [BETA-3-OBSERVATION-REGISTER.md](BETA-3-OBSERVATION-REGISTER.md);
- device checklists, the issues' acceptance evidence and store readiness: [BETA-3-QUALIFICATION-CHECKLISTS.md](BETA-3-QUALIFICATION-CHECKLISTS.md);
- each issue: [the tracker](../../BETA-BUG-TRACKER.md);
- each result with its environment: [VERIFICATION.md](../../verification/VERIFICATION.md);
- what comes next: [RC-1-PLAN.md](../../roadmap/releases/rc-1/README.md) (planning only).

## 1. Decision: **Beta 3 is QUALIFIED FOR BETA DISTRIBUTION**

**The developer's milestone decision (2026-12-02). The Beta 3 milestone is complete.**

**Basis.** Reflux is a hobby project whose primary user is its developer. The developer:
- tested the released Beta 3 Windows build (downloaded from the website) and its installer in real use;
- confirmed that the bugs of concern are fixed and that no known critical defect prevents moving forward;
- accepted the remaining testing limitations listed below.

The closed testers are mostly friends and family without home media servers. Their adoption, an announcement and an observation window dependent on their activity are **not** gates for Beta 3. Neither is physical testing of every platform, nor of devices that are not available.

**The release is the existing, immutable candidate:**
- `7113a046decb23af0d177d244e8c6d77b7ec9f1d`, tag `v0.9.0-beta.3`;
- release run 46826961179, promotion run 46856456836.

No new build was created. No tester communication was sent: the prepared Play announcement stays unsent, by the developer's decision.

**What this decision does not mean:**
- that every platform was tested on physical hardware;
- that testers actively use Reflux;
- that Reflux is free of bugs;
- that Beta 3 is a stable release;
- that 1.0, or RC 1's implementation, is authorised.

**How the evidence stands** (the matrix in section 4 is unchanged: no BLOCKED or NOT TESTED result was turned into a pass):

| Category | What it covers |
| --- | --- |
| **Verified** (checked by machine on the released files or the candidate) | Identity, checksums, attestations and signing (section 2); CI and release runs (section 3); installer tests on physical Windows (Q-03, Q-04) |
| **Developer-tested** (the developer's own use of the released build) | Windows: the website download and its installer; daily use with the developer's library; the bugs of concern fixed (Q-05) |
| **Emulator, VM and container evidence** | Android upgrade 90032 → 90033 keeping data (Q-11, Q-12); Android, tablet and TV walks (Q-10, Q-16, Q-19); Linux containers and the Ubuntu VM (Q-07, Q-08) |
| **Untested physical scenarios** | Nothing Phone and Pad 7 store upgrades (Q-14, Q-15); Fire TV through Beta Hub (Q-17); a physical Linux desktop (Q-09); a controller held by a person (Q-20); Google TV hardware (none exists) |
| **Optional additional confidence** | The checklists in [BETA-3-QUALIFICATION-CHECKLISTS.md](BETA-3-QUALIFICATION-CHECKLISTS.md), section 2; Play's 90033 statistics (from about Dec 4); any tester report. Useful follow-up, not Beta 3 blockers |
| **Known limitations** | Section 9 |

**Open issues stay tracked** (section 5). Their status is unchanged by this decision:
- the 19 personal issues keep their states, for the developer to accept, reject or defer one by one;
- B-061 remains an investigation, its Direct3D/Skiko explanation a hypothesis.

**History of the verdict:**
- **The final audit (2026-12-02):** "FAIL (exit not yet justified)".
- **This document's first version (the same evening):** "INCONCLUSIVE".

Both judged Beta 3 against BETA.md's exit, which is the gate from the beta to 1.0, and against tester adoption, which the developer does not require for this milestone. Their findings of fact remain correct and are kept in sections 2 to 6. The developer's decision replaces their verdicts.

## 2. Candidate identity and release integrity: **verified** (re-checked 2026-12-02 evening)

| Item | Value | How verified (this session) |
| --- | --- | --- |
| Version | `0.9.0-beta.3`; Android versionCode **90033**, package `dev.rsxdevelops.reflux`, targetSdk 36, not debuggable; Windows 0.9.33; Linux 0.9.0~beta.3 | The release's `manifest.json` (downloaded with `gh release download`) |
| Source commit | `7113a046decb23af0d177d244e8c6d77b7ec9f1d` | `manifest.json` "commit"; the tag `v0.9.0-beta.3` is annotated and resolves to it; it is an ancestor of `origin/main` (`4d795de`) and of `origin/beta-3` |
| Candidate CI | **46826944804**: success, 18 of 18 jobs | The final audit (`gh run view`) |
| Candidate release run | **46826961179**: build jobs success | The final audit; the SLSA attestation of the Linux tarball names `release.yml` and `actions/runs/46826961179/attempts/1` |
| Promotion | **46856456836**: promote, draft and independent verification success, no rebuild | The final audit |
| Checksums | `SHA256SUMS` = GitHub's asset digests = `manifest.json`, for all four desktop files; the release is a pre-release, not a draft, published 2026-12-02 10:13:47 UTC | `gh release view --json assets` compared with the downloaded `SHA256SUMS` and `manifest.json` |
| Attestations | Present for the setup `.exe`, the zip and the tarball (two each: SLSA provenance v1 and the release attestation), and for the libmpv source (30, byte-identical across runs) | `gh api …/attestations/sha256:<digest>`. Every attestation was verified cryptographically by the preflight and the promotion run (the runbook); not repeated here, because the digests have not changed |
| Android signing | APK signer SHA-256 `288c3810…3b1370`, as in the manifest and the audit's `apksigner` result; the same key as Beta 2 (the emulator's in-place `adb install -r` from 90032 to 90033 succeeded twice, which Android refuses across keys) | `manifest.json`; register 7 and 7A |
| Changes since the candidate | Outside Markdown: only `tools/release/release-preflight.sh` (read-only preflight, never built) and `release/published/0.9.0-beta.3.json` (the publication record). No product source, build, workflow, signing or release configuration change | `git diff --name-only 7113a04 origin/beta-3` and `… origin/main` |

## 3. CI and release rehearsal: **pass**

| Run | Commit | Result |
| --- | --- | --- |
| CI 46826944804, release 46826961179, promotion 46856456836 | `7113a04` (the candidate) | Success |
| CI 46859162393, attempt 3 | `4d795de` (`main`) | Success after the owner-approved cache deletion (B-123, resolved operationally) |
| CI **46917527313** | `1d35f24` (`beta-3` tip, documents) | **Success, 18 of 18 jobs** (both Check jobs, Android, 8 UI shards and "every one once", desktop window tests, website, release tools, secret scan, workflow lint, "All checks passed") |
| Release rehearsal **46917527408** | `1d35f24` | **Success**: Windows libmpv, Linux archive, "Android, Windows, and provenance". Promote, draft and verify skipped, as a non-tag run's mode requires |
| CI 46914665366, 46911468505 | `7398a02`, `d269825` | Cancelled (UI shards, then "All checks passed" failure): superseded by the next push, which cancels an earlier run of the same branch. Not a product result |

B-124 (Maven Central 429) is closed as transient. B-122 (github.com 503s in the link check) and B-107 (one intermittent test) remain open and are external or test-only.

## 4. Verification matrix

Kinds are kept apart: **P** physical device, **E** emulator, **V** VM, **C** container, **H** hosted CI, **S** static (consoles, logs, files), **O** the owner's own word. Every row is on the released build (`7113a04`, 90033) unless the build column says otherwise. Outcome: PASS, FAIL, BLOCKED (a dependency the agent cannot supply) or NOT TESTED.

| ID | Test | Build | Platform, environment | Kind | Expected | Actual | Evidence | Outcome | Limitations |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| Q-01 | Artifact identity, checksums, attestations | Release assets | GitHub | H, S | Identical to the candidate | Identical (section 2) | This document, section 2 | **PASS** | Attestations' signatures re-verified by the promotion run, not this session |
| Q-02 | Full CI on the candidate | `7113a04` | Windows 2025, Ubuntu 24.04 runners | H | 18 of 18 | 18 of 18 | CI 46826944804 | **PASS** | Hosted runners, not users' machines |
| Q-03 | Windows installer: fresh install, silent install and uninstall, 50 launches and closes | Candidate's installer | Windows 11 development PC | P | Exit 0; 50 of 50 | As expected | VERIFICATION.md, "Beta 3 Phase 3 and Phase 4" | **PASS** | One machine; Windows 10 and 150–200 % not seen |
| Q-04 | Windows installer: update in place, downgrade refused, interrupted, locked file, uninstall keeps the library | Candidate | Windows 11 | P | Each handled | Passed | RELEASE.md, "The Windows installer" | **PASS** | As Q-03 |
| Q-05 | Owner's use on Windows: start, open the existing library, play local films | Installed candidate | Owner's Windows 11 PC | P, O | Works | Works; accepted installer, sounds, motion | Register O-001; DECISIONS.md 2026-12-02 | **PASS** | One user, one PC, one day |
| Q-06 | Windows: Beta 2's library read by Beta 3 | Candidate | Windows 11 | P | Unchanged library | Unchanged; schema 8 | VERIFICATION.md | **PASS** | Library and sources only (not profiles or downloads on Windows) |
| Q-07 | Linux tarball starts, with and without libmpv; menu entry | Candidate tarball | Ubuntu 22.04, 24.04, Debian 12, Fedora 41, Arch | C | Starts; entry written and removed | As expected | VERIFICATION.md | **PASS** | Containers: no real display or sound |
| Q-08 | Linux desktop session: dock, menu, launches, closes with playback | Beta 3 code | Ubuntu 26.04 VM | V | Works | 47 of 47 closes; dock and menu | VERIFICATION.md | **PASS** | VM, not physical |
| Q-09 | Linux on a physical desktop (checklist 2.4) | Released tarball | Owner's Ubuntu laptop | P | — | — | — | **BLOCKED** (laptop not available to the agent) | — |
| Q-10 | Android release APK installs and starts | 90033 | `Reflux_Phone`, `Reflux_TV` | E | Starts at first run, no crash | As expected | VERIFICATION.md | **PASS** | Emulators |
| Q-11 | Android in-place upgrade 90032 → 90033: profiles and PIN, settings, WebDAV, watched, favourites, download offline | 90032 → 90033 release APKs | `Reflux_Phone`, read-only | E | All kept | All kept | Register 7, O-005 | **PASS** | `adb install -r`, not the store |
| Q-12 | Android in-place upgrade: local folder, Jellyfin sign-in, part-watched resume, Continue Watching | As Q-11 | `Reflux_Phone`, Jellyfin 10.10.7 on loopback | E | Kept; resumes; progress still synced | As expected (111 s → 00:02:14 → 141 s recorded) | Register 7A, O-006 | **PASS** | Plex and a PIN on Main not covered |
| Q-13 | Android TV upgrade in place | 90032 → 90033 | `Reflux_TV` | E | — | — | — | **NOT TESTED**: the same universal APK and storage code as Q-11/Q-12; the remaining risk on TV is delivery and input, which only a physical Fire TV (Q-17) tests | — |
| Q-14 | Play-delivered upgrade on a phone (checklist 2.1) | 90033 from Play | Nothing Phone (2a) | P | — | — | — | **BLOCKED** (not attached; the owner's device) | — |
| Q-15 | Play-delivered upgrade on a tablet, tablet layout (checklist 2.2) | 90033 from Play | Xiaomi Pad 7 | P | — | — | — | **BLOCKED** (not attached) | — |
| Q-16 | Tablet layouts | Beta 3 code | `Reflux_Tablet`, `Reflux_Tablet7` | E | Correct layout | Walks passed | VERIFICATION.md | **PASS** | Emulator |
| Q-17 | Fire TV install through Amazon's Live App Test (checklist 2.3) | APK 90033 from Amazon | Fire TV Stick 4K Plus | P | — | — | — | **BLOCKED** (invitation delivered to the owner's alias, not accepted; no outside tester) | — |
| Q-18 | Fire TV navigation, sounds, Quick View timing | Debug and instrumented builds of Beta 3's code | Fire TV Stick 4K Plus | P | Works | Passed (Group B, B-119, B2-010: cold 815 ms, warm 239 ms) | Phase records; VERIFICATION.md | **PASS** (for the code, not the released APK) | Not the store build |
| Q-19 | Google TV | 90033 | `Reflux_TV` | E | Works | Walks passed (B-119) | VERIFICATION.md | **PASS (emulator)** | **No physical Google TV exists in the project**; Watch Next certification not done |
| Q-20 | A human with a controller on the final build (checklist 2.5) | Released build | Windows, Fire TV | P | — | — | Scripted controller runs only | **BLOCKED** (the owner's walk) | — |
| Q-21 | Accessibility: TalkBack | Beta 3 code | Emulator | E | 0 wrong | 0 wrong | VERIFICATION.md | **PASS** | Narrator and high contrast not seen |
| Q-22 | Play availability and opt-in | 90033 on Closed testing - Alpha | Play Console | S | Available to the list | Available; "Reflux Beta" 12 users; 12-tester and 14-day criteria shown met | Register 1A | **PASS** | Opted in is not installed |
| Q-23 | Testers' use of 90033 (installs, crashes, ANRs) | 90033 | Play statistics, vitals | S | Installs and no crash | **No data**: reports end on Nov 30, before 90033 existed; 0 crashes for Beta 2 among about 4 users | Register 1B | **NOT TESTED** (data not yet available, from about Dec 4) | About 4 users: weak evidence at best |
| Q-24 | Amazon Live App Test running | APK 90033 | Amazon console | S | Live | "Test in-progress" | Register 1A | **PASS** | Live is not installed |
| Q-25 | Tester reports for Beta 3 | — | Support route, tracker | S | Triaged | None exists | Register 3 | **NOT TESTED** (no tester exposure confirmed) | — |
| Q-26 | B-061 recurrence check | Installed candidate | Owner's Windows PC | P, S | — | No `hs_err`, no WER report since 2026-11-25 | Register 5; VERIFICATION.md | Observation only | The JVM's crash log has no fixed location; absence is not proof |

## 5. Issue disposition

IDs are stable; none is removed or renumbered. Details in the tracker and the register.

| Disposition | Count | IDs |
| --- | --- | --- |
| **Critical / blocker open** | **0** | — |
| **High, open** | 1 | **B-061** (Windows crash in Skia after a Direct3D failure; one occurrence; probable mechanism from Skiko's source, **a hypothesis, not proven**; kept open by the owner, its diagnostic not implemented; OD-16's corrective option undecided). Upstream report drafted, internal only: [B-061-UPSTREAM-REPORT-DRAFT.md](../../roadmap/releases/rc-1/B-061-UPSTREAM-REPORT-DRAFT.md) |
| Normal, open or investigating | 5 | B-006 (metadata latency), B-088 / B2-012 (blocked, no device), B-094 (Fire TV test intermittent), B-101 (VM, not reproduced), B-108 (Linux audio fallback, VM) |
| Low, open (test, environment, external) | 4 | B-022 (Windows startup, measured), B-107 (intermittent test), B-121 (this PC's displays), B-122 (github.com 503) |
| Not reproduced (kept) | 4 | B-015, B-026, B-081, B-096 |
| Deferred by the owner | 2 | B-056 (minor blank), F-003 (video haptics) |
| Planned for later releases / feature requests | 5 | B-027, B-038, B-040 (V1.1), F-004 (in progress by design), F-005 (not started) |
| Implemented, acceptance open | 1 | F-006 (rumble off by default; no controller in hand) |
| Resolved operationally / closed in this period | 2 | B-123 (cache cleared, `main` green; mechanism not proven), B-124 (closed, transient) |
| **The owner's personal issues** | **19** | **0 accepted, 0 rejected, 0 deferred.** Implemented in Beta 3's source, acceptance open: B2-001, 003–011, 016–019. Blocked on evidence: B2-002, B2-012, B2-015. Open by the owner's word: B2-013, B2-014. Each one's missing evidence: register section 6; what would close it: checklists section 3. None could be closed in this session: every one needs a physical device or the owner's own judgement |

No issue was closed in this session: none has its acceptance criteria demonstrably met that was not already recorded.

## 6. Store status

- **Google Play:**
  - Closed testing - Alpha carries 90033, published 2026-12-02 15:43 IST, available in 178 countries.
  - The "Reflux Beta" list (12 users) is attached.
  - The 12-tester opt-in and 14-day criteria are shown **met**, and production access is offerable. **It has not been applied for** (deferred by the owner).
  - Open testing is **locked until production access**.
  - Statistics: about 4 users and 6 devices on 90032 through Nov 30. No 90033 data yet; it should appear from about Dec 4. No crash or ANR for 28 days, which is weak evidence at that audience.
  - Read again: not in this session. The last reading (register 1B, the same day) is newer than the data, which lags two days.
- **Amazon:**
  - Live App Test 1 is "Test in-progress" with APK 90033.
  - The group "Reflux" has 1 tester, the owner's alias.
  - Invitation: **delivered 1, accepted 0** (none shown accepted); installed: none confirmed.
  - The outside recruitment (3 to 5) is approved but is the owner's to send: invited 0, accepted 0.
  - Fire TV qualification through the store: **incomplete**.

## 7. Tester notification

- **No Play announcement is sent:** the developer's decision of 2026-12-02. It stands, and is not asked about again.
  - The draft is kept, unsent, in the checklists.
  - No tester was e-mailed, invited or contacted.
  - No tester list, group or store setting was changed.
- **Exposure without a message:** Play updates opted-in testers who already have Beta 2 (about 4 users, 6 devices at Nov 30) automatically. Play's statistics may show 90033 from about Dec 4; that will be recorded, but it is not a gate.
- **The observation window is not a Beta 3 requirement.** BETA.md's "a week without a new critical report" belongs to the exit from the beta to 1.0, and is carried there unchanged (section 8).

## 8. Criteria

**Beta 3 milestone (qualified for beta distribution):**

| # | Criterion | State |
| --- | --- | --- |
| 1 | Candidate identity and artifact integrity verified | **Met** (section 2) |
| 2 | Required CI and release checks pass | **Met** (section 3) |
| 3 | No known critical or release-blocking defect | **Met** (section 5; the developer's use confirms it) |
| 4 | Major defects resolved or dispositioned by the developer | **Met**: B-061 is kept open as an investigation by the developer's decision; its corrective choice is RC 1 planning's |
| 5 | Platform claims supported by evidence, gaps disclosed | **Met as disclosure**: physical gaps are listed as untested (section 1) and accepted by the developer |
| 6 | Store-delivery and tester gaps disclosed | **Met** (sections 6, 7) |
| 7 | Known issues have stable IDs and a recorded state | **Met**: IDs stable; the 19 personal issues keep their recorded states, final dispositions the developer's |
| 8 | Remaining physical tests have checklists | **Met** (checklists, section 2), as optional follow-up |
| 9 | The decision is documented | **Met** (this document; DECISIONS.md) |
| 10 | No unapproved product change or release action | **Met** |

**Not weakened, carried forward:** BETA.md's exit to 1.0 ("no open blocker or critical report, the V1.0 criteria hold, and the last beta ran a week without a new critical report") and the V1.0 criteria are unchanged. They are judged at RC 1 and 1.0, not here. How RC 1 proposes to meet them, including which physical checks become mandatory there, is in [RC-1-PLAN.md](../../roadmap/releases/rc-1/README.md). That plan is a proposal until the developer decides it.

## 9. Limitations, follow-up and the next step

**Known limitations (accepted by the developer):**
- No tester use of Beta 3 is confirmed.
- No physical Android, Fire TV, Linux or Google TV result exists on the released build.
- Windows builds are unsigned (G-WIN; SmartScreen may warn).
- B-056 is a minor issue the developer accepted.
- B-061 could recur, and its crash log has no fixed location.
- The superseded candidate archive `0.9.0-beta.3-candidate-46813608139` shares file names with the real one: check hashes against `SHA256SUMS`.
- The run's artifacts expire on GitHub on 2026-12-16; the release assets and the local archive remain.

**Optional follow-up** (whenever devices are free; never a Beta 3 blocker), in this order:
1. Nothing Phone;
2. Pad 7;
3. Fire TV through Beta Hub;
4. Ubuntu laptop;
5. a controller.

Also: Play's 90033 statistics, and B-061's upstream report ([draft](../../roadmap/releases/rc-1/B-061-UPSTREAM-REPORT-DRAFT.md), not submitted, which needs the developer's approval).

**Next step:** RC 1 planning, [RC-1-PLAN.md](../../roadmap/releases/rc-1/README.md). Implementation starts only when the developer decides. No Beta 4 is planned, since no permitted Beta 4 fix is waiting. No stable or 1.0 release is authorised.

## 10. Change log

- 2026-12-02 (night, later): **the developer's decision: QUALIFIED FOR BETA DISTRIBUTION; the Beta 3 milestone complete.**
  - Sections 1, 7, 8 and 9 rewritten.
  - The evidence (sections 2 to 6, and the matrix) is unchanged.
  - Tester adoption, the announcement and the observation window are no longer Beta 3 gates; BETA.md's exit to 1.0 is carried to RC 1 unchanged.
- 2026-12-02 (evening): written. Verdict INCONCLUSIVE (the audit's "FAIL, exit not yet justified", restated in the mandate's vocabulary). Release integrity re-checked; CI 46917527313 and rehearsal 46917527408 on `1d35f24` green; the announcement not to be sent (the developer), and its consequence for the window.

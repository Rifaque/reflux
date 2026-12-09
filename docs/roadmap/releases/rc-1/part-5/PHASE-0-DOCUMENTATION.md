# RC 1 Part 5, Phase 0: documentation and planning foundation

**Status: current (2026-12-09); documentation only.** Part of [Part 5](README.md). No application code, test, packaging, website source, version, tag, build, store or deployment is changed in this phase.

## Objective

Leave the repository with an authoritative, actionable plan for Part 5: the state established from evidence, the three execution phases planned with their gates, the rules and risks recorded, the roadmap, RC 1's plan, the tracker, VERIFICATION.md and DECISIONS.md consistent with it, and a clear handover to Phase 1.

## Scope

- Inspect the repository, Git, hosted CI, the release chain, the Linux packaging and rendering, the website, LaunchFrame and the brag skill.
- Create Part 5's overview and its four phase plans.
- Update the documents that state status or plan RC 1 (listed under [Changes made](#changes-made)).
- Audit version references (read-only for code and configuration; documentation corrected where it is forward-looking and stale).
- Research the external policies Phase 2 and 3 depend on, recording them as external policy with their date.

## Non-goals

Phase 1's investigation or fixes; any website, LaunchFrame or video work; store console access; building or publishing anything; changing `reflux.version`; editing Part 3's or Part 4's results.

## Baseline (verified 2026-12-09)

| | Value | How it was established |
| --- | --- | --- |
| Branch, commit | `rc-1` at `2ddf263` ("docs: record the hosted CI result of RC 1 Part 4's closeout") | `git status -sb`, `git log` |
| Working tree | Clean | `git status` |
| Remote | `rc-1` = `origin/rc-1` = `2ddf263` after `git fetch` | `git rev-parse HEAD origin/rc-1` |
| Hosted CI on `2ddf263` | CI **48270432856**: success, attempt 1, 19 jobs, none other than success. Release rehearsal **48270432778**: success | `gh run view … --json headSha,conclusion,attempt,jobs` |
| Version | `reflux.version=0.9.0-beta.3` (`gradle.properties`) | Read |
| Tags | No RC tag; `v0.9.0-beta.3` on `7113a04` | CLAUDE.md, BETA.md |
| Part 4 | Closed 2026-12-09 ([results](../RC1-PART-4-RESULTS.md)) | Read |
| Part 3 | Closed administratively 2026-12-08 ([handover](../RC1-PART-3-RESULTS.md#14-final-disposition-and-part-4-handover)) | Read |
| Tracker | B-159 Open (High, mitigated), B-160 Open (Low), B-161 Open (Medium), B-164 Not Reproduced; next free ID **B-165** | [Tracker](../../../../BETA-BUG-TRACKER.md#b-159) |
| VirtualBox VMs | `Reflux-QA-Ubuntu-26.04`, `Reflux-QA-Windows-11` (and another project's VM, not Reflux's). **No CachyOS VM exists** | `VBoxManage list vms` (read-only) |
| Physical Linux | None in use for Part 5. The CachyOS laptop was retired on 2026-11-25 ([ledger](../../../../verification/CACHYOS-FINAL-AUDIT-LEDGER.md)); the Ubuntu laptop is Part 3's machine and is not planned for Part 5 | Records |
| Documentation links | 2,109 relative links, 0 broken before this phase's changes | `python -I tools/docs/check_links.py` |

## Tools found

| Tool | Where | State | Used in |
| --- | --- | --- | --- |
| LaunchFrame | Claude Code plugin `launch-frame@launch-frame`, skill `launch-frame:launch-frame` (scripts `discover_targets.py`, `check_env.py`, `init_release.py`, `validate_assets.py`; a dated `platform-profiles.json`) | Used for Beta 2 and Beta 3 ([`store-assets/release-0.9.0-beta.3/`](../../../../../store-assets/release-0.9.0-beta.3/README.md)) | Phase 2 (E) |
| The brag skill | `.agents/skills/brag/` (`SKILL.md`, `slim.md`, `scripts/`, `assets/`), linked from `.claude/skills/brag`; both folders are ignored by Git; source `latent-spaces/brag` in `skills-lock.json` | Present. Builds a video with Hyperframes from the project's code. Its dispatch says that on Opus 5.5, Sonnet 5.5 and Fable 5.2 it switches to `slim.md` unless the full workflow (`--full`) or narration (`--voice`) is asked for | Phase 2 (F) |
| An earlier brag video | `brag-output/` (ignored by Git): a 54 s beta trailer of 2026-11-17 with its plan, brief and composition | Shows Beta 1 and says "Join the beta": **stale** for RC 1; a reference for what was done, not an asset to reuse as is | Phase 2 (F) |
| B-159's capture and detector | `IntegratedFrameCaptureTest`, `IntegratedPlayerPerfTest` (desktop app tests); the dash detector and comparison scripts kept with Part 3's evidence ([`b159/second-session/`](../../../../verification/rc-1-part-3-linux/b159/second-session/)) | As Part 3 left them | Phase 1 |
| Test media | `tools/qa/make-sync-media.sh` (synthetic sync files); `tools/ci/jellyfin-test-server.sh` (a throwaway Jellyfin in Docker) | Present | Phase 1 |
| Linux inventory | `tools/qa/linux-inventory.sh` | Present | Phase 1 |

## Version audit

Searched 2026-12-09 with `git grep` across the repository (history excluded where noted).

| String | Meaning | Where it stands |
| --- | --- | --- |
| `0.9.0-beta.3` | The current official version (90033) | `gradle.properties`; `website/src/released.js` (`BETA3`, the switch for Beta 3's content); `release/published/0.9.0-beta.3.json`; store runbooks' records; `tools/release` examples. All correct |
| `1.0.0-rc.1` | The intended RC (1000061; Windows 1.0.61; Debian `1.0.0~rc.1`, computed by `build.gradle.kts` as `refluxVersion.replaceFirst("-", "~")`) | VERSIONING.md, DECISIONS.md, ROADMAP.md, RC 1's plan, BETA.md, Part 2 and 4 records; Part 2's and Part 4's qualification-only builds' logs under `docs/verification/`. Correct; no configuration declares it yet |
| `0.9.0-rc.1`, `0.9.0~rc.1` | **Obsolete** | DECISIONS.md (the 2026-10-17 entries, superseded and kept as history; the 2026-12-09 entry that superseded them); Part 4's results (describing the correction); Part 3's plan (A1's example, closed and kept). **One forward-looking reference was stale:** [PART-2.md, section E](../PART-2.md#e-linux-installer-ubuntu-deb), requirement 1, gave `0.9.0~rc.1` as the Debian version; annotated in this phase. No code, workflow, script or website file contains it |
| `1.0.0` | Stable (1000099), after a final `rc.N` | VERSIONING.md, V1.0.md, the website's roadmap. Correct |
| The `.deb`'s file name | `reflux-<version>-linux-amd64.deb` (`desktop/app/build.gradle.kts`, `tools/release/release.py`, RELEASE.md) | **Stale:** RC 1's plan said `sudo apt install ./reflux_<version>_amd64.deb`; corrected in this phase. Part 3's plan uses `reflux_*.deb` in commands (closed; kept) |

Phase 2 repeats this audit over the website, store listings and release notes, and Phase 3 at the freeze ([Phase 2, G](PHASE-2-WEBSITE-AND-READINESS.md#g-github-release-readiness)).

## Research findings

Read 2026-12-09. **External policy is perishable**: Phase 2 reads each source again before relying on it.

| Finding | Kind | Source |
| --- | --- | --- |
| A personal Play developer account created after 2023-11-13 needs at least 12 testers opted in to a closed test, each continuously for the preceding 14 days, before it can apply for production access; Google's review of the application usually takes up to 7 days | External policy | [Play Console Help 14151465](https://support.google.com/googleplay/android-developer/answer/14151465) |
| **Open testing is available only once the account has production access** | External policy | Same page |
| Reflux's Play account is **personal**; on 2026-11-16 the dashboard read "production access unavailable", 0 testers | Repository record | [`release/google-play.md`](../../../../../release/google-play.md), VERIFICATION.md (M11) |
| The account's creation date, and whether 12 testers have ever been opted in for 14 continuous days | **Unknown**; to be read in the console (Phase 2, H). No tester announcement was made for Beta 3 (the developer's decision, 2026-12-02), so eligibility is not expected, but it is not assumed | — |
| Play store listing images: feature graphic 1024 × 500 (JPEG or 24-bit PNG, no alpha) required; phone screenshots 2 to 8, 320 to 3,840 px a side, long side at most 2.3 × the short; tablet screenshots (7-inch, 10-inch) recommended in fours; Android TV: a 1280 × 720 banner and at least one TV screenshot for a TV app | External policy | [Play Console Help 9866151](https://support.google.com/googleplay/android-developer/answer/9866151) |
| Amazon's Developer Console separates **App Setup** (listing, pricing, details; must show its check before submitting) from **Release Tracks** (create a release, target devices by hand per binary, "Submit for review"; updates through "Add upcoming version"). Releases can target Fire OS, Vega OS, or both | External policy | [Submit your app](https://developer.amazon.com/docs/app-submission/submitting-apps-to-amazon-appstore.html), [Update a published app](https://developer.amazon.com/docs/app-submission/update-published-app.html) |
| Amazon submissions need a 512 × 512 PNG icon and 3 to 10 screenshots; Fire TV is designed for 1080p (1920 × 1080 screenshots) | External policy (the current console is checked in Phase 2) | [Test criteria](https://developer.amazon.com/docs/app-testing/test-criteria) |
| Amazon's Live App Test 1 carries `0.9.0-beta.3`, "Test in-progress" (2026-12-02) | Repository record | [`release/amazon-appstore.md`](../../../../../release/amazon-appstore.md), BETA.md |
| WCAG 2.2 level AA is the accessibility target; Core Web Vitals "good" thresholds are LCP ≤ 2.5 s, INP ≤ 200 ms, CLS ≤ 0.1, at the 75th percentile of real visits | External standard | W3C WCAG 2.2; web.dev, "Web Vitals" |
| The website has no analytics, cookies or third-party requests (by decision), so **no field data exists**: LCP and CLS can be measured in the lab; INP is a field metric and can only be approximated in the lab (interaction timing in a performance trace, Total Blocking Time). Phase 2 records which was measured | Repository fact and its consequence | [WEBSITE.md, "Security"](../../../../release/WEBSITE.md#security) |
| The website deploys production from `main` only; other branches make previews visible to the Vercel team only | Repository record | [WEBSITE.md, "Deployment"](../../../../release/WEBSITE.md#deployment) |
| G-WIN's eligibility check (an RC 1 requirement, decided 2026-12-04) has **no recorded evidence** yet | Repository fact | [RC 1](../README.md#g-win); no VERIFICATION.md entry |
| `release.yml` builds a **candidate only from `beta-3` or `main`** (it exits otherwise); RC 1's work is on `rc-1`. Phase 3 cannot cut the candidate from `rc-1` without a merge to `main` or a workflow change | Repository fact (`.github/workflows/release.yml`, the step "The candidate is a version not yet released") | A Phase 2 decision ([Phase 3](PHASE-3-RC1-RELEASE.md#how-the-candidate-is-built-from-rc-1)); not changed in Phase 0 |

Not inspected in Phase 0: the Play Console, the Amazon Developer Console, the deployed website's rendering, and LaunchFrame's and brag's scripts beyond their instructions. Each is Phase 2's.

## Conflicts found and how they are carried

| Existing text | Part 5 brief | Carried as |
| --- | --- | --- |
| RC 1's exclusions: "Production access on Play, Open testing, and production releases: 1.0's" | "If open testing is available, prepare RC 1 for open testing" | Recorded in DECISIONS.md (2026-12-09): Open testing for RC 1 only if the account already has production access and the developer approves the track at Phase 2's exit; applying for production access and production releases stay excluded |
| RC 1's cross-platform acceptance: Fire TV "Install from Amazon's Live App Test" | "Submit for review … verify availability" | An open decision for Phase 2's exit (a Live App Test is itself submitted to Amazon; a public listing is a different act) |
| Exit criterion 5: the `.deb` "on the developer's Ubuntu laptop" | "No physical Linux testing is planned" | An open decision for Phase 3's freeze; Part 3's physical A1 to A14 stand as evidence on a pre-candidate build |
| DECISIONS.md 2026-12-04: a pass in the Ubuntu QA VM is Verified (Linux VM) and closes an issue's Linux acceptance | "Never mark B-159 verified because playback looks correct in a VM" | Consistent once stated: a VM can close an issue only when it exercises the issue's acceptance conditions. B-159's (Intel `vaapi-copy`) and B-161's (a cross-GPU 4K HDMI display) are not reachable in a VirtualBox guest, so a clean VM there is "not reproduced in the VM", never Verified. Recorded in DECISIONS.md |
| The fix-only freeze (no redesigns) | A website redesign | The freeze governs the application; the website redesign is the brief's approved scope (DECISIONS.md, 2026-12-09) |
| The public roadmap (`website/src/roadmap.js`) calls RC 1 "in two parts" | Part 5 | Not changed in Phase 0 (no website source change). The public roadmap's RC 1 stage is revised with the redesign in Phase 2 |

## Changes made

New: [README.md](README.md) (Part 5's plan), this file, [PHASE-1-LINUX.md](PHASE-1-LINUX.md), [PHASE-2-WEBSITE-AND-READINESS.md](PHASE-2-WEBSITE-AND-READINESS.md), [PHASE-3-RC1-RELEASE.md](PHASE-3-RC1-RELEASE.md).

Updated: [ROADMAP.md](../../../../ROADMAP.md) (status, the path, RC 1's section); [roadmap/README.md](../../../README.md) (the tree); [RC 1's plan](../README.md) (status, five parts, steps, the `.deb`'s name, exclusions, open decisions); [PART-2.md](../PART-2.md) (the Debian version example annotated); the [tracker](../../../../BETA-BUG-TRACKER.md) (current status, B-159 to B-161 carried into Phase 1, change history; no status changed); [DECISIONS.md](../../../../decisions/DECISIONS.md) (the Part 5 entry); [VERIFICATION.md](../../../../verification/VERIFICATION.md) (this phase's checks); [BETA.md](../../../../release/BETA.md) (the RC row); [WEBSITE.md](../../../../release/WEBSITE.md) (a pointer to Phase 2); the root [README.md](../../../../../README.md) (RC 1's line in the documentation table); [CLAUDE.md](../../../../../CLAUDE.md) (Part 5 in "Current state").

Deliberately not created: per-issue Linux files, website audit and implementation files, store files and a results file. The tracker is the one home for each issue; the audit, implementation and store records are Phase 2's outputs, and each phase's results file is created when the phase starts ([Part 5](README.md#how-completion-is-recorded)).

## Acceptance criteria

1. Part 5's overview and four phase plans exist, each with objective, scope, non-goals, prerequisites, work, dependencies, risks, evidence, acceptance, exit gate and handover.
2. ROADMAP.md, RC 1's plan, the roadmap index, BETA.md, the tracker, VERIFICATION.md and DECISIONS.md agree: Parts 1 to 4 closed, Part 5 planned with Phase 0 current; `0.9.0-beta.3` current; `1.0.0-rc.1` intended.
3. B-159, B-160 and B-161 stay Open; B-164 stays Not Reproduced; the DualSense checks stay a blocked gap; no status is invented or changed.
4. `python -I tools/docs/check_links.py` reports no broken link.
5. `git diff` touches only Markdown under `docs/`, `README.md` and `CLAUDE.md`.

## Exit gate

The criteria above met and committed on `rc-1`, pushed, and hosted CI green on the commit. The developer reviews the plans; Phase 1 starts on a separate instruction.

## Handover to Phase 1

- Start from Phase 0's commit on `rc-1`; read [Part 5](README.md), [PHASE-1-LINUX.md](PHASE-1-LINUX.md), the tracker's [B-159](../../../../BETA-BUG-TRACKER.md#b-159), [B-160](../../../../BETA-BUG-TRACKER.md#b-160) and [B-161](../../../../BETA-BUG-TRACKER.md#b-161), and Part 3's [sections 13 and 14](../RC1-PART-3-RESULTS.md#13-second-session-the-bounded-closeout-2026-12-08).
- First prerequisites: the CachyOS VM (none exists) and its desktop decided; the Ubuntu QA VM's state checked (powered off, snapshot, libmpv version); Docker running for the throwaway Jellyfin.
- Nothing from Phase 0 is pending in code.

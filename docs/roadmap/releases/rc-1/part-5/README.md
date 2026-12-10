# RC 1, Part 5: Linux risks, the website, release readiness and the release of `1.0.0-rc.1`

**Status: complete (2026-12-10), as preparation and review: see the [closeout](PART-5-CLOSEOUT.md).** Part 6 (Linux qualification and stabilisation) has not started; the release itself moved to Part 7 ([DECISIONS.md](../../../../decisions/DECISIONS.md#2026-12-10--rc-1-part-5-closed-part-6-linux-qualification-and-part-7-the-release)); RC 1 has not been released. Before closing: Phase 0 complete (2026-12-09); Phase 1 complete for what the VMs can reach (2026-12-10, [results](PHASE-1-RESULTS.md)), its exit gate waiting for the developer's decision on the remaining Linux risks; Phase 2's work done and Phase 3 prepared and rehearsed ([Phase 2](PHASE-2-RESULTS.md), [Phase 3](PHASE-3-RESULTS.md)); their exits, and every release step, wait for the developer. Final review: [FINAL-RC1-READINESS-REVIEW.md](FINAL-RC1-READINESS-REVIEW.md) (conditional GO, 2026-12-10). Nothing published. Added by the developer's RC 1 Part 5 brief of 2026-12-09 ([DECISIONS.md](../../../../decisions/DECISIONS.md#2026-12-09--rc-1-gains-part-5-linux-risks-website-release-readiness-and-the-release-of-100-rc1)). The version is `0.9.0-beta.3`; RC 1 will be `1.0.0-rc.1`. Nothing is built, tagged, submitted, deployed or published before Phase 3, and in Phase 3 only on the developer's word for each action. Items marked **Decision** are the developer's.

This file is Part 5's plan: why it exists, its phases, their gates, its rules and its risks. Each phase's detail is its own file. Results are recorded as each phase runs ([below](#how-completion-is-recorded)); status words are [ROADMAP.md](../../../../ROADMAP.md#where-reflux-is)'s, issue states the [tracker](../../../../BETA-BUG-TRACKER.md)'s.

## Why Part 5 exists

Part 4 closed on 2026-12-09 and named [what remains before RC 1](../RC1-PART-4-RESULTS.md#14-what-remains-before-rc-1): the Linux risks carried from Part 3 (B-159 High, B-161 Medium, B-160 Low), the DualSense checks, and release preparation. RC 1's plan put release preparation after Part 4 "when the developer decides" ([RC 1](../README.md#seven-parts)). Part 5 is that decision, made concrete: one programme that settles the Linux risks with evidence, brings the website and every release channel to the standard of a release candidate, and then cuts, publishes and verifies `1.0.0-rc.1`.

## Relationship to Parts 1 to 4

| Part | What it did | State | What Part 5 takes from it |
| --- | --- | --- | --- |
| [Part 1](../PART-1.md): bug and finding consolidation | Reconciled every issue against the code; the V1.0 blocker list (none open) | Done 2026-12-04 | The tracker as reconciled; B-061 as a known issue (option A) |
| [Part 2](../PART-2.md): UX, the Ubuntu `.deb`, quality of life | Settings and profiles, the player's lists, the `.deb`, the installer audit, the UI walk, the coverage map | Complete 2026-12-07 on `3c4a875`; the fix-only freeze began | The `.deb` (section E) and its container checks; the freeze |
| [Part 3](../RC1-PART-3-LINUX-QUALIFICATION.md): physical Linux | The `.deb` and playback on the developer's Ubuntu laptop | **Closed administratively** 2026-12-08 on `a0ff9a5`, risks carried ([handover](../RC1-PART-3-RESULTS.md#14-final-disposition-and-part-4-handover)) | B-159, B-160, B-161 open; the physical evidence of A1 to A14 (the `.deb` on the laptop, `94b14f4`); the capture and timing tools |
| [Part 4](../RC1-PART-4-WINDOWS-QUALIFICATION.md): back to Windows | The full suite, the installer in the VM, Steam, controllers, Part 3's changes on Windows | **Closed** 2026-12-09 (its last record `2ddf263`) ([results](../RC1-PART-4-RESULTS.md)) | The DualSense gap (blocked, carried); B-164 Not Reproduced beyond the refresh rate's minimum; C4 judged on a display at least as fast as the film |

Part 5 does not reopen Part 3 or Part 4. Their records stay as written; anything Part 5 finds about them is recorded in Part 5's results and the tracker, with a reason, never by editing their results.

## The goal

`1.0.0-rc.1` published as a pre-release on every channel RC 1 names, built once from an approved commit, verified after publication, with every known issue dispositioned on evidence and the website presenting it honestly as a release candidate.

## Phases

| Phase | Purpose | Status | Plan |
| --- | --- | --- | --- |
| **Phase 0: documentation and planning foundation** | Establish the state, document Part 5, its phases, gates, rules and risks | **Current** (2026-12-09) | [PHASE-0-DOCUMENTATION.md](PHASE-0-DOCUMENTATION.md) |
| **Phase 1: Linux qualification and fixes** | Evidence-based dispositions for B-159, B-160 and B-161; a targeted Linux regression pass in the Ubuntu 26.04 and CachyOS VMs; the `.deb` verified for `1.0.0-rc.1`'s identity | Complete for what the VMs can reach (2026-12-10); exit gate: the developer's risk decision | [PHASE-1-LINUX.md](PHASE-1-LINUX.md); [results](PHASE-1-RESULTS.md) |
| **Phase 2: website redesign and release readiness** | The website audited, redesigned and verified (not deployed); store and website images through LaunchFrame; a product video through the brag skill; GitHub, Google Play and Amazon releases prepared (not submitted); release notes; the version audit; the rehearsal green | Work done (2026-12-10, [results](PHASE-2-RESULTS.md)); exit gate: the developer's (design, video, consoles, sign-off) | [PHASE-2-WEBSITE-AND-READINESS.md](PHASE-2-WEBSITE-AND-READINESS.md) |
| **Phase 3: RC 1 release execution** | The freeze, the promotion commit, the candidate build, the tag, the GitHub pre-release, the store tracks, the website's deployment, verification of what was published, the handover | Prepared and rehearsed locally (2026-12-10, [results](PHASE-3-RESULTS.md)); execution moved to Part 7; nothing released | [PHASE-3-RC1-RELEASE.md](PHASE-3-RC1-RELEASE.md) |

**Order and dependencies.** Phase 1 before Phase 2's release notes and known issues (they depend on Phase 1's dispositions); Phase 2's website work and store research may start before Phase 1 ends, but Phase 2's exit needs Phase 1's. Phase 3 needs both exits signed off. Within each phase, the order is its plan's.

```text
Phase 0 (docs) ─┬─► Phase 1 (Linux) ─────────────────► Phase 1 exit ──┐
                └─► Phase 2 (website, stores, assets) ─────────────────┴─► Phase 2 exit ─► Phase 3 (release) ─► handover ─► 1.0.0 or 1.0.0-rc.2
```

## RC 1's exit criteria and where Part 5 meets them

RC 1's [exit criteria](../README.md#exit-criteria) are unchanged. Where each is met:

| # | Criterion (short) | Met by |
| --- | --- | --- |
| 1 | Candidate identity, checksums, attestations, signing verified | Phase 3 (B, C) |
| 2 | CI and the release rehearsal green on the candidate | Phase 2 (the rehearsal), Phase 3 (the candidate commit) |
| 3 | Part 1 complete; no open blocker; B-061 a known issue | Done (Part 1); re-confirmed at Phase 3's freeze |
| 4 | Part 2 complete | Done (Part 2) |
| 5 | The `.deb` installs, appears with Reflux's name and icon, launches, upgrades and uninstalls, in containers, the VM **and on the developer's Ubuntu laptop** | Containers and VM: Phase 1, on `1.0.0-rc.1`'s identity. The laptop: Part 3's A1 to A14 (physical, the `.deb` from `94b14f4`). Part 5 plans no physical Linux test, so whether Part 3's physical evidence on a pre-candidate build meets "on the laptop" for the candidate is **a Decision for Phase 3's freeze** ([open decisions](#open-decisions)) |
| 6 | Upgrade from Beta 3 keeps data (Windows and Android physical; Android TV emulator) | Phase 3 (D, G), on the published candidate |
| 7 | The mandatory physical checks recorded | Phase 3; the DualSense gap stays a gap unless a device is found |
| 8 | Release notes, known issues, website updated | Phase 2 (prepared), Phase 3 (published) |
| 9 | No unapproved change; decisions recorded; G-WIN's eligibility check recorded | Phase 2 (G-WIN's check), Phase 3 (the freeze) |

## Versions

| Version | Meaning | When |
| --- | --- | --- |
| `0.9.0-beta.3` (`versionCode` 90033, Windows 0.9.33, tag `v0.9.0-beta.3` on `7113a04`) | The current official version, in `gradle.properties` | Until Phase 3's promotion commit |
| `1.0.0-rc.1` (`versionCode` 1000061, Windows 1.0.61, Debian `1.0.0~rc.1`) | The release candidate (DECISIONS.md, 2026-12-09) | Set only by Phase 3's `release: 1.0.0-rc.1` commit; tag `v1.0.0-rc.1` |
| `1.0.0-rc.2` and later | A further candidate, only if RC 1 testing finds a release blocker ([below](#after-rc-1-the-release-decision)) | A separate decision |
| `1.0.0` (`versionCode` 1000099, Windows 1.0.99) | Stable. Built from the final `rc.N` commit with only the version changed ([VERSIONING.md](../../../../release/VERSIONING.md#stages)) | A separate release process and approval; never automatic |
| `0.9.0-rc.N` | **Obsolete.** Never used | — |

Qualification-only builds carrying `1.0.0-rc.1` (as Part 2 and Part 4 made) may be built in a scratch worktree to test version-dependent behaviour (upgrade order, Debian version sorting). They are never committed, published or given to anyone, and are recorded as such.

## After RC 1: the release decision

RC 1 does not become stable by itself. After its testing ([Phase 3's handover](PHASE-3-RC1-RELEASE.md#expected-handover)), the developer decides:

- **Path A: no release-blocking defect.** RC 1 has been tested enough, no blocking defect remains and the developer approves: a separate stable `1.0.0` process follows, built from RC 1's commit with only the version changed, through [RELEASE.md](../../../../release/RELEASE.md)'s 1.0 checklist and the [V1.0 criteria](../../V1.0.md#criteria). It is planned when chosen, not here.
- **Path B: release-blocking defects.** Fix them (each with its tracker entry and regression tests); run the regression suite; prepare `1.0.0-rc.2` through the same chain; repeat release verification. RC 1 stays as published: its tag, release, artifacts and store builds are never moved, replaced or rebuilt.

What counts as release-blocking is decided against the tracker's dispositions and the V1.0 criteria at the time, by the developer.

## Cross-phase rules

1. Work continues on `rc-1`. Pushes to `rc-1` as each phase's brief authorises; merging to `main` is Phase 3's (unless Phase 2's candidate-branch decision says otherwise) and needs the developer's approval, because it deploys the website to production.
2. The RC is `1.0.0-rc.1`; `0.9.0-rc.N` never appears in an active instruction or configuration. The version changes only in Phase 3's promotion commit ([VERSIONING.md](../../../../release/VERSIONING.md)).
3. No stable `1.0.0` without a separate approval.
4. No physical Linux testing is planned. Linux evidence in Part 5 comes from the Ubuntu 26.04 and CachyOS VMs, containers and hosted CI.
5. A VM result is recorded as a VM result. It is never presented as qualification of a physical GPU, a display path or a driver ([Phase 1](PHASE-1-LINUX.md#what-a-vm-can-and-cannot-show)).
6. A visual defect needs pictures: screenshots captured from the guest and the application, looked at, kept unmodified with their configuration, beside the logs.
7. Failed and successful evidence is kept alike; nothing is deleted to tidy a result.
8. LaunchFrame is reused for store and listing images; it is not rebuilt or duplicated.
9. The product video uses the existing brag skill if it fits ([Phase 2](PHASE-2-WEBSITE-AND-READINESS.md#f-product-video)); its instructions are read before use, never assumed.
10. No generic website template: the design follows [WEBSITE.md](../../../../release/WEBSITE.md)'s system or a successor the developer approves.
11. Every product picture is a real capture of Reflux.
12. No tag before Phase 3, and in Phase 3 only `v1.0.0-rc.1` on the approved commit.
13. No store submission before Phase 3.
14. No production website deployment before Phase 3 (production is `main`; `rc-1` pushes make team-only Vercel previews).
15. Tracker, roadmap, VERIFICATION.md and DECISIONS.md agree at every phase exit.
16. Part 3 and Part 4 are not reopened without an explicit, recorded reason.
17. No feature work: the fix-only freeze ([RC 1](../README.md#scope-lifecycle-and-the-fix-only-freeze)) holds for the application. The website redesign and the release material are this brief's approved scope, not an exception to it.
18. Every phase ends at an explicit exit gate, signed off by the developer.
19. A test is passed only with recorded evidence ([AGENTS.md](../../../../../AGENTS.md#evidence-and-status)).
20. Every limitation left at a gate has an explicit disposition: fixed, known issue, accepted limitation (the developer's decision), deferred (the developer's decision), or blocked with what would unblock it.

The repository's standing rules apply throughout: [CLAUDE.md](../../../../../CLAUDE.md) (devices, desktop automation, secrets), [AGENTS.md](../../../../../AGENTS.md#evidence-and-status) (evidence kinds), and the [tracker's rules](../../../../BETA-BUG-TRACKER.md#status-definitions-and-how-this-tracker-is-kept).

## Risks

| Risk | Effect | Handling |
| --- | --- | --- |
| B-159 depends on Intel hardware decoding (`vaapi-copy`, iHD) that a VirtualBox guest does not have | It may not be reproducible in Phase 1; a clean VM proves nothing about the original hardware | Phase 1 records what the VM can reach, classifies the outcome with one of five dispositions, and never marks B-159 Verified from a VM. A known issue in RC 1's notes unless evidence allows otherwise |
| B-161 depends on a cross-GPU (Intel rendering, NVIDIA scanning out) 4K HDMI display at 143.85 Hz | Only resolution and the windowing path can be separated in a VM | As above; the remaining factors are recorded as not testable |
| The Google Play account may not have production access | Open testing is available only with production access (external policy, [Phase 0](PHASE-0-DOCUMENTATION.md#research-findings)) | Phase 2 reads the console; RC 1 goes to the eligible track (Closed testing - Alpha as the betas did) if open testing is unavailable |
| Store reviews take their own time | Phase 3 cannot promise availability | Uploaded, submitted, approved and available are recorded as separate states |
| A fix late in Phase 2 or 3 changes a captured screen | Store images or the video would show an older screen | Captures are taken from the frozen candidate code; a changed screen is captured again before Phase 3's freeze |
| The website redesign grows | Phase 2 never ends | The direction is approved before implementation; pages outside the plan's list need a decision |
| The CachyOS VM (created 2026-12-09) and the Ubuntu VM share a host short of memory | Guests stall for minutes while another VM writes a live snapshot | Runs are checked against VirtualBox's log for stalls; a run that overlaps one is not counted ([Phase 1 results](PHASE-1-RESULTS.md)) |
| Hosted CI's Linux jobs depend on Ubuntu's mirrors and plugin resolution (B-162) | A gate can be delayed by an external failure | Re-run as an attempt, recorded with every attempt's result; never weakened |

## Out of scope

- Any new application feature or redesign of the application (the fix-only freeze); V1.1 and later ([ROADMAP.md](../../../../ROADMAP.md#the-path)).
- Physical Linux testing; GPU passthrough built for this purpose (only by a separate decision).
- `.rpm`, Flatpak, AppImage, Snap, an apt repository (DECISIONS.md, 2026-12-04).
- Ubuntu 24.04 support claims without its desktop check (2026-12-04's condition).
- Vega OS builds or claims.
- Play production access or a production release, and a public Amazon production listing, unless the developer decides otherwise ([open decisions](#open-decisions)).
- Stable `1.0.0`.
- Tester recruitment or announcements, unless the developer starts them.
- Windows code signing or a Store package, unless G-WIN's route chooses one ([RC 1](../README.md#g-win)).

## How completion is recorded

| What | Where |
| --- | --- |
| Each phase's results, in the result words below | `PHASE-1-RESULTS.md`, `PHASE-2-RESULTS.md`, `PHASE-3-RESULTS.md` in this folder, created when the phase starts |
| Evidence (logs, screenshots, measurements, scripts) | `docs/verification/rc-1-part-5-linux/`, `…-website/`, `…-release/`; user paths replaced, no serials, addresses or credentials |
| What was run, by environment | [VERIFICATION.md](../../../../verification/VERIFICATION.md), one dated section per session |
| Each issue's state and evidence | The [tracker](../../../../BETA-BUG-TRACKER.md); new issues take the next free ID (**B-169** after Phase 1 found B-165 to B-168) |
| Decisions | [DECISIONS.md](../../../../decisions/DECISIONS.md) |
| Status | [ROADMAP.md](../../../../ROADMAP.md#where-reflux-is) and [RC 1's status line](../README.md), at each phase's exit |
| Store states | `release/google-play.md`, `release/amazon-appstore.md`, `release/stores.json` |

**Result words**, as Part 4's: **PASS** (acceptance met, with evidence), **FAIL**, **BLOCKED** (with the reason and what would unblock it), **NOT RUN** (with the reason), **INCOMPLETE**, **WAIVED** (only by the developer), **ACCEPTED KNOWN LIMITATION** (a recorded decision keeps it). Phase 1 adds the Linux dispositions in [its plan](PHASE-1-LINUX.md#dispositions).

## Open decisions

| Decision | Needed by | Where |
| --- | --- | --- |
| Whether Part 3's physical `.deb` evidence (laptop, `94b14f4`) with Phase 1's VM evidence on `1.0.0-rc.1`'s identity meets RC 1 exit criterion 5 | Phase 3's freeze | [Above](#rc-1s-exit-criteria-and-where-part-5-meets-them) |
| The remaining risk of B-159, B-160 and B-161 after Phase 1 (known issue, accepted limitation, or a blocker) | Phase 1's exit | [Phase 1](PHASE-1-LINUX.md#exit-gate) |
| ~~The CachyOS VM's desktop~~ Settled at Phase 1's start: both KDE Plasma and GNOME, in one installation, as the developer asked | Phase 1's start | [Phase 1](PHASE-1-LINUX.md#prerequisites) |
| The website's design direction | Before Phase 2's implementation | [Phase 2](PHASE-2-WEBSITE-AND-READINESS.md#b-design-direction) |
| Whether the site gains an About page | Phase 2's direction | [Phase 2](PHASE-2-WEBSITE-AND-READINESS.md#c-pages) |
| The Google Play track for RC 1 (Open testing only if the account has production access; otherwise Closed testing) | Phase 2's exit | [Phase 2](PHASE-2-WEBSITE-AND-READINESS.md#h-google-play) |
| The Amazon route for RC 1 (a Live App Test, as RC 1's acceptance and the betas used, or a submission for public listing) | Phase 2's exit | [Phase 2](PHASE-2-WEBSITE-AND-READINESS.md#i-amazon-appstore) |
| How the candidate is built from `rc-1` (`release.yml` accepts only `beta-3` or `main`): merge to `main` first, or allow `rc-1` in the workflow | Phase 2's exit | [Phase 3](PHASE-3-RC1-RELEASE.md#how-the-candidate-is-built-from-rc-1) |
| G-WIN's route, once its eligibility check is recorded | Before 1.0; the check in Phase 2 | [RC 1](../README.md#g-win) |
| Whether the DualSense gap is acceptable for `1.0.0-rc.1` | Phase 3's freeze | [Part 4](../RC1-PART-4-RESULTS.md#16-phase-5-recommendation-not-started) |
| After RC 1: Path A or Path B | After Phase 3 | [Above](#after-rc-1-the-release-decision) |

# RC 1 (`1.0.0-rc.1`): the release candidate

> **Historical since 2026-12-13.** Parts 1 to 8.10 ran under this programme between 2026-12-04 and 2026-12-12, on the branch `rc-1`; no RC 1 was ever published. Their work is now the baseline of [Beta 4](../../v1-completion/README.md) ([what it inherits](../../v1-completion/stage-1/RC1-BASELINE.md)). Names, dates and results below stay as they were recorded. See [After Beta 4](#after-beta-4).

**Status: Part 1 done on `rc-1` (2026-12-04, [its result](PART-1.md#result-2026-12-04)); Part 2 complete on 2026-12-07 on `3c4a875` ([its verdict](PHASE-TWO-RESULT.md#m-part-2-complete-2026-12-07); Phase One's [result](PHASE-ONE-RESULT.md), Phase Two's [result](PHASE-TWO-RESULT.md)); the fix-only freeze applies. [Part 3](RC1-PART-3-LINUX-QUALIFICATION.md), physical Linux, closed administratively on 2026-12-08 on `a0ff9a5` with its risks carried forward ([its results and handover](RC1-PART-3-RESULTS.md#14-final-disposition-and-part-4-handover): B-159 High, B-161 Medium, B-160 Low open). [Part 4](RC1-PART-4-WINDOWS-QUALIFICATION.md), back to Windows, closed on 2026-12-09: everything automation, the VM, the physical machine and the developer's own session could reach passed; the DualSense checks are blocked (no device) and carried; B-164 not reproduced beyond the refresh rate's minimum, C4 judged on a display at least as fast as the film ([its results](RC1-PART-4-RESULTS.md), [what remains](RC1-PART-4-RESULTS.md#14-what-remains-before-rc-1)). [Part 5](part-5/README.md), added on 2026-12-09, is **complete** (2026-12-10, as preparation and review; [closeout](part-5/PART-5-CLOSEOUT.md)); **Part 6 (Linux qualification and stabilisation) closed on 2026-12-10 with the verdict PASS WITH DOCUMENTED LIMITATIONS** ([qualification report](part-6/PART-6-QUALIFICATION-REPORT.md): B-159 and B-168 fixed; B-165 not reproduced on the physical laptop), **and Part 7 (RC1 qualification and release preparation baseline) closed on 2026-12-11, completed with limitations, release publication postponed** ([closeout](part-7/PART-7-CLOSEOUT.md)): its signed candidate (`1.0.0-rc.1`, `77f4aac`) and CONDITIONAL GO are historical, not current approval, and its release handoff was prepared and not executed; the developer added **[Part 8](part-8/PART-8.md)** (Linux distribution compatibility and installer expansion) and **[Part 9](part-9/PART-9.md)** (final release readiness, documentation consolidation and publication); Part 8 is complete on 2026-12-11, PASS WITH DOCUMENTED LIMITATIONS (the delegated technical closeout) (an RPM and an Arch package built, lifecycle-tested in containers and desktop-tested in disposable VMs; B-171 open then, fixed on 2026-12-12 in [Part 8.10](part-8/phase-10/CLOSEOUT.md); [closeout](part-8/phase-9/PART-8-CLOSEOUT.md)) and Part 9 is not started; the Linux prerequisites are the report's section 15**. Part 5's record: Phase 0 (its documentation) complete; Phase 1 (the Linux risks B-159, B-160 and B-161, qualified in VMs) complete for what the VMs can reach (2026-12-10, [results](part-5/PHASE-1-RESULTS.md)); Phase 2 (the website and release readiness) and Phase 3 (the release of `1.0.0-rc.1`) in progress, nothing published. The version is still `0.9.0-beta.3`; RC 1 will be `1.0.0-rc.1` (DECISIONS.md, 2026-12-09). No RC build is made or published.** Items marked **Decision** are the developer's. Where this plan and an existing decision differ, the decision holds until the developer changes it ([DECISIONS.md](../../../decisions/DECISIONS.md)).

First written 2026-12-02 as a single proposal (`docs/release/rc-1/RC-1-PLAN.md`, moved here with `git mv`; its earlier text is in Git history). Restructured 2026-12-04 into **two parts**, by the developer's decision ([DECISIONS.md, 2026-12-04](../../../decisions/DECISIONS.md#2026-12-04--rc-1-in-two-parts-v14-and-v15-themes-and-the-roadmap-under-docsroadmap)).

## Purpose

RC 1 turns Beta 3 into a candidate for [V1.0](../V1.0.md). It establishes what genuinely blocks 1.0, refines the experience that already exists so it holds up on every form factor, gives Ubuntu a proper installer, and proves the result through the existing release chain. It adds no capability planned for V1.1 or later.

## Nine parts

RC 1 is **one release candidate with nine parts**, not nine versions. They feed one release, which Part 9 builds and publishes; its version is Part 9's decision ([versioning](part-9/PART-9.md#versioning)), `1.0.0-rc.1` having been the name until the release was postponed. Parts 3 and 4 were added by the developer on 2026-12-06, Part 5 on 2026-12-09 ([DECISIONS.md](../../../decisions/DECISIONS.md#2026-12-09--rc-1-gains-part-5-linux-risks-website-release-readiness-and-the-release-of-100-rc1)), Parts 6 and 7 on 2026-12-10, when Part 5 closed and the release moved out of it ([DECISIONS.md](../../../decisions/DECISIONS.md#2026-12-10--rc-1-part-5-closed-part-6-linux-qualification-and-part-7-the-release)), and Parts 8 and 9 on 2026-12-11, when Part 7 closed and the release was postponed ([DECISIONS.md](../../../decisions/DECISIONS.md#2026-12-11--rc-1-part-7-closed-release-postponed-parts-8-and-9-added)).

| Part | Purpose | Plan |
| --- | --- | --- |
| **Part 1: bug and finding consolidation** | Reconcile every recorded bug, finding, audit and earlier fix against the current code; produce a reconciled ledger, an evidence-based disposition for each entry, and the list of what genuinely blocks V1.0 | [PART-1.md](PART-1.md) |
| **Part 2: UX, Linux installer and quality of life** | Settings and profile structure, player menus and episode browsing, the search keyboard's placement, the Windows installer audit, the Ubuntu `.deb`, a full UI walk on every form factor, and automated UI coverage | [PART-2.md](PART-2.md) |
| **Part 3: physical Linux qualification** | The `.deb`, GPU, drivers and hardware decoding, playback and audio (B-139), desktop integration, performance and every historical Linux issue, on the developer's Ubuntu laptop | [RC1-PART-3-LINUX-QUALIFICATION.md](RC1-PART-3-LINUX-QUALIFICATION.md) |
| **Part 4: back to Windows** | Synchronise, the full suite, the installer in the clean VM, Steam, controllers, and Windows regression of Part 3's changes | [RC1-PART-4-WINDOWS-QUALIFICATION.md](RC1-PART-4-WINDOWS-QUALIFICATION.md) |
| **Part 5: Linux risks, website, release readiness and review** (complete 2026-12-10, [closeout](part-5/PART-5-CLOSEOUT.md)) | Phase 0, documentation; Phase 1, B-159, B-160, B-161 and a Linux regression pass in the Ubuntu 26.04 and CachyOS VMs; Phase 2, the website's redesign, store and website images, a product video, every channel prepared; Phase 3, the release prepared and rehearsed (its execution moved to Part 7); the final readiness review | [part-5/README.md](part-5/README.md) |
| **Part 6: Linux qualification and stabilisation** (closed 2026-12-10, **PASS WITH DOCUMENTED LIMITATIONS**) | The Linux issues Part 5 handed over (B-159, B-161, B-165, B-168 and its limitations), dispositioned on evidence on the physical laptop (off-screen, then on screen); B-159 and B-168 fixed | [part-6/PART-6.md](part-6/PART-6.md), [results](part-6/PART-6-RESULTS.md), [qualification report](part-6/PART-6-QUALIFICATION-REPORT.md) |
| **Part 7: RC1 Qualification & Release Preparation Baseline** (closed 2026-12-11, completed with limitations; release postponed) | Phases 7.0 environment and release baseline, 7.1 final qualification, 7.2 candidate build and verification, 7.3 distribution readiness assessment, 7.4 conditional go/no-go (historical), 7.5 release execution handoff (prepared, not executed, superseded) | [part-7/PART-7-CLOSEOUT.md](part-7/PART-7-CLOSEOUT.md), [index](part-7/README.md), [plan](part-7/PART-7.md) |
| **Part 8: Linux Distribution Compatibility & Installer Expansion** (complete 2026-12-11, PASS WITH DOCUMENTED LIMITATIONS; [closeout](part-8/phase-9/PART-8-CLOSEOUT.md); Part 8.10, Linux sign-ins in the keyring, complete 2026-12-12: [closeout](part-8/phase-10/CLOSEOUT.md)) | Packaging and a support matrix beyond Debian: Fedora and RPM-based, Arch-based, immutable and atomic distributions (Flatpak), portable formats; tests and documentation | [part-8/PART-8.md](part-8/PART-8.md) |
| **Part 9: Final Release Readiness, Documentation Consolidation & Publication** (planned, not started) | The authoritative release milestone: consolidation, reassessment, a fresh candidate and go/no-go, the developer's approval, publication in separately authorised steps | [part-9/PART-9.md](part-9/PART-9.md) |

**Order.** Part 1 first: its blocker list may change Part 2's priorities, and Part 2's walkthrough files new findings into the same ledger. Part 1's scope will be supplemented by smaller bugs the developer reports when it begins; they are not known yet and are not listed here.

**Order after Part 2:** Part 3 on the Ubuntu laptop, then Part 4 on Windows, then Part 5 (its phases in [their order](part-5/README.md#phases)), then **Part 6 (Linux qualification and stabilisation)** and Part 7 (the qualification and release-preparation baseline, closed), then **Part 8, which must be complete before Part 9 (the release) begins**. Further parts, beyond nine, only by an explicit decision of the developer, recorded in DECISIONS.md and here.

## Scope lifecycle and the fix-only freeze

Decided by the developer, 2026-12-04 ([DECISIONS.md](../../../decisions/DECISIONS.md#2026-12-04--rc-1s-fix-only-freeze-v15-exploring-the-tv-mini-player-and-the-players-info)). It replaces the 2026-12-02 proposal's single feature freeze, which could not hold once Part 2 reworks existing screens.

| Period | What may change |
| --- | --- |
| **Before and during Part 1** | Consolidation of bugs and findings, evidence gathering, and corrections the developer approves (blocker fixes, step R3) |
| **During Part 2** | The approved scope of [Part 2](PART-2.md), sections A to G: its UX, installer, quality-of-life and testing work, and nothing beyond it |
| **After Part 2 is complete, until the candidate is cut** | **Fix-only freeze** (below) |

**The fix-only freeze.**
- No new features, no new UX redesigns, no scope expansion.
- Allowed: bug fixes, regression fixes, stability work, and release-blocking corrections, each with its tracker entry and tests.
- Any exception needs the developer's explicit approval, recorded in DECISIONS.md.
- Cutting the candidate (step R5) still depends on the exit criteria and the acceptance below; the freeze does not replace them.

At every stage, capabilities planned for V1.1 and later stay out (separate libraries, sorting and filtering, collections screens, Home customisation, new sources), as do the [research candidates](../../research/CANDIDATES.md).

## What changed from the 2026-12-02 proposal

- **The feature freeze is replaced** by the lifecycle above.
- **The Ubuntu `.deb`** stays in RC 1; it is now Part 2's section E. Its design and requirements moved there unchanged in substance.
- **B-061's disposition options** moved to Part 1, with the rest of the known defects.
- **Unchanged:** the release chain, the upgrade requirement, the cross-platform acceptance and the exit criteria below.

## Release-level work (both parts)

| Item | Why |
| --- | --- |
| Version `1.0.0-rc.1` through the existing release workflow | [VERSIONING.md](../../../release/VERSIONING.md); no new pipeline. Cut only when the developer asks |
| Upgrade 90033 → RC 1 keeps library, profiles, sources, downloads and watch state (Android and Windows; Linux from the tarball to the `.deb`) | V1.0 criterion 11 |
| Release notes, known issues, the website's download page for the new Linux format | V1.0 criterion 16; [WEBSITE.md](../../../release/WEBSITE.md) |
| G-WIN's eligibility check, with its evidence recorded ([below](#g-win)); the route chosen afterwards | V1.0 criterion 17; early enough that any signing or Store work fits before 1.0's candidate |

**Optional, each only if the developer adds it:** Windows code signing or a Store package, if G-WIN chooses one in time; Play's production access and the stores' public review (otherwise 1.0's).

## Cross-platform acceptance

Proportionate to a project whose primary user is its developer. Mandatory means "for RC 1's promotion", not "for every device that exists". Part 2's UI qualification ([PART-2.md, section F](PART-2.md#f-full-ui-and-ux-qualification)) adds a walk of every screen per form factor.

| Platform | Mandatory | Optional |
| --- | --- | --- |
| Windows 11 | The developer's use of the RC installer: install over Beta 3, upgrade keeps data, uninstall; CI | Windows 10; 150–200 % scaling |
| Linux (Ubuntu) | The `.deb` on Ubuntu 26.04: in containers, the Ubuntu VM **and on the developer's Ubuntu laptop** | A desktop check on 24.04 (the condition for supporting it); other distributions; the tarball on the laptop |
| Android phone / tablet | The RC from Play over Beta 3 on the developer's phone or tablet, whichever is at hand | Both devices |
| Fire TV | Install from Amazon's Live App Test on the developer's stick | Outside testers |
| Google TV | Emulator (no device exists; recorded as a gap) | A device if one becomes available |
| Controller | The developer's controller on Windows or Fire TV (the B2-009 checklist) | — |

V1.0 criteria 7 and 12 (physical hardware on every target) remain 1.0's criteria; the evidence they require, and what exists, is in [V1.0.md](../V1.0.md#physical-hardware-evidence-at-the-gate). They are kept as written; no missing device is waived ([below](#physical-hardware-qualification)).

## Regression testing

- **Hosted CI on every commit:** both Check jobs, Android, the UI shards and "every one once", desktop window tests, website, release tools, secret scan, workflow lint. Green on the candidate.
- **Release rehearsal on every push.** Candidate and promotion runs as for Beta 3, with no rebuild at promotion.
- **Upgrade regression** 90033 → RC 1: the emulator procedure of the [Beta 3 observation register](../../../history/beta-3/BETA-3-OBSERVATION-REGISTER.md) (sections 7 and 7A), with a disposable loopback server only, plus the physical checks above.
- **Linux package:** install, start, remove, purge and upgrade in containers (a scripted check like the tarball's).
- **New UI tests** from Part 2, section G, run in the existing CI shards.
- Known intermittents re-run and recorded, never weakened ([CLAUDE.md](../../../../CLAUDE.md)).

## Release integrity and signing

Unchanged: one version (`gradle.properties`); the candidate run, then promotion without rebuild; `SHA256SUMS`, `manifest.json`, SLSA provenance and attestations; the Android upload key and Play App Signing; the annotated tag on the candidate commit. New: the `.deb` joins the manifest and attestations ([PART-2.md, section E](PART-2.md#e-linux-installer-ubuntu-deb)). Signing material and secrets are the developer's; none is created or changed without approval.

## Documentation and website

CHANGELOG and release notes (known issues, B-061 among them in cautious words); RC notes for testers; WEBSITE.md and the download page (the `.deb` for Ubuntu with `sudo apt install ./reflux-<version>-linux-amd64.deb`, the name the build and `release.py` give it, the tarball for other distributions, the Windows installer); RELEASE.md (the Linux formats and their verification); the README's install section; [ROADMAP.md](../../../ROADMAP.md)'s status; the store listings' "What's new" through `release.py notes`.

## Steps and dependencies

| Step | Depends on | Approval |
| --- | --- | --- |
| R0. RC 1 started; Part 1 begins with the developer's additional findings | — | The developer |
| R1. Part 1: reconciled ledger, dispositions, V1.0 blocker list | R0 | The developer disposes of each entry |
| R2. Part 2: sections A to G, each with its own review, in two phases ([PART-2.md, "Phases"](PART-2.md#phases)) | R1's blocker list (priorities); workflow and `release.py` changes approved for E | The developer reviews each section |
| R2a. Part 2, Phase One: A, B, C, and G's coverage map with their tests | R1 | Done 2026-12-04 ([PHASE-ONE-RESULT.md](PHASE-ONE-RESULT.md)); C1 (docked) and OD-4 decided 2026-12-07 |
| R2b. Part 2, Phase Two: D, E, F, the rest of G | R2a for F and G; none for D and E | Done 2026-12-07 ([PHASE-TWO-RESULT.md, section M](PHASE-TWO-RESULT.md#m-part-2-complete-2026-12-07)) |
| R3. Blocker fixes from Part 1 | R1 | — |
| Fix-only freeze begins | R2 complete | Exceptions: the developer |
| R3a. Part 3 (physical Linux) and Part 4 (Windows) | R2 | Closed 2026-12-08 (administratively) and 2026-12-09 |
| R3b. Part 5, Phase 1: the Linux risks and the Linux regression pass, in VMs | R3a | The developer approves the remaining risks ([plan](part-5/PHASE-1-LINUX.md)) |
| R4. Documentation and website for RC 1 (Part 5, Phase 2, with the stores' preparation) | R2, R3, R3b for the notes | The developer approves the design direction and signs off ([plan](part-5/PHASE-2-WEBSITE-AND-READINESS.md)) |
| R5. The candidate run and CI green (prepared in Part 7 for `1.0.0-rc.1`; **moved to Part 9**, which decides the version and builds a fresh candidate) | R2–R4; the developer's approval of the version and the candidate | The developer |
| R6. Physical acceptance on the candidate (**Part 9**) | R5; the developer's devices and time | The developer, with checklists |
| R7. Promotion, tag, GitHub pre-release, Play and Amazon tracks, the website (**Part 9**) | R6; the developer's release word | The developer ([plan](part-5/PHASE-3-RC1-RELEASE.md)) |

## Exclusions

- Capabilities planned for V1.1 and later ([ROADMAP.md](../../../ROADMAP.md#the-path)); research candidates ([CANDIDATES.md](../../research/CANDIDATES.md)).
- Snap and an apt repository (V1.3's evaluation unless the developer moves one in). **Flatpak and AppImage were moved in by the 2026-12-11 decision: [Part 8](part-8/PART-8.md) evaluates them, and `.rpm` and Arch packages with them.**
- Production access on Play and production releases: 1.0's, by the developer's decision. Open testing likewise, **except** that RC 1 may go to Open testing if the account already has production access and the developer approves the track (DECISIONS.md, 2026-12-09; [Part 5, Phase 2](part-5/PHASE-2-WEBSITE-AND-READINESS.md#h-google-play)).
- Tester recruitment or communication, unless the developer starts it.
- Any change to Beta 3's tag, release or artifacts; history rewriting of published release references.

## Exit criteria

1. Candidate identity, checksums, attestations and signing verified, as for Beta 3.
2. CI and the release rehearsal green on the candidate.
3. Part 1 complete: every ledger entry has an evidence-based disposition; no open blocker or critical defect; B-061 carried as a known issue (option A).
4. Part 2 complete: each of sections A to G closed as its own exit says, its findings filed in the tracker and dispositioned.
5. The Linux `.deb` installs, appears in the menu and dock with Reflux's name and icon, launches, upgrades and uninstalls cleanly, in containers and the VM and **on the developer's Ubuntu laptop**.
6. The upgrade from Beta 3 keeps users' data on Windows and Android (physical on at least the developer's own device for each), and on the emulator for Android TV.
7. The mandatory physical checks above done and recorded with their environment in [VERIFICATION.md](../../../verification/VERIFICATION.md).
8. Release notes, known issues and the website updated for the RC.
9. No unapproved change; every decision recorded in DECISIONS.md; G-WIN's eligibility check recorded.

The gate from RC to 1.0 stays [BETA.md](../../../release/BETA.md)'s exit and the [V1.0 criteria](../V1.0.md#criteria), as the developer then decides them.

## Release-gate decisions

The five questions left open on 2026-12-04 were decided by the developer the same day ([DECISIONS.md](../../../decisions/DECISIONS.md#2026-12-04--rc-1-release-gate-decisions-b-061-ubuntu-rpm-g-win-and-physical-hardware)). What remains is execution: tests and evidence, not policy.

Labels: **Decided** (the policy is approved); **Pending qualification** (decided, with required evidence still outstanding); **Deferred** (intentionally outside RC 1); **Conditional** (a later change depends on a stated test or evidence).

| Question | Status | In short |
| --- | --- | --- |
| [B-061](#b-061) | **Decided**; diagnostics and upstream filing **Deferred** | Option A: a known issue, not a V1.0 blocker |
| [Ubuntu versions](#supported-ubuntu-versions) | 26.04 **Decided, pending qualification**; 24.04 **Conditional**; 22.04 **Decided** (no `.deb`) | 26.04 is the initial `.deb` target |
| [`.rpm`](#rpm) | **Decided** | No `.rpm` in RC 1 |
| [G-WIN](#g-win) | Eligibility check **Decided** (required in RC 1); the route **open until the check's evidence exists**; G-WIN as a whole **open** | Installer half provisionally met; signing half not |
| [Physical hardware](#physical-hardware-qualification) | **Decided**; **Pending qualification** | Criteria 7 and 12 stay as written; no gap waived |

### B-061

**Decision: option A.** B-061 is not a V1.0 blocker on the available evidence. RC 1's release notes list it as a known issue, worded cautiously: a rare crash of the Windows app seen once, cause not confirmed.

**Deferred:** option B (the fixed crash-log location carried by the support report) is not implemented in RC 1; the [upstream report](B-061-UPSTREAM-REPORT-DRAFT.md) is not filed. **Not authorised:** option D. **Conditional:** further diagnostics or upstream action are reconsidered only if the crash recurs or new evidence justifies it, with the developer's approval where it is needed (filing is an external communication).

**Evidence (unchanged).** One crash, found on 2026-11-20 as a crash log from the developer's packaged build after 11 h 43 min of running, on the AWT thread during a resize, with normal heap use ([tracker](../../../BETA-BUG-TRACKER.md#b-061)). Never reproduced. Its suspected cause, a removed Direct3D device whose Skia context is closed instead of abandoned, is a **hypothesis** from reading Skiko's source, not an established fact. Skiko 0.157.0 keeps the same teardown, so waiting for a newer Skiko is not shown to fix it. No crash log or Windows Error Reporting entry was found afterwards (checked to 2026-12-02), and the original log is no longer on disk.

### Supported Ubuntu versions

| Ubuntu | Decision | Status |
| --- | --- | --- |
| **26.04 LTS** | The initial `.deb` target | **Pending qualification:** not described as supported until the `.deb` passes [Part 2, section E](PART-2.md#e-linux-installer-ubuntu-deb)'s checks there (containers, the VM, the developer's laptop) |
| **24.04 LTS** | Not supported initially | **Conditional:** added only after a desktop session on 24.04 plays through the current renderer on its libmpv (0.37), recorded with its environment, and a decision to add it |
| **22.04 LTS** | No `.deb` | **Decided:** it has `libmpv1`, not `libmpv2`, so the package cannot install; the tarball's documented path remains |

**Evidence.** 26.04: the developer's physical laptop (26.04.1, libmpv 0.41.0, validated 2026-11-26) and the QA VM (libmpv2 0.41.0); the renderer is verified on libmpv 0.41 and 0.42 ([LINUX-PLAYBACK-ACCEPTANCE.md](../../../verification/LINUX-PLAYBACK-ACCEPTANCE.md)). 24.04: clean containers and WSL2 only; no desktop session walked; libmpv 0.37 unverified with the renderer. No `.deb` has been built yet; a package that builds is not a supported version.

### `.rpm`

**Superseded by the 2026-12-11 decision (Part 8 plans an RPM; [DECISIONS.md](../../../decisions/DECISIONS.md#2026-12-11--rc-1-part-7-closed-release-postponed-parts-8-and-9-added)). The 2026-12-04 text follows as it stood.** **Decision: no `.rpm` in RC 1.** RC 1's Linux installer scope is the Ubuntu `.deb` (the developer's requirement of 2026-12-02). Fedora has container evidence only. Other distributions keep the tarball; broader Linux packaging belongs to [V1.3](../V1.3.md)'s Flatpak evaluation and later packaging decisions. No `.rpm` is planned in any release.

### G-WIN

**Definition** (DECISIONS.md, 2026-11-13; [M11-DISTRIBUTION-PLAN.md](../../../history/milestones/M11-DISTRIBUTION-PLAN.md), section M11.5). Before broad 1.0 public distribution, the developer chooses between (a) trusted direct signing of Reflux's Windows executables and libraries, (b) Microsoft Store distribution (a Store-signed package), or (c) knowingly staying unsigned for 1.0, recorded with the reason. It gates **V1.0 criterion 17** ("G-WIN (Windows signing and installer) decided and applied").

**Decision: the eligibility check is run during RC 1**, and its evidence recorded (entity, country and account; signing options available to the developer, rechecking the facts of 2026-11-13; Microsoft Store requirements, fees, packaging and certification, never researched so far). **The route is not chosen yet:** it stays among (a), (b) and (c), chosen by the developer once the check's evidence exists. The repository holds no evidence that would favour one of them.

**The two halves.**
- **Installer half: provisionally satisfied.** The original gate chose an installer only if signing made it worth it; the Inno Setup installer was instead decided separately and shipped in Beta 3 (DECISIONS.md, 2026-12-02, "Beta 3 Phase 4"), tested ([PHASE-4-REPORT.md](../../../history/beta-3/PHASE-4-REPORT.md)) and accepted by the developer the same day. "Provisionally" because that evidence is to be confirmed against the requirement by [Part 2, section D](PART-2.md#d-windows-installer)'s audit.
- **Signing and distribution half: not satisfied.**
- **G-WIN overall: open.** Running the eligibility check does not complete it; it is complete when the route is chosen, recorded in DECISIONS.md and applied (for (a) or (b), built through the release chain and checked: signature verification, and what SmartScreen and Smart App Control show on a clean Windows account; for (c), the reason and the download page's wording).

### Physical-hardware qualification

**Decision: V1.0 criteria 7 and 12 stay as written.** No missing physical qualification is waived or recorded as an accepted gap. The evidence they require, and what is missing (a Google TV device and its remote, a PlayStation controller, physical results on a released build, a large-library baseline), is in [V1.0.md](../V1.0.md#physical-hardware-evidence-at-the-gate). Automated tests, emulator and VM runs, physical-device qualification and release acceptance are recorded separately; none stands in for another.

**The tester target.** [BETA.md](../../../release/BETA.md#from-beta-3-to-10)'s 15–20 testers is a beta-testing target. It is not a V1.0 release gate; no V1.0 criterion sets a tester count.

**Pending qualification:** RC 1's mandatory physical checks ([Cross-platform acceptance](#cross-platform-acceptance)); the rest at the 1.0 gate.

## Open decisions

| Decision | Where |
| --- | --- |
| G-WIN's route, once the eligibility check's evidence exists | [Above](#g-win) |
| Adding Ubuntu 24.04, once its desktop check passes | [Above](#supported-ubuntu-versions) |
| Exceptions to the fix-only freeze | As they arise |
| Part 5's decisions (the Linux risks, the website's direction, the store tracks, the candidate's branch, exit criterion 5 on the laptop, the DualSense gap, Path A or B after RC 1) | [Part 5, "Open decisions"](part-5/README.md#open-decisions) |
| Part 7's decisions (kept as history; the open ones moved to Parts 8 and 9) | [Part 7, "Open decisions"](part-7/PART-7.md#open-decisions) |
| Part 8's decisions (the distribution matrix, libmpv policy per family, Flatpak and repositories, the candidate version meanwhile) | [Part 8, "Open decisions"](part-8/PART-8.md#open-decisions-for-the-developer) |
| Part 9's decisions (the candidate's version, the Amazon route, the Play track, the website, the DualSense gap) | [Part 9, "Open decisions"](part-9/PART-9.md#open-decisions) |

## Related documents

[PART-1.md](PART-1.md) · [PART-2.md](PART-2.md) · [Part 3](RC1-PART-3-LINUX-QUALIFICATION.md) ([results](RC1-PART-3-RESULTS.md)) · [Part 4](RC1-PART-4-WINDOWS-QUALIFICATION.md) ([results](RC1-PART-4-RESULTS.md)) · [Part 5](part-5/README.md) · [Part 6](part-6/PART-6.md) · [Part 7](part-7/PART-7-CLOSEOUT.md) · [Part 8](part-8/PART-8.md) · [Part 9](part-9/PART-9.md) · [PHASE-ONE-RESULT.md](PHASE-ONE-RESULT.md) · [PHASE-TWO-RESULT.md](PHASE-TWO-RESULT.md) · [BUG-AUDIT.md](BUG-AUDIT.md) · [UI-COVERAGE-MAP.md](UI-COVERAGE-MAP.md) · [PERFORMANCE-AUDIT.md](PERFORMANCE-AUDIT.md) · [PLAYBACK-SYNC-INVESTIGATION.md](PLAYBACK-SYNC-INVESTIGATION.md) · [B-061-UPSTREAM-REPORT-DRAFT.md](B-061-UPSTREAM-REPORT-DRAFT.md) · [V1.0.md](../V1.0.md) · [BETA-BUG-TRACKER.md](../../../BETA-BUG-TRACKER.md) · [BETA.md](../../../release/BETA.md) · [RELEASE.md](../../../release/RELEASE.md) · [BETA-3-QUALIFICATION-DECISION.md](../../../history/beta-3/BETA-3-QUALIFICATION-DECISION.md)

## After Beta 4

Added 2026-12-13 ([decision](../../../decisions/DECISIONS.md#2026-12-13--beta-4-is-the-next-release-rc-1-becomes-a-later-programme-of-its-own)). The future `1.0.0-rc.1` is a separate programme, planned after Beta 4 has met its [completion criteria](../../v1-completion/stage-3/COMPLETION-CRITERIA.md). It is not Beta 4's Stage 3 under another name. It will need its own:

- scope freeze, with rules for what a candidate may still change;
- full regression on every platform, physical devices included;
- security and performance review;
- installation and upgrade qualification, from Beta 3 and from Beta 4;
- store and distribution readiness;
- handling of defects between candidates;
- publication gates and the developer's approval.

[Part 9](part-9/PART-9.md) is the outline to start from. The fix-only freeze above governed `rc-1`; it does not govern `beta-4`. January 2027 has been named as a possible time, and is not a commitment.

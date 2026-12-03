# RC 1 (`0.9.0-rc.1`): the release candidate

**Status: planned. Nothing here is implemented, built or scheduled.** Part 1 begins when the developer starts it; Part 2 follows. Items marked **Decision** are the developer's. Where this plan and an existing decision differ, the decision holds until the developer changes it ([DECISIONS.md](../../../decisions/DECISIONS.md)).

First written 2026-12-02 as a single proposal (`docs/release/rc-1/RC-1-PLAN.md`, moved here with `git mv`; its earlier text is in Git history). Restructured 2026-12-04 into **two parts**, by the developer's decision ([DECISIONS.md, 2026-12-04](../../../decisions/DECISIONS.md#2026-12-04--rc-1-in-two-parts-v14-and-v15-themes-and-the-roadmap-under-docsroadmap)).

## Purpose

RC 1 turns Beta 3 into a candidate for [V1.0](../V1.0.md). It establishes what genuinely blocks 1.0, refines the experience that already exists so it holds up on every form factor, gives Ubuntu a proper installer, and proves the result through the existing release chain. It adds no capability planned for V1.1 or later.

## Two parts

RC 1 is **one release candidate with two workstreams**, not two versions. Both feed the same `0.9.0-rc.1` build.

| Part | Purpose | Plan |
| --- | --- | --- |
| **Part 1: bug and finding consolidation** | Reconcile every recorded bug, finding, audit and earlier fix against the current code; produce a reconciled ledger, an evidence-based disposition for each entry, and the list of what genuinely blocks V1.0 | [PART-1.md](PART-1.md) |
| **Part 2: UX, Linux installer and quality of life** | Settings and profile structure, player menus and episode browsing, the search keyboard's placement, the Windows installer audit, the Ubuntu `.deb`, a full UI walk on every form factor, and automated UI coverage | [PART-2.md](PART-2.md) |

**Order.** Part 1 first: its blocker list may change Part 2's priorities, and Part 2's walkthrough files new findings into the same ledger. Part 1's scope will be supplemented by smaller bugs the developer reports when it begins; they are not known yet and are not listed here.

**No Part 3 is planned.** RC 1 has two confirmed parts. It is extended only by an explicit decision of the developer, recorded in DECISIONS.md and here.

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
| Version `0.9.0-rc.1` through the existing release workflow | [VERSIONING.md](../../../release/VERSIONING.md); no new pipeline. Cut only when the developer asks |
| Upgrade 90033 → RC 1 keeps library, profiles, sources, downloads and watch state (Android and Windows; Linux from the tarball to the `.deb`) | V1.0 criterion 11 |
| Release notes, known issues, the website's download page for the new Linux format | V1.0 criterion 16; [WEBSITE.md](../../../release/WEBSITE.md) |
| G-WIN: the Windows signing gate (**Decision**; [below](#g-win)) | V1.0 criterion 17; decided early enough that any signing or Store work fits before 1.0's candidate |

**Optional, each only if the developer adds it:** an `.rpm` beside the `.deb`; Windows code signing; Play's production access and the stores' public review (otherwise 1.0's).

## Cross-platform acceptance

Proportionate to a project whose primary user is its developer. Mandatory means "for RC 1's promotion", not "for every device that exists". Part 2's UI qualification ([PART-2.md, section F](PART-2.md#f-full-ui-and-ux-qualification)) adds a walk of every screen per form factor.

| Platform | Mandatory | Optional |
| --- | --- | --- |
| Windows 11 | The developer's use of the RC installer: install over Beta 3, upgrade keeps data, uninstall; CI | Windows 10; 150–200 % scaling |
| Linux (Ubuntu) | The `.deb` in containers and the Ubuntu VM **and on the developer's Ubuntu laptop** | Other distributions; the tarball on the laptop |
| Android phone / tablet | The RC from Play over Beta 3 on the developer's phone or tablet, whichever is at hand | Both devices |
| Fire TV | Install from Amazon's Live App Test on the developer's stick | Outside testers |
| Google TV | Emulator (no device exists; recorded as a gap) | A device if one becomes available |
| Controller | The developer's controller on Windows or Fire TV (the B2-009 checklist) | — |

V1.0 criteria 7 and 12 (physical hardware on every target) remain 1.0's criteria; the evidence they require, and what exists, is in [V1.0.md](../V1.0.md#physical-hardware-evidence-at-the-gate). Whether 1.0 keeps them as written, or records a missing device as an accepted gap, is a **Decision** for the 1.0 gate, not for RC 1.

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

CHANGELOG and release notes (known issues, B-061's state); RC notes for testers; WEBSITE.md and the download page (the `.deb` for Ubuntu with `sudo apt install ./reflux_<version>_amd64.deb`, the tarball for other distributions, the Windows installer); RELEASE.md (the Linux formats and their verification); the README's install section; [ROADMAP.md](../../../ROADMAP.md)'s status; the store listings' "What's new" through `release.py notes`.

## Steps and dependencies

| Step | Depends on | Approval |
| --- | --- | --- |
| R0. RC 1 started; Part 1 begins with the developer's additional findings | — | The developer |
| R1. Part 1: reconciled ledger, dispositions, V1.0 blocker list | R0 | The developer disposes of each entry |
| R2. Part 2: sections A to G, each with its own review | R1's blocker list (priorities); workflow and `release.py` changes approved for E | The developer reviews each section |
| R3. Blocker fixes from Part 1 | R1 | — |
| Fix-only freeze begins | R2 complete | Exceptions: the developer |
| R4. Documentation and website for RC 1 | R2, R3 | — |
| R5. Version `0.9.0-rc.1`, candidate run, CI green | R2–R4; the developer's approval of the version and the candidate | The developer |
| R6. Physical acceptance on the candidate | R5; the developer's devices and time | The developer, with checklists |
| R7. Promotion, tag, GitHub pre-release, Play and Amazon tracks | R6; the developer's release word | The developer |

## Exclusions

- Capabilities planned for V1.1 and later ([ROADMAP.md](../../../ROADMAP.md#the-path)); research candidates ([CANDIDATES.md](../../research/CANDIDATES.md)).
- Flatpak, AppImage, Snap and an apt repository (V1.3's evaluation unless the developer moves one in).
- Production access on Play, Open testing, and production releases: 1.0's, by the developer's decision.
- Tester recruitment or communication, unless the developer starts it.
- Any change to Beta 3's tag, release or artifacts; history rewriting of published release references.

## Exit criteria

1. Candidate identity, checksums, attestations and signing verified, as for Beta 3.
2. CI and the release rehearsal green on the candidate.
3. Part 1 complete: every ledger entry has an evidence-based disposition; no open blocker or critical defect; B-061 dispositioned by the developer.
4. Part 2 complete: each of sections A to G closed as its own exit says, its findings filed in the tracker and dispositioned.
5. The Linux `.deb` installs, appears in the menu and dock with Reflux's name and icon, launches, upgrades and uninstalls cleanly, in containers and the VM and **on the developer's Ubuntu laptop**.
6. The upgrade from Beta 3 keeps users' data on Windows and Android (physical on at least the developer's own device for each), and on the emulator for Android TV.
7. The mandatory physical checks above done and recorded with their environment in [VERIFICATION.md](../../../verification/VERIFICATION.md).
8. Release notes, known issues and the website updated for the RC.
9. No unapproved change; every decision below recorded in DECISIONS.md.

The gate from RC to 1.0 stays [BETA.md](../../../release/BETA.md)'s exit and the [V1.0 criteria](../V1.0.md#criteria), as the developer then decides them.

## Release-gate questions

Five questions stay open. For each: what the repository's evidence shows, a recommendation where the evidence supports one, and what still needs the developer. **None of the recommendations is a decision.**

### B-061

**Evidence.** One crash in Skia's native code, found on 2026-11-20 as a crash log from the developer's packaged build after 11 h 43 min of running: on the AWT thread during a resize, with normal heap use ([tracker](../../../BETA-BUG-TRACKER.md#b-061)). Reading Skiko's source points to a removed Direct3D device whose Skia context is closed instead of abandoned; that mechanism is a hypothesis. Skiko 0.157.0 keeps the same teardown, so waiting for a newer Compose or Skiko is not shown to fix it. No recurrence was found (no `hs_err` file, no Windows Error Reporting entry for Reflux, checked to 2026-12-02), and the original crash log is gone. The packaged launcher sets no `-XX:ErrorFile`, so a recurrence's log would land in an unpredictable folder. The crash-log diagnostic was "not to be implemented now" on 2026-12-02, while Beta 3 was frozen, and kept as a candidate for a future authorised build. The [upstream report](B-061-UPSTREAM-REPORT-DRAFT.md) is drafted and unsent.

**Recommendation.** In Part 1, option B (the fixed crash-log location carried by the support report) as its own change, with option A (a known issue in the release notes). Option C (the upstream report) once the developer approves it as an external communication, after searching Skiko's and Compose Multiplatform's trackers again. Option D only if a captured recurrence or a measurement on the developer's PC justifies it. Not a V1.0 blocker on present evidence (one occurrence, not reproduced), subject to Part 1's disposition.

**The developer's.** The disposition ([options A to D](PART-1.md#b-061-disposition-options)); approval to build B; approval to file C.

### Supported Ubuntu versions

**Evidence.**
- **Ubuntu 26.04 LTS:** the developer's physical laptop (26.04.1, libmpv 0.41.0, validated 2026-11-26) and the QA VM (libmpv2 0.41.0); the integrated renderer is verified on libmpv 0.41 and 0.42 only ([LINUX-PLAYBACK-ACCEPTANCE.md](../../../verification/LINUX-PLAYBACK-ACCEPTANCE.md)).
- **Ubuntu 24.04 LTS:** clean containers (the tarball starts, its engine starts, a clip plays through the CLI) and WSL2 (libmpv2 0.37.0, tests only); CI builds there. **No desktop session on 24.04** has been walked, and libmpv 0.37 is unverified for the integrated renderer.
- **Ubuntu 22.04:** has `libmpv1`, not `libmpv2`, so a package depending on `libmpv2` cannot install there; the tarball's documented path stays.
- Nothing yet shows how a `.deb` behaves on any of them: none has been built. A package that builds is not a supported version.

**Recommendation.** Ubuntu 26.04 LTS and 24.04 LTS, amd64, both LTS releases with `libmpv2`. 26.04 is supported once the `.deb` passes section E's checks there (containers, VM, the laptop). 24.04 is supported only after a desktop session on it (a VM is enough for a VM-level claim, recorded as such) plays through the integrated renderer on its libmpv 0.37; until then it is listed as "installs; playback in a desktop session not yet verified", or left out. 22.04 is not supported by the `.deb`.

**The developer's.** The supported list, and whether 24.04 is held to a desktop check before it is named.

### `.rpm`

**Evidence.** The developer's RC 1 requirement is a proper installation **on Ubuntu** (DECISIONS.md, 2026-12-02). Fedora has container evidence only (the tarball starts and its engine starts); no physical or VM Fedora desktop exists. An `.rpm` would be a second package format to build, verify, attest, document and keep working with each release, and to qualify on a desktop. The tarball already serves other distributions, and V1.3 evaluates Flatpak for them.

**Recommendation.** No `.rpm` in RC 1; other distributions keep the tarball, and V1.3's Flatpak evaluation is where broader Linux packaging is decided. Reconsider only if users of RPM-based distributions report that the tarball does not serve them.

**The developer's.** Confirming "no `.rpm` in RC 1" (it stays optional until then).

### G-WIN

**Definition** (DECISIONS.md, 2026-11-13; [M11-DISTRIBUTION-PLAN.md](../../../history/milestones/M11-DISTRIBUTION-PLAN.md), section M11.5). Before broad 1.0 public distribution the developer decides between (a) trusted direct signing of Reflux's Windows executables and libraries, (b) Microsoft Store distribution (a Store-signed package), or (c) knowingly staying unsigned for 1.0, recorded with the reason. The eligibility check (entity, country, account) was due at M12's midpoint and the decision by M13's start, so that any work fits before the final candidate.

**What it gates.** V1.0 criterion 17 ("G-WIN (Windows signing and installer) decided and applied"); broad 1.0 distribution on Windows. Not the betas, which use unsigned builds by decision.

**State: not satisfied.** No eligibility check and no decision is recorded (the last record, VERIFICATION-ALPHA-TO-BETA-1, has it "Pending"). The facts gathered on 2026-11-13 (Azure Artifact Signing open to individual developers only in the US and Canada; no instant SmartScreen reputation from any certificate; Smart App Control's handling of unsigned and ECC-signed files) were to be rechecked when the gate opens; Microsoft Store requirements were never researched.

**Ambiguity, kept for the developer.** G-WIN originally decided "signing and installer" together, and an installer only if signing made it worth it. The Inno Setup installer has since shipped unsigned in Beta 3 by a separate decision (DECISIONS.md, 2026-12-02, "Beta 3 Phase 4"), and was accepted by the developer the same day. Whether the installer half of criterion 17 is therefore met, leaving only signing, has not been decided.

**Evidence the gate needs.** The eligibility facts rechecked; the decision recorded in DECISIONS.md; for (a) or (b), the signing or Store package built through the release chain and checked (signature verification, what SmartScreen and Smart App Control show on a clean Windows account); for (c), the reason and the download page's wording.

**Recommendation.** Run the eligibility check during RC 1, so the decision is not made at 1.0's gate under time pressure. Which option to take cannot be recommended from the repository: it depends on facts only the developer can establish.

**The developer's.** The eligibility check; the choice of (a), (b) or (c); whether the installer half of criterion 17 is met.

### Physical-hardware qualification

The evidence V1.0 requires, what exists and what is missing are in [V1.0.md](../V1.0.md#physical-hardware-evidence-at-the-gate). RC 1 adds only the mandatory checks in [Cross-platform acceptance](#cross-platform-acceptance). Emulator, VM and container results and automated UI tests are recorded separately and never count as physical qualification.

**The developer's.** At the 1.0 gate: whether criteria 7 and 12 stand as written (which needs a Google TV device, its remote and a PlayStation controller) or record those as accepted gaps.

## Open decisions

| Decision | Where |
| --- | --- |
| B-061's disposition (options A to D) | [Above](#b-061); [PART-1.md](PART-1.md#b-061-disposition-options) |
| The search keyboard's placement after the prototype comparison | [PART-2.md, section C](PART-2.md#c-search-keyboard) |
| Supported Ubuntu versions | [Above](#supported-ubuntu-versions) |
| `.rpm` in RC 1 | [Above](#rpm) |
| G-WIN | [Above](#g-win) |
| Physical-hardware criteria 7 and 12 at the 1.0 gate | [Above](#physical-hardware-qualification); [V1.0.md](../V1.0.md#physical-hardware-evidence-at-the-gate) |
| Exceptions to the fix-only freeze | As they arise |

## Related documents

[PART-1.md](PART-1.md) · [PART-2.md](PART-2.md) · [B-061-UPSTREAM-REPORT-DRAFT.md](B-061-UPSTREAM-REPORT-DRAFT.md) · [V1.0.md](../V1.0.md) · [BETA-BUG-TRACKER.md](../../../BETA-BUG-TRACKER.md) · [BETA.md](../../../release/BETA.md) · [RELEASE.md](../../../release/RELEASE.md) · [BETA-3-QUALIFICATION-DECISION.md](../../../history/beta-3/BETA-3-QUALIFICATION-DECISION.md)

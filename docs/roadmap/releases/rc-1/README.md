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

## What changed from the 2026-12-02 proposal

- **The feature freeze is narrowed.** The proposal froze features and excluded redesigns. Part 2 now reworks existing screens (settings, the player's menus, an episode browser in place of Previous/Next). Still excluded: capabilities planned for V1.1 and later (separate libraries, sorting and filtering, collections screens, Home customisation, new sources). Whether a fix-only freeze applies after Part 2, before the candidate is cut, is a **Decision** (below).
- **The Ubuntu `.deb`** stays in RC 1; it is now Part 2's section E. Its design and requirements moved there unchanged in substance.
- **B-061's disposition options** moved to Part 1, with the rest of the known defects.
- **Unchanged:** the release chain, the upgrade requirement, the cross-platform acceptance and the exit criteria below.

## Release-level work (both parts)

| Item | Why |
| --- | --- |
| Version `0.9.0-rc.1` through the existing release workflow | [VERSIONING.md](../../../release/VERSIONING.md); no new pipeline. Cut only when the developer asks |
| Upgrade 90033 → RC 1 keeps library, profiles, sources, downloads and watch state (Android and Windows; Linux from the tarball to the `.deb`) | V1.0 criterion 11 |
| Release notes, known issues, the website's download page for the new Linux format | V1.0 criterion 16; [WEBSITE.md](../../../release/WEBSITE.md) |
| G-WIN: sign Windows builds, use the Microsoft Store, or record why they stay unsigned (**Decision**) | V1.0 criterion 17; RC 1 is the point at which to decide it |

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

V1.0 criteria 7 and 12 (physical hardware on every target) remain 1.0's criteria. Whether 1.0 keeps them as written, or records the missing Google TV device as an accepted gap, is a **Decision** for the 1.0 gate, not for RC 1.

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

## Open decisions

| Decision | Where |
| --- | --- |
| Whether a fix-only freeze applies after Part 2 and before the candidate | This file |
| B-061's disposition (options A to D) | [PART-1.md](PART-1.md#b-061-disposition-options) |
| The search keyboard's placement after the prototype comparison | [PART-2.md, section C](PART-2.md#c-search-keyboard) |
| `.deb` details: supported Ubuntu versions, `.rpm` yes or no | [PART-2.md, section E](PART-2.md#e-linux-installer-ubuntu-deb) |
| G-WIN | Above |
| Physical-hardware criteria 7 and 12 at the 1.0 gate | Above; [V1.0.md](../V1.0.md) |

## Related documents

[PART-1.md](PART-1.md) · [PART-2.md](PART-2.md) · [B-061-UPSTREAM-REPORT-DRAFT.md](B-061-UPSTREAM-REPORT-DRAFT.md) · [V1.0.md](../V1.0.md) · [BETA-BUG-TRACKER.md](../../../BETA-BUG-TRACKER.md) · [BETA.md](../../../release/BETA.md) · [RELEASE.md](../../../release/RELEASE.md) · [BETA-3-QUALIFICATION-DECISION.md](../../../history/beta-3/BETA-3-QUALIFICATION-DECISION.md)

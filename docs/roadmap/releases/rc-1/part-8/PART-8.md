# RC 1, Part 8: Linux Distribution Compatibility & Installer Expansion

**Status: complete on 2026-12-11, PASS WITH DOCUMENTED LIMITATIONS (the delegated technical closeout) ([closeout](phase-9/PART-8-CLOSEOUT.md)). Each package was desktop-tested in a disposable VM (Ubuntu 26.04 `.deb`, Fedora 45 RPM, Arch package); B-171 (a keyring sign-in loses its token at restart) and B-172 were open at this closeout, and were fixed afterwards in [Part 8.10](phase-10/CLOSEOUT.md); the Flatpak is not delivered (Flathub's AI policy). As first recorded: Phase 8.0 (baseline and the support matrix) complete on 2026-12-11, research and planning only ([results](phase-0/PHASE-0-RESULTS.md)). Phases 8.1 to 8.9 carried out on 2026-12-11 under the developer's brief for continuous execution: PASS WITH DOCUMENTED LIMITATIONS ([closeout](phase-9/PART-8-CLOSEOUT.md)). An RPM and an Arch package are built from the Linux archive and lifecycle-tested in containers. The Flatpak and every desktop-session check are blocked on the developer's decisions, and nothing is published; the commits are pushed (`e924366`, rehearsal run 48749754276 passed).** Added by the developer's decision of 2026-12-11 ([DECISIONS.md](../../../../decisions/DECISIONS.md#2026-12-11--rc-1-part-7-closed-release-postponed-parts-8-and-9-added)), after [Part 7](../part-7/PART-7-CLOSEOUT.md) closed. The plan below is kept as it was written; what was built and tested is in the phase records. The phase breakdown is a proposal made after reading the repository; the developer started Phase 8.0 with its brief of 2026-12-11, and the exact set of supported distributions is decided from qualification evidence, not here.

## Documents

| Document | What it holds |
| --- | --- |
| This file | **The authoritative plan**: scope, phases, rules, exit criteria, open decisions |
| [phase-0/PHASE-0-RESULTS.md](phase-0/PHASE-0-RESULTS.md) | Phase 8.0's record: what was established, what is unknown, the **decision register**, the build and CI strategy, Phase 8.1's starting point |
| [phase-0/PHASE-0-BASELINE.md](phase-0/PHASE-0-BASELINE.md) | The Linux build, packaging and release chain as they are, with source paths |
| [phase-0/PHASE-0-DEPENDENCY-MATRIX.md](phase-0/PHASE-0-DEPENDENCY-MATRIX.md) | Runtime and native dependencies, libmpv loading and ABI, hardware acceleration |
| [phase-0/PHASE-0-DISTRIBUTION-RESEARCH.md](phase-0/PHASE-0-DISTRIBUTION-RESEARCH.md) | Debian, RPM, Arch, Flatpak and Atomic, portable formats: upstream requirements with sources and dates |
| [phase-0/PHASE-0-SUPPORT-MATRIX.md](phase-0/PHASE-0-SUPPORT-MATRIX.md) | The **proposed** support matrix (not approved) |
| [phase-0/PHASE-0-ARCHITECTURE-DECISION.md](phase-0/PHASE-0-ARCHITECTURE-DECISION.md) | Packaging architecture options and the recommendation (not approved) |
| [phase-0/PHASE-0-QUALIFICATION-PLAN.md](phase-0/PHASE-0-QUALIFICATION-PLAN.md) | What "supported" requires: five layers, evidence kinds |
| [phase-0/PHASE-0-RISK-REGISTER.md](phase-0/PHASE-0-RISK-REGISTER.md) | Part 8's risks, carried by later phases |
| [phase-1/PHASE-1-RESULTS.md](phase-1/PHASE-1-RESULTS.md), [PHASE-1-ARCHITECTURE.md](phase-1/PHASE-1-ARCHITECTURE.md) | Phase 8.1: the packaging architecture; **the 19 decisions reconciled**; the decisions still the developer's |
| [phase-2/PHASE-2-RESULTS.md](phase-2/PHASE-2-RESULTS.md) | Phase 8.2: the Debian family |
| [phase-3/PHASE-3-RESULTS.md](phase-3/PHASE-3-RESULTS.md) | Phase 8.3: the RPM (Fedora; EL 10), and codecs |
| [phase-4/PHASE-4-RESULTS.md](phase-4/PHASE-4-RESULTS.md) | Phase 8.4: the Arch package, B-170, the AUR procedure |
| [phase-5/PHASE-5-RESULTS.md](phase-5/PHASE-5-RESULTS.md) | Phase 8.5: Flatpak and immutable systems (blocked; the specification) |
| [phase-6/PHASE-6-RESULTS.md](phase-6/PHASE-6-RESULTS.md) | Phase 8.6: the archive revalidated; AppImage |
| [phase-7/PHASE-7-RESULTS.md](phase-7/PHASE-7-RESULTS.md) | Phase 8.7: the evidence by layer; what is blocked and what unblocks it |
| [phase-8/PHASE-8-RESULTS.md](phase-8/PHASE-8-RESULTS.md) | Phase 8.8: the release workflow and `release.py` |
| [phase-9/PART-8-CLOSEOUT.md](phase-9/PART-8-CLOSEOUT.md) | **The closeout**: per-format status, the support matrix, decisions, risks, exit criteria |
| [LINUX-PACKAGES.md](../../../../release/LINUX-PACKAGES.md) | Every Linux format: installing, needs, codecs, building, qualifying |

## Objective

Reflux's Linux installation and update support extends beyond Debian-based distributions, with a coherent packaging and support strategy, each claim backed by a test in a named environment. Today there is a Debian package for Ubuntu 26.04 and a portable archive; nothing else.

## Where Part 8 starts

| Fact | Source |
| --- | --- |
| The `.deb` exists: Ubuntu 26.04 target, built by `:desktop:app:packageLinuxDeb` (jpackage on the Linux archive's image, under `fakeroot`), `Depends` on the 24.04-built `t64` library names and `libmpv2`, installs to `/opt/reflux`, menu entry and icons by maintainer scripts | [RELEASE.md, "The Ubuntu package"](../../../../release/RELEASE.md#the-ubuntu-package) |
| Its dependency names make it install on 24.04 but refuse Debian 12 and Ubuntu 22.04 (no `t64` names) | RELEASE.md |
| Its `dpkg` lifecycle on a candidate was never run | [Part 7.1](../part-7/PHASE-1-RESULTS.md#2-the-deb-lifecycle-blocked) |
| The Linux archive needs the distribution's own libmpv (`libmpv2`, `libmpv1`, `mpv-libs`, `mpv` on Arch, `libmpv2` on openSUSE); GPL-enabled mpv may be bundled by decision but is not built | RELEASE.md, DECISIONS.md 2026-11-19 |
| Clean-container checks of the archive on Ubuntu 22.04 and 24.04, Debian 12, Fedora 41 and Arch exist | VERIFICATION.md, Part 5 |
| Reflux ran in the CachyOS VM (KDE Plasma and GNOME, Part 5) | [Part 5 Phase 1](../part-5/PHASE-1-RESULTS.md) |
| No RPM, PKGBUILD, Flatpak or AppImage exists | the repository |
| Earlier decisions that Part 8 moves: no `.rpm` in any release; Flatpak, AppImage, Snap and an apt repository left to V1.3's evaluation | DECISIONS.md 2026-12-04; [RC 1 plan](../README.md#rpm); [V1.3](../../V1.3.md) |

## Scope: distribution families

Targets are what to **investigate and qualify**; none is promised. A family is supported only when a package for it passes the tests in its phase on a named environment. Derivatives are never assumed to work because their base does.

| Family | Targets | Direction |
| --- | --- | --- |
| **A. Debian-based** | Debian, Ubuntu, Linux Mint, Pop!_OS, other derivatives | Keep and qualify the existing `.deb`; run its lifecycle; state the supported dependency versions and where its compatibility ends (Debian 12 and Ubuntu 22.04 refuse it today); test each derivative named, or leave it out |
| **B. Fedora and RPM-based** | Fedora Workstation, Fedora KDE, RHEL, Rocky Linux, AlmaLinux; openSUSE separately | RPM packaging. Investigate dependency availability (where libmpv comes from on each, a third-party repository such as RPM Fusion, EPEL or Packman, or bundled, is to be established and is a policy question), system libraries, desktop integration, SELinux, install, update, removal. One RPM is not assumed to serve every RPM distribution |
| **C. Arch-based** | Arch Linux, CachyOS, EndeavourOS, Manjaro | PKGBUILD and a reproducible `.pkg.tar.zst`; dependencies and version constraints on a rolling release; install, upgrade, downgrade, removal; an AUR strategy if appropriate. Arch passing does not prove Manjaro (it lags Arch) |
| **D. Immutable and atomic** | Bazzite, Fedora Silverblue, Fedora Kinoite, other Fedora Atomic variants | Flatpak as the primary route: sandboxing, filesystem and media access, hardware acceleration, libmpv and codecs, Secret Service, desktop integration, updates and rollback. No conventional system package forced onto an immutable system |
| **E. Others** | Any other distribution | Evaluate AppImage and the portable archive; a support matrix based on feasibility and testing, not every distribution |

## Workstreams

1. Packaging architecture and one common dependency strategy.
2. RPM implementation.
3. Arch packaging.
4. Flatpak feasibility and implementation.
5. Portable distribution evaluation (archive, AppImage).
6. Desktop integration and application lifecycle.
7. Hardware acceleration and media playback compatibility.
8. Secret Service, KDE Wallet and credential handling.
9. SELinux and distribution-specific security.
10. Install, upgrade, downgrade, removal and purge tests.
11. Automated distribution testing.
12. Physical or VM qualification across representative distributions.
13. Installer documentation and the support matrix.
14. Part 8's closeout and acceptance.

## Proposed phases

| Phase | Purpose | Main output |
| --- | --- | --- |
| **8.0 Baseline and the support matrix** (complete 2026-12-11, [results](phase-0/PHASE-0-RESULTS.md)) | Inventory what exists; decide the candidate distributions and versions to target and the environments to test them in (VMs on the Windows workstation, containers, a physical machine where one exists); settle whether `rc-1` keeps its `1.0.0-rc.1` version while packaging work proceeds; the approval of this plan; list the open decisions below | A baseline record and the approved matrix proposal |
| **8.1 Packaging architecture and common strategy** (2026-12-11, [record](phase-1/PHASE-1-RESULTS.md)) | One source of truth for dependencies, file layout, versions per format (Debian `~`, RPM, Arch `pkgver` cannot hold `-` or `~` the same way), desktop entry and icons, how `libmpv` is obtained per family; how new formats join `release.py`'s manifest, `SHA256SUMS`, attestations and the release workflow without breaking the existing chain | A design document; the release-chain changes it needs, each proposed and approved before they are made |
| **8.2 Debian family** (2026-12-11, [record](phase-2/PHASE-2-RESULTS.md)) | The `.deb`'s lifecycle on a clean 26.04 and its upgrade; the dependency boundary; the derivatives named in the matrix | Lifecycle PASS or BLOCKED with reasons; per-derivative results |
| **8.3 RPM** (2026-12-11, [record](phase-3/PHASE-3-RESULTS.md)) | Package Fedora first; then the RHEL clones and openSUSE only if evidence supports them; libmpv policy; SELinux; install, update, remove | An RPM per qualified family, with tests |
| **8.4 Arch** (2026-12-11, [record](phase-4/PHASE-4-RESULTS.md)) | PKGBUILD; reproducible package; Arch, CachyOS, EndeavourOS, Manjaro each tested or excluded; AUR decision | A package and tests |
| **8.5 Flatpak and immutable systems** (2026-12-11, [record](phase-5/PHASE-5-RESULTS.md)) | Manifest and runtime choice, permissions, GPU and codec access, credentials, Bazzite and Silverblue/Kinoite tests; what a Flatpak cannot do | A Flatpak or a recorded decision that it is not feasible, with evidence |
| **8.6 Portable and others** (2026-12-11, [record](phase-6/PHASE-6-RESULTS.md)) | AppImage evaluation; the archive's role; the matrix's "other" row | A decision per format |
| **8.7 Cross-cutting qualification** (2026-12-11, [record](phase-7/PHASE-7-RESULTS.md)) | Hardware acceleration and playback on each supported environment, Secret Service and KWallet, SELinux, desktop integration and lifecycle (single process, menu and dock entry, close) across the matrix | Per-environment results |
| **8.8 Automation** (2026-12-11, [record](phase-8/PHASE-8-RESULTS.md)) | Install, upgrade and removal tests that run in CI (containers) and, for what containers cannot show, scripted VM runs; documentation checks | Tests in the repository; CI evidence |
| **8.9 Documentation, support matrix and closeout** (2026-12-11, [record](phase-9/PART-8-CLOSEOUT.md)) | Installer documentation and website install guides drafted (not deployed); the support matrix with one status per distribution and the evidence kind; Part 8's report and acceptance | The closeout and the matrix, handed to Part 9 |

Phases may overlap where their work is independent (8.3, 8.4 and 8.5 share only 8.1's design); each ends in a record of what ran, in which environment, with the result words below.

## Rules

1. **Nothing is published in Part 8.** Its builds are qualification builds. No tag, GitHub release or draft, store upload, production deployment, merge to `main` or announcement; packages for a public repository (an AUR entry, a Flathub submission, a Copr or PPA) are external publications and need the developer's approval each.
2. **The application stays frozen.** The fix-only freeze ([RC 1 plan](../README.md#scope-lifecycle-and-the-fix-only-freeze)) holds for application behaviour. This decision approves **packaging, installer, build-chain and installer-documentation work** as Part 8's scope, and a fix to the application only where a distribution exposes a defect (with its tracker entry, tests and the developer's approval).
3. **The release chain is not changed casually.** `release.yml`, `release.py` and the manifest are release infrastructure: a change is proposed, tested in the rehearsal and approved ([RELEASE-TRIGGER-MAP.md](../part-7/RELEASE-TRIGGER-MAP.md) is the map of what each can do). Any new workflow must not be able to publish.
4. **Evidence kinds stay apart:** automated, container, VM, physical. A container never stands for a desktop; a VM never stands for a physical GPU, display path or sound card ([CLAUDE.md](../../../../../CLAUDE.md#testing-environment)).
5. **No claim without a test.** A distribution is "supported", "best effort" or "not supported" by the matrix, and only evidence moves it up.
6. **No privileged shortcuts.** Package lifecycle tests need root in a disposable machine the developer provides or approves; no password is guessed, no `sudoers` rule is made without approval, no VM's authentication is weakened.
7. Every issue found takes the next free tracker ID (B-170 at this writing) with its entry kept as the work happens.
8. Status words: PASS, FAIL, BLOCKED, NOT RUN, IN PROGRESS, NOT APPLICABLE, ACCEPTED LIMITATION.

## Dependencies

- A disposable Linux machine per family with root: the QA VMs (`Reflux-QA-Ubuntu-26.04`, `Reflux-QA-CachyOS`; others to be created, which needs the developer's approval and disk space, 77 GB were free on 2026-12-11) or machines the developer provides.
- The developer's decisions below.
- libmpv's availability and licensing per family (mpv's X11 support is GPL-only; the GPL situation of the bundled and distribution libmpv is [DECISIONS.md, 2026-11-19](../../../../decisions/DECISIONS.md)).

## Open decisions for the developer

| Decision | Needed by |
| --- | --- |
| The target distributions and versions in the matrix | Phase 8.0 |
| For RPM: whether libmpv may come from third-party repositories (RPM Fusion, EPEL, Packman) or must be bundled | Phase 8.1 |
| Whether `rc-1` keeps `reflux.version=1.0.0-rc.1` during Part 8, or returns to `0.9.0-beta.3` or another value ([versioning](../part-9/PART-9.md#versioning)) | Phase 8.0 |
| Whether Flatpak is distributed through Flathub or a repository of Reflux's own | Phase 8.5 |
| AUR, Copr, PPA, apt or dnf repositories: any at all, and who maintains them | Phases 8.3 to 8.5 |
| How `sudo` is provided in disposable machines | Phase 8.0 |
| Overlap with [V1.3](../../V1.3.md)'s Flatpak and installer evaluation: what moves from V1.3 into Part 8 | Phase 8.0 |

## Exit criteria

1. Each family has a recorded outcome: a qualified package, or a stated reason it is excluded.
2. Each package in the matrix installs, upgrades, downgrades where the format allows it, removes and (where meaningful) purges, with its user data left alone, on a named environment, with evidence.
3. Playback, desktop integration and credentials are checked on each supported environment, or the limit is recorded.
4. The support matrix names every distribution as supported, best effort or not supported, each with its evidence kind.
5. New packages are built by a defined, reproducible process that joins the release chain without being able to publish, as far as the developer approved.
6. Installer documentation is drafted for each supported format.
7. Tracker, roadmap, VERIFICATION.md and DECISIONS.md agree; no limitation is hidden.
8. The developer accepts Part 8's closeout in writing. Part 9 starts then, not before.

## Related

[Part 7 closeout](../part-7/PART-7-CLOSEOUT.md) · [Part 9](../part-9/PART-9.md) · [RELEASE.md, Linux](../../../../release/RELEASE.md#desktop-artifacts) · [Part 5, Phase 1](../part-5/PHASE-1-LINUX.md) · [Part 6 report](../part-6/PART-6-QUALIFICATION-REPORT.md) · [V1.3](../../V1.3.md)

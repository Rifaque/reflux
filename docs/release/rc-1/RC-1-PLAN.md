# RC 1 plan (`0.9.0-rc.1`): planning checkpoint

**Status: a proposal.** Written 2026-12-02, after Beta 3 was qualified for beta distribution ([BETA-3-QUALIFICATION-DECISION.md](../beta-3-execution/BETA-3-QUALIFICATION-DECISION.md)).
- **Nothing here is implemented, built or scheduled.** RC 1's implementation begins only when the developer decides it.
- Items marked **Decision** are the developer's.
- Where this plan and an existing decision differ, the decision holds until the developer changes it (DECISIONS.md).

## 1. Objectives

1. **Freeze features** and turn Beta 3 into a candidate for 1.0: blocker and critical fixes only, plus the work listed as mandatory below.
2. **A proper Linux installation on Ubuntu** (the developer's stated requirement): install, menu, dock and uninstall, without extracting an archive by hand.
3. **Close the 1.0 gaps that are within reach:**
   - the upgrade from Beta 3 keeps users' data;
   - clean installs;
   - the developer's own physical checks on the devices the developer has;
   - G-WIN and the Linux format decided (V1.0 criterion 17).
4. **Keep the release chain exactly as it is:** one version, the candidate and promotion runs, checksums, attestations, Play and Amazon through their tracks.

## 2. Proposed scope

**Mandatory (proposed):**

| Item | Why |
| --- | --- |
| Linux native package for Ubuntu (section 3) | The developer's requirement; V1.0 criterion 15 |
| Version `0.9.0-rc.1` through the existing release workflow | VERSIONING.md; no new pipeline |
| Fixes for any blocker or critical report found before or during RC 1 | BETA.md triage |
| B-061: a disposition chosen (section 5) | The one High open item |
| Upgrade 90033 → RC 1 keeps library, profiles, sources, downloads, watch state (Android and Windows; Linux from the tarball to the package) | V1.0 criterion 11 |
| Release notes, known issues, website download page for the new Linux format | V1.0 criterion 16; WEBSITE.md |

**Optional (each only if the developer adds it):**
- an `.rpm` beside the `.deb`;
- Flatpak (section 3);
- the B-061 diagnostic `-XX:ErrorFile` in the data folder, carried by the support report: small, and it makes a recurrence visible; the developer deferred it on 2026-12-02;
- Windows code signing (G-WIN);
- the 19 personal issues the developer chooses to accept on evidence along the way.

**Not in RC 1 by default:**
- open feature requests: F-003, F-005, B-027, B-038, B-040 (V1.1);
- normal and low bugs that are not reproduced, environmental or test-only: B-006, B-015, B-022, B-026, B-081, B-094, B-096, B-101, B-107, B-121, B-122.

Any of them can be added by the developer.

## 3. Linux packaging and installation

**What exists (read from the build, 2026-12-02):**
- `desktop/app/build.gradle.kts`: Compose Multiplatform 1.12.1's `nativeDistributions` builds a jpackage application image with its own Eclipse Temurin 21 runtime.
  - `linux { packageName = "reflux"; iconFile = reflux.png }`.
  - No installer format is enabled. `packageDesktopArchive` tars the image into `reflux-<version>-linux-x64.tar.gz`.
- The release workflow's "Linux archive" job builds it on `ubuntu-24.04`, writes `SHA256SUMS`, and attests it (rehearsal); in a release it goes to the `release` job's provenance.
- **libmpv is not bundled:** Reflux loads the distribution's `libmpv2` through JNA, and says on Play what to install when it is missing (`LinuxPlaybackSetup`).
- **Identity:**
  - the X11 window class `reflux` (`LinuxWindowClass.kt`, opened by `--add-opens java.desktop/sun.awt.X11`);
  - a desktop entry `reflux.desktop` with `StartupWMClass=reflux`, which docks need to match the window to its icon (B2-011, CACHY-001).
- **Self-registration:** a packaged Reflux writes `~/.local/share/applications/reflux.desktop` at every start (`LinuxDesktopEntry.kt`). The tarball also ships `bin/install-desktop-entry`.
- **Earlier decisions:**
  - DECISIONS.md, M11 scope: "Linux stays the x64 tarball… Distribution packages are V1.x unless the beta shows the tarball cannot serve its users".
  - ROADMAP.md: Flatpak is "the leading candidate" under V1.x.
  - The developer's requirement now moves a native installation into RC 1. **Decision:** record that change in DECISIONS.md when RC 1 is authorised.

**Options:**

| Format | Fit with the build | Install, menu, dock, uninstall | libmpv | Updates | Effort, risk |
| --- | --- | --- | --- | --- | --- |
| **`.deb` from jpackage** (`TargetFormat.Deb`, built on the existing `ubuntu-24.04` job) | Native to Compose's Gradle plugin; same runtime and image as the tarball | `apt install ./reflux_….deb` or double-click in App Center; installs under `/opt/reflux`; jpackage registers a menu entry and icon; `apt remove` removes it | A package dependency on `libmpv2` (apt installs it). jpackage only derives dependencies from the bundled runtime, so `libmpv2` must be added through a custom `control` template in jpackage's resource directory, **to be confirmed in RC 1** | None automatic (no apt repository); the website offers the new file | **Low to medium.** Recommended |
| Flatpak | A new build (flatpak-builder, offline Gradle sources or a prebuilt image) | Good: menus and docks through the exported desktop file; clean removal | Bundled (an mpv module or the FFmpeg extension), so a GPL build and the excluded decoders need a licence review (RELEASE.md) | Flathub or a self-hosted repository | **High**: sandbox access to media folders, SMB, Secret Service; a second pipeline. V1.x, as the roadmap says |
| AppImage | Easy to produce from the image | **No real installation**: no menu or uninstall without extra tools | Bundled | Self-update tools | Does not meet the requirement |
| Snap | A new pipeline and store | Good | Bundled | Snap Store | Confinement and store work; no advantage over `.deb` for Ubuntu |
| `.rpm` from jpackage | As `.deb` | As `.deb` on Fedora | `mpv-libs` | None | Low once `.deb` works; optional |

**Recommendation:** a `.deb` for Ubuntu built by jpackage in the existing Linux job, beside the tarball, which stays.

**Requirements for it:**
1. **Identity:**
   - the package `reflux`, version from `reflux.linuxVersion` (Debian syntax: `0.9.0~rc.1`, so that 1.0.0 sorts above it);
   - maintainer `RSX Develops`, section `video`, the GPL-3.0-or-later licence, the description.
2. **Desktop entry:**
   - jpackage's generated entry lacks `StartupWMClass`, so it is replaced through the resource directory with the same contents as `install-desktop-entry` writes: `Name=Reflux`, `StartupWMClass=reflux`, categories, keywords, `Exec=/opt/reflux/bin/Reflux`;
   - the icon at hicolor sizes, so the dock and App Center show Reflux's icon, not a generic one.
3. **No duplicate per-user entry:**
   - `LinuxDesktopEntry` must not write `~/.local/share/applications/reflux.desktop` when Reflux runs from the package. That entry would shadow the system one and survive `apt remove` as a broken launcher;
   - the smallest change: skip self-registration when the launcher is not in a user-writable folder, or when a package marker is present. **Product code, an RC 1 change.**
4. **libmpv:** `Depends: libmpv2`. **Decision:** the supported Ubuntu versions: 24.04 and later; 22.04 has no `libmpv2`, and the tarball's documented libmpv 1.109 path remains there.
5. **Clean install and uninstall:**
   - nothing written outside `/opt/reflux`, `/usr/share/applications`, the icon theme and the package database;
   - `apt remove` leaves only the user's data folder (as the Windows uninstaller does), and `purge` leaves it too, since the data is the user's;
   - menu caches refreshed by the maintainer scripts jpackage generates.
6. **Upgrade:** `apt install` of a newer `.deb` replaces the old one in place and keeps the data folder.
7. **Release chain:**
   - the `.deb` is a new release asset: `SHA256SUMS`, `manifest.json`, the provenance and `release.py verify` learn it;
   - the website's download page offers it for Ubuntu, with the tarball for other distributions;
   - the file is unsigned, its integrity coming from the checksum and attestation, as the tarball's does;
   - **changes to `release.yml` and `release.py` are workflow and release configuration: each needs the developer's approval.**
8. **Verification:**
   - containers: Ubuntu 24.04 and 26.04, Debian 12 (install, start, remove, purge, upgrade over the previous `.deb`);
   - the Ubuntu VM (menu, dock icon and name, launch, uninstall);
   - **the developer's Ubuntu laptop** (the physical check the tarball never had).

**Decision points for the developer:** `.deb` as RC 1's Linux format; the supported Ubuntu versions; `.rpm` yes or no; Flatpak kept for V1.x.

## 4. Remaining known defects

From [the tracker](../../BETA-BUG-TRACKER.md) and [the decision document](../beta-3-execution/BETA-3-QUALIFICATION-DECISION.md), section 5:
- **No blocker or critical.**
- **High:** B-061.
- **Normal:** B-006, B-088 (blocked), B-094, B-101, B-108.
- **Low:** B-022, B-107, B-121, B-122.
- **Not reproduced:** B-015, B-026, B-081, B-096.
- **Deferred:** B-056, F-003.
- **The 19 personal issues** keep their states; the developer accepts, rejects or defers each.

**Proposed for RC 1:**
- B-061's disposition (section 5);
- B-108, if the developer's Ubuntu laptop shows it on real sound hardware.

Everything else stays tracked and is not RC 1 scope unless a report raises it to critical.

## 5. B-061 disposition options

The mechanism read from Skiko's source is a hypothesis: a removed Direct3D device, whose Skia context is closed instead of abandoned.

| Option | What | Cost | Effect |
| --- | --- | --- | --- |
| A. Accept and document | A known issue in the release notes | None | The crash may recur, rarely, with no fixed crash-log location |
| B. Diagnostic only | `-XX:ErrorFile=<data folder>\crash\hs_err_pid%p.log`, carried by the support report | One packaging line and the support report; a build | A recurrence becomes evidence. Combines with A or D |
| C. Upstream report | File [the draft](../beta-3-execution/B-061-UPSTREAM-REPORT-DRAFT.md) with JetBrains | The developer's approval (an external communication) | A fix lands only in a future Skiko; 0.157.0 has the same teardown |
| D. Avoid Direct3D on Windows | `skiko.renderApi=OPENGL` (or software) for the packaged app | A build; a performance and video measurement on the developer's PC and at 150–200 % | Removes the path; may cost smoothness or change video behaviour |

**Proposal:** B and C for RC 1, A in the release notes. D only if B captures a recurrence or the measurement shows no cost. **Decision.**

## 6. Cross-platform acceptance (proposed for RC 1)

Proportionate to a project whose primary user is its developer. Mandatory means "for RC 1's promotion", not "for every device that exists".

| Platform | Mandatory | Optional |
| --- | --- | --- |
| Windows 11 | The developer's use of the RC installer: install over Beta 3, upgrade keeps data, uninstall; CI | Windows 10; 150–200 % |
| Linux (Ubuntu) | The `.deb` on containers and the VM (section 3) **and on the developer's Ubuntu laptop** | Other distributions; the tarball on the laptop |
| Android phone / tablet | The RC from Play over Beta 3 on the developer's own phone or tablet, whichever is at hand | Both devices |
| Fire TV | Install from Amazon's Live App Test on the developer's stick | Outside testers |
| Google TV | Emulator (no device exists; recorded as a gap) | A device if one becomes available |
| Controller | The developer's controller on Windows or Fire TV (B2-009 checklist) | — |

V1.0 criteria 7 and 12 (physical hardware on every target) remain **1.0's criteria**. Whether 1.0 keeps them as written, or records the missing Google TV device as an accepted gap, is a **Decision** for the 1.0 gate, not for RC 1.

## 7. Regression testing

- **Hosted CI on every commit:** both Check jobs, Android, 8 UI shards and "every one once", desktop window tests, website, release tools, secret scan, workflow lint. Green on the candidate.
- **Release rehearsal on every push.** Candidate and promotion runs as for Beta 3, with no rebuild at promotion.
- **Upgrade regression** 90033 → RC 1:
  - the emulator procedure of the Beta 3 register (sections 7 and 7A), with a disposable loopback server only;
  - plus the physical checks in section 6.
- **Linux package:** install, start, remove, purge and upgrade in containers (a scripted check like the tarball's).
- Known intermittents re-run and recorded, never weakened (CLAUDE.md).

## 8. Release integrity and signing

**Unchanged:**
- one version (`gradle.properties`);
- the candidate run, then promotion without rebuild;
- `SHA256SUMS`, `manifest.json`, SLSA provenance and attestations;
- the Android upload key and Play App Signing;
- the annotated tag on the candidate commit.

**New:** the `.deb` joins the manifest and attestations (section 3, item 7).

**G-WIN (Decision, V1.0 criterion 17):** sign Windows builds, use the Microsoft Store, or record why they stay unsigned. RC 1 is the point at which to decide it.

Signing material and secrets are the developer's; none is created or changed without approval.

## 9. Documentation and website

- **CHANGELOG and release notes:** known issues, including B-061's state.
- **BETA-NOTES or RC notes:** what to test.
- **WEBSITE.md and the download page:**
  - the `.deb` for Ubuntu, with `sudo apt install ./reflux_<version>_amd64.deb`;
  - the tarball for other distributions;
  - the Windows installer.
- **RELEASE.md:** the Linux formats and their verification.
- **README's install section.**
- **ROADMAP.md's status table.**
- The store listings' "What's new" through `release.py notes`.

## 10. Milestones and dependencies

| Step | Depends on | Owner of the step |
| --- | --- | --- |
| R0. RC 1 authorised; the decisions in sections 3, 5, 6 and 8 taken | — | The developer |
| R1. Linux `.deb` (build, desktop entry, self-registration change, verification in containers and the VM) | R0; workflow and `release.py` changes approved | Agent, then the developer's review |
| R2. B-061's chosen option(s) | R0 | Agent; filing upstream is the developer's |
| R3. Documentation and website for RC 1 | R1 | Agent |
| R4. Version `0.9.0-rc.1`, candidate run, CI green | R1–R3; the developer's approval of the version and the candidate | Agent, with approval |
| R5. Physical acceptance (section 6) on the candidate | R4; the developer's devices and time | The developer, with checklists |
| R6. Promotion, tag, GitHub pre-release, Play and Amazon tracks | R5; the developer's release word | The developer's word; agent executes |

## 11. Exclusions

- New features, redesigns and V1.1 work (B-027, B-038, B-040).
- Flatpak, AppImage, Snap and an apt repository (V1.x unless the developer moves one in).
- Production access on Play, Open testing, and production releases. Those belong to 1.0, by the developer's decision.
- Tester recruitment or communication, unless the developer starts it.
- Any change to Beta 3's tag, release or artifacts.
- History rewriting of published release references.

## 12. RC 1 exit criteria (proposed)

1. Candidate identity, checksums, attestations and signing verified, as for Beta 3.
2. CI and the release rehearsal green on the candidate.
3. No open blocker or critical defect; B-061 dispositioned by the developer.
4. The Linux `.deb` installs, appears in the menu and dock with Reflux's name and icon, launches, upgrades and uninstalls cleanly:
   - in containers and the VM;
   - **on the developer's Ubuntu laptop**.
5. The upgrade from Beta 3 keeps users' data on Windows and Android (physical on at least the developer's own device for each), and on the emulator for Android TV.
6. Section 6's mandatory physical checks done and recorded with their environment.
7. Release notes, known issues and the website updated for the RC.
8. No unapproved change. Every decision in sections 3, 5, 6 and 8 recorded in DECISIONS.md.

The gate from RC to 1.0 stays BETA.md's exit and the V1.0 criteria, as the developer then decides them.

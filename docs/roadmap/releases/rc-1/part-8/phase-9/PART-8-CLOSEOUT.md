# RC 1 Part 8: closeout

**Final verdict (2026-12-11): PASS WITH DOCUMENTED LIMITATIONS.** This is the delegated technical closeout under decision G ([DECISIONS.md](../../../../../decisions/DECISIONS.md#2026-12-11--rc-1-part-8-completed-under-delegated-decisions-a-to-g)). It closes Part 8's engineering work. It does not approve a release, any publication, or Part 9.

- **Packages:** an RPM (Fedora 44 and 45, Rocky and AlmaLinux 10 with EPEL) and an Arch package (Arch, CachyOS, Manjaro), both made from the existing Linux archive. They were lifecycle-tested in containers and joined the release workflow, which can build, attest and verify them but not publish them.
- **The `.deb`** recommends `secret-tool` and passed its lifecycle in Ubuntu 24.04, Ubuntu 26.04 and Debian 13 containers. **The archive** was revalidated on six distributions.
- **Desktop qualification, in three disposable VMs** (never physical): the `.deb` on Ubuntu 26.04, the RPM on Fedora 45 (SELinux enforcing), the Arch package on Arch, each in GNOME on Wayland. Install, menu launch, the folder chooser, local playback through the integrated renderer, upgrade, downgrade and removal passed on all three.
- **Defects found:** four.
  - B-170: Arch packaging, fixed.
  - B-171: a keyring sign-in loses its token at restart. Open, **a candidate Linux release blocker**.
  - B-172: the first sign-in fails without a keyring. Open.
  - B-173: the package guide's note on moving from the archive, fixed.
  - B-171 and B-172 are application defects, outside Part 8's packaging scope, so they were recorded and not fixed.
- **Not delivered:** Flatpak, a documented limitation. Flathub's policy forbids AI-assisted manifests and submissions; the legitimate route is in Phase 8.5. Also not delivered: AppImage (deferred) and any physical run.
- **Nothing was published, tagged or merged.** Every commit went to `origin/rc-1` by fast-forward.

*As first recorded (2026-12-11, before the delegation):* PASS WITH DOCUMENTED LIMITATIONS, awaiting the developer's acceptance. Flatpak and every desktop-session check were BLOCKED, on decisions C and D.

## 1. Phases

| Phase | Verdict | Record |
| --- | --- | --- |
| 8.0 Baseline and support matrix | PASS (research only), 2026-12-11 | [PHASE-0-RESULTS.md](../phase-0/PHASE-0-RESULTS.md) |
| 8.1 Packaging architecture, the 19 decisions | PASS WITH LIMITATIONS | [PHASE-1-RESULTS.md](../phase-1/PHASE-1-RESULTS.md), [PHASE-1-ARCHITECTURE.md](../phase-1/PHASE-1-ARCHITECTURE.md) |
| 8.2 Debian family | PASS WITH LIMITATIONS | [PHASE-2-RESULTS.md](../phase-2/PHASE-2-RESULTS.md) |
| 8.3 RPM (Fedora; EL 10 separately) | PASS WITH LIMITATIONS | [PHASE-3-RESULTS.md](../phase-3/PHASE-3-RESULTS.md) |
| 8.4 Arch | PASS WITH LIMITATIONS (B-170 fixed) | [PHASE-4-RESULTS.md](../phase-4/PHASE-4-RESULTS.md) |
| 8.5 Flatpak and immutable systems | **NOT DELIVERED**, a documented limitation: Flathub's AI policy re-read and confirmed; specification and legitimate route recorded (first recorded BLOCKED) | [PHASE-5-RESULTS.md](../phase-5/PHASE-5-RESULTS.md) |
| 8.6 Portable formats | PASS (archive); AppImage not built | [PHASE-6-RESULTS.md](../phase-6/PHASE-6-RESULTS.md) |
| 8.7 Cross-cutting qualification | **PASS WITH DOCUMENTED LIMITATIONS**: containers PASS; desktop layer run in three disposable VMs (B-171, B-172 found); physical not run (first recorded with the desktop layer BLOCKED) | [PHASE-7-RESULTS.md](../phase-7/PHASE-7-RESULTS.md) |
| 8.8 Automation | PASS WITH LIMITATIONS (rehearsed: runs 48749754276 and 48783638181) | [PHASE-8-RESULTS.md](../phase-8/PHASE-8-RESULTS.md) |
| 8.9 Documentation and closeout | PASS (this document, the delegated technical closeout) | — |

## 2. What was made

| Area | Files |
| --- | --- |
| Recipes | `desktop/app/packaging/linux/rpm/reflux.spec`, `desktop/app/packaging/linux/arch/PKGBUILD` (new); `desktop/app/packaging/linux/deb/control` (`Recommends: libsecret-tools`) |
| Scripts | `tools/packaging/linux/`: `build-rpm.sh`, `build-arch.sh`, `lifecycle.sh`, `portable.sh`, `qualify.sh`, `archive-to-package.sh` (new). `tools/qa/rc-1-part-8-desktop/`: `create-vm.sh`, `destroy-vm.sh`, `prepare-guest.sh`, `in-session.sh`, `desktop-check.sh` (new: disposable desktop VMs) |
| Release chain | `.github/workflows/release.yml` (the Linux job builds and lifecycle-tests the two packages; every list of attested and verified files includes them); `tools/release/release.py` and `test_release.py` (two kinds, `rpm` and `pacman`) |
| Documentation | [LINUX-PACKAGES.md](../../../../../release/LINUX-PACKAGES.md) (new: every Linux format); [RELEASE.md](../../../../../release/RELEASE.md) (the Linux paragraph); Part 8's phase records; [evidence](../../../../../verification/rc-1-part-8-linux/README.md) |
| Records | B-170 to B-173 in the [tracker](../../../../../BETA-BUG-TRACKER.md#b-170); two [DECISIONS.md](../../../../../decisions/DECISIONS.md) entries; [VERIFICATION.md](../../../../../verification/VERIFICATION.md); the roadmap's status lines |

No application file changed. The archive's and the `.deb`'s Gradle tasks are unchanged.

## 3. Status of each format

The ten words the Part 8 brief asks for, per format. "Yes" means there is evidence, named in the phase record.

| Status | `.deb` | RPM | Arch package | Archive | Flatpak | AppImage |
| --- | --- | --- | --- | --- | --- | --- |
| **Implemented** | Yes (since Part 2) | Yes | Yes | Yes (since Beta 1) | No | No |
| **Built** | Yes: Gradle, and the release workflow | Yes: Docker locally; the workflow (not yet run) | Yes: as the RPM | Yes | No | No |
| **Automated-tested** | Yes: lifecycle in the release workflow (Ubuntu 24.04), `release.py verify` | Yes: `release.py` tests; lifecycle in the workflow (Fedora 45) | Yes: as the RPM (Arch) | Yes: `release.py verify`, CI's Linux check | No | No |
| **Installed / lifecycle-tested** | Yes: 3 containers; a desktop VM (Ubuntu 26.04) | Yes: 4 containers; a desktop VM (Fedora 45) | Yes: 3 containers; a desktop VM (Arch) | Yes: 6 containers | No | No |
| **Application-tested** | Containers: start, libmpv, probe samples. Desktop VM: local and Jellyfin playback, keyring (B-171, B-172). Earlier: Part 5's VM, Part 6's physical machine (Ubuntu 26.04) | Containers; desktop VM: local playback, SELinux enforcing; sign-in refused (B-172) | Containers; desktop VM: local and Jellyfin playback (B-171) | Containers. Earlier: Parts 5 (VM) and 6 (physical) ran Reflux | No | No |
| **Physically verified** | No: not in Part 8 (Part 6 ran Reflux on a physical Ubuntu 26.04 machine; its report says which build) | No | No | Not in Part 8 (see Part 6's report) | No | No |
| **Officially supported** | Not claimed: the levels in §4 are evidence levels; what is published is set at Part 9 | Not claimed | Not claimed | As in RC 1's notes | — | — |
| **Compatible but not qualified** | Mint, Pop!_OS, Zorin (Ubuntu 24.04 base) | — | EndeavourOS | Any glibc x86_64 distribution with libmpv | — | — |
| **Experimental** | — | EL 10 (needs EPEL; no H.264) | Manjaro | openSUSE Tumbleweed | — | — |
| **Deferred or not delivered** | Debian 12 and Ubuntu 22.04: use the archive | EL 9; openSUSE (decision 4) | AUR publication (decision E: the upstream PKGBUILD only) | — | **Not delivered** (Flathub policy; Phase 8.5) | **Deferred** (decision 9) |

## 4. Distribution support matrix

Phase 8.0 defined the levels ([support matrix, §1](../phase-0/PHASE-0-SUPPORT-MATRIX.md#1-what-the-words-mean)). The levels are set conservatively under the delegated decision B:

- a container lifecycle shows packaging compatibility only;
- a VM desktop run is not physical verification;
- nothing is claimed for a GPU, hardware decoding, audible sound, KWallet or physical hardware;
- a derivative gets no level from its base's tests.

**No row is "Supported"**: Phase 8.0 reserves that word for a desktop VM or physical run that passes, and B-171 fails every keyring-backed sign-in after a restart. The levels below are what the evidence reaches. What the release promises is set at Part 9.

| Distribution | Format | Evidence (Part 8) | Level |
| --- | --- | --- | --- |
| Ubuntu 26.04 LTS | `.deb` | Container lifecycle PASS; **desktop VM** (GNOME, Wayland): lifecycle, menu, local and Jellyfin playback PASS; B-171, B-172 | **Desktop-VM-tested, limited** (B-171). Physical: Part 6 ran Reflux's own build, not this package |
| Ubuntu 24.04 LTS | `.deb` | Container lifecycle PASS; CI on every push | Packaging-tested |
| Debian 13 | `.deb` | Container lifecycle PASS | Packaging-tested |
| Linux Mint 22, Pop!_OS 24.04, Zorin | `.deb` | None of their own | Unverified (expected to work: Ubuntu 24.04 base) |
| Ubuntu 22.04, Debian 12 | archive | Container PASS (archive); `.deb` refused | Best effort (archive) |
| Fedora 45 | RPM | Container lifecycle PASS; CI; **desktop VM** (GNOME, Wayland, SELinux enforcing): lifecycle, menu, local playback PASS; sign-in refused under automatic login (B-172) | **Desktop-VM-tested, limited**: Fedora's codecs (no HEVC, no 10-bit H.264), B-171, B-172 |
| Fedora 44 | RPM | Container lifecycle PASS | Packaging-tested, Fedora's codecs |
| Rocky Linux 10, AlmaLinux 10 (RHEL 10) | RPM | Container lifecycle PASS with EPEL and CRB; no H.264 | Experimental |
| EL 9 | archive | None | Not supported (EPEL 9's mpv 0.35 untested) |
| Arch | Arch package | Container lifecycle PASS (after B-170); CI; **desktop VM** (GNOME, Wayland): lifecycle, menu, local and Jellyfin (HEVC Main10) playback PASS; B-171 | **Desktop-VM-tested, limited** (B-171) |
| CachyOS | Arch package | Container lifecycle PASS. Part 5's VM ran Reflux's archive, not this package | Packaging-tested |
| EndeavourOS | Arch package | None (no image) | Unverified |
| Manjaro | Arch package | Container lifecycle PASS; packages lag Arch | Experimental |
| openSUSE Tumbleweed | archive | Container PASS; fewer codecs | Best effort |
| openSUSE Leap 16 | — | None; no official mpv | Not supported |
| Bazzite, Silverblue, Kinoite | — | None (no Flatpak) | Not supported |
| Any other glibc x86_64 distribution | archive | — | Best effort |
| ARM64, any distribution | — | No build | Not supported (decision 10) |

A desktop-VM-tested row could become Supported once B-171 is fixed and its own desktop run passes again. RPM distributions do not share one codec set: Fedora's and EL's are measured and documented ([LINUX-PACKAGES.md](../../../../../release/LINUX-PACKAGES.md)), and no other RPM distribution is claimed.

## 5. Test evidence

| What | Environment | Result |
| --- | --- | --- |
| Lifecycle (27 checks) × 10 package environments | Containers | 10 PASS; Debian 12 refuses the `.deb` (expected) |
| Archive (10 checks) × 6 distributions | Containers | 6 PASS |
| From the archive to the `.deb` (6 checks) | Container, Ubuntu 24.04 | PASS |
| Version ordering per format | `dpkg --compare-versions`, `rpm.vercmp`, `vercmp` | PASS ([Phase 8.1](../phase-1/PHASE-1-ARCHITECTURE.md#3-versions-per-format)) |
| `rpmlint`, `namcap` | Containers | Findings all expected for a bundled `/opt` package (Phases 8.3, 8.4) |
| `release.py` tests | Windows host, and the Ubuntu 24.04 CI image | 88 OK (6 new) |
| `actionlint`, `shellcheck` | Docker | No findings |
| CI on `ff92770` (Part 8's base) | GitHub Actions | 19/19 jobs (run 48728432339); release rehearsal success after one infrastructure re-run (run 48728432428, Maven Central HTTP 429) |
| The changed release workflow, on `e924366` | GitHub Actions | **PASS**: rehearsal run 48749754276; CI 19/19 (run 48749754266) |
| The changed workflow again, on `bab2975` | GitHub Actions | **PASS**: CI 19/19 (run 48783638111); rehearsal run 48783638181 succeeded on its third attempt (attempt 1: Maven Central HTTP 429; attempt 2: Sigstore "error creating tlog entry (500)"; both infrastructure) |
| Desktop session: install, menu, folder chooser, integrated renderer, lifecycle | Three disposable VMs: Ubuntu 26.04 `.deb`, Fedora 45 RPM, Arch package | **PASS** on all three ([Phase 8.7, §3](../phase-7/PHASE-7-RESULTS.md#3-the-desktop-layer-in-disposable-vms)) |
| Keyring round trip | The same VMs | **FAIL**: B-171 (Ubuntu, Arch); B-172 (Ubuntu's first sign-in; Fedora, every sign-in under automatic login) |
| SELinux | Fedora 45 VM, enforcing | **PASS**: no AVC |
| GPU, hardware decoding, audible sound, physical hardware | — | **NOT DONE**: no physical Linux machine; a VM has no VA-API |

Logs: [docs/verification/rc-1-part-8-linux/](../../../../../verification/rc-1-part-8-linux/README.md).

## 6. Defects

| ID | Summary | Status |
| --- | --- | --- |
| [B-170](../../../../../BETA-BUG-TRACKER.md#b-170) | Arch package: with no font installed, Reflux stops at start. Fixed by depending on `ttf-dejavu` (`ttf-font` was not enough on CachyOS) | Fixed (automated, container; the Arch VM ran the fixed package) |
| [B-171](../../../../../BETA-BUG-TRACKER.md#b-171-linux-a-server-or-share-sign-in-kept-in-the-keyring-loses-its-token-when-reflux-restarts) | A server or share sign-in kept in the keyring loses its token at restart: `secret-tool store` keeps only the first line of Reflux's multi-line connection. Play then does nothing | **Open**, proposed High; a candidate Linux release blocker. Application code, outside Part 8's scope |
| [B-172](../../../../../BETA-BUG-TRACKER.md#b-172-linux-the-first-sign-in-fails-while-the-keyring-asks-for-a-new-keyrings-password) | The first sign-in fails while the keyring asks for a new keyring's password (Ubuntu), or at once under `oo7` without a default collection (Fedora 45) | **Open**, proposed Medium |
| [B-173](../../../../../BETA-BUG-TRACKER.md#b-173-linux-packagesmd-after-an-archive-reflux-the-menu-keeps-opening-the-archives-copy) | LINUX-PACKAGES.md: after an archive Reflux, the menu keeps opening the archive's copy | Fixed (VM, documentation) |

Measured and documented, not defects:

- Fedora's and EL's codec gaps. Fedora: no HEVC, no 10-bit H.264. EL 10: no H.264, because of `noopenh264`.
- Debian 12 and Ubuntu 22.04 refuse the `.deb`.
- CachyOS's default `libmpv.so` provider is `mpv-git`.

The next free tracker ID is B-174.

## 7. Decisions

The 19 decisions of Phase 8.0 are reconciled in [Phase 8.1, §3](../phase-1/PHASE-1-RESULTS.md#3-the-19-decisions-reconciled). The open decisions A to G were delegated for the technical completion of Part 8 and are recorded in [DECISIONS.md](../../../../../decisions/DECISIONS.md#2026-12-11--rc-1-part-8-completed-under-delegated-decisions-a-to-g):

| | Decision | Outcome |
| --- | --- | --- |
| A | RPM and Arch package in the planned Linux asset set | Kept, with their codec limits documented. Nothing published |
| B | Support levels | Set conservatively (§4). No row Supported |
| C | Flatpak | Flathub's policy re-read and the AI restriction confirmed. Not delivered; the specification and the legitimate route are in [Phase 8.5](../phase-5/PHASE-5-RESULTS.md). Not submitted |
| D | Desktop runs | Three new disposable VMs (Ubuntu 26.04, Fedora 45, Arch), deleted after their runs. The existing QA VMs were not touched |
| E | AUR | The upstream PKGBUILD only; no AUR submission |
| F | Pushing to `origin/rc-1` | Focused commits, fast-forward only; CI and the rehearsal checked |
| G | Closeout | This document, PASS WITH DOCUMENTED LIMITATIONS |

Still the developer's: whether B-171 and B-172 are fixed before release (and their priority), what the release promises per distribution, every publication, and Part 9. Also the developer's, unchanged: the V1.3 row (decision 18) and the minimum baselines (decision 13).

## 8. Risk register update

Against [Phase 8.0's register](../phase-0/PHASE-0-RISK-REGISTER.md), which is not rewritten:

| Risk | Now |
| --- | --- |
| R1 libmpv unseen by package tools | **Closed** for all three packages: libmpv is declared by soname (`.deb` by name) |
| R2 libmpv ABI differences | Reduced: 0.37 (Ubuntu 24.04) to 0.42 (Arch, `mpv-git`) all load and decode |
| R3 Codecs | **Confirmed and measured** (Phase 8.3, §4). Documented, never worked around |
| R4–R6, R8, R19–R21 Flatpak | Unchanged; no Flatpak (not delivered) |
| R7 Secret Service | **Confirmed**: the keyring round trip fails (B-171), and a first sign-in without a keyring fails (B-172). `secret-tool` comes by default |
| R9 EL's stack | EL 10 passes with EPEL; EL 9 stays out |
| R10 Arch rolling breakage | Mitigated by the soname dependency; CI runs the Arch lifecycle on every push |
| R11 Derivatives diverge | **Seen**: CachyOS's `mpv-git`, Manjaro's older mpv, and the font provider (B-170) |
| R12 SELinux | Reduced: Fedora 45, enforcing, VM: no AVC. EL 10 on a desktop untested |
| R13 AppImage | Not applicable (not built) |
| R14 Pipeline duplication | **Closed**: one payload, the archive, for every format |
| R15 Reproducibility | Reduced: fixed build dates. Byte-identical rebuilds not shown |
| R16 Signing | Unchanged: no package is signed. Integrity is SHA-256 and build provenance |
| R17 Privileged scripts | Reduced: the RPM and Arch package have no scriptlets |
| R18 Maintenance | Unchanged in kind. CI now catches breakage in Ubuntu 24.04, Fedora 45 and Arch |
| R22 Upstream pages unreadable | Unchanged: Fedora's guidelines read from their git repository; the Arch wiki still unreadable |
| R23 Release-chain changes | Reduced: rehearsals passed (runs 48749754276, 48783638181). The release job's new paths run first on a tagged candidate (Part 9) |
| R24 Capacity | Handled: three disposable VMs made and deleted one at a time; host disk kept above 50 GB free |
| **R25 (new)** `/opt` on Fedora Atomic | Layering the RPM with `rpm-ostree` puts `/opt` on `/var/opt`, which has been a known problem. Untested; not a recommended route (Phase 8.5, §4) |
| **R26 (new)** Moving container tags | The lifecycle images in CI are tags, not digests: a distribution's update can fail CI without a Reflux change. Intended, but a CI failure there must be read as the distribution's first |

## 9. Exit criteria

| # | Criterion (PART-8.md) | Status |
| --- | --- | --- |
| 1 | Each family has an outcome | **PASS**: §4 has every family, each with a reason |
| 2 | Lifecycle with downgrades, purge, user data, on named environments | **PASS** in containers and in three desktop VMs |
| 3 | Playback, desktop integration, credentials on each supported environment, or the limit recorded | **PASS WITH DOCUMENTED LIMITATIONS**: playback and integration PASS in the VMs; credentials FAIL (B-171, B-172), recorded; physical hardware not run, recorded |
| 4 | The matrix names every distribution's level and evidence kind | **PASS** (§4) |
| 5 | A defined, reproducible build joining the chain without publishing | **PASS**: tested locally and rehearsed (runs 48749754276, 48783638181) |
| 6 | Installer documentation for each format | **PASS**: [LINUX-PACKAGES.md](../../../../../release/LINUX-PACKAGES.md), with B-171 and B-172 in its troubleshooting. Website guides not drafted: the website is outside Part 8's changes |
| 7 | Tracker, roadmap, VERIFICATION.md and DECISIONS.md agree | **PASS** |
| 8 | The closeout is accepted | **PASS** as the delegated technical closeout (decision G). Not a release approval |

## 10. What stays as it was

- Every Part 8 commit went to `origin/rc-1` by fast-forward. Nothing went to `main`.
- No tag, release, draft or candidate. Nothing was published to Flathub, the AUR, Copr or any repository, and nothing was submitted to a store. The website is not deployed.
- `1.0.0-rc.1` is unchanged (decision 17). The application is unchanged.
- The existing QA VMs (`Reflux-QA-Ubuntu-26.04`, `Reflux-QA-CachyOS`, `Reflux-QA-Windows-11`) were not touched. The 17 `reflux-qualify-*` Docker volumes were kept.

## 11. Recommended next action

1. **B-171**: decide its priority and fix it before any Linux release that keeps sign-ins in a keyring. The suggested direction is in its tracker entry. Then rerun the keyring check of `desktop-check.sh` in a disposable VM.
2. **B-172**: decide whether a session-only fallback or a clearer message belongs in RC 1.
3. Set what Part 9 publishes and what the documentation promises per distribution, from §4.
4. A Flatpak, if wanted, by the route in Phase 8.5. It is independent of Part 9.

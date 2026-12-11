# RC 1 Part 8: closeout

**Verdict (2026-12-11): PASS WITH DOCUMENTED LIMITATIONS, awaiting the developer's acceptance (exit criterion 8).**

- **Built and lifecycle-tested in containers:** an RPM (Fedora 44 and 45, Rocky and AlmaLinux 10 with EPEL) and an Arch package (Arch, CachyOS, Manjaro), both made from the existing Linux archive. They join the release workflow, which can build, attest and verify them but not publish them.
- **The `.deb`** recommends `secret-tool` and passed its lifecycle in Ubuntu 24.04, Ubuntu 26.04 and Debian 13 containers.
- **The archive** was revalidated on six distributions.
- **Defects:** one, found and fixed (B-170, Arch packaging).
- **Not done:**
  - Flatpak (BLOCKED: Flathub forbids AI-assisted manifests, and the channel is the developer's decision);
  - every desktop-session and physical check (BLOCKED: no root in the QA VMs, no new VMs);
- **Nothing was published, tagged or merged.** The commits were pushed to `origin/rc-1` on 2026-12-11 with the developer's approval, and the release rehearsal passed (run 48749754276).

## 1. Phases

| Phase | Verdict | Record |
| --- | --- | --- |
| 8.0 Baseline and support matrix | PASS (research only), 2026-12-11 | [PHASE-0-RESULTS.md](../phase-0/PHASE-0-RESULTS.md) |
| 8.1 Packaging architecture, the 19 decisions | PASS WITH LIMITATIONS | [PHASE-1-RESULTS.md](../phase-1/PHASE-1-RESULTS.md), [PHASE-1-ARCHITECTURE.md](../phase-1/PHASE-1-ARCHITECTURE.md) |
| 8.2 Debian family | PASS WITH LIMITATIONS | [PHASE-2-RESULTS.md](../phase-2/PHASE-2-RESULTS.md) |
| 8.3 RPM (Fedora; EL 10 separately) | PASS WITH LIMITATIONS | [PHASE-3-RESULTS.md](../phase-3/PHASE-3-RESULTS.md) |
| 8.4 Arch | PASS WITH LIMITATIONS (B-170 fixed) | [PHASE-4-RESULTS.md](../phase-4/PHASE-4-RESULTS.md) |
| 8.5 Flatpak and immutable systems | **BLOCKED** (decisions C, D) | [PHASE-5-RESULTS.md](../phase-5/PHASE-5-RESULTS.md) |
| 8.6 Portable formats | PASS (archive); AppImage not built | [PHASE-6-RESULTS.md](../phase-6/PHASE-6-RESULTS.md) |
| 8.7 Cross-cutting qualification | Container layers PASS; desktop and physical **BLOCKED** | [PHASE-7-RESULTS.md](../phase-7/PHASE-7-RESULTS.md) |
| 8.8 Automation | PASS WITH LIMITATIONS (rehearsed: run 48749754276) | [PHASE-8-RESULTS.md](../phase-8/PHASE-8-RESULTS.md) |
| 8.9 Documentation and closeout | PASS (this document) | — |

## 2. What was made

| Area | Files |
| --- | --- |
| Recipes | `desktop/app/packaging/linux/rpm/reflux.spec`, `desktop/app/packaging/linux/arch/PKGBUILD` (new); `desktop/app/packaging/linux/deb/control` (`Recommends: libsecret-tools`) |
| Scripts | `tools/packaging/linux/`: `build-rpm.sh`, `build-arch.sh`, `lifecycle.sh`, `portable.sh`, `qualify.sh`, `archive-to-package.sh` (new) |
| Release chain | `.github/workflows/release.yml` (the Linux job builds and lifecycle-tests the two packages; every list of attested and verified files includes them); `tools/release/release.py` and `test_release.py` (two kinds, `rpm` and `pacman`) |
| Documentation | [LINUX-PACKAGES.md](../../../../../release/LINUX-PACKAGES.md) (new: every Linux format); [RELEASE.md](../../../../../release/RELEASE.md) (the Linux paragraph); Part 8's phase records; [evidence](../../../../../verification/rc-1-part-8-linux/README.md) |
| Records | B-170 in the [tracker](../../../../../BETA-BUG-TRACKER.md#b-170); a [DECISIONS.md](../../../../../decisions/DECISIONS.md) entry; [VERIFICATION.md](../../../../../verification/VERIFICATION.md); the roadmap's status lines |

No application file changed. The archive's and the `.deb`'s Gradle tasks are unchanged.

## 3. Status of each format

The ten words the Part 8 brief asks for, per format. "Yes" means there is evidence, named in the phase record.

| Status | `.deb` | RPM | Arch package | Archive | Flatpak | AppImage |
| --- | --- | --- | --- | --- | --- | --- |
| **Implemented** | Yes (since Part 2) | Yes | Yes | Yes (since Beta 1) | No | No |
| **Built** | Yes: Gradle, and the release workflow | Yes: Docker locally; the workflow (not yet run) | Yes: as the RPM | Yes | No | No |
| **Automated-tested** | Yes: lifecycle in the release workflow (Ubuntu 24.04), `release.py verify` | Yes: `release.py` tests; lifecycle in the workflow (Fedora 45) | Yes: as the RPM (Arch) | Yes: `release.py verify`, CI's Linux check | No | No |
| **Installed / lifecycle-tested** | Yes: 3 containers (Part 5: the Ubuntu VM) | Yes: 4 containers | Yes: 3 containers | Yes: 6 containers | No | No |
| **Application-tested** | Containers: start, libmpv, probe samples. Earlier: Part 5's VM, Part 6's physical machine (Ubuntu 26.04) | Containers only | Containers only | Containers. Earlier: Parts 5 (VM) and 6 (physical) ran Reflux | No | No |
| **Physically verified** | No: not in Part 8 (Part 6 ran Reflux on a physical Ubuntu 26.04 machine; its report says which build) | No | No | Not in Part 8 (see Part 6's report) | No | No |
| **Officially supported** | The developer's decision (B) | The developer's decision (B) | The developer's decision (B) | As in RC 1's notes | — | — |
| **Compatible but not qualified** | Mint, Pop!_OS, Zorin (Ubuntu 24.04 base) | — | EndeavourOS | Any glibc x86_64 distribution with libmpv | — | — |
| **Experimental** | — | EL 10 (needs EPEL; no H.264) | Manjaro | openSUSE Tumbleweed | — | — |
| **Deferred or blocked** | Debian 12 and Ubuntu 22.04: use the archive | EL 9; openSUSE (decision 4) | AUR publication (decision E) | — | **Blocked** (decision C) | **Deferred** (decision 9) |

## 4. Distribution support matrix

Phase 8.0 defined the levels ([support matrix, §1](../phase-0/PHASE-0-SUPPORT-MATRIX.md#1-what-the-words-mean)). **Supported** needs a desktop VM or physical run of the release's own package, and no row has one from Part 8. This matrix therefore gives, for each row, the level the evidence reaches *now*. The column on the right is what it would reach once the blocked desktop layer runs. Which level is published is decision B.

| Distribution | Format | Evidence (Part 8) | Level the evidence reaches | Proposed at Part 9, if decision D's desktop runs pass |
| --- | --- | --- | --- | --- |
| Ubuntu 26.04 LTS | `.deb` | Container lifecycle PASS. Part 5's VM lifecycle; Part 6's physical playback (Reflux's own build, not this package) | Package generated, compatible | **Supported** |
| Ubuntu 24.04 LTS | `.deb` | Container lifecycle PASS; CI on every push | Package generated, compatible | Supported, or compatible |
| Debian 13 | `.deb` | Container lifecycle PASS | Package generated, compatible | Supported if a Debian VM is made; otherwise compatible |
| Linux Mint 22, Pop!_OS 24.04, Zorin | `.deb` | None of their own (Ubuntu 24.04 base) | Compatible, not qualified | Compatible, not qualified |
| Ubuntu 22.04, Debian 12 | archive | Container PASS (archive); `.deb` refused | Best effort | Best effort |
| Fedora 45, 44 | RPM | Container lifecycle PASS; CI (45); fewer codecs | Package generated, compatible | Supported, with the codec limitation stated |
| Rocky Linux 10, AlmaLinux 10 (RHEL 10) | RPM | Container lifecycle PASS with EPEL and CRB; no H.264 | Experimental | Compatible (EPEL required; codecs limited) |
| EL 9 | archive | None | Not supported (EPEL 9's mpv 0.35 untested) | Not supported |
| Arch | Arch package | Container lifecycle PASS (after B-170); CI on every push | Package generated, compatible | **Supported** if an Arch-based desktop run passes |
| CachyOS | Arch package | Container lifecycle PASS. Part 5's VM ran Reflux | Package generated, compatible | **Supported** |
| EndeavourOS | Arch package | None (no image) | Compatible, not qualified | Compatible, not qualified |
| Manjaro | Arch package | Container lifecycle PASS; packages lag Arch | Experimental | Compatible, not qualified |
| openSUSE Tumbleweed | archive | Container PASS; fewer codecs | Best effort | Best effort |
| openSUSE Leap 16 | — | None; no official mpv | Not supported | Not supported |
| Bazzite, Silverblue, Kinoite | — | None (Flatpak blocked) | Not supported | Not supported until a Flatpak exists |
| Any other glibc x86_64 distribution | archive | — | Best effort | Best effort |
| ARM64, any distribution | — | No build | Not supported (decision 10) | Not supported |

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
| Desktop session, GPU, sound, keyring, SELinux | VM or physical | **NOT STARTED** (Phase 8.7, §3) |

Logs: [docs/verification/rc-1-part-8-linux/](../../../../../verification/rc-1-part-8-linux/README.md).

## 6. Defects

| ID | Summary | Status |
| --- | --- | --- |
| [B-170](../../../../../BETA-BUG-TRACKER.md#b-170) | Arch package: with no font installed, Reflux stops at start. Fixed by depending on `ttf-dejavu` (`ttf-font` was not enough on CachyOS) | Fixed (automated, container) |

Measured and documented, not defects:

- Fedora's and EL's codec gaps. Fedora: no HEVC, no 10-bit H.264. EL 10: no H.264, because of `noopenh264`.
- Debian 12 and Ubuntu 22.04 refuse the `.deb`.
- CachyOS's default `libmpv.so` provider is `mpv-git`.

The next free tracker ID is B-171.

## 7. Decisions

The 19 decisions of Phase 8.0 are reconciled in [Phase 8.1, §3](../phase-1/PHASE-1-RESULTS.md#3-the-19-decisions-reconciled). Seven defaults were applied, each reversible and recorded in [DECISIONS.md](../../../../../decisions/DECISIONS.md#2026-12-11--rc-1-part-8-phases-81-to-89-carried-out-as-one-programme): 6, 9, 10, 12 (containers only), 14, 17 and 19. None of them was turned into an approval. The developer's decisions still open:

| | Decision | Recommended answer |
| --- | --- | --- |
| A | RPM and Arch package on the public GitHub release at Part 9 | Yes, as built and verified here |
| B | The support levels (§4) | The "proposed at Part 9" column, conditional on D |
| C | The Flatpak: author and channel (decisions 7, 15, 16) | The developer writes it, from [Phase 8.5's specification](../phase-5/PHASE-5-RESULTS.md#2-what-a-reflux-flatpak-needs-specification-not-a-manifest) |
| D | Desktop runs: root in the QA VMs, or new VMs (decisions 11, 12) | Install each package once in the two QA VMs, then a walk. Add a Fedora 45 VM |
| E | AUR publication (decision 6) | Later, as `reflux-bin` ([procedure](../phase-4/PHASE-4-RESULTS.md#5-aur-procedure-not-done)) |
| F | Pushing Part 8's commits to `origin/rc-1` | **Approved and done** (2026-12-11, `e924366`) |
| G | Accepting this closeout (exit criterion 8) | — |

Also the developer's: the V1.3 row (decision 18: Flatpak and AppImage moved into Part 8, with the outcome above), and the minimum baselines (decision 13: Ubuntu 24.04 / Debian 13 for the `.deb`, Fedora's two supported releases, EL 10 with EPEL).

## 8. Risk register update

Against [Phase 8.0's register](../phase-0/PHASE-0-RISK-REGISTER.md), which is not rewritten:

| Risk | Now |
| --- | --- |
| R1 libmpv unseen by package tools | **Closed** for all three packages: libmpv is declared by soname (`.deb` by name) |
| R2 libmpv ABI differences | Reduced: 0.37 (Ubuntu 24.04) to 0.42 (Arch, `mpv-git`) all load and decode |
| R3 Codecs | **Confirmed and measured** (Phase 8.3, §4). Documented, never worked around |
| R4–R6, R8, R19–R21 Flatpak | Unchanged; no Flatpak (BLOCKED) |
| R7 Secret Service | Reduced: `secret-tool` comes by default. The keyring round trip is still untested |
| R9 EL's stack | EL 10 passes with EPEL; EL 9 stays out |
| R10 Arch rolling breakage | Mitigated by the soname dependency; CI runs the Arch lifecycle on every push |
| R11 Derivatives diverge | **Seen**: CachyOS's `mpv-git`, Manjaro's older mpv, and the font provider (B-170) |
| R12 SELinux | Unchanged, untested |
| R13 AppImage | Not applicable (not built) |
| R14 Pipeline duplication | **Closed**: one payload, the archive, for every format |
| R15 Reproducibility | Reduced: fixed build dates. Byte-identical rebuilds not shown |
| R16 Signing | Unchanged: no package is signed. Integrity is SHA-256 and build provenance |
| R17 Privileged scripts | Reduced: the RPM and Arch package have no scriptlets |
| R18 Maintenance | Unchanged in kind. CI now catches breakage in Ubuntu 24.04, Fedora 45 and Arch |
| R22 Upstream pages unreadable | Unchanged: Fedora's guidelines read from their git repository; the Arch wiki still unreadable |
| R23 Release-chain changes | Reduced: rehearsal passed (run 48749754276). The release job's new paths run first on a tagged candidate (Part 9) |
| R24 Capacity | Unchanged; no VM created |
| **R25 (new)** `/opt` on Fedora Atomic | Layering the RPM with `rpm-ostree` puts `/opt` on `/var/opt`, which has been a known problem. Untested; not a recommended route (Phase 8.5, §4) |
| **R26 (new)** Moving container tags | The lifecycle images in CI are tags, not digests: a distribution's update can fail CI without a Reflux change. Intended, but a CI failure there must be read as the distribution's first |

## 9. Exit criteria

| # | Criterion (PART-8.md) | Status |
| --- | --- | --- |
| 1 | Each family has an outcome | **PASS**: §4 has every family, each with a reason |
| 2 | Lifecycle with downgrades, purge, user data, on named environments | **PASS** in containers. VM installs BLOCKED (decision D) |
| 3 | Playback, desktop integration, credentials on each supported environment, or the limit recorded | **ACCEPTED LIMITATION, awaiting the developer**: the limits are recorded (Phase 8.7); the checks are not done |
| 4 | The matrix names every distribution's level and evidence kind | **PASS** (§4), with the level the developer's decision (B) |
| 5 | A defined, reproducible build joining the chain without publishing | **PASS**: tested locally and rehearsed (run 48749754276) |
| 6 | Installer documentation for each format | **PASS**: [LINUX-PACKAGES.md](../../../../../release/LINUX-PACKAGES.md). Website guides not drafted: the website is outside the authorised changes, and it offers what the published record lists |
| 7 | Tracker, roadmap, VERIFICATION.md and DECISIONS.md agree | **PASS** |
| 8 | The developer accepts the closeout in writing | **NOT STARTED** |

## 10. What stays as it was

- Part 8's commits `910c1ec` to `e924366` were pushed to `origin/rc-1` on 2026-12-11 with the developer's approval; nothing else is pushed.
- No tag, release, draft or candidate. Nothing published to Flathub, the AUR, Copr or any repository. The website is not deployed.
- `1.0.0-rc.1` is unchanged (decision 17). The application is unchanged.
- The QA VMs were not touched.

## 11. Recommended next action

1. Done: Part 8's commits pushed and rehearsed (run 48749754276).
2. **Decision D**, then the desktop walks of Phase 8.7, §3, for the `.deb` and the Arch package in the existing QA VMs.
3. **Decisions A and B**, which set what Part 9 publishes and what the documentation promises.
4. **Decision C** when the developer wants a Flatpak. It is independent of Part 9.
5. **Accept or return** this closeout (G). Part 9 starts after acceptance.

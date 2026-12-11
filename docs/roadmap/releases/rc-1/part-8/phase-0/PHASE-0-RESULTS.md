# RC 1 Part 8, Phase 8.0: results

**Status: Phase 8.0 complete on 2026-12-11, research and planning only: PASS WITH LIMITATIONS** (some upstream pages could not be read, [section 3](#3-what-remains-unknown)). Started by the developer's Phase 8.0 brief of 2026-12-11. Part of [Part 8](../PART-8.md). Nothing was built, installed, published or changed in the application, the build, CI or any VM; the only changes are documentation on `rc-1`. Every recommendation below awaits the developer's decision; none is approved by being written here.

## 1. What was investigated

| Area | Method | Record |
| --- | --- | --- |
| Repository, branch, remote | `git status`, `git fetch`, `merge-base` (`0aa003e` is HEAD) | [Baseline §1](PHASE-0-BASELINE.md#1-repository-state) |
| Linux build, packaging, release chain, CI | `desktop/app/build.gradle.kts`, `packaging/linux/`, `release.yml`, `ci.yml`, `tools/ci/`, `tools/release/release.py`, the root build | [Baseline §2 and §3](PHASE-0-BASELINE.md#2-how-the-linux-build-works-today) |
| Native loading | Every `Native.load`, `ProcessBuilder` and fixed path in the desktop, engine and playback sources | [Dependency matrix](PHASE-0-DEPENDENCY-MATRIX.md) |
| Earlier evidence | The `.deb`'s control data, contents and lintian (Parts 3, 5, 7); container checks (Beta 2 Phase 1, Part 5); VMs and the physical laptop | Baseline, matrix |
| Upstream | Debian Policy, Debian/Ubuntu/Fedora/EPEL/Arch/openSUSE package pages, RPM's dependency-generator manual, makepkg's soname manual, Flathub requirements and linter, Flatpak permissions, Freedesktop SDK 25.08, Bazzite docs, Compose and jpackage docs, JNA, AppImage docs; release pages for Debian, Fedora, RHEL, Rocky, Alma, Mint, Pop!_OS; all on 2026-12-11 | [Distribution research](PHASE-0-DISTRIBUTION-RESEARCH.md) |

## 2. What was established

1. **The tarball is already the shared payload**: the `.deb` is its image, byte for byte, through the same jpackage. New formats can follow the same rule.
2. **libmpv is invisible to every package tool** (JNA `dlopen` by name: `mpv`, `mpv-2`, `libmpv-2`, `libmpv.so.2`, `libmpv.so.1`). Each format must declare it; the right dependency is the SONAME where the format allows it (RPM `libmpv.so.2()(64bit)`, Arch `libmpv.so=2-64`), `libmpv2` on Debian.
3. **The bundled Temurin 21 runtime** is suitable for every glibc x86_64 target; nothing needs a distribution JDK.
4. **The existing `.deb` very probably also serves Debian 13, Mint 22.x, LMDE 7 and Pop!_OS 24.04** (same `t64` names, `libmpv2` present): an inference to prove with a container install in Phase 8.2. Debian 12 and Ubuntu 22.04 stay on the tarball.
5. **Fedora ships `mpv-libs` (0.41) but its FFmpeg lacks H.264 and HEVC decoders**; full playback needs RPM Fusion. EL 10 needs EPEL for libmpv (0.40). A Fedora RPM is not an EL RPM, and neither is an openSUSE package; Leap 16.0 has no official mpv at all.
6. **One PKGBUILD can serve Arch, EndeavourOS and CachyOS**; Manjaro lags by one to four weeks and is tested, not assumed. makepkg's `lib:` autodeps would advertise the bundled runtime's libraries unless turned off.
7. **On Bazzite and Fedora Atomic the route is Flatpak** (Bazzite's own documentation puts Flatpak first and discourages layering). **Reflux works in a Flatpak without application changes except for choosing local folders**: the folder dialog runs `zenity`/`kdialog` and does not use the FileChooser portal, so local media needs a static read-only grant or an application change. Credentials degrade to session-only where the host has no Secret portal backend (possibly KDE); Steam shortcuts need a grant or become a limitation.
8. **Flathub** requires source builds with no network, a portal where one exists, and, per its requirements page, **no AI-generated or AI-assisted manifest and no AI-opened submission**. A Flathub listing is therefore a developer-led step, after a Flatpak is proven outside Flathub.
9. **AppImage gives little over the tarball for Reflux** unless libmpv and FFmpeg are bundled, which brings the codec exclusion, the GPL source offer and an old-base build chain; not recommended in Part 8.
10. **Containers give root**, so the `.deb` lifecycle that was BLOCKED in Part 7.1 (no sudo in the VM) and every other package lifecycle can run in containers without anyone's password; only the desktop checks need VMs.

## 3. What remains unknown

| Unknown | Why | Resolved by |
| --- | --- | --- |
| Fedora's exact packaging rules (`/opt`, bundling, scriptlets) and EOL dates | docs.fedoraproject.org behind a bot challenge | The developer reading them, or 8.1 retrying |
| Arch `pkgver` rules, the `-bin` wording, namcap | wiki.archlinux.org behind a bot challenge | 8.1 (`vercmp` in a container; the wiki in a browser) |
| Whether the `.deb` installs on Debian 13, Mint, Pop!_OS | Not run | 8.2, containers |
| What RPM's generators produce for the payload; SELinux behaviour | Not built | 8.3 |
| KWallet's Secret portal backend today | Only a 2023-era bug found | 8.5 |
| Bazzite's current Fedora base | Not stated in its documentation | 8.5, from the image |
| openSUSE's `libmpv2` and Packman's future | Page refused; forum claim unverified | Exploratory, if kept |
| Pop!_OS's base (one source says 26.04) | Conflicting secondary sources | 8.2 |

## 4. Recommended architecture

**Option C**, introduced incrementally ([architecture decision](PHASE-0-ARCHITECTURE-DECISION.md#4-recommendation)): one staged Linux payload (the tarball's image, desktop file, icons, a new AppStream metainfo, licences) and one per-family dependency table, with independent backends: the existing jpackage `.deb`, an `rpmbuild` spec (Fedora and EL builds), a PKGBUILD, a Flatpak manifest building libmpv, and the tarball. Alternatives considered: extending jpackage per format (A, the fallback for RPM), Compose's own `Rpm`/`Deb` targets (B, rejected), Flatpak-only (D, rejected).

## 5. Decisions for the developer

"Blocks 8.1" means Phase 8.1's design cannot be finished without it.

| # | Decision | Recommended answer | Reasoning | Consequences | Alternatives | Blocks 8.1 |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | Exact Debian and Ubuntu targets | **Supported: Ubuntu 26.04, Debian 13. Compatible: Ubuntu 24.04, Mint 22.x, Pop!_OS 24.04. Tarball: Ubuntu 22.04, Debian 12** | One Ubuntu 24.04 build serves the `t64` generation | A Debian 13 desktop VM to create (or Debian 13 stays "compatible") | Ubuntu 26.04 only (today's decision); a second, older build for 22.04/Debian 12 | Partly (build count) |
| 2 | Fedora targets | **45 and 44, Workstation and KDE Plasma** | Fedora's own support window | Re-qualify every six months | 45 only | Yes |
| 3 | RHEL, Rocky, AlmaLinux | **Compatibility targets: an EL 10 RPM tested in Rocky/Alma containers; no desktop claim; EL 9 tarball** | EPEL 10's mpv exists; no RHEL desktop in reach | "RHEL" means EL 10 build, container-tested | Official targets (needs a desktop VM); exclude | Yes (second RPM build) |
| 4 | openSUSE | **Exploratory only; tarball and Flatpak** | Separate packaging; Leap 16 lacks mpv; Packman uncertain | No openSUSE package in Part 8 | A Tumbleweed RPM | No |
| 5 | Arch, CachyOS, EndeavourOS, Manjaro | **Supported: Arch, CachyOS. Compatible: EndeavourOS. Exploratory: Manjaro** | CachyOS has a VM and a physical laptop; Arch a container; Manjaro lags | Arch desktop is a VM to create or stays container-tested | All four Supported (four desktops to keep) | Partly |
| 6 | Arch route | **An upstream PKGBUILD in the repository, built and tested in CI; the AUR later, by separate approval** | Publication to the AUR is external (Rule 1) and needs a maintainer | Users build or download the package from the release | AUR from the start | No |
| 7 | Flatpak channel | **GitHub release bundle (and optionally Reflux's own repository) first; Flathub later, developer-led** | Flathub's source-build and no-AI-assistance rules | No Flathub listing in Part 8 unless the developer submits it | Flathub first; both | No (blocks 8.5) |
| 8 | Bazzite as a primary target | **Yes, if Phase 8.5 finds the Flatpak feasible; Kinoite stands in if a Bazzite VM is impractical** | It is the named motivation; it runs Flatpaks like any Atomic host | A VM to create (graphics-heavy image) | Secondary | No |
| 9 | AppImage | **Not in Part 8** | Little gain over the tarball without bundling libmpv/FFmpeg | Tarball remains the portable format | Build one in 8.6 | No |
| 10 | Linux ARM64 | **Excluded from Part 8** | No build, runner or test machine | Revisit after Part 9 | Include | Yes (naming, matrix) |
| 11 | VMs to keep | **Keep Ubuntu 26.04 and CachyOS; create Fedora 45 (GNOME + Plasma sessions in one VM) and Bazzite or Kinoite; Debian 13 optional; lifecycles in containers** | 77 GB free; containers cover layers 1 and 2 | ~60 to 90 GB of new VM disk if all three are made | More VMs; physical machines | No (blocks 8.3, 8.5) |
| 12 | Root in disposable environments | **Containers for every lifecycle (root inside, nothing on the host); for VM installs, either the developer runs the install command, or approves a passwordless `sudo` for the test user in a snapshot taken for it and restored after** | Rule 6; Part 7.1's BLOCKED | No password ever passes through a session | Developer-run commands only | No (blocks 8.2's VM step) |
| 13 | Minimum baselines | **[Support matrix §3](PHASE-0-SUPPORT-MATRIX.md#3-minimum-baselines-proposed): Ubuntu 24.04/Debian 13; Fedora N and N-1; EL 10; Arch current; Freedesktop 25.08 and Flatpak 1.15.6; libmpv client API 2** | — | — | — | Yes |
| 14 | libmpv and codecs per family (Part 8's open decision) | **Depend only on each distribution's own repositories (Fedora's `mpv-libs`, EPEL on EL); document RPM Fusion for H.264/HEVC; never depend on a third-party repository** | A package that pulls in RPM Fusion changes the user's system policy; bundling brings licence work | Default Fedora plays fewer formats; documented | Require RPM Fusion; bundle a GPL libmpv | **Yes** |
| 15 | The codec exclusion in a Flatpak | **Treat the Freedesktop runtime's `codecs-extra` as the platform's, not Reflux's distribution; Reflux's own libmpv module built without bundled decoders** | The exclusion concerns what Reflux builds and ships | Flatpak plays what the runtime decodes | Disable the runtime's extension (playback breaks) | No (blocks 8.5) |
| 16 | Local media in a Flatpak | **Approve the FileChooser portal change as a Part 8 application exception, with a read-only `xdg-videos` grant meanwhile** | Flathub makes portals mandatory; static `home` access is broad | One application change, tracker entry and tests | Static grant only (accepted limitation outside Flathub) | No (blocks 8.5) |
| 17 | `rc-1`'s version during Part 8 (Part 8's open decision) | **Keep `1.0.0-rc.1`; Part 8 builds are qualification builds; Part 9 names the candidate** | Part 9 already owns the name | Package versions show `1.0.0~rc.1` meanwhile | Return to `0.9.0-beta.3` | No |
| 18 | What moves from V1.3 (Part 8's open decision) | **Flatpak evaluation and AppImage move into Part 8; Snap and apt/dnf repositories stay in V1.3** | Matches the 2026-12-11 decision's scope | V1.3's row updated in Part 8's closeout | Move repositories too | No |
| 19 | `secret-tool` dependency | **`Recommends: libsecret-tools` in the `.deb`; equivalents as weak dependencies in RPM (`Recommends:`) and Arch (`optdepends`)** | Without it a keyring is unreachable (A-09) | Slightly larger default install | Leave undeclared | No |

## 6. Build and CI strategy (proposed; nothing changed)

| Package | Build environment | Exists? | Root needed | Automation |
| --- | --- | --- | --- | --- |
| DEB | Ubuntu 24.04 (release runner, `tools/ci` container) | Yes | `fakeroot` only | Exists |
| RPM (Fedora) | `fedora:45` container, `rpm-build` | No | No (rpmbuild runs as a user) | New job, a container on `ubuntu-24.04` |
| RPM (EL 10) | `rockylinux` or `almalinux` 10 container | No | No | New job |
| Arch | `archlinux` container, `base-devel` | No | **makepkg refuses root**: a build user inside | New job |
| Flatpak | `flatpak-builder` with the 25.08 SDK, pinned | No | Needs `bwrap`: a privileged container or a VM | New job (privileged container) |
| Tarball | Existing | Yes | No | Exists |

- **Lifecycle tests**: one container per distribution in the [qualification plan](PHASE-0-QUALIFICATION-PLAN.md#layer-2-installation-lifecycle-containers-root-inside-never-the-host), run in CI on every push to `rc-1` (a non-publishing workflow), and locally through a script like `tools/ci/linux-check.sh`.
- **Artifacts**: kept as workflow artifacts of a candidate run only, hashed, attested, listed in the manifest; `release.py verify` learns each kind. No workflow gains a publishing path (Rule 3, [trigger map](../../part-7/RELEASE-TRIGGER-MAP.md)).
- **Reproducibility**: `SOURCE_DATE_EPOCH` from the commit; a second build compared byte for byte, differences recorded.
- Nothing in this phase changed CI, ran a VM or installed anything on the host.

## 7. Recommended Phase 8.1 starting point

**Phase 8.1, packaging architecture and common strategy: a design document and the proposed release-chain changes, no package yet.** In order:

1. Record the developer's answers to decisions 2, 3, 10, 13 and 14 (the blockers).
2. Re-read the Fedora Packaging Guidelines and the Arch package guidelines in a browser; settle `/opt`, filtering and `pkgver`.
3. Specify the payload (contents, the per-format mark, the AppStream file's content, the dependency table) and where it lives in the build.
4. Fix the version mapping per format, checked with `dpkg --compare-versions`, `rpmdev-vercmp` and `vercmp` in containers.
5. Specify artifact names, manifest kinds and `release.py verify` checks for `rpm`, Arch and Flatpak; the CI jobs and their containers; how the lifecycle tests run.
6. Propose each release-chain change for approval (Rule 3); nothing implemented before approval.

Phase 8.2 (the `.deb`'s lifecycle in containers and the Debian 13/Mint/Pop!_OS install checks) depends only on decision 12 and could run in parallel with 8.1.

## 8. CI on the Phase 8.0 commit

`f5f5071` (documentation only) was pushed to `origin/rc-1` on 2026-12-11 with the developer's approval, a normal fast-forward from `0aa003e`.

| Workflow | Run | Result | Jobs |
| --- | --- | --- | --- |
| CI (push) | 48725891202 | **success**, 06:07:58Z to 06:25:36Z | All 19 succeeded: release tools and documentation links, dependency audit (OSV), secret scan, desktop window tests (ubuntu-24.04), workflow lint, website, Android, Check (windows-2025, ubuntu-24.04), UI tests (four shards on each OS, and every test once), "All checks passed" |
| Release, rehearsal (push) | 48725891389 | **success**, 06:07:58Z to 06:20:13Z | Succeeded: Windows libmpv from source; Linux archive and Ubuntu package; Android, Windows, and provenance. Skipped by design on a push (they run only for a tag or candidate): Promote a candidate; Draft the GitHub release; Verify the draft independently |

No infrastructure failure and no source or documentation failure. The rehearsal signs Android with a throwaway key and publishes nothing; no tag, release, draft or candidate was made.

## 9. Documents

| Document | Holds |
| --- | --- |
| [PHASE-0-BASELINE.md](PHASE-0-BASELINE.md) | Repository state, the build chain, the inventory, environments |
| [PHASE-0-DEPENDENCY-MATRIX.md](PHASE-0-DEPENDENCY-MATRIX.md) | JVM, libmpv, JNA, hardware acceleration, audio, the dependency matrix |
| [PHASE-0-DISTRIBUTION-RESEARCH.md](PHASE-0-DISTRIBUTION-RESEARCH.md) | Debian, RPM, Arch, Flatpak and Atomic, portable formats, build tools, unreadable sources |
| [PHASE-0-SUPPORT-MATRIX.md](PHASE-0-SUPPORT-MATRIX.md) | The proposed matrix, levels, baselines, architecture |
| [PHASE-0-ARCHITECTURE-DECISION.md](PHASE-0-ARCHITECTURE-DECISION.md) | Options A to D, the recommendation, what a Flatpak needs from the application |
| [PHASE-0-QUALIFICATION-PLAN.md](PHASE-0-QUALIFICATION-PLAN.md) | Five layers, what is mandatory where, evidence kinds |
| [PHASE-0-RISK-REGISTER.md](PHASE-0-RISK-REGISTER.md) | Risks R1 to R24 |

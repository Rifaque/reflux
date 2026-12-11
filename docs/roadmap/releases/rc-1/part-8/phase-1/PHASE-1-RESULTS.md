# RC 1 Part 8, Phase 8.1: results

**Verdict: PASS WITH LIMITATIONS (2026-12-11).** The architecture is defined and internally consistent ([PHASE-1-ARCHITECTURE.md](PHASE-1-ARCHITECTURE.md)). Every one of Phase 8.0's 19 decisions is reconciled below. Each decision is either applied as a conservative, reversible default, which the developer may still overturn, or recorded as still the developer's. The limitations: Flathub's own rules leave the Flatpak to the developer (§3), and the support levels are proposals until approved.

## 1. Starting state (verified, not assumed)

| Fact | Evidence |
| --- | --- |
| Branch `rc-1`, HEAD `ff92770`, level with `origin/rc-1`, clean tree | `git status -sb`, 2026-12-11 |
| `f5f5071` pushed with approval. CI run 48725891202: success, 19 of 19 jobs. Release rehearsal run 48725891389: success (3 run, 3 skipped by design: promotion, draft, draft verification) | `gh run view` |
| `ff92770` pushed with approval. CI run 48728432339: success, 19 of 19. Release rehearsal run 48728432428: the Linux job **failed on infrastructure** (Maven Central HTTP 429 fetching `gradle-plugin-internal-jdk-version-probe-1.12.1.pom`); re-run of the failed job: success; the run's conclusion success. The commit was not changed | `gh run view --log-failed`, then `gh run rerun --failed` |
| Part 7's candidate (run 48641121371, `77f4aac`): its `linux` artifact is available until 2027-03-10. Two downloads of it (181 MB) failed on network timeouts from this machine, so Part 8's packages were built from a local build of the current tree, made in the project's own build container (`tools/ci/linux-check.sh package`) | `gh api …/artifacts`; local logs |
| Phase 8.0's documents are unchanged; this phase adds its own | — |

## 2. Official sources re-read (2026-12-11)

| Source | How it was read | What it settles |
| --- | --- | --- |
| Flathub [requirements](https://docs.flathub.org/docs/for-app-authors/requirements), [submission](https://docs.flathub.org/docs/for-app-authors/submission), [maintenance](https://docs.flathub.org/docs/for-app-authors/maintenance), [MetaInfo guidelines](https://docs.flathub.org/docs/for-app-authors/metainfo-guidelines) | Fetched directly; quotes below | §3 |
| Fedora Packaging Guidelines (`index.adoc`, `Versioning.adoc`, `Scriptlets.adoc`, `AutoProvidesAndRequiresFiltering.adoc`) | The website and `forge.fedoraproject.org` refuse automated readers (Anubis), and pagure.io is retired ("pagure.io was sunset in 2026"). The guidelines were read from their git repository instead, `https://forge.fedoraproject.org/packaging/guidelines.git` at `8da0188` (2026-12-10) | `/opt` rule (applies to Fedora's own repositories), `~` for pre-releases, `desktop-file-install`/`-validate`, filtering private libraries, file triggers instead of scriptlets |
| RPM manual: [rpm-version(7)](https://rpm-software-management.github.io/rpm/man/rpm-version.7), [rpm-scriptlets(7)](https://rpm-software-management.github.io/rpm/man/rpm-scriptlets.7), [rpm-spec(5)](https://rpm-software-management.github.io/rpm/man/rpm-spec.5) | Fetched | Tilde ordering; `$1` in scriptlets; "Domain specific registries, databases, caches and such are much better handled centrally by file triggers" |
| Arch [PKGBUILD(5)](https://man.archlinux.org/man/PKGBUILD.5.en), [vercmp(8)](https://man.archlinux.org/man/vercmp.8.en), [makepkg.conf(5)](https://man.archlinux.org/man/makepkg.conf.5.en) (pacman 7.1.0), [mpv package page](https://archlinux.org/packages/extra/x86_64/mpv/) | Fetched. The Arch wiki (package and AUR guidelines) refuses automated readers. Its rules were **not** re-read, and Phase 8.0's mirror reading (April 2026) is not relied on for anything new | pkgver forbids hyphens; a soname dependency with its version written out disables automatic detection; `mpv 1:0.42.0-3` provides `libmpv.so=2-64` |
| Debian Policy (Phase 8.0's reading, chapters 6, 8 and 9) | Unchanged. The `.deb`'s only change is `Recommends:` | — |

### Flathub's rules that bind Reflux (verbatim, 2026-12-11)

From the requirements page, section "Generative AI policy":

- "Flathub manifests must not contain AI-generated or AI-assisted content."
- "Disclosure does not exempt manifests from this restriction."
- "AI tools or agents must not open or automate Flathub submission pull requests". The same sentence also bars AI from generating commit messages, descriptions, review comments or replies.
- "Submitters must not request AI-agent reviews."
- "Repeated violations may result in a permanent ban from future submissions and activities."
- "Submitters must disclose any AI-generated code, documentation, packaging, or other material" they know or reasonably believe is in the app or its Flathub packaging.

Other sections of the requirements page:

- "All source available submissions must be built entirely from source code." The page also says "Binary or precompiled files must not be present in the submission pull request."
- "Static permissions must be kept to an absolute minimum". Where a suitable portal exists, "using the portal becomes mandatory instead of static permissions."
- "Applications that have only existed for a very short period of time will generally not be accepted."
- "All submissions must provide a Metainfo file that passes validation."

From the submission page: "Pull requests that remove the template, does not follow the submission guidelines or contain excessive AI-generated content may be closed without a review."

**Consequence.** Reflux's application code has been written with AI assistance. A Flathub submission would have to disclose that, and reviewers may reject a submission for it. A Flathub manifest must be written, submitted and defended in review by the developer personally, with no AI assistance. These sessions therefore write no Flatpak manifest, because one would be unusable for Flathub and would taint a manifest derived from it. Phase 8.5 records instead what a Flatpak needs from Reflux.

## 3. The 19 decisions, reconciled

Kind: T technical, P policy, S product scope, R release. **Default applied** means Part 8 proceeds on the recommendation, because it is conservative and reversible. The developer may still overturn it.

| # | Decision (Phase 8.0's wording, shortened) | Kind | Evidence since 8.0 | Recommendation | Blocks implementation | Safe reversible default? | Developer's approval still needed |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 1 | Debian and Ubuntu targets | S | Phase 8.2: the `.deb` was lifecycle-tested in containers | Unchanged | No | Yes: test all four (24.04, 26.04, Debian 12, 13); claim nothing beyond the evidence | **Yes**, for the support levels |
| 2 | Fedora 45 and 44, Workstation and KDE | S | One RPM was lifecycle-tested in Fedora 44 and 45 containers | Unchanged | No: the RPM is the same for both | Yes: test both | **Yes**, support levels; a desktop VM (decision 11) |
| 3 | EL 10 as a compatibility target, second RPM build | S/T | The Fedora-built RPM was tested on Rocky 10 and AlmaLinux 10 with EPEL (Phase 8.3) | **One RPM**, if the EL 10 lifecycle passes; no second build | No | Yes | **Yes**, the support level |
| 4 | openSUSE exploratory only | S | — | Unchanged | No | Yes: no openSUSE package | No (it is the default) |
| 5 | Arch and CachyOS supported, EndeavourOS compatible, Manjaro exploratory | S | Arch, CachyOS and Manjaro containers tested (Phase 8.4). EndeavourOS has no official container image | Unchanged | No | Yes: test what exists | **Yes**, support levels |
| 6 | An upstream PKGBUILD in the repository; the AUR later, by separate approval | P | PKGBUILD(5) read; `namcap` run (Phase 8.4) | Unchanged | No | **Applied** | AUR publication: **yes**, its own approval |
| 7 | Flatpak: GitHub bundle first, Flathub developer-led | P | Flathub's Generative AI policy, verbatim above | A Flatpak is the developer's to write. The bundle route also waits on decisions 15 and 16 | **Yes, for 8.5's implementation** | Applied as "no manifest in Part 8" | **Yes** |
| 8 | Bazzite primary if the Flatpak is feasible | S | Depends on 7 | Unchanged | Yes (on 7) | — | **Yes** |
| 9 | No AppImage in Part 8 | S | Unchanged | Unchanged | No | **Applied** | No |
| 10 | Linux ARM64 excluded | S | No ARM64 build, runner or machine | Unchanged | No | **Applied** (the Part 8 brief's constraint) | No |
| 11 | VMs: create Fedora 45 and Bazzite/Kinoite | T/P | Not created: an expensive provision the brief does not approve | Unchanged | Desktop-session (layer 4) qualification of Fedora and Atomic only | No VM created | **Yes** |
| 12 | Root: containers for lifecycles; for VM installs, the developer runs the command or approves a snapshot with passwordless `sudo` | P | Containers used throughout | Unchanged | VM installs only | **Applied** for containers | **Yes**, for any VM install |
| 13 | Minimum baselines | S | Container results per version (Phases 8.2 to 8.4) | Set by evidence in the closeout's matrix | No | Yes | **Yes** |
| 14 | libmpv from each distribution's own repositories (EPEL on EL); RPM Fusion documented, never required | P | The Part 8 brief states the same constraint. The RPM requires `libmpv.so.2()(64bit)` only | Unchanged | No | **Applied** | Confirm |
| 15 | The Flatpak runtime's `codecs-extra` as the platform's | P | — | Unchanged | Yes (8.5) | — | **Yes** |
| 16 | FileChooser portal as an application exception, `xdg-videos:ro` meanwhile | P/S | The application freeze holds | Unchanged | Yes (8.5) | No application change made | **Yes** |
| 17 | `rc-1` keeps `1.0.0-rc.1` during Part 8 | R | Versions change only when the developer asks | Unchanged | No | **Applied** (nothing changed) | No |
| 18 | Flatpak evaluation and AppImage move from V1.3 into Part 8 | S | — | Unchanged; the closeout records the outcome | No | Recorded only | **Yes**, V1.3's row |
| 19 | `secret-tool` as a weak dependency in every format | T | A-09 | **Applied**: `.deb` `Recommends: libsecret-tools`, RPM `Recommends: /usr/bin/secret-tool`, Arch `optdepends` libsecret | No | Yes | No |

## 4. Decisions that remain the developer's

Each is phrased so it can be answered in one line. None stops the rest of Part 8.

| | Decision | Recommended answer | What waits on it |
| --- | --- | --- | --- |
| A | Do the RPM and the Arch package go on the public GitHub release at Part 9, beside the archive and `.deb`? | Yes, as built and verified in Part 8. Remove them from the workflow before tagging if not | Part 9's tag. The workflow already builds, attests and verifies them; publication still happens only by publishing a draft |
| B | The support levels in the [closeout's matrix](../phase-9/PART-8-CLOSEOUT.md#4-distribution-support-matrix) | As proposed there | Website and installation documentation wording |
| C | The Flatpak: who writes the manifest, and the channel (decisions 7, 15, 16) | The developer, personally, for Flathub or a self-hosted repository | Phase 8.5 implementation, Bazzite and Atomic qualification |
| D | VMs and root in them (decisions 11, 12) | A Fedora 45 VM (GNOME and Plasma), and a snapshot with passwordless `sudo` for the test user in each QA VM, restored afterwards | Desktop-session (layer 4) results for every family |
| E | AUR publication (decision 6) | Later, as `reflux-bin`, with the PKGBUILD in the repository as its source | Nothing in Part 8 |
| F | Pushing Part 8's commits to `origin/rc-1` | Yes, after review, to run the rehearsal with the new Linux job | CI evidence for the release-chain change (Phase 8.8) |

## 5. Changed files

| File | Change |
| --- | --- |
| `docs/roadmap/releases/rc-1/part-8/phase-1/PHASE-1-ARCHITECTURE.md`, `PHASE-1-RESULTS.md` | New |

The implementation each later phase made is listed in that phase's results.

## 6. Handoff

Phase 8.2 checks the `.deb` against this architecture and runs its lifecycle in containers. Phases 8.3 and 8.4 implement and test the RPM and Arch backends of §2.

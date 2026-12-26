# Beta 1 (`0.9.0-beta.1`): the historical record

**Historical.** `0.9.0-beta.1` was the first build given to people outside the project. This is the one record of everything that led to it, 2026-10-08 to 2026-11-17: the desktop slices and alphas, the milestones M0 to M11, the start of M12 and the beta season's policy. It is not a current plan. Current status is [ROADMAP.md](../ROADMAP.md); the index of the archive is [README.md](README.md).

It replaces the milestone roadmap, the M8 to M13 rebaseline, the M11 distribution plan, the launch plan and the Beta 1 entry checklist. The originals are in Git at `37ce4450`. The detailed [verification log of the period](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/history/verification/VERIFICATION-ALPHA-TO-BETA-1.md) is kept beside this file.

## Contents

[Scope](#scope) · [Release](#release) · [Milestones](#milestones) · [Earlier numbering](#earlier-numbering) · [Decisions](#decisions) · [Beta season](#beta-season) · [Verification](#verification) · [Known limitations](#known-limitations-at-release) · [Entry checklist](#beta-1-entry-checklist) · [Plans that were not carried out](#plans-and-research-from-the-period) · [Lessons](#lessons-still-in-force)

## Scope

Reflux as Beta 1 shipped it:

- **Media core:** works, versions, locations, availability, watch state and artwork as separate concepts, with explicit source capabilities. A local-first SQLite library that keeps a source that is away.
- **Identification and metadata:** films, shows, seasons and episodes from ordinary names; sidecar subtitles and artwork; Identify and its undo; provenance (source first, provider filling gaps, the viewer's choice over both). The provider became Trakt on 2026-11-15; TMDB is no longer used.
- **Sources:** local folders (paths on desktop and television, the Storage Access Framework on handhelds), Jellyfin and Plex (libraries, direct streams, two-way watch state), SMB and WebDAV (read-only). Credentials in the system store on desktop and sealed by the keystore on Android; removing a Jellyfin server signs its session out.
- **Playback:** libmpv on desktop, Media3 on Android; a planner that says what it does and why; versions and version pinning; chapters, skip intro, next episode, picture-in-picture, the mini-player (desktop and handheld).
- **Profiles:** every piece of viewer state belongs to a profile, with PIN, Forgot PIN and clearing local history.
- **Offline:** films, episodes, seasons and a show's next episodes, a Downloads page, on Android, Windows and Linux.
- **Input and form factors:** pointer, keyboard, touch, controllers and television remotes; desktop, phone, tablet and television layouts of one experience layer.
- **Release system and website:** one identity from commit to stores, signed Android builds as `dev.rsxdevelops.reflux`, a Windows ZIP with a source-built LGPL libmpv, a Linux tarball using the distribution's libmpv, and reflux.rsxdevelops.dev.

**Platforms decided for 1.0:** Android phone and tablet and Android TV / Google TV (Google Play, one package), Fire TV on Fire OS (Amazon Appstore, a separate distribution target), Windows and Linux (GitHub releases). Vega OS and iOS were not targets.

## Release

| Item | Value |
| --- | --- |
| Version | `0.9.0-beta.1`, Android `versionCode` 90031, Windows 0.9.31, Linux `0.9.0~beta.1`, channel beta |
| Cut | 2026-11-16, commit `release: 0.9.0-beta.1`: `2113fb5` when released, `43c3932` after the 2026-11-27 rewrite ([commit map](verification/COMMIT-MAP-2026-11-27.md)) |
| Tag | `v0.9.0-beta.1`. On GitHub it points at `2113fb5`; rewritten clones point it elsewhere |
| Release run | 43920389594 (the first attempt, 43918527632, failed because the signing tool compared the certificate in two different spellings; fixed on `main` in `2755062`) |
| Verified by | The workflow's independent job and a second machine: `release.py verify` (5 artifacts), `sha256sum`, `gh attestation verify`, `apksigner`, `aapt2` |
| GitHub | Published as a pre-release on 2026-11-17 |
| Windows ZIP | 106,558,560 bytes, SHA-256 `1ffa087a348ed5ee548b2ec68275ea0998cfb5dda7bfd7ee1f7b7dd3b8c468a2` |
| Linux tarball | 91,882,910 bytes, SHA-256 `56310b3c76e95ee3ebdd8ba270b00d157d309095b6359729d855cf7414ffc14e` |
| Google Play | AAB uploaded by the developer to Closed testing - Alpha; 16 changes sent for review 2026-11-17; Android XR excluded; 178 countries; list "Reflux Beta" |
| Amazon | Live App Test 1, Fire TV only (82 of 101 devices), submitted 2026-11-17 |
| Website | Deployed from `0132021` (CI 44037231454) |

Hosted CI on the release commit: 43911248247, all seven jobs green; release rehearsal 43911248283 green.

The Trakt production Client ID comes from the repository variable `REFLUX_TRAKT_CLIENT_ID`; it was checked by digest in every artifact, and the development ID is in none.

## Milestones

Test counts are those of the day. Environments are kept apart: physical, emulator, virtual machine or container.

| Milestone | Outcome | Closed | Evidence |
| --- | --- | --- | --- |
| Slices and alpha | Desktop slice, watch state and handoff, Android phone and tablet, television, Smart Offline, sources, credentials, `0.9.0-alpha.2` (`3e3a16b8`, versionCode 90002) | 2026-10-08 to 10-20 | 358 to 686 tests; live Jellyfin 12.2.0; Fire TV Stick 4K Plus (physical); emulators; `tools/ci` container |
| M0 Governance and rebaseline | Versioning, release discipline, roadmap rules | 2026-10-17 | 579 tests |
| M1 Accessibility and interaction | Labels, focus, isolation, reduced motion, text size, targets | 2026-11-01 | |
| M2P Playback compatibility and direct play | Capability model, planner, truthful playback report | 2026-11-02 | Real library and generated fixtures on Windows, Linux (virtual), Phone 2a, Pad 7, Google TV emulator, Fire TV. Physical Linux gate waived |
| M3 Navigation and source libraries | One back stack, per-source pages, inclusion apart from connection; Plex | 2026-11-07 | 1,127 tests; emulator instrumented 41 of 41 |
| M4 Visual System 2.0 | Semantic tokens, material tiers, Media Atmosphere (off by default) | 2026-11-07 | 1,157 tests |
| M5 Library depth | Provenance, descriptions, the provider gate, artwork cache | 2026-11-07 | TMDB through fakes only |
| M6 Release engineering, security, legal | Signing, packaging, hardening, legal, the website foundation | 2026-11-08 | 1,203 tests, 0 failed on the final check; release build on devices |
| M7 Release proof, brand, website | Permanent package identity, diagnostics export, source-built libmpv, attestations | 2026-11-09 | CI 42622256663 and release rehearsal 42622256798 green; container 1,166 tests |
| M8 Profiles, navigation, website search | Every viewer-state table keyed by profile; per-account device identity | 2026-11-12 (`212150a`) | Targeted runs; two-account Jellyfin test on 12.4.0 in Docker |
| M9 Navigation and surfaces | The shell by window class; the desktop mini-player | 2026-11-12 (`89075d0`, fixes through `1dbbc11`) | CI 43268926732 green after a rerun of one intermittent test |
| M10 Player 2.0 | One session in three presentations (full, mini, system picture-in-picture); the chrome model | 2026-11-13 (`43f8f5b`, `dbb4840`) | Phone 2a, Pad 7, Fire TV (physical), emulators. The design is now [PLAYER-SPEC.md](../engineering/PLAYER-SPEC.md) |
| M11 Distribution and release surfaces | One release identity to GitHub, both stores and the website | 2026-11-17 | 1,428 tests; release run 43920389594 |
| M12 Qualification and beta | Phase A began 2026-11-16; Phase B's channels submitted 2026-11-17 | Continued in [Beta 2](BETA-2.md) | |
| M13 Release candidate and 1.0 | Never started. Superseded by the later plans ([RC 1 rehearsal](RC1-REHEARSAL.md), [ROADMAP.md](../ROADMAP.md)) | | |

Release engineering was placed at M6 deliberately: what is signed and submitted should be the product as it will ship. Security work was not deferred for it.

Hosted CI's first runs (M7) showed what a developer machine does not: PowerShell splits `-P` arguments on Windows runners, software rendering on a 4-CPU runner is many times slower than a desktop (the tests' one-minute budget), and notices that live 4.5 s of test time expire during waits.

## Earlier numbering

Older documents and verification sections keep the labels they were written with.

The 2026-11-02 milestones after M7, renamed on 2026-11-11: "M8 Beta" became M12; "M9 Release Candidate" and "M10 1.0" became M13; items "moved to M8" were placed in M8 to M12.

The 2026-10-17 roadmap's labels:

| 2026-10-17 | Later |
| --- | --- |
| M0 Rebaseline and governance | M0 |
| M1 Product completeness | Its accessibility baseline is M1; open items moved to later milestones |
| M2P Playback compatibility | M2P |
| M2 Release engineering | M6 |
| M3 Real-world validation | M7 |
| M4 Beta, M5 Beta iteration | M8 Beta, then M12 |
| M6 Release candidate | M9, then M13 |
| M7 Public 1.0 | M10, then M13 |

The roadmap before 2026-10-17 (a Phase 0 to 18 plan) is in Git history only.

## Decisions

Each is in [DECISIONS.md](../decisions/DECISIONS.md) under its date; the ones that shaped Beta 1:

- Fire TV is a 1.0 target of its own (2026-10-17).
- Reflux became GPL-3.0-or-later on 2026-11-19 (a proprietary notice before). Reflux 1.0 is free; donations unlock nothing.
- A Windows ZIP, unsigned, through the beta; signing or the Microsoft Store decided before broad 1.0 distribution (gate G-WIN).
- No Android file is offered outside the stores; debug builds are `dev.rsxdevelops.reflux.debug` (2026-11-15, D1 and D2).
- Trakt is the metadata provider (2026-11-15).
- Casting is not in 1.0 (2026-11-11).
- Profile transfer and sync are Reflux 2.0 (2026-11-11).
- `0.9.0-beta.1` was cut to close M11, and given to selected testers before the whole entry checklist was done (2026-11-16 and 11-17).

The rebaseline of 2026-11-11 is the research behind M8 to M13. Its two parts still referred to are the profile data model (implemented in M8) and the transfer and sync study for 2.0: prefer an encrypted export file first (passphrase key derivation, AES-GCM), then LAN TCP with DNS-SD discovery and QR or short-code pairing over an authenticated key exchange; do not transfer credentials; map items by identity keys and provider IDs, never row IDs; treat a peer device as one more witness of watch state for the existing reconciler. Nearby Connections, Wi-Fi Direct and Wi-Fi Aware were rejected as not cross-platform, WebRTC as too heavy for a LAN.

## Beta season

The policy for the beta (2026-11-17), planned as 17 November to 15 December 2026: feature work pauses; only release-blocking fixes, crashes and data loss, security and privacy corrections, critical playback and platform compatibility defects, and small isolated fixes; each states its regression risk; a new beta only when such fixes justify it. One named exception was authorised on 2026-11-18, the work that became [Beta 2](BETA-2.md). The dates (10 December readiness checkpoint, 15 December release decision) were a plan and were later superseded.

Before a beta could start, the website had to: explain Reflux; show supported platforms; provide or route to the right build; give tester instructions; show known limitations; offer feedback; show privacy and legal information; show the current version and status; work on desktop and mobile browsers; and serve over HTTPS on a stable domain.

The first report of the season was "the Fire TV interface looks slightly zoomed in". The Stick draws the standard 960 x 540 dp television canvas, as the emulator does: it is Reflux's ten-foot sizing, not a defect.

## Verification

The full log is [VERIFICATION-ALPHA-TO-BETA-1.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/history/verification/VERIFICATION-ALPHA-TO-BETA-1.md). On `0.9.0-beta.1` or its tree:

| What | Where | Result |
| --- | --- | --- |
| Release mode on a clean tagged commit, verified independently | Hosted CI and a second machine | Pass |
| Provenance, checksums, cross-surface identity | Second machine | Pass |
| Windows display scaling at 100, 150 and 200 % | Physical Windows, observed by the developer | Pass |
| Windows clean machine: verify, extract, run, replace, remove | Physical, observed by the developer | Pass |
| Android instrumented tests | Nothing Phone (2a), physical, observed by the developer | Pass |
| Not verified | | The Play opt-in link (inactive until approval), the Beta Hub install, any tester but the developer |

The alpha's signed hosted artifacts (run 42622256798, commit `a905f27`) and their SHA-256 values are in the log, "M7: operational closure".

## Known limitations at release

- Testers: the developer only; Play's 12-tester, 14-day clock had not started.
- Windows builds unsigned (SmartScreen may warn).
- Physical Linux not verified; the gate was waived at M2P. No physical Google TV.
- Watch Next on Google TV needs Google's certification; Fire TV has no home-screen row (Amazon's needs a content catalog).
- Predictive back was verified on the Phone 2a only; TalkBack was not driven at M10; a held seek on a real remote was not tried.
- No screen reader walk on desktop (depends on the toolkit); Wayland was not exercised on a compositor.
- HDR output on the desktop is not claimed.

## Beta 1 entry checklist

As it stood on 2026-11-16. Open boxes were not carried forward as they stand; what 1.0 needs is in [ROADMAP.md](../ROADMAP.md) and [RELEASE.md](../release/RELEASE.md#release-checklist-every-build-given-to-anyone-outside-ci).

| Item | State |
| --- | --- |
| Every V1 item done or decided out | Open |
| Reflux's terms and third-party notices in the repository | Done 2026-11-19 |
| Legal review done or each item decided | Open |
| About page with version, copyright, licences, attribution, privacy and support links | Partly (links waited for the website) |
| Signed Android release with R8, upgrade from the last alpha keeping data | Open |
| Fire TV devices inspected and the release build run on them | Open |
| Windows ZIP and Linux tarball installed, updated, removed on clean machines | Open |
| Metadata provider decided; production ID set and one live lookup | Done 2026-11-15 and 11-16 |
| Physical phone, Google TV or Android TV, Fire TV and controller verified | Open |
| CI green including Android | Done (43911248247) |
| Play closed track and Amazon testing set up | Done 2026-11-17 |
| Website meets the ten conditions, with demo video, signup, instructions, changelog, support | Open |
| Feedback path in the app on every platform | Open |
| Changelog entry, release commit and tag | Done |

The 1.0 acceptance criteria written with the milestone roadmap (fifteen, later extended) are now [V1.0.md](../roadmap/releases/V1.0.md#criteria).

## Plans and research from the period

Ideas recorded then and not commitments now; the current scope is the [Beta 4 programme](BETA-4.md).

- **V1.x candidates** (2026-11-11): casting; collections; library diagnostics; downloads with the app closed; background audio; sidecar files on Android 13+ televisions; multi-part and disc structures; Emby and DLNA; Linux credentials without a Secret Service; Plex Home user choice; a guest mode; a television mini-player; a collapsible sidebar; "Open with Reflux"; a desktop update check; signed apt and rpm repositories.
- **Later:** a Vega OS client; 2.0's transfer and sync; recommendations and natural-language search; an integration interface for other applications (the seams: semantic actions, one playback session, the profile as identity boundary, launcher links that carry their profile); advanced picture and subtitle controls; a possible paid tier that takes nothing from 1.0 (nothing decided); iOS.
- **Demo video:** 60 to 90 s, captioned, from real builds over the Blender open films; shots: add a folder, the library filling, a film's page, play, mini-player while browsing, resume on a phone, a television by remote, a controller, offline, where to get it. Never a feature that does not exist, never commercial titles.
- **Beta programme:** about 15 to 20 testers chosen for coverage. The operating texts are in [BETA.md](../release/BETA.md).

## Lessons still in force

- No version, `versionCode` or checksum is typed twice: each link of the chain is a tool step.
- A signer check must be rehearsed with a pinned signer, not only unpinned.
- A store's automatic checks and a real submission find what rehearsals cannot; record each console's state by reading it back.
- A test that crosses the test clock and the wall clock is intermittent; record both runs rather than weakening it.
- An emulator or container result is never reported as a device result.

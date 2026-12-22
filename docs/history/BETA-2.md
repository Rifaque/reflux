# Beta 2 (`0.9.0-beta.2`): the historical record

**Historical.** Beta 2's scope, phases, release and testing, 2026-11-18 to 2026-11-22. It is not a current plan. Current status is [ROADMAP.md](../ROADMAP.md).

It replaces Beta 2's register and phase records (Phases 1 to 4), the Phase 4 handoff and BETA.md's Beta 2 sections. The originals are in Git at `37ce4450`. Each issue's evidence is in the [tracker](../BETA-BUG-TRACKER.md); each run is in [VERIFICATION.md](../verification/VERIFICATION.md). The adaptive keyboard's design is [KEYBOARD.md](../product/KEYBOARD.md).

## Contents

[Scope](#scope) · [The three phases](#the-three-phases) · [Phase 1](#phase-1-reliability-security-data) · [Phase 2](#phase-2-controller-focus-interaction-haptics) · [Phase 3](#phase-3-media-experience) · [Phase 4](#phase-4-release-preparation) · [Verification matrix](#verification-matrix) · [Gate](#the-gate) · [Release](#release) · [Testing](#testing) · [Carried to Beta 3](#carried-to-beta-3) · [Lessons](#lessons-still-in-force)

## Scope

Authorised on 2026-11-18 as an exception to the beta season's fix-only rule, split on 2026-11-19 into three phases each accepted by the developer, and frozen on 2026-11-20. Acceptance criteria the developer set on 2026-11-19 and that still hold: phone and tablet interface haptics off by default (opt-in); statistics off, informed opt-in, nothing sent before it, no third-party SDK without review.

| Area | What testers got |
| --- | --- |
| Playback | Trickplay scene previews (Jellyfin, Plex); right-stick scenes; the Android frozen-frame fix; Linux under any numeric locale and on Wayland; multi-monitor controls on Windows; truthful resolution and HDR |
| Controllers and navigation | One controller contract; Media Quick View on X; Y to the navigation; LT hides hints; the mini-player's RT; Home and See all focus fixes; rumble on, touch haptics off (rumble became off by default on 2026-11-30) |
| Search and typing | Redesigned Search; the adaptive keyboard; title completions; Backspace never navigates |
| Home | A featured title; pull to refresh; much faster search on large libraries |
| Profiles and privacy | Last-used profile; Switch profile and Log out; PIN-protected deletion; Forgot PIN; statistics validated off |
| Sources and stability | One Jellyfin server at several addresses; orphaned favorites removable; the Windows controller-reconnect crash fixed; the Linux libmpv hint |

Deferred by the developer: F-003 video haptics (no release), B-056 (a later beta), B-027, B-038, B-040 (V1.1 at the time); F-005 and F-P1 unassigned.

## The three phases

| Phase | Content | Accepted |
| --- | --- | --- |
| 1 | Reliability, security, data integrity, telemetry consent groundwork, performance baselines | 2026-11-19 |
| 2 | Controller, focus, interaction, text input, haptics | 2026-11-20 |
| 3 | Media experience, discovery, Trickplay, Quick View, the featured hero, Atmosphere, the adaptive keyboard, profile entry, final performance | 2026-11-20 |

Features numbered then: F-P1 (sidebar to icons), F-P2 (Y toggles the sidebar), F-P3 (Media Quick View), F-P4 (the adaptive keyboard).

## Phase 1: reliability, security, data

| # | Work | Result |
| --- | --- | --- |
| 1 | B-018, a PIN-protected profile could be deleted without its PIN | Fixed; 9 tests |
| 2 | B-001, a new film's sound over the previous film's frozen picture (Android) | Fixed; the on-device test fails on the old code and passes on the Pad 7, Phone 2a, Fire TV Stick 4K Plus, Google TV emulator |
| 3 | B-031, libmpv refused to start under a non-C numeric locale (Linux) | Fixed; WSL2 and four distribution containers, then the Ubuntu 26.04 VM under `en_US.UTF-8` and `de_DE.UTF-8`. Physical Linux pending |
| 4 | B-003, a second address of one Jellyfin server replaced the first | Fixed with fake servers and the real library; a live two-address server was never available |
| 5 | B-033, B-024, B-005 | A removed source's favorite removable; a version's name no longer shown beside probed resolution as fact; scanning sign over the heading fixed |
| 6 | B-006, local search | Fixed for local search and listings |
| 7 | Statistics | Consent, no-transmission and schema tests; nothing sent; no SDK |
| 8 | Performance baselines | Desktop before and after (packaged, 7 runs); Android release cold starts on Phone 2a, Pad 7, Fire TV, Google TV emulator |
| 9 | B-026 | Not reproduced in 19 packaged runs; not explained |
| 10 | Linux libmpv | Not bundled, by finding (later reinforced by the licence decision); the hint improved |

At completion: Verified B-001, B-033; Fixed B-018, B-003, B-024, B-005, B-031; Not Reproduced B-026; Investigating B-006, B-041; F-004 foundation done.

## Phase 2: controller, focus, interaction, haptics

Accepted and closed on 2026-11-20 with 1,575 tests, 0 failures, 25 skipped, Android lint included.

Fixed after the developer's walks: B-002 (controls window scale on a 150 % monitor; Java2D's Direct3D pipeline is off on Windows), B-050 (crash when a controller reconnected; the joystick API is asked only for non-XInput controllers, once devices settle), B-051 to B-055, B-054, F-P2, F-002 revised (controller feedback on by default on Windows and Linux at the time), B-057 (Search redesign), B-058 (Linux Wayland video covering the controls), B-059, B-060.

### Interaction contract

Written in Phase 2 and held in code; the current statement is [INPUT_MODEL.md](../product/INPUT_MODEL.md).

1. **Event priority:** the active text editor (every key that types or edits; on the Reflux keyboard its D-pad and buttons), then the active modal (gate, folder picker, offline sheet, Confirm pane, keyboard; Back closes it, shortcuts and Menu do nothing), the focused control, the destination, and last the global shortcuts. Exceptions: Escape or cancel in a focused field only releases the field; Up and Down leave a one-line field; Ctrl+1 to 6 stay global; media keys always reach what plays.
2. **One way to say "typing":** a field reports its own focus; no screen sets `textInputActive`.
3. **Text entry by input:** touch uses the system keyboard, a physical keyboard types straight in, a controller or remote uses the Reflux keyboard on every form factor, a mouse clicks the field.
4. **Focus:** Compose's directional search, with custom rules only where it demonstrably fails, each named in code and tested.
5. **Restoration:** returning to a page restores focus and scroll.
6. **Back** has one derivation (`AppState.backRoute`): keyboard, text field, panel, player, then the stack.
7. **Modality** decides what is shown, never what works; every input works at every moment.
8. **Hints** name an action only where it is available, in the controller's own terms.

### Haptics

Everything felt goes through one place (`Haptics`; F-001, F-002), which enforces the viewer's choices: interface haptics on a phone or tablet are off until turned on, and nothing reaches the vibrator by any route while off. Controller feedback was on by default at Phase 2 and off by default from 2026-11-30 (F-006).

**Forgot PIN, by platform** (DECISIONS.md, 2026-11-19): Keep profile changes nothing; Reset profile erases the profile's protected data and PIN after a warning and a second confirmation. Where the system can confirm the device's owner, a third choice removes the PIN and keeps everything. Reflux never collects or sees what is entered.

| Platform | Route | Outcome |
| --- | --- | --- |
| Android phone and tablet | The platform `BiometricPrompt` (Android 11+: strong biometric or device credential; Android 10: device credential) | Offered |
| Android TV, Google TV, Fire TV | No reliable screen lock and no biometric | Keep or Reset only |
| Windows | Windows Hello's verifier is WinRT and needs COM activation through JNA with no projection; `CredUIPromptForWindowsCredentials` would make Reflux handle the password | Not implemented |
| Linux | polkit needs a policy file the portable tarball cannot install without root; PAM would mean collecting the password | Not offered |

**Statistics provider (F-004).** Aptabase was evaluated: no Kotlin Multiplatform SDK, but a plain HTTP ingestion API that Reflux's own transport could call; open source and self-hostable; no device identifiers, but its server counts users by a daily-salted hash of IP address and User-Agent. **Not selected** (the developer, 2026-11-19): that hash is a trade-off not accepted for this beta. Statistics stay off, nothing is transmitted from any build, and the groundwork (closed schema, consent off by default, disabled transport) is kept. Any later provider needs approval of provider and region, event contract and retention, then PRIVACY.md, the website and both stores' questionnaires, before anything is sent.

Accepted limitations: B-056 deferred; DualSense not applicable (none available); Linux verified in the Ubuntu VM, no physical Linux and no physical Linux controller; the Phone 2a Search walk was interrupted (emulator completed it); no physical Google TV.

## Phase 3: media experience

Accepted and formally closed on 2026-11-20 after the developer tested the final build by hand.

| Area | Done |
| --- | --- |
| Profiles | B-016, B-017 verified; B-066 fixed |
| Playback | B-030 Trickplay and B-029 right-stick scenes verified; B-068 fixed |
| Navigation | F-P3; B-042, B-071, B-072, B-073 verified; B-067 fixed |
| Typing | The adaptive keyboard, B-064, B-065 fixed |
| Home and look | B-014, B-028, B-062, B-069 fixed |
| Desktop | B-063 (Linux scale) and B-070 (Steam artwork) fixed with limits |
| Checkpoints | B-041 compared with Phase 1, no regression where comparable; F-004: nothing can be sent |

Commits (branch `open-source-gpl`, hashes before the rewrites): `dcef9fb`, `b2af2b7`, `c32f50c`, `83c8ef6`, `2dcc967`, `9bb69e9`, `da08741`, `03b4ec2`.

**Final verification was not completely green:** `:ui:jvmTest :core:jvmTest` ran 941 tests with 2 failures, both `SourcesUiTest` timeouts under the full run (11 of 11 alone), registered as B-074. The last full check before B-071 to B-073 had 1,647 tests, 0 failures, 26 skipped. Real-window desktop tests were not run.

Physical: Windows (controller and mouse walks, the developer's test of the final build), Pad 7 and Fire TV walks. Virtual: Linux in the Ubuntu 26.04 VM, Google TV and phone emulators, a Jellyfin test server in a container. Not done: physical Linux, Steam, the Phone 2a after the last changes, a Plex server with previews. B-064 to B-069 have no separate confirmation from the developer. The desk keyboard shows an extra ISO `<` key on a US Linux layout.

## Phase 4: release preparation

Documentation reorganisation, roadmap, store assets, website and release infrastructure, with no product behaviour change. Assessment on 2026-11-21: ready with known risks (B-061; no hosted CI on the branch yet; emulator store captures; physical Linux, Steam and a physical Google TV unverified; Windows unsigned). The release process was rehearsed end to end with a dry-run key (APK, AAB, Windows ZIP, Linux tarball, libmpv source, `SHA256SUMS`, manifest, provenance).

## Verification matrix

What each item had to be verified on: the Windows 11 PC (physical) for desktop, packaged and window behaviour; the Xiaomi Pad 7 and Nothing Phone (2a) (physical) for touch; the Fire TV Stick 4K Plus (physical) for remotes and Fire OS; the Google TV emulator for Android TV; the Ubuntu 26.04 VM for a Linux desktop, WSL2 and containers for Linux builds and clean distributions; a disposable Jellyfin server for server behaviour. Controllers: a GameSir G7 Pro on Windows; no DualSense.

## The gate

Beta 2 was built only when: Phases 1 to 3 implemented, tested, platform-verified and accepted; the tracker reconciled; no open release blocker; the full checks green locally and on hosted CI; cross-platform validation; the developer's review and approval; the developer's authorisation of the version; release notes from the changelog; and the build through the release workflow. All held on 2026-11-22.

## Release

**The held attempt (2026-11-21).** `0.9.0-beta.2` was authorised and the promotion commit `ecce561` made, then held because hosted Linux CI failed `DownloadsUiTest` deterministically: the first Right on the Downloads page was lost on Linux timing (B-076, traced to `77b994c`). The developer chose to fix before tagging.

**Released 2026-11-22.**

| Item | Value |
| --- | --- |
| Version | `0.9.0-beta.2`, versionCode 90032, Windows 0.9.32, Linux `0.9.0~beta.2` |
| Fixes before the tag | B-076 (focus, with its regression test), B-078 (three window tests), B-079 (Linux CI limit 75 minutes; parallel test JVMs tried and reverted) |
| Commit and tag | `ff98a0d` (`c030754` after the 2026-11-27 rewrite), annotated `v0.9.0-beta.2`; GitHub's tag keeps `ff98a0d`. `main` fast-forwarded `044c8f0..ff98a0d` |
| CI | 44994139313, every job green. Local full check 1,651 tests, 0 failures |
| Release run | 44999770048, five jobs green, draft verified on another OS |
| Checked by hand | `release.py verify` (5 artifacts; 3 public), `SHA256SUMS`, `apksigner` (signer `288c3810…3b1370`), `aapt2`, `gh attestation verify` on all five |
| GitHub | Immutable pre-release; record `release/published/0.9.0-beta.2.json` |
| Amazon | Live App Test 1, 90032, Fire TV only (83 devices), DRM No, submitted 2026-11-22 |
| Google Play | Not uploaded that day (the upload tool's size limit); the developer uploaded it, and Beta 2 was on Closed testing - Alpha from 2026-11-22 |
| Website | `main` `b7d5ba2` with the record, deployed |

## Testing

From 2026-11-22 on desktop and Fire TV, on Android when the bundle reached Play. Reports to support@rsxdevelops.dev; blockers before any new build, criticals in the cycle, the rest to Beta 3; no features. Release artifacts are preserved outside the repository in the developer's release archive (18 files, 462 MB, with their checksums).

## Carried to Beta 3

B-061 (Skia crash after a Direct3D failure on Windows), B-074 and B-044 (tests), B-056 (deferred), B-022 (Windows start-up), B-063 limits, B-070 (never applied in Steam), B-077, B-080, B-081, B-083 and B-102 (Linux dock icon), B-084 (Linux player in two windows), B-088 (Android small picture), B-089, B-090, B-094 to B-096, B-101, B-103. Their later states are in [Beta 3](BETA-3.md) and the [tracker](../BETA-BUG-TRACKER.md).

## Lessons still in force

- A UI test can fail deterministically only on a slower or differently timed machine; hosted CI is part of the gate.
- A version once tagged is never rebuilt with other contents.
- Parallel UI test JVMs were less reliable than a longer limit (later replaced by sharding).
- Every release is verified from the published files, not from the build folder.
- Findings from walking the app by hand come from real hardware: keep a controller walk in every interaction phase.

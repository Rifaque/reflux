# Repository baseline

The state of the repository when the planning of the expanded 1.0 began, 2026-12-13. Facts read from the repository and from GitHub that day; later changes do not update this file.

## Identity

| Fact | Value |
| --- | --- |
| Repository | `github.com/Rifaque/reflux`, GPL-3.0-or-later |
| Starting commit | `97617b7` on `rc-1` (equal to `origin/rc-1`); working tree clean, no stash |
| Planning branch | `planning/v1-completion-stage-1`, made from that commit |
| Other branches | `main` and `beta-3`, both at `d034c05`, 142 commits behind `rc-1`; `rehearsal/1.0.0-rc.1` (local only, its own worktree), left untouched |
| Declared version | `reflux.version=1.0.0-rc.1` in `gradle.properties` on `rc-1`, with its changelog heading dated 2026-12-11 |
| Last published build | `0.9.0-beta.3`, tag `v0.9.0-beta.3` on `7113a04` (2026-12-02): Play closed testing, Amazon Live App Testing, a GitHub pre-release |
| `1.0.0-rc.1` | Prepared and rehearsed, **never tagged, never published**. Part 7's candidate (run `48641121371`, `77f4aac`) is historical evidence |
| Hosted CI on the starting commit | CI run `48991396220` and the release rehearsal `48991396178`, both successful (2026-12-12) |

The planning branch starts from `rc-1`, not `main`, because `rc-1` holds the current code and the roadmap; `main` still shows the repository as Beta 3 left it.

## Release context

RC 1 has nine parts. Parts 1 to 8 (and 8.10) are closed, several with recorded limitations; Part 9, final readiness and publication, is planned and not started, and is outside this programme's first stage ([RC 1](../../../history/RC1-REHEARSAL.md), [Part 9](../../../history/RC1-REHEARSAL.md#part-9-never-started)). Their results, evidence and verdicts stand as written.

How the expanded scope and RC 1 fit together was open when this was written. It was decided later the same day: the scope is Beta 4's, on the branch `beta-4`, and RC 1 becomes a later programme ([D-43 to D-47](DECISIONS.md#decisions)).

## Modules and tests

Kotlin lines of production code and test classes (`*Test.kt`), counted from the tracked files at `97617b7`.

| Module | Production lines | Test classes | Holds |
| --- | --- | --- | --- |
| `core` | 7,451 | 36 | Contracts and pure logic: identity, playback planning, versions, watch rules, search, input, offline planning |
| `library` | 6,627 | 35 | The SQLite library, scans, metadata, collections, Home, profiles, downloads, connections |
| `design` | 990 | 3 | Tokens, roles, motion, adaptive layout |
| `ui` | 19,777 | 96 | Every screen and the player's controls, shared by all shells |
| `sources/jellyfin`, `plex`, `smb`, `webdav`, `local` | 3,430 | 20 | Source adapters |
| `metadata/trakt` | 580 | 1 | The metadata provider |
| `playback/mpv` | 1,419 | 8 | libmpv engine, probe, capabilities |
| `desktop/engine` | 1,098 | 22 | Desktop wiring, credential stores, displays |
| `desktop/app` | 5,598 | 49 | The Windows and Linux shell |
| `android/app` | 4,043 | 11 unit, 35 on-device | The Android, Android TV and Fire TV shell |
| `tools/cli` | 327 | 1 | Developer CLI |
| `website` | 3,607 (JSX, JS, CSS, JSON) | Node tests and five page checks | The public site |

**Baseline run** on the starting commit, Windows 11 development machine, 2026-12-13: `./gradlew :core:jvmTest :library:jvmTest --rerun`, successful: `core` 401 tests, `library` 301 tests with 1 skipped (the performance fixture, which needs `-Preflux.perf=true`), no failures. Nothing else was run locally; the rest is the hosted run above. No window test, device test or packaged build was run, because the desktop and devices were not to be driven.

## Database and settings

SQLDelight schema `Library.sq` with migrations `1.sqm` to `7.sqm`. A viewer's preferences are in `profile_setting`, the device's in `setting`.

## Documents

The authority of each document is the table in the repository's [README](../../../../README.md#documentation). What matters here:

| Document | Role in this programme |
| --- | --- |
| [ROADMAP.md](../../../ROADMAP.md) | Still the one statement of product status |
| [V1.0.md](../../releases/V1.0.md) | The seventeen criteria, kept as written and extended by this programme |
| [V1.1](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) to [V1.5](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) | Their scope moves to 1.0; the files stay as the record of what was planned ([absorption](V1X-ROADMAP-ABSORPTION.md)) |
| [DECISIONS.md](../../../decisions/DECISIONS.md) | The decision log; the scope decision is recorded there |
| [BETA-BUG-TRACKER.md](../../../BETA-BUG-TRACKER.md) | Every issue's state; its IDs are kept |
| [VERIFICATION.md](../../../verification/VERIFICATION.md) | What was run |

## Contradictions found at the start

| Where | What | Resolved by |
| --- | --- | --- |
| ROADMAP.md, "Where Reflux is" | "The version is still `0.9.0-beta.3`", while `rc-1` declares `1.0.0-rc.1` (the published build is Beta 3) | Reworded |
| ROADMAP.md | "RC 1 is in seven parts" beside nine; "Part 8 … in progress" in the path table beside "complete" elsewhere; a sentence repeated | Corrected |
| roadmap/README.md | Part 8 "(in progress)" | Corrected |
| V1.4.md | "Home's rows are fixed by `Library.home()`", "Not implemented" | Superseded: since RC 1 Part 2 each profile can hide and reorder Home's rows (`HomeLayoutScreen`, `HomeLayout`) |
| V1.2.md | "Subtitles' size and look … cannot be adjusted", Planned | Superseded: `SubtitleStyle` since RC 1 Part 2 |
| V1.3.md | "No `.rpm` is planned"; Flatpak "research first" | Superseded by RC 1 Part 8 (an RPM and an Arch package exist; Flatpak evaluated, not delivered) |
| README.md, "Documentation" | RC 1 "Parts 1 to 4 closed … Part 5 … planned" | Corrected |
| AGENTS.md | "RC 1 in two parts"; "V1.1, V1.2, V1.3, V1.5, V2.0" as the plan after 1.0 | Corrected |
| `website/src/roadmap.js` | Shows 1.0 as adding no features, and 1.1 to 1.5 as separate versions | **Not changed here:** it is website source, and this stage changes no production source. It is the first item of the website's implementation ([WEB-14](FEATURE-INVENTORY.md#web-website)). The published site is built from `main` and is unaffected |

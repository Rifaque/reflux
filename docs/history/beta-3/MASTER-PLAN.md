> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Beta 3 master plan

The central document of the owner's Beta 3 bug-remediation programme (entered 2026-11-29, Phase 0). A session that reads this file and what it links to needs no earlier conversation.

| Document | What it holds |
| --- | --- |
| [PHASE-STATUS.md](PHASE-STATUS.md) | **Where the programme stands**, open decisions, the next permitted action |
| [CLAUDE-EXECUTION-PROTOCOL.md](CLAUDE-EXECUTION-PROTOCOL.md) | How every phase is carried out: stages, evidence, agents, blockers, commits, commands |
| [PERSONAL-BUG-REGISTER.md](PERSONAL-BUG-REGISTER.md) | B2-001 to B2-019 in full: the owner's words verbatim, findings, work records |
| [REPOSITORY-ISSUE-CROSS-REFERENCE.md](REPOSITORY-ISSUE-CROSS-REFERENCE.md) | The tracker's B-IDs in or near the scope, mapped to B2 issues and phases |
| [GROUP-A-PLAN.md](GROUP-A-PLAN.md), [GROUP-B-PLAN.md](GROUP-B-PLAN.md), [GROUP-C-PLAN.md](GROUP-C-PLAN.md) | Per group: analysis, order, risks, methods, acceptance matrix, gate |
| [PHASE-1](PHASE-1-EXECUTION-SPEC.md), [PHASE-2](PHASE-2-EXECUTION-SPEC.md), [PHASE-3](PHASE-3-EXECUTION-SPEC.md), [PHASE-4](PHASE-4-EXECUTION-SPEC.md) specifications | Per phase: the executable specification |
| [PHASE-4-RELEASE-PLAN.md](PHASE-4-RELEASE-PLAN.md) | Release preparation in detail |
| [ACCEPTANCE-TEST-MATRIX.md](ACCEPTANCE-TEST-MATRIX.md) | Platforms, methods, evidence required |

**Authority.** Issue status of B- and F-entries: the [tracker](../../BETA-BUG-TRACKER.md). Issue status of B2-entries: the register. Programme state: PHASE-STATUS.md. Releases and versions: [RELEASE.md](../../release/RELEASE.md), [VERSIONING.md](../../release/VERSIONING.md), [BETA.md](../../release/BETA.md). The owner's later instructions override all of them.

## Objective

Finish Beta 3 by resolving all known bugs systematically and validating the resulting application, then bring it to the point where the owner can release it.

## Scope

1. The 19 personal issues B2-001 to B2-019.
2. The related tracker issues the owner named (36 B-IDs, below).
3. Complete end-to-end verification and release readiness (Phase 4).

### Scope exclusions

| Item | Why |
| --- | --- |
| B-056 (blank on closing the mini-player) | Deferred by the owner to a later beta |
| F-003 (video-synchronised haptics) | Deferred by the owner, no release assigned |
| F2-001 to F2-007 (the owner's personal feature backlog) | Not part of this programme; their content is not in the repository |
| B-027, B-038, B-040 | Planned for V1.1; not to be implemented without the owner |
| F-005 (mapping customisation), F-004 (statistics beyond the validated off state) | Unassigned; carried by design |
| B-022, B-041 (start-up and performance audits) | Not named in scope; only regressions against them are checked |
| Features, refactoring, dependency upgrades, CI restructuring not required by an issue | AGENTS.md; CI-PERFORMANCE-AUDIT.md's S1 waited for B-106; done before it by the owner's decision (OD-20) |

None is pulled in without the owner's explicit authorisation. A phase that meets one while testing records it and leaves it.

## Programme structure

| Phase | Content | Starts when |
| --- | --- | --- |
| 0 | Preparation and planning (documents only) | Done when PHASE-STATUS.md says so |
| 1 | **Group A**: reliability, connectivity, playback, data integrity | The owner reviews Phase 0 and gives the Phase 1 prompt |
| 2 | **Group B**: controller, keyboard, focus, navigation, accessibility | Phase 1's exit gate met, and the owner's Phase 2 prompt. (**Complete**, 2026-12-01: [status](PHASE-STATUS.md)) |
| 3 | **Group C**: visual quality, performance, desktop integration, test reliability | Phase 2's exit gate met, and the owner's Phase 3 prompt. (**Accepted**, 2026-12-02, under the owner's delegation: [closeout](PHASE-3-CLOSEOUT-AND-REPOSITORY-HANDOVER.md)) |
| 4 | Complete verification, regression, release readiness | Phase 3's exit gate met, and the owner's Phase 4 prompt |

Strictly sequential. Within each remediation phase the same five steps, in order, per issue: research and investigation; deep reasoning and solution selection; implementation; autonomous acceptance testing; regression testing and phase closure. They are never merged into one coding exercise. No phase starts itself.

## The personal issues

Full entries: the [register](PERSONAL-BUG-REGISTER.md).

| ID | Issue | Priority | Group | Phase | Nearest tracker entries |
| --- | --- | --- | --- | --- | --- |
| [B2-001](PERSONAL-BUG-REGISTER.md#b2-001) | Windows taskbar shows a long description | Low | C | 3 | none |
| [B2-002](PERSONAL-BUG-REGISTER.md#b2-002) | Ubuntu VirtualBox audio unreliable | High | A | 1 | none |
| [B2-003](PERSONAL-BUG-REGISTER.md#b2-003) | CachyOS video blurry; controls a detached translucent layer | High | A | 1 | B-084, B-099, B-092 |
| [B2-004](PERSONAL-BUG-REGISTER.md#b2-004) | Jellyfin Continue Watching not synchronised across devices | High | A | 1 | B-080 (neighbour) |
| [B2-005](PERSONAL-BUG-REGISTER.md#b2-005) | Ubuntu mini-player video corners | Medium | A | 1 | B-084, B-100 |
| [B2-006](PERSONAL-BUG-REGISTER.md#b2-006) | Ubuntu player tooltips behind the video | Low | A | 1 | B-084, B-058 |
| [B2-007](PERSONAL-BUG-REGISTER.md#b2-007) | Windows mini-player background corners while scrolling | Medium | C | 3 | B-002; not B-056 |
| [B2-008](PERSONAL-BUG-REGISTER.md#b2-008) | SQLite snapshot write conflicts | High | A | 1 | none open |
| [B2-009](PERSONAL-BUG-REGISTER.md#b2-009) | Controller Sources/Menu button toggles the sidebar | Medium | B | 2 | F-P1, B-091 |
| [B2-010](PERSONAL-BUG-REGISTER.md#b2-010) | Quick View 5–6 s on large series | Medium | C | 3 | B-082 |
| [B2-011](PERSONAL-BUG-REGISTER.md#b2-011) | Linux dock icon and branding | Low | C | 3 | B-083, B-102 |
| [B2-012](PERSONAL-BUG-REGISTER.md#b2-012) | Android playback tiny, black on four sides | Medium | A | 1 | B-088 |
| [B2-013](PERSONAL-BUG-REGISTER.md#b2-013) | Complete Xbox-style keyboard redesign | High | B | 2 | B-085 |
| [B2-014](PERSONAL-BUG-REGISTER.md#b2-014) | Dedicated compact PIN keypad | Medium | B | 2 | B-086 |
| [B2-015](PERSONAL-BUG-REGISTER.md#b2-015) | Trackpad scrolling lacks momentum | Medium | B | 2 | none |
| [B2-016](PERSONAL-BUG-REGISTER.md#b2-016) | Jellyfin wrongly reported disconnected at start-up | High | A | 1 | B-003 |
| [B2-017](PERSONAL-BUG-REGISTER.md#b2-017) | Controller scrolling cuts off card labels | Medium | B | 2 | B-009 |
| [B2-018](PERSONAL-BUG-REGISTER.md#b2-018) | Home cannot reliably receive focus from the sidebar | Medium | B | 2 | B-008, B-072 |
| [B2-019](PERSONAL-BUG-REGISTER.md#b2-019) | Continue Watching thumbnail scaling | Medium | B | 2 | B-009, B-042 |

Group A has 8, Group B 7, Group C 4: 19.

## The tracker issues in scope

Mapped one by one in the [cross-reference](REPOSITORY-ISSUE-CROSS-REFERENCE.md).

| Group | Tracker IDs |
| --- | --- |
| A (Phase 1), 10 | B-003, B-061, B-080, B-081, B-084, B-088, B-094, B-099, B-100, B-104 |
| B (Phase 2), 12 | B-007, B-008, B-009, B-010, B-025, B-042, B-085, B-086, B-090, B-091, B-095, B-096 |
| C (Phase 3), 14 | B-044, B-074, B-077, B-079, B-082, B-083, B-089, B-097, B-101, B-102, B-103, B-105, B-106, B-107 |

The owner's prompt names B-104 under both Group A and desktop performance; it has **one owner, Phase 1**, because it changes the Linux player's engine options.

## Subsystem ownership

One phase owns each subsystem; another phase needs it only through a recorded handoff.

| Subsystem | Main files | Owner | Others |
| --- | --- | --- | --- |
| Library database, transactions, pipeline | `library/.../LibraryDatabase.kt`, `Library.kt`, `LibraryPipeline.kt`, `MetadataSync.kt`, `PlanApplier.kt`, `WatchSync.kt` | Phase 1 | Phase 3 measures only |
| Jellyfin adapter, endpoints, watch reconciliation | `sources/jellyfin`, `core/net/EndpointSelector.kt`, `core/watch` | Phase 1 | — |
| Linux renderer and fallback | `LinuxGlVideo.kt`, `SkikoGl.kt`, `MpvGlRender.kt`, `LinuxVideoShape.kt`, `VideoCutouts.kt`, the Linux branches of `Main.kt` and `DesktopPlatform.kt` | Phase 1 | Phase 3 must not edit |
| libmpv engine options | `playback/mpv` (product code) | Phase 1 | Phase 3: B-077 is test code only |
| Android video layer | `MainActivity.VideoLayer`, `Media3Player.kt` | Phase 1 | — |
| Focus, cards, scrolling into view | `Focus.kt`, `Artwork.kt`, `HomeScreen.kt`, `BrowseScreen.kt`, `RefluxApp.kt` | Phase 2 | Phase 1 does not edit; `Controls.kt` for B2-006 only |
| Keyboard, PIN, text entry, input mapping | `RefluxKeyboard.kt`, `Keyboard*.kt`, `TextEntry.kt`, `InputMapping.kt` | Phase 2 | — |
| Windows surface corners, Windows overlay | `SurfaceCorners.kt`, `VideoOverlay`, the Windows branch of `Main.kt` | Phase 3 | B-061's window path: Phase 1, by handoff |
| Packaging metadata, desktop identity | `desktop/app/build.gradle.kts`, `LinuxDesktopEntry.kt`, `LinuxWindowClass.kt` | Phase 3 | Phase 4 verifies |
| `AppState.kt` | start-up, refresh, availability (Phase 1); dispatch and navigation (Phase 2); construction order, B-106 (Phase 3) | As listed | Keep edits local; read the earlier phase's handoff |
| Tests and CI | fixtures, window harness, workflows | Phase 3 | Any phase adds its own tests; none restructures suites |
| Release configuration | workflows, versions, stores, website records | Phase 4 | Owner only for publishing |

## Dependencies between issues

```text
B2-008 (database) ──┬─> B2-016 (start-up state) ──> B2-004 (cross-device progress)
                    └─> B2-010 re-measure (Phase 3)
B-003 (read first) ───> B2-016
B2-003 ─ B2-005 ─ B2-006 ─ B-084/B-099/B-100/B-104   one Linux renderer, one implementer
B2-012 ─ B-088                                        one Android investigation
B2-016 ──(Home's start-up states)──> B2-018 (Phase 2)
B2-018 ──> B2-017 ─ B2-019                            one focus and card implementer
B2-013 ─ B2-014 ─ B-085/B-086/B-087                   one keyboard implementer
B-106 ──> any test-suite restructuring (S1; done first, OD-20); B-044 ─ B-107 (the same clock pattern suspected)
Phase 1 Linux work ──> B2-007 (Windows corners), B2-011 (packaged archive)
```

**Phase ordering's reason:** data and connectivity faults make UI symptoms (an empty or disconnected Home changes where focus can go), so they go first; focus and layout next; Windows-only visuals, measurements and test reliability once the code under them has settled; release verification last.

## Required workflow, agents, acceptance, blockers

[CLAUDE-EXECUTION-PROTOCOL.md](CLAUDE-EXECUTION-PROTOCOL.md) defines them. Its essentials:

- Investigate and prove a cause, compare solutions, define tests, only then implement, then accept, then close.
- Every issue records eight evidence kinds separately: implemented in source, automated, VM or container, emulator, physical, integrated, packaged, released and accepted.
- Agents may investigate and test in parallel; writing to a subsystem is serial; the coordinator integrates.
- A blocker is declared only after the protocol's seven steps. A physical dependency stays pending and is never counted as passed.

## Autonomy

Sessions do as much as reasonably possible without the owner: code, history, tests, reproduction, emulators, VMs, containers, available devices, stress and failure injection, documents, local commits. They do not do without the owner: anything CLAUDE.md reserves (pushes, merges, versions, tags, publishing, consoles), use of a desktop or device that may be in use, and reserved decisions ([PHASE-STATUS.md](PHASE-STATUS.md#owner-decisions-and-inputs-needed)).

## Relation to the testing freeze

**Lifted by the owner on 2026-11-29** (DECISIONS.md of that date): Phase 1 may be developed within Group A's scope. What this section said before:

[BETA-3-TESTING.md](../release/BETA-3-TESTING.md) and CLAUDE.md pause development on `beta-3` from 2026-11-27. This programme is development. Phase 0 changes documents only. **The owner's Phase 1 prompt is taken as lifting the freeze for that phase's scope only if it says so**; if it does not mention the freeze, ask once before the first code change. The owner's lifting is recorded in DECISIONS.md and in both documents when it happens.

## Release requirements

[PHASE-4-RELEASE-PLAN.md](PHASE-4-RELEASE-PLAN.md). Preparation and validation are the programme's; version, tag, publication, store submission, website production and announcements are the owner's, each approved by name. The expected version is `0.9.0-beta.3`, cut only when the owner asks; `main` can be fast-forwarded to `beta-3` (checked 2026-11-29: `main` `0420a79` is an ancestor, no commit of its own). Released Beta 2's tag is **not** an ancestor of `beta-3`, because the histories were rewritten on 2026-11-27 ([commit map](../verification/COMMIT-MAP-2026-11-27.md)).

## Definition of done

The programme is done when all of these hold:

1. Every B2 issue and every in-scope B-ID has a final, evidence-backed disposition: fixed with the evidence its acceptance asks for; or not reproduced with the attempts recorded; or deferred or accepted as a limitation **by the owner, in writing**.
2. Every physical or owner-only check is done, or is listed as pending with the owner's explicit acceptance of releasing without it.
3. No known crash, data loss, security, privacy or broken-playback defect is open; no regression against Beta 2 is unexplained.
4. The full suite is green locally and on hosted CI at the release-candidate commit, every intermittent's disposition recorded and none suppressed.
5. Packaged artifacts for every platform are built by the workflow, verified and exercised, and an upgrade from Beta 2 keeps library, watch state, profiles, sources and downloads.
6. Tracker, register, VERIFICATION.md, CHANGELOG.md, BETA.md, BETA-NOTES.md agree with each other.
7. The owner approves the release. Until then the state is "ready for the owner's approval", never "released".

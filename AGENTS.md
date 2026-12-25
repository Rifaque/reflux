# Reflux — Agent Instructions

## Mission

Reflux is a **media player on steroids**.

It is a universal, local-first media client built around the user's media rather than any particular media server. The core experience must make media easy to find, understand, organize, and play while remaining excellent out of the box.

These instructions are persistent project constraints. Treat them as higher priority than convenience, implementation habits, or feature-count goals.

## Source of truth

Before making substantial changes:

1. Read `README.md`.
2. Read the relevant files under `docs/`.
3. Check `docs/decisions/DECISIONS.md` for existing architectural decisions.
4. Check `docs/ROADMAP.md` for product status and the version plan, and `docs/release/BETA.md` for the beta in progress. ROADMAP.md is the one source of truth for product status; the root `README.md`, "Documentation", says which document holds what.
5. Inspect the existing code before proposing a new abstraction or dependency.

The repository documentation is the product and architecture specification. Keep it current as implementation evolves.

## Versions and releases

**Before changing anything about versions or releases, read `docs/release/VERSIONING.md` and follow it.** That covers `reflux.version` in `gradle.properties`, Android `versionCode`/`versionName`, desktop package versions, `CHANGELOG.md` release headings, Git tags, and store or package metadata. In particular: never change the version unless the user explicitly asks for a build or release to be cut, never write a `versionCode` by hand, never reuse a version, and never create or push tags unless asked. Add user-visible changes to `CHANGELOG.md` under `Unreleased` as part of the change that makes them.

Where things are recorded:

- `docs/ROADMAP.md`: where Reflux is (the one statement of product status), the release sequence (Beta 4, then release candidates, then 1.0), and links to each release's plan.
- `docs/release/BETA.md`: the beta programme: builds, scope, gates, known issues, beta operations. `docs/release/BETA-NOTES.md`: what testers read.
- `docs/roadmap/`: each release's plan (`v1-completion/`: **the active plan, the Beta 4 Completion Programme**; `releases/`: the V1.0 criteria, V2.0, and as records RC 1 and the absorbed V1.1 to V1.5) and research (`research/`, including the unassigned candidates). Plans, not implementations; its README is the index.
- `docs/BETA-BUG-TRACKER.md`: every issue's status and evidence, including the index of the personal issues B2-001 to B2-019.
- `docs/verification/VERIFICATION.md`: what was run to verify work, on what, with what result. Verification logs do not go in the roadmap.
- `docs/release/RELEASE.md`: the release process, the platform matrix, and the release checklists.
- `docs/release/WEBSITE.md`: the website. `store-assets/`: store screenshots and graphics per release (LaunchFrame).
- `docs/decisions/DECISIONS.md`: durable product and architecture decisions.
- `docs/history/`: archived plans, milestone records and older verification. Historical, never current.

## Core product principles

### Player first

Playback is the center of Reflux.

Do not let library-management features turn the application into a server administration console or file browser.

### Local first

Core functionality must work without a Reflux account.

The local library, cached metadata, artwork, watch state, and search/index state should remain useful when a source is disconnected.

### Source agnostic

**Jellyfin is an adapter, not the foundation.**

UI and product logic must depend on the Media Core and source capabilities, not Jellyfin-specific concepts.

Avoid leaking source-specific models deep into the application.

### Virtual organization

Reflux may create a rich virtual library, but must not silently rename, move, delete, or modify user media files.

Metadata corrections, collection membership, artwork choices, and similar preferences belong in Reflux-owned state.

### Automatic by default

A normal media folder should be enough for a useful first experience.

Do not require:

- `.nfo` files,
- manually downloaded posters,
- special naming conventions where reasonable parsing can avoid them,
- complex provider configuration,
- account creation for local media.

### Excellent out of the box

This is a hard product requirement.

The default experience must already be polished, understandable, visually coherent, and useful.

Customization is additive. Do not add configuration simply because a default was not designed well.

Prefer a strong automatic default over exposing another setting.

### Simple by default, deep when needed

Normal playback should be clean and low-friction.

Advanced controls should exist for power users without making the normal player look like a cockpit.

### Input adaptive

Touch, pointer, keyboard, controllers, and TV remotes are first-class.

Use semantic actions rather than hard-coding physical button names into product logic.

PlayStation and Xbox controllers are both first-class targets.

The first meaningful controller input should be able to transition the UI into a controller-optimized state without requiring a destructive global "TV mode" switch.

### Capability-driven

Do not assume every platform or source supports every feature.

Model capabilities explicitly and degrade gracefully.

Examples include:

- HDR / Dolby Vision,
- hardware decoding,
- audio passthrough,
- PiP,
- background playback,
- network streaming,
- subtitles,
- controller features.

### Deterministic foundations

Basic identification, indexing, search, playback, and organization should not require AI.

Use deterministic, testable rules as the foundation. Higher-level intelligence may sit above that layer later.

## Architecture rules

Keep these boundaries clear:

```text
Platform Shell
    ↓
Experience / UI
    ↓
Media Core
    ├── Library / Index
    ├── Metadata
    ├── Artwork
    ├── Watch State
    ├── Search
    ├── Versions
    └── Availability
    ↓
Source Adapters + Playback Platform
```

The Media Core should represent:

- what a media item is,
- which versions exist,
- where those versions live,
- whether a source is available,
- what capabilities a source or device exposes.

Do not mix physical files with media identity.

## Development workflow

Claude Code is the primary development agent.

Do not treat GitHub issues as the internal task queue.

The preferred loop is:

1. Read the repository and current documentation.
2. Determine the next incomplete milestone from the roadmap.
3. Make a concrete implementation plan.
4. Implement a cohesive slice.
5. Add or update tests.
6. Run relevant validation.
7. Update documentation and decision records when architecture changes.
8. Review the diff for unnecessary complexity.
9. Commit with a clear message.
10. Continue to the next logical milestone when the work is not genuinely blocked.

Do not stop after merely writing a plan when the implementation can be completed safely.

Do not ask for confirmation for routine implementation decisions that are already covered by repository documentation.

When a decision is genuinely ambiguous and materially affects architecture, document the alternatives and choose the option that best preserves the product principles.

## Quality bar

Prefer:

- small, coherent abstractions,
- explicit contracts,
- deterministic behavior,
- capability checks,
- testable pure logic,
- clear error handling,
- graceful offline behavior,
- platform-native implementations behind stable interfaces.

Avoid:

- speculative abstractions,
- premature microservices,
- unnecessary dependencies,
- AI for trivial deterministic problems,
- source-specific coupling in core models,
- configuration for things that should simply have a good default,
- large UI builds before core contracts are understood.

## Testing

Every meaningful feature should have appropriate validation.

Prioritize:

- parser and identification tests,
- Media Core model tests,
- source capability tests,
- persistence tests,
- playback-state tests,
- offline/disconnected-source tests,
- controller semantic-action tests,
- UI behavior tests where practical.

Do not declare a milestone complete because it compiles.

A feature is complete when its intended behavior is implemented, tested, documented where necessary, and compatible with the architecture.

### Evidence and status

Status words are the tracker's (Not Started, Investigating, In Progress, Fixed, Verified, Blocked, Deferred, Not Reproduced; [definitions](docs/BETA-BUG-TRACKER.md#status-definitions-and-how-this-tracker-is-kept)). "Fixed" means a change exists, nothing more.

**Evidence kinds are separate facts, never interchangeable.** An issue's record lists each as *yes (evidence)*, *no*, *pending (reason)* or *not applicable (reason)*:

| Kind | What it takes |
| --- | --- |
| Implemented in source | The commit, and the code read at HEAD |
| Automated tests passed | The test names, the command, the counts, the environment; hosted CI named with its run |
| VM or container verified | Said as such; never physical. A container is never a desktop. A pass in the Ubuntu QA VM's desktop session (`Reflux-QA-Ubuntu-26.04`) is **Verified (Linux VM)** and satisfies an issue's Linux acceptance (DECISIONS.md, 2026-12-04); physical Linux is not required |
| Emulator verified | Said as such; never physical |
| Physical device verified | The device and build; by whom |
| Integrated | On the development branch, with the full suite green |
| Packaged build verified | The artifact, its hash, what was exercised |
| Released and accepted | A published build, and the developer's acceptance in the developer's words |

- **A cause is established** only when a reproduction turns on and off with it, or a direct observation (trace, log, measurement) shows it in the failing case. A plausible reading of the code is a hypothesis and is written as one. Not reproduced after a real effort is **Not Reproduced**, which is not "fixed".
- Never close an issue because its implementation exists, a patch compiles, or a test file exists. A regression test must fail for the reason in question on the unchanged code.
- Never report a test that did not run, a device not used, a screenshot not taken, or a build not made. A cached Gradle result is not a run: use `--rerun` and read the report. A skipped test is a skip, with its reason. CI's Linux window tests draw with the **fallback** renderer and say nothing about the integrated one.
- Never weaken, skip, `@Ignore`, lengthen or re-run a test to obtain green. Every run of an intermittent is recorded, passes and failures.
- Before writing "Blocked": inspect the environment and tools, try another method or environment (emulator, WSL2, container, VM, hosted CI), and write exactly what remains impossible and what would unblock it. A physical device, a physical controller press, the developer's own media, a second network address and store consoles are genuine blockers; a stopped VM, a missing SDK path or a stale daemon are not.

### Commands

Building and the developer tests are in [CONTRIBUTING.md](CONTRIBUTING.md). In addition:

| What | Command |
| --- | --- |
| Targeted | `./gradlew :ui:jvmTest --tests "*HomeFocusTest*" --rerun` (likewise `:library:jvmTest`, `:core:jvmTest`, `:sources:jellyfin:jvmTest`, `:desktop:engine:test`, `:desktop:app:test`, `:playback:mpv:test`) |
| As hosted CI's check | `./gradlew check :tools:cli:installDist -Preflux.android=false --stacktrace`; on Linux with `FONTCONFIG_FILE=$PWD/tools/ci/fonts.conf REFLUX_REQUIRE_ENGINE_TESTS=true` |
| The Linux CI job in a container | `tools/ci/linux-check.sh` (Docker; `window`, a repeat count, or `package`) |
| Linux window tests | `tools/ci/desktop-window-tests.sh --rerun`, never through Gradle directly ([LINUX-PLAYBACK-ACCEPTANCE.md](docs/verification/LINUX-PLAYBACK-ACCEPTANCE.md)) |
| Android unit, lint, release | `./gradlew :android:app:testDebugUnitTest :android:app:lintRelease :android:app:checkDebugPlatformApi :android:app:assembleRelease :android:app:bundleRelease checkThirdPartyNotices` |
| On a device | `adb shell am instrument -w -e class <classes> dev.rsxdevelops.reflux.debug.test/androidx.test.runner.AndroidJUnitRunner`; with live credentials `python -I tools/live/run-on-device.py <serial> [classes]` |
| Throwaway Jellyfin | `tools/ci/jellyfin-test-server.sh <scratch-dir>` (Docker), then the `REFLUX_JELLYFIN_TEST*` variables (CONTRIBUTING.md) |
| Performance fixtures | `./gradlew :library:jvmTest -Preflux.perf=true` |
| Packaged desktop | `./gradlew :desktop:app:packageDesktopArchive` on the target OS |
| Documents | `python -I tools/docs/check_links.py`; website: `npm test`, `npm run build`, `npm run check-dist`, `npm run check-links`, `node scripts/check-layout.mjs --screenshots` |
| CI evidence | `gh run list --branch <branch>`, `gh run view <id> --json headSha,attempt,jobs` |

## Development Environment and Storage Hygiene

Virtual machines, emulators, WSL distributions and containers take tens of gigabytes each and outlive the work they were made for. The inventory, with each environment's purpose and cleanup condition, is [docs/engineering/ENVIRONMENTS.md](docs/engineering/ENVIRONMENTS.md).

### Environment ownership

- Every environment is in the inventory with its purpose and the project it belongs to. One that belongs to another project is left alone.
- Look in the inventory and reuse what is there before creating anything.
- A temporary environment has a stated purpose and a cleanup condition from the day it is made, and goes when that condition is met.
- Keep one maintained Windows QA VM, and only the AVDs that the device matrix needs.

**Android emulator reuse policy:** Reuse the project's existing AVDs instead of creating new ones. The standard devices are `Reflux_Phone`, `Reflux_Tablet` and `Reflux_TV`. Before creating, cloning or modifying an AVD, look at the existing inventory and get the developer's explicit approval. Use ADB display-size and density overrides, and build variants, to cover other device dimensions and release configurations where practical. Never modify or delete an AVD used by another project, especially any `ExtendSpace_*` AVD, or shared Android system images.

### Before deletion

1. Identify it by its name, its UUID or ID, and its path on disk.
2. Check whether it is running, or referenced by a script, a document, a snapshot or another environment.
3. Look for data that exists nowhere else: evidence, logs, sources, uncommitted work, signed-in state.
4. Check what depends on it: shared system images, base images, parent disks, volumes.
5. Copy out what must be kept, and check the copy.
6. Confirm that what is retained does everything it was used for.
7. Delete only it and the resources that belong to it alone.
8. Start what is retained and check that it still works.

Never delete an environment merely because its name looks old. If its ownership or contents are uncertain, leave it and report it.

### Storage management

- Measure the space actually allocated, not a virtual disk's maximum, before and after a cleanup, and record the difference.
- Docker: list images, containers, volumes and build cache first, and remove what is named. Never run a broad prune (`docker system prune --all --volumes`), and never delete a named volume whose contents were not reviewed.
- WSL: look inside a distribution before unregistering it. Never unregister Docker's own distributions or delete their virtual disks by hand.
- Leave no orphaned disk, AVD folder or media registration behind.

### Environment creation and cleanup

- Each new environment gets a purpose, a clear name, a storage location, an owner and a cleanup condition in the inventory.
- Consider first which environment it replaces, and remove that one, by the steps above, once the new one is verified.
- Take VM snapshots powered off. Keep the baseline and what the current investigation needs.

## Documentation discipline

Update documentation when code changes invalidate or extend architectural decisions.

Use `docs/decisions/DECISIONS.md` for durable product or architecture decisions.

Use the roadmap to record milestone completion or scope changes.

Keep documentation concise and factual. Do not duplicate implementation details across many files.

## Dependency discipline

Before adding a significant dependency:

- confirm it solves a real requirement,
- check whether it creates platform lock-in,
- check whether it affects licensing/distribution,
- check whether a smaller standard-library/platform facility is sufficient,
- document the architectural reason when the dependency is foundational.

Do not choose playback, database, UI, or networking libraries solely because they are popular.

## Current strategic direction

V1 platform targets:

- Android phone/tablet (Google Play)
- Android TV / Google TV (Google Play)
- Fire TV running Fire OS (Amazon Appstore), a separate distribution target, never described as Android TV
- Windows
- Linux

Not V1: Vega OS (a future compatibility track) and iOS/iPadOS.

The product moved from milestones to versions in Phase 4 (2026-11-21). The milestones M0 to M11 that built Reflux are complete and archived (`docs/history/BETA-1.md`, whose "Earlier numbering" maps every older name); M12's qualification and beta continue as the beta programme in `docs/release/BETA.md`, and M13 (release candidate and 1.0) is V1.0 in `docs/ROADMAP.md`. Since 2026-12-13 the active programme is **Beta 4** (`0.9.0-beta.4`): everything once planned for V1.1 to V1.5 belongs to 1.0 and is built there. Release candidates (`1.0.0-rc.N`) are a separate programme after it. Work on what ROADMAP.md says is next, and on nothing from a stage that the developer has not opened: Stage 1 (planning) changes no production code, Stage 2 implements, Stage 3 qualifies. A feature's record and criteria are in `docs/roadmap/v1-completion/stage-1/`; a recommendation there is not a decision. Records of RC 1 keep their names, dates and results. The Reflux website is release infrastructure; it is live.

### Milestone execution rules (from the 2026-11-11 rebaseline)

- One master prompt per milestone takes it from implementation through testing, fixes, documentation, verification, and closure; at most one follow-up, and only for a genuine blocker or an essential correction. The beta runs one prompt per beta build cycle.
- Run the minimum validation the change needs: targeted tests locally, the full `check` on GitHub CI, device walks once per changed form factor at a milestone's end. The comprehensive cross-platform qualification is the beta's (BETA.md). Never weaken a test or an assertion to save effort; defer what is not required instead.

Do not reorder foundational work merely to produce a flashy demo.

## Definition of success

A successful Reflux implementation should eventually make this feel trivial:

```text
Point Reflux at a normal media folder
        ↓
It finds the files
        ↓
It understands what they are
        ↓
It gets artwork and metadata
        ↓
It builds a beautiful virtual library
        ↓
You press Play
        ↓
It chooses an appropriate version
        ↓
Playback is excellent
```

That experience is the benchmark for architectural decisions.

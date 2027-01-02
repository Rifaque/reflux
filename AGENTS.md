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
4. Check `docs/ROADMAP.md`, the one source of truth for product status, and the page of the release in progress. `docs/README.md` says which document holds what.
5. Inspect the existing code before proposing a new abstraction or dependency.

The repository documentation is the product and architecture specification. Keep it current as implementation evolves.

## Versions and releases

**Before changing anything about versions or releases, read `docs/release/VERSIONING.md` and follow it.** That covers `reflux.version` in `gradle.properties`, Android `versionCode`/`versionName`, desktop package versions, `CHANGELOG.md` release headings, Git tags, and store or package metadata. In particular: never change the version unless the user explicitly asks for a build or release to be cut, never write a `versionCode` by hand, never reuse a version, and never create or push tags unless asked. Add user-visible changes to `CHANGELOG.md` under `Unreleased` as part of the change that makes them.

Where things are recorded:

- `docs/ROADMAP.md`: where Reflux is (the one statement of product status) and the way to 1.0.
- `docs/roadmap/releases/BETA-6.md`: the version in development: scope, state, next steps, the stability record. Beside it, `BETA-5.md`: the newest release, and what it still owes. `V1.0.md`: the criteria of 1.0. `V1.1.md`, `V1.2.md`: the one place each of those releases' scope is written. They are planned, not authorised work.
- `docs/product/FEATURES.md` and `CRITERIA.md`: every feature with its criteria by ID, and how far each is shown.
- `docs/BETA-BUG-TRACKER.md`: every issue's status and evidence.
- `docs/verification/VERIFICATION.md`: what was run to verify work, on what, with what result.
- `docs/decisions/DECISIONS.md`: durable product and architecture decisions.
- `docs/release/`: the release process (`RELEASE.md`), versions, updates, Linux Setup, privacy, the website, the beta (`BETA.md`) and what testers read (`BETA-NOTES.md`).
- `docs/engineering/ENVIRONMENTS.md`: test machines and their cleanup. `store-assets/`: store graphics per release.
- `docs/README.md`: the index of all of them, and the rules for a release's page. A closed version's record is in Git (`docs/release/BETA.md`, "Closed versions").

## Branches

The repository has these branches: `main` (the default), `beta-6` (current work), `beta-5`, `beta-4` and `beta-3`. `main` and every `beta-*` branch can be neither deleted nor force-pushed on GitHub. `beta-5` and `beta-4` are kept as they are. `beta-3` stays until the developer approves retiring it. Work is committed to the one it belongs to, in the one checkout. **No other branch and no worktree is made without the developer's explicit approval**; work done side by side is divided by files. A change for `main` or an older beta is made only when the developer asks.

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
2. Determine what the roadmap and the release's page say is next.
3. Make a concrete implementation plan.
4. Implement a cohesive slice.
5. Add or update tests.
6. Run relevant validation.
7. Update documentation and decision records when architecture changes.
8. Review the diff for unnecessary complexity.
9. Commit with a clear message.
10. Continue with the next piece of work when it is not genuinely blocked.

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
| VM or container verified | Said as such; never physical. A container is never a desktop. A pass in the Ubuntu QA VM's desktop session is **Verified (Linux VM)** and satisfies an issue's Linux acceptance (DECISIONS.md, 2026-12-04); physical Linux is not required |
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
| As hosted CI's check | `CI=true ./gradlew check :tools:cli:installDist -Preflux.android=false --no-parallel --stacktrace`; on Linux with `FONTCONFIG_FILE=$PWD/tools/ci/fonts.conf REFLUX_REQUIRE_ENGINE_TESTS=true` |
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

- Every environment is in the inventory with its purpose and the project it belongs to, or that it is shared. One that belongs to another project is left alone; the shared ones have [rules of their own](#shared-test-devices).
- Look in the inventory and reuse what is there before creating anything.
- A temporary environment has a stated purpose and a cleanup condition from the day it is made, and goes when that condition is met.
- Keep one maintained Windows QA VM, and only the AVDs that the device matrix needs.

### Shared test devices

The phone, tablet and Google TV emulators and the Ubuntu and Windows QA VMs (VirtualBox) are shared by the projects on the development machine. No project owns them. Their names, and those of the starting snapshots, are in `.reflux/kept/environments/DEVICES.md` on that machine and not in the repository.

- **Never create another AVD or VM without the developer's approval.** Cover other screens and releases with ADB size and density overrides and build variants.
- **Emulators:** check that the device isn't running already. Start it with `-read-only -no-snapshot` unless the task must keep its changes, and name the adb serial in every command (`adb -s emulator-<port>`): a physical device is often attached too. Never wipe its data or remove another project's apps.
- **VMs:** use one only if it is powered off and has no `*-tmp-*` snapshot (`VBoxManage showvminfo <name> --machinereadable`: `VMState` and the `SnapshotName` lines). Otherwise another task is using it: stop and ask the developer. Before starting it, take a snapshot named `reflux-tmp-<task>`. When done, copy the results out, shut it down, restore that snapshot, then delete only that snapshot.
- **Never change or delete the starting snapshots:** each VM's, and the older one beneath the Windows VM's, which stays until the developer approves removing it.
- **The Windows VM has no Reflux in it.** For an update test, take the temporary snapshot first, then install the older version under it, and restore as always.
- **Leave alone** every other AVD, which is another project's, and every Android system image.
- **Tablet layouts on the tablet emulator,** which stands upright by itself (1600 × 2560): the sidebar with `wm size 2560x1600` and `wm density 320` (1280 × 800 dp), the rail with `wm size 1920x1200` and `wm density 320` (960 × 600 dp). `wm size reset` and `wm density reset` afterwards, also when a run fails.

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

Update documentation when code changes invalidate or extend it. Keep it concise and factual.

- **Update the document that owns the subject before making a new one** (`docs/README.md` says which). A new one is made only for a distinct, lasting reference, and is added to that index.
- **No progress reports, handoffs, audits or plans as files** for a run, a phase, a feature or a workstream.
- Status is in ROADMAP.md and the release's page, decisions in DECISIONS.md, test evidence in VERIFICATION.md, release information in RELEASE.md, issues in the tracker. None of it is repeated elsewhere.
- Raw logs, screenshots and measurements are not committed; the record says what was run and what it showed.
- A temporary document is deleted once what is useful in it is in the right place. A closed version keeps no document of its own: what is still true goes where it belongs, and the rest is removed.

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

Work on what ROADMAP.md says is next: **Beta 6**, then the release candidates (`1.0.0-rc.N`, a programme of its own that the developer opens), then 1.0. A recommendation in a document is not a decision. The Reflux website is release infrastructure; it is live.

### How work is run

- Run the least validation a change needs: targeted tests locally, the full `check` on GitHub CI, device walks once per changed form factor. Never weaken a test or an assertion to save effort; defer what is not required instead.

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

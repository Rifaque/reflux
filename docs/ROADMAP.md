# Reflux Roadmap

The product roadmap: where Reflux is, what the next release contains, and the way from there to 1.0. It is the entry point and the one statement of product status; each release's detail is in [roadmap/](roadmap/README.md).

- **The current plan:** [Reflux Beta 4 Completion Programme](roadmap/v1-completion/README.md).
- **Each release's plan:** [roadmap/releases/](roadmap/README.md). Research and unassigned candidates: [roadmap/research/](roadmap/research/CANDIDATES.md).
- **The beta** (its builds, gates and operations): [BETA.md](release/BETA.md). Each issue's detail is the [tracker](BETA-BUG-TRACKER.md).
- **Earlier roadmaps:** [the roadmap of 2026-12-12](history/roadmaps/ROADMAP-2026-12-12.md), before Beta 4, and [the milestones M0 to M13](history/BETA-1.md#milestones).
- What was run to verify work: [VERIFICATION.md](verification/VERIFICATION.md). Release mechanics: [RELEASE.md](release/RELEASE.md). Decisions: [DECISIONS.md](decisions/DECISIONS.md).

Reorganised on 2026-12-13 ([the scope](decisions/DECISIONS.md#2026-12-13--10-absorbs-11-to-15-the-completion-programme), [the release order](decisions/DECISIONS.md#2026-12-13--beta-4-is-the-next-release-rc-1-becomes-a-later-programme-of-its-own)). **No date is promised.** Versions are numbered by [VERSIONING.md](release/VERSIONING.md) and cut only when the developer asks.

## Where Reflux is

Reflux is a **beta**. **`0.9.0-beta.4` is the newest published build**, since 2026-12-24:

- **Windows and Linux:** a public GitHub pre-release, linked from the website (`36d845f6`, versionCode 90035).
- **Google Play, closed testing (Alpha):** 90037 since 2026-12-24, with the fix for B-287 and, for new installations and updates from Beta 3, for B-290; 90036 and 90035 before it.
- **Fire TV, Amazon Live App Testing:** 90036, for invited testers.
- Neither store has a public listing. `0.9.0-beta.3` (2026-12-02) came before it ([its qualification](history/BETA-3.md#qualification-decision)).

Beta 4's programme is not closed; the open gates are in [RELEASE-GATES.md](roadmap/v1-completion/stage-3/RELEASE-GATES.md):

- **Baseline, done.** Everything made since Beta 3 under the RC 1 programme, Parts 1 to 8.10: fixes, the player's lists, subtitle appearance, the Linux packages, sign-ins in the Linux keyring, test infrastructure ([what Beta 4 inherits](roadmap/v1-completion/stage-1/RC1-BASELINE.md)).
- **Stage 1, planning: complete** on 2026-12-13 ([closure](roadmap/v1-completion/stage-1/STAGE-1-CLOSURE.md)).
- **Stage 2, implementation: built, being integrated.** All its phases are on `integrate/beta-4`. On 2026-12-22, of the 421 criteria in scope, 218 are proven complete, 182 are implemented and still owe the evidence their criterion asks for, and 21 are open ([register](roadmap/v1-completion/BETA-4-CRITERIA-REGISTER.md)).
- **Stage 3, qualification: in progress.** The state on 22 and 23 December: [BETA-4-STATUS-2026-12-22.md](roadmap/v1-completion/BETA-4-STATUS-2026-12-22.md); the gates: [RELEASE-GATES.md](roadmap/v1-completion/stage-3/RELEASE-GATES.md).

Work is on the branch `integrate/beta-4`, which goes to `main` and `beta-4`. `rc-1` is kept as it was. The source declares `0.9.0-beta.4` since 2026-12-13; it declared `1.0.0-rc.1` before, a version that was never tagged or published ([VERSIONING.md](release/VERSIONING.md)). Google Play refused production access on its first request; it is asked for again after Beta 4's closed test ([google-play.md](../release/google-play.md)). Open issues: the [tracker](BETA-BUG-TRACKER.md). Reflux is free and open source under GPL-3.0-or-later.

What Reflux does today, everywhere it runs unless a platform is named (details: ARCHITECTURE.md and the topic documents):

- **The benchmark loop.** A normal folder of films and shows becomes an identified library with metadata and artwork (Trakt, optional), with no account, no `.nfo` files, and no renaming; Identify fixes a weak match.
- **Sources.** Local folders, Jellyfin, Plex, SMB, WebDAV; one work across sources, with Best Version per device; a source that is away stays in the library; each server library has its own page under Sources.
- **Playback.** libmpv on Windows and Linux, Media3 on Android; a deterministic plan (Direct Play first; with Jellyfin, the smallest server conversion when needed) that the player can explain; versions listed, recommended, and pinnable; chapters, chapter-based skip intro, recap and credits, next episode; Trickplay scene previews from Jellyfin and Plex; a mini-player and picture-in-picture.
- **Watch state.** One state per work, carried between copies, reconciled with Jellyfin and Plex; Continue Watching, Next Up, Watch Next on Android TV.
- **Smart Offline.** Films, episodes, seasons, and a show's next episodes, on Android, Windows, and Linux.
- **Search.** Smart Search with filters in plain words ("4k hdr", "unwatched", "under 2 hours", genres, decades).
- **Every input.** Touch, mouse, keyboard, Xbox and PlayStation controllers, TV remotes; Reflux's own adaptive keyboard; Media Quick View; a sidebar that collapses to its icons; controller rumble and interface haptics, each off until turned on in Settings.
- **Profiles.** Each viewer's history, favourites, versions, and server accounts are their own, with optional PINs.
- **Privacy.** Nothing is sent to the people who make Reflux; statistics are off and cannot be sent.

**Foundations without their full experience in the published Beta 3:** collections (franchise, manual and smart collections exist in the engine, with no screen) and library membership (an item belongs to one library only, and libraries are not in the main navigation). Beta 4 has both.

## Platforms

| Target | In V1 | Distribution | Notes |
| --- | --- | --- | --- |
| Android phone and tablet | Yes | Google Play | One package, `dev.rsxdevelops.reflux` |
| Android TV / Google TV | Yes | Google Play | The same package; verified on the Google TV emulator, no physical Google TV device yet |
| Fire TV (Fire OS) | Yes | Amazon Appstore | A separate target with its own store and review, never described as Android TV |
| Windows | Yes | GitHub release (installer and zip) | Inno Setup installer since Beta 3; unsigned; signing is decided at gate G-WIN before 1.0; its audit is in RC 1 Part 2 |
| Linux | Yes | GitHub release (x64) | A tarball, and since Beta 4 a `.deb`, an RPM, an Arch package, a Flatpak and an AppImage ([LINUX-PACKAGES.md](release/LINUX-PACKAGES.md)). All but the Flatpak need the distribution's libmpv |
| Vega OS (newer Fire TV devices) | No | — | Not Android; a platform evaluation under V2.0 |
| iOS / iPadOS, macOS | No | — | Not a V1 commitment |

## Status words

| Word | Meaning |
| --- | --- |
| **Completed** | Built, tested, released or accepted |
| **Current** | Being worked on now |
| **Committed** | Will be in that version; its scope is decided |
| **Planned** | Placed in a version by this plan; scope and order can still change |
| **Exploring** | A release whose direction is approved but whose scope is still being established; none of its items is committed |
| **Under consideration** | A candidate with a placement suggested; needs research or the developer's decision before it is planned |
| **Long-term vision** | A direction, not a plan |

What the code does today is described with a separate vocabulary (implemented and verified; implemented, needs UX refinement; partially implemented; documented, not implemented; planned; research candidate; deferred; not planned): [roadmap/README.md](roadmap/README.md#status-vocabulary). Code existing does not make an item released. Confidence (high, medium, low) says how likely an item is to stay where it is placed.

## The path

| Stage | Theme | Status |
| --- | --- | --- |
| Alpha (`0.9.0-alpha.1`, `.2`; October 2026) | The engine and one experience layer on five targets | **Completed** |
| Beta 1 (`0.9.0-beta.1`, 2026-11-16) | First build for people outside the project; distribution rehearsed end to end | **Completed** (superseded by Beta 2) |
| Beta 2 (`0.9.0-beta.2`, 2026-11-22) | Reliability, controller and input, media experience (Phases 1–3) | **Completed** (superseded by Beta 3) |
| Beta 3 (`0.9.0-beta.3`, 2026-12-02) | The developer's personal issues B2-001 to B2-019; reliability, input, visual quality; the Windows installer | **Completed**: released 2026-12-02; qualified for beta distribution ([decision](history/BETA-3.md#qualification-decision)) |
| **[Beta 4](roadmap/v1-completion/README.md)** (`0.9.0-beta.4`) | The complete product: everything once planned for 1.1 to 1.5, and the requirements added on 2026-12-13 | **Current**: Stage 1 (planning) complete; Stage 2 built, being integrated; Stage 3 started |
| [Release candidates](history/RC1-REHEARSAL.md#after-beta-4) (`1.0.0-rc.1` onward) | Freeze, full regression, stores, publication | **Planned**, a programme of its own after Beta 4 |
| [V1.0](roadmap/releases/V1.0.md) (`1.0.0`) | The first stable release | **Committed** |
| Releases after 1.0 | To be planned when the time comes | Not planned. [1.1](history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) to [1.5](history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15) were absorbed into 1.0 on 2026-12-13 |
| [V2.0](roadmap/releases/V2.0.md) | Across your devices | **Long-term vision** |

**Why this order.** A release candidate means that the features are complete, and they are not: the developer moved five later releases into 1.0 and added to them. The features come first, as a beta; the candidate then changes nothing but faults.

## Beta 4: the complete product

**Status:** Current. **Plan:** [the programme](roadmap/v1-completion/README.md).

| Stage | What | Entry |
| --- | --- | --- |
| 1 | Research, scope and planning | [stage-1/](roadmap/v1-completion/stage-1/README.md) |
| 2 | Implementation | [stage-2/](roadmap/v1-completion/stage-2/README.md) |
| 3 | Testing and qualification | [stage-3/](roadmap/v1-completion/stage-3/README.md) |

In short: sorting, filtering, library membership and collections; pinned sources and single libraries; a Home that fills itself sensibly and stays in place; search that answers at once; new details, episode and season pages; smarter downloads and offline use; background monitoring and notifications; deeper playback; Emby, DLNA and Plex Home; household profiles; updates with a backup of the library first; phone layouts of their own; motion with a purpose; a new website. [PRODUCT-SCOPE.md](roadmap/v1-completion/stage-1/PRODUCT-SCOPE.md) is the full list. **It is scope, not a statement that any of it exists.**

## Beta 5

**Status:** Current: built on the branch `beta-5` since 2026-12-25 and being checked; not released, no date. **Plan and state:** [BETA-5.md](roadmap/releases/BETA-5.md).

What Beta 4's testers report; the Fire TV's faults (B-251, B-288, B-289); asking for the home network on Android (B-290); three small faults on Android; and downloads that can be shared, exported and handled several at once. Added on 2026-12-25: settings by subject, a tighter sidebar with menus for pinned places, a toolbar of icons for libraries, and Linux under niri. Also part of it, and designed but not built: a graphical installer for Linux ([Reflux Setup](release/LINUX-SETUP.md)). Not begun: B-290, and the speed of downloads.

## Release candidates

**Status:** Planned; not started. The programme called RC 1 ran from 2026-12-04 to 2026-12-12 in Parts 1 to 8.10, and published nothing. Its [record](history/RC1-REHEARSAL.md) stands with its original names, dates and results; its work is Beta 4's baseline. A signed candidate was built on 2026-12-11 and is not release material.

The future `1.0.0-rc.1` is a separate programme. It starts when Beta 4 has met its [completion criteria](roadmap/v1-completion/stage-3/COMPLETION-CRITERIA.md), and needs its own freeze, full regression, upgrade and store qualification, and publication gates. [Part 9](history/RC1-REHEARSAL.md#part-9-never-started) is the outline it starts from.

## V1.0: stable

**Theme:** the complete product, excellent on every target. **Status:** Committed. **Plan:** [V1.0.md](roadmap/releases/V1.0.md).

The [seventeen criteria](roadmap/releases/V1.0.md#criteria) are unchanged. Beta 4's approved scope is added to them.

## V2.0: Reflux across your devices

**Status:** Long-term vision. **Confidence:** low. **Plan:** [V2.0.md](roadmap/releases/V2.0.md).

Encrypted profile export and import; local-network transfer; watch-state and preference synchronisation; playback handoff; an external integration interface; optional intelligent search and recommendations; themes; further platforms by evaluation. Local first: no mandatory Reflux account or cloud backend.

Proposals for releases after 1.0, including a different aim for 2.0 (a web client), are in [AFTER-1.0.md](roadmap/AFTER-1.0.md). None is approved, and its 1.1 to 1.5 are not the plans 1.0 absorbed.

## Research candidates

Unassigned, each needing research and the developer's decision before any placement ([CANDIDATES.md](roadmap/research/CANDIDATES.md)): controller remapping (F-005); video-synchronised haptics (F-003, deferred by the developer on 2026-11-20 and not on the public roadmap until its research is reviewed); whether controller rumble adds enough to keep; automatic intro detection (separate from refining chapter-based skips); server-assisted playback negotiation; a TV mini-player (unassigned by the developer's decision, to be reconsidered when the television experience and playback workflows are planned); further source protocols.

**Reflux Pro:** nothing is decided; 1.0 is free (GPL) and supported by donations, and nothing is ever taken from V1.

## Not planned

Social features and Watch Together, a Reflux streaming service, a mandatory account or cloud backend, AI required for basic features, server administration, and a transcoding stack of Reflux's own unless a product requirement justifies one.

## Public roadmap source

The website's roadmap (`website/src/roadmap.js`) is this plan, simplified. It shows each stage's theme, status, and three to five plain-language items; it never shows an item as released before it is in a downloadable build, never shows issue IDs, audit findings or research candidates as promises, and never shows F-003.

The two files change in the same commit. The site's source was brought back in step on 2026-12-13 ([WEB-14](roadmap/v1-completion/stage-1/FEATURE-INVENTORY.md#web-website)); the live site shows it only after a deployment, which is the developer's decision.

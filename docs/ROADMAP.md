# Reflux Roadmap

The product roadmap: where Reflux is, what the next release contains, and the way from there to 1.0. It is the entry point and the one statement of product status; each release's detail is in [roadmap/](#status-words).

- **In development:** [Beta 6, scope, state and stability record](roadmap/releases/BETA-6.md). **The newest release:** [Beta 5](roadmap/releases/BETA-5.md).
- **The releases to come,** each with its one scope document: [1.0](roadmap/releases/V1.0.md), [1.1](roadmap/releases/V1.1.md), [1.2](roadmap/releases/V1.2.md). What might follow: [AFTER-1.0.md](roadmap/AFTER-1.0.md), none approved.
- **What Reflux is to do**, feature by feature: [FEATURES.md](product/FEATURES.md); how far each criterion is shown: [CRITERIA.md](product/CRITERIA.md).
- **The beta** (its builds, gates and operations): [BETA.md](release/BETA.md). Issues: the [tracker](BETA-BUG-TRACKER.md). Earlier versions: [closed versions](release/BETA.md#closed-versions).
- What was run: [VERIFICATION.md](verification/VERIFICATION.md). Release mechanics: [RELEASE.md](release/RELEASE.md). Decisions: [DECISIONS.md](decisions/DECISIONS.md).

Reorganised on 2026-12-13 ([the scope](decisions/DECISIONS.md#2026-12-13--10-absorbs-11-to-15-the-completion-programme), [the release order](decisions/DECISIONS.md#2026-12-13--beta-4-is-the-next-release-rc-1-becomes-a-later-programme-of-its-own)). **No date is promised.** Versions are numbered by [VERSIONING.md](release/VERSIONING.md) and cut only when the developer asks.

## Where Reflux is

Reflux is a **beta**. **`0.9.0-beta.5` is the newest published build**, since 2026-12-26:

- **Windows and Linux:** a public GitHub pre-release, linked from the website (`641bd198`).
- **Google Play, closed testing (Alpha):** 90038 since 2026-12-27, on Closed testing - Alpha, for invited testers.
- **Fire TV, Amazon Live App Testing:** 90038 since 2026-12-27, in Live App Test 1, for invited testers.
- Neither store has a public listing. `0.9.0-beta.4` (2026-12-24) came before it.

What Beta 5 went out without is in [its state](roadmap/releases/BETA-5.md#state). **Beta 6 is in development** since 2026-12-27 ([its page](roadmap/releases/BETA-6.md)); it has no build and no date. Its branch is `beta-6`; the others are listed in [AGENTS.md](../AGENTS.md#branches).

Google Play refused production access on its first request; it is asked for again after Beta 4's closed test ([google-play.md](../release/google-play.md)). Reflux is free and open source under GPL-3.0-or-later.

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

## Platforms

| Target | In V1 | Distribution | Notes |
| --- | --- | --- | --- |
| Android phone and tablet | Yes | Google Play | One package, `dev.rsxdevelops.reflux` |
| Android TV / Google TV | Yes | Google Play | The same package; verified on the Google TV emulator, no physical Google TV device yet |
| Fire TV (Fire OS) | Yes | Amazon Appstore | A separate target with its own store and review, never described as Android TV |
| Windows | Yes | GitHub release (installer and zip) | Inno Setup installer since Beta 3; unsigned; signing is decided at gate G-WIN before 1.0; its audit is in RC 1 Part 2 |
| Linux | Yes | GitHub release (x64) | From Beta 5: [Reflux Setup](release/LINUX-SETUP.md) and the archive. Beta 4 also had a `.deb`, an RPM, an Arch package, a Flatpak and an AppImage ([record](release/LINUX-PACKAGES.md)). Reflux uses the distribution's libmpv |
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

What the code does is said in other words, those of [FEATURES.md](product/FEATURES.md#how-to-read-a-record). Code existing does not make an item released: nothing is "released" until it is in a downloadable build.

## The path

| Stage | Theme | Status |
| --- | --- | --- |
| Alpha (`0.9.0-alpha.1`, `.2`; October 2026) | The engine and one experience layer on five targets | **Completed** |
| Beta 1 (`0.9.0-beta.1`, 2026-11-16) | First build for people outside the project; distribution rehearsed end to end | **Completed** (superseded by Beta 2) |
| Beta 2 (`0.9.0-beta.2`, 2026-11-22) | Reliability, controller and input, media experience (Phases 1–3) | **Completed** (superseded by Beta 3) |
| Beta 3 (`0.9.0-beta.3`, 2026-12-02) | The developer's personal issues B2-001 to B2-019; reliability, input, visual quality; the Windows installer | **Completed**: released 2026-12-02; qualified for beta distribution ([decision](decisions/DECISIONS.md#2026-12-02--beta-3-qualified-for-beta-distribution-the-milestone-closed-rc-1-planning)) |
| Beta 4 (`0.9.0-beta.4`, 2026-12-24) | The complete product: everything once planned for 1.1 to 1.5 | **Completed**: with testers |
| **[Beta 5](roadmap/releases/BETA-5.md)** | What use and testers showed: Fire TV, settings, the player, downloads to take along, Reflux Setup for Linux | **Released** 2026-12-26; its testing is under way |
| **[Beta 6](roadmap/releases/BETA-6.md)** | What use and testers show next, what is still owed, and what the developer adds | **Current**: opened 2026-12-27, built and in use; its release day is 2 January 2027, each step on the developer's word |
| [Release candidates](roadmap/releases/V1.0.md#the-release-candidates) (`1.0.0-rc.1` onward) | Freeze, full regression, stores, publication | **Planned**, a programme of its own after the last beta |
| [V1.0](roadmap/releases/V1.0.md) (`1.0.0`) | The first stable release | **Committed** |
| [V1.1](roadmap/releases/V1.1.md) | Reliability and playback intelligence | **Planned** as the first release after 1.0; each of its features is still a proposal |
| [V1.2](roadmap/releases/V1.2.md) | Transitions: Reflux feels as good as it looks | **Planned**: the direction and one feature, a finished title leaving Continue Watching, are decided; the rest is proposed |
| [Later](roadmap/AFTER-1.0.md) | 1.3 to 1.5 and ideas without a release | **Under consideration**. None is the plan of the same number that 1.0 absorbed on 2026-12-13 |
| [V2.0](#v20-reflux-across-your-devices) | Across your devices | **Long-term vision** |

**Why this order.** A release candidate means that the features are complete, and they are not: the developer moved five later releases into 1.0 and added to them. The features come first, as a beta; the candidate then changes nothing but faults.

## Beta 5

**Status:** Released on 2026-12-26 as `0.9.0-beta.5`. **Scope, criteria, state and what is left:** [BETA-5.md](roadmap/releases/BETA-5.md).

## Beta 6

**Status:** In development since 2026-12-27; not released. Everything ordered for it is built; its checks on devices are done, and what is left is the release itself. **Scope, state, next steps and the stability record:** [BETA-6.md](roadmap/releases/BETA-6.md). It is the last beta: `1.0.0-rc.1` follows ([decided on 2027-01-02](decisions/DECISIONS.md#2027-01-02--beta-6-released-on-this-day-what-goes-in-with-it)).

## Release candidates

**Status:** Planned; not started. The programme called RC 1 ran from 2026-12-04 to 2026-12-12 in Parts 1 to 8.10, and published nothing. Its work is Beta 4's baseline. A signed candidate was built on 2026-12-11 and is not release material.

The future `1.0.0-rc.1` is a separate programme. The developer opens it after Beta 6, the last beta ([decided on 2027-01-02](decisions/DECISIONS.md#2027-01-02--beta-6-released-on-this-day-what-goes-in-with-it)). It needs its own freeze, full regression, upgrade and store qualification, and publication gates. [Its steps](roadmap/releases/V1.0.md#the-release-candidates) are with 1.0.

## V1.0: stable

**Theme:** the complete product, excellent on every target. **Status:** Committed. **Plan:** [V1.0.md](roadmap/releases/V1.0.md).

The [seventeen criteria](roadmap/releases/V1.0.md#criteria) are unchanged. Beta 4's approved scope is added to them.

## After 1.0

Two releases have a page: [1.1](roadmap/releases/V1.1.md) and [1.2](roadmap/releases/V1.2.md). **Planned does not mean built:** neither is started, and a feature enters one only by the developer's decision. The transitions Beta 6 already has are not 1.2's.

## V2.0: Reflux across your devices

**Status:** Long-term vision. **Confidence:** low. **Detail:** [AFTER-1.0.md](roadmap/AFTER-1.0.md#earlier-direction-for-20).

Encrypted profile export and import; local-network transfer; watch-state and preference synchronisation; playback handoff; an external integration interface; optional intelligent search and recommendations; themes; further platforms by evaluation. Local first: no mandatory Reflux account or cloud backend.

A different aim for 2.0, a web client, is among the proposals in [AFTER-1.0.md](roadmap/AFTER-1.0.md). None is approved.

## Research candidates

Unassigned, each needing research and the developer's decision before any placement, which [DECISIONS.md](decisions/DECISIONS.md) records: controller remapping (F-005); video-synchronised haptics (F-003, deferred by the developer on 2026-11-20 and not on the public roadmap until its research is reviewed); whether controller rumble adds enough to keep; server-assisted playback negotiation; a TV mini-player (unassigned by the developer's decision, to be reconsidered when the television experience and playback workflows are planned); further source protocols.

**Reflux Pro:** nothing is decided; 1.0 is free (GPL) and supported by donations, and nothing is ever taken from V1.

## Not planned

Social features and Watch Together, a Reflux streaming service, a mandatory account or cloud backend, AI required for basic features, server administration, and a transcoding stack of Reflux's own unless a product requirement justifies one.

## Public roadmap source

The website's roadmap (`website/src/roadmap.json`) is this plan and the release pages, simplified. It shows each stage's theme, status, and three to five plain-language items; it never shows an item as released before it is in a downloadable build, never shows issue IDs, audit findings or research candidates as promises, and never shows F-003.

The two files change in the same commit. The site's source was brought back in step on 2026-12-13 ([WEB-14](product/FEATURES.md#web-website)); the live site shows it only after a deployment, which is the developer's decision.

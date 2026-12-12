# Reflux Roadmap

The product roadmap: where Reflux is, what 1.0 must be, and how it grows after 1.0. It is the entry point and the one statement of product status; each release's detail is in [roadmap/](roadmap/README.md). The website's public roadmap is derived from it ([the public roadmap source](#public-roadmap-source), below) and says nothing this file does not.

- **Each release's plan** (scope, out of scope, status today, dependencies, acceptance, open decisions): [roadmap/releases/](roadmap/README.md). Research and unassigned candidates: [roadmap/research/](roadmap/research/CANDIDATES.md).
- **The beta** (its builds, gates and operations): [BETA.md](release/BETA.md). Each issue's detail is the [tracker](BETA-BUG-TRACKER.md).
- **The milestones that built Reflux** (M0 to M13) are archived unchanged in [history/roadmaps/ROADMAP-M0-M13.md](history/roadmaps/ROADMAP-M0-M13.md). M0 to M11 are complete; M12 continued as the beta, and M13 (release candidate and 1.0) is RC 1 and [V1.0](#v10-stable) below.
- What was run to verify work: [VERIFICATION.md](verification/VERIFICATION.md). Release mechanics: [RELEASE.md](release/RELEASE.md). Decisions: [DECISIONS.md](decisions/DECISIONS.md) (this plan's: 2026-11-21, "The post-beta product roadmap"; restructured 2026-12-04).

Written in Phase 4 (2026-11-21) and replacing the M0–M13 roadmap as the source of truth for product status; reorganised on 2026-12-04 into this entry point and per-release plans. **No date is promised.** Versions are numbered by [VERSIONING.md](release/VERSIONING.md) and cut only when the developer asks.

## Where Reflux is

Reflux is a **beta**. **`0.9.0-beta.3` (2026-12-02) is the current build** (BETA.md, "Builds"): Google Play closed testing (Alpha), Amazon Live App Testing (Fire TV), and the Windows installer and zip and the Linux tarball as a GitHub pre-release. The developer **qualified it for beta distribution** on 2026-12-02 ([the decision](history/beta-3/BETA-3-QUALIFICATION-DECISION.md)); that is not 1.0's gate, which is [V1.0's criteria](roadmap/releases/V1.0.md#criteria). **RC 1 is in seven parts** ([RC 1](roadmap/releases/rc-1/README.md)): **Part 1** (the reconciliation of every issue and its fixes) was done on `rc-1` on 2026-12-04 ([its result](roadmap/releases/rc-1/PART-1.md#result-2026-12-04)); Part 2's Phase One (settings and profiles, the player's lists, the keyboard and PIN pad) was done on 2026-12-04 ([its result](roadmap/releases/rc-1/PHASE-ONE-RESULT.md)) and its Phase Two was partly done on 2026-12-05 ([its result](roadmap/releases/rc-1/PHASE-TWO-RESULT.md): the Ubuntu `.deb` without its physical check, subtitle appearance, Home's hero suggestions and rows, the interface size; then Downloads by show, the player bar's timeline, the keyboard's look, Steam shortcuts, the app-wide focus audit, the coverage map and a performance audit; the installer on a clean machine, the walk on physical devices, the Android controller audits and the playback report B-139 outstanding); Part 2 closed on 2026-12-07; **Part 3** (physical Linux) was **closed administratively** on 2026-12-08 with its risks carried forward ([its results and the Part 4 handover](roadmap/releases/rc-1/RC1-PART-3-RESULTS.md#14-final-disposition-and-part-4-handover): B-158 fixed and verified, B-157 resolved; open: B-159 (High, mitigated), B-161 (Medium, full-screen drops on the HDMI screen), B-160 (Low); C2 failed; the remaining checks deferred or blocked with their reasons); **Part 4** (Windows) was **closed** on 2026-12-09 ([its results](roadmap/releases/rc-1/RC1-PART-4-RESULTS.md): the DualSense checks blocked, no device, and carried; B-164 Not Reproduced beyond the refresh rate's minimum); **Part 5** is **in progress** ([its plan](roadmap/releases/rc-1/part-5/README.md), added 2026-12-09): Phase 0 (documentation) is complete; Phase 1 (the Linux risks B-159, B-160 and B-161 and a Linux regression pass, in the Ubuntu 26.04 and CachyOS VMs) is complete for what the VMs can reach ([results](roadmap/releases/rc-1/part-5/PHASE-1-RESULTS.md), 2026-12-10: B-160 fixed; B-159 and B-161 not testable in a VM and carried as known issues for the developer's decision); Phase 2 (the website's redesign and every release channel prepared) and Phase 3 (the release prepared and rehearsed) are done; **Part 5 closed on 2026-12-10** as preparation and review, not platform qualification ([closeout](roadmap/releases/rc-1/part-5/PART-5-CLOSEOUT.md)). **Part 6 (Linux qualification and stabilisation) closed on 2026-12-10 with the verdict PASS WITH DOCUMENTED LIMITATIONS** ([qualification report](roadmap/releases/rc-1/part-6/PART-6-QUALIFICATION-REPORT.md); its first verdict, FAIL, was superseded the same day, DECISIONS.md): B-159 and B-168 fixed, B-165 not reproduced on the physical laptop, B-161 not reproduced in its exact condition; **Part 7 (RC1 Qualification & Release Preparation Baseline) closed on 2026-12-11, completed with limitations, release publication postponed** ([closeout](roadmap/releases/rc-1/part-7/PART-7-CLOSEOUT.md)): a signed candidate (`1.0.0-rc.1`, `77f4aac`, hosted run 48641121371) was built and verified and the go/no-go was a CONDITIONAL GO, which is **historical, not current approval**; the release execution handoff was prepared and **not executed**. The developer postponed the release until **Part 8** (Linux Distribution Compatibility & Installer Expansion: Fedora and RPM-based, Arch-based, immutable distributions, portable formats; [plan](roadmap/releases/rc-1/part-8/PART-8.md); complete on 2026-12-11, PASS WITH DOCUMENTED LIMITATIONS: an RPM and an Arch package built from the Linux archive, lifecycle-tested in containers and desktop-tested in disposable VMs; B-171 (a keyring sign-in loses its token at restart) open then, fixed on 2026-12-12 in [Part 8.10](roadmap/releases/rc-1/part-8/phase-10/CLOSEOUT.md); no Flatpak: [closeout](roadmap/releases/rc-1/part-8/phase-9/PART-8-CLOSEOUT.md); Phase 8.0's [results](roadmap/releases/rc-1/part-8/phase-0/PHASE-0-RESULTS.md)) and **Part 9** (Final Release Readiness, Documentation Consolidation & Publication: the authoritative release milestone; [plan](roadmap/releases/rc-1/part-9/PART-9.md), not started) are done ([decision](decisions/DECISIONS.md#2026-12-11--rc-1-part-7-closed-release-postponed-parts-8-and-9-added)). Nothing is published; Google Play production access was pending on 2026-12-11. Nothing is published; Google Play production access was applied for on 2026-12-10 and is under review. The version is still `0.9.0-beta.3`; RC 1 will be `1.0.0-rc.1`; stable `1.0.0` is a separate decision after RC 1's testing. Open issues: the [tracker's current status](BETA-BUG-TRACKER.md#current-status-2026-12-04-after-rc-1-part-1). Since 2026-11-19 Reflux is free and open source under GPL-3.0-or-later.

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

**Foundations without their full experience yet:** collections (franchise, manual and smart collections exist in the engine, with no screen: [V1.1](roadmap/releases/V1.1.md)); per-library membership (a server's library has a page under Sources, but an item belongs to one library only and libraries are not in the main navigation: V1.1).

## Platforms

| Target | In V1 | Distribution | Notes |
| --- | --- | --- | --- |
| Android phone and tablet | Yes | Google Play | One package, `dev.rsxdevelops.reflux` |
| Android TV / Google TV | Yes | Google Play | The same package; verified on the Google TV emulator, no physical Google TV device yet |
| Fire TV (Fire OS) | Yes | Amazon Appstore | A separate target with its own store and review, never described as Android TV |
| Windows | Yes | GitHub release (installer and zip) | Inno Setup installer since Beta 3; unsigned; signing is decided at gate G-WIN before 1.0; its audit is in RC 1 Part 2 |
| Linux | Yes | GitHub release (x64 tarball) | Needs the distribution's libmpv. An Ubuntu 26.04 `.deb` is built ([RC 1 Part 2](roadmap/releases/rc-1/PART-2.md#e-linux-installer-ubuntu-deb)) and was qualified on the developer's laptop in Part 3, with open risks; not yet released. The tarball stays supported |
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
| Beta 3 (`0.9.0-beta.3`, 2026-12-02) | The developer's personal issues B2-001 to B2-019; reliability, input, visual quality; the Windows installer | **Completed**: released 2026-12-02; qualified for beta distribution ([decision](history/beta-3/BETA-3-QUALIFICATION-DECISION.md)) |
| [RC 1](roadmap/releases/rc-1/README.md) (`1.0.0-rc.1`) | Part 1: bug and finding consolidation. Part 2: UX, the Ubuntu `.deb`, and quality of life. Part 3: physical Linux. Part 4: back to Windows. Part 5: the Linux risks in VMs, the website, release preparation and review. Part 6: Linux qualification and stabilisation. Part 7: RC1 qualification and release preparation baseline. Part 8: Linux distribution compatibility and installer expansion. Part 9: final release readiness, documentation consolidation and publication | **In progress**: Part 1 done on `rc-1` (2026-12-04); Part 2 complete (2026-12-07); Part 3 (physical Linux) closed administratively with risks carried forward (2026-12-08); Part 4 (Windows) closed 2026-12-09, the DualSense checks carried (no device) ([results](roadmap/releases/rc-1/RC1-PART-4-RESULTS.md)); Part 5 (Linux in VMs, the website, release preparation and review) complete 2026-12-10 ([closeout](roadmap/releases/rc-1/part-5/PART-5-CLOSEOUT.md)); **Part 6, Linux qualification and stabilisation, closed 2026-12-10 with the verdict PASS WITH DOCUMENTED LIMITATIONS** (B-159 and B-168 fixed; [report](roadmap/releases/rc-1/part-6/PART-6-QUALIFICATION-REPORT.md)); **Part 7, RC1 qualification and release preparation baseline, closed 2026-12-11** (completed with limitations; release postponed; [closeout](roadmap/releases/rc-1/part-7/PART-7-CLOSEOUT.md)); **Part 8, Linux distribution compatibility and installer expansion, in progress** ([plan](roadmap/releases/rc-1/part-8/PART-8.md); Phase 8.0 complete 2026-12-11, research only); **Part 9, final release readiness and publication, planned** ([plan](roadmap/releases/rc-1/part-9/PART-9.md)). Not released |
| [V1.0](roadmap/releases/V1.0.md) | Stable foundation: the benchmark loop, excellent on every V1 target | **Committed** |
| [V1.1](roadmap/releases/V1.1.md) | Your library, your way | **Planned** |
| [V1.2](roadmap/releases/V1.2.md) | Playback depth | **Planned** |
| [V1.3](roadmap/releases/V1.3.md) | More sources, easier installs | **Planned** |
| [V1.4](roadmap/releases/V1.4.md) | Personalisation and power-user customisation | **Planned** (direction approved; items are candidates) |
| [V1.5](roadmap/releases/V1.5.md) | The household | **Exploring** (direction approved; scope to be established) |
| [V2.0](roadmap/releases/V2.0.md) | Across your devices | **Long-term vision** |

**Why this order.** 1.0 adds no features: it proves the product that exists, and RC 1 first consolidates what is known and refines what is there. V1.1 comes first after it because organising and browsing a large library is the most-asked gap (the beta's B-027, B-038, B-040) and is already researched. V1.2 deepens playback, Reflux's centre, where the remaining work needs real hardware. V1.3 widens reach (sources and installation) once the core is settled, since every new adapter multiplies the qualification matrix. V1.4 lets viewers shape Home and the library once V1.1 has given them rows and views worth arranging. V1.5 builds the household on V1.1's per-profile settings and V1.4's customisation. V2.0 is reserved for what changes the architecture: state that moves between devices, with no Reflux account.

## RC 1: the release candidate

**Status:** In progress: Part 1 done on `rc-1` (2026-12-04); Part 2 complete (2026-12-07, on `3c4a875`; [verdict](roadmap/releases/rc-1/PHASE-TWO-RESULT.md#m-part-2-complete-2026-12-07)); the fix-only freeze applies; Part 3 closed administratively (2026-12-08, on `a0ff9a5`; [handover](roadmap/releases/rc-1/RC1-PART-3-RESULTS.md#14-final-disposition-and-part-4-handover)); Part 4 closed on 2026-12-09 ([results](roadmap/releases/rc-1/RC1-PART-4-RESULTS.md); the DualSense checks carried, no device; B-164 Not Reproduced beyond the refresh rate's minimum). Part 5 complete on 2026-12-10 as preparation and review, not platform qualification ([closeout](roadmap/releases/rc-1/part-5/PART-5-CLOSEOUT.md)); **Part 6 (Linux qualification and stabilisation) closed on 2026-12-10 with the verdict PASS WITH DOCUMENTED LIMITATIONS** ([report](roadmap/releases/rc-1/part-6/PART-6-QUALIFICATION-REPORT.md): B-159 and B-168 fixed); **Part 7 closed on 2026-12-11 (completed with limitations; release postponed; [closeout](roadmap/releases/rc-1/part-7/PART-7-CLOSEOUT.md)); Part 8 (Linux distribution compatibility and installer expansion) is complete on 2026-12-11, PASS WITH DOCUMENTED LIMITATIONS (the delegated technical closeout), with B-171 open ([closeout](roadmap/releases/rc-1/part-8/phase-9/PART-8-CLOSEOUT.md)); Part 8.10 (Linux credential persistence) fixed B-171 and B-172 on 2026-12-12, PASS WITH DOCUMENTED LIMITATIONS ([closeout](roadmap/releases/rc-1/part-8/phase-10/CLOSEOUT.md)); Part 9 (final release readiness and publication) is planned and not started.** Part 6's Linux prerequisites (the report's section 15), the `.deb`'s lifecycle among them, carry into them. RC 1 has not been released. Seven parts ([plan](roadmap/releases/rc-1/README.md)): [Part 3](roadmap/releases/rc-1/RC1-PART-3-LINUX-QUALIFICATION.md), physical Linux qualification; [Part 4](roadmap/releases/rc-1/RC1-PART-4-WINDOWS-QUALIFICATION.md), back to Windows; [Part 5](roadmap/releases/rc-1/part-5/README.md), the Linux risks, the website, release readiness and the release; Parts 3 and 4 added by the developer's decision of 2026-12-06, Part 5 by that of 2026-12-09, Parts 6 and 7 by that of 2026-12-10, and Parts 8 and 9 by that of 2026-12-11 ([decision](decisions/DECISIONS.md#2026-12-11--rc-1-part-7-closed-release-postponed-parts-8-and-9-added)); RC 1 is not capped at nine and is extended further only by another decision. **Scope lifecycle:** Part 1's consolidation and approved corrections; then Part 2's approved scope only; once Part 2 is complete, a [fix-only freeze](roadmap/releases/rc-1/README.md#scope-lifecycle-and-the-fix-only-freeze) (no new features, redesigns or scope; fixes, regressions, stability and release blockers only; exceptions by the developer's explicit approval) until the candidate is cut, which still depends on RC 1's exit criteria.

- **[Part 1: bug and finding consolidation](roadmap/releases/rc-1/PART-1.md).** Reconcile the tracker, the personal issues B2-001 to B2-019, audits and earlier fixes against the current code; find duplicates, regressions and unrecorded findings; dispose of each entry on evidence; produce the V1.0 blocker list; B-061's disposition. The developer will add smaller findings when Part 1 begins.
- **[Part 2: UX, Linux installer and quality of life](roadmap/releases/rc-1/PART-2.md).** Settings and profile structure (with nested Back on phones); the player's menus, an episode browser, Info out of the ordinary menus and behind an advanced route that needs no setting, the speed selector, the chapter-skip audit; the search keyboard's placement compared by prototype; the Windows installer audit; the Ubuntu `.deb`; a walk of every screen on every form factor; automated UI coverage.
- **[Part 3](roadmap/releases/rc-1/RC1-PART-3-LINUX-QUALIFICATION.md) and [Part 4](roadmap/releases/rc-1/RC1-PART-4-WINDOWS-QUALIFICATION.md)** (closed). Physical Linux on the developer's laptop, and Windows: the suite, the installer, Steam, controllers.
- **[Part 5](roadmap/releases/rc-1/part-5/README.md)** (complete, 2026-12-10, [closeout](roadmap/releases/rc-1/part-5/PART-5-CLOSEOUT.md)). Its release execution moved to Part 7, whose release then moved to Part 9. Phase 1: B-159, B-160 and B-161 dispositioned on evidence and a Linux regression pass, in the Ubuntu 26.04 and CachyOS VMs (no physical Linux; a VM result is never called physical). Phase 2: the website redesigned and verified (not deployed), store and website images through LaunchFrame, a product video, the GitHub, Google Play and Amazon releases prepared (not submitted). Phase 3: `1.0.0-rc.1` through the existing release chain as a pre-release, the upgrade from Beta 3 kept, physical acceptance on the developer's devices, the website deployed, publication verified.
- **[Part 6](roadmap/releases/rc-1/part-6/PART-6.md): Linux qualification and stabilisation** (closed 2026-12-10, **verdict PASS WITH DOCUMENTED LIMITATIONS**, [qualification report](roadmap/releases/rc-1/part-6/PART-6-QUALIFICATION-REPORT.md)). Run on the developer's physical laptop, the VMs being unreachable. Most runs were off-screen (nested GNOME and KWin on its Intel GPU, a private sound graph); after the developer reproduced B-159 on screen and authorised control of the desktop, on screen.
  - **B-159:** fixed and verified on screen. Two-plane frames drawn on Intel's OpenGL were corrupted; Reflux now draws them as three planes. A first verdict, FAIL because of B-159, was superseded the same day.
  - **B-168:** found and fixed in Java's X11 toolkit.
  - **B-165:** not reproduced as in the VM.
  - **B-161:** as in the report.
  - **Part 7's Linux prerequisites:** listed in the report, section 15.
- **[Part 7](roadmap/releases/rc-1/part-7/README.md): RC1 Qualification & Release Preparation Baseline** (**closed 2026-12-11, completed with limitations; release publication postponed**; [closeout](roadmap/releases/rc-1/part-7/PART-7-CLOSEOUT.md)). Phases 7.0 environment and release baseline, 7.1 final qualification, 7.2 candidate build and artifact verification, 7.3 distribution readiness assessment, 7.4 conditional go/no-go (CONDITIONAL GO, historical, not current approval), 7.5 release execution handoff (prepared, not executed, superseded for execution). No release was executed.
- **[Part 8](roadmap/releases/rc-1/part-8/PART-8.md): Linux Distribution Compatibility & Installer Expansion** (complete on 2026-12-11, PASS WITH DOCUMENTED LIMITATIONS (the delegated technical closeout), [closeout](roadmap/releases/rc-1/part-8/phase-9/PART-8-CLOSEOUT.md); [Linux packages](release/LINUX-PACKAGES.md)). Packaging and a support matrix beyond Debian: Fedora and RPM-based, Arch-based, immutable and atomic (Flatpak), portable formats; each claim backed by a test.
- **[Part 9](roadmap/releases/rc-1/part-9/PART-9.md): Final Release Readiness, Documentation Consolidation & Publication** (planned, not started). The authoritative release milestone: consolidation, reassessment of every issue, a fresh candidate, a fresh go/no-go, the developer's approval, then separately authorised publication. RC 1 is not published with a known major or release-blocking defect.
- **After RC 1:** the developer chooses between a separate stable `1.0.0` process (no release-blocking defect) and `1.0.0-rc.2` (blocking defects fixed); RC 1 is never replaced ([Part 5](roadmap/releases/rc-1/part-5/README.md#after-rc-1-the-release-decision)).
- **Release-gate decisions** (2026-12-04; [details](roadmap/releases/rc-1/README.md#release-gate-decisions)): B-061 a known issue, not a V1.0 blocker; the `.deb` targets Ubuntu 26.04 first (pending its qualification), 24.04 only after a desktop check, no `.rpm`; G-WIN's eligibility check runs in RC 1 and G-WIN stays open; V1.0's physical-hardware criteria stay as written.

## V1.0: stable

**Theme:** stable foundation. **Status:** Committed. **Confidence:** high in scope; no date. **Plan:** [V1.0.md](roadmap/releases/V1.0.md).

A stability and quality release: reliable playback and browsing, stable profiles and sources, reliable offline and watch state, release integrity, installation and upgrades, platform qualification, and every known issue dispositioned. No feature expansion.

### V1.0 criteria

The seventeen criteria, and the known gaps against them, are in [V1.0.md](roadmap/releases/V1.0.md#criteria). Gaps today (2026-12-03): physical hardware (7, 12), upgrade evidence (11), Linux installation (15, addressed by RC 1 Part 2), the platform decisions (17).

## V1.1: your library, your way

**Status:** Planned. **Confidence:** high. **Plan:** [V1.1.md](roadmap/releases/V1.1.md).

Multi-library membership and browsing (B-027); sorting and filtering for Movies and Shows (B-038); collections browsing and management on the existing engine; Home discovery and variety with deterministic, explained rows (B-040). The collapsible sidebar is already implemented and is not V1.1 work.

## V1.2: playback depth

**Status:** Planned. **Confidence:** medium (hardware-dependent). **Plan:** [V1.2.md](roadmap/releases/V1.2.md).

Audio passthrough; desktop HDR output; Android background audio and downloads; desktop media keys and system media controls; multi-part and disc structures; subtitle styling and picture controls. Server-assisted playback negotiation beyond Jellyfin's existing negotiation is a research candidate.

## V1.3: more sources, easier installs

**Status:** Planned. **Confidence:** medium. **Plan:** [V1.3.md](roadmap/releases/V1.3.md).

Emby and DLNA; Plex Home managed users; a Flatpak evaluation; desktop update notifications; "Open with Reflux"; Linux sign-ins kept across restarts without a Secret Service (after a security review; until then they are kept for the session only, never in the open); casting re-evaluated. The Ubuntu `.deb` is RC 1 Part 2's, not V1.3's.

## V1.4: personalisation and power-user customisation

**Status:** Planned (direction approved by the developer, 2026-12-04; items are candidates). **Confidence:** medium. **Plan:** [V1.4.md](roadmap/releases/V1.4.md).

Customisable Home sections (reorder, hide, configure rows), assigned here; profile-specific Home layouts; library presentation, artwork and presentation preferences; customisable keyboard shortcuts; advanced playback preferences; configurable application behaviour. Defaults stay excellent with nothing changed.

## V1.5: the household

**Status:** Exploring (the developer, 2026-12-04: the direction is approved, the detailed scope is still to be established). **Confidence:** low to medium. **Plan:** [V1.5.md](roadmap/releases/V1.5.md).

Candidates, none committed: guest mode; per-profile source and download visibility; profile-specific playback and interface preferences; a profile-specific Home (after V1.4); better profile switching; PIN and privacy improvements; parental controls research; the shared-device experience. Controller remapping is not placed here.

## V2.0: Reflux across your devices

**Status:** Long-term vision. **Confidence:** low. **Plan:** [V2.0.md](roadmap/releases/V2.0.md).

Encrypted profile export and import; local-network transfer; watch-state and preference synchronisation; playback handoff; an external integration interface; optional intelligent search and recommendations; themes; further platforms by evaluation. Local first: no mandatory Reflux account or cloud backend.

## Research candidates

Unassigned, each needing research and the developer's decision before any placement ([CANDIDATES.md](roadmap/research/CANDIDATES.md)): controller remapping (F-005); video-synchronised haptics (F-003, deferred by the developer on 2026-11-20 and not on the public roadmap until its research is reviewed); whether controller rumble adds enough to keep; automatic intro detection (separate from refining chapter-based skips); server-assisted playback negotiation; a TV mini-player (unassigned by the developer's decision, to be reconsidered when the television experience and playback workflows are planned); further source protocols.

**Reflux Pro:** nothing is decided; 1.0 is free (GPL) and supported by donations, and nothing is ever taken from V1.

## Not planned

Social features and Watch Together, a Reflux streaming service, a mandatory account or cloud backend, AI required for basic features, server administration, and a transcoding stack of Reflux's own unless a product requirement justifies one.

## Ecosystem notes (2026-11-21)

Read to check placement, not to copy feature lists. Current Jellyfin and Plex clients (Infuse 8.5, Plezy, Swiftfin) compete on library sorting, filtering and per-library browsing, and Infuse on format support and background downloads; that supports V1.1's placement and V1.2's background work. Live TV, Watch Together and server-side request integrations, common in those clients, stay outside Reflux's product principles (player first, local first) and are not planned. Sources: Firecore's Infuse 8.5 notes (firecore.com/blog/infuse-85-smarter-streaming), the Plezy App Store listing, perfectmediaserver.com's tvOS client guide.

## Public roadmap source

The website's roadmap (`website/src/roadmap.js`) is this plan, simplified. It shows each stage's theme, status, and three to five plain-language items; it never shows an item as released before it is in a downloadable build, never shows issue IDs, audit findings or research candidates as promises, never shows F-003, shows RC 1 and V1.4 as plans whose details can change, and marks V1.5 and V2.0 as exploration (on the site, "Exploring" stands for both Exploring and Long-term vision). RC 1 appears as one stage whose items cover both parts in plain words. When this file changes, that file changes in the same commit.

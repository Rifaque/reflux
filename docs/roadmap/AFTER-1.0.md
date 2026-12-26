# After 1.0: proposals

**Everything here is a proposal. None of it is approved, scheduled or committed, and no date is attached to any of it.** Product status is [ROADMAP.md](../ROADMAP.md)'s alone; issue states are the [tracker](../BETA-BUG-TRACKER.md)'s. A proposal moves into a release only by the developer's decision, recorded in [DECISIONS.md](../decisions/DECISIONS.md).

The version numbers 1.1 to 1.5 are used here again. They are **not** the old plans of those names: those were [taken into 1.0](../decisions/DECISIONS.md#2026-12-13--10-absorbs-11-to-15-the-completion-programme) on 2026-12-13 and are kept as [history](../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15). The releases below are additional work after 1.0. Beta 4's scope is not changed by anything in this document.

## Direction

| Version | Proposed identity | Main content |
| --- | --- | --- |
| 1.0 | A complete, polished film and television experience on every target | [Release criteria](releases/V1.0.md) |
| [1.1](#11-reliability-and-playback-intelligence) | Make Reflux more reliable, intelligent and predictable in everyday use | Segment detection, subtitles, languages, watch state, source availability |
| [1.2](#12-visual-refinement-and-playback-experience) | Make Reflux substantially more enjoyable to use, especially during playback | Phone and tablet player, multi-part films, editions, collections |
| [1.3](#13-advanced-audiovisual-experience) | Improve advanced video and audio output | HDR, passthrough, surround, diagnostics |
| [1.4](#14-personalisation-profiles-and-household) | Make Reflux feel like a personal streaming application for different people in a household | Profiles, parental controls, themes, more sources |
| [1.5](#15-cross-device-experiences) | One continuous media experience across devices | Handoff, phone as remote, Watch Together (conditional) |
| [2.0](#20-reflux-web) | A complete Reflux client in the browser | Reflux Web |
| [1.6 or 2.x](#music) | Music, to be studied separately | Not assigned |
| [Unplaced](#reflux-mini-media-server) | Desktop Reflux shares a local library | Exploratory |

### Philosophy

- Reflux stays focused on **films and television**. It is not becoming a broad media-management application.
- It works equally well for people who use Jellyfin, Plex, Emby or another server, for people with local folders, and for people who only want a good player.
- It stays approachable. More features do not automatically make a better product; advanced options use progressive disclosure.
- Each release has one coherent identity and improves the product meaningfully across platforms. A platform-specific feature is fine; a release that changes phones and leaves desktop and television almost as they were is not.
- The principles of [PRODUCT.md](../product/PRODUCT.md) hold: local first, no mandatory account.

### Platforms

Four categories are considered for every proposal. A design for one does not automatically suit another.

| Category | Targets | Needs |
| --- | --- | --- |
| Desktop | Windows, Linux | Keyboard and mouse |
| Mobile | Android phones | Touch-friendly controls |
| Tablet | Android tablets | Layouts that use the space, not a stretched phone |
| Television | Android TV, Google TV, Fire TV (Fire TV Stick included) | Remote navigation, focus, simple screens |

## 1.1: reliability and playback intelligence

Make existing capabilities work consistently before adding interface.

**Automatic intro detection and skipping.** Skip intro appears today only where a file's chapters name an intro, and many files have no chapters. Study detection that does not depend on chapters: markers the server provides (Jellyfin, Plex, Emby), audio or video fingerprints, segments repeated across a season's episodes, recurring opening sequences, local analysis, and community or external data where licensing and reliability allow. Detected segments are kept distinct from verified ones; a repeated sequence is not necessarily an intro. Wanted: automatic identification, a consistently available Skip intro, reliable timestamps, one interface for every provider, a quiet fallback. Playback never depends on chapters.

**Automatic credits detection and skipping.** Find where the end credits start in films and episodes and offer Skip credits. Credits must be told apart from dark or slow scenes, post-credit scenes preserved, and narrative never skipped. Automatic skipping only once detection is reliable, and as the viewer's choice. Server markers may complement local detection.

**Subtitle management.** Partly built; audit before adding. Check track selection, embedded and external files, language identification, persistence, rendering consistency, timing, styling, behaviour under server conversion, and all four platform categories. The aim is complete and dependable.

**One-tap subtitles.** Turn subtitles on or pick a track without a deep menu, the same way by touch, mouse, keyboard, controller and remote, remembering preferences and choosing the right track.

**Subtitle search and download.** Search by title and by release or file, filter by language, download, attach to the right work, avoid wrong matches, manage storage. Pursued only with a viable provider at acceptable cost: study API availability, licensing, rate limits, authentication, whether an account is needed, and running and maintenance cost. No service is assumed to be free to integrate.

**Preferred audio and subtitle languages.** Partly built; audit first. Are preferences global or per profile, is the right audio chosen, do subtitles follow them, do fallback languages work, is it the same for every source.

**Playback and watch-state reliability.** The case to fix: a film is watched on a laptop and closed, a tablet is opened at once, and it shows the old position, needs a manual refresh, or starts from the beginning. Study progress reporting, refresh and invalidation, polling or events, delayed server updates, consistent Continue Watching, conflict resolution, stale caches and concurrent playback. Use what media servers already offer before considering any synchronisation service of Reflux's own.

**Source availability and Home clutter.** With several sources (a server, a folder on the device, perhaps Plex or Emby), an unreachable one should not fill Home or Movies; what can be played should be easy to find. The Media Core, not only the interface, should expose availability: available, temporarily unavailable, disconnected, offline, permission denied, checking, removed. Decide how unavailable works are shown, whether available copies come first, whether away sources are hidden, grouped or marked, how reconnection restores them, and how duplicates across sources are treated.

**Reliability, privacy and usability.** A foundation workstream: connections and recovery from interruptions, error handling, cache correctness, data consistency, storage, privacy, permissions, accessibility, settings, error messages, loading states, offline and degraded use. No new block of administration or library management.

**Not in 1.1:** discovery by actor, missing-episode or missing-credits reports, library-health dashboards, elaborate library intelligence, unneeded AI recommendations, and anything mainly for server administrators. Detection can help without listing every problem it finds.

## 1.2: visual refinement and playback experience

**Phone player (the main feature).** Better placement of controls, more intuitive seeking, brightness and volume gestures, smoother portrait and landscape changes, better fullscreen and system-navigation behaviour, easier audio and subtitle choice, better playback information, one-handed use, larger touch targets, cleaner controls while playing.

**Tablet player.** Its own design, not a stretched phone: control placement, use of space, both orientations, overlays, side panels where useful, touch and keyboard.

**Multi-part films.** One film stored in several files plays as one: sequential playback with automatic transition, combined progress, correct Continue Watching, seeking across parts, missing parts, shared metadata and artwork. This is not a collection of separate films.

**Alternate editions.** Theatrical, extended, director's cut, remastered, releases with different running times: related to one work, not listed as unrelated duplicates, with a preferred version the viewer can choose.

**Collections.** Landing pages, artwork, order, progress, Continue Watching, collections across sources, manual and server-provided collections.

Multi-part films (one work, several files), editions (one work, different cuts), related films and collections (independent works) stay distinct. A collection is not automatically a playlist. 1.2 is not a bundle of unrelated cosmetic changes.

## 1.3: advanced audiovisual experience

These depend on device capabilities, playback pipelines, operating systems and output hardware, and need testing on real equipment.

**HDR.** HDR10 first; then HDR10+, Dolby Vision and HLG according to what platforms and hardware really support. Study codec and profile support, hardware decoding, display detection, colour spaces, bit depth, metadata, output, SDR fallback and device limits. Decoding an HDR file does not mean the screen shows HDR.

**Audio passthrough.** Dolby Digital, Dolby Digital Plus, TrueHD, DTS, DTS-HD MA, multichannel PCM, Atmos-compatible streams. **Decoding** is Reflux or its engine turning the track into sound for the operating system; **passthrough** hands the encoded stream to equipment that decodes it. Selection follows capability, not one universal switch.

**Surround.** Respect channel layouts, detect outputs, downmix where needed, fall back safely; a preferred mode that is unavailable never leaves playback silent.

**Playback diagnostics.** Video codec and profile, resolution, frame rate, HDR format, audio codec and channels, decoder, output mode, Direct Play, Direct Stream or conversion, and why a preferred output was not used. For viewers and developers diagnosing playback, not a server console.

Compatibility and graceful fallback matter more than a list of formats. Nothing is claimed that has not been verified on hardware.

## 1.4: personalisation, profiles and household

Without complicating settings.

**Profile selection.** Open Reflux, see the profiles, choose one, arrive on its Home, switch later without restarting. Remote on television, touch on phones, a responsive layout on tablets, mouse and keyboard on desktop. The interaction of streaming services is a reference, not their design.

**Household profiles.** Create, edit, delete and switch; preferences, watch context, avatars and customisation per profile. A person does not become a new profile by installing Reflux on another device.

**Kids profiles.** Age-rating limits, content filtering, restricted settings, library visibility per profile, restricted switching, PIN-protected adult profiles, visible parental-control state. Ratings differ between metadata providers and servers, so normalisation and fallback need study.

**Parental controls.** A real permission and restriction model, not hiding a few titles: age filtering, profile restrictions, protected settings and adult profiles, limits on switching, enforced on every platform. A child cannot get past them by choosing another profile.

**Per-profile preferences.** Audio and subtitle language, subtitle appearance, playback preferences, restrictions, theme, accent colour, Continue Watching, library presentation. Audit what exists first.

**Themes.** Light and dark, a few accent colours, backgrounds, per-profile themes, subtle effects, consistent on all four categories. A small, careful set; quality over number; no marketplace in 1.4.

**More sources**, as supporting work rather than the identity of the release:

- **NFS:** discovery and configuration, permissions, mounting or direct access, interruptions, platform differences.
- **Emby:** a server integration that behaves in the Media Core like Jellyfin and Plex.
- **DLNA/UPnP:** discovery and browsing. A discovered item is not necessarily playable on every device.
- **External drives** (Android, Windows, Linux): detection, permissions, disconnection and return, stable identity, changing mount points, duplicates, restoring the library. A disconnected drive never corrupts the library or creates duplicates on return.

**Not in 1.4:** complicated household administration, an open theme marketplace, social features, large administration screens, anything that makes ordinary playback harder.

## 1.5: cross-device experiences

Builds on 1.4's profile model. Three identities are kept apart:

| Identity | Holds |
| --- | --- |
| Profile | Profile ID, preferences, restrictions, viewing context, watch state |
| Device | Device ID, installation, capabilities, connection state, pairing |
| Playback session | Media, position, state, session information |

One profile is usable on a laptop, phone, tablet and television.

**Playback handoff (priority).** Watch on a laptop, close, open the tablet, find the film, resume at the latest reliable position. Server-synchronised Continue Watching is the foundation. Study media and profile identity, freshness, position sync, several copies, concurrent playback, conflicts, interruptions and late server updates. Reliable resume comes before moving a live playback.

**Phone as remote for Android TV and Fire TV.** Navigate, search, browse films, shows and collections, play, pause, seek, choose audio and subtitles, change volume where supported. The television states what it can do and the phone shows only that. Study discovery, pairing, authentication, reconnection, network changes, several controllers, pairing expiry and compatibility. A remote that fails is worse than none.

**Watch Together (conditional).** Shared sessions, participants, synchronised pause and seek, drift, reconnection, different speeds, different copies, editions and servers. It is much harder than handoff: handoff moves one viewer's place; Watch Together keeps several players in step. If it cannot be made reliable it moves to 2.x, and handoff is never weakened for it. The roadmap's standing list currently says Watch Together is not planned ([below](#what-differs-from-the-rest-of-the-roadmap)).

## 2.0: Reflux Web

A complete client in the browser, not a dashboard or companion: library browsing, films and shows, details, search, collections, playback, subtitle and audio choice, watch-state sync, profile selection, settings, responsive layouts, keyboard navigation and suitable remote interaction.

**Browser playback** needs its own study: codecs, browser differences, audio output, subtitle rendering, HDR, Direct Play, conversion, native browser playback and fallback. No browser is assumed to play everything; the strategy follows capability.

**An early web beta** may start as a separate effort while 1.x continues, to test the architecture, browsers, playback and layouts and collect feedback. Nothing in the native applications depends on it.

## Music

The only further kind of media under consideration (1.6 or 2.x). Artists, albums, tracks, playlists, queues, playback, background audio, a persistent mini-player, music navigation and metadata. It is not just another category: it changes library structure, playback architecture, navigation and Now Playing. The recommendation is to study it separately, probably for 2.x, not to assign it to 1.6 by default, and to commit to nothing before the implications are understood. Photos and home videos are not part of the direction.

## Reflux Mini Media Server

**Exploratory. Not part of 1.4, 1.5 or any other release**, and kept here in full because it could set Reflux apart.

### Problem

Many people have no media server, only some films and episodes on a PC or laptop. Reflux plays them there, but they cannot easily be reached from a phone, tablet or television without installing and configuring a server such as Jellyfin. The idea: desktop Reflux shares chosen local media with other Reflux devices on the local network.

### Proposed experience

It should be simple enough for someone who has never set up a media server.

| Device | Steps |
| --- | --- |
| Desktop host | Open Reflux, go to Sources, pick a local source or folder, choose **Share with devices**. A lightweight sharing service starts and shows a QR code and a pairing code |
| Phone or tablet | **Add nearby Reflux device**, scan the QR code, confirm pairing; the desktop's source appears in the library |
| Android TV or Fire TV | **Add source**, **Connect to Reflux on your network**, enter the pairing code |

### Positioning and capabilities

A sharing service inside desktop Reflux, not a replacement for Jellyfin, Plex or Emby. Candidate capabilities: local discovery, secure pairing, QR and short codes, a local HTTP API, browsing, metadata and artwork, direct streaming with HTTP range requests for seeking, several clients, progress, connection management, device revocation, and full cleanup when sharing is switched off.

### First limits

No remote access over the internet, cloud relay, accounts, transcoding, public sharing, complex administration, or importing and reorganising media. Local network only is a real security boundary, not a setting's wording.

### Security to study

Temporary pairing credentials, authenticated device tokens, revocation, which network interfaces listen, local-network binding, firewall configuration, protected media access, pairing expiry, and keeping unpaired devices away from personal files. A QR code never exposes a permanent unauthenticated media address.

### Technical challenges

| Area | Concern |
| --- | --- |
| Discovery | Finding desktop hosts reliably |
| Network isolation | Some routers block device-to-device traffic |
| Address changes | The desktop's address can change |
| Sleep | A sleeping host is unavailable |
| Streaming | Correct seeking and range requests |
| Multiple clients | Concurrent streams |
| Firewalls | Windows and Linux permissions |
| Android | Local-network permission |
| Authentication | Secure pairing and access |
| Source identity | A stable place in each client's library |

### Direction and placement

Reuse the Media Core and source abstraction; consider a separate small service for the API, discovery, pairing, authentication, streaming and access control. No protocol is chosen before the architecture has been inspected. Suggested placement: research and a proof of concept during 1.x, a proper implementation in 2.x, earlier only if feasibility is shown without harm to existing behaviour.

## Deferred, rejected, conditional

**Deferred** (may be reconsidered): Watch Together if 1.5 finds it too complex; music; a theme marketplace; AI recommendations; advanced library intelligence; missing-episode reports; library-health dashboards; more administration; a full Mini Media Server; anything needing infrastructure not yet justified.

**Rejected for the current direction** (not brought back without an explicit product decision): photo libraries, home videos, general file management, social features, excessive administration, and features mainly for server administrators. Reflux reading the home videos a Jellyfin server lists, as Beta 4 does, is not home-video management.

**Conditional:**

| Proposal | Only if |
| --- | --- |
| Watch Together | It is reliable |
| Subtitle download | A provider's cost and licence work |
| HDR and Dolby Vision | Hardware and platforms are verified |
| Passthrough | It falls back gracefully |
| Phone as remote | Pairing and execution are reliable |
| Mini Media Server | Security and complexity are acceptable |
| Music | Its wider consequences have been weighed |

## Dependencies across releases

- **Media Core** represents, once and not per screen: media identity, editions, multi-part works, collections, source identity, source availability, playback state, media segments, audio and subtitle tracks, and device playback capabilities.
- **Profile, device and session identity** stay separate. 1.4 establishes profiles; 1.5 adds continuity on them.
- **One capability model** serves 1.3 and 1.5: video decoding, HDR, audio decoding, passthrough, surround, input methods, display, network.
- **One source abstraction** covers Jellyfin, Plex, Emby, NFS, DLNA, external drives and a possible Mini Media Server, through adapters, without fragmented library behaviour.
- **Interface complexity:** profiles, controls, themes, sources and device controls must not overwhelm ordinary use, above all on television.

## Against the code today

Read on branch `integrate/beta-4` (`f46ef52e`) on 2026-12-22. "Built" means present in the source, not necessarily released or verified on every device; criterion states are the [register](../product/CRITERIA.md)'s. Criterion families cited as "deferred" were put after Beta 4 by [D-86](../decisions/DECISIONS.md#beta-4-programme).

| Proposal | State | What exists, and what does not |
| --- | --- | --- |
| Intro detection | Not built | Only chapter names (`SkipSegments`, `core/playback/PlayerExtras.kt`). Server markers are not read; no fingerprinting |
| Credits detection | Not built | Skip credits from chapter names only; it goes to the next chapter or the end |
| Subtitle management | Partly built | Embedded and external tracks, per-work memory ([WATCH_STATE.md](../product/WATCH_STATE.md#profiles)), appearance and placement (`SubtitleStyle`); delay on desktop only. Subtitle criteria SUB-02 to SUB-04 are partly deferred |
| One-tap subtitles | Partly built | A subtitle list in the player and automatic selection (`TrackSelector`); no one-press on and off |
| Subtitle search and download | Not built | Downloads carry the subtitle files a source already has (`library/Offline.kt`) |
| Preferred languages | Partly built | Ordered audio and subtitle languages (`core/playback/TrackSelector.kt`), per profile with device fallback (PROF-04). Needs the audit across sources and engines |
| Watch-state reliability | Partly built | One state per work, reconciliation, handoff between copies ([WATCH_STATE.md](../product/WATCH_STATE.md)). Jellyfin is read again at availability checks and before resuming; Plex implements no such short read and is compared at a scan |
| Source availability | Partly built | `Availability` has only available, unavailable, unknown; away sources stay in the library; Home's top and Best Version prefer what can be played; sign-in failures are said. No disconnected, permission-denied or removed states, and no rule for other rows and pages |
| Reliability, privacy, usability | Ongoing | [PRIVACY.md](../release/PRIVACY.md); the tracker |
| Phone and tablet player | Partly built | A touch, pointer, controller and remote player, a mini-player and picture-in-picture ([PLAYER-SPEC.md](../engineering/PLAYER-SPEC.md)). No brightness or volume swipe gestures were found |
| Multi-part films | Partly built | `cd`, `disc` and `pt` numbers are parsed and stored (`MediaVersion.part`), and the files share one film; they are offered as separate copies, not played in sequence. PLAY-07 is deferred |
| Alternate editions | Largely built | Edition labels, one work with several versions, pinning, different-cut timelines (`core/watch/Timeline.kt`). Presentation can still improve |
| Collections | Largely built | Franchise, manual and smart collections across sources, a page, ordering (`library/Collections.kt`, `ui/screens/CollectionsScreen.kt`). Server collections are not imported; no collection progress or Continue Watching link was found |
| HDR | Partly built | HDR read from files; Android display ranges read; a desktop HDR output setting, off by default. Never verified on an HDR screen (PLAY-03) |
| Passthrough | Partly built | Per-format settings and `PassthroughPolicy`; never verified on a receiver (PLAY-01, PLAY-02) |
| Surround | Partly built | Output channels are read on Android and learned on desktop ([PLAYBACK.md](../product/PLAYBACK.md)); layouts unverified on equipment |
| Playback diagnostics | Largely built | "Playback details" in the player and the delivery evidence (`core/playback/PlaybackEvidence.kt`); reasons for a refused output are only partly given |
| Profile selection, household profiles | Built | Who's watching, per-profile state, server accounts and PINs, guest, a managing role, sources hidden per profile. A profile's mark is its initial; no chosen avatars |
| Kids profiles, parental controls | Not built | Content ratings are shown in details, not enforced. PROF-08 is deferred ([D-35](../decisions/DECISIONS.md#beta-4-programme)) |
| Per-profile preferences | Largely built | Languages, subtitle behaviour and appearance, contrast, motion, atmosphere, poster size, Home rows; no theme or accent |
| Themes | Not built | One dark interface with no colour of its own ([DESIGN.md](../product/DESIGN.md)); more contrast is a preference |
| NFS | Not built | SMB and WebDAV are the network protocols |
| Emby | Not built | SRC-05 is deferred |
| DLNA/UPnP | Not built | SRC-06 is deferred |
| External drives | Partly built | Folders on attached storage can be added (`android/.../storage/StorageFolders.kt`); an away source keeps its library; downloads can go to a removable drive on desktop. Identity across changed mount points is unproven |
| Playback handoff | Partly built | Resume through a server's watch state; nothing between local-only devices |
| Phone as remote | Not built | No discovery or pairing |
| Watch Together | Not built | |
| Reflux Web | Not built | `website/` is the product's site, not a client |
| Music | Not built | A Jellyfin server's music videos are read; no music library or player |
| Mini Media Server | Not built | Desktop Reflux serves nothing |

## Viability estimates

**Preliminary**, from research before the implementation was inspected, out of 10. They are not engineering conclusions and are to be revised.

| 1.1 | | 1.2 | | 1.3 to 1.5 | | Later | |
| --- | ---: | --- | ---: | --- | ---: | --- | ---: |
| Intro detection | 8.5 | Phone player | 10 | HDR | 7 | Reflux Web | 8.5 |
| Credits detection | 8 | Tablet player | 9.5 | Passthrough | 7.5 | Music | 7.5 |
| Subtitle management | 9.5 | Multi-part films | 9 | Surround | 8 | Mini Media Server | 8.5 |
| Subtitle search | 8 | Editions | 8.5 | Profile selection | 10 | | |
| Preferred languages | 10 | Collections | 9 | Kids profiles | 9 | | |
| Watch state | 9.5 | | | Parental controls | 8.5 | | |
| Source availability | 9.5 | | | Themes | 9.5 | | |
| Reliability, privacy | 10 | | | NFS | 8 | | |
| | | | | DLNA | 7.5 | | |
| | | | | Emby | 9 | | |
| | | | | External drives | 8.5 | | |
| | | | | Handoff | 8.5 | | |
| | | | | Phone as remote | 8 | | |
| | | | | Watch Together | 6 | | |

## Feasibility studies needed

Before any of these is placed: intro and credits detection (method, cost on low-end devices, accuracy, licensing of external data); subtitle providers; HDR and passthrough on named hardware; NFS and DLNA; external-drive identity; rating normalisation for parental limits; phone-as-remote discovery and pairing; Watch Together; browser playback for Reflux Web; music; the Mini Media Server's security and network behaviour.

## Open questions

1. What of the deferred Beta 4 criteria that touch these proposals (Emby, DLNA, multi-part films, parental ratings, some subtitle and playback items) is still owed to 1.0, and what moves here?
2. Which availability states can the Media Core tell apart reliably for each source, and what does each do to Home and browsing?
3. Where do detected segments live, how are they marked verified, and are they shared between profiles and devices?
4. How do profiles and watch state travel between devices that share no server, without a Reflux account or cloud? Is the 1.5 handoff limited to server sources?
5. Is a device identity, separate from today's per-account identities, needed, and how is it paired?
6. Who serves Reflux Web: a media server, a desktop Reflux, or a static application talking to servers? This ties 2.0 to the Mini Media Server.
7. How does a Reflux-hosted server fit the principle of no Reflux server, and is its API the one the phone remote and handoff use?
8. Can themes and accent colours coexist with the design rule that the interface has no colour of its own?
9. How are parental limits enforced on downloads, search, launcher rows, links and server accounts, and what does an unrated work do?
10. Is Watch Together a change of the standing decision, or does it stay excluded?

## Earlier direction for 2.0

Before these proposals, 2.0 was described as **Reflux across your devices**, a long-term vision with low confidence, still on the [public roadmap](../ROADMAP.md#v20-reflux-across-your-devices). Its items have no other home and are kept:

- an encrypted profile export and import, then local-network transfer with QR or code pairing;
- watch-state and preference synchronisation between a household's devices, and playback handoff;
- an external integration interface for assistants and other applications, on semantic actions, one playback session and the profile as the identity boundary;
- optional intelligent search and recommendations above the deterministic engine, never required for the basics;
- themes;
- further platforms by evaluation: iOS and iPadOS, and Vega OS.

Unchanged principles: local first, no mandatory account or cloud backend, nothing sent to the people who make Reflux, AI never required. Each item needs its contract, conflict rules and a security review first. Research from milestones M8 to M13 is in [BETA-1.md](../history/BETA-1.md#decisions).

## What differs from the rest of the roadmap

These need the developer's decision; nothing has been changed to settle them.

| Topic | Elsewhere | Here |
| --- | --- | --- |
| Releases after 1.0 | [ROADMAP.md](../ROADMAP.md#the-path): not planned | Proposals only |
| 2.0 | Across your devices | Reflux Web; handoff in 1.5, themes in 1.4 |
| Watch Together | [Not planned](../ROADMAP.md#not-planned) | Conditional 1.5 candidate |
| Intro detection | An unassigned [research candidate](../ROADMAP.md#research-candidates) | Proposed for 1.1 |
| Emby, DLNA, multi-part films, parental ratings | Approved for 1.0, deferred past Beta 4 by D-86 | Proposed for 1.2 and 1.4 |
| Themes | Deferred; one visual identity | Proposed for 1.4, marketplace deferred |

## Research references

Useful comparisons, not specifications: Netflix (profiles, household, player), Infuse (browsing, playback), VLC (controls, compatibility), Jellyfin (integration, collections), Plex (integration, cross-device), Emby (integration, remote control), Kodi (organisation, playback). Verify current documentation and APIs before any technical claim.

Other unassigned ideas, such as controller remapping, video haptics and a television mini-player, are in [CANDIDATES.md](../ROADMAP.md#research-candidates).

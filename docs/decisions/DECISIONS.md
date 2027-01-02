# Reflux Decision Log

> A path such as `history/BETA-2.md` in an older entry is the name a page had then. Those pages are in Git: [closed versions](../release/BETA.md#closed-versions).

## 2026-10-08 — Product identity

Reflux is treated as a universal media player rather than a Jellyfin-specific client.

## 2026-10-08 — Jellyfin architecture

Jellyfin is a source adapter, not the application foundation.

## 2026-10-08 — Local-first

Local media and locally cached library state are first-class. Core functionality must not require a Reflux account.

## 2026-10-08 — Virtual organization

Reflux may organize media virtually, but must not silently rename, move, delete, or otherwise modify user media files.

## 2026-10-08 — Automatic metadata

Automatic identification, metadata, and artwork are core product behavior. Users should not need sidecar files such as poster.jpg or .nfo files for the default experience.

## 2026-10-08 — Default experience

Out-of-the-box quality is a hard requirement. Customization is additive.

## 2026-10-08 — Search foundation

Smart search begins with deterministic, rule-based parsing. Natural-language intelligence can be layered on top later.

## 2026-10-08 — Controller architecture

Controller support is normalized around semantic actions, with first-class PlayStation and Xbox support and adaptive UI transitions.

## 2026-10-08 — Version selection

When otherwise equivalent, local media should be preferred. Best Version logic may also consider resolution, compatibility, HDR, audio, availability, and reliability.

See the 2026-10-13 entry on local-first version selection for what "otherwise equivalent" means.

## 2026-10-08 — Platform scope

> Extended by "Fire TV is a V1 target, separate from Android TV" (2026-10-17).

Initial target scope is Android phone/tablet, Android TV / Google TV, Windows, and Linux. iOS/iPadOS is not a v1 commitment.

## 2026-10-08 — Visual direction

> Refined by "Visual reset: a neutral-first cinematic interface" (2026-10-14): glass is selective, for what floats, not the identity.

The design language combines restrained premium ergonomics, cinematic media presentation, and liquid glass without copying any single reference product.

## 2026-10-08 — Implementation stack: Kotlin Multiplatform

**Decision.** Reflux is implemented in Kotlin. The Media Core is Kotlin Multiplatform `commonMain` code with no platform dependencies. Platform shells are native Android (Jetpack Compose, including Compose for TV) and Compose Multiplatform on the JVM for Windows and Linux.

**Alternatives evaluated.**

| Option | Platform coverage | Playback | Fit with Media Core | Main problem |
| --- | --- | --- | --- | --- |
| Kotlin Multiplatform + Compose | Android, Android TV, Windows, Linux (iOS possible later) | Media3 natively on Android; libmpv on desktop | Core shared as plain Kotlin; platform code behind interfaces | Desktop video embedding needs native-surface work |
| Flutter + media_kit | All targets | libmpv everywhere | Core in Dart | Android TV integration (display modes, tunneling, passthrough) goes through plugins; media_kit maintenance risk |
| Rust core + native shells | All targets | Any | Strong | Two languages plus FFI bindings; no mature Rust desktop UI, so desktop would still need another UI stack |
| Qt/QML + C++ | Desktop strong, Android weaker | libmpv | Strong | Weak Android TV ergonomics; C++ cost; Qt licensing constraints |
| Web shell (Electron/Tauri) | Desktop; Android TV poor | Browser codecs only | — | Cannot meet the serious-playback requirement |

**Why.** Android and Android TV are the first targets and their serious-playback features (HDR display modes, Dolby Vision, frame-rate matching, tunneled playback, audio passthrough) are only reached reliably from native Android code. Kotlin is native there, runs on the desktop JVM, and lets the Media Core be shared without an FFI boundary. One language keeps the system small.

**Consequences.** The core must not use JVM-only APIs; platform facilities (filesystem walking, SQLite drivers, HTTP, decoders) sit behind interfaces. Builds use Gradle with a version catalog. The Android SDK is not required to build or test the core (still so with the Android client in the tree: see 2026-10-13).

## 2026-10-08 — Playback engines

Playback is a platform capability behind a common contract, not a single cross-platform engine.

- **Android / Android TV:** AndroidX Media3 (ExoPlayer, Apache-2.0) is the primary engine: MediaCodec hardware decoding, HDR/Dolby Vision output, tunneling, passthrough, and frame-rate matching are platform features it integrates with. libmpv remains a candidate fallback engine for formats Media3 handles poorly.
- **Windows / Linux:** libmpv (built LGPL, without GPL-only components) provides hardware decoding (D3D11VA, NVDEC, VAAPI), libplacebo tone mapping, broad codec and container coverage, and libass subtitle rendering.

Each engine reports `DeviceCapabilities`; product logic (Best Version, player UI) only consults those capabilities.

## 2026-10-08 — Identity, versions, and locations are separate

A work (`MediaItem`: movie, show, season, episode) is separate from its `MediaVersion`s, and each version has one `MediaLocation` (source + source-relative path). IDs are derived deterministically from stable keys (normalized title/year/episode for works; source + path for versions) so rebuilding the index yields the same IDs. Watch state belongs to works, never to files.

## 2026-10-08 — Unknown technical information never blocks playback

Compatibility checks (`PlaybackAssessor`) treat unknown stream properties as "no evidence of a problem". Reflux ranks and explains versions but does not refuse to try a file it could not inspect; the platform player remains the final authority.

## 2026-10-08 — Library persistence: SQLite through SQLDelight

The library index, metadata cache references, watch state, favorites, identity overrides, and version preferences live in one SQLite database owned by Reflux, accessed through SQLDelight (Apache-2.0, Kotlin Multiplatform, compile-time-checked SQL, reactive queries). SQLite is available on every target and is the right tool for an embedded, offline, single-user index.

- SQL stays within the SQLite 3.18 dialect so the platform SQLite of older Android TV devices works; upserts are written as insert-or-ignore plus update.
- Desktop uses the JDBC driver (sqlite-jdbc) with WAL; Android will use the platform driver.
- Everything except user state (watch state, favorites, overrides, preferences) can be rebuilt by rescanning.

## 2026-10-08 — Offline and unmount safety

A scan only changes the cached library for a source that is reachable. If a source is unreachable, or reachable but contains no media although Reflux knows media on it (the typical unmounted drive or share leaving an empty mount point), the cached library is kept and the source is marked unavailable. Only a reachable, non-empty source can remove versions. Removing a work's last file hides the work but keeps its watch history; an identity correction carries the history to the corrected work.

## 2026-10-08 — Local folder adapter

`LocalFolderSource` (desktop JVM) walks a folder read-only, follows symbolic links with loop protection, skips hidden and system folders, and tolerates unreadable entries (a folder it cannot list keeps what was known below it; see 2026-10-17). Android will need a separate Storage Access Framework adapter because user-chosen folders are `content:` trees there, not paths.

## 2026-10-08 — libmpv integration

libmpv is bound through JNA (Apache-2.0/LGPL-2.1) using only the stable string-based client API, so any libmpv 2.x works. Reflux does not load the user's `mpv.conf` or scripts (`config=no`): the default experience must be identical everywhere, and advanced options will be exposed by Reflux itself. External subtitles are attached with the per-load `sub-files` list so that tracks are complete when the file is loaded, before default track selection runs. libmpv is a runtime dependency of desktop builds and is not bundled in the repository.

## 2026-10-08 — Default track selection

Track choice is product logic, identical across engines (`TrackSelector`): audio in the user's first preferred language, else the file's default track; subtitles automatically when the audio is in a language the user does not prefer, forced subtitles otherwise, and non-SDH tracks first. The preferred languages come from the device locale, so this works with no configuration.

## 2026-10-08 — Media probing

File-name hints are a first guess. Real stream data comes from a `MediaProber` (libmpv on desktop, MediaExtractor on Android), run in the background for new or changed files. Probed facts replace hints, except that a Dolby Vision release tag upgrades an HDR10 probe result because probes without DV support only see the base layer.

## 2026-10-08 — Metadata providers

Metadata comes from providers behind `MetadataProvider`; TMDB was the first, Trakt is the provider since 2026-11-15 ("Trakt is the metadata provider", below). Matching is deterministic (`MetadataMatcher`) and conservative: an uncertain match is left for the Identify flow rather than guessed, except that decisive popularity resolves exact-title ties when no year is known. Provider metadata changes display fields only (titles, years, overviews, artwork), never identity. The provider credential is an application credential injected at build time; users never configure providers. HTTP is reached only through the core `HttpFetcher` so providers stay platform-free (the JDK client on desktop).

## 2026-10-08 — Change detection

Sources emit coarse "something changed" signals (`ChangeNotifyingSource`); the pipeline debounces them and runs a full, deterministic rescan of that source. Rescans re-parse paths (cheap) but only re-probe changed files, so correctness never depends on interpreting individual file events. Availability is re-checked periodically so reconnected drives and shares are rescanned automatically. Path-level incremental scans can be added later as an optimization without changing these semantics.

## 2026-10-08 — Smart search vocabulary comes from the library

Smart search recognizes genres and people only if they exist in the user's own library metadata, so a word is never interpreted as a filter that could match nothing by construction, and surnames only count when unambiguous and in context ("Nolan movies", "with Gosling"). A bare year stays title text unless the query is otherwise structured, because titles like "2012" and "1917" exist. Resolution classes use the nominal height (a 3840×1600 scope film is 4K).

## 2026-10-08 — Default Home and collections

Home is composed by fixed rules, not configuration: Continue Watching, Recently Added, Favorites, unwatched movies, 4K HDR, provider franchises with at least two present movies, TV shows, the library's four strongest genres, and all movies; empty or too-small rows are omitted. Rows carry an optional smart query for "see all". User collections are either manual lists or saved smart searches, which stay current without maintenance.

## 2026-10-08 — Catalog sources share the identity pipeline

Media servers are catalog sources whose items are converted into the same identity description a file-name parse produces, then identified by the same deterministic rules. This keeps one notion of identity: a movie on a Jellyfin server and the same movie in a local folder become one work with two versions. User corrections apply to server items too; to make corrections work offline, each server version stores the server's own description. Server watch state is adopted only when newer than Reflux's (replaced on 2026-10-13 by reconciliation against what the server last said); server favorites are added but never remove local ones.

## 2026-10-08 — Jellyfin adapter

> Server-side conversion: superseded by "Playback may ask a server to convert the smallest necessary part" (2026-11-01).

Jellyfin is integrated as a catalog source, not as the application model. Reflux reads the user's catalog (movies, episodes, every media source of an item as a version), plays Jellyfin's direct static streams in its own player, and reports progress and played state back best-effort; Reflux's local state is always updated first. Server-side transcoding is intentionally not used in v1: Best Version and the device capability model decide what to play. Passwords are used only to sign in; the access token is kept with the source configuration.

## 2026-10-08 — Identity aliases

Identity stays key-based and deterministic, and provider IDs refine it: works sharing a provider identifier are unified by recording an alias from one identity key to the other, applied during identification. This merges differently named copies across sources without letting providers define identity on their own, and without fragile renaming of stored works.

## 2026-10-08 — Playback must degrade, not fail

libmpv's defaults are tuned for hardware but fall back instead of failing: video outputs fall back from `gpu-next` to plain outputs when no usable GPU driver exists, and audio falls back to a null output when no device is available. Found by running real playback in a GPU-less, audio-less environment.

## 2026-10-08 — Developer CLI

`tools/cli` is a long-lived diagnostic tool, not a product shell: it wires the engine exactly as a desktop shell does and makes identification, metadata, and playback behavior observable on real libraries. Tests run against file-backed databases, because the in-memory driver hid a connection-threading bug that the CLI exposed.

## 2026-10-08 — First network file source: WebDAV

WebDAV is the first network file source because it is plain HTTP(S): it reuses the `HttpFetcher` abstraction, streams directly into the player with standard headers, works through Nextcloud and most NAS devices, and needs no protocol library. SMB remains a candidate; on desktop, OS-mounted SMB shares already work as local folders. The adapter is read-only by construction (`PROPFIND`/`GET` only).

## 2026-10-08 — SMB through a loopback stream server

SMB shares are read with smbj (Apache-2.0, works on desktop JVMs and Android). Because Media3 cannot open `smb://` and typical libmpv builds lack libsmbclient, share files are served to players by a minimal loopback-only HTTP server with byte-range support and unguessable per-file tokens. The same URLs serve probing and artwork, so SMB needs no special cases elsewhere. Verified against a live SMB2 server, including probing and playback.

## 2026-10-09 — One experience layer, thin shells

The screens, navigation, playback session logic, and the Compose rendering of the design system live in one platform-free module (`ui`, Compose Multiplatform `commonMain`). Shells implement a small `Platform` interface and feed normalized input in. The desktop shell is the first consumer; the Android shells are meant to reuse the same module rather than re-implement the experience.

- The UI is built on Compose foundation with Reflux's own components. No Material library: the design language is Reflux's, and a component kit would have to be fought rather than used.
- Library access from the UI is asynchronous and keyed on a revision counter, so screens stay current without each one subscribing to queries.
- Rendered screens are tested offscreen against a real library over a temporary folder, with a fake provider and a fake engine.

## 2026-10-09 — Desktop video: native surface, controls in an overlay window

**Decision.** On desktop, libmpv renders into a native child window (`wid`) of the main window. The player's controls are a transparent, undecorated, never-focused window owned by the main window and kept exactly over the video surface.

**Alternatives evaluated.**

| Option | Result |
| --- | --- |
| Native surface inside the Compose window, Compose drawn over it (`compose.interop.blending`) | Tested: the video disappears. The toolkit clips a native child wherever another native child overlaps it, and Compose's own layer is one. |
| libmpv render API into a texture or bitmap drawn by Compose | One window and real blur over video, but every frame is read back and re-uploaded: no zero-copy hardware decoding, no HDR output, no engine-driven frame timing. It gives up what libmpv was chosen for. |
| Native surface with controls in a layered overlay window | Chosen. Tested on Windows with real playback: translucent controls compose over live video, follow moves and resizes, receive pointer input, and leave keyboard focus with the main window. |

**Consequences.** The engine keeps its direct path to the display. Player glass cannot blur the video behind it, so over video the materials use a denser tint; Android's `SurfaceView` has the same property, so the player design does not depend on blurring video anywhere. A fully transparent pixel lets pointer input fall through to the surface, so the overlay is filled with an imperceptible tint. All keys are taken at the application level and routed through the semantic input path, so input does not depend on which native window has focus.

## 2026-10-09 — Desktop fullscreen keeps the window

Fullscreen must not recreate the main window, because the playing engine renders into a child of it. On Windows the toolkit's fullscreen leaves the title bar on a decorated window, so the shell removes the frame styles and stretches the same window over its monitor (borderless fullscreen) and restores them afterwards. Elsewhere the toolkit's fullscreen is used; X11 window managers put the window back in a corner afterwards, so the shell restores its place once the manager has settled. Leaving the player restores the window to how it was when playback started.

## 2026-10-11 — Failures are states, worded in one place

Nothing the user asks for may fail silently or end the application.

- **Contracts name the failure.** A playback engine reports *why* it stopped as a `PlaybackFailure` (unreachable, unsupported, output, unknown) next to its own wording; offering a folder yields a `FolderAddition` (added, already covered, not a folder, unreadable); the pipeline exposes whether the metadata provider could be reached.
- **The experience layer words it.** `Problems` holds what the user is told for every failure, in their terms and with what they can do about it. Engines and shells never put text on screen.
- **Detail goes to diagnostics.** `Platform.report` receives the cause; on desktop it is appended to `reflux.log` in the data directory. User actions run through one guard that reports and explains, and the shell has a last-resort handler, so an exception cannot take the window down.
- **The library catches up.** A file that cannot be opened triggers a rescan of its source, and a details page whose work has no files left says so instead of offering a dead Play button.

## 2026-10-11 — One folder, one source

A folder that is already covered by a folder source is not added again, and a folder that contains existing folder sources takes them over. The same file is therefore never two versions of a work. Watch history survives the takeover because it belongs to works, not to files or sources. The rule lives in `desktop:engine`, so the shell and the CLI behave the same.

## 2026-10-11 — Desktop controllers through platform APIs

**Decision.** The desktop shell reads controllers itself, with no input library:

- **Windows:** XInput for Xbox controllers and everything presenting as one; the multimedia joystick API for other HID game controllers (DualShock 4, DualSense, Switch Pro, generic pads). XInput devices also appear as joysticks and are recognized by the `IG_` marker in their raw-input device path, so each controller is read once.
- **Linux:** the kernel joystick interface (`/dev/input/js*`). Button and axis numbers are resolved through the device's capabilities in sysfs, so the mapping follows event codes (`BTN_SOUTH`, ...) rather than per-driver tables. It needs only read access and no native code.

**Alternatives.** SDL would cover more devices and report families directly, but adds a bundled native library to every distribution for what is a few hundred lines here. JInput is unmaintained. Raw Input with HID parsing, and evdev with ioctls, are more complete but need a message loop or native calls for no benefit to navigation and transport control.

**Consequences.** Readers produce snapshots of buttons *by position*; one translator turns them into presses (with hold-to-repeat and the left stick as a D-pad) for the same semantic path keys use. Controller APIs are system-wide, so input is ignored unless a Reflux window is the active one. Gyro, touchpads, rumble, and per-button remapping are out of scope until a feature needs them. Numbered-button layouts for controllers without a vendor driver follow the common convention and may be wrong for unusual pads.

## 2026-10-11 — The player's menus are session state

Chapters, audio, subtitles, and speed are lists owned by `PlaybackSession`, with a highlighted option moved by navigation actions and chosen by Select. The video's controls live in a window that never takes focus, so toolkit focus cannot drive them; state driven by semantic actions works identically for a pointer, a keyboard, and a controller. While a menu is open the input context is browsing, so directions navigate instead of seeking.

## 2026-10-11 — Real-window tests act through the application's own event queue

End-to-end tests run the real shell in its real window. They find controls through the window's semantics, deliver pointer and key events to the toolkit's event queue, operate the native folder dialog through window messages, and ask the system which window the pointer would hit. They never move the system pointer, so they can run on a machine in use and on a virtual display in CI. What only a physical device can show (a controller in someone's hands) is covered up to the reader, which is injectable.

## 2026-10-12 — Linux: the toolkit's X11 error handler is guarded while libmpv is loaded

Xlib has one error handler per process. The toolkit's tolerates errors, because harmless ones are routine. libmpv installs its own for every video output it tries and resets the handler to Xlib's default when an output goes away; the default ends the process on any error. Found by running real playback in a real X11 window: Reflux quit about every other time the player was closed. Tracing the handler showed the resets come in two short phases only: at engine start, once per output tried before one works (several under software rendering, none with a working GPU driver), and at engine teardown.

The shell remembers the toolkit's handler before any engine exists and puts it back while an engine is alive and for a while after (`X11ErrorGuard`): without pause during those two phases, every few milliseconds otherwise. This cannot make a reset impossible, only brief (well under a microsecond), which is why the teardown order below matters as well. On X11 the engine also keeps its video output until it is destroyed (`force-window`), so there is one teardown per playback instead of one per stop. Putting the handler back can only narrow the moment in which an error is fatal, so the order of teardown removes the errors from that moment: the controls window lives exactly as long as the video surface, and the surface goes away only after the engine has. The toolkit's routine "that window is gone" errors therefore arrive after the handler is back. Reusing one engine for the life of the application would avoid teardown resets but not the ones at start, and would give one platform its own surface lifecycle; a libmpv build that leaves the handler alone is the real fix and belongs with packaging (see RELEASE.md).

The player's controls are a translucent window above the video, which on X11 needs a compositing manager. Every current desktop has one; without it the controls window is opaque.

## 2026-10-12 — Shared sources are checked for platform APIs

Every shared module compiles only for the JVM today, so `commonMain` code can use JVM and desktop APIs without the compiler objecting; the first Android build would be where that surfaces. `verifySharedSources` runs with `check` and fails on platform-only imports and calls in shared source sets. It is a text check, not a compiler: it holds the boundary until a second target exists, at which point the compiler takes over and the task can go.

Since the Android client (2026-10-13) the compiler does take over for `ui`, which is built for both platforms. The engine modules are still compiled once, for the JVM, and used by Android as they are, so the check stays for them.

## 2026-10-12 — One playback engine at a time

A playback session's engine is released asynchronously, so that leaving the player is instant. Starting playback waits for the previous engine to be gone. Two engines would share one video surface, and the first one's teardown hides the surface the second is using; on Android the same rule keeps two players from competing for a decoder.

## 2026-10-12 — Controllers are taken as they are found

Found with real hardware: Windows lists non-controller HID devices as joysticks with no buttons and no axes, and their idle hat reading is indistinguishable from "up", which made Reflux navigate upward forever. A controller's motion sensors appear on Linux as a second joystick with axes only, which would have turned tilting into navigation.

- A device is a controller only if it has face buttons and a stick (Windows) or buttons Reflux can map (Linux).
- A hat is only read on devices that report having one.
- Whatever is held or deflected when a controller first appears is not a press; input counts from the first change.

## 2026-10-12 — CI and local Linux verification share their scripts

The Linux job's package list and its window-test script live in `tools/ci` and are used by the workflow and by a container image (`tools/ci/Dockerfile`) alike. The Linux defects of the desktop shell were all found by running the real window on Linux, which must stay possible from a Windows or macOS machine.

Tests that need the engine, FFmpeg, or a display skip themselves where those are missing, so that a developer machine without them still builds. Where the environment installs them, that leniency would let a broken installation pass as a green run with nothing tested, so the Linux job sets `REFLUX_REQUIRE_ENGINE_TESTS=true` and a missing engine, tool, or display fails the tests that need it.

## 2026-10-12 — The engine is never waited for on the UI thread

`MpvPlayer` sends everything to libmpv through its asynchronous command call. The `Player` contract always said that commands return immediately and show their effect in the state; the binding used the synchronous calls, which return when the engine has run the command. Normally that is a millisecond. When the engine's core is busy or stuck (found on Linux: a video output that never started) the caller waited with it, and the caller is the UI thread.

An engine that never gets anywhere reports nothing, so silence has a limit: a playback that is still loading after thirty seconds becomes a stated failure with the way back (and makes way if playback starts after all), and a closed engine that will not shut down is left behind after five seconds rather than blocking the next playback.

Related, and the cause of that stuck video output: a video surface is handed to the engine only after the toolkit has synchronized with the display server. The engine reaches the surface through its own connection, and the toolkit merely queues the request that creates the native window.

## 2026-10-13 — Playback progress follows the work

**Playback progress follows the media work, not the physical file or source.** A work has one watch state, owned by Reflux. Whichever version plays, progress is recorded for the work; whichever version plays next, it continues from there. A user who starts a film from a local file and continues it from a server does not choose a source and does not seek. The full contract is in [WATCH_STATE.md](../product/WATCH_STATE.md).

The state already belonged to works. What this adds is what makes that safe to rely on across copies:

- **A position has a timeline.** The state records the running time and the cut of the copy the position was measured on, and which version it was. A position without that is only meaningful on the file it came from.
- **Timelines are compared, not assumed.** Another encode or source of the same cut is the same timeline. Another cut, or a running time that differs by more than 1% (at least 15 seconds), is not. A cut is named only by edition labels that mean a different edit; a label on the transfer or the packaging, and a server's free-text name for a file, are not cuts.
- **A position is never carried blindly onto a different timeline.** It is moved to the latest point that cannot be past what the user has seen (the same position in a longer copy, earlier by the difference in a shorter one), and the player says so. With nothing to measure the difference by, playback starts at the beginning and the remembered position is kept.

**Alternatives.** Resetting progress when the cut changes is safe and loses the user's place, which is the thing the invariant exists to keep. Carrying the timestamp over unchanged is what most players do and silently skips or repeats minutes between cuts. Scaling the position by the ratio of running times is right only when the difference is spread evenly, and errs in the direction of skipping. Matching content itself (audio or frame fingerprints) would be exact and is far beyond what this needs; the comparison sits behind one function so that it can be replaced.

**Consequences.** Running times matter: a copy that was never probed can only be `UNVERIFIED`, and is trusted rather than held against the user (unknown is not failure). Best Version prefers a copy on the timeline in progress over a better picture of another cut: below being playable at all, above everything else. The database schema gained its first migration; watch state is user state and is carried forward, not rebuilt.

## 2026-10-13 — Sources are reconciled with Reflux's watch state, not obeyed

Reflux's watch state is the canonical one. A source that keeps its own (a media server) is a witness of what the user did, translated by its adapter into a source-independent record. For each of a source's items Reflux remembers what the source last said and when the two last had nothing left to settle, and from that:

- A record that changed while Reflux's state did not is news and is adopted. The exception is a record that has become empty and undated: it cannot be told from a server that was reset, and Reflux's history is not erased on the strength of it.
- A record that did not change never overwrites anything, however its date compares.
- When both changed, the later one is where the user is; an undated record cannot show that it is later.
- What changed in Reflux since the two were last in step is sent to the source, retried while it cannot be delivered, and not repeated once it was accepted.
- A first comparison adopts what only the source knows and otherwise changes nothing on the source.

**Why not compare timestamps alone.** That was the earlier rule (adopt the source's state when its last-played date is newer). It depends on two clocks agreeing, it cannot see a change that carries no date (marking something unwatched), and it let a server's old "played" return after the user un-marked a work while the server was away.

A position is sent only to a source whose copy is on the timeline it was measured on; that a work was watched is sent whatever the cut. Reflux's own state is always written first and never waits for a source.

## 2026-10-13 — Local-first version selection

**When versions are effectively equivalent in quality and compatibility, the local one is preferred.** Local is a strong tie-breaker, not an override, and "highest resolution wins" is not a rule.

"Equivalent" is judged for the device in front of the user, in this order: whether it can play the version at all, how many compromises that takes (software decoding, tone mapping), and then resolution, dynamic range, and audio *only as far as this display and these outputs reach*. Versions that are the same by all of that are equivalent, and the closest one plays: on the device, then on the local network, then remote. A local 1080p H.264 file beats the same thing streamed. A local 4K HEVC 10-bit file loses to a 1080p H.264 stream on a device that decodes HEVC in software or not at all, and wins on one that decodes it in hardware on a 4K display.

Codec, encoder, and bit depth are not quality in themselves and are never ranked directly: H.264 and HEVC are codecs, x264 and x265 are encoders, 8-bit and 10-bit are bit depths, and each counts only through what the device does with it.

The whole order is: what can be played here (its source is reachable, the device can decode it); the cut the viewer is part-way through; the version the user pinned; quality as this device delivers it (compromises first, then resolution, dynamic range, audio); and the closest copy. Continuity sits above a pin because resuming continues what was being watched, and a pin is a standing preference for starting a work. A pin sits above "plays better" because that is Reflux's judgment and the pin is the user overruling it; it sits below "can play at all" because no preference makes a device decode what it cannot.

## 2026-10-13 — Server behavior is observed, not assumed

The synchronization rules lean on how a server treats its own records, and fixtures can only repeat what their author believed. `JellyfinLiveTest` runs the whole exchange against a real server when one is named in the environment, and `tools/ci/jellyfin-test-server.sh` starts a throwaway one in Docker, so that the beliefs can be checked whenever a server version changes. The automated checks never need a server.

Observed on Jellyfin Server 12.2.0: a stop reported outside any playback session sets the position; marking played clears the position; marking not played clears position, play count, and date. The last one is why an empty, undated record is never adopted: it is what un-marking leaves behind, and equally what a reset server shows.

Found on the way: reports to a server were sent concurrently, so a stop could be overtaken by the progress report before it and leave the server on the earlier position. They now go one at a time, in order.

## 2026-10-13 — Android: one more shell over the same engine

The Android phone and tablet client is the shared experience layer and the shared engine in an Android shell. Nothing was reimplemented for it, and the Media Core did not change shape.

**How the shared code is built for Android.** The engine modules stay what they were, Kotlin compiled to JVM bytecode, and the Android application uses those same artifacts. Only `ui` gained an Android variant, because Compose is a different library there. The alternatives were an Android target on every shared module (several times the build configuration, for code that contains no platform API by rule) or an Android-only copy of the UI (a second product). The Android variant and the `android` modules exist only where an Android SDK is installed, so building and testing the engine and the desktop still needs none.

**Playback: Media3, into a surface.** ExoPlayer decodes with MediaCodec, in hardware where the device has it, straight to a `SurfaceView` beneath Reflux's own controls; libmpv was not brought to Android. The engine is driven through the same `Player` contract and the same `PlaybackController` as libmpv, so resume, next episode, track defaults, and watch reporting are the same code. What the device can play is read from the device (its codec list and display), never assumed from its Android version. Subtitles are drawn by the shell from the engine's cues. Not there on Android, and therefore not claimed: chapters (the engine does not report them), playback in the background, and a tone-mapping guarantee for HDR on SDR panels. Picture-in-picture came with the next entry.

**Storage: folders the user grants.** Media is reached through the system folder picker (Storage Access Framework), with a read grant that is kept across restarts and given back when the source is removed. Such a folder is a tree of documents, not a path: `DocumentTreeSource` lists it by display name so that its paths identify like any other source's, and finds documents again by walking those names. A revoked grant or an ejected card is the source being *unavailable*, which keeps the library, and never an empty listing, which would read as "everything was deleted". The rule that one folder is one source holds on Android through document IDs. No storage permission is requested and no file path is assumed.

**Phone and tablet.** A phone is not a small desktop: navigation is at the bottom, the player's transport is under the thumbs, touch shows and hides controls instead of pausing. A tablet keeps the desktop arrangement at its size. These are layouts of the one experience layer, chosen by `AdaptiveLayout`; there is no Android screen in the Android shell.

**Plain HTTP is allowed.** Media servers on a home network are usually `http://`, and which ones to connect to is the user's decision, so the app does not refuse cleartext traffic wholesale. Tracked with the other release questions.

**What the first Android run found in shared code.**

- Android's regular expressions (ICU) reject an unescaped literal `}`, which the JDK accepts: parsing failed on the first scan. The patterns are fixed, and the engine now has tests that run on a device.
- A real Jellyfin server names an item it has no metadata for after its folder, year included ("Night Drive (2021)"), which kept the server's copy from being recognized as the same work as a local file. The adapter takes a trailing year that agrees with the server's off the title.
- The artwork cache assumed its directory could not disappear while Reflux runs. A device short of space clears directories behind a running app.

## 2026-10-13 — Android: leaving the app, and the system's controls

> Amended for televisions by "Leaving on a television pauses; picture-in-picture is for handhelds" and "Out of sight, the player gives back its decoder and audio focus" (2026-10-18).

**Picture-in-picture is how video goes on when the app is left.** While something plays, leaving the app turns the activity into a floating window of the picture's shape that shows the picture and nothing else; Reflux's controls come back with the full window. An activity that is stopped (closed, covered, or the screen off) pauses.

**No playback in the background.** Keeping a film's sound going with nothing on screen would need a foreground service and a permanent notification, for something a video player rarely wants. It is not built and not claimed as a capability. Audio-only content would change that.

**One engine, one session.** The engine is published as the device's media session, which is the platform's standard way in: headset and Bluetooth buttons, and the buttons of the floating window, act on that engine directly, so there is exactly one playback state however it is controlled, and it is the one the watch state is recorded from. Moving to the next or previous work is not the engine's to decide (it holds one item), so those two controls are routed to the same semantic actions the on-screen buttons use.

**Chapters are not there on Android.** The shared playback model has them and the player shows them wherever an engine reports them; Media3 does not report a file's chapters, and nothing is faked.

## 2026-10-13 — One accent

> **Superseded** by "Visual reset: a neutral-first cinematic interface; the amber identity is retired" (2026-10-14).

The interface's own color is a warm amber, and it is the same on every page. Details pages used to take the color of their primary action from the poster; that made the controls compete with the artwork they sat on, and left Reflux with no color of its own. Artwork still colors the page behind the controls. The extraction of an accent from artwork stays in `design` for ambient use.

## 2026-10-13 — Credentials never reach a log

What a shell writes down about a problem passes through `Redaction` (in `core`): addresses with user names and passwords, token and password parameters, and authorization headers are replaced before the text reaches a file, the system log, or the screen. It was a desktop function; with a second shell writing logs it is shared.

## 2026-10-13 — Visual refinement: calm on the surface

> **Superseded in its use of amber** by "Visual reset" (2026-10-14); the neutral base and the typographic hierarchy stand.

A pass over the whole interface against one test: does this element earn the attention it takes from the artwork? Decided, for every platform at once since the experience layer is shared:

- The base is darker and neutral. The earlier base had a blue cast, which tinted every page before any artwork did.
- Amber means something each time it appears: the primary action, where the user is, how far they are, what is selected, and the rare thing worth pointing out. Progress used to be white, the active section a white pill, and technical badges white chips; all three competed with artwork for no reason.
- Hierarchy is typographic. Uppercase tracked labels are gone (the eyebrow over Home's title, menu and notice titles); a featured title stands alone, and "Continue watching" is said only when it is true.
- An active primary button is its own color lit up, not white.
- The player's timeline is the one amber line on the screen; volume is a neutral setting next to it.

Not changed: layouts, navigation structure, the material roles, and motion timings, which the earlier slices had already settled and tested; and the focus ring, which stays white so that it shows on the accent.

## 2026-10-14 — Television: a form factor of the one experience, in the one Android app

**Not a separate application, and not a mode.** Android TV and Google TV run the same application as phones and tablets. The shell asks the system whether the device is a television and says so through `Platform.television`; `AdaptiveLayout` already had that form factor, and the experience layer lays its existing pages out for it. There is no TV screen in the Android shell and no leanback UI library: the alternative, a second front end, would have been a second product to keep in step. A phone with a controller still morphs as before; a television simply starts where that morph ends.

**The canvas is 960 by 540.** A television reports a density that already accounts for the distance (1080p and 4K are both 960 by 540), so the earlier assumption of a 1.5× type scale was wrong: it would have doubled the scaling. Type is one step up (1.1×), six titles fit across, and controls are sized to be read, since focus needs no finger-sized target.

**Something always has focus, and it is the right thing.** A television has no pointer, so a page takes focus when it appears: the item it was left from when coming back, its main action otherwise, and the same again when a library appears on an empty page or a panel closes. Offers of focus are tied to the page that makes them, because during a transition two pages exist at once and focus given to the one that is leaving is lost with it. Found on the way, and true on the desktop too: the toolkit's directional search does not find its way from the navigation bar down into a scrolling page, so a keyboard or controller that went up to the bar could not come back. Leaving the bar toward the page now goes to where focus was, or the main action.

**Rows, not pixels.** On a television Home places the row that has focus under the navigation, by row, instead of scrolling just far enough to show the focused card. What moves up under the bar fades out. Other pages keep the ordinary bring-into-view.

**The remote drives the player through the session, as controllers do.** Player lists were already session state rather than toolkit focus (2026-10-11), which is what a remote needs: no focusable buttons were added. Two things were missing for hands holding only a D-pad. First, a way into the lists without a menu button: where loudness is the device's own (`Platform.systemVolume`, true on Android), up and down are free, so down opens the lists and up accepts an on-screen offer to skip. On the desktop they remain the volume. Second, a way to the neighbouring episodes without shoulder buttons: an Episodes list, first among the lists, on every platform. Back during the next-episode countdown still leaves the player; OK is "play now".

**No prompts for a remote.** Its keys are labelled with what they do. Prompts stay for controllers, whose buttons are named by position.

## 2026-10-14 — Television: choosing a folder without a system picker

Google TV answers the system's "choose a folder" request with a stub: there is no document picker to hand over to (observed on the Google TV image for Android 16). First run must still be possible with a remote alone, so where a platform offers `Platform.folderBrowser`, the experience layer draws its own picker over it: storage, then one folder at a time, "Use this folder", Back to go up. It lists names and counts videos; it creates and changes nothing.

On Android that browser is `StorageFolders` over the mounted volumes, and it needs the system's permission to read video files (`READ_MEDIA_VIDEO`; `READ_EXTERNAL_STORAGE` before Android 13), asked when the user first goes to choose a folder. The permission is declared for the one application but only ever requested on a television; a phone or tablet keeps the system picker, which grants a single folder and needs no permission. The chosen folder is a source by path, the same `LocalFolderSource` the desktop uses, under the same rule that one folder is one source.

Considered and rejected: all-files access (far more than a player needs, and restricted by store policy), and asking the user to type a path (not a thing to do with a remote). A known cost of the narrower permission: on Android 11 and later the system shows an app only the media files in shared storage, so subtitle and artwork files lying next to a video are not visible to Reflux on a television. Embedded subtitles are unaffected.

## 2026-10-14 — Sound output is what the output says

Android claimed stereo and no passthrough everywhere. A television is usually wired to something that does more, and says so: the HDMI output's channel count becomes `maxOutputChannels`, and the compressed formats it accepts (AC-3, E-AC-3, DTS, DTS-HD, TrueHD) become `audioPassthrough`, which version selection and the playback assessment already understood. Nothing attached, or an output that reports nothing, is still stereo. As with video, nothing is inferred from the device being a television.

## 2026-10-14 — A download is a version of the work, in a source of Reflux's own

Keeping something for offline does not create a "downloaded movie". The copy is registered as one more version of the work its origin belongs to, located in `DownloadsSource`, and from then on nothing is special about it: Best Version ranks it, the work's watch state resumes on it, and reconciliation with a server happens as for any playback. The alternatives were a parallel list of downloaded things with its own playback path (a second library, and offline-only watch history sooner or later) or a folder Reflux scans like a user's (which would re-identify files by name and could split a work in two).

Copies are not identified. Each records the version it was made from and belongs wherever that version belongs, also after the origin is corrected or merged; scanning and re-identification end by bringing the copies in line. A copy describes the same file as its origin, so it is equal to it in everything a device can show and wins only as the closest copy, which is the existing local-first rule doing its job.

A pin on a version is honored by its copy. The pin says which version the user wants; the copy is that version, nearer.

## 2026-10-14 — What to keep is Best Version, in the room there is

Offline selection is not a second ranking. It is Best Version's order for this device with two differences that only make sense for something kept: among versions the device plays and shows equally, the smallest is taken (streaming prefers the larger), and when the first choice does not fit, the best version of the same cut that does is taken and the user is told. A pinned version is never substituted: it is downloaded, or the work is left out with the reason. A different cut is never a stand-in for the one being watched.

The device is never filled: the larger of 500 MB and 5% of the volume stays free, and what accepted downloads will still write counts as used. Fixed, not a setting.

## 2026-10-14 — Sources say whether their files can be kept

`DOWNLOAD` is a capability a source declares, with `DownloadableSource.downloadTarget` giving the file itself. The planner only considers versions on sources that declare it and are there to be asked. The transport that fetches is generic (HTTP with ranges, or a file), so no source-specific download code exists anywhere, and a source that cannot hand out a file whole (transcode only) simply does not declare the capability.

## 2026-10-14 — Android: copies in private storage, made while Reflux runs

Copies go to the application's internal storage: private by construction, no permission, gone with the application. Choosing removable storage is not offered; it would need the user to grant a location and a story for the card being pulled, for a first version nobody has asked for.

Copies are made while the application's process is alive, and continue from where they were at the next start. Continuing with the application closed would need a foreground service and a notification (and on current Android, the notification permission): the same step that was declined for background playback, and to be decided together with it. A long download on a phone that is put away is the case this leaves open, and it is named in the roadmap.

## 2026-10-14 — Servers and shares are added through connectors, not through adapters

A user adds a server or a share by typing an address, and the experience layer must set that up without knowing Jellyfin, WebDAV, or SMB. Each adapter that is reached over a network offers a `SourceConnector` (in `core/source`): what kind of thing it is in the user's terms (`ConnectionKind`: a server, a share), whether it needs a name and password, whether an address is of its form, how to connect (validate, contact, sign in), and how to describe a stored connection without its secrets. Every failure a user can cause is a `ConnectionProblem` (invalid address, unreachable, nothing of that kind there, sign-in required, wrong name or password, not allowed, a failing server), never an exception; the experience layer words it. `SourceConnections` (in `library`) routes an address to a connector, turns a connection into a source the library keeps and the registry runs, and handles signing in again and a changed address. A platform offers the connectors it has; one that is not offered is a kind of source that cannot be added there, and the interface does not mention it.

Shares are one choice for the user, not one per protocol: an address that starts with `https://` is a web share, `\\nas\Movies` or `nas/Movies` is a Windows or NAS share, and the connector that accepts the address is the one used. Nobody is asked whether their NAS speaks WebDAV or SMB.

**Alternatives.** A form per adapter in the experience layer would have been quicker and would have put adapter knowledge (fields, error codes, URL rules) in the UI, which is what the Media Core exists to prevent. A generic form described by each adapter (fields, labels, validation) would have moved text onto the screen from engines, which "Failures are states, worded in one place" rules out, for a flexibility no source needs yet: every source reached by address so far needs an address and optionally a name and password.

**Consequences.** The Jellyfin password is used for the one request that signs in, and only the server's access token is kept; WebDAV and SMB passwords are still kept with the source configuration, unencrypted, until platform secure storage (RELEASE.md). Diagnostics get a connector's own detail (an HTTP status, an SMB status name), never the request. Jellyfin credentials now also keep the user's name, to show who is signed in and to fill the name in when signing in again. Choosing which of a server's libraries to include came with the next milestone (below).

## 2026-10-14 — The media sources are a page, and adding media is a short flow

The sources were a small panel under the navigation. With servers and shares, each needs to say whether it is there, what is on it, and offer trying again, signing in again, and removing; a form for an address and a password does not belong in a panel that floats over a page, least of all on a phone with its keyboard up or on a television. The sources became a page (`Destination.Sources`), and adding media is two more (`AddSource`: a folder, a server, a network share; `Connect`: the form). They are pages like any other, so Back, the controller's Menu button, focus on a television, and the phone's way back all work as they do everywhere else, with no new focus or input model.

- A source is a quiet card: its name, what kind it is, and whether it is there, with how much is on it. Selecting it reveals where it is, who is signed in, when it was last updated, why it is not connected and what to do, and its actions. Nothing technical (types, capabilities, identifiers) is on the page.
- A source that cannot be reached stays on the list and in the library, and says so. "Try again" checks it now; it also reconnects by itself.
- A folder stays the fastest way in: first run still has one main action, "Choose a folder", and a quiet "Connect a server or share" beneath it.
- After a connection the flow is left, back to where it started, and the library fills in by itself.
- The same column is used on every form factor. A tablet gets no split view: there is never more than one thing to look at on these pages.

## 2026-10-14 — Amber is a signature, not the color of the interface

> **Superseded** by "Visual reset: a neutral-first cinematic interface; the amber identity is retired" (2026-10-14).

The earlier refinement made amber the primary action, the section the user is in, progress, and what is switched on. In use that was too much amber: a selected tab, a favorite, a watched mark, a downloaded copy, and a player's buttons all in the same warm color made screens orange-leaning and took the accent's meaning away. Decided:

- Amber is what is playing or about to: the Play and Resume button, progress on posters, on details pages, and on the player's timeline, the "Recommended" mark on a version, and the one call to action of first run.
- Everything else is neutral. The section the user is in is white on a soft pill. Switched-on toggles (watched, downloaded) are a lit surface; a favorite is a filled heart. The main action of a form, a sheet, or a player prompt is solid white (`ButtonStyle.SOLID`). Text never takes the accent, and the focus ring stays white.
- Empty states sit on a neutral light from above with only a trace of warmth in a corner.

## 2026-10-14 — A source can be made of parts the user chooses between

A media server is several libraries, and a household's server often has one the user does not want in Reflux (the children's, someone else's). A source that is made of parts says so (`SectionedSource`: its parts, and which are left out) and its connector can rewrite a stored configuration to leave parts out (`SourceConnector.withExcludedSections`). The experience layer offers "Libraries" for such a source, and nothing about Jellyfin reaches it. Jellyfin's parts are the account's libraries that can hold films or series; music, books, photos, playlists, and live television are not offered.

- **What is stored is what is left out**, by the server's id for the library. A library that appears later is included, which is the automatic default; a renamed library keeps its choice; one that is deleted simply stops mattering.
- **The connection stays.** Narrowing a source rescans it, and the scan, as always, makes the library match the source: what was left out leaves the library, its watch history stays with its works and comes back with them. Copies kept for offline stay, as when any origin goes away.
- **Leaving everything out is not a choice.** A source that is reachable and lists nothing, while the library knows media on it, is treated as storage that went away (2026-10-08): the library is kept and the source marked unavailable. Letting a user produce that state on purpose would look like a failure. The last included library cannot be unticked, and the page says that removing the source is how to include nothing.
- **Signing in again keeps the choice.**

## 2026-10-14 — SMB on Android, and connection secrets sealed there

SMB had been desktop-only. Nothing about it was desktop-specific: smbj runs on Android's runtime, and the loopback stream server uses plain sockets. It is now offered on Android through the same adapter, connector, and stream server; the Media Core and the domain model did not change, and no storage permission is involved (a share is a network connection, not a folder on the device).

Adding it would have put a share's password in the library database in the open, next to the web share passwords and server tokens already there. On Android, what a connection stores is now sealed with an AES-GCM key that lives in the Android keystore and never leaves it (`ConfigSeal` in `library`, `KeystoreSeal` in the shell), and whatever an earlier version stored in the open is sealed when the engine starts. Adapters only ever see the opened form, so no adapter changed. This is not the whole secure-storage work (RELEASE.md): the desktop still stores connections as they are, and the column holds the sealed secret rather than a reference to a keychain entry.

Found by running it on an Android device, and fixed in the shared adapter:

- **The stream server listened where nobody called.** Its URLs name `127.0.0.1`; it bound to the platform's "loopback address", which on Android is the IPv6 one. Every player was refused. It now binds to `127.0.0.1` by address.
- **One reader closed the share under another.** smbj hands every caller the same share object for a share name, and each use closed "its" share when it was done; a probe finishing closed the share the player was reading. The share now lives as long as the connection; only files are closed per use.
- **A failing stream ended the application.** smbj reports a broken share with an unchecked exception, and on Android an exception escaping a thread ends the process. Each stream connection now catches its own failure, and the player is told the source is unreachable.

## 2026-10-14 — The navigation says where the user is, or nothing

The sources pages belong to no section of the library, so no tab is lit while one of them is open; the media sources button is, on every form factor. The same button leaves them, back to where the user was before (`Navigator.highlighted`, `Destination.aboutSources`).

## 2026-10-14 — Desktop source connections live in the system's credential store

A desktop kept server tokens and share passwords in the library database as they were. They now go to the store the operating system keeps for the signed-in user, and the database keeps a reference (`keychain:v1:<source id>`), so a copy of the database or of a backup carries no secret.

- **One contract for every platform.** `ConfigSeal` (in `library`) became per source: it keeps a source's connection and returns what the database stores in its place, opens it again, and forgets it when the source is removed. Android's keystore seal and the desktop's `KeychainSeal` implement it; adapters and the Media Core see neither.
- **Windows: Credential Manager**, bound directly through JNA (already a dependency for libmpv); the four calls it needs did not justify the platform library. **Linux: the Secret Service** through `secret-tool`, which ships with libsecret on GNOME and KDE desktops, with the secret on its standard input and never in arguments. A D-Bus binding was the alternative: more code to own, for the same store. Where no Secret Service answers (a bare window manager, a container), connections stay in the database and the diagnostics log says so once at start, rather than refusing to connect anything.
- **Entries are named after the library as well as the source**, so a second Reflux library on the same account (a test run) never shares an entry with the real one.
- **Migration is at start and never destructive.** A connection stored in the open is moved into the store; if the store refuses, it is left working as it was and the problem logged. A new connection the store refuses is not kept at all, since writing it into the database in the open would be exactly what this is for.
- **The developer CLI** connected servers and shares by writing their configuration into the database itself, which would have bypassed all of this; it now uses the same connectors and the same seal as the application.
- **Logs.** An audit of everything source code writes down found two gaps in `Redaction`, both closed: a Jellyfin token quoted on its own (`Token="..."`, as an exception or a player may quote an authorization value), and the per-file tokens in the SMB stream server's loopback addresses, which let any local process read that file while Reflux runs.

## 2026-10-14 — Visual reset: a neutral-first cinematic interface; the amber identity is retired

Supersedes "One accent" (2026-10-13), the amber parts of "Visual refinement: calm on the surface" (2026-10-13), and "Amber is a signature, not the color of the interface" (2026-10-14).

Reflux uses a neutral-first cinematic interface with selective frosted glass. Artwork provides most of the visual color; the application chrome remains neutral. The old persistent amber identity is retired. Restraining amber to "what is playing" still left the interface with a hue of its own, and with every poster's colors competing with one fixed warm color. The principle now is: let the media be colorful, let the interface be calm.

- **No chrome token has a hue.** `Palette` is near-black, charcoal, graphite, greys, and white; a test holds every chrome token to near-zero saturation, so a color cannot creep back in unnoticed. Only `error` is red. The amber `accent` and `onAccent` tokens are gone.
- **Emphasis is brightness, not color.** The one main action of a screen is bright neutral (`ButtonStyle.PRIMARY`: near-white, near-black text), whether it plays, connects, or chooses a folder. The former amber `PRIMARY` and white `SOLID` styles were the same idea in two colors and are now one. Progress is white. The recommended version is a filled neutral badge on a lifted row.
- **Artwork may color the environment, never the controls.** `ArtworkAccent` became `ArtworkAtmosphere`: the dominant hue of the artwork as a deep, muted tone (primary text stays at 7:1 on it), or none for grey artwork. Home's hero and a details page wash the page behind them with it at about a fifth of its strength, and it recedes as that artwork scrolls away. Navigation, buttons, badges, and focus are the same on every page; Reflux does not become "purple Reflux" on a purple poster.
- **Focus is a white ring set slightly outside the control**, with a sliver of page between them, so it reads around a white button as well as around a poster; the controller and remote glow, lift, and scale stay. The controller morph is unchanged and uses the same language.
- **Glass is a layer above the media, not the identity.** The navigation bar is clear over a page that opens on artwork and frosts once the page moves under it; player bars, lists, panels, sheets, and notices are frosted; content is not.
- **Versions lead with the decision.** A version row says what it is chosen by (resolution, HDR, edition) first and how it is encoded last; the one Play will use is lifted out and says why; a pinned version says "Your choice". `VersionRow` carries `quality` and `technical` separately for this (UI layer only).
- **The player puts what is playing next to where it is.** The title and episode sit just above the timeline (at the top beside Back on a phone). No playback function changed.
- **The marks follow:** the desktop window icon, the Android launcher icon, and the TV banner are a white play mark on a graphite tile.

Not changed: layouts and navigation structure, the material roles, motion timings, the controller morph, and every playback, source, and library behavior. The change is confined to `design`, the experience layer (`ui`), and the shells' icons.

## 2026-10-15 — Real-world validation of the visual reset: the baseline holds, with targeted corrections

The 2026-10-14 reset was checked with real film artwork (Blender open movies and public-domain posters: dark, bright, saturated, high-contrast, text-heavy, letterboxed) on desktop real windows (Windows, and Linux under the CI container), the phone emulator in both orientations, a tablet-sized display, and the Google TV emulator driven by remote keys. The direction holds: chrome stays neutral, the atmosphere stays a wash, glass stays on what floats, and no accent came back. What it exposed was fixed where it stood:

- **Subtitles move above the player's controls while they show.** They were drawn under the frosted bar and read through it. `Player.setSubtitleClearance` (a default no-op, so an engine that cannot move its subtitles simply does not) carries the share of the window the controls cover: libmpv applies it as `sub-pos`, and the Android shell lifts its own subtitle text by it. The overlay reports it, and 0 when the controls leave.
- **A work with a poster but no backdrop takes its color from the poster**, for the page and for the backdrop generated behind it (graphite for a grey poster). It took its title's hue before, which set a yellow poster on a purple page. `ArtworkAtmosphere.dominantHue` is the hue both are made from.
- **Artwork scrims overlap the page by a pixel**, because at fractional densities (2.625x) the scrim's antialiased bottom row let a sliver of the artwork show; and a band of fixed height keeps the navigation legible over bright artwork at the top of Home and details (its icons measured 1.3:1 over a bright sky, now 3.5:1).
- **A details page opens on its title and Play on a short screen** (a phone on its side). Below 600 dp of height the header leaves out the poster, the genres, and the credit, and keeps the overview to two lines.
- **Lists that clip leave room for the focus ring** (`FocusRingReach`), which now sits outside the control and was cut off at a list's first and last rows.

Not changed: palette, type, materials, motion, layouts elsewhere, and every source and library behavior.

## 2026-10-15 — One artwork fallback rule for every frame

A work may have a poster, a wide image (a backdrop, or an episode's still), both, or neither, and a platform may be unable to read some of it. Which image pictures it is now one rule (`ArtworkChoice`), the same on every form factor: the image made for the frame's shape; failing that, or failing to load, the work's other real image cropped to fit; and a generated title treatment only when no real artwork is left.

- **A poster card falls back to the backdrop**, cropped to its middle, with the title beneath it like any poster. A backdrop-only work showed a generated card before.
- **A poster fills a wide frame no wider than 16:9**: a wide card (as before), the header of a phone held upright, a hero that is nearly poster-shaped. Wider than that, a crop of a poster is a band of its lettering (seen with real posters: credits, taglines, a title cut in half), so a wide hero or a phone on its side keeps the header generated in the poster's color.
- **A details header with room for a poster beside the title** shows the poster there, and the backdrop or a header generated in the poster's color behind it. A backdrop-only work shows no generated card beside its title over its real backdrop. A work with no artwork at all keeps the designed placeholder in its title's color; that is the only case that uses the title's hue.
- **An image that cannot be read now** (offline and not cached, or out of the platform's reach) gives way to the next choice instead of leaving a placeholder; and a wide card names the work over its image only when an image was actually drawn (with neither, its placeholder and the overlay both named it).

Television, local artwork: on Android 13 and later a folder chosen by its path is read through `READ_MEDIA_VIDEO`, and the system then lists only the videos in it; `poster.jpg`, `fanart.jpg`, subtitles, and `.nfo` files are not there to find, so no artwork is recorded for them (a scratch build granted `READ_MEDIA_IMAGES` found it). No less-privileged path reaches those files: Google TV has no folder picker for the Storage Access Framework, `MediaStore` hands out images only with image access, partial "selected photos" access asks the user to pick individual images, and all-files access was rejected before. `READ_MEDIA_IMAGES` would make every image in shared storage readable (photos and screenshots too, on every volume), for Reflux to read the sidecar images in the chosen folders; it changes the system's question to "photos and videos", and Google Play's photo and video permissions policy reviews it. Whether to ask for it is decided in the next entry: not in v1. Without it, a television's local works use what they can have: provider artwork when identified and online, the server's own for network sources (unaffected), and the generated treatment otherwise, through the same fallback rule. Options that read no further than the video itself, for later: cover art embedded in the file (Matroska attachments, MP4 `covr`), or a frame of the video from the system's video thumbnails.

## 2026-10-15 — Android TV does not request `READ_MEDIA_IMAGES` in v1

Decided by the product owner. Reflux on a television asks only for `READ_MEDIA_VIDEO` (`READ_EXTERNAL_STORAGE` up to Android 12), and never for `READ_MEDIA_IMAGES`.

Why it was rejected:

- **It is far broader than the need.** It makes every image in shared storage readable (photos, screenshots, downloads, on every volume), while Reflux needs only the artwork that sits beside the media in folders the user chose.
- **Google Play treats it as restricted broad access.** An app must declare that the system's picker alternatives are insufficient for its core functionality; artwork beside a video is not core to a player, and the declaration would not be an honest fit.
- **Reflux on a television is fully usable without it.** Network sources (Jellyfin, SMB, WebDAV) keep their own artwork, identified local works use provider artwork, and everything else gets the designed generated treatment.

What a television shows without it: the shared fallback rule (`ArtworkChoice`, previous entry) over whatever artwork the work has. On Android 13 and later that is never a `poster.jpg` or `fanart.jpg` beside a video in local storage, since the system lists only the videos there. So a local work shows provider artwork when it is identified and was fetched online (cached for offline after that), or the generated title treatment. Android 12 and earlier read the sidecar images under `READ_EXTERNAL_STORAGE` as before.

Possible future direction, not committed to: local artwork that reads no further than the video itself, needing no new permission. That could be cover art embedded in the file (Matroska attachments, MP4 `covr`) or a frame of the video. Either would be its own decision when it is taken up.

## 2026-10-16 — A source that goes silent during playback: thirty seconds of waiting, then a stated failure

Built and tested (implementation notes at the end of this entry). A source can stop sending data without closing its connection: a machine that lost power or its network, a server that hung, a link that dropped somewhere between. Nothing then reports a failure; the engine waits. Observed against a real Jellyfin server (VERIFICATION.md, the live verification): the desktop player buffered for as long as it was left, while Media3 on Android reported the source unreachable through its own read timeout about two seconds after its buffer ran out. This entry decides what the viewer gets, the same on every platform. Ending normally, and a stream that fails or ends early, already behave as they should and are not changed.

The rule extends the one for a playback that never starts (2026-10-12, "The engine is never waited for on the UI thread"): silence has a limit, and the limit is the viewer's patience, not the network's.

- **Silence the viewer cannot see is nothing.** While the engine plays from what it has buffered, nothing is shown and nothing is decided. Most stalls on a home network end inside the buffer.
- **Waiting shows as waiting.** When playback wants to run and has no data (the `Player` contract's `BUFFERING`, which includes waiting for a seek to land), the player shows that it is waiting, as it does today. A paused player is not waiting, and time paused does not count.
- **After thirty seconds of waiting, the wait is a stated failure.** The player says that the source has stopped sending and offers Try again and the way back. Thirty seconds is the patience Reflux already gives a playback that does not start. It is longer than the ordinary causes of a long wait (a disk spinning up, a NAS waking from sleep, a seek far into a large file over a slow link), and short enough that a viewer is not left watching a spinner with no way to know whether anything is happening. It is not a setting.
- **If the data comes back, the message makes way.** While the message shows, the player stays where it was. If playback starts again by itself, the message goes and playback continues, as with a playback that starts late.
- **Try again is the viewer's.** It plans the playback afresh from the position kept, as pressing Play would: the source is checked, Best Version chooses again (another available copy may now be the one), and the handoff applies. Reflux runs no retry loop of its own and no backoff: an automatic retry is activity the viewer cannot see or stop, and the two cases it would serve are already covered, a source that comes back by itself (the message makes way) and one that does not (Try again, or another copy).
- **The playback failed; the source is checked, not assumed.** A stated failure asks for the source to be checked, as an unreachable file already does. The source's card and the library show it offline only if that check cannot reach it. A server that answers the check but stalls a stream stays online, which is the truth.
- **An engine that knows sooner may say so sooner.** Where an engine concludes by itself that the source cannot be reached (Media3's read timeout and retries do), that failure is shown when it comes, in the same words and with the same actions. Reflux does not hold back a real failure to match the slower engine. The thirty seconds are the limit, not a delay.
- **Watch state does not change.** A stall is never an ending: the position kept is the one the engine reports when playback is left, as for every other stop, and the 90% rule applies to it as everywhere (WATCH_STATE.md). Nothing about a stall marks a work watched, counts a play, or clears a position.

The same on every platform: the waiting, the thirty seconds, the message, Try again, the way back, and what is kept. Underneath, the engines may differ: how long each waits for a byte, whether it reconnects by itself, and how soon it reports a failure. Because the limit is measured on the `Player` contract's states, it lives in the shared playback session (beside the startup limit) and needs nothing from either engine.

Alternatives considered:

- **Leave it to the engines.** Rejected: one engine never gives up, the other gives up on its own terms, and the viewer would get a different product on each.
- **An engine timeout as the rule** (mpv's or Media3's network timeouts). Rejected as the rule: they measure the network, not the wait the viewer sees, they behave differently per engine and per stage of a stream, and an engine reconnecting in the background would hide the wait from them. An engine timeout may still be set where implementing this shows it is needed (for instance so that Try again is not held up by a hung connection), as an engine detail.
- **A shorter limit** (ten to fifteen seconds). Rejected: a disk or a NAS waking, or a long seek over a slow link, can take that long, and the spinner already says what is happening.
- **Automatic retries with backoff.** Rejected for v1, for the reasons under Try again. It can be revisited if real use shows stalls that recover only on a new connection and are common.
- **Marking the source offline when a stream stalls.** Rejected: a stall is a fact about one playback. Whether a source is there is decided by checking it.

What implementing it must show, deterministically (the shared session with a fake player, as its existing tests do, plus each engine where its behavior is the point):

- a stall shorter than the limit shows waiting and nothing else, and playback continues by itself;
- waiting for the limit becomes the stated failure, with Try again and the way back, exactly once;
- time paused, and time playing from the buffer, do not count toward the limit; a stall that ends restarts the count;
- data returning while the failure shows clears it and playback continues;
- Try again plans afresh from the position kept, and may choose another available copy;
- the stated failure asks for the source to be checked, and the source is shown offline only when the check fails;
- an engine's own earlier failure is shown at once, with the same message and actions;
- the position kept is the position at leaving, the 90% rule applies unchanged, and a stall never completes a work or counts a play;
- on the desktop, a silent connection held open (as the live run did, with a forwarder) reaches the stated failure, and Try again and leaving are not blocked by the hung engine.

How it is built:

- **One limit for every wait.** `PlaybackSession` counts the viewer's wait on the `Player` states, with the session's coroutine clock (a test scheduler's in tests): `LOADING` and `BUFFERING` are waiting; anything else ends the wait and the next one starts from nothing. The limit for a playback that never starts (2026-10-12) is the same thirty seconds and the same timer, so a wait that runs from loading into buffering is one wait. It is stated once per wait: "isn't starting" when this load never played, "stopped sending" when it had. Both offer Try again and ask for the source to be checked (`AppState.checkAvailability`: whether it answers, and nothing more); data returning (playing or paused) clears either. The check does not rescan the source: against a real Jellyfin server a rescan here delivered Reflux's newer position as a stop (newer because a progress report had not reached the server), which ended the playback's session on the server while the player still had it open, and the next report opened another, counted there as a second play. A scan that brings a position up to date during a playback no longer ends its session wherever the scan comes from (WATCH_STATE.md, "Sources that keep their own watch state").
- **An engine's own failure** that the source is unreachable, once playback had begun, is shown at once in the same words with Try again (Media3's read timeout; mpv's stream ending short). Unreachable at opening keeps its own words ("couldn't be opened") and also offers Try again. Other failures offer only the way back.
- **Try again stays in the player.** It plans the work again with `planPlayback` in the same session and engine, as moving to the next episode does: no second engine, no trip through the library, no change of fullscreen. Select or Play takes it; Back leaves.
- **What it records.** Try again records the position reached as progress, never as a stop, and plans as *continuing*: a position past 90% is where the viewer is, not a finished work to start over (`WatchRules.resumePosition`). A playback that never got going records nothing when it is stopped, so a failed start does not overwrite where the viewer was (WATCH_STATE.md). Positions under a minute are not resumed, as everywhere.
- **The hung engine.** Investigated with a real libmpv and a loopback server that holds its connection open and sends nothing (`SilentSourceTest`): mpv's own abort interrupts the blocked read, so `loadfile` (Try again) opens a new connection at once and the engine shuts down promptly when the player is left. No engine timeout was needed. Commands to the engine never wait (2026-10-12), and an engine that would not shut down is still left behind after five seconds.
- **Media3** is unchanged: its read timeout and retries stay as they are, and its failure arrives through the `Player` contract as the source being unreachable.

## 2026-10-17 — Positions told to a source stay short of where it counts a work watched

Found by the live validation against a real Jellyfin server (VERIFICATION.md). The server applies its own rule to every position it hears: a progress report or a stop past its maximum resume percentage (90% unless an administrator changed it) marks the item played and clears its position. Reflux reported its positions as they were, so a viewer who played past 90% and went back made the server say "played" before any stop. Leaving at thirty minutes, Reflux's record was right (not watched, thirty minutes); the next scan found the server's record changed and dated after Reflux's own stop, took it for news, and marked the work watched in Reflux.

Decided:

- **Watched is said once, when a playback finishes.** Reflux's rule for watched is its own (90% at the stop) and is unchanged. A position is never what makes a source count a work watched: a source declares where it would (`WatchStateSyncSource.marksPlayedPast`), and every position Reflux tells it (progress, a stop, a scan's update) stays 5% of the running time short of that (`WatchRules.reportedPosition`). The margin covers the server measuring against its own running time of the work, which can differ from the copy's; the live run had two copies of one film five minutes apart in two hours.
- **A finished playback is reported as having reached the end** of the source's copy. The source then marks it played by its own rule, as it does for its own clients, and records the one play its session already counted. Marking it played separately would count a second.
- **Reflux's own position is exact.** Only what the source is told is held short. The reconciler compares and sends Reflux's position as the source is told it, so the source's record of it agrees with Reflux and is never adopted over it, during a playback past 90% as after it.
- **A "played" on the source stays news.** Once Reflux no longer causes one, a played record that changed is another client, or the server itself, and is reconciled by the same rules as before.

Alternatives considered:

- **Ignore a server's "played"**, or only when it seems to echo Reflux's reports. Rejected: watching on the server's own clients is real history, and guessing where a record came from is not deterministic.
- **Read the server's configured threshold.** Rejected for now: the setting is the administrator's and not readable by an ordinary account. A server set below 90% can still count a work watched early (RELEASE.md).
- **Stop reporting progress near the end.** Rejected: other clients should still see the work nearly finished, and the session must stay alive.

Verified live on 2026-10-17 against the same server: playing to 95%, back to thirty minutes and leaving left the server unplayed at thirty minutes (it held 85% while the playback was near the end) and Reflux unwatched at the same position after a rescan, in one session and one play; a playback that ran to the end of the file was watched in Reflux and played on the server, with one play counted for it.

## 2026-10-17 — Identity keys keep every script

Found by stress-testing identification. A title's comparison key (`TitleText.key`, from which identity keys and work IDs are made) kept only ASCII letters and digits, after folding common Latin accents. A title in another script had an empty key, so works that had nothing in common became one: four films of 1953 named in Japanese, Russian, Hebrew, and Greek were one work with four versions and one watch history, and two shows named in Cyrillic and Chinese shared their episodes. The same was true of files named with no words at all (`-.mkv`, `().mkv`).

Decided:

- A key keeps the letters and digits of every script. Case and the combining accents of decomposed names (macOS writes `Amélie`) are folded, as precomposed Latin accents already were; marks that are part of a script's letters are kept.
- A title with no letters or digits keys as written, and such a file is titled by its own name, so it is a work of its own rather than one shared by every such file.

Works whose key changes get a new identity on the next scan; a work's history moves with its only file, as for any re-identification. A file with an episode number and no show name anywhere in its path still has an unnamed show, which such files share: nothing in the path tells them apart. (Since 2026-10-18 such files are a show of their folder: "Identify".)

## 2026-10-17 — A folder a scan could not list is not a folder emptied

Found by stress-testing source transitions. Every file-listing adapter (local folder, SMB, WebDAV, Android's document tree) treated only an unreadable root as the source being away; a folder below it that could not be listed was skipped. The library then saw its files missing and removed their versions, so a share whose connection dropped partway through a scan, a symbolic link to a drive that was not mounted, or a USB drive removed mid-scan took everything below that point out of the library until a later scan could read it again. Watch history survived (it belongs to works), but the library's picture of the source did not, against the rule that a source that is away is never emptied.

Decided: an adapter reports a folder that is there but could not be listed (`SourceFile.folderNotRead`), and a scan keeps what it knew below such a folder, with its subtitles and artwork, while settling everything else as usual. A folder that was deleted is no longer in its parent's listing and its works are removed as before; one that vanished between being listed and being read (the local adapter can tell) counts as deleted. A link that cannot be followed is reported the same way, so a permanently broken link keeps what was found through it until it is removed.

## 2026-10-17 — Roadmap rebaseline

Decided by the product owner after a read-only audit of the repository at `2a66250`. The Phase 0–18 roadmap was ordered by architectural layer, mixed status, plan, and verification logs, and no longer matched the code: most of its phases were built, while what stands between the tree and a release (signing, packaging, physical validation, legal, a beta) had no place in it. It is replaced by outcome milestones M0–M7 with a parallel website track W0–W4 (ROADMAP.md). Verification history moved to VERIFICATION.md; release and beta checklists are in RELEASE.md; launch tracks in history/milestones/LAUNCH.md.

- **Beta is a real launch stage** before 1.0: `0.9.0-beta.N` through Google Play closed testing, Amazon's testing path, and desktop downloads, with about 15–20 testers chosen for coverage, then release candidates `0.9.0-rc.N`, then `1.0.0`.
- **The website (reflux.rsxdevelops.dev) is a launch track**, begun before the beta, beta-facing at M4, and Reflux's permanent home at 1.0. Its visual language is minimal and nearly blank; the product's media provides the color (history/milestones/LAUNCH.md).
- **A product demo video is a beta asset**, required for the beta website.
- **V1 is what Reflux fundamentally is**, listed in ROADMAP.md (M1) with acceptance criteria; it is neither shrunk to make future features nor grown into everything Reflux may become.

## 2026-10-17 — Versioning protocol

One product version for every platform, declared once (`reflux.version` in `gradle.properties`), SemVer with `alpha`, `beta`, and `rc` stages on a single `0.9.0` line before 1.0, and Android `versionCode` and desktop package versions computed from it (VERSIONING.md). Alternatives: per-platform versions (rejected: one product, one changelog, testers comparing builds across devices) and date-based versions (rejected: stores need monotonically increasing codes anyway, and SemVer says what a release changes). The 1.0 build is the final release candidate's commit with only the version changed, as the product plan names its release candidates `0.9.0-rc.N`. The tree's version became `0.9.0-alpha.1` (`versionCode` 90001); the Jellyfin client version is read from the same property through a generated `RefluxBuild.VERSION`.

## 2026-10-17 — Fire TV is a V1 target, separate from Android TV

Fire TV devices running **Fire OS**, distributed through the **Amazon Appstore**, are a V1 platform. They run the same Android application as phones and Google TV, but are a separate target: a different store and review, devices without Google services, different launcher integration, a different device matrix (Fire OS 7 is API 28, Fire OS 8 is API 30; Reflux's `minSdk` is 26, so Fire OS 6 devices are excluded), and their own validation. Documentation never equates Fire TV with Android TV. The developer's Fire TV Stick 4K and Fire TV television are inspected for model and OS before anything is assumed about them (history/milestones/LAUNCH.md, Fire TV plan).

**Vega OS** (Amazon's newer non-Android Fire TV platform, on some recent Fire TV sticks) is not part of V1. Reflux's Android application does not run on it, and a Vega client would be a new shell. It is a future compatibility track, promoted only by an evaluation and an explicit decision.

## 2026-10-17 — Watch Next is a V1 feature

> Carried out by "Watch Next is derived from watch state, never stored" and "Fire TV ships without a home-screen 'continue' row" (2026-10-18).

Supersedes the audit's recommendation that the launcher's Watch Next row wait for V1.x. Reflux's Continue Watching and Next Up appear on the platform's own home screen, because on a television that is where people continue:

- **Android TV / Google TV**: the launcher's Watch Next row (`WatchNextPrograms` through AndroidX TV Provider): the work in progress with its position, and a show's next episode, added, updated, and removed as Reflux's watch state changes; selecting one opens Reflux and plays it. Required for V1.
- **Fire TV**: Amazon's home screen does not take Android TV's Watch Next channel; it has its own integration for continuing to watch. Whether it is open to an app of Reflux's kind (local and personal media, not a catalog partner) is evaluated against Amazon's current documentation as part of this work. If it is, it is V1; if it is not, Fire TV ships without a home-screen row, and that is recorded here rather than worked around.
- Phones, tablets, and desktops keep Continue Watching inside the application; there is no system surface to fill.
- Nothing about a work leaves the device through this beyond what the platform's launcher shows locally.

## 2026-10-17 — "From the start" keeps the place until the new playback is under way

The defect: pressing "From the start" on a work in progress, then leaving within a minute (to check the opening, or by mistake), erased the position. The first progress report of the new playback is below the minimum resume position and was recorded as 0, so Continue Watching lost the work; on a Jellyfin server the stop at those seconds reached the server as well, and would have come back as news at the next scan.

Decided: starting over is a new playback of the same work, and the remembered position stays until that playback is past the first minute (`WatchRules.MIN_RESUME_MS`), exactly as the first minute of another cut already did. Leaving within it keeps where the viewer was, on Reflux and on a source that keeps watch state (it is told the kept position when the playback stops). Past the first minute, the new position is where the viewer is. A completed work stays completed when watched again. Alternatives rejected: clearing the position as soon as "From the start" is pressed (an accidental press costs the place), and keeping the old position until the new one passes it (someone starting over means to start over; Continue Watching would resume them at a point they chose to leave).

## 2026-10-17 — Version pinning is reached from the versions it applies to

The engine has had a pinned version per work (Best Version's "the version the user pinned") with no way to set it. Decided: each version row offers "Always play this" beside it (beneath it on a phone), and the pinned row offers "Let Reflux choose" in its place; the row itself still plays that version once, as before. A pinned version that something outranks this time (the cut being resumed, a source that is away) still says "Your choice". Pinning a copy kept on the device pins the version it was made from, so the choice outlives the copy. Built for films, whose details page lists versions; episodes followed ("An episode's versions", 2026-10-18). A pin never makes Reflux play something this device cannot play (WATCH_STATE.md), so the action is offered only on versions that play here. One version is pinned at most, per work; pinning another moves it.

## 2026-10-17 — Television sidecar subtitles in V1

On Android 13 and later a television reads local folders through `READ_MEDIA_VIDEO`, and the system lists only video files there: a subtitle file beside a video (`.srt`, `.ass`) is invisible, as sidecar artwork is. No less-privileged permission covers subtitle files (they are not media to the system; even `READ_MEDIA_IMAGES` would not show them), and all-files access was rejected earlier. Decided for V1: no new permission. On such a television, local works play their embedded subtitle tracks, and network sources (Jellyfin, SMB, WebDAV) keep their external subtitles, which are unaffected. Where a local work on such a device has no subtitle track, the subtitle list says why ("Subtitle files beside videos can't be read on this TV") instead of looking empty. Android 12 and earlier, including Fire OS 7 and 8 devices, read sidecar files as before. Later possibility, not committed: a folder granted through the Storage Access Framework on televisions that offer a picker for it.

## 2026-10-17 — Smart Offline on the desktop is in V1

The engine and the JVM implementations (`FileDownloadStore`, `HttpDownloadTransport`) already run on the desktop; only the wiring and the data directory are missing. A laptop is the most common reason to keep something offline on a computer, and a feature that exists on one platform and silently not on another is not the same experience. Decided: V1 wires Smart Offline on Windows and Linux with the same sheet and rules as Android, copies in Reflux's data directory, made while Reflux runs. Alternative: Android only in V1 (rejected for the reasons above; the cost is small).

Also V1 on every platform: choosing a single episode or a whole season to keep, and a Downloads entry point that lists every copy with its state and actions (OFFLINE.md). Not V1: downloads that continue with the application closed.

## 2026-10-17 — Collections are V1.x

The engine has automatic (franchise), manual, and smart collections, and no interface shows any of them. Decided: 1.0 has no collections interface; collections, their pages, and editing are V1.x. 1.0 is complete without them (Home, Movies, Shows, search, and details organize the library), and a half-built collection editor would not meet the default-experience bar. The engine and its tests stay.

## 2026-10-17 — Episodes without a show name are grouped by folder and offered to Identify

> Built by "Identify" (2026-10-18).

Episodes whose path has no show name anywhere (`S01E01.mkv` at the top of a source) are grouped today under one unnamed show, so unrelated files from different folders and sources collide. Decided for V1: such episodes are grouped by the folder they are in (the source itself when they are at its top), the show is titled after that folder (or the source's name), its identification is weak by definition, so it appears among weak identifications, and Identify can assign it to the right show; that correction is kept as an override like any other. They are never merged with another group by an empty name. Not built yet (ROADMAP.md, M1).

## 2026-10-17 — Casting is a V1 feasibility gate

Casting is investigated for V1 and must not move the beta. A time-boxed spike, before beta entry, answers: can an Android phone cast a local file, a share's file, and a Jellyfin stream to a Google TV or Chromecast with Reflux's watch state recorded, without a Reflux account, with acceptable dependencies (the Cast SDK needs Google Play services, so it cannot be on Fire TV or desktop, and local files need a stream server on the local network), and without licensing or store-review problems? If the answer is yes and the work fits before beta, casting is V1 for Android senders; otherwise it is V1.1, recorded here. DLNA rendering is considered in the same spike only as an alternative, not as a second feature.

## 2026-10-17 — Removing a Jellyfin server ends its session

> Built by "How a Jellyfin server is signed out of" (2026-10-19).

Removing a Jellyfin source today forgets its token locally but leaves the session open on the server, which keeps listing the device and accepting the token. Decided for V1: removal asks the server to end the session (best-effort, when it is reachable) and forgets the token either way; if the server could not be reached, the removal still completes and the server's own device list may still show Reflux until the server expires it. Signing in again to a server ends the session it replaces in the same way.

## 2026-10-19 — How a Jellyfin server is signed out of

Implements "Removing a Jellyfin server ends its session" (2026-10-17).

- **The operation:** `POST /Sessions/Logout`, no body, sent to the server's own address with the session's access token in the usual `Authorization: MediaBrowser ... Token="..."` header. The server looks up the one device record holding that token and deletes it, so that token stops working. It needs no administrator rights and touches none of the account's other tokens, so other Reflux installations and the user's other clients keep their sessions (read in the server's source, `SessionController.ReportSessionEnded` and `SessionManager.Logout`, and verified live, VERIFICATION.md). Endpoints that revoke a user's tokens or delete devices by id were not used: they act on more than this session, and the device ones need an administrator.
- **Local first, then the server.** Removing a source removes it from the library and the registry and forgets its connection (the credential store's entry, or the encrypted value) before the server is asked anything; the connection is opened just before, so the sign-out has the token. The removal never waits for the server: the sign-out runs on its own, once, and is given up after 5 seconds (`SourceConnections.SIGN_OUT_WITHIN_MS`). No retry, and nothing kept to retry with.
- **What counts as ended:** the server's empty success (204), or a 401 (the token is no longer accepted: it expired, an administrator revoked it, or a newer sign-in from this device replaced it). Anything else (unreachable, a timeout, a server error, a page that is not Jellyfin's) is unconfirmed, reported to the diagnostics log without the token, and not presented as ended. The server may then keep listing Reflux until it expires the session; the token is gone from Reflux either way.
- **Signing in again** ends the session it replaces in the same way, unless the server handed out the same token again (then nothing is ended). Current servers already revoke the previous token of the same user on the same device when it signs in again, so this matters for a changed account or address, and for servers that do not.
- **Where it lives:** `SourceConnector.signOut` is the adapter's part (a share has nothing to end and keeps the default); `SourceConnections.remove` is the one removal path both platforms use. The experience layer only says, in the removal question, that Reflux signs this device out of the server.
- **Known limit:** the server also reports every live session with the same device id as ended (by device id, not by user). Reflux has one device id per installation, so with two accounts of one server added to one Reflux, removing one ends the other's live session on the server; its token is untouched and its next request opens a new session. A device id per account would avoid that, and would change every existing installation's device on its servers; not worth it for V1.

## 2026-10-17 — Desktop capabilities are observed, not declared

> Built by "How the desktop observes what it can show and decode" (2026-10-19), which also records why HDR is not claimed yet.

The desktop capability profile (`DesktopCapabilities`) declares hardware decoding for H.264, HEVC, and VP9 on every machine and an SDR display; Best Version ranks by it. Decided for V1: claims about hardware decoding come from what the engine reports for this machine (libmpv's decoder in use, recorded per codec after a playback, and a conservative default before), and HDR output is claimed only where the platform reports an HDR display. Until then the declared profile stays, and the roadmap lists the gap (ROADMAP.md, M1).

## 2026-10-19 — How the desktop observes what it can show and decode

Implements "Desktop capabilities are observed, not declared" (2026-10-17).

- **Unknown is a value.** `VideoDecoderSupport.hardware` is true, false, or null (not known). Only a version that only known-software decoders fit gets the "decoded without hardware acceleration" compromise; an unknown decoder is neither counted against a version nor for it, so no codec is preferred for being on a list. `DisplayCapabilities` has a null size when it is not known which display playback goes to; nothing is then capped by it. Best Version's criteria and their order are unchanged; only their inputs are truthful.
- **Hardware decoding is asked of the engine, once per launch.** A few seconds after start, `MpvDecodeProbe` decodes the first frame of 16 bundled samples (a still grey picture: H.264, HEVC, VP9, and AV1, at 8 and 10 bits, at 3840x2160 and 1920x1080 if that was software; about 100 KB in all) with no video or audio output and reads `hwdec-current`. It asks only through the decoders playback's own output can use: on Windows the output is Direct3D 11, so `d3d11va-copy` (asked for any decoder, a laptop's discrete GPU answered through NVDEC, which that output cannot use); elsewhere `auto-copy-safe`. The engine's `decoder-list` says which codecs it decodes in software at all. What a sample could not answer (it could not be opened) stays unknown; legacy codecs (MPEG-2, VC-1, VP8, MPEG-4 Part 2) and 12-bit are not probed and stay unknown.
- **Real playback is the better witness.** At each file's first frame the player reports the decoder in use, the codec, the frame, and the decoded pixel format. Hardware proves the key (codec and depth) at least that large; software at a size believed hardware disproves it. Streams that are not 4:2:0 are not used: a hardware decoder may refuse 4:4:4 that it takes at 4:2:0. Nothing is kept across launches: the probe runs again, so a driver or graphics change is seen at the next start.
- **The display is the one the window is on.** On Windows, the monitor the window is mostly on (`MonitorFromWindow`), its current mode in pixels, and its HDR state from the display configuration API; elsewhere the toolkit's screen for the window and its mode. Read again when the window has moved (once it settles), when the toolkit puts it on another screen, and when it is activated (a resolution or HDR switch made in the system's settings), on a thread of its own. Pages read Best Version again when something observed changes.
- **HDR is not claimed on the desktop yet.** The display's HDR state is read (Windows) but Reflux's engine does not switch its output to the stream's colour space (`target-colorspace-hint`), so HDR is tone-mapped to SDR on every display, HDR or not; the profile says SDR with tone mapping, which is what plays (`DesktopCapabilities.ENGINE_OUTPUTS_HDR`). Turning HDR output on needs a run on an HDR display, which was not available (the only HDR-capable monitor here has HDR switched off in Windows, and switching a user's display mode is not a test's to do). Linux: the video is embedded in an X11 window, which has no HDR output; Wayland's colour management is not reachable from there.
- **Not built:** remembering probe results across launches, probing 12-bit or legacy codecs, an HDR output path, per-display refresh rates.

## 2026-10-18 — Watch Next is derived from watch state, never stored

Implements "Watch Next is a V1 feature" (2026-10-17) on Android TV and Google TV.

- **One rule for what can be continued.** The launcher's programs are computed from `Library.continuations()`, the same computation as Continue Watching (most recent first, one entry per show, works with no version left excluded), by `WatchNext` in `library` (platform-neutral, pure). A film or episode with a resume position is `CONTINUE` with its position and running time; a show's next episode, or one started over and barely begun, is `NEXT`. At most 10 programs, the most recently engaged.
- **The launcher is compared with, never believed.** Each run reads back only Reflux's own rows and compares a fingerprint stored with each row (`internal_provider_data`); it adds what is missing, updates what changed, deletes what is no longer to be continued, and leaves unchanged rows alone so the launcher does not reorder them. Nothing read from the launcher reaches watch state; updating it never marks anything watched.
- **A work whose source is away stays on the row**, as it stays in Continue Watching: a sleeping server or an unplugged drive is not the end of a film. Selecting it opens the work's details page, where Play says why it cannot play. A work whose last version is gone (its source removed) leaves the row.
- **What the user removes from the launcher is deleted and stays off until they play it again in Reflux.** The platform hides such a row and expects the application to delete it (`ACTION_WATCH_NEXT_PROGRAM_BROWSABLE_DISABLED`). Reflux deletes it at its next run and remembers, per work, when it was last played at that moment (application preferences, not the library). That is a preference about the launcher, not progress. No broadcast receiver: Reflux does nothing in the background.
- **When it runs:** while Reflux runs, two seconds after the user's state settles (`AppState.revision`) and when the user leaves the application (after the paused position is written). The platform asks for under five seconds.
- **Selecting a program** sends an explicit intent to `MainActivity` naming the work (`reflux://play/<media id>`, no intent filter, so no new public entry point): the details page opens and Play runs as it would there (`AppState.continueFromOutside`).
- **Artwork** comes from Reflux's own artwork cache through a read-only, exported `ArtworkProvider` that serves only cache files by their digest names; the launcher draws cards in its own process and cannot read private storage. Publishing never waits for the network: art cached later is written then.
- **Capability, not device name:** it runs where the system has the TV provider. Phones and tablets have none.
- **Permissions:** `WRITE_EPG_DATA` is required to insert programs (Google TV emulator, Android 16: refused without it). The TV provider library's `READ_EPG_DATA` is removed from the manifest: reading back an application's own programs does not need it.
- **Dependency:** `androidx.tvprovider:tvprovider` 1.1.0 (May 2025, the current stable), Apache 2.0, depending only on AndroidX core and annotation, already in the graph. It is the documented way to write Watch Next programs; the alternative, writing `TvContract` columns by hand, is the same contract with less checking.
- **Not verified:** Google TV shows an application's Watch Next programs only once its integration is certified for quality (Google TV developer guide, read 2026-10-18), and the emulator's launcher needs a Google account before it shows its home. What a launcher draws has therefore not been seen; that the programs are written, updated, removed, and open Reflux was verified on the device (VERIFICATION.md).

## 2026-10-18 — Fire TV ships without a home-screen "continue" row

Resolves the Fire TV half of "Watch Next is a V1 feature" (2026-10-17), from Amazon's current documentation (read 2026-10-18):

- Fire TV's Continue Watching row is fed by **Watch Activity**, part of Amazon's Fire TV Integration SDK (Content Personalization). It requires the application to "participate in the catalog integration process, so Fire TV recognizes the content IDs that your app is passing": every event names a content ID from the application's catalog submitted to Amazon (`cdf_id`), with a partner ID supplied by Amazon and catalog acceptance as a step. The SDK is a jar downloaded from Amazon, not a Maven artifact.
- Reflux plays the user's own media. It has no catalog to submit and no content IDs Amazon could recognize; a film on a USB drive or a home server is not an Amazon catalog entry. Watch Activity is not open to an application of Reflux's kind.
- No Amazon page read says Fire OS shows Android TV Watch Next programs. Reflux does not add Amazon's SDK, does not invent a catalog, and does not try to place programs another way.
- Fire TV therefore ships **without a home-screen continue row**. Continue Watching inside Reflux is the continue experience there, reached from Reflux's ordinary launcher entry. (Whether Amazon's home screen shows recently used applications for any installed app was not documented on the pages read and is not relied on.) V1 acceptance criterion 4 is met for Fire TV by this record.
- Reflux's Watch Next code runs only where the TV provider exists. Whether a Fire OS device has one, and what happens if it does, is checked on the developer's devices; until then it is unknown, and nothing depends on it.
- Revisited if Amazon opens a "continue" integration to applications without a catalog.

## 2026-10-18 — The shared engine may call only the Java that Android's oldest supported release has

Found on the first physical Fire TV (Fire OS 8, Android 11, API 30). The engine modules are plain JVM code compiled against JDK 21 and shared with the desktop (2026-10-13, "Android: one more shell over the same engine"), and nothing checked their calls against Android's API levels: Android lint covers the Android application's own sources, not the JVM libraries it packages. `ArtworkCache` called `Stream.toList()` and `Path.of(URI)` (Android 14), and the WebDAV adapter `URLDecoder.decode(String, Charset)` (Android 13). Every emulator in use ran Android 16, so none of this was seen. On Android 8 to 13, which includes every Fire OS device, artwork prefetch, in-source artwork, and WebDAV browsing failed with `NoSuchMethodError`, an `Error` that the `catch (e: Exception)` around artwork does not catch.

Decided:

- Shared code uses the API 26 forms (`Paths.get`, `listDirectoryEntries`, `URLDecoder.decode(String, "UTF-8")`). Where a newer Java method is wanted, it is wanted on the desktop only, and lives there.
- `checkDebugPlatformApi` (part of `check` where an Android SDK is installed) reads the built package after D8, which backports some such methods by itself, and fails on any `java.*` or `javax.*` method that Reflux's own classes call and Android added after `minSdk`, naming the caller. Android's own APIs stay with lint, because the shell guards them with `SDK_INT`. Alternatives: core library desugaring (a dependency for three calls, and it does not cover everything), a source rule (unenforceable), or class-file scanning before D8 (reports methods D8 backports anyway).
- The check does not report classes Android lacks entirely: `java.net.http` is used only by the desktop's `JdkHttpFetcher`, which Android never loads. A shared class that needs one belongs on the desktop.

## 2026-10-18 — Glass without blur is solid

Android before 12 ignores render effects, so the glass material's blur did nothing there: the sharp page beneath showed through the tint and competed with the material's own text (the folder chooser on Fire OS 8 read as two screens on top of each other). Where the platform cannot blur (`platformBlursBackdrop`: Android 12 and later, and the desktop, can), a material that floats over the page is drawn on an opaque base under its tint instead. The frosted look is unchanged where blur exists. The alternative, a higher tint alpha, still leaves sharp shapes visible behind text.

## 2026-10-18 — Leaving on a television pauses; picture-in-picture is for handhelds

Amends "Android: leaving the app, and the system's controls" (2026-10-13) for televisions. Fire OS offers picture-in-picture, and it also pauses the playing media session itself when Home is pressed (seen on Fire OS 8: a pause command through the session, from the key policy that handles Home). Reflux entered picture-in-picture as it left, so a frozen frame floated over Fire TV's home screen where the remote cannot reach it. On a television (the system's own UI mode or the leanback feature, not a device name), leaving while something plays now pauses and keeps the place, as the Google TV emulator (which has no picture-in-picture) already did. Phones and tablets keep picture-in-picture. A television's picture-in-picture would need a way for the remote to reach and close the window, and a reason to watch in a corner; neither is a V1 need.

## 2026-10-18 — Out of sight, the player gives back its decoder and audio focus

Seen on Fire OS 8: with Reflux stopped in the background and its playback paused, it still held a hardware video decoder (the system's resource manager listed it) and audio focus. Amazon's requirements for media applications ask that an application it no longer shows release them, because other applications may need the device's few decoders. When the activity stops, the Android player now stands by: it keeps the work, its position, and its tracks, and lets the engine release its decoders and focus (`Media3Player.standBy`, Media3's `stop()` without clearing the item). When the activity is seen again it prepares again, paused where it was. (Play from the background, the remote's play key reaching the session, prepared it too until "Out of sight, Play is not obeyed" below.) What the player reports is frozen meanwhile, so watch state and the interface see no change. A floating window on a handheld is not stopped and keeps its decoder.

## 2026-10-18 — Every text field takes a remote the same way

Seen on Fire OS 8: searching began with a stray "a". The fields of the source forms already kept the keyboard away while focus arrived and opened it when OK was let go of, because a keyboard that is up takes the remote and Fire TV's types the key it starts on; the search field did neither, so the system's keyboard already had the field when OK arrived. The rule is now one modifier (`keyboardByRemote`, with `showsKeyboardOnFocus` in the field's options) used by every text field a remote can reach.

## 2026-10-18 — Fire OS has the TV provider; Reflux's Watch Next programs are kept there and not shown

> Superseded by "Fire OS: no Watch Next programs in the TV provider" (below): the open question is decided.

Resolves what "Fire TV ships without a home-screen 'continue' row" left to the device. Fire OS 8 has Android's TV provider (`com.android.providers.tv`, authority `android.media.tv`), so the publisher's capability check passes and Reflux keeps its programs there exactly as on Google TV: `WatchNextOnDeviceTest` passes on the Fire TV Stick (added, updated in place, removed, artwork readable). Fire TV's home screen does not show them: after several Reflux playbacks its own "Continue watching" row held only an Amazon title. No code was added for Fire OS: the publisher is cheap (a few provider rows after the user's state settles), harmless, and right if Amazon ever reads the row. Open for a decision, not a defect: on Fire OS these rows serve no one, and they put the titles of personal media into a system provider that Amazon's own components could read; the Watch Next decision promised that nothing leaves the device beyond what the launcher shows. Turning the publisher off on Fire OS would need a Fire-specific check (`amazon.hardware.fire_tv`), since no capability says whether a launcher shows the row.

## 2026-10-18 — Identify

Builds "Identify / fix match" (ROADMAP.md, M1) on the engine's existing flow (`searchMetadata`, `identifyAs`, persistent overrides), and "Episodes without a show name are grouped by folder and offered to Identify" (2026-10-17).

- **Where it is reached.** Every movie and show page has "Identify", a quiet button beside the others; where Reflux's identification of the work is weak (any of its files below the low-confidence line), the page says "Reflux isn't sure what this is" and offers it plainly. An episode is identified through its show, which is what carries a show's metadata. A page, not a sheet: it holds a field, a list, and actions, and a remote moves through it like any page. Without a metadata provider in the build (no credential), it is not offered; nothing offers what cannot be done.
- **Searching.** The work's own name and year are searched once as the page opens; after that, what the user types, when they ask (Search, or the keyboard's action), never as they type, and never twice for an unchanged query: results stay for the page's life. A trailing year in the query narrows it ("Dune 1984"; a number later than next year is title text, as in file names). Up to 12 results. Searching, nothing found, and the catalog being out of reach are each said; the last offers "Try again" and states that the library is unchanged.
- **Results** show a poster at the catalog's result size (TMDB's `w185` then; Trakt's search poster since 2026-11-15; decoded at the smallest size the artwork loader keeps), never the full-size artwork, with the year, the original title where it differs, two lines of what it is about, and "Current match" on the entry the work is matched to.
- **Choosing** writes an override for every file of the work and pins the chosen entry (`identifyAs`, run between scans under the pipeline's lock), fetches its metadata, and caches its artwork. The work's watch history moves with its files as before; its favorite, collection membership, and pinned version now move with it too (they were lost when its identity changed). The corrected work's page opens in place of the old page and the Identify page, so Back does not return to either.
- **Undo** ("Let Reflux identify it") removes the overrides of every file of the work and the pinned entry, and re-identifies them from their names (`undoIdentification`); the same state follows the work back.
- **Episodes without a show name**: after any override, an episode whose show title is still empty is given the folder it is in, above season folders (the source's own name at its top, "Episodes" with neither), and keyed by `show@<source>/<folder>` instead of its title, so two folders, or two sources of one name, never share a show. Its confidence stays weak. Season artwork beside such episodes is not attached to their show (the season's key is rebuilt from the title); rare, and left so.
- Not in this: correcting an episode's own season or episode number, identifying a work Reflux has not found at all, and a list of every weak identification (diagnostics).

## 2026-10-18 — Fire OS: no Watch Next programs in the TV provider

Decides what "Fire OS has the TV provider; Reflux's Watch Next programs are kept there and not shown" left open. On Fire OS Reflux writes **no** Watch Next programs: Fire TV's home screen does not show the Android TV row, Amazon's Watch Activity is closed to an application without a catalog ("Fire TV ships without a home-screen 'continue' row"), so the rows served no one and only put the titles of personal media into a system provider. Android TV and Google TV publish exactly as before.

- The publisher is skipped where the device declares `amazon.hardware.fire_tv` (`WatchNextPublisher.publishes`): Fire OS is the one platform whose launcher is known not to read the provider, and no capability says whether a launcher shows the row, so this is the one place a platform name decides. A provider without that feature still publishes.
- Reflux's own watch state is untouched: Continue Watching and Next Up inside Reflux are the same on Fire OS as anywhere, and nothing is deleted or changed in the library because publishing is off.
- Rows that development builds wrote on a Fire TV before this are not swept by the application (no release ever wrote them); uninstalling, or the instrumented test, removes them.
- Revisited with the Fire TV decision, if Amazon opens a "continue" integration to applications without a catalog.

## 2026-10-18 — Out of sight, Play is not obeyed

Reflux does not play in the background on Android ("No playback in the background", 2026-10-13). Seen on the Fire TV Stick: with Reflux in the background, the remote's play key still reached its media session, prepared the engine again (a decoder and audio focus), and resumed the sound with nothing of Reflux on screen; the same holds for a headset's or Bluetooth device's play button on any Android device.

Decided, the same on phones, tablets, Android TV, Google TV, and Fire OS: while the activity is stopped (out of sight, from `standBy` to `wake`), Play does nothing. The system's controls (`SystemControls`, what the media session acts on) may still pause and stop; play, prepare, seeking, and moving to another episode are ignored, so a background Play neither resumes the work nor takes a decoder or audio focus back. Reflux's own `play()` is ignored too, so nothing in Reflux can start playback unseen. In sight, including a handheld's picture-in-picture window (which is not stopped), the system's controls are the engine's as before. When the user returns, the player is paused where they left it and Play is theirs again.

Alternatives rejected: deactivating or releasing the media session in the background (Fire OS's Home pause and the system's pause commands come through it, and releasing it means rebuilding it on every return), and dropping the media-button route only (a connected controller, such as a Bluetooth headset's, would still reach the session).

## 2026-10-18 — An episode's versions

Completes "Version pinning is reached from the versions it applies to" (2026-10-17) for episodes. The engine already ranked, pinned, and planned per work (`selectVersion`, `pinVersion`, `version_preference` keyed by the episode); what was missing was a place to see an episode's versions.

- **Where.** An episode has its own details page, the same page as a film's: under its show's name, with the episode's number and title, its Play/Resume, "From the start", watched and favorite, and the same versions list (play once, "Always play this", "Let Reflux choose"). It has "All episodes" in place of Identify (an episode is identified through its show) and no Download button (choosing single episodes to keep is Smart Offline's work, ROADMAP.md). The launcher's Watch Next row, which names episodes, now opens this page; it used to open a details page that had nothing for an episode and said the work was gone.
- **Reached from the episode's row only when there is a choice.** A row on the show's page offers "N versions" beside it (beneath it on a phone) only when the episode has more than one version to choose between; a season where no episode does keeps its rows as before. On a television the choice is a step to the right of the row, with a wider gap so a focused control's ring stays clear of the row, and Back returns to it. Pinning reorders the list, and focus goes with the chosen version (to its "Let Reflux choose"), never staying in place on another version's "Always play this" (seen on the Fire TV); this holds for films too.
- **What counts as a choice.** A copy kept on the device is the version it was made from: pinning it pins the origin (as for films), so an episode in one copy and its download is one choice and offers nothing. A film in one copy and its download no longer offers "Always play this" for the same reason. Both copies are still listed and either can be played once.
- **Not alike when not the same.** A version on another timeline than the recommended one (a named cut, or a running time too far apart, `Timelines`) says "Another cut" with its running time, on films as on episodes.
- **A pin set aside is said, not rewritten.** When the pinned version is not what Play uses this time, the versions list says why in place of its general line: its source isn't connected, this device can't play it, or the cut being resumed comes first; the pin is kept and applies again when it can. Best Version's order is unchanged.
- **A pin follows its version.** Identifying a show re-keys its episodes; each episode's pin now moves with the version it names (`movePinsWithTheirVersions`), as watch history moves with files. Rescans keep pins, since an episode's identity does not change with a rescan.
- One query per show page counts every episode's choices (`episodeVersionChoices`); nothing else is fetched or decoded for the rows, and the episode page loads its versions only when opened.

## 2026-10-18 — Smart Offline: episodes, seasons, a Downloads page, and the desktop

Completes Smart Offline for V1 (2026-10-17, "Smart Offline on the desktop is in V1"). The planner, its rules, and copies as versions are unchanged; what is new is what a user can ask for and where they see the answer.

- **What can be asked for.** A film or an episode (its details page or its own page, and a mark beside each episode's row), a season ("Download season"), or a show (its next three episodes, as before). A season is every episode of it, watched or not: choosing a season is choosing all of it, and keeping only the unwatched ones would make "Season on this device" untrue. The alternative was the earlier rule (the next three unwatched of the season), which made a season the same thing as a show. Each episode is planned on its own, so Best Version, a pin, the same-cut rule, and the room check apply per episode, and what is already here or on its way is not planned again.
- **A show or a season is counted per episode** (`offlineCoverage`). It is "Downloaded" only when every episode is kept, and otherwise says how many are; a card has an outline mark for some. The earlier status called a show downloaded when one episode was.
- **Asking again picks up what stopped** (`Offline.resumeStopped`). A paused or failed copy counts as on its way, so the planner does not plan it twice; without this, choosing a season again would have left its failed episodes failed with nothing said.
- **A pin set aside is said in the sheet.** The planner keeps its rule that a pinned version that cannot be had right now gives way to the best one that can (as Play sets it aside); the sheet now says so instead of giving the general reason. The pin stays. Changing that rule (leaving the work out) was considered and not done: it is tested and consistent with playback.
- **Downloads is a page**, reached from a download button beside Search in the navigation (and from the media sources page), listing copies by what can be done about them (on their way, didn't finish, on this device), each with its work's name, the version, its size and source, and its actions beside it. It is not a library: a line opens the work's page. The general "prepare for offline" sheet now only proposes (it is opened from the page as "Keep what you're watching"); the copies are on the page. The alternative, a longer sheet listing everything, did not fit a remote: its text cannot be scrolled with one, and its actions crowded each other.
- **Removing** a finished copy asks once; with a remote, focus starts on Keep, so a press too many keeps it. A season's or show's copies can be removed together, asked once.
- **On a television** every download control is a step to the right of what it belongs to, with a gap that keeps its focus ring off the row's text (24 dp), and the season's action sits at the end of the tabs' line over the episodes' marks, so Up and Down move straight between them. A sheet returns focus to the control that opened it.
- **Progress does not reload the application.** A download's progress advances its own counter (`downloadRevision`), followed only by what shows downloads (`offlineState`); before, every megabyte reloaded every screen on view. A copy finishing or going changes the library and so reloads it as before. Progress is drawn as a bar or a ring that moves only when progress does.
- **The desktop** is wired as Android is: `DesktopEnvironment` keeps copies in `downloads` in Reflux's data directory, recreates the downloads source at the next launch, and makes copies in the application's scope while Reflux runs. No decision beyond 2026-10-17 was needed.

## 2026-10-18 — Web shares on Android: their own transport, on OkHttp

WebDAV could not be added on any Android device (found on the Fire TV). Two causes, the second hidden behind the first:

- **The method.** A share is listed with `PROPFIND`. Android's `HttpURLConnection` (`AndroidFetcher`) refuses every method that is not plain HTTP's (`ProtocolException`), so connecting failed as if nothing answered. The desktop uses the JDK's `java.net.http` client, which allows any method; Android has no such client.
- **The parser.** `WebDavSource` asked the XML parser to refuse a document type (`disallow-doctype-decl`, against XXE). Android's parser accepts no such setting and throws, so every listing would have failed to read on Android even once it arrived.

Decided:

- **Web shares on Android go through OkHttp** (`com.squareup.okhttp3:okhttp`, Apache 2.0), in `WebDavTransport` in the Android shell, behind the same `HttpFetcher` the shared adapter already takes. Only the WebDAV connector and WebDAV sources are given it; everything else on Android keeps `AndroidFetcher`. It sends only the methods that read a share (`PROPFIND`, `GET`, `HEAD`, `OPTIONS`) and refuses any other before it leaves the device, so the adapter stays read-only by construction. It follows redirects itself, as the desktop's client does: method and body kept, never from `https` to `http`, and the `Authorization` header dropped when the origin changes. An answer over 32 MB is refused instead of being read into memory. OkHttp honours Android's network security policy (cleartext stays the manifest's choice) and the system proxy.
- **The document-type refusal is the adapter's own**: `WebDavSource` refuses any listing that declares one (`declaresDoctype`), on every platform, and still asks the parser where the parser supports it.
- **Hrefs are paths on the share's own address.** Only the path of a listing's href is used, resolved on the share's scheme and host and normalized, and a name that decodes to `.`, `..`, or contains `/` is skipped; a playback path with `.` or `..` is refused. Before, an href naming another host sent the next listing there with the share's credentials, and `..` could reach outside the share. Servers behind a proxy that report their internal address in hrefs now work too.

Alternatives rejected: setting `HttpURLConnection`'s protected `method` field by reflection (on Android an `https` connection is a wrapper whose delegate is a non-SDK field, blocked by hidden-API restrictions); `X-HTTP-Method-Override` (WebDAV servers do not honour it); a hand-written HTTP/1.1 client on sockets (TLS hostname checking, proxies, the cleartext policy, chunked bodies, and pooling would all be Reflux's to get right); Cronet (Google Play services or a large native library, and not on Fire OS); moving all of Android's HTTP to OkHttp (no requirement asks for it, and it would widen this change to Jellyfin, artwork, metadata, and downloads). Nothing already in the dependency set can send `PROPFIND`: Media3's HTTP data source is also `HttpURLConnection`.

Consequences: OkHttp 5.5.0 resolves to `okhttp-android` plus Okio 3.18.1, about 1.3 MB of artifacts before shrinking (R8 and its keep rules are M2, RELEASE.md). Third-party notices (M2, About) must list OkHttp and Okio. The desktop's WebDAV is unchanged apart from the shared href and document-type rules.

## 2026-10-19 — About, legal, and attribution

> Its bullet on Reflux's own license is settled by "Reflux is proprietary; its source is visible, not licensed" (2026-10-19).

Reflux had no page that said which build it is, who it credits, or what software it is made of. Decided:

- **About is reached from the media sources page**, as its last row ("About Reflux"), and belongs to the same group of pages: no library tab is lit, the media sources button leads out of it. Reflux has no settings page, and a player-first application does not grow one for this. About is one short page: the name and which build, the metadata provider's credit, what Reflux keeps and sends, and a row to the third-party software; each component's licenses are a page further in, read a paragraph at a time.
- **The build says which commit it is.** The shells' builds write `commit=` and `modified=` into the package (a resource on the desktop, an asset on Android) from Git, read lazily (a `ValueSource`) so an edit does not invalidate the configuration cache; without a Git checkout the version stands alone. The version itself is still only `RefluxBuild.VERSION`. Untracked files count as modified: a build cannot know they do not matter. The diagnostics logs start each run with the same label, and the HTTP user agents, which said `Reflux/0.1`, now carry the product version too (VERSIONING.md, rule 9).
- **Third-party notices are a checked-in list, checked by the build.** `legal/components.txt` names each component, its license, the texts shown for it (verbatim in `legal/licenses`, taken from the artifacts themselves where they carry them), and which build has it; the `ui` build generates the page's data from it, and `checkThirdPartyNotices` (part of `check`) fails when a shell's release runtime classpath has a module no line covers, or a line covers nothing that shell has. Rejected: a license-report Gradle plugin (a new build dependency whose data comes from POMs, which AndroidX's module metadata often leaves out, and which cannot see what is native: Skia and ICU inside Skiko, libmpv) and a hand-written list in code (nothing would notice it going stale).
- **A metadata provider's credit belongs to its adapter.** `MetadataProvider.attribution` gives the name, the notice its terms require word for word, its site, and its approved logo as vector data; the About page shows whichever provider is in use, and nothing when there is none. TMDB's is its "Primary short (blue)" logo, drawn from the published SVG's own path and gradient and held to that file by a test, smaller than Reflux's name, with "This product uses the TMDB API but is not endorsed or certified by TMDB." (developer.themoviedb.org FAQ, read 2026-10-19). Its site is named, not linked: televisions have no browser to open it in.
- **libmpv is listed as what it is today**: the copy on the user's computer, which Reflux loads and does not include, under the LGPL or the GPL depending on how it was built. The LGPL text and a source offer come with the libmpv build Reflux will ship (M2).
- **Privacy is stated as facts, not as a policy.** The page says what the code does (no account, nothing sent to Reflux's makers, metadata lookups to TMDB, the user's servers see what is played from them), checked against every host the production code names. The privacy policy and a support contact are documents the website will carry (history/milestones/LAUNCH.md, W3); no link is shown until they exist.
- **Diagnostics are not exposed yet.** The log removes credentials but keeps file paths and the titles of the user's media, and the library diagnostics are lists of titles. An export needs path redaction and a way to hand the text over on each platform (a television has no clipboard to speak of); it comes with the feedback path (RELEASE.md, beta entry).
- **Reflux's own license is not chosen** (README, RELEASE.md). The page shows it, first, as soon as a `LICENSE` file is in the repository; until then it shows none rather than a guess.
- **Coming back finds the control on every page.** `FocusEntry` remembered one control for the whole application, so Back two pages deep put focus at the top; it now remembers one per page.

## 2026-10-19 — Reflux is proprietary; its source is visible, not licensed

> **Superseded on 2026-11-19** by "Reflux is free and open source under GPL-3.0-or-later": Reflux is now GPL-3.0-or-later, and the libmpv consequence below no longer holds for Linux. Kept as the record of what applied until then.

Decided by the product owner. Reflux is not open-source software, and no license to its source code is granted:

- **All rights reserved.** Reflux's own code, documentation, and design belong to RSX Develops, the maker the website already names (history/milestones/LAUNCH.md). The repository's `LICENSE` is a plain ownership notice, `Copyright © 2026 RSX Develops. All rights reserved.`, with a few sentences saying what that means; it is not a license, and it is not a custom legal license drafted to look like one. No MIT, Apache, GPL, LGPL, BSD, or other open-source license applies to Reflux itself.
- **The source is public on purpose**, as a portfolio and for transparency. Seeing it gives no permission to redistribute it, use it commercially, publish modified versions, sublicense it, build it into another product, or distribute works derived from it.
- **Third-party software keeps its own licenses.** Every component Reflux is built with stays under the license its authors chose, listed with its full text on the About page (`legal/`, checked by `check`). Reflux's status restricts none of them, and the notice says so.
- **On the About page**, the copyright line stands with the build, and "Copyright and ownership" is a row of its own, before "Third-party software", leading to the notice. The two never share a row or a page, so neither is read as the other's terms. The page reads the notice from `LICENSE` at build time (the mechanism the About decision already had), so there is one text, not a second copy in code.
- **A consequence for libmpv:** a proprietary application can ship libmpv only as an LGPL build (mpv built without its GPL parts, and an FFmpeg without GPL components), loaded dynamically as today, with its texts and a source offer. A GPL build cannot be bundled. This narrows the M2 item that was already "LGPL build" (RELEASE.md).
- **Left for legal review, not drafted here** (RELEASE.md, "Legal review"): whether the store and desktop builds need end-user terms (an EULA) beyond the stores' own; whether "RSX Develops" is the right legal name for the holder; how the notice reads beside the hosting service's own terms for public repositories (GitHub's let its users view and fork them on GitHub); and an agreement for outside contributions, without which none can be accepted.

Alternatives rejected: an open-source license (the owner's decision is that Reflux is not open source); a source-available license written for the occasion (that is legal drafting; if one is wanted, it is written with legal advice); no notice at all (the default is the same in law, but a visitor to a public repository would have to guess).

## 2026-10-19 — Reflux is free at launch, supported by voluntary donations

Decided by the product owner. How Reflux pays for itself at launch:

- **Free, whole, and unlimited.** 1.0 has no price, no subscription, no Pro tier, and no feature gating, and nothing in the core media-player experience is limited to make a paid version look better.
- **Voluntary donations** are the way to support Reflux at first. Their place is a calm, unobtrusive "Support Reflux" section on the website (history/milestones/LAUNCH.md), not the application: this milestone adds no donation or payment system to the app. The donation destination does not exist yet; choosing a provider and setting it up is a launch-track task. No provider, address, or account is named before it exists.
- **Reflux Pro is a possibility for later, not a plan.** If it comes, it would draw on advanced capabilities after V1 (the V1.x and Future candidates in ROADMAP.md). Which ones, if any, is not decided now; that is decided explicitly when those capabilities are understood. V1 functionality is never removed or held back to make room for it.
- **Nothing is built for it now**: no in-app billing, subscriptions, entitlements, license keys, or payment code. Store listings declare no in-app purchases.

## 2026-10-20 — Controls are composed for each device, not one set resized

An audit of every screen at each form factor (offscreen at phone, tablet, desktop, and television sizes, then on the devices) found the player in particular carrying one bar onto every screen and hiding parts of it by width: a tablet got the desktop's bar, its volume slider, and a fullscreen button that did nothing (on Android fullscreen only turns the picture sideways, and a tablet on its side already shows nothing else); every device showed Previous, which on a film or a first episode only went back to the start; the ten-second seeks were the same circle as Refresh, with no number; a phone's bar held seven equal icons. Decided:

- **One policy decides the player's controls**, `PlayerControls.of` (pure, tested), from the form factor, the input in use, and what the platform says about itself, rather than `if` statements spread through the overlay:
  - The transport (play and pause, the seeks) is in the middle of the picture on a touch screen, phone or tablet; in the bar for a pointer or keyboard; nowhere on a television, whose remote does all of it.
  - Previous and Next are shown only when there is an episode that way. The timeline is the way to a film's start.
  - Volume is shown only where `Platform.systemVolume` is false (desktops), and not on a phone-sized window.
  - Fullscreen follows the new `Platform.fullscreenMode`: `WINDOW` (desktop) always; `LANDSCAPE` (Android phones and tablets) only while the screen is upright or fullscreen is on, so there is a way back; `NONE` (televisions) never.
  - A phone keeps Audio and Subtitles as buttons and puts the other lists behind one "More options" button; the lists' own tabs lead to all of them. Tablets and desktops have room for each. Episodes are a tab, never a button, everywhere.
- **The seeks say what they do**: ↺10 and ↻10, the number never mirrored.
- **A television has no on-screen Back in its navigation**; the remote's Back is the way back.
- **With a pointer, an icon says what it is** after the pointer rests on it, and in the player the key that does the same. The label is not in the accessibility tree (the control's own description is), and touch, remotes, and controllers never see it.
- Smaller fixes from the same audit: a landscape phone's navigation is a centred pill rather than a bar stretched across the screen (a modifier order made its maximum width do nothing); a notice no longer covers the phone's offline sheet (it is said at the top while the sheet is open); a television's details actions stand further apart, so a focused action's ring and growth do not crowd its neighbour.

Kept as they were, deliberately: the phone's own navigation along the bottom and the larger screens' bar along the top; the player's way back on touch screens even though Android has a system Back (the system bars are hidden while playing, and the gesture is not discoverable there); the television's named lists beneath the timeline, which say what Down opens.

Alternatives rejected: a per-platform player composable for each form factor (four copies of the same timeline, lists, and failure handling, drifting apart); deciding by screen width alone (a large tablet is wider than a small desktop window, and a tablet with a mouse attached is driven like a desktop: the input in use and the platform's own capabilities decide, width only says how much fits).

## 2026-10-31 — The accessibility baseline is shared rules, not descriptions on every screen

An audit of every screen and the player (VERIFICATION.md) found the labels largely in place and the structure not: everything beneath the player and the panels stayed in the accessibility tree, nothing that happened by itself was ever said, the player's controls left and could not be found again, and fixed heights cut large text.

- **What the system asks for is one value**, `Platform.accessibility` (screen reader, reduce motion, text scale), observed from the system and never a setting of Reflux's own. Android listens to `AccessibilityManager` and `ANIMATOR_DURATION_SCALE`; a desktop reads `SystemParametersInfo` and the registry on Windows and `gsettings` on Linux, at start and when the window comes back to the front. Text scale exists because only Android applies it for itself.
- **Isolation is decided once, in `RefluxApp`**: while the player or a panel is open, the page and the navigation are `inert`. That takes them out of the semantics tree and does not touch focus, on purpose: what had focus keeps it behind the video, which is how a remote comes back to where it was. Taking focus away too would have changed behavior verified on the Fire TV for no gain a screen reader sees.
- **Controls stay up for a screen reader.** A screen reader finds things by reading them; controls that fade away on a timer could never be found again, because what brings them back is a movement it does not make. They are pinned while one runs. The system's own "time to take action" also lengthens the timer for everyone else.
- **A television's player gets actions, not buttons.** There are still no buttons on a screen nobody points at, and the D-pad policy is untouched. Play, pause, and the seeks are custom actions on the timeline, and the names of the lists can be activated by a screen reader without being focus stops, because TalkBack takes the remote's keys for itself.
- **The desktop player stays key-driven.** Its overlay window never takes focus, deliberately (DECISIONS: keys must keep working over the native video surface), so its buttons cannot be Tab stops. Every button has a key instead, including a new `O` for the lists, since many keyboards have no Menu key; Tab is swallowed while playing.
- **Announcements come from a node that was already there.** Android's live regions speak when a known node changes and never when a new one appears, so `announces` sits on something always composed, and stands for what is drawn inside it, so it is met once. What arrives as a new part of the screen (a failure, Up Next) uses a pane title instead, with fixed words: a countdown would otherwise be read every second.
- **Reduced motion goes through the one gate that exists.** Nearly every animation already calls `MotionSpec.tween()`, so that is where it is applied: duration 0. It reads a small global, `MotionPolicy`, because transition specifications are not composable and cannot read a composition local; threading a value through some thirty call sites would have been more code and easy to miss. Android's "Remove animations" already zeroes Compose's animations; the setting is still read, for the spinner and the scrolls that do not go through `tween()`.
- **Only the navigation limits text size**, at 1.5×: its width is fixed by what has to fit in it, and past that Search would leave the phone's bar. Everything else takes any size and scrolls. The full names stay in the tree either way.

Alternatives rejected: a description on each call site (what the roadmap's line asked for, and what would have left every structural gap in place); a global "accessibility mode" setting (the system already knows, and AGENTS.md prefers a default to a setting); making the desktop overlay window focusable for Tab (it would take keys from the video surface, which is why it does not); `invisibleToUser` or a separate hidden announcer (a second stop for the same words, or none at all).

Known limits, for the record: Compose Desktop reaches screen readers through the Java Access Bridge on Windows, which Narrator does not use, and has no AT-SPI bridge on Linux; so the labels are there, but a desktop screen reader pass depends on the toolkit (M3). TalkBack restores its own focus when a panel closes, and Reflux cannot move it: in touch mode a control cannot take input focus. Scrolling that focus starts is not reduced on a desktop (the toolkit's own animation, short, and what the user asked for).

## 2026-11-01 — Playback may ask a server to convert the smallest necessary part

The 2026-10-08 Jellyfin decision used static streams alone, with no server-side conversion. A file whose audio a device cannot decode then plays with no sound and no word about it, and Reflux has no way to say what a server would do. Decided for M2P: Reflux negotiates with a server through what the server already has (Jellyfin's `PlaybackInfo` and device profile; no separate capability mechanism), and a server may remux, convert audio, or as a last resort transcode video, in that order. Reflux still has no transcoder of its own (ROADMAP.md).

- **Four axes, not one word.** Delivery, video, audio, and subtitles are separate, with reasons. Hardware decoding is never a condition of original delivery. Jellyfin's four terms stay in its adapter and do not apply to local, SMB, or WebDAV sources.
- **What happened is read from the server.** `TranscodingInfo` (`IsVideoDirect`, `IsAudioDirect`, reasons), never `SupportsDirectStream` or a `PlayMethod`, which is only what a client said (PLAYBACK.md, section 3).
- **Subtitles stay out of the server's stream.** Reflux declares External for what it can draw and never selects a subtitle in a server stream URL: asked otherwise, the live server planned a burn-in, and with it a video transcode, for an audio-only problem.
- **A failed negotiation is today's behavior:** the static stream. Copies for Smart Offline stay the file byte for byte.
- **A device is described by what it reports,** extending `DeviceCapabilities`. Nothing is keyed by brand, model, or Android version.
- **`media3-exoplayer-hls` is added when negotiation lands** (Apache-2.0): Media3 cannot open a server's HLS without it, it comes from the same project at the same version, and there is no smaller way to follow the server's stream.
- **No FFmpeg extension on Android for now.** (Superseded 2026-12-20, "Android ships FFmpeg audio decoders, after the device's own".) Server conversion covers server files; what remains is DTS and TrueHD on local or share files (4 of about 1,280 real tracks, and silent rather than unplayable). `org.jellyfin.media3:media3-ffmpeg-decoder` is GPL-3.0, which proprietary Reflux cannot ship. Reopened only with measurements and legal review.

- **Observing comes first, and is separate from choosing.** The truth layer (PLAYBACK.md, section 3a) reports and decides nothing. `PlaybackInfo` is asked after playback begins, with a short limit, so that seeing what a server would do can never cost a start.
- **Direct Play has to be shown.** The server keeps no record of it, so it needs the original requested, the server listing that playback, and no conversion listed; otherwise it is unknown.

Alternatives rejected: keeping static streams only (silent playback stays, and no explanation is possible); a Reflux transcoder or remuxer (a new engine, against the milestone's scope); inferring modes from a client-side table (the thing M2P exists to remove). Milestone numbering: this is M2P, ahead of M2 release engineering, so the many existing references to M2 stay correct.

## 2026-11-01 — What a client can do is supported, unsupported, or unknown

The capability model (PLAYBACK.md, section 6). Media facts, capabilities, evidence, and planning stay four separate things, and one set of pure questions (`Capabilities`) compares facts with a client, used by `PlaybackAssessor` and Best Version too.

- **Unknown is an answer** and defaults everywhere, so what was not read is never claimed either way. Alternative rejected: a boolean with a conservative default, which is what made an unread decoder look absent and a missing fact look fine.
- **`DeviceCapabilities` is extended, not replaced,** because 36 files build or read it and its fields are still true. Alternative rejected: a new top-level model beside it, which would have two answers to one question.
- **A declared level or frame rate does not refuse a version.** Media3 tries past them, so refusing would stop files that play. Whether the planner treats them as a reason to act is the planner's question.
- **Passthrough on Android is what Media3 says it will do,** not what an output lists, because that is what will happen. Its answer has not been checked against a receiver.
- **Not done is unsupported.** The desktop does not ask libmpv for passthrough or HDR, so neither is claimed however capable the hardware.
- **Stream facts are migrated, not backfilled.** A library's existing versions read unknown for profile, level, and sample rate until a file is next read or a server next scanned. Local files are not probed again for this: only changed files are.

## 2026-11-01 — The playback planner

`PlaybackPlanner` (PLAYBACK.md, section 7): a pure decision over facts, a client, and what a source declares, with a result nothing executes yet.

- **Named `PlannedPlayback`, not `PlaybackPlan`.** That name is the library's "what to start now", and is a different thing.
- **A source says what it can do through `SourceCapability`.** The unused `SERVER_TRANSCODE` gained five neighbours. Alternative rejected: a transcoder interface that every source implements, most of them with nothing.
- **Language outranks avoiding a conversion.** Automatically, a track in the viewer's language is converted before another language is played. A viewer's own choice is never replaced at all.
- **Burn-in needs a viewer's choice and known impossibility.** It costs a video transcode, so it is not spent on an automatic track or on something merely unknown. Alternative rejected: burning in forced subtitles automatically; to be revisited if a real case shows a viewer missing them.
- **Unknown is tried.** It never converts and never blocks; a failure resolves it.
- **Whether something can play has one implementation,** `PlaybackAssessor`, and the planner reads it. Best Version does not count a server's abilities until something can play the result.

## 2026-11-01 — A plan is executed, and compared with what happened

Execution of the planner (PLAYBACK.md, section 8).

- **Tracks are named by place, not by language or id.** Engines count a track before leaving any out, so a plan's track is the same on Media3 and libmpv. Alternative rejected: each engine choosing from the plan's language, which is track selection in the executor.
- **A viewer's track or none.** An engine without it plays no audio and says so.
- **Negotiation tells a server hard limits only.** Level and frame rate are left out, because a server told of them would transcode what the plan tries.
- **A plan for the original opens the original,** whatever the server's flags say, and the comparison reports any disagreement. The server does not get a vote on a decision already made; it gets a report.
- **A failure re-plans once.** Only `UNSUPPORTED` on the original and a silent original, and only where the source can convert, keeping the language. Alternative rejected: a retry ladder, which would be policy with nothing yet to justify it.
- **Best Version counts what a source can really do,** now that it can be played. A version only a server can make playable stays a compromise, so the ranking's order is unchanged and offline copies are not affected.
- **A server's extracted subtitle arrives late.** Seen live at 49 seconds; the picture does not wait for it.

## 2026-11-02 — What an engine cannot move in is not asked to, and a remux may carry it

Real files can be valid and still unseekable on one engine: Media3 does not follow a chained SeekHead, and takes a seek it cannot do to the beginning (PLAYBACK.md, section 15). Files of this shape cannot be told in advance, as no source reports it.

- **The engine says, and Reflux believes it.** `PlayerState.seekable` is Media3's own answer. Null is not an answer, so libmpv is unchanged.
- **A seek the engine refuses is not sent.** The film stays where it is.
- **A seek, or a saved place, that needs it may re-plan once to a remux,** with `originalFailed = CONTAINER`, on a source that remuxes. It is the existing one re-plan, logged, and in the plan's reasons. Only the container changes, and the viewer has to need it: a viewer who never seeks stays on Direct Play. Elsewhere the viewer is told.
- A saved place is acted on at once, inside the first minute, where the watch rules still keep it.

Alternatives rejected: a remux from the start for such files (they cannot be known, and it costs Direct Play for those who never seek); scanning files for this (a media problem for an engine's limit, and it needs the file's bytes); a patched extractor or a player-side index (forking Media3 for 3 of 992 files); leaving it as a known limit on Jellyfin (the saved place was lost, and the server could carry it).

## 2026-11-02 — Android reads a server's PGS file itself

A server delivers an extracted PGS track as a `.sup` file (`PG`-framed segments; 31.8 MB and 2,422 presentations on one real film). Media3 parses PGS only as Matroska carries it, and side-loads a subtitle by parsing all of it at once, which for PGS means every full-width bitmap together. So Android declared external PGS unsupported, and a PGS track chosen where the audio converts was burned in, transcoding the video.

`SupExtractor` reads the file one presentation at a time and hands each to Media3's own `PgsParser`, the decoder Matroska's PGS already uses. It is merged beside the media, and opens its connection on the first read, so a slow extraction does not hold the picture. Reflux owns only the framing. External PGS on Android is now supported, so the planner keeps the original video and converts only the audio.

Alternatives rejected: burn-in (a transcode for what the client can draw); Media3's side-loading (the whole file, gigabytes of bitmaps); converting bitmaps to text (lossy, and against PLAYBACK.md, section 7). VobSub files beside a stream stay unsupported: there is no reader, and burn-in remains for them.

## 2026-11-02 — The milestone rebaseline

Decided by the product owner. The milestones of 2026-10-17 had drifted: M2P was inserted before an M2 that meant release engineering, so two different "M2"s were current, and M1 ("Product completeness") had become a mix of finished work and open items no milestone owned. The authoritative list is now M0 Governance & Rebaseline, M1 Accessibility & Interaction Baseline, M2P Playback Compatibility & Direct Play (all complete), M3 Navigation & Source Libraries (next), M4 Visual System 2.0, M5 Library Depth & Reflux Magic, M6 Release Engineering / Security / Legal, M7 Compatibility / Performance / Release Proof, M8 Beta, M9 Release Candidate, M10 1.0 (ROADMAP.md).

- **Building the product comes before hardening it.** Release engineering, security, and legal (the old M2) become M6, after navigation, the source model, the visual system, and library depth are settled, so what is signed and submitted is what ships. Foundational security work continues whenever it is needed; it does not define the current milestone.
- **The old M3, "Real-world validation", becomes M7**, widened to the final production matrix: compatibility, performance, stability, release proof. M2P proved playback; M7 proves the product.
- **Beta and its iterations are one milestone, M8**; the release candidate is M9 and 1.0 is M10.
- **The old M1's open items were assigned**, so none is left without an owner: serious playback parity to M5; Android's plain-HTTP policy and Watch Next certification to M6; physical devices, Fire TV's remaining checks, and desktop media keys, scrollbars, and HDR output to M7; the casting gate to M8's entry. Its accessibility baseline is M1.
- **M3 keeps four source questions apart:** connection, availability, inclusion in the unified library, and browsing a source on its own. A viewer can exclude a source, or one of its libraries, from the unified library without disconnecting, signing out, forgetting credentials or metadata, touching files, stopping playback, changing watch state, or hiding it from Sources; one media model and one playback path remain.

Entries before this one, and VERIFICATION.md sections before it, use the numbering of their day: there "M2" means release engineering (now M6), "M3" real-world validation (now M7), "M4" and "M5" the beta (now M8), "M6" the release candidate (now M9), and "M7" 1.0 (now M10). They are left as written; ROADMAP.md, "Earlier numbering", maps them.

## 2026-11-02 — The website is release infrastructure

Decided by the product owner. The website was a parallel track (W0–W4) with no milestone responsible for it, which let it become a last-minute landing page before the beta. It is now part of the release roadmap, with no milestone of its own: its foundation (architecture, hosting, deployment, HTTPS, legal and privacy pages, support, release data, documentation structure) belongs to M6; its public product surface, tester hub, documentation, and release information to M7; and M8 does not begin until it meets ten stated conditions (ROADMAP.md). Before a beta, testers need a stable public place to learn what they are testing, get the right build, read its limits, and send feedback; Google Play's tests are joined through links search does not find, and its distribution requires a public privacy policy consistent with the app.

The domain stays reflux.rsxdevelops.dev; the hosting provider is decided in M6, with a static site preferred while nothing needs a backend. The site adds no tracking by default, routes to the stores rather than mirroring them, and downloads desktop builds only because desktop has no store. The W labels remain the names of its deliverables (history/milestones/LAUNCH.md), due at the milestones the roadmap gives them. Plex is in M3's source scope; the site never calls a source supported before the app supports it.

## 2026-11-02 — M2P's last decisions

- **No new Android decoder.** (Superseded 2026-12-20, "Android ships FFmpeg audio decoders, after the device's own".) The library has 2 DTS tracks and no TrueHD; both convert on a server, and the fixtures show TrueHD would too. Only local, SMB, and WebDAV files on devices without those decoders lose sound, and they say so. An FFmpeg extension would need an LGPL build per ABI and legal review (PLAYBACK.md, section 10) for that. Not justified; revisit on evidence.
- **Desktop passthrough stays unimplemented and unclaimed.** mpv can (`audio-spdif`), but whether an output accepts it cannot be read without trying, and no receiver was here to hear it. Desktop decodes every format locally, so nothing converts for want of it. Deferred to M7, where real receivers are in scope.
- **HDR is four separate questions.** Codec and decoder (verified: HEVC Main 10 at 4K and AV1 10-bit decode where listed); display (read on Android, not claimed on desktop); signalling (HDR10 and HLG read correctly from files on every platform); and HDR on a screen (not seen anywhere). The last stays unknown, not unsupported.
- **Dolby Vision stays unknown.** No legitimate sample is held, and FFmpeg cannot make one.
- **A declared decoder limit still refuses.** The Pad and the emulator played a 5 fps 4K AV1 clip past their decoders' declared 2048 width. That is not evidence of real-time 4K, so the plan's refusal stands (PLAYBACK.md, section 6).
- **Android's probe of a local file is not replaced.** Its platform extractor drops a TrueHD track and, on Fire OS 8, a VP9 profile. The engine reports the first at playback and the no-sound notice says it; the second leaves depth unknown, which degrades correctly. Reading local files with Media3's extractors instead is a wider change than a format the library does not have. Revisit with evidence.
- **M2P is complete** with these waived or unknown: Linux on physical hardware, HDR and DV on a screen, passthrough heard, the Phone 2a on fixtures. M7 owns physical validation.

## 2026-11-02 — Navigation and source libraries

M3's model, specified in NAVIGATION.md and built on the existing navigator, library, and playback path; no new navigation framework, no second media store, no source-specific playback.

- **Six global destinations, each a section of one back stack.** Home, Movies, Shows, Search, Downloads (where the platform keeps copies), and Sources. Downloads and Sources were pages toggled from buttons; they are now destinations like the rest, so "where am I" always has an answer, and Back from any destination is Home. Choosing the destination already shown returns to its top. A television's Back on a destination goes to the navigation first, which is the platform's convention and means Back never leaves Reflux from the middle of a row.
- **Where the navigation sits follows the window, not the device class** (`AdaptiveLayout.navigation`): a bottom bar of icons on a phone held upright (Downloads and Sources in its top corner, so the bar keeps four stops a thumb reaches), a compact rail on a phone on its side, a rail with names on a tablet, a sidebar on a desktop, and on a television a rail of icons that shows names while it has focus. Pages start beside a rail rather than under it; on a television that makes grids five titles across instead of six. The information architecture is the same everywhere.
- **Inclusion is a library fact, not an adapter's.** Before M3 a server's libraries could be "left out", which meant the adapter did not read them: nothing left out could be browsed. Now every library is read and indexed, each version carries the library it is in (`version.section`, from `CatalogEntry.section`), and whether it takes part in the unified library is computed by the library (`version.included`) from the source's switch and the libraries' switches. Libraries left out before are migrated at start into excluded libraries and read again (`SourceConnections.migrateExcludedSections`). Alternatives rejected: browsing a source live from its adapter (a second, network-bound path with no offline state, no identity, no Best Version) and keeping "do not read" beside "do not aggregate" (two switches that could contradict each other).
- **One query path, two scopes** (`LibraryScope`). The unified scope is what is included; a source scope is one source, or one library of it, whatever its inclusion. Details, playback, next episodes, and downloads opened from a source's page stay in that scope, so a work on an excluded source plays from its source page and its copy is the one played. The same work on two sources stays one work: the unified scope has every included copy and Best Version chooses; each source's page has its own copy.
- **Switch semantics.** Source off excludes all its libraries and keeps each library's own switch, so on again restores exactly what was chosen. Every library may be off with the source on; the source then says "No libraries in your library". A library found later is included; a library that disappears leaves with its works, and its choice is remembered should it return. Removing a source forgets its inclusion with it: adding it again starts included. Changing inclusion is not a scan and changes nothing else: connection, credentials, cached metadata, artwork, watch state, files, and copies are untouched.
- **A copy kept on the device follows the version it was copied from** (`version.library_source_id`): a copy of an excluded library's film is not in the unified library either, and its page opens in its origin's scope from Downloads. A copy whose source was removed is included.
- **Connection, availability, inclusion, and browsing are separate fields that never write each other.** A server that answers but refuses Reflux's token is `sign_in_required` (an adapter throws `SourceSignInRequiredException`), with availability unavailable, since nothing can be read from it, and its inclusion untouched. A source that is away stays included.
- **Plex is a catalog adapter like Jellyfin** (`sources:plex`; validated against a real Plex Media Server 1.43.5 in Docker, VERIFICATION.md): libraries as sections, films and episodes read per library with their parts and streams, files played and kept directly, watch state reconciled both ways. Three ways in: a plex.tv account (the token is kept, never the password; a shared server's own token is used where plex.tv lists one), a token, or nothing on a server that trusts its network. Not in M3: server-side conversion (Plex's transcoder is a different protocol from Jellyfin's `PlaybackInfo`; the planner states what cannot play), plex.tv discovery and PIN sign-in, and revoking the device's plex.tv token on removal (the token is forgotten on the device; recorded for M6's security review).
- **Left goes to the rail, and Right comes back.** With the navigation down the side, the toolkit's spatial search could send Left to a control only partly to the left (found on the Fire TV: from a source's switch to Add media above it). A Left that does not land strictly to the left of where focus was goes to the rail's current destination; Right from the rail returns to the control focus left from, whether it got there by Left or by a television's Back (each `Pressable` registers itself when focused, as it already did for OK). Chosen over per-page focus overrides, which every new page would have to remember.
- **Destination shortcuts are semantic.** Ctrl or Command with 1 to 6 (`Key.SHORTCUT_n` from the shell) and a controller's bumpers (`NEXT_SECTION`, `PREVIOUS_SECTION`) map to destination actions; the player is left before any of them applies.

## 2026-11-07 — Visual System 2.0

M4's visual system, specified in DESIGN.md, "Visual System 2.0 (M4)". The principle: let the media be colorful, let the interface be calm, let depth come from layers, not decoration. Partly supersedes "Visual reset" (2026-10-14) on the artwork wash, and "Glass without blur is solid" (2026-10-18) is now one case of the BASIC tier.

- **Semantic roles, not values.** `design` gains `ColorRoles` (with state, disabled, success, warning, and scrim roles beside the existing ones), `StateLayers`, `TypeScale`, `Spacing`, `Radius`, `Elevation`, and a motion vocabulary; `ui` reads them through `RefluxColors`, `States`, `Shapes`, and `Typography`. The old token names were renamed to their roles throughout (`textSecondary` to `contentSecondary`, `hairline` to `divider`, `focusRing` to `focused`), every hand-written white alpha in a component became a state layer, and every corner radius one of four. Chosen over leaving values in components because it is what makes high contrast, and any later appearance, a change in one place.
- **Three material tiers, internal.** BASIC (opaque, no blur), ENHANCED (frosted), PREMIUM (frosted, with its strength measured against the artwork actually beneath it). Chosen by `MaterialTiers.select` from what the device can blur and what the viewer's system asks for; a television is held to ENHANCED and a low-memory device too. Not a setting, and not a second identity: roles, hierarchy, and semantics do not change between tiers. Alternative rejected: one material everywhere, which either costs legibility or performance on Fire OS (no blur) or gives up depth on capable devices.
- **Legibility bounds every tier.** The tint of any material is raised until secondary text holds 4.5:1 over what is behind it (the worst case, bright artwork, wherever nothing better is known); BASIC is opaque. Tested over white, grey, black, and saturated backdrops.
- **Hero artwork under the navigation, where the material can carry it.** On ENHANCED and PREMIUM with the navigation down the side, Home's hero and a work's header run under the rail or sidebar, which becomes a foreground layer; the page's content starts after the navigation (`ChromeInsets.contentStart`), and only those two pages bleed. On BASIC they stay beside it. This reverses M3's bounded hero where it improves continuity, and keeps it where an opaque rail would cut the artwork.
- **Media Atmosphere is off by default.** Since 2026-10-14 the artwork's hue washed the page around Home's hero and a work's header always. It is now Media Atmosphere: a switch on the Sources page, off unless the viewer turns it on, kept in the library database (`setting`, migration 5). Off, artwork is the only color and its scrims end in the plain page, which is the canonical look. On, the wash is as before, still never on controls, navigation, or focus. Chosen as a switch rather than a removal because the wash was liked and is restrained; chosen off by default because the neutral page is the identity, and "excellent out of the box" must not depend on a choice.
- **Where the viewer is, by shape and light.** A selected destination is a lit pill and, in rails and the sidebar, a leading bar; the phone's bar uses pills. Focus stays a ring. Nothing about selection or focus rests on color or brightness alone.
- **A television's rail is quiet when closed.** Its icons over a shade, then FLOATING material over the page while it has focus and shows its names, in 180 ms. The material exists only while the rail is open, so remote navigation never pays for a blur it does not show.
- **Edge to edge on Android.** The shell no longer pads the application for the system bars; it hands their sizes to the experience layer (`SystemBars`), which draws under them, protects the status bar's icons with a soft shade, and keeps every control clear of them. The keyboard is still made room for by the shell. The player keeps its own safe area.
- **High contrast and reduced transparency are read from the system** (Android's high-contrast text and contrast level, Windows' contrast themes and transparency effects, GNOME's high contrast) and give BASIC material; high contrast also gives `ColorRoles.RefluxHighContrast` and a 3 dp focus ring.
- **Pressed is a dim, not a shrink.** A press scale made the list that keeps focus in view scroll out from under the press in the UI tests (the focused bounds changed mid-gesture), so a pressed control dims briefly instead and never changes size.
- **Motion is a small vocabulary with a television profile.** Rail expansion, material change, artwork reveal, sheets; on a television pages fade in place without travelling. Reduced motion makes every one of them immediate.
- **Artwork is read once.** Its hue and brightness come from one sparse sample per decoded image, cached by identity (`ArtworkSamples`), and none is read for the page tone while Media Atmosphere is off.

Not changed: layouts and navigation structure (M3), the controller morph, every playback, source, and library behavior.

## 2026-11-07 — One visual identity; themes are V2

**User-selectable themes are deferred until after 1.0, as a potential V2 feature.** M4 ships exactly one canonical Reflux visual identity, dark and neutral-first. There is no theme setting, no light or AMOLED theme, no custom colors or accent choice, no per-source, seasonal, or user-made theme, and no theme persistence or preview.

The visual system is still built so that themes could be added later without rewriting components: every component draws with semantic roles (`ColorRoles`, `StateLayers`, `TypeScale`, `Radius`, `Elevation`, `MaterialRole`), and an appearance is one instance of `ColorRoles`. High contrast already uses that seam (`ColorRoles.RefluxHighContrast`), which is an accessibility answer to a system setting, not a theme. Nothing in M4 depends on a theme layer existing.

Media Atmosphere is not a theme: it lets artwork tint the page around it and changes nothing else.

## 2026-11-07 — Library depth: sources describe, providers fill, Reflux decides

M5's metadata architecture (METADATA.md, "Library depth (M5)").

- **Sources provide media truth; providers provide descriptive truth; Reflux owns canonical identity, provenance, the cache, and presentation.** Nothing in it reaches playback: streams, files, availability, Best Version, and the planner read the source as before.
- **A source's own description is a witness of its own**, kept per source (`source_metadata`) and replaced whole by each scan of that source, never merged into the provider's or another source's. The alternative, writing whichever was read last into one record, makes the description depend on scan order and lets a server's wrong match overwrite a correction. A description is kept beside its version (`catalog_description`), not in the version's row, which every library read scans.
- **Precedence is per field and resolved when read** (`core` `MetadataResolver`): names follow identity (the user's chosen entry, a provider, a source); everything descriptive follows the source first, a provider filling the gaps; an entry the user chose outranks every source. Sources are weighed oldest first. One universal order was rejected: a provider's name is the steadier name across sources and languages, while a server's description is the user's own curation.
- **Artwork** follows the same authorities (`ArtworkPrecedence`); parent and generated fallbacks stay where pictures are drawn. There is no artwork picker yet; the user tier is reserved for it.
- **Evidence is recorded** for every provider match, and a refresh never searches: a known identity cannot be replaced by a guess. A provider ID a server reports replaces only a weaker (title) match.
- **Identify drops the IDs it corrects**: an override no longer carries the provider IDs the file name or server claimed, which had let a corrected work unify back with the one it was mistaken for.
- **Requests go through a gate** (`ProviderGate`: coalescing, memory, spacing, backing off), stale data is re-read a few works at a time after 90 days, and nothing is fetched on a page opening.
- **Online lookups are the viewer's to turn off** ("Online metadata & artwork", under Sources, on by default). It is a privacy choice (lookups send titles to a third party), not a tuning knob, so it is the one metadata setting; none is added for languages, sizes, or precedence.
- **Jellyfin's cast is not read.** Asking a server for people costs about 20 ms an item: a real library's scan went from 3 s to 25 s. Cast comes from the provider; reading a server's cast for one work when its page opens is possible later. Plex lists its cast in the request Reflux already makes, so Plex's is kept.
- **Pictures are asked for at the size Reflux shows them** where the source can scale (Jellyfin: 780 px wide, a backdrop 1,920). Plex's images are fetched as the server keeps them; its transcoder could scale them, unverified against a real server and so not used.
- **Collections stay where strong identity supports them:** Home's provider franchises (two or more films sharing a provider collection), as before. No new smart collections, recommendations, or person pages.
- **TMDB stays the one provider, isolated behind `MetadataProvider`, and is not approved for production by this decision:** its licence is non-commercial, whether a donation-supported free application counts is unresolved, its six-month cache limit and attribution wording need the legal review (RELEASE.md).

## 2026-11-08 — TMDB in public releases: disabled

**Superseded the same day by "TMDB: working non-commercial classification", below.** M6's gate on TMDB (M5 left it open). Outcome: **DISABLED**. The integration stays in the codebase and in development builds; public release builds carry no TMDB credential, make no lookups, and show no TMDB attribution or "Online metadata & artwork" switch.

- TMDB's API terms (last updated 2023-10-20, read 2026-11-07) license non-commercial use only; commercial use needs a separate written agreement, and TMDB alone decides what is commercial. Reflux is free and supported by voluntary donations; the terms do not mention donations, and "Reflux is free" does not settle it.
- The terms also limit keeping TMDB data to six months, and their attribution wording differs from the FAQ's.
- Reflux's library works fully without a provider: servers describe their own works (M5), file names identify local media, and every M5 surface degrades to that. So release does not wait on TMDB.
- Re-enabling it is a decision recorded here, after TMDB confirms in writing that Reflux's use is permitted (or a commercial agreement is made) and the legal review accepts the caching and attribution terms. It is then one build input (the credential in release builds) and a privacy-policy change.

## 2026-11-08 — Windows builds are unsigned for now

Reflux for Windows is distributed **unsigned**; obtaining a commercial code-signing certificate does not block a release. In its place: a stable artifact name, the source commit, SHA-256 on the release and the download page, GitHub's signed build provenance, HTTPS delivery from GitHub releases only, and a factual notice that Windows may warn and how to check the checksum. Users are never told to turn off SmartScreen or Smart App Control; where Smart App Control is on, the build will not run, and the page says so. Signing is revisited before or around 1.0, when distribution scale justifies it. Linux, which has no comparable publisher-signing model, gets the same checksums and provenance.

## 2026-11-08 — Android signing: one upload key, store-held signing keys

Google Play uses Play App Signing (Google holds the app-signing key; Reflux holds an upload key). The Amazon Appstore re-signs every upload with a key Amazon generates for the developer account. Both stores receive uploads signed with the **same upload key**, made and kept by the owner (offline backup plus GitHub encrypted secrets for the release workflow), so there is one identity to guard. The final signatures differ by store, which is harmless: a device updates from the store that installed the app. Internal dry runs use a separate throwaway key that never signs anything distributed. Details and the rotation procedure: RELEASE.md, "Signing".

## 2026-11-08 — Desktop: archives with a pinned runtime, not installers yet

Windows ships as a zip and Linux as a tar.gz, each with Eclipse Temurin 21 from the Gradle toolchain and, on Windows, a pinned LGPL libmpv. Archives need no elevation, leave nothing behind but the data folder, and make an unsigned build no worse than it is. The desktop app is not minified (JNA binds interfaces by reflection). Installers (MSI, deb/rpm, Flatpak) are later work, decided when there is a reason for them.

## 2026-11-08 — Reflux builds its own Windows libmpv before public distribution

The pinned third-party LGPL build is verified LGPL and fine for internal builds, but its complete corresponding source cannot be reconstructed after the fact (its dependencies are nightly checkouts). Before any public Windows download (M7), Reflux's release workflow builds libmpv from mpv-winbuild-cmake with the LGPL patch and publishes the sources it built from beside each release. The architecture (libmpv loaded at run time, replaceable) does not change.

## 2026-11-08 — The website: React and Vite, static, on Vercel

Decides what ROADMAP.md left to M6. The site is React 19 built by Vite to static files, hosted on Vercel, where RSX Develops already runs its sites, at reflux.rsxdevelops.dev (DNS at Cloudflare: a CNAME to Vercel). Previews per branch behind Vercel authentication; production from `main`. GitHub Pages was viable but would split RSX Develops' hosting across two providers for no gain. All release and version data comes from the repository at build time (WEBSITE.md); binaries live in GitHub releases and the stores, never on the site.

## 2026-11-08 — Plain HTTP stays allowed on Android

Home media servers are usually `http://` on a local network, and which servers to use is the user's choice; refusing cleartext would break the main use. User-added certificate authorities stay untrusted (the platform default), so a self-signed home server over HTTPS must be trusted by the system, not by Reflux. Revisited if a server type gains a reliable HTTPS default.

## 2026-11-08 — Terms: the ownership notice until the legal review

Reflux's terms for M6 and the beta are its ownership notice (`LICENSE`) and the stores' own terms; no EULA is drafted without legal review, which decides whether one is needed before 1.0 (RELEASE.md, "Legal review"). The website's Terms page shows the notice as it is, and says the question is open.

## 2026-11-08 — M7's scope

M7 is "Compatibility, Release Proof, Brand + Website, and Beta/Test Readiness": the work that makes the beta possible, in the order ROADMAP.md, M7, gives it. It adds no feature beyond the diagnostics export M6 deferred, and does not start M8 or any public test. The items the roadmap of 2026-11-02 had placed in M7 but that are features (the playback-parity items) or need hardware and testers the project does not hold (a physical Google TV, the Fire TV television, physical controllers, clean-machine installs, real-network failure, broader compatibility) move to M8 and M9, where the V1 acceptance criteria still require them before 1.0 (ROADMAP.md, M7, "Moved out of M7"). Nothing was dropped.

## 2026-11-08 — The permanent Android identity

Reflux's Android application ID is **`dev.rsxdevelops.reflux`**, for Google Play, the Amazon Appstore, and developer verification; `dev.reflux` was the development identity and is never registered or listed. *(Amended 2026-11-15: the development identity is now the debug build type's suffix, `dev.rsxdevelops.reflux.debug`; see the 2026-11-15 entry.)* The ID is declared once (`reflux.android.applicationId` in `gradle.properties`), read by the Android build and written into the release identity (`androidPackage` in `release-info.json` and the manifest), which the release tool checks the APK against.

- **Application identity is not source namespace.** The Kotlin packages (`dev.reflux.*`) and the Android `namespace` (`dev.reflux.android`, which names the generated `R` class) are unchanged: they are not visible to stores or devices, and renaming them would churn every file for nothing.
- **Not product branding or the domain.** The product is "Reflux"; the site is reflux.rsxdevelops.dev; Windows' Credential Manager entries (`Reflux/...`) and the data folders (`%LOCALAPPDATA%\Reflux`, `~/.local/share/reflux`) are named after the product and do not change.
- **What follows from the ID:** the artwork provider's authority (`${applicationId}.artwork`), the instrumentation package (`dev.rsxdevelops.reflux.test`), the app's private storage and Android keystore entries, and which installed app an update replaces.
- **No migration.** No build was ever given to anyone outside the project, so nobody has data under `dev.reflux` to carry over. On the developer's devices the new identity installs beside the old one as a separate app; the old one is removed by hand when no longer wanted.
- Decided now, before any store listing or developer-verification registration exists, because a published application ID can never change.

## 2026-11-08 — The support report (diagnostics export)

The beta's feedback path needs something a tester can attach (M6 deferred it). It is a **support report**: plain text, made only when the person asks (About → "Save a support report"), never sent by Reflux, with no telemetry or upload of any kind.

- **What it says:** the build (`version (commit)`), platform facts (OS and version, device model, form factor, architecture, engine), what the device was found able to play, each source's kind, state, inclusion, and number of works, how the most recent playback went (`PlaybackReport`'s lines, kept in memory only), and the end of the diagnostics log.
- **What it never says:** credentials, tokens, cookies, server addresses (URLs, host names with ports, IPv4 and IPv6), file paths (Windows, UNC, Unix, Android storage, `content://`), e-mail addresses, long token-like strings, and the library's own titles, source names, and source configuration, which the caller passes as words to remove. `SupportRedaction` removes them by shape and by name on every line, including lines the caller already believes clean; `SupportReportTest` and `SupportReportUiTest` check it with each kind of secret.
- **Where it goes, per platform:** desktop, the Downloads folder (or the home folder); phones and tablets, the system share sheet as text, so the person chooses where; televisions, which have nowhere to share to, the device's own `Download/Reflux` folder (Android 10 and later, through MediaStore, no permission), where a file manager or a connected computer can read it; on Android 8 and 9 televisions, Reflux's app folder (`Android/data/<package>/files`). Fire OS 8 closes `Android/data` even to adb, which the first Fire TV run showed. "Help and feedback" opens the website's support page, or shows its address where there is no browser.
- Pure and in the Media Core (`dev.reflux.core.diagnostics`); the shells only supply facts, the log, and the outlet (`Platform.platformFacts`, `recentProblems`, `supportReports`, `openLink`).

## 2026-11-08 — How Reflux builds its Windows libmpv

Carries out "Reflux builds its own Windows libmpv before public distribution" (above). Alternatives weighed: mpv-winbuild-cmake (what the M6 build used) builds its own GCC or LLVM toolchain and follows nightly heads of some forty packages, which is hours per build and needs every package re-pinned by hand to be reproducible; MSYS2's packages are built with GPL parts. Chosen: **a small build of Reflux's own** (`tools/libmpv`): the distribution's MinGW-w64 GCC in an Ubuntu image pinned by digest, the release archives of exactly the libraries mpv needs for what Reflux uses, each by SHA-256, and one script.

- **What is in it:** mpv (libmpv only), FFmpeg (LGPL; dav1d and zlib as its only external libraries; Schannel for HTTPS, D3D11VA and DXVA2 for hardware decoding), libplacebo (OpenGL and Direct3D 11, shaders compiled by shaderc), libass with FreeType, FriBidi, and HarfBuzz (DirectWrite for system fonts), and shaderc and SPIRV-Cross for mpv's Direct3D 11 output. Left out, because Reflux does not use them: Lua and JavaScript scripting, libcurl (FFmpeg's own HTTP serves Jellyfin and WebDAV streams), Vulkan, discs (Blu-ray, DVD), uchardet, Little CMS, zimg, and mpv's Windows media-controls integration.
- **Reproducible:** two independent builds gave identical bytes, so the DLL and source bundle are pinned by digest and anything else is refused (packaging, `release.py verify`, the `Windows libmpv` workflow).
- **Source distribution:** the bundle of every archive and the scripts goes beside each Windows release, which is what the LGPL asks of an object-code distribution; a written three-year offer is in the package as well.
- **Validated** with the real-engine tests (53, including the format fixtures and the hardware-decode probe) and the packaged app on Windows (VERIFICATION.md, M7).
- Updating any part is a release decision (tools/libmpv/README.md).

## 2026-11-08 — CI and release automation

- **CI** (`.github/workflows/ci.yml`), on every push and pull request from a clean checkout: the full `check` on Linux (with libmpv, so engine tests must run) and Windows; the real-window tests on Linux; Android unit tests, lint, the platform-API check, a minified release APK and bundle, and a check that the release is the permanent package and not debuggable; the website's audit, build, production checks, and links; the release tool's verification self-test; actionlint; and gitleaks over all history. Each job is one concern, so a failure says what failed.
- **Actions are pinned by commit SHA**, with the release beside each, so a moved tag cannot change what runs. Updating one is a deliberate change.
- **Rehearsal** (`release.yml`, on every push; added at M7's closure, 2026-11-09): the hand-run release could not produce an attestation without a tag, and a workflow is dispatchable only from the default branch, so every pushed commit is built as a release would be, signed by a throwaway key made in the runner, attested, and its attestations verified against the commit. Nothing is tagged, released, or uploaded; libmpv is reused from a cache keyed by its recipe and still checked against its pins.
- **Release** (`release.yml`, by hand on a tag): libmpv from source (and compared with the pin), Linux, then Android and Windows signed and checksummed with GitHub's signed provenance for every artifact, a **draft** release, and a separate job on another OS that downloads the draft and checks every checksum, every attestation (`gh attestation verify --signer-workflow`), and the manifest, as a person downloading it would.
- No Android emulator runs in CI: instrumented tests run on the project's physical devices and are recorded in VERIFICATION.md. No cloud service beyond GitHub is added.

## 2026-11-08 — The Reflux mark

Reflux had no identity of its own: its icon was a play triangle on a graphite tile, which says "a video app" and nothing about Reflux. M7 explored the mark deliberately, rendering every concept at 192, 96, 48, 32, and 16 px on the app tile, on white, and alone (design/brand/exploration):

| Concept | Idea | Verdict |
| --- | --- | --- |
| Return | A ribbon that flows out and comes back inside itself | Strong silhouette, but reads as a mirrored "G" or a script letter |
| Confluence | Three sources merging into one stream | Reads as fast-forward or a fork: a media symbol after all |
| Eddy | Two counter-rotating arcs | Reads as "@" or a person avatar at small sizes |
| Counterflow | Two layers flowing past each other | Reads as an eye |
| Interlock | Two hooks joined | Strong, but too close to an existing well-known mark |
| Loop R | An R whose leg flows back into its bowl | Only a letter |
| **The Loop** (chosen) | One line that flows in, turns back over itself, and flows on, higher | Says the name (*re-flux*: a flow that returns and continues), keeps its silhouette at 16 px, has no media symbol in it, and has depth from one layer passing over another, which is how Reflux's interface makes depth |

Chosen in its mono form (a two-tone version weakened the small sizes), with the wordmark "reflux" in Manrope (OFL-1.1), lowercase, beside it in the lockup. Everything is generated from one geometry (`tools/brand/`), and the guidelines are design/brand/README.md. It replaces the play-triangle icon on Android, Android TV, Fire TV, Windows, Linux, the desktop window, and the website. It is a visual identity, so the owner may still replace it; a replacement is a change to the geometry script, after which every asset is regenerated.

## 2026-11-08 — TMDB: working non-commercial classification

**Superseded on 2026-11-15 by "Trakt is the metadata provider" (below): TMDB is no longer used.** Kept as the record of what was decided then.

The owner's decision for M7, superseding "TMDB in public releases: disabled" (above): **Working classification: non-commercial under TMDB's published definition; formal clarification request pending.** This is Reflux's own reading of TMDB's terms, not TMDB's approval, and it is not described as one anywhere.

- **Why non-commercial is the working reading:** Reflux is free, with no subscription, Pro tier, paid feature, advertising, or feature gating; its purpose is the media player itself; optional voluntary support links for RSX Develops sit on the website, and nothing in the app is held back from anyone. Donations are not taken to make Reflux commercial, nor to make it non-commercial: TMDB alone decides that, and its answer to the clarification request (sent by the owner) governs.
- **What changes:** release builds carry the TMDB application credential when the build environment supplies it (`REFLUX_TMDB_TOKEN`, a GitHub secret the owner adds; RELEASE.md), so public builds identify titles online and fetch artwork, with the "Online metadata & artwork" switch under Sources to turn it off. Without the secret a build behaves as before. Nothing else is inferred from the terms: attribution, the six-month limit on kept data (metadata older than that is read again, `refreshStaleMetadata`), and no use beyond identifying and describing the user's own media.
- **Attribution, as TMDB's terms and FAQ ask:** in the app, About Reflux shows TMDB's approved logo, smaller than Reflux's own name, and the notice "This product uses the TMDB API but is not endorsed or certified by TMDB." whenever the provider is in the build; on the website, the same logo and notice on the third-party and credits page, and the privacy page says what TMDB receives.
- **When TMDB answers:** if it confirms non-commercial use, this entry records the confirmation and nothing else changes. If it says a commercial licence is needed, this entry says so at once, the credential is withdrawn from release builds until a licence exists, and the privacy page, the changelog, and the store disclosures are corrected. Silence is not an answer; M8 carries the gate as open (ROADMAP.md, M8 entry checklist).

## 2026-11-09 — The Reflux motion language

The owner kept the Reflux Loop and asked for motion to give it its meaning, for the website to feel alive without becoming loud, for the mark to be the signature of launch and loading, and for RSX Develops to be credited as the maker. Decided (the vocabulary itself is DESIGN.md, "Motion language"):

- **One vocabulary, platform-native implementations.** Brand, loading, reveal, depth, media, feedback, navigation, with shared timings. No animation framework is added on the web (CSS, IntersectionObserver, and React Router's `viewTransition`, which uses the browser's View Transition API where it exists) or in the app (Compose's own animation APIs; drawing reads animated values in the draw phase).
- **The mark's centreline is part of the brand geometry** (`design/brand/reflux-mark-stroke.svg`, generated with the outline), so every surface traces the same line: the `design` module's `BrandMark` for Compose, the splash's animated vector, the website's SVG.
- **Android launch:** the platform SplashScreen (`androidx.core:core-splashscreen` 1.2.0, Apache-2.0, covered by the AndroidX line of the notices): on Android 12 and later the mark draws itself within the system's own launch screen; before 12 (every Fire OS device) it is the still mark. The system decides how long it shows; nothing holds startup for the animation.
- **Loading:** the loader is for genuine waits only (the player loading or buffering, a library being built), after 400 ms; it replaces the player's spinner and is not used for short operations.
- **Website signature moments:** the hero's product render coming into focus, and three copies of a film converging into one Reflux page. Everything else is a small reveal or feedback.
- **Reduced motion everywhere:** the finished state at once; nothing is hidden waiting for an animation, and pages without script show everything.
- **RSX Develops** appears as the maker beneath Reflux, with its own existing wordmark (design/brand/README.md, "RSX Develops, the publisher").

## 2026-11-11 — The milestone rebaseline after M7: profiles first

Real use after M7 found requirements the old M8 (Beta), M9 (Release Candidate), and M10 (1.0) could not absorb: a privacy and correctness defect in account boundaries (signing out of one Jellyfin user and into another left the first user's history visible, and resuming it reported progress to the second user's server account), a navigation shell below the visual bar, a player that weighs on the picture, and the need for real installers and first-party Linux packages. The full research, critique, and two reviews are in `docs/history/milestones/M8-M13-REBASELINE.md` (revision 3), approved by the owner.

- **The milestones are now:** M8 Viewer Identity & Profiles, Navigation Structure, Website SEO/Responsive Work, and Release Preparation Foundations; M9 Navigation & Surface System 2.0, M10 Player & Playback Experience 2.0, M11 Distribution & Release Surfaces, M12 Qualification Campaign & Beta, M13 Release Candidate & 1.0. ROADMAP.md maps the old numbers.
- **Profiles come first** because they are the root of the dependency graph: the navigation's utility area, the player's session ownership, the launcher row, and any later transfer or sync all depend on who the viewer is, and the profile migration is the largest schema change since M3, so it runs longest on real devices before qualification.
- **M8 owns the final navigation structure** (primary destinations, a utility area, a Settings surface, the profile entry in its final place); M9 refines how it looks, never where things are. The desktop mini-player feasibility trial opens M9 on a throwaway branch, before the dock is designed.
- **Qualification is one campaign (M12)** on a frozen candidate, after M11 builds what is qualified. Feature milestones validate what they change; GitHub CI is the broad regression.
- **Owner decisions:** website titles are `Reflux | Your media, played well` (home) and `Page | Reflux` (sub-pages), with a build check against em dashes in titles; Plex Home managed-user selection is not in M8 or 1.0; the Google Play and Amazon app entries are created before M9 as parallel release preparation.
- **M8's identity requirements, fixed by the owner:** every Jellyfin and Plex account has its own device identity, derived per account, never the installation's shared one; every viewer-state table carries a profile ID, held by a structural test; a playback belongs to the profile that started it, whatever profile is active when it reports; the launcher's Continue Watching carries its profile and opens in it without a picker, and a profile with a PIN publishes nothing there; every direct read of works and versions is covered by one broad cross-profile isolation test rather than screen-by-screen checks; and two-account live tests against real Jellyfin and Plex servers record what the servers actually do, under the old shared identity and the new one, with nothing assumed. The real Plex run is owner-pending until two plex.tv accounts or tokens are provided, and is said so in VERIFICATION.md rather than claimed.
- **Removed from 1.0, and not to be reintroduced without a new decision:** a special Guest profile type (a profile with no accounts is the unauthenticated viewer; a guest wiped on leaving is V1.x), Plex Home managed-user selection, a collapsible desktop sidebar, and minimizing the phone's navigation bar on scroll unless M9's accessibility review supports it. Linux packaging may be pulled forward into an earlier milestone when that milestone waits on external timing, without changing its scope.
- **Reflux 2.0**, not 1.0: device-to-device profile transfer, multi-device synchronization, handoff. No Reflux backend or cloud account is introduced for any of it.

## 2026-11-11 — Casting: the V1 feasibility gate closes as V1.x

The 2026-10-17 decision made casting a time-boxed V1 feasibility gate, "V1.1 if it fails", decided at the start of the old M8. The 2026-11-11 rebaseline spends the time before the beta on profiles, the navigation and player redesigns, and distribution, so no time-box for casting fits before M12's feature-complete candidate. Per the gate's own rule, casting moves to V1.x (ROADMAP.md, V1.x), and a handoff between Reflux devices is a Reflux 2.0 pillar. This follows the approved plan's recommendation (history/milestones/M8-M13-REBASELINE.md, O-2); the owner can reopen it by a new decision.

## 2026-11-11 — How M8 makes the viewer the identity boundary

The model is the promoted plan's (history/milestones/M8-M13-REBASELINE.md, section 3.3); these are the choices made building it. The contract is WATCH_STATE.md, "Profiles".

- **What a profile sees is one flag, recomputed with inclusion** (`version.visible`, `recomputeVisibility`), not a profile parameter added to every query. Inclusion requires it, so every read of the unified library is bound by construction, and the reads of one source's own library require it too. A flag set from the active profile is global state, so it is recomputed in the same transaction as the switch and after every scan, and `ProfileIsolationTest` holds every read model and every query in `Library.sq` to it (a query that reads versions or viewer state without it fails the test until it is bound or listed with a reason). The alternative, a profile argument threaded through some seventy queries and their callers, leaves one forgotten query a leak no test would name.
- **An account source is one profile's; a source with no account is everyone's.** Whether a connection is a person's account is the connector's to say (`SourceConnector.account`: a Jellyfin user, a Plex account or token; not a share, a folder, or a Plex server open to the network). An account signed in in one profile cannot be signed in from another (`ConnectResult.InAnotherProfile`), because a server account's watch record can only be reconciled with one viewer's history. Two people sharing one server account is the case this gives up; they share one profile instead.
- **A server's watch records are compared with exactly one profile** (`source.sync_profile_id`): its account's owner, or for a shared server that keeps watch state, the profile that added it. A source added directly to the library is compared with the active profile, as before M8.
- **Device identity is derived per account**, from the installation's identifier, the adapter, the server's address, and the account (`AccountDevices`); a Plex token enters it only as a digest. Derived, not random, so signing in again is the same device and the server's device list does not grow.
- **A library from before M8 keeps its account's identity.** Its one account's token stays valid; only where two accounts were on one server (which shared the identity) are all but the first asked to sign in again (`adoptProfiles`). Forcing every existing account to sign in again would cost every user a sign-in for no isolation gained.
- **The PIN key is kept like a credential**, through the platform's existing `ConfigSeal`, so no platform-specific code was added and the key has the same protection as server tokens on each platform; a Linux desktop without a Secret Service is stated as a lock on the interface only.
- **Favorites and collections are not filtered by visibility**: they hold only the profile's own choices, which are never another viewer's titles, and a favorite whose source went away stays the viewer's as before.
- **Settings are split by whose they are**: online lookups and Media Atmosphere are the device's (the first is a privacy choice about what this device sends; the second keeps its M4 decision); a profile's name, PIN, and history are the profile's. Viewer preferences have a table of their own (`profile_setting`) for what M10 adds.
- **Who is watching:** asked at every start on a television with several profiles (a shared screen), never on a phone or computer, which open the profile they had (planning record, O-4); a profile with a PIN opens locked everywhere. With one profile nothing is ever asked, so a single viewer's Reflux is unchanged.

## 2026-11-11 — The navigation's final structure

M8 owns where things are; M9 owns how they look (DECISIONS.md, 2026-11-11, the rebaseline). NAVIGATION.md, section 1, is the specification.

- **Four primary destinations and a utility area.** Home, Movies, Shows, and Search are the library; Downloads, Sources, Settings, and the profile entry manage it and who is watching. Rails and the sidebar put the utility area at their foot, apart from the library; it continues the same list for focus and a controller's bumpers, so nothing about moving through the rail changes but its length.
- **On a phone held upright the utility area is one entry**, the profile, at the top right where Downloads and Sources were: one target instead of two, and the place where who is watching is shown. It opens Profiles, which on a phone also leads to Downloads, Sources, and Settings.
- **Settings is a destination of its own**, and About moves there from Sources: Sources is where the library comes from, not where Reflux is configured. Ctrl+1 to Ctrl+6 keep their destinations; Settings and Profiles have no shortcut, which a later decision may add.

## 2026-11-11 — The website's responsive check uses Playwright

The M8 responsive pass needs every page at real viewport sizes, and keeping it needs that in CI. Playwright (Apache-2.0) drives Chromium for `check-layout.mjs`: a development dependency, pinned to 1.64.1 (a patch release a month old), never shipped and not in the site's notices (which list only what the built site contains). Committed pixel baselines were rejected: font rendering differs between Windows, the CI runner, and contributors' machines, so pixel comparison would fail for no defect. The check asserts what makes a layout wrong (sideways scrolling, unreadable text, small targets, missing heading or navigation, the performance budget), and the screenshots are kept as a CI artifact and a local folder for review.

## 2026-11-12 — The desktop mini-player: viable, with an architectural adjustment

M9 opened with the trial the rebaseline asked for (history/milestones/M8-M13-REBASELINE.md, section 8, "Step 0"): can one playback session be shown across the whole window and, while the viewer browses, in a dock, when desktop video is a native child window that libmpv renders into? **Verdict: viable with an architectural adjustment.** Evidence: VERIFICATION.md, "M9: the desktop mini-player trial"; the trial is kept as `MiniPlayerWindowTest`.

**What was found, on Windows 11 and on Linux (X11) with real libmpv:**

- The native surface can be moved and resized inside its window under a running engine. Playback continues, the same surface and the same engine throughout; nothing is recreated.
- The controls window (the transparent, never-focused window owned by the main window) follows the surface to the dock. Owned, it is above the Reflux window and nothing else, has no taskbar entry, and is never always-on-top. Keyboard focus stays with the main window, so the page is operated as usual while the picture plays.
- The system routes pointer input over the picture to the controls window and input over the page to the page (Windows, asked of the system itself).
- Moving the window to a second display at another scale (1.25 to 1.5), resizing it, and fullscreen and back all keep the picture in its dock.
- **A native surface does not travel.** Resizing it on every frame of a 280 ms transition came out as 10 to 16 moves with gaps of 100 to 180 ms: a few uneven jumps. So the surface is put where it belongs in one move, and the dock arriving around it carries the eye.
- **A native surface is above everything Reflux draws in its window** (the airspace rule already recorded on 2026-10-09). The dock is therefore a region nothing else is drawn over, the picture is square-cornered inside the dock's rounded material, and whatever covers the page (a sheet, a picker, the question of who is watching) takes the picture out of sight while the sound goes on.

**The adjustment** (docs/product/PLAYBACK.md, "One session, several presentations"): the session gains a presentation (`FULL`, `MINI`); the experience layer tells the shell where its video surface goes (`VideoFrame`: the whole window, the dock's picture box, or out of sight) and never knows what the surface is; a platform says whether its surface can be placed (`Platform.docksVideo`). Nothing in `core`, the planner, the engines, or watch reporting changed, and there is no second player.

**Not chosen:** a separate always-on-top mini window (focus and stacking the viewer did not ask for, and a second surface for the engine, which libmpv's `wid` cannot change while playing); rendering video into the toolkit through mpv's render API (the rewrite of desktop video output that the 2026-10-09 decision and the rebaseline both rule out for 1.0); the "now playing" bar without video (the accepted fallback, O-8, not needed).

**Limits, stated:**

- Wayland: Reflux's toolkit runs through XWayland, so a Wayland session behaves as X11 does; it was verified on X11 (Xvfb, openbox, a compositor), not on a Wayland compositor. A second display was exercised on Windows only.
- Rounded corners on the picture, and the picture travelling, need a different video path and are not planned.
- A television has no mini-player (leaving its player pauses: 2026-10-18), and Android's shell is not taught to place its surface yet: both are M10's to decide and build on this contract. Back still closes the player everywhere; whether Back goes to the mini-player is M10's.

## 2026-11-12 — What M9 built of the mini-player, and what it left

The trial's "minimum foundation" is real code on the desktop, because a foundation nobody can reach proves nothing: the full player has a "Mini player" button (and the key `I`), the dock shows the picture with what is playing, play or pause, and stop, and a click on the picture, `I`, or Play on the same title brings the player back. Choices made building it:

- **The dock is the navigation's.** It is drawn by the shell's chrome, in functional material, above the phone's bar or in the page's bottom corner beside a rail or sidebar (`LayoutProfile.dock`), and pages and notices end clear of it. It is not a floating window with a look of its own.
- **Browsing is browsing.** With the picture in the dock, keys and focus are the page's: Escape is Back, arrows move focus, Space activates what has focus. Only what a page has no use for reaches the session: media keys, mute, volume keys, and `I`.
- **One session, never two.** Playing another title ends the docked session first (its place recorded) and the new one takes the screen; playing the same title brings it back; the full player still lets nothing start under it.
- **Whose it is does not change.** A profile switch ends the session first, as M8 decided, wherever it is shown; removing the source it plays from ends it first.
- **Nothing takes the screen from a viewer who is browsing.** A failure, "Still watching?", and the next episode's countdown are said in the dock (and announced); the player is one action away.
- **A failure is not put aside:** the full player with a failure showing does not collapse.
- **Collapsing leaves fullscreen**, back to the window the viewer had; coming back does not re-enter it.

Left to M10: Back going to the mini-player, the handheld mini-player (Android placing its `SurfaceView` by the same `VideoFrame`), the chrome state machine, and the player's visual redesign.

## 2026-11-12 — Navigation & Surface System 2.0

M9 changes how M8's navigation looks and moves, and nothing about where things are (NAVIGATION.md; DESIGN.md, "Navigation surfaces").

- **One mark for where the viewer is, and it travels.** Each navigation draws a single lit shape behind its destinations (with the leading bar in rails and the sidebar) instead of each destination lighting itself. Going somewhere moves it there in 260 ms (`Motion.selectionTravel`); a destination moved by the layout takes the mark with it; with nowhere to be it fades; with motion reduced it is there at once. What assistive technology hears is unchanged, and is never mid-journey.
- **The phone's bar hugs its content:** four destinations and the space between them, centred, not a bar stretched to 360 dp.
- **Reflux says its own name where there is room:** the lockup at the head of the desktop sidebar (drawn from the brand geometry, replacing the word set in the system's typeface), the mark on a tablet's rail, and on a television the mark, joined by the wordmark while the rail is open. A phone has no room, and nothing stands in for it.
- **The utility area is set apart by a hairline**, and its profile entry is the viewer (their initial and name) once there are several.
- **The navigation does not credit RSX Develops.** A first draft put "Made by RSX Develops" at the foot of the desktop sidebar; it was removed the same day (the owner's correction): the shell stays product-focused, and the maker is credited in About, on the website, and in the release and legal surfaces.
- **Asking who is watching arrives and leaves as a page does**, so choosing a viewer is one movement into their Home. At start it is simply there.
- **Not built, and staying V1.x:** minimizing the phone's bar on scroll. The 2026-11-11 rule kept it only if an accessibility review supported it; the review's answer is no for 1.0: a bar that leaves takes four destinations out of reach of switch access and of a keyboard's focus order while it is away, and bringing it back by scrolling is a gesture a screen reader's user does not make. A collapsible desktop sidebar also stays out.
- **No new material.** The glass tiers are M4's; nothing refracts.

## 2026-11-12 — The shell's baselines are structural, not pictures

The roadmap asked M9 for image-baseline tests of the shell by window class. Committed pictures were rejected for the app for the reason the website's were (2026-11-11): text is rendered with each machine's own fonts, so a picture made on Windows fails on the Linux runner for no defect, and a tolerance wide enough to pass hides real ones. What is committed instead is `ui/src/jvmTest/resources/shell-baseline.txt`: for eleven window classes (phones, a phone-sized window on a tablet, tablets upright, on their side, and split, desktop windows, a television), which navigation and which dock the window gets and where every destination is, in the measures a font does not change (a row's height is its label's, so for rails and sidebars that carry words only where the first starts is recorded; the Linux container's fonts differed from Windows' by 2 dp in a first draft that recorded the last row's bottom, and that is how it was found). `ShellSurfaceTest` compares it exactly, and a deliberate change rewrites it (`REFLUX_WRITE_BASELINES=1`) to be reviewed as a diff. What only a picture shows (the lit mark, its journey, its absence) is held by pixel probes, as `VisualSystemTest` does, and the rendered screens are still saved for review (`-Preflux.screenshots`).

## 2026-11-12 — Credits name things; they show no logos

About has "Credits and technology" (`legal/credits.txt`, generated into the app like the notices): what Reflux is built on and what it works with, each by name and by what it does for Reflux. Per the plan's O-15, no logo is shown: Jellyfin and Plex are services Reflux connects to, not partners, and each says in words that it is its owner's and that Reflux is independent of it. TMDB's credit stays as its terms ask, on the About page, and is not repeated here. Licenses stay on the third-party page, which the build checks; the credits are a readable page and may name what Reflux does not include.

## 2026-11-12 — Where focus is, is asked, not listened for

`Modifier.onFocusedBoundsChanged` is deprecated and will stop reporting. The one thing that used it (telling a move that only went partly left from one that went left, so that Left reaches the rail: NAVIGATION.md, section 3) now asks when it needs to know: each page is a focus group that can say where focus is inside it (`focusedBounds`, on the toolkit's `FocusTargetModifierNode.getFocusedRect`). `DirectionalInputTest` holds the behavior as before.

## 2026-11-12 — The website's font never re-flows a page

The M8 layout check failed on the hosted runner with layout shift up to 0.23 on long, text-heavy pages (privacy, security, the docs, third-party notices) at laptop and tablet widths. The cause was the font, not the check: `@fontsource-variable/manrope`'s CSS declares `font-display: swap`, nothing preloaded the file, so Chromium drew each page in the fallback face (on the Linux runner a much wider one than Windows' Segoe UI) and re-flowed every line when Manrope arrived. Visitors on a first, slower load saw the same jump. Reveal motion was not involved: the check runs with reduced motion, where nothing moves. The site now declares Manrope's faces itself (`src/styles.css`, the package's files and unicode ranges) with `font-display: optional`, and `scripts/prerender.mjs` preloads the Latin file on every page. Chromium holds the first paint briefly (about 100 ms) for a preloaded optional font, so the page is drawn once in Manrope; if the file is later than that, that page stays in the fallback face instead of jumping, and the next load has it cached. A metric-matched fallback (`size-adjust` over a `local()` face) was rejected: the fallback face differs by platform, so no one adjustment holds. The budget (0.05) is unchanged.

## 2026-11-13 — M10: one session across the full player, the dock, and the system's window

The M10 planning pass checked the plan against the code after M9 and against Android's current documentation. The specification is `docs/history/milestones/M10-PLAYER-SPEC.md`; these are the durable choices behind it.

- **Picture-in-picture is a presentation, `SYSTEM`, beside `FULL` and `MINI`.** It is the same session, engine, reporter, and owner. A separate "in PiP" flag could contradict the session (a dock drawn inside a PiP window), so the shell sets `SYSTEM` only from the platform's confirmed callback. The transient "entering PiP" signal (`isTransitioningToPip`, API 35+) is a shell input that hides the chrome; it is not session state. Expanding returns to `FULL`. Closing the window ends the session with its place recorded: a closed window that came back as a paused dock would surprise the viewer and hold a server's stream open.
- **No `MediaSessionService`.** Everything M10 does happens while a Reflux activity is visible, full-screen or in PiP. The activity-owned Media3 session already gives the PiP window its controls, and Android 17's background-audio hardening exempts visible activities including PiP. A service is the background-playback feature, which is not approved. Future external control attaches to `PlaybackSession`'s command surface.
- **Platform PiP APIs, not `androidx.core:core-pip`**, which is alpha. It adds little over Reflux's own code, and the Compose path is the one Google's guide shows. Revisit when it is stable.
- **Back follows UI state.** One derived route (the system's, Reflux's, collapse, or into PiP) is shared with `dispatch(BACK)`, so the two cannot disagree. The Android shell enables at most one handler for it. Nothing is enabled at the root on API 31+, so the system's back-to-home animation runs. The always-enabled root callback is retired; it stays only below API 31, where no such animation exists and the root activity would otherwise be finished. Back in the full player collapses to the mini-player wherever one exists. A television's Back still closes the player. At the root, a docked session that is playing goes into PiP; otherwise the system's Back runs.
- **The predictive gesture previews; it never changes the session.** Progress shrinks the player in place, and the presentation changes only on commit, so a cancel restores everything by construction. When collapsing releases a landscape lock, the surface does not travel into a dock that a rotation is about to move.
- **One Android video surface per session, placed, never re-parented.** It is moved only by `VideoStage`'s layout, and out of sight by placement, as on the desktop. Whether it travels during transitions is decided by an on-device probe of decoder and frame continuity, not assumed.
- **The player's chrome is one derived mode** with a fixed precedence (failure, post-play, loading, held open, hidden) and one deadline. Loading is exclusive. A short buffering grace keeps rapid seeks from flashing the loader.
- **A failure in the dock stays in the dock** as a failure dock: the dead picture is taken away, and the failure is said and offered. It is not escalated to the full player: M9's rule that nothing takes the screen from someone browsing holds. A failed next episode is a stated failure, not a silent close.
- **A subtitle choice is remembered per profile and per work** (the show, for an episode), as a description of the track (off, or language, forced, hearing-impaired), never a stream index. It is kept in `profile_setting` and resolved by the planner against each version, falling back to the automatic choice. No migration.
- **Android chapters are Media3's own.** Media3 1.11.1 parses Matroska and MP4 chapters into `Chapter` metadata on the track formats, and Reflux reads them there; no parser is written. Streams it does not describe (HLS conversions among them) have none on Android.
- **Desktop media keys are for the focused window**, through the shell's own key normalization (Windows `WM_APPCOMMAND` through the existing JNA if the toolkit does not deliver them). Global media keys (Windows SMTC, Linux MPRIS over D-Bus) are V1.x: they are system integration and would add a dependency.

## 2026-11-13 — What M10's probes found, and what building it decided

The three probes the plan opened with (VERIFICATION.md, "M10") each had a predetermined fallback; none was needed.

- **The Android surface travels, on a buffer of the picture's own size.** A `SurfaceView` moved between the whole window and a dock rectangle five times under a playing Media3 engine on a Phone 2a: no decoder started again, none switched off, no surface destroyed or made, the subtitle track still selected, the position only forward. With the default buffer 95.6% of frames were "legacy janky" (Android's older frame-time metric); with `holder.setFixedSize` to the picture's size, 0%. So the shell sets the buffer to the video's size and lets the surface travel (`rememberVideoPlacement(travels = true)`), as the plan chose "unless worse". The desktop's native window still moves once.
- **A closed picture-in-picture window is told from an expanded one by whether the activity is still started.** Observed (Phone 2a, Android 16): expanding it, and launching the app while it is up, reach `onPictureInPictureModeChanged(false)` with the activity `STARTED`; its close button and swiping it away reach it with the activity `CREATED`, already stopped. Reflux takes started to mean expanded (the session is `FULL`) and stopped to mean closed (the session ends, its place recorded). This is an observation of one device and one Android version, not a documented contract; it is one function (`PictureInPicture.expanded`) and a test of it, and the walk on other devices is M12's.
- **Desktop media keys are read on Windows, for the focused window.** The toolkit delivers a media key as a press with no key code and the system's virtual-key in `rawCode`; the shell reads it from the event's description (`rawCode` is not public API) and normalizes it to the existing `Key.MEDIA_*`. The volume keys are the system's, and Reflux changing its own too would be twice. Linux was not probed in M10 and so has none (the plan's rule: Linux only if delivery is shown): it is V1.x with the system's own transport controls (Windows SMTC, Linux MPRIS), which are system integration and need more than the toolkit.
- **A held seek's pace is in media seconds per second held, not per repeat**: 10, 30, then 60, from one second and from three. A step per repeat would make a remote that repeats at 30 Hz thirty times faster than one at 10. The first press is the ten-second seek it always was.
- **An activity's playback ends with the activity, whatever ended it, and the app's work outlives the activity's lifecycle scope.** A lifecycle scope is cancelled before `onDestroy` runs, so closing the playback there launched its release into a dead scope: the engine, the surface, and the audio focus were never let go, and the place was never recorded (reproduced by `ActivityRecreationOnDeviceTest`, which fails on the old code). The activity now owns the scope the app runs in and cancels it when the playback has been let go. The manifest also handles `fontScale`, `locale`, and `layoutDirection` itself, so changing the text size mid-playback no longer recreates the activity at all.
- **A next episode that cannot be played is a failure, not a silent end,** in whichever presentation holds the session.
- **The player's buttons say what they do.** With a mini-player, the top left is "Minimize player" and "Stop playing" is its own button at the top right, so ending playback is always deliberate; where there is none (a television), the way out is "Back to library" as before.
- **The television's sidecar explanation is built** as decided on 2026-10-17: on a television from Android 13, a local video with no subtitle in it has a subtitle list of one line, "Subtitle files beside videos can't be read on this TV", which chooses nothing.
- **On Android the mini-player's way back is its title and status, not its picture.** A test of the real accessibility tree (`PlayerAccessibilityOnDeviceTest`) found the dock's picture, the stop M9 made the way back to the player, absent from Android's tree on a Phone 2a and an emulator, though Pause and Stop were present; the cause was not found (not the tap-catcher layer, not the surface's view holder). A screen reader's user must not be left without a way back, so `Platform.dockPictureIsAStop` (true by default, false on Android) puts that stop on the dock's title and status where the picture is unreachable, and makes the picture decorative there. It is a workaround, and is to be replaced if the cause is found.
- **A held seek does not infer a hold from timing.** A first draft treated a press soon after another as a repeat; it swallowed a double tap's second seek (`HandheldLayoutTest` caught it). The shells say which presses are repeats.
- **Not done in M10, and said so:** the predictive-back gesture's preview and cancel were not driven on hardware (`input` injection, a `uinput` virtual touchscreen, and the emulator console's touch events were all tried and none registered as the system's back gesture; the preview, the cancel, and the commit are held by the experience layer's tests, and the three-button Back path was walked), TalkBack was not driven for the same reason, and a held seek on a real remote was not tried (the Fire TV was walked otherwise). They are recorded as open in ROADMAP.md and VERIFICATION.md rather than claimed.

### 2026-11-13 (final qualification pass)

- **Windows rounds the desktop picture; this supersedes 2026-11-12's "Rounded corners on the picture ... are not planned" for Windows.** The mini-player's picture takes the dock's `Radius.LARGE` on the native libmpv window by a window region (`SetWindowRgn`) on the surface's window, probed on libmpv 0.42 and Windows 11: a flip-model Direct3D 11 swapchain is clipped, 0.3 ms a call, symmetric corners. The radius is taken in device pixels from `GetDpiForWindow`; the toolkit puts a plain rectangle back on every reshape, so the region is made again after each one and on a display's change; none across the whole window. A region's edge is hard, so the controls window draws an antialiased 1.5 dp rim of the picture box's own black over the arc, and the toolkit's panel colour that showed in the cut corners is replaced by the dock glass's flat colour. **Rejected:** mpv's `--window-corners` (probed: no effect on an embedded `--wid` child; it is DWM's top-level preference), the render API or composition mode (the rewrite DECISIONS 2026-10-09 and 2026-11-12 exclude: Skia/Direct3D interop, frame pacing, HDR), and AWT's internal shape API (internal, equally aliased). Linux stays square (X11 `XShape` is possible later). Validated at 125% only; 100, 150, and 200% are covered by the radius arithmetic, not by a display.
- **The desktop player's chrome has density tiers by window size** (DESIGN.md, "Player chrome scales with the desktop window"). A fixed dp chrome was a compact-window layout over a theatre-sized picture: 40 dp buttons, 13 sp clocks, a 4 dp track at 26%, a thumb only on hover, on a 1180 dp bar in a 2560 dp window. Tiers are tokens in `design/PlayerChrome.kt`, picked once per player from the window's dp size, and only for a window with a pointer's bar: Android and television keep the sizes they had.
- **Escape on the desktop puts the player in the dock; it does not end playback.** This is the M10 specification (section 4, the desktop row) and `EmbeddedPlaybackTest` was updated to say so; stopping is the dock's Stop.
- **A recreated activity ends its playback (confirmed on both devices).** A configuration change that still recreates the activity (`font_weight_adjustment`) leaves no engine, no audio, and no duplicate session, and the next play starts one engine; specification 6.7 chose this over surviving recreation, which needs a service the milestone excludes. Text size, locale, and layout direction do not recreate it.
- **The desktop player's controls window is laid out after every resize, so the chrome follows a window being dragged.** Dragging a window's edge runs the operating system's own sizing loop, and a window resized there is not laid out again by the toolkit: the controls' dialog took the new size (measured: 1684 x 964) while its root pane and the Compose layer in it kept the old one (1000 x 640), so the controls were composed for a window that was no longer there, and stayed so after the button was released. Programmatic resizes (`setSize`) hid it, because they are laid out. The density tier was never the problem: it is a pure function of the live constraints (`BoxWithConstraints` in `PlayerOverlay`, `PlayerChrome.tier`). `VideoOverlay.align()` now validates the dialog after `setBounds`; no timer, no second responsive system, no window or session recreation. A regression test drags the real window corner with the real mouse (`PlayerChromeResizeTest`).
- **A work's compact actions (watched, favorite, download) are one group.** With four actions (Resume, From the start, watched, favorite) the page's flow row wrapped the favorite alone onto a second line on the Phone 2a (measured: 412 dp wide offscreen, 381 dp of actions in 380 dp). They are now one `Row` inside the flow, so they wrap together; the gaps are 10 dp between actions and 6 dp within the group (a television keeps its wide gap for the focus ring). Touch targets stay 48 dp, so on a phone in hand the four need 394 dp of the 382 there are with From the start as a glass pill (22 dp side padding), and the group sat beneath Resume and From the start. The owner asked for one line, so **From the start is the quiet text button it is meant to be** (`ButtonStyle.QUIET`, 14 dp side padding, no pill: 128 dp instead of 144), and all four fit on one line on the Phone 2a. The parent's constraints were not the cause (the column is the screen less 16 dp margins); the pill was. Resume keeps its size, as do the 48 dp targets. `DetailActionsLayoutTest`, and the page on the Phone 2a.
- **The Windows mini-player's picture has no light line down its edge: the toolkit's panel colour is the dock's glass.** A bright column (white at about 35% over the picture, 237 in all three channels at physical pixels) ran down the right edge of the video. It was not the rim (which draws corner arcs only), the window region, the controls window, or the canvas's colours (each removed or recoloured in turn, with the same result). Measured at physical pixels: the native canvas is 401 pixels wide, the toolkit works in whole units (321 units of 1.25 around it), and its cut-out for the native window is therefore a pixel wider than the video; what showed in that pixel was the content pane's default panel colour. The content pane is now the dock's glass colour (`window.contentPane.background`), which shows only through such cut-outs. What remains is a one- to two-pixel near-black sliver beyond the video's right edge (the dock's own picture box peeking out); the rim and the region are unchanged. `MiniPlayerWindowTest` reads native pixels beside the picture and fails with 237 without the fix.

## 2026-11-13 — M11 distributes what exists: its scope, one release identity, and the Windows gate

M10 is complete (`43f8f5b`, `dbb4840`) with its qualification limits recorded rather than hidden, and the roadmap's next milestone is M11, Distribution & Release Surfaces. The owner's brief for M11 narrows it on purpose; the specification is `docs/history/milestones/M11-DISTRIBUTION-PLAN.md`.

- **M11 is not another release-engineering rebuild.** The release system M6 and M7 built (one version in `gradle.properties`; `release.py build` and `verify`; the two-mode release workflow with its attestations and its draft-then-verify release; the signing setup; the listing material; the website's release data) is preserved. M11 closes the seams in it and sets up and rehearses every channel end to end. **Nothing in M11 is public**: no tag, no version change, no push, no published release.
- **This supersedes the M11 scope of 2026-11-11** (`history/milestones/M8-M13-REBASELINE.md`, section 8) where they differ. The Inno Setup installer and the first-party Linux packages (AppImage, deb, rpm, PKGBUILD, a Linux libmpv build) leave M11: they were new packaging stacks proposed before the existing ZIP and tarball had been used by one tester, and the installer's real obstacle is signing, which has its own gate (below). The large-library baseline and stress harness move to M12's campaign. The metadata provider *gate* stays an owner decision before M12's entry; building a second provider is not M11. The demo video's capture and the website's final content are M11.7; beta operations are *set up* in M11 and *run* in M12. Every older item's disposition is in the plan, section 2. The 2026-11-08 decision (archives with a pinned runtime, not installers yet) stands.
- **Windows stays the ZIP, unsigned by decision, with a deliberate gate (G-WIN).** The M12 beta may continue with direct GitHub ZIP distribution. Before broad 1.0 public distribution the owner decides between trusted direct signing and Microsoft Store distribution, or records knowing why Reflux stays unsigned. The owner's eligibility check is an M12-midpoint action and the decision is recorded by M13's start. Nothing about signing or Store packaging is implemented in M11.
- **Linux stays the x64 tarball** that needs the distribution's libmpv (`libmpv2`; Ubuntu 22.04 does not ship it). Distribution packages are V1.x unless the beta shows the tarball cannot serve its users.
- **One release identity.** commit → version → tag → release-info → artifacts → checksums, manifest, provenance → GitHub release → website and stores. The website reads one release record and is never a second registry. The two hand-copied seams (the published record, the store record) become checked steps. GitHub Releases are the canonical desktop release surface.
- **A package-identity inconsistency is recorded, not yet fixed.** The decision of 2026-11-08 and `RELEASE.md` call `dev.reflux` the development identity, but no build uses it any more: every variant, debug included, carries `dev.rsxdevelops.reflux` (no `applicationIdSuffix`), so debug builds and the rehearsal-signed release walks installed under the permanent name (the Phone 2a holds a `DEBUGGABLE` one). Store-delivered builds cannot update those, and Android developer verification registers a package name against signing keys, with rules (new name: the certificate; existing name: proof of control of a known private key; priority by more than half of known installs) whose treatment of debug-signed installs Google does not document. The intended resolution, implemented in M11.2 step 0 and not in the documentation pass: audit the installs, give the debug build type its own ID suffix, clean the devices before the first store install, register in order (the Play app's creation, then the console's verification page). Creating the Play app is not assumed to settle it.
- **Open owner decisions, not made here:** D1 whether the AAB and APK are public GitHub release assets (recommended: no, store-only Android, because `RELEASE.md` says Reflux offers no Android file outside the stores and the draft job currently attaches them); D3 GitHub immutable releases (adopt only if the repository supports it cleanly); D5 the metadata provider gate. They are listed with recommendations in the plan, section 3.
- **Boundaries.** M11 sets up and rehearses; M12 runs the Play closed test (twelve testers for fourteen days if the account is personal), Amazon Live App Testing, and the beta; M13 submits for review and releases `1.0.0`. Fire OS and Vega OS stay separate: V1 targets Fire OS.

## 2026-11-15 — M11: store-only Android, a debug identity of its own, and a release record written by the tool

M11 decided the open items of its plan (history/milestones/M11-DISTRIBUTION-PLAN.md, section 3) within the owner's brief, which set store-only Android as the default:

- **D1, store-only Android.** The public GitHub release carries the Windows ZIP, the Linux tarball, the libmpv source offer, `SHA256SUMS`, `manifest.json`, and `provenance.intoto.json`, and nothing else. The AAB and APK are built, verified, and attested by the same run, are listed in the manifest and the provenance as `"distribution": "store"` (manifest schema 2), and reach Google Play and the Amazon Appstore from the release workflow's `release` artifact, kept 14 days. `SHA256SUMS` lists exactly the public files, so `sha256sum -c SHA256SUMS` passes on a download. Consequence: no Android Developer Console registration is needed (RELEASE.md, "Android developer verification"); if public APKs are ever wanted, that registration comes first.
- **D2, debug builds have their own identity.** The debug build type has `applicationIdSuffix ".debug"` (`dev.rsxdevelops.reflux.debug`, label "Reflux (debug)", test APK `.debug.test`); only release builds carry `dev.rsxdevelops.reflux`. A side-by-side scratch build overrides `reflux.android.applicationId` and gets the suffix too. The release tool refuses an APK whose package is not exactly the permanent ID, a debuggable one, and, when the repository variable `REFLUX_UPLOAD_CERT_SHA256` is set, one signed by any other key. Installs of the permanent ID made before this (debug- or dry-run-signed) are still on the owner's devices and are removed before the first store install (owner action).
- **D3, immutable releases: adopted, switched on by the owner.** The repository is public, the setting exists and is off (`GET repos/Rifaque/reflux/immutable-releases`, 2026-11-15), and `gh` 2.94.0 has `gh release verify` and `verify-asset`. The draft-then-verify-then-publish order is unchanged; the workflow runs the release verification only once a release is published and immutable. The owner enables the setting before the first publication.
- **D7, the publication record is written by the tool.** `release.py publish-record` re-verifies a downloaded release, compares it with GitHub's asset digests, and writes `release/published/<version>.json` as a byte-identical copy of its manifest; it refuses a tampered manifest, a different version or commit, and an existing record with different content. The release workflow's verify job produces it as an artifact; a person commits it. The website's build refuses a record that disagrees with itself (tag, names, version, distribution) or with the repository.
- **Release notes and store "What's new" come from `CHANGELOG.md`** (`release.py notes`): a release requires the version's section; a rehearsal uses `Unreleased`.
- **The release tag** must be `v<reflux.version>`, annotated, on the built commit, and on `main` or its own `hotfix/<version>` branch.
- **`stores.json` stays hand-maintained** (a console's state is read by a person) and is now checked by the website build: a fixed set of stores, the permanent package, a state from `not listed`, `testing`, `available`, a URL on the store's domain exactly when listed, and a tester route only as a described route, never a download.
- **Amazon's `preferExternal` install-location recommendation is not adopted.** Reflux keeps its library and downloads in internal storage, which `preferExternal` does not move, and the Fire TV Stick has no adoptable storage; revisited only if review asks.
- **Linux CI measures text with Liberation Sans** (`tools/ci/fonts.conf`): the tests that fit the details page's actions into a phone's width model a phone's font, and Linux's default DejaVu Sans is wider than both Roboto and Segoe UI. The player's clocks were a real defect, not a font question, and were fixed in the product: each clock keeps the width of the widest time it can show for the duration, so the timeline no longer changes width under a drag (this failed on Linux with DejaVu, 3 of 3, and passes there now without the pinned font).

## 2026-11-16 — `0.9.0-beta.1` is cut to close M11 and be M12's candidate; the privacy reading is the literal one; Android XR is opted out

**Decided by the owner (2026-11-16).** (1) Cut `0.9.0-beta.1` and run the release workflow's release mode on its tag, for M11's exit (the release-mode run, the draft, the first store-ready AAB and APK) and as M12's qualification candidate. (2) The store privacy declarations follow the conservative, literal reading of the stores' definitions (data leaving the device is collected, whoever runs the server), validated against the exact definitions (PRIVACY.md). (3) Opt out of Android XR for V1.

**The conflict this resolves, stated.** VERSIONING.md says entering beta requires the beta checklist in RELEASE.md, and that checklist is not complete (the website's beta conditions, a physical Google TV and a controller, the legal review, the clean-machine desktop runs, the in-app feedback path on every platform). The owner's decision is that the version is cut now, as the candidate, and that **no tester receives `0.9.0-beta.1` until the beta checklist is complete** (or a later `beta.N` goes instead): the build reaches no one outside CI except the owner's own internal-testing installs. Nothing is published: the GitHub release stays a draft, and no store submission or closed-test start is made without a further decision.

**Not changed:** the promotion rules, the versionCode scheme, the beta checklist itself.

## 2026-11-17 — `0.9.0-beta.1` goes to selected testers; M11 closes; M12's beta starts

**Decided by the owner (2026-11-17).** `0.9.0-beta.1` goes to selected testers through Play closed testing and Amazon Live App Testing. This **supersedes the 2026-11-16 restriction** above that no tester receives it until the beta checklist is complete; the checklist's open items become M12 work, tracked in RELEASE.md, not entry conditions for this build. Authorised: completing the store listings and declarations, uploading the verified AAB and APK, configuring closed testing and Live App Testing, sending the closed-testing changes and the Live App Test for the stores' processing, and excluding Android XR. Not authorised: a production release, 1.0.0, a new version without a technical need, key rotation, tag or history changes, a public GitHub release.

- **Play reviewer access** is declared as restricted, with Jellyfin's public demo server as the sign-in entry, and the console's "full access" attestation ticked on the owner's decision: Reflux has no account or paid content, everything else is reachable from a local folder, and Plex, SMB, and WebDAV are explained as needing the user's own server.
- **Physical acceptance** that the agent cannot perform (Windows display scaling, the Windows clean machine, the Phone 2a's instrumented tests) is recorded as owner-observed (VERIFICATION.md, 2026-11-17), never as the agent's.
- **M11 is complete**: its exit asked for a distributable `0.9.0-beta.1` through every channel with no open owner action. The stores' own review and processing are external and belong to M12's Phase B, which cannot invite anyone until the Play track is approved and the Amazon test is live.

## 2026-11-17 — Beta Season: a fix-only freeze, a public desktop pre-release, one feedback route, and a December window for 1.0

**Decided by the owner (2026-11-17).**

- **Freeze.** 17 November to 15 December 2026 is fix-only (ROADMAP.md, "Beta Season"): no feature work, redesigns, migrations, speculative integrations, needless dependency upgrades, cosmetic version bumps, or destabilising refactors. The owner's time goes mostly to other projects.
- **Desktop builds are public.** The `v0.9.0-beta.1` GitHub release, a draft until now, was published as a pre-release (not Latest) with no change to its tag, commit, or assets; this narrows the entry below, which had not authorised a public GitHub release. Rejected: hosting the archives on the website (the Windows zip is over 100 MB, and it would duplicate artifacts outside the attested release), and keeping desktop invitation-only (the zip and tar.gz were verified and need no store).
- **Store states.** `release/stores.json` records both stores as `testing` with no public listing (`url: null`) and their tester routes; the website's rule allows `testing` without a listing only when a tester route exists.
- **Feedback.** One route for testers: e-mail to support@rsxdevelops.dev with fixed fields (platform and device, version, source, steps, expected, actual, screenshot or support report). GitHub issues remain, secondary and public.
- **1.0 communication.** "Planned for December 2026", depending on feedback, qualification, and store approval; 10 December is an internal readiness checkpoint and 15 December the release decision, never a promised release date. Each platform publishes through its own path.
- **No Windows installer in the beta**: none exists or is tested, and building one would change the release; reconsidered for 1.0.

## 2026-12-20 — Android ships FFmpeg audio decoders, after the device's own (B-230)

> **Amended the same day (D-92): no build has them by default.** The patent review cannot finish before the closed test, so Beta 4's closed test goes out without them. The code and the dependency stay, behind `-Preflux.softwareAudio=true`, for the project's own devices; with it there is no release build at all, the notices name FFmpeg on Android only then, and `tools/release/release.py` refuses an APK or bundle that holds any of FFmpeg. Nothing below is withdrawn: the four conditions stand, and no review has cleared anything.

**Decided by the developer (2026-12-20): Reflux's Android packages carry FFmpeg's audio decoders**, as Media3's FFmpeg renderer, so that a file whose sound the device cannot decode plays with its sound. This replaces "No FFmpeg extension on Android for now" (2026-11-01) and "No new Android decoder" (2026-11-02), both left open to evidence. The evidence is B-230: the Nothing Phone (2a) has no AC-3, E-AC-3, DTS or TrueHD decoder (measured), and a download is the source's file byte for byte, which no server converts.

- **What is shipped:** `org.jellyfin.media3:media3-ffmpeg-decoder:1.9.0+1`, unmodified (AAR SHA-256 `dfc726c8bc9d9db02e15b160f886a03bdd6dd51e88ba2de89aa74caf5e8cd181`), on Media3 1.11.1. Inside it: Media3's `decoder_ffmpeg` Java and JNI code, and FFmpeg 6.0 (its native library names itself Lavc60.3.100) with audio decoders only: FLAC, ALAC, G.711, MP3, AAC, AC-3, E-AC-3, DTS (`dca`), MLP and TrueHD. Four ABIs, 1.4 to 1.55 MB each; the debug APK went from 24.2 to 29.0 MB.
- **Hardware first.** The renderer is added after the platform's (`EXTENSION_RENDERER_MODE_ON`), so the device's own decoder, or passthrough to a receiver, is used whenever it takes the sound. Video is untouched: no software video decoder is added.
- **A server's conversion stays the fallback** for sound nothing on the device decodes, and what plays without sound is said before it is downloaded.
- **The codec exclusion of 2026-11-19 is not changed.** It is about a libmpv bundled with the Linux package. This decision is for Android only.

**Copyright licences.**

| Part | Licence | What follows |
| --- | --- | --- |
| The Jellyfin artifact | GPL-3.0 (its POM) | Compatible with Reflux (GPL-3.0-or-later). The Android package as a whole is conveyed under GPL-3.0, with its complete corresponding source, this artifact's included |
| Media3's Java and JNI code in it | Apache-2.0 | Notice and licence text |
| FFmpeg 6.0 | LGPL-2.1-or-later: configured without `--enable-gpl`, `--enable-version3` or `--enable-nonfree` | Licence text, and source for the version shipped |

The notices are in `legal/components.txt` (shown in About) with the licence texts. The artifact's source is github.com/jellyfin/jellyfin-androidx-media, with Media3 and FFmpeg as submodules.

**Patents are a separate question, and not settled by any of this.** A copyright licence, the GPL included, is not a licence to patents others hold. AC-3, E-AC-3, DTS and TrueHD are or have been covered by licensing programmes (Dolby, DTS/Xperi, and others). No claim is made that shipping a software decoder needs no patent licence, in any country or store.

**Conditions before any build with these decoders is distributed** (Google Play, the Amazon Appstore, a tester's APK or any other channel). None is met yet:

1. **Legal review of codec patents** for the formats above, for the countries and stores Reflux is distributed in. If a format cannot be shipped, it is left out of the build (the decoder set is a build option) before distribution, not after.
2. **Licensing review of the Android package as a whole:** that the GPL-3.0 artifact is used as its publisher intends, and that each store's terms and signing allow what the GPL asks.
3. **Corresponding source published with the release**, as Windows' libmpv has it (RELEASE.md): the exact source of the artifact's version, its Media3 and FFmpeg submodules at the commits it was built from, its build scripts, and Reflux's own source at the release's commit. A link to a moving branch is not enough. Android artifacts are store-only (D1), so where the offer stands (About, the GitHub release, the website) is part of this.
4. **The build's provenance.** Reflux did not build the artifact. Either it is matched to its published source, or Reflux builds its own from pinned sources, as it does libmpv.

Until then the decoders are in the source and in development builds only. Alternatives weighed: warning only (the film stays silent); downloading the server's converted sound (no help for SMB, WebDAV or local files, and not every server offers it); preferring the server's version (no help offline); Reflux's own FFmpeg build now (a toolchain to maintain, still open under condition 4).

## 2026-12-13 — Beta 4, Stage 2 opened: what its first phases needed decided

The developer opened Stage 2 with Run 1 (Phases 0 to 2) and answered the questions those phases waited for. The full list with its effects is in the programme's [decisions](#beta-4-programme).

- **The version is `0.9.0-beta.4` from now on** (D-55), in a commit of its own. Nothing is tagged, published or given to anyone by it. The changelog's `1.0.0-rc.1` section, never released, becomes Beta 4's. `beta-4` builds candidates of betas only.
- **Pinned entries** (D-22), **the meaning of "date added"** (D-23), **motion** (D-40) and **Android's status bar** (D-53): as recommended.
- **Casting is not built** (D-32, SRC-09). The Cast SDK is part of Google Play services, which does not fit a GPL application; a receiver has to fetch private media itself, with the server's token in its address; the televisions concerned can run Reflux. Opened again only if one of these changes.
- **No blue tint** (D-11) and **no pale light behind lists** (D-51), decided the same day from four renders side by side. The neutral greys stay as they are, against the recommendation of a trace of blue: neither the slight nor the stronger tint is used, and cards, surfaces and the sidebar must not look blue. The light goes from Downloads, Settings, Profiles, Sources and About and stays on the first-run and empty pages. Reflux has one appearance, dark, and its high-contrast form; both follow this.
- **The six sizes a page is reviewed at** (D-56): 360 × 780, 780 × 360, 960 × 600, 1280 × 800, 1440 × 900 and a television's 960 × 540, in dp.

## 2026-12-13 — Beta 4 is the next release; RC 1 becomes a later programme of its own

**Decided by the developer.** It answers the two questions that the entry below had left open, and replaces "RC 1 is the next release" (2026-12-02 to 2026-12-11) for the future. The older entries stay as the record.

- **Beta 4.** The completion programme is the **Reflux Beta 4 Completion Programme**. Its three stages (planning, implementation, qualification) belong to Beta 4. Reason: large features are being built, and a release candidate means that they are finished.
- **Version.** The next builds are `0.9.0-beta.4`. `1.0.0-rc.N` stays the form of the candidates and `1.0.0` the first stable release; the versioning policy itself is unchanged. `1.0.0-rc.1` was declared in the source on 2026-12-11 and never tagged or published, so the number is still free. The source's version changes only when the developer orders it.
- **Baseline.** RC 1's Parts 1 to 8.10 are Beta 4's baseline. They keep their original names, dates, commits and results: they ran as RC 1, and they are carried forward as Beta 4.
- **Branches.** `rc-1` is kept unchanged as history. `beta-4`, made from the planning branch that descends from `rc-1`'s head, is the active branch. Stage 2 works on feature branches from it. Nothing is merged into `main` without the developer's word.
- **Freeze.** RC 1's fix-only freeze (2026-12-04) does not govern `beta-4`.
- **RC 1 later.** The future candidate has a programme, a freeze and gates of its own, after Beta 4 is complete. Part 9 is kept as its outline. January is a possible time, not a commitment.
- **Requirements added:** Android's start and connection, one loading language, pinning a single library of a source, classification of irregular folders, real intelligence in Smart Downloads, Smart Offline and Smart Search, Home and discovery, Home kept in place, search on phones, phone layouts, details, episodes and seasons, navigation motion, the gradients, and sorting and filtering by form factor ([PRODUCT-SCOPE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/PRODUCT-SCOPE.md)). A separate Cast page is not wanted for now. Other applications are studied, not copied.

## 2026-12-13 — 1.0 absorbs 1.1 to 1.5: the completion programme

**Decided by the developer.** Everything planned for 1.1, 1.2, 1.3, 1.4 and 1.5 belongs to 1.0, together with new requirements. It is scope, not a statement that anything is built. It replaces "1.0 adds no features" and the placements of 2026-11-21 and 2026-12-04.

- **Releases after 1.0** are planned separately, later. The 1.1 to 1.5 documents stay as the record of what was absorbed and why.
- **Reversed for 1.0 by this:** guest mode and Plex Home managed users, removed on 2026-11-11 with "not to be reintroduced without a new decision"; no playback in the background on Android (2026-10-13); downloads only while the application runs (2026-10-14). This is the new decision. The old entries stay.
- **"Pressed is a dim, not a shrink"** is replaced: pressed buttons scale to 0.97. The fault that led to the old rule, the list scrolling out from under the press, must not come back.
- **Lasting Linux sign-ins** are never made by storing credentials in plaintext.
- **The seventeen criteria** of 1.0 stay exactly as written.
- **Not a target:** the Galaxy Watch.
- **Detail:** approved, recommended and open decisions are kept apart in [the programme's DECISIONS.md](#beta-4-programme).

## 2026-12-12 — Linux secure storage keeps connections as one line; a lost sign-in asks for a new one (RC 1 Part 8.10)

**Context.** The bridge phase between Parts 8 and 9 ([Part 8.10](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-810-sign-ins-in-the-keyring)), run under the developer's brief of 2026-12-12 for B-171 and B-172. Part 8 stays closed, and its verdict is unchanged. This entry **adds to** "2026-10-14 — Desktop source connections live in the system's credential store" and to A-09 (2026-12-04); both stand.

- **Cause (B-171).** GNOME Keyring's unencrypted keyring, the one made when its prompt is given an empty password (the usual setup with automatic login), keeps only the first line of a secret, whichever client stores it ([root cause](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-810-sign-ins-in-the-keyring)). Reflux's connections are several lines with the token after the address, so the token was lost. `secret-tool` and `ProcessRunner` were not at fault; Part 8's attribution to `secret-tool store` is corrected in the tracker.
- **Decided: one line in the Linux store.** `SecretServiceStore` writes `reflux-b64:v1:` and the Base64 of the connection's UTF-8 bytes. It reads that strictly and reads an unprefixed entry (an earlier version's) as it is. It reads every store back and compares it with what was given: a mismatch fails the sign-in and puts back what was there. `ConfigSeal`, the database, the `keychain:v1:` reference, entry names, Windows and Android are unchanged ([design](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-810-sign-ins-in-the-keyring)).
- **Decided: a connection that cannot be opened whole asks to be signed in to again.** At start, a sealed connection that opens as nothing or as something its connector cannot use marks its source "Sign in again"; Play says so. The source, its library, its history and its entry are kept; nothing is deleted or rebuilt. A keyring that could not be read (locked, not answering) is not taken for a lost connection: a lookup that finds nothing is checked against the keyring's `Locked` property through `busctl`, since Fedora's oo7 hides locked entries. And the profile PIN key is never replaced while it cannot be read.
- **Decided (B-172): a store may wait for the keyring's prompt** (120 s instead of 10 s; lookups keep 10 s). A refused store is reported as a secure-storage problem, with what to do, not as a generic failure. **No fallback** to plaintext or to a session-only sign-in while a Secret Service answers and refuses, and no change to PAM, the display manager or the keyring's configuration.
- **Rejected.** A D-Bus or libsecret binding instead of `secret-tool`: the keyring loses the lines through libsecret's own API too, so it would fix nothing and add a dependency. Reflux's own unlock flow: fragile, and the desktop's job.
- **Base64 is not encryption.** An unencrypted keyring stays a plain file protected by its permissions. The documentation recommends an encrypted keyring. The JVM gives no guarantee that a secret in memory is cleared, and none is claimed.
- **Evidence and tests:** `SecretServiceStoreTest`, `ProcessRunnerTest`, `CredentialStorageTest`, `SourceConnectionsTest`, and `SecretServiceLiveTest` (a real GNOME Keyring, encrypted and unencrypted, across a daemon restart; in CI through `tools/ci/secret-service-check.sh`). Container reproductions on five distributions, and VM qualification ([qualification](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-810-sign-ins-in-the-keyring)).
- **Not decided here:** B-171's and B-172's priorities as release blockers, and every publication. Those are Part 9's and the developer's.

## 2026-12-11 — RC 1 Part 8 completed under delegated decisions A to G

**Delegated by the developer (2026-12-11)**, in the directive to complete Part 8: decisions A to G of [the closeout, §7](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers) were delegated within the limits below, and the closeout may be recorded as the delegated technical closeout. Record: [the closeout](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers).

- **A, the asset set:** the RPM and the Arch package stay in the Linux assets planned for Part 9, with the codec limits documented and no claim that every RPM distribution has the same multimedia support. Nothing published.
- **B, support levels:** set conservatively from the evidence ([closeout, §4](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers)). A container lifecycle is packaging compatibility only; a virtual-display start is not a desktop result; a VM is never physical; a derivative gets no level from its base.
- **C, Flatpak:** Flathub's policy was read again and verified the same day; it forbids AI-assisted manifests and AI-driven submissions. No manifest was written. Flatpak stays a documented limitation, with [Phase 8.5's specification](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers) as the input for a manifest the developer writes and submits personally.
- **D, desktop runs:** new disposable VMs, made from official cloud images and deleted afterwards (`tools/qa/rc-1-part-8-desktop/`). The existing QA VMs were not touched.
- **E, AUR:** the upstream PKGBUILD stays in the repository; no AUR submission.
- **F, pushes:** focused commits, fast-forward pushes to `origin/rc-1` only.
- **G, closeout:** PASS WITH DOCUMENTED LIMITATIONS, recorded as the delegated technical closeout. It is not an approval to publish; Part 9 is not started.
- **Still the developer's:** the fix and release disposition of [B-171](../BETA-BUG-TRACKER.md#b-171-linux-a-server-or-share-sign-in-kept-in-the-keyring-loses-its-token-when-reflux-restarts) and [B-172](../BETA-BUG-TRACKER.md#b-172-linux-the-first-sign-in-fails-while-the-keyring-asks-for-a-new-keyrings-password) (application changes, outside Part 8's packaging scope), every publication, and Part 9.

## 2026-12-11 — RC 1 Part 8, Phases 8.1 to 8.9 carried out as one programme

**Decided by the developer (2026-12-11)**, in the brief for Part 8's continuous execution. Record: [the closeout](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers).

- **Authorised:** implementing the packaging architecture and the approved formats; packaging scripts, manifests, build configuration, CI workflows and documentation; package lifecycle tests in disposable environments; narrowly scoped packaging fixes; preparing the release-chain changes without publishing.
- **Not authorised:** merging to `main`, force-pushing or rewriting history, tags, GitHub releases or drafts, publication to Flathub, the AUR or any repository, production deployment, store uploads, application features or refactors. Each push needs its own approval.
- **Defaults applied, each reversible and recorded in [Phase 8.1's reconciliation](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers)** (none is a decision of the developer's beyond this brief):
  - an upstream PKGBUILD in the repository, with no AUR (6);
  - no AppImage (9) and no ARM64 (10);
  - lifecycles in containers only (12);
  - libmpv from each distribution's own repositories, RPM Fusion never required (14);
  - `1.0.0-rc.1` kept (17);
  - `secret-tool` as a weak dependency in every format (19).
- **Left to the developer:** support levels, the Flatpak (author and channel), VMs and root in them, AUR publication, whether the RPM and Arch package go on the public release, and pushing Part 8's commits ([the list](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers)).

## 2026-12-11 — RC 1 Part 8, Phase 8.0 started as research and planning only

**Decided by the developer (2026-12-11)**, in the Phase 8.0 brief. Record: [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers).

- **Phase 8.0 is research, repository investigation and planning only:** no RPM, PKGBUILD, Flatpak or AppImage implementation; no application, dependency, Gradle, Kotlin, version, CI or release-chain change; no candidate, tag, release, upload, deployment, publication or change to `main`. Documentation on `rc-1` only.
- **Its outputs are proposals.** The support matrix, the packaging architecture (a shared Linux payload with per-format backends) and the answers in its decision register are recommendations; none is adopted until the developer decides it, and this entry decides none of them.
- **Result (2026-12-11):** Phase 8.0 complete, PASS WITH LIMITATIONS (some upstream documentation could not be read automatically). Decisions 2, 3, 10, 13 and 14 of the register block Phase 8.1's design.

## 2026-12-11 — RC 1 Part 7 closed; release postponed; Parts 8 and 9 added

**Decided by the developer (2026-12-11)**, after Part 7's Phases 7.0 to 7.4. Closeout: [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline). Plans: [Part 8](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers), [Part 9](../roadmap/releases/V1.0.md#the-release-candidates).

**Decision:** public release execution is postponed until after Part 8 and the fresh release-readiness process of Part 9.

**Reason:** the developer identified an important distribution gap. Reflux has a Debian-based installer, but no equivalent packaging or qualification for Fedora and RPM-based, Arch-based or immutable Linux distributions, and wants that work completed before the next authoritative release-readiness assessment.

**Consequences:**
- **Part 7 is closed** as RC1 Qualification & Release Preparation Baseline: completed with limitations, release publication postponed. It did not fail; it produced a verified candidate and a readiness baseline. Its phases stay as recorded: 7.0 baseline, 7.1 qualification, 7.2 candidate build and verification, 7.3 distribution readiness assessment, 7.4 conditional go/no-go, 7.5 release execution handoff **prepared and not executed**.
- **Part 7's CONDITIONAL GO is historical,** not current approval. [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline) is superseded for execution; following it authorises nothing.
- **Part 8 (Linux Distribution Compatibility & Installer Expansion)** will implement and qualify support beyond Debian: Fedora and RPM-based, Arch-based, immutable and atomic distributions (Flatpak), and portable formats, with a support matrix from evidence. It **supersedes, for the next release, two earlier exclusions:** "no `.rpm` in RC 1 and none planned" (2026-12-04) and "Flatpak, AppImage and Snap left to V1.3's evaluation" (RC 1 plan); what moves out of V1.3 is Part 8, Phase 8.0's question. Packaging, installer, build-chain and installer-documentation work is Part 8's approved scope; the application's fix-only freeze otherwise holds.
- **Part 9 (Final Release Readiness, Documentation Consolidation & Publication)** is the authoritative release milestone: it consolidates the documentation, reassesses every issue and limitation, qualifies the final Linux matrix and requalifies Windows, Android and (if included) Fire TV, builds a fresh candidate, verifies it, and produces a new risk register and go/no-go before the developer's explicit approval and separately authorised publication.
- **No existing candidate is automatically promoted or reused.** Run 48641121371 (`77f4aac`, `1.0.0-rc.1`) is evidence; its files were kept until 2026-12-24T20:47:54Z and nothing depends on them. A fresh candidate is required if application or packaging source changes (it will).
- **Versioning is unchanged:** stable `1.0.0`; candidates `1.0.0-rc.N`, never `0.9.0-rc.N`; betas `0.9.0-beta.x` (2026-12-09). Whether the eventual candidate is `1.0.0-rc.1` or later is Part 9's decision from the actual history.
- **RC 1 is no longer "seven parts":** the plan has nine, and is not capped there; further parts only by the developer's decision.
- **No release date is promised.** No tag, GitHub release or draft, store submission, production deployment, merge to `main` or announcement is authorised by this decision, and the old Part 7 authorisations (the candidate dispatch under the overnight brief) are spent.

## 2026-12-11 — RC 1 Part 7, Phases 7.1 to 7.4 run overnight: the candidate is built, the verdict is CONDITIONAL GO, nothing is published

**Made under the developer's overnight brief of 2026-12-11** (execute 7.1 to 7.4 autonomously; prepare 7.5; publish nothing). It does not delegate the release. Evidence: [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline) to [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline).

- **The candidate was dispatched once** (`release.yml`, `candidate: true`, no tag) on `rc-1` at `77f4aac`: run 48641121371, its `release` files kept until 2026-12-24T20:47:54Z. The promotion commit `release: 1.0.0-rc.1` (`1b7d871`) and three small commits (a changelog known issue, a website test, the release notes naming the `.deb`) were pushed to `rc-1` to make it. No application code changed.
- **Verdict: CONDITIONAL GO.** No release blocker is known; the conditions are the `.deb`'s `dpkg` lifecycle (blocked: no root, and a throwaway root environment was refused by the session's permission check and not worked around), physical acceptance and the upgrade from Beta 3 on the developer's devices, Fire TV captures, Google Play production access (pending), and the developer's decisions.
- **B-161, B-165 and B-169 are carried as known issues** in the release notes, not closed and not accepted as limitations: that acceptance is the developer's. B-161's and B-165's retests need the laptop's Ubuntu and a person's ears.
- **Not done, by rule:** no tag, draft, release, store upload or submission, website deployment, merge to `main` or announcement.

## 2026-12-11 — RC 1 Part 7 in six phases, each outward step on the developer's word

**Decided by the developer (2026-12-11)**, in the RC 1 Part 7 brief. The plan is [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-7-qualification-and-release-preparation-baseline).

- **Part 7 has six phases:** 7.0 the Windows environment and release baseline; 7.1 final qualification and release blockers; 7.2 the candidate build and artifact verification; 7.3 distribution and store readiness; 7.4 the final go/no-go review (GO, CONDITIONAL GO or NO-GO); 7.5 release execution. Each phase starts only when the developer starts it.
- **Windows is Part 7's control environment.** The QA VMs on it may be used for Linux qualification. A VM result qualifies packaging and desktop behaviour in that guest, never a physical GPU, display path or sound card, and cannot establish B-161's condition.
- **Publication is 7.5's alone, on the developer's explicit approval for each action:** the tag, the pre-release, each store upload and submission, the website's production deployment (a merge to `main`), and any announcement. A GO in 7.4 does not authorise it. In 7.0 to 7.4 pushes of documentation to `origin/rc-1` are authorised; a tag, a release or draft, a dispatch that could publish, a store action and a merge to `main` are not.
- **The version and targets stand:** `1.0.0-rc.1`, tag `v1.0.0-rc.1`, stable target `1.0.0`; betas keep `0.9.0-beta.x`.

## 2026-12-10 — RC 1 Part 6: Linux qualified with documented limitations; B-159 fixed by drawing three-plane frames on Intel; B-168 fixed in Java's toolkit

**Made in RC 1 Part 6 under the developer's delegation for that phase (2026-12-10).** Part 6's brief delegates its technical decisions and its verdict. It does not delegate the release, or a decision to ship with or without Linux. Evidence: the [qualification report](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation) and [results](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-6-linux-qualification-and-stabilisation).

- **Verdict: PASS WITH DOCUMENTED LIMITATIONS** for the scope the report states (Ubuntu 26.04, GNOME on Wayland, Intel Arrow Lake rendering, physical; KWin nested on the same machine). The limitations it lists are not release blockers; none hides a known serious defect.
  - **The first verdict, FAIL, is superseded.** It was written the same day, before the developer's own test, because B-159 was demonstrated, not reproduced off-screen and not fixed. The developer then reproduced it on screen; Part 6 reproduced it under capture, found where it is and fixed it. The rule that gave FAIL ("a demonstrated serious playback defect fails qualification") is unchanged; B-159 no longer meets it.
  - **Consequence:** Part 7's Linux prerequisites are those in the report's section 15. Whether RC 1 is released, and with what, stays the developer's decision.
- **B-159 is fixed by converting two-plane frames to three planes before libmpv draws them, on Intel's OpenGL only.**
  - **Evidence:** on the developer's screen, two-plane frames (NV12, P010) were drawn corrupted whatever made them, hardware or software decoding, while the decoded frames themselves were identical; three-plane frames were never corrupted. The original episode, after the developer's own order of play: 10 of 10 corrupted without the change, 0 of 10 with it.
  - **Mechanism:** mpv's `lavfi=[noformat=…]`, naming the two-plane formats and the big-endian three-plane ones (without them, FFmpeg's choice for 10-bit was converted straight back to P010: the first form failed under test). Applied only when the drawing GPU is Intel's; `REFLUX_RENDER_PLANAR=no` turns it off.
  - **Alternatives rejected:**
    - software decoding on Intel: it avoids two-plane frames too, but gives up the hardware decoder for every film, and would still corrupt any software-decoded film whose format is two-plane;
    - `vf=format=yuv420p10` (V8, V11): correct for 10-bit, but forces one depth on every film;
    - `opengl-pbo=no`, `INTEL_DEBUG=noccs` or `nofc`: measured on screen, none removes the corruption;
    - a newer Mesa or Intel media driver: changes the developer's system, and nothing found upstream says one fixes it.
  - **Cost:** about a third of one processor core more at 2160p; the decoder never dropped a frame.
  - **Consequence:** which part of Intel's driver corrupts two-plane textures remains unknown. If a later Mesa is shown to draw them correctly, the filter can be limited by version.
- **B-168 is fixed by telling Java's X11 toolkit that KWin on Wayland does not reparent.**
  - **Mechanism:** the toolkit's own switch (the one `_JAVA_AWT_WM_NONREPARENTING` sets), set once at start-up, only on a Wayland session with KWin as XWayland's window manager. `REFLUX_KWIN_RESIZES=0` turns it off.
  - **Evidence:** a plain Java frame reproduces the defect and the switch removes it. The fix passed with and without it in a nested KWin 6.6.7.
  - **Alternatives rejected:**
    - setting the environment variable from a launcher script: it would not cover every launcher (the tarball, the `.deb`, Steam, a desktop entry);
    - forcing sizes or a delay after KWin's resize: it would hide the dropped events, not fix them.
  - **Consequence:** under KWin on Wayland, Java now reads KWin's frame extents for its insets.
- **Evidence classes.** A nested compositor on the physical GPU, with a private sound graph, was used while the developer's session was in use and the VMs could not run: physical (off-screen). After the developer authorised control of the desktop (the B-159 incident), runs on the real session are physical (on screen). Neither is presented as a VM result, and off-screen results are never presented as display-path or sound-card results.

## 2026-12-10 — RC 1 Part 5 closed; Part 6 (Linux qualification) and Part 7 (the release)

**Decided by the developer (2026-12-10)**, in the Part 5 closeout brief.

- **Part 5 is complete** as preparation and review ([closeout](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness)). Its completion does not mean every platform is qualified.
- **RC 1 gains two parts.** **Part 6: Linux Qualification and Stabilisation** takes the Linux issues Part 5 handed over (B-159, B-161, B-165, B-168 and the limitations in the closeout). **Part 7: Release Candidate 1 Execution and Publication** takes Part 5 Phase 3's execution: the promotion commit, the candidate run, the tag, the GitHub pre-release, the store tracks, the website, and physical acceptance. **Part 6 must be complete before Part 7 begins.** Part 6 is planned separately.
- **RC 1 is a genuine candidate.** It is a build expected to become `1.0.0` if nothing significant is found. It is not published with a known major or release-blocking defect. A significant problem found after RC 1 is published is evaluated and may lead to `1.0.0-rc.2`. This does not permit carrying known blockers into RC 1. Path A and Path B (2026-12-09) stand.
- **The final readiness review's conditional GO** (2026-12-10) is an assessment of preparation, not approval to publish. Whether a Linux issue blocks RC 1 is decided after Part 6.
- **Google Play production access** was applied for by the developer on 2026-12-10 and is under Google's review. No outcome is assumed. Open testing stays unavailable until Google approves, and the track for RC 1 remains the developer's decision (2026-12-09, "Store tracks").

## 2026-12-09 — RC 1 gains Part 5: Linux risks, website, release readiness and the release of `1.0.0-rc.1`

**Decided by the developer (2026-12-09)**, in the RC 1 Part 5 brief. This is the explicit decision RC 1's plan requires before a part is added ("Further parts only by an explicit decision of the developer"). The plan is [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness).

- **RC 1 has a Part 5**, the last major programme before the candidate: Phase 0 (documentation, current), **Phase 1** (Linux qualification and fixes: B-159, B-160, B-161 and a Linux regression pass), **Phase 2** (the website's redesign and the preparation of every release channel and asset), **Phase 3** (the release of `1.0.0-rc.1` and its verification). Parts 3 and 4 stay closed and are not reopened.
- **Versions.** The official version stays `0.9.0-beta.3` until Phase 3's `release: 1.0.0-rc.1` commit; the candidate is `1.0.0-rc.1` (as decided earlier today) and its tag `v1.0.0-rc.1`. RC 1 does not become stable by itself: after its testing the developer chooses **Path A** (no release-blocking defect: a separate stable `1.0.0` process, from RC 1's commit with only the version changed) or **Path B** (release-blocking defects: fixed with regression tests, then `1.0.0-rc.2`). A published candidate is never replaced, rebuilt or retagged.
- **Linux in Part 5 is qualified in VMs only**: `Reflux-QA-Ubuntu-26.04` and a CachyOS VM (to be created), with containers and hosted CI. No physical Linux testing is planned. The 2026-12-04 rule stands (a pass in the Ubuntu QA VM is Verified (Linux VM) and closes an issue's Linux acceptance) **where the VM exercises the issue's acceptance conditions**. B-159 (Intel hardware decoding, `vaapi-copy`) and B-161 (a 4K HDMI display scanned out by another GPU at 143.85 Hz) depend on hardware a VirtualBox guest does not have: a clean VM result for them is "not reproduced in the VM", never Verified, and never presented as physical GPU qualification. Their final disposition, and whether any remaining risk ships, is decided at Phase 1's exit, not here.
- **The Ubuntu `.deb` is an RC 1 deliverable** for Ubuntu 26.04 (Debian version `1.0.0~rc.1`). Ubuntu 24.04 is not claimed without its desktop check (2026-12-04). No `.rpm` or Flatpak.
- **The website redesign is Part 5's approved scope** (Phase 2). The fix-only freeze continues to govern the application: no feature or redesign of the application. Production deployment of the website (a merge to `main`) waits for Phase 3.
- **Store tracks.** This amends RC 1's exclusion "Production access on Play, Open testing, and production releases: 1.0's" in one respect: **RC 1 may go to Play's Open testing if, and only if, the account already has production access** (Google makes Open testing available only then) and the developer approves the track at Phase 2's exit; otherwise RC 1 goes to Closed testing as the betas did. Applying for production access and production releases stay excluded. Amazon's route for RC 1 (a Live App Test version, as RC 1's acceptance names, or a submission for a public listing) is decided at Phase 2's exit. Nothing is submitted before Phase 3.
- **Not authorised in Part 5 without a further decision:** Vega OS builds or claims; stable `1.0.0`; tester recruitment or announcements; Windows signing or a Store package (G-WIN's route stays open; its eligibility check is done in Phase 2).
- **Open for the developer**, with where they fall: listed in [Part 5, "Open decisions"](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness).

## 2026-12-09 — RC 1 Part 4 closed; the DualSense checks carried, C4 judged on a display at least as fast as the film

**Decided by the developer (2026-12-09)**, at Part 4's closeout ([results](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-4-windows-qualification)).

- **Part 4 is closed.** Every check has a result; what was not passed is named as such.
- **The DualSense checks are blocked, not passed:** no DualSense is available, so they cannot be done physically. They are carried as a known gap; the evidence for PlayStation controllers stays the simulated controller tests and `ControllerGlyphTest`'s measured marks (the triangle among them). Not to be reported as verified.
- **C4 (60 fps) is judged on a display at least as fast as the film.** On a slower display a player that keeps the picture with the sound must drop at least (film rate − display rate) frames a second; those drops are recorded, not counted against C4. Measured for B-164: at 59.951 Hz Reflux dropped 10 frames in 4 minutes and the same libmpv in its own window 11 (the minimum is about 11.8); at 143.912 Hz none, windowed and full screen. Part 3's plan, where C4 is written, is closed and is not edited; this entry and Part 4's plan carry the reading.

## 2026-12-09 — RC 1 is numbered `1.0.0-rc.1`; Part 4 begins

**Decided by the developer (2026-12-09)**, in the RC 1 Part 4 brief.

- **The release candidates for 1.0 are `1.0.0-rc.N`, starting with `1.0.0-rc.1`; never `0.9.0-rc.N`.** This replaces "then release candidates `0.9.0-rc.N`" in the 2026-10-17 rebaseline and VERSIONING.md's stage table, which now says so. The order is unchanged (beta, then rc, then release) and every number still increases: `1.0.0-rc.1` is `versionCode` 1000061 and Windows 1.0.61, above Beta 3's 90033 and 0.9.33, and `1.0.0` (1000099, 1.0.99) is built from the final `1.0.0-rc.N` with only the version changed. It is the number Part 2's local qualification build already carried (2026-12-06).
- **The official version stays `0.9.0-beta.3` throughout Part 4.** Cutting `1.0.0-rc.1` (the version change, tag, release, stores) is release preparation, after Part 4, and only when the developer asks.
- **Part 4 (Windows) starts from `a0ff9a5`**, the commit that closed Part 3 administratively on 2026-12-08 ([its handover](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-3-physical-linux-qualification)). Part 3 stays closed: Linux findings made during Part 4 are recorded for a separately authorised task, not worked on.

## 2026-12-07 — RC 1 Part 2 complete; OD-4, B2-013 and B2-014 resolved

**Decided by the developer (2026-12-07)**, after checking the keyboard, the PIN pad and a controller by hand on the Pad 7, the Phone (2a) and the Fire TV.

- **OD-4 is resolved.** The keyboard and PIN pad are accepted as implemented under the 2026-11-30 decision in code (above, "The controller's keyboard"): an Xbox keyboard's order with its buttons on its keys, in Reflux's own look; Enter is the word on the key that was Done, and the PIN pad keeps Done. No reference picture was needed. **B2-013** (the Xbox-style keyboard) and **B2-014** (the compact PIN pad) are resolved: implemented and checked by hand.
- **C1, the Search keyboard's placement: it stays docked at the foot**, as the Phase One comparison recommended ([PHASE-ONE-RESULT.md, section 5](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life)). The prototype under the field stays test-only.
- **The controller after a touch (I1, I2; B-153, B-155, B-156)** is accepted on the developer's own check with the GameSir G7 Pro on all three devices ([VERIFICATION.md](../verification/VERIFICATION.md#rc-1-part-2-the-developers-controller-check-and-the-closing-evidence-2026-12-07)).
- **RC 1 Part 2 is complete** on `3c4a875` and its record ([PHASE-TWO-RESULT.md, section M](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life)). The fix-only freeze begins, as decided on 2026-12-04. Part 3 (physical Linux) is next; Part 4 (Windows) follows it.

## 2026-12-06 — RC 1 gains Part 3 (physical Linux) and Part 4 (back to Windows); trakt.tv out of the link check; diagnostics a future proposal

**Decided by the developer (2026-12-06)**, in the RC 1 Part 2 final completion brief. This is the explicit decision RC 1's plan required before a part could be added ("No Part 3 is planned … extended only by an explicit decision").

- **RC 1 has four parts, then release preparation.** Part 1 (consolidation) and Part 2 (UX, installers, quality of life, and the Windows-side qualification it can do) as before. **Part 3: physical Linux qualification** on the developer's Ubuntu laptop: the `.deb`, GPU and drivers, hardware decoding, playback and audio (with B-139), desktop integration, performance, and every historical Linux issue ([its plan](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-3-physical-linux-qualification)). **Part 4: back to Windows**: synchronise, the full suite, the installer in the clean VM, Steam, controllers, and the cross-platform regression of Part 3's changes ([its plan](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-4-windows-qualification)). Release preparation (version, tag, notes, stores) comes after all four and is not part of any of them.
- **The fix-only freeze** begins when Part 2 is complete, as decided on 2026-12-04; Parts 3 and 4 are qualification and fixes within it.
- **Windows installer qualification (D) uses a clean Windows 11 VM** (VirtualBox on the development machine, from a Microsoft ISO), recorded as a VM, never as physical.
- **trakt.tv is not asked by the website's link check** (`website/scripts/check-links.mjs`): it answers 403 to automated requests from GitHub's runners and from the development machine, while the pages are up for a person; the same treatment as gnu.org (B-098). The links stay on the site.
- **Diagnostics reporting and optional analytics** are a future product proposal, not RC 1 scope ([DIAGNOSTICS-PROPOSAL.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/research/DIAGNOSTICS-PROPOSAL.md)); nothing is implemented, and statistics stay off.

## 2026-12-05 — RC 1 Part 2, Phase Two: the Ubuntu package, subtitle appearance, Home's hero suggestions and rows, the interface size

**Context.** RC 1 Part 2's Phase Two mandate (sections D to R; [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life)). What was done and what is outstanding is [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life).

- **The Ubuntu package (E).** A jpackage `.deb` (`reflux`, `/opt/reflux`, `Depends: libmpv2` beside the runtime's own dependencies) built in the release's Linux job beside the tarball. Its maintainer scripts install the desktop entry (`StartupWMClass=reflux`) and the hicolor icons and remove them on `apt remove`; the data folder stays through remove and purge. A packaged Reflux writes no per-user entry and removes an archive's one (`lib/installed-by-package`). The dependency names are the t64 ones, so Debian 12 cannot install it; it is not a supported target. Ubuntu 26.04 stays the one target, supported only after the physical laptop check (outstanding).
- **Subtitle appearance is the profile's (J).** Size, position, text colour, background and its opacity, outline and shadow, and a reset, kept per profile (`subtitles.style`), reached from the last line of the player's Subtitles list. Picture subtitles are never recoloured; styled (ASS) subtitles keep their own look and take only size and place, as mpv's `sub-ass-override=scale`. Where an engine cannot keep ASS styles (Media3), they are treated as plain text. Subtitles are lifted by the bar only (not by an open list), so they no longer jump (B-137).
- **Home's hero suggestions (K).** The hero shows up to ten works: the featured work first (its rule is unchanged), then others with a backdrop, ready before away and unwatched before watched, from the best rated, shuffled once for the run and the profile, each once. It moves on every 8 seconds without interaction; never under reduced motion or a screen reader, while hovered or focused, when paused, or while scrolled away. Dots bottom right (under the words on a phone), previous, next and pause.
- **Home's rows are the profile's to choose and order (L), within Reflux's rows.** Each kind of row (Collections and Genres as groups) can be hidden or moved; the hero is not a row; a reset returns the default. Reached from the profile's settings ("Home").
- **The interface size (O).** A device setting, 90 % to 150 % (default 100 %), applied to the density before layout, so a larger size on a narrow window takes the narrower layout. The picture and the engine's subtitles are not scaled.
- **X in the full player (I5).** A controller's X takes the skip on offer (intro, recap, credits) while it is shown, with its hint; browsing, X stays Quick View.
- **IntroSkipper (R).** The roadmap has no IntroSkipper or media-segment item; skips stay chapter-based. Nothing was removed.

## 2026-12-04 — RC 1 Part 2, Phase One: one home for each setting, Profile's pages stacked on a phone, the playback details behind Advanced

**Context.** RC 1 Part 2's sections A to C, within the scope approved for Part 2 ([RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life)). The direction for the player's Info was decided earlier the same day ("RC 1's fix-only freeze, V1.5 exploring, the TV mini-player, and the player's Info"); the route was left to a prototype. The result is [RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life).

- **One home for each setting.** The open profile's own settings (name, PIN, clearing its watch history) are on its Profile page with switching and logging out; Settings is the device's and Reflux's. The duplicates go: Settings' Switch profile and Log out, and the open profile's own Manage menu (NAVIGATION.md, section 1).
- **What a phone's Profile opens is stacked above it.** Downloads, Sources and Settings chosen on a phone's Profile page open above it, and Back returns to it with its place and focus; chosen from the navigation, utility destinations stay sections. This amends NAVIGATION.md's rule that Back from a section goes Home, for that one case.
- **The playback details' route is Advanced.** The details are the one row of an Advanced tab, last among the lists; holding the lists' input was not taken, because a remote without a Menu key would have no route. The report's contents are unchanged (PLAYBACK.md, section 19).
- **The keyboard stays docked.** The placement comparison (C1) recommends keeping it; the choice is the developer's and is open. The prototype under the field is test-only.
- **Not decided here:** OD-4's questions on the keyboard and PIN pad; B2-013 and B2-014 stay open by the developer's word.

## 2026-12-04 — Linux without a Secret Service: sign-ins for the session only, never written down in the open (A-09)

**Decided by the developer (2026-12-04)**, in the RC 1 Part 1 brief, for the security finding A-09 of the Beta 3 audit. This **supersedes one clause** of the entry "2026-10-14 — Desktop source connections live in the system's credential store" ("Where no Secret Service answers …, connections stay in the database"); that entry is not changed, and the rest of it stands.

- **The finding.** On a Linux desktop without a Secret Service (a bare window manager, a locked-down session, a container), a new server token or share password was stored in the library database as it was. The diagnostics log said so; the person signing in was not told.
- **Decision.** A new sign-in is never written to disk in the open. Without a Secret Service the desktop keeps it **in memory for this run of Reflux only** (`SessionSeal`): the database holds a reference (`session:v1:<id>`), never the secret. The source works until Reflux closes; after a restart it stays in the library, with everything read from it, and shows as not connected until it is signed in to again (its reference opens to nothing; nothing is thrown). The Sources connect screen says so before the person signs in, and how to get secure storage (install or unlock GNOME Keyring or KWallet). The diagnostics log says the same once at start, with no secret.
- **What is not done.** No encryption scheme of Reflux's own: a key kept beside the database protects nothing and would look as if it did. No migration: a connection an earlier version stored in the open is **left exactly as it is and keeps working**; it is neither moved, rewritten nor deleted (moving it needs a store, and deleting it needs the person's consent). When a Secret Service answers again, new sign-ins go to it as before; an old session reference is not moved.
- **The PIN key** (a profile PIN's verifier key; 2026-11-19) is not kept for the session only: a PIN that stopped working at every restart would lock a profile. Without a Secret Service it is kept as before (stated as a lock on the interface only).
- **Windows, Android, and Linux with a Secret Service are unchanged.**
- **Evidence and tests:** `CredentialStorageTest` (desktop engine); `SourcesUiTest` for the note; VERIFICATION.md, "RC 1 Part 1". V1.3's "Linux credentials without a Secret Service" (an encrypted local store after a security review) stays where it is: this decision is the safe behaviour until then, not that feature.

## 2026-12-04 — RC 1 Part 1: how it is accepted (the Linux VM, automation) and the authority it runs under

**Decided by the developer (2026-12-04)**, in the RC 1 Part 1 brief.

- **Linux desktop acceptance takes place in the Ubuntu QA VM** (`Reflux-QA-Ubuntu-26.04`: Ubuntu 26.04, GNOME on Wayland with Reflux through XWayland, VirtualBox 7.2 with 3D acceleration, libmpv 0.41). A pass there satisfies an issue's Linux acceptance and is recorded as **Verified (Linux VM)**, never as physical. Physical Linux testing is not required to close an issue. Automated Linux tests, containers, the desktop VM and physical Linux stay distinct kinds of evidence; a container alone never stands for a desktop. This replaces the earlier rule that Linux issues waited for a physical Linux desktop (CLAUDE.md, AGENTS.md and VERIFICATION.md now say the same). **V1.0's criteria are not changed**: criteria 7 and 12 stay as written (2026-12-04, release-gate decisions).
- **Part 1 is accepted without manual testing.** Automated, simulated, fixture-based, emulator and VM evidence; physical devices only where attached and driven by automation. A behaviour that cannot be tested this way is recorded with its exact limitation, and the strongest evidence available, never as passed. Simulation is never said to prove a controller's firmware, a driver or a device's hardware.
- **Authority.** The developer delegated Part 1's technical, implementation, prioritisation and disposition decisions to the work itself, within these limits: no release or publication, no store console change, no tag change or history rewrite, no deletion of evidence or IDs, no Part 2 scope (the `.deb`), no change to the version, and no change to a decision already recorded here (OD-3, B-061's option A, B2-015's need for a physical recording, V1.1's features B-027, B-038 and B-040, B-056's deferral).
- **Acceptance is the developer's, per release.** Tracker entries whose only outstanding item was the developer's acceptance or look are not left open for it: Part 1 records their evidence as it stands, and the developer's acceptance of a release is the release's own step, not each issue's.

## 2026-12-04 — RC 1 release-gate decisions: B-061, Ubuntu, .rpm, G-WIN and physical hardware

**Decided by the developer (2026-12-04)**, on the evidence and recommendations in [RC 1, "Release-gate decisions"](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#release-gate-decisions). This settles the five questions the entry below left open; that entry is not changed.

- **B-061: option A.**
  - *Decision:* not a V1.0 blocker on the available evidence; RC 1's release notes list it as a known issue, worded cautiously. This settles OD-16.
  - *Evidence:* one crash, never reproduced; the suspected cause (a removed Direct3D device whose Skia context is closed, not abandoned) is a hypothesis from reading Skiko's source; Skiko 0.157 tears down the same way, so a newer Skiko is not shown to fix it; no crash log was found afterwards.
  - *Deferred:* option B (the fixed crash-log location carried by the support report) is not implemented in RC 1; the upstream report is not filed. *Not authorised:* option D.
  - *Conditional:* further diagnostics or upstream action only if the crash recurs or new evidence justifies it, with the developer's approval where needed.
- **Ubuntu: 26.04 is the `.deb`'s initial target.**
  - *Decision:* 26.04 first; 24.04 not supported initially; no `.deb` for 22.04 (it lacks `libmpv2`), whose users keep the tarball.
  - *Evidence:* 26.04 with libmpv 0.41 on the developer's laptop and the QA VM; 24.04 in containers and WSL only, with desktop playback and the current renderer unverified.
  - *Condition:* 26.04 is not described as supported until the `.deb` passes RC 1 Part 2 section E's qualification. 24.04 is added only after a desktop-session playback check there succeeds and is recorded.
- **No `.rpm` in RC 1.**
  - *Decision:* RC 1's Linux installer scope is the Ubuntu `.deb`; RPM packaging is not required. Other distributions keep the tarball.
  - *Evidence:* Fedora has container evidence only.
  - *Deferred:* broader Linux packaging stays with V1.3's Flatpak evaluation and later packaging decisions. No `.rpm` is committed anywhere.
- **G-WIN: the eligibility check runs during RC 1; the route is not chosen yet.**
  - *Decision:* the check is done and its evidence recorded in RC 1 (eligibility, signing options, and the Microsoft Store's requirements, which have not been researched). The route stays among code signing, Microsoft Store distribution, and intentionally unsigned with a documented reason; the repository holds no evidence to recommend one.
  - *Installer half:* provisionally satisfied by the installer shipped in Beta 3 (2026-12-02, "Beta 3 Phase 4"), subject to RC 1 Part 2 section D's audit confirming its evidence meets the requirement.
  - *Signing and distribution half:* not satisfied. **G-WIN stays open**, and V1.0 criterion 17 with it, until the route is chosen and applied; running the check does not complete it.
- **Physical hardware: V1.0 criteria 7 and 12 stay as written.**
  - *Decision:* no missing physical qualification is waived or accepted as a gap: a Google TV device and its remote, a PlayStation controller, physical results on a released build, and a large-library baseline remain required. Automated tests, emulator and VM runs, physical qualification and release acceptance stay distinct; none substitutes for another.
  - *Tester target:* BETA.md's 15–20 testers is a beta-testing target, not a V1.0 release gate; no criterion sets a tester count, and none is added.
- **Open as execution, not policy:** the `.deb`'s qualification on 26.04; the 24.04 desktop check if 24.04 is to be added; G-WIN's eligibility check and then the developer's choice of route; the installer audit; the physical checks of RC 1 and the 1.0 gate.

## 2026-12-04 — RC 1's fix-only freeze, V1.5 exploring, the TV mini-player, and the player's Info

**Decided by the developer (2026-12-04).** These settle questions the entry below left open.

- **RC 1's scope lifecycle** ([RC 1](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#scope-lifecycle-and-the-fix-only-freeze)). Before and during Part 1: consolidation, evidence and approved corrections. During Part 2: its approved UX, installer, quality-of-life and testing scope. **After Part 2 is complete, a fix-only freeze** until the candidate is cut: no new features, UX redesigns or scope expansion; only bug fixes, regressions, stability work and release-blocking corrections; any exception by the developer's explicit approval. Cutting the candidate still depends on RC 1's exit criteria and acceptance. This replaces the 2026-12-02 proposal's feature freeze.
- **The TV mini-player is an unassigned research candidate.** No release; to be reconsidered when the television experience and playback workflows are planned.
- **V1.4 is Planned** (personalisation and power-user customisation; customisable Home sections belong to it; its other items stay candidates). **V1.5 is Exploring** (the household and profiles direction is approved; its detailed scope is not established, and none of its candidates is committed). The public roadmap shows the same.
- **The player's Info.** The technical Info list is not an ordinary item of the player's menus. It stays reachable through a deliberate advanced shortcut or secondary route that needs no setting turned on. The support report may include or link to it but must not be the only way in. The exact route is an implementation detail of RC 1 Part 2, section B, chosen by prototype with every input.
- **Not decided here, and still the developer's:** B-061's disposition, the supported Ubuntu versions, an `.rpm`, G-WIN, and the physical-hardware criteria at the 1.0 gate. Their evidence and recommendations (not decisions) are in [RC 1, "Release-gate questions"](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#release-gate-decisions).

## 2026-12-04 — RC 1 in two parts, V1.4 and V1.5 themes, and the roadmap under docs/roadmap

**Decided by the developer (2026-12-04).**

- **RC 1 has two parts**, workstreams of one release candidate, not separate versions ([RC 1](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md)):
  - **Part 1, bug and finding consolidation:** reconcile the tracker, B2-001 to B2-019, audits and earlier fixes against the current code; produce dispositions on evidence and the V1.0 blocker list. The developer adds smaller findings when Part 1 begins; they are not recorded before then.
  - **Part 2, UX, Linux installer and quality of life:** settings and profile structure, the player's menus and an episode browser, the search keyboard's placement (by prototype comparison), the Windows installer audit, the Ubuntu `.deb`, a full UI walk on every form factor, and automated UI coverage.
  - **No Part 3** is planned; RC 1 is extended only by a further explicit decision.
- **This narrows the RC 1 proposal's feature freeze** (2026-12-02): Part 2 reworks existing screens. Capabilities placed in V1.1 and later stay out. Whether a fix-only freeze applies after Part 2, before the candidate, is open.
- **The Ubuntu `.deb` is RC 1 Part 2's.** This records the change the 2026-12-02 entry anticipated: the M11 scope's "distribution packages are V1.x" no longer applies to the `.deb`. The tarball stays supported; Flatpak stays a V1.3 evaluation.
- **V1.4, personalisation and power-user customisation,** is a new release theme; customisable Home sections are assigned to it. **V1.5, the household,** keeps its theme; both directions are approved, their items candidates until scoped.
- **Research candidates with no release:** controller remapping (F-005, no longer suggested for V1.5), video-synchronised haptics (F-003, still deferred), whether controller rumble is worth keeping, automatic intro detection (separate from refining chapter-based skips), server-assisted playback negotiation beyond Jellyfin's. None is placed without a later decision.
- **Corrections of fact in the roadmap:** the collapsible sidebar (F-P1) is implemented and leaves V1.1; collections have an engine but no screen; Smart Search already filters, the Movies and Shows grids do not.
- **Documentation:** each release's plan is under `docs/roadmap/releases/` and research under `docs/roadmap/research/`; [ROADMAP.md](../ROADMAP.md) stays the entry point and the one statement of status. `docs/release/rc-1/` and `docs/product/V1.1-LIBRARY-RESEARCH.md` were moved there with `git mv`. The public roadmap gains the release candidate and 1.4 as stages.

## 2026-12-02 — Beta 3 qualified for beta distribution; the milestone closed; RC 1 planning

**Decided by the developer (2026-12-02).** **Beta 3 is QUALIFIED FOR BETA DISTRIBUTION; the Beta 3 milestone is complete.** Record: [BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#qualification-decision).

- **Basis.** Reflux is a hobby project whose primary user is its developer. The developer:
  - tested the released Beta 3 Windows build (from the website) and its installer in real use;
  - confirmed that the bugs of concern are fixed and that no known critical defect prevents moving forward;
  - accepts the remaining testing limitations.
- **Not Beta 3 gates:**
  - tester numbers or adoption;
  - an announcement;
  - an observation window that depends on testers' activity;
  - physical testing of every platform, or of devices that are not available.

  These remain useful, optional confidence work. The "INCONCLUSIVE" verdict and the final audit's "FAIL (exit not yet justified)" are replaced: both judged Beta 3 against these and against BETA.md's exit to 1.0.
- **Unchanged:**
  - the release is the existing candidate (`7113a04`, run 46826961179, promotion 46856456836, tag `v0.9.0-beta.3`); no new build;
  - no tester communication; the Play announcement stays unsent;
  - open issues stay tracked with their states, the 19 personal issues included (the developer disposes of them one by one);
  - B-061 stays an investigation, its mechanism a hypothesis, the upstream report unsent;
  - BETA.md's exit to 1.0 and the V1.0 criteria are not weakened; they are judged at RC 1 and 1.0.
- **Not authorised:** a stable release, 1.0, Beta 4 or RC 1's implementation.
- **RC 1:** planning only ([RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md)).
  - The developer requires a proper Linux installation on Ubuntu for RC 1: a native package with menu and dock integration and clean uninstall. This moves the earlier "distribution packages are V1.x" (the M11 scope, below) into RC 1 once RC 1 is authorised.
  - The plan recommends a `.deb` built by jpackage. Its decisions are listed there.
  - Implementation begins only on the developer's word.

## 2026-12-02 — Beta 3 qualification: the continuation mandate; no announcement; verdict INCONCLUSIVE

*(Its verdict is superseded by the entry above; the announcement decision stands.)*

- **The owner's "Continuation mandate and final qualification" (2026-12-02)** continues the standing mandate below with the same authority and the same limits.
  - The outcome vocabulary is now QUALIFIED, CONDITIONALLY QUALIFIED (only with the owner's explicit acceptance of named gaps), NOT QUALIFIED or INCONCLUSIVE.
  - Beta 3 qualification is never stable-release or 1.0 approval.
  - No Beta 4 or RC 1 work, whatever the outcome.
- **No Play announcement (the owner, final unless the owner changes it).** The prepared draft is not sent. The agent does not:
  - e-mail or contact the 12 closed testers or anyone else;
  - send invitations, reminders or announcements;
  - change tester lists or groups;
  - publish notes externally.

  The draft is kept and is not evidence of notification. The owner is not asked about it again.
- **Consequence recorded, not decided.** Day 0, as defined below ("the confirmed announcement date with testers able to install"), cannot occur, so the window cannot start as defined. The agent asks once whether the first day Play's statistics show 90033 on testers' devices may serve instead. Until then the window is not started and nothing is backdated.
- **Verdict: INCONCLUSIVE** ([BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#qualification-decision)).
  - Release integrity, CI and the absence of a known critical defect hold.
  - Physical, store-delivered and tester evidence does not exist yet.
  - This is the final audit's "FAIL (exit not yet justified)" in the new vocabulary, not a new finding.
- **B-061:** an upstream report is drafted for the owner ([B-061-UPSTREAM-REPORT-DRAFT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/engineering/B-061-UPSTREAM-REPORT-DRAFT.md)) and **not submitted** (an external communication).

## 2026-12-02 — Beta 3 qualification: the owner's standing operating mandate

The owner's "Beta 3 qualification: final operating mandate" of 2026-12-02 replaces approval of each step with a standing policy. Mission: bring Beta 3 qualification to a defensible conclusion (PASS, CONDITIONAL PASS or FAIL against BETA.md's exit and the V1 acceptance requirements) and prepare the Beta 4 versus RC 1 recommendation. Neither milestone is started.

- **Standing authority (no per-item approval):**
  - documentation, the observation register, the checklists, the tracker, VERIFICATION.md and this record, kept current and corrected where contradictory;
  - documentation-only commits pushed to `origin/beta-3` by normal fast-forward. Before each push: the whole diff reviewed; no source, build, workflow, signing, release or configuration file; no secrets or tester data; no evidence or ID lost;
  - normal CI runs and the investigation of their results;
  - approved non-destructive tests;
  - closing an issue when its documented acceptance criteria are demonstrably met.
- **Still needs the owner's explicit yes:** product source or behaviour; a build or candidate; publishing or distributing; Play tracks, releases, production settings or the production application; Amazon release or tester configuration; any external message or invitation; physical devices or their data; production data or services; signing or secrets; CI workflow configuration; `main`; force-push or history rewriting; deleting branches or tags; Beta 4 or RC 1. Silence is not approval.
- **The frozen candidate:** a confirmed defect needing code is recorded with its severity, platforms, the smallest correction and whether it needs a new beta build, then put to the owner. It is not fixed silently.
- **Reporting:** at meaningful milestones only, in the form Progress / Evidence / Remaining blockers / Owner action. No question already answered here is asked again.
- **Standing facts carried forward:**
  - the historical announcement is unknown; the draft is sent only by the owner or with the owner's authority;
  - Day 0 is the confirmed announcement date with testers able to install;
  - production access and Open testing are deferred (Open testing is locked until production access);
  - Fire TV invitations and the group are the owner's;
  - emulator evidence is never physical qualification;
  - B-061 open, its diagnostic not implemented;
  - B-123 operationally resolved, B-124 closed, neither reopened without new evidence.

## 2026-12-02 — Beta 3 observation: how `a2b6314` reached the remote; B-124 closed

- **The push of `a2b6314` was the agent's, within the owner's approval.** Evidence:
  - GitHub's activity record: push `448dad5→a2b6314` on `refs/heads/beta-3` at 2026-12-02 15:02:25 UTC by `Rifaque`, the owner's account and the credential this machine's git uses.
  - This clone's reflog: `refs/remotes/origin/beta-3`, "update by push" at 20:32:25 IST, the same instant. A push from anywhere else would show as a fetch here.
  - The agent's session record: at 15:02:20 UTC a command "Verify a2b6314 and push it" ran its checks, then `git push origin beta-3`, and printed `448dad5..a2b6314 beta-3 -> beta-3`.
  - The workflows it started (CI 46909724290, Release 46909724255): event `push`, actor and triggering actor `Rifaque`, created 15:02:28 UTC.

  No other account, automation or unknown credential is involved. The agent's report that it was "not by me" was a mistake: its working context no longer showed that call. No credential, permission or history was changed by the investigation.
- **`d269825`:** approved and pushed (`a2b6314..d269825`).
- **B-124:** closed by the owner as resolved, a transient external dependency failure; its history kept in full.
- **Fire TV:** the owner sends the invitations and manages Amazon's group; the register records the counts when given.
- **Play announcement:** not sent; the owner decides. The draft stays ready and the observation clock stays stopped.

## 2026-12-02 — Beta 3 observation: B-124 not re-run; Fire TV recruitment approved

- **B-124:** no re-run of the release rehearsal. CI 46883781738 passed every job on `cd18f0a`, and re-running the Linux archive job would also rebuild the dependent Android, Windows and provenance artifacts. Recorded as a transient Maven Central 429; the workflow is not changed.
- **`a2b6314`:** approved for pushing, and pushed by the agent at 15:02:25 UTC (`448dad5..a2b6314`); three Markdown files, no secrets or tester data, a fast-forward over `448dad5`. **Correction (2026-12-02):** this entry first said the commit was "found already" on the remote. That was wrong: the agent's own command pushed it, and the agent then lost sight of that call. The owner had the push investigated (below).
- **Fire TV:** recruiting 3 to 5 outside testers is approved. The owner sends the invitation (BETA-3-QUALIFICATION-CHECKLISTS.md, 5.1), collects the consented Amazon account addresses, and adds them to the group. The agent neither sends nor adds anyone; the register records counts only.
- **Announcement:** its past status stays unknown; the Play announcement is not sent until the owner approves it.
- Physical devices only with the owner's access and approval. Beta 3 stays frozen.

## 2026-12-02 — Beta 3 observation: the owner's decisions after the statistics reading

Recorded from the owner's instruction of 2026-12-02, after the Play statistics and Open testing reading.

- **Approved:** pushing `eedaeab`, `186f2d8` and `cd18f0a` to `origin/beta-3` (done: `851d708..cd18f0a`); continuing Beta 3 closed testing and qualification; continuing read-only monitoring of Play statistics and tester activity.
- **Deferred:** applying for Google Play production access; creating or enabling Open testing (locked for this account until production access, a verified finding to keep); any production release; Beta 4 and RC 1.
- **Announcement:** not assumed either way. Where no record establishes it, a draft for the 12-person list is prepared and not sent; the window is not started or backdated without evidence.
- **B-061:** stays open; its diagnostic is not implemented.
- **Amazon:** a recruitment plan only; nobody invited, no group or release changed.
- Beta 3 stays frozen: no build, no product code, no publishing.

## 2026-12-02 — Beta 3 observation: the owner's decisions on the day-0 report

The owner's answers to the observation session's day-0 report ([BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#verification-matrix)):

- **Push approved** for the two documents commits `703e850` and `851d708` to `origin/beta-3`, after verifying they are a documents-only fast-forward; `main` and the tag untouched.
- **B-123:** approved to delete exactly the three `main` cache entries 11440596935, 11440279609 and 11439734101 and to re-run only CI 46859162393's failed jobs. **No workflow YAML or cache-policy change.**
- **B-061:** the crash-log location (`-XX:ErrorFile` in the data folder, carried by the support report) is **not to be implemented now**; it is recorded as a candidate diagnostic for a future authorised build. B-061 stays open, its evidence preserved.
- **Android upgrade test approved** on a disposable `Reflux_Phone` emulator (Beta 2 90032, then Beta 3 90033 in place): a temporary WebDAV server only on `127.0.0.1`, disposable data and credentials, removed afterwards; never the owner's data; emulator results kept apart from physical qualification.
- **The testing window is not started or backdated** until the evidence of the announcement and of tester access is established; nothing is announced without the owner.
- **Scope:** Beta 3 stays frozen: no build, source change, publication, Beta 4 or RC 1 work.

## 2026-12-02 — Beta 3 released; the owner accepts the installer, the sounds and the motion

**The owner's acceptance (about 14:45 IST), in the owner's words:** the candidate's installer (its look and the title bar) "1 accepted"; the sounds (F-007) "2 accepted"; the motion (F-008) "3 excellent and accepted". This answers what the Phase 3 closeout named as not yet heard or seen. Nothing else is claimed as accepted by it; the Pad 7 stays substituted by `Reflux_Tablet7`.

**The release word.** The owner: "GO AHEAD: RELEASE REFLUX BETA 3.", authorising, each by name, the Play review and **Publish** on Closed testing - Alpha, Amazon's upload, listing and **Live App Test submission** (tester availability), `main` fast-forwarded to `7113a04`, the annotated tag `v0.9.0-beta.3`, promotion of candidate run 46826961179 without a rebuild, the GitHub pre-release, the publication record and the production website. Done the same day: [the runbook's record](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#release).

**OD-12 (Play's closed test on Beta 1) was overtaken.** The console showed `90032 (0.9.0-beta.2)` live on Closed testing - Alpha, last published 2026-11-22: Beta 2 had been uploaded there by the owner, though BETA.md still said "upload pending". Beta 3 (90033) replaced it on the same track.

**Left as they are, by the owner:** the two orphaned `emu.sh` scripts from the overnight run of 2026-12-02 (stuck waiting for emulators that are not running); `C:\rinst-tools`.

## 2026-12-02 — Beta 3 Phase 4: the owner's mandate, the Windows installer, and a candidate before its tag

**The mandate (the owner, 2026-12-02).** Finish Phase 3 and accept it on its evidence without the owner; do Phase 4 up to, and not including, publication. Publication, tags, `main`, testers and stores' public release wait for the owner's own words, "GO AHEAD: RELEASE REFLUX BETA 3." The Pad 7 is away: a tablet emulator stands in, said to be one. Nobody's eyes or ears are claimed where only a machine looked.

**A Windows installer beside the zip.** Supersedes "no installer yet" (2026-11-08, Beta 1). Inno Setup, pinned by SHA-256; for one person, without an administrator; the zip's own files, so there is one application; it replaces only files it put there and puts them back if it is stopped; it never touches the library; unsigned, as the zip is. Weighed: jpackage's MSI and EXE (WiX's plain pages, an administrator for some layouts); NSIS (as capable, harder to draw as Reflux); an installer of our own (a program to keep secure, for nothing more); no installer (a person who expects one has only a folder). Linux stays a tarball that adds its own menu entry.

**The candidate.** `0.9.0-beta.3` (VERSIONING.md, the release plan) is cut on `beta-3` as the promotion commit. The release workflow builds that commit as a candidate, signed by the upload key and attested, kept as a run's artifacts; the tag, later, promotes those very files. Weighed: tagging first (the owner's to do); building again in the morning (forty minutes, and other bytes than those tested).

## 2026-12-01 — Beta 3 Phase 3: what a running Reflux answers, what is out of sight, and what a panel keeps

Decided in the work, under the owner's Phase 3 mandate; none changes what the owner had decided (OD-2, the Windows dock, the keyboard's and PIN pad's design).

- **A running Reflux is one whose window answers (B-103, M1, N3).** It says it stays only once the thread its window is on has run the request. Starting, stuck and closing are told apart, waited for (30, 10, 10 s), and then Reflux opens as well, as Beta 2 does: a launch never ends with nothing to see. Rejected: a heartbeat (a process lives on with a stuck window), ending the stuck one (its writes are the viewer's), a message instead of a window.
- **One Reflux for one library, in one login session of one computer.** A Reflux elsewhere cannot come forward here, so it is not waited for and Reflux opens as well; the note names where it is by digests. Two writers on a library on a share is what Beta 2 allowed; whether it should be said on screen is the owner's.
- **Coming forward never moves focus** inside Reflux, and never asks Windows for more than it gives (M2): the launched one allows it; refused, the taskbar button asks for attention.
- **A video surface is in sight only while something plays in it or its engine is being made (B-113, after B-090),** and not over anything open over the page (B-115).
- **Something open over the page is what is moved in and pressed (B-109),** whoever opened it; Back always leaves it; what goes over everything closes it. The window's keys are its own windows' (B-112).
- **Keys of the Reflux keyboard grow with the system's text (B-111).** Their design at the ordinary size is the owner's and unchanged.
- **With motion reduced a change of page has no motion at all,** instead of one of no length, which the toolkit draws once where it begins (N5). What says a key is pressed or chosen stays.
- **A refresh that was joined is made though whoever asked first is cancelled (B-074).**

## 2026-12-01 — Start keeps opening Sources on rails and televisions (OD-3, B2-009); the Phase 2 finalisation

The owner's decision: **on a rail and on a television, a controller's Start (≡) keeps opening Sources** (the decision of 2026-11-24 stands); where there is a sidebar it shrinks it and back. B2-009 adds reach, and changes no established press. A remote's equivalent was not asked for and nothing was added. Also the owner's: B-110 may be corrected, without weakening what it asks.

**In the code (B-090, `662efc7`).** A video surface whose playback ended in the dock is out of sight until its engine has let go of it, instead of going to the whole window. Weighed: leaving it in the dock (it would show a dead picture over a page without a dock); asking the shell to remove it at once (the engine must leave a surface before the surface goes); the test waiting for the surface to have gone (it would have hidden a fault a person can meet). The plan asks Phase 2 to report a cause in the player's teardown before editing: it was said to the owner in the session before the edit, and done under their mandate of 2026-12-01 to fix legitimate Phase 2 defects; no separate answer was waited for.

## 2026-11-30 — A second launch brings the open Reflux forward (OD-2, B-103)

The owner: "Open the existing window. If Reflux is already running and the user launches it again, bring the existing window to the foreground rather than opening a second instance." One Reflux for one data folder, by a lock the system lets go of when the process ends; the second asks the first forward over the loopback address and ends. A Reflux that holds the lock without answering for ten seconds does not keep another from opening. (Corrected 2026-12-01, the sixth reading's M1: this covers a Reflux that does not answer at all. One whose window is frozen still answers, from another thread, and further launches then end silently: open in B-103.)

## 2026-11-30 — The player's controls take their time from the composition (B-044)

`PlayerOverlay` reads `LocalNowMs`: `UiClock` in the application, as before; the test's clock in the test harness, where its `delay` already waits on it. Waiting on state in the tests instead, or a longer patience, would have kept two clocks.

## 2026-11-30 — Phase 2 authorised, with three additions (F-006, F-007, F-008)

**Decided by the owner.** Phase 2 (Group B) begins when Phase 1's gate is met, with ordinary fast-forward pushes of `beta-3`. Three features are added to it, each a narrow exception to the exclusion of F2-001 to F2-007, which stands; numbers not used before:

- **F-006, controller rumble off by default.** The rumble of F-002 stays as it is; it is off until turned on, and the choice is kept both ways. Replaces the default of 2026-11-19. Broader rumble work is not in it.
- **F-007, Reflux's own menu sounds:** few, soft, original, with a setting.
- **F-008, motion and transitions across the application:** an audit of every route, one motion language, and what it calls for.

Nothing else comes from the old feature list with them.

**Linux's UI tests (OD-20, the owner, 2026-11-30):** in a hosted job of their own, sharded, with every test kept and B-079's 75 minutes unchanged; done before B-106, which S1 was to wait for ([CI-PERFORMANCE-AUDIT.md](../engineering/CI-PERFORMANCE-AUDIT.md), section 11).

**The website's link check (OD-21, the owner, 2026-11-30):** a failure that may pass is asked again after 10, 30 and 60 s, with Retry-After respected up to two minutes; a lasting one fails at once, and none is skipped.

**Decided in the code (2026-11-30), for the owner's eye:**

- **The controller's keyboard (B2-013, B2-014; OD-4 unanswered).** No reference picture was given, so the listed requirements decided it: an Xbox keyboard's order and its buttons on its keys, in Reflux's own look; Enter is the word on the key that was Done (the PIN pad keeps Done). Docked at the foot stays, as on 2026-11-24.
- **Menu sounds are on by default**, since they were asked for; only for a controller, a remote or arrows, and never over what plays. One constant turns that round.
- **A poster travels to its page, not back**, and shared elements were not used (MOTION.md).
- **B2-015, the trackpad: nothing is changed yet.** The toolkit in use (Compose 1.12.1) has velocity tracking for wheels and a trackpad's own scrolling (`MouseWheelScrollingLogic`, `TrackpadScrollingLogic`, read in its classes); what a trackpad here actually sends it has not been recorded, which takes fingers on it. This machine has a precision touchpad, so it can be.

## 2026-11-30 — Beta 3 Phase 1: what the independent review changed

The review ([report](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#the-programme), [answers](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md#the-programme)) found B2-004's fix unsound in two places. Decided in the code:

- An answer about watch state is as old as its question (WATCH_STATE.md). Compared by this device's own moments, so no schema is needed; a source's dates still decide where both sides changed.
- The request before Play runs in a scope of its own. Android's HTTP is blocking; making it cancellable would have touched every source.
- What a source was told is remembered in memory only: the case it covers is a source slow to be told while the viewer goes on, within one run.
- **Forgetting a remembered absence happens for each activity on Android**, deliberately (R6): the watch ends with the activity, so after Back an hour-old absence would otherwise be shown as today's, which is B2-016.

**For the owner:** R8 (a server slower than 1.5 s is not heard before Play), R17 (`keepEarly` writes below the administrator's minimum).

## 2026-11-29 — Beta 3 Phase 1: scope, push permission, and what was decided in the code

**Decided by the owner.** Phase 1 is **the entire documented Group A** (8 personal and 10 tracker issues; OD-15), in the order B2-008, B2-016, B2-004, then the rest. The freeze stays lifted. Ordinary fast-forward pushes of `beta-3` are permitted **for Phase 1 only** (OD-8). Not permitted: force-push, rewriting or rebasing published commits, pushing `main`, merging, tags, releases, stores, the website. Commit `3ddb387`, left local at the Phase 0 closeout because that permission named `6c3667f` only, was published under this one.

**Decided in the code, for the owner's review.**

- **Write transactions begin immediately** on the desktop's database (`LibraryDriver`; B2-008), and wait up to 15 s for another writer. Retrying, and one lock for all writers, were compared and not chosen.
- **What was unavailable last session is not said at start** (B2-016): the state is unknown until asked, and a source that did not answer is asked again soon (3 s, doubling). Endpoint rules (B-003) are unchanged.
- **A source that keeps watch state is read while Reflux runs** (B2-004): the last watched at each availability check, and the work about to be resumed, for at most 1.5 s. A source that keeps no position so early (Jellyfin, under 5 %) does not erase one by its silence, and Reflux then writes the place to the server's user data itself.
- **Not decided, the owner's:** zoom to fill (B2-012), B-061's options, B-108's output list.

## 2026-11-29 — The testing freeze of 2026-11-27 is lifted; Phase 1 of the Beta 3 programme may begin

**Context.** Development on `beta-3` was paused from 2026-11-27 so that the owner could test Reflux and find bugs before remediation (docs/release/BETA-3-TESTING.md). The owner finished that discovery; its result is the 19 personal issues in docs/release/beta-3-execution/PERSONAL-BUG-REGISTER.md.

**Decided by the owner (2026-11-29).**

- **The freeze is lifted**, its purpose being served. The record of it stays.
- **Phase 1 may begin**, within Group A's documented scope (docs/release/beta-3-execution/PHASE-1-EXECUTION-SPEC.md, section 1). The order **B2-008, then B2-016, then B2-004** is mandatory. Not authorised by this: unrelated features, refactoring, dependency upgrades, or a later phase's work. It begins with its own prompt, in a session of its own.
- **Publishing commit `6c3667f`** (Phase 0's documents) to `origin/beta-3` by an ordinary push. No other push, and no merge, tag or release, is authorised by this.

**Unchanged.** Versions, tags, releases, store uploads and merges into `main` stay the owner's, each approved by name.

## 2026-11-26 — Documentation: two live documents at the root of `docs/`, five folders, and the guide in the repository README

**Context.** The owner asked for the documentation to be reorganised: `docs/` had grown to 23 files at its root, mixing specifications, release procedures, decisions, verification and handovers; its root was to hold only the roadmap and the bug tracker. Record: [DOCUMENTATION-REORGANIZATION-REPORT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/history/verification/DOCUMENTATION-REORGANIZATION-REPORT.md).

**Decisions.**
- **The root of `docs/`** holds [ROADMAP.md](../ROADMAP.md) and [BETA-BUG-TRACKER.md](../BETA-BUG-TRACKER.md) (moved up from `docs/planning/`), nothing else.
- **Five folders:** `product/` (what Reflux is and how it behaves: the product, playback, input, navigation, metadata, watch state, offline, design, and the V1.1 library research), `engineering/` (architecture), `release/` (the beta, its notes, releasing, versions, privacy, third-party notices, the website), `decisions/` (this log), `verification/` (the verification log, and the audit and validation reports with their evidence). `history/` keeps its rule: unchanged records, link targets updated, text not edited.
- **The reading guide** (formerly `docs/README.md`: which document is authoritative for what, which wins when two disagree) is the repository README's "Documentation" section.
- **Archived:** Phase 4's record, and the CachyOS handover and the Ubuntu transition procedure (the machine they describe no longer exists, and the transition has been carried out). The transition's Linux playback acceptance checklist was extracted into a current procedure, [LINUX-PLAYBACK-ACCEPTANCE.md](../verification/LINUX-PLAYBACK-ACCEPTANCE.md), split into the checks for every Linux desktop and those that depend on the environment.
- **Citations in code, tests, build scripts, CI and tools** were updated to the new paths, the path only (the owner's choice); nothing reads a document at run or build time.
- **Nothing was deleted but the reading guide**, whose content is the README section; no document was found to duplicate another (BETA.md, BETA-NOTES.md and CHANGELOG.md serve the programme, the testers and the stores).

**Alternatives rejected.** One `specs/` folder for every specification (the owner's categories were kept); folding BETA-NOTES.md into CHANGELOG.md (different readers, and the notes carry platform notes, known issues and what to test); leaving code citations at the old paths.

## 2026-11-25 — The final CachyOS session and its closure: Reflux keeps its own Linux desktop entry; a `beta-3` branch; the separation deferred to a tested session

**Context.** The owner brought the CachyOS laptop back for one session (B-092, the mini-player's corners, the integrated renderer, the dock) and then closed the CachyOS work before the drive is wiped for Ubuntu. Record: docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md ("The owner's final CachyOS session", "Closure"), docs/history/linux/CACHYOS-FINAL-HANDOVER.md.

**Decisions.**
- **A packaged Reflux on Linux writes its own desktop entry (B-102), the owner's choice.** On Wayland a dock finds a window's icon only through a desktop entry, so without one Reflux showed a generic icon until `bin/install-desktop-entry` had been run. Reflux now writes the installer's entry itself at start, and `Reflux.desktop` beside `bin/`; an entry someone made or edited is left alone, and one Reflux wrote and someone removed is not put back. **This reverses** "It is not written by Reflux itself on first run" (2026-11-24): respecting removal and someone's own entry keeps the viewer's choice. Its release, with the installer's, is still the owner's decision.
- **The CI-identical virtual display** (Xvfb, openbox, xcompmgr), from packages extracted into the session's scratch folder, nothing installed system-wide, was used at the owner's request for B-092.
- **A `beta-3` branch** is created from `cachyos-final-audit` at the closure commit, preserving the Beta 3 work (F-P1 with B-091, B-085, B-086).
- **The separation of that work out of `cachyos-final-audit` is deferred** to a session that can test it: it needs hand edits across shared files (not reverts) and the full suites and hosted CI, which the closure forbade. `cachyos-final-audit`'s code stays `406382b`, verified by hosted CI. The recipe is in the ledger, "Closure".
- **No CI after `406382b`:** the closure commit changes documentation only and is pushed with `[skip ci]`, by the owner's instruction.
- **Still the owner's:** the integrated Linux player's acceptance, the desktop entry's release, B-103 (a second launch), and the merge.

## 2026-11-24 (latest) — The Linux picture is drawn in Reflux's own scene through libmpv's render API; the shaped window is only the fallback

Supersedes, for Linux, the entry below's "where the controls show, the picture is cut away" (the owner rejected the black bands).

**Context.** The owner's brief "Replace the Linux Black-Band Player with a Proper Integrated Compose Player": the picture visible under a natural gradient with the controls over it, one window, no read-back, no silent fallback, the native path kept as a labelled fallback until this is verified. Measured on the owner's laptop (CACHY-011): Skiko 0.150.1 draws with GLX on the event thread; libmpv 0.42 has the OpenGL render API.

**Decisions.**
- **One context.** libmpv renders each frame, inside Compose's draw and with Skiko's context current, into a texture Skia adopts and draws; the player's overlay is composed over it. No producer context, no sharing, no threads. A separate libmpv context in Skiko's share group was built and measured: it changed neither memory nor correctness, so it was not kept.
- **The render context exists before the engine opens a file**, and is freed in a draw before the engine closes; either waits for a draw and forces one (Skiko's public `renderImmediately`) when none comes.
- **Skiko's internals in one adapter** (`SkikoGl`), pinned to the Skiko verified (a unit test fails on a change), and where it fails the playback uses the shaped native window, named in the log: `linux-mpv-gl-integrated` or `linux-x11-shape-fallback` and why.
- **Decoding by the GPU that draws:** `vaapi-copy` first on Mesa (Skiko's GLX rules out mpv's zero-copy VA-API, which needs EGL), `auto-safe` on NVIDIA's OpenGL (zero-copy `nvdec`). The copy on Mesa is accepted and documented, not hidden; making it zero-copy needs Skiko on EGL.
- **`malloc_trim(0)` after the engine closes on Linux**: the copy-back frame pools otherwise stay in glibc's arenas (~12 MB a playback, measured).
- **Windows, Android, Android TV and Fire TV unchanged.**

## 2026-11-24 (later) — The Linux player is one window, its surface shaped around the controls; the sidebar's name is its toggle

Supersedes, in the entry below, "the desktop player stays two windows for now" and the sidebar's button at its foot.

**Context.** The owner rejected the CachyOS audit: on the laptop's real desktop the player was a video window without controls and a controls window with a blank background. Measured there (CACHY-002, B-084): the controls window's buffer reached Hyprland as `rgb24`, without alpha, and so did a fifteen-line plain Java window with a clear background, under every Java 2D pipeline and Skiko's software renderer, while the JDK reported per-pixel translucency as supported. That XWayland had both GPUs open (Intel and NVIDIA); a nested one on the Intel GPU alone kept alpha, which is why the audit's nested check had wrongly passed. A window rule (opacity, no blur) cannot give back alpha that is not there. The owner chose a single player window (option B) over a shaped controls window or video rendered by Compose.

**Decisions.**
- **On Linux the player is one window.** The video surface (libmpv's X11 window inside a heavyweight `Canvas`) is the main window's own native child, placed where Compose lays out the video stage, not a `SwingPanel` (Compose keeps a `SwingPanel`'s area clear of what it draws). The controls are composed in the main window beneath it, as Android composes them over its surface, over black. The surface's **bounding** shape (X SHAPE) leaves out every area the controls draw (`Modifier.cutsVideo()`, collected through `LocalVideoCutouts` only where a platform provides it), and its **input** shape is empty, so the pointer always reaches the controls. No transparency is needed anywhere, and a tiling compositor sees one window: tiling, floating, fullscreen and workspace moves keep the picture and the controls together.
- **Windows is unchanged:** the `SwingPanel` surface with its transparent controls window over it, as verified there. Android, Android TV and Fire TV are unchanged (the shared player gained only the inert `cutsVideo` marks).
- **Look:** where the controls show, the picture is cut away and they are drawn over black, not over a translucent scrim on the picture; elsewhere the picture is whole. The cut areas are the controls' own blocks (the top row, the bottom block, the Skip button, a notice, the preview), not the scrims' full heights.
- **The sidebar's name is its toggle** (the owner's correction): with a pointer, a finger or a keyboard, Reflux's name at the head of the sidebar shrinks it and widens it again; shrunk, the mark alone is there to bring it back; there is no other button for it. A controller's Start (≡) does the same; Y only moves focus between the sidebar and the page. A tablet's rail keeps its name as the way Home (2026-11-16), a television's as decoration.

## 2026-11-24 — The CachyOS final audit: fixes and Beta 3-class changes on the owner's brief; Start shrinks the sidebar; a compact docked keyboard; Reflux names its Linux windows

**Context.** The owner's brief for a final engineering session on the CachyOS machine before it is retired (2026-11-24) asked for its reported bugs to be fixed and the work pushed, which authorises these changes inside Beta 2's freeze. Only three are bug fixes (Quick View's wait, the Linux window class, the hints while typing); the sidebar shrink, the keyboard redesign and the PIN pad are features and redesigns of the kind the freeze sends to Beta 3, and which release carries them is the owner's to decide after the owner's own Windows audit. The record is docs/verification/CACHYOS-FINAL-AUDIT-LEDGER.md.

**Decisions.**
- **Start (≡) shrinks the sidebar (F-P1).** A controller's Start, while browsing, toggles the sidebar between its icons with names and its icons alone, focus staying where it is; Y still goes into it (F-P2). This replaces "Start always opens Sources" (2026-11-20) where there is a sidebar, and "not in 1.0: a collapsible desktop sidebar" (2026-11-11). Only `SIDEBAR` shrinks: a tablet's `RAIL` (the Pad 7 is about 1164 dp wide, so always a rail) already has small icons with names beneath, a television's rail is icons until it has focus, and a phone keeps its bar; there Start still opens Sources. A pointer or finger has a button at the sidebar's foot, not a focus stop. The choice is a setting kept across restarts. *(The button at the foot: superseded the same day by "The Linux player is one window…; the sidebar's name is its toggle" (2026-11-24, later). Release placement of F-P1: recommended for Beta 3, the owner's to decide (2026-11-25).)*
- **The Reflux keyboard stays docked at the foot, made compact.** A dropdown under the field (a suggestion from a tester's family) was weighed: on Search it would cover the first results, which sit right under the field; fields lower down (sign-in) leave it no room; console and television keyboards dock at the foot, where the eye expects them. So the keyboard stays docked, but it is as wide as its keys, with smaller keys and gaps, and repeats the field only when it would cover it. Its controller shortcuts follow an Xbox's: the left stick's press is Shift and LT the numbers and symbols page (LT was Shift and RT symbols). The PIN pad is sized as a pad of its own.
- **Reflux names its X11 windows `reflux`** (`LinuxWindowClass.kt`, with `--add-opens java.desktop/sun.awt.X11`), and the Linux archive has `bin/install-desktop-entry`, which adds a per-user `reflux.desktop` with `StartupWMClass=reflux` and Reflux's icon. It is not written by Reflux itself on first run: changing the viewer's application menu is their choice. *(This last sentence superseded on 2026-11-25 by "The final CachyOS session and its closure": a packaged Reflux writes its own entry (B-102), the owner's choice, respecting removal and someone's own entry.)*
- **The desktop player stays two windows for now.** On Hyprland the controls window is managed as a floating window of its own: the compositor's blur and opacity rules apply to it over the picture, and it stays behind when the player is moved to another workspace. A window rule for class `reflux` (`opacity 1.0 override`, `no_blur`) gives one sharp, opaque player (verified in a nested Hyprland with the owner's look); the workspace move is a known limitation. The real fix, video and controls in one window through libmpv's render API, is architecture work for a later version, not a Beta 2 fix. *(Superseded the same day: one window (2026-11-24, later), then the picture drawn through libmpv's render API (2026-11-24, latest); the window rule withdrawn.)*
- **Not changed without a device:** Android's video sizing (CACHY-007) was analysed but not changed: the layout keeps the picture's own shape, and the report fits a source with bars of its own as well as a surface-size fault; a zoom gesture is not added blind.

## 2026-11-21 — Beta 2 release: approved and authorised by the owner; store media out of Git

**Context.** The owner's release mission of 2026-11-21 ("Beta 2 Approval, Fire TV Capture & Autonomous Release Mission") approved Beta 2 on the documented gate (BETA.md) and authorised the version `0.9.0-beta.2`, pushing `open-source-gpl`, hosted CI, the release workflow, a GitHub **pre-release**, uploads to Google Play **closed testing** and Amazon **Live App Testing**, and the website's deployment. Not authorised: production in either store, a stable release, 1.0, Beta 3, or any change of product behaviour.

**Decisions.**
- **Beta 2 is cut as `0.9.0-beta.2`** (`versionCode` 90032, Windows 0.9.32, Linux 0.9.0~beta.2, tag `v0.9.0-beta.2`), from the frozen scope, after the gate's remaining steps hold (hosted CI green, the release workflow's own verification).
- **Store media live in a release archive, not in Git.** The 94 PNGs of `store-assets/release-0.9.0-beta.2/` (captures, exports, previews: 80.2 MB) are archived as `Reflux-0.9.0-beta.2-store-assets.zip` (owner's copy, and a draft GitHub release visible to writers only); the folder keeps its documents, provenance with hashes, and composition sources (0.32 MB), and `store-assets/**/*.png` is ignored. History is not rewritten: `85d6d26` keeps its images. Not on the Beta 2 GitHub release itself: the release tooling verifies that a public release carries exactly its artifacts, and a store-art archive there would read as a download.
- **The Fire TV listing uses Fire TV captures.** The stick (AFTMA08C15, Fire OS 8.1.8.5) was reachable; the Amazon set was rebuilt from six captures taken on it with a side-by-side build, replacing the Google TV emulator sources.

**Alternatives rejected.** Rewriting history to drop `85d6d26`'s images (forbidden, and it would break shared commits); Git LFS (not set up; a new dependency for one folder); attaching the archive to the Beta 2 release (it would fail `release.py verify --public` and look like a download).

## 2026-11-21 — Phase 4: one home per fact, a product roadmap by version, store assets by LaunchFrame, and a site that never runs ahead of the builds

**Context.** The owner's Phase 4 master prompt (2026-11-21) asked for documentation consolidation, a product roadmap from post-alpha to V2.0, store screenshots through LaunchFrame, a website overhaul with a roadmap and its easter egg, distribution infrastructure, and Beta 2 readiness, autonomously, with Beta 2's scope frozen and nothing published. Record of the work: history/phases/PHASE-4.md.

**Decisions.**
- **Documentation.** Current documents stay in `docs/`; superseded plans, milestone records and pre-Beta-2 verification move unchanged (by `git mv`) to `docs/history/`, labelled historical, indexed in `docs/history/README.md`, with every link rewritten and checked (`tools/docs/check_links.py`, now in CI). DECISIONS.md and the tracker are not archived: older decisions still bind, and the tracker is live to 1.0. `docs/README.md` says which document is authoritative for what.
  > **Superseded in its layout** by "Documentation: two live documents at the root of `docs/`, five folders, and the guide in the repository README" (2026-11-26); one home per fact and the history rule stand.
- **Roadmap.** Milestones (M0–M13) are retired as the planning unit after M11; the beta continues in `docs/release/BETA.md`, and the product plan is by version in `docs/ROADMAP.md`: V1.0 (stable, no new features; 17 criteria, the 2026-10-17 fifteen plus support and platform decisions), V1.1 your library (B-027, B-038, F-P1, B-040), V1.2 playback depth, V1.3 sources and installation, V1.5 the household (under consideration), V2.0 across devices (vision). No date is promised. F-005 is suggested for V1.5 (the handoff listed it among V1.1 candidates "as the owner places them"; the owner may pull it forward). F-003 stays unscheduled and off the public roadmap.
- **Beta documents.** `docs/release/BETA.md` is the beta roadmap (builds, scope, gate, known issues, operations); `docs/release/BETA-NOTES.md` is what testers read; CHANGELOG.md stays the release notes' source.
- **Release-note categories.** Every CHANGELOG release groups its items under a fixed list of categories in a fixed order (VERSIONING.md); Beta 1 and alpha 2 were regrouped with every item unchanged. `release.py notes` no longer turns a category heading into a store "What's new" line (B-075).
- **Store assets.** LaunchFrame (installed as the Claude Code plugin `launch-frame@launch-frame` 2.0.0) is the screenshot workflow; each release's assets live in `store-assets/release-<version>/` with provenance. Captures come from emulators with a Creative Commons demo library; tablets use 16:9 as Play's page asks. The Fire TV set uses Google TV emulator captures, labelled so; the owner decides before upload whether to re-capture on the stick. The Fire TV background no longer carries the logo.
- **Website.** New Features and Roadmap pages; the roadmap's data (`website/src/roadmap.js`) is ROADMAP.md simplified and changes with it; the easter egg is the roadmap played as a Reflux player, behind the mark at the page's end. The site no longer promises 1.0 for December 2026. A feature that arrives with Beta 2 is labelled "Coming in Beta 2" until a Beta 2 publication record exists (`src/released.js`, from release data), so the site never shows as current what cannot be downloaded. The overhauled site is deployed with Beta 2's publication, by the owner.

**Alternatives rejected.** Splitting DECISIONS.md by period (decisions are cited by date and title; one file keeps them findable); a public roadmap with dates (nothing in the evidence supports one); store screenshots as raw captures (Beta 1's approach: they told no story); making the easter egg a menu item (the brief asks for it to be found).

## 2026-11-20 — Phase 3 accepted and formally closed

- **The owner accepted and formally closed Phase 3,** after testing the rebuilt application by hand.
- **Owner-verified and closed:** B-071 (no dot left by hidden hints), B-072 (Right from the sidebar into Home), B-073 (row arrows only for the mouse).
- **The closure record:** history/phases/BETA-2-PHASES.md, "Phase 3 closure". It covers the commits, results, accepted limitations, and the deferred and carried items.
- **The latest test run is not wholly green:** 941 tests in the UI and core run, 2 timing-sensitive `SourcesUiTest` failures. They pass 11/11 alone and are registered as B-074 for Beta 3.
- **Hard freeze:** Beta 2's fix scope is closed. Any bug, UX issue, request or improvement found from now on is recorded for Beta 3 or later (the tracker's Beta 3 backlog), unless the owner explicitly authorises a critical Beta 2 blocker.
- **F-003 (video haptics)** stays deferred to a future version with no release assigned. No haptics work starts until it has its own research, hardware validation, design and plan.
- **Phase 4** starts in a fresh session from history/phases/PHASE-4-HANDOFF.md. Nothing of it was started at the closure.
- **Unchanged:** nothing pushed, merged, tagged, published, deployed or released; no version changed; Beta 2 not cut.

## 2026-11-20 — Phase 3 closure: video haptics deferred with no release; Phase 4's scope

- **F-003, video-synchronised haptics (the owner):**
  - Deferred as a future experimental feature: not part of Phase 3 or Beta 2, and not to be implemented, shipped, or enabled.
  - No release is assigned. V1.2, V1.3, V1.4 and Version 2 are possible, deliberately undecided. Phase 4's roadmap work places it, after research and the owner's review.
  - Phase 3's feasibility findings are kept (the tracker's F-003).
- **B-027, B-038, B-040** remain V1.1 candidates, researched and not implemented.
- **Phase 4 (the owner):**
  - documentation consolidation;
  - a user-facing website overhaul;
  - Beta 2's contents and the remaining gate;
  - a future roadmap across V1, V1.1, V1.2, V1.3, V1.5 and Version 2 (candidates, not commitments);
  - a website roadmap easter egg, to be planned and built in Phase 4 (not in Phase 3). [BETA-2.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-2.md#phase-4-release-preparation).
- **The website in Phase 3's closure:**
  - CHANGELOG.md's Unreleased section is grouped for people (`### Playback & Media` …), and the Releases page shows the groups, saying they are not in a downloadable build;
  - the user docs keep describing the downloadable beta, with a note where the next beta changes behaviour;
  - no screenshot of an unreleased build is published.

## 2026-11-20 — Phase 3: Trickplay from the servers' own previews; Quick View; the featured hero; a perceptible Atmosphere; one adaptive keyboard

**Trickplay (B-030, B-029).**
- Previews come only from what a source already keeps, behind `TrickplaySource` (core): Jellyfin's trickplay tiles (10.9+, verified live on 12.4.0) and Plex's BIF index (tested against the format; no Plex server with previews was available). Reflux generates none: decoding frames on the device would compete with playback for the decoder. Local files, SMB, WebDAV and downloaded copies have none, and the timeline then shows the time alone.
- Fetched only for the place looked at, newest first (an older load is cancelled), a sheet waited for 60 ms before it is asked for, kept encoded across playbacks (32 MB) so none is downloaded twice while it fits, decoded on the background dispatcher. Nothing about playback depends on a preview.
- The right stick moves through scenes only in the full player; playback does not move until A, B stays, and idle (8 s) or a lost controller ends it without seeking. A scene is a preview where there are previews, 10 s otherwise (so the stick is not dead on a source without them). Dead zone 0.5/0.3, repeats 260→70 ms, acceleration after 2 and 4 s.

**Media Quick View (F-P3).** Opens on a focused film or show's card with X, a pointer's right-click, a long touch, or a remote's (or keyboard's) Menu; it opens on Play/Resume, offers Favorite, Download where the source and platform can keep a copy, and Details; Back, X, Menu or a click outside close it and focus returns to the card. **Menu and Sources:** a controller's Start always opens Sources (it is not a context key); a remote's Menu is the card's context on a card and Sources elsewhere. **Long press of OK is not a trigger:** Reflux acts on OK when it is pressed (B-025's contract), so a long press would open the card first; changing that contract is not a Phase 3 bug fix.

**The featured hero (B-014).** What the viewer is in the middle of; otherwise a pick, for the day and the profile, from the twelve best-rated unwatched films and shows with a backdrop (ties by identity, never by title); with nothing unwatched, from all with a backdrop. The old rule fell to Recently Added, whose ties after a first scan were broken by title, which is how "2 Fast 2 Furious" was featured. Not a recommendation engine (B-040 is V1.1).

**Media Atmosphere (B-028).** The wash is 60 % of the artwork's tone (was 22 %): the page moved by a few levels per channel before, which testers could not see. The tone keeps lightness 0.2, so primary text stays above 7:1 on it. Still off by default, still only a background, still on Home's hero and a title's page as Settings says.

**The adaptive keyboard (F-P4), as the owner decided (D1–D5).** One session (text, cursor, Shift/Caps, page, chosen key by identity) with two presentations as data: the controller's column-aligned QWERTY grid with its action column, and on Windows and Linux a staggered desk keyboard in the system's layout (Windows `ToUnicodeEx`, Linux XKB; US with a "US layout" note for input-method layouts or where it cannot be read). Live switching with the plan's hysteresis (48 dp in 400 ms over the keyboard; 500 ms hold; explicit acts at once); keys move on a 0.9-damped spring (about 300 ms), keys of one layout only fade out first and in last, a 150 ms crossfade under reduced motion. Title completions from the library only. A physical keyboard is its own way in: it never presses, lights or moves a virtual key, Enter finishes, Escape closes, Tab reaches the completions. **Not done in F-P4:** an AltGr key (third-level characters are reached on &123), dead-key composition (the spacing accent is typed, as the plan allows), a Tab key (no field asks for one).

## 2026-11-20 — Phase 3: every device opens the last-used profile; Switch profile and Log out; hover is shown only under a pointer

**Context.** The owner's Phase 3 work order (2026-11-20) placed B-016 and B-017 in Phase 3 and set B-016's behaviour: "the app opens using the last-used profile instead of forcing profile selection on every launch", with profile selection still accessible, and an obvious way to switch or log out (B-017). The tester's original B-016 text asked for the opposite (a chooser at every start); the work order is the owner's later instruction and is followed. B-042 was believed fixed; the code showed it was not.

**Decisions.**
- **B-016:** every device opens the profile it had, **a television included** (until now a television with several profiles asked at every start: M8, 2026-11-11). A profile with a PIN still opens locked. The active profile is the one the library marks active; a deleted or missing one falls back to another (`ensureProfiles`, `deleteProfile`), so start-up never meets a profile that is gone.
- **B-017:** with several profiles, Settings offers **Switch profile** (asks who is watching; Back steps out of it) and **Log out** (also beside the list on Profiles). Logging out deletes and signs out of nothing; it stops playback (recorded for its profile), clears the session (search, last playback report, notice), locks a PIN profile again, returns to Home beneath, and asks who is watching as a required question (Back leaves Reflux). With one profile neither is shown: one profile is never mentioned (M8).
- **B-042:** hover and focus are separate states. `Pressable` and a card's lift count hover only while the pointer is the input in use (`LayoutProfile.hoverShows`); under a controller, a remote or a keyboard a resting pointer lifts nothing. Hover is not disabled: it shows again as soon as the pointer moves.

**Alternatives rejected.** Keeping the television's question at every start (the work order asks for one behaviour everywhere; the PIN protects a private profile and Switch profile is a press away); a "Log out" that clears the active profile in the database (no "nobody" profile exists, and the next start would have to invent one); disabling hover under a controller by consuming hover events (hides real input; the state is simply not shown).

## 2026-11-20 — Phase 2 accepted and closed

**The owner formally accepted Phase 2: ACCEPTED AND CLOSED BY OWNER.**
- **Verification:** the final walks were completed, and three defects found in them (B-058, B-059, B-060) were fixed and retested. The final verification passed: 1,575 tests, 0 failures, 25 skipped, Android lint included.
- **What the acceptance includes:**
- B-056 is accepted as a minor known issue, deferred to a later beta; no further investigation now.
- DualSense verification is not applicable: the owner has no DualSense.
- The Linux desktop was verified in an Ubuntu VM, not on physical Linux hardware.
- The Linux controller was not physically tested; its automated coverage is documented.
- The Phone 2a Search walk on the device was interrupted; the emulator walk completed.
- The remaining emulator, physical-device and test limitations are accepted as documented (VERIFICATION.md, "Phase 2: closing walks and closure").
- **Reopening:** accepted issues and limitations are not reopened unless new evidence warrants it.
- **Next:** Phase 3's research and planning happen outside this session. No Phase 3 work was started, and Beta 2 is not cut.

## 2026-11-20 — Phase 2's closure: what is skipped, and two rules from the closing walks

**The owner's decisions (final; not to be reopened in Phase 2).**
- **B-056** (the brief blank on closing the mini-player) is a minor nitpick, not a Beta 2 blocker. It is skipped and deferred, accepted as a known minor issue, and revisited in a later beta only if reproducible evidence emerges.
- **The DualSense hot-plug check** is not applicable: the owner has no DualSense. It is not a failure, and no substitute test stands in for it.

**Rules adopted from the closing walks (docs/BETA-BUG-TRACKER.md, B-058 to B-060; accepted with Phase 2 on 2026-11-20).**
- **A panel opened in place takes focus, and Back closes it first (B-060).** Panels are a confirmation, a rename, a PIN panel, and adding or deleting a profile.
  - For input that shows focus, the panel's first control (the safe one, on a confirmation) takes focus as it appears.
  - When it closes, focus goes back to what opened it.
  - Back (a remote's, a controller's B, Escape) closes the innermost open panel before anything else on the page.
  - This refines B-020's keyboard sequence: Escape lets go of the field, the next Escape closes the panel, and the one after leaves the page. Before, the second left the page with the panel open.
- **On Linux, the embedded player is held to X11 graphics contexts (B-058).**
  - Reflux's video window is always an X11 one (through XWayland on a Wayland session). Left to choose, libmpv took a Wayland surface of its own that covered the controls.
  - A list option a libmpv build rejects for one unknown name is set again with the names it has.
- **A Search tab clicked with the pointer leaves the typing in the field (B-059).** Backspace then edits the query rather than going Back.

## 2026-11-20 — F-P4: the owner's decisions on the adaptive keyboard's scope

Recorded in history/phases/F-P4-ADAPTIVE-KEYBOARD.md (§16, and where each applies):
1. **Controller layout:** the refined QWERTY is the default and **only** layout in F-P4. There is no alphabetic option; the layout-as-data architecture keeps more layouts possible if accessibility feedback or testing justifies them.
2. **Title completions: in F-P4,** deliberately simple, from the user's library only: no network, no AI, no metadata fetching.
   - They update with the query and **never take focus**.
   - They are reached by Up (controller), a click (mouse) or Tab (physical keyboard).
   - Selecting one fills the query and keeps the keyboard open; Done then goes to the results. Selecting never opens a page by itself.
3. **System keyboard locale:** on Windows and Linux the mouse keyboard follows the system layout (AZERTY, QWERTZ and others) where it can be read reliably. **Every key types exactly what it shows.** Dead keys insert their spacing accent; anything unreadable, or an IME layout, falls back to US with a visible note. The controller layout does not follow the locale.
4. **Dictation and phone-assisted TV entry: excluded** from F-P4. They are possible separate features later.
5. **Physical keyboard:** a separate input path. It never hides the virtual keyboard or presses, lights or animates its keys. The field updates normally, and the virtual keyboard closes only when dismissed explicitly.

## 2026-11-20 — F-P4: an adaptive virtual keyboard, planned for Phase 3

**Owner's decision.** The on-screen keyboard becomes one system with layouts per input that transform live, but **in Phase 3**. Phase 2 only researches and plans it.

**Recommendations recorded for Phase 3** (history/phases/F-P4-ADAPTIVE-KEYBOARD.md, with evidence and sources; the open questions were decided the same day, in the entry above):
- **The controller layout stays QWERTY:** column-aligned, with an action column and wrap, and the existing button shortcuts. Alphabetic is not the default: no controller study shows it beating QWERTY, and the platforms moved from ABC to QWERTY.
- **The mouse layout is a conventional staggered keyboard,** on Windows and Linux only.
- **One key identity, one session;** layouts as data; a custom per-key morph rather than experimental shared-element APIs.
- **Mode switches** happen on explicit acts at once, and on pointer travel only with hysteresis.
- **Android touch keeps the system keyboard.**

## 2026-11-19 — Phase 2 final verification: Y is the sidebar, the mini-player's close, controller feedback on Windows and Linux, statistics provider not chosen

**Context.** The owner's final Phase 2 verification brief, the Windows controller walk with a GameSir G7 Pro, and the Phase 2 follow-up brief (three approved issues). Decisions made by the owner on the way are recorded here with what they supersede.

**Decisions.**
- **Y toggles the sidebar (F-P2, placed in Phase 2).**
  - On the walk the owner said Y "was supposed to be for opening up the sidebar … and going back to the original position". Asked again when the follow-up brief said to keep Y on Sources, they chose the sidebar toggle.
  - Y moves focus to the navigation beside the page, and Y again returns to the exact item left.
  - Start and a remote's Menu open Sources.
  - This supersedes "Y keeps Sources" (B-039's mapping, earlier the same day).
- **The mini-player is closed by RT, or by holding B (B-052).**
  - Two ways, each enough alone, never a chord. View was proposed and rejected by the owner: it stays fullscreen.
  - Holding B means B waits for its release while the mini-player is up: a short B is Back, and a held one (700 ms) closes. A remote's Back held does the same; its Stop key already did.
  - The triggers otherwise keep no browsing meaning. X stays reserved (F-P3); the right stick stays reserved (Trickplay, Phase 3).
- **Controller feedback is required, on by default, on Windows and Linux (F-002 revised).**
  - Windows: XInput.
  - Linux: the kernel's force-feedback interface on the controller's event device (`FF_RUMBLE`, where the device has it and the session may write to it).
  - The feel is subtle: a light tick on each move (rate-limited), a confirmation on a choice, a firmer tick at an edge, and an error pattern.
  - It stops on disconnect, when Reflux is no longer in use, when it is turned off, and on close.
  - Android's interface haptics stay off and opt-in, and are a separate thing.
  - This supersedes "Linux: not offered" and "never while moving between items".
- **Statistics: Aptabase evaluated and not selected.** Its daily-salted IP-address hash is a privacy trade-off not acceptable for this beta. Statistics stay off, nothing is sent, no other provider is added, and the opt-in groundwork stays (F-004).
- **Java2D's Direct3D pipeline is off on Windows (B-002).**
  - With it on, Compose's transparent controls window was sized in the wrong scale on a monitor whose scale differs from the primary's.
  - Off, it is right on both monitors, and Compose still draws through Skia's own Direct3D.
  - An explicit `-Dsun.java2d.d3d` is respected.
- **The joystick API is asked only when it has something to read (B-050).** It corrupted the heap when a controller reconnected. XInput pads never reach it, and it is left alone for 4 s after the set of controllers changes. A non-XInput controller's hot-plug still needs its walk.
- **Details opens on Play for a controller or a remote (B-053).** The page's main action takes focus when it arrives, wherever focus is shown, and only once; never for a pointer or a finger, and never playing anything by itself.
- **LT hides and shows the controller's hints while browsing (B-055).** Hidden, only "LT Show hints" stays, and the choice is kept. The owner shaped the bar on the walk: keys outlined in their controller shapes (round face buttons, bumper and trigger shapes), calm motion with no bounce, and the hold hint not changing the bar's height. LT had no browsing meaning before; in the player it is still slower, and on the keyboard Shift.
- **Search is a page from the first glance to what was found (B-057; the owner's Search steer).**
  - **A filter apart from suggestions:** All / Movies / Shows narrows whatever is asked.
  - **The idle page offers only what this library has:** recent searches (the profile's, on this device, clearable, never sent), quick finds that find something here with their counts, and the library's genres. Nothing finds nothing, and no artwork is there to fill space.
  - **Results** in sections by kind.
  - **Nothing found** keeps the query and offers ways on.
  - The fixed text chips are gone.
  - **Second design, after the owner's review:** one search line with an editorial index, set in type rather than built of boxes. The scope is plain tabs on the field's own line; "Start with" is a list of lines with quiet counts; genres are an index of words. There are no tiles, badges or colours. The first design's switch, metric tiles and gradient genre cards were rejected by the owner as out of place in Reflux.
- **A mouse can use the Reflux keyboard on a desk (B-051).**
  - Search offers a keyboard button on Windows and Linux only (`Platform.pointerKeyboard`).
  - The chosen key is lit for a controller or a remote only; a click shows a brief press instead.
  - Phones, tablets and televisions are unchanged.

## 2026-11-19 — Controller X is reserved for Media Quick View (a Phase 3 feature)

**Owner's decision (Phase 3 feature planning notice, during Phase 2).** A controller's **X** (the west face button: Square on PlayStation, Y on Nintendo) is reserved as the universal **contextual action for movies and TV shows**. It opens a new **Media Quick View** popup when a media item has focus, and does nothing media-related anywhere else. The popup is **Phase 3 scope** and is not built in Phase 2. In Phase 3 it will also open from a mouse's right-click, a touch long-press, a remote's Options/Menu key, and a long press of OK/Select.

**What it means for Phase 2.**
- B-039/B-012's mapping gives X **no global browsing action**: while browsing it stays unmapped.
- X's only Phase 2 meaning is **Erase** on the Reflux keyboard (B-023). That is a text-entry context, opened from a text field, with no media item focused, so it cannot conflict.
- Nothing in Phase 2 may give a long press of OK/Select, right-click, or a touch long-press on a media card another meaning.

**Recorded for Phase 3, not resolved now.**
- A remote's Menu key and a controller's Start open Sources while browsing (`SemanticAction.MENU`); Y, since the final verification, toggles the sidebar (F-P2).
- Quick View's Menu/Options trigger on a focused media item will have to be reconciled with that. Phase 3 decides it, and Phase 2 does not move it.

The requirement is registered as **F-P3** in [BETA-BUG-TRACKER.md](../BETA-BUG-TRACKER.md) and in Phase 3 of [BETA-2.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-2.md#the-three-phases).

## 2026-11-19 — Beta 2, Phase 2 authorised: the IDs of the new findings, Forgot PIN, and the statistics provider

**Context.** The owner accepted Phase 1 and authorised Phase 2 with a brief (Controller, Focus, Interaction, Input, Haptics & UX Reliability). The brief added four findings, numbered B-043 to B-046 in the brief. Those numbers were already in use in the tracker, given to issues found during Phase 1.

**Decisions.**
- **IDs.** Tracker IDs are stable and never reused, so the brief's findings take the next free IDs:

  | Brief's ID | Tracker ID | Finding |
  | --- | --- | --- |
  | B-043 | **B-046** | Redundant Profile button on Profiles |
  | B-044 | **B-047** | Unexplained dot beside the Profile button |
  | B-045 | **B-048** | Pull-to-refresh |
  | B-046 | **B-049** | Authorised PIN removal |

  All four are Phase 2 scope by the owner's brief.
- **Forgot PIN** (resolving the open decision of 2026-11-18). The choices are **Keep profile** (nothing changes) and **Reset profile**. Reset profile erases the profile's protected data and its PIN, after a warning and a second confirmation; only that profile is touched.
  - **System authentication.** Where the system can confirm the device's owner, a third choice removes the PIN and keeps the profile's data. Reflux never collects or sees what is entered, and the old PIN is never revealed. A cancelled, failed or unavailable confirmation authorises nothing.
  - **Android phones and tablets (Android 10 and later):** the platform `BiometricPrompt`, with strong biometrics or the screen lock.
  - **Television, Windows and Linux:** Keep profile and Reset profile only (history/phases/PHASE-2-PLAN.md, "Forgot PIN: system authentication by platform").
- **Changing or removing a PIN needs that PIN**, checked in the library in the same transaction as the change (B-049). A first PIN cannot replace an existing one.
- **Statistics (F-004).** Aptabase is evaluated, not integrated, in Phase 2. Nothing is sent, and the groundwork stays as it is.
- B-042 stays unassigned. B-016, B-017, B-022 and F-005 are unchanged.

## 2026-11-19 — A permanent bug tracker beside the phase plan

**Decided by the owner (2026-11-19, the master tracker prompt).** [BETA-BUG-TRACKER.md](../BETA-BUG-TRACKER.md) is the permanent, per-issue record of every Beta finding and every issue found since: the original report, reproduction, status, investigation, cause, implementation, tests, verification by kind, evidence, and what is left. [BETA-2.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-2.md#the-three-phases) stays the authority for scope, phase and work order, dependencies, exit criteria, and the gate; the two link to each other and do not repeat each other.

- **Eight status words** (Not Started, Investigating, In Progress, Fixed, Verified, Blocked, Deferred, Not Reproduced) replace the register's earlier list. Verification is reported by kind (automated, emulator, physical device, VM or container, regression, owner acceptance); an issue is Verified only when its acceptance criteria and the matrix's checks are met. B-001 therefore reads Fixed, not "Verified on physical device": its server-source case is untested.
- **Maintained as the work happens:** code changed without its tracker entry updated is incomplete work. IDs are stable; new issues continue from B-043.
- **Not decided by the tracker:** B-042's phase is pending the owner's approval (BETA-2.md had listed it in Phase 2; it no longer does); B-027's move from V1.1 into Phase 3 is to be confirmed before implementation; B-016, B-017, B-022, F-005, F-P1 and F-P2 stay unallocated. The tracker's owner-decision table holds each one's options and recommendation.

## 2026-11-19 — Beta 2: three phases, cut only after the last; the owner's defaults for haptics and statistics

**Decided by the owner (2026-11-19).** The register, the phase plan, and the gate: [BETA-2.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-2.md#the-three-phases).

- **Beta 2 is cut only after Phases 2 and 3** are implemented, verified, and accepted, and the gate in BETA-2.md holds. Phase 1 alone does not make a build. `0.9.0-beta.1` stays in testing, unchanged, until then.
- **The phases are outcome groups, in the owner's order:** 1 reliability, security, data integrity, the statistics foundation, and performance baselines; 2 controller and input, focus, text entry, button mapping, interface haptics, and controller rumble; 3 the media experience (separate libraries, sorting and filtering, Trickplay and right-stick Trickplay, video haptics, atmosphere, recommendations, the featured hero), the final performance work, and the statistics' end-to-end verification. One follow-up per phase at most.
- **The source of the IDs** is the owner's findings document ("Reflux Beta Testing Findings", 18 November 2026) for B-001 to B-041 and F-001 to F-005, and the master prompt for B-042; meanings are kept as written. Where the allocations do not settle an item (B-016, B-017, B-022, F-005, and the two sidebar features), BETA-2.md says so and recommends; nothing was moved.
- **Separate Jellyfin libraries (B-027) move into Beta 2**, Phase 3; the findings document had them as a V1.1 candidate.
- **B-029 depends on B-030** and follows it in Phase 3. **B-041 is one issue**: Phase 1 measures the baseline, Phase 3 optimises and compares.
- **Defaults are acceptance criteria, not preferences.** Phone and tablet interface haptics: off, explicit opt-in, and every device haptic goes through one service that checks the preference. Controller rumble: on where the controller supports it, disableable, never an error where it does not, stopped on disconnect. Video haptics: off, enabled separately from interface haptics (and on controllers separately again), never switched on by a device or profile change, with an intensity ceiling and a rate limit, designed from audio energy and transients, never volume alone. Statistics: off; informed opt-in; nothing from the library, watch history, credentials, paths, or server addresses; no advertising tracker; no third-party SDK or service before a privacy, dependency, and legal review and updated disclosures (this keeps the 2026-11-18 statistics decision).
- **Rejected:** cutting Beta 2 after Phase 1 (testers would get a build whose largest reported problems, controller and text entry, are untouched); enabling haptics or statistics by default.

## 2026-11-19 — The website gets a documentation portal, platform install guides, and a license page

**Decided by the owner (2026-11-19, the consolidated master prompt).** Prepared locally; deploying it is the owner's.

- **Documentation is a portal of its own** (`/docs`): grouped pages with a sidebar, search over the pages' text, breadcrumbs, a table of contents, previous and next, copyable commands, and an install guide per platform (Windows; Linux with a tab per distribution; Android; Android TV; Fire TV; checking a download). The content is the site's own source (`website/src/docs`), prerendered like every page; no documentation framework or search service was added.
- **A guide states only what was checked.** A distribution's command says where it was checked with Reflux (VERIFICATION.md); one not checked says so. Device steps not verified are not written.
- **Download is a card per platform**, each with its state, its requirements, its one action, and its guide. Files still come straight from the GitHub release; the site never hosts or proxies them.
- **`/license` replaces `/terms`** (a permanent redirect), and the GPL's text is a static `/license.txt` made from the repository's `LICENSE` at build time, not part of the page's script.
- **Download speed (investigated):** the site's pages are small and served from the edge cache; the downloads are GitHub's release service, measured starting in under half a second. The site's real cost was one script bundle carrying the changelog and, after the license change, the GPL's text; moving the GPL out kept the bundle about the same size despite the new documentation. Splitting the bundle per page is the next step if it grows; not done here.

## 2026-11-19 — Reflux is free and open source under GPL-3.0-or-later

**Decided by the owner (2026-11-19).** Supersedes "Reflux is proprietary; its source is visible, not licensed" (2026-10-19). Prepared on the branch `open-source-gpl`; it takes effect for the public when that branch is merged and pushed, and for an app build when a build with it is cut (both the owner's).

- **The license is the GNU General Public License, version 3 or later** (`GPL-3.0-or-later`). `LICENSE` is the GPL's text from gnu.org, unmodified (SHA-256 `3972dc97…6986`). `NOTICE` is Reflux's own notice: the copyright line (`Copyright © 2026 RSX Develops`), the GPL's standard notice, where the source is, the SPDX identifier, and two additional terms that section 7 of the GPL allows: under item e, no right to the name Reflux, its logo, or RSX Develops' other marks; under item c, modified versions marked as changed and never presented as official Reflux releases. No separate trademark policy is written. Everything in the repository is under it except what carries its own license: the texts in `legal/licenses`, the Manrope font and `design/brand/Manrope-OFL.txt`, the Gradle wrapper (Apache-2.0), the website's third-party libraries, and the Blender films' artwork (Creative Commons; `website/src/showcase.json`).
- **Why:** the owner wants Reflux open; and a GPL application may ship a GPL-enabled libmpv on Linux, which keeps the native-window (`wid`) player there instead of a Render API rewrite (below).
- **Free, and donations unlock nothing.** Reflux costs nothing and nothing in it is gated; donations, when there are any, are voluntary support (2026-10-19, "free at launch"). That entry's "Reflux Pro is a possibility for later" is not decided by this one: any paid offering would be a separate owner decision, and it would have to respect the GPL.
- **The rights audit (2026-11-19; not legal advice, and no legal clearance is claimed):** 253 commits from 2026-10-08, one human author (the owner, under two addresses), the rest written with AI assistance at the owner's direction (commits authored by or co-authored with Claude); no merge, no pull request, no outside contributor, so no other copyright holder's permission is needed. Nothing copied into the tree needs separate treatment beyond what is listed above as carrying its own license; the decode-probe samples are generated output. Every component in `legal/components.txt` is compatible with distribution under GPL-3.0-or-later: Apache-2.0 (compatible with GPLv3, not GPLv2-only), MIT, BSD, ISC, Zlib, FTL, Unicode-3.0, public domain, LGPL-2.1-or-later, JNA's Apache-2.0 OR LGPL-2.1+, OpenJDK's GPL-2.0-only WITH Classpath-exception-2.0 (the exception covers running and bundling), the GCC runtime exception, and glslang's Bison exception. Still for a human legal review (RELEASE.md, "Legal review"): the copyright status of AI-assisted portions; whether "RSX Develops" is the right name for the holder; the GPLv3's "Installation Information" for Android builds distributed by the stores (section 6: Android lets a user install a modified build under another identity, as the debug build is, but that is to be confirmed, not assumed); and whether end-user terms beyond the GPL and the stores' are wanted.
- **Contributions** are taken under the project's license (inbound = outbound), with no contributor agreement and no copyright assignment (CONTRIBUTING.md).
- **About Reflux** (an owner-authorised exception to "documentation only" for this change): its row is "Copyright and license · Free software · GPL-3.0-or-later"; the page reads the copyright line from `NOTICE` and shows `NOTICE` then the GPL whole; it never shows the Free Software Foundation's copyright line from the license as Reflux's. The desktop archives carry `NOTICE.txt` beside `LICENSE.txt`. No other application behaviour changes.

**The Linux libmpv direction changes with the license (decision only; nothing implemented):**
- **Kept:** the native-window integration (`wid`, the child surface, the overlay). With Reflux under the GPL, a GPL-enabled libmpv (`-Dgpl=true`, which brings X11 output back) may be distributed with it, so the LGPL-only Render API migration is **no longer the planned route** (it supersedes the "For the owner" route in 2026-11-18, "Linux libmpv cannot be bundled under the LGPL-only rule").
- **Probably a build of Reflux's own:** a reproducible Linux libmpv, pinned like Windows' (tools/libmpv), to guarantee X11 output and the runtime Reflux needs. Its exact mpv and FFmpeg configuration and the license of every library it links must be verified before it is built or shipped; enabling GPL does not make every FFmpeg dependency redistributable, and `--enable-nonfree` is never used. Its corresponding source is published beside each release, as for Windows.
- **The owner's codec exclusion for the bundled Linux runtime** (stated by the owner on 2026-11-19 as an existing decision; it had not been written in the repository before, and is recorded here): no software decoders for H.264/AVC, HEVC/H.265, AAC, AC-3/E-AC-3, DTS, or TrueHD in a libmpv Reflux bundles for Linux, unless the owner changes it. **Consequence, to be weighed before such a build ships:** those formats would play only through hardware decoding (VA-API, where the GPU has it) or not at all; AAC and AC-3 sound, common in films, would have no decoder. Until a bundled build exists and the owner accepts what it plays, the tarball keeps using the distribution's libmpv, the user's own install, with the per-distribution hint (2026-11-18), which plays all of them.
- **Patents are not a copyright question.** The GPL settles who may copy the code; it does not license any codec patent. No claim is made that GPL licensing removes a patent obligation.
- **Unchanged:** Windows keeps its working LGPL libmpv build (tools/libmpv; its decoder set as it is), and Android keeps Media3.

**The stores:** neither Google Play nor the Amazon Appstore has an open-source setting, and nothing in their consoles changes for this. What may need the owner's attention there is in RELEASE.md, "Store and listing actions for the license".

## 2026-11-18 — Beta 2, Phase 1: an authorised exception to the Beta Season freeze, and what it decided

**Decided by the owner (2026-11-18): Phase 1 of the Beta 2 cycle is authorised inside the Beta Season.** The freeze above stands for everything else; this is a named exception with a named scope, not its end. Plan, research, critique, and the revised plan: [BETA-2.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-2.md#phase-1-reliability-security-data); what ran: VERIFICATION.md, "Phase 1".

- **Permitted:** the eleven Phase 1 workstreams (profile deletion authorisation B-018; Linux libmpv start-up B-031; the Android frozen frame B-001; the Windows process report B-026; several addresses for one Jellyfin server B-003; unavailable favourites B-033; resolution and HDR labels B-024; the scanning sign's overlap B-005; metadata and search speed B-006; an opt-in statistics foundation; performance baselines) and, added by the owner the same day, bundling libmpv with the Linux tarball (workstream 12). **Not authorised by it:** a version change, a tag, a release, a store upload or promotion, a push, a public website change. Each stays the owner's own decision (VERSIONING.md).
- **Why the exception:** two security and data defects (B-018, B-003) and two playback failures (B-001, B-031) reported by testers in the season's first days are exactly what a beta exists to find; fixing them in place keeps the beta's evidence about the build people will get.

**What Phase 1 decided:**

- **A protected profile is deleted only with its own PIN, checked where the deleting happens** (B-018). `Library.deleteProfile(id, pin, key)` verifies the target profile's PIN in the same transaction that deletes, with the counting and waiting of opening it (one rule, `verifyPin`); the experience layer checks it first too, so that nothing is signed out or deleted on a wrong PIN. There is no token to reuse: the PIN is the authorisation and it is consumed by the operation it was given for. The open profile's PIN, a confirmation, or having opened the profile authorises nothing. **Left for the owner:** "Forgot PIN" still erases a protected profile's private data without its PIN, by design (it destroys what the PIN protected rather than revealing it, and it is how a forgotten PIN is recovered). Removing that escape would make a forgotten PIN unrecoverable; keeping it means a PIN protects privacy, not against deletion of the data by someone at the device. Not changed here.
- **libmpv's numeric locale is C, set once and re-checked** (B-031). On Linux the JVM adopts the person's locale for every category before `main()`; libmpv refuses any `LC_NUMERIC` but "C" (`mpv/client.h`), so on most desktops (the tester's was `en_US.UTF-8`) it never started. Reflux sets `LC_NUMERIC` (only that category) to "C" first thing in `main()` and checks it again before each engine is made, writing only if something changed it. Java's own `Locale`, which formats the interface, is untouched. Rejected: a launcher script (`LC_NUMERIC=C ./reflux`; not a fix, and lost by desktop launchers), and switching the locale around each call (process-global and racy).
- **A new engine gets a new video surface on Android** (B-001). The surface is keyed on the engine, and the engine is attached by an effect on (engine, view) rather than by the view's factory. One engine still keeps its one surface across the full player, the dock, and picture-in-picture (M10).
- **One server, several addresses, one connection** (B-003). The ordered addresses live in the connection itself (the sealed config: Jellyfin `alt=`), so that the adapter that chooses an address per request and the record of which addresses exist are one truth; no table was added and no SQL migration was needed (an old connection reads as one address). `EndpointSelector` (core, pure): the home network first, then overlay networks (Tailscale), then the rest, in the order added; requests stay with the address that last answered; a request fails over only when an address does not answer at all; an availability check tries the more preferred addresses again at most once a minute, which is how Reflux goes back to the LAN. Signing in at a second address of an account already in the profile combines the two (`SourceConnector.combine`): the new sign-in's token is kept, the old session ended, every address kept. Rejected: a `source_endpoint` table (a second truth beside the config, and a database write per network change), a separate source per address (duplicate libraries).
- **A server's name for a version is an edition only when it names one** (B-024). "Heat 4K" and "2160p HDR" say a resolution and a range, which the stream already says with authority; only a cut ("Director's Cut") or what a name says beyond its quality words is kept (`VersionNames`). The exact picture size is shown on the version's technical line only when a probe or the source read it.
- **Search keeps what it searches until the library changes** (B-006), invalidated by the database's own change notifications on every table it is made from; and a listing reads availability for what it shows, not the whole library. Measured, not guessed (VERIFICATION.md, "Phase 1").
- **The library's sign never covers the page** (B-005): the dot alone where the page starts beside it (a phone, a television), the words only in a bar of their own, cut short.

**Opt-in technical statistics: a foundation, nothing sent.** The owner authorised exploring statistics for Beta 2. Decided:
- **The foundation is Reflux's own and provider-neutral** (`dev.reflux.core.telemetry`): a closed schema (enums and coarse buckets only, no free text; a test fails if a field of another type is added), consent OFF until the person says yes, nothing recorded or queued before, a "no" forgetting what was waiting, one batch per send and dropped when not accepted (never retried in a loop), and no identifier of any kind. **The only transport builds have is `Disabled`**; with it Settings does not offer the choice, so nothing claims to share what is not shared. PRIVACY.md and the store declarations are unchanged because the data flow is unchanged.
- **Providers weighed (from their public documentation, to be rechecked against current terms before any is adopted):** Firebase/Google Analytics (rejected: advertising and Google identifiers, automatic collection, a Google account dependency on Fire TV and desktop); PostHog (rejected as an SDK: autocapture and device properties by default; usable only as a plain HTTP endpoint with everything off); Sentry and other crash reporters (rejected for this purpose: stack traces and messages are exactly the free text Reflux must never send); Plausible and Umami (web-page analytics; not built for application events); TelemetryDeck (application-focused, privacy-oriented, but its model is a per-user hashed identifier Reflux does not want); **Aptabase** (open source, application-focused, no device identifiers, self-hostable or hosted in the EU; recommended for evaluation, called through Reflux's own transport over plain HTTPS rather than its SDK); **a minimal Reflux-run ingestion endpoint** (most control, an operational cost the project does not have today). **Recommendation:** evaluate Aptabase (EU hosting or self-hosted) behind `TelemetryTransport`, with Reflux's schema as the whole contract. **Before anything is sent:** the owner approves the provider and its data contract; PRIVACY.md, the website's privacy page, Play's Data safety, and Amazon's questionnaire are updated to the actual flow; the Settings switch ships with the transport. None of that is done.

**Linux libmpv cannot be bundled under the LGPL-only rule (workstream 12).** (Superseded in part on 2026-11-19, "Reflux is free and open source under GPL-3.0-or-later": the LGPL-only rule no longer applies to Linux, and the Render API route below is no longer the plan; the finding about mpv's X11 code stands.) mpv's X11 support is GPL-only (mpv 0.42.0, `meson.build`: `x11_opt = get_option('x11').require(get_option('gpl'))`; `video/out/x11_common.c` and `vo_x11.c` are GPL), and `gl-x11`, `egl-x11`, `vdpau`, and `vaapi-x11` depend on it. Reflux's Linux player embeds mpv in an X11 window (`wid`), under Wayland through XWayland, so an LGPL libmpv of Reflux's own cannot show video there, and shipping a GPL libmpv beside proprietary Reflux is a licensing decision the project has refused ("How Reflux builds its Windows libmpv"). **Decided:** the tarball keeps using the distribution's libmpv, the user's own install under the distribution's terms, and says exactly what to install on each distribution (`LinuxPlaybackSetup`, verified in clean Ubuntu 22.04, 24.04, Debian 12, and Fedora 41 containers). **For the owner:** the route to a bundled libmpv that works everywhere is an LGPL libmpv driven through mpv's render API (OpenGL render context, not GPL-gated), with Reflux owning the GL surface on Linux. That replaces the Linux video surface (`VideoSurface`, `X11ErrorGuard`, `wid`): an architecture change for a milestone, not a packaging task. Alternatively, a legal decision about GPL redistribution. Neither is taken here.

**Windows "two Reflux processes" (B-026): not reproduced, and not yet explained.** The packaged `Reflux.exe` is a launcher with the application as its child (two processes named Reflux while it runs). Closed from its window, both went in under a second in every one of 19 runs on the owner's machine, with nothing left. The report's two entries of about 22 MB each after closing match neither a running application nor this pair as measured, so the report stays open (B-026 in [BETA-2.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-2.md#the-three-phases)). No code changed; the procedure for a tester who still sees one after closing is in VERIFICATION.md.

## 2026-11-16 — Sources: two actions on the card beside a side navigation; the logo goes Home; the keyboard does not choose the layout

**Context.** The owner approved the Sources assessment of 2026-11-16 (VERIFICATION.md, "Post-M11 follow-up") and asked for the sidebar's Reflux name to go Home, as the website's does. On the Pad 7 the owner saw Search with no mark in the rail: the keyboard's inset was taken from the window the layout is chosen from, so a tablet in landscape (about 1164 × 777 dp) fell under 600 dp tall and was laid out as a phone on its side.

**Decisions.**
- Beside a navigation down the side (`RAIL`, `SIDEBAR`), a source card carries **In your library** (a compact switch, named "In your library, <source>" for a screen reader) and **Refresh / Try again** (named with the source) at its right; opening the card shows the rest without repeating them. Remove stays inside, behind its question. Phones (`BOTTOM_BAR`, `COMPACT_RAIL`) and televisions (`TV_RAIL`) are unchanged: a remote moves one card at a time and a phone has no room beside the name (`sourceActionsInline`).
- The Reflux name at the head of a tablet's rail and a desktop's sidebar is a button, "Reflux, Home", that does what choosing Home does (the stack back to Home alone; playback, the profile, and the library untouched; pressing it at Home adds nothing). A television's rail keeps its mark as decoration, not a focus stop, so remote behaviour does not change.
- The layout (form factor, navigation) is chosen from the **whole window**; the on-screen keyboard's inset is given to the pages and to what floats over them (`RefluxApp(keyboard = ...)`). A side navigation keeps the window's height and the keyboard rises over its foot.

**Alternatives rejected.** Keeping the compact rail while typing (the layout morphing under the viewer's fingers, losing the mark and the utility area); padding the side navigation too (its eight entries do not fit above a tablet keyboard); making the logo a stop on a television (an extra stop above Home for every remote user).

## 2026-11-15 — Trakt is the metadata provider (M11 D5)

The owner decided D5 (history/milestones/M11-DISTRIBUTION-PLAN.md, section 3): **TMDB is out; Trakt is Reflux's metadata provider.** This supersedes "TMDB: working non-commercial classification" (2026-11-08), whose clarification request had gone unanswered since it was sent.

- **The architecture is unchanged.** Reflux stays provider-neutral at `MetadataProvider`; `metadata:trakt` (`dev.reflux.metadata.trakt.TraktProvider`, provider ID `trakt`) replaces `metadata:tmdb`, which is removed rather than kept beside it. No Trakt type reaches `core`. Matching, evidence, identity, watch state, versions, and the artwork precedence (the user's choice, the source's, embedded, the provider's, inherited, generated) are as they were; Trakt is one provider witness.
- **Metadata only, no account.** The Standard API with the application's Client ID (`trakt-api-key`, `trakt-api-version: 2`); no client secret is shipped, no OAuth, no Premium. Trakt sign-in, scrobbling, history sync, watchlists, and ratings are future product features, separate from this.
- **The Client ID is configuration, not a secret.** It identifies the application; it is not hidden behind a backend. It is not in the repository either, because development and production use different IDs (Trakt issues a production app and Client ID once production access is granted): `-Preflux.trakt.clientId` or `REFLUX_TRAKT_CLIENT_ID` locally (the development ID), and for releases the repository **variable** `REFLUX_TRAKT_CLIENT_ID` (the production ID). A release build fails clearly without it; a rehearsal builds without it. It is never printed by Reflux's code or the workflow.
- **Images are Trakt's own, cached.** The adapter returns the image URLs Trakt gives (with `https://`), never builds another service's, and calls no other image service; every picture is downloaded into `ArtworkCache` and drawn from there, as Trakt requires (no hotlinking).
- **Rate-aware, without slowing other providers.** A Trakt-specific `TraktRateLimiter` (a budget for 500 requests per 5 minutes, corrected by `X-Ratelimit`; `Retry-After`; bounded backoff with jitter; short waits waited out, long ones failed at once) cooperates with `ProviderGate`, which gained one provider-neutral rule: a wait the provider asked for (`MetadataUnavailableException.retryAfterMs`) is kept even when the viewer asks.
- **Changing provider keeps what is known.** Works matched with TMDB keep that entry until Trakt's replaces it, and are found again through the catalog IDs it gave (TMDB, IMDb, TVDB); the viewer's Identify choices are carried over; the old provider's pictures go when the new entry arrives. Name tags `{trakt-…}` are read as the provider's own ID.
- **Attribution and disclosures.** About Reflux shows "Reflux uses Trakt but is not endorsed or certified by Trakt." (Trakt's API use policy), with no Trakt logo; the website's credits and privacy page, the store listing material, and the privacy inventory say what Trakt receives. The old claim that no user data leaves the device is withdrawn: with "Online metadata & artwork" on, media titles go to Trakt for app functionality, optional, over HTTPS (PRIVACY.md, "Store disclosures"); the consoles' final classifications are made against their current wording.
- **What Trakt does not give, Reflux does not invent:** no franchises (no provider collections from Trakt), no per-episode guest cast (one request per episode is not worth it), no image language or score. Season and episode names are English.
- **Not verified live.** No Client ID was configured when this was implemented; every behaviour above is tested against recorded response shapes (Trakt's API contracts, github.com/trakt/trakt-api, read 2026-11-15), and the first live run with the development Client ID is an owner-enabled check (VERIFICATION.md).

## 2026-12-22 — The website's typeface always arrives, and its screens are Beta 4's

- **Manrope is `font-display: swap` over a fitted fallback.** This replaces `optional` (2026-11-12). With `optional`, a page whose font was not ready in the first tenth of a second kept the system's face for the whole visit, and only the built site preloaded it, so the same page could change face from one refresh to the next. The fallback takes Manrope's widths and heights through `size-adjust` and the ascent and descent overrides, so the reason for `optional`, text that does not move, still holds.
- **Six films are shown, and no others:** Glass Half, Caminandes: Gran Dillama, Caminandes: Llama Drama, Hero, Wing It! and Charge. The earlier pictures are kept in `website/archive/` and are not served.
- **The inventory is `website/src/screens.json`.** A page names a screen from it, and a test refuses one that is not there.

## 2026-12-25 — Beta 5: settings by subject, with whose each one is said

- **A setting is under its subject, not under whose it is.** Beta 4 kept a profile's settings on the Profile page and the device's in Settings (RC 1 Part 2, A). Someone looking for subtitles had to know first whose setting it was. Settings now has a category for each subject; a page says "This profile" and "This device" over its two parts. This replaces that part of the decision of 2026-12-04; "one home for each setting" stays.
- **A profile that does not manage the device opens Settings and sees its own.** Before, it did not see Settings at all, because nothing of its own was there. What AC-PROF-10-1 protects is unchanged: the device's pages stay closed to it by every route. A guest has no settings.
- **Notifications is a ninth category.** Its settings belong to none of the eight.
- **Receiver formats are one closed group in Audio** that says who it is for, instead of one switch per format among everyday settings.
- **No preference moved between owners, lost its value or changed its stored name.** The table is in [SETTINGS.md](../product/SETTINGS.md).

## 2026-12-25 — Beta 5: a pin is edited where it stands, and a page is searched from its toolbar

- **A pinned place has a menu on its row**, by right click, long press, Menu or X, and the same menu behind a visible button on its page. The Unpin button on the page is gone; it stood beside everyday actions and undid one.
- **A pin's picture is its titles' own artwork or one of Reflux's marks**, not a file from the device: it needs no file access, no copy to look after, and works alike with a remote. It is kept in the pin's existing icon field as `art:<title>`; an earlier Reflux shows the kind's mark for it.
- **Finding within a page is an icon that opens into a field.** The word "Search" is the destination's, and is not used for the page's own field.

## 2026-12-25 — Beta 5: an export is a second file; copies stay where they are

- **Nothing kept by Android is moved to public storage.** Another application gets a copy by a content address that ends (`CopyProvider`, not exported, read only), or a second file through Android's folder picker.
- **One folder is asked for, and every chosen file goes there.** Android's picker for a single document would ask once for each file. The grant for the last folder is kept so that a failed file can be tried again, and is let go when the next folder is chosen.
- **A taken name gets a number.** Asking for each of twenty files is no choice, and writing over a file Reflux did not make is never right.
- **Where a system has no folder picker the action is not shown** (Fire OS). A button that can only fail is worse than none.
- **Subtitle files beside a copy are not exported yet.**

## 2026-12-25 — Beta 5: a television's sound output changing is not headphones being pulled out

Android says "the output is going away" (`ACTION_AUDIO_BECOMING_NOISY`) for both. On a television the HDMI output is reported as removed each time its format changes, and Reflux paused as if headphones had been pulled out (B-251). On a television Reflux now pauses for it only where headphones (wired, USB, Bluetooth, a hearing aid) were in use (`SoundOutputs`). Phones and tablets are as they were: it always pauses.

**The film's clock after a jump.** The stick's output for undecoded Dolby says, for its first readings, where the output before it had been. Media3 cannot tell that from a counter that wrapped. Reflux gives Media3 an `AudioTrack` of its own for undecoded sound only, which does not believe an output to have played longer than it has been playing. Turning passthrough off on Fire OS would have hidden the fault and taken Dolby from everyone with a receiver, so it was not done.

## 2026-12-25 — Beta 5: a compositor that tiles decides the window's size

Under a Wayland compositor the toolkit does not know (niri, and by the same rule Sway, Hyprland and labwc), Reflux tells the toolkit that windows get no frame, and asks for no more than 480 × 360. A third of a screen is an ordinary size there, and Reflux has layouts for it. The scale is read again in the first seconds after the window opens, because the X server niri uses gives the display's own only then (B-291). `REFLUX_SCALE` still decides outright. KDE Plasma and GNOME keep the rules they had.

## 2026-12-25 — Beta 5: the player's bar, the volume, and a finger on the picture

- **The timeline always has a row of its own.** Sharing a row with the buttons was the crowded case on the widest screens, where there is most room. `PlayerControls.timelineAbove` and the bar's largest width are gone.
- **The volume is with playback, at the left.** Its level opens to the right into empty space, so nothing moves from under the pointer. At the right, among the lists, opening it would have pushed the speaker away from the pointer that opened it. This replaces the overlay above the button (D-59).
- **The volume is always the device's.** On Android `AndroidMediaVolume` reads and sets the media stream. Where the device fixes its volume there is no gesture and no Volume list, rather than one of Reflux's own. A Fire TV Stick on HDMI ignores a new volume and says it is not fixed, so a television device whose sound goes out by HDMI counts as fixed.
- **A television reaches the volume through its lists.** The player has no focus on a television; a list is where a remote goes for everything else.
- **What a jump moved by is on the timeline, not in the middle of the picture**, and is the distance made good: four seconds back from 0:04.

## 2026-12-25 — Beta 5: one press of a controller is one step, however many report it

Steam shows a controller again as its own pad, and can type keys for it as well. Asking which of them is "the real one" fails with each new version of Steam, so Reflux compares what is said and when. Two people pressing the same button within 90 ms on two controllers lose one of the two presses; that was accepted.

## 2026-12-25 — Beta 5: collections come from the server or from Reflux

Making collections by hand, and saving a filtered view as one, is removed. A collection is now what a Jellyfin or Plex server says it is, or a film series the metadata provider names (LIB-13).

What was weighed:

- **Keeping the hand-made kind beside the servers'.** It meant two places to organise the same films, and Reflux's copy could not be written back to a server. Those already made are kept, open and removable, so nothing is lost and nothing is migrated destructively.
- **Guessing groups** (genre, decade, keywords, similarity). Not done: a wrong group is worse than none, and the filters already answer those questions.
- **Writing to the server.** Not done. Reflux only reads.
- **Server collections with no title the profile may see.** Not listed, so a name never reveals a hidden title.
- **Home.** A server collection becomes a row of its own only where it stands for a film series; the others can be added in the Home layout.
- **Recently Added** (HOME-13) holds everything from the last seven days and tops up with older dated works to eight, so it is neither cut short nor empty. A library whose dates are all from one reading still has no row.

## 2026-12-25 — Beta 5: the episodes are the page; the room beside them is gone

Beta 4 put the season's and the show's facts in a column beside the episodes from 1280 dp (DETAIL-06). The column ended after a few rows and left the rest of that side empty, and the show's facts in it repeated the page's header. The episodes now have the page's width: larger stills, words held to a readable measure, and two to four side by side where each keeps at least 640 dp. The season's own facts are a line above the list. This replaces AC-DETAIL-06-2 to 06-4; DETAIL-7 holds the new criteria.

## 2026-12-25 — Beta 5: Linux has Reflux Setup, and two downloads

**Decided by the developer.** Installing Reflux on Linux is to be as plain as on Windows. Design, evidence and what is open: [LINUX-SETUP.md](../release/LINUX-SETUP.md).

- **Reflux Setup for Linux is part of Beta 5** (LINUX-04), and Beta 5 is not released without it. Beta 5 may take longer for it.
- **Two official Linux downloads:** `reflux-<version>-linux-x64-setup.AppImage`, first and recommended, and `reflux-<version>-linux-x64.tar.gz` for whoever installs by hand. The `.deb`, the RPM, the Arch package and the Flatpak are retired as downloads, after Setup has been verified and not before. This replaces, for Beta 5 on, the formats chosen in RC 1 Part 8 and Beta 4 (D-102 for the Flatpak). Published releases keep their files.
- **Nobody is moved silently.** Setup never writes over or removes a Reflux that a package manager or Flatpak owns; it says who owns it and how to change over.
- **It looks like the Windows setup:** the same pages, words, colours and pictures, in Compose, which Reflux already uses. Compose gives Linux screen readers nothing (B-281); Setup is therefore usable by keyboard alone and from a command line, and is not called accessible to screen readers.
- **It installs for the person who runs it,** without a password, into `~/.local/opt/reflux`. The library and settings stay where they are, through updates and removal.
- **Setup may ask for the system's password for one thing at a time,** through the desktop's own prompt, to have the package manager install what is missing. Its window never runs as root and it adds no repository. Reflux itself still runs no package manager and asks for no elevation (UPD-04 stands).
- **An ordinary window** with the system's title bar, so that GNOME, KDE and tiling compositors each treat it as any other.
- **The font** is Selawik if it fits, otherwise Manrope. Segoe UI may not be redistributed.
- **The website opens on the visitor's platform** and never guesses a distribution.
- **Only what was tested is named as supported.** x86-64 only.
- **The look is approved before the installation is built.** The developer approved the prototype on 2026-12-25.

## 2026-12-25 — Beta 5: how Reflux Setup installs, for one person and for everyone

The developer approved the installation's work on 2026-12-25, with installing for everyone through the system's own package managers.

- **Setup never deletes the library.** The switch for it that was planned is gone: there is no question whose wrong answer loses a library, its settings or downloads. Whoever wants them gone is told the folder.
- **The new files are made ready beside the old folder, tried, and put in its place by a rename.** They are siblings of it (`.reflux-new-…`, `.reflux-old-…`), not a folder inside it, because a folder cannot be renamed into its own place. A journal in `~/.local/share/reflux-setup` says which step was reached; the next Setup goes back or finishes by it.
- **A file in Reflux's folder that Reflux did not put there moves on to the new folder**, and one whose name the new Reflux needs is kept under another. Files are known by the list Setup wrote, with their SHA-256.
- **The menu entry names the icon by its path.** Copies in the icon theme would need its cache refreshed, and would be more to take away again.
- **For everyone, Setup makes the package on the computer** (`.deb`, RPM or Arch package) and the system's package manager installs it, owns it and removes it. Setup writes nothing outside the home folder itself. The package has no scripts, so none of Setup's code runs as root. The two other ways were a folder in `/opt` that no package manager knows, and four packages inside the download.
- **One command is asked for at a time,** fixed in Setup, shown or named before the system's own question (`pkexec`). Setup refuses to run as root.
- **A package already there is updated only by its own manager, and only when asked.** Another manager's, a Flatpak and a copy from the archive are named and left alone. An older version is never put over a newer package.
- **Fedora's and Arch's read-only relatives get the installation for one person only.**
- **The formats retired as downloads keep a way on:** where a release has no file for a package, Reflux says how to go over to Setup.

## 2026-12-26 — Beta 5: Setup in a window and in a terminal, on Linux and Windows

The developer added this to Beta 5: Reflux is installed by a window or by one command, on both systems, and either can update, repair, reinstall and uninstall it.

- **One implementation on each system.** The commands' scripts (`tools/install/install.sh`, `install.ps1`) only check the computer, fetch the published Setup over HTTPS, hold it to its SHA-256 and run it. What is installed, and what is done about it, is Setup's: on Linux the engine behind its window, on Windows the same Inno Setup file, run without its pages. Windows' uninstaller is the one Windows Settings runs.
- **Nothing is replaced unasked.** Over an existing Reflux the command asks, with Update as Enter's answer; with nobody at the terminal it names the four and changes nothing. Uninstalling needs `--yes` (`-Yes`), or the word typed.
- **What the four mean.** Update: only to a newer version. Repair: the files that are missing or changed, found by SHA-256, and the menu entries. Reinstall: every file. With a newer Setup, Repair and Reinstall bring its version, since another version's files cannot be put back. Uninstall: Reflux and its shortcuts; the library, settings and downloads stay, and neither way can delete them.
- **The scripts are the website's**, filled in by its build from the newest published record, so the command and the download page can only offer the same file. A release without Setup on both systems has no command.
- **Linux: never as root.** For everyone it asks the package manager, through `sudo` in a terminal and `pkexec` in the window. **Windows: for one person only**, as before, without an administrator.

## 2026-12-26 — Old sign-ins: no trace once moved, and a choice where there is no keyring

**Decided by the developer (2026-12-26)**, for Beta 5 (B-302, B-303).

- **No trace in the library's files.** Not a promise about the drive: wear levelling, snapshots, filesystems that copy on write and backups can keep old data. What the library deletes is overwritten, and every existing library is rewritten once at a start, after a checked copy of it was made. A failure never costs the library or a sign-in: it is as it was, and is tried again, in three starts at most.
- **Linux without a keyring.** This replaces one clause of 2026-12-04 (A-09): a connection an earlier version stored in the open is still neither moved nor deleted unasked, but Sources now says so and offers a keyring or forgetting it. Forgetting asks the server to end the session, as removing a source does. The rest of that entry stands.

## 2026-12-26 — Beta 5 is released; the two-day rule is Beta 6's

- **`0.9.0-beta.5` is released on 2026-12-26**, for testers from 27 December: Google Play's closed test, Amazon's Live App Test, the public GitHub pre-release and the website. The developer ordered it with B-304's fix in it.
- **What it goes out without** is a known limitation, not a gate: B-290 on a phone with Android 17, Linux on a physical computer, and what [BETA-5.md](../roadmap/releases/BETA-5.md#state) lists as owed.
- **B-306 does not hold it up:** a click in the first moment of Settings, Downloads can meet the row beside the one meant; the change is seen at once and taken back the same way.
- **Two days in a row without a new issue** are asked of Beta 6, a long development phase, and not of Beta 5. Beta 6's release is opened by the developer when the time comes.

## 2026-12-27 — Beta 6 is opened

- **Beta 6 is developed in `beta-6`**, begun from `f5190c628`, the last commit of `beta-5`. Beta 5 is closed: its branch, tag, builds and records stay as they are. The version is not changed by this.
- **Branches meant to stay:** `main`, `beta-6`, `beta-5` and `beta-4`. Retiring `beta-3` needs an approval of its own, which has not been given.
- **The Release workflow is switched off on GitHub** while Beta 6 is developed, so that no push or slip can publish. Only the developer has it switched on again. Until then nothing can be built for a channel, a further Beta 5 build included.
- **Packaging is checked separately**, by a workflow for `beta-6` that can only read the repository and publishes nothing.
- **The stability rule of 2026-12-26, in detail:** two consecutive calendar days of genuine use without a new bug being discovered. A newly discovered, reproducible bug or regression starts the count again, once its fix has been verified. Reports of known issues, preferences and faults of the environment do not by themselves, and the reason is written down. A change to the code does not by itself either. No set of platforms is required. The count begins only when the developer starts qualification against a named build or commit. The record is in [BETA-6.md](../roadmap/releases/BETA-6.md#stability).
- **Beta 6 may become the final beta**, depending on its qualification and the developer's decision. That is not decided.
- **`beta-3` builds no candidate any more**; the beta branches build betas only, and a further Android package of a tagged beta comes only from that beta's own branch. `beta-3` itself is kept.
- **`main` and every `beta-*` branch** can be neither deleted nor force-pushed on GitHub. No pull request and no status check is required. Dependabot tells of known vulnerabilities; it changes nothing by itself.
- **The names of test devices and of the development machine are not published.** Current documents name categories; the names are in a local file. Dated records keep the names of their day.
- **The number DOWN-10 had been given twice.** The rules for network, battery and space, which had it first, keep it; Beta 5's sharing, export and several at once is DOWN-13. Records and commits from before say DOWN-10 for both.

<a id="beta-4-programme"></a>
## 2026-12-28 — Beta 6: choices made while stabilising

Made during the stabilisation of Beta 6 under the developer's standing instructions of that day. Each can be changed before Beta 6 is released.

- **Reflux asks for the home network on Android 17 (B-290, SRC-10).** The permission is declared at target 36 and asked for, after Reflux has said why. This replaces way B of [BETA-5.md](../roadmap/releases/BETA-5.md#b-290-the-decision-that-is-asked-for), which only said what to change by hand. *Why:* it is the only way that lifts a refusal Android already recorded, and it is what target 37 will need anyway. *Against it:* everyone with Android 17 is asked once, also those who never had the fault, and Android's advice for target 36 is not to declare it. *Not chosen:* target 37 now (it changes more than this), and leaving it to the settings. Once a released build declares it, taking it out again brings the fault back for whoever refused. D-36 (when the target becomes 37) is open as before.
- **A television's focus glow is a kept picture (B-221)** and not 32 outlines drawn in every frame. *Not chosen:* a simpler glow or none on televisions, which would have looked different.
- **A lost graphics device is answered inside Reflux (B-061)**, by reading one value of Skiko's own record, and only with the Skiko it was tested with. *Not chosen:* OpenGL for everybody on Windows, which costs performance to avoid a rare fault; waiting for Skiko, whose newer versions do the same. This replaces option A of 2026-12-04, a known issue, which was decided before the crash could be reproduced.
- **libmpv may skip late frames before decoding them (B-139).** libmpv's manual calls it a mode not usually recommended, because frames can go missing without need; measured, none does where decoding keeps up. *Not chosen:* leaving it, with the sound seconds ahead on a slow computer; decoding with less care for everybody.
- **Connections to the library are kept for a moment on a computer, and writers take turns (B-335).** A lock for all writers was compared and not chosen when writes began to take the lock at once (B2-008); it is added now, beside SQLite's own waiting, because the faster reads let one writer wait for seconds. *Not chosen:* keeping connections for as long as Reflux runs, which leaves the journal beside the library all the time.
- **Home without repeats (B-338): Continue Watching, New Episodes and collections stay whole.** New Episodes is made of episodes and not of titles, and a series without the film that is in a row above would look incomplete. A row is filled from further back instead of being hidden when it is short. *Not chosen:* a second pass over the rows only as shown, which left rows of one or two.
- **A download's line takes focus along when it moves on the page (B-337)**, but only a viewer who has moved is taken to a finished copy; otherwise a remote left lying would let the page run down.
- **The sizes for another kind of input wait for its first press to end (B-297).** *Not chosen:* the same sizes for every input, which would make a desk's controls as large as a finger's.
- **A stream that lies on another server goes through Reflux (B-326)**, so that the sign-in stays behind. *Not chosen:* giving the player the last address, which can expire during a pause; forbidding redirects, which would leave such films unplayable; sending every stream through Reflux, which would put work between a server and the player for everybody.
- **A desk gets a smaller hero, title and poster, and nothing else.** *Why:* at 1080p Home's first row was cut off, while text and controls are already small on a 27-inch screen at 2560 × 1440. *Not chosen:* one smaller scale for the whole desktop; a television's standard size is left as it is until it was seen from a seat ([sizes](../roadmap/releases/BETA-6.md#sizes-at-a-desk-and-on-a-television)).
- **Android packages carry a profile of Reflux's own start and pages (B-200).** *Uncertain:* how much a store's installation gains; on the Fire TV it was 7 and 14 % in two rounds. It has to be recorded again now and then ([how](../release/RELEASE.md#the-start-profile)).
- **Pictures kept in memory are let go when Android asks for memory.** They are read again from the device when they are needed.
- **A television's smallest size is 70 % (B-342).** 75 was considered; on the device nothing is cut off at 70, and steps of ten are easier to follow. Larger sizes were renumbered so that every look of before is still there.
- **The phone's bar ends with Search (B-343, the developer).** The place a profile chooses stands with the library.
- **One playback setting is added: "Play the next episode" (item 25).** On until it is turned off, for each profile; off, the next episode is offered and waits. *Not chosen:* a default speed, which the player already offers where it is wanted; automatic skipping of intros, since X skips them (item 48 and 49's decision); another length of jump, which the marks on the buttons, the hints and the gestures would all have to follow; choices of decoder or buffer, which nobody can judge and which can break playback.
- **Ticks of the menus are at least 200 ms apart while moving (B-345).** *Not chosen:* cutting a tick off when movement stops, which cannot be done once the television has it.
- **Preparing whole rows ahead was measured and not kept (B-340).**
- **Collections takes a place among the pinned ones (B-348)**, kept in the same list. *Not chosen:* a number of its own beside the list, which every change of a pin would have to correct.
- **Rows are dragged by a grip and not by holding the row (B-349).** A finger that scrolls never moves a row, and what moves is seen. With the directions a row is picked up and put down, and nothing is kept before that. *Not chosen:* arrows on every row, which are three presses for three places and make each row wider.
- **The hero's line gives way around the main button (B-351).** "Details" as an icon was preferred to a second line and to smaller words on Resume.
- **Text on Windows is drawn without hinting (B-352).** It is a little softer at the smallest sizes than fitted text, and has no steps. *Not chosen:* another typeface, or other sizes.
- **Only a phone's search field unfolds (B-353).**
- **Focus is a ring and nothing else on a control (B-356).** This replaces the one "active" state that hover and focus shared, and the light behind every focused control. The light stays, at half its strength, behind pictures only. *Why:* fill, ring and light together said one thing three times, with three outlines. *Not chosen:* a fill without a ring, which is too weak across a room and on a surface that is lit already; the same fill at less strength under the ring, which still has two edges beside each other.
- **A controller's controls are 44 dp and not 56 (B-357).** Focus is moved and not aimed, so it needs no finger's target; what it needs is to be found and read. The sidebar shrunk to its icons keeps 56, as the developer likes it. *Not chosen:* the pointer's own sizes, which are small from a sofa; a factor over everything, which would also enlarge what is right already.
- **The page beside a moving sidebar is laid out at every frame (B-360).** This replaces UX-01's "laid out once and carried along", which left the window's edge bare. *Not chosen:* a layer the colour of the page over the strip.
- **A grid that changes its columns moves in rows, like a belt (B-361).** Cards flying straight to their new places were built first and not kept: they crossed the others, and left gaps.
- **A wait for data takes no control away (B-364).** This replaces "LOADING is exclusive" for everything after a film has opened: pausing, seeking and leaving all make sense during a wait.
- **Double speed: 200 ms for a finger, 250 for a mouse (B-365)**, not the system's long press, and the device's own output changes the speed on Android. A held button on a controller or a remote was left out here, and added the same day (below).
- **Every input holds for double speed, and it is one hold (B-375, the developer).** Space, a remote's OK and a controller's right trigger join the finger and the mouse. *The price:* Space and OK pause as they are let go, about a tenth of a second later than before; K and a controller's A do not wait. *Not chosen:* pausing at once and taking it back, which would be seen and heard at every hold; a controller's A as the held button, since the trigger is free; a hold for each input with a speed of its own.
- **A still of the picture travels on Windows (B-370).** "A native surface does not travel" (2026-11-12) holds; its picture does, for 300 ms, and the surface takes its place beneath it. *Not chosen:* a fade over the jump.
- **No timed choosing again of subtitles (B-363).** The film's file is at fault, not Reflux, and it would hide a real fault.

## 2026-12-28 — Beta 6: a date instead of a count of days

The developer's plan for the rest of Beta 6 ([in full](../roadmap/releases/BETA-6.md#the-plan-to-the-release)). It replaces the five days of use after the stabilisation, and the rule of two days in a row without a new bug (2026-12-26 and 2026-12-27).

- **Until 1 January 2027** the developer uses the builds in development and reports what is wrong. Every report is entered in the tracker. Small, safe faults are put right as they come; the rest wait for 2 January.
- **On 2 January** the last faults are put right, the code is frozen, and the full check, CI, Packaging and the device checks run on that commit. If all pass, Beta 6 is released the same day where Beta 5 was: Google Play, Amazon and the desktop, with the website.
- **The gate is those checks and no serious bug open**, not a number of days. With one open, another date is proposed and nothing is released.
- **Nothing in the release is approved by this.** The version, the Release workflow, the tag, the merge to `main`, each store and the website are asked for one by one on the day.
- **After the release** the testers that Google Play asks for are looked for.

*What is given up:* the two days showed that nothing new turned up in real use of the final code. A release on the day of the freeze has only the checks for the last fixes.

## 2026-12-29 — Beta 6: the two days of use come before the date

- **Before the release is prepared, Reflux is used for two calendar days in a row, for real, without a newly found bug.** The rule of 2026-12-26 and 2026-12-27 holds again, in the detail written there. It replaces the clause of 2026-12-28 that made the checks of one day the only gate; those checks are still asked for.
- **It comes before the calendar.** 2 January 2027 opens nothing by itself. A day on which Reflux was only left open does not count.
- **A new bug that can be repeated** starts the two days again once it is fixed and verified. Known issues, wishes and faults of the environment do not by themselves.
- **Approved for the stabilisation:** the checks still owed, corrections of the tracker, and small, safe fixes with a test. Not: new features, a new way to draw Home on television, further sound decoders, a bridge for screen readers on Linux, a new minimum size of the window on Windows.
- **Each step of a release is still asked for by itself.**

## 2026-12-29 — Beta 6: no descriptions in a phone's episode list; Home on the Fire TV stays as it is

- **On a phone an episode's description is not in the list.** It broke the flow and was of no use there (the developer, B-181). It is whole in the episode's sheet. Tablets, computers and televisions keep it beside the picture, where it takes no height.
- **The first way down Home on the Fire TV is accepted** from the seat (B-341). The larger rework of how Home is drawn (B-200) is deferred, and comes back only with a new and serious regression.
- **The device checks the developer made are accepted** and are not asked for again; which they are is in the [device checks](../release/BETA-6-DEVICE-CHECKS.md#accepted-on-2026-12-29).

## 2027-01-02 — Beta 6: released on this day; what goes in with it

- **2 January 2027 is Beta 6's release day, whether or not two days of use without a new bug have passed.** This replaces the gate of 2026-12-29. The two days stay worth watching, as an observation of quality, and hold nothing up. A fault that loses data or stops Reflux still does.
- **Each step is asked for by itself:** the version and Android's version code; the Release workflow; the tag; the release on GitHub; the merge to `main`; Google Play; Amazon; the website.
- **Approved: a small layer over Android's sound output** for the sound after a pause ([B-139](../BETA-BUG-TRACKER.md#b-139)). No fixed waits; playing on, seeking and speed keep their way. It stays only if the measurements on the devices pass.
- **Approved: old unprotected sign-ins move into the keyring after the window is shown** ([B-382](../BETA-BUG-TRACKER.md#b-382)). Each stays as it is until the keyring has it.
- **Beta 6 is the last beta.** `1.0.0-rc.1` follows it; there is no Beta 7. What is still open after Beta 6 is judged again in the release candidate's first step, and not put off in silence.
- **Approved: the sound on another output** ([B-392](../BETA-BUG-TRACKER.md#b-392)): a buffer made for twice the speed, and going back once to the last place heard when the output was made anew. A viewer's own jump always wins. Should the second part do harm, the first stays alone.
- **Ordered: a clear picture during a long hold for double speed** ([B-393](../BETA-BUG-TRACKER.md#b-393)).
- **Accepted: a phone's new episode list** ([B-181](../BETA-BUG-TRACKER.md#b-181-phone-the-episode-list-is-crowded)).
- **Recently Added is as long as the page is wide,** not eight ([B-385](../BETA-BUG-TRACKER.md#b-385)).
- **How often Home's suggestions change is each profile's choice** ([B-387](../BETA-BUG-TRACKER.md#b-387)). Eight seconds stays the usual.

### Desktop updates from inside Reflux

The developer's order of 2 January 2027. It replaces D-37's "link first" and the part of D-85 that left checks off until they are turned on. How it works is in [UPDATES.md](../release/UPDATES.md).

- **Reflux looks for a newer version when it starts and once a day,** and when asked. A switch in Settings, About, turns the first two off. What is sent stays as it was: nothing about the person or the device.
- **Nothing is downloaded or installed by itself.** Each takes a press of its own.
- **The signed list of releases stays the only thing believed.** No server of Reflux's own and no second list is added.
- **Reflux replaces only what Reflux Setup, or a person with an archive, put there.** The stores, a package manager and a Flatpak go on doing their own.
- **A way of installing is called supported only after it was tried by itself.**

### Subtitle tracks that say the same of themselves

- **Beta 6 tells them apart and remembers which one was chosen** ([B-388](../BETA-BUG-TRACKER.md#b-388)).
- **Showing two subtitle tracks at once is not in Beta 6.** The reasons are in the same entry. It needs a decision of its own.

## 2027-01-02 — Beta 6 is built a second time, with new update keys

The developer's order of 2 January 2027, a few hours after Beta 6 was published for Windows and Linux.

- **The passphrases of both update keys are lost,** so no list of releases can be signed that the published Beta 6 believes. The keys are built in and cannot be changed from outside ([UPDATES.md](../release/UPDATES.md#changing-and-losing-keys)).
- **The new keys go into Beta 6, not into `1.0.0-rc.1`.** Two keys in the places and under the names of the old two, each with its own passphrase and its own two offline copies. The old public keys are taken out: nobody can sign with them, so keeping them would serve no one and leave no spare.
- **It is a second build, beside the first:** tag `v0.9.0-beta.6-r2`, its own release and record ([the rule](../release/VERSIONING.md#a-second-build)). GitHub holds the first release fixed: its files cannot be exchanged, and its tag is not moved.
- **Whoever has the first build installs the second by hand once.** The first never learns of it by itself.
- **Updating from inside Reflux is advertised only while the signed list is on the website.** Until then the website says that it does not work yet.

## 2027-01-02 — What 1.2 is, and one place for each release's scope

The developer's order of 2 January 2027.

- **1.2 is about making Reflux feel as good as it looks,** by transitions that have a purpose. What Beta 6 already has is not counted as its scope.
- **Confirmed for 1.2: a finished film or show leaves Continue Watching in a movement,** and the others take their places without a jump. A show with an episode to follow stays. What counts as finished is not changed. [Its scope and criteria](../roadmap/releases/V1.2.md#1-a-finished-title-leaves-continue-watching). Not to be built in Beta 6.
- **Not decided:** whether the older proposals for 1.2 (the phone and tablet player, films in several parts, editions, collections) stay beside it.
- **Every planned release has one scope document** in `docs/roadmap/releases/`, made when its scope is established and not before ([how](../README.md#release-pages)).
- **`docs/history/` is gone.** What was still true in it moved to the documents that own it; the rest is in Git, and entries that cite it link to it there.

## 2026-12-13 to 24: Beta 4, D-01 to D-104

The numbered decisions of the Beta 4 programme, moved here whole when it closed. "Stage", "Phase" and "Run" are its own divisions ([record](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-4.md)).

What has been decided, what the research recommends, and what waits for the developer. The project's decision log is [DECISIONS.md](DECISIONS.md); the scope decision is recorded there and this document holds its detail. **A recommendation is never a decision**: a row under [Pending decisions](#beta-4-programme) becomes one only when the developer takes it and the log says so.

### Decisions

Taken by the developer, 2026-12-13.

| ID | Decision | What it changes | Evidence |
| --- | --- | --- | --- |
| D-01 | Everything planned for 1.1, 1.2, 1.3, 1.4 and 1.5 belongs to 1.0 | Replaces "1.0 adds no features" and the sequence 1.1 to 1.5. It is scope, not a statement that anything is built | [V1X-ROADMAP-ABSORPTION.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/V1X-ROADMAP-ABSORPTION.md) |
| D-02 | Releases after 1.0 are planned separately, later | 1.1 to 1.5 have no content until then; 2.0 stays a long-term vision | [ROADMAP.md](../ROADMAP.md) |
| D-03 | The programme has three stages: planning, implementation, qualification. Stage 1 changes no production code, version, dependency or infrastructure | Nothing is built, deployed or released by this stage | [README.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/README.md) |
| D-04 | Scope added beyond the old plans: pinned sources with films, shows and mixed pages; background monitoring and notifications; an update system; the Downloads redesign; the interface and motion requirements; Windows start and resize; the arrow-key investigation; the website's redesign | New records in the [inventory](../product/FEATURES.md) beside the absorbed ones | [PRODUCT-SCOPE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/PRODUCT-SCOPE.md) |
| D-05 | Lasting Linux sign-ins are never made by storing credentials in plaintext | Limits LINUX-01 | [SOURCES-AND-DISTRIBUTION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/SOURCES-AND-DISTRIBUTION-RESEARCH.md) |
| D-06 | D-01 brings back what earlier decisions had ruled out of 1.0, and so replaces them for 1.0: guest mode and Plex Home managed users (2026-11-11, "not to be reintroduced without a new decision"); playback in the background on Android (2026-10-13); downloads that continue with Reflux closed (2026-10-14) | PROF-01, SRC-07, PLAY-04, DOWN-01. The old entries stay in the log as history | [DECISIONS.md](DECISIONS.md) |
| D-07 | The interface rules, motion requirements and exclusions are requirements for the application and the website. Among them: nothing scales from zero, 0.97 is the smallest start, and pressed buttons scale to 0.97 | Replaces "Pressed is a dim, not a shrink". The fault that led to that rule must not return (UX-05) | [UX-AND-DESIGN-SPECIFICATION.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/UX-AND-DESIGN-SPECIFICATION.md) |
| D-08 | The website's redesign is a workstream of its own with an exploded view of the real interface. Frames of Sintel, Big Buck Bunny and Elephants Dream are not liked; Tears of Steel is | WEB-01 to WEB-13 | [WEBSITE-REDESIGN-PLAN.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/WEBSITE-REDESIGN-PLAN.md) |
| D-09 | The seventeen criteria of 1.0 are kept and reconciled with the larger scope | QA-04, [RELEASE-GATES.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-4.md#gates) | [V1.0.md](../roadmap/releases/V1.0.md#criteria) |
| D-10 | The Galaxy Watch is not a target | Nothing to plan | — |

Taken by the developer later on 2026-12-13, with the programme's new identity:

| ID | Decision | What it changes | Evidence |
| --- | --- | --- | --- |
| D-43 | The programme is the **Beta 4 Completion Programme**. Its three stages belong to Beta 4 | Names and headings. Stage 1's work is continued, not started again | [README.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-4.md) |
| D-44 | The next version is `0.9.0-beta.4`. The first stable version stays `1.0.0` | Answers D-20. The source still declares `1.0.0-rc.1`; it changes on the developer's order (UPD-12) | [VERSIONING.md](../release/VERSIONING.md) |
| D-45 | `rc-1` is kept unchanged as history. `beta-4` is the active branch with all of its commits; features are made on branches from it. The fix-only freeze of RC 1 does not govern Beta 4 | Answers D-21 | [RC1-BASELINE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/RC1-BASELINE.md#the-branches) |
| D-46 | `1.0.0-rc.1` is a later programme of its own with its own freeze, qualification and gates. January is possible, without a commitment | Nothing here is a release candidate's plan | [RELEASE-GATES.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-4.md#gates) |
| D-47 | RC 1's Parts 1 to 8.10 are Beta 4's baseline. Their names, dates and results stay as written | They are history, not results of Beta 4 | [RC1-BASELINE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/RC1-BASELINE.md) |
| D-48 | The requirement groups A to L are approved: Android's start, pins of single libraries, the smart features, Home, search, the phone, details pages, movement, backgrounds, filters by device, the two Android devices | 32 new records; 12 earlier ones extended | [PRODUCT-SCOPE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/PRODUCT-SCOPE.md#requirement-groups-a-to-l) |
| D-49 | There is no page for cast or for a person. Other applications are studied for what they do well; their design is not copied | DETAIL-03; the form of the research | [COMPETITIVE-UX-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/COMPETITIVE-UX-RESEARCH.md) |
| D-50 | The Nothing Phone (2a) and the Xiaomi Pad 7 are used during Stage 2 | QA-05, PERF-04 | [PLATFORM-QUALIFICATION.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/PLATFORM-QUALIFICATION.md#the-physical-android-matrix) |

D-20 and D-21 were questions until then and are no longer pending.

Unchanged: local first with no Reflux account or backend; the versioning policy; GPL-3.0-or-later; statistics off; haptics and rumble off by default; Vega OS, controller remapping (F-005), themes, a television mini-player, a transcoder of Reflux's own, Snap, AppImage and recommendations by AI stay outside 1.0.

#### Taken when Stage 2 opened (2026-12-13)

The developer opened Stage 2 and answered the questions of Phases 0 to 2. The log has them as [one entry](DECISIONS.md).

| ID | Decision | What it changes | Record |
| --- | --- | --- | --- |
| D-22 | On a phone, pinned entries are a row at the top of Movies and Shows and a list in Profile. Six pins at most; the rest are in Sources. A mixed page orders films and shows together by title, with a choice of All, Films or Shows | As recommended | SRC-01 to SRC-04 |
| D-23 | "Date added" is the server's own date for a server, the file's earliest time for a folder or share, and the newest episode for a show. A date that is missing, zero or in the future is replaced by when Reflux first saw the file, and such a file never comes first | As recommended | LIB-11, HOME-02 |
| D-32 | Casting is not built | As recommended. The evidence: [SOURCES-AND-DISTRIBUTION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/SOURCES-AND-DISTRIBUTION-RESEARCH.md) | SRC-09 |
| D-40 | Buttons scale to 0.97 when pressed; cards and televisions keep the dim. A wrong PIN shakes less on a television. Pages move from 0.96 to 0.97; the first arrival stays 1.04. Text in buttons grows step by step towards half the button's height where the label fits | As recommended | UX-05, UX-09 to UX-12 |
| D-53 | Android's status bar stays visible while browsing, drawn over the page, and is hidden only in the full player | As recommended | UX-25 |
| D-55 | The version becomes `0.9.0-beta.4` now; nothing is tagged or published by it | UPD-12 | [VERSIONING.md](../release/VERSIONING.md) |

D-11 and D-51 waited for renders. The developer compared four of them side by side (as it was; without the light; without it and a slight or a stronger blue tint) and chose the second the same day: no light, no tint.

| ID | Decision | What it changes | Record |
| --- | --- | --- | --- |
| D-11 | The neutral colours stay as they are. No blue tint, neither slight nor stronger; cards, surfaces and the sidebar must not look blue | **Against the recommendation** (a trace of blue). It replaces "neutrals are tinted slightly blue" (CO-01) in the requirement. The bound of the saturation test stays at 0.06, and a second test holds the three grounds to today's grey | UX-18 |
| D-51 | The pale light goes from Downloads, Settings, Profiles, Sources and About. It stays on the first-run and empty pages it was made for | As recommended | UX-28 |
| D-56 | The six sizes a page is reviewed at: phone 360 × 780 and 780 × 360, small tablet 960 × 600, large tablet 1280 × 800, desktop 1440 × 900, television 960 × 540 (dp) | "The six sizes" of UX-22 had not been named anywhere | UX-22, [REVIEW-SHEET.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/REVIEW-SHEET.md) |

Taken by the developer, 2026-12-15.

| ID | Decision | What it changes | Record |
| --- | --- | --- | --- |
| D-57 | Recently Added keeps each work's own date of addition (LIB-11, D-23), and its reading being slower is accepted: 22 ms became 35 ms in the median on 11,000 files, and a study of making it faster found nothing worth its change | The step of Run 1's performance gate that was slower is accepted; the order is not reverted | [RUN-1-CLOSURE.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/RUN-1-CLOSURE.md#e-performance) |

Taken by the developer, 2026-12-16 (Run 3).

| ID | Decision | What it changes | Record |
| --- | --- | --- | --- |
| D-58 | On Windows and Linux the desktop player's volume is the operating system's master volume: one volume, no separate Reflux volume. Reflux's changes set the master volume and outside changes (keys, the system's controls, the developer's own key mappings) show in Reflux. Where the master volume cannot be reached, Reflux says so and never presents its own volume as the system's. Android and televisions keep their system media volume | PLAY-17 is built as the default, not as an option. Replaces the research's "opt-in setting" recommendation | [SYSTEM-VOLUME.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/run-3/SYSTEM-VOLUME.md) |
| D-59 | The desktop player has no permanent volume slider beside the seek bar. A volume button among the player's controls opens a volume overlay of its own, separate from settings: a horizontal bar just above the speaker button, outside the controls' layout, covering none of them, for pointer and touch. A change by keyboard or controller shows a small indicator, a speaker and a short bar with no background, at the bottom right of the player (refined 2026-12-17; first built as a vertical indicator on the left). Neither is added on Android or televisions | Replaces the bar's Mute and slider (PLAY-16 AC-5 is read against the button) and the vertical slider at the right under research | PLAY-16, PLAY-17 |
| D-60 | The operating system's own volume display is suppressed only by a supported, tested means; no shell manipulation, hooks, registry changes or third-party utility. Where there is none, it stays beside Reflux's indicator | Research 2026-12-16 found no supported means on Windows | PLAY-17 |
| D-61 | Home keeps each row's heading and drops the line of explanation beneath it | HOME-12; the reason stays in the data and in what a screen reader says (AC-HOME-05-1) | HOME-12 |
| D-62 | When Home's default order changes, a profile whose stored order is exactly the old default moves to the new one; a profile that changed its order or hid a row is left untouched. The new order itself waits for the developer's approval of a render | HOME-12 | HOME-12 |
| D-63 | Hidden Gems keeps its rule of more than 30 days in the library (`HomeRules.GEM_DAYS`) | HOME-12 | HOME-12 |
| D-64 | AC-UX-29-2 stays at 50 ms. The 80 ms in the code does not change it; if 50 ms cannot be reached, the measurement comes to the developer before the criterion changes | UX-29, B-203 | UX-29 |
| D-65 | No new picture provider (TMDB) for episode stills for now; Search keeps Jellyfin, Plex and Trakt | AC-SEARCH-07-8 stays not met by this route | SEARCH-07 |
| D-66 | The integrated sidebar (UX-30) is not approved: no redesign is built until the developer has seen real renders, with the material and the tablet's behaviour | UX-30 waits | [SIDEBAR.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/run-3/SIDEBAR.md) |
| D-67 | UX-30 approved after the real renders (2026-12-16): a **solid** column attached to the window's left edge, part of the layout, in the manner of a well-integrated desktop sidebar (inspiration only; Reflux's own look, no platform imitation). No floating card or deck, no glass or frosting, no margin at the window's edge; the page and its artwork begin at the column's right edge and never run under it. Desktop (Windows, Linux): fixed, expanded and shrunk states kept, content reflows. Tablet: a fixed rail, the small tablet included; no automatic collapse. Television: a narrow rail at rest that opens over the page without moving it; remote navigation, focus restoration and safe areas kept; frame times measured before and after (B-200). Phone: unchanged. Refinements of spacing, type, sizes and transitions are allowed within this direction. Supersedes D-66 | The developer reviewed the renders (the frosted variants rejected) | UX-30, [SIDEBAR.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/run-3/SIDEBAR.md) |
| D-68 | Home's recommended default order (HOME-12), approved from the render: Continue Watching, Recently Added, Latest, Because You Watched, Hidden Gems, Highly Rated Unwatched (the row called Ready to Watch until now), New Episodes, Favorites, Favorites Not Yet Watched, Stunning in 4K HDR, Collections, Genres, TV Shows, Movies, Recently Watched (last). The hero stays above. A row still appears only when its own rules and minimum are met | Completes D-62 | HOME-12 |
| D-69 | Hidden Gems: rated **8.0** or higher (7.5 in the code until now), never played, in the library for more than 30 days (D-63 kept), with its existing minimum. The daily shuffle stays, **weighted towards higher ratings**: a higher-rated film tends to come earlier, but the order is not fixed and changes from day to day. The render showed 8.5; the developer set 8.0 and the weighted shuffle afterwards, 2026-12-16 | Approved with D-68, then refined | HOME-12 |
| D-70 | Home is customisable per profile: rows reordered, each row shown or hidden, the recommended order and the recommended visibility restorable. Kept per profile across restarts and upgrades. Hiding a row hides it only; its data and rules are untouched; a shown row with too little still does not appear. One editor for remote, controller, keyboard, pointer and touch, not one for the desktop alone | The developer's requirement, 2026-12-16 | HOME-12, HOME-03 |
| D-71 | The migration of D-62, precisely: a profile whose stored layout is exactly the previous default (order and nothing hidden) moves to the new default; any other stored layout (a changed order, any hidden row) is kept as it is. It runs once, recorded by a layout version, and is tested for the exact default, a custom order, custom visibility, a repeat run, missing and older data, a new profile, restoring the default and a restart | Approved 2026-12-16 | HOME-12 |
| D-72 | **Latest** and **New Episodes** are different rows. Latest is recent releases at the level of works: films released recently and shows with an episode released recently, **each show once** however many of its episodes qualify. New Episodes is episodes: each newly released episode its own landscape (16:9) card with the episode's own still, naming the show and the episode; several from one show are several cards; a show in Latest does not take its episodes out of New Episodes | The developer's clarification, 2026-12-16 (see B-210) | HOME-12 |
| D-73 | The sound disliked in B-203's listening check is the **open** sound (choosing a poster or a navigation item), not the confirm sound. It is replaced by one of several alternatives auditioned on the Fire TV; the developer chooses. The move and close (Back) sounds stay | The developer, 2026-12-16 | B-217, UX-29 |
| D-74 | Desktop master volume on Linux (PLAY-17) is supported across distributions and desktops, not one: GNOME, KDE Plasma, Cinnamon, Xfce and others, on X11 and Wayland; Ubuntu, Fedora, Debian, Arch, Linux Mint, CachyOS, Bazzite and less common distributions; PulseAudio, PipeWire (with or without its PulseAudio layer) and, where that is all there is, ALSA; the packaged forms Reflux ships. Not every combination is tested; the design must not depend on one desktop or one tool being present, and where none can be reached Reflux says so (D-58) | The developer, 2026-12-16 | PLAY-17 |
| D-75 | The Ubuntu and CachyOS QA VMs, whose snapshot disks are missing (found 2026-12-16), are left as they are: configurations, base disks and other files untouched, nothing deleted. Linux master volume is verified meanwhile in WSL2 Ubuntu with a real `pactl` (an adapter result, not a Linux desktop session); desktop-session verification stays owed. No disk-heavy VM work while C: is at 97 %. Recovery of the snapshot files is assessed when the current work is done; a recovery plan comes to the developer before either VM is changed | The developer, 2026-12-16 | VERIFICATION |
| D-76 | The Ubuntu and CachyOS QA VMs were deleted by the developer, deliberately (their snapshots had been removed earlier to reclaim storage). No recovery, reconfiguration or reinstallation during Run 3 or Run 4. Linux is verified meanwhile at the adapter level in WSL2, with its limits stated. **Native Linux desktop-session verification is deferred, by schedule, to Beta 4's final testing after Run 4**, when fresh Ubuntu and CachyOS QA VMs are created for the final device and platform verification. Supersedes D-75's recovery assessment | The developer, 2026-12-16 | VERIFICATION, PLAY-17 |
| D-77 | AC-HOME-10-2 covers the hero's suggestions too, its last-resort "From your library" fill included: a work the profile finished is never suggested again there. A hero with nothing unfinished left shows fewer suggestions, or none | The developer, 2026-12-17 (H3 review, R1) | HOME-10, HOME-06 |
| D-78 | AC-HOME-10-4's "more of the profile's viewing" is the number of distinct works behind a genre or other taste signal, finished or started alike: a higher count always ranks above a lower one, and recency only breaks ties. A started work still weighs less than a finished one when a work is scored | The developer, 2026-12-17 (H3 review, R3) | HOME-10 |
| D-79 | AC-HOME-10-5's rows of suggestions are Because You Watched, Highly Rated Unwatched, Hidden Gems and the genre rows. 4K HDR and the series and other category rows are not suggestions and are not held to the four-of-eight limit | The developer, 2026-12-17 (H3 review, R4) | HOME-10 |
| D-80 | The hero's well-rated suggestions follow the profile's taste first; the day's order only breaks ties between equal scores, deterministically. The same first suggestions may therefore stay from day to day | The developer, 2026-12-17 (H3 review, R5) | HOME-10, HOME-06 |
| D-81 | More Like This stays a list of similar works (series, people, genres and years). It never falls back to the profile's taste; with too few similar works it shows fewer, or none | The developer, 2026-12-17 | B-216, DETAIL |
| D-82 | **The Beta 4 completion plan is adopted** ([BETA-4-COMPLETION-PLAN.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/BETA-4-COMPLETION-PLAN.md)): four phases replace the runs, and the [criteria register](../product/CRITERIA.md) is the one operational status record; the run documents stay as history, their figures unchanged. Run 1's eleven unmet criteria and AC-HOME-01-5 and AC-HOME-06-5 are outstanding. AC-HOME-01-5's text now names B-210's rule (a show in Latest does not count towards its two rows); the behaviour is unchanged. AC-SEARCH-07-9 belongs to Batch 2.4, its device checks to Phase 3. Every earlier approved requirement of Phases 5 to 10 stays in scope; what in Phases 9 and 10 is new or ambiguous is brought to the developer, not added or dropped. Release gate C4 stands: D-76's "final testing" is Phase 3, when a clean Ubuntu QA VM is created and Linux is qualified there; not in Phase 2, and the deleted VM is not a waiver. Batches 2.1 to 2.4 are approved; 2.5 to 2.9 wait for their decisions; 2.10 adds no scope. No full regression after each task in Phase 2: targeted checks, with the consolidated run in Phase 3 | The developer, 2026-12-17 | BETA-4-COMPLETION-PLAN.md, the register, HOME-01, SEARCH-07, gate C4 |
| D-83 | **Navigation is organised by sources and libraries, not by Collections.** A profile pins whole sources, libraries or folders; each pin can be given its own mark, reordered, hidden or removed. A phone's bar keeps Home, Movies, Shows and Search, and holds a fifth place the profile chooses (a pinned place, Collections, or none); profile access stays at the top of the page, not in the bar. Tablets, desktops and televisions show every shown pin. Collections is no longer a selector above Movies and TV Shows (B-214's selector is removed, which answers B-218) and not a destination every profile passes through: it is in the navigation once the profile has collections of its own or turns it on, and otherwise reached from Home's rows and a film's page. No collection or pin is deleted or migrated; the new fields are additive and Beta 3 still reads the pins. Implemented as recorded in NAVIGATION.md, "Pinned places and the navigation's arrangement" | The developer, 2026-12-19 (Beta 4 completion brief) | SRC-01, SRC-12, LIB-08, B-214, B-218 |
| D-84 | **The website redesign (WEB-01 to WEB-12) is a Beta 4 deliverable**, not only gate D6's describing site, with an **exploded-view hero on Home** (WEBSITE-REDESIGN-PLAN.md D5) built from real captures; the plan's other recommendations D1 to D11 are adopted as recommended. Motion, reduced motion, accessibility, metadata and truthful claims are required; the site is deployed only with the developer's approval. Also required for Beta 4 from the same brief: a coherent motion system (page transitions, skeleton-to-content handoff, origin-aware menus, search expansion, a drawn checkmark, micro-interactions), empty states that teach the next step, disabled controls that say why, and acknowledgement of input within 400 ms | The developer, 2026-12-19 (Beta 4 completion brief) | WEB-01 to WEB-13, D-42, UX |
| D-85 | **Provisional: the recorded recommendations of D-24, D-25, D-27, D-28, D-29, D-30, D-33, D-35, D-36, D-37, D-39, D-52 and D-54 are adopted so that batches 2.5 to 2.9 can be built** (the Beta 4 completion brief of 2026-12-19 asks for the remaining scope to be implemented, and gives ordinary engineering decisions within approved scope to the implementation). Each is applied exactly as its "Recommendation" column reads, is reversible, and the developer may replace any of them at review; code built on one names it. **Not adopted, still the developer's:** D-26 (engine licences), D-31 (other parties' terms, read before code), D-34 (a security review first), D-38 (equipment), D-41 (Windows signing), D-37's custody of the release key (no key is made or stored; verification is built and tested with test keys only), PROF-08 | Implementation, 2026-12-19, under the brief's authority; for the developer's review | Batches 2.5 to 2.9 |
| D-86 | **Beta 4's scope is closed.** What was not built by 2026-12-20 is deferred to after Beta 4, except what a release gate needs: 50 criteria deferred, 14 kept, 5 on branches awaiting a merge ([register](../product/CRITERIA.md#totals)). Deferred is not met. Where it concerns criteria not yet built, this replaces D-84's placing of the whole website redesign in Beta 4; gate D6 stays. **SRC-08:** Reflux does not offer to open files from outside the library; the file associations go, and playing such files comes later | Developer, 2026-12-20 | The register; `fix/b4-open-with-off` |
| D-87 | **D-41 and D-37, custody:** the developer makes and holds the Windows signing key and the update key. The build is prepared for them; no key is generated, replaced or committed by anyone else. The developer made the two update keys on 2026-12-22; their public halves are built in | Developer, 2026-12-20 | Signing, UPD-01, UPD-03 |
| D-88 | **Gate B6 stays as written:** a full week of use of the packaged build, not shortened for a date | Developer, 2026-12-20 | Stage 3 |
| D-89 | **B-209's standard on a device is the visible one:** as a chosen card's page arrives, no focus ring is drawn on the navigation and the side navigation stays closed. The check also shows that focus is then in the page, and that directions, Back and the navigation itself still work | Developer, 2026-12-20 | B-209, UX-21 |
| D-90 | **Gate C4 stays, with one new Ubuntu QA VM.** The deletion of the earlier Ubuntu and CachyOS VMs (D-76) was intended; they are not recovered | Developer, 2026-12-20 | C4, AC-PLAY-17-2 |
| D-91 | **Two tracks.** The Android closed test of Beta 4 is its own track with its own entry gate ([CLOSED-TEST-ENTRY.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/CLOSED-TEST-ENTRY.md)), aimed at 24 December with 28 December as the fallback; it does not wait for Windows, Linux, the installer, updates or the website. Everything else stays required where it was, for `1.0.0-rc.1` or 1.0, and goes on beside the test. Gate B6's full week of use is part of the 1.0 track, unshortened, and is not assumed to be covered by Play's fourteen days. No known critical defect is accepted to keep a date | Developer, 2026-12-20 | Stage 3; the schedule |
| D-92 | **The closed test's build has no FFmpeg sound decoders.** The patent review cannot finish in time. The implementation stays in the repository, built only with `-Preflux.softwareAudio=true`; a release build with it does not exist. Temporary, not a removal from 1.0: distribution waits for the four reviews of [2026-12-20](DECISIONS.md) | Developer, 2026-12-20 | B-230, B-236 |
| D-93 | **An Android-only candidate in the Release workflow.** The closed test's packages are built and signed without the desktop's, so they do not wait for the update keys (D-87), which Android does not read. The upload key and every check stay; desktop builds go on refusing placeholder keys; the other modes are unchanged ([RELEASE.md](../release/RELEASE.md#an-android-only-candidate)) | Developer, 2026-12-20 | D-91, the closed test |
| D-94 | **Gate B6's week belongs to 1.0, not to Beta 4.** D-88 kept the week as written; D-91, made later the same day, put it in the 1.0 track. The developer confirmed that reading: the full week of the packaged build stays required, unshortened, for `1.0.0`, and Beta 4 does not wait for it | Developer, 2026-12-22 | B6, D-88, D-91 |
| D-95 | **Fire TV is qualified for Beta 4 without the physical stick.** It is not available before the release. An ordinary Android emulator does not stand for Fire TV. The five failures stay open until each has its cause, and no document says that a physical Fire TV was tested for Beta 4; the stick is tested before 1.0 | Developer, 2026-12-22 | C2 |
| D-96 | **Fire TV's qualification is recorded as PASS, FAIL or NOT TESTED**, and a defect of Reflux's in ordinary technical terms. A failure is never recorded as a pass | Developer, 2026-12-23 | C2, D-95 |
| D-97 | **Beta 4 goes to Google Play's closed test with B-251 open.** Playback that stopped by itself on the Fire TV is neither explained nor fixed; it did not come back with the candidate's commit. The developer accepts the risk for the closed test, and it is investigated in Beta 5 on a physical Fire TV Stick with a television, its sound output included. Fire TV with the signed candidate stays NOT TESTED, and nothing says otherwise | Developer, 2026-12-23 | B1, C2, B-251 |
| D-98 | **B-283, B-284 and B-285 go to Beta 5.** None loses data or stops a film that can be played. A fix would need a new signed build, and every check of the present one again | Developer's direction of 2026-12-23: fix only what is small and safe, defer the rest by name | B-283 to B-285 |
| D-99 | **B-287 is fixed in Beta 4, not Beta 5,** in a second Android package of `0.9.0-beta.4`, `versionCode` 90036 (`reflux.android.versionCodeStep=2`), because the store's What's new promises downloads in the background. The tag `v0.9.0-beta.4` stays on `36d845f6` (90035). What the tag and the desktop packages of the version are to be when it is published publicly is decided then | Developer, 2026-12-24 | B-287, [VERSIONING.md](../release/VERSIONING.md#android-versioncode) |
| D-100 | **Public release is on hold:** no GitHub release, no Windows or Linux packages, no website update, nothing on Amazon, no Google Play production. Beta 3's site and downloads stay. The Beta 4 packages and checksums are kept locally. Google Play stays closed testing only, and testers' feedback is collected. Fire TV stays unqualified until the signed build is tested on the device; where D-95 allows it without that, this comes first | Developer, 2026-12-24 | D-91, D-97 |
| D-101 | **Beta 4 may be published once its gates hold; this replaces D-100's hold.** The developer approved the push, the advance of `beta-4`, the signed 90036 and its upload to Google Play's closed test, and, when verified, the Windows and Linux packages, the GitHub release and the website. Google Play production, a new Amazon key and any agreement stay excluded. For Windows, the clean virtual machine's result stands for gate C3. Accepted as known gaps (B5, C6): no publisher certificate, Linux in virtual machines and containers only, the first start after a restart, and B-251, B-283, B-284 and B-285 for Beta 5. **The Flatpak is not approved yet:** where its decoders come from is examined first | Developer, 2026-12-24 | D-100, C3, B5, C6 |
| D-102 | **The Flatpak is published with Beta 4 as built.** FFmpeg and the H.264 and HEVC decoders come from the Freedesktop runtime's `codecs-extra` extension, which Flatpak installs by itself; a second copy in the bundle is not wanted. Known and accepted: without the extension those formats show no picture, and Reflux does not say how to get it back (a possible improvement later). The review of licences and patents has its limits and is not a legal opinion ([LINUX-PACKAGES.md](../release/LINUX-PACKAGES.md#what-the-bundle-contains)) | Developer, 2026-12-24 | D-101 |
| D-103 | **B-288 and B-289 are accepted for Beta 4 and fixed in Beta 5.** Neither loses data, interrupts playback or blocks normal use; another build and another round of store reviews would add risk without enough benefit. Fire TV is accepted for this release (gate C2), with what was not tested said. **B-251 stays open:** its absence from one test does not establish a fix. Beta 4's scope stays frozen | Developer, 2026-12-24 | C2, D-95, D-97 |
| D-104 | **B-290 is fixed in Beta 4,** in a third Android package of `0.9.0-beta.4`, `versionCode` 90037 (`reflux.android.versionCodeStep=3`), for Google Play's closed test only. It is the one exception to the frozen scope: testers on Android 17 lose their home servers with the update from Beta 3. The app changes in nothing else. The Windows and Linux files, the GitHub release and the tag stay as published, and the Fire TV keeps 90036, which B-290 does not affect. The release workflow therefore builds such a package after the version's desktop files are public | Developer, 2026-12-24 | B-290, D-99, D-103 |

### Pending decisions

Each has a recommendation so that the question can be answered quickly. "Needed by" is the phase of [Stage 2](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-2/IMPLEMENTATION-PHASES.md) that cannot finish without it.

| ID | Question | Recommendation and reason | Needed by |
| --- | --- | --- | --- |
| D-24 | Do smart collections keep text or a stored view? | A stored view, still reading the old text form | 3 |
| D-25 | Downloads: does the poster grid stand beside the queue lists, and what marks a failure? | Yes: lists for what moves, a grid for what is kept. A neutral mark with a name; DESIGN.md asks for red and the code shows grey ([S1-06](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/ISSUE-AND-FINDING-REGISTER.md#found-in-this-stage)), so one of the two has to change | 4 |
| D-26 | Three limits of the engines: another Windows libmpv with the disc libraries (GPL parts; the decision of 2026-11-19 keeps the LGPL build); Linux HDR; FFmpeg decoders on Android (rejected 2026-11-01) | Allow the build for discs only if its size, licence record and start-up time are acceptable. State Linux as SDR. Leave Android as decided | 6 |
| D-27 | Background audio: the default, and what may continue? | Off by default, phones and tablets only, for what the viewer was playing when they left | 6 |
| D-28 | Desktop monitoring: short scheduled runs, or a process in the tray? | Scheduled runs, created on opt-in and removed on opt-out. A tray only if a run proves too heavy | 5 |
| D-29 | Who is notified, and what about profiles with a PIN? | Profiles that turned it on. For a profile with a PIN nothing outside Reflux; the history inside has it | 5 |
| D-30 | How often are sources checked, and may WorkManager be added (Apache 2.0)? | Hourly on Android, every 30 minutes on the desktop, unmetered networks; WorkManager yes | 5 |
| D-31 | Emby and Plex Home depend on outside terms: Emby's for other clients, and endpoints Plex does not document | Read Emby's terms and test against a real server before any code. Accept Plex's endpoints only with a clean failure if they change | 7 |
| D-33 | Flatpak: another host, or wait? | Wait. Flathub's submission policy led to the decision in RC 1 Part 8; four Linux formats exist | 7 |
| D-34 | A passphrase store for Linux desktops without a keyring | Fix B-174 first. Build the store only after a written security review, with Argon2id and the passphrase typed at each start | 7 |
| D-35 | Households: how guests reach server sources; whether an age ceiling is built; who manages a shared device and how a lost PIN is recovered | Guests see folders and shares, and servers only through an account chosen for guests. An age ceiling only if enough works carry a usable rating. A manager role that is off by default | 4 |
| D-36 | When does Android's target become 37? | With the store's requirement and not before SRC-10 is done | 7 |
| D-37 | Updates: ask once or only in Settings; hand over to the installer in 1.0 or only link; who keeps the signing key; where urgency is recorded; Google's update library; how many backups | Settings plus one quiet line; link first, then the hand-over in the same release if it passes; a key kept offline with a second one built in; a separate advisory file; no; two backups | 8 |
| D-38 | Equipment: an audio receiver, an HDR display for Windows, an 8BitDo, a DualSense, a Google TV device with its remote | Borrow or buy before phase 6 and phase 10. Criteria 7 and 12 already require a PlayStation controller and a physical Google TV device | 6, 10 |
| D-39 | Targets for start and resize, and changes of the runtime | Cold start: median 5 s, 90th percentile 7 s. Resize: 95 % of frames within 16.7 ms. Set them after PERF-01 has measured. No new runtime before that | 7 |
| D-41 | G-WIN: sign, use the Microsoft Store, or stay unsigned? | Open since RC 1. Decide before phase 8, because it decides how an update looks on Windows | 8 |
| D-42 | The website's eleven questions (accent, navigation, About, topic pages, place of the exploded view, light theme, films, cropped stills, clips, licence page, `/testing`) | As the plan's [section 13](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/WEBSITE-REDESIGN-PLAN.md#13-pending-decisions-for-the-developer) recommends | 9 |
| D-52 | Discovery beyond the library: is it built, and from which catalogue? | Build the four states and the section, off by default. Read Trakt's terms first; TMDB only if its non-commercial condition fits. If neither does, it leaves Beta 4 | 7 |
| D-54 | What do automatic downloads do without a choice by the viewer: how many episodes, what limit, what about finished copies? | Off; three episodes when turned on for a show; a limit of a tenth of the free space; finished copies are kept | 4 |

#### Where the research's own questions went

| Document | Its questions | Here |
| --- | --- | --- |
| [LIBRARY-AND-DOWNLOADS-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/LIBRARY-AND-DOWNLOADS-RESEARCH.md), section 12 | 1, 2, 3, 8; 4; 5; 6, 7 | D-22; D-23; D-24; D-25 |
| [PLATFORM-CAPABILITY-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/PLATFORM-CAPABILITY-RESEARCH.md), section 15 | 1, 3; 2; 4 | D-26; D-27; D-38 |
| [BACKGROUND-MONITORING-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/BACKGROUND-MONITORING-RESEARCH.md) | D1, D6; D2, D5; D3; D4 | D-30; D-29; answered by D-06 (Android continues downloads); D-28 |
| [UPDATE-ARCHITECTURE-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/UPDATE-ARCHITECTURE-RESEARCH.md) | U1 to U4, U7, U8; U5; U6 | D-37; D-41; winget is not in 1.0's scope |
| [APPLICATION-UX-AUDIT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/APPLICATION-UX-AUDIT.md), section 10 | Items 4, 7, 8, 9; the failure mark; the heart on cards | D-40; D-25; answered by the requirement for consistent feedback in grids (UX-03) |
| [WEBSITE-REDESIGN-PLAN.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/WEBSITE-REDESIGN-PLAN.md), section 13 | D1 to D11 | D-42 |
| [DETAILS-PHONE-AND-MOTION-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/DETAILS-PHONE-AND-MOTION-RESEARCH.md), section 8 | The background's light | D-51 |
| [HOME-AND-SEARCH-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/HOME-AND-SEARCH-RESEARCH.md) | Outside catalogues; status bar | D-52; D-53 |
| [SMART-FEATURES-AUDIT.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-1/SMART-FEATURES-AUDIT.md) | Defaults of automatic downloads | D-54 |

### Technical recommendations

The approach Stage 2 starts from. Each can be replaced by a better one that meets the same criteria.

| ID | Recommendation | Why | Not chosen |
| --- | --- | --- | --- |
| T-01 | One view model (sort, filters) for Movies, Shows, pinned pages and smart collections, kept in `profile_setting` | Four features, one behaviour and one test | A model for each page |
| T-02 | Membership as a join table in migration 8; the unified reads do not use it | Keeps the reads every page needs as fast as now | A list in one column, which cannot be indexed |
| T-03 | A backup before the first migration (UPD-09) and a Beta 3 library as a fixture (QA-01) | An older build refuses a newer library, so a copy is the only way back | Migrations that can be reversed: costly and rarely tested |
| T-04 | One monitoring engine: compare before and after, write events to an outbox, deliver from there | Exactly one message, also after a crash; the same code everywhere | Server push: needs a backend or Plex Pass |
| T-05 | One writer to the library at a time; a background run gives way to the application | SQLite with two writers is the main risk of monitoring | A permanent service |
| T-06 | System media controls by direct native calls, as the idle inhibitor already does | No new dependency | A global keyboard hook, which would see every key |
| T-07 | A small DLNA client of Reflux's own with a hardened XML reader | Browsing needs little of UPnP; the known library is heavy and little maintained | A general UPnP library |
| T-08 | A signed static release file on the website, the key offline | Protects also if the site or an account is taken over; no backend | GitHub's API: limited requests and no signature of ours |
| T-09 | `IconSwap` instead of free shape morphing; all timings in `Motion` | The shapes library morphs polygons only | One animation for each icon |
| T-10 | The exploded view from layers rendered by the application's own components, moved by scroll-driven CSS | Real components under the strict content policy | Compose for the web (weight, and it needs a looser policy); video |
| T-11 | Measure before optimising start and resize | The recorded 5 s and the reported 7 to 10 s do not agree | A splash screen first |
| T-12 | Keep the last model of each main page for the open profile and read behind it, inside the present `libraryState` | Removes the blank return to Home, Films, Shows and source pages with one change | A second cache beside the library; keeping every page alive |
| T-13 | Ask sources side by side with a limit for each, write one at a time; probing and metadata apart | One slow server no longer holds up the others | Shorter time limits alone |
| T-14 | The source's date of addition in a column of its own, in the migration of LIB-01 | Corrects Recently Added also for existing libraries, with one migration | Using the version's time of change, which a later edit moves |
| T-15 | Suggestions in Search from one read that is kept until the library changes | Eight searches of the whole library become one | A faster search alone |
| T-16 | Extend the present page movement and the poster's travel | It already knows beside, deeper and back | A general shared-element framework, left out before for its cost on televisions |
| T-17 | Next episodes by a rule on top of the present planner | Version choice, space and resuming exist and are tested | A guess from taste |

### Rejected alternatives

| Alternative | Why |
| --- | --- |
| A Reflux server for notifications or updates | Contradicts local first and the privacy promise |
| Exact alarms or a permanent service on Android | Against the system's rules for this purpose and costly to the battery |
| Silent updates on Windows | Removes the moment at which a person sees what is being run |
| Google Play's in-application update library | Proprietary terms in a GPL application; the store updates Reflux anyway |
| Storing Linux tokens in a file with the key beside it | Plaintext with extra steps (D-05) |
| Getting round disc protection | Not legal in many places and not Reflux's purpose |
| Treating parental controls as a security boundary | The data and the platforms cannot hold that promise |

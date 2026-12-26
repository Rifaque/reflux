# Reflux

> A universal, local-first media player built around your media, not your media server.

Free and open-source software under the GNU GPL, version 3 or later ([License](#license)).

Reflux is a media player on steroids: a cross-platform media experience that automatically understands, organizes, and plays media from local storage and remote sources without making the underlying filesystem conform to the application.

## Product principles

- **Player first.** Playback quality is the center of the product.
- **Local first.** A user's files, library state, metadata cache, and core experience should remain useful without an account or a live server.
- **Source agnostic.** Local files, Jellyfin, Plex, network shares, and future sources are adapters into one universal media model.
- **Automatic by default.** Reflux should identify media, fetch artwork and metadata, and build a useful library with minimal setup.
- **Excellent out of the box.** Defaults must be genuinely good. Customization deepens the product; it must not be required to make the default experience good.
- **Virtual organization.** Reflux organizes media without renaming, moving, or modifying the user's files.
- **Simple by default, deep when needed.** Everyday playback should be clean. Advanced controls should be available without overwhelming the default UI.
- **Input adaptive.** Touch, mouse, keyboard, controllers, and TV remotes are first-class input methods.
- **No mandatory account.** Core local functionality must not depend on Reflux cloud services or login.
- **Platform native, product consistent.** Phone, tablet, TV, desktop, and future platforms should adapt to their ergonomics while sharing the same product model.

## Core experience

Point Reflux at a media folder.

Reflux should be able to:

1. scan and watch the folder,
2. recognize movies and TV shows from ordinary filenames,
3. retrieve and cache artwork and metadata,
4. build a virtual library,
5. remember watch and resume state for the work itself, so that it continues from any copy on any source,
6. select the best available version,
7. play the media with a serious playback stack,
8. keep the library useful when a source temporarily disappears.

## Architecture direction

The product is organized around a **Media Core** rather than any single server.

```text
                    Reflux
                       |
                   Media Core
                       |
        +--------------+--------------+
        |              |              |
      Local     Jellyfin / Plex   Network Sources
        |                              |
      Files                    SMB / WebDAV / ...
```

UI and playback features should consume normalized media entities and source capabilities rather than being tightly coupled to one backend.

## Project status

Pre-release, in a beta since 17 November 2026: published betas go to Google Play closed testing, Amazon Live App Testing, and public GitHub pre-releases for Windows and Linux. The current build and what is being worked on are in [docs/ROADMAP.md, "Where Reflux is"](docs/ROADMAP.md#where-reflux-is), the one statement of status. The engine (Media Core, sources, identification, metadata, watch state, Best Version, playback, Smart Offline) is implemented and heavily tested, and one experience layer runs on desktop (Windows, Linux), Android phones and tablets, Android TV / Google TV, and Fire TV: point it at a folder or connect a Jellyfin or Plex server or a network share, browse, search, play, and resume on any copy, with a profile of their own for each person who watches. Release builds have been verified on a physical Nothing Phone 2a, Xiaomi Pad 7, and Fire TV Stick 4K Plus, on Windows, and on Linux in a desktop VM (Ubuntu 26.04) and in containers (docs/verification/VERIFICATION.md). V1 targets Android phones and tablets, Android TV / Google TV, Fire TV (Fire OS), Windows, and Linux, through a public beta first. The Android application ID is `dev.rsxdevelops.reflux`. The product plan is [docs/ROADMAP.md](docs/ROADMAP.md) and the beta in progress [docs/release/BETA.md](docs/release/BETA.md); the current version and how versions work are in [docs/release/VERSIONING.md](docs/release/VERSIONING.md); the brand is in [design/brand](design/brand/README.md); the website is [docs/release/WEBSITE.md](docs/release/WEBSITE.md).

## Documentation

The [documentation index](docs/README.md) says which document is authoritative for what. [ROADMAP.md](docs/ROADMAP.md) is the one statement of product status. Agents start with [AGENTS.md](AGENTS.md) (and Claude Code with [CLAUDE.md](CLAUDE.md)).

### Start here

1. [README.md](README.md) (this file): what Reflux is, how to build it.
2. [product/PRODUCT.md](docs/product/PRODUCT.md): the product promise, pillars and non-goals.
3. [ROADMAP.md](docs/ROADMAP.md): where Reflux is, the current release, and the way to 1.0.
4. [release/BETA.md](docs/release/BETA.md): the beta in progress, its gate, and its known issues.
5. [engineering/ARCHITECTURE.md](docs/engineering/ARCHITECTURE.md): the layers and their boundaries.

## Development

Reflux is written in Kotlin (Multiplatform). Gradle is provided by the wrapper, and the wrapper downloads JDK 21 if the machine has none.

```sh
./gradlew check        # build and run all tests
./gradlew :core:jvmTest
```

See [docs/engineering/ARCHITECTURE.md](docs/engineering/ARCHITECTURE.md#implementation) for the module layout.

### Desktop app

```sh
./gradlew :desktop:app:run
```

Choose a media folder on first run, or connect a Jellyfin or Plex server or a network share from the same screen; everything else is automatic. Mouse, keyboard, and game controllers (Xbox, PlayStation, Switch Pro, and generic pads) all work without setup; picking up a controller reshapes the interface for it. Playback needs libmpv (below); without it the library is still fully browsable. Titles, artwork, and details come from Trakt when a Trakt Client ID is given (`REFLUX_TRAKT_CLIENT_ID`, or `-Preflux.trakt.clientId=<id>` when building); without one Reflux shows what it identified from file names and what your servers say. Library state lives in the platform data directory (override with `REFLUX_HOME`), never in your media folders; problems are written to `reflux.log` there.

### Developer CLI

`tools/cli` runs the same engine from a terminal, for diagnosing identification, metadata, and playback on real libraries: it scans folders (read-only), probes files with libmpv when installed, fetches metadata when `REFLUX_TRAKT_CLIENT_ID` is set, and plays in an mpv window.

```sh
./gradlew :tools:cli:installDist
tools/cli/build/install/reflux/bin/reflux add ~/Videos
tools/cli/build/install/reflux/bin/reflux search "4k movies I haven't watched"
tools/cli/build/install/reflux/bin/reflux play breaking bad
tools/cli/build/install/reflux/bin/reflux doctor
```

Playback and probing need libmpv (`libmpv2` on Debian/Ubuntu, `mpv-libs` on Fedora, `libmpv-2.dll` on Windows). When running from Gradle, a library placed in `.reflux/native/` (ignored by Git) is found without installing it system-wide. Nothing compiles against it: without libmpv everything builds, the tests that need an engine skip themselves, and the application browses but does not play. Shipping it is a release question, covered in [docs/release/RELEASE.md](docs/release/RELEASE.md). To see playback from the engine's side, set `REFLUX_MPV_LOG` to a file (or a folder, for a file per engine) and the engine's verbose log is written there, with credentials removed.

## License

Reflux is free and open-source software: Copyright © 2026 RSX Develops, licensed under the **GNU General Public License, version 3 or later** (`GPL-3.0-or-later`). The license is [LICENSE](LICENSE), unmodified; Reflux's notice, with its additional terms under section 7 (no right to the Reflux name or logo; modified versions marked as changed), is [NOTICE](NOTICE). You may use, study, change, and share Reflux under those terms. Reflux costs nothing, and no payment or donation unlocks anything.

The third-party software Reflux is built with keeps its own licenses, listed with their texts in [legal/](legal) and on Reflux's About page; the services it works with (Trakt, Jellyfin, Plex) and their names are their owners'.

## Contributing, problems, and security

- Contributing: [CONTRIBUTING.md](CONTRIBUTING.md).
- Problems and feedback: [an issue](https://github.com/Rifaque/reflux/issues), or support@rsxdevelops.dev ([support](https://reflux.rsxdevelops.dev/support)).
- Security problems: privately, as [SECURITY.md](SECURITY.md) explains, never in a public issue.

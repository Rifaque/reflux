# Reflux Website

reflux.rsxdevelops.dev: Reflux's public home ([BETA-1.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-1.md) for where it began, ROADMAP.md for when each is due). This document is how it is built, checked, and deployed. The Beta 3 redesign (Phase 4, 2026-12-02) replaced M7's presentation; the foundation's routing, prerendering, release data, and security model are kept. A further redesign for RC 1 ([Part 5, Phase 2](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-5-linux-risks-website-release-readiness); audit, direction and results in `docs/verification/rc-1-part-5-website/`) rescaled the type and spacing and made the channel wording follow the release data (below); it is on `rc-1`, awaiting the developer's review, and is deployed only with the release.

## Architecture

- **React 19 + Vite, prerendered, static.** `npm run build` runs `scripts/release-data.mjs`, `scripts/make-home.mjs` (below), the client build, a server-side build of `src/entry-server.jsx`, and `scripts/prerender.mjs`, which writes every page in `src/routes.js` as its own HTML file (`index.html`, `download.html`, `docs/playback.html`, …) with its title, description, canonical address, and sharing card, plus `404.html`, `sitemap.xml`, and `robots.txt`. Every page is readable without JavaScript; the script then takes the page over for client-side navigation. Home is the exception: it loads only its own small script (below), and its links are ordinary page loads. No server code, backend, forms, or database.
- **Routes** (`src/routes.js`, the one list the app, the prerenderer, and the checks read): Home, Features, Roadmap (below), Patch notes (`/patch-notes` and a page per release; `/releases` redirects there), Platforms and compatibility, Sources, Download, Testing (the Beta page: joining per platform, the report template, known issues, the timeline to 1.0; `/beta` redirects to it; the season's dates and the 1.0 window are typed once, in `src/beta.js`), Documentation (a portal of its own, below), Support, Privacy, License (`/terms` redirects to it), Third-party notices (with the artwork credits), Film credits (`/credits`), Security, and a not-found page.
- **Shared pieces**, each said once: `src/components.jsx` (bar, footer, page head, row, table), `src/show/` (screens and how they are shown, below), `src/downloads.jsx` (every platform, its state, and where it comes from: Download and Platforms), `src/inputs.jsx` (what each action is on each input), `src/sources.js` (the source kinds).
- **Type** is Manrope, self-hosted from `@fontsource-variable/manrope`. It is declared once, in `styles.css`, as `--font` (and `--mono` for code); every page preloads the Latin file (`index.html`). It is `font-display: swap` over a fallback fitted to Manrope's widths and heights, so every visit ends in Manrope and nothing moves when it arrives (DECISIONS.md, 2026-12-22). The brand (design/brand) is drawn inline from the master geometry.
- **RSX Develops** is credited in the footer and on License with its own wordmark (`public/brand/`); Trakt on the third-party page with its notice (no logo).
- **Hosting: Vercel** (DECISIONS.md, 2026-11-08), team "rifaque's projects", project `reflux`.

## Home

Home is the sky showcase. Its sources are `website/pilot/` (`sky.html`, `sky.css`, `sky.js`, the pictures and `media/manifest.json`); what is served is derived from them:

- `scripts/make-home.mjs` (part of `dev` and `build`) takes the page's content from `pilot/sky.html` into `src/generated/home.html`, points its links at the site's routes, and copies only the pictures it names into `public/home/` (both ignored by Git).
- `src/home.css` is the pilot's stylesheet with every rule scoped to `.sky-home`, and `public/sky.js` is its motion, started and stopped by `src/pages/Home.jsx` on client-side visits. A change of look or motion is made in these two; a change of words or markup in the pilot's page.
- The films are credited on `/credits`, which `src/pages/Credits.jsx` builds from `pilot/media/manifest.json`, the source of truth for authors, licences and sources. A film the manifest lists as not used is nowhere on the site.

## Patch notes

One file per release in `website/src/patch-notes/` (fields in its README). `scripts/patch-notes.mjs` checks them in the data step and writes `src/generated/patch-notes.json`, newest first by version; the index, each release's page, its title and description, the sitemap and Home's announcement come from it. A release is **current**, **earlier** or **not released yet** by `release/published/` alone: until its record exists a page says it is not released and offers no download of it, and a fix listed with that version as `fixedIn` reads "Fixed in the next beta". `check-dist` holds the pages to the records, and fails a published release's notes that name a Linux package the record does not have. `PATCH_NOTES_DIR` is for tests and rehearsals only.

## Design system

`src/styles.css`, and nowhere else. It is the application's own look (product/DESIGN.md), not a style beside it.

| Part | Rule |
| --- | --- |
| Colour | One dark, sky-derived hue: surfaces `#0b0f26`, `#121838`, `#1b2350`, text `#f1f4ff`, `#c5cef0`, `#9ca8d6`, and white. No accent and no status colour; status is said in words. The other colour is the films' own, in Home's sky, the page heads and the captures, which are never recoloured |
| Light | The head of each page stands on the sky from Home under a dark gradient; documentation pages have none |
| Type | One face. Headings weight 650 to 700, tracking −0.045 to −0.01em, sentence case, from a compact scale: `--h1` (2.6 to 4.5 rem; Home's own sizes are in `src/home.css`), `--h2` (1.6 to 2.125 rem), `--h3`, `--lead`, 1 rem body, 0.9 rem smallest. Line lengths: lead 36 to 40 rem, prose 42 rem. A kicker is a plain line above a title, as in the application, never tracked capitals |
| Grid | One column of `--page` (84 rem, 104 rem on very large displays) with a gutter of 20, 40, or 56 px. Pages are rows: heading in 5, what it says in 8, a hairline above (`Row`). Pictures may leave the column (the player fills the window, Quick View runs off the left edge); text never does |
| Surfaces | Structure is a hairline and space. A surface is for what is shown or chosen: a stage under screens, a release, a download, a command, the reel |
| Glass | The bar that floats over the page, and only it |
| Shape | 8, 12, 16, 24 px, otherwise a pill, as in the application |
| Buttons | One filled (white, as Play is) per group; the rest a muted fill. 46 px; 56 px with 19 px text when it leads; a small one in the bar. Pressed: scale 0.97 |
| Navigation | `src/nav.js` is the one list (bar, More, sheet, footer; `site.test.mjs` fails when a route is in none of them). From 62 rem: Features, Platforms, Sources, What’s New, Roadmap, a **More** disclosure (Docs, then Beta, Release candidate or Testing by the newest build’s channel, then Support) and one "Get Reflux". Under 62 rem a full-width sheet of the same links with "Get Reflux" at its foot. The page has `aria-current="page"`, its section `aria-current="true"`. Both disclosures are native `<details>`: they open without script; script adds Escape (focus returns to the control), a click outside, and closing on a page change. Targets are 44 px |
| Screenshots | See "Showing the application" |
| Focus, hover | A 2 px white outline, 3 px away, on everything. Hover only where there is a pointer, and never the only sign of anything |
| Breakpoints | 40 rem (phone), 48, 62 (the bar's links, two-column rows), 72 (the screen picker's rail), 120 rem. Tables become lists of their rows under 56 rem (`Matrix`, with table roles kept) |
| Tables and text | 24 px targets, 12 px text at least (`check-layout`); body text holds 4.5:1 |

**Motion** (`src/motion.jsx`, `src/story.jsx`, `public/sky.js` on Home, the end of `src/styles.css`; browser features only). Motion answers or explains: a part of the page arrives once (a 18 px rise from scale 0.985), a chosen screen arrives as a page does, buttons and links answer a press, pages cross over with React Router's `viewTransition`, and Home's scenes follow the scroll. Compositor properties only (`transform`, `translate`, `opacity`). Nothing moves on its own. The script sets `html.motion`; without it, or with `prefers-reduced-motion`, every element is in its finished state. Navigation uses React Router's `viewTransition`.

**A build note:** write `backdrop-filter` and `mask-image` without a `-webkit-` twin. The minifier adds the prefixed form and drops the plain one when it finds both, which is how the M7 bar had lost its glass.

## Showing the application

`src/show/` and `src/show/show.css` (2026-12-22). Every picture of Reflux on a page is a `<Shot name>` from `src/screens.json`, the inventory: what each shows, on what form, its films, its version and commit, and how that form was taken. A film on one must be in `pilot/media/manifest.json`; `site.test.mjs` holds both, and fails on a retired picture or film anywhere in `src/` or `public/`.

- **Frames.** A window has a hairline and small corners; a phone and a tablet have a plain dark edge; nothing is drawn around a television. Screens stand on a `.stage` (one, a wide one beside a phone, or two overlapping), keep their proportions, and are never recoloured. A page that is one narrow column in a wide window is cropped to the column.
- **Making them.** `python website/scripts/make-screens.py <captures>` crops, scales and writes AVIF at several widths and one WebP into `public/screens/`, and the inventory. Every one is drawn by `WebsiteScreensTest` (`-Preflux.showcase=<folder>`, with the films' posters and backdrops from `pilot/media/art` in its `art/`): the application's own interface at a desktop's, a tablet's, a phone's and a television's size. Linux and Windows share the desktop's. The build ships only the ones a page names.
- **`Choice`** is every set of tabs: arrows, Home and End, an address per tab where it is `linked`, and every panel in the HTML, so that without script nothing is hidden.
- **`SourceMap`** on Sources is a drawing of how a library behaves when a place is away, and says so. A control on the page is said to be the page's; a control in a screen is the application's.
- **Gating.** `ScreensNote` says the screens are Beta 5's and not released until `release/published/0.9.0-beta.5.json` exists; what a release changes on a page follows `src/released.js` in the same way.
- **Missing:** a capture from a physical device, and one of a show with episodes: the approved films are all films.
- `archive/` keeps the pictures of Beta 2 and Beta 3, with the films no longer used. It is not served.

## The audit behind it (2026-12-02)

What the M7 site was, and what was done about it:

| Found | Done |
| --- | --- |
| Every section was the same: tracked capitals, a heading, a paragraph, then boxes (5 source cards, 4 steps, 4 roadmap cards, download cards). It could have been any product's site | Cards removed everywhere; each section has its own form (an index, a picker, a full-window picture, a table, three large lines) |
| The product was small: framed pictures in a column, mostly black | The home page opens on two captures of one film on two devices; the player fills the window; light from the films |
| Nothing showed that it is the same Reflux on five platforms; Fire TV and the tablet's grid were never seen | The screen picker, with a capture per platform (a physical Fire TV Stick among them) |
| Input, a real strength, was one sentence | One table of what each action is on a remote, a controller, a keyboard and mouse, and touch (from INPUT_MODEL.md) |
| Nothing said what does and does not follow you between devices | Its own section, with the limits: through Jellyfin and Plex only, nothing for folders, no Reflux account |
| The first questions (does it come with films, is it free, why does Windows warn) were in the documentation only | Answered on the home page |
| Green and amber status colours, though the identity has none | Words |
| The bar's glass was lost in the build | Restored (above) |
| Stale: the Linux guide told Beta 2 users to work round a locale fault Beta 2 fixed; Android TV's guide described Beta 1's profile question; known issues were Beta 1's | Corrected from CHANGELOG.md and BETA-NOTES.md |
| Releases showed "Unreleased" work as it was written | Shown only once it can be downloaded ("Release gating", below) |

**Release channel:** what a version is called (beta, release candidate, release) comes from `channelOf` in `src/availability.js`, from the record's version, in the bar's status line, the footer, Download, Platforms and Releases; nothing says a release candidate is out until `release/published/1.0.0-rc.1.json` exists (`rc1Out` in `src/released.js`).


## Roadmap and its easter egg

`/roadmap` is `src/roadmap.json`, the site's reading of docs/roadmap/AFTER-1.0.md (and of docs/ROADMAP.md for 1.0), changed with it; `npm test` compares the versions, identities and ideas with AFTER-1.0.md where the tree has it (`ROADMAP_DOC` names a copy). It shows a disclaimer, jump links, what the status labels mean, a section for each of 1.0 to 1.5 and 2.0 with its features as `<details>`, the ideas with no release (music, the Mini Media Server) and what is not a focus. No dates and no progress bars. Releases already made are in the patch notes. A line about what a beta adds is said as "not released yet" until that beta's record exists (`today` in `src/roadmap.js`). The easter egg is the Reflux mark at the end of the page (shown only once the script runs): it opens **the reel**, the releases ahead as chapters of a Reflux player, a native modal dialog; arrows step between them, the play button plays through, Escape closes and focus returns to the mark. `node scripts/check-roadmap.mjs` checks the page and the reel (CI).

## The earlier exploded view (kept, not on the site)

`src/story.jsx` and its styles, `src/story.css`, which no page imports since Home became the sky showcase. They and their assets are kept. In it, Home is shown whole, then taken apart into navigation, artwork, title, metadata, actions, the row's heading and three media cards, each explained in a step, then put back together.

- **Layers come from the application's own render.** `python -I website/scripts/make-layers.py` cuts rectangles out of one real capture (`archive/showcase/home-tablet.webp`, Home on a tablet, the Coffee Run fixture) into `archive/showcase/layers/*.webp` and writes `src/layers.json` (the capture's name, each layer's box and size) and `src/layers.css` (each layer's position as a percentage of the capture). Nothing is drawn or edited; layers in place are the capture, and the full capture lies beneath as the silhouette. To renew the pictures, renew `home-tablet.webp` (`make-showcase.py`), then run the command. It prints the total (113 KB; budget 900 KB, each layer at most 90 KB, held by `site.test.mjs`).
- **Scroll-driven, no script.** Where the browser supports `animation-timeline` and the window is at least 62 rem wide and 38 rem high, with motion allowed: a tall track (`.story-track`, a named `view-timeline`) holds a sticky stage; layers, ghost, tilt, labels, highlight rings and the step texts are CSS animations on that timeline. Script adds only a pointer parallax (custom properties `--px`, `--py`, on a fine pointer, motion allowed).
- **Everywhere else** (narrower windows, no scroll timelines, reduced motion, no script, print): the assembled capture, then the six steps in writing, each with its part of the capture (`step-*.webp`). On a phone the phone's own Home capture stands in for the stack. Decorative copies are `aria-hidden`; the stack has one description.
- **Slots to renew:** `home-tablet.webp`, `home-tablet-1000.webp`, `home-phone.webp`, `details-tablet.webp`, then `make-layers.py`. Boxes in `make-layers.py` follow the layout of Home; a layout change in the application needs them looked at.

## Product images

**From Phase 4 (2026-11-21) to 2026-12-22** most product images come from the release's LaunchFrame source captures (`store-assets/release-<version>/source-screenshots`, emulators: `Reflux_Phone`, `Reflux_Tablet`, `Reflux_Tablet7`, the Google TV emulator), made by `python -I website/scripts/make-showcase.py <source-screenshots>` (system bars cropped, scaled, WebP, sizes into `src/showcase.json`; and the site's light, above). The PNGs are in the release archive, not in Git (store-assets' ARCHIVE.md). Alt text names a TV, not Fire TV, for Google TV emulator captures; `home-firetv` is from the physical Fire TV Stick 4K Plus. The desktop captures (`home-desktop`, `details-desktop`) are still Beta 1's from Windows. How the earlier ones were taken: the pictures of Reflux on the site were captures of the real app on real devices (since 2026-11-16: a Nothing Phone 2a, a Xiaomi Pad 7, a Fire TV Stick 4K Plus, the Google TV emulator, and Windows), never mock-ups. Their library is the Blender Foundation's open films, served by a throwaway local Jellyfin with its internet metadata off: each film's video is made from one of its own Creative Commons stills, its NFO holds Reflux's own one-line description, and its poster and backdrop are the Creative Commons files credited on `/legal/third-party#artwork` (from `src/showcase.json`, each with its author, license, and license link). The debug build is built with no Trakt Client ID, so no provider artwork or text appears. No commercial title, personal library, server address, or profile name is shown. Desktop captures copy only Reflux's own window (Windows `PrintWindow`), never the screen; `PrintWindow` returns a few pixels of the window fully transparent (1,537 of 1.7 million on Home, 1 on Sintel's page), and only those are filled from their neighbours, as the screen shows them. Phone and tablet captures have their system bars (status and gesture bars) cropped off, so no notification icon appears; the phone's are cropped to Google Play's 2:1. Every capture was looked at for personal data before use. `src/showcase.json` records each image's size; `archive/showcase/*.webp` are the files. The offscreen renderer (`WebsiteShowcaseTest`) remains for a quick layout preview but no longer supplies the site's images.

## Release data

`website/scripts/release-data.mjs` runs before every build and writes `src/generated/release.json` (not committed) from the repository:

| Source | Used for |
| --- | --- |
| `gradle.properties` (`reflux.version`, `reflux.android.applicationId`) | "Reflux 0.9.0-alpha.2, in development"; the store records are checked against the Android identity |
| `CHANGELOG.md` | Each published record needs its section there; its "Known issues" are the Beta page's once Beta 4 is out (`presentChangelog` keeps unpublished notes out) |
| `release/published/*.json` (manifests from `tools/release/release.py`) | Download buttons, sizes, SHA-256, commit, `SHA256SUMS` link, the Windows libmpv source bundle, and what the site says about a version: each file at `https://github.com/Rifaque/reflux/releases/download/v<version>/<name>` |
| `release/stores.json` | Google Play and Amazon Appstore links once listings exist |
| `legal/components.txt`, `NOTICE`, `LICENSE`, the website's lockfile | Third-party notices, License (`/license`; `/terms` redirects there permanently) |
| `design/brand/reflux-mark.svg`, `reflux-lockup.svg` | The mark and lockup, inline |

No version, address, or checksum is typed into a page; the site is not a second registry. The rules live in `scripts/release-lib.mjs` (pure, tested by `npm test`, which runs `node --test` over `scripts/*.test.mjs`) and the build fails on any violation:

- **`release/stores.json`**, one record per store (`googlePlay`, `amazonAppstore`): `package` equals `reflux.android.applicationId`; `state` is `not listed`, `testing`, or `available`; `url` is `null` when `not listed`, and may be `null` for `testing` when a tester route exists (a closed or invitation-only test with no public listing; 2026-11-17), otherwise an https address on the store's domain (`play.google.com`, `amazon.com`; a Play address names the package); `testing` is `null` or `{ "kind": "closed-test-opt-in" | "live-app-testing", "url"?: https on the store's domain, "instructions"?: "/testing" }`, the tester route, shown on the Testing page and never as a download. Only an `available` store is linked from the availability table and the Download page.
- **`release/published/<version>.json`**, a byte-identical copy of the build's `manifest.json`, written by `release.py publish-record`: the file is named for its `version`; `tag` is `v<version>`; `repository` is the project's; `commit` is a full SHA; every artifact is named `reflux-<version>-...` and has a size and a SHA-256; the version is not newer than `reflux.version`; `CHANGELOG.md` has a `## <version>` section (the release notes); the newest build is the highest version. Each artifact's `distribution` is `github-release` (zip, tar.gz, the Windows installer, libmpv source: given a download address) or `store` (apk, aab: given none); a missing field means `store` for Android and `github-release` otherwise, and an APK or AAB marked `github-release` fails the build. **The Windows installer** (from Beta 3) is an artifact of kind `setup`, platform `windows`, named `reflux-<version>-windows-x64-setup.exe`, distribution `github-release`, at most one, and never without the zip beside it. **The other Linux packages** are kinds `deb`, `rpm`, `pacman`, `appimage` and `flatpak` (names in `LINUX_PACKAGES`, `scripts/release-lib.mjs`), each optional and never without the `.tar.gz`; a page names one only when the newest record has it, and no page names Flathub. `release.py` does not yet produce the AppImage and the Flatpak bundle: the names the site expects are `reflux-<version>-linux-x86_64.AppImage` and `.flatpak`; an `.exe` under any other kind or name fails the build. This is the stale-record check: a record that disagrees with itself, its tag, or the repository stops the build rather than reach a page. `check-dist.mjs` then reads `download.html` against the data: the newest record's version is presented, every GitHub archive, and the installer when the record has one, has its link and SHA-256, no other `.exe` is linked, no store package is linked, `SHA256SUMS` is linked, a store is linked only when `available`, and with nothing published no release download link exists.

**Download routing:** Android and Google TV → Google Play; Fire TV → Amazon Appstore; Windows and Linux → the official GitHub release (the zip or tar.gz, the libmpv source beside the Windows zip, `SHA256SUMS`, `manifest.json`, `provenance.intoto.json`). Android packages are never offered from the site. A desktop platform is offered only when a record has its archive, otherwise it says "No public build yet". With nothing published, each section says so.

<a id="the-install-commands"></a>**The install commands:** `/install.sh` and `/install.ps1` are `tools/install/` with the newest record's version, addresses, sizes and SHA-256 written in by `scripts/install-scripts.mjs`, which refuses a value of another shape. They exist, and Download and the install guides show the commands, only for a release that has Reflux Setup on both systems (Beta 5 on). `vercel.json` serves them as plain text that no cache keeps. `check-dist` holds them to the record.

**Release gating:** nothing about a version is on the site until its record is in `release/published/`. `src/released.js` reads the records (`beta3Out`, `beta4Out`); Beta 4's features, known issues (from the changelog), documentation and privacy lines wait for `0.9.0-beta.4.json` in the same way. Beta 3's features, roadmap stage, timeline step, documentation, and changed known issues wait for it, the Windows installer's button and instructions for its artifact, and the release notes for their version. Adding `0.9.0-beta.3.json` and building is the whole switch. The build also needs `reflux.version` at that version or newer, and CHANGELOG.md's dated heading for it: both are the release's own commits. To rehearse it, copy the repository to a temporary folder, change those two files and add a made-up record there, and run the build and the checks (done 2026-12-02: all pass, but `check-links`, whose release addresses do not exist yet). A dry run never goes in the repository.

**Tests of the data step** set `RELEASE_PUBLISHED_DIR` (another folder of records) and `RELEASE_DATA_OUT` (another output file); they are for the tests only and are never set in a deployed build (the project has no environment variables).

## Documentation and Download (2026-11-19)

- **Documentation** (`/docs`, DECISIONS.md, 2026-11-19): the pages are listed once in `src/docs/pages.js` (groups, order, titles, descriptions) and written in `src/docs/content.jsx`; routes, prerendering, the sidebar, search, breadcrumbs, previous and next all come from that list. Blocks in `src/docs/blocks.jsx`: a command with a copy button, a callout (tip, note, warning), and tabs with a link per tab (`#linux-fedora`). Headings get anchors; a page with more than two gets a table of contents. Search runs in the page over the pages' own text: no index service. A command or a distribution is written only with where it was checked (VERIFICATION.md).
- **Download** is a row per platform: its state (Available, Beta testing, In progress, Planned or Unsupported; from the release data and `release/stores.json`), what it needs, its action, and its install guide. Windows and Linux list each file of the GitHub release with its size, architecture, requirements, install steps and SHA-256, and `SHA256SUMS` (Windows: the installer first when the record has one, then the zip, with the SmartScreen notice unless the record says the files are signed); store platforms show the store or the beta, never a file. The row of the platform the browser is on says so; nothing is hidden by it. The Linux guide says that Reflux adds its own desktop entry (B-102) once Beta 3 is out.
- **The GPL's text** is written to `public/license.txt` from `LICENSE` at build time (`scripts/release-data.mjs`; ignored by Git), so the License page links to it rather than carrying 36 KB in the script.

### Get Reflux from Beta 5 (planned, not built)

LINUX-04 changes the Download page: it opens on the visitor's platform, tells Android TV and Fire TV apart where the browser says so, and offers Linux two files, Reflux Setup first and the archive beneath it, with [the install command](#the-install-commands) between them; Windows has its own command beside Setup. The entries for the retired packages leave in the same change ([LINUX-SETUP.md, "On the website"](LINUX-SETUP.md#on-the-website)). Published only with the developer's approval.

## Search (M8)

The site is built to be read correctly by search engines and to be useful to whoever arrives from one. Nothing here promises a ranking.

- **Titles:** `Reflux | Your media, played well` for the home page, `Page | Reflux` for every other (DECISIONS.md, 2026-11-11), from one function (`titleOf` in `src/routes.js`) that the prerenderer and the browser both use. Never an em dash: `check-dist` fails on one.
- **Descriptions:** one per page in `src/routes.js`, 40 to 170 characters, held by `check-dist`.
- **Canonical addresses, Open Graph, structured data:** each prerendered page names its canonical address, its `og:url`, the sharing image and its alt text, and JSON-LD (`src/seo.js`): RSX Develops as the Organization, the WebSite, Reflux as a SoftwareApplication (multimedia, its platforms, free) on the home page, and a BreadcrumbList on pages beneath it. It claims nothing the site cannot back up: no rating, review, or download count, which Google requires for a software rich result and Reflux does not have; `check-dist` fails on any.
- **Sitemap and robots:** every route in `sitemap.xml`, with `<lastmod>` from the newest commit touching what the page is made of (in a shallow clone, as CI and Vercel make, the boundary commit is never taken for a change, and a date the history cannot show is left out rather than guessed); `robots.txt` allows everything and names the sitemap; the not-found page is `noindex` and served with status 404.
- **One address:** any host other than reflux.rsxdevelops.dev (a `*.vercel.app` alias) answers with `X-Robots-Tag: noindex` (`vercel.json`), so only the canonical host is indexed.
- **Structure:** one heading 1 per page and no skipped heading level; alt text on every image; every documentation page reached from the docs index, the docs navigation, and the footer (`check-dist`, `check-links`).
- **Search Console** (owner): verify the domain with its DNS TXT record at Cloudflare, submit `https://reflux.rsxdevelops.dev/sitemap.xml`, and inspect the key pages' URLs. Not done from the repository (RELEASE.md, owner actions).

## Responsive (M8)

`node scripts/check-layout.mjs [--screenshots]` serves `dist/` as Vercel does and opens every page in Chromium (Playwright, a development dependency only, pinned; never shipped and not in the site's notices) at seven sizes: a 2560 × 1440 display, a 1440 desktop, a 1280 laptop, an 820 tablet and a 1180 one on its side, a 390 phone upright and an 844 phone on its side. Each page must not scroll sideways, keep its text at 12 px or more, keep every control that is not inline text at 24 × 24 px or more, show its heading and a way to the rest of the site, and stay within the performance budget (layout shift under 0.05, largest contentful paint under 2.5 s, and under 1.6 MB on a desktop; lab numbers, since a new site has no field data). With `--screenshots` it writes every page at every size to `test-results/layout/` (not committed): the set reviewed for M8, and compared against when M11 replaces the content and M12 qualifies the site. CI runs it and keeps the screenshots as an artifact for 14 days.

## Checks

`npm audit --audit-level=moderate`, `npm test`, `npm run build`, `node scripts/check-dist.mjs`, `node --max-http-header-size=65536 scripts/check-links.mjs` (trakt.tv answers with about 32 KB of headers, over Node's default), `node scripts/check-layout.mjs --screenshots`, `node scripts/check-roadmap.mjs` (CI job "Website"). Two tools are not in CI: `node scripts/capture-pages.mjs --out <dir> --label <name> --widths 1440,390 [--routes …] [--base <url>]` (full-page screenshots for design reviews) and `node scripts/check-a11y-basics.mjs` (every route at 320 px without sideways scroll, one h1, the skip link first, a visible outline on every Tab stop) and `node scripts/check-keyboard.mjs` (the keyboard alone at seven widths, with script and without: every link of the bar, and from it every page):

- `check-dist`: every route prerendered with its title in the site's form and no em dash, a description of a readable length, its canonical address and `og:url`, structured data that parses and claims no rating or review, one heading 1 and no skipped heading level, alt text on every image, its place in the sitemap, and its content in the HTML; the not-found page `noindex`; `robots.txt` naming the sitemap; a `404.html`; no source maps; no development or private address (localhost, LAN ranges, `*.vercel.app`), plain-HTTP address, credential-shaped string, build secret name, or environment-variable read in any shipped file; no inline script or `style` attribute the CSP would refuse. No model or name of a machine Reflux is developed or tested on, path into a home folder, or private network address in any served file, its name and image metadata included (`scripts/privacy.mjs`): the site says Android phone, Android tablet, Fire TV Stick, Windows desktop, and Linux desktop. It reads bytes, not pictures, so a new screenshot is still looked at before it is added.
- `check-links`: every internal link and `#anchor` reaches a page or a file; every external link is HTTPS and answers. A link whose failure may pass (429, 500, 502, 503, 504, Cloudflare's 520 to 524, no answer in 20 s, a connection reset or refused, a name that cannot be looked up now) is asked again after 10, 30 and 60 s (OD-21), longer if its server says so with Retry-After, up to two minutes; all such links wait together, so a host that refuses many costs the waits once. Any other failure, 404 and 410 among them, fails at once, and so does one left after the last attempt, with what every attempt said and where a redirect ended. `link-check.mjs`, tested against a server of its own (`link-check.test.mjs`). **Not asked, by the owner's decision (B-098, 2026-11-25):** `gnu.org` and `www.gnu.org` only, because GitHub-hosted runners cannot connect to them (ETIMEDOUT on every attempt, on fresh runners too) while they answer from the owner's machine; the link stays on the site, and the GPL's full text is served by the site itself at `/license`. The check prints each link it does not ask. Every other external link is checked.
- `node scripts/serve.mjs` serves `dist/` as Vercel does (clean URLs, `404.html` with status 404, every header in `vercel.json`), so the production build and its CSP are tested locally in a browser.

## Deployment

| Environment | How | Who can see it |
| --- | --- | --- |
| Preview | Every push to a branch other than `main`, by Vercel's GitHub integration | Vercel team members only (Vercel Authentication on every deployment except custom domains; on in the project) |
| Production | `main`, at reflux.rsxdevelops.dev | Everyone |

Project settings: root directory `website`, "include files outside the root directory" on (the build reads `gradle.properties`, `CHANGELOG.md`, `release/`, `legal/`, `design/brand/`), framework preset "Other", install `npm ci`, build `npm run build`, output `dist`, **Node.js 22.x** (the project currently says 26.x; set it to 22.x, which CI uses). No environment variables: the build has none to read. `website/vercel.json` holds only serving rules: clean URLs, no trailing slashes, headers, and caching.

**DNS, as Vercel states it (read 2026-11-08 from the project's domain configuration):** rsxdevelops.dev is served by Cloudflare (nameservers `norm.ns.cloudflare.com`, `arushi.ns.cloudflare.com`). Vercel's recommended record for `reflux.rsxdevelops.dev` is **`CNAME reflux → 5abf2611cfb13f8d.vercel-dns-017.com`** (rank 1; the generic `cname.vercel-dns.com` is its second choice), **DNS only, not proxied**, so that Vercel issues and renews the certificate. The domain is not yet added to the project and no record exists ("misconfigured" until both are done).

**State:** live at reflux.rsxdevelops.dev since M7's closure (the owner's actions below were done). Kept for the record: The owner's actions, in order:

1. Push the branch, and connect the GitHub repository to the `reflux-website` project (Vercel → Project → Settings → Git), with the settings above; or, without the Git integration, `npx vercel login`, then in `website/` `npx vercel link` (choose `reflux-website`) and `npx vercel deploy --prod`.
2. Add `reflux.rsxdevelops.dev` to the project (Settings → Domains), and at Cloudflare add the CNAME above, DNS only.
3. Check `https://reflux.rsxdevelops.dev/` answers with the headers below, and `/no-such-page` with 404.

## Security

- `Content-Security-Policy: default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data:; font-src 'self'; connect-src 'self'; object-src 'none'; base-uri 'none'; form-action 'none'; frame-ancestors 'none'; upgrade-insecure-requests`, HSTS (two years, subdomains), `nosniff`, `Referrer-Policy: no-referrer`, a restrictive `Permissions-Policy`, `COOP: same-origin`, `X-Frame-Options: DENY`. Verified in a browser through `serve.mjs` on every route with no violation (VERIFICATION.md, M7); the one it found (an inlined `data:` font) was fixed by turning inlining off.
- No source maps, no environment variables or secrets, no third-party origin: fonts, images, and scripts are the site's own.
- External links are HTTPS with `rel="noopener noreferrer"`.
- No analytics, cookies, or third-party requests (ROADMAP.md, "The Reflux website", Privacy).

## Ownership

The domain rsxdevelops.dev (registrar and Cloudflare DNS), the Vercel team, and the GitHub repository belong to RSX Develops' owner. Deploy access is through the Vercel GitHub integration; no deploy token is kept in the repository.

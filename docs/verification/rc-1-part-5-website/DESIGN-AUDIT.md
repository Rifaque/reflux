# Website design audit (RC 1 Part 5, Phase 2, A)

Date: 2026-12-10. Environment: Windows 11 development machine, Chromium (Playwright 1.64.1, headless), a local production build (`npm run build`, served with the site's own `vercel.json` headers). Screenshots are full-page JPEGs (quality 48 to keep the folder small) taken with `website/scripts/capture-pages.mjs`, with motion reduced and the page scrolled once so lazy pictures are loaded. They are in [audit/before-local/](audit/before-local/) (the state at the start of this phase). The deployed site at `https://reflux.rsxdevelops.dev` was read only: its home and download pages are the same build as `rc-1`'s starting point (`0.9.0-beta.3`, six mentions of `beta.3` on `/download`), so [audit/before-deployed/home-1440.jpg](audit/before-deployed/home-1440.jpg) stands for both.

Routes screenshotted at 1440 and 390 wide: `/`, `/features`, `/platforms`, `/sources`, `/download`, `/testing`, `/docs`, `/docs/playback`, `/roadmap`, `/releases`, `/support`, `/legal/third-party`; at 1920 and 360: `/` and `/download`. The remaining routes (`/privacy`, `/license`, `/security`, the other documentation pages, the not-found page) were not screenshotted separately: they share the page head and the prose layout, and `check-layout.mjs --screenshots` renders every route at seven sizes (not committed; `website/test-results/layout/`). A few of the audit images were deleted again to hold the folder near 15 MB (support, third-party notices and the narrow documentation page).

## Summary of findings

| # | Finding | Where | Severity |
| --- | --- | --- | --- |
| 1 | Type is too large and too heavy everywhere. The home h1 was up to 9.6 rem (153 px) at weight 760 and tracking -0.058em; section headings 4.4 rem; the source index 3.6 rem; "No account. No analytics. No ads." up to 8.6 rem; closing 6.6 rem. Four sizes of "display" competed, so nothing led | Home, every page head, Roadmap, Releases | High (the developer's own observation) |
| 2 | Vertical rhythm: chapters were separated by 6 to 11 rem and page heads by up to 5 rem; the home page was 14,215 px tall at 1440 wide, with the product visible in under half of it | Home, Features | High |
| 3 | Composition: the hero set the actions far to the right of the paragraph, away from the eye; the library section was centred while every other section was left-aligned; the privacy statement was offset into the 5/12 column | Home | Medium |
| 4 | Stale: the roadmap's RC 1 stage said "in two parts" (RC 1 has five parts, four complete); the beta timeline's "Then" said nothing about 1.0.0-rc.1; the Testing page spoke of a season that ends 15 December 2026 in the present tense and said nothing of what follows | `src/roadmap.js`, `src/beta.js`, Testing | High |
| 5 | Channel wording was hard-coded as "beta" in the bar's status line, the footer, Download, Platforms and Releases (`version.includes('-')` meant "beta"), so a `1.0.0-rc.1` record would have been presented as "a beta" | Status, Footer, Download, Platforms, Releases | High (correctness once the record exists) |
| 6 | Accessibility: the publisher label in the footer was 4.14:1 (opacity 0.78 over `#8f8f98`), below 4.5:1 on every page (Lighthouse `color-contrast`) | Footer | Medium |
| 7 | Images: the two desktop captures (home, details) are Beta 1's from Windows; there is no Linux capture; every picture shows the same seven open films; the on-screen keyboard picture is Beta 2's (not shown once Beta 3 is out) | Home, Features, Platforms | Known, unchanged (needs RC 1 recapture, Phase 2 E) |
| 8 | Navigation: the "Beta" item of the bar and footer names a season that ends in five days; the page is also where the release candidate will be joined | Bar, footer | Medium, left to the developer (see DESIGN-DIRECTION.md) |
| 9 | Download page: structurally right (a row per platform, state, needs, one action, checksum, guide). Its lead said "A beta: Reflux 1.0 follows when it is ready" and its last section was titled "Before and after" | Download | Low |
| 10 | Performance (lab): on a simulated mid-range phone the home page's largest paint was the hero picture at 3.4 s with the site's static server (uncompressed); with Brotli, as Vercel serves it, 3.0 s (see RESULTS.md) | Home, Features | Medium |
| 11 | No page describes the project itself: who makes it, why, and that it is open source. It is spread across the home FAQ, License, Privacy and Support | Site | Decision (below) |

## Per route

**Home `/`** ([1440](audit/before-local/home-1440.jpg), [390](audit/before-local/home-390.jpg), [1920](audit/before-local/home-1920.jpg), [360](audit/before-local/home-360.jpg)). The product is the right idea and is shown well: a tablet and a phone on one server in the hero, the film page with two versions, a TV player filling the window, Quick View, the input table. The words around it are too loud: a hero that took one and a half screens at 1440 before the first picture was fully visible, and headings that read as posters. The hierarchy is one voice at one volume: every h2 is the same size as the next regardless of importance, and the source index (Folders, Jellyfin, Plex, SMB, WebDAV) is set at heading size, so a list of nouns outweighs the claim above it. At 390 the hero crops the tablet and floats a phone over it, which works; sections stack cleanly and nothing scrolls sideways. The FAQ and the "get" section are accurate (Windows unsigned, no Vega OS, no Apple apps). The Get Reflux section's paragraph (`V1_WINDOW`) said 1.0 follows "the beta", omitting the release candidate.

**Features `/features`** ([1440](audit/before-local/features-1440.jpg), [390](audit/before-local/features-390.jpg)). Good structure: a contents row, then one idea per section with its words beside its heading and large real screens beneath. The headings were again 3.9 rem. Claims were read against ROADMAP.md's "What Reflux does today" in this phase and were not changed (the page was already gated on `beta3Out` for Beta 3 items).

**Platforms `/platforms`** ([1440](audit/before-local/platforms-1440.jpg)). A matrix of platforms with what each needs and plays; honest about the Google TV emulator, Vega OS, Windows HDR tone mapping and Dolby Vision. The "from" column said "closed beta until 1.0", which is wrong for a release candidate distributed through the same closed track; changed to "closed testing".

**Sources `/sources`** ([1440](audit/before-local/sources-1440.jpg)). Plain and correct; large per-source headings only.

**Download `/download`** ([1440](audit/before-local/download-1440.jpg), [390](audit/before-local/download-390.jpg), [1920](audit/before-local/download-1920.jpg)). A row per platform; Windows shows the installer first with the zip beside it; Linux shows the tar.gz (and the `.deb` once a record carries one: `packageFile`, shown only for a record that has it); checksums beside each file. Everything is driven by `release/published/*.json` and `release/stores.json`; nothing for `1.0.0-rc.1` appears because no record exists (`release/published/` holds 0.9.0-beta.1 to beta.3). Only the lead text and one section title needed work.

**Testing `/testing`** ([1440](audit/before-local/testing-1440.jpg), [390](audit/before-local/testing-390.jpg)). The beta page: what a beta is, joining per platform, known issues, reporting, the timeline to 1.0. The opening said the build "is being tested from 17 November to 15 December 2026". After 15 December that sentence is false, and nothing says what comes next. Changed to say the season's dates, the newest build, and that a release candidate is next and not out yet.

**Documentation `/docs`, `/docs/playback`** ([docs 1440](audit/before-local/docs-1440.jpg), [playback 1440](audit/before-local/docs_playback-1440.jpg)). The install guides already switch on the records: the installer and its uninstall steps for Windows (`installerFile`), `sudo apt install ./reflux-<v>-linux-amd64.deb` for Ubuntu 26.04 (`packageFile`), neither shown before the record has them. Android and Fire TV guides say "during the beta"; that stays right while the beta runs and is for Phase 3 to revisit when the tracks for RC 1 are decided (H and I).

**Roadmap `/roadmap`** ([1440](audit/before-local/roadmap-1440.jpg), [390](audit/before-local/roadmap-390.jpg)). The stage line and the reel are well done. The version numerals (up to 5.2 rem) were louder than the stage's own title. RC 1's summary said "in two parts" (stale). The status chips are words, as WEBSITE.md requires.

**Releases `/releases`** ([1440](audit/before-local/releases-1440.jpg), cropped to its first 4000 px). A long changelog, gated on the records. "The current beta" was hard-coded; now named by channel.

**Support, Privacy, License, Third-party, Security**. Prose pages in the shared layout; their only problem was the shared page head's scale.

**Header and footer.** The bar is clean (glass, six links, one filled button), and the mobile sheet's links were 1.45 rem at weight 700, larger than the content. The footer's publisher label failed contrast.

## Stale information

| Item | Where | State |
| --- | --- | --- |
| "in two parts" (RC 1) | `website/src/roadmap.js` | Reworded (RESULTS.md gives the exact text; ROADMAP.md must follow in the same commit) |
| Beta 1 desktop captures (`home-desktop`, `details-desktop`) | `public/showcase/` | Still in use (Home's "two copies, one film", Platforms); no newer desktop capture exists in the repository. Listed in RESULTS.md as needing RC 1 recapture |
| Beta 2 keyboard picture (`keyboard-tv`) | Home | Not shown once Beta 3 is out; still gated |
| Beta season dates `17 November 2026` to `15 December 2026` | `src/beta.js`, `/testing`, route description | Dates are accurate (15 December is five days away on the audit date); the present-tense wording was changed so it stays true after |
| "Then: the release candidate" with no version | `src/beta.js` TIMELINE | Names `1.0.0-rc.1` and says "Not out yet"; not conditional on the record, so it must be reworded in Phase 3 when the record exists |
| "1.0 comes after the beta" | `V1_WINDOW` | "after the beta and a release candidate" |
| "closed beta until 1.0" (Platforms), "Closed beta" (Download) | Platforms, `downloads.jsx` | "closed testing" / "Closed test"; Fire TV: "Live App Testing, by invitation" |
| `Status` and `Footer` calling any pre-release "beta" | `components.jsx` | By channel (`channelOf`) |

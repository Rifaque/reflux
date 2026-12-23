# Website overhaul (Beta 4, Phase 9)

Branch `feat/b4-website`. Implements [WEBSITE-REDESIGN-PLAN.md](../stage-1/WEBSITE-REDESIGN-PLAN.md) with D1 to D11 as recommended and the exploded view on Home as the main section. Nothing is deployed. Reference for the result: [docs/release/WEBSITE.md](../../../release/WEBSITE.md).

## What was redesigned

- **Direction:** one cool hue for every neutral, white as the only accent, the blurred-artwork glow removed, layered shadows, buttons larger with press feedback (scale 0.97), `.quiet` renamed `.muted`, copy rules applied on Home (no "real", no staccato, no dots between words in the status line).
- **Navigation:** `src/nav.js` is the single list. Bar: Features, Platforms, Sources, Docs, a native-`<details>` **More** (Releases, Roadmap, Support, and Beta / Release candidate / Testing by the newest build's channel), and one "Get Reflux". Phone sheet with the button at its foot. Footer generated from the same data.
- **Home:** new hero, then the **exploded view** (`src/story.jsx`): the application's Home taken apart into navigation, artwork, title, metadata, actions, row heading and three media cards, six steps explained, put back together. Layers are rectangles cut from one real capture by `scripts/make-layers.py` (113 KB in all, 13 files), positioned by generated `src/layers.css`; the assembled state is the capture. Scroll-driven by CSS (`animation-timeline`, no script), pinned from 62 rem and 38 rem of height; script adds only a pointer parallax. Narrower, reduced motion, no script, no scroll timelines, print: the assembled capture then the steps in writing, each with its part of the capture. Phone: the phone's own Home capture.
- **Motion:** scroll-aware reveals (18 px, scale 0.985, once), layered hero movement, hover/press feedback, `viewTransition` page changes, `prefers-reduced-motion` shows everything finished and still.
- **Removed from Home** because they show the three excluded films and cannot be replaced without new captures: the Sintel poster "convergence", the Elephants Dream player picture, the Sintel Quick View pair. The Sintel/Elephants frames remain in `focus-tv` (Screens), `details-desktop`/`details-phone`/`quickview-*`/`player-tv`/`miniplayer-phone`/`keyboard-tv`/`movies-*` on Features, Platforms and the roadmap reel.

## Criteria

| Criterion | Status | Evidence |
| --- | --- | --- |
| AC-WEB-01-1 two pages accepted from renders at four widths | Partly: Home and the shared navigation rebuilt and rendered at 7 sizes (`check-layout --screenshots`, 182 screenshots), Home looked at at 1440, 820, 390. Acceptance by the developer is not recorded; the other pages were restyled by tokens only | `website/test-results/layout/` |
| AC-WEB-02-1 every page by keyboard at each width, with and without script | Implemented, not walked by hand: native `<details>` disclosures, skip link kept; `site.test.mjs` proves every route is in the bar, More or the footer. `check-a11y-basics.mjs` not re-run | `site.test.mjs` tests 1 to 3 |
| AC-WEB-03-1 budgets in a production build, measured | Partly: `check-layout` budget (CLS 0.05, LCP 2.5 s, 1.6 MB) passes at 26 pages x 7 sizes. Lighthouse not run | check-layout output |
| AC-WEB-04-1 spikes recorded | Not as spikes: S1 was answered by cutting layers from the capture (alpha not used, a ghost of the full capture lies beneath); S2 by serving the build with the site's CSP and reading the console (no violation) in headless Chromium. Recorded here only | this file |
| AC-WEB-04-2 every layer from the application's own render, named by version | Layers come from `home-tablet.webp`, a capture of the application; `layers.json` names it. The build/version of that capture is the one `make-showcase.py` was last given (not recorded in the file): needs the lead to state it | `layers.json`, `make-layers.py` |
| AC-WEB-04-3 reduced motion / no script complete and readable | Implemented; full-page screenshot with reduced motion read. No-script not screenshotted (the markup carries the whole section) | `dr-full` check, `check-layout` (runs with reduced motion) |
| AC-WEB-05-1 pictures renewed from the candidate with one command | Partly: `make-showcase.py` then `make-layers.py` (two commands); not run against a candidate | WEBSITE.md |
| AC-WEB-06-1 no frame of the three films; credits recorded | **Not met.** Removed from Home; still on Features, Platforms, Screens (TV), roadmap reel. Needs new captures with the new library (plan section 7) | list above |
| AC-WEB-07-1 each claim leads to a feature whose acceptance is recorded | Partly. `/features/library`, `/playback`, `/input`, `/downloads`, `/profiles` exist (`src/topics.js`), each sentence taken from `docs/product/*.md` or from a claim the Features page already made, with a link to the documentation page. Acceptance records are the lead's to cross-check; `/features/personalisation` was not built (no product document was read for it) | `site.test.mjs` (topic pages) |
| AC-WEB-08-1 platform pages equal the release documents | `/platforms/windows`, `linux`, `android`, `android-tv`, `fire-tv`, built from `src/platforms.js`, the one list the Platforms index also reads; the compatibility table is one data set, each page showing its device's column. A test holds that each page's rows equal the table's column. Not checked against `docs/release/*` by script | `site.test.mjs` |
| AC-WEB-09-1 no Emby or DLNA pages before acceptance | Met: `/sources/folders`, `jellyfin`, `plex`, `smb`, `webdav` only, from `src/sources.js`; a test fails on any route containing emby or dlna | `site.test.mjs` |
| AC-WEB-10-1 page and file never disagree | Unchanged and passing (release-data tests, `check-dist`); version data untouched: 0.9.0-beta.4 is not shown as downloadable | `npm test` |
| AC-WEB-11-1 guides followed once against the candidate | Partly, 2026-12-23: all but Android, Android TV and Fire TV, which need the stores | VERIFICATION.md |
| AC-WEB-12-1 CI fails on budget, inline style, accessibility fault | Partly: `check-dist` fails on `style=`; `site.test.mjs` fails on style props, a loosened CSP, an oversize layer; CI wiring of `check-a11y-basics` not changed | |
| AC-WEB-13 production check and launch | Not done (deployment is the developer's) | |
| AC-WEB-14-1 roadmap | Not touched (`roadmap.js`, route description and ROADMAP.md still describe 1.1 to 1.5 as in the plan's decision 7; the lead decides with the scope change) | |

## Where each claim leads (WEB-07-1), 2026-12-23

Every section of the five feature pages, with the feature behind it and where that is accepted. The pages speak of the published build, Beta 3. "Owed" is a criterion of Beta 4 whose last evidence is still to come; the behaviour the page names was in Beta 3.

| Page | Section | Rests on | Accepted in |
| --- | --- | --- | --- |
| Library | Recognised from ordinary file names | LIB-12, METADATA.md | Register: complete |
| Library | Versions, explained | LIB-11, PLAYBACK.md section 7 | Register: complete |
| Library | When a title is wrong | Identify, METADATA.md | VERIFICATION.md, Phase 1 and Phase 3 of Beta 2 |
| Library | You decide what is in it | LIB-01, LIB-02 | Register: complete |
| Playback | The original, whenever it can be | PLAY-14, PLAYBACK.md sections 3 to 7 | VERIFICATION.md, Beta 3; PLAY-14 owed |
| Playback | While you watch | PLAY-10, PLAY-11, SUB-03 | VERIFICATION.md, Beta 3; all three owed |
| Playback | Browse while it plays | PLAYBACK.md section 18 | VERIFICATION.md, Phase 3 of Beta 2 |
| Playback | HDR and sound | PLAYBACK.md, "HDR" | VERIFICATION.md, Beta 3; Beta 4's HDR switch (PLAY-03) is not on the page |
| Input | Laid out for what is in your hand | INPUT_MODEL.md | VERIFICATION.md, Phase 2 of Beta 2 |
| Input | Its own keyboard | KEYBOARD.md | VERIFICATION.md, Phase 2 of Beta 2 |
| Input | Read aloud, or larger | UX-20, UX-21 | VERIFICATION.md, Phase 3 of Beta 2; UX-21-2's walks owed |
| Offline | One action, where the thing is | DOWN-04, OFFLINE.md | Register: complete but for DOWN-04-1, owed |
| Offline | The right version for this device | DOWN-11, OFFLINE.md | Register: DOWN-11-3 owed |
| Offline | A copy is a version | DOWN-06, OFFLINE.md | Register: DOWN-06-2 owed |
| Offline | What can be kept | OFFLINE.md, "What can be downloaded" | VERIFICATION.md, Beta 3 |
| Profiles | What a profile keeps | PROF-02, PROF-04, PROF-09 | Register: PROF-04-1 and PROF-09-2 owed |
| Profiles | Who is watching | PROF-06 | Register: PROF-06-1 owed |
| Profiles | A PIN | PROF-07, WATCH_STATE.md | VERIFICATION.md, Beta 2. **Corrected:** the page said a forgotten PIN was the end of it, and did not name Forgot PIN |
| Profiles | Moving between devices | A thing the page says Reflux does not do | — |

The platform and source pages take their facts from `platforms.js` and `sources.js`, which a test compares with the compatibility table (WEB-08-1).

## What remains

Recaptured, film-safe pictures (a player, a Quick View, a details page with two versions, a movies grid) from the Beta 4 build, which the new topic pages lack (only Library, Windows, Android and Fire TV show a capture; the others are text on purpose); `/features/personalisation`; the roadmap rewrite; an NVDA/TalkBack walk and Lighthouse; small-caps acronyms (Manrope's feature list was not checked). Done since the first report: no left borders on `.callout` and `.review` (tinted blocks), no chevron on `.more`, `hyphens: auto` on narrow text, `line-clamp` on docs search snippets and topic index lines (the release notes have no summaries to clamp). The Home steps mention pinned sources only by omission: the new navigation is not in the capture yet, so `home-tablet.webp` and `make-layers.py` need renewing when the lead's screenshots arrive.

## Deploying later (the developer or lead, not done here)

1. Merge `feat/b4-website`. 2. In `website/`: `npm ci`, `npm test`, `npm run build`, `npm run check-dist`, `npm run check-links`, `node scripts/check-layout.mjs --screenshots`. 3. Push the branch for a Vercel preview (Git integration, settings in WEBSITE.md, "Deployment"); look at Home at four widths with motion on and off. 4. Merge to `main` for production; check the headers and `/no-such-page`. Roll back by promoting the previous deployment.

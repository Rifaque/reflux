# Website redesign plan

Stage 1 planning, 2026-12-13. Nothing here is implemented or deployed. The website (`website/`) keeps its infrastructure and gets a new presentation as an independent workstream: [docs/release/WEBSITE.md](../../../release/WEBSITE.md) describes what exists today and is updated by the implementation, not by this plan.

Evidence labels: **[R]** repository, **[O]** official documentation, **[T]** third-party page or product, **[I]** engineering inference. Confidence is high unless stated. Status words: Implemented and verified, Implemented needs refinement, Partially implemented, Missing, Research required, Blocked by an external dependency, Not applicable.

## 1. Summary of decisions

| # | Decision | Confidence |
| --- | --- | --- |
| 1 | Keep the infrastructure: React 19 + Vite, prerendering, release-data gating, `vercel.json` headers and CSP, link, layout and layout-accessibility checks, Lighthouse practice | High |
| 2 | Replace the presentation: layout, visual language, imagery, navigation, page set. The Beta 3 and RC 1 type and spacing work is superseded where this plan says so | High |
| 3 | The exploded-view interface is built from **layers exported from the JVM UI harness** (real Compose rendering of real components), assembled in HTML and CSS, driven by CSS scroll-driven animation with an IntersectionObserver fallback. Compose for Web is not used | Medium-high (needs spike S1) |
| 4 | Short captured clips (muted, user-started or in view) demonstrate behaviour a still cannot: scrolling a row, collapsing the sidebar, a Quick View opening. Same harness, same real UI | Medium |
| 5 | Nothing is shown that is not implemented, captured from a build and listed in the "available now" column of the storyboard. The V1.1 to V1.5 scope enters the site feature by feature, after the feature is verified | High |
| 6 | Imagery changes: Sintel and Elephants Dream frames out of every hero, hero-sized and detail position; Big Buck Bunny's white poster out of grids; Tears of Steel, Coffee Run, Cosmos Laundromat and, after licence confirmation, Spring, Glass Half and Caminandes in. All new captures; licences recorded per file | High for the exclusions, medium for the replacements |
| 7 | The public roadmap page (`website/src/roadmap.js`) still lists 1.1 to 1.5 as separate versions and has to change, with [docs/ROADMAP.md](../../../ROADMAP.md), in the first website implementation commit. It is not changed in Stage 1 | High |

## 2. Current-state audit

### 2.1 What exists [R]

| Aspect | State |
| --- | --- |
| Stack | React 19, React Router (client navigation with `viewTransition`), Vite, prerendered to one HTML file per route (`scripts/prerender.mjs`), no server code ([WEBSITE.md](../../../release/WEBSITE.md), "Architecture") |
| Routes | 26 prerendered pages: 14 top-level, 12 documentation pages, plus 404; redirects `/beta` to `/testing`, `/terms` to `/license` (`website/src/routes.js`, `docs/pages.js`, `vercel.json`) |
| Release data | `scripts/release-data.mjs` writes `src/generated/release.json` from `gradle.properties`, `CHANGELOG.md`, `release/published/*.json`, `release/stores.json`; the build fails on violations; nothing typed twice. Kept as is |
| Security headers | CSP `default-src 'self'; script-src 'self'; style-src 'self'; img-src 'self' data:; font-src 'self'; connect-src 'self'; object-src 'none'; base-uri 'none'; form-action 'none'; frame-ancestors 'none'`, HSTS, COOP, X-Frame-Options DENY, `noindex` on hosts other than production (`vercel.json`). No `media-src`, so video falls under `default-src 'self'` |
| Type | Manrope variable, self-hosted, `font-display: optional`, Latin preloaded (`styles.css`) |
| Palette | `#0a0a0b`, `#141416`, `#1d1d20`; text `#f5f5f6`, `#b6b6bd`, `#8f8f98`; white buttons. "The site has no colour of its own" (WEBSITE.md, "Design system"). Colour only from the Light component |
| Motion | `[data-reveal]` fade and 20 px rise on most chapter heads, lists and tables once in view; the mark drawing; two poster copies converging; the player picture growing with `animation-timeline: view()` (under 120 rem); a parallax drift on the hero's phone; the roadmap line; the roadmap "reel" dialog (`motion.jsx`, `styles.css` lines 660 to 725) |
| Size (local build, `website/dist`) | JS 508 KB raw, 146 KB gzip (React, Router and the app); CSS 49 KB raw, 11 KB gzip; `public/showcase` 1.1 MB over 22 files |
| Lighthouse (lab, RC 1 redesign, local with Brotli) | Desktop 100 on all four; mobile performance 94 on `/` and `/features` with LCP 3.0 s, 98 to 99 elsewhere; CLS 0, TBT 0 to 1 ms ([RESULTS.md](../../../verification/rc-1-part-5-website/RESULTS.md)). Not field data; the site has no analytics |
| Deployed site | `https://reflux.rsxdevelops.dev/` last modified 2026-12-07 (response header, read 2026-12-13): the Beta 3 design, not the RC 1 type pass, which is only on `rc-1` ([RESULTS.md](../../../verification/rc-1-part-5-website/RESULTS.md)). Home HTML 58 KB, JS about 148 KB and CSS about 13 KB as transferred |
| Checks | `npm test` (74 tests), `check-dist`, `check-links`, `check-layout --screenshots` (26 pages at 7 sizes), `check-roadmap`, `check-a11y-basics`; all passed at RC 1 Part 5. Kept |

### 2.2 What the developer sees, and why [R][I]

I looked at the shipped captures in `website/public/showcase/` and the full-page audit screenshot of Home at 1440 px ([after-local/home-1440.jpg](../../../verification/rc-1-part-5-website/audit/after-local/home-1440.jpg)).

| Finding | Evidence | Consequence |
| --- | --- | --- |
| The page is one dark tone from top to bottom. Product screenshots are dark-on-dark and sit inside a narrow column with half the viewport empty beside the hero text | home-1440.jpg; WEBSITE.md "no colour of its own" | The product is the only content but is shown small and without contrast. Premium impression is lost |
| Every section has the same form: heading and paragraph on the left, a screenshot in a box underneath. Variation is in the data, not the composition | Home sections, Features sections | No rhythm, no moment where the product is the stage |
| Product images are whole-screen screenshots. Nothing is separated, labelled or demonstrated | `components.jsx` `Shot`, `screens.jsx` | The interface's actual strength (rail, cards, Quick View, versions) is described in words |
| Three of the nine films carry heavy imagery: Sintel's creature poster appears at 360 px wide and as a full-bleed backdrop on the phone details capture, Elephants Dream faces fill the player capture | `poster-sintel.webp`, `details-phone.webp`, `player-tv.webp` | The developer's objection is justified: the largest images on Home are the least attractive ones |
| Same seven films everywhere, captured at different dates and on different emulators | RESULTS.md "Product images used" | Repetition; two desktop captures are Beta 1's and there is no Linux capture |
| Motion is arrival motion (fade and rise) on almost everything, which signals decoration, not explanation | `useReveal`, `[data-reveal]` | See anti-pattern table |
| Navigation is six equal text links plus one button; the sixth is "Beta", a season that ends 15 December 2026 | `components.jsx` `Header`; DESIGN-AUDIT finding 8 | Hierarchy is flat; the label is already becoming wrong |

### 2.3 Keep, change, drop

| Item | Verdict | Note |
| --- | --- | --- |
| Prerender, routes list as the one source, sitemap, 404 | Keep | Extend `routes.js` with the new routes (section 8) |
| Release-data pipeline and gating (`channelOf`, `rc1Out`, store records) | Keep | Redesign reads the same data |
| CSP and headers | Keep, with one possible addition | A `media-src 'self'` line is optional (default-src covers it). No relaxation. See 5.4 for why Wasm is rejected |
| Manrope, self-hosted | Keep | One face; weights and sizes re-set (section 4) |
| Hairline-and-space structure, no device frames, real captures only | Keep | Hairlines remain, but not as the only device |
| "No colour of its own" | Change (decision D1) | Proposal: tinted neutrals plus colour taken from artwork inside the product stage |
| `Light` glow behind sections | Change | Judged in 6.2 |
| `data-reveal` fades on every chapter | Drop | Replaced by structural, scroll-linked motion only where it explains |
| Screen picker (`screens.jsx`), input table (`inputs.jsx`) | Keep content, restyle | They are real and useful; the picker becomes a pinned stage step |
| Roadmap reel (easter egg) | Keep, restyle | Its content changes with the scope decision (7) |
| Per-page `PageHead` with kicker | Change | Section 4, kicker rule |
| Check scripts | Keep, extend | Add the checks in section 12 |

## 3. Visual direction

Product-led and quiet in manner, not in presence: the interface is large, well lit and in focus; the page around it is dark, cool and plain. Premium comes from scale, alignment, crisp captures, restrained colour and precise motion, not from effects.

| Element | Direction | Status |
| --- | --- | --- |
| Surface | Dark first (the application is dark). Neutrals tinted slightly blue, one hue throughout: proposal `oklch(0.14 0.012 255)` background, `0.19` raised, `0.26` line, text `0.97`, `0.78`, `0.62` at the same hue and chroma 0.008 to 0.015. Contrast of secondary text 4.5:1 or better, to be measured | Proposal, needs approval (D1) |
| Colour | The product's colour is its artwork. Inside the stage the real Media Atmosphere (tinted light from the current film) is captured by the app itself. Outside it no accent; links and the primary button are white. If the developer wants an accent, one hue at the same lightness band as the neutrals' hue, used for focus and the active navigation item only | D1 |
| Typography | Manrope kept. Body 400 at 1.0625 rem, line height 1.55; headings 600 to 650, line height 1.05 to 1.15, `clamp()` sizes; display for the Home headline only, maximum about 4.5 rem; tabular figures in tables and versions; `text-wrap: balance` on headings and `pretty` on paragraphs (both already set) | Partly implemented |
| Layout | A 12-column grid with a 96 rem maximum for text and tables, and a full-bleed product stage up to 120 rem. Text is left-aligned. Left padding larger than vertical padding in controls | Proposal |
| Shape and depth | The application's radii (8, 12, 16, 24). Depth by two or three stacked small shadows with a tinted colour, not one large black shadow (current `.shot` uses `0 50px 100px -40px rgba(0,0,0,.9)`) | Proposal |
| Imagery | Real captures only; one curated library (section 7); all captures from one build and one set of devices | Research required (recapture) |
| Iconography | None invented. Platform names as text; the mark and wordmark as today | Keep |
| Motion | Explanatory only: the exploded view and a handful of state changes. Press scale 0.97, enter scale from 0.97 and opacity from 0 for popovers and tooltips (not for sections) | Proposal |

## 4. Navigation

[R] Today: `Header` in `components.jsx`: lockup, six links (Features, Platforms, Sources, Docs, Roadmap, Beta), filled "Get Reflux", and under 62 rem a `<details>` sheet with the same six plus Releases, Support, Download. Active state: `NavLink` with the lit pill. Escape closes the sheet and returns focus. It works without script. The RC 1 audit called it acceptable ([DESIGN-DIRECTION.md](../../../verification/rc-1-part-5-website/DESIGN-DIRECTION.md)). It is the start, not the end.

### 4.1 Proposed structure

| Level | Items | Reason |
| --- | --- | --- |
| Brand | Lockup to `/` | Unchanged |
| Primary (always visible at 62 rem and up) | Features, Platforms, Sources, Docs | The four pages a visitor compares a player by |
| Secondary, one disclosure "More" | Releases, Roadmap, Support, Testing (named for the channel: "Beta" while a beta is the newest build, "Testing" afterwards, from `channelOf`) | Relevant to people already using it; takes four slots out of the bar |
| Action | "Get Reflux" (filled, one per page, same place on every page) | One CTA in the bar. The page body's CTAs repeat it, they do not compete |

Footer carries everything, grouped as now plus Privacy, License, Third-party notices, Security.

### 4.2 Behaviour

| Topic | Specification |
| --- | --- |
| Desktop dropdown | The disclosure navigation pattern: a `<button aria-expanded aria-controls>` toggling a list of links; not `role="menu"`. Opens on click or Enter/Space, not on hover alone; hover-intent may preview on a fine pointer after 120 ms but never be the only route. Escape closes and returns focus to the button; focus leaving closes it; a click outside closes it. Pattern to be read in full before implementation: W3C WAI-ARIA Authoring Practices, "Disclosure navigation menu" (not opened in this pass) |
| Without JavaScript | A native `<details>` for "More" and for the mobile sheet. The prerendered HTML already works that way for the sheet |
| Mobile | A full-height sheet, links grouped under the same two levels, the "Get Reflux" button pinned at its foot; 48 px rows; the page behind inert and not scrollable while open; closes on route change and Escape |
| Active state | `aria-current="page"` on the link; the visible state is the lit shape plus the application's leading bar, consistent with the docs rail. "More" is lit when one of its children is current |
| Documentation | Keeps its own rail (kept as built: search, groups, previous and next) |
| Page transitions | Keep React Router `viewTransition` for route changes; the shared bar gets `view-transition-name` so it does not animate. Reduced motion: no transition |
| Scroll | The bar stays fixed with glass (kept; `backdrop-filter` written unprefixed per WEBSITE.md); it gains a hairline only after scrolling, via the scroll-driven `animation-timeline: scroll()` with a class fallback |
| Cross-page consistency | One component, one data list (`nav.js`), read by the header, the sheet, the footer and the checks; a check fails when a route is in `routes.js` but in neither the navigation nor the footer |
| Accessibility | Skip link kept; landmark labels distinct ("Main", "Footer"); 44 px targets on touch; focus ring 2 px, 3 px offset (kept); the CTA is a link, not a button |

## 5. The exploded-view interface

### 5.1 Requirement

Introduce the complete interface; separate it into its components; highlight sidebar, navigation, artwork, media cards, metadata and player; explain each as the visitor scrolls; demonstrate real functionality; reassemble. Candidate subjects: library browsing, media details, playback, downloads, sources, profiles, search, personalisation. Never fictional functionality.

### 5.2 Can the real components be reused? Options compared

| Option | What it is | Fidelity | Drift risk | Size | CSP | Accessibility | Verdict |
| --- | --- | --- | --- | --- | --- | --- | --- |
| A. Layers exported from the JVM harness | The harness renders the real `RefluxApp` offscreen; export per-component images, assemble in HTML | Exact: pixels of the shipped UI | Low: regenerate from the same code; a CI drift check compares layer hashes | Images only: about 60 to 120 KB per layer in WebP; no runtime | No change | Text is real HTML beside the images; layers are decorative with one description | **Recommended** |
| B. Compose Multiplatform for Web (Wasm) | Run the actual Compose code in the browser on a canvas | Exact and interactive | None | Runtime and module not measured here; no figure was found (see below) | Needs `'wasm-unsafe-eval'` in `script-src` [O], weakening the strict policy; also the build and hosting of a Kotlin toolchain output in the site | Canvas: initial screen-reader support only, in the 1.9.0 release [T]; focus and text selection not equivalent to HTML | Rejected |
| C. HTML and CSS rebuild of the components | Re-draw rail, cards, player in React | Approximate | High: two implementations of every component; every UI change needs a website change | Small | No change | Good | Rejected for the stage; allowed only for the page's own chrome |
| D. Sprites or video of the whole screen | Pre-rendered frames or a video | Exact | Low | Video 1 to 3 MB per clip | `default-src` covers `media` | Video needs captions or text equivalent | Supplement only (decision 4) |

Facts behind B [O][T]: Compose for web based on Wasm moved to Beta in Compose Multiplatform 1.9.0 (JetBrains, "Compose Multiplatform 1.9.0: Compose for Web Beta"), with initial accessibility support and further accessibility work named as a priority; the page found through search was the JetBrains blog, `https://blog.jetbrains.com/kotlin/2025/09/compose-multiplatform-1-9-0-compose-for-web-beta/` (accessed 2026-12-13 as a search result; the page itself was not opened). The project uses Compose 1.12.1 ([R] `gradle/libs.versions.toml`); the official compatibility page ([O] `https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html`, accessed 2026-12-13, Compose 1.13.0 table) lists Web as "Browsers with WasmGC support" and gives no stability label, so the **current** status could not be established here. Bundle size: no measured figure found; none is claimed. `'wasm-unsafe-eval'`: MDN, `script-src` ([O] `https://developer.mozilla.org/docs/Web/HTTP/Headers/Content-Security-Policy/script-src`, accessed 2026-12-13): a page with a CSP blocks WebAssembly unless the keyword is present. Reflux's UI also depends on a `Platform` interface, library engine and playback that do not exist in a browser; a web build would need a demonstration backend, i.e. fiction. B is rejected on CSP, accessibility, payload and the fiction it requires, not on fidelity.

### 5.3 How layers can be rendered [R][I]

[R] `WebsiteShowcaseTest` ([source](../../../../ui/src/jvmTest/kotlin/dev/reflux/ui/WebsiteShowcaseTest.kt)) builds a `TestWorld` over the Blender films' artwork, renders `RefluxApp` through `screen(...)` in `Harness.kt` (`runDesktopComposeUiTest`, sizes 1440 x 900 at 2x for desktop, 960 x 540 at 2x for TV, 412 x 915 phone, 1164 x 777 tablet), and writes PNGs with `captureToImage()`. It runs only with `-Preflux.showcase=<dir>`, with the artwork in `<dir>/art`. It renders **whole screens**, not single composables. Production captures on Android emulators and the physical Fire TV also exist as LaunchFrame sources ([store-assets/release-1.0.0-rc.1/README.md](../../../../store-assets/release-1.0.0-rc.1/README.md): 32 captures, phone, two tablets, Google TV emulator, reused Fire TV).

How to obtain layers, in order of preference:

1. **Semantic-bounds crops of one full render (no production change).** Each component already carries semantics (test tags, text, roles). The harness reads `boundsInRoot` of the rail, hero, a row, a card, the metadata block, the versions list, the player controls, then crops the 2x render to those rectangles and applies the corner radius the design tokens define. Neighbouring components do not overlap on most screens, so crops are clean; what lies behind a component (the screen's background) is baked into its rectangle, which is exactly what the exploded stack needs. [I] Medium-high confidence.
2. **Artwork as its own layer.** The backdrop and poster are the source image files already in `<dir>/art`; the artwork layer is the file, cropped as the app crops it. The app's tint and scrim are a separate overlay crop of the hero with the artwork replaced by a neutral fixture. High confidence for the file, medium for the overlay.
3. **True transparent single-composable renders** (compose the rail alone on a transparent scene). Whether `captureToImage()` in `DesktopComposeUiTest` preserves alpha when no background is drawn is **not verified** here; the Compose scene API used for offscreen rendering (`ImageComposeScene`) is the other route. It would give real alpha for glass surfaces (the rail is translucent over content). Spike S1 settles it; the plan does not depend on it, because 1 and 2 suffice.
4. **Clips.** Frame sequences from the same harness (`mainClock` advance, 30 fps for 2 to 4 s) encoded to AV1 or H.264 WebM/MP4.

Limits: the glass rail and Media Atmosphere depend on what is behind them; a layer exported over a flat neutral is not identical to the assembled screen, and the assembled hero image must always be the true full render (steps 0 and 9), never a composite of layers.

Spike S1 (small, before Phase 3): render Home (desktop), Details (two versions), Movies (TV) and the player with a harness extension that writes the crops above with their rectangles in a JSON manifest; assemble by hand in a plain HTML page; judge fidelity, file sizes, and whether alpha works. Acceptance: the assembled layers match the full capture to within 1 px per edge, at most 900 KB for the home set.

### 5.4 Browser techniques

| Technique | Use | Support, source |
| --- | --- | --- |
| `position: sticky` stage inside a tall wrapper | Holds the stage while text steps scroll past | Long-established CSS, no source needed beyond MDN `position` |
| CSS scroll-driven animations: `animation-timeline: view()` / `scroll()`, named `view-timeline` on the wrapper, `animation-range` per step | Layers move in proportion to scroll, on the compositor, no script | MDN `animation-timeline/view`, accessed 2026-12-13: "Baseline 2026: Newly available", works across the latest browsers since October 2026; the page's compatibility table was not in the extracted text, so per-browser versions are not stated here. WebKit's guide ([T] `https://webkit.org/blog/17101/a-guide-to-scroll-driven-animations-with-just-css/`) states Safari 26 beta had them |
| `@supports (animation-timeline: view())` | Gate the scroll-driven version; everything else gets the fallback | Already used by `styles.css` (the `.cinema` fill) |
| IntersectionObserver | Fallback: sets `data-step` on the stage when a step's text crosses 50 % of the viewport; CSS transitions between the nine states | Supported broadly [I]; already used by `useReveal` |
| `transform` and `opacity` only | Compositor-only animation; no layout, no `filter`, no `box-shadow` animation | Project rule and web performance practice |
| `prefers-reduced-motion` | Static sequence | Already respected |
| `data-` attributes and classes, never `style` | The CSP has no `'unsafe-inline'` for styles, so no `style=` attributes in prerendered HTML and no React `style` props. Setting values through the CSSOM (`el.style.setProperty`) is not blocked by `style-src` [I] medium confidence: verify in S2 with the site's own `vercel.json` | [R] `vercel.json` |

Spike S2: a 200-line prototype (sticky wrapper, 3 layers, view-timeline, `data-step` fallback) served with the site's headers in headless Chromium: no CSP violation in the console, 60 fps on the performance trace, same final state in the fallback.

### 5.5 Architecture of the component

```
<section class="story">            wrapper, height: 9 screens, view-timeline
  <div class="story-stage">        position: sticky; top: 0; height: 100dvh
    <div class="stack">            perspective container, aspect-ratio of the capture
      <img class="layer layer-rail">  ... one per component, absolute, same coordinates
      ... artwork, cards, hero, metadata, player
    </div>
    <p class="story-tag"> </p>     the current component's name, set by CSS per step
  </div>
  <ol class="story-steps">         ordinary scrolling text, one <li> per step, 100vh each
```

Rules: every layer is positioned by the same coordinates in a CSS file generated from the manifest (`layers.css`, committed, produced by the exporter, so no numbers are typed by hand); each layer is a `<img>` with `width` and `height`; the steps are real headings and paragraphs, in the HTML without script; the stack carries one accessible description and is otherwise `aria-hidden` for the decorative copies; keyboard users scroll the page normally and nothing traps focus.

### 5.6 Storyboard

Desktop view (width 1200 px and up, motion allowed). "Available now" is what the harness can capture today from existing screens; "Needs capture" means the screen exists in the application but no website-grade capture exists yet; nothing in the second group is shown until captured from a build ([R] `store-assets/.../source-screenshots`, `DownloadsUiTest`, `SourcesUiTest`, `ProfilesUiTest`, `SearchDesignTest`, `HomeChoicesTest`).

| Step | Scroll (wrapper %) | Stage shows | Said (draft, plain, a sentence or two) | Asset | Mobile equivalent | Reduced motion and no script | Status |
| --- | --- | --- | --- | --- | --- | --- | --- |
| 0 Whole | 0 to 8 | The assembled Home on a desktop or tablet, sharp and large. Hero headline above | "Reflux, as it opens." | Full Home render (Coffee Run), desktop 2x | The phone's Home, full width | The same image, static | Available now (recapture on RC 1 build) |
| 1 Explode | 8 to 18 | Layers drift apart on the depth axis, 3 to 6 degrees of tilt, labels appear at their edges | "Five parts, each one the same on every screen size." Only claim after checking each is a distinct composable | All layers | The layers shown one at a time as step images | A static exploded diagram image, composed once from the manifest | Available now |
| 2 Navigation | 18 to 30 | Rail lifts out; second state: the collapsed icon rail; on touch, the bottom bar | "On a desktop, a sidebar. Start or a click shrinks it to icons. On a phone it is a bar at the foot; on a TV, the rail opens with Left" (from INPUT_MODEL.md, `inputs.jsx`) | Rail expanded, rail collapsed, bottom bar | Bottom bar layer | Three stills in sequence | Available now (collapsed rail from `movies-tv`/tablet captures; recapture together) |
| 3 Artwork | 30 to 40 | The hero's backdrop separates; its colour spills onto the area behind the stack | "The backdrop is the film's own artwork. Its colours tint the page you are on." Media Atmosphere is implemented | Artwork file, scrim overlay | Hero full width | Still | Available now |
| 4 Media cards | 40 to 50 | The Continue Watching row slides out; one card is highlighted with its progress line; focus ring state shown on a second card | "Posters and stills, with the place you stopped." | Row crop, focused card crop | Row at phone width | Still | Available now |
| 5 Metadata | 50 to 62 | A details page's title block lifts: year, runtime, 4K and HDR10 badges, versions list with "Recommended" | "Each version of a film says what it is and which one plays best here." (Versions and recommendation are implemented; see Home "Convergence") | Details render with two versions of an approved film (not Sintel) | Details phone | Still | Available now (recapture with the new library) |
| 6 Quick View | 62 to 72 | A card opens a Quick View over its row | "A closer look without leaving the row." (Menu on a remote, long press on a phone; right-click on desktop) | Quick View render, short clip | Phone Quick View | Still | Available now |
| 7 Player | 72 to 84 | The player's chrome separates: title, timeline, Speed and Info; the picture behind | "While a film plays the controls leave. Info lists what is being played and why." | Player chrome crop over a non-frightening frame; clip of the chrome leaving | Player landscape phone | Still | Available now (new frame, section 7) |
| 8 Reach beyond | 84 to 94 | Four small panels slide in beside the stack: Sources, Downloads, Profiles, Search; personalisation (Home layout, subtitle style, interface size) | One sentence each, from `docs` pages | Sources, Downloads, Profiles, Search, Home layout, Subtitle style | A vertical list of four stills | Stills | **Needs capture** for each; add a panel only when captured. Downloads exist on Android, Windows and Linux only (state it) |
| 9 Reassemble | 94 to 100 | Layers return to the whole; the CTA appears | "The same Reflux on the five platforms." Button "Get Reflux" | Full render again | Full image | Same | Available now |

Notes: step 8 is where the scope decision lands. A panel is added to the website only in the commit that follows the verified implementation of the feature in the product. The page must read correctly with steps 1 to 7 only.

### 5.7 Alternatives by context

| Context | Behaviour |
| --- | --- |
| Narrow screens (under 48 rem) or coarse pointer with small viewport | No pinned stage. Each step is a section: heading, sentence, its layer image at full width with a 2D offset shadow (layers "stacked" by CSS translate only). The assembled image at the start and end |
| Touch landscape or tablet | Pinned stage only if the viewport is at least 700 px tall; otherwise as above |
| `prefers-reduced-motion: reduce` | The narrow-screen presentation at all widths, plus one static exploded diagram |
| No JavaScript | The same: the sequence is the prerendered HTML; the scroll-driven enhancement is CSS and needs no script. IntersectionObserver is only the fallback for browsers without scroll timelines |
| Forced colours or high contrast | Same as reduced motion; images keep a visible 1 px outline |
| Print | Sequence, no stage |

### 5.8 Reference sites (technique only, not identity)

What could be established is limited: I fetched pages with `curl` on 2026-12-13 and counted elements in the served HTML. The count shows what the markup contains; it does not show how a scene is driven, because behaviour lives in external scripts and stylesheets that were not read. Findings are therefore low to medium confidence.

| Site [T] | Observed in the served HTML | Technique suggested |
| --- | --- | --- |
| `https://www.apple.com/airpods-pro/` | 15 `<video>`, 106 inline `<svg>`, one `data-anim-keyframe` attribute, 10 uses of "sticky", no `<canvas>` | Pinned scenes where a pre-rendered clip or sequence carries the exploded product, with a scroll-keyframe script |
| `https://www.apple.com/mac-pro/` | 1 `<video>`, 80 uses of "sticky", no `<canvas>` | Many sticky-pinned sections: text steps scroll while a stage holds |
| `https://linear.app/` | 155 inline `<svg>`, no `<video>` or `<canvas>`, no sticky mentioned in the HTML | Product interface drawn as markup or vector, not as video; no pinning in the initial HTML |
| `https://www.framer.com/` | 1 `<video>`, 307 `<svg>`, 4 "sticky" | Mixed: vector interface parts with occasional video |
| `https://nothing.tech/`, `https://teenage.engineering/products/op-1` | No video, canvas or sticky in HTML | Not determinable from the markup |

Lessons applied: pin a stage and let text scroll past (Apple-style); keep the component images as vector or high-resolution raster, not video, so text in them stays sharp (Linear-style); use video only where motion is the point. None of the five has anything to say about CSS `animation-timeline` in the initial HTML; it would be in stylesheets not read. Before Phase 4 the developer should look at the live pages in a browser, which this pass could not do usefully by text extraction.

### 5.9 Performance budget for the exploded view

| Item | Budget |
| --- | --- |
| Layers on Home | 8 to 10 images, each at most 90 KB (WebP or AVIF), total at most 900 KB, lazy: nothing below the hero loads before the wrapper is within 1.5 viewports; the assembled hero image is the LCP and at most 120 KB (1000 px variant under 48 rem) |
| Script | None added for the scroll-driven path; fallback at most 2 KB |
| Clips | At most 1.2 MB each, `preload="none"`, no autoplay outside the viewport, muted, with a poster; none on mobile data saver (`Save-Data`, if exposed) |
| Compositing | At most 10 promoted layers; `will-change: transform` set only while the wrapper is in view |
| Metrics (lab, mobile profile, Brotli) | LCP 2.5 s or less on Home; CLS 0; TBT 50 ms or less; no long task over 50 ms during a scripted scroll through the wrapper. Thresholds are web.dev's Core Web Vitals (LCP 2.5 s, INP 200 ms, CLS 0.1); not reopened in this pass |

## 6. Rules and exclusions applied to today's site

### 6.1 Design rules

Verdicts: Pass, Partly, Fail, Not used (missing but wanted), Not applicable. Evidence is from `website/src/styles.css` and the pages, read 2026-12-13.

| Rule | Verdict | Evidence and change |
| --- | --- | --- |
| Paragraphs left-aligned | Partly | Everything is left-aligned except `.closing` (`text-align: center`, line 337) and `.roadmap-close` (line 583). Make them left or keep as a deliberate one-off |
| Body regular, not everything bold | Partly | Body 400. `strong` 700, buttons 700, `.more` 650, kickers 600; headings 650. Reduce buttons and links to 600 |
| Tighter headline line height | Pass | h1 1.08, display 1.04, h2 1.15 |
| Room for descenders | Research required | At 1.04 the display line may clip descenders only if an ancestor has `overflow: hidden`; not measured. Add a layout check on the Home h1 |
| Text-box trim where supported | Missing | No `text-box` property anywhere. Add `text-box: trim-both cap alphabetic` under `@supports`; support must be read from MDN before use |
| Underline offset | Pass | `text-underline-offset: 0.22em`, 1 px thickness (line 78) |
| Line height zero for decorative subtags | Not applicable | There are no decorative subtags today; apply if the exploded view's labels need it |
| `clamp()` headline sizes | Pass | 51 `clamp()` uses; the scale in `:root` |
| Small caps for loud acronyms | Missing | HDR10, HEVC, SMB, WebDAV, DTS and others are set in full caps in running text. Whether Manrope carries a small-caps feature was not checked (the check needs the font's feature list); if not, set acronyms at 0.92 em with slight tracking |
| Curly quotes | Pass in copy | `’` and `“ ”` in `Home.jsx` and `docs`; no automated check. Add a check that fails on a straight quote in text nodes |
| Hyphenation in narrow columns | Missing | No `hyphens`. Add `hyphens: auto` with `lang` on `html` for tables-as-lists and docs |
| Line clamp | Missing | No `line-clamp`. Use for release-note summaries and docs search results |
| Baseline alignment | Research required | Rows use `align-items: center`; baselines of mixed-size text (version and date, name and size) were not audited |
| Stack spacing related to the smaller text | Research required | Gaps are in rem tokens; not tied to the small text's size |
| Sentence case | Pass | Rule written in WEBSITE.md; titles in `routes.js` |
| More horizontal than vertical padding | Pass | `.button` `padding: 0 1.4rem`, min-height 2.9 rem |
| More space above headings than below | Partly | Chapter heads are spaced from the previous chapter by `--chapter`; inside prose pages the heading margins were not audited |
| Not everything in cards | Pass, with a cost | No cards at all (WEBSITE.md); result is monotony (section 2.2). Allow surfaces where the application has one |
| Empty states with CTA | Partly | Docs search: "Nothing in the documentation matches ... Support" (`Docs.jsx`). Download without a record, Releases without notes: states exist, CTAs to be checked |
| Landing CTAs significantly larger | Partly | `.button.big` is 54 px against 46 px; 17 percent larger. Make hero and closing CTAs about 1.4x with larger text |
| Neutrals tinted blue, not pure grey | Partly | `#0a0a0b` has a 1-unit blue lead; `#b6b6bd` is bluer. Move to one tinted scale (section 3) |
| Consistent hue | Not applicable | No hue today. Applies once D1 is decided |
| Tinted text on colour | Not applicable | No coloured backgrounds. Applies inside any tinted stage |
| Layered small shadows | Fail | `.shot`: one shadow `0 50px 100px -40px` at 0.9 black; hero phone the same. Use three layers |
| Button text about half the button height | Fail | 15.7 px text in a 46 px button is 0.34. Raise to 17 to 18 px in a 44 to 48 px control, 20 px in the large one |
| No "Submit" | Pass | No occurrence in `website/src` |
| Numbers right-aligned in tables | Partly | `tabular-nums` on release heads and status; `.matrix` cells left-aligned; Download sizes and checksums not right-aligned. Right-align size and count columns |
| Scale from 0.97 and press to 0.97 | Fail | `.button:active { opacity: 0.75 }`; reveal uses `scale(0.94)` and `0.985`. Press: `scale(0.97)`; enter: from 0.97 with opacity |
| Tooltips | Not used | None. Needed for icon-only controls in the reel and the exploded view's markers |
| Accordions | Pass | Native `<details>` in the FAQ and docs groups; add a height transition only with `interpolate-size` where supported |
| Carousels resisting beyond bounds | Not applicable | There is no carousel; if the exploded view gets a jump bar, it clamps |

### 6.2 Anti-patterns

| Anti-pattern | Verdict | Evidence and change |
| --- | --- | --- |
| Arrows on every button | Partly present | Buttons have none. `.more::after` adds a chevron to every text link (`styles.css` line 101). Keep only on "next" style links |
| Little dots between words | Present, limited | `·` in meta lines ("2010 · 15m" is the app's own, captured), "Beta 0.9.0-beta.3 · testing now" kicker, footer fine print, reel hints. Remove from site copy; the captures keep the app's own |
| Eyebrows above every headline | Partly | `PageHead` shows a kicker above every page title (`components.jsx` line 164); Home chapters have none. Drop kickers except on release status |
| One italic word in a headline | Pass | No italics in `website/src` |
| Sparkle icons | Pass | None |
| Everything in a card | Pass | No cards |
| The word "quiet" | Fail (copy), Pass (headlines) | One occurrence in copy: Features, "Both can be quiet" (`Features.jsx` line 111). The CSS utility `.quiet` is a class name, visible to nobody; rename to `.muted` |
| Numbered sections | Pass | None; roadmap versions are versions |
| Pulsing green dots | Pass | No status colour |
| Blurry glows behind the hero | **Present** | `Light`: a 1 KB artwork image blurred to colour (`light-*.webp`), 56 to 80 rem tall, opacity 0.4 to 0.65, behind the hero, chapters and closing. It is an ambient glow, behind text, not tied to anything on screen. **Judgement: remove it as page decoration.** Keep the idea only inside the product stage, where the application itself draws Media Atmosphere and the capture shows it truthfully |
| Instrument Serif | Pass | Manrope only |
| Coloured left borders | Present | `.callout` (3 px left border, line 525) and `.review` (2 px, line 449) in docs. Replace with a tinted block with no border, or an inline label |
| Three icon cards in a row | Pass | No icons, no cards |
| Pills above headlines | Pass | The status is a plain line, not a pill; keep it that way |
| The word "real" as a copy pattern | Present | "real screens" (`Features.jsx` line 6), "real devices" (Home, Platforms three times). Say "physical" where a device is meant ("seen on physical devices") and delete the others |
| Made-up statistics | Pass | None; figures come from release data |
| Two-word sentences | Present | "No account. No analytics. No ads." (privacy chapter, set at display size), "Open a folder. Press Play." (closing). Rewrite as one sentence each; the three facts can be a plain list |
| Sections fading on scroll | **Present** | `[data-reveal]` applies opacity 0 and a 20 px rise to chapter heads, lists, tables, the input table, the closing (`styles.css` line 690). **Judgement: remove.** Arrival fades explain nothing and delay reading. Keep scroll-linked motion only in the exploded view, and the one state change that carries meaning (the converging copies, if kept) |
| Dithering | Pass | None |

## 7. Imagery

### 7.1 What is in use, per file [R]

Captures are in `website/public/showcase/` ([make-showcase.py](../../../../website/scripts/make-showcase.py) produces them from LaunchFrame sources). Verdicts: keep, recrop, replace.

| File | Content | Where used | Verdict | Reason |
| --- | --- | --- | --- | --- |
| `home-tablet`, `home-tablet-1000` | Home with Coffee Run hero; Cosmos Laundromat and Sprite Fright cards | Home hero | **Keep** (recapture on the RC 1 build with the new library) | Warm, soft, coherent; the best frame on the site |
| `home-phone` | Same Home, phone | Home hero | Keep | As above |
| `home-desktop` | Home on Windows, Beta 1's | Platforms, Home | Recapture | Stale, Beta 1; same Coffee Run frame is fine |
| `details-desktop` | Sintel's page, creature poster, two versions | Home "Convergence", Features | **Replace** | Poster is a monster; use the same layout with another film that has two versions |
| `details-tablet` | Sprite Fright details | Features | Keep as secondary | Colourful poster; the red horror lettering and the "Horror" genre tag are the only concern. Not for hero positions |
| `details-phone` | Sintel with a full-bleed dragon eye behind the title | Features | **Replace** | The largest and most frightening image on the site |
| `poster-sintel` | The poster, 360 px wide, twice (the two copies) | Home | **Replace** | Same reason; the "two copies" device needs any poster |
| `movies-tv`, `movies-tablet` | Grid of seven posters including Sintel, Elephants Dream (cropped "um"), Big Buck Bunny (white poster) | Home screen picker, Platforms | **Recrop and replace** | Sintel and Elephants Dream out; Big Buck Bunny's white poster breaks the dark grid; a curated library fixes all three |
| `quickview-tv`, `quickview-phone` | Quick View over Sintel's poster | Home | **Replace** (re-shoot on another title) | The Quick View is good; its subject is not |
| `player-tv` | Elephants Dream, a man's face filling the screen | Home playback | **Replace** | Faces filling the frame; the developer's objection |
| `focus-tv`, `home-firetv` | Physical Fire TV Stick captures, Beta 3 | Screen picker | Keep until recapture on the physical stick | Real provenance; refresh with the new library |
| `keyboard-tv` | Beta 2 on-screen keyboard | Gated out once Beta 3 is out | Replace | Stale |
| `miniplayer-phone` | Elephants Dream mini-player | Features | Replace | Face frame |
| `light-*.webp` (5) | Blurred artwork for `Light` | Section backgrounds | Remove | Section 6.2 |

### 7.2 Candidate library and licences

Blender Studio's terms page states: "Unless notified otherwise, all digital content (webpages, video, artwork, 3D data) is available under the Creative Commons Attribution 4.0", with logos and trademarks excluded ([O] `https://studio.blender.org/terms-and-conditions/`, accessed 2026-12-13). The film pages on `studio.blender.org` opened (HTTP 200) but state no per-film licence in their text; the catalogue page (`/films/`) returned 403 to the automated request. The per-asset record the site uses today is the Wikimedia Commons file page ([R] `website/src/showcase.json`, `artwork`), and the Commons licence for each candidate was read through the Commons API on 2026-12-13 (`https://commons.wikimedia.org/w/api.php`, imageinfo extmetadata). Licences below are **Commons' record for the named file**, to be confirmed against the Studio page for each film before use.

| Film | What is verified | Fit | Verdict |
| --- | --- | --- | --- |
| Tears of Steel (2012) | Stills "Tears of Steel frame 00 1c" and others, 3840 x 1600, CC BY 3.0 on Commons; poster already on the site as CC BY 3.0 | Cool grey and orange, strong composition; the developer finds it the more appealing; contains robots and soldiers | Keep, preferred hero film for the player and details |
| Coffee Run (2020) | Screenshots 1920 x 804, CC BY 4.0 | Warm, flat, graphic; soothing | Keep, lead film |
| Cosmos Laundromat (2015) | Poster CC BY 4.0 (on the site); Commons thumbnail file CC BY 3.0 | Saturated colour; abstract | Keep (poster and one still) |
| Spring (2019) | Commons stills: "Closing title card" CC BY 4.0, "Blender Open Movie - Spring (2019)" CC0, concept art CC BY 4.0 | Pastoral, green and gold | Candidate; **a poster was not found**, use a still recropped; licence of the exact still to be read |
| Glass Half (2021) | Six 3840 x 2160 screenshots, CC BY 4.0 | Flat, bright, graphic art direction | Candidate, strong |
| Caminandes 3: Llamigos (2013) | Cover thumbnail and stills 1920 x 1080, CC BY 4.0; the film file CC BY 3.0 | Friendly animals, snow and sun | Candidate; verify which Caminandes episode's stills are used |
| Wing It! (2023) | Full film on Commons CC BY 4.0; no still found in the search | Cartoon, bright | Research required (stills) |
| Charge (2022), Hero (2022), Agent 327 (2017), Sprite Fright (2021) | Film pages open; no Commons still found with a verified licence in the search; Sprite Fright's poster is on the site as CC BY 4.0 | Charge and Agent 327 are darker; Sprite Fright is horror-comedy | Research required, lower priority |
| Sintel, Elephants Dream, Big Buck Bunny | Already on the site with CC BY 3.0, 2.5, 3.0 | Frightening, face-heavy and awkward as above | Out of hero, detail and player positions. They may remain in a library grid only if the developer wants the three most famous titles; recommended: drop |

Open licence terms that apply to every Blender item: attribution is required; changes must be indicated (a portrait crop of a landscape still is a change, so the third-party page's "unchanged" sentence must be reworded); logos and trademarks on posters are not covered ([R] `Legal.jsx`, artwork section). The posters in a Reflux library are what the metadata source supplies; a cropped still standing in for a poster is a fixture choice and has to be said in the credits, not hidden.

Other sources, with their terms:

| Source | Terms [O] | Fit |
| --- | --- | --- |
| NASA images and video | "generally are not subject to copyright in the United States"; the NASA insignia and identifiers are not in the public domain; no suggestion of endorsement; identifiable people may need permission; some images belong to third parties and are marked (`https://www.nasa.gov/nasa-brand-center/images-and-media/`, accessed 2026-12-13) | Soothing and colourful (nebulae, Earth); but a nebula "film" in a Reflux library is a fixture that looks like a feature, and NASA credit lines must not imply endorsement. Secondary, for a documentaries row only if the developer likes it |
| Pexels | Free to use and modify, attribution not required; not allowed: selling unaltered copies, redistributing on other stock or wallpaper platforms, showing identifiable people in a bad light, implying endorsement, use in a trademark (`https://www.pexels.com/license/`, accessed 2026-12-13) | A different licence from Creative Commons: no attribution record in the same form, and the stock-footage look does not match the Blender set. Not recommended; one library, one licence family keeps the credits page simple |

Criteria used to rank: attractive; soothing; strong coherent colour; high-quality crops at 3840 px; not frightening; consistent art direction; licensed for use with attribution; poster or still available. Target library for the new captures: Tears of Steel, Coffee Run, Cosmos Laundromat, Glass Half, Spring, Caminandes 3, plus one of Sprite Fright and Charge if the developer approves. Fixtures live in `WebsiteShowcaseTest.films`; captions say they are Blender open films, as today.

**Provenance rule kept:** no illustration, no mock-up, no AI-made image; every picture is a Reflux capture of a build, with the device or emulator named beside it where it could be mistaken.

## 8. Page architecture

### 8.1 How the requested pages map to today's routes

| Requested | Today | Plan |
| --- | --- | --- |
| Home | `/` | Rebuilt around the exploded view |
| Features | `/features` | Index plus per-topic pages |
| Platforms and compatibility | `/platforms` | Index plus per-platform pages |
| Sources | `/sources`, `/docs/sources` | Index plus per-source pages; docs page stays the how-to |
| Downloads and testing | `/download`, `/testing` | Keep both; the testing page changes role after 15 December |
| Documentation | `/docs`, 12 pages | Keep; restyle; `/docs` search kept |
| Changelog and releases | `/releases` | Keep |
| FAQ and troubleshooting | `/docs/troubleshooting`, FAQ on Home | One canonical page; `/faq` redirects to it |
| Support and feedback | `/support` | Keep |
| Privacy | `/privacy` | Keep |
| Terms and EULA | `/license`; `/terms` redirects | Keep. Reflux is GPL software and has no end-user agreement to present; no EULA page unless the developer decides otherwise |
| Third-party notices | `/legal/third-party` | Keep; the artwork credits table grows with the new library |

### 8.2 Every route

| Route | Purpose | Verdict | Change |
| --- | --- | --- | --- |
| `/` | Say what Reflux is; show the interface; route to Download | Rebuild | Hero, exploded view (section 5), sources strip, privacy statement, download chooser, FAQ digest. Drop section reveals; fix copy per 6.2 |
| `/features` | What Reflux does | Rebuild as index | One screen of the whole feature list with links to topic pages |
| `/features/library` | One library from every source, versions, Identify | New | Reuse storyboard steps 3 to 5 |
| `/features/playback` | The player, what plays, subtitles, HDR | New | Step 7 plus the format table now on Home |
| `/features/input` | Remote, controller, keyboard, touch | New | `inputs.jsx` table, Quick View and keyboard captures |
| `/features/downloads` | Offline on Android, Windows, Linux | New, **gated** | Only when a Downloads capture from the verified build exists |
| `/features/profiles` | Profiles, PIN, per-profile settings | New, gated | Same |
| `/features/personalisation` | Home layout, subtitle style, interface size | New, gated | Same; none of these shown before captured |
| `/platforms` | Where it runs and what plays | Rebuild as index | Table kept (it is accurate) with links |
| `/platforms/<windows, linux, android, android-tv, fire-tv>` | One page each: install, needs, capture, known limits | New | Content from `docs/install/*` and `Platforms.jsx`; Linux page carries the package matrix from [LINUX-PACKAGES.md](../../../release/LINUX-PACKAGES.md) |
| `/sources` | Source kinds | Rebuild as index | Anchors become routes |
| `/sources/<folders, jellyfin, plex, smb, webdav>` | What each needs and does | New | From `sources.js` and `docs/sources`; same facts, one place (`sources.js`) |
| `/download` | Get a build with checksums | Keep, restyle | Data flow unchanged; large CTA hierarchy; per-platform rows |
| `/testing` | The beta, joining, reporting, timeline | Keep, change role | Becomes "Testing" (the programme page for beta and candidate); link from the "More" menu; after 1.0 shrinks into Support |
| `/docs`, `/docs/*` (12) | Install and use | Keep, restyle | Paths never change (WEBSITE.md rule); `.callout` restyled |
| `/releases` | Changelog | Keep | Line-clamped summaries, version anchors |
| `/roadmap` | Where Reflux is going | **Rewrite in the first implementation commit** | One 1.0 stage with the former 1.1 to 1.5 content as its scope; 2.0 as exploration. Change `src/roadmap.js`, the route description in `routes.js` ("the plans for 1.1 to 1.4, and the directions explored for 1.5 and 2.0"), `check-roadmap.mjs` if it asserts stages, and [docs/ROADMAP.md](../../../ROADMAP.md), in one commit |
| `/support` | Help and feedback | Keep | Add a short "About the project" section if D3 is yes |
| `/privacy` | What is kept and sent | Keep, restyle | Statement set as a sentence, not a poster |
| `/license` | GPL notice and licence | Keep | `/terms` redirect stays |
| `/legal/third-party` | Notices and artwork credits | Keep | Credits table regenerated from the new `showcase.json` |
| `/security` | Reporting and verifying | Keep | |
| `/faq` | Findability | New redirect | To `/docs/troubleshooting`, permanent |
| `/beta` | Old address | Keep redirect | To `/testing` |
| `/404` | Not found | Restyle | Add links to the three main routes |

All new routes go into `routes.js` once; `prerender.mjs`, the sitemap and `check-dist` read it. Gated routes carry a `since` rule (like the roadmap's) so they exist only when the feature record says it shipped.

## 9. Phases

The ten phases below are one workstream, independent of the product's stages.

| # | Phase | Objective | Inputs | Outputs | Acceptance | Depends on |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | Information architecture and content strategy | Fix the route set, navigation and what each page must prove | This plan, WEBSITE.md, product's feature status | `nav.js`, route table, a content inventory with each claim tied to evidence, copy rules (sentence case, no "real", no staccato) | Every route has a purpose, a claim source; check fails if a route is absent from nav or footer | D2, D3, D4 |
| 2 | Visual identity and design system | Replace the palette, type scale, spacing, shadows and components | Section 3, rules table 6.1 | Tokens in `styles.css`, a components page (not public) rendering every component in light of the rules; `check-layout` extended | Rules table has no Fail; contrast 4.5:1 for body and secondary text measured | D1; Phase 1 |
| 3 | Homepage and product presentation | Rebuild Home and the product captures | Spike S1, new library, captures | Home without exploded view, new hero stage, source strip, chooser; recaptured set (RC 1 build, new library) | Lighthouse mobile LCP 2.5 s or less; imagery table has no Replace left; credits updated | Phase 2; S1; imagery decision |
| 4 | Exploded view and scrollytelling | Build the component and the storyboard | Section 5, layer exporter | `story` component, layer exporter in the harness, manifest and `layers.css`, fallback, static diagram | Spike S2 criteria met; steps 0 to 7 work in Chromium, Firefox and Safari with scroll timelines or the fallback; no CSP violation; no layout shift | Phase 3; D5 |
| 5 | Feature pages | Per-topic pages with captured proof | Product status, captures | `/features/*` pages that exist for implemented features only | Each claim links to a verified capture or documentation; gated pages absent until a record | Phase 4 |
| 6 | Platform and source pages | Per-platform and per-source pages | `docs/install`, `Platforms.jsx`, `sources.js` | `/platforms/*`, `/sources/*` | The facts equal the current pages (diff test); Linux package matrix matches LINUX-PACKAGES.md | Phase 5 |
| 7 | Downloads, releases and documentation | Restyle the data-driven pages | `release-data` records | Download, Testing, Releases, Docs in the new system; search results line-clamped | Existing `check-dist` and `npm test` pass unchanged; Download shows nothing a record lacks | Phase 2 |
| 8 | Responsive and accessibility | Verify every page at seven sizes and for assistive technology | Check scripts | Navigation behaviour tests, keyboard walk, screen-reader pass (NVDA and VoiceOver or TalkBack) recorded in VERIFICATION.md with the environment | `check-a11y-basics` and `check-layout` pass; screen-reader pass done by automated or simulated means only if a person is not available, stated as such; no sideways scroll at 320 px | Phases 3 to 7 |
| 9 | Performance and animation | Meet the budget; tune motion | Section 5.9 | Measured Lighthouse (mobile, desktop) for the main pages; a scroll-trace in headless Chromium | Budget met or every miss written down; reduced-motion and no-script states screenshot-compared | Phase 8 |
| 10 | Final content, imagery and launch validation | Final copy, captures, licences, redirects, rehearsal | All | Release candidate site on a Vercel preview, `docs/verification` record, WEBSITE.md updated | All checks green; credits equal the files in `public/showcase`; developer approves; deployment only on the developer's instruction | All |

## 10. Acceptance criteria for the redesign

1. The home page shows the complete Reflux interface, separates it into at least six components, and explains each in words, with every picture a capture of a real build.
2. No feature is shown that is not implemented and listed in the release's capture record.
3. The site has no `style` attribute and no new `'unsafe-inline'`/`'unsafe-eval'`/`'wasm-unsafe-eval'`; the CSP in `vercel.json` is unchanged or stricter.
4. With script off, and with reduced motion on, every page reads in order and every component is visible as a still.
5. The imagery table has no remaining Replace; each file has a credit.
6. Rules table 6.1 has no Fail; table 6.2 has no Present or Fail.
7. Lab metrics are within section 5.9 on Home, Features, Download; CLS 0.
8. Navigation passes a keyboard and screen-reader walk; the CTA is in the same place on every page.
9. `npm test`, `build`, `check-dist`, `check-links`, `check-layout --screenshots`, `check-roadmap` and `check-a11y-basics` pass.
10. `roadmap.js` and ROADMAP.md agree; no page mentions 1.1 to 1.5 as separate versions.

## 11. Risks

| Risk | Likelihood | Mitigation |
| --- | --- | --- |
| Layer exports from semantic bounds are not clean (translucent rail over content, rounded clipping) | Medium | S1; fall back to rectangular crops with the rail over a neutral; never composite the whole picture |
| Scroll-driven animation misbehaves in one browser | Medium | Fallback state machine; test in Chromium, Firefox and WebKit through Playwright; support table checked against MDN before Phase 4 |
| Exploded-view assets break the budget | Medium | Per-layer limits; AVIF with WebP fallback; fewer layers |
| Pages claim a V1.x feature before it ships | Medium | Gating by record; a check that every storyboard step names its capture |
| Blender licences differ by file or the Studio page says otherwise | Medium | Read each page and file before capture; keep the credits table generated and checked against `public/showcase` |
| A colour decision is rejected after Phase 2 | Medium | All colour in tokens; one file |
| The redesign stalls the release path | Low | Independent branch; the data pipeline and CSP are untouched |
| Cropped stills used as posters mislead | Low | Credits say "cropped"; captions say fixtures are the Blender films |
| Mobile gets a weaker presentation than desktop | Medium | The sequence is designed first; the stage is the enhancement |

## 12. Checks to add

Navigation list equals routes; no straight quotes in text nodes; no `style` attribute in `dist/*.html`; every `public/showcase` file listed in `showcase.json` with a credit; every storyboard step names a capture that exists; a reduced-motion screenshot of every page equal to the no-script one; the banned-words list for copy (see 6.2) run over page text.

## 13. Pending decisions for the developer

| ID | Decision | Recommendation |
| --- | --- | --- |
| D1 | Accent colour and tinted neutrals | Tint the neutrals; no accent unless the active navigation item needs one |
| D2 | Navigation: four primary links and a "More" disclosure | Yes |
| D3 | An About page | No; a short project section on Support (the RC 1 direction stands) |
| D4 | Per-topic feature, platform and source pages | Yes, gated by evidence |
| D5 | Exploded view on Home versus its own route | On Home, as the main section |
| D6 | Light theme | Not now; the product is dark |
| D7 | Which films: keep any of Sintel, Elephants Dream, Big Buck Bunny in grids | Drop all three; use section 7's set |
| D8 | Cropped stills as posters where no poster exists | Yes, credited as cropped |
| D9 | Clips (section 5.3, 4) | Yes, at most three, on demand |
| D10 | A site EULA | No |
| D11 | Whether `/testing` keeps its name after the beta | Keep the route; rename the label by channel |

## 14. Spikes before implementation

| Spike | Question | Done when |
| --- | --- | --- |
| S1 | Are semantic-bounds layers good enough? Does `captureToImage` keep alpha? | Section 5.3 acceptance |
| S2 | Does a sticky and view-timeline stage run under the site's CSP with a working fallback? | Section 5.4 acceptance |
| S3 | Which of the candidate films have a poster or a stills set with a verified licence on the Studio page | A table of file, page URL, licence, size |
| S4 | Per-browser versions for scroll-driven animations from MDN's compatibility table | Table in the Phase 4 notes |

## 15. Sources

| Ref | Source | Accessed |
| --- | --- | --- |
| [R] | `docs/release/WEBSITE.md`; `docs/verification/rc-1-part-5-website/{DESIGN-AUDIT,DESIGN-DIRECTION,RESULTS}.md`; `website/src/**`; `website/vercel.json`; `ui/src/jvmTest/kotlin/dev/reflux/ui/{WebsiteShowcaseTest,Harness}.kt`; `store-assets/release-1.0.0-rc.1/README.md`; `docs/release/THIRD-PARTY.md` | 2026-12-13 |
| [O] | https://developer.mozilla.org/en-US/docs/Web/CSS/animation-timeline/view (Baseline 2026, newly available; table not read) | 2026-12-13 |
| [O] | https://developer.mozilla.org/docs/Web/HTTP/Headers/Content-Security-Policy/script-src (`'wasm-unsafe-eval'`: seen as a search result) | 2026-12-13 |
| [O] | https://kotlinlang.org/docs/multiplatform/compose-compatibility-and-versioning.html (Web: browsers with WasmGC support, no stability label) | 2026-12-13 |
| [O] | https://studio.blender.org/terms-and-conditions/ (CC BY 4.0 unless notified otherwise) | 2026-12-13 |
| [O] | https://studio.blender.org/films/{spring,charge,sprite-fright,wing-it,hero,glass-half,coffee-run,cosmos-laundromat,agent-327,sintel,tears-of-steel,big-buck-bunny,elephants-dream}/ (open, no per-film licence text found); `/films/` and `/about/licensing/` returned 403 | 2026-12-13 |
| [O] | https://commons.wikimedia.org/w/api.php (imageinfo, licence per file for Tears of Steel, Coffee Run, Cosmos Laundromat, Spring, Glass Half, Caminandes 3, Wing It) | 2026-12-13 |
| [O] | https://www.nasa.gov/nasa-brand-center/images-and-media/ | 2026-12-13 |
| [O] | https://www.pexels.com/license/ | 2026-12-13 |
| [T] | https://blog.jetbrains.com/kotlin/2025/09/compose-multiplatform-1-9-0-compose-for-web-beta/ (via search result: Beta, initial accessibility, canvas overlay caveat; page not opened) | 2026-12-13 |
| [T] | https://webkit.org/blog/17101/a-guide-to-scroll-driven-animations-with-just-css/ (Safari 26 beta) | 2026-12-13 |
| [T] | https://www.apple.com/airpods-pro/, https://www.apple.com/mac-pro/, https://linear.app/, https://www.framer.com/, https://nothing.tech/, https://teenage.engineering/products/op-1 (markup counts only) | 2026-12-13 |
| [T] | https://reflux.rsxdevelops.dev/ (headers, HTML and asset sizes) | 2026-12-13 |

Not established in this pass: the current stability label of Compose for Web in Compose 1.12 or 1.13; per-browser versions for scroll-driven animations; whether `captureToImage` preserves alpha; per-film licence text on the Blender Studio film pages; stills or posters with verified licences for Charge, Hero, Wing It! and Agent 327; browser rendering of the reference sites; Manrope's small-caps feature; a screen-reader run.

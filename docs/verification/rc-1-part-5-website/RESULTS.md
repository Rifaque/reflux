# Website redesign: results (RC 1 Part 5, Phase 2, A to D)

Date: 2026-12-10. Branch `rc-1`, nothing committed, pushed or deployed. Environment for everything below: Windows 11 development machine (physical), Node 22.14, Chromium via Playwright 1.64.1, Lighthouse 12.8.2 (from `npx`, nothing installed). No emulator or device was involved. The design is a **proposal awaiting the developer's review** ([DESIGN-DIRECTION.md](DESIGN-DIRECTION.md)); the audit is [DESIGN-AUDIT.md](DESIGN-AUDIT.md).

## What changed, per page

| Page | Change | Before / after (1440 wide unless stated) |
| --- | --- | --- |
| Every page | Compact type scale and weight (`--display`, `--h1`, `--h2`, `--h3`, `--lead` in `src/styles.css`), tighter chapter and page-head spacing, shorter line lengths, quieter hero light, smaller mobile menu type, footer publisher label's contrast fixed | see below |
| Home `/` | Hero recomposed (text, then actions, then the product, all left-aligned); library chapter and privacy statement aligned with the rest; sources index, facts and "follows you" headings reduced; closing section reduced; hero picture has a 1000 px variant for narrow screens; Get Reflux section's text says "the beta and a release candidate" | home full page 14,215 px to 11,808 px at 1440; 13,995 to 13,096 px at 390. [before](audit/before-local/home-1440.jpg), [after](audit/after-local/home-1440.jpg); [before 390](audit/before-local/home-390.jpg), [after 390](audit/after-local/home-390.jpg); [1920 before](audit/before-local/home-1920.jpg), [after](audit/after-local/home-1920.jpg); [360 before](audit/before-local/home-360.jpg), [after](audit/after-local/home-360.jpg) |
| Features `/features` | Scale only (every claim re-read against ROADMAP.md's "What Reflux does today"; none changed) | 8,140 to 7,774 px. [before](audit/before-local/features-1440.jpg), [after](audit/after-local/features-1440.jpg) |
| Platforms `/platforms` | "closed beta until 1.0" to "closed testing until 1.0" (Google Play) and "testing by invitation" (Amazon); "the current beta/release" named by channel | [before](audit/before-local/platforms-1440.jpg), [after](audit/after-local/platforms-1440.jpg) |
| Download `/download` | Lead text by channel (beta, release candidate, release), "Before and after" renamed "Before you install", "Closed test" and "Live App Testing, by invitation" in the store rows; **data flow unchanged** (records and `release/stores.json` only) | 2,741 to 2,599 px. [before](audit/before-local/download-1440.jpg), [after](audit/after-local/download-1440.jpg); [390 before](audit/before-local/download-390.jpg), [after](audit/after-local/download-390.jpg); [1920 before](audit/before-local/download-1920.jpg), [after](audit/after-local/download-1920.jpg) |
| Testing `/testing` | Opening no longer says the build "is being tested from 17 to 15 December"; it states the season, the newest build, and that a release candidate is next and not out yet (`rc1Out` removes that sentence once the record exists); timeline's release-candidate step names 1.0.0-rc.1 and says "Not out yet" | 5,588 to 5,449 px. [before](audit/before-local/testing-1440.jpg), [after](audit/after-local/testing-1440.jpg) |
| Documentation | Scale only; the `.deb` and installer text were already record-gated | [before](audit/before-local/docs-1440.jpg), [after](audit/after-local/docs-1440.jpg) |
| Releases | "The current beta" named by channel | [before](audit/before-local/releases-1440.jpg) (cropped), [after](audit/after-local/releases-1440.jpg) |
| Roadmap `/roadmap` | Version numerals and stage titles reduced; RC 1 wording (below) | 5,845 to 5,454 px. [before](audit/before-local/roadmap-1440.jpg), [after](audit/after-local/roadmap-1440.jpg) |
| Bar, footer | Status line and footer say "beta" or "a release candidate" from the record's version, never from a typed word | |
| About | **No page added** (recommendation and reasons in DESIGN-DIRECTION.md) | |

Not changed: routes, titles, descriptions, sitemap, security headers, the release data pipeline (`scripts/release-data.mjs`, `release-lib.mjs`), `release/published/*.json`, `release/stores.json`. No `1.0.0-rc.1` record was invented: with none, nothing for it appears (`check-dist` reads `download.html` against the data and passes).

## The exact `roadmap.js` change (ROADMAP.md must change in the same commit)

RC 1 stage, `summary`:

- Before: `The release candidate, in two parts: settle every known issue, then polish the experience on every screen.`
- After: `The release candidate: every known issue settled and every screen polished. Most of that work is done; what remains is Linux checks, this website and the store listings, and then the build is published.`

The five `items` and the stage's `status: 'planned'` are unchanged. The sentence says "most of that work is done" because Parts 1 to 4 are complete and Part 5 is open; it names no part numbers. If the developer prefers different wording, that line is the only place. `node scripts/check-roadmap.mjs` passes with it (the check does not read ROADMAP.md's text).

Not done, for the lead or Phase 3: when `1.0.0-rc.1.json` is published, RC 1's status (`planned`) and Beta 3's (`current`) in `roadmap.js` will both be stale. `stagesFor` supports `since` and `until`; RC 1 would need a `since` or a "current from" rule and Beta 3 an `until: '1.0.0-rc.1'`. I did not add the rule because it changes what `check-roadmap` and the reel treat as "current" and has to be decided with ROADMAP.md.

## Other source changes

`src/availability.js` (`channelOf`, an `rc` state label), `src/released.js` (`RC1`, `rc1Out`), `src/beta.js` (timeline step, `V1_WINDOW`), `src/components.jsx` (Status, Footer, `Shot` `small` variant), `src/downloads.jsx`, `src/pages/{Home,Download,Platforms,Releases,Testing}.jsx`, `src/roadmap.js`, `src/styles.css`, `public/showcase/home-tablet-1000.webp` (a 1000 px downscale of the existing `home-tablet.webp`, made with Pillow; it is the same capture, not a new one), `scripts/capture-pages.mjs` and `scripts/check-a11y-basics.mjs` (new, not in CI), and `docs/release/WEBSITE.md` (type row, release channel, the two tools).

## Checks (all run at the end, on the final source, from `website/`)

| Command | Result |
| --- | --- |
| `npm test` | 74 tests, 74 pass, 0 fail |
| `npm run build` | built (client and server) |
| `npm run check-dist` | 26 pages and 72 files checked, 0 problems |
| `npm run check-links` | 27 pages, 29 external links checked, 3 not asked (trakt.tv twice, www.gnu.org: the documented exceptions), 0 broken |
| `node scripts/check-layout.mjs --screenshots` | 26 pages at 7 sizes checked, 0 problems (screenshots in `website/test-results/layout/`, not committed; the 390 and 1440 sets were looked at through `capture-pages.mjs` output) |
| `node scripts/check-roadmap.mjs` | roadmap and reel: 0 problems |
| `npm audit --audit-level=moderate` | found 0 vulnerabilities |
| `node scripts/check-a11y-basics.mjs` (new) | 26 routes at 320 px: no sideways scroll, one h1 each; the skip link is the first Tab stop and every Tab stop shows a 2 px outline on `/`, `/download`, `/features` (about 40 stops each); 0 problems |

## Lighthouse (lab only)

Tool Lighthouse 12.8.2 (Chromium, headless), default throttling for the mobile profile (simulated slow 4G, 4x CPU) and the desktop preset. Pages were served by a throwaway static server that applies the site's `vercel.json` headers **and Brotli compression**, as Vercel serves it (the site's own `serve.mjs` does not compress, which inflated the mobile paint numbers by about 1 to 2 s: uncompressed results are kept in [lighthouse/lighthouse-summary-local-uncompressed.json](lighthouse/lighthouse-summary-local-uncompressed.json) and are from the build before the contrast and hero-image fixes). Full reports were not kept (about 1 MB each); [lighthouse/lighthouse-summary-local-brotli.json](lighthouse/lighthouse-summary-local-brotli.json) holds the scores and timings of the final build. The deployed site (old design) was measured once the same way for comparison: [lighthouse/lighthouse-summary-deployed-old-design.json](lighthouse/lighthouse-summary-deployed-old-design.json).

Final build, local, Brotli (performance / accessibility / best practices / SEO; LCP; CLS; TBT):

| Page | Desktop | Mobile |
| --- | --- | --- |
| `/` | 100 / 100 / 100 / 100; 629 ms; 0; 0 ms | 94 / 100 / 100 / 100; 3,079 ms; 0; 0 ms |
| `/download` | 100 / 100 / 100 / 100; 464 ms; 0; 0 ms | 98 / 100 / 100 / 100; 2,274 ms; 0; 0 ms |
| `/features` | 100 / 100 / 100 / 100; 585 ms; 0; 0 ms | 94 / 100 / 100 / 100; 3,005 ms; 0; 0 ms |
| `/roadmap` | 100 / 100 / 100 / 100; 493 ms; 0; 0 ms | 99 / 100 / 100 / 100; 2,002 ms; 0; 0 ms |
| `/testing` | 100 / 100 / 100 / 100; 487 ms; 0; 0 ms | 99 / 100 / 100 / 100; 1,997 ms; 0; 0 ms |
| `/docs/playback` | 100 / 100 / 100 / 100; 490 ms; 0; 1 ms | 98 / 100 / 100 / 100; 2,238 ms; 0; 1 ms |

Reading them: **lab data, not field data; the site has no analytics.** CLS is 0 and TBT is 0 to 1 ms (the stand-in for interaction delay) on all twelve runs. The mobile LCP of `/` and `/features` (about 3.0 s) is over the 2.5 s target in this simulation; the other four pages are under it. The deployed old design's home page measured 2,450 ms mobile LCP in the same tool against Vercel, so the new build's home page is **not shown to be better on mobile LCP and should be re-measured on the Vercel preview** (the lab server and Vercel differ in latency and protocol, so the two numbers are not strictly comparable; a like-for-like check on the preview is the acceptance step in the phase plan). The cause measured is render delay after the hero image arrives, behind a 508 KB script (uncompressed; its compressed size was not recorded) and 50 KB of CSS under 4x CPU throttling; a code split of the documentation content would be the next step and is not done. The site must not be described as passing Core Web Vitals.

The first Lighthouse run found two real defects, fixed before the final numbers: the footer publisher label failed `color-contrast` at 4.14:1 on every route, and the hero picture was a 2000 px file on phones. The 69 SEO score of the early local runs was `X-Robots-Tag: noindex`, which `vercel.json` sends for any host other than the production one; it is correct behaviour, not a defect.

Not done: a screen-reader pass of the home and download pages (no screen reader was run), a keyboard-only walk by a person (the scripted Tab check above covers focus order's start and outline visibility only, not the logical order of every stop), pages other than the six above in Lighthouse, and verification on the Vercel preview (nothing was pushed).

## Product images used

All from `website/public/showcase/` (real captures, no new image was made): Beta 1's Windows pair (`home-desktop`, `details-desktop`, the latter on Home's "two copies" and Features), the emulator and device captures from Beta 3's LaunchFrame set. **Need RC 1 recapture (Phase 2 E):** `home-desktop`, `details-desktop` (Beta 1, Windows); a Linux desktop capture (none exists); `keyboard-tv` (Beta 2; already unused while Beta 3 is out). `home-tablet-1000.webp` is derived and should be regenerated from the new capture when `home-tablet` is.

## What is left

1. The developer's review of the direction and the screenshots (the scale is one token block).
2. RC 1 recaptures above, and the LaunchFrame set (E).
3. Lighthouse and the screen-reader pass on the Vercel preview of `rc-1`; the mobile LCP of `/` and `/features`.
4. `ROADMAP.md` in the same commit as `roadmap.js`; the "current stage" rule when the RC record exists (above); the bar's "Beta" label and the Testing page's title for the candidate.
5. Android and Fire TV install guides say "during the beta": revisit when H and I decide the RC 1 tracks.
6. Production deployment is Phase 3.

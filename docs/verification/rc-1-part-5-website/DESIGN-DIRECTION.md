# Website design direction (RC 1 Part 5, Phase 2, B): a proposal

**Status: proposal for the developer's review.** The brief asked for approval before implementation; the work was done overnight on this direction so there is something to look at, on `rc-1` only, undeployed. Everything below can be reversed in `website/src/styles.css`, whose type tokens are in one block. Nothing is committed or deployed.

## Identity

Modern, restrained, product-led, technical, confident. The product is the loudest thing on every page; the words are calm and exact. No colour of its own (WEBSITE.md's rule is kept: the application's neutrals, white, and the light thrown by real film artwork, which is the product's colour, not the site's), no decorative gradients, no cards, no device frames.

## What I looked at, and what it taught

Read on 2026-12-10 with a page fetch (a text extraction, not a rendering), so what is stated is limited to what the extraction showed.

| Reference | What the page does | Applies to Reflux |
| --- | --- | --- |
| Linear (`linear.app`) | Headings over short body copy; the product shown as its own interface (issue detail, status lists, a review diff) rather than illustration; small "Fig" captions; calls to action as quiet text links with arrows, one "Get started" at the close. The extraction does not carry type sizes or weights, so I did **not** take numbers from it | Restraint comes from few sizes and the product doing the talking: every picture is a real screen with a small caption; links as text with an arrow (`.more`) |
| Jellyfin (`jellyfin.org`) | Says what it is in one line ("The Free Software Media System"); leads with freedom, cost and no tracking; a row of platform tiles; the licence (GPL) and the GitHub release are stated and linked; says plainly it does not host servers | Reflux already states free, GPL, no account, no analytics; the direction keeps that as a calm statement rather than a poster, and keeps the platform list literal |
| Cursor (`cursor.com/download`) | Lists every platform and package type explicitly (macOS, Windows installer variants, Linux `.deb`, RPM, AppImage), a version labelled "Latest" with older ones beneath, release notes linked per build; no checksums shown; small platform icons only | Reflux's per-platform rows with every file named, size, SHA-256, `SHA256SUMS` and a guide are already stronger on provenance; the direction keeps the row form and drops visual weight from the headings |
| Plex (`plex.tv`) | **Not read:** the fetch was refused (HTTP 403). No claim is made about it | None. The positioning point (a media product shows its library and devices, not itself) is Reflux's own existing approach |

## Type scale (compact, one face, one voice)

One face (Manrope, self-hosted, unchanged). Weight 650 for headings (was 760), tracking -0.03 to -0.01 em (was -0.058 to -0.04 em), line height 1.04 to 1.3. The scale is a handful of tokens, each used for one job:

| Token | Size (min to max, fluid) | Used for |
| --- | --- | --- |
| `--display` | 2.5 to 4 rem (40 to 64 px) | The home page's h1 only |
| `--h1` | 2 to 2.75 rem (32 to 44 px) | Every page's h1; the statement "No account. No analytics. No ads."; the closing line |
| `--h2` | 1.6 to 2.125 rem (26 to 34 px) | Section headings on Home, Features, Releases, each source |
| `--h3` | 1.05 to 1.15 rem | Sub-headings, roadmap stage titles, the "follows you" columns |
| `--lead` | 1.0625 to 1.1875 rem | The sentence under a heading |
| body | 1 rem (line height 1.6) | Text; 0.9 rem for captions and facts; 12 px minimum as `check-layout` requires |
| rows (`Row` h2) | 1.25 to 1.5 rem | Headings of the repeated hairline rows on prose pages |
| platform names | 1.25 rem (h2 scale on Download's full list) | Download rows |

Before: display up to 9.6 rem, h1 5.6, h2 4.4, the privacy statement 8.6, the source index 3.6, the roadmap numerals 5.2. After: nothing on the site is larger than 4 rem, and 4 rem is used once. The hierarchy comes from size steps of about 1.25x to 1.5x, weight, and position, not from scale alone: the home h1 is the only display line; every section heading is the same h2; what was a heading but is a list item (sources, platform names, FAQ questions) is now body-adjacent (1.0625 to 1.5 rem).

## Spacing and line length

- Chapters are separated by `--chapter`, 4.5 to 7.5 rem (was 6 to 11 rem); a chapter head to its content by 1.75 to 3 rem (was 2.25 to 4 rem). The home page at 1440 wide went from 14,215 px to about 11,800 px with the same content.
- Text blocks: lead 36 to 40 rem (about 70 characters at 17 px), prose `--measure` 42 rem, chapter heads 44 rem. Only pictures and tables use the 84 rem column; at 120 rem and above the column is 96 rem (was 104) so a very large display does not stretch the layout.
- All sections are left-aligned: the centred library chapter and the offset privacy copy were removed. Hairlines and space structure the page, as WEBSITE.md says.

## Palette

Unchanged: `#0a0a0b`, `#141416`, `#1d1d20`; text `#f5f5f6`, `#b6b6bd`, `#8f8f98`; white for the one filled button per group. The hero's light is quieter (opacity 0.6, was 0.8) so the picture, not the glow, is the first thing seen. **I do not argue for an accent colour.** Contrast was measured with Lighthouse (axe): every audited route passes `color-contrast` after one fix (the footer's publisher label, 4.14:1, by removing an opacity from the text, so the label is its own `--text-3` grey, about 6:1).

## Product screenshots

Real captures only, as before, no device drawn around them. Rules proposed:

1. The first thing under the hero's words is a real screen (the tablet and phone on one server), as before.
2. Each claim on Home gets its own capture (two versions of one film; the player; Quick View; the rail), and a capture is never reused to illustrate a different claim.
3. Pictures keep their one-line caption saying what they were taken on (an emulator, a physical Fire TV Stick, Windows).
4. Captures that predate RC 1 stay until recaptured: the Beta 1 Windows pair and the Beta 2 keyboard picture are listed in RESULTS.md. A recapture is Phase 2 E and changes `public/showcase/*.webp` and `src/showcase.json` only (`make-showcase.py`).
5. Responsive: the hero picture has a 1000 px version for narrow screens (`srcSet`), so a phone does not fetch the 2000 px file.

## Motion

Unchanged in principle: motion answers or explains, nothing moves on its own, reduced motion and no-script show every element in its finished state. Kept: arrival of a section once, the two copies converging into one film, the player picture going to the window as it is scrolled to, view transitions between pages, the roadmap line. No new motion; none removed. The only change is that the heavier display type no longer makes the existing settle animations look like they are travelling further than they are.

## Navigation and the About decision

Navigation stays the same (Features, Platforms, Sources, Docs, Roadmap, Beta, and the one filled button). **Recommendation: the bar's "Beta" item becomes "Testing" once Phase 3 publishes the release candidate**, because the page will then be where a person joins the candidate's test, not only the beta's; the route `/testing` already has that name. I did not change the label now because the beta season is still open.

**About page: recommend not adding one yet.** What it would say (who makes Reflux, that it is free and GPL-licensed, that it has no account, what it will not do) is already on the home page's FAQ, the closing section, License, Privacy and Support, and the footer names RSX Develops with its wordmark. A fifth page of the same facts would drift out of date; a short "Project" row on License or Support is the cheaper step if the developer wants one. Not implemented.

## What the developer should decide

1. Whether the compact scale is right (it is one block of tokens: change `--display`, `--h1`, `--h2`, `--weight-head`).
2. The bar label "Beta" and the page title "The Reflux beta" (the title is a route title, in `src/routes.js`, and `check-dist` reads it) for the release candidate.
3. Whether to add an About page.
4. Whether Linux and Windows captures from RC 1 replace the Beta 1 desktop pair before Phase 3 (needs Phase 1's exit).

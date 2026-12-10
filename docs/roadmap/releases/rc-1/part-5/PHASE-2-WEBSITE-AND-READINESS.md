# RC 1 Part 5, Phase 2: website redesign and release readiness

**Status: work done (2026-12-10); the exit gate waits for the developer (design direction, the video, the store consoles, sign-off).** Results: [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md). Part of [Part 5](README.md).

## Objective

Bring the public website to a substantially higher standard and make it accurate for a release candidate, and prepare every RC 1 channel and asset (GitHub, Google Play, Amazon, the website, store images, a product video, release notes) so that Phase 3 only has to build, publish and verify. **Nothing is deployed to production, tagged, submitted or published in this phase.**

## Scope

Two workstreams: **the website** (A to D) and **release readiness** (E to I), and the version audit (G).

## Non-goals

- Production deployment of the website (Phase 3; production is `main`).
- Store submissions, uploads that send anything for review, GitHub releases, tags, the version change.
- Application features or redesign (the fix-only freeze). Captures show the application as it is.
- Rebuilding LaunchFrame or writing a video tool of our own.
- Vega OS, Windows signing (unless G-WIN's route is chosen and approved).

## Prerequisites

- Phase 0's exit. For the release notes, the known issues and the Linux download text: Phase 1's exit.
- The developer's approval of the website's design direction before implementation (B).
- The developer's own sign-in to the Play Console and the Amazon Developer Console for H and I (the consoles are read in the developer's browser session, with the developer's consent for each session; nothing is changed without approval for that change).
- Devices or emulators for captures ([CLAUDE.md](../../../../../CLAUDE.md#testing-environment)): `Reflux_Phone`, `Reflux_Tablet7`, `Reflux_Tablet`, `Reflux_TV` emulators; the physical Fire TV Stick for Fire TV captures when attached; Windows and the Linux VMs for desktop captures.

## A. Website audit

The site: `https://reflux.rsxdevelops.dev`, source `website/` ([WEBSITE.md](../../../../release/WEBSITE.md)). The Beta 3 redesign (2026-12-02) is the starting point, not a given.

1. **Every route** in `website/src/routes.js` (Home, Features, Platforms, Sources, Download, Testing, Documentation and its pages, Roadmap, Releases, Support, Privacy, License, Third-party notices, Security, not found): desktop (1440 and 1920 wide) and mobile (390 and 360 wide) screenshots of the deployed site and of a local production build (`npm run build`, `node scripts/serve.mjs`), with `node scripts/check-layout.mjs --screenshots` as the baseline. Screenshots looked at, not only counted.
2. **Assess each**: typography and hierarchy (the home page's text is felt to be too large: reconsider the whole scale and composition, not just sizes), navigation, the hero, how the product is shown, feature and platform claims against the code and the tracker, downloads, documentation, releases and changelog, roadmap, responsive behaviour, accessibility, performance, SEO and social cards, broken links, outdated release information (Beta 1 desktop captures, "beta season" dates, the public roadmap's "in two parts").
3. **Research references**, studied for their reasons, not copied: Linear (type, spacing, restraint), Plex (positioning a media product), Jellyfin (communicating an open-source project), Cursor (product imagery, download presentation). Record what each does and why, and what applies to Reflux.
4. **Output:** a design audit in `docs/verification/rc-1-part-5-website/` (findings with screenshots) and its summary in Phase 2's results.

## B. Design direction

Identity: modern, restrained, product-led, technical, confident, polished. Requirements: a compact, deliberate, consistent type scale; controlled line lengths; a strong hierarchy; real application screenshots; motion only where it answers or explains; a restrained palette (the application's neutrals; WEBSITE.md's "no colour of its own" is kept unless the direction argues otherwise); consistent spacing; clear navigation; excellent mobile behaviour; honest claims; no decorative gradients or effects without a reason; no generic template patterns.

**Decision:** the direction, presented as a short written proposal with screenshots of one or two key pages built in a preview (a type scale, a home page composition, the download page), approved by the developer before the rest is implemented. Design skills available locally (`redesign-existing-projects`, `high-end-visual-design`, `emil-design-eng`) may inform it; their defaults never override WEBSITE.md's rules or the product's identity.

## C. Pages

| Brief's page | Today | Plan |
| --- | --- | --- |
| Homepage | `/` | Recomposed with the new hierarchy; says RC 1 is a release candidate, not stable, once it is out (the release data decides, as today) |
| Features | `/features` | Every claim checked against the code and ROADMAP.md's "What Reflux does today" |
| Platforms | `/platforms` | Only V1 targets; Fire TV never called Android TV; Google TV verified on the emulator, said so; Vega OS not claimed |
| Downloads | `/download` | Below |
| Documentation | `/docs` and its pages | Install guides updated for the `.deb` and the installer; stale beta text removed |
| Releases and changelog | `/releases` | Unchanged gating: shown once downloadable |
| Roadmap | `/roadmap` (`src/roadmap.js`) | RC 1's stage rewritten in plain words (it says "in two parts"); changed in the same commit as ROADMAP.md, as the rule requires |
| About and project | **No page exists**; the project is described across Home, License and Support | **Decision:** a page of its own, or the content placed where it is today |

Also: `/testing` (the beta page) and `src/beta.js`'s season dates (17 November to 15 December 2026) and timeline become stale with RC 1; plan their RC 1 wording.

**The download experience**, each item only if it exists for `1.0.0-rc.1` and its record says so (`release/published/<version>.json`, `release/stores.json`, never typed):

| Item | Artifact | Note |
| --- | --- | --- |
| Windows installer | `reflux-<v>-windows-x64-setup.exe` | For one person, no administrator; unsigned (SmartScreen's notice) until G-WIN |
| Windows portable | `reflux-<v>-windows-x64.zip` | The same files |
| Linux tarball | `reflux-<v>-linux-x64.tar.gz` | Every distribution, with its libmpv |
| Ubuntu `.deb` | `reflux-<v>-linux-amd64.deb` | Ubuntu 26.04 only; `sudo apt install ./reflux-<v>-linux-amd64.deb`; depends on `libmpv2` |
| Android phone and tablet | Google Play (the track Phase 2 confirms) | How to join, if it is a closed or open test |
| Android TV / Google TV | Google Play | The same package |
| Fire TV | Amazon Appstore (Live App Testing or listing, as decided) | Fire OS only |

Checksums and provenance beside the desktop files, as today.

## D. Accessibility and performance

- **WCAG 2.2 AA**: text contrast (4.5:1 body, 3:1 large text and UI components), keyboard navigation and visible focus on every route, reflow at 320 CSS px, target size (24 px), accessible names, semantic structure (one `h1`, no skipped levels: `check-dist` checks), image alternatives, reduced motion. Tools: axe or Lighthouse's accessibility audit per route, plus a keyboard-only walk and a screen-reader pass of the home and download pages. Automated tools do not prove conformance; what was checked by hand is listed.
- **Core Web Vitals** targets: LCP ≤ 2.5 s, INP ≤ 200 ms, CLS ≤ 0.1. The site has no analytics, so there is **no field data**: measure LCP and CLS in the lab (Lighthouse, mobile and desktop profiles, on the preview and on the production build served locally), and approximate INP with Total Blocking Time and interaction timings in a performance trace. Record the tool, profile, URL and numbers; never write "passes Core Web Vitals" from lab data.
- The existing checks stay green: `npm test`, `npm run build`, `npm run check-dist`, `npm run check-links`, `node scripts/check-layout.mjs --screenshots`, `node scripts/check-roadmap.mjs`, `npm audit --audit-level=moderate`.
- **Verification on the Vercel preview** of `rc-1` (team-only) for desktop and mobile; production stays untouched until Phase 3.

## E. LaunchFrame: store, website and announcement images

Reuse the plugin (`launch-frame:launch-frame`; read its `SKILL.md` and the references for each step when they come up). Beta 3's folder ([`store-assets/release-0.9.0-beta.3/`](../../../../../store-assets/release-0.9.0-beta.3/README.md)) is the precedent.

1. `init_release.py <repo> --release 1.0.0-rc.1 --targets …` creates `store-assets/release-1.0.0-rc.1/`; never by hand, never over an existing release.
2. Targets from discovery, expected: `google-play/phone`, `google-play/tablet-10-inch` (and 7-inch if LaunchFrame offers it), `google-play/tv` with the TV banner, `google-play/feature-graphic`, `amazon-appstore/fire-tv`. Website and social images as LaunchFrame's partial set or derived from the same captures.
3. **Specifications are read again from the official pages** at the time (Phase 0's [research](PHASE-0-DOCUMENTATION.md#research-findings) is a dated snapshot), and LaunchFrame's `platform-profiles.json` checked against them.
4. **Captures of the final RC 1 code** (the frozen `rc-1` after Phase 1), on the emulators and devices above; Fire TV captures from the physical stick if attached, otherwise said. Real UI only; the library is the open films with their credits.
5. `validate_assets.py --final`; every image looked at; source captures and the generation inputs kept in the release folder.
6. If a Phase 3 fix changes a captured screen, that screen is captured again before Phase 3's freeze.

## F. Product video

The brag skill exists (`.agents/skills/brag/`; [Phase 0](PHASE-0-DOCUMENTATION.md#tools-found)). Before using it: read `SKILL.md`, `slim.md` and its references in full; note that on Opus 5.5, Sonnet 5.5 and Fable 5.2 it switches to its slim workflow unless `--full` or `--voice` is given, and decide which fits. It renders with Hyperframes; check Hyperframes is installed before planning around it. The Beta 1 trailer in `brag-output/` (2026-11-17) is stale and is not reused as is.

**Sequence (a proposal):** Reflux introduced; library browsing; metadata and artwork; sources; playback and controls; watch state across copies and devices, and what is distinctive (versions explained, Quick View, every input); the platforms; the website and download end card.

**Rules:** genuine Reflux footage or captures of the RC 1 candidate code only; no fabricated function, stock footage or third-party logos; restrained transitions; no claim of "available now" or a store listing before Phase 3 makes it true (the end card says "release candidate"); music and voice only with licences recorded. Output outside Git (as `brag-output/` is ignored) with its plan and brief kept in the repository's evidence if useful. Web (landscape) and social (vertical or square) variants only if justified by where it will be shown. **Reviewed by the developer** before Phase 3 uses it.

If the skill cannot run (Hyperframes missing, a dependency refused), say so and stop the video; do not substitute an invented workflow.

## G. GitHub release readiness

Prepared, not published:

| Item | How | Pass |
| --- | --- | --- |
| Release notes | `CHANGELOG.md`'s `Unreleased`, in VERSIONING.md's categories; `release.py notes` for the GitHub and store text | Every user-visible change of RC 1 in plain words; no tracker IDs |
| Known issues | From the tracker at Phase 2's exit: B-061 (Windows, cautious wording, option A), B-159 and B-161 per Phase 1's disposition (with workarounds), B-160 if it affects people, B-164's reading (a film faster than the display drops what the rate requires), the DualSense gap (not tested on a physical DualSense), Windows unsigned (G-WIN open), Linux targets (26.04 `.deb`; tarball elsewhere) | Agree with the tracker and BETA-NOTES.md |
| Artifacts | `reflux-<v>-windows-x64-setup.exe`, `…-windows-x64.zip`, `…-linux-x64.tar.gz`, `…-linux-amd64.deb`, `…-android.aab`, `…-android.apk` (Fire TV), `…-libmpv-source.tar.xz`, `SHA256SUMS`, `manifest.json`, `provenance.intoto.json` | Names exactly as `release.py` checks them |
| Signing | Android: the upload key in GitHub secrets; Play App Signing; Amazon re-signs. Windows and Linux unsigned, with SHA-256 and provenance | The rehearsal's verify job green |
| Workflow | `release.yml` rehearsal on the phase's last commit | Green |
| The candidate's branch | `release.yml` builds a candidate only from `beta-3` or `main`; RC 1 is on `rc-1`. Prepare the route for the developer's decision: merge `rc-1` into `main` before the candidate (deploys the website), or a workflow change allowing `rc-1`, made and rehearsed in this phase if chosen | The route decided and, if it is a change, green in the rehearsal |
| Source and licence | The libmpv source archive; the GPL notice; third-party notices (`checkThirdPartyNotices`) | Present |
| **Version audit** | Repeat Phase 0's [audit](PHASE-0-DOCUMENTATION.md#version-audit) over source, build scripts, Gradle, package metadata, workflows, release scripts, documentation, website and store listing text | No active `0.9.0-rc.N`; every forward reference says `1.0.0-rc.1`; historical records keep their versions |
| **G-WIN's eligibility check** | The research RC 1 requires ([RC 1, G-WIN](../README.md#g-win)): entity, country and account; signing options; Microsoft Store requirements, fees, packaging and certification. Recorded with sources | Recorded; the route stays the developer's |

## H. Google Play

Read the console with the developer (nothing changed without approval):

- Account type (recorded as personal) and its creation date; developer verification state.
- **Production access status.** Open testing requires production access (Play Console Help 14151465, read 2026-12-09). For a personal account created after 2023-11-13, production access needs 12 testers opted in continuously for 14 days on a closed test, then Google's review.
- Closed-test history: opted-in testers and for how long.
- Tracks available; the current Closed testing - Alpha release (90033); app signing; the next `versionCode` (1000061, higher than 90033).
- Store listing, countries, device catalogue (phones, tablets, TV; Android XR excluded as before), App content declarations (data safety, ads, content rating, target audience, app access for review), privacy policy URL.

**If open testing is available:** prepare RC 1 for it, for the developer's approval at Phase 2's exit (DECISIONS.md, 2026-12-09). **If not:** record the exact limitation and prepare RC 1 for Closed testing - Alpha, as the betas went. Applying for production access is not part of RC 1 unless the developer decides it. Update [`release/google-play.md`](../../../../../release/google-play.md) with the state read and the RC 1 runbook.

## I. Amazon Appstore

Read the console with the developer:

- The app's identity (`dev.rsxdevelops.reflux`), App Setup's state, Release Tracks: the Fire OS track, Live App Test 1 (`0.9.0-beta.3`, "Test in-progress" on 2026-12-02), device targeting (Fire TV only, as set for Beta 3).
- Current submission requirements and images (read again from Amazon's pages), privacy and content declarations, release metadata.
- **Decision:** RC 1 as a new Live App Test version ("Add upcoming version", as Beta 3) or a submission for public listing. RC 1's acceptance names the Live App Test; a public listing is 1.0's unless decided otherwise.
- No Vega OS release or claim.

Prepare the submission (text, images, binary slot), not submit it. Update [`release/amazon-appstore.md`](../../../../../release/amazon-appstore.md).

## Dependencies

| Needs | From |
| --- | --- |
| Linux dispositions, release-note wording, `.deb` facts | Phase 1's exit |
| The design direction | The developer (B) |
| Console sessions | The developer (H, I) |
| Captures of the final code | Phase 1's fixes merged on `rc-1`; no later UI change |
| A green rehearsal on the last commit | Hosted CI |

## Risks

| Risk | Handling |
| --- | --- |
| The redesign grows beyond its pages | The approved direction and page list bound it; new pages need a decision |
| Lab performance numbers mistaken for field data | Said explicitly in the results |
| Store specifications changed since Phase 0 | Re-read at E and H/I |
| A late fix changes captured screens | Recapture before the freeze |
| The brag skill's toolchain is unavailable | Reported; no invented workflow |
| Merging website work to `main` early would deploy it | Website work stays on `rc-1` (previews) until Phase 3 |

## Evidence

`docs/verification/rc-1-part-5-website/` (audit screenshots, Lighthouse and accessibility reports, layout screenshots), `store-assets/release-1.0.0-rc.1/` (LaunchFrame's folder), the video's plan and the reviewed render's hash, the rehearsal run, the consoles' states in the runbooks, VERIFICATION.md sections, Phase 2's results.

## Acceptance criteria

1. The website audit recorded, with screenshots.
2. The design direction approved by the developer.
3. The redesign implemented on `rc-1`, reviewed on the preview, desktop and mobile layouts verified with screenshots.
4. Accessibility and performance measured and recorded as described (D); the website checks green.
5. Downloads and documentation accurate to what `1.0.0-rc.1` will publish (shown only once published, by the release data).
6. LaunchFrame's RC 1 assets generated from real captures, validated (`--final`) and looked at.
7. The product video produced and reviewed by the developer, or its blocker reported.
8. GitHub artifacts, notes and known issues prepared; the version audit and G-WIN's check recorded.
9. Google Play's and Amazon's release paths confirmed from the consoles, and the developer's choices recorded.
10. The release rehearsal green on the phase's last commit.
11. No production deployment, tag, submission or publication.

## Exit gate

The criteria met; the developer signs off Phase 2 and the release paths (DECISIONS.md).

## Expected handover

To Phase 3: the commit to freeze; the release notes and known issues; the website's branch state and its preview; the store runbooks with the chosen tracks; the asset folder; the video; the rehearsal run; the list of what Phase 3 publishes and in what order.

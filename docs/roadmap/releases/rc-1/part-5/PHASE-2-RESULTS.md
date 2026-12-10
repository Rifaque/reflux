# RC 1 Part 5, Phase 2: results (2026-12-10)

Plan: [PHASE-2-WEBSITE-AND-READINESS.md](PHASE-2-WEBSITE-AND-READINESS.md). Branch `rc-1`. Nothing was deployed to production, tagged, uploaded, submitted or published. The version is still `0.9.0-beta.3`.

**Verdict.** The work Phase 2 can do without the developer is done and checked. The exit gate is not passed, because four criteria are the developer's:
- the design direction (2);
- reviewing the video (7);
- reading the two store consoles and choosing the release paths (9);
- the sign-off itself.

## Against the acceptance criteria

| # | Criterion | State | Evidence |
| --- | --- | --- | --- |
| 1 | Website audit with screenshots | Done | [DESIGN-AUDIT.md](../../../../verification/rc-1-part-5-website/DESIGN-AUDIT.md), `audit/before-*` |
| 2 | Design direction approved | **The developer's.** Proposed: a restrained type scale, no new page (no About page) | [DESIGN-DIRECTION.md](../../../../verification/rc-1-part-5-website/DESIGN-DIRECTION.md) |
| 3 | Redesign on `rc-1`, desktop and mobile verified | Implemented and committed (`dd2a4ae`). Before and after screenshots at 390, 1440 and 1920 were looked at. The Vercel preview for `rc-1` is the developer's to review (team only) | [RESULTS.md](../../../../verification/rc-1-part-5-website/RESULTS.md), `audit/after-local` |
| 4 | Accessibility and performance measured; checks green | Done, lab only (there is no field data):<br>- `npm test` 74/74; build; `check-dist` 0 problems; `check-links` 0 broken; layout 26 pages at 7 sizes, 0 problems; the new a11y check 0 problems.<br>- Lighthouse desktop 100 on every category.<br>- Mobile `/` LCP **3,079 ms, over the 2.5 s target**; `/download` 2,274 ms; CLS 0 everywhere.<br>- INP cannot be measured without real users | RESULTS.md |
| 5 | Downloads and docs accurate to what RC 1 publishes | Done:<br>- The site shows RC 1 only once `release/published/1.0.0-rc.1.json` exists (`rc1Out`).<br>- Until then it names Beta 3, and RC 1 as "not out yet" | `website/src/released.js`, `availability.js` |
| 6 | LaunchFrame assets from real captures, validated, looked at | Done: `store-assets/release-1.0.0-rc.1/`, `validate_assets.py --final` PASS, 0 errors, 0 warnings; `captures.py verify` OK (32 captures).<br>- Phone 6, 7-inch tablet 5, 10-inch tablet 5, Google TV 6 and the feature graphic: fresh, from the **emulators**, running the code of `rc-1` (its name still reads 0.9.0-beta.3).<br>- **Fire TV: 6 screenshots and the background reused from Beta 3's physical captures**. They need re-capturing on the physical stick before submission. | that folder's README.md |
| 7 | Product video | Produced; review is **the developer's**:<br>- `brag-output-rc1/brag.mp4`, 1920 × 1080, 37.1 s, SHA-256 `b500d6a5…d883`.<br>- Only the website's real app captures, the brand mark and the site's own words.<br>- Music: Sascha Ende, CC BY 4.0, credited.<br>- Ends "Release candidate coming soon". No vertical version.<br>- Not in Git (`.gitignore`, as the Beta 1 trailer) | frames looked at, every scene |
| 8 | Artifacts, notes, known issues; version audit; G-WIN | Prepared:<br>- `CHANGELOG.md`'s `Unreleased` with known issues, every Phase 1 marker resolved.<br>- The rc-1 candidate route in `release.yml` (`545f0b9`; 82 release-tool tests).<br>- The version audit.<br>- The G-WIN routes for the developer | [READINESS.md](../../../../verification/rc-1-part-5-release/READINESS.md), [VERSION-AUDIT.md](../../../../verification/rc-1-part-5-release/VERSION-AUDIT.md), [STORE-AND-SIGNING-RESEARCH.md](../../../../verification/rc-1-part-5-release/STORE-AND-SIGNING-RESEARCH.md) |
| 9 | Play and Amazon paths confirmed from the consoles | **Not done:** the consoles are the developer's sessions. The runbooks have RC 1 checklists. Nothing was changed in either console | `release/google-play.md`, `release/amazon-appstore.md` |
| 10 | Rehearsal green on the phase's last commit | `dd2a4ae`: CI 48486998192, Release 48486998240 (recorded in VERIFICATION.md) | |
| 11 | No production deployment, tag, submission or publication | Held | `git tag`, the consoles untouched |

## Found in Phase 2

[B-169](../../../../BETA-BUG-TRACKER.md#b-169): on the phone **emulator**, typing in Search while the mini-player is open shows the video as a strip and no results (2 of 2). Not Started.

The capture session also noted two things that are not new issues:
- **Back from a TV Quick View:** on the Google TV emulator it closed the Quick View without also opening the rail (1 try). Beta 3 saw the rail open on the physical stick.
- **Sintel's page:** it lists the 1080p copy as Recommended above the 4K HDR10 copy, which is the expected choice for an emulator's screen.

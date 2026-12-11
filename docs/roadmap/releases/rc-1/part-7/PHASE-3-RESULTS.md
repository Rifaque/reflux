# RC 1 Part 7, Phase 7.3: results (2026-12-11)

> **Part 7 is closed (2026-12-11);** this is its historical record. Release publication is postponed to after [Part 8](../part-8/PART-8.md) and [Part 9](../part-9/PART-9.md): see the [closeout](PART-7-CLOSEOUT.md). The candidate it describes is evidence, not the candidate for the eventual release.


Plan: [PART-7.md](PART-7.md#phase-73-distribution-and-store-readiness). Candidate identity, files and checksums: [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md). The consoles were read in the developer's signed-in Chrome on 2026-12-11. Reading only: nothing was edited, uploaded, submitted or saved, and no setting was changed.

## 1. Verdict

**PASS WITH LIMITATIONS: every channel is prepared; nothing is published.**

| Channel | State | What is still needed |
| --- | --- | --- |
| GitHub | Notes rendered and read; no tag, draft or release | Phase 7.5, on the developer's word |
| Google Play | **Production access PENDING; Open testing NOT available** | Google's decision (applied 2026-12-10) |
| Amazon | Live App Test 1 runs Beta 3; no upcoming version; App Setup reads "Incomplete" | Fire TV captures of the candidate (no device); the developer's route decision |
| Website | Preview audited: Beta 3 is still the current release; RC 1 is not claimed | Nothing before publication |

No tag, draft, release, store upload or submission, production deployment, merge to `main` or announcement was made.

## 2. GitHub

**Identity (Phase 7.5):** annotated tag `v1.0.0-rc.1` on the candidate commit; title `Reflux v1.0.0-rc.1` (the workflow's `gh release create` names it "Reflux $TAG"); **pre-release, not Latest**.

**Release description.** The release workflow writes it: `release.py notes --version 1.0.0-rc.1` renders the `## 1.0.0-rc.1` section of `CHANGELOG.md` plus the Install and Verify sections, and the promotion run checks that the notes stored with the candidate are identical to a fresh render. The rendered text for the candidate is kept in [the evidence folder](../../../../verification/rc-1-part-7-release/README.md) (`release-notes.md`, `store-whats-new.txt`), and was read in full.

| Part | Content |
| --- | --- |
| What's new | The changelog section, by area |
| Known issues | Windows: the Skia crash seen once (B-061); the unsigned installer and zip. Linux: the `.deb` is for Ubuntu 26.04 only; full screen on a 4K HDMI screen on one laptop (B-161); sound in a virtual machine (B-165). 60 fps on a 60 Hz display. Android phone: Search with the mini-player open (B-169, listed in this phase). DualSense untried on a physical controller |
| Install | Windows installer or zip. Linux: on Ubuntu 26.04 the `.deb` with `sudo apt install ./…deb` (that line added in this phase; the template had only the archive), other distributions the archive. Android and Fire TV from the stores: no Android file is on GitHub. The unsigned warning. The libmpv source archive |
| Verify | `sha256sum -c SHA256SUMS`; `gh attestation verify` against this repository and workflow; the security page |
| Links | The website, `/download`, `/security`, the documentation |

**Public assets** (what `stage-public` takes from the manifest, never an `.apk` or `.aab`): the Windows installer and zip, the Linux archive and `.deb`, the libmpv source archive, `SHA256SUMS`, `manifest.json`, `provenance.intoto.json`. Names, sizes and hashes: [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md).

**Support and privacy:** the website's `/support` and `/privacy` pages exist on the preview and return 200.

**No draft before the tag:** the workflow's draft step (`gh release create --draft --verify-tag`) needs an existing tag, so none was made.

## 3. Google Play

**Read in the Play Console (account "RSX Develops", a personal account; app `dev.rsxdevelops.reflux`).**

| Item | State |
| --- | --- |
| Production access | **PENDING.** The Dashboard says "We have your application for production access", "We're reviewing your application form... This usually takes 7 days or less, but may occasionally take longer", "Applied Thursday, 2:31 PM". No reviewer feedback or request is shown. Production reads "Inactive" |
| Open testing | **Not available.** The page says "Open testing is available when you have production access" and repeats the pending notice |
| Closed testing, Alpha | Release 90033 (0.9.0-beta.3), "Available to testers on Google Play", full rollout, 178 of 178 countries and regions, updated 2026-12-02 |
| App bundles | 90033 (0.9.0-beta.3, active), 90032 (beta.2, inactive), 90031 (beta.1, inactive); installed base 100 or fewer |
| Managed publishing | **On.** Nothing waits to be published; last published 2026-12-02 |
| Setup | The Dashboard shows no outstanding task |

**Candidate readiness.** The Play file is the AAB, `reflux-1.0.0-rc.1-android.aab`: versionName `1.0.0-rc.1`, versionCode **1000061** (derived from the version: 60 + 1 in the stage digits), package `dev.rsxdevelops.reflux`, signed with the upload key; the checks and the hash are in [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md). 1000061 is higher than every code Play holds (the highest is 90033). Google Play App Signing re-signs it for users. The release workflow refuses any certificate other than the expected upload key.

**The intended route is Open testing, not Production**, once Google approves production access. Until then **release execution on Play waits**. The only track the account has is Closed testing, which is a different audience and a different decision from the developer's stated intent; using it for RC 1 meanwhile would be a new decision, not assumed here.

**The Open testing release, for the developer's session** (none of it done):
1. Confirm the Dashboard shows production access approved and that Test and release, Testing, Open testing offers a release. Read it; do not assume.
2. Choose the countries (Closed testing's 178 are the reference) and check the store listing the testers will see.
3. Create the release; upload the AAB from the candidate run's `release` artifact after checking its SHA-256 against `SHA256SUMS`; release name `1000061 (1.0.0-rc.1)`.
4. Release notes of at most 500 characters: the candidate's `store-whats-new.txt` ([evidence folder](../../../../verification/rc-1-part-7-release/README.md)).
5. Save, review, send for review. With managed publishing on, an approved change waits in Publishing overview until the developer publishes it. **Publishing is the final step, and the developer's.**
6. Record uploaded, sent for review, approved, published and available as separate states, each with its time, in `release/google-play.md`.

**Tester-facing text.** Reflux 1.0.0-rc.1 is a release candidate for 1.0. Install it from the testing link over Beta 3; it keeps the library, profiles, sources and downloads. Report problems to support@rsxdevelops.dev with the platform, version, steps, expected and actual behaviour. The known issues are in the release notes.

## 4. Amazon Appstore

**Read in the Developer Console (app "Reflux", Fire OS / Vega OS).**

| Item | State |
| --- | --- |
| Live App Testing | **Test 1**: release `0.9.0-beta.3`, device OS FOS, started Wed 2 Dec 2026, status **"Test in-progress"**. "Add upcoming version" is offered |
| Release Tracks | "No releases created!"; the app list shows the current version "Not Submitted". **There is no store release** |
| App Setup | The console marks the app "Incomplete" and Release Tracks says "App Setup information is incomplete. You cannot publish this app release unless this is done." (Beta 3's Live App Test started regardless) |
| Vega OS | Not used; the Fire TV build is for Fire OS |

**Candidate readiness.** Amazon takes the APK: `reflux-1.0.0-rc.1-android.apk`, package `dev.rsxdevelops.reflux`, versionCode 1000061, not debuggable ([PHASE-2-RESULTS.md](PHASE-2-RESULTS.md)). The Play file is the AAB; the two are not interchangeable. The version code is higher than Beta 3's 90033.

**Live App Testing is not a store release.**
- **RC 1's route, as its plan names it:** Test 1, "Add upcoming version", upload the APK targeted at Fire TV only, notes from `store-whats-new.txt`, submit the test. Testers who have Beta 3 are offered the update.
- **A Release Tracks submission** is the public store route. It needs App Setup complete, and it is not part of RC 1 unless the developer decides it.

**Missing physical evidence.** No Fire TV Stick or other device is attached (`adb devices` lists none). The captures under `store-assets/` are Beta 3's. They are not used as RC 1's, and nothing was fabricated.

**Capture checklist for the developer's session:** the Fire TV Stick over adb, the candidate's APK installed, a throwaway library of Creative Commons films and no personal media, system UI hidden, 1920 × 1080.

| # | Screen |
| --- | --- |
| 1 | Home with Continue Watching and a row |
| 2 | A film's page with its versions |
| 3 | The player with its controls |
| 4 | Search with Reflux's keyboard |
| 5 | Settings |
| 6 | Beta 3 → RC 1: the library and watch state kept (before and after) |

The same session is RC 1's physical Fire TV acceptance (install, launch, browse, play, controller, data kept).

**Decisions for the developer:** the route (an upcoming version in Live App Testing, or a Release Tracks submission), and whether the App Setup warning needs action first.

## 5. Website

**Audited on the Vercel preview of `rc-1`** (the deployment of `213c1e9`: status Ready, environment Preview). Production was not touched.

| Check | Result |
| --- | --- |
| Routes | `/`, `/download`, `/releases`, `/testing`, `/roadmap`, `/privacy`, `/support`, `/license`, `/docs`: all 200; no `localhost` or LAN address in any |
| Version labels | The home page and `/download` say **Reflux 0.9.0-beta.3** ("a release candidate and then Reflux 1.0 follow when they are ready"). `1.0.0-rc.1` appears only on `/testing`, as "Next: The release candidate", so RC 1 does not read as released |
| Download links | Beta 3's Windows installer and Linux archive on GitHub |
| Checksums | The page's SHA-256 prefixes (installer `579f6abf9d5a0949`, zip `141252e057613…`) match `release/published/0.9.0-beta.3.json` |
| Privacy, support | Present |
| Console | No errors or exceptions on load |
| Performance | One 508 KB script is the only application script, as in Part 5's finding (about 2.6 s to first paint on a throttled phone, 5.8 s simulated). **Not re-measured under throttling in this run and not changed;** Part 5 recorded it as not a blocker |
| Layout | `check-layout` (seven sizes, every page) runs in CI on every push; its result for the candidate commit is in [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md) |

**What the site does at publication.** It shows RC 1 only after `release/published/1.0.0-rc.1.json` is committed and reaches `main` (`released.js`, `roadmap.js`: `since` and `until`). A dry run with a record made from the candidate's own manifest, in a scratch copy and never committed, is in [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md#website-dry-run). No RC download link or checksum is on the site now, and none is added before publication.

**Production is untouched:** no merge to `main`, no change to Vercel settings.

## 6. What this phase leaves for Phase 7.5

[PHASE-5-HANDOFF.md](PHASE-5-HANDOFF.md).

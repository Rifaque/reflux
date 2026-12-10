# Reflux 1.0.0-rc.1: final readiness review (2026-12-10)

> **How to read this review (2026-12-10, at Part 5's close).** Its conditional GO is an assessment of preparation, **not approval to publish**. The developer has since decided that RC 1 is not published with a known major or release-blocking defect, and that Part 6 (Linux qualification and stabilisation) comes before Part 7 (the release) ([closeout](PART-5-CLOSEOUT.md)). Condition C4 has moved on: the developer **applied for production access on 2026-12-10**; it is under Google's review.

This review covers the repository, the hosted runs, the live website, and the two store consoles, read in the developer's signed-in browser. It is meant for the GO or NO-GO decision on an RC 1 **open beta**.

Nothing was published:
- no tag;
- no GitHub release;
- no store upload or submission;
- no production website deployment;
- no production-access application submitted (section 10 explains why).

Each conclusion is labelled Verified, Passed, Failed, Not reproduced, Accepted known issue, Blocked, Not tested or Requires developer decision.

## 1. Verdict: CONDITIONAL GO

The candidate code is suitable for an RC 1 beta. No defect blocks it outright: no data loss, no security problem, no signing or workflow fault. The release candidate cannot go out on every channel yet, though. These conditions are specific to each platform:

| # | Condition | Platform | Who |
| --- | --- | --- | --- |
| C1 | Decide whether B-165, Linux sound breaking up in a VM, ships as a listed known issue | Linux | Developer |
| C2 | Accept B-159 and B-161 as listed known issues | Linux | Developer |
| C3 | Check B-169 (phone Search with the mini-player) on the physical Nothing Phone (2a). If it reproduces, fix it before the Play release | Android | Developer, with a device |
| C4 | Answer Play's production-access questions (they ask only for the developer's own account of the closed test) and get Google's approval, **before any Play open test** | Google Play | Developer |
| C5 | Re-capture the Fire TV screenshots on the physical stick from the RC 1 build | Amazon | Developer, with the stick |
| C6 | Choose the build route: the `rc-1` candidate rule, or merging into `main` | All | Developer |
| C7 | Approve the website's direction and the video; deploy the website only after the GitHub pre-release exists | Website | Developer |

Windows and Linux can be released as a GitHub pre-release once C1, C2 and C6 are decided. Google Play stays on closed testing until C3 and C4 are done. Amazon can add RC 1 to the existing Live App Test after C5.

## 2. Repository state (Verified)

- **Branch:** `rc-1`. This review's commits follow `6ce23c5`: `f90018e` (website wording) and the commit that adds this file. Pushed, equal to `origin/rc-1`, and the working tree is clean.
- **Part 5's commits:** `d50e892` (the Linux fixes), `9b89dad`, `545f0b9`, `dd2a4ae`, `1f5b77f`, `6ce23c5`, `f90018e`.
- **Tags:** none matching `rc.1`, locally or on `origin` (`git ls-remote --tags`: 0).
- **GitHub releases:**
  - `v0.9.0-beta.3`: pre-release, 2026-12-02.
  - `v0.9.0-beta.2`: pre-release.
  - A Beta 2 store-assets draft.
  - None for RC 1.
- **Rehearsal isolation (Verified):**
  - The local branch `rehearsal/1.0.0-rc.1` (worktree under the session scratch folder, commit `ecb70a1`) is not on `origin`.
  - Its only change from its base is `gradle.properties` (`reflux.version=1.0.0-rc.1`) and the changelog heading.
  - No keystore is in Git: the throwaway key is in `~/.reflux-release/`, and only `make-dry-run-key.py` is tracked.
  - `origin/rc-1` has no `release: 1.0.0-rc.1` commit.
- **Version (Verified):**
  - `reflux.version=0.9.0-beta.3` on `rc-1`. That is correct until the promotion commit.
  - No active `0.9.0-rc.N` anywhere ([VERSION-AUDIT.md](../../../../verification/rc-1-part-5-release/VERSION-AUDIT.md)).
  - Beta 3's records keep their version.
  - Nothing presents RC 1 as published: the live site, `CHANGELOG.md` (`Unreleased`), and every Part 5 document say "not released".

## 3 to 5. Phases 1 to 3

- **Phase 1** ([results](PHASE-1-RESULTS.md)): its claims match the tracker, VERIFICATION.md and the evidence folders. Every Linux result is a **VM** result, and none is presented as physical.
- **Phase 2** ([results](PHASE-2-RESULTS.md)): accurate. One correction from this review: the website said RC 1 had "every known issue settled". RC 1 has listed known issues, so the wording is now "known issues fixed or listed" (`f90018e`). Website tests still pass 74/74, the roadmap check passes, and `check-dist` passes.
- **Phase 3** ([results](PHASE-3-RESULTS.md)): accurate. The local rehearsal proves the tooling and the promotion commit's shape. It does **not** prove the hosted candidate run on `rc-1`: that path has never run, because the push rehearsal skips those steps (Risk R3).

## 6. Open issues

| Issue | Severity | State | Assessment |
| --- | --- | --- | --- |
| B-159 dashes in 10-bit HEVC with Intel decoding | High | **Not reproduced** in 170 VM plays, all software-decoded. **Not tested** on Intel hardware: no physical Intel Linux evidence beyond Part 3's one laptop | Supported configuration (Linux, Intel GPU). The known-issue text is accurate and gives `REFLUX_RENDER_HWDEC=no` as the workaround. **Requires developer decision** (accept as known issue) |
| B-161 frames dropped in full screen, 4K HDMI on another GPU | Medium | Part 3: physical, about 1 frame in 90. Phase 1: one valid VM run, which proves nothing about the cross-GPU path | Known-issue text is precise (one laptop, cross-GPU). Workaround: windowed playback. **Requires developer decision** |
| B-165 sound breaks up | not set | **Reproduced** in the CachyOS VM under controlled conditions (no stall, host CPU 13 to 18 %). Reflux caused 118 device errors in its first play after login, then 7 and 3; a tone and `mpv` caused 0 to 1. Method: PipeWire's device error count before and after each item, every 3 s; raw samples in `b165/` | Reproducible in that VM and mostly on the first play. **Not tested** on physical Linux, other distributions, PulseAudio or real sound hardware. No workaround and no root cause, and no buffering was changed. For a *beta* disclosure is reasonable; it would block a stable release until counted on hardware. **Requires developer decision** |
| B-168 KDE maximise leaves content at its old size | not set | Reproduced in the VM, and also on the released Beta 3 tarball (checksum verified) | **Not a regression**. Listed known issue; workaround is full screen or GNOME |
| B-169 phone Search with mini-player open | not set | 2 of 2 on the phone **emulator**. No log was captured. No physical phone was attached for this review (`adb devices`: none) | **Not tested** physically. Workaround: close the mini-player or press Back. Not in the known issues |
| B-061 Windows Skia crash | — | One occurrence | **Accepted known issue** (2026-12-04) |
| DualSense | — | No device | Known gap, carried from Part 4 |

**General review:**
- No new security, credential-storage or data-loss finding.
- `npm audit` (website): 0 vulnerabilities.
- Release tools: 82 tests pass.
- Windows `./gradlew check` passed on the Phase 1 code: 2,009 tests, 0 failed.
- Hosted CI (19 jobs, coverage included) is green on every Part 5 commit.
- Not re-audited here: dependency licences beyond the existing third-party notices; the Android app's network-failure paths. No change touched them.

## 7. Windows and Linux evidence

- **Windows:**
  - Physical: Part 4's qualification, plus this phase's `./gradlew check`.
  - Hosted: the rehearsal's single-process check on a runner.
  - The local rehearsal built and verified the RC 1 installer and zip (throwaway key).
- **Linux:**
  - VMs: Ubuntu 26.04 GNOME, CachyOS KDE and GNOME.
  - `.deb` lifecycle on Ubuntu 26.04: passed.
  - Window suites: 175 tests; the only failure is `FirstRunTest`, which can't drive the GTK look's file chooser (a test limitation).
  - Physical Linux: Part 3 only, on a pre-candidate build.

## 8. Website

**Live production `https://reflux.rsxdevelops.dev` (Verified, 2026-12-10):**
- `/`, `/download`, `/releases`, `/roadmap` and `/privacy` return 200.
- They name `0.9.0-beta.3` as current and no RC 1 version.
- Content-Security-Policy, HSTS and `X-Frame-Options: DENY` are sent.

The production site is the earlier design. Nothing was deployed.

**Redesign on `rc-1`:**
- Checks pass (section 3).
- Vercel builds `rc-1` only as a team-only preview; production deploys from `main` (WEBSITE.md, "Deployment").
- RC 1 appears only once `release/published/1.0.0-rc.1.json` exists. That record is written by the release, so the site can't claim RC 1 early.

**Mobile LCP of `/`:** 3,079 ms in the lab, above the 2.5 s target. This review checked the hero:
- it is loaded eagerly with `fetchpriority=high`;
- its entrance animation is transform-only, the same as the live design, so it isn't hidden while loading.

The delay is render time behind the site's single script: 508 KB, 146 KB gzipped, under Lighthouse's 4× CPU throttle. The live design measured 2,450 ms in the same tool against Vercel, so the redesign is not shown to be better on mobile. It is avoidable: split the code, or defer non-hero work.
- **Classification:** lab result, not field data (the site has no analytics).
- **Not an RC 1 blocker.**
- **Recommendation:** re-measure on the Vercel preview before the website goes to production.

## 9. Google Play Console (read 2026-12-10)

- **Account:** RSX Develops, **personal account**. The 12-testers-for-14-days rule applies to it.
- **App:** `dev.rsxdevelops.reflux`.
- **Tracks:** Production inactive. Open testing inactive (its page redirected to Home). Internal testing inactive. **Closed testing active, track "Closed testing - Alpha"**, release `90033 (0.9.0-beta.3)`, last updated 2 Dec 2026.
- **Managed publishing: on.** Nothing goes live without a separate publish click.
- **Pending changes:** none ("Changes ready to publish" empty; last published 2 Dec 2026).
- **App content:** "You're all caught up", no declaration needing attention.
- **Statistics (last 28 days):** 6 acquisitions, 8 first opens, 10 monthly active devices.
- **Not inspected item by item:** the Data safety answers, the content rating, the store listing's text, and signing details. None shows a task or warning. They were not compared against the RC 1 app line by line in this review (section 14).

## 10. Production access (Verified eligible; not submitted)

The dashboard shows all three criteria **ticked by Google**:
- a closed testing release published;
- at least 12 testers opted in;
- the closed test run with at least 12 testers for at least 14 days.

**Apply for production** is enabled.

This review opened the application and **discarded it unsent**. It has three steps:
1. About your closed test.
2. About your app.
3. Your production readiness.

Step 1 asks, in free text of 300 characters each:
- how testers were recruited;
- how easy recruiting was (a five-point scale);
- the engagement received, including whether testers used every feature;
- a summary of tester feedback and how it was collected.

These are facts about the developer's own recruiting and contact with testers. The repository records the testing programme but not the developer's answers to these questions. Submitting invented answers would be untruthful, so the application is **left to the developer**.

Production access is what makes an **open** test possible for this account. Until Google approves it, Play's RC 1 route is the existing closed track.

## 11. Amazon Developer Console (read 2026-12-10)

- **Account:** the review is complete; one app, Reflux, on Fire OS and Vega OS. The release track reads **Not Submitted**, and the app shows **Incomplete**: it was never submitted to the public store.
- **Live App Testing:** "Test 1", release `0.9.0-beta.3`, Fire OS, started 2 Dec 2026, **Test in-progress**. "Add upcoming version" is available.
- **RC 1 route:** add RC 1 as the upcoming version of Live App Test 1. That keeps it a test and off the public track. Do not use "Release Tracks", which submits to the public store.
- **Vega OS:** listed as a platform by the console, but Reflux has no Vega OS build and claims none. Leave it empty.

## 12. Store listing and assets

- `store-assets/release-1.0.0-rc.1/`: `validate_assets.py --final` passes with 0 errors and 0 warnings.
- **Fresh emulator captures** of the `rc-1` code (its version name still reads 0.9.0-beta.3), labelled as emulator: phone 6, 7-inch tablet 5, 10-inch tablet 5, Google TV 6, the feature graphic.
- **Brand files:** the icons and banners.
- **Fire TV:** 6 screenshots and the background are **Beta 3's physical captures** and must be replaced (C5). The README says so.
- **Checked on the contact sheet:** no debug overlay, no personal data, and the library is Blender open films only.
- **Inherited choice:** the landscape phone screenshot (04) is quarter-turned, as in Betas 2 and 3.

## 13. Demo video

`brag-output-rc1/brag.mp4`: H.264 1920 × 1080 with AAC audio, 37.1 s. Not in Git.

**Looked at:** frames from every scene. It uses the website's real app captures only. The text is legible and the end card says "Release candidate coming soon", with no claim of availability or of 1.0.

**Features shown:** library, a film's versions, sources, the player, continue watching, platforms. All exist in the candidate.

**Two caveats:**
- The sources scene is styled text, not an app screen.
- Nobody has **listened** to the audio; its loudness was measured, about −18 LUFS.

The music (Sascha Ende, CC BY 4.0) is credited on the end card.

**Recommendation:** suitable for the website and the announcement, once the developer has watched it with sound.

## 14. Privacy and policy

The project's defaults:
- statistics off until opted in;
- no third-party analytics or crash SDK;
- credentials in the system's credential store.

These are recorded in CLAUDE.md and the release documents; RC 1 changed none of them. The Trakt client ID is configuration, not a secret (RELEASE.md).

**Not done in this review:** a line-by-line comparison of Play's Data safety and Amazon's privacy answers against the app. Both consoles show no open policy task. The answers were last made for Beta 3, and RC 1 adds no data collection. **Requires developer confirmation** at the console before the RC 1 upload.

## 15. Release workflow and signing

**Read and tested:**
- The workflow's top-level permission is `contents: read`. Only the `draft` job gets `contents: write`, and only to create a **draft** release. Publishing is manual.
- A candidate (`workflow_dispatch`) is signed with the upload key and attested, but is never tagged or drafted.
- `rc-1` accepts only `1.0.0-rc.N`; a stable `1.0.0` is refused there (tested).
- The release job needs an annotated `v<version>` tag on the checked-out commit, on `main`, `hotfix/<version>` or, for an rc version, `rc-1`.
- Promotion requires the candidate run to be a successful manual run of this workflow, on the same commit as the tag.

**Signing:**
- Play App Signing, with the upload key held in GitHub secrets (READINESS.md). `release.py verify` checks the signer against `REFLUX_EXPECTED_SIGNER_SHA256`.
- The local rehearsal used the throwaway key; its files are not distributable.
- **Not verified here:** that the upload-key secrets and the Trakt variable are still set (GitHub doesn't show them).

## 16. Platform readiness

| Platform | Candidate ready | Distribution route ready | Blockers | Recommendation |
| --- | --- | --- | --- | --- |
| Windows (installer, zip) | Yes (rehearsed; the hosted candidate run is the real build) | GitHub pre-release: yes | C6 (route) | Release with RC 1's pre-release |
| Linux (tarball, `.deb` for Ubuntu 26.04) | Yes (VM-qualified) | GitHub pre-release: yes | C1, C2 | Release with the known issues listed, if the developer accepts them |
| Android / Google Play | Yes (versionCode 1000061 rehearsed) | Closed track: yes. **Open testing: no** (production access not yet applied for) | C3, C4 | Closed track first; open test after Google approves production access |
| Android TV / Google TV | Yes (same bundle; emulator only) | As Android | C4 | As Android |
| Fire TV / Amazon | Yes (same APK identity) | Live App Test 1, "Add upcoming version": yes | C5 | LAT update after the re-capture |
| Website | Redesign ready on `rc-1` | Production deploy after the release record | C7; mobile LCP to re-measure | Deploy after the GitHub pre-release |

## 17. Critical and high risks

- **R1, B-159 (High):** an unqualified Intel hardware-decoding path on Linux, with a workaround. Not a code regression.
- **R2, B-165:** reproducible, unexplained sound dropouts in a VM. Its impact on real hardware is unknown.
- **R3, the hosted candidate run on `rc-1` has never run.** If it fails, it fails before anything is tagged or published, so the cost is time, not a bad release. Mitigation: dispatch the candidate run first and read its artifacts before any tag.
- **R4, Play's open beta depends on Google's decision** on production access. Its timing is outside the project's control.

There are no critical risks.

## 18. Conditions

See section 1, C1 to C7.

## 19. Decisions

| Decision | Recommendation | Evidence | Developer action required |
| --- | --- | --- | --- |
| B-165 for RC 1 | Ship as a listed known issue; count xruns on physical Linux during RC 1 | `b165/`, tracker | Accept or hold Linux |
| B-159, B-161 | Accept as listed known issues | Phase 1 §8, §9; tracker | Accept |
| B-169 | Check on the physical phone before the Play upload | tracker B-169 | Run the check |
| Production access | Apply, with your own answers | Play dashboard, all criteria ticked | Fill and submit the form |
| Build route | `rc-1` candidate rule (keeps the website off production until chosen) | READINESS.md §1 | Choose |
| Website direction, video | Approve; re-measure mobile LCP on the preview | Phase 2 results; this §8, §13 | Approve, watch with sound |
| Fire TV screenshots | Re-capture on the stick | store-assets README | Attach the stick |
| GO for RC 1 | **Conditional GO** (section 1) | This document | Decide |

## 20. Recommended release sequence

1. Decide C1, C2 and C6. Check C3 on the phone.
2. Approve the promotion commit `release: 1.0.0-rc.1` on `rc-1`, with the day's date in the changelog heading, then push it. Hosted CI must be green.
3. Dispatch the candidate run on `rc-1`. Check its files: `release.py verify`, the signer, the versionCode.
4. Create the tag `v1.0.0-rc.1` on that commit, run the promotion, and check the draft.
5. Publish the draft as a **pre-release** (not Latest). Write the publication record. Deploy the website through the documented path.
6. Upload to Google Play's closed track (Alpha). Separately, answer the production-access form. After approval, open an open test with the same build.
7. Re-capture Fire TV (C5), then add RC 1 as the upcoming version of Live App Test 1.
8. Gather RC 1 feedback. Then either the stable `1.0.0` process or `1.0.0-rc.2`; never replace RC 1.

## 21. Evidence

- **Hosted runs, all success:**

  | Commit | CI | Release rehearsal |
  | --- | --- | --- |
  | `9b89dad` | 48484406959 | 48484406999 |
  | `dd2a4ae` | 48486998192 | 48486998240 |
  | `6ce23c5` | 48490924559 (19 jobs) | 48490924493 (6 jobs) |

  This review's commits are recorded in VERIFICATION.md when their runs end.
- **Consoles:** read in the developer's browser on 2026-12-10. Nothing was changed; the production-access form was opened and discarded.
- **Evidence folders:** `docs/verification/rc-1-part-5-linux/`, `rc-1-part-5-website/`, `rc-1-part-5-release/`; `store-assets/release-1.0.0-rc.1/`.
- **Not inspected:**
  - the Play store-listing text, Data safety answers and content rating, item by item;
  - Amazon's App Setup pages (General, Store Listing, Pricing, Policies) and the testers on Live App Test 1;
  - the Play tester list itself; Google's tick is the evidence used;
  - a physical phone, the Fire TV, or physical Linux: none was attached or available.

## Addendum: release preparation (2026-12-10, later)

**Website (preview `https://reflux-git-rc-1-rifaques-projects.vercel.app`, commit `5a45703`).** It is team-only; production is unchanged.
- The preview loads with no console errors and shows Beta 3 as current. The Download page lists only Beta 3's files, with their checksums.
- On a desktop the hero is the LCP element at 176 ms over HTTP/2.
- Lighthouse 12.8.2, mobile, against the production build (`scripts/serve.mjs`, no compression):

  | Throttling | Runs | LCP | Main cause |
  | --- | --- | --- | --- |
  | simulated (default) | 3 | 5,808 / 5,826 / 5,832 ms | Render delay 5,256 ms (90 %) |
  | devtools (applied) | 2 | 2,584 / 2,558 ms | Load time 1,290 ms, render delay 650 ms |

  Total blocking time is 0 to 2 ms and script boot-up 83 to 90 ms. The script itself is cheap. The simulated figure is Lighthouse modelling the 497 KB uncompressed script on a slow network before the first paint. Vercel serves the script compressed (146 KB), which is why the earlier deployed figure was 3,079 ms.
- **Not addressed:** the site is still one script, and the mobile LCP is still above 2.5 s in every measurement. This doesn't block RC 1. Splitting the code would fix it.

**Amazon (read 2026-12-10, nothing changed).**
- Live App Test 1 still runs `0.9.0-beta.3` (FOS, "Test in-progress"), and "Add upcoming version" is enabled.
- App Setup:
  - Store listing text is complete.
  - **Images and videos: Incomplete.** The Tablet assets have no screenshots. Reflux targets Fire TV only, as Beta 3 did, which went through Live App Testing in this state.
  - Fire TV assets: icon plus 3 screenshots (Beta 3's).
  - Content rating complete; user data privacy "Saved for review"; the privacy policy URL is set.
- Not done, because each needs an RC 1 file or a decision first: creating the upcoming version, uploading the APK, re-capturing on the Fire TV.
- The procedure is in [release/amazon-appstore.md](../../../../../release/amazon-appstore.md).

**Google Play production access (read 2026-12-10, nothing submitted).**
- The three criteria are still ticked and **Apply for production** is enabled.
- Step 1 can't be passed with empty answers: Next returns to it. So steps 2 and 3 were read from Google's help page (answer 14151465), not from the form:
  - **Step 2, About your app:** target audience; how the app provides value; estimated installs in the first year.
  - **Step 3, Production readiness:** changes made because of the closed test; how readiness was decided.
- Review usually takes seven days or less. If engagement is judged too low, Google may ask for more closed testing. The form was discarded.

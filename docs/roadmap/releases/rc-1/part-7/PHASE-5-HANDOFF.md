# RC 1 Part 7, Phase 7.5: execution handoff

> **SUPERSEDED FOR EXECUTION (2026-12-11). This is historical handoff preparation, not current release authorisation.** The developer postponed release publication until after [Part 8](../part-8/PART-8.md) (Linux distribution compatibility and installer expansion) and the fresh release-readiness process of [Part 9](../part-9/PART-9.md) ([decision](../../../../decisions/DECISIONS.md#2026-12-11--rc-1-part-7-closed-release-postponed-parts-8-and-9-added), [Part 7 closeout](PART-7-CLOSEOUT.md)). Phase 7.5 is recorded as **prepared, not executed**. No release action may be taken by following this document: its candidate details, preconditions, approvals and dates must be revalidated in Part 9, and the candidate it names (`77f4aac`, run 48641121371) is **not automatically the candidate for the eventual release**. The expiry date below is a historical fact about that artifact, not a current deadline. Kept for its structure and as a worked example.


**Status: prepared, not started.** Nothing in this document has been done. Phase 7.5 starts only when the developer gives a separate, explicit release word. A GO or CONDITIONAL GO in [PHASE-4-RESULTS.md](PHASE-4-RESULTS.md) is a recommendation, not that word. Part 7's plan: [PART-7.md](PART-7.md).

A session that executes this phase reads, in this order: this file, [PHASE-4-RESULTS.md](PHASE-4-RESULTS.md) (the verdict and its conditions), [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md) (the candidate), [PHASE-3-RESULTS.md](PHASE-3-RESULTS.md) (the channels), [RELEASE-TRIGGER-MAP.md](RELEASE-TRIGGER-MAP.md), and [RELEASE.md](../../../../release/RELEASE.md). It confirms every fact below against GitHub and the consoles before acting: this file is a record of 2026-12-11.

## 1. Candidate identity

| Item | Value |
| --- | --- |
| Version | `1.0.0-rc.1` (versionCode 1000061; Windows 1.0.61; Debian `1.0.0~rc.1`) |
| Tag to create | `v1.0.0-rc.1`, annotated |
| Source commit (the tag's target) | `77f4aac703545b5b2e00701416171838bb01cabb` on `rc-1` (`fix(release): name the Ubuntu package in the release notes' install steps`) |
| Promotion commit in its history | `1b7d871` ("release: 1.0.0-rc.1"); two commits follow it, a test fix and the release-notes fix, both before the candidate was built |
| Candidate run | **48641121371**, workflow `Release`, `workflow_dispatch`, `candidate: true`, branch `rc-1`, created 2026-12-10T20:32:23Z; attempt 1's "Linux archive and Ubuntu package" job failed on Maven Central's HTTP 429, attempt 2 (that job re-run) succeeded, completed 20:48:10Z |
| Candidate artifacts | `release` (APK, AAB, desktop files, records) and `release-notes`, **kept 14 days: the `release` artifact expires 2026-12-24T20:47:54Z** (about 02:17 IST on 25 December); `linux` and `libmpv` are intermediate |
| CI on the commit | CI run 48630191839, 19 of 19 jobs |
| Rehearsal on the commit | Release run 48630192178, passed on attempt 2 (attempt 1: the same 429); Promote, Draft and Verify skipped |
| Files and SHA-256 | [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md#2-the-candidates-files) |

**If any source file changes before the tag, the candidate is void:** a new commit means a new candidate run, new hashes and a new expiry. Documentation-only commits after `77f4aac` do not change it, but the tag must still point at `77f4aac`, and the promotion run refuses a tag whose commit is not the candidate run's head.

## 2. Preconditions (check before anything else)

1. The developer's explicit release word, and for each of the actions in section 8 its own.
2. `release.yml`, `ci.yml` and `release.py` unchanged since `77f4aac` (`git diff 77f4aac origin/rc-1 -- .github tools/release`).
3. Today is before 2026-12-24T20:47:54Z. `tools/release/release-preflight.sh 1.0.0-rc.1 48641121371` passes (it checks the run, its artifacts, the version, the changelog section, CI on the commit, that `origin/rc-1` holds the commit, that no tag, release or published record exists).
4. The conditions in [PHASE-4-RESULTS.md](PHASE-4-RESULTS.md) are met or accepted in writing by the developer, above all the candidate `.deb`'s `dpkg` lifecycle ([PHASE-1-RESULTS.md](PHASE-1-RESULTS.md#2-the-deb-lifecycle-blocked)).
5. Google Play production access is **approved** (Dashboard) and Open testing offers a release, or the developer has chosen another track in writing.

## 3. Order of operations

| # | Step | Needs approval | Check afterwards |
| --- | --- | --- | --- |
| 1 | Preflight (section 2) | No (read only) | `PREFLIGHT PASSED` |
| 2 | Download the candidate's `release` artifact; verify every SHA-256 against `SHA256SUMS` and `gh attestation verify` each file | No | Hashes equal [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md) |
| 3 | **Create and push the annotated tag** `v1.0.0-rc.1` on `77f4aac` | **Yes** | `git rev-parse v1.0.0-rc.1^{commit}` equals `77f4aac…`; `git cat-file -t v1.0.0-rc.1` is `tag`. The push starts CI and a rehearsal on the tag (harmless) |
| 4 | **Dispatch the promotion**: `gh workflow run release.yml --ref rc-1 -f tag=v1.0.0-rc.1 -f candidate_run=48641121371` (not `candidate: true`) | **Yes** | Jobs Promote, Draft, Verify succeed; a **draft** release exists; the `published-record` artifact exists |
| 5 | Review the draft: notes, assets (the eight public files listed in section 4), no APK or AAB | No | Matches section 4 |
| 6 | **Publish the draft as a pre-release, not Latest** | **Yes** | `gh release view v1.0.0-rc.1 --json isPrerelease,isDraft` is `true`/`false`; assets downloaded again, `sha256sum -c SHA256SUMS`, `gh attestation verify` |
| 7 | Commit `release/published/1.0.0-rc.1.json` (from the `published-record` artifact; `release.py publish-record` wrote it) and update `release/stores.json` and the store runbooks as each store's state becomes true; push to `rc-1` | Part of the above; the push is the developer's | CI green; the website preview shows RC 1 only now |
| 8 | **Google Play:** upload the AAB to the chosen track (Open testing), send for review; then, once Google approves and the developer says so, publish ([PHASE-3-RESULTS.md, section 3](PHASE-3-RESULTS.md#3-google-play)) | **Yes**, for the upload and again for publishing | Record each state with its time in `release/google-play.md` |
| 9 | **Amazon:** the Fire TV captures first ([checklist](PHASE-3-RESULTS.md#4-amazon-appstore)); then Live App Testing, Test 1, "Add upcoming version", the APK, submit | **Yes** | Record each state in `release/amazon-appstore.md` |
| 10 | **Website:** merge `rc-1` into `main` (deploys production) | **Yes** (the developer's, separately) | Section 6 |
| 11 | **Announcement** | **Yes** | None is prepared; none without the developer |
| 12 | Physical acceptance on the developer's devices, then closeout: VERIFICATION.md, the tracker, ROADMAP.md, BETA.md's builds, DECISIONS.md | The developer's | The closeout's checklist |

**Notes.** The candidate `.deb` was left in `Reflux-QA-Ubuntu-26.04`'s `/tmp` for the lifecycle run (cleared at that VM's next boot; the file is in the candidate's artifact). `release/stores.json` drives the website's Android and Fire TV entries (they read "Closed test" today): update it to each store's true state at step 7. The website's "Join the beta" links are the stores' tester routes.

**Rules for the session.** One action at a time; each outward action waits for its own yes; never move or recreate the tag after step 3's push; never rebuild (a defect found later is `1.0.0-rc.2`); never dispatch `candidate: true` again; stop and report if any check fails.

## 4. GitHub release

| Item | Value |
| --- | --- |
| Tag | `v1.0.0-rc.1` on `77f4aac703545b5b2e00701416171838bb01cabb` |
| Title | `Reflux v1.0.0-rc.1` (set by the workflow) |
| Type | **Pre-release**; not marked Latest |
| Notes | The workflow's own, rendered from `CHANGELOG.md`'s `## 1.0.0-rc.1 — 2026-12-11`; checked identical to the candidate's [stored notes](../../../../verification/rc-1-part-7-release/README.md) |
| Assets (5 artifacts and 3 records, 8 files; the candidate's own check: "verified 5 artifacts ... public release") | `reflux-1.0.0-rc.1-windows-x64-setup.exe`, `reflux-1.0.0-rc.1-windows-x64.zip`, `reflux-1.0.0-rc.1-linux-x64.tar.gz`, `reflux-1.0.0-rc.1-linux-amd64.deb`, `reflux-1.0.0-rc.1-libmpv-source.tar.xz`, `SHA256SUMS`, `manifest.json`, `provenance.intoto.json` (the last three are the records) |
| Not on GitHub | `reflux-1.0.0-rc.1-android.apk` (Amazon), `reflux-1.0.0-rc.1-android.aab` (Google Play) |
| Trigger risks | Pushing the tag runs CI and a rehearsal (no publication). Dispatching with `tag` and **without** `candidate_run` would rebuild: never do that. Publishing the draft starts nothing: no workflow listens to release events |
| After publication | Download all assets again; `sha256sum -c SHA256SUMS`; `gh attestation verify` each file; `release.py verify dl --public`; the release page opens |

## 5. Google Play: Open testing

| Item | Value |
| --- | --- |
| Production access at handoff | **PENDING** (applied 2026-12-10 14:31 local; "usually 7 days or less") |
| Open testing at handoff | **Not available** |
| Track to use | **Open testing**, never Production, and only after the Dashboard shows approval |
| File | `reflux-1.0.0-rc.1-android.aab` ([hash](PHASE-2-RESULTS.md#2-the-candidates-files)) |
| Version | name `1.0.0-rc.1`, code **1000061** |
| Signing | Upload key (`release.py verify` and the workflow check the certificate); Play App Signing re-signs for users |
| Release name | `1000061 (1.0.0-rc.1)` |
| Notes | `store-whats-new.txt`, 452 of 500 characters ([evidence](../../../../verification/rc-1-part-7-release/README.md)) |
| Countries | The developer's choice (Closed testing's 178 as reference) |
| Managed publishing | On: an approved change waits in Publishing overview until published |
| Steps | [PHASE-3-RESULTS.md, section 3](PHASE-3-RESULTS.md#3-google-play) |
| If approval has not come | Wait. Do not use Closed testing instead without the developer's decision |

## 6. Website

| Item | Value |
| --- | --- |
| Preview | `https://reflux-git-rc-1-rifaques-projects.vercel.app` (team-only; Vercel Authentication) |
| Today | Beta 3 current; RC 1 only as "next" on `/testing`; no RC link or checksum |
| What changes at publication | Committing `release/published/1.0.0-rc.1.json` makes the download page, releases page, roadmap and testing page present RC 1 from the record: [dry run](PHASE-2-RESULTS.md#website-dry-run) |
| Before merging | The preview of the commit that adds the record: every route 200, the download links reach the published assets, the checksums match `SHA256SUMS`, `npm test`, `npm run build`, `check-dist`, `check-links`, `check-layout --screenshots`, `check-roadmap` green |
| Production | Merging `rc-1` into `main` deploys reflux.rsxdevelops.dev. **Developer's word only.** Order: GitHub pre-release published and record committed first, so nothing points at a missing file |
| After | The live site on desktop and mobile; every download link and checksum; the console |

## 7. Amazon

| Item | Value |
| --- | --- |
| Console at handoff | Live App Test 1 runs `0.9.0-beta.3`, "Test in-progress"; "Add upcoming version" offered; Release Tracks has no release; App Setup reads "Incomplete" |
| File | `reflux-1.0.0-rc.1-android.apk`, Fire TV only |
| Missing | Fire TV captures from the physical stick ([checklist](PHASE-3-RESULTS.md#4-amazon-appstore)); physical acceptance on the stick |
| Route | Live App Testing upcoming version (RC 1's acceptance route) unless the developer chooses a Release Tracks submission, which is a different, public action and needs App Setup complete |

## 8. Actions that need the developer's approval, each on its own

- Create and push the tag `v1.0.0-rc.1`.
- Dispatch the promotion run (it creates the draft).
- Publish the GitHub pre-release.
- Upload the AAB to Google Play; send it for review; publish it on Open testing.
- Upload the APK to Amazon; submit the Live App Test; any Release Tracks submission.
- Merge `rc-1` into `main` (production website).
- Publish an announcement.
- Any push of the publication record and store states to `rc-1`.

None of these was done in Part 7's Phases 7.0 to 7.4.

## 9. If something goes wrong

- **A check fails or a hash differs:** stop; do not tag. The candidate is rebuilt only by a new `candidate: true` dispatch, and only if the developer approves a new candidate.
- **The artifacts expired:** a new candidate run, then a fresh pass through [PHASE-2-RESULTS.md](PHASE-2-RESULTS.md).
- **A defect is found after the tag:** it is `1.0.0-rc.2`'s. The tag, release, files and store builds of RC 1 are never moved, replaced or rebuilt.
- **Maven Central answers 429** in a build job: re-run the failed job (as in the candidate run); it is not a source defect.

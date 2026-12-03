> **Historical (archived 2026-12-03).** Part of the record of the Beta 3 programme (2026-11-29 to 2026-12-02), moved from `docs/release/beta-3-execution/` unchanged apart from its links. Not a current plan. Current documents: [README.md](../../../README.md#documentation); this archive: [history/README.md](../README.md).

# Releasing Beta 3: the morning procedure

What to do once the owner has said **"GO AHEAD: RELEASE REFLUX BETA 3."**, and nothing before it. Everything is built: the files are the candidate's, made and attested by the Release workflow before any tag existed (RELEASE.md, "Release system": candidate and promotion). Nothing here builds again.

| | |
| --- | --- |
| Version | `0.9.0-beta.3`; `versionCode` 90033; Windows 0.9.33; Linux `0.9.0~beta.3` |
| Candidate | Release run **46826961179**, commit **`7113a04`** (its full SHA is in the run and in `manifest.json`) |
| Kept until | 14 days after the run (16 December 2026); after that, a new candidate is needed |
| Local copy | `Documents/Reflux-release-archives/0.9.0-beta.3-candidate-46826961179/` (what was verified and tried) |

## 1. Check (read only, about 1 minute)

```bash
git switch beta-3 && git pull --ff-only
tools/release/release-preflight.sh 0.9.0-beta.3 46826961179
```

It must end `PREFLIGHT PASSED`. If it says `FAIL` anywhere, stop: nothing is published, and the reason is on its line.

## 2. Tag and `main` (immediate; the owner's own commands)

```bash
SHA=$(gh api repos/Rifaque/reflux/actions/runs/46826961179 --jq .head_sha)
git push origin "$SHA:main"                                   # a fast-forward; refused if it is not one
git tag -a v0.9.0-beta.3 "$SHA" -m "Reflux 0.9.0-beta.3"
git push origin v0.9.0-beta.3
```

Pushing `main` also deploys the website (Vercel). It still shows Beta 2 until step 5: the site offers a version only with its publication record.

## 3. Promote the candidate (about 5 minutes, waits on GitHub)

```bash
gh workflow run release.yml --ref main -f tag=v0.9.0-beta.3 -f candidate_run=46826961179
gh run watch "$(gh run list --workflow release.yml -L 1 --json databaseId --jq '.[0].databaseId')" --exit-status
```

The `promote` job checks that the tag is annotated, on `main`, and on the candidate's own commit. It also re-verifies every file against the manifest and the upload key's certificate, and checks each one's attestation. Then `draft` makes the **draft** release (desktop files and records only), and `verify` downloads it on another runner and checks it again. Any failure stops the run, and nothing is published.

## 4. Publish the GitHub pre-release (immediate)

```bash
gh release edit v0.9.0-beta.3 --draft=false --prerelease
```

## 5. The publication record and the website (about 5 minutes; deploy by Vercel)

```bash
RUN=$(gh run list --workflow release.yml -L 1 --json databaseId --jq '.[0].databaseId')
gh run download "$RUN" -n published-record -D /tmp/record
cp /tmp/record/0.9.0-beta.3.json release/published/
git add release/published/0.9.0-beta.3.json && git commit -m "release: record 0.9.0-beta.3"
(cd website && npm ci && npm run build && npm run check-dist)   # the site's own gate
git push origin beta-3 && git push origin beta-3:main
```

The site then offers Beta 3: the installer and the zip for Windows, and the tar.gz for Linux, each with its SHA-256. `npm run check-links` passes once the release is public.

## 6. The stores (the owner's, in their consoles; their review time is theirs)

The files are in the candidate's `release` artifact, and in the local copy above.

- **Google Play, closed testing:** upload `reflux-0.9.0-beta.3-android.aab` to the closed track. Use the What's new text in `notes/store-whats-new.txt` (345 of 500 characters) and the artwork in `store-assets/release-0.9.0-beta.3/google-play/`. Send for review. Google's review takes hours to days. With managed publishing on, an approved change waits under "Changes ready to publish" until **Publish** is pressed, and Publish is tester distribution: it needs the owner's word. (OD-12 was written as "Beta 2 was never uploaded there"; in fact Beta 2, 90032, had been live on Closed testing - Alpha since 2026-11-22, and Beta 3 replaced it there.)
- **Amazon, Live App Test:** add the upcoming version and upload `reflux-0.9.0-beta.3-android.apk`, then remove the copied older APK. Supported devices are Fire TV only. Use the artwork in `store-assets/release-0.9.0-beta.3/amazon-appstore/`, then submit the test (release/amazon-appstore.md). **Submitting makes the build available to the test's testers once Amazon processes it; there is no hold, so it needs the owner's explicit word.** Amazon's processing takes up to a day.
- Neither is public production: both are the beta's own tracks.

## 7. After

- `release/stores.json` changes only if a listing's state changes.
- Announce to testers (BETA.md, "Beta operations"); this is the owner's.
- Rollback: a published version is never replaced. Halt store rollouts, withdraw the site's link by reverting the record commit, and ship `0.9.0-beta.4`.

## Times

| Step | Operator time | Waits on |
| --- | --- | --- |
| 1 Preflight | 1 min | Nothing |
| 2 Tag, `main` | 1 min | Nothing |
| 3 Promote | 1 min to start | GitHub, about 5 min |
| 4 Publish | Seconds | Nothing |
| 5 Record, site | 2 min | Vercel, about 2 min |
| 6 Stores | 5 to 10 min of uploads | Google's and Amazon's review, hours to days |

## What happened (2026-12-02)

The owner gave the word, "GO AHEAD: RELEASE REFLUX BETA 3.", on 2026-12-02, and authorised each store step by name (DECISIONS.md, 2026-12-02). Times are IST (UTC+5:30). The running record: [the checkpoint](PHASE-3-4-CHECKPOINT-2026-12-02.md), "Release".

| Step | What was done | Evidence |
| --- | --- | --- |
| 1 Preflight | `PREFLIGHT PASSED` (twice); the six files checked against `SHA256SUMS` and `manifest.json` just before promotion; every attestation verified | The checkpoint |
| 2 Tag, `main` | `main` `0420a79..7113a04` (a fast-forward); annotated `v0.9.0-beta.3` (tag object `49eb2f0`) on `7113a04` | `git ls-remote` |
| 3 Promote | Release run **46856456836**, `tag=v0.9.0-beta.3`, `candidate_run=46826961179`: success, no build job ran; the draft verified independently | The run |
| 4 Publish | Pre-release published 15:43:47 (10:13:47 UTC); its seven assets' digests equal the archive's | https://github.com/Rifaque/reflux/releases/tag/v0.9.0-beta.3 |
| 5 Record, site | `release/published/0.9.0-beta.3.json` (byte-identical to the candidate's `manifest.json`), `4d795de`; `check-dist` 0 problems; `beta-3` and `main` at `4d795de`; the production site offers Beta 3's three desktop files with their SHA-256 | https://reflux.rsxdevelops.dev/download |
| 6 Google Play | Uploaded (by the owner's drag) and saved before this session; **sent for review** about 15:30; **approved** by about 15:42; **published** "Released on Dec 2 3:43 PM", "Available to selected testers", Closed testing - Alpha, 100 % | Play Console, release 90033 |
| 6 Amazon | Live App Test 1, upcoming version `0.9.0-beta.3`: APK 90033 (the owner dragged it in), DRM No, the copied 90032 removed, Fire TV only (86 devices), tester group Reflux, Beta 3's artwork; **submitted** about 15:42, "Test submitted"; **live** by about 15:48, "Test in-progress" (Beta 2 no longer listed) | Amazon console, Live App Testing |

Not done here: the testers' announcement (BETA.md, "Beta operations"; the owner's); an install from Play or Beta Hub on a device.

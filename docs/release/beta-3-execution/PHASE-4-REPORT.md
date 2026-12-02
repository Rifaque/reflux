# Phase 4 report: Beta 3 prepared for release (2026-12-02)

The owner's overnight mandate of 2026-12-01 and its continuation of 2026-12-02: prepare everything up to publication, and publish nothing. Evidence: [VERIFICATION.md](../../verification/VERIFICATION.md), "Beta 3 Phase 3 and Phase 4". The procedure for the owner's word: [BETA-3-RELEASE-RUNBOOK.md](BETA-3-RELEASE-RUNBOOK.md).

## A. Summary

| | |
| --- | --- |
| **Verdict** | **READY WITH EXTERNAL STORE PROCESSING PENDING.** Everything that can be prepared here is built, checked and recorded. The owner's word publishes the GitHub pre-release and the website in about 15 minutes. The two stores need the owner's uploads, then their reviews |
| Phase 3 | **Accepted** (2026-12-02): [closeout](PHASE-3-CLOSEOUT-AND-REPOSITORY-HANDOVER.md) |
| Candidate | `0.9.0-beta.3`, versionCode 90033, commit `7113a04`, Release run **46826961179** |
| CI on it | 46826944804: green, every job, attempt 1; the rehearsal 46826944834 green |
| Published | Nothing: no tag, `main` unchanged, no release, no store upload, no tester given anything |

## B. The release candidate

| File | Bytes | SHA-256 | Goes to |
| --- | --- | --- | --- |
| `reflux-0.9.0-beta.3-windows-x64-setup.exe` | 92,642,325 | `579f6abf9d5a094920f21ef099f5648c34e356a54db742c7245021f9329bd61c` | GitHub release |
| `reflux-0.9.0-beta.3-windows-x64.zip` | 107,570,713 | `141252e0576130f84b6bb470fdd5ffb065da10deeb35a47e989347644ae9da00` | GitHub release |
| `reflux-0.9.0-beta.3-linux-x64.tar.gz` | 92,895,771 | `af2c0e4ab0fee0101b450582bf713af6e020b52e69ef34998bcfaaa27859a974` | GitHub release |
| `reflux-0.9.0-beta.3-libmpv-source.tar.xz` | 62,568,712 | `53853ac9089204270fcd4db16ce6e3d5660af0f41dde765c3fb12a489d1c9bfa` | GitHub release (LGPL source) |
| `reflux-0.9.0-beta.3-android.aab` | 11,966,830 | `d49bda0e131eb511aa16c0670e2601a1cae82ca66293fb13508f1e60172fd83e` | Google Play |
| `reflux-0.9.0-beta.3-android.apk` | 6,815,593 | `d79c76a5c36cef32522c608da8afa0846e99edf04f79d9ea01c89ddc07fa6f8f` | Amazon Appstore |

- **Signing:** the APK and AAB are signed with the upload key; the certificate SHA-256 is `288c3810…1370`, the repository variable's. Windows' files are **unsigned**, by decision; the installer says nothing to the contrary. Linux needs no signature.
- **Provenance:** every file is attested by GitHub to this repository, `release.yml` and commit `7113a04`, and was checked here with `gh attestation verify`.
- **Where:** the run's `release` artifact, kept until 16 December 2026, and a copy in `Documents/Reflux-release-archives/0.9.0-beta.3-candidate-46826961179/`.

## C. What Phase 4 did

| Part | Result |
| --- | --- |
| Release workflow | `candidate` (signed and attested, before a tag) and `candidate_run` (promotes those files: tag, `main`, signer, hashes, attestations, notes checked again). [Preflight](../../../tools/release/release-preflight.sh): reads only, fails closed |
| CI | Windows' UI tests in the same four shards as Linux's; no limit raised; every test asked for on both |
| Windows installer | Inno Setup 7.1.1 (pinned), for one person, no administrator, Reflux's own look, update in place, user data never touched, uninstall keeps the library. Tested: fresh, update, downgrade refused, cancel and kill midway, a locked file, a running Reflux, refused folders, uninstall (RELEASE.md, "The Windows installer") |
| Linux | The tarball (the only Linux format). It starts on Ubuntu 22.04 and 24.04, Debian 12, Fedora 41 and Arch, with and without libmpv, and writes and removes its menu entry; in the VM its dock icon is right |
| Upgrade from Beta 2 | Beta 2's library is read by Beta 3 unchanged; no schema change; Beta 2 reads it again after |
| Website | Redesigned (WEBSITE.md); every check green; the Vercel preview of `beta-3` serves it. Beta 3 and its installer appear only with Beta 3's publication record (runbook, step 5) |
| Store assets | `store-assets/release-0.9.0-beta.3`: LaunchFrame 2.0.0, 0 errors and 0 warnings. Play phone 6, 7" tablet 5, 10" tablet 5, Android TV 6, feature graphic, icon, TV banner; Amazon Fire TV 6 (from the physical stick), icon, background. Zip: `Documents/Reflux-release-archives/Reflux-0.9.0-beta.3-store-assets.zip` |
| Notes | CHANGELOG.md's `0.9.0-beta.3`; the stores' What's new, 345 of 500 characters; BETA-NOTES.md's Beta 3 |
| Found | B-119 (televisions: Back from Quick View put focus on the navigation), fixed before the candidate |

## D. The stores

| | Google Play | Amazon Appstore |
| --- | --- | --- |
| Package ready | AAB above, signed, attested | APK above, signed, attested |
| Uploaded | **No** | **No** |
| Submitted for review | **No** | **No** |
| Public | No | No |
| Why not | No browser was connected to this session, and the browser tool refuses uploads over 10 MB (the AAB is 11.97 MB) | The same |
| Owner's step | Closed testing: upload, notes, send for review (runbook, step 6) | Live App Test: add the upcoming version, upload, Fire TV only, submit |

## E. Open, named

1. **The Windows window suite on the final code:** 139 of 140 pass or skip as before. The one failure is B-121: a test that cannot minimise its window with this PC's present display layout. It fails the same way on the morning's code, and the packaged app minimises correctly. **Windows closes with a film playing** were not achieved from a real process, because Windows rightly kept the owner's window in front. Closes of the candidate's own installed build: 50 of 50 exited.
2. Physical Pad 7, Nothing Phone and a physical Ubuntu desktop were not used.
3. Nobody has listened or looked: sounds, motion, the installer's real title bar, high-contrast mode and Narrator.
4. The promotion job has run only as far as the steps that can run without a tag: verification and attestation here, and actionlint. Its first full run is the release itself, and it stops at any failure.

# RC 1 Part 7, Phase 7.2: results (2026-12-11)

> **Part 7 is closed (2026-12-11);** this is its historical record. Release publication is postponed to after [Part 8](../part-8/PART-8.md) and [Part 9](../part-9/PART-9.md): see the [closeout](PART-7-CLOSEOUT.md). The candidate it describes is evidence, not the candidate for the eventual release.


Plan: [PART-7.md](PART-7.md#phase-72-candidate-build-and-artifact-verification). Evidence: [docs/verification/rc-1-part-7-release/](../../../../verification/rc-1-part-7-release/README.md). Nothing was tagged, drafted, released, uploaded, submitted or deployed.

## 1. Verdict

**PASS WITH LIMITATIONS.** One signed candidate was built from one frozen commit and verified. The limitations: no Android or Fire TV device was attached, the Windows installer was not run on this machine, and the `.deb`'s `dpkg` lifecycle is blocked ([PHASE-1-RESULTS.md](PHASE-1-RESULTS.md#2-the-deb-lifecycle-blocked)).

| Item | Result |
| --- | --- |
| Source frozen | **PASS**: `77f4aac703545b5b2e00701416171838bb01cabb` on `rc-1`, pushed, clean |
| Version audit | **PASS**: `1.0.0-rc.1` everywhere it is declared; no `0.9.0-rc` outside historical documents |
| CI on the commit | **PASS**: run 48630191839, 19 of 19 jobs |
| Release rehearsal on the commit | **PASS** on attempt 2 (run 48630192178); attempt 1 failed on Maven Central's HTTP 429 |
| Candidate run | **PASS** on attempt 2 (run 48641121371); attempt 1 failed on the same 429 |
| Artifacts built, inspected, checksummed | **PASS** |
| Signing and attestations | **PASS** |
| Smoke tests | Windows zip **PASS** (physical); Linux archive **PASS** (VM); installer, `.deb` lifecycle, Android, Fire TV **NOT RUN** |
| Publication | **None** |

## 2. The candidate's files

**Candidate:** workflow `Release`, `workflow_dispatch` with `candidate: true` (the only input), branch `rc-1`, run **48641121371**, created 2026-12-10T20:32:23Z (2026-12-11 02:02 IST), attempt 2 completed 20:48:10Z. Dispatched once. No tag, draft or release was created.

| File | Bytes | SHA-256 | Distribution |
| --- | --- | --- | --- |
| `reflux-1.0.0-rc.1-android.aab` | 12,083,826 | `0e1c585d234ff5a5d65ba3aecb20bda4846416302e36ae155f47f295932551d5` | Google Play |
| `reflux-1.0.0-rc.1-android.apk` | 6,864,737 | `60f3ce650dfdb6b504de407c5f09c4181a97f49c464c17e43ad19381e421f579` | Amazon |
| `reflux-1.0.0-rc.1-windows-x64-setup.exe` | 95,970,873 | `71f5175caeca9f3a2d6b7222d306a85a6f0596b0df62457311d45fe3cd14b49e` | GitHub |
| `reflux-1.0.0-rc.1-windows-x64.zip` | 110,909,104 | `ca60c4b33a821eb82fbe9f1c5b41e507e2173e95affc4b454c3c64341993594e` | GitHub |
| `reflux-1.0.0-rc.1-linux-amd64.deb` | 85,526,832 | `06dd80f18b5a594699372693b051daec3c10cc5d300355e28c05f06b74effb6a` | GitHub |
| `reflux-1.0.0-rc.1-linux-x64.tar.gz` | 96,206,692 | `e1264d64d6db618e0a9b5b22b1e30ca39e009f7bf0b06d36514d1cc25e9f3afc` | GitHub |
| `reflux-1.0.0-rc.1-libmpv-source.tar.xz` | 62,568,712 | `53853ac9089204270fcd4db16ce6e3d5660af0f41dde765c3fb12a489d1c9bfa` | GitHub |
| `SHA256SUMS`, `manifest.json`, `provenance.intoto.json` | 512, 3,154, 2,608 | records | GitHub |

- **Retention:** the `release` artifact (these files) was created 2026-12-10T20:48:04Z and **expires 2026-12-24T20:47:54Z** (about 02:17 IST on 25 December). `release-notes` expires 20:48:05Z the same day. The tag and the promotion must happen before then ([risk R19](RISK-REGISTER.md)).
- **The libmpv source archive** has the same SHA-256 as Beta 3's and Part 5's rehearsal, a cross-check that the Windows libmpv is the pinned build.
- **The Android file differences:** Google Play takes the AAB, Amazon the APK ([PHASE-3-RESULTS.md](PHASE-3-RESULTS.md)). Neither goes to GitHub.

## 3. Source and CI

| Item | Value |
| --- | --- |
| Branch, commit | `rc-1`, `77f4aac703545b5b2e00701416171838bb01cabb` ("fix(release): name the Ubuntu package in the release notes' install steps"), equal to `origin/rc-1` at dispatch; working tree clean (uncommitted Part 7 documents were not part of it) |
| Commits since Phase 7.0 | `aac1853` (changelog: the Android Search known issue; the store text leads with general changes); `1b7d871` (`release: 1.0.0-rc.1`, the version and the changelog heading only); `aa28d18` (a website test accepted a promoted changelog heading: it failed on the promotion version); `77f4aac` (the release notes name the Ubuntu package) |
| CI | Run 48630191839: 19 of 19 jobs. (Run 48630017996 on `aa28d18` was cancelled by the next push, as the workflow's concurrency rule does) |
| Rehearsal | Run 48630192178: attempt 1 failed (Linux job: Maven Central HTTP 429 for `gradle-plugin-internal-jdk-version-probe-1.12.1.pom` in `:desktop:app:checkRuntime`); attempt 2, the failed job re-run, passed: Linux archive and Ubuntu package, Windows libmpv, Android, Windows, and provenance succeeded; Promote, Draft, Verify skipped as expected. Recorded as a rate limit, not a source defect ([R18](RISK-REGISTER.md)) |
| Local tests | `tools/release` 82 tests OK; website `npm test` 74 pass, `build`, `check-dist` 26 pages 0 problems, `check-roadmap` 0 problems; `check_links.py` 0 broken |
| Source changes | None to the application. Release tooling: `release.py`'s notes template names the `.deb`. Website tests: one assertion. Changelog: one known issue, one bullet moved |

## 4. Version audit

`reflux.version=1.0.0-rc.1` (`gradle.properties`, its only declaration); the changelog section `## 1.0.0-rc.1 — 2026-12-11`; `git grep` for `0.9.0-rc` or `0.9.0~rc` outside documents and store assets: 0 matches. Everything else is derived and was read from the built files:

| Where | Value | Read from |
| --- | --- | --- |
| Android versionName, versionCode | `1.0.0-rc.1`, **1000061** (higher than 90033) | APK (`aapt2`) and AAB (manifest and `release.py verify`) |
| Windows | 1.0.61 (file and product version); the installer's product version `1.0.0-rc.1` | `Reflux.exe`, `setup.exe` version resources |
| Debian | `1.0.0~rc.1` (sorts after `0.9.0~beta.3`, before `1.0.0`) | the package's control data |
| About and logs | `Reflux 1.0.0-rc.1 (77f4aac)`, not "modified" | both launches' `reflux.log` |
| Website | Unchanged: shows Beta 3 until a record exists ([dry run](#website-dry-run)) | |

## 5. Verification of the artifacts

**Independent of the workflow**, after downloading the `release` artifact (a 469 MB zip: the first download method stalled, so it was fetched in ranges and reassembled; zip CRC test passed):

| Check | Result |
| --- | --- |
| `sha256sum -c SHA256SUMS` | 5 of 5 OK |
| Own SHA-256 of all 7 package files | equal to the values the workflow logged |
| `release.py verify` on the folder | "verified 7 artifacts of Reflux 1.0.0-rc.1 (77f4aac)" |
| `gh attestation verify` (repository, signer workflow `release.yml`, source digest `77f4aac…`) | all 7 files attested |
| APK | package `dev.rsxdevelops.reflux`, versionCode 1000061, versionName `1.0.0-rc.1`, targetSdk 36, not debuggable, leanback and touchscreen-optional (TV), 4 ABIs; v2 signature verifies |
| Signing certificate | SHA-256 `288c3810d9509c9732fccc333ff17813db4a73a228ca2f6773b148537c3b1370`, equal to the repository variable `REFLUX_UPLOAD_CERT_SHA256` and to Beta 3's APK signer; the AAB carries the same certificate |
| Windows files | x64; `Reflux.exe` 1.0.61; **unsigned by decision** (SHA-256 and provenance instead); `libmpv-2.dll` equals the pin in `libmpv-windows.properties` |
| `.deb` | `Package: reflux`, `1.0.0~rc.1`, amd64, `Depends` includes `libmpv2`; `/opt/reflux/bin/Reflux` 0755 root; menu entry with `StartupWMClass=reflux`; icons 48 to 512 px; the four maintainer scripts byte-identical to the repository's; lintian (in the Ubuntu VM): only the tags RELEASE.md lists as expected |
| Linux archive | one folder, `bin/Reflux`, runtime and libraries; starts ([below](#6-smoke-tests)) |

## 6. Smoke tests

| Test | Environment | Result |
| --- | --- | --- |
| Windows zip: extract to a scratch folder, `REFLUX_HOME` in scratch, start, close | **Physical**, Windows 11 (the developer idle 2 h 18 min; no input sent; their Beta 3 install and data untouched) | **PASS**: `Reflux 1.0.0-rc.1 (77f4aac) started`, one process, responding, closed in 0.9 s, nothing left; hardware decoding found (H.264, HEVC, AV1, VP9 up to 3840 × 2160) |
| Windows installer | not run | **NOT RUN.** It shares Beta 3's install identity and would update the developer's own installation. Part 5's local rehearsal and the hosted lifecycle check (`check_windows_lifecycle.ps1`, in the rehearsal) cover its build; a clean-machine run belongs in `Reflux-QA-Windows-11`, which needs a signed-in guest session |
| Linux archive: extract, start in the VM's GNOME session (XWayland), close | **VM** (`Reflux-QA-Ubuntu-26.04`) | **PASS**: `Reflux 1.0.0-rc.1 (77f4aac) started`, window class `reflux.reflux`, gone when closed; software decoding only (no VA-API in the VM) |
| `.deb`: dependency resolution and upgrade plan by `apt-get -s` | **VM**, no root | **PASS** (a simulation only) |
| `.deb`: install, upgrade, removal, purge, reinstall | — | **BLOCKED** (no root) |
| Android APK and AAB on a device | — | **NOT RUN**: no device attached; static checks above only |
| Fire TV | — | **NOT RUN**: no stick; Amazon captures and acceptance remain ([PHASE-3-RESULTS.md](PHASE-3-RESULTS.md#4-amazon-appstore)) |

No release or store file was installed over a store build. The VM was shut down after the checks and nothing of the candidate was left in it except the `.deb` in `/tmp` for the developer's lifecycle run.

## Website dry run

Done in a scratch copy of the candidate commit (never committed, never pushed): `release.py publish-record` with the candidate's manifest wrote `release/published/1.0.0-rc.1.json` ("Reflux 1.0.0-rc.1, 77f4aac"), then the website's tests (74 pass), build and `check-dist` (26 pages, 0 problems) ran.

| Page | With the record |
| --- | --- |
| Home, `/download`, `/testing`, `/roadmap` | Reflux 1.0.0-rc.1 as a release candidate ("not the stable release: it is being tested for Reflux 1.0"); no `0.9.0-beta.3` left on the home, download and testing pages |
| `/download` | Windows installer and zip, the `.deb` ("for Ubuntu 26.04") and the tar.gz, each linking to `releases/download/v1.0.0-rc.1/…` with the right SHA-256 prefix (`71f5175c…`, `ca60c4b3…`, `06dd80f1…`, `e1264d64…`) and `SHA256SUMS` |
| `/releases` | RC 1 first, Beta 3 and earlier below |
| Android and Fire TV entries | Still "Test version, by invitation", "Closed test": taken from `release/stores.json`, which Phase 7.5 updates with each store's real state |

## 7. Provenance

| Item | Value |
| --- | --- |
| Source commit | `77f4aac703545b5b2e00701416171838bb01cabb` |
| Candidate run | 48641121371 (attempt 2); built at 2026-12-10T20:45:58Z by `github-actions` |
| CI | 48630191839 |
| Rehearsal | 48630192178 (attempt 2) |
| Files, hashes | Section 2 |
| Retention | `release` expires **2026-12-24T20:47:54Z** |
| Build warnings | None recorded; the only failures were the 429s |
| Device limits | Android and Fire TV: not run |

**If source changes after this point the candidate is void** and must be rebuilt: only documents changed after `77f4aac` in this run, and the tag must point at `77f4aac`.

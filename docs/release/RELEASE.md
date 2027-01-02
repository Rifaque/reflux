# Reflux Release Readiness

What stands between the source tree and builds that can be handed to testers and the public: the release process, the platform matrix, and the checklists each stage must pass. The product plan is [ROADMAP.md](../ROADMAP.md) and the beta's gate [BETA.md](BETA.md); the milestones that built the release system (M6, M7, M11) are archived in [BETA-1.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-1.md#milestones). The sections after the checklists keep their original names, which code comments cite.

## Releasing a version (the unified process, Phase 4)

One process for every platform, from an approved scope to publication. Steps marked **automated** run in the release workflow (`.github/workflows/release.yml`) or `tools/release/release.py`; steps marked **owner** are never automated, and nothing is published without the owner's explicit approval for that action.

| # | Step | Who / what | Evidence it holds |
| --- | --- | --- | --- |
| 1 | Scope and version approved (VERSIONING.md: never changed without the owner's request) | Owner | BETA.md's gate, DECISIONS.md |
| 2 | Code frozen: the tracker reconciled, no open blocker | Agent, owner accepts | Tracker summary |
| 3 | CI green on the commit (`ci.yml`: check on Windows and Linux, Android, website, release tools and doc links, workflow lint, secret scan) | Automated | The run |
| 4 | Promotion commit `release: <version>` (version and changelog heading only) and an annotated tag `v<version>` | Owner authorises; agent prepares | VERSIONING.md |
| 5 | Release workflow by hand with the tag: Android APK and AAB (R8, signed with the upload key from GitHub's secrets), Windows zip (source-built LGPL libmpv bundled) and the installer with the same contents, Linux tarball, libmpv source, `SHA256SUMS`, `manifest.json`, provenance | Automated | Attestations verified in the job |
| 6 | Artifact validation: identity, package, signer, versions, hashes; the draft verified again on another OS | Automated | `release.py verify`; the verify job |
| 7 | Release notes and store "What's new" from CHANGELOG.md | Automated (`release.py notes`) | B-075 fix |
| 8 | Store artwork for the release (`store-assets/release-<version>/`, LaunchFrame) | Agent | `validate_assets.py --final` |
| 9 | Draft GitHub release (desktop files and records only) | Automated | Draft visible to writers only |
| 10 | Publish the GitHub release (pre-release for a beta) | **Owner** | Immutable release; `release.py publish-record --github-release` writes `release/published/<version>.json` |
| 11 | Upload the AAB to the Play track (closed testing for a beta) and the APK to Amazon (Live App Test for a beta), with notes and artwork | **Owner** (runbooks: `release/google-play.md`, `release/amazon-appstore.md`) | Consoles |
| 12 | Website: the publication record and `release/stores.json` committed; merged to `main`, which Vercel deploys | **Owner** merges | `check-dist` proves the download page matches the record |
| 13 | Announce to testers (BETA.md, "Beta operations") | **Owner** | — |

### Platform matrix

| Platform | Artifact | Signing | Channel (beta → 1.0) | Install | Upgrade | Owner-only steps |
| --- | --- | --- | --- | --- | --- | --- |
| Android phone, tablet, Android TV / Google TV | `reflux-<v>-android.aab` (`dev.rsxdevelops.reflux`, `versionCode` derived, VERSIONING.md) | Upload key in GitHub secrets; Play App Signing | Play closed testing → production (after 12 testers × 14 days) | From Play | Play update, same package and signer | Console upload, rollout, TV form factor review, Watch Next certification |
| Fire TV (Fire OS 7+, not Vega OS) | `reflux-<v>-android.apk` (the same package and signer) | Same upload key (Amazon re-signs or keeps per its console choice) | Amazon Live App Testing → submission | From the Appstore (Beta Hub for testers) | Appstore update | Console upload, LAT invitations, submission |
| Windows x64 (10, 11) | `reflux-<v>-windows-x64-setup.exe` (the installer) and `reflux-<v>-windows-x64.zip`, the same files, with libmpv bundled and its source beside them | **Unsigned** by decision until G-WIN (SmartScreen may warn; SHA-256 and provenance published) | GitHub pre-release → release | Run the installer (for one person, no administrator), or extract the zip and run `Reflux.exe` | Run the newer installer, or replace the zip's folder; the library lives in `%LOCALAPPDATA%\Reflux` (`DesktopEnvironment.kt`), untouched | Publish the release; G-WIN (signing) before 1.0 |
| Linux x64 | `reflux-<v>-linux-amd64.deb` for Ubuntu 26.04 (depends on `libmpv2`; from RC 1), and `reflux-<v>-linux-x64.tar.gz` for every distribution (needs the distribution's libmpv) | Unsigned archive; SHA-256 and provenance | GitHub pre-release → release | Extract and run `bin/Reflux` in a desktop session (X11 or XWayland, OpenGL, fonts: what every desktop has); Reflux names the libmpv command when it is missing; `bin/install-desktop-entry` adds a per-user menu entry with Reflux's icon, matched to its window class `reflux` (after Beta 2) | Replace the folder; the library lives in `$XDG_DATA_HOME/reflux` (default `~/.local/share/reflux`), untouched | Publish; decide further formats from beta reports (ROADMAP.md, V1.3) |

**Where users get each:** the website's Download page (from the publication record and `release/stores.json`, never typed), which routes Android and TV to the stores and desktop to the GitHub release with checksums.

**Publishing a built candidate: the commands** (used for Beta 3 on 2026-12-02). Nothing is built again. `<run>` is the candidate's Release run, `<version>` its version; every step that publishes needs the developer's word. A candidate's artifacts are kept for 14 days.

```bash
tools/release/release-preflight.sh <version> <run>          # reads only; stop unless it ends PREFLIGHT PASSED
SHA=$(gh api repos/Rifaque/reflux/actions/runs/<run> --jq .head_sha)
git push origin "$SHA:main"                                  # a fast-forward; a release candidate (rc.N) does not move main
git tag -a v<version> "$SHA" -m "Reflux <version>" && git push origin v<version>
gh workflow run release.yml --ref main -f tag=v<version> -f candidate_run=<run>   # promote, draft, verify
gh release edit v<version> --draft=false --prerelease        # after the run is green; publishes the pre-release
gh run download <promotion run> -n published-record -D <folder>   # copy <version>.json into release/published/, commit
(cd website && npm ci && npm run build && npm run check-dist)     # before pushing the record, which deploys the site
```

Then the stores ([google-play.md](../../release/google-play.md), [amazon-appstore.md](../../release/amazon-appstore.md)): submitting an Amazon Live App Test makes the build available to its testers once processed, with no hold. A published version is never replaced: halt store rollouts, revert the record commit and ship the next version.

**Phase 4's rehearsal of this process** (the build, verification and staging steps locally, with the throwaway dry-run key; nothing published): [BETA-2.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-2.md), "Phase 4: release preparation".

## Beta entry checklist (`0.9.0-beta.1`)

Archived with its state of 2026-11-16 in [BETA-1.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-1.md#beta-1-entry-checklist).

## Beta Season (17 November to 15 December 2026)

Fix-only (ROADMAP.md, "Beta Season"): a fix is permitted only for a release blocker, a crash or data loss, security or privacy, a critical playback failure, or a serious platform compatibility defect, and states its regression risk. A new `0.9.0-beta.N` is cut only when permitted fixes justify one, through the release checklist below; never for a cosmetic issue. `v0.9.0-beta.1` was published on GitHub as a **pre-release** on 2026-11-17 (owner-authorised; not marked Latest; same tag, commit, and assets; re-verified by `release.py publish-record --github-release`, record `release/published/0.9.0-beta.1.json`). Each platform's 1.0 path is separate (ROADMAP.md, "Beta Season"; Amazon: release/amazon-appstore.md, "V1 production runbook"). No Windows installer is part of the beta: none is built or tested, and adding one needs a new build, so it is a 1.0-or-later decision; the zip is the supported form, with extraction, SmartScreen, update, and removal steps on the website.

## Release checklist (every build given to anyone outside CI)

- [ ] Built by CI from a clean tree at a tagged commit; version follows VERSIONING.md (no hand-written `versionCode`).
- [ ] Full `check` green (with an Android SDK it includes `checkDebugPlatformApi`, the Java-on-old-Android check); Android unit tests and lint green; instrumented tests run on at least one phone and one television image, and on a device at Android's oldest supported level in practice (a Fire OS device, API 28 or 30).
- [ ] Release build smoke-tested on a device per platform: first run, a folder, a server, playback, resume, a download.
- [ ] Upgrade from the previous build tested (data kept, migrations applied).
- [ ] No credential, token, or test account in the build, its resources, or its logs; the metadata provider's Client ID (an application identifier, not a secret) comes from the build environment.
- [ ] Changelog entry written in user terms; known issues listed.
- [ ] Store or download artifacts checksummed and with provenance (`tools/release/release.py`); Windows unsigned by decision, with the download page's notice.
- [ ] VERIFICATION.md has a dated section for the build.

## 1.0 checklist (in addition)

- [ ] The V1 acceptance criteria in ROADMAP.md hold on every V1 target.
- [ ] `1.0.0` is the final release candidate's commit with only the version changed.
- [ ] Store listings final on Google Play and the Amazon Appstore; desktop downloads on the website.
- [ ] Website in its 1.0 state (W4, M13): stable store and download links, final documentation, release notes, support and legal pages current.

## Release system (M6)

One release identity, one tool, and no version typed anywhere but `reflux.version` (VERSIONING.md).

| Piece | What it owns |
| --- | --- |
| `reflux.version` in `gradle.properties` | The product version, the only declared one |
| `./gradlew releaseInfo` (root build) | `build/release/release-info.json`: version, Android `versionCode`, the Android package (`androidPackage`, from `reflux.android.applicationId` in `gradle.properties`), Windows (`0.9.2`) and Linux (`0.9.0~alpha.2`) package versions, channel (alpha, beta, rc, stable, from the stage), commit, and whether the tree was modified. Everything else reads this |
| `tools/release/release.py build` | From a **clean** commit: the Android APK and AAB (release variant, signed), this machine's desktop archive (and, on Windows, the installer made from it, with the compiler in `REFLUX_ISCC`), any `--add`ed archive built elsewhere (refused unless its `release-info.json` names the same commit and an unmodified tree); checks the APK's package (`reflux.android.applicationId`, `dev.rsxdevelops.reflux`), `versionCode`, `versionName`, that it is not debuggable, and its signer; names every artifact `reflux-<version>-<platform>-<arch>.<ext>`; writes `SHA256SUMS`, `manifest.json`, and `provenance.intoto.json` |
| `tools/release/release.py verify <dir> [--public]` | Re-hashes every artifact against `SHA256SUMS` and the manifest, re-checks the APK's identity and signature, the zip's integrity, that the installer is a Windows program published with the zip it was made from, and the manifest's commit; non-zero on any difference. `--public` checks a downloaded GitHub release instead: every `github-release` artifact present, no store artifact, no unknown file |
| `release.py stage-public`, `notes`, `publish-record` (M11) | `stage-public`: the public release's files (the `github-release` artifacts and the three records), verified. `notes`: the GitHub release notes and the stores' plain "What's new" (500 characters) from the version's `CHANGELOG.md` section (`--allow-unreleased` for a rehearsal). `publish-record`: `release/published/<version>.json`, a byte-identical copy of a verified release's manifest, compared with GitHub's asset digests (`--github-release <tag>`); refuses a tampered manifest and any overwrite with different content |
| `tools/ci/linux-check.sh package` | The Linux archive from the `tools/ci` container, with its `release-info.json` |
| `.github/workflows/release.yml` | The same on GitHub, in these modes. **Rehearsal**, on every push: the release of the pushed commit, its Android packages signed by a throwaway key made in the runner ("not for distribution"), `release.py verify`, GitHub's signed build provenance (`actions/attest-build-provenance`) for every artifact, and `gh attestation verify` of each against this repository, this workflow, and this commit (`--source-digest`); no secret, tag, release, or uploaded app binary. **Release**, by hand on a tag: the same with the upload key from GitHub's encrypted secrets, a **draft** GitHub release (its own job, the only one that may write), and a job on another OS that downloads and verifies it. Publishing the draft is a person's decision after the release checklist. **Candidate**, by hand on `main` with `candidate` (on `beta-4`, `beta-5` and `beta-6` for a beta's version only, and on `rc-1` for a release candidate's, `1.0.0-rc.N`): the release build of that branch's head before its tag, signed and attested, kept 14 days as the run's artifacts, nothing drafted. **Promotion**, with `tag` and `candidate_run`: those very files, every check again (the tag annotated, on `main` or, for a release candidate, on `rc-1`, on the candidate's own commit; signer, hashes, attestations), then the same draft and verification; nothing is built. **Android-only candidate**, a candidate with `android_only` as well: the APK and the bundle alone, for the stores (below) |
| `.github/workflows/packaging.yml` | A check of `beta-6`, not a way to release: on every push there it builds every package with a throwaway key and tries it, with a token that can only read, and publishes nothing (`tools/release/test_packaging_workflow.py` holds it to that) |
| `release/published/<version>.json`, `release/stores.json` | What has been published (a copy of the manifest) and where each store listing stands; the website builds its download and release pages from these (WEBSITE.md) |
| `tools/release/release_feed.py`, `release/advisories/<version>.json` | The signed release information the application reads (`releases.json` and `releases.json.sig`): built from the records, signed at release time with a key supplied on the command line, checked against the records. No key is in the repository or CI; a packaged release fails while `ReleaseKeys.kt` holds its placeholders (`:core:verifyReleaseKeys`; `release.py build --allow-placeholder-update-key` for a rehearsal). docs/release/UPDATES.md |

Artifacts per release:

| Artifact | Built on | Goes to |
| --- | --- | --- |
| `reflux-<version>-android.aab` | Windows (any machine with the Android SDK) | Google Play (phones, tablets, Android TV, Google TV), from the workflow's `release` artifact; never a GitHub release asset (`distribution: store`) |
| `reflux-<version>-android.apk` | the same build | Amazon Appstore (Fire TV), from the same artifact; never a GitHub release asset |
| `reflux-<version>-windows-x64.zip` | Windows | GitHub release, linked from the website |
| `reflux-<version>-windows-x64-setup.exe` | Windows, from that zip, with the pinned Inno Setup (kind `setup`) | GitHub release |
| `reflux-<version>-linux-x64.tar.gz` | Linux (the CI container) | GitHub release, linked from the website |
| `reflux-<version>-libmpv-source.tar.xz` | `tools/libmpv` (pinned) | GitHub release, beside the Windows zip (the LGPL source offer) |
| `SHA256SUMS`, `manifest.json`, `provenance.intoto.json` | the release tool | every GitHub release, beside the artifacts. `SHA256SUMS` lists the public files only; the manifest and the provenance list every artifact, the store ones included |

The manifest names the full commit, the version and every derived number, the channel, when and by what it was built (`local` or `github-actions`), and per artifact its platform, architecture, size, SHA-256, and for the APK its package identity, target SDK, and signer's certificate digest. Locally the provenance statement (in-toto v1, SLSA provenance v1) is unsigned; on GitHub, `attest-build-provenance` signs and stores one per artifact, verifiable with `gh attestation verify <file> -R Rifaque/reflux`. Nothing is published whose origin is not a commit: the tool refuses a modified tree.

### The Release workflow is switched off

Since 2026-12-27, while Beta 6 is developed ([decision](../decisions/DECISIONS.md#2026-12-27--beta-6-is-opened)). On 2027-01-02 it was switched on twice, for Beta 6's candidate and its promotion, and off again after each. While it is off a push starts no rehearsal and nothing can be built for a channel; [packaging.yml](../../.github/workflows/packaging.yml) checks `beta-6` instead. To release again, on the developer's word only:

1. `gh workflow enable release.yml`. From then on every push to any branch starts a rehearsal, as before.
2. The version is set and its changelog section written on the beta's own branch ([VERSIONING.md](VERSIONING.md)); the workflow accepts betas from `beta-6`.
3. The candidate, the [preflight](#release-system-m6), the tag and the promotion follow as described here.

### An Android-only candidate

For a store build that does not wait for the desktop (the Android closed test of Beta 4, [CLOSED-TEST-ENTRY.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/CLOSED-TEST-ENTRY.md)). Run the Release workflow by hand on the beta's own branch or `main` (`rc-1` for a release candidate) with **`candidate` and `android_only`** both ticked and no tag.

It is the candidate above with the desktop left out, in the same job and through the same `release.py build`, not a second process:

- **The same:** the branch and version rules, the clean commit, the upload key from GitHub's encrypted secrets, the APK's package, version, not being debuggable and its signer (`REFLUX_UPLOAD_CERT_SHA256`), the refusal of FFmpeg's decoders, Trakt's Client ID, the provenance and its verification.
- **Left out:** Windows' libmpv, the Linux job, the Windows archive and installer, the public release's files. Gradle is asked for no desktop task.
- **The update keys** are read by the desktop application only, so an Android package holds none and none is needed here. Nothing about their check changes: `packageDesktopArchive` still depends on `:core:verifyReleaseKeys`, and every Windows and Linux release or candidate refuses the placeholders ([UPDATES.md](UPDATES.md)).
- **The result** is the run's artifact `android-only` (the APK, the bundle, `manifest.json`, `provenance.intoto.json`, and an empty `SHA256SUMS`, since that file lists public files only), kept 14 days, and `android-only-notes` with the stores' text. The run's summary shows both checksums.

It cannot become a public release. `android_only` with a tag or a `candidate_run`, or without `candidate`, fails in the first step; the draft and promotion jobs do not run with it; a promotion looks for the artifact `release`, which such a run does not have; and the manifest says `"scope": "android-only"`, which `release.py verify` (without `--android-only`), `stage-public` and `publish-record` refuse.

Limits, to be settled before its files go to a tester:

- **The tag is made by hand.** Every version given to people has an annotated tag on the commit it was built from ([VERSIONING.md](VERSIONING.md)); this run makes none. The Release workflow started with that tag would build every platform, and fails while the update keys are placeholders.
- **A tag closes the version to candidates, with one exception.** The workflow refuses a candidate whose tag exists, except an `android_only` candidate on that beta's own branch (`beta-4` for `0.9.0-beta.4`) whose `reflux.android.versionCodeStep` is higher than the tagged commit's: an Android package replaced within the closed test (D-99, and D-104 for a version whose desktop files are public already; [VERSIONING.md](VERSIONING.md#android-versioncode)). A `versionCode` is never used twice, published files are never rebuilt with other contents, and the tag is not moved.
- **No publication record** is written for it: `release/published/` holds GitHub releases. The stores' side is recorded in `release/stores.json` and `release/google-play.md`.

On a developer's machine: `python -I tools/release/release.py build --android-only` signs with the dry-run key, and `release.py verify <dir> --android-only` checks the result.

## Signing

| Target | Key | Who holds it | Notes |
| --- | --- | --- | --- |
| Google Play | **Upload key** (`reflux-upload`), made by the owner | The owner: one copy offline (an encrypted backup outside the machine), one in GitHub's encrypted secrets for the release workflow (`REFLUX_UPLOAD_KEYSTORE_BASE64`, `REFLUX_UPLOAD_STORE_PASSWORD`, `REFLUX_UPLOAD_KEY_ALIAS`, `REFLUX_UPLOAD_KEY_PASSWORD`) | **Play App Signing**: Google generates and keeps the app-signing key; Reflux only ever holds the upload key. A lost or leaked upload key is reset through Play Console support (a new upload key is registered; the app-signing key, and so every installed copy's updates, are unaffected). The repository **variable** (not a secret) `REFLUX_UPLOAD_CERT_SHA256`, the upload certificate's SHA-256, makes the release build refuse an APK signed by any other key |
| Amazon Appstore | The same upload key | As above | Amazon removes the upload signature and signs with a key Amazon generates for the developer account (the same for every app of the account). Fire TV installs from the Appstore update from the Appstore only; no other channel delivers `dev.rsxdevelops.reflux` to those devices, so the stores' different final signatures never meet on one device |
| Internal dry runs | `reflux-dry-run`, made by `tools/release/make-dry-run-key.py` in `~/.reflux-release/` | The developer machine | Never signs anything given to a store or a person. Its certificate says so |
| Windows | **None: unsigned, by decision** (DECISIONS.md, 2026-11-08) | — | SHA-256 and provenance instead; see "Windows: unsigned distribution" |
| Linux | None (no publisher-signing model to match Windows') | — | SHA-256, provenance, and GitHub's release attestation |

Never committed: keystores, passwords, certificates with private keys, signing tokens. The Android build reads signing values only from `REFLUX_SIGNING_*` environment variables or `reflux.signing.*` properties in the user's own `~/.gradle/gradle.properties`; without them a release builds unsigned and the release tool refuses it. Rotating the upload key: generate a new one, register it with Play (Play Console → App integrity → request upload key reset) and with Amazon (contact the Appstore team), replace the four GitHub secrets, and record the date here. The upload key is made before the first build given to testers (the beta, M12), by the owner.

## Android release build

- `release`: R8 (`minifyEnabled`, `proguard-android-optimize.txt` + `android/app/proguard-rules.pro`) and resource shrinking. Reflux's own code uses no reflection or annotation-driven serialization; the keep rules are for smbj and its MBassador event bus (handlers found by annotation) and Bouncy Castle (algorithms found by name), each commented, plus `-dontwarn` for JDK classes the shared desktop code names and Android lacks. No global `-dontobfuscate` or `-dontshrink`.
- Not debuggable (checked by the release tool from the APK itself), `targetSdk` 36 (Google Play's requirement for new apps and updates since 2026-08-31; Android TV's own floor is 34), `minSdk` 26, `compileSdk` 37.
- Trakt's Client ID reaches every build given `-Preflux.trakt.clientId` or `REFLUX_TRAKT_CLIENT_ID` (in the release workflow, the repository variable of that name; "Metadata provider", below), as the string resource `reflux_trakt_client_id`, kept through resource shrinking (`res/raw/keep.xml`). Without it a build makes no lookups and offers no "Online metadata & artwork" switch.
- No cloud backup and no device-to-device transfer of app data (`allowBackup="false"`, `dataExtractionRules` excluding everything).
- Cleartext HTTP stays permitted (DECISIONS.md, 2026-11-08): home media servers are plain HTTP. User-added certificate authorities are not trusted (the platform default for `targetSdk` 24+).
- Exported: the launcher activity and `ArtworkProvider` (read-only artwork by digest name), both reviewed. No WebView, no debug-only code in the production path, release logging redacted.
- Lint on `release`: 0 errors, 16 warnings, reviewed (VERIFICATION.md, M6).

### The start profile

`android/app/src/main/baseline-prof.txt` names the classes and methods a start and a walk through the pages use, so that Android compiles them when Reflux is installed or in the next night (B-200). Android's own libraries bring theirs and are left out. The playback pages are not in it yet. It holds names from the source and nothing of a library or a device. A name that is gone is ignored, so an old profile does no harm; record it again when a start or a page has changed much:

1. `./gradlew :android:app:assembleDebug -Preflux.measured=names`, installed on a television or a phone with Android 11 or later and a library.
2. Walk through Home, Movies, a title, Search, Sources and Settings, then start it a few times.
3. The two `adb` lines and the script at the head of `tools/qa/baseline-profile.py`.

`-Preflux.measured=true` is the build for measuring. A profiler on the connected computer may look into it, which no released build allows.

## Desktop artifacts

- `./gradlew :desktop:app:packageDesktopArchive` on the target OS: Compose's distributable (jpackage app image, not minified) with a **pinned Java runtime**, Eclipse Temurin 21 from the Gradle toolchain (never whichever JDK is installed; the first build picked up an end-of-life JDK 22), the JDK modules the app reaches, `LICENSE.txt`, the license texts (`third-party/`), and on Windows libmpv and its source offer. The zip is written with fixed timestamps and sorted entries; the tar.gz with `--sort=name --mtime=1980-01-01`, root ownership, and the executable bits of the launcher and the runtime's tools.
- **Windows**: `reflux-<version>-windows-x64.zip`. Extract anywhere, run `Reflux.exe`. The library lives in `%LOCALAPPDATA%\Reflux`, connections in Credential Manager; removing the folder removes Reflux, and replacing it with a newer zip is an update. The installer ("The Windows installer", below) carries the same files; the zip stays for whoever wants nothing installed.
- **Manual testing on Windows** (no IDE): `./gradlew :desktop:app:packageDesktopArchive` (needs Reflux's libmpv in `build/libmpv`, tools/libmpv), extract `desktop/app/build/release/reflux-<version>-windows-x64.zip` outside the repository, and run `Reflux.exe`. A local build packs the developer's Trakt Client ID when `reflux.trakt.clientId` is set (development ID only; never a release). Set `REFLUX_HOME` to a scratch folder to keep a test library apart from your own. The zip makes no Start-menu shortcut (the installer does); pin `Reflux.exe` yourself if wanted. CI builds the same archive in the Release workflow but keeps it only for a tagged run, so a push leaves nothing to download.
- **Linux**: `reflux-<version>-linux-x64.tar.gz`, run `bin/Reflux`. Needs the distribution's libmpv, which Reflux names on Play when it is missing, for the distribution it is on (`LinuxPlaybackSetup`): `sudo apt install libmpv2` (Ubuntu 23.04 and later, Debian 12 and later, and their derivatives), `sudo apt install libmpv1` (Ubuntu 22.04, Debian 11), `sudo dnf install mpv-libs` (Fedora), `sudo pacman -S mpv` (Arch), `sudo zypper install libmpv2` (openSUSE). Ubuntu 22.04 and 24.04, Debian 12, and Fedora 41 were checked in clean containers with exactly those packages (VERIFICATION.md, "Phase 1"). The library lives in `~/.local/share/reflux`. The `.deb` for Ubuntu 26.04 is the next section ([RC 1, Part 2, section E](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-2-ux-linux-installer-and-quality-of-life)). Since RC 1 Part 8, an RPM (Fedora; EL 10 with EPEL) and an Arch package are made from this archive too. [LINUX-PACKAGES.md](LINUX-PACKAGES.md) covers every Linux format: installing, dependencies, codecs, building, qualification, and, since Beta 4, the AppImage and the Flatpak. **Why the tarball does not carry libmpv yet:** mpv's X11 support, which Reflux's Linux player uses, is GPL-only (2026-11-18). Since 2026-11-19 Reflux is GPL-3.0-or-later, so a GPL-enabled libmpv may be bundled and the native-window player kept (DECISIONS.md, 2026-11-19); that build is not made yet, and must first be configured and verified (its linked libraries' licenses, `--enable-nonfree` never, the developer's codec exclusion). Until then the distribution's libmpv is used.

**Since Beta 5** the Linux files are Reflux Setup and the archive, and the release builds no packages ([LINUX-SETUP.md, "In the release"](LINUX-SETUP.md#in-the-release)).

### A development build beside the everyday Reflux

A development build may change the library's format, and the released Reflux then refuses to open it ([below](#a-library-from-a-newer-reflux)). So it never runs on the library in everyday use. `REFLUX_HOME` names the folder where Reflux keeps its library, settings, log and downloads; each folder is a Reflux of its own, and two can be open side by side.

Windows, from the unpacked zip or `desktop/app/build/compose/binaries/main/app/Reflux` (`./gradlew :desktop:app:createDistributable`), in PowerShell:

```powershell
$env:REFLUX_HOME = "$env:LOCALAPPDATA\Reflux-dev"
& .\Reflux.exe
Remove-Item Env:REFLUX_HOME
```

Linux, from the unpacked archive. The two `XDG` folders keep the menu entry and the timer of background checks apart as well:

```bash
d="$HOME/.local/share/reflux-dev"
REFLUX_HOME="$d" XDG_DATA_HOME="$d/xdg-data" XDG_CONFIG_HOME="$d/xdg-config" ./bin/Reflux
```

The commands follow from the code (`AppDirectories.data`, `SingleInstance`, `KeychainSeal`, `LinuxDesktopEntry`, `SystemdUserTimer`); they were written on 2026-12-27. The Windows ones were used on 2026-12-28 beside a running everyday Reflux: the new folder appeared and Reflux opened as on a first run. The Linux ones have not been tried.

- **Set it for that one start**, as above: never with `setx`, in the system's settings or in a shell profile, where the everyday Reflux would find it too. Give a full path that is not empty.
- **Before the first use, check** that the new folder has appeared and that Reflux opens as on a first run. If it shows the everyday library, close it: the variable did not reach it.
- **Do not use Setup for a development build.** It replaces the installed Reflux. Do not start the development build by a shortcut, a pinned icon, Steam or a file's "Open with" either: they pass no `REFLUX_HOME`.
- **Leave notifications as they are in a development build on Windows.** The scheduled check has one name for the whole account (`Reflux\Background check`). Turned on there, it starts the development build without `REFLUX_HOME`, on the everyday library; turned off there, it takes the everyday Reflux's check away.
- **Do not copy the everyday library in.** Add the sources again. Sign-ins are stored under the folder's own name, so the two never share one. What is not kept apart is what both reach: media folders and servers. Watch state sent to a server is the same account's, and a file deleted from a media folder is gone for both.
- **To be rid of it:** remove its sources in Reflux first, which takes their sign-ins away, then close it and delete its folder.

### The Ubuntu package

`reflux-<version>-linux-amd64.deb`, built by `:desktop:app:packageLinuxDeb` (Linux only, with `dpkg-deb` and `fakeroot`) from the Linux archive itself: it unpacks the tar.gz and gives that application image, byte for byte, to the jpackage of the same Temurin toolchain (another jpackage refuses the image). The control file and maintainer scripts are `desktop/app/packaging/linux/deb/`, given to jpackage as its resource directory.

- **Package** `reflux`, version `reflux.linuxVersion` (`0.9.0~beta.3` style, so a pre-release sorts before its release), Section `video`, Maintainer RSX Develops, `copyright` GPL-3.0-or-later. Installs to `/opt/reflux`.
- **Depends** on `libmpv2` and the libraries jpackage finds the runtime linking (ALSA, X11, fontconfig, and so on), under the names of the distribution it was built on (Ubuntu 24.04, the release workflow's runner: the `t64` names). **Target: Ubuntu 26.04.** Ubuntu 24.04 installs it too (container check), but is not supported for it initially; Debian 12 and Ubuntu 22.04 refuse it (no `t64` names), and keep the tar.gz.
- **Menu and icon:** `postinst` installs `reflux.desktop` (with `StartupWMClass=reflux`, Reflux's window class) into `/usr/share/applications`, and the icon at 48 to 512 pixels into the hicolor theme; `prerm` takes them away on removal (not on upgrade). A Reflux installed by the package (`lib/installed-by-package`) writes no per-user entry, and removes one an archive's Reflux wrote earlier (marked as Reflux's), which would shadow the package's; a person's own entry stays (`LinuxDesktopEntry`).
- **What it leaves:** neither `apt remove` nor `apt purge` touches `~/.local/share/reflux` or anything else in a home folder.
- **Upgrade:** a newer package installs over it (`apt install ./reflux-<newer>.deb`).
- **lintian** reports what a self-contained `/opt` package always has (files in `/opt`, the embedded Java runtime's own copies of zlib, freetype and libjpeg, unstripped binaries, no `/usr/share/doc/reflux`), and nothing about the control file or menu entry. Four more tags are expected and accepted (B-157, RC 1 Part 3): `maintainer-script-empty` for `preinst` and `postrm`, which are Reflux's own on purpose (jpackage always ships both; without ours it writes its templates, whose `postrm` is just as empty and whose `preinst` adds service handling Reflux has no use for); `shared-library-is-executable` for jpackage's `lib/libapplauncher.so`; and `codeless-jar` for six library jars with no classes of their own (Compose's desktop stubs and Skiko's native runtime jar). Ubuntu 24.04's lintian also reports, on the `1.0.0-rc.1` qualification build (RC 1 Part 5, Phase 1; [evidence](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-linux/deb/README.md)), four tags of the same kind: `jar-not-in-usr-share` (the jars are in `/opt`), `no-copyright-file` (the copyright is at `/opt/reflux/share/doc/copyright`), `unknown-java-class-version` (a Java 25 class inside a multi-release jar) and `embedded-library` for the runtime's `lcms2` and `expat`. It is not a gate: Reflux is not packaged for the Debian archive.
- **Release:** the release workflow's Linux job builds it beside the tar.gz; it is checksummed, attested and listed in the manifest (kind `deb`, `packageVersion`, `depends`) like the archive, and `release.py verify` checks it is a Debian package of this version, beside the Linux archive. The website offers it once a published record has one.
- **Recommends** `libsecret-tools` (RC 1 Part 8, decision 19), so that `secret-tool` is there to keep sign-ins in the keyring (A-09).
- **Lifecycle:** install, upgrade, downgrade, reinstall, removal, purge and a clean system afterwards were run in Ubuntu 24.04, Ubuntu 26.04 and Debian 13 containers in RC 1 Part 8 ([Phase 8.2](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md#part-8-linux-distributions-and-installers)). The release workflow repeats the Ubuntu 24.04 run on every push.

### The Windows installer

`reflux-<version>-windows-x64-setup.exe`, built by `:desktop:app:packageWindowsInstaller` from the Windows archive itself (it unpacks the zip and installs those files, byte for byte), with Inno Setup. The script is `desktop/app/packaging/windows/`: `reflux.iss` (what is installed and how it is called), `install.iss` (what Setup does to the computer), `pages.iss` (the pages and their words), `look.iss` (how the controls are painted), and `assets/`, rendered from the brand's master geometry by `tools/brand/make-installer-assets.py`. The version, the package version, the identity (the build's `windowsIdentity`, fixed for the life of the product), the publisher, and the copyright come from the build; none is written in the script.

**The compiler** is a build tool, pinned in `inno-setup.properties` (version, SHA-256, publisher). `python -I tools/release/inno_setup.py --dir <folder>` fetches and installs exactly it, for the current user only, refusing any other SHA-256 or Authenticode publisher; the task is given `<folder>\ISCC.exe` as `-Preflux.iscc` or `REFLUX_ISCC`, and fails without one or with another version. File times are fixed and compression is single-threaded, so the same archive gives the same installer.

- **Unsigned**, as the app is (below): SmartScreen's warning is for the setup file now, once, when it was downloaded.
- **For one person, with no administrator:** `%LOCALAPPDATA%\Programs\Reflux` unless another folder is chosen; an entry under Installed apps (HKCU), a Start-menu shortcut, a desktop shortcut only if asked for. No service, startup entry, file association, or network use. A scheduled task, `Reflux\Background check`, exists only while a profile has notifications on (docs/product/MONITORING.md): the installer does not make it, and the uninstaller removes it. The shortcuts name no AppUserModelID because the app sets none: Windows knows Reflux by its executable (B2-001).
- **Where it will not install:** a folder with other files in it (an unpacked zip included), the library's folder or one around it (`%LOCALAPPDATA%\Reflux`, or `REFLUX_HOME`), or, where Reflux is installed already, another folder than that.
- **Updating** is running a newer installer: same identity, same folder, no questions. Setup never closes Reflux: it finds that the installed copy is running (its executable cannot be opened for writing), says so, and waits for the person; silently, it stops with exit code 7. The installed files, exactly those `install-manifest.txt` lists, are first moved to `{app}\.previous` and deleted once the new ones are in place, so nothing stale stays (the jars' names carry hashes) and nothing else in the folder is touched. A setup that is cancelled or fails puts them back; one that the computer stopped in the middle of is picked up by the next run.
- **An older installer over a newer Reflux** says so and asks (an older build may refuse the newer library, below); silently it stops, unless `/ALLOWDOWNGRADE` is given. Versions are compared by the executables' package version.
- **Uninstalling** removes what was installed and the shortcuts, and keeps the library and settings in `%LOCALAPPDATA%\Reflux` (and the saved sign-ins in Credential Manager), saying where they are.
- **Silent:** `/VERYSILENT /SUPPRESSMSGBOXES /NORESTART`, with `/DIR="…"`, `/TASKS="startmenu,desktopicon"`, `/LOG="…"`. Exit codes are Inno Setup's: 0 done, 2 cancelled, 5 cancelled while installing, 7 refused (in use, a folder it will not use, an older version), nothing changed. A log is written to `%TEMP%` each time.
- **Update, repair, reinstall, uninstall:** the first page over an existing Reflux offers them; over the same version Repair is the main button. Repair compares the installed files with the SHA-256 list Setup carries (made by Gradle, not installed) and writes only the wrong ones, the shortcuts and its own entry; where an update never ended, it puts the whole of Reflux there. Uninstall starts Reflux's own uninstaller.
- **In a terminal:** `irm https://reflux.rsxdevelops.dev/install.ps1 | iex` ([the script](../../tools/install/install.ps1), [how it is filled in](WEBSITE.md#the-install-commands)) runs this same file. For it Setup takes `/OPERATION=status|install|update|repair|reinstall` and writes what it found and did to the file `/REPORT=` names. Its whole life is checked by `tools/packaging/windows/setup.ps1`, on the release workflow's Windows runner and in the Windows test machine, never on a computer in use.
- **Accessibility:** the painted controls are Windows' own (name, state, keyboard, focus; the focus ring appears with the keyboard). With a high-contrast theme, or `/NOSTYLE`, Setup uses Windows' own look.

### libmpv on Windows

Reflux builds its Windows libmpv itself (M7): `tools/libmpv` builds mpv 0.42.0 with FFmpeg 9.0.2 and every library it needs, LGPL only, statically into one `libmpv-2.dll`, from the release archives in `tools/libmpv/sources.txt` (each by SHA-256), in a Docker image pinned by digest. The build is reproducible, so `desktop/app/packaging/libmpv-windows.properties` pins the DLL's SHA-256 and the source bundle's. `prepareLibmpv` (part of packaging on Windows) takes the build from `build/libmpv` and refuses anything else; the release tool publishes the source bundle as `reflux-<version>-libmpv-source.tar.xz` beside the Windows zip, names the DLL in the provenance, and `verify` checks that the DLL inside the zip is the pinned one and that its source is published. The `Windows libmpv` workflow rebuilds it whenever its sources change and fails unless the pins are reproduced. Licensing: THIRD-PARTY.md, "libmpv and the LGPL".

To build locally: `docker build -t reflux-libmpv tools/libmpv`, then `docker run --rm -v "$PWD:/src:ro" -v "$PWD/build/libmpv:/out" reflux-libmpv` (about 15 minutes on 20 cores).

### Windows: unsigned distribution

Reflux for Windows, the installer and its uninstaller included, is **unsigned by decision** (DECISIONS.md, 2026-11-08). What stands in for a publisher signature: a stable artifact name, the exact commit, SHA-256 in `SHA256SUMS` and on the download page, GitHub's signed provenance, HTTPS delivery from GitHub releases only, and a download page that says plainly what Windows will show. Observed (VERIFICATION.md, M6): `Get-AuthenticodeSignature` reports NotSigned; Microsoft Defender finds nothing; launched with the download mark, SmartScreen intercepts it ("Windows protected your PC") and it does not start until the user chooses to run it; where Smart App Control is on, Windows blocks unsigned unknown apps outright, with no per-app exception, so this build cannot run there. Users are never told to switch either off. Signing is revisited before or around 1.0, when distribution scale justifies a certificate.

### A library from a newer Reflux

The desktop refuses to open a library whose schema is newer than the build's (`LibraryDatabase.open`, `NewerLibraryException`), before anything is written: a zip of an older Reflux run against a newer library says "This library was created by a newer version of Reflux, and this version can't safely open it. Nothing in it was changed. Install the latest Reflux to use it again.", in a system dialog and on standard error, and ends. Where there is a copy from before the change that this version can open, the message names it. Android stores do not install a lower `versionCode`; a newer library met all the same is refused in the same way, in a system dialog (`LibraryNotOpenedActivity`).

### The copy made before a library changes

Before the library's format changes, Reflux copies it beside itself (`LibraryBackup`, UPD-09): `library.db.format-<format>-<time>.backup`, where the format is the one the copy has and the time is in milliseconds. The copy is read back and checked with SQLite's own `integrity_check` before the change begins, and the last two stay. With too little room, or a copy that is not whole, the library is not opened and nothing in it is changed; the message says what is needed. The change itself is one transaction on the desktop and in the platform's database helper on Android: a process that ends in the middle leaves the library in its former format.

| Format | Written by |
| --- | --- |
| 8 | `0.9.0-beta.1` to `0.9.0-beta.3` |
| 9, 10 | Beta 4 development builds only (never published) |
| 11 | `0.9.0-beta.4` |
| 12 | `0.9.0-beta.5` |

A Beta 3 library (format 8) is taken to 11 in one opening, through migrations 8, 9 and 10, with one copy of format 8 made first (`Beta3MigrationTest`, `LibraryDowngradeTest`).

To go back to the former version on a desktop:

1. Close Reflux.
2. In the data folder (`%LOCALAPPDATA%\Reflux` on Windows, `~/.local/share/reflux` on Linux, or where `REFLUX_HOME` points), move `library.db`, `library.db-wal` and `library.db-shm` somewhere else.
3. Copy the `.backup` file whose format the former version writes, and name the copy `library.db`.
4. Install or unpack the former version and start it.

What was watched or added after the change is not in the copy. Connections stay in the system's credential store and are found again. One an earlier version kept in the library itself, on a Linux desktop without a Secret Service, is left out of the copy on purpose, and asks to be signed in to again. On Android the library is in the application's private storage: the copies are removed with the application, and a store does not offer the former version, so a copy there serves a later repair, not the person.

## Store readiness (M7)

Read 2026-11-08 from the stores' current documentation (sources below); recheck when each track is set up. Supersedes the M6 table. Nothing is submitted; no listing exists.

| | Google Play | Amazon Appstore (Fire TV) |
| --- | --- | --- |
| Package | `dev.rsxdevelops.reflux`, one bundle for phones, tablets, Android TV, Google TV | `dev.rsxdevelops.reflux`, the APK from the same build and `versionCode` |
| Target API | 36 required for new apps and updates since 2026-08-31; Reflux targets 36, `minSdk` 26, `compileSdk` 37 | Amazon recommends 36 for Fire OS 16 and requires each Fire OS's floor (34 on Fire OS 14); 36 meets both |
| Native code | One library (`libandroidx.graphics.path.so`, from Compose), 16 KB-aligned on every ABI and stored uncompressed: meets Play's 16 KB page-size rule | — |
| Bundle and signing | AAB, Play App Signing; uploads signed with the owner's upload key (made before the first build given to a store; the Play and Amazon app entries are created before M9) | The APK, signed with the same upload key; Amazon re-signs |
| Manifest | Launcher and leanback launcher, banner, touchscreen and leanback not required, `READ_MEDIA_VIDEO` (TVs only, explained in the listing), `WRITE_EPG_DATA` (Watch Next), cleartext allowed for home servers, no backup | `android.hardware.touchscreen` not required, which Amazon needs to list an app for Fire TV |
| Exported components | The launcher activity and the read-only artwork provider (`${applicationId}.artwork`) | Same |
| Release build | R8 and resource shrinking, not debuggable, release logging redacted, no secret (the Trakt Client ID it carries is an application identifier), no endpoint of Reflux's own (it calls only the user's servers and plex.tv) | Same |
| Privacy policy | `https://reflux.rsxdevelops.dev/privacy` (live once the site is deployed) | Same |
| Data safety / privacy questions | PRIVACY.md, "Store disclosures": media titles sent to Trakt for app functionality, optional, over HTTPS; nothing collected by RSX Develops; the classification is made against the console's wording | Same |
| Listing | `release/store-listing.md`: text, category, content-rating answers; artwork in `design/brand/store` (icon, feature graphic, TV banner, screenshots) | The same file (Amazon's short description, bullets, keywords, and 13 content-rating answers added in M11); 114 and 512 px icons, the 1280 × 720 Fire TV icon and the **required** 1920 × 1080 background (no transparency), 1920 × 1080 screenshots (3 to 10: three, regenerated from the final interface on 2026-11-15). Fire TV shows only the first 200 characters of the short description (read 2026-11-15) |
| Testing track | Closed testing. A **personal** account created after 2023-11-13 must have ≥12 testers opted in for the last 14 days before production access; an **organization** account is exempt. Which the RSX Develops account is: **not readable from this environment** (owner action, M8 entry checklist) | Live App Testing: testers are invited by e-mail and install from the Appstore on their device; they must allow the Appstore's promotional e-mails |
| Owner actions | In order: `release/google-play.md` | In order: `release/amazon-appstore.md` |

### Release preparation (M8)

DECISIONS.md, 2026-11-11 (O-17): the Google Play and Amazon app entries are created before M9, alongside M8, so that Play's testing window (twelve testers for fourteen days, for a personal account) and the TV and Watch Next reviews can start as early as practical. They are made in the stores' consoles with the owner's accounts, so nothing in the repository can make them; M8 prepared everything up to that step.

| Owner action | Where | State (2026-11-11) | What it needs from the repository |
| --- | --- | --- | --- |
| Create the app `dev.rsxdevelops.reflux` in Play Console, and read whether the developer account is **personal** or **organization** | Play Console → Create app | **Owner action, open** | Nothing more: the package name, the listing text (`release/store-listing.md`), and the artwork (`design/brand/store/`) are ready |
| Create the app in the Amazon developer console, for Fire TV on Fire OS only (no Vega OS devices) | Amazon developer console → Add a new app | **Owner action, open** | The same listing and the 1280 × 720 Fire TV icon |
| Make the upload key, keep one copy offline, put it in GitHub's secrets (`REFLUX_UPLOAD_*`) | The owner's machine, GitHub settings | **Owner action**, due before the first build given to a store (the beta, M12) | "Signing", above |
| Verify the website in Google Search Console (DNS TXT at Cloudflare) and submit the sitemap | Search Console, Cloudflare | **Owner action, open** | Nothing: the sitemap is at `https://reflux.rsxdevelops.dev/sitemap.xml` (WEBSITE.md, "Search") |
| Two plex.tv accounts (or their tokens) that can reach a Plex server, for the two-account live test | `~/.reflux-live/plex.env` (`REFLUX_PLEX_URL`, `REFLUX_PLEX_TOKEN_A`, `REFLUX_PLEX_TOKEN_B`) | **Owner action, open**; the test is written and skips until then (VERIFICATION.md, M8) | `PlexTwoAccountsLiveTest` |

When each is done, its row says so, with the date; the Play account type decides whether the beta's closed test needs the twelve-tester period (Store readiness, above).

### Android developer verification (M7)

- Verification is per package name, tied to a developer account and to the signing keys of that package. Enforcement began 2026-09-30 in Brazil, Indonesia, Singapore, and Thailand; global in 2027.
- **Google Play distribution (Reflux's path):** Play registers Play packages; apps created in Play Console since 2026-03-30 are registered to the account when they are created, and every Play package must be registered. So creating `dev.rsxdevelops.reflux` in Play Console registers it; the Play Console's own identity verification of the account must be complete (the owner checks its status on the Android developer verification page).
- **Outside Play:** Reflux offers no Android file outside the stores (the website never links one), so no Android Developer Console registration is needed now. If that changes, `dev.rsxdevelops.reflux` is registered there with the upload-key certificate before any APK is offered.
- **Fire TV** runs Fire OS, which is not Google-certified Android and is outside the scheme; Amazon verifies its own developer accounts.
- **Development identity (2026-11-15, D2):** debug builds are `dev.rsxdevelops.reflux.debug` (debuggable, labelled "Reflux (debug)"), a separate app that is never registered, listed, or distributed; only release builds carry `dev.rsxdevelops.reflux`. `dev.reflux` no longer exists in the build. Google's FAQ (read 2026-11-15) says apps installed with ADB need no verification. Copies of the permanent ID installed before the change (the Fire TV Stick holds dry-run-signed `dev.rsxdevelops.reflux` and `dev.reflux`; the Phone 2a a debug-signed `dev.rsxdevelops.reflux`, VERIFICATION.md, M11) are uninstalled by the owner before the first store install; a store build cannot update them. (Before: every variant carried the permanent ID; [M11-DISTRIBUTION-PLAN.md](https://github.com/Rifaque/reflux/blob/37ce4450ddc4f2200f730f82aae97de2b024c4c2/docs/history/milestones/M11-DISTRIBUTION-PLAN.md), section 4.2.)

Sources (read 2026-11-08): Google Play Console Help, "Registering Play package names" and "Registering Android package names"; Android Developers, "Register on Android Developer Console"; Play Console Help on testing requirements for new personal accounts; Amazon developer docs, "Developing for Fire TV devices running Fire OS 16", "Device filtering and compatibility", "Step 3: Add Appstore details", and Live App Testing's "Prepare app testers".

## Store requirements

Store rules change; this section records what was read in the stores' current documentation and when. Nothing here has been checked against the live consoles yet.

| Store | To confirm when the track is set up |
| --- | --- |
| Google Play | Target API level in force at submission; closed-testing requirements for a new personal developer account (tester count and testing period); data safety form; TV app quality checklist and TV review; Watch Next certification (Google TV shows an application's Watch Next programs only once its integration is certified for quality); content rating; the `READ_MEDIA_VIDEO` declaration (see Credentials, televisions) |
| Amazon Appstore (Fire TV) | Fire OS versions and devices to target (never Vega OS devices); Fire TV app requirements and test criteria; Live App Testing for the beta; listing assets at Amazon's sizes; privacy policy |

## Native runtime: libmpv

Desktop playback and probing use libmpv through its stable client API (decision log, "libmpv integration"). The library is loaded by name at run time and is not part of the repository.

**Development today**

- Nothing compiles or links against libmpv. Building, and every test that does not play real media, needs only the Gradle wrapper.
- Tests that need the engine skip themselves when it cannot be loaded, and those that generate media also need FFmpeg on the path.
- To get the engine: on Linux install the distribution's package (`libmpv2` on Debian and Ubuntu, `mpv-libs` on Fedora); on Windows put `libmpv-2.dll` in `.reflux/native/`, which Git ignores and which the build passes to tests and `run` tasks as the native library path. That folder is a developer convenience only.
- Without the engine the application runs, browses, and says that playback is not set up.

**What a release needs**

- A libmpv build to ship on Windows, with a known provenance and configuration: built LGPL (no GPL-only components), with the decoders and hardware paths Reflux relies on. Done in M7: Reflux's own reproducible build ("libmpv on Windows" above). The development DLL in `.reflux/native/` is any libmpv a developer puts there and is never packaged.
- On Linux, either a dependency on the distribution's libmpv (deb/rpm) or a bundled copy (Flatpak/AppImage). The versions differ between distributions; the binding only uses API that every libmpv 2.x has (and Ubuntu 22.04's libmpv 1.109, checked 2026-11-18). mpv's X11 output is GPL-only (`meson.build`, mpv 0.42.0); with Reflux under the GPL since 2026-11-19, a bundled Linux copy may be a GPL-enabled build and the X11 window kept, rather than a render API rewrite (DECISIONS.md, 2026-11-19).
- License obligations for a bundled library and its dependencies (FFmpeg, libass, libplacebo): license texts, the corresponding source, and dynamic loading, which is already how it is loaded. Windows' build stays LGPL (no GPL parts in mpv or FFmpeg). Since Reflux is GPL-3.0-or-later (DECISIONS.md, 2026-11-19), a Linux build may be GPL-enabled, never with `--enable-nonfree`, and without the software decoders the owner excludes (H.264, HEVC, AAC, AC-3/E-AC-3, DTS, TrueHD). The About page lists libmpv today as the copy on the user's computer, not included; a bundled build changes its line in `legal/components.txt` (its license as built, the LGPL text, where its source is offered).
- A packaged desktop build that carries its own Java runtime adds that runtime to the notices (OpenJDK is GPL-2.0 with the Classpath Exception); the notice check only sees Maven modules.
- An installer or package per platform, and code signing on Windows. Done as archives in M6 ("Desktop artifacts"); Windows is unsigned by decision.
- On X11 the engine changes process-wide state (decision log, 2026-10-12); a bundled build is a chance to patch that at the source.

## Credentials

On Android the app allows plain-HTTP connections, because home media servers are usually `http://`: decided to stay (DECISIONS.md, 2026-11-08), with user-added certificate authorities not trusted. Reviewed for the Android client so far: no storage permission is requested (folders are granted one at a time through the system picker, read-only, and the grant is given back when a source is removed); backups of app data are switched off, and since M6 device-to-device transfer too (`dataExtractionRules`), so the library database with its source credentials does not leave the device that way; problem reports are redacted before they reach the system log or the log file; the exported components are the launcher activity (which Watch Next programs also open, by an explicit intent naming a work) and `ArtworkProvider`, which lends the launcher read-only artwork from the cache by digest names and nothing else (checked on the television emulator: a cache file is served to another application; `..` paths and other files are not found); nothing in the production path is debug-only. Still open: credentials in the database (below), and the media session being available to any media controller on the device, which is the platform's default.

Downloads for offline are files in the application's internal storage: not readable by other applications, not in any shared or public location, not backed up (backups are off), and removed with the application. No permission was added for them. They are fetched with the same credentials the source plays with, which is one more reason for the credential work below. Not yet done: continuing a download with the application closed (a foreground service and notification, undecided), and anything that limits downloads to unmetered networks.

For televisions: the application declares the TV launcher category and a banner, and requires neither a touchscreen nor the leanback feature, so one package serves handhelds and televisions. It declares `READ_MEDIA_VIDEO` (and `READ_EXTERNAL_STORAGE` up to Android 12), requested only on a television, where there is no system folder picker; a store listing will show that permission for every device, which is worth a line of explanation there. Known gap (found 2026-10-15, investigated the same day): on Android 13 and later, `READ_MEDIA_VIDEO` shows a folder chosen by its path only its videos, so the artwork beside them (`poster.jpg`, `fanart.jpg`) is never seen on a television; works there use provider artwork when identified and online, a network source's own artwork, or the generated treatment. No less-privileged way reaches those files (see DECISIONS.md, 2026-10-15, "One artwork fallback rule"). Reading them would need `READ_MEDIA_IMAGES`, which v1 does not request (decided; DECISIONS.md, 2026-10-15, "Android TV does not request `READ_MEDIA_IMAGES` in v1"): it would expose every image in shared storage for the sake of artwork, and Google Play restricts it as broad access. The manifest must not gain it. Android 12 and earlier are unaffected (`READ_EXTERNAL_STORAGE` covers images). Watch Next (DECISIONS.md, 2026-10-18) adds `WRITE_EPG_DATA`, which inserting programs requires; the TV provider library's `READ_EPG_DATA` is removed. Both are normal permissions with no prompt; a store listing may name the first as access to TV channel data. Not looked at yet for a television release: the store's TV quality checklist beyond the manifest. Televisions that offer picture-in-picture (Fire OS does) do not get it: leaving pauses (DECISIONS.md, 2026-10-18). Beta 2 Phase 2 adds two normal permissions, with no prompt:
- `VIBRATE`, for a controller's rumble (F-002; interface haptics use the window's own haptic feedback, which needs none);
- `USE_BIOMETRIC`, for Forgot PIN's system prompt on a phone or tablet.

A store listing may show both. Reflux never sees what is entered in the system's prompt.

On Linux (the tarball), controller rumble (F-002, on by default since the Phase 2 final verification) writes force-feedback events to the controller's event device (`/dev/input/eventN`). Desktop sessions grant the seat's user access to game controllers' nodes (systemd's `uaccess`), so nothing is installed and nothing asks for rights. Where a node is not writable, rumble is quietly not offered. Reflux never asks for root, and never tells anyone to add themselves to the `input` group, which would expose keyboards too. On Windows, Java2D's own Direct3D pipeline is turned off at start (B-002); an explicit `-Dsun.java2d.d3d` in a launcher's options is respected.

Android release builds also need what debug builds do not: a signing configuration, shrinking with keep rules for the engine modules, and a look at what the desktop-only classes left in those modules (the JDBC database opener, the JDK HTTP client) do to a shrunk build.

Servers and shares are now added in the application. What that changed, and what it did not: the password typed for a Jellyfin server is sent once, to sign in, and is not kept anywhere; the form holds a password only while it is open, shows it masked, and clears it after connecting; a failed connection is reported to diagnostics as its kind and the connector's own detail (an HTTP status, an SMB status name), never with the request, the address's credentials, or the password; an address with a name and password written into it is refused, so they cannot end up in a stored or logged address; and the sources page shows an address and a user name, never a password or a token. Plain `http://` addresses are accepted for home servers, as before (the plain-HTTP question above is unchanged).

Source credentials (Jellyfin access tokens, WebDAV and SMB passwords) are kept out of the library database where the platform allows (decision log, 2026-10-14):

| Platform | Where a connection is kept | What the database holds |
| --- | --- | --- |
| Windows | Credential Manager, as a generic credential of the signed-in user (`Reflux/<library>/<source id>`) | A reference, `keychain:v1:<source id>` |
| Linux with a running Secret Service (GNOME Keyring, KWallet, KeePassXC) | The Secret Service, through `secret-tool` | A reference |
| Linux without one (a bare window manager, a container) | Memory, for this run of Reflux only (`SessionSeal`); the connect screen and the diagnostics log say so; after a restart the source shows as not connected until signed in to again | A reference, `session:v1:<id>` |
| Android | The library database, encrypted with an AES key held in the Android keystore | Ciphertext |

- A connection stored in the open by an earlier version is moved at start, and keeps working; if the store refuses it, it is left as it was and the problem is logged. A new connection that cannot be kept securely where secure storage exists is not kept at all.
- What was moved is not left behind in the library's file (B-302): what it deletes is overwritten, and an existing library is rewritten once. This is no forensic erasure: a drive's wear levelling, snapshots, filesystems that copy on write and backups can keep old data.
- Removing a source removes its entry from the store. Removing a Jellyfin server also asks the server to revoke that token (best-effort; decision log, 2026-10-19).
- Nothing outside the source adapters reads a connection, and nothing in the Media Core sees one.
- Verified: the Windows store with a real round trip, and the migration and failure paths with a store in memory. The Linux Secret Service path is tested by a real round trip through GNOME Keyring, encrypted and unencrypted, across a restart of the keyring, on every CI run (`tools/ci/secret-service-check.sh`), and in disposable desktop VMs (RC 1 Part 8.10).
- Linux with a Secret Service (2026-12-12, B-171 and B-172; decision log): a connection is written as one line (`reflux-b64:v1:` and Base64, which is a form, not encryption), read back, and refused if it did not come back whole. GNOME Keyring's unencrypted keyring keeps only the first line of a secret, which lost the token of every connection written before this. Such a connection is kept and its source asks to be signed in to again; nothing is deleted. A keyring that is locked or doesn't answer is never taken for a lost sign-in, and never replaced by storage in the open. A keyring given an empty password is not encrypted: it protects a sign-in no better than the file's permissions.
- Linux without a Secret Service (2026-12-04, A-09; decision log): new sign-ins are no longer kept in the open. A connection an earlier version stored there in the open is left as it was and keeps working (moving it needs a store; deleting it needs the person); Sources says so and offers both (2026-12-26, B-303). Tested: `CredentialStorageTest` (both paths, a restart, a store that answers again, the PIN key).
- Still open: on Android the database holds ciphertext rather than a reference; a Linux desktop without a Secret Service cannot keep a sign-in across restarts (LINUX-01 of Beta 4, after a security review).

The diagnostics log, the Android system log, and Reflux's own log file pass everything through `Redaction`: credentials in addresses, query parameters, and headers, a Jellyfin token quoted on its own (`Token="..."`), and the per-file tokens of the SMB stream server's loopback addresses. So does the engine's own verbose log that the developer switch `REFLUX_MPV_LOG` turns on: Reflux takes libmpv's log messages and writes them itself, rather than letting libmpv write a file it cannot redact (libmpv records every option it is given, a Jellyfin stream's authorization among them).

## Metadata provider

- **Trakt** (D5, DECISIONS.md, 2026-11-15, "Trakt is the metadata provider"), through `metadata:trakt` on the Standard API: no account, no OAuth, no client secret (none exists anywhere in the repository or the workflow).
- **The Client ID is configuration, not a secret.** Locally: `-Preflux.trakt.clientId=<id>` or `REFLUX_TRAKT_CLIENT_ID`, with the **development** Client ID (Trakt's app for development). Releases: the GitHub Actions repository **variable** `REFLUX_TRAKT_CLIENT_ID` (Settings, Secrets and variables, Actions, Variables), holding the **production** Client ID, which Trakt issues as a separate app once production access is granted; the development ID is never put there. The release workflow passes it to the Linux, Android, and Windows builds and fails a tagged run at once when it is empty (and `release.py build --tag` refuses too); a rehearsal builds without one, and its app makes no lookups. Neither prints it; the manifest records only `"metadataProvider": {"name": "trakt", "clientId": "client id supplied"}` or `"no client id"`.
- **Attribution** (Trakt's API use policy): "Reflux uses Trakt but is not endorsed or certified by Trakt." on the About page whenever the provider is in the build, on the website's third-party page, and in the store descriptions (`release/store-listing.md`). No Trakt logo is used.
- **Images** are Trakt's own URLs, cached by `ArtworkCache`, never hotlinked (METADATA.md, "Artwork cache").
- **Rate limits** are followed by the adapter (METADATA.md, "Requests to Trakt").
- **State (2026-11-16):** Trakt granted read-only Production access; the Production app (no Client Secret issued; user sign-in off) is the repository variable `REFLUX_TRAKT_CLIENT_ID`, confirmed by digest against the Trakt console and against the Development ID (different). Live lookups with the Production ID, release-configured desktop and Android builds carrying it, artwork cached, and title-only requests are recorded in VERIFICATION.md ("M11 closure and M12 Phase A start"). The development ID was used live on 2026-11-16 (VERIFICATION.md, "D5").
- **Never cut a release locally.** A Gradle property (`-Preflux.trakt.clientId`, or `reflux.trakt.clientId` in `~/.gradle/gradle.properties`) takes precedence over `REFLUX_TRAKT_CLIENT_ID`; a machine with the development ID in its Gradle properties would build it into a "release". The workflow's runners have no such property, so the variable is what a release carries.

## Media handling gaps

Known, deliberate, and visible in the library rather than silent:

- **Multi-part files** (`CD1`/`CD2`, `part1`/`part2`) are identified as one work but appear as separate versions instead of playing in sequence. Solving it means a version made of several locations; the version model has one location per version today.
- **Episodes with no show name anywhere in their path** (`S01E01.mkv` at the top of a folder) are grouped under one unnamed show; nothing in the path tells such files apart. Decided for V1 (DECISIONS.md, 2026-10-17): grouped per folder, named after it, and offered to Identify; not built yet.
- **Disc structures** (`BDMV`, `VIDEO_TS`) are recognized and skipped. Playing them means treating a folder as one playable version and handing the engine a disc path.

## Playback over the network

- A server that stops answering without closing its connections (a machine that loses power or its network) plays on from what was buffered; once that runs out, the player shows that it is waiting, and after thirty seconds of waiting it says the source has stopped sending and offers Try again and the way back, on every platform (decision log, 2026-10-16). Where the engine gives up sooner by itself (Media3's read timeout on Android, about a minute after the silence began in the live run, so usually after the thirty seconds), the same message comes then. The desktop behavior is tested against the real engine and a connection held open in a test; it has not yet been rerun by hand against a real server. A server that closes its connections is reported as unreachable.
- On a Jellyfin server, a position Reflux reports near the end of a work is held at 85% of its running time until the playback finishes, so that the server does not count the work watched by its own rule before the viewer has (decision log, 2026-10-17). The server's own clients therefore resume a little earlier there than where the viewer left; Reflux itself resumes at the exact position. A server whose administrator set its maximum resume percentage below 90% can still count a work watched early.

## Platforms and input

- Verified: Windows 11, and Linux on X11 with a compositing manager (Ubuntu 24.04). Wayland has only been reached through XWayland; X11 without a compositor shows the player's controls window opaque.
- Controllers: the readers and everything above them are tested; a session with physical Xbox and PlayStation controllers is still owed (`PhysicalControllerTest` is the script for it).
- Television: verified on the Google TV emulator only. A real television or streaming box is still owed, and with it everything an emulator cannot show: hardware decoding, 4K, HDR and Dolby Vision, an HDMI receiver's audio formats, drives plugged into the device, and a real remote in the hand.
- Media keys on desktop are read on Windows while Reflux has focus (M10); Linux, and the system's own transport controls while Reflux is not the focused window (Windows SMTC, Linux MPRIS), are planned for Beta 4 (PLAY-05, PLAY-06).

## Third-party notices

The About page lists the third-party software in each build, with its license texts, from `legal/` (DECISIONS.md, 2026-10-19):

- `legal/components.txt`: one line per component (name, license, texts, targets, Maven module patterns, a note), and `legal/licenses/`: the texts, verbatim, taken from the artifacts where they carry them (`META-INF/LICENSE*`), otherwise from the license's canonical source.
- `legal/credits.txt`: the readable credits About shows under "Credits and technology" (name, role, targets, a note), generated into the app the same way. Names and roles, never logos; a service Reflux only connects to (Jellyfin, Plex) says it is its owner's and that Reflux is independent of it (DECISIONS.md, 2026-11-12). It is not a license notice and is not checked against the classpath.
- `./gradlew check` runs `checkThirdPartyNotices` for `desktop:app` (its runtime classpath) and `android:app` (its release runtime classpath): it fails, naming the modules, when a module no line covers appears, or when a line's modules have all gone. Native code is not seen by it: Skia and ICU (inside Skiko's runtime), libmpv, and a bundled Java runtime are kept by hand.
- When it fails after a dependency change: read the new module's license from its POM and from the license files in its artifacts, add it to an existing line when it is the same project under the same license, otherwise add a line and, for a license whose text names its copyright holder (MIT, BSD), its own text file. Never infer a license from a project's name.
- Audited 2026-10-19: everything on both runtime classpaths is Apache-2.0 except Bouncy Castle, MBassador, and SLF4J (MIT), SQLite JDBC's original Zentus code (BSD-2-Clause, beside its Apache-2.0), and JNA (Apache-2.0 or LGPL-2.1-or-later); Skiko's desktop runtime adds Skia (BSD-3-Clause) and ICU data (Unicode-3.0). No artifact carries an Apache `NOTICE` file. Media3 used the platform's decoders alone, so no FFmpeg was in the Android package. **Changed 2026-12-20:** the Android package carries FFmpeg audio decoders (B-230; [THIRD-PARTY.md](THIRD-PARTY.md)), and no Android artifact is distributed until the conditions in [DECISIONS.md](../decisions/DECISIONS.md), 2026-12-20, are met: patent review, licensing review, corresponding source, provenance.

## Project

- Reflux is free and open-source software under GPL-3.0-or-later (DECISIONS.md, 2026-11-19, superseding the proprietary notice of 2026-10-19). `LICENSE` is the GPL's text, unmodified; `NOTICE` is Reflux's notice and section 7 terms (no right to the name or the logo; modified versions marked as changed). The About page shows `NOTICE` then the license; the desktop archives carry both. Third-party components keep their own licenses.
- Reflux is free: no price, subscription, Pro tier, feature gating, or in-app purchase, so store listings declare none (DECISIONS.md, 2026-10-19). Donations, once the website has a destination for them ([BETA-1.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-1.md)), are voluntary and unlock nothing.

## Store and listing actions for the license (2026-11-19; owner's, none done)

Neither Google Play nor the Amazon Appstore has an open-source setting; the license changes no declaration, package, signing key, track, or test. When the license is public: optionally add the prepared open-source line to both listings (release/store-listing.md); nothing else in the listings, the privacy answers (the data flow is unchanged), the support contact, or Amazon's intellectual-property row needs changing. The builds now in testing carry the old proprietary notice on their About page until the next build is cut; that build should be the first one distributed after the license is public.

## Legal review

Questions for legal advice before builds go to people outside the project. None is drafted here; each is resolved, or decided as not needed, and recorded in DECISIONS.md:

- End-user terms (an EULA) for the Android, Fire TV, and desktop builds, beyond what Google Play and the Amazon Appstore apply by default.
- The copyright holder's legal name: whether "RSX Develops" is a registered name or the trading name of its owner, and so how the notice names it.
- The GPL transition (DECISIONS.md, 2026-11-19): the copyright status of AI-assisted portions; the GPLv3's "Installation Information" (section 6) for Android builds the stores distribute; the wording of `NOTICE`'s section 7 terms. Outside contributions are taken under the project's license (CONTRIBUTING.md); no separate agreement is planned.
- A libmpv Reflux bundles: Windows' stays LGPL with its texts and source offer (above); a Linux one may be GPL-enabled now that Reflux is GPL, with its configuration, every linked library's license, and its corresponding source verified before it ships, and the owner's codec exclusion applied (DECISIONS.md, 2026-11-19).
- The CI workflow (`.github/workflows/ci.yml`) runs the full check on Linux and Windows and the window tests on Linux. It has been run in its container locally but never on GitHub, because nothing has been pushed since it was written. Android is not deliberately part of it: the workflow sets up no Android SDK, so whether the Android modules build there depends on the hosted runner image happening to provide `ANDROID_HOME`; no instrumented test, emulator, or release build is run, and the Linux container has no SDK at all.
- The developer CLI is a diagnostic tool and is not distributed.
- Trakt (METADATA.md, "Provider and licensing"): the API use policy's terms for a free, donation-supported application on the Standard API, its attribution sentence, and its image-caching rule, read in full against the final build. (The TMDB questions recorded here before 2026-11-15 no longer apply: TMDB is not used.)

**M10 qualification still owed to a release (2026-11-13):** (the predictive back gesture on hardware passed on the Phone 2a, Android 16) picture-in-picture on a second Android version, a held seek on a physical remote, the Windows corners at 100, 150, and 200%, and the hosted `check`.

**Classification of what M10 leaves (2026-11-13).** Physically unqualified: the predictive back gesture (a human on a device), a second Android version for the picture-in-picture rule, a held seek on a physical remote, the Windows corners at 100, 150, and 200%, the 2560 x 1440 fullscreen chrome walk, TalkBack in the final pass, and hosted CI. Known intermittent: `AboutUiTest.aKeyboardGoesInAndComesBackToWhereItWas` (since M8). Deferred to V1.x: Linux media keys and corners.

## Stopping a release that is out

A published version is never edited and no store takes back a `versionCode`: the way back from a bad release is to stop its spread, then publish a fixed one with a higher number (VERSIONING.md).

1. **Stop new downloads.** Google Play: halt the release on its track (testers keep what they installed). Amazon Appstore: what the console offers for a live version is to be read in the console when it is first needed and written here; nothing is assumed. GitHub (Windows and Linux): mark the release as a pre-release, or move it back to a draft. The desktop update check does not read GitHub: it reads the website's signed `releases.json`, which `tools/release/release_feed.py build` makes from every record in `release/published/`, and records are never edited. **There is no way yet to leave a stopped version out of the feed**; until there is, a desktop that has not updated keeps being offered it until the fixed version is published (recorded as a gap in Beta 4's Phase 4 readiness).
2. **Tell testers** on the beta channel (docs/release/BETA.md) what to do: on a desktop, the steps above to go back to the former version with its copy; on Android, wait for the fixed version, since a store does not offer the former one.
3. **Fix and publish** as a new version through the unified process; its notes say what the stopped version did wrong.

The developer decides each step; none is taken by automation.

## Distribution (M11)

Planned in M11 ([BETA-1.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-1.md#milestones)); decided in DECISIONS.md, 2026-11-13 and 2026-11-15; evidence in VERIFICATION.md, "M11".

- **The release contract.** One chain, with no hand-typed seam: `reflux.version` → the `release: <version>` commit → the annotated tag `v<version>` (on `main` or `hotfix/<version>`, or, for a release candidate `1.0.0-rc.N` only, on `rc-1`; the workflow refuses anything else) → `release-info.json` → the artifacts → `SHA256SUMS`, `manifest.json`, `provenance.intoto.json` → the draft GitHub release (verified on another OS) → `release/published/<version>.json` (written by `release.py publish-record`, committed by a person, **never edited**) → the website → the store listings, whose "What's new" is `release.py notes`' text from the same `CHANGELOG.md` section. `release/stores.json` is the one hand-kept record (a console's state), checked by the website build.
- **Channels.** Android phones, tablets, Android TV, Google TV: Google Play (the AAB). Fire TV on Fire OS: the Amazon Appstore (the APK). Windows and Linux: the GitHub release, linked from the website. **No Android file is a GitHub release asset** (D1); the AAB and APK are taken from the workflow's `release` artifact within its 14 days.
- **Windows** is an installer and a ZIP with the same files (the installer since Beta 3, Phase 4), unsigned by decision; gate G-WIN (M11.5) decides signing or the Microsoft Store before broad 1.0 distribution. **Linux** stays a tarball that needs the distribution's libmpv (`libmpv2`; Ubuntu 22.04 does not ship it).
- **Owner runbooks:** `release/google-play.md`, `release/amazon-appstore.md`.
- **Done in the console session (2026-11-15):** Play account read (personal, so the 12-tester / 14-day closed test applies); the Play app and the Amazon app entry exist; `dev.rsxdevelops.reflux` is registered for developer verification; Play App Signing is on (no upload key yet: the first upload sets it, so only the workflow's upload-key AAB is ever uploaded); the store listings and the forms that need no owner decision saved as drafts; immutable releases on; the pre-M11 copies of the permanent ID removed from the Fire TV Stick and the Phone 2a; store screenshots regenerated.
- **Owner-pending, by name:** the upload key, the four `REFLUX_UPLOAD_*` secrets, and the `REFLUX_UPLOAD_CERT_SHA256` variable (none exist); entering the support e-mail (support@rsxdevelops.dev, decided 2026-11-16) in both consoles; the reviewer test source; Play's App access, IARC rating, target audience, Data safety, Android TV opt-in, Android XR (on by console default), uploading the new device screenshots (the second phone screenshot included); Amazon's category, support contact, target audience, privacy answer; Trakt's Client IDs (development, then production as the `REFLUX_TRAKT_CLIENT_ID` variable); the Windows signing eligibility check. D5 is decided: Trakt. Full table: VERIFICATION.md, "M11 console session".

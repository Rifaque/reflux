# Update architecture: research

Stage 1 research and planning, 2026-12-13. Nothing here is implemented, and the versioning policy is not changed. Evidence labels: **[R]** repository, **[O]** official documentation, **[T]** third-party, **[I]** engineering inference. Confidence is high, medium or low.

## Summary and recommendation

**Goal.** A person running Reflux learns that a newer version exists, can get it safely, and can recover if it goes wrong, without a Reflux account, a Reflux backend or any data leaving the device beyond the request itself (V1.3 plan: "opt-in, nothing sent but the request" [R]).

**What exists.** One release identity and a verified release chain: `reflux.version` → tag → `manifest.json`, `SHA256SUMS`, `provenance.intoto.json` → GitHub release → `release/published/<version>.json` → website (VERSIONING.md, "The distribution chain"; `tools/release/release.py`) [R]. Windows has an Inno Setup installer that updates in place when a newer one is run, per user, unsigned [R]. Desktop refuses a library from a newer Reflux [R]. Nothing in the app checks for a newer version, nothing is signed beyond GitHub build provenance and SHA-256, and no backup is made before a database migration (none found in `library/src/jvmMain/.../LibraryDatabase.kt` or the Android environment) [R].

**Recommendation.**

1. **Notify first, install by hand-off.** Desktop gets an opt-in update check, a download that is verified (SHA-256 from a signed feed), and a hand-off to the platform's own installer. No silent install, no self-patching of files, no background service in 1.0.
2. **Release metadata is a static, signed feed on the website**, generated from the existing published records by the website build. No new backend; no GitHub API call from the app. The feed is signed with an offline Ed25519 key (minisign format) so a compromise of the host or the GitHub account cannot redirect users to a different file [I, high for the threat model, medium for the exact tooling].
3. **Never self-update what something else owns.** Android store builds (Play, Amazon) are updated by their store; Linux packages and the Windows Store, if ever used, by their manager. The `lib/installed-by-package` marker already identifies package installs on Linux [R].
4. **Back up before migrating.** Before a schema migration the library file is copied (after a WAL checkpoint) so a rollback is real. This is a precondition for any updater and does not exist today.
5. **Say what an unsigned build costs.** Until G-WIN is decided, every Windows update is a new unsigned file that SmartScreen judges afresh [O]; the design must not hide that, strip the download mark, or tell anyone to turn protections off.
6. **Android: no in-app update API.** Play's in-app update library is proprietary (Play Core terms) and the stores already auto-update; the benefit does not justify a non-free dependency in a GPL project [I, medium].

**Findings that change scope.**

- The requested categories map onto the existing policy: a hotfix is a PATCH release made on `hotfix/<version>`; "patch" and "hotfix" differ in urgency and branch, not in version class (VERSIONING.md, "Hotfixes") [R]. The updater needs an *urgency* flag, not a new version class.
- The Windows install path for an in-app hand-off is constrained by the installer: it never closes a running Reflux and, silently, stops with exit code 7 when the app is running [R]. The app must exit before Setup runs and restart afterwards itself.
- Android store builds are not on GitHub by decision (RELEASE.md) [R], so there is no sideload update path at all.
- G-WIN (signing or the Microsoft Store) is open and decides how much of the Windows design is final.

## Current state

| Area | State | Evidence |
| --- | --- | --- |
| Version identity | One product version in `gradle.properties`; derived `versionCode`, `windowsVersion`, `linuxVersion`; grammar `MAJOR.MINOR.PATCH[-stage.N]` | VERSIONING.md [R] |
| Release records | `release/published/<version>.json` (schema 2): version, versionCode, windowsVersion, linuxVersion, channel, commit, tag, builtAt, artifacts (name, platform, arch, kind, size, sha256, signed, distribution), metadata provider | `release/published/0.9.0-beta.3.json` [R] |
| Record writer | `release.py publish-record` re-verifies the downloaded release, compares GitHub's asset digests, refuses a tampered manifest, never overwrites | `tools/release/release.py:645` [R] |
| Website data | `website/scripts/release-data.mjs` reads `release/published/*.json`, validates (`validatePublished`), presents (`presentPublished`), adds changelog sections | `release-data.mjs:43-54` [R] |
| Distribution | Android: Play (AAB) and Amazon (APK), never on GitHub. Windows and Linux: GitHub release linked from the website | RELEASE.md, "Distribution (M11)" [R] |
| Signing | Android upload key plus store signing; Windows unsigned by decision (2026-11-08), G-WIN open; Linux unsigned archives and packages; GitHub signed provenance and SHA-256 for every artifact | DECISIONS.md 2026-11-08, 2026-12-04 [R] |
| Windows installer | Per user, `PrivilegesRequired=lowest`, `%LOCALAPPDATA%\Programs\Reflux`, same identity on update, files moved to `{app}\.previous` and restored on failure, never closes Reflux (exit 7 silent), refuses an older installer over a newer one without `/ALLOWDOWNGRADE`, uninstall keeps data | `desktop/app/packaging/windows/reflux.iss`, `install.iss`; RELEASE.md [R] |
| Linux packages | `.deb` (Ubuntu 26.04), `.rpm`, Arch package, tarball; no apt, dnf or AUR repository yet; a packaged image carries `lib/installed-by-package`; Flatpak not delivered | LINUX-PACKAGES.md, `LinuxDesktopEntry.PACKAGED_MARK` [R] |
| Database compatibility | Forward-only migrations (SQLDelight); desktop `NewerLibraryException` before anything is written; Android refuses a downgrade (store `versionCode` rule, SQLite helper) | `LibraryDatabase.kt`, `LibraryDowngradeTest`, RELEASE.md [R] |
| Privacy contract | "Nothing" is sent to RSX Develops; an update check would be the first Reflux-related request outside the user's servers and Trakt | PRIVACY.md, "Over the network" [R] |

## One release identity

Everything the updater knows about a version must come from the chain, never from a second typed value (VERSIONING.md rule 9) [R].

- The comparison key is the SemVer `version` string. `versionCode` (Android) and `windowsVersion` (installer) are derived and carried for display and for installers only.
- Order, as VERSIONING.md states: `0.9.0-beta.3 < 1.0.0-rc.1 < 1.0.0 < 1.0.1 < 1.1.0-beta.1 < 1.1.0` [R]; build metadata (`+BUILD`) never takes part. The client implements SemVer 2.0 precedence, tested with the policy's own examples and the three bounds `alpha < beta < rc < release`.
- The feed lists only versions that have a record in `release/published/`. The record is written after the release is published and a version is never rebuilt [R], so the feed cannot advertise something that is not downloadable, and the feed lags a release by the website deploy (the safe direction).
- The record's `channel` field (`beta` in beta.3) is derived from the stage; the feed derives the channel again from the SemVer string and checks they agree.

## Release metadata source

| | Static feed on the website (recommended) | GitHub Releases API |
| --- | --- | --- |
| Source of truth | Built from `release/published/*.json` and `CHANGELOG.md` by `release-data.mjs` | The release object |
| Schema control | Reflux's, versioned | GitHub's; fields can change and differ for drafts and pre-releases |
| Rate limits | The host's; a few KB of static JSON | 60 requests per hour per IP for unauthenticated requests [O: docs.github.com REST rate limits]; shared by every user behind one address |
| Who sees the request | The website host (Vercel processes request IP addresses; the site has no analytics or cookies [R, PRIVACY.md, "The website"]) | GitHub (IP address, user agent) |
| Signature possible | Yes, a detached signature beside the file | Only TLS; GitHub's own digests per asset |
| New infrastructure | None: a build output of the existing site | None |
| Failure mode | Site down: no update notice; downloads still on GitHub | GitHub down or rate limited |
| Privacy fit | One new, documented row in PRIVACY.md ("the update check") | Same, with a third party that is not the project's site |

**Proposed feed** `releases.json` (schema 1), a build output of the website, with `releases.json.minisig` beside it:

```json
{
  "schema": 1,
  "generatedAt": "2026-12-13T00:00:00Z",
  "channels": { "stable": "1.0.0", "rc": "1.0.0", "beta": "1.0.0" },
  "releases": [
    {
      "version": "1.0.0",
      "channel": "stable",
      "publishedAt": "2026-..-..",
      "urgency": "normal",
      "notes": "Plain-text excerpt of the changelog section (at most 2 KB)",
      "notesUrl": "https://<site>/releases/1.0.0",
      "artifacts": [
        { "platform": "windows", "arch": "x64", "kind": "setup", "name": "reflux-1.0.0-windows-x64-setup.exe",
          "url": "https://github.com/<account>/reflux/releases/download/v1.0.0/...", "size": 0, "sha256": "...", "signed": false },
        { "platform": "linux", "arch": "x64", "kind": "deb", "...": "..." }
      ],
      "stores": { "googlePlay": "dev.rsxdevelops.reflux", "amazonAppstore": "dev.rsxdevelops.reflux" }
    }
  ]
}
```

- Fields not present in a record today: `publishedAt` (the record has `builtAt`, not the publication time) and `urgency`. Records are "never edited" [R], so both come from a separate, signed advisory file in the repository (for example `release/advisories/<version>.json`, written by the maintainer when a version is published or later flagged) merged by the website build. New record fields are a change to `release.py` and need a decision (pending decision U3).
- Artifact URLs and digests are copied from the record; `release.py` already checks them against GitHub's asset digests [R].
- The feed carries at most the last N releases per channel (proposed 10) so it stays small.
- **Channels.** `stable` is a release with no pre-release stage; `rc` and `beta` include everything of their stage and above. A user on `0.9.0-beta.3` with channel `beta` is offered `1.0.0-rc.1` and then `1.0.0`; a `stable` user is offered only `1.x` releases. Moving from a pre-release channel to stable happens when stable overtakes by SemVer; the app never moves a person to a *lower* version.
- A beta or RC channel is chosen in Settings; the default is `stable`, except that a pre-release build defaults to its own channel so testers are not stranded.

## Check cadence, opt-in and privacy

| Decision | Proposal |
| --- | --- |
| Default | **Off.** Asked once, in plain words, after the first successful start of a build that has the feature, and always available in Settings. Nothing is sent before the choice |
| When | At start and at most once per 24 hours while running; never in the background when closed (no service, no timer in 1.0); a manual "Check now" |
| What is sent | One HTTPS GET of the feed and, if a newer version exists and the person chose to download, one GET of the artifact from GitHub. Fixed user agent `Reflux-update-check`; **no version, platform, language, device or profile identifier in the request**; the client fetches the whole feed and decides locally |
| What is kept | Last check time, last seen version, "skipped version", feed signature result, in `setting` (device level) |
| Where documented | PRIVACY.md "Over the network": a new row naming the website host and GitHub as recipients of an IP address and user agent, only after opt-in; the website privacy page and store declarations change with it |
| Metered networks | On Android none (store updates); on desktop the download starts only after the person asks |
| Store builds | The check is not compiled in or is inert: Play and Amazon handle updates (below) |

Open question: the first-run prompt is a new interruption; the alternative is a Settings switch plus a quiet About-page line. Pending decision U1.

## Notify, download, verify, install, restart

```mermaid
flowchart TD
    A[Start or Check now, opt-in on] --> B{Install owned by a package manager or store?}
    B -->|Yes: marker, store build| B1[Show version only, name the owner of updates]
    B -->|No: Windows installer, zip, tarball| C[GET releases.json and releases.json.minisig]
    C --> D{Signature valid for embedded key?}
    D -->|No| D1[Ignore feed, log, say nothing alarming]
    D -->|Yes| E{Newer version on my channel?}
    E -->|No| E1[Record check time]
    E -->|Yes| F[Notice with notes, urgency, Skip, Later, Download]
    F --> G[Download to data dir updates/, resumable]
    G --> H{Size and SHA-256 match the signed feed?}
    H -->|No| H1[Delete file, report, keep running version]
    H -->|Yes| I[Back up library file before the new version opens it]
    I --> J{Windows installer?}
    J -->|Yes| K[Quit Reflux, run Setup, restart Reflux on exit 0]
    J -->|zip, tarball| L[Open folder with the file, show steps]
    K --> M{Setup result}
    M -->|0| N[New version starts, migrates, keeps backup]
    M -->|2, 5, 7 or failed| O[Installer restored old files, Reflux restarts old version, file kept]
    N --> P{Newer library refused or migration fails?}
    P -->|Yes| Q[Offer restore of the backup and the previous installer]
    P -->|No| R[Done: record version, prune old downloads and backups]
```

### Verification layers

| Layer | What it proves | Where | Verdict |
| --- | --- | --- | --- |
| TLS to the website | The request reached the site's certificate holder | App | Necessary, not sufficient: it does not protect against a compromised site deploy or account |
| Signed feed (Ed25519, minisign format) | The feed's author holds the offline key | App, key embedded (two keys, so one can rotate) | **Recommended.** JDK 15 and later has EdDSA; JDK 21 provides it in the `jdk.crypto.ec` module, which is not in the explicit runtime module list in `desktop/app/build.gradle.kts:143`; the runtime image must be checked to include it [I, medium] |
| SHA-256 in the signed feed | The file is the one the feed names | App | Required |
| GitHub build provenance (attestation) | The file was built by this repository's workflow at this commit [O: GitHub Artifact Attestations] | Manual (`gh attestation verify`), already printed in release notes [R] | Not verified in-app in 1.0: Sigstore bundle verification on a JVM is a separate project; keep as a documented manual check |
| Authenticode | The publisher's identity, if G-WIN selects signing | `WinVerifyTrust` in the app, publisher pinned | Add only if signing is adopted |
| Android and Linux package signatures | Store or distribution signature | The store or package manager | Not Reflux's concern |

**Compare minisign (Ed25519) with TLS only.** TLS-only means anyone who can change the website's deployed files (a stolen Vercel or GitHub credential, a malicious dependency in the website build) can publish a feed with a matching hash for a malicious installer. A detached signature made on the developer's own machine, with a key that is not in CI, turns that into "update checks stop working", which fails safe. The cost is key custody and a documented rotation procedure: the app embeds the current and next public keys; a loss of the key means shipping a new build through the stores and the website. For a project whose releases are already attested, an offline update-signing key is the proportionate next step [I, high]. Alternatives (TUF-style metadata with expiry, roles and thresholds) offer rollback and freeze protection but are heavy for one maintainer; the feed's `generatedAt` plus a client rule "ignore a feed older than the last one seen" gives the main rollback protection cheaply [I, medium].

### Install hand-off by platform

- **Windows installer (recommended path).** Save the verified `setup.exe` in the data directory, ask the person to confirm, then: (1) Reflux closes cleanly, (2) a detached helper waits for the Reflux process to disappear, (3) runs Setup visibly (`/SILENT` shows progress; a very silent run adds nothing to the person's trust), (4) restarts Reflux if Setup exits 0. Setup's own rules apply and are kept: same identity, same folder, `{app}\.previous` restore on failure, refusal of an older installer over a newer one [R]. Exit code 7 (the app was still running) is retried once and otherwise leaves the file and a message. The helper must not be a second long-lived process: it exits after restarting.
- **Windows zip.** Notify and open the download page or the folder; replacing files under a running app is not attempted. Zip users get the same notice with "Download" and the checksum.
- **Linux tarball.** Notify and link; in-place replacement is possible only when the extracted folder is writable and the running image can be swapped, and gives little over a manual extract. Deferred.
- **Linux packages** below. **Android** below.

### Restart and state

The app writes a small `update-pending` record (version, file, previous version) before quitting, so the next start can tell "just updated" from "started normally", show the notes once, and detect "the update did not take" (the version did not change). The library is closed before Setup runs; SQLite WAL is checkpointed at close.

## Database compatibility and backup

- **Facts [R].** Migrations are forward-only. Desktop reads `PRAGMA user_version` read-only and throws `NewerLibraryException` if it exceeds the build's schema, before any write. Android refuses a downgrade by the store's `versionCode` rule and the SQLite helper. PATCH releases promise "no change to stored data that an older version cannot read" (VERSIONING.md), MINOR may migrate, MAJOR may break.
- **Gap.** A migration modifies the user's only copy of the library in place. A failed or unwanted upgrade has no way back except a reinstall of the old version, which then refuses the migrated file. This is the single largest recovery risk of any updater.
- **Proposal.** When `user_version` is lower than the build's schema (an upgrade is about to migrate), copy the library first: `PRAGMA wal_checkpoint(TRUNCATE)`, then copy `library.db` to `backups/library-v<old schema>-<date>.db`, keep the last two, never copy while another process is writing (the instance lock, see BACKGROUND-MONITORING-RESEARCH.md). On Android the same in the app's files directory (no cloud backup, `allowBackup="false"` [R]). The copy holds watch state, profiles (PIN verifiers) and source records with references, not tokens, because secrets are in the platform store [R]; it is as sensitive as the library itself and stays in the data directory.
- **Rollback in practice.** PATCH update: the previous version opens the same library (policy), so rolling back is installing the previous installer. MINOR or MAJOR: restore the backup, then install the previous version. The "newer library" dialog should name the backup if one exists.
- **A test the policy needs.** CI should fail a PATCH release whose `schemaVersion` differs from the previous release's. Not present today (the test that exists, `LibraryDowngradeTest`, covers refusal) [R].

## Windows

| Option | Who updates | Notify | Effort | Unsigned consequence | Verdict |
| --- | --- | --- | --- | --- | --- |
| In-app check, hand-off to the Inno Setup installer | The person, one click | Yes | Medium (feed, check, download, verify, helper) | Each new setup file is a new unsigned file; "unsigned files must build reputation anew with every update" and reputation builds organically from download volume [O: Microsoft SmartScreen reputation] | **Recommended for 1.0** |
| winget | The person, `winget upgrade` | No | Low per release: a manifest (`InstallerType: inno`) PR to the community repository; automated validation checks the hash, URL reputation and runs the installer [O: winget repository docs] | SmartScreen validation can fail a URL with a bad reputation; no signing requirement was found in the pages read [O, low] | Additive, after approval; each submission is a publication |
| MSIX or Microsoft Store | The Store updates automatically | Store's | High: a packaged JVM app needs MSIX packaging and testing; individual developer registration is free as of 2025 [T: Windows developer blog]; Microsoft says publishing to the Store "is the most reliable way to avoid warnings entirely" [O: SmartScreen reputation page]; the Store does not re-sign EXE or MSI installers, so a non-MSIX submission would need its own signature [T, medium] | Removes the warning for Store installs; Store policy fit for a GPL, locally run application was **not researched** | Decided with G-WIN, not here |
| Signed direct download (code signing) | In-app hand-off as above | Yes | Certificate, key custody, possible SignPath or similar service (DECISIONS.md grep for "SignPath" found nothing; not evaluated) | Reduces but does not remove warnings; reputation still builds [O] | G-WIN |
| Silent in-app install | Reflux | Yes | High | Skips the one moment a person sees what is being run; Smart App Control, where on, blocks an unsigned update regardless [R, O] | Not recommended |

**Download mark.** A browser-saved file carries the Mark of the Web and triggers SmartScreen. A file the app downloads itself does not carry it unless the app adds it [I, medium]. Reflux must not add logic to make an unsigned installer quieter, and must not suggest disabling SmartScreen or Smart App Control (DECISIONS.md 2026-11-08) [R]. It does verify the hash and signature itself and shows the publisher as "unsigned" in the notice.

**Per-user install** means the update runs without elevation and cannot update a machine-wide copy; the installer refuses another folder for an existing install [R]. A package-managed Windows copy (Store) would carry its own identity and disable the in-app check.

## Linux

| Install | Who updates | In-app behaviour | Notes |
| --- | --- | --- | --- |
| `.deb` (Ubuntu 26.04) | `apt` on the user's request; **no apt repository exists** [R], so a newer package is downloaded by hand and installed with `apt install ./reflux-<v>.deb` | Notify only: version, notes, download link and checksum, and the install command. Never self-update, never run `sudo` | `lib/installed-by-package` is present [R]; package upgrade is tested in containers [R] |
| `.rpm` (Fedora and relatives) | Same; no dnf repository | Same | RPM versions use `~` for pre-releases (`0.9.0~beta.3`) so order is right [R] |
| Arch package | `pacman` on a local build now; AUR `reflux-bin` planned in Part 9 and would update through the helper | Notify only | LINUX-PACKAGES.md "Publishing later" [R] |
| Tarball | The person extracts a new one | Notify with link; replacement in place deferred | Extracted install writes its own per-user desktop entry [R] |
| Flatpak | Not delivered (the Flathub manifest policy recorded in LINUX-PACKAGES.md) [R] | Not applicable | Would update through the portal |

Rules: when the marker exists, the check can run (if opted in) but the notice names the package manager and offers no install button; where the packaging gains a repository later (apt, dnf, AUR, Copr), the notice stops and the package manager's own update notice takes over. Reflux never writes outside the user's data directory when updating.

## Android and Fire TV

| Topic | Fact | Evidence |
| --- | --- | --- |
| Distribution | Play (AAB) and Amazon (APK), never GitHub | RELEASE.md [R] |
| Play in-app updates | Flexible (background download, graceful state monitoring) and immediate (full-screen, restart) flows through the Play In-App Update Library, part of the Play Core libraries | [O] developer.android.com/guide/playcore/in-app-updates |
| Licence of that library | Use is under the "Play Core Software Development Kit Terms of Service" (last modified 2020-09-24), which says Google owns the intellectual property rights; Chromium's record lists the older Play Core library as "Android Software Development Kit License"; F-Droid treats it as non-free | [O] developer.android.com/guide/playcore; [T] chromium.googlesource.com; F-Droid issue tracker |
| Reflux today | No Play Services or Play libraries in the build files | grep of `*.kts`, `*.toml`, `*.properties` [R] |
| Play auto-update | Default behaviour of the Play client for installed apps; a user can turn it off | Play behaviour, not read in this pass [I] |
| Amazon | Approved updates reach Fire TV automatically; updates without permission changes install in the background; those with permission changes need approval; a version code lower than the installed one is refused | [O] developer.amazon.com/docs/app-submission/update-published-app (read via search summary) |

**Recommendation.** Do not add the Play In-App Update library: a proprietary SDK under terms that restrict redistribution in a GPL-3.0-or-later application is a licensing question the project would have to settle with a lawyer, and the stores already update apps (GPLv3's "System Library" exception covers components normally distributed with the operating system, which a bundled app library is not [I, medium; legal review, not a conclusion]). Rely on store auto-update. The in-app notice on Android is a read-only line in About ("Update through Google Play" or "through the Amazon Appstore"); no feed request is made from store builds. Google Play's Device and Network Abuse policy forbids an app from updating itself by any means other than Play, which also rules out APK download for a Play build [I, medium; not opened in this pass; verify before relying on it]. Fire TV: the Appstore review means a hotfix can take days to reach people (Amazon's own note on update timing) [O, low]; the honest expectation goes in the release plan.

## Update types

VERSIONING.md defines the classes; the requested categories map as follows [R].

| Request | Class in the policy | Branch and tag | Data change allowed |
| --- | --- | --- | --- |
| Hotfix `1.0.1` | PATCH, from the tag of the release it fixes | `hotfix/1.0.1`, tag `v1.0.1` | None that an older version cannot read |
| Patch `1.0.2` | PATCH | main line, tag `v1.0.2` | Same |
| Minor `1.1.0` | MINOR: features, sources, platforms, schema migrations | tag `v1.1.0` | Forward-only migrations |
| Major `2.0.0` | MAJOR: a break the user notices; needs a DECISIONS.md entry | tag `v2.0.0` | May be irreversible |
| Beta, RC | Pre-release stages of the line (`1.1.0-beta.1`, `1.1.0-rc.1`) | `rc-1` or `main` | Follows its target class |

| Type | Notice | Default action | Urgency handling | Migration and backup | Rollback |
| --- | --- | --- | --- | --- | --- |
| Hotfix | "Reflux 1.0.1 is available" + notes | Download offered | Normal, or `security` from the advisory file | None expected; backup made anyway on any upgrade | Install the previous installer; same library opens |
| Patch | Same | Download offered | Normal | None expected | As above |
| Minor | Notes in full, "adds a library format change" | Download offered, never automatic | Normal | Backup before first start of the new version; migration | Install previous version **and** restore backup |
| Major | Full notes, an explicit "what changes" screen | Person must confirm each step | Never `security` alone | Backup, possibly manual export | Documented per release; may be impossible |
| Beta | Only to `beta` channel, labelled pre-release | Download offered | None | As minor | As minor |
| RC | `beta` and `rc` channels | Download offered | None | As minor | As minor |

### Security-critical updates

- A signed advisory marks a version `urgency: security` with a one-paragraph plain statement of what is fixed and who is affected. No CVE detail beyond what the advisory says.
- Presentation: a persistent but dismissible banner on Home and in Settings and About, in the same quiet style as other notices; never modal, never blocking playback, never a forced restart. A skipped security update comes back after 7 days.
- Reflux has no remote disable and no minimum-version block (local-first: nothing to enforce it with and nothing to phone home to). A version too old to be supported shows an information line, not a lock.
- Android and package-managed installs: the banner states which channel will deliver the fix and links the release page.

### Release notes

The feed carries a plain-text excerpt produced from the same changelog section `release.py notes` already turns into store text (`release.py:590-607`) [R]; the full text opens on the website's release page. Notes are shown after the update too, once, from the `update-pending` record.

## Failure and recovery

| Failure | Detection | Behaviour | Recovery |
| --- | --- | --- | --- |
| Feed unreachable, DNS or TLS error | Request fails | Silent; try again at next opportunity | None needed |
| Feed signature invalid or missing | Verification fails | Ignore the feed entirely, log once to diagnostics, no user alarm | If persistent, a maintainer checks the key and the deploy |
| Feed older than the last one seen | `generatedAt` comparison | Ignored (rollback protection) | None |
| Download interrupted | Short read or error | Resume from the partial file by range request | Retry; delete after 7 days |
| Hash or size mismatch | After download | Delete file, report "could not be verified", keep running | Retry; report a bug |
| Disk full | Write error | Stop, say how much is needed | Free space |
| Setup refuses (exit 7: app running, or an older installer) | Exit code | One retry after waiting for exit; otherwise leave file and explain | Run the file by hand |
| Setup cancelled or fails mid-way | Exit code 2 or 5, or any other | Installer restores `{app}\.previous` [R]; old Reflux restarts | File kept |
| SmartScreen or Smart App Control blocks the new setup | Windows UI, not visible to Reflux | Reflux cannot know; the notice states what Windows may show (RELEASE.md wording) | Where Smart App Control is on, the person updates through another route or leaves the version |
| New version crashes at start | `update-pending` still set after N failed starts | Show a recovery page on the next start of the old executable only if present; no auto-rollback in 1.0 | Reinstall previous version; restore backup if the library migrated |
| Migration fails | Exception at open | Library untouched if the driver migrates in a transaction (**to confirm**); backup exists regardless | Restore backup; report |
| Older build meets a newer library | `NewerLibraryException` | Library untouched; dialog says install the newer version [R] | Install newer, or restore backup |
| Package-managed install shows a notice | Marker present | No install action | Update through the package manager or by hand |
| Feed names a version not on the channel | Channel rule | Hidden | None |

## Platform table

| Platform | Install type | Update owner | In-app check | In-app download | Install | Rollback |
| --- | --- | --- | --- | --- | --- | --- |
| Android phone, tablet, TV | Play | Google Play | No | No | Play | Play staged rollout (console) |
| Fire TV | Amazon Appstore | Amazon | No | No | Appstore (background) | Appstore refuses lower version code [O] |
| Windows | Inno Setup installer | Reflux hand-off | Yes, opt-in | Yes, verified | Setup, visible | Previous installer + backup |
| Windows | Zip | The person | Yes, notify | Optional | Manual | Manual |
| Windows | winget (if published) | winget | No | winget | winget | `winget install --version` [I] |
| Windows | Microsoft Store (if chosen) | Store | No | Store | Store | Store |
| Linux | `.deb`, `.rpm`, Arch | Package manager or by hand | Notify only | Link | `apt`, `dnf`, `pacman` | Package manager downgrade (tested for the deb in containers [R]) |
| Linux | Tarball | The person | Notify only | Link | Manual | Manual |

## Acceptance criteria

1. With the check off, no network request related to updates is made (verified by a request log in a test and a packet capture on one device); turning it on sends only the documented requests and none of version, platform, device or profile.
2. SemVer ordering is correct for the policy's examples, including `0.9.0-beta.3 < 1.0.0-rc.1 < 1.0.0 < 1.0.1 < 1.1.0-beta.1`, build metadata ignored, and channels select the right set; a build never offers a lower version.
3. A feed with a bad or missing signature, an older `generatedAt`, a wrong hash or a wrong size produces no install action (tests with fixtures; one test per case).
4. The feed is reproducible from `release/published/*.json` plus the advisory file; the website build fails if it lists an unpublished version or disagrees with a record's artifact digests.
5. Windows: from an installed `N`, "update" reaches `N+1` with the library, sources, watch state and profiles intact; a failed Setup leaves `N` running; verified in a Windows VM and on the developer's machine, labelled as such in VERIFICATION.md.
6. Linux package installs show a notice with no install action; a tarball install shows the link; no file outside the data directory is written by Reflux.
7. A library backup exists before the first start of any build that migrates, is restorable by a documented procedure, and a test migrates an old fixture library and restores it.
8. PATCH releases do not change the library schema (a CI check).
9. A security-flagged fixture version produces the persistent banner and nothing modal; dismissal returns after 7 days.
10. PRIVACY.md, the website privacy page, the store declarations and the Settings text describe the update check identically before the feature ships.

## Risks

| Risk | Effect | Mitigation |
| --- | --- | --- |
| Update-signing key lost or leaked | Updates stop, or a rogue feed is accepted | Offline key, two embedded public keys, rotation procedure written before use |
| Unsigned installer reputation | Warnings on every update; Smart App Control blocks | State it plainly; resolve through G-WIN |
| Hand-off helper bugs | App closed, installer not run | Keep the downloaded file; visible Setup; log; fall back to opening the folder |
| Migration without backup | Irrecoverable library | Backup before migration is a precondition |
| Feed host or GitHub unavailable | No notices | Downloads page remains the fallback |
| Dual update sources on Android | Policy violation on Play | No in-app update on store builds |
| `jdk.crypto.ec` missing from the jlinked runtime | Signature check cannot run | Verify the module list in the packaging task; add it |
| Over-promising security updates | Trust loss | Wording says "available", never "protected" |
| Linux repositories absent | Package users update by hand | Say so; plan repositories separately (needs approval) |

## Pending decisions

- **U1.** Opt-in presentation: one-time prompt or Settings only.
- **U2.** Whether the Windows hand-off is shipped in 1.0 or the first version is notify and link only.
- **U3.** Where urgency and publication time live (advisory file, or new fields in the record) and who may write them.
- **U4.** Update-signing key custody and rotation procedure.
- **U5.** G-WIN: signing, Microsoft Store, or documented unsigned.
- **U6.** Whether to publish to winget after 1.0.
- **U7.** Whether the Play In-App Update library is acceptable under the licence; recommendation is no.
- **U8.** Backup retention (number, age) and whether a backup is also made on a PATCH.

## Sources (accessed 2026-12-13)

- Play in-app updates: https://developer.android.com/guide/playcore/in-app-updates and https://developer.android.com/guide/playcore/in-app-updates/kotlin-java [O]
- Play Core SDK terms: https://developer.android.com/guide/playcore [O]; Play Core licence record: https://chromium.googlesource.com/chromium/src/+/5126cd0d65c7c4c06f72469289a89141c72c10e5/third_party/google_android_play_core/README.chromium [T]; F-Droid on Play libraries: https://gitlab.com/fdroid/fdroiddata/-/issues/2294 [T]
- Amazon update behaviour: https://developer.amazon.com/docs/app-submission/update-published-app [O, from search summary]
- GitHub REST rate limits: https://docs.github.com/en/rest/using-the-rest-api/rate-limits-for-the-rest-api [O]
- GitHub artifact attestations: https://docs.github.com/en/actions/concepts/security/artifact-attestations [O]; general availability: https://github.blog/changelog/2024-06-25-artifact-attestations-is-generally-available/ [O]
- minisign: https://jedisct1.github.io/minisign/ [T]
- SmartScreen reputation: https://learn.microsoft.com/windows/apps/package-and-deploy/smartscreen-reputation [O]
- winget submission and validation: https://learn.microsoft.com/windows/package-manager/package/repository [O]; manifest installer types: https://learn.microsoft.com/en-us/windows/package-manager/package/manifest [O]
- Microsoft Store developer registration: https://blogs.windows.com/windowsdeveloper/2025/09/10/free-developer-registration-for-individual-developers-on-microsoft-store/ [T, from search result]; https://learn.microsoft.com/en-us/windows/apps/publish/faq/get-started-with-the-microsoft-store [O, from search result]
- systemd, desktop notifications and other pages used for the background-monitoring document are listed there.

Repository documents: [VERSIONING.md](../../../release/VERSIONING.md), [RELEASE.md](../../../release/RELEASE.md), [LINUX-PACKAGES.md](../../../release/LINUX-PACKAGES.md), [PRIVACY.md](../../../release/PRIVACY.md), [release/README.md](../../../../release/README.md), [DECISIONS.md](../../../decisions/DECISIONS.md), [V1.3 plan](../../../history/RC1-REHEARSAL.md#plans-once-written-for-releases-after-10-v11-to-v15), [BACKGROUND-MONITORING-RESEARCH.md](BACKGROUND-MONITORING-RESEARCH.md).

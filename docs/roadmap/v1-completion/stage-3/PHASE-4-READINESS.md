# Beta 4: Phase 4 release readiness

**Date:** 2026-12-19 · **Candidate commit:** the integration branch `feat/beta-4-foundations` (local, not pushed) · **Nothing here publishes anything.**

Release readiness against [RELEASE-GATES.md](RELEASE-GATES.md), prepared while Phase 3 runs. Each row says what holds, with its evidence, and what is still owed and by whom. "Developer" marks a decision or an action only the developer can take.

## Publication (gates D1 to D8)

| Gate | State | Evidence or what is owed |
| --- | --- | --- |
| D1 Version, changelog, notes, known issues | **Partly.** `reflux.version=0.9.0-beta.4`; versionCode 90035, since the signed candidate of 2026-12-20 took 90034 (above Beta 3's 90033; `build.gradle.kts`, major × 1,000,000 + minor × 10,000 + patch × 100 + stage, + `reflux.android.versionCodeStep`). CHANGELOG's 0.9.0-beta.4 section is current as of D-83 and the Phase 3 fixes, with a Known issues list | The section's date (2026-12-13) is a placeholder until the release day. BETA-NOTES.md has no Beta 4 section yet (a draft is owed; written from the changelog). The known issues need the release blockers below |
| D2 Signed candidate run, checksums | **Not started** | Needs an approved push of `beta-4` and a tag. The upload key and its `REFLUX_UPLOAD_*` secrets exist: Betas 1 to 3 were built by the release workflow and given to both stores (`release/published/0.9.0-beta.3.json`, builder `github-actions`). Developer |
| D3 Versions above Beta 3 everywhere | **Holds in source.** Android 90035 > 90034 (a candidate, not published) > 90033; Windows `0.9.34` > `0.9.33` (from the same code); Linux `0.9.0~beta.4` sorts above `0.9.0~beta.3` | Checked on the signed candidate (UPD-12, blocked on the push) |
| D4 Licences and notices | **Holds.** One new runtime dependency since Beta 3, AndroidX WorkManager 2.12.0 (Apache-2.0), credited in `legal/credits.txt` and THIRD-PARTY.md; Detekt and Kover are build tools only. No new desktop or website dependency | `checkThirdPartyNotices` (Android and desktop) runs in `check`, and passed in Phase 3's first run |
| D5 Store forms match the build | **Owed (developer, consoles).** The Android manifest gains `POST_NOTIFICATIONS`, `FOREGROUND_SERVICE` and `FOREGROUND_SERVICE_DATA_SYNC` (downloads out of sight), `RUN_USER_INITIATED_JOBS`, `ACCESS_NETWORK_STATE`, `ACCESS_LOCAL_NETWORK`, two job services and a VIEW filter for video | Play: the foreground service declaration (data sync) with its video, Data safety unchanged in substance (PRIVACY.md lines 18, 19, 29 cover monitoring, schedules and the update check). Amazon: the privacy questionnaire against the same table |
| D6 Website ready, deployed only with the release | **Builds; not deployed.** `npm test` 84/84, build, `check-dist` 41 pages 0 problems, `check-links` 0 broken (3 sites refuse automated requests) on 2026-12-19 | WEB-03 Lighthouse, WEB-04/06 recaptures after D-83, WEB-07 claims cross-checked, WEB-13 (register). Deploy: developer |
| D7 The way back is written | **Written today.** RELEASE.md: the library copy and going back on a desktop (format table now 8 → 11), and "Stopping a release that is out" | **Gap:** the signed update feed lists every published record, and there is no way to leave a stopped version out of it |
| D8 Developer approves publication | **Not asked** | Merge, tag, stores and website are separate approvals |

## Upgrade from Beta 3

- Beta 3 writes library format 8; Beta 4 writes 11 through migrations 8, 9 and 10, after one checked copy of format 8 (UPD-09). Formats 9 and 10 were only in unpublished development builds.
- Automated: `Beta3MigrationTest` (9 tests) and `LibraryDowngradeTest`, including the new format-10 upgrade test, pass (Phase 3, 2026-12-19). Phase 3's first run found that the migration tests' fixture had not been taken back past migration 10. That was a fault in the tests, fixed; the product's path was already right.
- Owed: Beta 3 (store) to the candidate on a physical phone or tablet (AC-UPD-05-1) and on the Fire TV (AC-UPD-06-1). The debug build installs beside the store build and is not that path; it needs the signed candidate.

## Signing

- Windows stays **unsigned by decision** (DECISIONS.md, 2026-11-08): SmartScreen warns once; Smart App Control blocks it. D-41 (sign, Microsoft Store, or unsigned) is open and decides AC-WIN-02. No certificate exists and none is assumed.
- Android: Play App Signing is on; the upload key is the developer's, in GitHub's secrets and one offline copy (RELEASE.md, "Signing"), and signed Betas 1 to 3. Nothing about it changes for Beta 4.
- The desktop update feed is signed with Ed25519 at release time (`release_feed.py sign`); the key is the developer's and is in no file here.

## Release blockers carried from Phase 2 and Phase 3

1. **Open with Reflux** registers for video on Windows, Linux and Android, and cannot yet play a file outside the library (it says so, and leads to Sources). Build the playing or remove the registrations. The choice is the developer's.
2. **The installer hand-over (UPD-03)** is not built: on Windows the update notice links to the website.
3. **D-41** signing, above.
4. **The update feed cannot leave out a stopped version** (D7).
5. Physical-device acceptance (gates C1, C2) and the Ubuntu QA VM (C4) are Phase 3 work still to be run on the candidate.

## Store assets

`store-assets/` holds `release-0.9.0-beta.3` and `release-1.0.0-rc.1`; there is no `release-0.9.0-beta.4` yet. D-83 changed the navigation (pins with marks, the phone's fifth place, no selector), so Beta 3's phone and tablet screenshots no longer show the product. New captures, with LaunchFrame, are owed before the listings change.

## Linux passphrase vault: review notes (LINUX-01, D-34)

The vault (`desktop/engine/.../PassphraseVault.kt`) is **not wired into the app**: nothing constructs it outside its tests, so Beta 4 behaves as Beta 3 on a Linux desktop without Secret Service (it asks for the sign-in again after a restart; a keyring unlocked after start now connects). Enabling it is D-34's security review, which is the developer's. Read for that review, 2026-12-19:

- **Sealing.** AES-256-GCM over the whole entry map, a fresh 96-bit random nonce on every write, the header (magic, version, iteration count, salt, nonce) bound as associated data, so a changed header fails like a wrong passphrase.
- **Key derivation.** PBKDF2-HMAC-SHA256, at least 600,000 iterations (OWASP 2023), calibrated upwards on the machine, 16-byte random salt, a new salt on a passphrase change. D-34 names Argon2id, which the JDK lacks; the deviation is the review's to accept or not (an Argon2 library is a new dependency, D-26/D-31).
- **Hostile files.** The iteration count is bounded both ways (a file can neither weaken the derivation nor make Reflux compute for minutes); the file size (1 MiB) and the entry count (10,000) are bounded; a damaged file is a stated error that keeps its cause.
- **Storage.** Written to a sibling `.new` created `rw-------` where the file system is POSIX, then moved over the old file atomically; a crash leaves the old vault whole.
- **Memory.** The derived key is held while the vault is open, as any unlocked store's is; a failed open zeroes it. Passphrases are `CharArray`, 10 to 256 characters.
- **Open questions for the review:** where the vault file lives and who may read its folder; how long it stays unlocked; how many wrong passphrases are allowed before a wait; what forgetting the passphrase costs (the sign-ins are entered again, nothing else is lost); Argon2id or PBKDF2.


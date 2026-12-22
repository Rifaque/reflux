# Updates: the signed release information

How Reflux learns that a newer version exists, how it knows the answer is the project's, and what it does about it. The product records are UPD-01 to UPD-11 and SEC-03 in `docs/roadmap/v1-completion/stage-1/FEATURE-INVENTORY.md`; the choices are D-37 and, provisionally, D-85. The versioning rules are [VERSIONING.md](VERSIONING.md), the release procedure [RELEASE.md](RELEASE.md), and what the check sends [PRIVACY.md](PRIVACY.md).

## Status

| Part | State |
| --- | --- |
| Format, canonical form, signature check, version order, channels, decision | Implemented and tested with keys made inside the tests (`core`, `dev.reflux.core.update`) |
| Check, notice, Settings, About, "What's new" | Implemented (`ui`, `UpdateController`); desktop only checks, stores never do |
| `tools/release/release_feed.py` (build, sign, check) | Implemented and tested with a key made in a temporary folder |
| The release key | **Not made.** Its custody is the developer's decision (D-37). The built-in keys are placeholders, and a build that packages a release fails while they are |
| The file on the website | Designed below, **not published** |
| Windows signing | Not decided (D-41, WIN-02); nothing here depends on it |
| Hand-over to the Windows installer | Not built: link first (D-37); see "What remains" |

## The file

`releases.json` and `releases.json.sig`, both at `https://reflux.rsxdevelops.dev/releases/` (`ReleaseKeys.FEED_BASE_URL`), static output of the website build, no new server. `release_feed.py build` makes it from `release/published/*.json` (the records written after each publication), `release/advisories/<version>.json` and `CHANGELOG.md`.

```json
{"generatedAt":"2026-12-19T00:00:00Z","releases":[{"channel":"stable","files":[{"arch":"x64","kind":"setup","name":"reflux-1.0.0-windows-x64-setup.exe","platform":"windows","sha256":"…","size":123,"url":"https://github.com/…/releases/download/v1.0.0/…"}],"libraryFormat":7,"notes":"• …","notesUrl":"https://reflux.rsxdevelops.dev/releases/1.0.0","publishedAt":"2026-12-19T00:00:00Z","securitySummary":"…","urgency":"security","version":"1.0.0"}],"schema":1,"validUntil":"2027-04-18T00:00:00Z"}
```

- Only desktop files with a record (`setup`, `zip`, `deb`, `rpm`, `pacman`, `tar.gz`); no Android file (the stores carry those) and no alpha. At most the last ten versions.
- `urgency` is `normal` or `security`; a security fix carries `securitySummary`, one paragraph. This is the advisory (UPD-11): it lives in `release/advisories/<version>.json` (`{"version", "urgency", "summary", "libraryFormat", "publishedAt"}`), apart from the records, which are never edited.
- A version stopped after it was published is withdrawn by its advisory, `"withdrawn": {"at": "<UTC time>", "reason": "<why>"}`: `build` leaves it out of the feed and `check` refuses a feed that still offers it. Its record stays as it is. A desktop drops the offer at its next check that reaches the site: it keeps the last feed it believed only to decide again offline, and takes any newer one in its place. The version before it is offered again until a fix with a higher number is published (RELEASE.md, "Stopping a release that is out").
- `libraryFormat` is optional. `build` refuses a patch whose format differs from the release before it (UPD-08, AC-UPD-08-1); where either side does not say, nothing can be checked.
- `validUntil` (120 days after `generatedAt` by default) makes a withheld file stop being believed; `generatedAt` may never go backwards on a device.

### What is signed, and the canonical form

The signature covers **the file's own bytes**, which are the canonical form: UTF-8, keys sorted, no insignificant space, whole numbers only, strings escaped by the shortest rule (`CanonicalJson.kt`; `release_feed.canonical`; both are tested against the same sample). The application refuses a signed file that is not in that form, so there is no second reading of a file (repeated keys, spacing tricks) that a signature could cover without the application seeing the same thing.

`releases.json.sig` is one line, `ed25519 <key id> <base64 of the 64-byte signature>`. The key id is the first 8 hex digits of the SHA-256 of the raw public key; it only says which key to try first, and every built-in key is tried.

## What the application does, in order

1. Signature over the bytes, against the built-in keys (`FeedVerifier`). Nothing is read before this.
2. The bytes are canonical; the schema is the one it reads; the shape is exact (unknown fields, a URL that is not `https`, a file name with a path, a digest that is not 64 hex digits: all refused).
3. Not older than the last accepted file; not past `validUntil`; every release's channel is the one its version has; no version twice.
4. Only then the decision: the newest version above the running one that the chosen channel carries. A lower or equal version is never offered (`UpdateDecision`).

Each refusal gives no notice and no download, and says why in Settings in plain words. Tests: `FeedVerifierTest` (one per refusal), `UpdateCheckerTest`, `UpdateControllerTest`.

## Channels, kinds, urgency

- Channels (UPD-07): stable (releases), release candidates (adds `rc`), beta (adds `beta`). A pre-release build starts on its own channel, a release build on stable. `0.9.0-beta.3 < 0.9.0-beta.4 < 1.0.0-rc.1 < 1.0.0 < 1.0.1 < 1.1.0-beta.1`; build metadata never takes part.
- Kinds (UPD-08), from the running version to the offered one: patch (short notes, "your library is not changed"), minor (notes in full, "a copy of your library is kept"), major (a warning and a link to what changes), pre-release (marked).
- A security fix (UPD-11) shows a notice that says "Security update" in words, stays in Settings until dealt with, and after "Later" or "Skip" returns to the quiet line after seven days. An ordinary version put away with "Later" returns after a day, one skipped never. Nothing is forced and nothing is switched remotely.

## What is sent

Off until the viewer turns it on in Settings (Updates); nothing is sent before that, including by "Check now" (which is only offered once it is on). Then at most one check a day while Reflux runs and on "Check now": two plain `GET`s, `releases.json` and `releases.json.sig`, with the fixed user agent `Reflux-update-check` and no version, platform, language, device, profile or identifier. The whole file is fetched and the decision is made on the device. The recipient is the website's host, which sees an IP address and the user agent (see [PRIVACY.md](PRIVACY.md), "Over the network"). The believed file is kept on the device to decide again offline; it is believed afresh each time it is read.

## Per platform

| Install | Who updates | What Reflux shows |
| --- | --- | --- |
| Google Play, Amazon Appstore (UPD-05, UPD-06) | The store | "Updated through Google Play." / "the Amazon Appstore." in About and Settings. No request, no APK downloaded, Play's in-app update library not used |
| Windows Setup | The person | The notice, Download opens the installer's address in the browser (link first, D-37). The hash is in the signed file for the hand-over that is not built yet |
| Windows zip | The person | The notice with the archive's link |
| Linux `.deb`, `.rpm`, Arch package | The package manager | The file and the command (`sudo apt install ./…`, `sudo dnf install ./…`, `sudo pacman -U ./…`), to read and copy. Reflux never runs a package manager or asks for elevation |
| Linux archive | The person | The notice with the archive's link and the steps |
| A development build | Nobody | Nothing is asked or shown |

The kind of install is read from the files around the launcher (`DesktopUpdates`): Setup leaves `unins000.exe`; a package leaves `lib/installed-by-package`, and `/etc/os-release` names the family.

## The key

**No real key is in the repository, in CI, or on any machine of the project's yet.** `ReleaseKeys.CURRENT` and `NEXT` hold a placeholder; with it nothing is believed, so a build made now fails safe ("not signed by a key Reflux trusts"). `./gradlew :core:verifyReleaseKeys` fails while either holds the placeholder, and `packageDesktopArchive` (so every release build) depends on it; `-Preflux.allowPlaceholderUpdateKey=true` lets a rehearsal that goes to no one pass (`release.py build --allow-placeholder-update-key`; the dry-run job uses it). The Android application reads no feed and holds neither key, so an Android-only candidate ([RELEASE.md](RELEASE.md#an-android-only-candidate)) runs without this check; a desktop build never does.

Proposed procedure (D-37's recommendation: a key kept offline, a second one built in), to be confirmed by the developer before the first use:

1. **Making.** On a computer that is not a build machine, with OpenSSL 3: `openssl genpkey -algorithm ED25519 -out update-key-1.pem`, then the same for a second key. Print each public key with `python -I tools/release/release_feed.py public --key update-key-1.pem` and put both, base64, in `ReleaseKeys.CURRENT` and `ReleaseKeys.NEXT`.
2. **Keeping.** The private keys are never in the repository, in CI configuration or secrets, on a build machine, or in a cloud drive. Two offline copies of each, on separate media in separate places; the second key apart from the first.
3. **Using.** At release time, on that offline computer: copy `releases.json` (from `release_feed.py build`) there, run `release_feed.py sign releases.json --key update-key-1.pem`, copy `releases.json` and `releases.json.sig` back, and check `release_feed.py check releases.json --signature releases.json.sig --public <base64>`. The website build runs `check` on the committed pair.
4. **Changing.** While the first key still works, ship a build whose `CURRENT` is the second key and whose `NEXT` is a new third one, and sign the feed with the second from then on. Rehearsed by `FeedVerifierTest.aChangeOfKeyWorksWithBothKeysBuiltIn`; rehearse it again with a test release before relying on it.
5. **Losing.** One key lost or exposed: sign with the other, and ship a build that replaces both. Both lost, or both exposed: no feed is believed by existing builds; people are told through the website and the stores, and a new build with new keys goes out the same way. Updates degrade to "Reflux says nothing", never to "Reflux runs something it should not".

## What remains

- The release key: its making, custody and the first signed file (the developer's, D-37), and the real values in `ReleaseKeys.kt`.
- Publishing the file: the signed pair is put in `release/feed/` (`releases.json`, `releases.json.sig`) at release time; the website build (`scripts/release-data.mjs`) runs `release_feed.py check` against the records and the advisories and stops on any problem, then serves the pair as `/releases/` (AC-UPD-01-2, `release-data.test.mjs`). Without a feed there, none is served.
- Windows hand-over (UPD-03): download to the data folder, compare size and SHA-256 with the signed file, delete on one changed byte, close, run Setup visibly, restart. Not built, because it runs a downloaded program and needs the library backup path, Setup's exit codes and a Windows VM to be proven; the signed file already carries the size and digest it needs.
- Windows signing (WIN-02, D-41).
- Android's "What's new" text (the desktop build reads its changelog section in; an Android build step is not done) and device runs on every platform.

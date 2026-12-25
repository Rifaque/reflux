# Updates: the signed release information

How Reflux learns that a newer version exists, how it knows the answer is the project's, and what it does about it. The product records are UPD-01 to UPD-11 and SEC-03 in `docs/roadmap/v1-completion/stage-1/FEATURE-INVENTORY.md`; the choices are D-37 and, provisionally, D-85; who makes and holds the keys is D-87. The versioning rules are [VERSIONING.md](VERSIONING.md), the release procedure [RELEASE.md](RELEASE.md), and what the check sends [PRIVACY.md](PRIVACY.md).

## Status

| Part | State |
| --- | --- |
| Format, canonical form, signature check, version order, channels, decision | Implemented and tested with keys made inside the tests (`core`, `dev.reflux.core.update`) |
| Check, notice, Settings, About, "What's new" | Implemented (`ui`, `UpdateController`); desktop only checks, stores never do |
| `tools/release/release_feed.py` (build, sign, check), `check_update_keys.py` | Implemented and tested with keys made in temporary folders |
| The parts together: feed built from records, signed, served, checked by the application, offered, refused, withdrawn | Tested as one flow with keys made in a temporary folder and a local web server (`UpdateFlowTest`). This says nothing about the real keys |
| The update keys | Made by the developer on 2026-12-22, who holds the private halves (D-87). The two public keys are in `ReleaseKeys.kt` and pass `:core:verifyReleaseKeys`. **No feed has been signed with them yet** |
| The file on the website | Designed below, **not published** |
| Windows signing | Not decided (D-41, WIN-02); nothing here depends on it |
| Hand-over to the Windows installer | Not built: link first (D-37); see "What remains" |

## How it is built (checked 2026-12-22)

| Question | Answer | Where |
| --- | --- | --- |
| What the keys are for | Only to decide whether the desktop application believes `releases.json`. They sign no program, package or Android build (Windows signing is D-41; Android's upload key is separate) | `FeedVerifier.kt`, `UpdateChecker.kt` |
| Mechanism | Ed25519, a detached signature over the file's bytes, verified with the JDK | `Ed25519Verifier.kt`; `release_feed.py`, `sign` |
| Platforms | Windows and Linux, every install kind. Android builds read no feed and are given no key | `DesktopUpdates.kt`; `AndroidPlatform.kt` (`UpdateSupport`) |
| One identity or several | One feed and one pair of keys, `CURRENT` and `NEXT`, for all desktop platforms; either one is believed | `ReleaseKeys.kt`; `TrustedKeys` in `FeedVerifier.kt` |
| Do they exist | Yes, since 2026-12-22. Only their public halves are in the repository | `ReleaseKeys.kt`, `CURRENT`, `NEXT` |
| Is the public key embedded | Yes, compiled in from `ReleaseKeys`; it is never downloaded or configured at run time | `ReleaseKeys.trusted` |
| Is the private key needed to build or run | Neither. Only to sign a finished `releases.json`, on an offline computer | `release_feed.py sign --key` |
| Rotation | Yes, to the second built-in key; limits below ("Changing and losing keys") | `FeedVerifierTest.aChangeOfKeyWorksWithBothKeysBuiltIn` |
| Effect of the first key on existing installations | None. The newest published version, `v0.9.0-beta.3`, has no update check and holds no key | that tag's source tree |
| Does the application build and run without it | Yes. It says it cannot check, offers no switch and asks nothing | `DesktopUpdates.support`, `UpdateStatus.NoKey` |

## Kinds of build

| Build | Keys | Updates |
| --- | --- | --- |
| Run from sources or a test | The built-in pair, not used | A development build: nothing shown, nothing asked |
| A package with the placeholders in place of the keys, `-Preflux.allowPlaceholderUpdateKey=true` | Placeholders | Settings and About say the build cannot check; no switch, no request, even where an earlier build had checks on |
| Release or candidate | Two real, different public keys, or packaging fails | Off until the viewer turns checks on |

`:core:verifyReleaseKeys` (`ReleaseKeysCheck.kt`) is the gate, and `packageDesktopArchive` depends on it, as do the installer and `.deb` tasks through it. It refuses placeholders, one key beside one placeholder, the same key twice, text that is not base64 of 32 bytes, a private key or PEM text, a point that is no usable Ed25519 key, and the RFC 8032 test vectors. The rehearsal property lets only the two placeholders through. No check can tell a 32-byte private seed from a public key in every case, so take the lines from `check_update_keys.py`, fed from the public key files.

## The file

`releases.json` and `releases.json.sig`, both at `https://reflux.rsxdevelops.dev/releases/` (`ReleaseKeys.FEED_BASE_URL`), static output of the website build, no new server. `release_feed.py build` makes it from `release/published/*.json` (the records written after each publication), `release/advisories/<version>.json` and `CHANGELOG.md`.

```json
{"generatedAt":"2026-12-19T00:00:00Z","releases":[{"channel":"stable","files":[{"arch":"x64","kind":"setup","name":"reflux-1.0.0-windows-x64-setup.exe","platform":"windows","sha256":"…","size":123,"url":"https://github.com/…/releases/download/v1.0.0/…"}],"libraryFormat":7,"notes":"• …","notesUrl":"https://reflux.rsxdevelops.dev/releases/1.0.0","publishedAt":"2026-12-19T00:00:00Z","securitySummary":"…","urgency":"security","version":"1.0.0"}],"schema":1,"validUntil":"2027-04-18T00:00:00Z"}
```

- Only desktop files with a record (`setup`, `zip`, `deb`, `rpm`, `pacman`, `tar.gz`, `appimage`, `flatpak`; a kind the reader does not know is read and never chosen); no Android file (the stores carry those) and no alpha. At most the last ten versions.
- `urgency` is `normal` or `security`; a security fix carries `securitySummary`, one paragraph. This is the advisory (UPD-11): it lives in `release/advisories/<version>.json` (`{"version", "urgency", "summary", "libraryFormat", "publishedAt"}`), apart from the records, which are never edited.
- A version stopped after it was published is withdrawn by its advisory, `"withdrawn": {"at": "<UTC time>", "reason": "<why>"}`: `build` leaves it out of the feed and `check` refuses a feed that still offers it. Its record stays as it is. A desktop drops the offer at its next check that reaches the site: it keeps the last feed it believed only to decide again offline, and takes any newer one in its place. The version before it is offered again until a fix with a higher number is published (RELEASE.md, "Stopping a release that is out").
- `libraryFormat` is optional. `build` refuses a patch whose format differs from the release before it (UPD-08, AC-UPD-08-1); where either side does not say, nothing can be checked.
- `validUntil` (120 days after `generatedAt` by default) makes a withheld file stop being believed; `generatedAt` may never go backwards on a device.

### What is signed, and the canonical form

The signature covers **the file's own bytes**, which are the canonical form: UTF-8, keys sorted, no insignificant space, whole numbers only, strings escaped by the shortest rule (`CanonicalJson.kt`; `release_feed.canonical`; both are tested against the same sample). The application refuses a signed file that is not in that form, so there is no second reading of a file (repeated keys, spacing tricks) that a signature could cover without the application seeing the same thing.

`releases.json.sig` is one line, `ed25519 <key id> <base64 of the 64-byte signature>`. The key id is the first 8 hex digits of the SHA-256 of the raw public key; it only says which key to try first, and every built-in key is tried.

## What the application does, in order

1. Signature over the bytes, against the built-in keys (`FeedVerifier`). Nothing is read before this. A kept copy is verified again each time, and refused if older than the newest file seen.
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
| AppImage (`APPIMAGE`, running from `APPDIR`) | The person | The new file's link: make it executable and run it in place of the old one |
| Flatpak (`FLATPAK_ID` or `/.flatpak-info`) | Flatpak, or the person | Both cases, since the sandbox does not say which: from a repository, `flatpak update dev.rsxdevelops.reflux`; from a bundle file, download the new bundle and `flatpak install --reinstall` it |
| A development build | Nobody | Nothing is asked or shown |

**Planned for Beta 5:** Reflux Setup for Linux gets a kind of its own, and the `.deb`, RPM, Arch package, Flatpak and portable AppImage are retired ([LINUX-SETUP.md](LINUX-SETUP.md#moving-people-over)). A Reflux installed in a retired way is told that the release has no file for it, with a link to the release's page. Reflux still runs no package manager; Setup may, for a missing library, after the system's own prompt.

The kind of install is read from the files around the launcher (`DesktopUpdates`): Setup leaves `unins000.exe`; a package leaves `lib/installed-by-package`, and `/etc/os-release` names the family.

## What the developer does

PowerShell, with the OpenSSL that Git for Windows brings and Python 3. Steps 1 to 3 and 6 run on a computer that is offline and builds nothing, with a copy of the repository; `$repo` is its folder. No private key, passphrase or copy of either goes into the repository, CI, an environment variable, a chat, a log or a cloud drive.

1. Make two keys, each with its own passphrase (kept in a password manager or on paper):
   ```powershell
   $env:PATH = "C:\Program Files\Git\mingw64\bin;$env:PATH"
   openssl genpkey -algorithm ED25519 -aes-256-cbc -out reflux-update-1.pem
   openssl genpkey -algorithm ED25519 -aes-256-cbc -out reflux-update-2.pem
   openssl pkey -in reflux-update-1.pem -pubout -out reflux-update-1.pub.pem
   openssl pkey -in reflux-update-2.pem -pubout -out reflux-update-2.pub.pem
   ```
2. Check the public halves and print the two lines: `python -I $repo\tools\release\check_update_keys.py reflux-update-1.pub.pem reflux-update-2.pub.pem`
3. Keep two offline copies of each private key, on separate media in separate places, the second key apart from the first. Then remove the working copies.
4. On the development computer, replace the `CURRENT` and `NEXT` lines in `core/src/commonMain/kotlin/dev/reflux/core/update/ReleaseKeys.kt` with the two printed lines (public, safe to carry and commit).
5. `.\gradlew :core:verifyReleaseKeys` must pass. Commit, and build the release from that commit.
6. Sign the feed. After publication and its record: `python -I tools\release\release_feed.py build --out build\feed`; carry `build\feed\releases.json` to the offline computer; there, in PowerShell (not the Git Bash window, where the passphrase prompt may not work):
   ```powershell
   $env:PATH = "C:\Program Files\Git\mingw64\bin;$env:PATH"
   python -I $repo\tools\release\release_feed.py sign releases.json --key E:\reflux-update-1.pem
   ```
7. Carry `releases.json.sig` back beside the file and verify it against the built-in keys: `python -I tools\release\release_feed.py check build\feed\releases.json --signature build\feed\releases.json.sig`. Publish the pair only on `ok`.
8. Sign again before `validUntil` (120 days), release or not: an expired file is not believed.

**CI needs no secret.** A build needs only the public keys, which are in the source. The feed is signed after the files are published and recorded, by hand, and the website only serves the signed pair. A signing key in CI would let anyone who controls the workflow or the repository's secrets sign a feed, which is what the signature is there to prevent.

## Changing and losing keys

- **Changing.** Ship a build whose `CURRENT` is the second key and whose `NEXT` is a new third one, and sign with the second from then on. A file carries one signature, so builds older than that change stop believing anything once the third key signs: they show no notice, and their owners learn of new versions from the website.
- **One key lost.** Sign with the other, and ship a build that replaces the lost one.
- **One key exposed.** The same, but there is no revocation: installations already out trust the exposed key until they are updated. Whoever holds it and can also serve the website's file could point them at another download.
- **Both lost.** No feed is believed by existing builds. People are told through the website and the stores; a new build carries new keys.

## What remains

- The first signed file (steps 6 and 7), once the release is published and recorded. Until then a check finds no file and says so.
- Publishing the file: the signed pair is put in `release/feed/` (`releases.json`, `releases.json.sig`) at release time; the website build (`scripts/release-data.mjs`) runs `release_feed.py check` against the records and the advisories and stops on any problem, then serves the pair as `/releases/` (AC-UPD-01-2, `release-data.test.mjs`). Without a feed there, none is served.
- Windows hand-over (UPD-03): download to the data folder, compare size and SHA-256 with the signed file, delete on one changed byte, close, run Setup visibly, restart. Not built, because it runs a downloaded program and needs the library backup path, Setup's exit codes and a Windows VM to be proven; the signed file already carries the size and digest it needs.
- Windows signing (WIN-02, D-41, D-87).
- AppImage and Flatpak: the update text has been tested in code, not in a real AppImage or Flatpak.
- Android's "What's new" text (the desktop build reads its changelog section in; an Android build step is not done) and device runs on every platform.

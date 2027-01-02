# Updates: the signed release information

How Reflux learns that a newer version exists, how it knows the answer is the project's, and what it does about it. The product records are UPD-01 to UPD-11 and SEC-03 in `docs/roadmap/v1-completion/stage-1/FEATURE-INVENTORY.md`; the choices are D-37 and, since Beta 6, [the decision of 2027-01-02](../decisions/DECISIONS.md#desktop-updates-from-inside-reflux); who makes and holds the keys is D-87. The versioning rules are [VERSIONING.md](VERSIONING.md), the release procedure [RELEASE.md](RELEASE.md), and what the check sends [PRIVACY.md](PRIVACY.md).

## Status

| Part | State |
| --- | --- |
| Format, canonical form, signature check, version order, channels, decision | Implemented and tested with keys made inside the tests (`core`, `dev.reflux.core.update`) |
| Check, notice, Settings, About, "What's new" | Implemented (`ui`, `UpdateController`); desktop only checks, stores never do |
| Download, check, hand-over and return (Beta 6) | Implemented for Windows Setup, the Windows zip, Reflux Setup for Linux and the Linux archive; each tried in a VM ([results](#what-was-tried)) |
| `tools/release/release_feed.py` (build, sign, check), `check_update_keys.py` | Implemented and tested with keys made in temporary folders |
| The parts together: feed built from records, signed, served, checked by the application, offered, refused, withdrawn | Tested as one flow with keys made in a temporary folder and a local web server (`UpdateFlowTest`). This says nothing about the real keys |
| The update keys | Made by the developer on 2027-01-02, who holds the private halves (D-87), each with two offline copies that were opened. Their public halves are in `ReleaseKeys.kt` from Beta 6's second build on ([below](#the-two-keys)). **No feed has been signed with them yet** |
| The file on the website | Designed below, **not published** |
| Windows signing | Not decided (D-41, WIN-02); nothing here depends on it |

## How it is built (checked 2026-12-22)

| Question | Answer | Where |
| --- | --- | --- |
| What the keys are for | Only to decide whether the desktop application believes `releases.json`. They sign no program, package or Android build (Windows signing is D-41; Android's upload key is separate) | `FeedVerifier.kt`, `UpdateChecker.kt` |
| Mechanism | Ed25519, a detached signature over the file's bytes, verified with the JDK | `Ed25519Verifier.kt`; `release_feed.py`, `sign` |
| Platforms | Windows and Linux, every install kind. Android builds read no feed and are given no key | `DesktopUpdates.kt`; `AndroidPlatform.kt` (`UpdateSupport`) |
| One identity or several | One feed and one pair of keys, `CURRENT` and `NEXT`, for all desktop platforms; either one is believed | `ReleaseKeys.kt`; `TrustedKeys` in `FeedVerifier.kt` |
| Do they exist | Yes, since 2027-01-02. Only their public halves are in the repository | `ReleaseKeys.kt`, `CURRENT`, `NEXT` |
| Is the public key embedded | Yes, compiled in from `ReleaseKeys`; it is never downloaded or configured at run time | `ReleaseKeys.trusted` |
| Is the private key needed to build or run | Neither. Only to sign a finished `releases.json`, on an offline computer | `release_feed.py sign --key` |
| Rotation | Yes, to the second built-in key; limits below ("Changing and losing keys") | `FeedVerifierTest.aChangeOfKeyWorksWithBothKeysBuiltIn` |
| Effect of the first key on existing installations | None. The newest published version, `v0.9.0-beta.3`, has no update check and holds no key | that tag's source tree |
| Does the application build and run without it | Yes. It says it cannot check, offers no switch and asks nothing | `DesktopUpdates.support`, `UpdateStatus.NoKey` |

### The two keys

| File | Use | Key id | SHA-256 of the raw public key |
| --- | --- | --- | --- |
| `reflux-update-1` (`CURRENT`) | Signs every feed | `db50dd54` | `db50dd54164881bb9aa9572e80815e4ba86b42e4e170413cf148999f55fd9d17` |
| `reflux-update-2` (`NEXT`) | The spare: signs only once the first is lost or retired | `d9d2c016` | `d9d2c01655f4c8c57d16e86f9e53a2b3eb4f6a03a02ecad4507e8cc84657bede` |

They took the names of the pair of 2026-12-22 (ids `d92399d7` and `a4dd47fa`), whose passphrases are lost. That pair never signed a feed, and only the first build of `0.9.0-beta.6`, `0.9.0-beta.5` and `0.9.0-beta.4` hold it: none of them can believe a feed. Their owners install the second build by hand once.

## Kinds of build

| Build | Keys | Updates |
| --- | --- | --- |
| Run from sources or a test | The built-in pair, not used | A development build: nothing shown, nothing asked |
| A package with the placeholders in place of the keys, `-Preflux.allowPlaceholderUpdateKey=true` | Placeholders | Settings and About say the build cannot check; no switch, no request, even where an earlier build had checks on |
| Release or candidate | Two real, different public keys, or packaging fails | Checks are on, and can be turned off |
| A trial of updates, `-Preflux.updateTrial=<address>,<public key>` | Those two, and the built-in keys not | Asks that address. Every start says so in the log. Gradle refuses the property on GitHub, so no published build can have it |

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
- A security fix (UPD-11) shows a notice that says "Security update" in words, stays in Settings until dealt with, and stands in Settings until it is installed. Nothing is forced and nothing is switched remotely.
- **The notice** is said once for each version, as Reflux's other notices are, and again after a week while the version is not installed. It is not shown over a film, while a PIN is asked for, or to someone who does not look after this device (a guest). "See update" opens Settings, About, where the version stays offered. There is no "Skip": nothing more is asked of a person who does nothing.

## What is sent

When Reflux starts, once a day while it runs, and on "Check for updates": two plain `GET`s, `releases.json` and `releases.json.sig`, with the fixed user agent `Reflux-update-check` and no version, platform, language, device, profile or identifier. The whole file is fetched and the decision is made on the device. The recipient is the website's host, which sees an IP address and the user agent (see [PRIVACY.md](PRIVACY.md), "Over the network"). "Look for updates automatically" in Settings, About, turns the first two off; then only the button asks. A start does not wait for the answer. An update's own file is fetched only when the person chooses Download, from the address in the signed file, with the user agent `Reflux-update`. The believed file is kept on the device to decide again offline; it is believed afresh each time it is read.

## Per platform

| Install | Who updates | What Reflux shows |
| --- | --- | --- |
| Google Play, Amazon Appstore (UPD-05, UPD-06) | The store | "Updated through Google Play." / "the Amazon Appstore." in About and Settings. No request, no APK downloaded, Play's in-app update library not used |
| Windows Setup, also from the PowerShell command | Reflux, when asked | Download, then "Update now": Reflux closes, Setup runs in sight and opens the new one |
| Windows zip | Reflux, when asked | The same; Reflux replaces its own files in the folder it is in |
| Reflux Setup for Linux, also from the terminal command | Reflux, when asked | The same, by the downloaded Setup, without a window of its own |
| Linux `.deb`, `.rpm`, Arch package | The package manager | The file and the command (`sudo apt install ./…`, `sudo dnf install ./…`, `sudo pacman -U ./…`), to read and copy. Reflux never runs a package manager or asks for elevation |
| Linux archive | Reflux, when asked | As the Windows zip |
| The portable AppImage of Beta 4 (`APPIMAGE`, running from `APPDIR`) | The person | It is retired: the release's page, and that Reflux Setup takes its place |
| Flatpak (`FLATPAK_ID` or `/.flatpak-info`) | Flatpak, or the person | Both cases, since the sandbox does not say which: from a repository, `flatpak update dev.rsxdevelops.reflux`; from a bundle file, download the new bundle and `flatpak install --reinstall` it |
| A development build | Nobody | Nothing is asked or shown |

**Since Beta 5** Reflux Setup for Linux has a kind of its own, and the `.deb`, RPM, Arch package, Flatpak and portable AppImage are retired ([LINUX-SETUP.md](LINUX-SETUP.md#moving-people-over)). A Reflux installed in a retired way is told that the release has no file for it, with a link to the release's page. Reflux still runs no package manager; Setup may, for a missing library, after the system's own prompt.

The kind of install is read from the files around the launcher (`DesktopUpdates`): Setup leaves `unins000.exe`; a package leaves `lib/installed-by-package`, and `/etc/os-release` names the family.

## How an update is put in place

Nothing below happens without two presses, "Download" and "Update now".

1. **Whether it can be done is asked first.** A Reflux that cannot write to its own folder, or runs from a folder that is no Reflux of its own, says so before anything is downloaded.
2. **The download** (`UpdateDownloads.kt`) goes to `updates/` in the data folder, over HTTPS only, redirects included. It is a `.part` until it is whole. A connection that breaks is gone on with from where it was, three times by itself and then by "Try again"; "Pause" and a restart of Reflux keep what is here. It needs room for the file and 50 MB more.
3. **The check.** Size and SHA-256 must be those of the signed file. A file with one wrong byte is deleted and never run. It is checked again right before it is used.
4. **The hand-over** (`DesktopInstaller.kt`). Reflux writes down which version it hands over, starts the next step, and closes as it does from its window, so that playback, downloads and the library end in order.
   - **Windows Setup** gets `/AFTERCLOSE=1`. It waits for Reflux to close, sets the old files aside as always, and opens Reflux at its end: the new one, or the old one put back.
   - **Setup for Linux** runs as `--update --after-close --report=<file>` from the downloaded AppImage, unpacked into the data folder, so FUSE is not needed. It tries the new Reflux before it takes the old one's place.
   - **An archive** (`PortableUpdate.kt`) is unpacked into `.update/next` in Reflux's own folder and a copy of Reflux there takes over (`--finish-update`). It moves the old files to `.update/old`, the new ones in, and opens Reflux. A step that fails takes back every step before it. Files that are not Reflux's stay. The folder keeps its name, so one called after its version goes on being called that.
5. **The return.** The Reflux that starts compares its version with the one written down. It was updated, or it says "was not installed" and why, in the notice and in Settings. What was downloaded is then deleted.

The library is not part of any of this. Where a new version changes its format, the backup of UPD-09 is made by that version's first start, as after any update.

**Windows' own warnings.** The files are not signed (D-41), and Reflux does nothing to quiet Windows. A file Reflux downloads carries no mark of the web, as with any program's own updater, so SmartScreen did not ask in the VM. That says nothing about other computers or other virus scanners.

## What was tried

In the Windows and the Ubuntu VM on 2027-01-02, from a trial 0.9.0-beta.5 to a trial 0.9.0-beta.6 ([runs](../verification/VERIFICATION.md#updates-from-inside-reflux-in-two-vms-2027-01-02)). **None of it was on a physical computer, and none of it used the real keys or the real website.**

| Install | Update | Failures |
| --- | --- | --- |
| Windows Setup | Passed | Connection cut twice, a changed file, a file another program holds, Setup cancelled: passed |
| Windows, by the PowerShell command | Passed | As Setup, not repeated |
| Windows zip | Passed | A held file, a folder that cannot be written: passed |
| Linux Setup | Passed | Connection cut twice: passed |
| Linux, by the terminal command | Passed | A folder that cannot be written, then tried again: passed |
| Linux archive | Passed | A folder that cannot be written: passed. Taking back a failed step: in tests only |
| `.deb`, RPM, Arch package, Flatpak, portable AppImage | Not done by Reflux, by design | What they are told is tested in code only |

## Trying an update

Two packages with different versions and one throwaway key show the whole way without the website or the real keys.

1. Make a key (`openssl genpkey -algorithm ED25519`) and take the base64 of its raw public half.
2. Build both versions with `-Preflux.updateTrial=http://<address>,<public key>` and a different `-Preflux.version=`. Only here is plain HTTP believed, and only for that address.
3. Put the newer files and a `releases.json` signed with that key in a folder, and serve it. The server must answer `Range`.
4. Install the older one in a VM, never on a computer with a Reflux in use: both are the same program to Windows.

## What the developer does

PowerShell, with the OpenSSL that Git for Windows brings and Python 3. Steps 1 to 3 and 6 run on a computer that is offline and builds nothing, with a copy of the repository; `$repo` is its folder. No private key, passphrase or copy of either goes into the repository, CI, an environment variable, a chat, a log or a cloud drive.

1. Make two keys, each with its own passphrase. **Save each passphrase in the password manager before the key is made**, and keep it as long as the key is in use: without it the key can never sign again.
   ```powershell
   $env:PATH = "C:\Program Files\Git\mingw64\bin;$env:PATH"
   python -I $repo\tools\release\release_feed.py make reflux-update-1.pem
   python -I $repo\tools\release\release_feed.py make reflux-update-2.pem
   ```
   It asks twice and shows nothing; the second time the passphrase is copied afresh from the password manager. A key is kept only if it opens, signs and verifies. `NAME.pub.pem` and `NAME.proof` are public.
2. Check the public halves and print the two lines: `python -I $repo\tools\release\check_update_keys.py reflux-update-1.pub.pem reflux-update-2.pub.pem`
3. Keep two offline copies of each private key, on separate media in separate places, the second key apart from the first. **Open every copy:** `release_feed.py prove <copy>`. A copy that was never opened does not count. Then remove the working copies.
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
- **A lost passphrase is a lost key.** Nothing recovers it, and the file alone is worth nothing. Once a year, and before every release, open both keys and a copy of each with `release_feed.py prove`.
- **One key lost.** Sign with the other, and ship a build that replaces the lost one.
- **One key exposed.** The same, but there is no revocation: installations already out trust the exposed key until they are updated. Whoever holds it and can also serve the website's file could point them at another download.
- **Both lost.** No feed is believed by existing builds. People are told through the website and the stores; a new build carries new keys, and a feed signed with them is published only after that build. To older builds such a feed says "not signed by a key Reflux trusts", where no feed at all says that the website answered with status 404. This happened on 2027-01-02.
- **Checking a signature without the tool:** the third word of `releases.json.sig`, decoded from base64, is the signature. `openssl pkeyutl -verify -pubin -inkey reflux-update-1.pub.pem -rawin -in releases.json -sigfile <that>`.

## What remains

- **New keys, then the first signed file,** in this order: the new pair is made, proved and backed up; it is built in; Beta 6's second build is checked and published; the feed is made from its record and signed (steps 6 and 7); the feed is checked in that build on Windows and Linux; it goes to the website. Until then a check finds no file and says so.
- Publishing the file: the signed pair is put in `release/feed/` (`releases.json`, `releases.json.sig`) at release time; the website build (`scripts/release-data.mjs`) runs `release_feed.py check` against the records and the advisories and stops on any problem, then serves the pair as `/releases/` (AC-UPD-01-2, `release-data.test.mjs`). Without a feed there, none is served.
- Windows signing (WIN-02, D-41, D-87).
- **An update from a published build with the real feed.** Beta 6 is the first version that can update itself, so the first real one is from Beta 6 to what follows it. Beta 4 and Beta 5 only link to the download.
- The packages of a package manager and the Flatpak: their text has been tested in code, not in a real one.
- Android's "What's new" text (the desktop build reads its changelog section in; an Android build step is not done) and device runs on every platform.

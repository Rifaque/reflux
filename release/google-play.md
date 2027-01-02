# Google Play: owner runbook

Owner steps to get Reflux onto Google Play, in order. Each step says where, what to do, why, what must be true first, and what you should see. Text for the listing is in [store-listing.md](store-listing.md) and the artwork in `design/brand/store/`; they are not repeated here. The facts about Play's rules were read on 2026-11-15 (see "Rules this runbook relies on"); Play Console wording changes, so where a screen differs, trust the screen and tell the agent.

Identity: the package is `dev.rsxdevelops.reflux`, permanent once created (it can never be renamed or reused). Debug builds are `dev.rsxdevelops.reflux.debug` and are never uploaded or registered. Android files are **not** GitHub release assets (DECISIONS D1): the signed AAB reaches Play only from the release workflow's artifacts.

**State on 2026-11-15** (docs/verification/VERIFICATION.md, "M11 console session"): steps 1, 2, 3, and 5 are done (personal account; the app exists; the package is registered; Play App Signing is on, no upload key yet); step 7 is saved as a draft with the earlier rendered screenshots (replace them with the device captures of 2026-11-16 in `design/brand/store/screenshots/`, a second phone screenshot included); step 8's privacy policy, ads, advertising ID, government, financial, and health forms are saved; step 5a has Android TV added, its review-policy agreement still yours. Open: steps 4, 6, 8's remaining forms, 9. **The full description saved on 2026-11-15 still has the TMDB sentence**: replace it with `store-listing.md`'s current text (Trakt, and Trakt's attribution as its last line); Data safety's facts are ready in `docs/release/PRIVACY.md` (D5 decided: Trakt). Step 10 is done for the Fire TV Stick and the Phone 2a.

**State on 2026-11-16** (docs/verification/VERIFICATION.md, "M11 closure and M12 Phase A start"): the dashboard read 5 of 11 setup tasks, 0 testers opted in, production access unavailable. Done as drafts (nothing sent for review): the full description replaced with `store-listing.md`'s Trakt text (no TMDB left); the second phone screenshot (`phone-details-1080x2160.jpg`, the listing now has 2 of 8); store contact details (support@rsxdevelops.dev, https://reflux.rsxdevelops.dev); Data safety started and saved at step 2 (collects or shares: yes; encrypted in transit: yes; no account creation). **Reviewed 2026-11-16 (later; docs/release/PRIVACY.md, "Review against the consoles' own definitions"):** under the literal reading of Google's definitions (recommended) the saved "encrypted in transit: Yes" is wrong, because a user's own server may be plain HTTP; it was not changed, pending your choice of reading. Still yours: Data safety's "Can users log in with accounts created outside the app?" (the question is whether signing in to one's own Jellyfin server or to a plex.tv account inside Reflux counts; the cautious reading is **Yes**, since Plex sign-in authenticates to plex.tv inside the app; Reflux itself has no account; your decision), then its data type (recommended **Files and docs**, collected and shared, app functionality, optional, not ephemeral; reasoning in VERIFICATION.md), Sign in details, Content rating (IARC), Target audience, the Android TV agreement, and Android XR (Active by default, not a V1 target: recommended to opt out under Advanced settings, Form factors, Manage). The tablet and TV screenshots in the listing are still the 2026-11-15 renders; replacing them with the 2026-11-16 device captures is optional polish. **Never upload a dry-run or debug AAB: the first upload fixes the upload key.**

**State on 2026-11-17** (docs/verification/VERIFICATION.md, "M11 closure and the M12 beta launch"): steps 4 to 9 are done. `0.9.0-beta.1` (90031) is on **Closed testing - Alpha** (178 countries, the e-mail list "Reflux Beta", feedback to support@rsxdevelops.dev); every App content form is complete (sign-in details: Jellyfin's public demo, the full-access attestation the owner's decision); Android TV opted in; Android XR excluded in the Device catalog; **16 changes sent for review**, no production release. The opt-in link https://play.google.com/apps/testing/dev.rsxdevelops.reflux works only after approval. Next (M12): add testers' Google accounts to "Reflux Beta" when they are recruited, publish the link on the tester page once the track is approved, and count opt-ins from the console.

**State on 2026-11-22 (a correction, recorded 2026-12-02):** the state line above stops at Beta 1, and BETA.md said Beta 2's upload was "pending (the owner)". The console on 2026-12-02 showed otherwise: **`90032 (0.9.0-beta.2)` was live on Closed testing - Alpha, "Last published on November 22, 2026"**. Beta 2 had been uploaded and published there by the owner, so OD-12 (whether to upload Beta 2 or go straight to Beta 3) had been overtaken.

**State on 2026-12-02** ([BETA-3.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/BETA-3.md), "Release"). Each event separately; times IST:
- **Managed publishing turned on** (about 14:50), before any Beta 3 change; still on afterwards.
- **Uploaded** (about 14:50): `reflux-0.9.0-beta.3-android.aab` from candidate run 46826961179 (11,966,830 bytes, SHA-256 `d49bda0e…72fd83e`), dragged in by the owner (the browser tool's limit is 10 MB). Play read 90033 (0.9.0-beta.3), API 26+, target SDK 36. One advisory warning: native code without debug symbols.
- **Saved**: a release on **Closed testing - Alpha**, name "90033 (0.9.0-beta.3)", en-US notes the two lines of `store-whats-new.txt`; 90032 deactivated by it, nothing retained.
- **Sent for review** (about 15:30): "Changes in review", with Google's quick checks first.
- **Approved** by about 15:42 (the console's notification: "Your recent app update has been approved and is ready for you to publish"). No review identifier is shown by the console.
- **Published** on the owner's explicit word ("Publish 1 change"): "Last published on December 2, 2026"; the release "Available to selected testers · Closed testing - Alpha · Released on Dec 2 3:43 PM · Available on 21,466 devices", rollout 100 %, 178 of 178 countries / regions, "Available to 0 users" when read. Testers reach it through the track's list and https://play.google.com/apps/testing/dev.rsxdevelops.reflux. Production is untouched.

## Beta 6 (`0.9.0-beta.6`, `versionCode` 90039)

**State on 2027-01-02** (read in the console):

- **Closed testing - Alpha:** testers have 90038. The release "90039 (0.9.0-beta.6)", the signed bundle of candidate run 53285261429 uploaded by the developer, was sent for review with the text of [BETA-6-RELEASE.md](../docs/release/BETA-6-RELEASE.md#whats-new-for-the-stores-en-us), for a full rollout. No device loses support (11,741 phones, 6,674 tablets, 3,091 TVs). One warning, about native debug symbols, as before. 178 countries / regions and the list "Reflux Beta" (13 addresses) are unchanged. Managed publishing is on.
- **Production is not open to Reflux.** Google reviewed the second request on 2026-12-27 at 21:13: "Your app requires more testing to access Google Play production", with at least 12 testers for 14 more days from that day. The console counts 12 in for 5 days. Asking again is possible from about 2027-01-10, if nobody leaves.

## Beta 5 (`0.9.0-beta.5`, `versionCode` 90038)

**State on 2026-12-27** (times IST):

- **Uploaded** by the developer to a release on Closed testing - Alpha: 90038, the signed bundle of candidate run 51975036596. No device loses support (11,744 phones, 6,671 tablets, 3,102 TVs). One warning, about native debug symbols, as before.
- **Sent for review** at about 00:03. Managed publishing is on.
- **Approved** by about 00:53, and **published** at 00:54: "Available to selected testers", 178 countries / regions, full rollout. Production is untouched.

**Track:** Closed testing - Alpha, the same testers. Production is not touched. The steps are Beta 4's (below), with the bundle of the promoted candidate.

**What's new, en-US** (written by hand, as before):

```
• Fire TV and Android TV: films keep playing when the sound format changes
• Player controls in one order, with a volume you can see
• Phone and tablet: volume and double speed by finger
• Export your downloads, or share them with another app
• Settings with a page for each subject
• Collections from your server, and film series Reflux finds
• Android 17: Reflux says when the home network is blocked
```

## Beta 4 (`0.9.0-beta.4`, `versionCode` 90035): in the closed test since 2026-12-23

- **Closed testing - Alpha**, 100 %, sent for review at 12:12 IST on 23 December: the signed bundle of run 51218941057 (`8b5d6bbf…`), with the What's new below. No device is dropped. One warning, known from Beta 3: no native debug symbols.
- **Foreground service form:** Data sync, Network processing, Other ("uploading or downloading" in the console's words), with an unlisted video. It asked for no text.
- **Data safety:** compared with PRIVACY.md, not changed.
- **Approved and published the same day**, 12:58 IST: "Available to selected testers". Managed publishing stays on. Tag `v0.9.0-beta.4` on `36d845f6`, made before it. Production is untouched.
- **The update from Google Play's Beta 3: PASS on the Pad 7** (physical, 23 December, 13:17): library, places, downloads, sign-in and settings kept ([VERIFICATION.md](../docs/verification/VERIFICATION.md#the-upgrade-on-the-phone-and-the-pad-7-physical)). **PASS on the phone** too (physical, 24 December, 01:29).
- **Found on the phone with this release:** a download stops when Reflux is left while a VPN is on (B-287), so the What's new line "Downloads go on while Reflux is in the background" does not hold for someone who reaches a server over one.

### The next package, 90036 (in the closed test since 2026-12-24)

**Why:** B-287. With a VPN on, a download stops when Reflux is left, and the What's new promises downloads in the background. It is fixed in Beta 4 (D-99): the same version name, `0.9.0-beta.4`, with `versionCode` 90036.

**Where:** the same track, Closed testing - Alpha, with the same What's new (below). Built and signed by run 51550206121 from `dd0be118`, sent for review on 2026-12-24 about 15:00 IST. The one warning is the known one about native debug symbols; no device is dropped. Managed publishing is on, so it was published by hand once approved, on 2026-12-24 about 18:42 IST.

**Steps in the console:**

1. Closed testing - Alpha, Create new release.
2. Upload the AAB of the signed Android-only candidate run.
3. Check that it reads 90036, `0.9.0-beta.4`, target SDK 36.
4. Stop at any new form or error.
5. Review the release.
6. Roll out on the developer's word.

**Checked afterwards:**

- The update from 90035 through the store, on the phone and the Pad 7, with the library kept.
- A download that goes on with Reflux out of sight, with a VPN on and with it off.

### The package after it, 90037 (in the closed test since 2026-12-24)

**Why:** B-290. On Android 17, 90035 and 90036 cannot reach the home network until the permission is given by hand. 90037 is 90036 without the declaration of `ACCESS_LOCAL_NETWORK`, and nothing else (D-104). Same version name, track, What's new and steps as 90036. Built and signed by run 51625904100 from `fc981963`, sent for review on 2026-12-24 at 22:26 IST. The one warning is again the native debug symbols'; no device is dropped. Approved within the hour and published by hand, on 2026-12-24 about 23:16 IST.

What follows was prepared on 2026-12-20.

The entry gate is [CLOSED-TEST-ENTRY.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/roadmap/v1-completion/stage-3/CLOSED-TEST-ENTRY.md). The steps of the upload are Beta 3's (above), with the AAB of the candidate run on `beta-4` (an Android-only run's artifact is `android-only`, not `release`: RELEASE.md, "An Android-only candidate").

**Read first:** Dashboard, production access (applied for on 2026-12-10) and the testers opted in; whether Managed publishing is still on.

**New forms, because the build is the first with them:**

- **App content, Foreground service permissions: Data sync.** What to say: "Reflux copies a film or episode to the device when the user taps Download, so that it can be watched offline. The copy goes on when the user leaves the app, with a notification that shows its progress and offers Pause and Cancel. The service runs only while a copy the user asked for is being made, on Android 13 and earlier and on televisions; from Android 14 a user-initiated data transfer job does the work." Effect of a delay or an interruption: "The copy would not be finished when the user goes offline, and would have to be started again by hand." To confirm on the screen: which use cases the form offers, and whether it accepts the job's route as it is.
- **Its video** (a link the reviewer can open, about 30 seconds, an invented library, no real films): open a film, tap Download, leave Reflux, pull the notification down to show the progress, tap Pause and Resume, let it finish, open Downloads.
- **Data safety:** what leaves the device is compared with [PRIVACY.md](../docs/release/PRIVACY.md) before it is confirmed. The update notice is the desktop's only; Play builds ask no one.

**What's new, en-US** (the changelog's first items are small ones, so this is written by hand; 344 of 500 characters):

```
• Pin your sources, libraries and folders to the navigation
• Downloads go on while Reflux is in the background
• Choose which rows Home shows, and their order
• Optional notices of new films and episodes
• Subtitles in the size, colour and place you like
• Film and show pages made for the phone
• Pages stay quick while a source is being read
```

**Screenshots:** the set of 2026-12-10 is of an earlier interface. The phone's Details page, Home and the sheets have changed; new captures come from the candidate.

### Internal testing first: the update from Beta 3 (prepared 2026-12-20; nothing here has been done)

**Why:** the Beta 3 people have is signed by Google Play's key, so only a build that Play delivers can update it. Internal testing lets that be seen on our own devices before the closed test's people receive anything.

**The console, read on 2026-12-20:** the Internal testing track has never been used (Inactive, no testers, no release). `90033` is on Closed testing - Alpha. Play adds its installer check to Reflux, so a copy of the Play-signed APK installed outside Play may refuse to open and is no substitute for this test.

**Never with an account of the closed test.** Google: "A user who opts into your app's internal test is no longer eligible to receive an open or closed test" ([help](https://support.google.com/googleplay/android-developer/answer/9845334)), and a tester who leaves starts the 14 consecutive days again ([help](https://support.google.com/googleplay/android-developer/answer/14151465)). The closed test has 12 people opted in and needs 12. Use a Google account that is on no list of the closed test, and check it against the list "Reflux Beta" first.

**What is uploaded:** the AAB of the next signed candidate, 90035; its run, size and SHA-256 are entered here when it exists. **Not** the earlier one, kept here so that it is recognised: `reflux-0.9.0-beta.4-android.aab` of run 50623524690, 13,838,023 bytes, SHA-256 `1dcb83a65fa36b2352ee1fc8314e8187ee5f52d39d7e4d2b65657571f9310673`, package `dev.rsxdevelops.reflux`, 90034, signed by the upload key (`288c3810…3b1370`). The file is over the browser tool's 10 MB, so it is dragged in by hand. An upload uses 90035 up for good: a correction after it takes the next number.

**Before it, the developer's:** the account above; approval of the upload; whether the annotated tag comes before this test too, since VERSIONING.md asks for one on every version given to anyone outside CI, and the workflow takes it on `main`, where this commit is not yet; the Data sync declaration and its video, if the console asks for them at this point (Google's pages do not say whether an internal release needs them).

**Steps**, each recorded with its time:

1. Internal testing, Testers: a new list with that one account. Not the list of the closed test.
2. Create new release, **Add from library: 90033** (Beta 3), name `90033 (0.9.0-beta.3)`; check that the closed test's release is unchanged; roll out to Internal testing. The account then has Beta 3 from this track. If the console does not offer 90033 here, stop: the help pages do not say that one bundle may be on two tracks.
3. The track's first release is reviewed by Google before anyone gets it; later ones are not, as a rule. **Managed publishing does not hold Internal testing back** ([help](https://support.google.com/googleplay/android-developer/answer/9859654)): rolling out is publishing to that list.
4. On the test device, open the opt-in link with that account alone, install Beta 3 from Play, and prepare it (below).
5. Create new release: upload the AAB. The console must read 90035, `0.9.0-beta.4`, API 26 and up, target SDK 36. Note every warning; one about missing native debug symbols is known from Beta 3. Stop at any error, and at any form not answered here.
6. Name `90035 (0.9.0-beta.4)`, the What's new above (not the run's `store-whats-new.txt`, which takes the changelog's first, small items). Preview, then roll out on the developer's word.
7. Update from Play's page of Reflux, never by uninstalling.

**The device:** one without Reflux from Play is best. Where Beta 3 is already installed, as on the phone and the Pad 7, the update replaces it with its real library, and Play does not go back to an older version. An emulator with the Play Store can rehearse the steps, and is recorded as an emulator.

**Prepared on Beta 3, and compared after the update:**

| | Before, on Beta 3 | After, on Beta 4 |
| --- | --- | --- |
| Version and signature | 90033, Play's certificate `4c6bf1c8…b3c1d6`, installer `com.android.vending` | 90035, the same certificate and installer, the first install's date unchanged |
| Library | a folder and a server; the numbers of films and shows noted | the same sources, still signed in, the same numbers |
| Profiles | two, one with a PIN | both there, the PIN still asked for |
| What was watched | one film at a noted minute, one finished, a favorite, a collection | the same; Resume starts at that minute |
| Settings | a few changed | kept |
| Downloads | one finished copy | there, and plays with the network off |
| First start | | opens without an error, no second setup |
| Playback and sound | | a local film and one from the server, **heard**; seek, resume, mini-player; a file with AC-3 or E-AC-3 sound |
| A new download | | the notification is asked for once; the copy goes on with Reflux out of sight; Pause, Resume and Cancel in the notification; it ends by itself |
| New in Beta 4 | | pins, Home's rows, the sheets, Search with a typing error, subtitle looks |

One device says nothing of the others: a pass on a phone does not stand for the tablet, for Android 13 and earlier (where the foreground service does the download, not the transfer job) or for a television.

**Afterwards:** the account leaves the internal test. The closed test is a release of its own with an approval of its own.

### For the closed test's people (draft, not sent)

> **Reflux Beta 4 is ready to try.** Update Reflux from Google Play as usual. Please do not uninstall it: your library, your progress and your downloads should all still be there, and whether they are is the first thing we would like to know.
>
> If you have ten minutes: play something and come back to it later; download a film or an episode and leave Reflux while it copies; pin a library to the navigation; change which rows Home shows.
>
> Known: a downloaded or local file whose only sound is AC-3, E-AC-3, DTS or TrueHD is silent on a device without a decoder for it; Reflux says so before you download it. On a tablet, the small player can cover part of Search while the keyboard is open.
>
> Tell us what you find, good or bad, at support@rsxdevelops.dev, with your device and the version under Settings, About Reflux. Please stay in the test: Google counts the days.

## RC 1 runbook (`1.0.0-rc.1`, prepared 2026-12-10; nothing below has been done)

> **Postponed (2026-12-11).** Release publication was postponed until after Parts 8 and 9 ([decision](../docs/decisions/DECISIONS.md#2026-12-11--rc-1-part-7-closed-release-postponed-parts-8-and-9-added), [Part 9](../docs/roadmap/releases/V1.0.md#the-release-candidates)). This runbook is not current authorisation: the candidate it names (run 48641121371, 2026-12-10) is not automatically the eventual candidate, and its steps are revalidated in Part 9. Nothing in it has been done.


Nothing here is claimed as done. Each state (uploaded, sent for review, approved, available) is recorded separately with its time when it happens, as for Beta 3. Policy facts and their sources: [STORE-AND-SIGNING-RESEARCH.md](https://github.com/Rifaque/reflux/blob/895d0904d45fab8c5a79d59de375b3cdac8d5a8f/docs/verification/rc-1-part-5-release/STORE-AND-SIGNING-RESEARCH.md) (read 2026-12-10); the console state is the developer's to read.

**Read in the console first (the developer's session; nothing is changed by reading):**

1. Account type, creation date, developer verification state.
2. Dashboard: whether the Production page is enabled (production access), and the closed test's opted-in testers and for how long. A personal account created after 2023-11-13 needs 12 testers opted in continuously for 14 days, then Google's review; Open testing exists only after production access.
3. Testing, Closed testing - Alpha: the live release (`90033 (0.9.0-beta.3)` on 2026-12-02), countries (178), the tester list, whether Managed publishing is still on.
4. Release, Device catalogue (phones, tablets, TV; Android XR still excluded), App integrity (upload and app-signing certificates; the upload certificate's SHA-256 equals the repository variable `REFLUX_UPLOAD_CERT_SHA256`).
5. Store listing: icon 512, feature graphic 1024 x 500, phone screenshots (2 to 8), tablet screenshots (at least 4 recommended), TV banner 1280 x 720 and at least one TV screenshot, from `store-assets/release-1.0.0-rc.1/` once it exists; App content declarations and the privacy policy URL unchanged or updated.

**Decide (the developer):** the track. Open testing only if production access is shown and the developer approves it; otherwise Closed testing - Alpha. Applying for production access is not part of RC 1 unless the developer decides it.

**Steps, after the candidate and its promotion exist ([RC1-REHEARSAL.md](https://github.com/Rifaque/reflux/blob/c59c7cc71bac33ef99c4264434951e1433e2189f/docs/history/RC1-REHEARSAL.md), "The release procedure as prepared"):**

1. Take `reflux-1.0.0-rc.1-android.aab` from the promotion run's `release` artifact (14 days); check its SHA-256 against its `manifest.json` entry (the AAB is not in `SHA256SUMS`, which lists public files only; `release.py verify` has checked it, signer included). Never build or upload a local AAB.
2. Testing, the chosen track, Create new release (or edit the draft): upload the AAB; release name `1000061 (1.0.0-rc.1)`; en-US notes from `store-whats-new.txt` (`release.py notes`, at most 500 characters); the next `versionCode` is 1000061, higher than 90033.
3. Check the console's reading of the bundle (version 1000061, API 26 and up, target SDK 36 as for Beta 3; any warning recorded).
4. Send for review and record the time; with Managed publishing on, publication waits for the developer's word: record "approved" and "published" as separate events.
5. When available: the testing link installs it; the developer checks an upgrade over Beta 3 on a phone or tablet (data kept) and a TV from the store if possible.
6. Record in the State lines above: uploaded, sent for review, approved, available, each with its time.

## 1. Account type and developer verification

- **Where:** Play Console → Settings → Developer account (account details), and the Android developer verification page (Play Console → the page named "Android developer verification").
- **Do:** Write down (a) personal or organization, (b) whether identity verification is complete, (c) the account's creation date.
- **Why:** A *personal* account created after 2023-11-13 must run a closed test with at least 12 testers opted in for 14 continuous days before it can apply for production; an organization account is, per the plan's earlier reading, not subject to it (the help page read on 2026-11-15 does not itself say so; confirm in the console). An organization account needs a D-U-N-S number, which can take up to 28 days.
- **Needs:** nothing.
- **Expect:** you can state the account type and verification status. Tell the agent; it records them (M11.2) and decides the M12 tester plan from them.

## 2. Create the app as `dev.rsxdevelops.reflux`

- **Where:** Play Console → Create app.
- **Do:** Name "Reflux"; default language; App (not game); Free; accept the declarations. When the package name is asked for (it is fixed at the first upload of a bundle, or in the app-creation / setup flow depending on the console's current layout), it must be exactly `dev.rsxdevelops.reflux`.
- **Why:** Creating the app in Play registers the package name to your account; this is the registration for Android developer verification (docs/release/RELEASE.md).
- **Needs:** step 1 (verified account).
- **Expect:** the app exists in the console. If the name is refused as taken, **stop and tell the agent**; do not pick another name.

## 3. Check the verification page

- **Where:** Play Console → Android developer verification.
- **Do:** Find `dev.rsxdevelops.reflux` and read its registration status. If it says it could not be registered automatically, follow the console's manual steps (the help material is inconsistent about whether an upload is needed; follow the screen).
- **Why:** Play packages are registered automatically in about 99% of cases, but the plan requires the owner to *read* it rather than assume.
- **Needs:** step 2. Registration may only show after a first bundle with Play App Signing exists (step 6); recheck then.
- **Expect:** "Registered" (or its current equivalent). Record the date and the wording for VERIFICATION.md. There is nothing to register for `.debug`: it is never distributed, and `adb` installs of development builds are exempt from verification (read 2026-11-15, FAQ).

## 4. Upload key and the GitHub settings

- **Where:** your machine (keytool), then GitHub → Settings of the repository → Secrets and variables → Actions.
- **Do:** Make the key `reflux-upload` (RSA 2048 or larger, long validity, alias of your choice) in a keystore outside the repository; keep an encrypted offline copy. Add the four secrets `REFLUX_UPLOAD_KEYSTORE_BASE64` (the keystore, base64), `REFLUX_UPLOAD_STORE_PASSWORD`, `REFLUX_UPLOAD_KEY_ALIAS`, `REFLUX_UPLOAD_KEY_PASSWORD`. Also add the repository **variable** (not a secret) `REFLUX_UPLOAD_CERT_SHA256`: the upload certificate's SHA-256 (`keytool -list -v -keystore <file> -alias <alias>`), which the release workflow compares the APK's signer against.
- **Why:** Play accepts only bundles signed by the registered upload key; the workflow refuses a bundle signed by anything else. Never put the keystore or passwords in the repository, a chat, or a log.
- **Needs:** nothing, but before the first build given to a store.
- **Expect:** a rehearsal workflow run is unaffected; a release run signs with this key. Tell the agent the SHA-256 (it is not secret) so it is recorded.

## 5. Play App Signing

- **Where:** Play Console → the app → Test and release → App integrity (App signing).
- **Do:** Accept Play App Signing (the default for new apps) when asked at the first upload; let Google generate the app-signing key. Do not upload your own app-signing key.
- **Why:** Google keeps the signing key; a lost or leaked upload key is reset through Play support without breaking installed copies.
- **Needs:** step 4.
- **Expect:** the App integrity page shows the app-signing certificate and the upload certificate. Check the upload certificate's SHA-256 equals step 4's; record the app-signing certificate's SHA-256 (the agent adds it to docs).

## 5a. Before the first upload: Android TV form factor

- **Where:** Play Console → the app → Release → Setup → Advanced settings → Form factors (Android TV).
- **Do:** Add the Android TV form factor so the same bundle serves TV; satisfy what the console lists for it (a TV banner, TV screenshots, the "TV quality" checklist).
- **Why:** Reflux is one app for phones, tablets, Android TV, and Google TV; TV distribution is opt-in per app.
- **Needs:** step 2; the TV banner (`design/brand/store/play-tv-banner-1280x720.png`) and TV screenshots from `design/brand/store/screenshots/`.
- **Expect:** a TV section in the listing and the TV tracks. If the console lists a requirement Reflux does not meet, tell the agent verbatim.

## 6. First bundle to internal testing

**Ready (2026-11-16):** `reflux-0.9.0-beta.1-android.aab` from release run 43920389594 (artifact `release`), signed by the upload key and verified (VERIFICATION.md, "0.9.0-beta.1"). After it is uploaded: **Android XR opt-out** in Release → Device catalog (filter the Android XR devices, exclude them; the Form factors page offers no opt-out), decided by the owner on 2026-11-16.

- **Where:** Play Console → Testing → Internal testing → Create new release; GitHub → Actions → the Release workflow run.
- **Do:** Once the agent has a release-workflow run from a clean commit for a version (it will say which), download the `release` workflow artifact, take `reflux-<version>-android.aab` (name per release.py), and upload it as the first internal-testing release. Add release notes. Add yourself and your own devices' Google accounts as internal testers and copy the opt-in link.
- **Why:** Internal testing needs no review and proves the upload key, Play App Signing, and the install from Play. Do **not** build locally and upload that: only the workflow's attested bundle is distributed.
- **Needs:** steps 2, 4, 5; a version that follows docs/release/VERSIONING.md. The agent never cuts the version unasked.
- **Expect:** the release is accepted; the pre-launch report appears; the console shows Android TV and phone devices as supported. Record the pre-launch report's findings. Re-check step 3.

## 7. Store listing

- **Where:** Play Console → Grow → Store presence → Main store listing, and the Android TV listing.
- **Do:** Copy the text from `release/store-listing.md` and upload artwork from `design/brand/store/` (icon 512, feature graphic 1024x500, TV banner 1280x720, screenshots). Do not retype or rephrase it here.
- **Needs:** step 2.
- **Expect:** a complete listing preview.

## 8. App content (policy forms)

- **Where:** Play Console → Policy and programs → App content.
- **Do (each as the form asks; answers come from `docs/release/PRIVACY.md`, "Store disclosures", and `release/store-listing.md`):**
  - Privacy policy: `https://reflux.rsxdevelops.dev/privacy`.
  - Ads: none.
  - App access: all functionality is available without an account, but a reviewer needs a source with open films. Provide the reviewer a reachable test source (a Jellyfin or share address with a test login) and note that a local folder also works. It must stay up during reviews. This needs **your** test source; the agent cannot invent one.
  - Content rating: complete the IARC questionnaire with the answers in `release/store-listing.md`.
  - Target audience: not directed to children; the age groups per `release/store-listing.md`.
  - Data safety: from `docs/release/PRIVACY.md`; do not claim more or less than it says.
  - Permission declarations: `READ_MEDIA_VIDEO` (it is requested only on televisions, to list and read the videos in a folder the user picks) and, if Play asks, `WRITE_EPG_DATA` (the launcher's Watch Next row). Use the wording in `release/store-listing.md` if present; otherwise write the reason in one plain sentence and tell the agent so it is added there.
  - Foreground service (from `0.9.0-beta.4`): type **Data sync**, for `DownloadService`. Wording: "Reflux copies a film or an episode the user chose from their own media server or network share to the device, to watch offline. The copy runs only after the user asks for it, shows a notification with its progress and a way to stop it, and ends when the copy is complete." Play may ask for a short video: record a download started from a film's page, with its notification showing. Reflux also uses user-initiated data transfer jobs (`RUN_USER_INITIATED_JOBS`) for the same copies on Android 14 and later; no separate form is known for them (check what the console asks).
  - Notifications (`POST_NOTIFICATIONS`, from `0.9.0-beta.4`): asked for at the first download, for the copy's progress, and for new episodes only if the user turns monitoring on. No declaration form; Data safety does not change, because nothing leaves the device.
  - Local network (`ACCESS_LOCAL_NETWORK`, Android 17): declared in 90035 and 90036 only, left out from 90037 to 90038 (B-290), and declared and asked for from Beta 6. Wording: "Reflux connects to the media servers and network shares the user adds at home."
  - `RECEIVE_BOOT_COMPLETED` and `WAKE_LOCK` (Android's WorkManager library, for the background check when it is turned on): normal permissions, no form.
  - Other forms the console shows (government apps, financial features, news, health): not applicable; answer No.
- **Why:** Play will not allow testing tracks beyond internal, nor production, with incomplete forms.
- **Needs:** step 2.
- **Expect:** the App content dashboard shows all items complete. Send the agent any form you could not answer, with the exact question.

## 9. Closed testing setup (rehearse with owner accounts only)

- **Where:** Play Console → Testing → Closed testing → Create track (name it `beta`).
- **Do:** Create the track, attach the same AAB/version as internal testing (or the next), add a tester list containing **only your own accounts**, set the countries, copy the opt-in link. Install through the link on the Phone 2a and check an update later.
- **Why:** This rehearses the route. The 12-tester, 14-day campaign (when step 1 says it applies) is M12, run with real testers; **do not recruit or announce anything now**.
- **Needs:** steps 6 to 8.
- **Expect:** your accounts can install Reflux from Play. Record it.

## 10. Device cleanup before the first store install

- **Where:** each of your devices (Phone 2a, Fire TV Stick, any emulator you will test on).
- **Do:** Uninstall any non-store copy of `dev.rsxdevelops.reflux` before the first install from Play (Settings → Apps → Reflux → Uninstall, or `adb uninstall dev.rsxdevelops.reflux`). Uninstalling erases that copy's local library and watch state on that device. Debug copies are `dev.rsxdevelops.reflux.debug` and can stay (they are a different app).
- **Why:** An install signed by another certificate (debug or the dry-run key) under the permanent name blocks, or is replaced by, a store-signed one ("App not installed" / "package conflicts"), and a debug-signed copy could confuse registration.
- **Needs:** the agent's current audit of what is installed where (VERIFICATION.md). As of 2026-11-15: the Fire TV Stick holds `dev.reflux` (the old identity) and `dev.rsxdevelops.reflux`, both dry-run or debug era installs signed by one non-store certificate; the Pad has none; the Phone 2a was not connected for the audit (the plan's 2026-11-13 reading says it holds a debug-signed, DEBUGGABLE `dev.rsxdevelops.reflux` 0.9.0-alpha.2).
- **Expect:** `adb shell pm list packages dev.rsxdevelops.reflux` shows nothing before the Play install, then the Play copy afterwards.

## Rules this runbook relies on (read 2026-11-15)

- Developer verification: enforcement starts 2026-09-30 for participating stores in Brazil, Indonesia, Singapore, and Thailand on certified Android 7+ devices and broadens in 2027; apps on Play across every form factor must be registered; Play registers about 99% of Play apps automatically (developer.android.com/developer-verification, the FAQ).
- `adb` installs for development are not subject to verification (FAQ, "Will ADB install work without registration?").
- A closed-test requirement for personal accounts created after 2023-11-13: 12 testers, 14 consecutive days (Play Console Help, answer 14151465).
- Apps targeting Android 15 or higher must support 16 KB page sizes on 64-bit devices; from 2027-02-01 an update that does not cannot be released (developer.android.com/guide/practices/page-sizes). Reflux's one native library (`libandroidx.graphics.path.so`) is 16 KB aligned in the release build (checked 2026-11-15).

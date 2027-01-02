# Beta 6: preparing the release

What the release of `0.9.0-beta.6` needs, prepared from 2026-12-28 for 2 January 2027 ([the plan](../roadmap/releases/BETA-6.md#the-plan-to-the-release)). **Released on 2 January 2027 for Windows and Linux ([decided](../decisions/DECISIONS.md#2027-01-02--beta-6-released-on-this-day-what-goes-in-with-it)).** The developer ordered the whole release that evening, so the steps marked Asked below needed no further word. Both stores' tests and the signed list of releases are still to come. The process is [RELEASE.md](RELEASE.md#releasing-a-version-the-unified-process-phase-4)'s; this is its order for the day.

## What could stop a release on one day

| What | How likely | What helps |
| --- | --- | --- |
| Google's review | Low. The closed test's reviews took between 12 minutes and 4 hours from Beta 3 to Beta 5. Google promises no time | Send it by early afternoon. It is published by hand once approved |
| Amazon's review | Low. A Live App Test was ready within 15 minutes each time. The review of several days is for a public listing, which this is not | The same |
| The files are built by hand-started runs, and only for a frozen commit | Certain, and slow: a candidate, then a promotion, each about half an hour, after CI and Packaging | Freeze by midday. A fault found after that costs about two hours again |
| The Release workflow is switched off | Certain | One command, on the developer's word. Every push then starts a rehearsal as well, which takes runners from CI |
| The bundle is over 10 MB and Amazon wants the export statement | Certain | The developer drags both files in and makes the statement. The two consoles need the developer's sign-ins |
| Signing | Low. The upload key's four secrets are in GitHub since November and signed Beta 5. Windows is not signed, as before | Nothing to do |
| `main` is protected | Low | A fast-forward, as for Beta 5; no force |
| The website is deployed by the push of the release's record to `main` | Low | Its checks run on the branch first |
| A new permission in the package: Android 17's home network | Low. 90035 and 90036 had it and were approved | Its sentence is in [google-play.md](../../release/google-play.md) |
| The signed list of releases for the desktop's updates | Certain, and new | Only the developer can sign it, offline, with one of the two update keys (step 15). Without it Beta 6 works, and says that it found no list of releases |
| A serious fault found on the day | Not known | Another date is proposed |

## The day, in order

**Asked** marks a step that waits for the developer's word, each by itself.

1. [ ] Every report from the days of use is in the tracker; the last fixes are in, each with its test.
2. [ ] The day's freeze: the commit is entered in [the record](../roadmap/releases/BETA-6.md#record).
3. [x] The full check, CI and Packaging pass on it (2027-01-02, `c4108d017`; the full check ran on the same product code).
4. [ ] Device checks: [the lists](BETA-6-DEVICE-CHECKS.md), an update over Beta 5 on the desktop (in a virtual machine), start, library, playback, resume, a download.
5. [ ] No serious bug is open. Otherwise stop, and propose a date.
6. [x] **Approved 2027-01-02:** the version. `reflux.version` becomes `0.9.0-beta.6`; the step stays 3, so Android's number is 90039. The changelog's "Unreleased" becomes the version's section. CI once more on that commit.
7. [x] **Approved 2027-01-02:** `gh workflow enable release.yml`, for one candidate run; switched off again after it. The promotion in step 10 needs it on once more, which is **asked** with it.
8. [x] The signed candidate from `beta-6`: run 53285261429 on `0245d4a94`. `tools/release/release-preflight.sh 0.9.0-beta.6 53285261429` passes. Its files for the release are kept on GitHub until 16 January 2027.
9. [x] The signed packages where they do not touch the everyday library (emulators and virtual machines); their identity, number and signer: [what was checked](../verification/VERIFICATION.md#the-signed-candidate-of-beta-6-2027-01-02).
10. [x] Run 53304587633. **Asked:** `main` is moved forward to the commit; **asked:** the tag `v0.9.0-beta.6`; then the promotion.
11. [x] **Asked:** the GitHub pre-release is published (Windows and Linux): [v0.9.0-beta.6](https://github.com/Rifaque/reflux/releases/tag/v0.9.0-beta.6), 19:09 IST. Downloaded again, its files are the candidate's.
12. [ ] **Asked:** Google Play, Closed testing - Alpha: the bundle, the text below, sent for review, published once approved. **The testers stay the same and nobody is taken off the list**: it would start their 14 days again. *Sent for review on 2 January; to be published once approved.*
13. [ ] **Asked:** Amazon, Live App Test 1: the package, Fire TV only, DRM No, the tester group ticked, the export statement by the developer. *So far: a draft with 90039, DRM No, 87 Fire TV devices and the tester group; it waits for the statement.*
14. [x] `9ff8b531f`, [what was checked](../verification/VERIFICATION.md#beta-6-published-2027-01-02). **Asked:** the website: the publication record on `main`. Afterwards the live pages are looked at and each download's checksum is compared.
15. [ ] *Waits for new keys: the passphrases of both are lost ([decision](../decisions/DECISIONS.md#2027-01-02--beta-6-is-built-a-second-time-with-new-update-keys)).* **Beta 6's second build and the list of releases.** In this order:
    1. The developer makes keys 1 and 2 anew, under the old names, and opens two backups of each ([how](UPDATES.md#what-the-developer-does), steps 1 to 3).
    2. They go into `ReleaseKeys.kt`, with `reflux.release.revision=2` and the step 4 (Android 90040, which goes to no store). CI and Packaging on that commit.
    3. The signed candidate from `beta-6`; its packages in the two virtual machines: a new install, over the first build, over Beta 5, and an update check against a list signed for the test.
    4. `main` forward, the tag `v0.9.0-beta.6-r2`, the promotion, the GitHub pre-release, its record. The first release's notes point to it.
    5. `release_feed.py build`; the developer signs with the new key 1; `release_feed.py check`; the published build believes it on Windows and Linux.
    6. The pair goes into `release/feed/` and to `main`. From then on the website says that Reflux can update itself.
    7. The old key files, set aside before step 1, are removed once the new keys and their backups are proved and built in.
16. [ ] The updates over the stores' Beta 5 are seen on the phone, the tablet and the Fire TV Stick.
17. [ ] The stores' states, the documents and [BETA.md](BETA.md#builds) are brought up to date. The developer says whether the Release workflow is switched off again.

## What's new for the stores (en-US)

Google Play:

```
• Hold the picture, Space, a controller's right trigger or a remote's OK for double speed
• Much smoother on Android TV, and a quicker start
• Arrange Home by dragging its rows
• Downloads carry on after a break and say how long is left
• One clear outline for remotes and controllers
• Android 17: Reflux asks before it reaches your home network
```

Amazon Appstore:

```
• Much smoother movement on Fire TV, and a quicker start
• Hold OK for double speed; let go, and the film is as it was
• Arrange Home: pick up a row, move it, put it down
• Downloads carry on after a break and say how long is left
• One clear outline shows what is selected
```

The [full description](../../release/store-listing.md) still holds and does not change. Neither text names the desktop's updates: the stores update their own. What testers read is in [BETA-NOTES.md](BETA-NOTES.md#beta-6-090-beta6-2-january-2027); the website's patch notes are `website/src/patch-notes/beta-6.json`. They are on the site as soon as they are on `main`, marked "Not released yet" and without a download; the publication record makes them the current release's.

## Screenshots

The stores show Beta 3's pictures; Beta 5 brought no new ones. A new set is ready since 2 January: phone, both tablets and Google TV from emulators, Fire TV from a physical stick, all with a library of open films. [What it holds, and where each picture goes](../../store-assets/release-0.9.0-beta.6/README.md). Nothing is uploaded; that belongs to steps 12 and 13. The images are not in Git. The stores do not ask for new pictures with an update, so they do not hold the release up.

## What Beta 6 ships with

Every issue that is not closed, read from the [tracker](../BETA-BUG-TRACKER.md#current-status) on 2 January 2027. None is rated Blocker or Critical, none loses data, and **none stands against the release**. Severity is the tracker's, or a proposal where it has none.

### Fixed, a check still owed

| Issue | Who notices, and what | Severity | How often | Way round | For the release |
| --- | --- | --- | --- | --- | --- |
| [B-139](../BETA-BUG-TRACKER.md#b-139) Sound ahead of the picture | After a pause on Android the picture came late. Fixed, and measured on a phone with its loudspeaker and with Bluetooth, a tablet and a Fire TV ([numbers](../engineering/PLAYBACK-SYNC-INVESTIGATION.md#made-2027-01-02)). Where a computer decodes too slowly: fixed. What the first tester on Linux had is not known | High | After every pause, before the fix | Seek once | Nothing owed on Android; the tester's own case stays open |
| [B-391](../BETA-BUG-TRACKER.md#b-391) A large film stands still after a pause | A 4K film on the device did not go on after Pause and Play. Found and fixed on 2 January | High | Often with such a film, before the fix | Seek once | Seen fixed on a phone, a tablet and a Fire TV with debug builds |
| [B-290](../BETA-BUG-TRACKER.md#b-290) Android 17 and the home network | Sources at home could not be reached until a permission was given. Reflux now asks | High | Everyone with Android 17 is asked once | The system's settings | Seen on a phone with a debug build. Owed: an update from the store, which only the release itself can show |
| [B-326](../BETA-BUG-TRACKER.md#b-326) A sign-in that followed a redirect | Nobody is known to have met it | High (security) | Only with a server that sends the player elsewhere | — | Fixed; automated and on an emulator. No server that redirects is available |
| [B-325](../BETA-BUG-TRACKER.md#b-325) A server's other address | Implemented; against a real server in a container | Medium | — | A new sign-in | Owed: over the internet |
| [B-388](../BETA-BUG-TRACKER.md#b-388), [B-389](../BETA-BUG-TRACKER.md#b-389) Subtitle names; updates | [Updates](UPDATES.md#what-was-tried) were tried in virtual machines | Medium | — | The website's download | The first real update will be the one after Beta 6 |

[B-382](../BETA-BUG-TRACKER.md#b-382) (a password asked for at the start on Linux) is **fixed and verified** in a virtual machine and is no longer open.

### Open defects and known limitations

| Issue | Kind | Who notices, and what | Severity | How often | Way round |
| --- | --- | --- | --- | --- | --- |
| [B-300](../BETA-BUG-TRACKER.md#b-300) A crash on Linux while closing | Known limitation: open, not reproduced | Likely at the end of a session, when the display goes first. Nothing was lost | Medium | Twice, in virtual machines; not again in more than 200 attempts | Start again |
| [B-298](../BETA-BUG-TRACKER.md#b-298) The first click under niri | Outside Reflux, as far as is known | A new window takes no keys until it is clicked. Any Java window does the same | Medium | Always, under niri only; not tried with Reflux itself | Click once |
| [B-230](../BETA-BUG-TRACKER.md#b-230) A download without sound | Known limitation | A download whose sound the device cannot decode is silent. **Reflux says so before and at playback.** Decoders exist in the code and are left out of every release until their licence and patents are settled | Medium | Always, with such a file on such a device | Stream it from a server that converts, or choose another version |
| [B-237](../BETA-BUG-TRACKER.md#b-237) A jump into the last seconds ends the film | Accepted limitation of Fire OS | Only with quiet stereo E-AC-3 sent undecoded to the television. The end of the credits is missed; the film counts as watched | Low | Often in the last six seconds, never before | Do not jump there |
| [B-200](../BETA-BUG-TRACKER.md#b-200) Late frames on a Fire TV Stick | Deferred | Changing pages is not quite even. Much better than in Beta 5; the rest means drawing Home in another way | Medium | Always, slightly | — |
| [B-341](../BETA-BUG-TRACKER.md#b-341) Home when scrolled down on a Fire TV | Accepted by the developer | As above | High when found | Slight since its fixes | — |
| [B-280](../BETA-BUG-TRACKER.md#b-280) TalkBack starts at the navigation | Known limitation, accessibility | On a tablet, or a phone on its side, a new page is read from "Home" on | Low | Always | Touch the page |
| [B-281](../BETA-BUG-TRACKER.md#b-281) No screen reader on Linux | Platform limitation, accessibility | Orca sees nothing of Reflux. Said on the website | Medium | Always | Windows or Android |
| [B-191](../BETA-BUG-TRACKER.md#b-191) HDR on Windows | Not verified | What an HDR display receives is not known, and Reflux claims nothing | Not rated | No such display is there | — |
| [B-152](../BETA-BUG-TRACKER.md#b-152) A window smaller than the minimum | Accepted, on purpose | On Windows above 100 %. A larger minimum would keep Reflux from half of the screen; every page has a layout for that size | Low | When dragged that small | Make it larger |
| [B-392](../BETA-BUG-TRACKER.md#b-392) The film jumps when the sound changes its output | Fixed | When headphones went or came the film was some four seconds further. It now goes on from its place. **What remains:** one to three seconds of standing still or lagging while the sound moves | Low | At each change of output | — |

### Seen once or not again

Nothing to put right without a new sighting; none stops a release. Kept open or watched: B-015, B-081, B-094, B-096, B-101, B-130, B-135, B-148, B-149, B-161, B-164, B-165, B-202, B-215, B-231, B-240, B-252, B-257, B-283. Without the device that shows it: B-088. Measured and not urgent: B-006, B-022. Checks owed on equipment that is not there, or from earlier betas: B-183, B-185, B-203, B-205, B-207, B-208, B-219, B-220, B-225, B-251, B-285, B-293, B-084, B-142. Outside Reflux: B-121, B-122. Deferred: B-056, F-003, F-005; F-004 sends nothing, by design.

**Tried by hand on 2026-12-29:** [B-316](../BETA-BUG-TRACKER.md#b-316), [B-317](../BETA-BUG-TRACKER.md#b-317), [B-375](../BETA-BUG-TRACKER.md#b-375) (controller, volume bar, held trigger).

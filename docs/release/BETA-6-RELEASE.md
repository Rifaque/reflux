# Beta 6: preparing the release

What the release of `0.9.0-beta.6` needs, prepared from 2026-12-28 for 2 January 2027 ([the plan](../roadmap/releases/BETA-6.md#the-plan-to-the-release)). Nothing here has been done or published. **2 January 2027 is the release day ([decided](../decisions/DECISIONS.md#2027-01-02--beta-6-released-on-this-day-what-goes-in-with-it)); each step marked Asked waits for the developer's word.** The process is [RELEASE.md](RELEASE.md#releasing-a-version-the-unified-process-phase-4)'s; this is its order for the day.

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
3. [ ] The full check, CI and Packaging pass on it.
4. [ ] Device checks: [the lists](BETA-6-DEVICE-CHECKS.md), an update over Beta 5 on the desktop (in a virtual machine), start, library, playback, resume, a download.
5. [ ] No serious bug is open. Otherwise stop, and propose a date.
6. [ ] **Asked:** the version. `reflux.version` becomes `0.9.0-beta.6`; the step stays 3, so Android's number is 90039. The changelog's "Unreleased" becomes the version's section. CI once more on that commit.
7. [ ] **Asked:** `gh workflow enable release.yml`.
8. [ ] The signed candidate from `beta-6`, then `tools/release/release-preflight.sh 0.9.0-beta.6 <run>`.
9. [ ] The signed package on a device where it does not touch the everyday library; its identity, number and signer.
10. [ ] **Asked:** `main` is moved forward to the commit; **asked:** the tag `v0.9.0-beta.6`; then the promotion.
11. [ ] **Asked:** the GitHub pre-release is published (Windows and Linux).
12. [ ] **Asked:** Google Play, Closed testing - Alpha: the bundle, the text below, sent for review, published once approved. **The testers stay the same and nobody is taken off the list**: it would start their 14 days again.
13. [ ] **Asked:** Amazon, Live App Test 1: the package, Fire TV only, DRM No, the tester group ticked, the export statement by the developer.
14. [ ] **Asked:** the website: the publication record on `main`. Afterwards the live pages are looked at and each download's checksum is compared.
15. [ ] **The list of releases,** after the record is made: `release_feed.py build`; the developer signs `releases.json` on the offline computer ([how](UPDATES.md#what-the-developer-does), steps 6 and 7); `release_feed.py check`; the pair goes into `release/feed/`. **Asked:** it goes to `main` with the website. Then a Beta 6 looks for updates and says that it is up to date. It can go out with step 14 or after it.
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

The [full description](../../release/store-listing.md) still holds and does not change.

## Screenshots

The stores show Beta 3's pictures; Beta 5 brought no new ones. Since then the player, Home, Downloads and the outline of what is selected have changed. A new set is taken from the frozen interface or close to it, so that it does not show what 2 January still changes: phone, both tablets and Google TV from emulators, Fire TV from the physical stick, with the invented library. The website's pictures are drawn by `WebsiteScreensTest` from the same state. The stores do not ask for new pictures with an update, so they do not hold the release up.

## Open issues: a proposal

For the developer's decision. "Defer" means a known issue of Beta 6.

| Issue | Proposal | Why |
| --- | --- | --- |
| [B-371](../BETA-BUG-TRACKER.md#b-371) A subtitle line missing after a jump into it (Android) | Fixed on 2026-12-28 | Checked on a tablet and a Fire TV Stick |
| [B-359](../BETA-BUG-TRACKER.md#b-359) A menu in the corner on a very busy computer | Fixed on 2026-12-28 | By automated tests |
| [B-372](../BETA-BUG-TRACKER.md#b-372), [B-376](../BETA-BUG-TRACKER.md#b-376) Tests that failed now and then | Fixed on 2026-12-28 | One was a real fault, the other the test's |
| [B-316](../BETA-BUG-TRACKER.md#b-316), [B-317](../BETA-BUG-TRACKER.md#b-317), [B-375](../BETA-BUG-TRACKER.md#b-375) Controller, volume bar, held trigger | A minute each by hand | Built, and seen only with simulated input |
| [B-341](../BETA-BUG-TRACKER.md#b-341), [B-200](../BETA-BUG-TRACKER.md#b-200) What still lags on Fire TV | Defer | Much better than Beta 5; the rest is a larger work |
| [B-139](../BETA-BUG-TRACKER.md#b-139) Sound ahead of the picture (Linux) | Defer | The case that could be reproduced is fixed; the tester's needs the tester |
| [B-300](../BETA-BUG-TRACKER.md#b-300) A crash on Linux while closing | Defer | Twice in virtual machines, not at will; no data was lost |
| [B-298](../BETA-BUG-TRACKER.md#b-298) A first click under niri | Defer | As far as is known not Reflux's own |
| [B-383](../BETA-BUG-TRACKER.md#b-383) Tab leaves out a card that is scrolled away | Defer | The arrow keys and Shift+Tab reach it |
| B-280, B-281 Screen readers on tablets and Linux | Defer to 1.0's work | Larger; not new |
| [B-152](../BETA-BUG-TRACKER.md#b-152), B-174, B-229, B-230, B-237 | Defer | Known in Beta 5, low, with a way round |
| B-206, B-231, B-240, B-252, B-257 and the others not reproduced | Leave open | Nothing to put right without a new sighting |

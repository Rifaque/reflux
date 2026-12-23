# Beta 4: entry to the Android closed test

The gate of the first of two tracks ([D-91](../stage-1/DECISIONS.md#decisions)): what must hold before `0.9.0-beta.4` goes to Google Play's closed test. It takes from [RELEASE-GATES.md](RELEASE-GATES.md) what concerns Android; the rest of that list stays required for the other track.

**Target:** 28 December 2026. It is a target, not a promise.

## The clock

Read in the Play Console on 2026-12-20:

- **Production access was not granted.** Google reviewed the application of 2026-12-10 on 12 December: "Your app requires more testing to access Google Play production". It names no reason.
- **What it asks:** a closed test with at least 12 testers for 14 more days from that review. "12 testers have currently been opted in for 8 days continuously", so the fourteen days end about **26 December**, if nobody leaves. The track's one list has 13 people: there is almost no margin.
- **Use is low:** 8 monthly active devices and 1 new device in 28 days. Google's help names too little engagement by testers as a reason for asking for more.
- Closed testing - Alpha has `0.9.0-beta.3` (90033) since 2 December. No policy issue, no declaration waiting, nothing waiting to be published; managed publishing is on.

Google's help recommends updating the app during the test and does not say that a build starts the fourteen days again (read 2026-12-20). The application asks how testers used the app, what they said and what was changed for it, so Beta 4 and what testers say of it belong before the next one: **no new application until Beta 4 has been tested and there is real feedback, and changes made for it, to report** (developer, 2026-12-20). A review usually takes seven days or less.

## Where it stands on 23 December 2026

The candidate is `36d845f6`, `versionCode` 90035. The numbers are the gate's rows below.

| # | State |
| --- | --- |
| 1 | B-251 is open and unexplained; accepted for this test ([D-97](../stage-1/DECISIONS.md#decisions)) |
| 2 | Run on the candidate's commit, on both devices: the phone 103 passed, 35 skipped, 1 failed (passed when repeated, B-283); the Pad 7 103, 33 and 3, the three explained by the test's library and a setting of the tablet, and still counted as failed. Fire TV: PASS with a test build, NOT TESTED with the signed one |
| 3 | Counted at the output. **Nobody listened** |
| 4 | Done on both devices, apart from what [VERIFICATION.md](../../../verification/VERIFICATION.md#the-phone-and-the-pad-7-physical-2026-12-23) marks otherwise |
| 5 | CI green on the candidate's commit, 27 of 27 |
| 6 | **Open.** Only a build that Google Play delivers can update its Beta 3 |
| 7, 8, 12 | Done |
| 9 | Done: the foreground service's form is answered, with its video. Data safety needs no change |
| 10 | Ready: [google-play.md](../../../../release/google-play.md) and CHANGELOG.md |
| 11 | Given on 23 December for the closed test, once the checks that apply hold |

The console on that day: 12 testers opted in for 11 days without a break, 14 asked for; 13 people on the list; Alpha has 90033; 90035 sent for review at 12:12 IST, approved, and published at 12:58.

## The gate

| # | What must hold | State on 2026-12-20 |
| --- | --- | --- |
| 1 | No open blocker or critical issue on Android | B-239 fixed and verified on the stick |
| 2 | The phone, the Pad 7 and the Fire TV pass the instrumented walks on the candidate's code | Phone (115 tests) and Pad 7 (115) on `0b220a00`: no failure of Reflux; one test could not be judged on the Pad ([VERIFICATION.md](../../../verification/VERIFICATION.md)). To repeat on the candidate. Fire TV qualification: NOT TESTED ([D-95](../stage-1/DECISIONS.md#decisions)); the stick's failures of 22 December are B-251 |
| 3 | Sound: codecs, fallback, seek and resume, heard | Counted at the output on all three; listening owed |
| 4 | The sheets, the hero, Home's rows and the phone's Details looked at on the devices | Pad 7 done. Phone: Details and the Filter sheet; Home's rows in part. Fire TV in part |
| 5 | The full regression on the candidate's commit | `0b220a00`: 3,028 tests, 0 failed, 63 skipped. Later commits so far change one test and documents |
| 6 | An update over the installed Beta 3 keeps the library, on the phone and the tablet, with the signed build | Not yet run. The installed Beta 3 carries Google Play's signature, so only a build delivered by Play can update it: this waits for an upload to a testing track |
| 7 | Reflux no longer offers to open outside files ([D-86](../stage-1/DECISIONS.md#decisions)) | Merged 2026-12-20 (`27265e6e`) |
| 8 | A signed candidate from the Release workflow on `beta-4`; `versionCode` 90035 | Owed. The earlier candidate, 90034, is not used further: the code has changed since. It was built on 2026-12-20 from `afcc56ed` (run 50623524690) and checked ([VERIFICATION.md](../../../verification/VERIFICATION.md)), as an [Android-only candidate](../../../release/RELEASE.md#an-android-only-candidate) ([D-93](../stage-1/DECISIONS.md#decisions)), which needs no update key. The upload key is the one the Release workflow holds since Beta 1 (its certificate matches `REFLUX_UPLOAD_CERT_SHA256`). Before testers get the files: an annotated tag on their commit, and the version is then used up for Windows and Linux too |
| 9 | Play's forms match the build: the new `dataSync` foreground service (a description and a video), notifications, data safety | To prepare; entered by the developer |
| 10 | Release notes, known limitations, instructions for testers, a way to send feedback | Feedback route exists; the rest to write |
| 11 | The developer's approval to upload and to publish | Asked for when the rest holds |
| 12 | The build has no software sound decoders ([D-92](../stage-1/DECISIONS.md#decisions)), checked in the packages themselves; their four reviews go on apart from this gate | Excluded by default; the release tool refuses a package that holds them. A device with no decoder of its own for AC-3, E-AC-3, DTS or TrueHD plays a downloaded or local copy without that sound, and says so before it is downloaded; a server that converts is preferred |

## Not part of this gate

Windows and Linux qualification, the installer, updates and their signing, the website, and gate B6's week of use. They are the other track's, and none of them is dropped.

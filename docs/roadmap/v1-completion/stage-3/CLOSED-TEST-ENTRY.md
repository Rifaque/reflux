# Beta 4: entry to the Android closed test

The gate of the first of two tracks ([D-91](../stage-1/DECISIONS.md#decisions)): what must hold before `0.9.0-beta.4` goes to Google Play's closed test. It takes from [RELEASE-GATES.md](RELEASE-GATES.md) what concerns Android; the rest of that list stays required for the other track.

**Target:** 24 December 2026; fallback 28 December. Both are targets, not promises.

## The clock

Google asks a personal account for 12 testers opted in without a break for the 14 days before it applies for production access. The records here say that this was met and applied for already: the console showed both requirements met, production access was applied for on 2026-12-10, and it was still pending on 2026-12-11 ([PHASE-3-RESULTS.md](../../releases/rc-1/part-7/PHASE-3-RESULTS.md#3-google-play)). **What the console says today decides the schedule** and has not been read since. If access was granted, 1.0 does not wait for a new fourteen days. If Google asked for more testing, the fourteen days count while the testers stay opted in; Google's help names a tester's leaving as what breaks the count and says nothing of a new build doing so (read 2026-12-20).

## The gate

| # | What must hold | State on 2026-12-20 |
| --- | --- | --- |
| 1 | No open blocker or critical issue on Android | B-239 fixed and verified on the stick |
| 2 | The phone, the Pad 7 and the Fire TV pass the instrumented walks on the candidate's code | All pass on their last builds; to repeat on the candidate |
| 3 | Sound: codecs, fallback, seek and resume, heard | Counted at the output on all three; listening owed |
| 4 | The sheets, the hero, Home's rows and the phone's Details looked at on the devices | Pad 7 done; phone and Fire TV in part |
| 5 | The full regression on the candidate's commit | Not yet run |
| 6 | An update over the installed Beta 3 keeps the library, on the phone and the tablet, with the signed build | Not yet run |
| 7 | Reflux no longer offers to open outside files ([D-86](../stage-1/DECISIONS.md#decisions)) | Merged 2026-12-20 (`27265e6e`) |
| 8 | A signed candidate from the Release workflow on `beta-4`; `versionCode` 90034 | **Blocked:** the developer's two public update keys are not made yet, and the workflow refuses placeholders (D-87). Bringing `beta-4` forward and pushing it is approved once the regression passes and the keys are in |
| 9 | Play's forms match the build: the new `dataSync` foreground service (a description and a video), notifications, data safety | To prepare; entered by the developer |
| 10 | Release notes, known limitations, instructions for testers, a way to send feedback | Feedback route exists; the rest to write |
| 11 | The developer's approval to upload and to publish | Asked for when the rest holds |
| 12 | The build has no software sound decoders ([D-92](../stage-1/DECISIONS.md#decisions)), checked in the packages themselves; their four reviews go on apart from this gate | Excluded by default; the release tool refuses a package that holds them. A device with no decoder of its own for AC-3, E-AC-3, DTS or TrueHD plays a downloaded or local copy without that sound, and says so before it is downloaded; a server that converts is preferred |

## Not part of this gate

Windows and Linux qualification, the installer, updates and their signing, the website, and gate B6's week of use. They are the other track's, and none of them is dropped.
